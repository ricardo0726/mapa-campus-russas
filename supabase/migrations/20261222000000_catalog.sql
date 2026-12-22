begin;

create type public.poi_category as enum (
    'SALA_AULA', 'SALA_PROFESSORES', 'LABORATORIO', 'BIBLIOTECA',
    'RESTAURANTE_UNIVERSITARIO', 'COORDENACAO', 'AUDITORIO', 'ADMINISTRACAO',
    'CANTINA', 'BANHEIRO', 'BANHEIRO_PCD', 'BEBEDOURO', 'ESCADA', 'ELEVADOR',
    'ESTACIONAMENTO_CARROS', 'ESTACIONAMENTO_MOTOS', 'BICICLETARIO', 'PORTARIA',
    'MEMORIAL', 'AREA_CONVIVENCIA', 'SECRETARIA', 'SERVICO', 'ESPORTE', 'OUTRO'
);

create table public.poi (
    id uuid primary key default gen_random_uuid(),
    vector_id text not null unique check (vector_id ~ '^p[0-9]+-[0-9]+$'),
    name text not null check (btrim(name) <> ''),
    category public.poi_category not null,
    unit text,
    block text not null default '',
    floor smallint check (floor in (0, 1)),
    aliases text[] not null default '{}',
    description text not null default '',
    photo_urls text[] not null default '{}',
    opening_hours text not null default '',
    is_accessible boolean not null default false,
    latitude double precision check (latitude between -90 and 90),
    longitude double precision check (longitude between -180 and 180),
    published boolean not null default false,
    updated_at timestamptz not null default now(),
    check ((latitude is null) = (longitude is null)),
    check (array_position(aliases, null) is null and array_position(photo_urls, null) is null)
);

create table public.professors (
    id uuid primary key default gen_random_uuid(),
    poi_id uuid not null references public.poi(id) on delete cascade,
    name text not null check (btrim(name) <> ''),
    published boolean not null default false
);
create index professors_poi_id_idx on public.professors(poi_id);

create table public.catalog_version (
    singleton boolean primary key default true check (singleton),
    version bigint not null default 1 check (version > 0),
    map_version integer not null default 1 check (map_version > 0)
);
insert into public.catalog_version default values;

create function public.stamp_poi() returns trigger
language plpgsql set search_path = '' as $$
begin
    new.updated_at := clock_timestamp();
    return new;
end;
$$;

create trigger stamp_poi before insert or update on public.poi
for each row execute function public.stamp_poi();

-- A revisão muda na mesma transação, inclusive em exclusões e mudanças de lotação.
create function public.bump_catalog_version() returns trigger
language plpgsql set search_path = '' as $$
begin
    update public.catalog_version set version = version + 1 where singleton;
    return null;
end;
$$;

create trigger poi_revision after insert or update or delete or truncate on public.poi
for each statement execute function public.bump_catalog_version();
create trigger professor_revision after insert or update or delete or truncate on public.professors
for each statement execute function public.bump_catalog_version();

alter table public.poi enable row level security;
alter table public.professors enable row level security;
alter table public.catalog_version enable row level security;

revoke all on public.poi, public.professors, public.catalog_version from public, anon, authenticated;
revoke execute on function public.stamp_poi(), public.bump_catalog_version() from public, anon, authenticated;
grant select on public.poi, public.professors, public.catalog_version to anon, authenticated;

create policy published_pois on public.poi for select to anon, authenticated using (published);
create policy published_professors on public.professors for select to anon, authenticated
    using (published and exists (
        select 1 from public.poi p where p.id = poi_id and p.published
    ));
create policy read_version on public.catalog_version for select to anon, authenticated using (true);

-- A consulta do app mantém as políticas de leitura das tabelas de origem.
create view public.poi_view with (security_invoker = true) as
select p.id, p.vector_id, p.name, p.category, p.unit, p.block, p.floor,
       p.aliases, p.description, p.photo_urls, p.opening_hours, p.is_accessible,
       p.latitude, p.longitude,
       floor(extract(epoch from p.updated_at) * 1000)::bigint as last_updated_at,
       array(select pr.name from public.professors pr
             where pr.poi_id = p.id and pr.published order by pr.name) as professor_names
from public.poi p where p.published;

revoke all on public.poi_view from public, anon, authenticated;
grant select on public.poi_view to anon, authenticated;
commit;
