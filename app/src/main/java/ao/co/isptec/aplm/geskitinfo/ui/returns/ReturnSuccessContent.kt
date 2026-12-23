package ao.co.isptec.aplm.geskitinfo.ui.returns

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ao.co.isptec.aplm.geskitinfo.data.mock.PedidoMock
import ao.co.isptec.aplm.geskitinfo.ui.equipment.InfoLinha
import ao.co.isptec.aplm.geskitinfo.ui.pickup.formatPedidoId
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.utls.SuccessHero

/** Ecrã de confirmação depois de o técnico receber os equipamentos. */
@Composable
internal fun ReturnSuccessContent(
    pedido: PedidoMock,
    devolvidoEm: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SuccessHero(
            title = "Devolução concluída",
            text = "O DTI recebeu os seus equipamentos. Já não é responsável por eles.",
            modifier = Modifier.padding(top = 8.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, Divider)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                InfoLinha("Pedido", formatPedidoId(pedido.id), destaque = true)
                InfoLinha(
                    "Devolvido em",
                    devolvidoEm ?: pedido.devolvidoEm ?: "-"
                )
                InfoLinha("Recebido por", pedido.recebidoPor ?: pedido.tecnico)
                InfoLinha(
                    "Equipamentos",
                    if (pedido.equipamentos.size == 1) "1 equipamento"
                    else "${pedido.equipamentos.size} equipamentos"
                )
            }
        }
    }
}
