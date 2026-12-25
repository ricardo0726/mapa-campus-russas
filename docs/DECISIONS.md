# Decisões do MapaCampusRussas

Este registro reúne as decisões de produto e arquitetura. O [README](../README.md)
acompanha as entregas. As versões abaixo indicam o escopo planejado.

## Plataformas

A v1.0 é exclusiva para Android. Usamos Kotlin Multiplatform e Compose Multiplatform
para compartilhar a lógica e a interface caso outra plataforma seja adotada.
O módulo `:app` inicia o Koin e exibe a interface de `:shared`. O código comum
fica em `commonMain`. As integrações que exigem Context, SQLite do Android ou
outras APIs da plataforma ficam em `androidMain` ou no aplicativo Android.
A localização e o agendamento via WorkManager continuarão específicos do Android.
O projeto ainda não inclui um destino iOS.

## Planta e localização

O aplicativo usa [duas plantas SVG locais](../shared/src/commonMain/composeResources/files/maps/v1), uma por
andar, com a mesma orientação e o mesmo sistema de coordenadas. O diretório
`v1` identifica a primeira revisão do conjunto. A v1.0 distribui as plantas no
APK. Mudanças estruturais exigem nova versão do aplicativo.

- Renderizar no Compose Canvas com zoom e deslocamento. Manter o tema claro.
- Preservar os IDs ao editar os SVGs. Apenas elementos com `data-p="1"` são
  selecionáveis. Respeitar as transformações dos grupos, inclusive o espelhamento.
- Abrir no térreo com os quatro blocos enquadrados. Sem restaurar a última
  posição nem incluir os três atalhos de enquadramento do visualizador.
- Permitir seleção manual de andar. Manter os ambientes externos interativos
  nos dois mapas, com um único registro e o mesmo ID de vetor.
- Usar o Fused Location Provider para localização externa aproximada enquanto
  o app estiver aberto. Pedir permissão ao acionar o recurso. O andar é manual.
- Calibrar separadamente pontos de referência GPS ↔ SVG e validar em campo.
  O desenho é aproximado. A posição GPS não identifica sala ou andar.

### Estilo visual do mapa

Na v1.0, usar um mapa vetorial 2D texturizado em vista superior. Diferenciar
grama, concreto, asfalto e pisos com texturas discretas. Usar vegetação
ilustrada, demarcações de vagas e sombras suaves sem prejudicar a leitura de
rótulos, limites e destaques de seleção.

Manter as texturas em recursos locais separados dos SVGs para uso offline.
Os SVGs definem a geometria e os IDs. Elementos decorativos não interceptam
toques nem exigem cadastros no catálogo.

Em versões futuras, avaliar a combinação das texturas com efeitos de
profundidade aparente (2.5D), como volume nas paredes e sombras projetadas.
A evolução para o estilo semirrealista ainda não tem versão definida.

## Contrato do catálogo

| Campo | Decisão |
| --- | --- |
| `id` | Identificador estável do POI, UUID no servidor e texto no app. |
| `vectorId` | ID do elemento SVG. Validar o vínculo antes de publicar. Pode ficar nulo em dados antigos sem correspondência. |
| `floor` | 0 para térreo, 1 para primeiro andar e nulo para locais independentes do andar. |
| `unit`, `block` | Unidade e bloco quando aplicáveis. Sem código de sala separado. |
| `category` | Persistir o nome da constante entre as [24 categorias](../shared/src/commonMain/kotlin/com/ricardocarvalho/mapacampusrussas/domain/model/Category.kt). |
| `name`, `aliases` | Nome, apelidos e siglas para pesquisa. |
| `professorNames` | Lista local dos docentes da sala. Usar registros relacionados no Supabase, apenas com nomes institucionais públicos. |
| Demais campos | Descrição, fotos, horário do ambiente, acessibilidade e última atualização. Latitude e longitude individuais são opcionais. |

O esquema local do Room está na versão 3. A migração 1 → 2 mantém os registros e
coordenadas. `BLOCO_DIDATICO` e `ESTACIONAMENTO` passam a `OUTRO` até revisão,
pois os valores antigos não identificam o tipo de ambiente ou veículo.
Não deduzir vetores ou unidades a partir do nome do local.

A migração 2 → 3 cria a tabela `catalog_revision`. A ausência de uma revisão
indica que o catálogo ainda não foi confirmado pelo servidor. Carregar o JSON
apenas se não houver locais nem revisão. Um catálogo remoto vazio confirmado
continua vazio. Só aplicar revisões compatíveis com a versão da planta no APK.

## Dados e sincronização da v1.0

- Supabase com PostgreSQL sem PostGIS. Administração pelo painel do Supabase.
  Acesso público somente para leitura do catálogo publicado, sem login. Restringir
  escrita por políticas de acesso. Não incluir credenciais administrativas no APK.
- Na primeira execução, carregar um catálogo JSON local no Room, incluindo
  referências necessárias ao uso offline. Distribuir também os ícones e a
  calibração com o app. O Room alimenta a interface.
- Consultar a versão do catálogo antes de baixar dados. Ao abrir, verificar se
  nunca houve sucesso ou se passaram 24 horas. Usar também WorkManager com
  intervalo de 24 horas e rede disponível. O Android pode adiar a execução.
  Reavaliar o prazo quando a conexão voltar com o app visível. Permitir
  atualização manual sem esperar o intervalo. Nos dois casos, verificar a revisão.
- Evitar trabalho simultâneo. Atualizar o catálogo em transação e preservar os
  dados locais em caso de falha. Registrar a verificação bem-sucedida mesmo se
  a versão estiver igual. Não confundir versão remota, versão do SVG e esquema Room.
- Fotos no Supabase Storage com cache do Coil. Mostrar ícone da categoria
  quando a imagem estiver indisponível. O cache não garante fotos offline.

## Experiência da v1.0

- Busca local parcial, sem distinção de caixa ou acentos, por nome, apelido,
  sigla, categoria, bloco, unidade e professor. Esperar 300 ms após digitação.
  Sem correção de erros de digitação. Texto em branco retorna o catálogo.
- Buscar em todos os andares. Selecionar um resultado troca de andar se preciso,
  centraliza e destaca o ambiente e abre seus detalhes. Locais externos mantêm
  o andar atual. A expansão inicial da ficha ainda está em discussão.
- Combinar filtros rápidos de salas, professores, laboratórios, banheiros,
  alimentação, acessibilidade, estacionamentos e serviços com o menu de 24
  categorias. Permitir seleção múltipla e limpeza em um toque. Atenuar os demais.
- Adaptar rótulos e ícones ao zoom, evitando sobreposição e priorizando a seleção
  e a acessibilidade. Sem horários de atendimento de professores.
- Guardar favoritos e os últimos dez ambientes consultados no Room, separados
  do catálogo sincronizado. Remover duplicações e permitir limpar o histórico
  inteiro ou uma entrada. Mostrar recentes e favoritos ao abrir a busca.
- Compartilhar por texto e oferecer feedback por e-mail com identificação do
  ambiente, unidade, bloco, andar e versão do app. O usuário revisa e envia.
- Mostrar dicas contextuais que possam ser desativadas e revistas pela ajuda.
  Guardar preferências no DataStore.

## Evolução

Para a v1.1, planejar rotas entre pontos selecionados manualmente, links diretos
para ambientes e download opcional das fotos. A v1.0 apenas destaca o destino.

Para depois, avaliar painel administrativo web, formulário de feedback e
atualizações remotas de SVG compatíveis com o catálogo. Rotas acessíveis e
rastreamento em segundo plano ficam fora do escopo inicial.
