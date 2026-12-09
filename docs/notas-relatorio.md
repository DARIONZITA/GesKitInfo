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
| Registar pedido de empréstimo | Parcialmente | Aba “Novo pedido” do técnico (UI/mock): leitura de etiquetas QR dos equipamentos com CameraX (ou introdução manual por código), lista de equipamentos lidos com detalhe/remoção (`EquipmentDetailScreen`), ecrã com QR/código do pedido a aguardar levantamento (com retroceder, cancelar ou levantar em nome próprio) e comprovativo de levantamento; sem leitura QR real nem backend. |
| Levantar equipamento(s) | Parcialmente | Etapas 1 (Ler código) e 2 (Rever pedido) implementadas em UI/mock: permissão de câmara, preview real (CameraX, sem leitura QR), código manual, resumo do pedido, lista de equipamentos com ícone por tipo (e etiqueta “Problema reportado”), detalhe do equipamento com ícone grande + categoria/série/estado/observações e formulário de reporte de problema igual ao protótipo (grelha 2 colunas de tipos, descrição 300 car., validações). Etapa 3 (Sucesso) implementada (comprovativo com pedido, datas, local e técnico; banner de cuidados; convite a ativar lembretes e botão “Ver o meu pedido”, que abre o detalhe do pedido). |
| Receber devolução (técnico) | Parcialmente | Aba “Receber” do técnico (UI/mock): leitura simulada com preview CameraX e código manual de 8 dígitos (`QrCodeEntrySection`), conferência de equipamentos com reporte de avaria (`EquipmentDetailScreen`), indicação de entrega por ajudador em nome do solicitante e confirmação/sucesso. |
| Devolver equipamento(s) | Parcialmente | Ecrã “Devolver equipamentos” (UI/mock) aberto pelo botão “Devolver” de um pedido pendente: instrução “Mostre este código ao técnico”, local de devolução, código QR mock gerado a partir do nº do pedido, número do pedido, indicador verde “A aguardar leitura pelo técnico…”, cartão “Leve consigo (n)” com ícone e nome de cada equipamento e nota de brilho/responsável atual. Após a leitura simulada (7 s), passa ao estado “Devolução concluída” (herói verde + Pedido/Devolvido em/Recebido por/Equipamentos); sem lógica real de leitura nem alteração do estado do pedido. |
| Lembrete de devolução | Não implementada | Apenas previsto no protótipo (UI futura). |
| Listar pedidos | Parcialmente | Aba “Meus pedidos” (solicitante) e aba “Pedidos” (técnico) com dados mock: filtros por estado, pesquisa no técnico, cartões por pedido e abertura do detalhe; sem paginação/servidor. |
| Ver detalhes de pedido | Parcialmente | Detalhe do pedido (UI/mock) reutilizável (`PedidoDetailScreen`), usado pelo solicitante e pelo técnico (com ações de cancelar/ver QR, confirmar devolução ou arquivar, além da nota de ajuda quando devolvido por ajudador). |
| Centro de notificações | Parcialmente | Ecrã “Notificações” (UI/mock) aberto pelo sino do cabeçalho de Meus pedidos, com lista de avisos mock (lembrete e devolução em atraso, com destaque para os urgentes) e estado vazio. |
| Registar local | Parcialmente | Ecrã “Registar local” na aba Locais do técnico (UI/mock): nome do local, alternância entre GPS (botão localização atual mock, latitude/longitude e raio) e WiFi/Beacon (introdução manual de SSID, chips de redes detetadas e lista de redes do local); sem GPS/Wi‑Fi real nem persistência. |
| Listar locais | Parcialmente | Aba “Locais” do técnico (UI/mock): pesquisa em formato pill, legenda de locais partilhados, lista de locais GPS e WiFi/Beacon com emblema `★ DTI` e FAB `+` para novo registo. |
| Ver detalhes de local | Parcialmente | Ecrã “Detalhe do local” (UI/mock): título, badges de tipo (`GPS`/`WiFi / Beacon`) e `★ LOCAL DO DTI`, caixa de aviso âmbar para o local do DTI, mapa esquemático claro com pino e círculo de raio, metadados e ação destrutiva “Excluir local” com diálogo de confirmação. |
| Repasse de pedido em modo offline | Não implementada | Pendente (separador “Repasses” da aba ainda é placeholder). |
| Repasse de pedido em modo online | Não implementada | Pendente. |
| Ajuda para devolver (pedir/aceitar) | Parcialmente | Aba “Ajudas” da página Repasses e ajudas (UI/mock): lista de ajudas (para responder, em curso, o que fazer e concluídas), “Rever pedido de ajuda” (detalhe do pedido do colega com prazo/local/equipamentos e ações Recusar/Aceitar) e “Pedir ajuda para devolver” (escolha do pedido e do colega, envio e estado “a aguardar confirmação”); sem lógica real nem alteração do estado do pedido. |

