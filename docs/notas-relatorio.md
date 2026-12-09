# Notas para Relatório (Tarefa #2 / GUI)

> Documento de trabalho para preencher o relatório. Foco atual: GUI + navegação + dados mock (sem rede).

## Informação do grupo / repositório
- Repositório GitHub: https://github.com/DARIONZITA/GesKitInfo.git
- Branches de trabalho: `main`, `Dario`, `paulo` (base comum; cada membro desenvolve na sua branch).
- Grupo/Nomes/Números/GitHub: **(preencher)**

## Secção 1 - Conquistas (estado atual, GUI/mock)
| Funcionalidade | Estado | Nota |
|---|---|---|
| Registar utilizador | Parcialmente | Ecrã de registo (UI) existe; sem validação/autenticação real. |
| Log in / out | Parcialmente | Ecrã de login (UI) + navegação para área principal; “Terminar sessão” no perfil volta ao login; sem autenticação real. |
| Registar pedido de empréstimo | Não implementada | Fluxo do técnico (fora do âmbito das páginas do solicitante atuais). |
| Levantar equipamento(s) | Parcialmente | Etapas 1 (Ler código) e 2 (Rever pedido) implementadas em UI/mock: permissão de câmara, preview real (CameraX, sem leitura QR), código manual, resumo do pedido, lista de equipamentos com ícone por tipo (e etiqueta “Problema reportado”), detalhe do equipamento com ícone grande + categoria/série/estado/observações e formulário de reporte de problema igual ao protótipo (grelha 2 colunas de tipos, descrição 300 car., validações). Etapa 3 (Sucesso) implementada (comprovativo com pedido, datas, local e técnico; banner de cuidados; convite a ativar lembretes e botão “Ver o meu pedido”, que abre o detalhe do pedido). |
| Devolver equipamento(s) | Não implementada | Apenas previsto no fluxo/protótipo. |
| Lembrete de devolução | Não implementada | Apenas previsto no protótipo (UI futura). |
| Listar pedidos | Parcialmente | Aba “Meus pedidos” com dados mock: cabeçalho com contagem e botão de notificações (com contador), cartões por pedido (código, etiqueta de estado à direita, equipamentos, data) e filtros por estado (Todos, A aguardar, Pendentes, Em atraso, Devolvidos, Arquivados); sem pesquisa/ordenação. |
| Ver detalhes de pedido | Parcialmente | Detalhe do pedido (UI/mock) reutilizável, aberto ao tocar num pedido da lista; cartão único com código/estado alinhado à direita e registo/técnico/nº de equipamentos/prazo/local/devolução/observações, aviso de atraso, lista de equipamentos e barra fixa com dois botões (Reportar problema + Devolver equipamentos/Cancelar pedido/Fechar, conforme o estado). “Reportar problema” reutiliza o mesmo formulário bottom sheet do detalhe do equipamento (equipamento pré-selecionado; com vários equipamentos, permite escolher qual); permite ainda abrir o detalhe de cada equipamento. |
| Centro de notificações | Parcialmente | Ecrã “Notificações” (UI/mock) aberto pelo sino do cabeçalho de Meus pedidos, com lista de avisos mock (lembrete e devolução em atraso, com destaque para os urgentes) e estado vazio. |
| Registar local | Não implementada | Pendente. |
| Listar locais | Não implementada | Pendente. |
| Ver detalhes de local | Não implementada | Pendente. |
| Repasse de pedido em modo offline | Não implementada | Pendente (aba “Repasses e ajudas” placeholder). |
| Repasse de pedido em modo online | Não implementada | Pendente. |

> Ajustar esta tabela conforme o que for implementado até à entrega.

## Secção 2 - Desenho da Interface Móvel
### Notas para escrever
- Protótipo de referência: `App GesKitInfo` (Figma/React prototype fornecido) — usado para definir fluxos e ecrãs do solicitante.
- Navegação implementada (solicitante):
  - `Login` -> (Entrar) -> `Main` (bottom navigation) com 4 abas: **Meus pedidos | Levantar | Repasses e ajudas | Perfil**.
  - `Login` -> `Registo` -> voltar.
  - `Perfil` -> “Terminar sessão” -> `Login`.
- Fluxo “Levantar equipamentos” (protótipo, 3 etapas): 
  1. **Ler código** (scan QR / código manual) — implementada (UI/mock).
  2. **Rever pedido** (confirmar equipamentos/responsabilidade) — implementada (UI/mock).
     3. **Concluído/Sucesso** (comprovativo/resumo) — implementado.
