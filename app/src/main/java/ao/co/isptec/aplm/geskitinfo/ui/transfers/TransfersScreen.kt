package ao.co.isptec.aplm.geskitinfo.ui.transfers

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import ao.co.isptec.aplm.geskitinfo.data.mock.ColegaMock
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.data.mock.PedidoMock
import ao.co.isptec.aplm.geskitinfo.ui.equipment.iconForEquipamento
import ao.co.isptec.aplm.geskitinfo.ui.utls.ConfirmarAcaoDialog
import ao.co.isptec.aplm.geskitinfo.ui.utls.ConfirmarSaidaDialog
import ao.co.isptec.aplm.geskitinfo.ui.help.AjudaRecebidaScreen
import ao.co.isptec.aplm.geskitinfo.ui.help.HelpActiveScreen
import ao.co.isptec.aplm.geskitinfo.ui.help.HelpReceiveBackScreen
import ao.co.isptec.aplm.geskitinfo.ui.help.HelpReceiveQrScreen
import ao.co.isptec.aplm.geskitinfo.ui.repasses.ConfirmarRepasseScreen
import ao.co.isptec.aplm.geskitinfo.ui.repasses.RepasseAguardarScreen
import ao.co.isptec.aplm.geskitinfo.ui.repasses.RepasseAtivoScreen
import ao.co.isptec.aplm.geskitinfo.ui.repasses.RepasseEscolherColegaScreen
import ao.co.isptec.aplm.geskitinfo.ui.repasses.RepasseRecebidoScreen
import ao.co.isptec.aplm.geskitinfo.ui.repasses.ReceberRepasseOfflineScreen
import ao.co.isptec.aplm.geskitinfo.ui.pickup.QrCodeEntrySection
import ao.co.isptec.aplm.geskitinfo.ui.pickup.formatarCodigo8
import ao.co.isptec.aplm.geskitinfo.ui.utls.PermissionRequestScreen
import ao.co.isptec.aplm.geskitinfo.ui.utls.PermissionType
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary
import ao.co.isptec.aplm.geskitinfo.ui.utls.mostrarToast

