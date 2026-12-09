package ao.co.isptec.aplm.geskitinfo.ui.tecnico

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.MoveToInbox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.data.mock.PedidoMock
import ao.co.isptec.aplm.geskitinfo.data.model.ProblemaReportado
import ao.co.isptec.aplm.geskitinfo.ui.equipment.EquipmentDetailScreen
import ao.co.isptec.aplm.geskitinfo.ui.equipment.InfoLinha
import ao.co.isptec.aplm.geskitinfo.ui.equipment.ProblemTag
import ao.co.isptec.aplm.geskitinfo.ui.equipment.iconForEquipamento
import ao.co.isptec.aplm.geskitinfo.ui.pickup.QrCodeEntrySection
import ao.co.isptec.aplm.geskitinfo.ui.pickup.StepIndicator
import ao.co.isptec.aplm.geskitinfo.ui.pickup.formatPedidoId
import ao.co.isptec.aplm.geskitinfo.ui.pickup.formatarCodigo8
import ao.co.isptec.aplm.geskitinfo.ui.requests.PedidoDetailScreen
import ao.co.isptec.aplm.geskitinfo.ui.theme.Error
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary
import ao.co.isptec.aplm.geskitinfo.ui.utls.ConfirmarAcaoDialog
import ao.co.isptec.aplm.geskitinfo.ui.utls.SuccessHero
import ao.co.isptec.aplm.geskitinfo.ui.utls.mostrarToast

private enum class ReceberStep {
    SCAN,
    REVIEW,
    EQUIPMENT_DETAIL,
    SUCCESS,
    PEDIDO_DETAIL
}

/**
 * Aba "Receber" do técnico: reutiliza [QrCodeEntrySection] (CameraX + código manual),
 * [StepIndicator], [EquipmentDetailScreen], [SuccessHero] e [PedidoDetailScreen].
 */
