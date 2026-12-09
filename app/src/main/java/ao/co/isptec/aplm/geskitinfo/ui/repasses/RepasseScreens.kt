package ao.co.isptec.aplm.geskitinfo.ui.repasses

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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoveToInbox
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import ao.co.isptec.aplm.geskitinfo.data.mock.ColegaMock
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.data.mock.PedidoMock
import ao.co.isptec.aplm.geskitinfo.data.mock.RepasseMock
import ao.co.isptec.aplm.geskitinfo.ui.equipment.EquipmentDetailScreen
import ao.co.isptec.aplm.geskitinfo.ui.equipment.iconForEquipamento
import ao.co.isptec.aplm.geskitinfo.ui.pickup.QrCodeEntrySection
import ao.co.isptec.aplm.geskitinfo.ui.pickup.formatarCodigo8
import ao.co.isptec.aplm.geskitinfo.ui.pickup.formatPedidoId
import ao.co.isptec.aplm.geskitinfo.ui.returns.ReturnScreen
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.Error
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary
import ao.co.isptec.aplm.geskitinfo.ui.utls.QrCodeMock

private val RepasseAzul = Color(0xFF4A6FA5)
private val RepasseAzulFundo = Color(0xFFE6EDF6)

private enum class ModoRepasse(val label: String) {
    PESQUISAR("Pesquisar"),
    POR_PERTO("Por perto")
}

@Composable
private fun RepasseHeader(titulo: String, onVoltar: () -> Unit, subtitulo: String? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        IconButton(onClick = onVoltar) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = TextPrimary)
        }
        Column(modifier = Modifier.padding(top = 8.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
            if (subtitulo != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }
    }
    HorizontalDivider(color = Divider)
}

@Composable
private fun AvatarColega(nome: String, size: Int = 40) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .background(Color(0xFF2E7D5B), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = iniciaisDe(nome),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
    }
}

private fun iniciaisDe(nome: String): String {
    val partes = nome.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        partes.isEmpty() -> "?"
        partes.size == 1 -> partes[0].take(2).uppercase()
        else -> (partes[0].take(1) + partes[1].take(1)).uppercase()
    }
}

@Composable
private fun AvisoResponsabilidadePassa() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFFFF8E7))
            .border(1.dp, Color(0xFFE3B341), RoundedCornerShape(10.dp))
    ) {
        Box(
            Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(Color(0xFFE3A008))
        )
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = Color(0xFFB7791F), modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Ao repassar, deixa de ser responsável por estes equipamentos.",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                lineHeight = 20.sp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun CartaoPessoa(rotulo: String, colega: ColegaMock, online: Boolean = false) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .border(1.dp, Divider, RoundedCornerShape(12.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarColega(colega.nome, 44)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = rotulo.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(colega.nome, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(colega.departamento, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            if (online) {
                Text(
                    text = "ONLINE",
                    style = MaterialTheme.typography.labelSmall,
                    color = Primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .background(Color(0xFFEDF5FF), RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFFBFD7F2), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun CartaoMetadados(pedido: PedidoMock, rotuloPrazo: String = "Devolver até") {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White
    ) {
        Column(modifier = Modifier.border(1.dp, Divider, RoundedCornerShape(12.dp))) {
            LinhaMeta(Icons.Filled.Person, "Pedido", formatPedidoId(pedido.id), destaque = true)
            HorizontalDivider(color = Divider)
            LinhaMeta(Icons.Filled.CalendarMonth, rotuloPrazo, pedido.prazo)
            HorizontalDivider(color = Divider)
            LinhaMeta(Icons.Filled.LocationOn, "Local de devolução", MockData.LOCAL_DEVOLUCAO)
        }
    }
}

@Composable
private fun LinhaMeta(icon: ImageVector, label: String, value: String, destaque: Boolean = false) {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(icon, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                value,
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary,
                fontWeight = if (destaque) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun ListaEquipamentos(pedido: PedidoMock, onEquipamentoClick: (String) -> Unit = {}) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White
    ) {
        Column(modifier = Modifier.border(1.dp, Divider, RoundedCornerShape(12.dp))) {
            pedido.equipamentos.forEachIndexed { index, nome ->
                val eq = MockData.equipamentos.find { it.nome == nome }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEquipamentoClick(nome) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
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
                        Text(nome, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, color = TextPrimary)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (eq != null) "${eq.codigo} · SN ${eq.numeroSerie}" else "Equipamento do pedido",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextSecondary)
                }
                if (index < pedido.equipamentos.lastIndex) {
                    HorizontalDivider(color = Divider)
                }
            }
        }
    }
}

