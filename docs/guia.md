CONTEXTO — GesKitInfo (para a IA das páginas de Técnico)
1. O projeto
- GesKitInfo: app Android em Kotlin + Jetpack Compose (Material 3), módulo único :app.
- Estamos na TAREFA #2: apenas GUI + navegação. Só UI/mock — dados hardcoded em data/mock/MockData.kt, sem backend/API/rede, sem autenticação real, sem persistência (Room/BD), sem leitura real de QR (CameraX só mostra preview; QR visual é mock; código manual de 8 dígitos).
- Não inventes lógica de negócio/validações. O login nem valida campos: escolhe-se Solicitante/Técnico e toca-se Entrar.
- Tema forçado em modo claro (GesKitInfoTheme(darkTheme=false, dynamicColor=false)), fundo branco, azul primário do tema. Não uses cores do sistema/dark mode.
2. Git
- Branch de trabalho: Dario (repositório github.com/DARIONZITA/GesKitInfo.git), já com push até ao commit ed33efc.
- Atenção: existe uma alteração não commitada em ui/login/LoginViewModel.kt (login sem preencher campos) — verifica com git status antes de mexer, e não faças commit de ficheiros de outras sessões sem confirmar.
- Só fazes commit/push quando eu pedir. Componentes por funcionalidade; não toques nas funcionalidades do solicitante já concluídas, nem no fluxo Devolver (ui/returns/ReturnScreen.kt), que está em curso noutra sessão — só reutiliza por chamada/callback.
3. Estrutura atual (solicitante — não refazer, só reutilizar)
Login → main (Solicitante) / tecnico (Técnico), em MainActivity.kt, com toast “Sessão iniciada como Solicitante./Técnico.” no overlay global (ToastOverlay).
Área do solicitante, completa em UI/mock:
- Meus pedidos: lista com filtros, detalhe do pedido, detalhe do equipamento, centro de notificações. No detalhe: “Pedir ajuda para devolver”, “Repassar” e “Devolver” só se PENDENTE.
- Levantar: 3 etapas (Ler código/Scan → Rever → Sucesso) em MVVM (PickupViewModel/PickupUiState), preview CameraX, permissão de câmara, código manual 0000 0000, reportar problema (bottom sheet reutilizável).
- Repasses e ajudas: subaba Ajudas completa (pedir ajuda online/pesquisa e por perto/QR, confirmação, enviado, rever/aceitar/recusar, ajuda ativa “Ajuda a {nome}”, “Não consegui devolver” = devolver ao solicitante com motivo → QR/espera → solicitante confirma/recusa → pedido continua PENDENTE) e subaba Repasses (F5) replicada com diferenças: responsabilidade passa ao novo solicitante (passante → novo solicitante), etiqueta REPASSADO (#4A6FA5/#E6EDF6), sem lilás/“COM AJUDADOR”, “Confirmar levantamento”, sem saídas de ajudador.
- Perfil: dados mock + terminar sessão com modal de confirmação.
Técnico — estado atual: existe apenas a shell ui/main/TecnicoMainScreen.kt (bottom nav: Pedidos, Levantar, Repasses/Ajuda, Perfil) que provisoriamente mostra os ecrãs do solicitante como placeholder. A tua tarefa é substituir uma página de cada vez por páginas de técnico, mantendo a shell.
4. Convenções a seguir nas páginas de técnico
- Onde pôr o código: novo pacote ui/tecnico/ (ecrãs) — não misturar com ui/requests nem ui/pickup do solicitante. Liga cada ecrã no when correspondente do TecnicoMainScreen.
- MVVM (padrão do projeto): XxxUiState (data class) + XxxViewModel com StateFlow, UI observa com collectAsStateWithLifecycle(); câmara/permissões Android ficam na UI (rememberLauncherForActivityResult) e reportam ao ViewModel. Para mock simples, estado local com remember é aceitável (como em Ajudas/Repasses).
- Mock: usa e, se necessário, estende MockData (pedidos, equipamentos, colegas, notificacoes; utilizadora demo = Ana Domingos; local de devolução = LOCAL_DEVOLUCAO = “Balcão do DTI · Edifício A, piso 0”). Não cries backend nem modelos de servidor.
- Componentes reutilizáveis existentes (não dupliques):
- ui/pickup/QrCodeEntrySection.kt — secção câmara + código manual (Levantar, offline).
- ui/equipment/EquipmentDetailScreen.kt, ReportarProblemaSheet.kt, InfoLinha, iconForEquipamento.
- ui/requests/PedidoDetailScreen.kt, PedidoStatusTag.kt, CadeiaResponsabilidade.kt.
- ui/help/HelpComponents.kt (HelpHeader, avatares), ui/utls/ (QrCodeMock, SuccessHero, diálogos ConfirmarAcaoDialog/ConfirmarSaidaDialog, PermissionRequestScreen, ToastHelper).
- Toast: mostrarToast(contexto, "…") de ui/utls/ToastHelper.kt — já tem ícone de visto e overlay global; dispara só em callbacks de conclusão.
- Cor/estilo: lilás/roxo (AjudaPurple*) é só da Ajuda; Repasse usa azul #4A6FA5/#E6EDF6. Páginas do técnico devem seguir o azul primário/neutros, cartões brancos com borda Divider, cantos 10-12dp, títulos em maiúsculas cinzentas por secção.
- Páginas com teclado: Modifier.imePadding() na Column raiz.
- Voltar: páginas internas são estado (não rotas) — usa BackHandler para voltar à página anterior/primeira tab; nunca deixar o gesto de voltar sair da app.
- Registos/timeline: cada passo mostra “Registado por {quem} · {quando} · {modo/onde}ginas.
6. Como deves trabalhar
1. Pergunta-me qual é a primeira página do técnico e o layout/protótipo dela antes de codificar — não inventes fluxos.
2. Implementa uma página de cada vez, liga-a na shell do técnico e compila: .\gradlew.bat :app:compileDebugKotlin tem de ficar verde a cada passo.
3. Responde em português, curto e factual; só mexes nos ficheiros da página pedida + mock mínimo necessário.