> Ajustar esta tabela conforme o que for implementado até à entrega.

## Secção 2 - Desenho da Interface Móvel
### Notas para escrever
- Protótipo de referência: `App GesKitInfo` (Figma/React prototype fornecido) — usado para definir fluxos e ecrãs do solicitante.
- Navegação implementada (solicitante):
  - `Login` -> (Entrar) -> `Main` (bottom navigation) com 4 abas: **Meus pedidos | Levantar | Repasses e ajudas | Perfil**.
  - `Login` -> `Registo` -> voltar.
  - `Perfil` -> “Terminar sessão” -> `Login`.
- Navegação implementada (técnico):
  - `Login` -> (Técnico -> Entrar) -> `TecnicoMainScreen` (bottom navigation) com 5 abas: **Novo pedido | Receber | Pedidos | Locais | Perfil**.
  - **Novo pedido**: barra de localização DTI, leitura de etiquetas QR dos equipamentos (CameraX + simulação por toque + código manual), lista `EQUIPAMENTOS LIDOS` com detalhe (`EquipmentDetailScreen`) e remoção, registo com QR/código a aguardar levantamento (retroceder, cancelar ou levantar em nome próprio) e comprovativo final.
  - **Receber**: fluxo em 3 etapas (`Ler código` com CameraX/código manual `QrCodeEntrySection` → `Conferir` equipamentos com reporte de avaria via `EquipmentDetailScreen` e destaque de ajudador → `Concluído` com `SuccessHero` e acesso ao detalhe do pedido).
  - **Pedidos**: lista pesquisável e filtrável de pedidos geridos pelo técnico, detalhe reutilizando `PedidoDetailScreen` com ações do técnico (ver QR / cancelar, confirmar devolução, arquivar).
  - **Locais**: lista pesquisável com badge `★ DTI` e FAB `+`, ecrã `Registar local` (alternância GPS e WiFi/Beacon com SSIDs e chips detetados) e `Detalhe do local` (aviso âmbar para local do DTI, mapa esquemático com pino/raio, metadados e exclusão com confirmação).
  - **Perfil (Técnico)**: reutiliza `ProfileScreen` com dados de Mário Kiala (DTI), avatar `MK`, badge `TÉCNICO DO DTI`, permissões `Câmara` e `Localização` (`Permitida`/`Recusada`) e `Terminar sessão`.
- Fluxo “Levantar equipamentos” (protótipo, 3 etapas): 
  1. **Ler código** (scan QR / código manual) — implementada (UI/mock).
  2. **Rever pedido** (confirmar equipamentos/responsabilidade) — implementada (UI/mock).
     3. **Concluído/Sucesso** (comprovativo/resumo) — implementado.