- Ecrãs implementados até ao momento: Login, Registo, Main com bottom nav, Perfil, Meus pedidos (lista + detalhe do pedido + detalhe do equipamento + centro de notificações), Levantar (etapas Ler código, Rever pedido, Detalhe do equipamento e Sucesso), e placeholder de Repasses e ajudas.
- Meus pedidos — **lista**: cabeçalho “Meus pedidos” com contagem e botão de notificações (sino com selo vermelho de contagem) que abre o centro de notificações; linha de filtros em chips (Todos, A aguardar, Pendentes, Em atraso, Devolvidos, Arquivados) com scroll horizontal e cartões com código do pedido, etiqueta de estado à direita (A aguardar/Pendente/Atrasada/Repassado/Devolvido/Arquivado/Cancelado), resumo dos equipamentos e data (devolução ou levantamento) com seta de navegação; cartões em atraso com contorno vermelho. Estado vazio com ícone e mensagem quando o filtro não tem pedidos. Tocar num cartão abre o detalhe do pedido.
- Levantar — **Rever pedido**: cartão com Pedido/Técnico/Registado em; cada equipamento aparece em linha com ícone (computador/projector/cabo/acessório) + código e nº de série, seta de navegação para o detalhe e etiqueta “Problema reportado” quando aplicável; aviso de responsabilidade ao confirmar.
- Levantar — **Detalhe do equipamento**: ícone grande da categoria no topo, nome e código, aviso do problema (tipo + descrição + autor/hora) e cartão de informação com ícones (Categoria, Número de série, Estado, Observações).
- **Reportar problema** (bottom sheet reutilizável, `ReportarProblemaSheet`): igual ao protótipo — tipos em grelha de 2 colunas com radio buttons (Dano físico, Não liga, Ecrã danificado, Bateria fraca, Peça ou acessório em falta, Outro), campo “Descrição” multilinha com contador 0/300, mensagens de validação (“Escolha o tipo de problema.”, “Descreva o problema (mínimo de 10 caracteres).”), botão “Enviar reporte” com ícone e “Cancelar” como ação de texto.
- Comportamentos não explicitados na especificação (exemplos a confirmar): tema claro forçado para consistência visual; permissão da câmara pedida na UI; preview de câmara real sem leitura QR (mock de leitura por código manual).

### Wireframe / atividade (a incluir no relatório)
- **(TODO)** Inserir wireframe/diagrama de navegação das atividades/ecrãs.

## Secção 3.4 - Outros Recursos de Projecto relevantes
- **Dados mock**: `app/src/main/java/ao/co/isptec/aplm/geskitinfo/data/mock/MockData.kt` com dados codificados (utilizador, pedidos, equipamentos, colegas, notificações) para simular servidor.
- **Modelo de dados (referência)**: `docs/modelo-banco-de-dados.md` (entidades/relacionamentos previstos, incluindo repasse/ajuda e SSID como nome da rede Wi‑Fi).
- **Tema/UI**: Material 3; tema claro forçado (`darkTheme=false`, `dynamicColor=false`) para consistência na apresentação.
- **Padrão de arquitetura**: MVVM iniciado (ViewModel + UiState) nas telas onde houve estado (ex.: Login, Pickup/Scan).
- **Permissões**: `CAMERA` declarada no `AndroidManifest.xml`; pedido de permissão em runtime na etapa de levantamento.

## Secção 5 - Implementação (foco na GUI)
### Plataforma / linguagem
- Aplicação Android nativa.
- Linguagem: **Kotlin**.
- UI: **Jetpack Compose** (Material 3).
- Navegação: **Navigation Compose** (`NavHost`).
- Build: Gradle Kotlin DSL (`build.gradle.kts`), AGP/Kotlin conforme projeto.

