-- Apply once in the Supabase SQL Editor. No existing patient data is imported.
begin;
create schema if not exists embrya_private;
revoke all on schema embrya_private from public, anon, authenticated;
create table embrya_private.profiles (
 id bigint generated always as identity (start with 1000000) primary key,
 uid uuid not null unique references auth.users(id) on delete cascade,
 role text not null check (role in ('IBU_HAMIL','PAKAR')),
 name text not null check(length(trim(name)) between 1 and 120),
 phone text, hpht bigint, expert bigint references embrya_private.profiles(id) on delete set null
);
create table embrya_private.invites (code uuid primary key default gen_random_uuid());
create table embrya_private.records (
 author bigint references embrya_private.profiles(id) on delete cascade,
 subject bigint references embrya_private.profiles(id) on delete cascade,
 revision bigint not null, body jsonb not null,
 primary key(author,subject)
);
alter table embrya_private.profiles enable row level security;
alter table embrya_private.invites enable row level security;
alter table embrya_private.records enable row level security;
revoke all on all tables in schema embrya_private from public, anon, authenticated;

create function embrya_private.signup() returns trigger language plpgsql security definer set search_path='' as $$
declare m jsonb := new.raw_user_meta_data->'embrya'; e bigint;
begin
 if m is null then return new; end if;
 if m->>'role'='PAKAR' then
   delete from embrya_private.invites where code=(m->>'invite')::uuid;
   if not found then raise exception 'Invalid invitation'; end if;
 else
   e := (m->>'expert')::bigint;
   if not exists(select 1 from embrya_private.profiles where id=e and role='PAKAR') then
     raise exception 'Invalid expert';
   end if;
 end if;
 insert into embrya_private.profiles(uid,role,name,phone,hpht,expert)
 values(new.id,m->>'role',m->>'name',m->>'phone',(m->>'hpht')::bigint,e);
 return new;
end $$;
create trigger embrya_signup after insert on auth.users for each row execute function embrya_private.signup();

create function public.embrya_experts() returns table(id bigint,name text)
language sql stable security definer set search_path='' as $$
 select p.id,p.name from embrya_private.profiles p join auth.users u on p.uid=u.id
 where p.role='PAKAR' and u.email_confirmed_at is not null order by p.name
$$;

-- No client-supplied author or role. A clinician writes a separate answer, never the patient's original.
create function public.embrya_save(target bigint, expected bigint, payload jsonb)
returns bigint language plpgsql security definer set search_path='' as $$
declare a bigint; v bigint;
begin
 select id into a from embrya_private.profiles where uid=auth.uid();
 if a is null or target is null or (a<>target and not exists(
  select 1 from embrya_private.profiles where id=target and expert=a
 )) then raise exception 'Not linked' using errcode='42501'; end if;
 if jsonb_typeof(payload)<>'object' or octet_length(payload::text)>16000000 then raise exception 'Invalid document'; end if;
 if expected=0 then
  insert into embrya_private.records values(a,target,1,payload) on conflict do nothing returning revision into v;
 else
  update embrya_private.records set revision=revision+1,body=payload
  where author=a and subject=target and revision=expected returning revision into v;
 end if;
 if v is null then raise exception 'Revision conflict' using errcode='PT409'; end if;
 return v;
end $$;

create function public.embrya_pull(known jsonb default '{}') returns jsonb
language sql stable security definer set search_path='' as $$
 with me as (select * from embrya_private.profiles where uid=auth.uid()),
 visible as (
 select p.id,p.role,p.name,p.phone,p.hpht,p.expert from embrya_private.profiles p,me
 where p.id=me.id or p.expert=me.id or p.id=me.expert
 ), docs as (
 select r.author,r.subject,r.revision,
 case when known->>(r.author::text||':'||r.subject::text)=r.revision::text then null else r.body end as body
 from embrya_private.records r,me where
 (r.author=me.id and r.subject in (select id from visible))
 or (r.author=me.expert and r.subject in (me.id,me.expert))
 or (r.author=r.subject and r.author in (select id from visible where expert=me.id))
 )
 select jsonb_build_object('id',me.id,'profiles',(select jsonb_agg(v) from visible v),
 'docs',coalesce((select jsonb_agg(d) from docs d),'[]'::jsonb)) from me
$$;
revoke all on function public.embrya_pull(jsonb), public.embrya_save(bigint,bigint,jsonb), public.embrya_experts() from public, anon, authenticated;
grant execute on function public.embrya_pull(jsonb), public.embrya_save(bigint,bigint,jsonb) to authenticated;
grant execute on function public.embrya_experts() to anon,authenticated;
insert into embrya_private.invites select gen_random_uuid() from generate_series(1,5);
commit;
select code as single_use_expert_invitation from embrya_private.invites;