- Ecrãs implementados até ao momento: Login, Registo, Main com bottom nav, Perfil, Meus pedidos (lista + detalhe do pedido + detalhe do equipamento + centro de notificações), Levantar (etapas Ler código, Rever pedido, Detalhe do equipamento e Sucesso), Devolver equipamentos (código QR + confirmação), Repasses e ajudas (aba Ajudas: lista, pedido de ajuda em 2 passos, estado enviado, revisão do pedido recebido e confirmação) e placeholder do separador Repasses.
- Repasses e ajudas — **aba Ajudas**: texto introdutório (o colega devolve ao DTI por si, mas a responsabilidade continua do solicitante), secção “Para responder” com cartão roxo “Pedido de ajuda” e ação “Rever pedido de ajuda”, “Em curso” com linhas “Está a ajudar …” e “… está a ajudá-lo(a)” (etiquetas roxas e seta), botão “Pedir ajuda para devolver” e secção “Concluídas” com estado vazio.
- Ajudas — **Rever pedido de ajuda**: cabeçalho com voltar, aviso roxo, cartão do solicitante (avatar com iniciais, nome e departamento) e texto “Pede-lhe ajuda para devolver n equipamentos”, cartão com Pedido (número em destaque), prazo de devolução (com “em atraso” quando aplicável) e local de devolução, secção “Confira os equipamentos (n)” com ícone por tipo e rodapé com aviso roxo + “Recusar” (outlined vermelho) e “Aceitar ajuda”. Ao aceitar surge “Ajuda aceite” com herói verde, cartão Pedido/Solicitante/Devolver até/Local e “Fechar”; recusar volta à lista.
- Ajudas — **Pedir ajuda para devolver**: cabeçalho com voltar, aviso roxo e duas secções de escolha — pedido (número + resumo dos equipamentos, com radio button) e colega (avatar, nome e departamento) — com rodapé “Enviar pedido de ajuda” (desativado até às duas escolhas). Depois do envio, o ecrã “Pedido de ajuda enviado” mostra ícone de ampulheta, “A aguardar confirmação de …”, texto de espera e cartão Pedido/Colega/Equipamentos/Devolver até/Local, com “Fechar”.
- Meus pedidos — **lista**: cabeçalho “Meus pedidos” com contagem e botão de notificações (sino com selo vermelho de contagem) que abre o centro de notificações; linha de filtros em chips (Todos, A aguardar, Pendentes, Em atraso, Devolvidos, Arquivados) com scroll horizontal e cartões com código do pedido, etiqueta de estado à direita (A aguardar/Pendente/Atrasada/Repassado/Devolvido/Arquivado/Cancelado), resumo dos equipamentos e data (devolução ou levantamento) com seta de navegação; cartões em atraso com contorno vermelho. Estado vazio com ícone e mensagem quando o filtro não tem pedidos. Tocar num cartão abre o detalhe do pedido.
- Levantar — **Rever pedido**: cartão com Pedido/Técnico/Registado em; cada equipamento aparece em linha com ícone (computador/projector/cabo/acessório) + código e nº de série, seta de navegação para o detalhe e etiqueta “Problema reportado” quando aplicável; aviso de responsabilidade ao confirmar.
- Levantar — **Detalhe do equipamento**: ícone grande da categoria no topo, nome e código, aviso do problema (tipo + descrição + autor/hora) e cartão de informação com ícones (Categoria, Número de série, Estado, Observações).
- Meus pedidos — **Detalhe do pedido**: igual ao protótipo — cartão “Pedido” com número grande e etiqueta de estado à direita; banner vermelho de devolução em atraso e banner azul de repasse (“Repassou estes equipamentos. O responsável atual é …”); cartão de informação com Registado em, Técnico que registou, Levantado em (com autor), Responsável atual (pendentes), Equipamentos, Prazo de devolução (com “(em atraso)”), Local de devolução, Devolvido em, Recebido por, Cancelado em e Observações; secção “Equipamentos” (tocar abre o detalhe do equipamento); secção “Cadeia de responsabilidade” em pedidos repassados (levantamento e repasse com data) e barra fixa com “Repassar” + “Devolver” nos pendentes.
- **Reportar problema** (bottom sheet reutilizável, `ReportarProblemaSheet`): igual ao protótipo — tipos em grelha de 2 colunas com radio buttons (Dano físico, Não liga, Ecrã danificado, Bateria fraca, Peça ou acessório em falta, Outro), campo “Descrição” multilinha com contador 0/300, mensagens de validação (“Escolha o tipo de problema.”, “Descreva o problema (mínimo de 10 caracteres).”), botão “Enviar reporte” com ícone e “Cancelar” como ação de texto.
- Comportamentos não explicitados na especificação (exemplos a confirmar): tema claro forçado para consistência visual; permissão da câmara pedida na UI; preview de câmara real sem leitura QR (mock de leitura por código manual).

