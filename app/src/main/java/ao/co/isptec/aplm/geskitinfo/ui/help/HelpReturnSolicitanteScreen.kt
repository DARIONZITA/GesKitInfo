package ao.co.isptec.aplm.geskitinfo.ui.help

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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import ao.co.isptec.aplm.geskitinfo.data.mock.AjudaMock
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.ui.equipment.ReportarProblemaSheet
import ao.co.isptec.aplm.geskitinfo.ui.equipment.iconForEquipamento
import ao.co.isptec.aplm.geskitinfo.ui.theme.AjudaPurple
import ao.co.isptec.aplm.geskitinfo.ui.theme.AjudaPurpleDark
import ao.co.isptec.aplm.geskitinfo.ui.theme.AjudaPurpleSoft
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.Error
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.pickup.QrCodeEntrySection
import ao.co.isptec.aplm.geskitinfo.ui.pickup.formatarCodigo8
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary
import ao.co.isptec.aplm.geskitinfo.ui.utls.QrCodeMock

private enum class ModoDevolucaoSolicitante(val label: String) {
    ONLINE("Online"),
    OFFLINE("Offline (WiFi Direct)")
}

private enum class EtapaDevolucao {
    MOTIVO,
    QR_ESPERA,
    RECEBER,
    FIM
}

private val MOTIVOS_DEvolucao = listOf(
    "Não consigo ir ao DTI",
    "Impedimento pessoal",
    "Problema com o equipamento",
    "Outro"
)

/**
 * Fluxo "Não consegui devolver" (ajudador devolve ao solicitante):
 * 1) motivo + modo, 2) QR/número do retorno a aguardar, 3) solicitante confere
 * e confirma/recusa (perspetiva simulada), 4) conclusão nos dois lados.
 * O pedido mantém-se PENDENTE. Apenas UI/mock.
 */