### Componentes Android / estrutura
- `MainActivity` (Activity + `setContent`) como ponto de entrada.
- `GesKitInfoApp` com `NavHost` para rotas principais (`login`, `register`, `main`).
- `MainScreen` com `Scaffold` + `NavigationBar` (bottom nav) para as 4 abas do solicitante.
- Ecrãs Compose: `LoginScreen`, `SignupScreen`, `RequestsScreen`, `PickupScreen`, `TransfersScreen`, `ProfileScreen`.
- `EquipmentDetailScreen` (`ui/equipment/`) é um ecrã autónomo e reutilizável de detalhe do equipamento (ícone, identificação, aviso de problema e bottom sheet “Reportar problema”), para poder ser aberto a partir de qualquer fluxo (Levantar, Meus pedidos, Repasses). Recebe `nome`, `equipamento` (dados mock, opcional), `problemaReportado` e callbacks `onBack`/`onReportar`.
- `ReportarProblemaSheet` (`ui/equipment/ReportarProblemaSheet.kt`) é o formulário de reporte extraído para um composable próprio: tipos em grelha de 2 colunas, descrição com contador/validações e envio. Recebe a lista de `equipamentos` (mostra um seletor quando há mais do que um), `onDismiss` e `onReportar(equipamento, tipo, descrição)`. É usado pelo detalhe do equipamento e pelo detalhe do pedido, ficando pronto para os Repasses.
- Aba **Meus pedidos** dividida em `ui/requests/`: `RequestsScreen.kt` (orquestra lista/detalhe/detalhe do equipamento), `PedidosList.kt` (linha de filtros, `PedidoCard` e estado vazio), `PedidoStatusTag.kt` (etiqueta de estado e `formatPedidoCodigo` partilhados) e `RequestsUiState.kt`/`RequestsViewModel.kt`.
- `PedidoDetailScreen` (`ui/requests/`) é o ecrã autónomo de detalhe do pedido: cartão único com código + etiqueta de estado (A aguardar/Pendente/Atrasada/Repassado/Devolvido/Arquivado/Cancelado) e as linhas de registo/técnico/nº de equipamentos/prazo/local/devolução/observações, aviso de atraso e lista de equipamentos com ícones, etiqueta de problema e navegação para o detalhe do equipamento. Barra fixa em baixo com “Reportar problema” (abre o `ReportarProblemaSheet` do pedido) e um segundo botão contextual (Pendente → “Devolver equipamentos”; A aguardar → “Cancelar pedido”; restantes → “Fechar”). Recebe `pedido`, `onBack`, `problemasReportados`, `onEquipamentoClick`, `onReportarProblema(equipamento, tipo, descrição)`, `onDevolver` e `onCancelar`, para ser reutilizado no Sucesso do levantamento, em Meus pedidos e nos Repasses.
- `NotificationsScreen` (`ui/notifications/`) é o centro de notificações (UI/mock): cabeçalho “Notificações” com contagem, cartões com ícone (aviso para urgentes) e estado vazio; aberto pelo sino do cabeçalho de Meus pedidos.
- Componentes partilhados de equipamento em `ui/equipment/EquipamentoComponents.kt`: `iconForEquipamento()`, `ProblemTag` e `InfoLinha` (usados pela lista do Levantar e pelo detalhe).
- Fluxo Levantar organizado por fase em `ui/pickup/`: `PickupScreen.kt` (só orquestra passos e permissão de câmara), `ScanStep.kt` (etapa Ler código + preview CameraX e caixas de câmara), `ReviewStep.kt` (etapa Rever pedido), `SuccessStep.kt` (etapa Concluído, com `SuccessHero` e banner de cuidados), `PickupStepIndicator.kt` (indicador de passos partilhado) e `PickupFormat.kt` (`formatPedidoId`), além de `PickupUiState.kt`/`PickupViewModel.kt`.
- Levantar — **Sucesso**: cabeçalho com fechar e “Levantamento concluído”, indicador no passo 3, herói verde com “Levantamento confirmado” e texto do número de equipamentos, cartão com Pedido/Levantado em/Devolver até/Local de devolução/Técnico, banner azul “Cuidados com os equipamentos”, cartão “Quer um lembrete antes do prazo?” (só UI) e botão fixo “Ver o meu pedido”, que abre o `PedidoDetailScreen`. `MockData.LOCAL_DEVOLUCAO` guarda o local de entrega.
- Levantar — **Detalhe do pedido**: aberto a partir do Sucesso (“Ver o meu pedido”); o voltar regressa ao Sucesso e cada equipamento abre o detalhe reutilizável, cujo voltar regressa ao pedido (o passo de origem é guardado em `PickupUiState.equipamentoVoltaPara`).

