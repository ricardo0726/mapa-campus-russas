# 🗺️ MapaCampusRussas

Catálogo interativo de Pontos de Interesse (POIs) do Campus Russas da
Universidade Federal do Ceará (UFC) — salas, blocos, laboratórios e serviços,
com busca, detalhes e suporte offline.

![Kotlin](https://img.shields.io/badge/Kotlin-100%25-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)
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

- **Kotlin** + **Jetpack Compose** (UI 100% declarativa)
- **Clean Architecture** + **MVVM** + **Unidirectional Data Flow (UDF)**
- **Room** — persistência local, fonte única de verdade (offline-first)
- **Supabase** — [esquema PostgreSQL do catálogo](supabase/README.md) e Storage para fotos
- **Hilt** — injeção de dependência
- **Coroutines + Flow** — concorrência e reatividade
- **Compose Canvas** — renderização planejada dos SVGs próprios
- **Fused Location Provider** — localização externa aproximada (planejada)
- **WorkManager** — verificação periódica do catálogo (planejada)

## 🚧 Status do projeto

Em desenvolvimento.

- ✅ **Camada Domain** (modelos, use cases, contrato do repositório)
- ✅ **Configuração do Gradle, KSP e Hilt**
- ✅ **Testes unitários dos quatro casos de uso do domínio**
- ✅ **Room** — esquema v2 e migração a partir da v1
- ✅ **Hilt** — banco Room em disco e DAO compartilhados pelo aplicativo
- ✅ **DataStore** — armazenamento do horário da última sincronização bem-sucedida
- ✅ **Catálogo local** — 24 categorias, vínculo com vetores e busca local por unidade, siglas e professores
- ✅ Plantas SVG v1 incluídas no APK — [térreo](app/src/main/assets/maps/v1/floor_0.svg) e [primeiro andar](app/src/main/assets/maps/v1/floor_1.svg)
- ✅ **PostgreSQL** — tabelas de ambientes, professores e versões, políticas de leitura e testes locais
- ✅ **Supabase** — catálogo publicado com seis locais iniciais, leitura validada pela API e bucket público `poi-photos`
- [ ] Integrar o repositório e carregar o JSON inicial no Room
- [ ] Verificar a versão do catálogo a cada 24 horas e sob demanda
- [ ] Renderizar as plantas no Canvas e permitir a troca de andar
- [ ] Interface de pesquisa, filtros, favoritos e histórico local
- [ ] Detalhes do POI (Bottom Sheet)
- [ ] Localização do usuário no mapa enquanto o app estiver aberto
- [ ] Testes das camadas de dados e de interface
- [ ] README final com arquitetura, screenshots e GIF de demonstração

### Após a v1.0

- [ ] Rotas com origem e destino manuais, links diretos e fotos offline opcionais

## 🏗️ Arquitetura

```
presentation/  Compose UI + ViewModels
domain/        Modelos, contratos de repositório e use cases (Kotlin puro)
data/          Room (local) + Supabase (remoto), estratégia offline-first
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

Os testes de `PoiDaoTest` verificam leitura, atualização e pesquisa em memória.
`MigrationTest` abre uma base criada com o esquema v1 e valida a migração para v2.
Os três testes de `LocalStorageTest` verificam as dependências fornecidas pelo Hilt,
a ausência de horário antes da primeira sincronização e a leitura do último horário
após reabrir o DataStore. As gravações usam arquivos temporários isolados.

Com um emulador ou dispositivo conectado, execute na raiz do projeto

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

## ▶️ Como rodar

Abra o projeto no Android Studio com o SDK 35 instalado, sincronize o Gradle e
execute o módulo `app`. A tela ainda é a inicial do projeto. O mapa e o catálogo
não estão conectados à interface. Para gerar o APK de debug pelo PowerShell,
execute `.\gradlew.bat :app:assembleDebug`.

## 📄 Licença

Distribuído sob a licença MIT. Veja `LICENSE` para mais detalhes.
