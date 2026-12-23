package ao.co.isptec.aplm.geskitinfo.ui.help

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ao.co.isptec.aplm.geskitinfo.data.mock.AjudaMock
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.ui.equipment.InfoLinha
import ao.co.isptec.aplm.geskitinfo.ui.pickup.formatPedidoId
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary
import ao.co.isptec.aplm.geskitinfo.ui.utls.SuccessHero

/** Confirmação depois de o utilizador aceitar ajudar um colega. */
@Composable
internal fun AjudaAceiteScreen(
    ajuda: AjudaMock,
    onFechar: () -> Unit
) {
    val pedido = ajuda.pedido
    val solicitante = ajuda.solicitante

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        HelpHeader(titulo = "Ajuda aceite", onVoltar = onFechar, fechar = true)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            SuccessHero(
                title = "Ajuda aceite",
                text = "Vai ajudar ${solicitante.nome} a devolver " +
                    if (pedido.equipamentos.size == 1) "1 equipamento ao DTI."
                    else "${pedido.equipamentos.size} equipamentos ao DTI.",
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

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
                        "Solicitante",
                        "${solicitante.nome} · ${solicitante.departamento}"
                    )
                    InfoLinha("Devolver até", pedido.prazo)
                    InfoLinha("Local de devolução", MockData.LOCAL_DEVOLUCAO)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Combine com ${solicitante.nome} a entrega dos equipamentos. " +
                    "A responsabilidade do pedido continua do solicitante até o DTI " +
                    "confirmar a devolução.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        HorizontalDivider(color = Divider)
        Surface(shadowElevation = 8.dp, color = Color.White) {
            Button(
                onClick = onFechar,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = OnPrimary
                )
            ) {
                Text("Fechar")
            }
        }
    }
}