@Composable
private fun TituloSecao(texto: String) {
    Text(
        text = texto.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Medium,
        color = TextSecondary,
        modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)
    )
}

/** Escolher novo solicitante: Online (pesquisa) ou Por perto (QR do passante). */
@Composable
internal fun RepasseEscolherColegaScreen(
    pedido: PedidoMock,
    onBack: () -> Unit,
    onSelecionar: (ColegaMock) -> Unit
) {
    var modo by remember { mutableStateOf(ModoRepasse.PESQUISAR) }
    var pesquisa by remember { mutableStateOf("") }
    val colegas = remember { MockData.colegas.filter { it.nome != MockData.USER_NOME } }
    val filtrados = remember(pesquisa) {
        val q = pesquisa.trim().lowercase()
        if (q.isEmpty()) colegas else colegas.filter {
            it.nome.lowercase().contains(q) || it.email.lowercase().contains(q)
        }
    }

    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .background(Color.White)
    ) {
        RepasseHeader(
            titulo = "Repassar a um colega",
            onVoltar = onBack,
            subtitulo = "Pedido ${formatPedidoId(pedido.id)}"
        )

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
                Box(Modifier.width(4.dp).fillMaxHeight().background(Primary))
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = Primary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Ao repassar, deixa de ser responsável por estes equipamentos.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        lineHeight = 20.sp,
                        modifier = Modifier.weight(1f)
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
                ModoRepasse.entries.forEach { item ->
                    val selecionado = modo == item
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                width = 1.dp,
                                color = if (selecionado) Color(0xFF9FC5E8) else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .background(if (selecionado) Color(0xFFEBF4FC) else Color.White, RoundedCornerShape(10.dp))
                            .clickable { modo = item }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (selecionado) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = Primary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                item.label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (selecionado) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selecionado) Primary else TextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (modo) {
                ModoRepasse.PESQUISAR -> {
                    OutlinedTextField(
                        value = pesquisa,
                        onValueChange = { pesquisa = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextSecondary) },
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
                                        .clickable { onSelecionar(colega) }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AvatarColega(colega.nome)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(colega.nome, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                                        Text(colega.departamento, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextSecondary)
                                }
                                if (index < filtrados.lastIndex) {
                                    HorizontalDivider(color = Divider)
                                }
                            }
                        }
                    }
                }

                ModoRepasse.POR_PERTO -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Divider, RoundedCornerShape(10.dp))
                            .background(Color.White, RoundedCornerShape(10.dp))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        QrCodeMock(value = pedido.id, size = 190.dp)
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        "Código de repasse",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        codigoRepasse(pedido.id),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        "Peça ao colega para abrir Repasses e ajudas e ler este código.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("A aguardar o outro dispositivo...", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = { onSelecionar(colegas.first()) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Primary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary)
                    ) {
                        Text("Já mostrei o código")
                    }
                }
            }
        }
    }
}

/** Confirmar repasse (passante): novo solicitante, metadados, equipamentos e aviso. */
@Composable
internal fun ConfirmarRepasseScreen(
    pedido: PedidoMock,
    novoSolicitante: ColegaMock,
    onBack: () -> Unit,
    onConfirmar: () -> Unit
) {
    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        RepasseHeader(titulo = "Confirmar repasse", onVoltar = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            CartaoPessoa(rotulo = "Novo solicitante", colega = novoSolicitante, online = true)
            Spacer(modifier = Modifier.height(12.dp))
            CartaoMetadados(pedido)
            TituloSecao("Equipamentos a entregar (${pedido.equipamentos.size})")
            ListaEquipamentos(pedido)
            Spacer(modifier = Modifier.height(16.dp))
            AvisoResponsabilidadePassa()
        }

        HorizontalDivider(color = Divider)
        Surface(color = Color.White) {
            Box(modifier = Modifier.padding(16.dp)) {
                Button(
                    onClick = onConfirmar,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = Color.White)
                ) {
                    Icon(Icons.Filled.SwapHoriz, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Repassar", color = Color.White)
                }
            }
        }
    }
}

