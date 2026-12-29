begin;
create or replace function public.embrya_experts() returns table(id bigint,name text)
language sql stable security definer set search_path='' as $$
 select p.id,p.name from embrya_private.profiles p join auth.users u on p.uid=u.id
 where p.role='PAKAR' and u.email_confirmed_at is not null
 and u.email not like '%@example.invalid' order by p.name
$$;
create function embrya_private.validate_assignment() returns trigger
language plpgsql security definer set search_path='' as $$
begin
 if new.expert is not null and not exists(
    select 1 from public.embrya_experts() p where p.id=new.expert
 ) then raise exception 'Choose a verified expert'; end if;
 return new;
end $$;
create trigger embrya_validate_expert before insert or update of expert on embrya_private.profiles
 for each row execute function embrya_private.validate_assignment();
commit;
select count(*) as selectable_test_experts from public.embrya_experts() where name like 'Pakar Uji %';
