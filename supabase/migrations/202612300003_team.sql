-- Embrya: team monitoring is opt-in, including previously linked accounts.
begin;
alter table embrya_private.profiles add column team text not null default 'expo',
 add column sharing boolean not null default false;
update embrya_private.profiles p set team='test-'||p.id from auth.users u
 where p.uid=u.id and u.email like '%@example.invalid';
create table embrya_private.events(
 id bigint generated always as identity (start with 100000000000) primary key,
 patient bigint not null references embrya_private.profiles on delete cascade,
 actor bigint not null, actor_name text not null, kind text not null,
 cid bigint, risk text, note text not null, at_ms bigint not null
);
create index events_lookup on embrya_private.events(patient,cid,id desc);
create table embrya_private.rules(team text primary key, version bigint not null, items jsonb not null);
alter table embrya_private.events enable row level security;
alter table embrya_private.rules enable row level security;
revoke all on embrya_private.events,embrya_private.rules from public,anon,authenticated;
insert into embrya_private.rules
 select distinct on(p.team) p.team,1,(r.body->>'rules')::jsonb
 from embrya_private.profiles p join embrya_private.records r on r.author=p.id and r.subject=p.id
 where p.role='PAKAR' and r.body ? 'rules' order by p.team,jsonb_array_length((r.body->>'rules')::jsonb) desc,p.id;
insert into embrya_private.events(patient,actor,actor_name,kind,cid,risk,note,at_ms)
 select r.subject,r.author,p.name,k.kind,(j->>'check')::bigint,j->>'risk',
 coalesce(j->>'note',j->>'isi',j->>'pesan'),coalesce(j->>'time',j->>'createdAt')::bigint
 from embrya_private.records r join embrya_private.profiles p on p.id=r.author
 cross join (values ('reviews'),('instructions'),('reminders')) k(kind)
 cross join lateral jsonb_array_elements(r.body->k.kind) j
 where r.author<>r.subject and p.role='PAKAR' order by 8;
create or replace function embrya_private.signup() returns trigger language plpgsql security definer set search_path='' as $$
declare m jsonb := new.raw_user_meta_data->'embrya';
begin
 if m is null then return new; end if;
 if m->>'role'='PAKAR' then
  delete from embrya_private.invites where code=(m->>'invite')::uuid;
  if not found then raise exception 'Invalid invitation'; end if;
 end if;
 insert into embrya_private.profiles(uid,role,name,phone,hpht) values(new.id,m->>'role',m->>'name',m->>'phone',(m->>'hpht')::bigint);
 return new;
end $$;
-- Disable legacy single-expert endpoints, including clients with a cached JWT.
revoke execute on function public.embrya_save(bigint,bigint,jsonb),public.embrya_pull(jsonb),public.embrya_experts() from authenticated,anon,public;

create function public.embrya_consent(allowed boolean) returns boolean
language plpgsql security definer set search_path='' as $$
begin
 update embrya_private.profiles set sharing=allowed where uid=auth.uid() and role='IBU_HAMIL';
 if not found then raise exception 'Mother only' using errcode='42501'; end if;
 return allowed;
end $$;

create function public.embrya_patient_save(target bigint,expected bigint,payload jsonb) returns bigint
language plpgsql security definer set search_path='' as $$
begin
 if not exists(select 1 from embrya_private.profiles where uid=auth.uid() and id=target and role='IBU_HAMIL')
 then raise exception 'Owner only' using errcode='42501'; end if;
 return public.embrya_save(target,expected,payload);
end $$;

