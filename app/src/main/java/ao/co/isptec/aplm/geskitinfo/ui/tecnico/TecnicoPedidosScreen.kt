package ao.co.isptec.aplm.geskitinfo.ui.tecnico

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.MoveToInbox
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.data.mock.PedidoMock
import ao.co.isptec.aplm.geskitinfo.ui.equipment.EquipmentDetailScreen
import ao.co.isptec.aplm.geskitinfo.ui.pickup.formatPedidoId
import ao.co.isptec.aplm.geskitinfo.ui.requests.PedidoCard
import ao.co.isptec.aplm.geskitinfo.ui.requests.PedidoDetailScreen
import ao.co.isptec.aplm.geskitinfo.ui.requests.PedidosEmptyState
import ao.co.isptec.aplm.geskitinfo.ui.requests.PedidosFiltroRow
import ao.co.isptec.aplm.geskitinfo.ui.requests.PedidosListPadding
import ao.co.isptec.aplm.geskitinfo.ui.theme.Error
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary
import ao.co.isptec.aplm.geskitinfo.ui.utls.ConfirmarAcaoDialog
import ao.co.isptec.aplm.geskitinfo.ui.utls.QrCodeMock
import ao.co.isptec.aplm.geskitinfo.ui.utls.mostrarToast

/**
 * Aba "Pedidos" do técnico: reutiliza [PedidosFiltroRow], [PedidoCard],
 * [PedidosEmptyState], [PedidoDetailScreen] e [EquipmentDetailScreen].
 */
