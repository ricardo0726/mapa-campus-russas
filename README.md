# 🗺️ MapaCampusRussas

Catálogo interativo de Pontos de Interesse (POIs) do Campus Russas da
Universidade Federal do Ceará (UFC) — salas, blocos, laboratórios e serviços,
com busca, detalhes e suporte offline.

![Kotlin](https://img.shields.io/badge/Kotlin-100%25-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)
![Status](https://img.shields.io/badge/status-em%20desenvolvimento-yellow)
![License](https://img.shields.io/badge/license-MIT-blue)

## 📖 Sobre o projeto

Ideia: ajudar estudantes e visitantes a se localizarem no Campus Russas —
pesquisar uma sala, bloco ou serviço e ver no mapa como chegar até lá, mesmo
sem conexão com a internet.

Este repositório também é um projeto de estudo/portfólio, construído em
público, do zero, com Clean Architecture aplicada de forma real (não só em
teoria) num app Android completo.

## 🧱 Stack

- **Kotlin** + **Jetpack Compose** (UI 100% declarativa)
- **Clean Architecture** + **MVVM** + **Unidirectional Data Flow (UDF)**
- **Room** — persistência local, fonte única de verdade (offline-first)
- **Supabase** (PostgreSQL + PostGIS) — backend e catálogo remoto de POIs
- **Hilt** — injeção de dependência
- **Coroutines + Flow** — concorrência e reatividade
- **Google Maps SDK** (`maps-compose`) — mapa interativo
- **WorkManager** — sincronização periódica em segundo plano

## 🚧 Status do projeto

Em desenvolvimento, construído dia a dia com commits incrementais.

- ✅ **Camada Domain** (modelos, use cases, contrato do repositório)
- ✅ **Configuração do Gradle, KSP e Hilt**
- ✅ **Testes unitários dos quatro casos de uso do domínio**
- ✅ **Room** — tabela de POIs, consultas locais e esquema do banco na versão 1
- ✅ **Hilt** — banco Room em disco e DAO compartilhados pelo aplicativo
- ✅ **DataStore** — armazenamento do horário da última sincronização bem-sucedida
- [ ] Integrar o repositório ao Room, ao DataStore e ao Supabase
- [ ] Camada Data — Supabase/PostGIS (backend remoto)
- [ ] Sincronização offline-first + WorkManager
- [ ] Planta própria do campus disponível offline, com marcadores e seletor de andar (térreo e 1º andar)
- [ ] Busca de POIs
- [ ] Detalhes do POI (Bottom Sheet)
- [ ] Localização do usuário no mapa enquanto o app estiver aberto
- [ ] Testes das camadas de dados e de interface
- [ ] README final com arquitetura, screenshots e GIF de demonstração

### Após a v1.0

- [ ] Rastreamento em segundo plano (Foreground Service)

## 🏗️ Arquitetura

```
presentation/  Compose UI + ViewModels
domain/        Modelos, contratos de repositório e use cases (Kotlin puro)
data/          Room (local) + Supabase (remoto), estratégia offline-first
service/       Foreground Service de localização (após a v1.0)
di/            Módulos Hilt
```

Detalhes completos das decisões de arquitetura serão documentados aqui
conforme o projeto avança.

## 🧪 Testes unitários

Os 10 testes de [PoiUseCasesTest](app/src/test/java/com/ricardocarvalho/mapacampusrussas/domain/usecase/PoiUseCasesTest.kt)
verificam a busca, as atualizações do catálogo, os detalhes por ID e os resultados
da sincronização. Um repositório em memória simula os dados e as falhas de rede.

Com o JDK e o Android SDK configurados, execute na raiz do projeto pelo PowerShell
sem precisar de emulador ou credenciais do Supabase.

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

## 🗄️ Testes de armazenamento local no Android

Os três testes de `PoiDaoTest` usam um banco em memória no Android. Eles verificam
a leitura do catálogo, a atualização por ID e a busca por nome, bloco ou categoria.
Os três testes de `LocalStorageTest` verificam as dependências fornecidas pelo Hilt,
a ausência de horário antes da primeira sincronização e a leitura do último horário
após reabrir o DataStore. As gravações usam arquivos temporários isolados.

Com um emulador ou dispositivo conectado, execute na raiz do projeto

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

## ▶️ Como rodar

Instruções de setup (chaves de API, Supabase, etc.) serão adicionadas assim
que o app tiver sua primeira versão funcional.

## 📄 Licença

Distribuído sob a licença MIT. Veja `LICENSE` para mais detalhes.