### Estado / MVVM
- `LoginViewModel` + `LoginUiState` (estado do formulário de login).
- `PickupViewModel` + `PickupUiState` (passo do fluxo, código, permissão da câmara, pedido carregado, equipamento em detalhe e problemas reportados).
- `RequestsViewModel` + `RequestsUiState` (filtro selecionado, pedido em detalhe, equipamento em detalhe, problemas reportados e abertura do centro de notificações); a lista é derivada de `MockData.pedidos` pelo filtro (`PedidosFiltro`).
- `ProblemaReportado` (tipo + descrição) é um modelo partilhado em `data/model/` e é guardado em `PickupUiState.problemasReportados` (mapa por equipamento), para a lista, o detalhe e o aviso de resumo refletirem o reporte sem lógica de servidor.
- A UI observa estado com `collectAsStateWithLifecycle()`; eventos da UI chamam métodos do ViewModel.
- Pedido de permissão da câmara: launcher (`rememberLauncherForActivityResult`) fica na UI (requisito Android) e reporta resultado ao ViewModel.

### Câmara (etapa Scan)
- CameraX (`camera-core`, `camera-camera2`, `camera-lifecycle`, `camera-view`) para preview real da câmara.
- Preview exibido com `PreviewView` via `AndroidView` (sem leitura de QR nesta fase).
- Leitura de QR ficará para integração futura (ex.: ML Kit `ImageAnalysis` sobre a mesma base CameraX).

### Dados / persistência / rede
- Sem backend/rede nesta entrega (Tarefa #2).
- Sem persistência local implementada; dados codificados em memória (`MockData`).
- Sem sockets/GPS/beacons implementados.

### Bibliotecas relevantes
- Jetpack Compose / Material 3
- Navigation Compose
- Lifecycle ViewModel Compose
- CameraX
- Material Icons Extended

## Secção 6 - Limitações
- Não há comunicação com servidor/API (dados mock/hardcoded).
- Não há autenticação real (login/registo apenas UI/navegação).
- Não há leitura real de QR (apenas preview da câmara + código manual/simulação).
- Fluxo “Levantar” completo em UI/mock (etapas 1 Ler código, 2 Rever pedido, detalhe do equipamento, 3 Sucesso e detalhe do pedido); faltam os lembretes ligados às notificações.
- “Meus pedidos” lista apenas dados mock, sem pesquisa, ordenação ou paginação; os botões “Devolver equipamentos”/“Cancelar pedido” do detalhe são apenas UI (sem alteração de estado).
- Centro de notificações apenas apresenta avisos mock; não há notificações push nem leitura/estado “lida”.
- Aba “Repasses e ajudas” é placeholder.
- Não há persistência (Room/BD local) nem lógica de negócio/validações completas.
- Sem integração beacon/GPS/Wi‑Fi Direct para repasse offline/online.
- Testado principalmente por compilação (`compileDebugKotlin`); testes instrumentados/funcionais não documentados.

## Secção 7 - Repositório GitHub
- https://github.com/DARIONZITA/GesKitInfo.git

## Próximas notas a registar (ir atualizando)
- [x] Etapa 2 (Rever pedido) do Levantar.
- [x] Lista de equipamentos com ícones no Levantar (lista + detalhe).
- [x] Formulário “Reportar problema” alinhado com o protótipo.
- [x] Detalhe do equipamento extraído para `ui/equipment/EquipmentDetailScreen.kt` (reutilizável noutros fluxos).
- [x] `PickupScreen.kt` dividido por fase (`ScanStep.kt`, `ReviewStep.kt`, `PickupStepIndicator.kt`).
- [x] Etapa 3 (Sucesso) do Levantar (`SuccessStep.kt`).
- [x] `PedidoDetailScreen.kt` autónomo, aberto a partir do Sucesso (e pronto para Meus pedidos/Repasses).
- [x] Tela Meus pedidos (lista com filtros + detalhe do pedido + detalhe do equipamento).
- [x] Etiqueta de estado à direita no cartão, sino de notificações no cabeçalho e centro de notificações.
- [x] Detalhe do pedido com mais informação (cartão único) e dois botões fixos em baixo.
- [x] Formulário “Reportar problema” extraído para `ReportarProblemaSheet` e reutilizado no detalhe do pedido (com escolha de equipamento).
- [ ] Tela Repasses e ajudas.
- [ ] Capturas/wireframe para Secção 2.
- [ ] Nomes/números/GitHub dos membros do grupo.