create function public.embrya_team_pull(known jsonb default '{}') returns jsonb
language sql stable security definer set search_path='' as $$
 with me as (select p.* from embrya_private.profiles p join auth.users u on u.id=p.uid
 where u.id=auth.uid() and u.email_confirmed_at is not null),
 visible as (select p.id,p.role,p.name,p.hpht,case when p.id=me.id then p.phone end phone,
 case when p.id<>me.id then me.id end expert
 from embrya_private.profiles p,me where p.id=me.id or
 (me.role='PAKAR' and p.role='IBU_HAMIL' and p.sharing and p.team=me.team)),
 docs as (select r.author,r.subject,r.revision,
 case when known->>(r.author::text||':'||r.subject::text)=r.revision::text then null else r.body end body
 from embrya_private.records r join visible p on p.id=r.subject
 where p.role='IBU_HAMIL' and r.author=r.subject)
 select jsonb_build_object('id',me.id,'sharing',me.sharing,'team',me.team,
 'profiles',(select jsonb_agg(v) from visible v),
 'docs',coalesce((select jsonb_agg(d) from docs d),'[]'),
 'events',coalesce((select jsonb_agg(e order by e.id) from embrya_private.events e join visible v on e.patient=v.id),'[]'),
 'rules',coalesce(t.items,'[]'),'version',coalesce(t.version,0))
 from me left join embrya_private.rules t on me.team=t.team
$$;

create function public.embrya_team_event(target bigint,kind_in text,content text,check_id bigint default null,
 level_in text default null,previous bigint default 0) returns bigint
language plpgsql security definer set search_path='' as $$
declare a embrya_private.profiles; v bigint;
begin
 select p.* into a from embrya_private.profiles p join auth.users u on u.id=p.uid
 where p.uid=auth.uid() and p.role='PAKAR' and u.email_confirmed_at is not null;
 perform 1 from embrya_private.profiles p where p.id=target and p.sharing and p.role='IBU_HAMIL' and p.team=a.team for update;
 if not found then raise exception 'No consent' using errcode='42501'; end if;
 if length(trim(content)) not between 1 and 4000 or kind_in not in ('reviews','instructions','reminders')
 then raise exception 'Invalid event'; end if;
 if kind_in='reviews' then
  if level_in is null or level_in not in ('GREEN','YELLOW','RED') or not exists(
    select from embrya_private.records r,jsonb_array_elements(r.body->'checks') j
    where r.author=target and r.subject=target and (j->>'id')::bigint=check_id)
  then raise exception 'Unknown check'; end if;
  if previous is distinct from coalesce((select max(e.id) from embrya_private.events e where e.patient=target and e.cid=check_id and e.kind='reviews'),0)
  then raise exception 'Stale review' using errcode='PT409'; end if;
 else check_id:=null; level_in:=null; end if;
 insert into embrya_private.events(patient,actor,actor_name,kind,cid,risk,note,at_ms)
 values(target,a.id,a.name,kind_in,check_id,level_in,trim(content),floor(extract(epoch from clock_timestamp())*1000)) returning id into v;
 return v;
end $$;

create function public.embrya_team_rules(expected bigint,items_in jsonb) returns bigint
language plpgsql security definer set search_path='' as $$
declare g text; v bigint;
begin
 select p.team into g from embrya_private.profiles p join auth.users u on u.id=p.uid
 where p.uid=auth.uid() and p.role='PAKAR' and u.email_confirmed_at is not null;
 if g is null then raise exception 'Expert only' using errcode='42501'; end if;
 if jsonb_typeof(items_in)<>'array' or exists(select from jsonb_array_elements(items_in) j
 where not (j ?& array['id','name','condition','risk']) or coalesce(j->>'risk','') not in ('RED','YELLOW','GREEN'))
 then raise exception 'Invalid rules'; end if;
 insert into embrya_private.rules values(g,0,'[]') on conflict do nothing;
 update embrya_private.rules set version=version+1,items=items_in where team=g and version=expected returning version into v;
 if not found then raise exception 'Stale rules' using errcode='PT409'; end if;
 return v;
end $$;
revoke all on function public.embrya_consent(boolean),public.embrya_patient_save(bigint,bigint,jsonb),public.embrya_team_pull(jsonb),public.embrya_team_event(bigint,text,text,bigint,text,bigint),public.embrya_team_rules(bigint,jsonb) from public,anon;
grant execute on function public.embrya_consent(boolean),public.embrya_patient_save(bigint,bigint,jsonb),public.embrya_team_pull(jsonb),public.embrya_team_event(bigint,text,text,bigint,text,bigint),public.embrya_team_rules(bigint,jsonb) to authenticated;
commit;
select count(*) as shared_by_default from embrya_private.profiles where sharing;
