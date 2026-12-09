package ao.co.isptec.aplm.geskitinfo.ui.help

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.VolunteerActivism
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.co.isptec.aplm.geskitinfo.data.mock.AjudaMock
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.ui.equipment.InfoLinha
import ao.co.isptec.aplm.geskitinfo.ui.equipment.iconForEquipamento
import ao.co.isptec.aplm.geskitinfo.ui.pickup.formatPedidoId
import ao.co.isptec.aplm.geskitinfo.ui.theme.AjudaPurple
import ao.co.isptec.aplm.geskitinfo.ui.theme.AjudaPurpleDark
import ao.co.isptec.aplm.geskitinfo.ui.theme.AjudaPurpleSoft
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.Error
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary
import ao.co.isptec.aplm.geskitinfo.ui.utls.ConfirmarAcaoDialog

/**
 * "Rever pedido de ajuda": um colega pede ajuda para devolver o pedido dele.
 * O utilizador pode aceitar (passa a ajudar) ou recusar (apenas UI/mock).
 */
@Composable
internal fun AjudaRecebidaScreen(
    ajuda: AjudaMock,
    onVoltar: () -> Unit,
    onRecusar: () -> Unit,
    onAceitar: () -> Unit
) {
    val pedido = ajuda.pedido
    val solicitante = ajuda.solicitante
    var mostrarConfirmar by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        HelpHeader(titulo = "Pedido de ajuda", onVoltar = onVoltar)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Filled.VolunteerActivism,
                    contentDescription = null,
                    tint = AjudaPurple,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Na ajuda, devolve os equipamentos ao DTI em nome do colega, " +
                        "mas a responsabilidade continua do solicitante.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    lineHeight = 20.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, Divider)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AjudaAvatar(nome = solicitante.nome, size = 44)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = solicitante.nome,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary
                            )
                            Text(
                                text = solicitante.departamento,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Pede-lhe ajuda para devolver " +
                            if (pedido.equipamentos.size == 1) "1 equipamento."
                            else "${pedido.equipamentos.size} equipamentos.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, Divider)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    InfoLinha("Pedido", formatPedidoId(pedido.id), destaque = true)
                    HorizontalDivider(color = Divider)
                    InfoLinha(
                        "Prazo de devolução",
                        if (pedido.atrasado) "${pedido.prazo} (em atraso)" else pedido.prazo
                    )
                    InfoLinha("Local de devolução", MockData.LOCAL_DEVOLUCAO)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Confira os equipamentos (${pedido.equipamentos.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Divider, RoundedCornerShape(10.dp))
                    .background(Color.White, RoundedCornerShape(10.dp))
            ) {
                pedido.equipamentos.forEachIndexed { index, nome ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = iconForEquipamento(nome),
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = nome,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary
                        )
                    }
                    if (index < pedido.equipamentos.lastIndex) {
                        HorizontalDivider(color = Divider)
                    }
                }
            }
        }

        HorizontalDivider(color = Divider)
        Surface(shadowElevation = 8.dp, color = Color.White) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Ao aceitar, fica responsável por devolver estes equipamentos ao DTI. " +
                        "A responsabilidade do pedido continua do solicitante.",
                    style = MaterialTheme.typography.bodySmall,
                    color = AjudaPurpleDark,
                    lineHeight = 18.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AjudaPurpleSoft, RoundedCornerShape(8.dp))
                        .padding(12.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row {
                    OutlinedButton(
                        onClick = onRecusar,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Error),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Error)
                    ) {
                        Text("Recusar")
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = { mostrarConfirmar = true },
                        modifier = Modifier.weight(1.7f),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Primary,
                            contentColor = OnPrimary
                        )
                    ) {
                        Text("Aceitar ajuda")
                    }
                }
            }
        }
    }

    if (mostrarConfirmar) {
        ConfirmarAcaoDialog(
            titulo = "Aceitar ajuda",
            mensagem = "Vai ficar responsável por devolver os equipamentos de " +
                "${solicitante.nome} ao DTI. A responsabilidade do pedido continua do " +
                "solicitante. Aceita ajudar?",
            textoConfirmar = "Aceitar",
            onConfirmar = {
                mostrarConfirmar = false
                onAceitar()
            },
            onDismiss = { mostrarConfirmar = false }
        )
    }
}
