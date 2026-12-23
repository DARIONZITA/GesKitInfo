package ao.co.isptec.aplm.geskitinfo.ui.help

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoveToInbox
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.co.isptec.aplm.geskitinfo.data.mock.AjudaMock
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.ui.equipment.EquipmentDetailScreen
import ao.co.isptec.aplm.geskitinfo.ui.equipment.iconForEquipamento
import ao.co.isptec.aplm.geskitinfo.ui.pickup.formatPedidoId
import ao.co.isptec.aplm.geskitinfo.ui.returns.ReturnScreen
import ao.co.isptec.aplm.geskitinfo.ui.theme.AjudaPurple
import ao.co.isptec.aplm.geskitinfo.ui.theme.AjudaPurpleDark
import ao.co.isptec.aplm.geskitinfo.ui.theme.AjudaPurpleSoft
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary
import ao.co.isptec.aplm.geskitinfo.ui.utls.mostrarToast

/**
 * Ajuda aceite e em curso: mostra o estado "a ajudar", os dados do pedido,
 * os equipamentos recebidos do colega e a linha do tempo (acompanhamento).
 * Apenas UI/mock — "Devolver ao DTI"/"Não consegui devolver" são callbacks.
 */
@Composable
internal fun HelpActiveScreen(
    ajuda: AjudaMock,
    onVoltar: () -> Unit,
    onDevolver: () -> Unit = {},
    onNaoConsegui: () -> Unit = {},
    onDevolucaoSolicitanteIniciada: () -> Unit = {}
) {
    val contexto = androidx.compose.ui.platform.LocalContext.current
    val pedido = ajuda.pedido
    val solicitante = ajuda.solicitante
    val primeiroNome = solicitante.nome.split(" ").first()
    var equipamentoSelecionado by remember { mutableStateOf<String?>(null) }
    var pagina by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = equipamentoSelecionado != null) {
        equipamentoSelecionado = null
    }

    if (pagina == "devolver") {
        ReturnScreen(
            pedido = ajuda.pedido,
            onFechar = {
                mostrarToast(contexto, "Devolução ao DTI concluída.")
                pagina = null
                onDevolver()
            }
        )
        return
    }

    if (pagina == "nao-consegui") {
        HelpReturnSolicitanteScreen(
            ajuda = ajuda,
            onBack = { pagina = null },
            onConcluir = {
                mostrarToast(contexto, "Devolução ao solicitante concluída.")
                pagina = null
                onNaoConsegui()
            },
            onIniciarDevolucao = onDevolucaoSolicitanteIniciada
        )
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
        HelpHeader(titulo = "Ajuda a $primeiroNome", onVoltar = onVoltar)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp)
        ) {
            Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                BadgeAjuda(
                    icon = Icons.Filled.VolunteerActivism,
                    texto = "A AJUDAR ${primeiroNome.uppercase()}",
                    bg = AjudaPurpleSoft,
                    fg = AjudaPurpleDark
                )
                BadgeAjuda(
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
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(Primary)
                )
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Está com os equipamentos de $primeiroNome. A responsabilidade continua de $primeiroNome.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        lineHeight = 20.sp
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
                    LinhaMeta(
                        icon = Icons.Filled.Person,
                        label = "Solicitante",
                        value = "${solicitante.nome} · ${solicitante.departamento}"
                    )
                    HorizontalDivider(color = Divider)
                    LinhaMetaTexto(
                        texto = "#",
                        label = "Pedido",
                        value = formatPedidoId(pedido.id),
                        destaque = true
                    )
                    HorizontalDivider(color = Divider)
                    LinhaMeta(
                        icon = Icons.Filled.CalendarMonth,
                        label = "Devolver até",
                        value = pedido.prazo
                    )
                    HorizontalDivider(color = Divider)
                    LinhaMeta(
                        icon = Icons.Filled.LocationOn,
                        label = "Local de devolução",
                        value = MockData.LOCAL_DEVOLUCAO
                    )
                }
            }

            SecaoAjudaTitulo("Equipamentos (${pedido.equipamentos.size})")
            Surface(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color.White
            ) {
                Column(modifier = Modifier.border(1.dp, Divider, RoundedCornerShape(12.dp))) {
                    pedido.equipamentos.forEachIndexed { index, nome ->
                        val eq = MockData.equipamentos.find { it.nome == nome }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { equipamentoSelecionado = nome }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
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
                            Column(modifier = Modifier.weight(1f)) {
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
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = TextSecondary
                            )
                        }
                        if (index < pedido.equipamentos.lastIndex) {
                            HorizontalDivider(color = Divider)
                        }
                    }
                }
            }

            SecaoAjudaTitulo("Acompanhamento")
            Surface(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color.White
            ) {
                Column(
                    modifier = Modifier
                        .border(1.dp, Divider, RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    EventoTimeline(
                        icon = Icons.AutoMirrored.Filled.Send,
                        texto = "Pedido de ajuda enviado a ${MockData.USER_NOME}",
                        data = "07/12/2026, 09:50"
                    )
                    LinhaTimeline()
                    EventoTimeline(
                        icon = Icons.Filled.Check,
                        texto = "${MockData.USER_NOME} aceitou o pedido de ajuda",
                        data = "07/12/2026, 10:34"
                    )
                    LinhaTimeline()
                    EventoTimeline(
                        icon = Icons.Filled.VolunteerActivism,
                        texto = "Equipamentos entregues a ${MockData.USER_NOME}",
                        data = "07/12/2026, 10:34",
                        ultimo = true
                    )
                }
            }
        }

        HorizontalDivider(color = Divider)
        Surface(shadowElevation = 8.dp, color = Color.White) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { pagina = "devolver" },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Filled.MoveToInbox, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Devolver ao DTI", color = Color.White)
                }
                OutlinedButton(
                    onClick = { pagina = "nao-consegui" },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Primary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, tint = Primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Não consegui devolver", color = Primary)
                }
            }
        }
    }
}

@Composable
private fun BadgeAjuda(icon: ImageVector, texto: String, bg: Color, fg: Color) {
    Row(
        modifier = Modifier
            .background(bg, RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = texto,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun LinhaMeta(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
        }
    }
}

@Composable
private fun LinhaMetaTexto(texto: String, label: String, value: String, destaque: Boolean = false) {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.titleMedium,
            color = TextSecondary,
            modifier = Modifier.width(20.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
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
private fun EventoTimeline(icon: ImageVector, texto: String, data: String, ultimo: Boolean = false) {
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
            Text(text = data, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}

@Composable
private fun LinhaTimeline() {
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