@Composable
internal fun HelpReturnSolicitanteScreen(
    ajuda: AjudaMock,
    onBack: () -> Unit,
    onConcluir: () -> Unit,
    onIniciarDevolucao: () -> Unit = {}
) {
    val solicitante = ajuda.solicitante
    var etapa by remember { mutableStateOf(EtapaDevolucao.MOTIVO) }
    var modo by remember { mutableStateOf(ModoDevolucaoSolicitante.ONLINE) }
    var motivo by remember { mutableStateOf<String?>(null) }
    var descricao by remember { mutableStateOf("") }
    var recusado by remember { mutableStateOf(false) }
    var mostrarConfirmacao by remember { mutableStateOf(false) }
    var equipamentoParaReportar by remember { mutableStateOf<String?>(null) }
    var problemasPorItem by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    BackHandler {
        when {
            mostrarConfirmacao -> mostrarConfirmacao = false
            equipamentoParaReportar != null -> equipamentoParaReportar = null
            etapa == EtapaDevolucao.FIM -> onConcluir()
            etapa == EtapaDevolucao.MOTIVO -> onBack()
            else -> etapa = EtapaDevolucao.MOTIVO
        }
    }

    if (equipamentoParaReportar != null) {
        ReportarProblemaSheet(
            equipamentos = ajuda.pedido.equipamentos,
            equipamentoInicial = equipamentoParaReportar,
            onDismiss = { equipamentoParaReportar = null },
            onReportar = { equipamento, tipo, _ ->
                problemasPorItem = problemasPorItem + (equipamento to tipo)
                equipamentoParaReportar = null
            }
        )
    }

    if (mostrarConfirmacao) {
        ConfirmacaoAcaoDialog(
            titulo = "Confirmar recepção?",
            texto = "Confirma que recebeu de volta os equipamentos de ${MockData.USER_NOME}?",
            confirmar = "Confirmar recepção",
            onConfirmar = {
                mostrarConfirmacao = false
                etapa = EtapaDevolucao.FIM
            },
            onCancelar = { mostrarConfirmacao = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .background(Color(0xFFF7F7F7))
    ) {
        Column(modifier = Modifier.background(Color.White)) {
            HelpHeader(
                titulo = when (etapa) {
                    EtapaDevolucao.MOTIVO -> "Não consegui devolver"
                    EtapaDevolucao.QR_ESPERA -> "Devolver a ${solicitante.nome}"
                    EtapaDevolucao.RECEBER -> "Receber de volta"
                    EtapaDevolucao.FIM -> "Devolução concluída"
                },
                onVoltar = {
                    when (etapa) {
                        EtapaDevolucao.MOTIVO, EtapaDevolucao.FIM -> if (etapa == EtapaDevolucao.FIM) onConcluir() else onBack()
                        else -> etapa = EtapaDevolucao.MOTIVO
                    }
                }
            )
            if (modo == ModoDevolucaoSolicitante.OFFLINE && etapa != EtapaDevolucao.FIM) {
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
                        text = "Modo offline. Devolução por WiFi Direct em curso, sem servidor. Sincronização posterior.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
            }
        }

        when (etapa) {
            EtapaDevolucao.MOTIVO -> EtapaMotivo(
                solicitanteNome = solicitante.nome,
                motivo = motivo,
                onMotivo = { motivo = it },
                descricao = descricao,
                onDescricao = { descricao = it },
                modo = modo,
                onModo = { modo = it },
                onDevolver = {
                    onIniciarDevolucao()
                    etapa = EtapaDevolucao.QR_ESPERA
                },
                onCancelar = onBack,
                modifier = Modifier.weight(1f)
            )

            EtapaDevolucao.QR_ESPERA -> EtapaQrEspera(
                codigoRetorno = codigoRetorno(ajuda.pedido.id),
                qrValor = ajuda.pedido.id,
                solicitanteNome = solicitante.nome,
                modoOnline = modo == ModoDevolucaoSolicitante.ONLINE,
                recusado = recusado,
                onSimularAbertura = { etapa = EtapaDevolucao.RECEBER },
                onVoltar = { etapa = EtapaDevolucao.MOTIVO },
                modifier = Modifier.weight(1f)
            )

            EtapaDevolucao.RECEBER -> EtapaReceber(
                ajuda = ajuda,
                modoOnline = modo == ModoDevolucaoSolicitante.ONLINE,
                problemasPorItem = problemasPorItem,
                onReportarItem = { equipamentoParaReportar = it },
                onConfirmar = { mostrarConfirmacao = true },
                onRecusar = {
                    recusado = true
                    etapa = EtapaDevolucao.QR_ESPERA
                },
                modifier = Modifier.weight(1f)
            )

            EtapaDevolucao.FIM -> EtapaFimSolicitante(
                ajuda = ajuda,
                motivo = motivo ?: "Não consegui devolver",
                modo = modo,
                onConcluir = onConcluir,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun EtapaMotivo(
    solicitanteNome: String,
    motivo: String?,
    onMotivo: (String) -> Unit,
    descricao: String,
    onDescricao: (String) -> Unit,
    modo: ModoDevolucaoSolicitante,
    onModo: (ModoDevolucaoSolicitante) -> Unit,
    onDevolver: () -> Unit,
    onCancelar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFEDF5FF))
                    .border(1.dp, Color(0xFF9FC5E8), RoundedCornerShape(10.dp))
            ) {
                Box(
                    Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(Primary)
                )
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = Primary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Os equipamentos voltam ao $solicitanteNome. A responsabilidade continua dele.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        lineHeight = 20.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "MOTIVO",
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
                    MOTIVOS_DEvolucao.forEachIndexed { index, opcao ->
                        val selecionado = motivo == opcao
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (selecionado) Color(0xFFEBF4FC) else Color.Transparent)
                                .clickable { onMotivo(opcao) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .border(
                                        width = 1.5.dp,
                                        color = if (selecionado) Primary else TextSecondary,
                                        shape = CircleShape
                                    )
                                    .background(if (selecionado) Primary else Color.Transparent, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selecionado) {
                                    Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = opcao,
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (index < MOTIVOS_DEvolucao.lastIndex) {
                            HorizontalDivider(color = Divider)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = descricao,
                onValueChange = onDescricao,
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                placeholder = { Text("Descrição opcional (motivo)") },
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "MODO DE ENTREGA",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Divider, RoundedCornerShape(12.dp))
                    .background(Color.White, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ModoDevolucaoSolicitante.entries.forEach { item ->
                    val selecionado = modo == item
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                width = 1.dp,
                                color = if (selecionado) Color(0xFF9FC5E8) else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .background(if (selecionado) Color(0xFFEBF4FC) else Color.White, RoundedCornerShape(10.dp))
                            .clickable { onModo(item) }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (selecionado) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = Primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (selecionado) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selecionado) Primary else TextSecondary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (modo == ModoDevolucaoSolicitante.ONLINE)
                    "Online: é enviada uma notificação ao solicitante."
                else
                    "Offline: ligação WiFi Direct e QR/código, sem servidor; sincronização posterior.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        HorizontalDivider(color = Divider)
        Surface(color = Color.White) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onDevolver,
                    enabled = motivo != null,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFFE0E0E0),
                        disabledContentColor = Color(0xFF9E9E9E)
                    )
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Devolver ao solicitante")
                }
                OutlinedButton(
                    onClick = onCancelar,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Primary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary)
                ) {
                    Text("Cancelar")
                }
            }
        }
    }
}

