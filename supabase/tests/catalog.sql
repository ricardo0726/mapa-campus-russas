-- Executar como administrador em uma base de teste.
begin;
insert into public.poi (vector_id, name, category, published)
values ('p999-001', 'Sala teste', 'SALA_PROFESSORES', true),
       ('p999-002', 'Rascunho', 'SALA_PROFESSORES', false);
do $$
declare previous bigint;
begin
    select version into previous from public.catalog_version;
    insert into public.professors(poi_id, name, published)
    select id, 'Teste público', true from public.poi where vector_id in ('p999-001','p999-002');
    if (select version from public.catalog_version) <> previous + 1 then
        raise exception 'A versão não mudou';
    end if;
    insert into public.professors(poi_id, name)
    select id, 'Teste privado' from public.poi where vector_id = 'p999-001';
end;
$$;

set local role anon;
do $$
begin
    if exists (select from public.poi where not published)
        or exists (select from public.poi_view where vector_id = 'p999-002')
        or (select count(*) from public.professors where name like 'Teste %') <> 1
        or not exists (select from public.poi_view where vector_id = 'p999-001'
                       and professor_names = array['Teste público'])
        or (select count(*) from public.catalog_version) <> 1 then
        raise exception 'Leitura pública incorreta';
    end if;
    begin
        delete from public.poi where vector_id = 'p999-001';
        raise exception 'Escrita anônima permitida';
    exception when insufficient_privilege then null;
    end;
end;
$$;

set local role authenticated;
do $$
begin
    if exists (select from public.poi where not published)
       or exists (select from public.professors where not published)
       or not exists (select from public.poi_view where vector_id = 'p999-001') then
        raise exception 'Leitura autenticada incorreta';
    end if;
    begin
        update public.catalog_version set version = 999;
        raise exception 'Escrita autenticada permitida';
    exception when insufficient_privilege then null;
    end;
end;
$$;
rollback;
