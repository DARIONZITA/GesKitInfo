package ao.co.isptec.aplm.geskitinfo.ui.requests

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import ao.co.isptec.aplm.geskitinfo.ui.notifications.NotificationsScreen
import ao.co.isptec.aplm.geskitinfo.ui.returns.ReturnScreen
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.Error
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary
import ao.co.isptec.aplm.geskitinfo.ui.utls.mostrarToast

/**
 * Aba "Meus pedidos": lista filtrável por estado, com detalhe do pedido
 * e detalhe do equipamento (ecrãs reutilizáveis).
 */
@Composable
fun RequestsScreen(
    requestsViewModel: RequestsViewModel = viewModel()
) {
    val contexto = androidx.compose.ui.platform.LocalContext.current
    val uiState by requestsViewModel.uiState.collectAsStateWithLifecycle()
    val pedidoSelecionado = uiState.pedidoSelecionado
    val equipamentoSelecionado = uiState.equipamentoSelecionado

    BackHandler(
        enabled = uiState.pedidoEmDevolucao != null ||
            uiState.notificacoesAbertas ||
            equipamentoSelecionado != null ||
            pedidoSelecionado != null
    ) {
        when {
            uiState.pedidoEmDevolucao != null -> requestsViewModel.onFecharDevolucao()
            uiState.notificacoesAbertas -> requestsViewModel.onFecharNotificacoes()
            equipamentoSelecionado != null -> requestsViewModel.onVoltarDoEquipamento()
            pedidoSelecionado != null -> requestsViewModel.onFecharPedido()
        }
    }

    when {
        uiState.pedidoEmDevolucao != null -> ReturnScreen(
            pedido = uiState.pedidoEmDevolucao,
            onFechar = requestsViewModel::onFecharDevolucao
        )

        uiState.notificacoesAbertas -> NotificationsScreen(
            notificacoes = MockData.notificacoes,
            onBack = requestsViewModel::onFecharNotificacoes
        )

        equipamentoSelecionado != null -> EquipmentDetailScreen(
            nome = equipamentoSelecionado,
            equipamento = MockData.equipamentos.find { it.nome == equipamentoSelecionado },
            problemaReportado = uiState.problemasReportados[equipamentoSelecionado],
            onBack = requestsViewModel::onVoltarDoEquipamento,
            onReportar = { tipo, descricao ->
                mostrarToast(contexto, "Problema reportado.")
                requestsViewModel.onReportarProblema(equipamentoSelecionado, tipo, descricao)
            }
        )

        pedidoSelecionado != null -> PedidoDetailScreen(
            pedido = pedidoSelecionado,
            onBack = requestsViewModel::onFecharPedido,
            problemasReportados = uiState.problemasReportados,
            onEquipamentoClick = requestsViewModel::onAbrirEquipamento,
            onDevolver = { requestsViewModel.onDevolver(pedidoSelecionado) }
        )

        else -> {
            val pedidos = requestsViewModel.pedidos()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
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
                    Spacer(modifier = Modifier.weight(1f))
                    NotificacoesButton(
                        contagem = MockData.notificacoes.size,
                        onClick = requestsViewModel::onAbrirNotificacoes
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

/** Botão de notificações do cabeçalho, com contador de avisos. */
@Composable
private fun NotificacoesButton(contagem: Int, onClick: () -> Unit) {
    Box(contentAlignment = Alignment.Center) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = Icons.Filled.Notifications,
                contentDescription = "Notificações",
                tint = TextPrimary
            )
        }
        if (contagem > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-6).dp, y = 6.dp)
                    .size(16.dp)
                    .background(Error, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$contagem",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnPrimary
                )
            }
        }
    }
}