@Composable
private fun EtapaQrEspera(
    codigoRetorno: String,
    qrValor: String,
    solicitanteNome: String,
    modoOnline: Boolean,
    recusado: Boolean,
    onSimularAbertura: () -> Unit,
    onVoltar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (recusado) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFDECEA), RoundedCornerShape(10.dp))
                        .border(1.dp, Error, RoundedCornerShape(10.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.ReportProblem, contentDescription = null, tint = Error, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "$solicitanteNome recusou a devolução. Mostre novamente o QR ou fale com o solicitante.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color.White
            ) {
                Column(
                    modifier = Modifier
                        .border(1.dp, Divider, RoundedCornerShape(12.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    QrCodeMock(value = qrValor, size = 190.dp)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Código de retorno",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = codigoRetorno,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Peça ao solicitante para abrir Repasses e ajudas e ler este código.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Primary)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "A aguardar $solicitanteNome…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            if (modoOnline) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .background(Color(0xFFEDF5FF), RoundedCornerShape(10.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Notifications, contentDescription = null, tint = Primary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Notificação enviada a $solicitanteNome.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }
        }

        HorizontalDivider(color = Divider)
        Surface(color = Color.White) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onSimularAbertura,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Primary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary)
                ) {
                    Text("Simular: solicitante abriu o pedido")
                }
                TextButton(onClick = onVoltar, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("Cancelar devolução")
                }
            }
        }
    }
}

@Composable
private fun EtapaReceber(
    ajuda: AjudaMock,
    modoOnline: Boolean,
    problemasPorItem: Map<String, String>,
    onReportarItem: (String) -> Unit,
    onConfirmar: () -> Unit,
    onRecusar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pedido = ajuda.pedido

    Column(modifier = modifier) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFEDF5FF))
                    .border(1.dp, Color(0xFF9FC5E8), RoundedCornerShape(10.dp))
            ) {
                Box(
                    Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(Primary)
                )
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = Primary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "${MockData.USER_NOME} devolve-lhe os equipamentos. Confira a lista e confirme a recepção." +
                            if (modoOnline) " Pode confirmar pela notificação ou pelo QR/número." else " Confirme pelo QR/número lido (WiFi Direct).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        lineHeight = 20.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "EQUIPAMENTOS (${pedido.equipamentos.size})",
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
                        val eq = MockData.equipamentos.find { it.nome == nome }
                        val problema = problemasPorItem[nome]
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
                                Icon(iconForEquipamento(nome), contentDescription = null, tint = Primary, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = nome,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (eq != null) "${eq.codigo} · SN ${eq.numeroSerie}" else "Equipamento do pedido",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                if (problema != null) {
                                    Text(
                                        text = "Problema reportado: $problema",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Error,
                                        modifier = Modifier
                                            .background(Color(0xFFFFF3C4), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                TextButton(onClick = { onReportarItem(nome) }) {
                                    Text("Reportar problema")
                                }
                            }
                        }
                        if (index < pedido.equipamentos.lastIndex) {
                            HorizontalDivider(color = Divider)
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = Divider)
        Surface(color = Color.White) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onConfirmar,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = Color.White)
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Confirmar recepção", color = Color.White)
                }
                OutlinedButton(
                    onClick = onRecusar,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Error),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Error)
                ) {
                    Text("Recusar", color = Error)
                }
            }
        }
    }
}

