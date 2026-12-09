package ao.co.isptec.aplm.geskitinfo.ui.requests

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.MoveToInbox
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.data.mock.PedidoMock
import ao.co.isptec.aplm.geskitinfo.data.model.ProblemaReportado
import ao.co.isptec.aplm.geskitinfo.ui.equipment.InfoLinha
import ao.co.isptec.aplm.geskitinfo.ui.equipment.ProblemTag
import ao.co.isptec.aplm.geskitinfo.ui.equipment.iconForEquipamento
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary
import ao.co.isptec.aplm.geskitinfo.ui.utls.ConfirmarAcaoDialog

/**
 * Detalhe de um pedido, mostrado apenas com dados mock.
 * Ecrã autónomo para poder ser aberto a partir de qualquer fluxo
 * (Sucesso do levantamento, Meus pedidos, Repasses e ajudas).
 */
@Composable
fun PedidoDetailScreen(
    pedido: PedidoMock?,
    onBack: () -> Unit,
    problemasReportados: Map<String, ProblemaReportado> = emptyMap(),
    onEquipamentoClick: (String) -> Unit = {},
    onPedirAjuda: () -> Unit = {},
    onRepassar: () -> Unit = {},
    onDevolver: () -> Unit = {},
    mostrarAcoesSolicitante: Boolean = true,
    bottomBarContent: (@Composable () -> Unit)? = null
) {
    var mostrarRepassar by remember { mutableStateOf(false) }
    var mostrarDevolver by remember { mutableStateOf(false) }
    val totalEquipamentos = pedido?.equipamentos?.size ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Voltar"
                )
            }
            Text(
                text = "Detalhe do pedido",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }
        HorizontalDivider(color = Divider)

        if (pedido == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Pedido não encontrado",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            val solicitanteNome = pedido.solicitante ?: MockData.USER_NOME
            val solicitanteDept = pedido.solicitanteDepartamento ?: MockData.USER_DEPARTAMENTO
            val responsavelAtual = if (!pedido.responsavel.isNullOrBlank()) {
                listOfNotNull(pedido.responsavel, pedido.responsavelDepartamento).joinToString(" · ")
            } else {
                "$solicitanteNome · $solicitanteDept"
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Divider)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Pedido",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatPedidoCodigo(pedido.id),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        StatusTag(pedido = pedido)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = Divider)
                    InfoLinha("Registado em", pedido.registadoEm ?: pedido.levantadoEm)
                    if (!pedido.solicitante.isNullOrBlank()) {
                        HorizontalDivider(color = Divider)
                        InfoLinha("Solicitante", listOfNotNull(pedido.solicitante, pedido.solicitanteDepartamento).joinToString(" · "))
                    }
                    HorizontalDivider(color = Divider)
                    InfoLinha("Técnico que registou", pedido.tecnico)
                    if (pedido.status != "AGUARDA" && pedido.status != "CANCELADO") {
                        HorizontalDivider(color = Divider)
                        InfoLinha("Levantado em", "${pedido.levantadoEm} · $solicitanteNome")
                    }
                    if (bottomBarContent != null) {
            HorizontalDivider(color = Divider)
            bottomBarContent()
        } else if (mostrarAcoesSolicitante && pedido.status == "PENDENTE") {
                        HorizontalDivider(color = Divider)
                        InfoLinha("Responsável atual", responsavelAtual)
                    }
                    HorizontalDivider(color = Divider)
                    InfoLinha("Equipamentos", "${pedido.equipamentos.size}")
                    if (bottomBarContent != null) {
            HorizontalDivider(color = Divider)
            bottomBarContent()
        } else if (mostrarAcoesSolicitante && pedido.status == "PENDENTE") {
                        HorizontalDivider(color = Divider)
                        InfoLinha(
                            "Prazo de devolução",
                            if (pedido.atrasado) "${pedido.prazo} (em atraso)" else pedido.prazo
                        )
                    }
                    if (pedido.status == "PENDENTE" || pedido.status == "AGUARDA") {
                        HorizontalDivider(color = Divider)
                        InfoLinha("Local de devolução", MockData.LOCAL_DEVOLUCAO)
                    }
                    if (pedido.devolvidoEm != null) {
                        HorizontalDivider(color = Divider)
                        InfoLinha("Devolvido em", pedido.devolvidoEm)
                    }
                    if (pedido.recebidoPor != null) {
                        HorizontalDivider(color = Divider)
                        InfoLinha("Recebido por", pedido.recebidoPor)
                    }
                    if (pedido.ajudador != null) {
                        HorizontalDivider(color = Divider)
                        InfoLinha(
                            "Ajuda para devolução",
                            "Devolvido por ${pedido.ajudador} em nome de $solicitanteNome"
                        )
                    }
                    if (pedido.canceladoEm != null) {
                        HorizontalDivider(color = Divider)
                        InfoLinha("Cancelado em", pedido.canceladoEm)
                    }
                    if (pedido.observacao != null) {
                        HorizontalDivider(color = Divider)
                        InfoLinha("Observações", pedido.observacao)
                    }
                }
            }

            if (pedido.atrasado) {
                Spacer(modifier = Modifier.height(12.dp))
                BannerAviso(
                    titulo = "Devolução em atraso",
                    texto = "Devolva os equipamentos no ${MockData.LOCAL_DEVOLUCAO} o quanto antes."
                )
            }

            if (pedido.repassado) {
                Spacer(modifier = Modifier.height(12.dp))
                BannerInfo(
                    texto = "Repassou estes equipamentos. O responsável atual é " +
                        "${pedido.responsavel ?: "outro utilizador"}."
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Equipamentos (${pedido.equipamentos.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Divider)
            ) {
                Column {
                    pedido.equipamentos.forEachIndexed { index, nome ->
                        val eq = MockData.equipamentos.find { it.nome == nome }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onEquipamentoClick(nome) }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color(0xFFE8F1FB), RoundedCornerShape(10.dp)),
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
                            HorizontalDivider(color = Divider)
                        }
                    }
                }
            }

            if (pedido.repassado) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Cadeia de responsabilidade",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                CadeiaResponsabilidade(pedido = pedido)
            }
        }

        if (bottomBarContent != null) {
            HorizontalDivider(color = Divider)
            bottomBarContent()
        } else if (mostrarAcoesSolicitante && pedido.status == "PENDENTE") {
            HorizontalDivider(color = Divider)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TextButton(
                    onClick = onPedirAjuda,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Icon(
                        imageVector = Icons.Filled.VolunteerActivism,
                        contentDescription = null,
                        tint = Primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Pedir ajuda para devolver",
                        color = Primary
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { mostrarRepassar = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Primary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SwapHoriz,
                            contentDescription = null,
                            tint = Primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Repassar", color = Primary)
                    }
                    Button(
                        onClick = { mostrarDevolver = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Primary,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MoveToInbox,
                            contentDescription = null,
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Devolver", color = Color.White)
                    }
                }
            }
        }
    }

    if (mostrarRepassar) {
        ConfirmarAcaoDialog(
            titulo = "Repassar equipamentos",
            mensagem = "Vai escolher um colega para repassar este pedido. " +
                "O pedido deixa de estar em seu nome.",
            textoConfirmar = "Repassar",
            onConfirmar = {
                mostrarRepassar = false
                onRepassar()
            },
            onDismiss = { mostrarRepassar = false }
        )
    }

    if (mostrarDevolver) {
        ConfirmarAcaoDialog(
            titulo = "Iniciar devolução",
            mensagem = "Vai devolver $totalEquipamentos equipamento(s) ao DTI. " +
                "Vai ser preciso ler o código no local de devolução.",
            textoConfirmar = "Iniciar",
            onConfirmar = {
                mostrarDevolver = false
                onDevolver()
            },
            onDismiss = { mostrarDevolver = false }
        )
    }
}

@Composable
private fun BannerInfo(texto: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFE8F1FB), RoundedCornerShape(8.dp))
            .border(1.dp, Color(0xFFBBDEFB), RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary
        )
    }
}

@Composable
private fun BannerAviso(titulo: String, texto: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFFEBEE), RoundedCornerShape(8.dp))
            .border(1.dp, Color(0xFFEF9A9A), RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Column {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleSmall,
                color = Color(0xFFC62828),
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = texto,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFC62828)
            )
        }
    }
}
