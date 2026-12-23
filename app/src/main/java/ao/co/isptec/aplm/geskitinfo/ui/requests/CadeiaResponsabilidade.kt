package ao.co.isptec.aplm.geskitinfo.ui.requests

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.data.mock.PedidoMock
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary

/** Passo da cadeia de responsabilidade (levantamento ou repasse). */
private data class PassoCustodia(
    val nome: String,
    val departamento: String,
    val via: String,
    val quando: String
)

/**
 * Cadeia de responsabilidade de um pedido repassado: quem levantou e quem
 * é o responsável atual, com o momento de cada passagem.
 */
@Composable
fun CadeiaResponsabilidade(pedido: PedidoMock) {
    val passos = buildList {
        add(
            PassoCustodia(
                nome = MockData.USER_NOME,
                departamento = MockData.USER_DEPARTAMENTO,
                via = "Levantamento no balcão",
                quando = pedido.levantadoEm
            )
        )
        add(
            PassoCustodia(
                nome = pedido.responsavel ?: "—",
                departamento = pedido.responsavelDepartamento ?: "—",
                via = "Repasse",
                quando = pedido.repassadoEm ?: "—"
            )
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Divider)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            passos.forEachIndexed { index, passo ->
                val atual = index == passos.lastIndex
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(32.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(if (atual) Primary else Color(0xFFEEEEEE), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (atual) OnPrimary else TextSecondary
                            )
                        }
                        if (!atual) {
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .height(44.dp)
                                    .background(Divider)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.padding(top = 2.dp)) {
                        Text(
                            text = if (atual) "${passo.nome} · Atual" else passo.nome,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (atual) FontWeight.SemiBold else FontWeight.Normal,
                            color = TextPrimary
                        )
                        Text(
                            text = passo.departamento,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "${passo.via} · ${passo.quando}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}