private enum class TransferTab(val label: String) {
    REPASSES("Repasses"),
    AJUDAS("Ajudas")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransfersScreen() {
    val contexto = LocalContext.current
    var tab by remember { mutableStateOf(TransferTab.AJUDAS) }
    var showPedidoPicker by remember { mutableStateOf(false) }
    var helpPedidoSelecionado by remember { mutableStateOf<PedidoMock?>(null) }
    var helpColegaSelecionado by remember { mutableStateOf<ColegaHelpUi?>(null) }
    var helpSent by remember { mutableStateOf(false) }
    var showAjudaRecebida by remember { mutableStateOf(false) }
    var showAjudaOffline by remember { mutableStateOf(false) }
    var helpAccepted by remember { mutableStateOf(false) }
    var ajudaDevolvidaAoSolicitante by remember { mutableStateOf(false) }
    var devolucaoPendente by remember { mutableStateOf(false) }
    var showReceberQr by remember { mutableStateOf(false) }
    var showReceberLista by remember { mutableStateOf(false) }
    var receberOnline by remember { mutableStateOf(true) }

    val pedidosElegiveis = remember {
        MockData.pedidos.filter { it.status == "PENDENTE" }
    }

    BackHandler(enabled = helpSent) {
        helpSent = false
        helpColegaSelecionado = null
        helpPedidoSelecionado = null
    }
    BackHandler(enabled = helpColegaSelecionado != null && !helpSent) {
        helpColegaSelecionado = null
    }
    BackHandler(enabled = helpPedidoSelecionado != null && helpColegaSelecionado == null) {
        helpPedidoSelecionado = null
    }
    BackHandler(enabled = showAjudaRecebida) {
        showAjudaRecebida = false
    }
    BackHandler(enabled = showAjudaOffline) {
        showAjudaOffline = false
    }
    BackHandler(enabled = helpAccepted) {
        helpAccepted = false
    }
    BackHandler(enabled = showReceberLista) {
        showReceberLista = false
    }
    BackHandler(enabled = showReceberQr) {
        showReceberQr = false
    }

    if (showReceberLista) {
        HelpReceiveBackScreen(
            ajuda = MockData.ajudaRecebida,
            modoOnline = receberOnline,
            onBack = { showReceberLista = false },
            onConcluir = {
                showReceberLista = false
                devolucaoPendente = false
                ajudaDevolvidaAoSolicitante = true
            }
        )
        return
    }

    if (showReceberQr) {
        HelpReceiveQrScreen(
            ajuda = MockData.ajudaRecebida,
            onBack = { showReceberQr = false },
            onContinuar = {
                showReceberQr = false
                receberOnline = false
                showReceberLista = true
            }
        )
        return
    }

    if (helpAccepted) {
        HelpActiveScreen(
            ajuda = MockData.ajudaRecebida,
            onVoltar = { helpAccepted = false },
            onNaoConsegui = { ajudaDevolvidaAoSolicitante = true },
            onDevolucaoSolicitanteIniciada = { devolucaoPendente = true }
        )
        return
    }

    if (showAjudaOffline) {
        DarAjudaOfflineScreen(
            onBack = { showAjudaOffline = false },
            onLigar = {
                mostrarToast(contexto, "Ligado ao colega.")
                showAjudaOffline = false
                showAjudaRecebida = true
            }
        )
        return
    }

    if (helpSent && helpPedidoSelecionado != null && helpColegaSelecionado != null) {
        HelpSentScreen(
            pedido = helpPedidoSelecionado!!,
            colega = helpColegaSelecionado!!,
            onFechar = {
                helpSent = false
                helpColegaSelecionado = null
                helpPedidoSelecionado = null
            }
        )
        return
    }

    if (helpPedidoSelecionado != null && helpColegaSelecionado != null) {
        ConfirmHelpScreen(
            pedido = helpPedidoSelecionado!!,
            colega = helpColegaSelecionado!!,
            onBack = { helpColegaSelecionado = null },
            onEnviar = {
                mostrarToast(contexto, "Pedido de ajuda enviado.")
                helpSent = true
            }
        )
        return
    }

    if (helpPedidoSelecionado != null) {
        HelpNewScreen(
            pedido = helpPedidoSelecionado!!,
            onBack = { helpPedidoSelecionado = null },
            onColegaClick = { helpColegaSelecionado = it }
        )
        return
    }

    if (showAjudaRecebida) {
        AjudaRecebidaScreen(
            ajuda = MockData.ajudaRecebida,
            onVoltar = { showAjudaRecebida = false },
            onRecusar = { showAjudaRecebida = false },
            onAceitar = {
                showAjudaRecebida = false
                helpAccepted = true
            }
        )
        return
    }

    if (showPedidoPicker) {
        ModalBottomSheet(
            onDismissRequest = { showPedidoPicker = false },
            containerColor = Color.White
        ) {
            PedidoPickerSheet(
                pedidos = pedidosElegiveis,
                onSelect = {
                    helpPedidoSelecionado = it
                    showPedidoPicker = false
                }
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Text(
            text = "Repasses e ajudas",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
        HorizontalDivider(color = Divider)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
        ) {
            TransferTab.entries.forEach { item ->
                val selected = tab == item
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { tab = item }
                        .padding(top = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) Primary else TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .height(3.dp)
                            .background(
                                if (selected) Primary else Color.Transparent,
                                RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)
                            )
                    )
                }
            }
        }
        HorizontalDivider(color = Divider)

        when (tab) {
            TransferTab.REPASSES -> RepassesTab()
            TransferTab.AJUDAS -> AjudasTab(
                onPedirAjuda = { showPedidoPicker = true },
                onReverAjuda = { showAjudaRecebida = true },
                onAjudarOffline = { showAjudaOffline = true },
                onAbrirAjudaEmCurso = { helpAccepted = true },
                mostrarAajudarPaulo = !ajudaDevolvidaAoSolicitante,
                mostrarDevolucaoPendente = devolucaoPendente,
                onReverDevolucao = {
                    receberOnline = true
                    showReceberLista = true
                },
                onReceberDevolta = { showReceberQr = true }
            )
        }
    }
}

