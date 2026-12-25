# 🗺️ MapaCampusRussas

Catálogo interativo de Pontos de Interesse (POIs) do Campus Russas da
Universidade Federal do Ceará (UFC) — salas, blocos, laboratórios e serviços,
com busca, detalhes e suporte offline.

![Kotlin](https://img.shields.io/badge/Kotlin-100%25-7F52FF?logo=kotlin&logoColor=white)
![Compose Multiplatform](https://img.shields.io/badge/UI-Compose%20Multiplatform-4285F4?logo=jetpackcompose&logoColor=white)
![Status](https://img.shields.io/badge/status-em%20desenvolvimento-yellow)
![License](https://img.shields.io/badge/license-MIT-blue)

## 📖 Sobre o projeto

O objetivo é ajudar estudantes e visitantes a encontrar salas, professores e
serviços nas plantas do campus, inclusive sem internet. A v1.0 destacará o
destino. O cálculo de rotas está previsto para a v1.1.

Este repositório também é um projeto de estudo/portfólio, construído em
público, do zero, com Clean Architecture aplicada de forma real (não só em
teoria) num app Android completo.

Veja as [decisões de produto e arquitetura](docs/DECISIONS.md).

## 🧱 Tecnologias em uso e planejadas

- **Kotlin Multiplatform** + **Compose Multiplatform** (UI 100% declarativa)
- **Clean Architecture** + **MVVM** + **Unidirectional Data Flow (UDF)**
- **Room** — persistência local, fonte única de verdade (offline-first)
- **Supabase** — [esquema PostgreSQL do catálogo](supabase/README.md) e Storage para fotos
- **Koin** — injeção de dependência
- **Coroutines + Flow** — concorrência e reatividade
- **Compose Canvas** — renderização planejada dos SVGs próprios
- **Fused Location Provider** — localização externa aproximada (planejada)
- **WorkManager** — verificação periódica do catálogo com restrição de rede

## 🚧 Status do projeto

Em desenvolvimento.

- ✅ **Camada Domain** (modelos, use cases, contrato do repositório)
- ✅ **Kotlin Multiplatform e Compose Multiplatform** — Android como único destino
- ✅ **Testes unitários dos quatro casos de uso do domínio**
- ✅ **Room** — esquema v3 com migrações a partir das versões 1 e 2
- ✅ **Koin** — banco Room em disco e DAO compartilhados pelo aplicativo
- ✅ **DataStore** — armazenamento do horário da última sincronização bem-sucedida
- ✅ **Catálogo local** — 24 categorias, vínculo com vetores e busca local por unidade, siglas e professores
- ✅ Plantas SVG v1 incluídas no APK — [térreo](shared/src/commonMain/composeResources/files/maps/v1/floor_0.svg) e [primeiro andar](shared/src/commonMain/composeResources/files/maps/v1/floor_1.svg)
- ✅ **PostgreSQL** — tabelas de ambientes, professores e versões, políticas de leitura e testes locais
- ✅ **Supabase** — catálogo publicado com seis locais iniciais, leitura validada pela API e bucket público `poi-photos`
- ✅ **Leitura remota** — DTOs, cliente Supabase via Koin e consulta paginada por revisão no módulo compartilhado
- ✅ **Catálogo offline** — carga inicial do JSON, consultas locais e sincronização explícita pelo repositório
- ✅ **Sincronização automática** — monitoramento da conexão, intervalo de 24 horas e verificação ao abrir o app
- [ ] Adicionar o controle de atualização manual à interface
- [ ] Renderizar as plantas no Canvas e permitir a troca de andar
- [ ] Aplicar texturas discretas ao mapa vetorial 2D, com vegetação ilustrada, sombras suaves e demarcações de vagas
- [ ] Interface de pesquisa, filtros, favoritos e histórico local
- [ ] Detalhes do POI (Bottom Sheet)
- [ ] Localização do usuário no mapa enquanto o app estiver aberto
- [ ] Testes das camadas de dados e de interface
- [ ] README final com arquitetura, screenshots e GIF de demonstração

### Após a v1.0

- [ ] Rotas com origem e destino manuais, links diretos e fotos offline opcionais
- [ ] Avaliar um estilo semirrealista com texturas e profundidade aparente (2.5D)

## 🏗️ Arquitetura

```
app/                       Aplicativo Android, Activity, permissões e testes instrumentados
shared/src/commonMain/     Interface Compose, plantas SVG, domínio, dados locais e remotos
shared/src/commonTest/     Testes dos casos de uso e da API simulada
shared/src/androidMain/    Criação do Room e DataStore, migração, acentos e cores dinâmicas
shared/schemas/            Histórico dos esquemas Room
supabase/                  Migração, dados iniciais e testes PostgreSQL
```

Android é o único destino configurado. O módulo `shared` separa o código comum das
APIs do Android. Uma versão para iOS ainda exige configurar o destino, implementar
as integrações nativas e validar o aplicativo no macOS com Xcode.

## Catálogo offline

Na primeira abertura, o app importa [seis locais do campus](shared/src/commonMain/composeResources/files/catalog.json)
para o Room. A cópia incluída no APK permite consultar o RU, o bicicletário e os
quatro estacionamentos sem internet. Ela não substitui dados de instalações anteriores
nem repõe locais removidos após uma sincronização.

O [repositório](shared/src/commonMain/kotlin/com/ricardocarvalho/mapacampusrussas/data/repository/PoiRepositoryImpl.kt)
fornece listas, detalhes e buscas a partir do Room. O Koin só resolve o cliente
remoto quando o aplicativo solicita uma sincronização. Importar o JSON não
conta como uma verificação do servidor.

## Conexão com o catálogo

A [fonte remota](shared/src/commonMain/kotlin/com/ricardocarvalho/mapacampusrussas/data/remote/PoiRemoteDataSource.kt)
consulta `catalog_version` antes de ler `poi_view`. Se a revisão do catálogo e a
versão da planta coincidirem com as locais, a consulta termina sem baixar os locais.
Caso contrário, ela lê as páginas em ordem de ID, confere a quantidade e verifica
novamente a revisão. Dados incompletos ou de revisões diferentes geram erro.
O repositório converte os dados e substitui os locais e a revisão na mesma
transação do Room. Assim, locais retirados de publicação saem do catálogo.
Falhas de rede, dados inválidos, plantas incompatíveis ou erros na transação
preservam o catálogo anterior. O DataStore registra o horário depois do sucesso,
inclusive quando a revisão já está atualizada.

### Quando o app consulta o servidor

Com o Supabase configurado, o Android mantém uma tarefa periódica única no
WorkManager com intervalo de 24 horas e exigência de rede. O sistema pode adiar
a execução conforme a disponibilidade de conexão e as restrições de bateria.
Enquanto a tela está visível, o [monitor de rede](app/src/main/java/com/ricardocarvalho/mapacampusrussas/sync/NetworkMonitor.kt)
também solicita uma verificação ao abrir ou retomar o app com internet validada
e quando a conexão volta.

O repositório verifica o horário da última consulta bem-sucedida antes de acessar
a rede. Se já houver uma revisão local e ainda não tiverem passado 24 horas,
a tarefa termina sem consultar o Supabase. A chamada manual de
`SyncPoiDataUseCase()` ignora o intervalo e continua verificando a revisão.
A interface ainda não oferece um botão para essa ação.

Em caso de falha temporária de conexão, timeout, limitação de requisições ou erro
HTTP 5xx, cada tarefa permite até três novas tentativas com espera progressiva.
O catálogo local continua disponível. Sem a configuração do Supabase, o app
não agenda consultas remotas.

Para consultar o Supabase, acrescente as duas propriedades ao arquivo
`local.properties` na raiz do projeto, preservando `sdk.dir`. Substitua os exemplos
pelos valores do painel do projeto e sincronize o Gradle.

```properties
SUPABASE_URL=https://seu-projeto.supabase.co
SUPABASE_PUBLISHABLE_KEY=sb_publishable_exemplo
```

O arquivo fica fora do Git. Os valores entram no APK, portanto use somente a
chave publicável. O acesso depende das políticas de leitura do banco.
Sem essas duas propriedades, o app ainda compila e abre a tela inicial.

## 🧪 Testes unitários

Os 10 testes de [PoiUseCasesTest](shared/src/commonTest/kotlin/com/ricardocarvalho/mapacampusrussas/domain/usecase/PoiUseCasesTest.kt)
verificam a busca, as atualizações do catálogo, os detalhes por ID e os resultados
da sincronização. Um repositório em memória simula os dados e as falhas de rede.

`SyncPolicyTest` cobre a primeira consulta, o limite de 24 horas e o ajuste do
relógio para trás. Os testes de `PoiRemoteDataSourceTest` simulam a API com o MockEngine do Ktor.
Eles cobrem revisão sem mudanças, paginação, campos opcionais, alterações durante
a leitura, respostas incompletas e falhas de desserialização.

Com o JDK e o Android SDK configurados, execute na raiz do projeto pelo PowerShell
sem precisar de emulador ou credenciais do Supabase.

```powershell
.\gradlew.bat :shared:testDebugUnitTest
```

Para validar a conexão real, configure as duas propriedades e use um projeto
com pelo menos um local publicado. O teste opcional faz apenas leituras e
confere se a segunda verificação dispensa o download.

```powershell
.\gradlew.bat :app:testDebugUnitTest -PliveCatalog=true --tests "*LiveCatalogTest"
```

## 🗄️ Testes de armazenamento local no Android

`AppTest` abre a tela compartilhada pela Activity Android. Os testes de `PoiDaoTest` verificam leitura, atualização e pesquisa em memória.
`MigrationTest` abre uma base criada com o esquema v1 e valida as migrações até a v3.
`PoiRepositoryTest` verifica o uso offline, a integração com o Koin, os resultados
de busca e a atualização do catálogo. Também testa cancelamento, remoção de todos
os locais e preservação dos dados diante de falhas, usando respostas simuladas.
`CatalogSyncTest` confere o monitor de rede e o agendamento periódico único.
`PoiRepositoryTest` também verifica concorrência, nova tentativa e consulta manual.
Os três testes de `LocalStorageTest` verificam as dependências fornecidas pelo Koin,
a ausência de horário antes da primeira sincronização e a leitura do último horário
após reabrir o DataStore. As gravações usam arquivos temporários isolados.

Com um emulador ou dispositivo conectado, execute na raiz do projeto

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

## ▶️ Como rodar

Abra o projeto no Android Studio com o SDK 35 instalado, sincronize o Gradle e
execute o módulo `app`. A tela inicial exibe apenas `MapaCampusRussas`. O mapa e o catálogo
não estão conectados à interface. Para gerar o APK de debug pelo PowerShell,
execute `.\gradlew.bat :app:assembleDebug`.

## 📄 Licença

Distribuído sob a licença MIT. Veja `LICENSE` para mais detalhes.