### Wireframe / atividade (a incluir no relatório)
- **(TODO)** Inserir wireframe/diagrama de navegação das atividades/ecrãs.

## Secção 3.4 - Outros Recursos de Projecto relevantes
- **Dados mock**: `app/src/main/java/ao/co/isptec/aplm/geskitinfo/data/mock/MockData.kt` com dados codificados (utilizador, técnico, pedidos, equipamentos, colegas, solicitantes, locais GPS/Wi‑Fi, redes detetadas e notificações) para simular servidor.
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
- `MainScreen` com `Scaffold` + `NavigationBar` (bottom nav) para as 4 abas do solicitante; `TecnicoMainScreen` com `NavigationBar` de 5 abas para o técnico (**Novo pedido**, **Receber**, **Pedidos**, **Locais**, **Perfil**).
- Páginas do técnico em `ui/tecnico/`: `TecnicoNovoPedidoScreen`, `TecnicoReceberScreen` (reutilizando `QrCodeEntrySection` com CameraX, `StepIndicator`, `EquipmentDetailScreen`, `SuccessHero` e `PedidoDetailScreen`), `TecnicoPedidosScreen`/`TecnicoPedidosViewModel` (reutilizando `PedidoCard`, `PedidosFiltroRow`, `PedidoDetailScreen` e `EquipmentDetailScreen`), `LocaisScreen`/`RegistarLocalScreen`/`LocalDetailScreen`/`LocaisViewModel`, `TecnicoProfileScreen` (reutilizando `ProfileScreen`) e `TecnicoComponents`.
- Ecrãs Compose: `LoginScreen`, `SignupScreen`, `RequestsScreen`, `PickupScreen`, `ReturnScreen`, `TransfersScreen`, `ProfileScreen`.
- `EquipmentDetailScreen` (`ui/equipment/`) é um ecrã autónomo e reutilizável de detalhe do equipamento (ícone, identificação, aviso de problema e bottom sheet “Reportar problema”), para poder ser aberto a partir de qualquer fluxo (Levantar, Meus pedidos, Repasses). Recebe `nome`, `equipamento` (dados mock, opcional), `problemaReportado` e callbacks `onBack`/`onReportar`.
- `ReportarProblemaSheet` (`ui/equipment/ReportarProblemaSheet.kt`) é o formulário de reporte extraído para um composable próprio: tipos em grelha de 2 colunas, descrição com contador/validações e envio. Recebe a lista de `equipamentos` (mostra um seletor quando há mais do que um), `onDismiss` e `onReportar(equipamento, tipo, descrição)`. É usado pelo detalhe do equipamento e pelo detalhe do pedido, ficando pronto para os Repasses.
- Aba **Meus pedidos** dividida em `ui/requests/`: `RequestsScreen.kt` (orquestra lista/detalhe/detalhe do equipamento), `PedidosList.kt` (linha de filtros, `PedidoCard` e estado vazio), `PedidoStatusTag.kt` (etiqueta de estado e `formatPedidoCodigo` partilhados) e `RequestsUiState.kt`/`RequestsViewModel.kt`.
- `PedidoDetailScreen` (`ui/requests/`) é o ecrã autónomo de detalhe do pedido: cartão único com código + etiqueta de estado (A aguardar/Pendente/Atrasada/Repassado/Devolvido/Arquivado/Cancelado) e as linhas de registo/técnico/levantamento/responsável atual/nº de equipamentos/prazo/local de devolução/devolvido em/recebido por/cancelado em/observações, banners de atraso e repasse, lista de equipamentos (com etiqueta de problema e navegação para o detalhe) e secção “Cadeia de responsabilidade” nos repassados. Barra fixa em baixo apenas para pedidos pendentes, com “Repassar” e “Devolver”, ambos com confirmação antes de avançar. Recebe `pedido`, `onBack`, `problemasReportados`, `onEquipamentoClick`, `onRepassar` e `onDevolver`; o reporte de problema faz-se no detalhe de cada equipamento, como no protótipo.
- `CadeiaResponsabilidade` (`ui/requests/CadeiaResponsabilidade.kt`) desenha a linha temporal de custódia do pedido (levantamento e repasse, com autor, departamento, via e data), usada no detalhe dos pedidos repassados. Os dados vêm de `MockData.pedidos` (`responsavel`, `responsavelDepartamento`, `repassadoEm`).
- `NotificationsScreen` (`ui/notifications/`) é o centro de notificações (UI/mock): cabeçalho “Notificações” com contagem, cartões com ícone (aviso para urgentes) e estado vazio; aberto pelo sino do cabeçalho de Meus pedidos.
- Fluxo **Ajudas** em `ui/help/`: `HelpUiState.kt`/`HelpViewModel.kt` (navegação entre lista, pedido de ajuda, enviado, recebido e aceite), `HelpComponents.kt` (cabeçalho, avatar com iniciais e título de secção partilhados), `PedirAjudaScreen.kt` (escolha de pedido + colega), `PedidoAjudaEnviadoScreen.kt` (espera de confirmação), `AjudaRecebidaScreen.kt` (“Rever pedido de ajuda” com Recusar/Aceitar) e `AjudaAceiteScreen.kt` (confirmação). A lista da aba continua em `TransfersScreen.kt`, que também orquestra os ecrãs de ajuda.
- Fluxo **Devolver** em `ui/returns/`: `ReturnScreen.kt` (cabeçalho, escolha do estado e rodapé), `ReturnCodeContent.kt` (QR, número, “Leve consigo” e nota de brilho), `ReturnSuccessContent.kt` (confirmação), `ReturnComponents.kt` (`LiveDot` pulsante) e `ReturnUiState.kt`/`ReturnViewModel.kt` (confirmação simulada + data/hora da devolução). O ecrã recebe `pedido` e `onFechar`; é aberto pelo `PedidoDetailScreen` (callback `onDevolver`) a partir de Meus pedidos.
- Componentes partilhados em `ui/utls/`: `QrCodeMock` (QR apenas visual, determinístico, para o ecrã de devolução), `SuccessHero` (herói de conclusão extraído do Sucesso do Levantar e reutilizado na devolução), `ConfirmarAcaoDialog` (modal genérico de confirmação, com variante destrutiva) e `ConfirmarSaidaDialog` (saída de um ecrã com algo em processo, assente no anterior).
- Confirmações em momentos importantes: “Confirmar levantamento” e “Cancelar levantamento” em Rever pedido (`ReviewStep`), “Aceitar ajuda” em Rever pedido de ajuda (`AjudaRecebidaScreen`), “Enviar pedido de ajuda” em Pedir ajuda para devolver (`PedirAjudaScreen`), “Repassar equipamentos” e “Iniciar devolução” no detalhe do pedido (`PedidoDetailScreen`), e saída confirmada na devolução a aguardar leitura e no pedido de ajuda a aguardar confirmação. Na aba Repasses/Ajudas (`TransfersScreen`), confirmam também “Enviar pedido de ajuda” (com colega e nº de equipamentos), “Ligar” a ajuda offline (WiFi Direct) e a saída do ecrã “Pedido enviado” enquanto se aguarda resposta; o fluxo “Devolver ao DTI”/“Não consegui devolver” (`HelpReturnScreens`) já confirma cada ação antes de a registar.
- Componentes partilhados de equipamento em `ui/equipment/EquipamentoComponents.kt`: `iconForEquipamento()`, `ProblemTag` e `InfoLinha` (usados pela lista do Levantar e pelo detalhe).
- Fluxo Levantar organizado por fase em `ui/pickup/`: `PickupScreen.kt` (só orquestra passos e permissão de câmara), `ScanStep.kt` (etapa Ler código + preview CameraX e caixas de câmara), `ReviewStep.kt` (etapa Rever pedido), `SuccessStep.kt` (etapa Concluído, com `SuccessHero` e banner de cuidados), `PickupStepIndicator.kt` (indicador de passos partilhado) e `PickupFormat.kt` (`formatPedidoId`), além de `PickupUiState.kt`/`PickupViewModel.kt`.
- Levantar — **Sucesso**: cabeçalho com fechar e “Levantamento concluído”, indicador no passo 3, herói verde com “Levantamento confirmado” e texto do número de equipamentos, cartão com Pedido/Levantado em/Devolver até/Local de devolução/Técnico, banner azul “Cuidados com os equipamentos”, cartão “Quer um lembrete antes do prazo?” (só UI) e botão fixo “Ver o meu pedido”, que abre o `PedidoDetailScreen`. `MockData.LOCAL_DEVOLUCAO` guarda o local de entrega.
- Levantar — **Detalhe do pedido**: aberto a partir do Sucesso (“Ver o meu pedido”); o voltar regressa ao Sucesso e cada equipamento abre o detalhe reutilizável, cujo voltar regressa ao pedido (o passo de origem é guardado em `PickupUiState.equipamentoVoltaPara`).
- Devolver — **Devolver equipamentos** (`ui/returns/`): cabeçalho branco com × e título, bloco central “Mostre este código ao técnico” + local (`Balcão do DTI · Edifício A, piso 0`), cartão branco com borda e QR mock (29×29 módulos com marcadores de posição/sincronização, gerado deterministicamente a partir do pedido), rótulo “Número do pedido” e número grande (ex.: 7192-0463), ponto verde pulsante “A aguardar leitura pelo técnico…”, cartão “Leve consigo (n)” com ícone/nome dos equipamentos, nota com ícone de brilho (“O brilho do ecrã foi aumentado… Responsável actual: …”) e rodapé fixo com “Fechar” outlined. Após a leitura simulada surge “Devolução concluída” (herói verde, cartão Pedido/Devolvido em/Recebido por/Equipamentos e “Fechar” sólido), como no protótipo.