private enum class RepasseEtapa {
    LISTA,
    ESCOLHER_COLEGA,
    CONFIRMAR,
    AGUARDAR,
    RECEBIDO,
    ATIVO,
    RECEBER_OFFLINE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RepassesTab() {
    val contexto = LocalContext.current
    val azul = Color(0xFF4A6FA5)
    val azulFundo = Color(0xFFE6EDF6)

    var etapa by remember { mutableStateOf(RepasseEtapa.LISTA) }
    var pedidoSelecionado by remember { mutableStateOf<PedidoMock?>(null) }
    var novoSolicitante by remember { mutableStateOf<ColegaMock?>(null) }
    var mostrarPicker by remember { mutableStateOf(false) }
    var pendentes by remember { mutableStateOf<Set<String>>(emptySet()) }
    var concluidos by remember { mutableStateOf<List<Pair<PedidoMock, String>>>(emptyList()) }

    val pedidosPendentes = remember { MockData.pedidos.filter { it.status == "PENDENTE" } }
    val elegiveis = pedidosPendentes.filter { it.id !in pendentes }

    when (etapa) {
        RepasseEtapa.ESCOLHER_COLEGA -> {
            val pedido = pedidoSelecionado
            if (pedido != null) {
                RepasseEscolherColegaScreen(
                    pedido = pedido,
                    onBack = { etapa = RepasseEtapa.LISTA },
                    onSelecionar = { colega ->
                        novoSolicitante = colega
                        etapa = RepasseEtapa.CONFIRMAR
                    }
                )
            }
            return
        }

        RepasseEtapa.CONFIRMAR -> {
            val pedido = pedidoSelecionado
            val solicitante = novoSolicitante
            if (pedido != null && solicitante != null) {
                ConfirmarRepasseScreen(
                    pedido = pedido,
                    novoSolicitante = solicitante,
                    onBack = { etapa = RepasseEtapa.ESCOLHER_COLEGA },
                    onConfirmar = {
                        pendentes = pendentes + pedido.id
                        etapa = RepasseEtapa.AGUARDAR
                    }
                )
            }
            return
        }

        RepasseEtapa.AGUARDAR -> {
            val pedido = pedidoSelecionado
            val solicitante = novoSolicitante
            if (pedido != null && solicitante != null) {
                RepasseAguardarScreen(
                    pedido = pedido,
                    novoSolicitante = solicitante,
                    onBack = { etapa = RepasseEtapa.LISTA },
                    onCancelar = {
                        pendentes = pendentes - pedido.id
                        etapa = RepasseEtapa.LISTA
                        mostrarToast(contexto, "Repasse cancelado.")
                    },
                    onSimularConfirmacao = {
                        pendentes = pendentes - pedido.id
                        concluidos = concluidos + (pedido to solicitante.nome)
                        etapa = RepasseEtapa.LISTA
                        mostrarToast(contexto, "Repasse confirmado por ${solicitante.nome}.")
                    }
                )
            }
            return
        }

        RepasseEtapa.RECEBIDO -> {
            RepasseRecebidoScreen(
                repasse = MockData.repasseRecebido,
                onBack = { etapa = RepasseEtapa.LISTA },
                onConfirmarLevantamento = { etapa = RepasseEtapa.ATIVO },
                onRecusar = {
                    etapa = RepasseEtapa.LISTA
                    mostrarToast(contexto, "Repasse recusado.")
                }
            )
            return
        }

        RepasseEtapa.ATIVO -> {
            RepasseAtivoScreen(
                repasse = MockData.repasseRecebido,
                onVoltar = { etapa = RepasseEtapa.LISTA },
                onRepassarDeNovo = {
                    pedidoSelecionado = MockData.repasseRecebido.pedido
                    etapa = RepasseEtapa.ESCOLHER_COLEGA
                }
            )
            return
        }

        RepasseEtapa.RECEBER_OFFLINE -> {
            ReceberRepasseOfflineScreen(
                onBack = { etapa = RepasseEtapa.LISTA },
                onContinuar = { etapa = RepasseEtapa.RECEBIDO }
            )
            return
        }

        RepasseEtapa.LISTA -> Unit
    }

    if (mostrarPicker) {
        ModalBottomSheet(
            onDismissRequest = { mostrarPicker = false },
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Que pedido quer repassar?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                elegiveis.forEach { pedido ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                pedidoSelecionado = pedido
                                mostrarPicker = false
                                etapa = RepasseEtapa.ESCOLHER_COLEGA
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = formatCodigo(pedido.id),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = pedido.equipamentos.joinToString(", "),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        StatusPill(text = pedido.status)
                    }
                    HorizontalDivider(color = Divider)
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Filled.SwapHoriz,
                contentDescription = null,
                tint = azul,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "No repasse, a responsabilidade passa para o novo solicitante.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        SectionTitle("Para responder")
        ActionCardAjuda(
            icon = Icons.Filled.SwapHoriz,
            title = "Repasse recebido",
            text = "${MockData.repasseRecebido.passante.nome} quer repassar-lhe um pedido.",
            cta = "Rever repasse",
            border = azul,
            background = azulFundo,
            contentColor = azul,
            onClick = { etapa = RepasseEtapa.RECEBIDO }
        )

        SectionTitle("O que quer fazer?")
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Button(
                onClick = { mostrarPicker = true },
                enabled = elegiveis.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFFE0E0E0),
                    disabledContentColor = Color(0xFF9E9E9E)
                )
            ) {
                Icon(Icons.Filled.SwapHoriz, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Repassar")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = when {
                    elegiveis.isEmpty() && pendentes.isNotEmpty() ->
                        "Já tem um repasse pendente de confirmação neste pedido."
                    elegiveis.isEmpty() ->
                        "Não tem equipamentos em seu nome para repassar."
                    else ->
                        "Pode repassar um pedido que esteja em seu nome."
                },
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = { etapa = RepasseEtapa.RECEBER_OFFLINE },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Primary),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary)
            ) {
                Icon(Icons.Filled.QrCodeScanner, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Receber repasse offline")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Leia o QR/código do passante, sem internet.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }

        SectionTitle("Concluídas")
        if (concluidos.isEmpty()) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFBDBDBD), RoundedCornerShape(10.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Os repasses que fizer ou receber aparecem aqui quando terminarem.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        } else {
            concluidos.forEachIndexed { index, (pedido, nome) ->
                AjudaRow(
                    icon = Icons.Filled.SwapHoriz,
                    titulo = "Repassou para $nome",
                    subtitulo = "${formatCodigo(pedido.id)} • Repassado",
                    tag = "REPASSADO",
                    tagColor = azul,
                    tagBg = azulFundo,
                    onClick = {}
                )
                if (index < concluidos.lastIndex) {
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun AjudasTab(
    onPedirAjuda: () -> Unit,
    onReverAjuda: () -> Unit,
    onAjudarOffline: () -> Unit,
    onAbrirAjudaEmCurso: () -> Unit,
    mostrarAajudarPaulo: Boolean = true,
    mostrarDevolucaoPendente: Boolean = false,
    onReverDevolucao: () -> Unit = {},
    onReceberDevolta: () -> Unit = {}
) {
    val roxo = Color(0xFF6A5A9A)
    val roxoFundo = Color(0xFFEEEAF6)
    val roxoEscuro = Color(0xFF4A3F72)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Filled.VolunteerActivism,
                contentDescription = null,
                tint = roxo,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Na ajuda, o colega devolve ao DTI por si, mas a responsabilidade continua sua.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        SectionTitle("Para responder")
        ActionCardAjuda(
            icon = Icons.Filled.VolunteerActivism,
            title = "Pedido de ajuda",
            text = "Paulo Sebastião pede-lhe ajuda para devolver 2 equipamentos.",
            cta = "Rever pedido de ajuda",
            border = roxo,
            background = roxoFundo,
            contentColor = roxoEscuro,
            onClick = onReverAjuda
        )

        if (mostrarDevolucaoPendente) {
            Spacer(modifier = Modifier.height(12.dp))
            ActionCardAjuda(
                icon = Icons.Filled.VolunteerActivism,
                title = "Devolução de equipamentos",
                text = "Estão a devolver-lhe 2 equipamentos. Confira a lista e confirme a recepção.",
                cta = "Rever devolução",
                border = roxo,
                background = roxoFundo,
                contentColor = roxoEscuro,
                onClick = onReverDevolucao
            )
        }

        SectionTitle("Em curso")
        if (mostrarAajudarPaulo) {
            AjudaRow(
                icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                titulo = "Está a ajudar Paulo Sebastião",
                subtitulo = "3056-1842 • devolver até 04/12/2026, 17:00",
                tag = "A ajudar Paulo",
                tagColor = roxo,
                tagBg = roxoFundo,
                onClick = onAbrirAjudaEmCurso
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
        AjudaRow(
            icon = Icons.Filled.Person,
            titulo = "Joaquim Mbala está a ajudá-lo(a)",
            subtitulo = "O seu pedido 7192-0463",
            tag = "Com ajudador",
            tagColor = roxo,
            tagBg = roxoFundo,
            onClick = onAbrirAjudaEmCurso
        )

        SectionTitle("O que quer fazer?")
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Button(
                onClick = onPedirAjuda,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.VolunteerActivism,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Pedir ajuda para devolver")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Pode pedir ajuda para um pedido que esteja em seu nome.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = onAjudarOffline,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Primary),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary)
            ) {
                Icon(
                    imageVector = Icons.Filled.WifiOff,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ajudar offline")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Sem internet, por WiFi Direct, com o código do colega.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = onReceberDevolta,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Primary),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary)
            ) {
                Icon(
                    imageVector = Icons.Filled.QrCodeScanner,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Receber de volta")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Leia o QR/código de retorno mostrado pelo ajudador.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }

        SectionTitle("Concluídas")
        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .border(1.dp, Color(0xFFBDBDBD), RoundedCornerShape(10.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "As ajudas que pedir ou der aparecem aqui quando terminarem.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun PedidoPickerSheet(
    pedidos: List<PedidoMock>,
    onSelect: (PedidoMock) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = "Para que pedido quer ajuda?",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(12.dp))
        pedidos.forEach { pedido ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(pedido) }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = formatCodigo(pedido.id),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = pedido.equipamentos.joinToString(", "),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                StatusPill(text = pedido.status)
            }
            HorizontalDivider(color = Divider)
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

private enum class HelpMode(val label: String) {
    PESQUISAR("Pesquisar"),
    POR_PERTO("Por perto")
}

private data class ColegaHelpUi(
    val nome: String,
    val departamento: String,
    val iniciais: String
)

@Composable
private fun HelpNewScreen(
    pedido: PedidoMock,
    onBack: () -> Unit,
    onColegaClick: (ColegaHelpUi) -> Unit
) {
    var pesquisa by remember { mutableStateOf("") }
    var modo by remember { mutableStateOf(HelpMode.PESQUISAR) }
    val colegas = remember {
        listOf(
            ColegaHelpUi("Kátia Fernandes", "Ciências Económicas e Gestão", "KF"),
            ColegaHelpUi("Paulo Sebastião", "Engenharia Informática", "PS"),
            ColegaHelpUi("Joaquim Mbala", "Engenharia Electrotécnica", "JM")
        )
    }
    val filtrados = remember(pesquisa) {
        val q = pesquisa.trim().lowercase()
        if (q.isEmpty()) colegas else colegas.filter {
            it.nome.lowercase().contains(q) || it.departamento.lowercase().contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 16.dp, top = 4.dp, bottom = 8.dp),
            verticalAlignment = Alignment.Top
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Voltar",
                    tint = TextPrimary
                )
            }
            Column(modifier = Modifier.padding(top = 8.dp)) {
                Text(
                    text = "Pedir ajuda para devolver",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Pedido ${formatCodigo(pedido.id)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }
        HorizontalDivider(color = Divider)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .border(1.dp, Color(0xFFE3B341), RoundedCornerShape(10.dp))
                    .background(Color(0xFFFFF8E7), RoundedCornerShape(10.dp))
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(Color(0xFFE3A008), RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp))
                )
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.WarningAmber,
                        contentDescription = null,
                        tint = Color(0xFFB7791F),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "O colega devolve por si, mas a responsabilidade continua sua.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Divider, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HelpMode.entries.forEach { item ->
                    val selected = modo == item
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                width = 1.dp,
                                color = if (selected) Color(0xFF9FC5E8) else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .background(
                                if (selected) Color(0xFFEBF4FC) else Color.White,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { modo = item }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = Primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) Primary else TextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (modo) {
                HelpMode.PESQUISAR -> {
                    OutlinedTextField(
                        value = pesquisa,
                        onValueChange = { pesquisa = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null, tint = TextSecondary)
                        },
                        placeholder = { Text("Nome ou email do colega") },
                        shape = RoundedCornerShape(24.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "COLEGAS RECENTES",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White
                    ) {
                        Column(modifier = Modifier.border(1.dp, Divider, RoundedCornerShape(10.dp))) {
                            filtrados.forEachIndexed { index, colega ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onColegaClick(colega) }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(Color(0xFF2E7D5B), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = colega.iniciais,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = colega.nome,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = colega.departamento,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Filled.ChevronRight,
                                        contentDescription = null,
                                        tint = TextSecondary
                                    )
                                }
                                if (index < filtrados.lastIndex) {
                                    HorizontalDivider(color = Divider)
                                }
                            }
                        }
                    }
                }

                HelpMode.POR_PERTO -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Divider, RoundedCornerShape(10.dp))
                            .background(Color.White, RoundedCornerShape(10.dp))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        QrCodeMock(modifier = Modifier.size(190.dp))
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = "Código de ajuda",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = codigoAjuda(pedido.id),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Peça ao colega para abrir Repasses e ajudas\ne ler este código.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "A aguardar o outro dispositivo...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConfirmHelpScreen(
    pedido: PedidoMock,
    colega: ColegaHelpUi,
    onBack: () -> Unit,
    onEnviar: () -> Unit
) {
    var mostrarConfirmar by remember { mutableStateOf(false) }
    val equipamentos = pedido.equipamentos.map { nome ->
        MockData.equipamentos.find { it.nome == nome }
    }
    val totalEquipamentos = pedido.equipamentos.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Voltar",
                    tint = TextPrimary
                )
            }
            Text(
                text = "Confirmar pedido de ajuda",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }
        HorizontalDivider(color = Divider)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .border(1.dp, Divider, RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color(0xFF2E7D5B), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = colega.iniciais,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AJUDADOR",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = colega.nome,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = colega.departamento,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        modifier = Modifier
                            .border(1.dp, Color(0xFFBFD7F2), RoundedCornerShape(8.dp))
                            .background(Color(0xFFEDF5FF), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Cloud,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ONLINE",
                            style = MaterialTheme.typography.labelSmall,
                            color = Primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color.White
            ) {
                Column(modifier = Modifier.border(1.dp, Divider, RoundedCornerShape(12.dp))) {
                    MetaRow(icon = Icons.Filled.Tag, label = "Pedido", value = formatCodigo(pedido.id), destaque = true, textIcon = "#")
                    HorizontalDivider(color = Divider)
                    MetaRow(icon = Icons.Filled.CalendarMonth, label = "Prazo de devolução", value = pedido.prazo)
                    HorizontalDivider(color = Divider)
                    MetaRow(icon = Icons.Filled.LocationOn, label = "Local de devolução", value = MockData.LOCAL_DEVOLUCAO)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "EQUIPAMENTOS A ENTREGAR (${pedido.equipamentos.size})",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color.White
            ) {
                Column(modifier = Modifier.border(1.dp, Divider, RoundedCornerShape(12.dp))) {
                    pedido.equipamentos.forEachIndexed { index, nome ->
                        val eq = equipamentos.getOrNull(index)
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color(0xFFEDF5FF), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = iconForEquipamento(nome),
                                    contentDescription = null,
                                    tint = Primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = nome,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (eq != null) "${eq.codigo} · SN ${eq.numeroSerie}" else "Equipamento do pedido",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        if (index < pedido.equipamentos.lastIndex) {
                            HorizontalDivider(color = Divider)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFFFF8E7))
                    .border(1.dp, Color(0xFFE3B341), RoundedCornerShape(10.dp))
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(Color(0xFFE3A008))
                )
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Filled.WarningAmber,
                        contentDescription = null,
                        tint = Color(0xFFB7791F),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "A responsabilidade continua sua",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${colega.nome.split(" ").first()} devolve por si, mas fica registado no seu nome até o DTI receber os equipamentos.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = Divider)
        Box(modifier = Modifier.padding(16.dp)) {
            Button(
                onClick = { mostrarConfirmar = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = Color.White)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Enviar pedido de ajuda")
            }
        }
    }

    if (mostrarConfirmar) {
        ConfirmarAcaoDialog(
            titulo = "Enviar pedido de ajuda?",
            mensagem = "Vai pedir a ${colega.nome} para ajudar a devolver " +
                (if (totalEquipamentos == 1) "1 equipamento" else "$totalEquipamentos equipamentos") +
                " do pedido ${formatCodigo(pedido.id)}. A responsabilidade continua sua até o DTI receber os equipamentos.",
            textoConfirmar = "Enviar",
            onConfirmar = {
                mostrarConfirmar = false
                onEnviar()
            },
            onDismiss = { mostrarConfirmar = false }
        )
    }
}

@Composable
private fun DarAjudaOfflineScreen(onBack: () -> Unit, onLigar: () -> Unit) {
    val context = LocalContext.current
    var codigo by remember { mutableStateOf("") }
    var mostrarConfirmar by remember { mutableStateOf(false) }
    var cameraEnabled by remember { mutableStateOf(true) }
    var cameraGranted by remember { mutableStateOf(false) }
    var showCameraRationale by remember { mutableStateOf(true) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        cameraGranted = granted
        showCameraRationale = false
    }

    LaunchedEffect(Unit) {
        cameraGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    if (!cameraGranted && showCameraRationale) {
        PermissionRequestScreen(
            type = PermissionType.CAMERA,
            onContinuar = { permissionLauncher.launch(Manifest.permission.CAMERA) },
            onAgoraNao = { showCameraRationale = false }
        )
        return
    }

    val codigoValido = codigo.filter { it.isDigit() }.length == 8

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .background(Color(0xFFF7F7F7))
    ) {
        Column(modifier = Modifier.background(Color.White)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar",
                        tint = TextPrimary
                    )
                }
                Text(
                    text = "Dar Ajuda offline",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF455A64))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.WifiOff,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Modo offline. Ajuda por WiFi Direct em curso, sem servidor.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            QrCodeEntrySection(
                codigo = codigo,
                onCodigoChange = { codigo = formatarCodigo8(it) },
                cameraEnabled = cameraEnabled,
                onCameraEnabledChange = { cameraEnabled = it },
                cameraGranted = cameraGranted,
                onAllowCamera = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                manualLabel = "Ou introduza o código de repasse",
                manualHelper = "8 algarismos, no ecrã do colega..",
                cameraHint = "Aponte para o código QR no ecrã do colega"
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Funciona sem internet: os telemóveis ligam-se directamente. O registo é sincronizado depois.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

        }

        HorizontalDivider(color = Divider)
        Surface(color = Color.White, shadowElevation = 0.dp) {
            Box(modifier = Modifier.padding(16.dp)) {
                Button(
                    onClick = { mostrarConfirmar = true },
                    enabled = codigoValido,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFFE0E0E0),
                        disabledContentColor = Color(0xFF9E9E9E)
                    )
                ) {
                    Text("Ligar")
                }
            }
        }
    }

    if (mostrarConfirmar) {
        ConfirmarAcaoDialog(
            titulo = "Ligar a ajuda offline?",
            mensagem = "Vai ligar-se por WiFi Direct ao telemóvel do colega com o código $codigo. " +
                "A responsabilidade dos equipamentos continua sua até o DTI receber a devolução.",
            textoConfirmar = "Ligar",
            onConfirmar = {
                mostrarConfirmar = false
                onLigar()
            },
            onDismiss = { mostrarConfirmar = false }
        )
    }
}

@Composable
private fun HelpSentScreen(
    pedido: PedidoMock,
    colega: ColegaHelpUi,
    onFechar: () -> Unit
) {
    val primeiroNome = colega.nome.split(" ").first()
    var mostrarSair by remember { mutableStateOf(false) }

    BackHandler {
        if (mostrarSair) mostrarSair = false else mostrarSair = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { mostrarSair = true }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Voltar",
                    tint = TextPrimary
                )
            }
            Text(
                text = "Pedido enviado",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }
        HorizontalDivider(color = Divider)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .background(Color(0xFFEDF5FF), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.HourglassTop,
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(40.dp)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "A aguardar confirmação de ${colega.nome}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "$primeiroNome recebeu uma notificação. Até confirmar, continua responsável. Pode fechar este ecrã; avisamos quando responder.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = Primary
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "A aguardar o outro dispositivo...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.height(24.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color.White
            ) {
                Column(modifier = Modifier.border(1.dp, Divider, RoundedCornerShape(12.dp))) {
                    MetaRow(icon = Icons.Filled.Tag, label = "Pedido", value = formatCodigo(pedido.id), destaque = true, textIcon = "#")
                    HorizontalDivider(color = Divider)
                    MetaRow(icon = Icons.Filled.CalendarMonth, label = "Prazo de devolução", value = pedido.prazo)
                    HorizontalDivider(color = Divider)
                    MetaRow(icon = Icons.Filled.LocationOn, label = "Local de devolução", value = MockData.LOCAL_DEVOLUCAO)
                }
            }
        }

        HorizontalDivider(color = Divider)
        Box(modifier = Modifier.padding(16.dp)) {
            Button(
                onClick = { mostrarSair = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = Color.White)
            ) {
                Text("Concluir")
            }
        }
    }

    if (mostrarSair) {
        ConfirmarSaidaDialog(
            titulo = "Ainda a aguardar resposta",
            mensagem = "${colega.nome} ainda não confirmou o pedido de ajuda. " +
                "Se sair agora, continuamos a avisar quando responder.",
            textoConfirmar = "Sair",
            textoCancelar = "Continuar aqui",
            onConfirmar = {
                mostrarSair = false
                onFechar()
            },
            onDismiss = { mostrarSair = false }
        )
    }
}