/** Espera do passante: aguarda confirmação do receptor; pode cancelar até lá. */
@Composable
internal fun RepasseAguardarScreen(
    pedido: PedidoMock,
    novoSolicitante: ColegaMock,
    onBack: () -> Unit,
    onCancelar: () -> Unit,
    onSimularConfirmacao: () -> Unit
) {
    var mostrarCancelamento by remember { mutableStateOf(false) }

    BackHandler {
        if (mostrarCancelamento) mostrarCancelamento = false else onBack()
    }

    if (mostrarCancelamento) {
        AlertDialog(
            onDismissRequest = { mostrarCancelamento = false },
            title = { Text("Cancelar o repasse?") },
            text = { Text("${novoSolicitante.nome.split(" ").first()} deixa de poder confirmar. Os equipamentos continuam em seu nome.") },
            confirmButton = {
                TextButton(onClick = onCancelar) { Text("Cancelar repasse", color = Error) }
            },
            dismissButton = {
                TextButton(onClick = { mostrarCancelamento = false }) { Text("Voltar") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        RepasseHeader(titulo = "Repasse enviado", onVoltar = onBack)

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
                    .background(RepasseAzulFundo, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.HourglassTop, contentDescription = null, tint = RepasseAzul, modifier = Modifier.size(40.dp))
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                "A aguardar confirmação de ${novoSolicitante.nome}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${novoSolicitante.nome.split(" ").first()} recebeu uma notificação. Até confirmar, continua responsável. Pode fechar este ecrã.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color.White
            ) {
                Column(modifier = Modifier.border(1.dp, Divider, RoundedCornerShape(12.dp))) {
                    LinhaMeta(Icons.Filled.Person, "Pedido", formatPedidoId(pedido.id), destaque = true)
                    HorizontalDivider(color = Divider)
                    LinhaMeta(Icons.Filled.SwapHoriz, "Novo solicitante", "${novoSolicitante.nome} · ${novoSolicitante.departamento}")
                }
            }
        }

        HorizontalDivider(color = Divider)
        Surface(color = Color.White) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onSimularConfirmacao,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Primary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary)
                ) {
                    Text("Simular: receptor confirmou")
                }
                OutlinedButton(
                    onClick = { mostrarCancelamento = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Error),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Error)
                ) {
                    Text("Cancelar repasse", color = Error)
                }
            }
        }
    }
}