@Composable
fun TecnicoReceberScreen(
    pedidosDisponiveis: List<PedidoMock>,
    onEncontrarPedido: (String) -> PedidoMock?,
    onConfirmarRecepcao: (String) -> PedidoMock?
) {
    val context = LocalContext.current

    var step by remember { mutableStateOf(ReceberStep.SCAN) }
    var codigo by remember { mutableStateOf("") }
    var cameraEnabled by remember { mutableStateOf(true) }
    var cameraGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var pedidoAtual by remember { mutableStateOf<PedidoMock?>(null) }
    var equipamentoSelecionado by remember { mutableStateOf<String?>(null) }
    var equipamentoVoltaPara by remember { mutableStateOf(ReceberStep.REVIEW) }
    var problemasReportados by remember { mutableStateOf<Map<String, ProblemaReportado>>(emptyMap()) }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        cameraGranted = granted
    }

    val resetFluxo = {
        step = ReceberStep.SCAN
        codigo = ""
        pedidoAtual = null
        equipamentoSelecionado = null
        problemasReportados = emptyMap()
    }

    BackHandler(enabled = step != ReceberStep.SCAN) {
        when (step) {
            ReceberStep.SCAN -> Unit
            ReceberStep.REVIEW -> step = ReceberStep.SCAN
            ReceberStep.EQUIPMENT_DETAIL -> step = equipamentoVoltaPara
            ReceberStep.SUCCESS -> resetFluxo()
            ReceberStep.PEDIDO_DETAIL -> step = ReceberStep.SUCCESS
        }
    }

    when (step) {
        ReceberStep.SCAN -> {
            val pendentesDemo = remember(pedidosDisponiveis) {
                pedidosDisponiveis.filter { it.status == "PENDENTE" }.take(3)
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .background(Color.White)
            ) {
                TecnicoTopBar(title = "Receber devolução")

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    StepIndicator(current = 1, labels = listOf("Ler código", "Conferir", "Concluído"))

                    Spacer(modifier = Modifier.height(16.dp))

                    QrCodeEntrySection(
                        codigo = codigo,
                        onCodigoChange = { codigo = formatarCodigo8(it) },
                        cameraEnabled = cameraEnabled,
                        onCameraEnabledChange = { cameraEnabled = it },
                        cameraGranted = cameraGranted,
                        onAllowCamera = { cameraLauncher.launch(Manifest.permission.CAMERA) },
                        manualLabel = "Ou introduza o número do pedido",
                        manualHelper = "8 algarismos, apresentado no ecrã do solicitante ou ajudador.",
                        cameraHint = "Aponte para o código QR no ecrã do solicitante"
                    )

                    if (pendentesDemo.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        TecnicoSectionHeader(text = "Atalhos demo (pendentes)")
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pendentesDemo.forEach { p ->
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = TecnicoBlueSoft,
                                    border = BorderStroke(1.dp, Primary.copy(alpha = 0.4f)),
                                    modifier = Modifier.clickable { codigo = formatarCodigo8(p.id) }
                                ) {
                                    Text(
                                        text = "${formatPedidoId(p.id)} · ${p.solicitante ?: "Pedido"}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Primary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = TecnicoBorder)
                Surface(color = Color.White) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        Button(
                            onClick = {
                                val digits = codigo.filter { it.isDigit() }
                                val encontrado = onEncontrarPedido(digits)
                                    ?: pedidosDisponiveis.firstOrNull { it.status == "PENDENTE" }
                                    ?: MockData.pedidosTecnico.first { it.status == "PENDENTE" }
                                pedidoAtual = encontrado
                                problemasReportados = emptyMap()
                                step = ReceberStep.REVIEW
                            },
                            enabled = codigo.filter { it.isDigit() }.length == 8,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Primary,
                                contentColor = OnPrimary
                            )
                        ) {
                            Text("Continuar", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        ReceberStep.REVIEW -> {
            val pedido = pedidoAtual ?: return
            var mostrarConfirmar by remember { mutableStateOf(false) }
            val solicitanteNome = pedido.solicitante ?: MockData.USER_NOME

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TecnicoBg)
            ) {
                TecnicoTopBar(title = "Conferir devolução", onBack = { step = ReceberStep.SCAN })

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StepIndicator(current = 2, labels = listOf("Ler código", "Conferir", "Concluído"))

                    if (pedido.ajudador != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(TecnicoBlueSoft, RoundedCornerShape(8.dp))
                                .border(1.dp, Primary.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "Devolvido por ${pedido.ajudador} em nome de $solicitanteNome.",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = Primary
                            )
                        }
                    }

                    if (pedido.atrasado) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFFFEBEE), RoundedCornerShape(8.dp))
                                .border(1.dp, Error.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "Devolução em atraso (prazo: ${pedido.prazo}).",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = Error
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, TecnicoBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            InfoLinha("Pedido", formatPedidoId(pedido.id), destaque = true)
                            HorizontalDivider(color = TecnicoBorder)
                            InfoLinha(
                                "Solicitante",
                                listOfNotNull(solicitanteNome, pedido.solicitanteDepartamento).joinToString(" · ")
                            )
                            HorizontalDivider(color = TecnicoBorder)
                            InfoLinha("Prazo de devolução", pedido.prazo)
                            HorizontalDivider(color = TecnicoBorder)
                            InfoLinha("Local de devolução", MockData.LOCAL_DEVOLUCAO)
                        }
                    }

                    Text(
                        text = "Equipamentos (${pedido.equipamentos.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Confira o estado físico de cada item. Toque para ver detalhes ou reportar avaria.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    if (problemasReportados.isNotEmpty()) {
                        TecnicoWarningCard(
                            titulo = "${problemasReportados.size} problema(s) registado(s)",
                            mensagem = "Será associado ao registo da devolução."
                        )
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, TecnicoBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column {
                            pedido.equipamentos.forEachIndexed { index, nome ->
                                val eq = MockData.equipamentos.find { it.nome == nome }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            equipamentoSelecionado = nome
                                            equipamentoVoltaPara = ReceberStep.REVIEW
                                            step = ReceberStep.EQUIPMENT_DETAIL
                                        }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(TecnicoBlueSoft, RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = iconForEquipamento(nome),
                                            contentDescription = null,
                                            tint = Primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = nome,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = if (eq != null) "${eq.codigo} • SN ${eq.numeroSerie}" else "Equipamento",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                        if (problemasReportados.containsKey(nome)) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            ProblemTag()
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.Filled.ChevronRight,
                                        contentDescription = null,
                                        tint = TextSecondary
                                    )
                                }
                                if (index < pedido.equipamentos.lastIndex) {
                                    HorizontalDivider(color = TecnicoBorder)
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = TecnicoBorder)
                Surface(color = Color.White) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = resetFluxo,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Cancelar")
                        }
                        Button(
                            onClick = { mostrarConfirmar = true },
                            modifier = Modifier
                                .weight(1.7f)
                                .height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Primary,
                                contentColor = OnPrimary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MoveToInbox,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Confirmar recepção", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            if (mostrarConfirmar) {
                ConfirmarAcaoDialog(
                    titulo = "Confirmar recepção",
                    mensagem = "Confirma que recebeu ${pedido.equipamentos.size} equipamento(s) de $solicitanteNome?",
                    textoConfirmar = "Confirmar",
                    onConfirmar = {
                        mostrarConfirmar = false
                        val atualizado = onConfirmarRecepcao(pedido.id)
                        if (atualizado != null) pedidoAtual = atualizado
                        mostrarToast(context, "Devolução recebida.")
                        step = ReceberStep.SUCCESS
                    },
                    onDismiss = { mostrarConfirmar = false }
                )
            }
        }

        ReceberStep.EQUIPMENT_DETAIL -> {
            val nome = equipamentoSelecionado
            if (nome != null) {
                EquipmentDetailScreen(
                    nome = nome,
                    equipamento = MockData.equipamentos.find { it.nome == nome },
                    problemaReportado = problemasReportados[nome],
                    onBack = { step = equipamentoVoltaPara },
                    onReportar = { tipo, descricao ->
                        problemasReportados = problemasReportados + (nome to ProblemaReportado(tipo, descricao))
                        mostrarToast(context, "Problema reportado.")
                    }
                )
            }
        }

        ReceberStep.SUCCESS -> {
            val pedido = pedidoAtual ?: return
            val solicitanteNome = pedido.solicitante ?: MockData.USER_NOME

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TecnicoBg)
            ) {
                TecnicoTopBar(title = "Recepção concluída", onBack = resetFluxo, closeIcon = true)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    StepIndicator(current = 3, labels = listOf("Ler código", "Conferir", "Concluído"))

                    SuccessHero(
                        title = "Devolução registada",
                        text = "Os equipamentos foram recebidos no balcão do DTI."
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, TecnicoBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                            InfoLinha("Pedido", formatPedidoId(pedido.id), destaque = true)
                            HorizontalDivider(color = TecnicoBorder)
                            InfoLinha("Devolvido em", pedido.devolvidoEm ?: "09/12/2026, 10:50")
                            HorizontalDivider(color = TecnicoBorder)
                            InfoLinha("Solicitante", solicitanteNome)
                            if (pedido.ajudador != null) {
                                HorizontalDivider(color = TecnicoBorder)
                                InfoLinha("Entregue por", "${pedido.ajudador} (ajudador)")
                            }
                            HorizontalDivider(color = TecnicoBorder)
                            InfoLinha("Recebido por", MockData.TECNICO_NOME)
                            HorizontalDivider(color = TecnicoBorder)
                            InfoLinha(
                                "Equipamentos",
                                if (pedido.equipamentos.size == 1) "1 equipamento" else "${pedido.equipamentos.size} equipamentos"
                            )
                        }
                    }
                }

                HorizontalDivider(color = TecnicoBorder)
                Surface(color = Color.White) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { step = ReceberStep.PEDIDO_DETAIL },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Ver pedido")
                        }
                        Button(
                            onClick = resetFluxo,
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Primary,
                                contentColor = OnPrimary
                            )
                        ) {
                            Text("Nova recepção", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        ReceberStep.PEDIDO_DETAIL -> PedidoDetailScreen(
            pedido = pedidoAtual,
            onBack = { step = ReceberStep.SUCCESS },
            problemasReportados = problemasReportados,
            onEquipamentoClick = { nome ->
                equipamentoSelecionado = nome
                equipamentoVoltaPara = ReceberStep.PEDIDO_DETAIL
                step = ReceberStep.EQUIPMENT_DETAIL
            },
            mostrarAcoesSolicitante = false
        )
    }
}