@Composable
fun TecnicoPedidosScreen(
    pedidosViewModel: TecnicoPedidosViewModel,
    onIrParaReceber: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by pedidosViewModel.uiState.collectAsStateWithLifecycle()
    val pedidoSelecionado = uiState.pedidoSelecionado
    val equipamentoSelecionado = uiState.equipamentoSelecionado

    BackHandler(enabled = equipamentoSelecionado != null || pedidoSelecionado != null) {
        when {
            equipamentoSelecionado != null -> pedidosViewModel.onVoltarDoEquipamento()
            pedidoSelecionado != null -> pedidosViewModel.onFecharPedido()
        }
    }

    when {
        equipamentoSelecionado != null -> EquipmentDetailScreen(
            nome = equipamentoSelecionado,
            equipamento = MockData.equipamentos.find { it.nome == equipamentoSelecionado },
            problemaReportado = uiState.problemasReportados[equipamentoSelecionado],
            onBack = pedidosViewModel::onVoltarDoEquipamento,
            onReportar = { tipo, descricao ->
                mostrarToast(context, "Problema reportado.")
                pedidosViewModel.onReportarProblema(equipamentoSelecionado, tipo, descricao)
            }
        )

        pedidoSelecionado != null -> TecnicoPedidoDetailWrapper(
            pedido = pedidoSelecionado,
            problemasReportados = uiState.problemasReportados,
            onBack = pedidosViewModel::onFecharPedido,
            onEquipamentoClick = pedidosViewModel::onAbrirEquipamento,
            onCancelarPedido = {
                pedidosViewModel.cancelarPedido(pedidoSelecionado.id)
                mostrarToast(context, "Pedido cancelado.")
            },
            onReceberDevolucao = {
                pedidosViewModel.marcarDevolvido(pedidoSelecionado.id)
                mostrarToast(context, "Devolução registada.")
            },
            onArquivarPedido = {
                pedidosViewModel.arquivarPedido(pedidoSelecionado.id)
                mostrarToast(context, "Pedido arquivado.")
            }
        )

        else -> {
            val pedidos = pedidosViewModel.pedidosFiltrados()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TecnicoBg)
            ) {
                Column(modifier = Modifier.background(Color.White)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Pedidos",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${pedidos.size}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    HorizontalDivider(color = TecnicoBorder)
                }

                Box(
                    modifier = Modifier
                        .background(Color.White)
                        .padding(start = 16.dp, end = 16.dp, top = 10.dp)
                ) {
                    TecnicoSearchPill(
                        query = uiState.pesquisa,
                        onQueryChange = pedidosViewModel::onPesquisaChange,
                        placeholder = "Pesquisar pedido, solicitante ou equipamento"
                    )
                }

                Box(modifier = Modifier.background(Color.White)) {
                    PedidosFiltroRow(
                        selecionado = uiState.filtro,
                        onSelect = pedidosViewModel::onFiltroChange
                    )
                }
                HorizontalDivider(color = TecnicoBorder)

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
                                solicitanteLabel = pedido.solicitante,
                                onClick = { pedidosViewModel.onAbrirPedido(pedido) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TecnicoPedidoDetailWrapper(
    pedido: PedidoMock,
    problemasReportados: Map<String, ao.co.isptec.aplm.geskitinfo.data.model.ProblemaReportado>,
    onBack: () -> Unit,
    onEquipamentoClick: (String) -> Unit,
    onCancelarPedido: () -> Unit,
    onReceberDevolucao: () -> Unit,
    onArquivarPedido: () -> Unit
) {
    var mostrarQrDialog by remember { mutableStateOf(false) }
    var mostrarCancelar by remember { mutableStateOf(false) }
    var mostrarReceber by remember { mutableStateOf(false) }
    var mostrarArquivar by remember { mutableStateOf(false) }

    PedidoDetailScreen(
        pedido = pedido,
        onBack = onBack,
        problemasReportados = problemasReportados,
        onEquipamentoClick = onEquipamentoClick,
        mostrarAcoesSolicitante = false,
        bottomBarContent = when (pedido.status) {
            "AGUARDA" -> {
                {
                    Surface(color = Color.White) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { mostrarCancelar = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Error),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Error)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Cancel,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Cancelar")
                            }
                            Button(
                                onClick = { mostrarQrDialog = true },
                                modifier = Modifier
                                    .weight(1.4f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Primary,
                                    contentColor = OnPrimary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.QrCode2,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Código QR", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            "PENDENTE" -> {
                {
                    Surface(color = Color.White) {
                        Box(modifier = Modifier.padding(16.dp)) {
                            Button(
                                onClick = { mostrarReceber = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Primary,
                                    contentColor = OnPrimary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MoveToInbox,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Confirmar devolução", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            "DEVOLVIDO" -> {
                {
                    Surface(color = Color.White) {
                        Box(modifier = Modifier.padding(16.dp)) {
                            OutlinedButton(
                                onClick = { mostrarArquivar = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Primary),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Archive,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Arquivar pedido", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            else -> null
        }
    )

    if (mostrarQrDialog) {
        AlertDialog(
            onDismissRequest = { mostrarQrDialog = false },
            containerColor = Color.White,
            title = { Text("Código de levantamento") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Mostre ao solicitante para levantar o pedido.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    QrCodeMock(value = pedido.id, size = 180.dp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = formatPedidoId(pedido.id),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { mostrarQrDialog = false }) {
                    Text("Fechar", color = Primary)
                }
            }
        )
    }

    if (mostrarCancelar) {
        ConfirmarAcaoDialog(
            titulo = "Cancelar pedido",
            mensagem = "Tem a certeza que pretende cancelar o pedido ${formatPedidoId(pedido.id)} antes do levantamento?",
            textoConfirmar = "Cancelar pedido",
            destrutivo = true,
            onConfirmar = {
                mostrarCancelar = false
                onCancelarPedido()
            },
            onDismiss = { mostrarCancelar = false }
        )
    }

    if (mostrarReceber) {
        ConfirmarAcaoDialog(
            titulo = "Confirmar devolução",
            mensagem = "Confirmar a recepção dos ${pedido.equipamentos.size} equipamento(s) deste pedido?",
            textoConfirmar = "Confirmar",
            onConfirmar = {
                mostrarReceber = false
                onReceberDevolucao()
            },
            onDismiss = { mostrarReceber = false }
        )
    }

    if (mostrarArquivar) {
        ConfirmarAcaoDialog(
            titulo = "Arquivar pedido",
            mensagem = "Pretende arquivar o pedido ${formatPedidoId(pedido.id)}?",
            textoConfirmar = "Arquivar",
            onConfirmar = {
                mostrarArquivar = false
                onArquivarPedido()
            },
            onDismiss = { mostrarArquivar = false }
        )
    }
}