@Composable
private fun MetaRow(
    icon: ImageVector,
    label: String,
    value: String,
    destaque: Boolean = false,
    textIcon: String? = null
) {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top
    ) {
        if (textIcon != null) {
            Text(
                text = textIcon,
                style = MaterialTheme.typography.titleMedium,
                color = TextSecondary,
                modifier = Modifier.width(20.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary,
                fontWeight = if (destaque) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun QrCodeMock(modifier: Modifier = Modifier) {
    val pattern = listOf(
        "1111111001101111111",
        "1000001001011000001",
        "1011101011101011101",
        "1011101010011011101",
        "1011101001101011101",
        "1000001010111000001",
        "1111111010101111111",
        "0000000011010000000",
        "1101101101100101101",
        "0010010010011010010",
        "1101111101010101110",
        "0100010011101010001",
        "1011101110111101101",
        "0000000010110010010",
        "1111111011010101001",
        "1000001010010010110",
        "1011101001111101011",
        "1011101010010011100",
        "1011101011101100111",
        "1000001001010011001",
        "1111111010111101010"
    )
    Column(modifier = modifier.background(Color.White).padding(8.dp)) {
        pattern.forEach { row ->
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                row.forEach { cell ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .background(if (cell == '1') Color(0xFF111111) else Color.White)
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Medium,
        color = TextSecondary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp)
    )
}

@Composable
private fun AjudaRow(
    icon: ImageVector,
    titulo: String,
    subtitulo: String,
    tag: String,
    tagColor: Color,
    tagBg: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .border(1.dp, Divider, RoundedCornerShape(10.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitulo,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .background(tagBg, RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = tag,
                    style = MaterialTheme.typography.labelSmall,
                    color = tagColor,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = TextSecondary
            )
        }
    }
}

@Composable
private fun ActionCardAjuda(
    icon: ImageVector,
    title: String,
    text: String,
    cta: String,
    border: Color,
    background: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .border(1.dp, border, RoundedCornerShape(10.dp))
            .background(background, RoundedCornerShape(10.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(10.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, border),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor)
        ) {
            Text(cta)
        }
    }
}

@Composable
private fun StatusPill(text: String) {
    Box(
        modifier = Modifier
            .background(Color(0xFFF3F4F6), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun formatCodigo(id: String): String {
    return if (id.length == 8) "${id.substring(0, 4)} - ${id.substring(4)}" else id
}

private fun codigoAjuda(pedidoId: String): String {
    val digits = pedidoId.filter { it.isDigit() }
    val last4 = digits.takeLast(4).padStart(4, '0')
    return "2481 - $last4"
}

private fun iniciais(nome: String): String {
    val parts = nome.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> (parts[0].take(1) + parts[1].take(1)).uppercase()
    }
}
