# Catálogo do campus

## Projeto MapaCampusRussas

A migração e os dados iniciais já foram aplicados pelo SQL Editor. Não os execute
novamente nesse projeto. Antes de usar a CLI para novas migrações, confira o histórico
remoto e registre a migração inicial como aplicada se ela estiver ausente.

Na validação sem login, a API REST retornou seis ambientes em `poi_view` e a revisão
2 do catálogo com planta v1 em `catalog_version`. Para repetir a consulta, use a
chave publicável no cabeçalho `apikey` em requisições GET a `/rest/v1/catalog_version`
e `/rest/v1/poi_view`. A revisão e a quantidade podem mudar com novas edições.

## Instalação em um projeto Supabase novo

1. Abra o SQL Editor como administrador e execute [a migração](migrations/20261222000000_catalog.sql) uma vez.
2. Em desenvolvimento, execute [seed.sql](seed.sql) para publicar seis ambientes externos de exemplo. Revise os dados antes de usá-los em produção.
3. Execute [os testes](tests/catalog.sql) em uma base de teste. A transação termina com rollback para descartar salas e professores fictícios.
4. Confira as consultas abaixo. Com apenas os exemplos, a segunda retorna seis registros.

```sql
select version, map_version from public.catalog_version;
select id, name, vector_id, professor_names from public.poi_view order by name;
```

## Administração

Use o Table Editor para cadastrar ambientes em `poi`. O campo `vector_id` deve coincidir
com um elemento selecionável da [planta](../shared/src/commonMain/composeResources/files/maps/v1).
Use 0 para o térreo, 1 para o primeiro andar e NULL para áreas externas.
As categorias seguem [Category.kt](../shared/src/commonMain/kotlin/com/ricardocarvalho/mapacampusrussas/domain/model/Category.kt).
Em `professors`, informe apenas nomes institucionais públicos e vincule cada um ao UUID
da sala pelo campo `poi_id`. Excluir uma sala remove os respectivos vínculos e registros
de professores. Para ocultá-la sem perder esses dados, desmarque `published`.

Ambientes e professores começam em rascunho. Publique cada registro individualmente.
Um docente só aparece quando a sala também está publicada. As políticas RLS e as
permissões SQL restringem os perfis do app à leitura. Teste também pela API do projeto
antes da distribuição. Nunca coloque a senha do banco ou uma chave administrativa no app.

## Sincronização e fotos

Consulte `catalog_version` antes de baixar `poi_view`. A versão avança por comando
de escrita nas tabelas de ambientes e professores, inclusive em rascunhos. O horário
`last_updated_at` representa a edição do ambiente em milissegundos e pode permanecer
igual ao mudar um professor. Use a revisão global para detectar essa mudança.
O campo `map_version` identifica a revisão das plantas incluídas no APK.

No Storage, o bucket público `poi-photos` foi criado separadamente da migração.
Envie apenas fotos aprovadas pelo painel administrativo, em `<uuid-do-ambiente>/<arquivo>`,
e guarde as URLs em `photo_urls`. Mantenha a escrita restrita à administração.
Qualquer pessoa com a URL pode acessar a foto mesmo se o ambiente voltar a rascunho.