@Composable
private fun EtapaFimSolicitante(
    ajuda: AjudaMock,
    motivo: String,
    modo: ModoDevolucaoSolicitante,
    onConcluir: () -> Unit,
    modifier: Modifier = Modifier
) {
    val solicitante = ajuda.solicitante
    val pedido = ajuda.pedido

    Column(modifier = modifier) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(Color(0xFFE6F4EA), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(42.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Equipamentos recebidos de volta",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "O pedido continua PENDENTE. Já pode devolver ao DTI ou pedir ajuda a outro colega.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color.White
            ) {
                Column(
                    modifier = Modifier
                        .border(1.dp, Divider, RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "ACOMPANHAMENTO",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    EventoRegistro(
                        icon = Icons.AutoMirrored.Filled.Send,
                        texto = "Pedido de ajuda enviado a ${MockData.USER_NOME}",
                        registro = "Registado por ${solicitante.nome} · 07/12/2026, 09:50 · Online"
                    )
                    LinhaRegistro()
                    EventoRegistro(
                        icon = Icons.Filled.Check,
                        texto = "${MockData.USER_NOME} aceitou o pedido de ajuda",
                        registro = "Registado por ${MockData.USER_NOME} · 07/12/2026, 10:34 · Online"
                    )
                    LinhaRegistro()
                    EventoRegistro(
                        icon = Icons.Filled.VolunteerActivism,
                        texto = "Equipamentos entregues ao ajudador",
                        registro = "Registado por ${solicitante.nome} · 07/12/2026, 10:34 · Presencial"
                    )
                    LinhaRegistro()
                    EventoRegistro(
                        icon = Icons.Filled.ReportProblem,
                        texto = "“Não consegui devolver” — $motivo",
                        registro = "Registado por ${MockData.USER_NOME} · agora · ${modo.label}"
                    )
                    LinhaRegistro()
                    EventoRegistro(
                        icon = Icons.Filled.CheckCircle,
                        texto = "Devolvido ao solicitante",
                        registro = "Registado por ${solicitante.nome} · agora · ${modo.label}",
                        ultimo = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Pedido ${formatarPedidoHifen(pedido.id)} · continua PENDENTE",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        HorizontalDivider(color = Divider)
        Surface(color = Color.White) {
            Box(modifier = Modifier.padding(16.dp)) {
                Button(
                    onClick = onConcluir,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = Color.White)
                ) {
                    Text("Concluir")
                }
            }
        }
    }
}

@Composable
private fun EventoRegistro(
    icon: ImageVector,
    texto: String,
    registro: String,
    ultimo: Boolean = false
) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(if (ultimo) AjudaPurple else AjudaPurpleSoft, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (ultimo) Color.White else AjudaPurpleDark,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = texto, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = registro, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}

@Composable
private fun LinhaRegistro() {
    Row {
        Box(
            modifier = Modifier
                .padding(start = 17.dp)
                .width(2.dp)
                .height(20.dp)
                .background(Divider)
        )
    }
}

@Composable
private fun ConfirmacaoAcaoDialog(
    titulo: String,
    texto: String,
    confirmar: String,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(titulo) },
        text = { Text(texto) },
        confirmButton = {
            TextButton(onClick = onConfirmar) { Text(confirmar) }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Voltar") }
        }
    )
}

private fun codigoRetorno(pedidoId: String): String {
    val digits = pedidoId.filter { it.isDigit() }
    val last4 = digits.takeLast(4).padStart(4, '0')
    return "2481 - $last4"
}

private fun formatarPedidoHifen(id: String): String =
    if (id.length == 8 && id.all { it.isDigit() }) "${id.take(4)} - ${id.drop(4)}" else id

/**
 * Ecrã standalone do solicitante: "Receber de volta" (aberto a partir da aba
 * Ajudas — notificação online ou leitura do QR offline). Reutiliza a lista
 * [EtapaReceber] e a conclusão [EtapaFimSolicitante] do fluxo do ajudador.
 */
@Composable
internal fun HelpReceiveBackScreen(
    ajuda: AjudaMock,
    modoOnline: Boolean,
    onBack: () -> Unit,
    onConcluir: () -> Unit
) {
    var mostrarConfirmacao by remember { mutableStateOf(false) }
    var concluido by remember { mutableStateOf(false) }
    var equipamentoParaReportar by remember { mutableStateOf<String?>(null) }
    var problemasPorItem by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    BackHandler {
        when {
            mostrarConfirmacao -> mostrarConfirmacao = false
            equipamentoParaReportar != null -> equipamentoParaReportar = null
            concluido -> onConcluir()
            else -> onBack()
        }
    }

    if (equipamentoParaReportar != null) {
        ReportarProblemaSheet(
            equipamentos = ajuda.pedido.equipamentos,
            equipamentoInicial = equipamentoParaReportar,
            onDismiss = { equipamentoParaReportar = null },
            onReportar = { equipamento, tipo, _ ->
                problemasPorItem = problemasPorItem + (equipamento to tipo)
                equipamentoParaReportar = null
            }
        )
    }

    if (mostrarConfirmacao) {
        ConfirmacaoAcaoDialog(
            titulo = "Confirmar recepção?",
            texto = "Confirma que recebeu de volta os equipamentos de ${MockData.USER_NOME}?",
            confirmar = "Confirmar recepção",
            onConfirmar = {
                mostrarConfirmacao = false
                concluido = true
            },
            onCancelar = { mostrarConfirmacao = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .background(Color(0xFFF7F7F7))
    ) {
        Column(modifier = Modifier.background(Color.White)) {
            HelpHeader(
                titulo = if (concluido) "Devolução concluída" else "Receber de volta",
                onVoltar = { if (concluido) onConcluir() else onBack() }
            )
        }

        if (concluido) {
            EtapaFimSolicitante(
                ajuda = ajuda,
                motivo = "Não consegui devolver",
                modo = if (modoOnline) ModoDevolucaoSolicitante.ONLINE else ModoDevolucaoSolicitante.OFFLINE,
                onConcluir = onConcluir,
                modifier = Modifier.weight(1f)
            )
        } else {
            EtapaReceber(
                ajuda = ajuda,
                modoOnline = modoOnline,
                problemasPorItem = problemasPorItem,
                onReportarItem = { equipamentoParaReportar = it },
                onConfirmar = { mostrarConfirmacao = true },
                onRecusar = onBack,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Leitura do QR/código de retorno pelo solicitante (offline), a partir de
 * "O que quer fazer? → Receber de volta". Código válido avança para
 * [HelpReceiveBackScreen] via [onContinuar].
 */
@Composable
internal fun HelpReceiveQrScreen(
    ajuda: AjudaMock,
    onBack: () -> Unit,
    onContinuar: () -> Unit
) {
    val contexto = LocalContext.current
    var codigo by remember { mutableStateOf("") }
    var cameraEnabled by remember { mutableStateOf(true) }
    var cameraGranted by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted -> cameraGranted = granted }

    LaunchedEffect(Unit) {
        cameraGranted = ContextCompat.checkSelfPermission(
            contexto,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    BackHandler { onBack() }

    val codigoValido = codigo.filter { it.isDigit() }.length == 8

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .background(Color(0xFFF7F7F7))
    ) {
        Column(modifier = Modifier.background(Color.White)) {
            HelpHeader(titulo = "Receber de volta", onVoltar = onBack)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF455A64))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.WifiOff, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Modo offline. Leia o QR do retorno, sem servidor.",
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
            Text(
                text = "Leia o código de retorno mostrado por ${MockData.USER_NOME} para conferir os equipamentos.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            QrCodeEntrySection(
                codigo = codigo,
                onCodigoChange = { codigo = formatarCodigo8(it) },
                cameraEnabled = cameraEnabled,
                onCameraEnabledChange = { cameraEnabled = it },
                cameraGranted = cameraGranted,
                onAllowCamera = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                manualLabel = "Ou introduza o código de retorno",
                manualHelper = "8 algarismos, no ecrã do ajudador.",
                cameraHint = "Aponte para o código QR no ecrã do ajudador"
            )
        }

        HorizontalDivider(color = Divider)
        Surface(color = Color.White) {
            Box(modifier = Modifier.padding(16.dp)) {
                Button(
                    onClick = onContinuar,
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
                    Text("Continuar")
                }
            }
        }
    }
}