/** Repasse recebido (receptor): confirmar levantamento ou recusar/cancelar. */
@Composable
internal fun RepasseRecebidoScreen(
    repasse: RepasseMock,
    onBack: () -> Unit,
    onConfirmarLevantamento: () -> Unit,
    onRecusar: () -> Unit
) {
    var mostrarRecusa by remember { mutableStateOf(false) }

    BackHandler {
        if (mostrarRecusa) mostrarRecusa = false else onBack()
    }

    if (mostrarRecusa) {
        AlertDialog(
            onDismissRequest = { mostrarRecusa = false },
            title = { Text("Recusar o repasse?") },
            text = { Text("Os equipamentos continuam em nome de ${repasse.passante.nome}.") },
            confirmButton = {
                TextButton(onClick = onRecusar) { Text("Recusar", color = Error) }
            },
            dismissButton = {
                TextButton(onClick = { mostrarRecusa = false }) { Text("Voltar") }
            }
        )
    }

    val pedido = repasse.pedido
    val primeiroNome = repasse.passante.nome.split(" ").first()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        RepasseHeader(titulo = "Repasse recebido", onVoltar = onBack)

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
                Box(Modifier.width(4.dp).fillMaxHeight().background(Primary))
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = Primary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Ao confirmar o levantamento, passa a responsável por estes equipamentos.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        lineHeight = 20.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            CartaoPessoa(rotulo = "Passante", colega = repasse.passante)
            Spacer(modifier = Modifier.height(12.dp))
            CartaoMetadados(pedido)
            TituloSecao("Equipamentos (${pedido.equipamentos.size})")
            Text(
                text = "$primeiroNome repassa-lhe este pedido para levantar/receber.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            ListaEquipamentos(pedido)
        }

        HorizontalDivider(color = Divider)
        Surface(shadowElevation = 8.dp, color = Color.White) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onConfirmarLevantamento,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = Color.White)
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Confirmar levantamento", color = Color.White)
                }
                OutlinedButton(
                    onClick = { mostrarRecusa = true },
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

/**
 * Repasse ativo do receptor (novo solicitante): pode Devolver (QR+número, via
 * fluxo de devolução existente) e Repassar de novo. Sem saídas de ajudador.
 */
@Composable
internal fun RepasseAtivoScreen(
    repasse: RepasseMock,
    onVoltar: () -> Unit,
    onRepassarDeNovo: () -> Unit
) {
    val pedido = repasse.pedido
    val passante = repasse.passante
    val primeiroNome = passante.nome.split(" ").first()
    var equipamentoSelecionado by remember { mutableStateOf<String?>(null) }
    var aDevolver by remember { mutableStateOf(false) }

    BackHandler(enabled = equipamentoSelecionado != null) {
        equipamentoSelecionado = null
    }

    if (aDevolver) {
        ReturnScreen(pedido = pedido, onFechar = { aDevolver = false })
        return
    }

    if (equipamentoSelecionado != null) {
        EquipmentDetailScreen(
            nome = equipamentoSelecionado!!,
            equipamento = MockData.equipamentos.find { it.nome == equipamentoSelecionado },
            problemaReportado = null,
            onBack = { equipamentoSelecionado = null },
            onReportar = { _, _ -> }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        RepasseHeader(titulo = "Repasse de $primeiroNome", onVoltar = onVoltar)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BadgeRepasse(
                    icon = Icons.Filled.SwapHoriz,
                    texto = "REPASSE DE ${primeiroNome.uppercase()}",
                    bg = RepasseAzulFundo,
                    fg = RepasseAzul
                )
                BadgeRepasse(
                    icon = Icons.Filled.Check,
                    texto = "NORMAL",
                    bg = Color(0xFFE6F4EA),
                    fg = Color(0xFF2E7D32)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFEDF5FF))
                    .border(1.dp, Color(0xFF9FC5E8), RoundedCornerShape(10.dp))
            ) {
                Box(Modifier.width(4.dp).fillMaxHeight().background(Primary))
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = Primary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Passa a responsável pelos equipamentos de $primeiroNome. A responsabilidade é agora sua.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        lineHeight = 20.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color.White
            ) {
                Column(modifier = Modifier.border(1.dp, Divider, RoundedCornerShape(12.dp))) {
                    LinhaMeta(Icons.Filled.Person, "Passante", "${passante.nome} · ${passante.departamento}")
                    HorizontalDivider(color = Divider)
                    LinhaMeta(Icons.Filled.Person, "Pedido", formatPedidoId(pedido.id), destaque = true)
                    HorizontalDivider(color = Divider)
                    LinhaMeta(Icons.Filled.CalendarMonth, "Devolver até", pedido.prazo)
                    HorizontalDivider(color = Divider)
                    LinhaMeta(Icons.Filled.LocationOn, "Local de devolução", MockData.LOCAL_DEVOLUCAO)
                }
            }

            TituloSecao("Equipamentos (${pedido.equipamentos.size})")
            ListaEquipamentos(pedido) { equipamentoSelecionado = it }

            TituloSecao("Acompanhamento")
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
                    EventoRepasse(
                        icon = Icons.AutoMirrored.Filled.Send,
                        texto = "Repassado por ${passante.nome}",
                        registro = "Registado por ${passante.nome} · ${pedido.registadoEm} · Online"
                    )
                    LinhaTimelineRepasse()
                    EventoRepasse(
                        icon = Icons.Filled.CheckCircle,
                        texto = "Confirmado por ${MockData.USER_NOME}",
                        registro = "Registado por ${MockData.USER_NOME} · agora · Levantamento (comprovativo)",
                        ultimo = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Devolução ao DTI pendente — feita por si, já como responsável.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        HorizontalDivider(color = Divider)
        Surface(shadowElevation = 8.dp, color = Color.White) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { aDevolver = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = Color.White)
                ) {
                    Icon(Icons.Filled.MoveToInbox, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Devolver", color = Color.White)
                }
                OutlinedButton(
                    onClick = onRepassarDeNovo,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Primary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary)
                ) {
                    Icon(Icons.Filled.SwapHoriz, contentDescription = null, tint = Primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Repassar", color = Primary)
                }
            }
        }
    }
}

@Composable
private fun BadgeRepasse(icon: ImageVector, texto: String, bg: Color, fg: Color) {
    Row(
        modifier = Modifier
            .background(bg, RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(texto, style = MaterialTheme.typography.labelSmall, color = fg, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun EventoRepasse(icon: ImageVector, texto: String, registro: String, ultimo: Boolean = false) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(if (ultimo) RepasseAzul else RepasseAzulFundo, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = if (ultimo) Color.White else RepasseAzul, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(texto, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(registro, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}

@Composable
private fun LinhaTimelineRepasse() {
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

/** Receptor lê o QR/código do passante (offline) e avança para o repasse recebido. */
@Composable
internal fun ReceberRepasseOfflineScreen(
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
            RepasseHeader(titulo = "Receber repasse offline", onVoltar = onBack)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF455A64))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Info, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    "Modo offline. Ligação direta com o passante, sem servidor.",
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
                manualHelper = "8 algarismos, no ecrã do passante.",
                cameraHint = "Aponte para o código QR no ecrã do passante"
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

private fun codigoRepasse(pedidoId: String): String {
    val digits = pedidoId.filter { it.isDigit() }
    val last4 = digits.takeLast(4).padStart(4, '0')
    return "2481 - $last4"
}