### Estado / MVVM
- `LoginViewModel` + `LoginUiState` (estado do formulário de login).
- `PickupViewModel` + `PickupUiState` (passo do fluxo, código, permissão da câmara, pedido carregado, equipamento em detalhe e problemas reportados).
- `RequestsViewModel` + `RequestsUiState` (filtro selecionado, pedido em detalhe, equipamento em detalhe, problemas reportados, abertura do centro de notificações e pedido em devolução); a lista é derivada de `MockData.pedidos` pelo filtro (`PedidosFiltro`).
- `ReturnViewModel` + `ReturnUiState` (devolução confirmada e data/hora), com a leitura do técnico simulada após alguns segundos; o ecrã de devolução é mostrado por `RequestsScreen` quando há `pedidoEmDevolucao`.
- `HelpViewModel` + `HelpUiState` (ecrã atual da aba Ajudas), com `pedidosParaAjuda()` a filtrar os pedidos pendentes/não repassados de `MockData` e `MockData.ajudaRecebida` como pedido de ajuda recebido de um colega.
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
- “Meus pedidos” lista apenas dados mock, sem pesquisa, ordenação ou paginação; o botão “Repassar” do detalhe é apenas UI e a devolução tem ecrã próprio mas simulado (não altera o estado do pedido nem há leitura real do QR).
- Centro de notificações apenas apresenta avisos mock; não há notificações push nem leitura/estado “lida”.
- Aba “Repasses e ajudas”: o separador **Repasses** continua placeholder; o separador **Ajudas** tem apenas UI/mock (pedir e aceitar ajuda não alteram o estado do pedido nem têm servidor/notificações reais).
- Não há persistência (Room/BD local) nem lógica de negócio/validações completas.
- Sem integração beacon/GPS/Wi‑Fi Direct para repasse offline/online, nem GPS/scan Wi‑Fi/mapa real nos ecrãs do técnico (`Locais`, `Novo pedido`, `Receber`).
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
- [x] Detalhe do pedido alinhado com o protótipo: cartão com registo/levantamento/responsável atual/recibo/cancelamento, banners, cadeia de responsabilidade e botões “Repassar” + “Devolver” nos pendentes.
- [x] Formulário “Reportar problema” extraído para `ReportarProblemaSheet` (reutilizável; usado no detalhe do equipamento).
- [x] Tela Devolver equipamentos (`ui/returns/`): QR mock, “Leve consigo”, nota de brilho e estado “Devolução concluída” (ligada ao botão “Devolver” do detalhe do pedido).
- [x] Aba Ajudas: lista, “Rever pedido de ajuda” (aceitar/recusar) e “Pedir ajuda para devolver” (escolha de pedido/colega + estado enviado).
- [x] Tela “Ajuda a {nome}” (ajuda aceite/em curso): emblemas A AJUDAR/NORMAL, aviso de responsabilidade, metadados (solicitante/pedido/prazo/local), lista de equipamentos clicável (detalhe reutilizável) e linha do tempo de acompanhamento; o botão “Devolver ao DTI” abre apenas a devolução ao DTI, sem opção de devolver ao solicitante.
- [x] Fluxo “Não consegui devolver” = devolver ao solicitante: (1) motivo (seletor + descrição opcional) e modo Online (notificação ao solicitante) ou Offline (WiFi Direct), (2) QR + código de retorno em estado “A aguardar solicitante” (Online: notificação enviada; Offline: banner de modo offline e sincronização posterior), (3) solicitante (perspetiva simulada) confere a lista, pode reportar problema por item e confirma/recusa a recepção, (4) conclusões dos dois lados; o pedido continua PENDENTE, a ajuda sai de “Em curso” e a linha do tempo regista cada passo (quem/quando/modo).
- [x] Secção QR/código modularizada (`QrCodeEntrySection`: interruptor de câmara, preview CameraX, estados sem permissão/desligada e introdução manual de 8 dígitos), reutilizada no Levantar, na ajuda offline e na devolução ao solicitante.
- [x] Opção “Ajudar offline” na aba Ajudas (QR/manual + WiFi Direct) ligando à tela “Pedido de ajuda” (aceitar/recusar).
- [x] `imePadding` nas páginas com campo de código (Scan, ajuda offline, devolução ao solicitante) para o teclado não tapar o campo.
- [x] Toasts Compose de confirmação (ícone de visto): login (“Sessão iniciada como Solicitante.”), terminar sessão, enviar/aceitar/recusar ajuda, ligar offline, concluir devoluções de ajuda e reportar problema.
- [x] Navegação de retorno (gesto/botão voltar) corrigida nas páginas internas e nas abas (não sai da app).
- [x] Separador Repasses (repasse online/offline): réplica das páginas de Ajuda em `ui/repasses/` com responsabilidade transferida ao novo solicitante (passante/receptor), etiqueta REPASSADO (#4A6FA5/#E6EDF6) quando o receptor confirma e ARQUIVADO após devolução, sem “COM AJUDADOR”/lilás; “Repassar” desativado apenas com repasse pendente; textos “Repassar”/“Confirmar levantamento”; receptor vê Devolver/Repassar após confirmar; sem saídas de ajudador no repasse; técnico vê o receptor como solicitante (“Repassado por [Passante]”); timeline repassado→confirmado→devolvido com “Registado” (quem/quando/modo) e cadeia de responsabilidade; cancelamento por ambos até à confirmação do levantamento. Estado apenas mock em sessão (+ exemplo REPASSADO em Meus pedidos).
- [x] Páginas do Técnico (`TecnicoMainScreen` + `ui/tecnico/`): barra inferior com 5 abas (**Novo pedido**, **Receber**, **Pedidos**, **Locais**, **Perfil**); **Novo pedido** com leitura QR dos equipamentos (CameraX + código manual), lista com detalhe/remoção, QR do pedido a aguardar levantamento (retroceder/cancelar/levantar em meu nome) e comprovativo; **Receber** reutilizando CameraX (`QrCodeEntrySection`), `EquipmentDetailScreen` e `SuccessHero`; **Pedidos** reutilizando lista/filtros e `PedidoDetailScreen` com ações do técnico; **Locais** com pesquisa, `★ DTI`, `Registar local` (GPS + WiFi/Beacon) e `Detalhe do local` (aviso, mapa esquemático, exclusão); **Perfil** reutilizando `ProfileScreen` para Mário Kiala (`TÉCNICO DO DTI`, Câmara e Localização).
- [ ] Separador Repasses: estado dinâmico partilhado Transfers↔Meus pedidos (hoje só sessão/mock).
- [ ] Capturas/wireframe para Secção 2.
- [ ] Nomes/números/GitHub dos membros do grupo.
