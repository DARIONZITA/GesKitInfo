package ao.co.isptec.aplm.geskitinfo.ui.help

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.co.isptec.aplm.geskitinfo.data.mock.ColegaMock
import ao.co.isptec.aplm.geskitinfo.data.mock.PedidoMock
import ao.co.isptec.aplm.geskitinfo.ui.pickup.formatPedidoId
import ao.co.isptec.aplm.geskitinfo.ui.theme.AjudaPurple
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary
import ao.co.isptec.aplm.geskitinfo.ui.utls.ConfirmarAcaoDialog

/**
 * "Pedir ajuda para devolver": escolhe o pedido em nome do utilizador e o
 * colega que o vai devolver ao DTI em seu nome (apenas UI/mock).
 */
@Composable
internal fun PedirAjudaScreen(
    pedidos: List<PedidoMock>,
    colegas: List<ColegaMock>,
    onVoltar: () -> Unit,
    onEnviar: (PedidoMock, ColegaMock) -> Unit
) {
    var pedidoSelecionado by remember { mutableStateOf(pedidos.firstOrNull()) }
    var colegaSelecionado by remember { mutableStateOf<ColegaMock?>(null) }
    var mostrarConfirmar by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        HelpHeader(titulo = "Pedir ajuda para devolver", onVoltar = onVoltar)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Filled.VolunteerActivism,
                    contentDescription = null,
                    tint = AjudaPurple,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Na ajuda, o colega devolve os equipamentos ao DTI por si, " +
                        "mas a responsabilidade continua sua.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    lineHeight = 20.sp
                )
            }

            SecaoAjudaTitulo("Para que pedido quer ajuda?")
            if (pedidos.isEmpty()) {
                Text(
                    text = "Não tem equipamentos em seu nome para pedir ajuda.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .border(1.dp, Divider, RoundedCornerShape(10.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                )
            } else {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .border(1.dp, Divider, RoundedCornerShape(10.dp))
                        .background(Color.White, RoundedCornerShape(10.dp))
                ) {
                    pedidos.forEachIndexed { index, pedido ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { pedidoSelecionado = pedido }
                                .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = formatPedidoId(pedido.id),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = pedido.equipamentos.joinToString(", "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            RadioButton(
                                selected = pedidoSelecionado?.id == pedido.id,
                                onClick = { pedidoSelecionado = pedido },
                                colors = RadioButtonDefaults.colors(selectedColor = AjudaPurple)
                            )
                        }
                        if (index < pedidos.lastIndex) {
                            HorizontalDivider(color = Divider)
                        }
                    }
                }
            }

            SecaoAjudaTitulo("Quem vai ajudar?")

            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .border(1.dp, Divider, RoundedCornerShape(10.dp))
                    .background(Color.White, RoundedCornerShape(10.dp))
            ) {
                colegas.forEachIndexed { index, colega ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { colegaSelecionado = colega }
                            .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AjudaAvatar(nome = colega.nome)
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
                        RadioButton(
                            selected = colegaSelecionado?.email == colega.email,
                            onClick = { colegaSelecionado = colega },
                            colors = RadioButtonDefaults.colors(selectedColor = AjudaPurple)
                        )
                    }
                    if (index < colegas.lastIndex) {
                        HorizontalDivider(color = Divider)
                    }
                }
            }

            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "O colega recebe um pedido de ajuda e confirma na app dele. " +
                        "Até essa confirmação, o pedido continua em seu nome.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    lineHeight = 18.sp
                )
            }
        }

        HorizontalDivider(color = Divider)
        Surface(shadowElevation = 8.dp, color = Color.White) {
            Button(
                onClick = { mostrarConfirmar = true },
                enabled = pedidoSelecionado != null && colegaSelecionado != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = OnPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.VolunteerActivism,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Enviar pedido de ajuda")
            }
        }
    }

    val pedidoConfirmado = pedidoSelecionado
    val colegaConfirmado = colegaSelecionado
    if (mostrarConfirmar && pedidoConfirmado != null && colegaConfirmado != null) {
        ConfirmarAcaoDialog(
            titulo = "Enviar pedido de ajuda",
            mensagem = "Vai pedir a ${colegaConfirmado.nome} que devolva " +
                "${pedidoConfirmado.equipamentos.size} equipamento(s) do pedido " +
                "${formatPedidoId(pedidoConfirmado.id)}. Até ele confirmar, o pedido " +
                "continua em seu nome.",
            textoConfirmar = "Enviar",
            onConfirmar = {
                mostrarConfirmar = false
                onEnviar(pedidoConfirmado, colegaConfirmado)
            },
            onDismiss = { mostrarConfirmar = false }
        )
    }
}
