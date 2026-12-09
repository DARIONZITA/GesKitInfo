package ao.co.isptec.aplm.geskitinfo.ui.requests

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.ui.equipment.EquipmentDetailScreen
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary

/**
 * Aba "Meus pedidos": lista filtrável por estado, com detalhe do pedido
 * e detalhe do equipamento (ecrãs reutilizáveis).
 */
@Composable
fun RequestsScreen(
    requestsViewModel: RequestsViewModel = viewModel()
) {
    val uiState by requestsViewModel.uiState.collectAsStateWithLifecycle()
    val pedidoSelecionado = uiState.pedidoSelecionado
    val equipamentoSelecionado = uiState.equipamentoSelecionado

    when {
        equipamentoSelecionado != null -> EquipmentDetailScreen(
            nome = equipamentoSelecionado,
            equipamento = MockData.equipamentos.find { it.nome == equipamentoSelecionado },
            problemaReportado = uiState.problemasReportados[equipamentoSelecionado],
            onBack = requestsViewModel::onVoltarDoEquipamento,
            onReportar = { tipo, descricao ->
                requestsViewModel.onReportarProblema(equipamentoSelecionado, tipo, descricao)
            }
        )

        pedidoSelecionado != null -> PedidoDetailScreen(
            pedido = pedidoSelecionado,
            onBack = requestsViewModel::onFecharPedido,
            problemasReportados = uiState.problemasReportados,
            onEquipamentoClick = requestsViewModel::onAbrirEquipamento
        )

        else -> {
            val pedidos = requestsViewModel.pedidos()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Meus pedidos",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${pedidos.size}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                HorizontalDivider(color = Divider)

                PedidosFiltroRow(
                    selecionado = uiState.filtro,
                    onSelect = requestsViewModel::onFiltroChange
                )

                if (pedidos.isEmpty()) {
                    PedidosEmptyState(filtro = uiState.filtro)
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PedidosListPadding,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(pedidos, key = { it.id }) { pedido ->
                            PedidoCard(
                                pedido = pedido,
                                onClick = { requestsViewModel.onAbrirPedido(pedido) }
                            )
                        }
                    }
                }
            }
        }
    }
}
