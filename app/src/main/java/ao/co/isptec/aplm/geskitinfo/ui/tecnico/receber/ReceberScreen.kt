package ao.co.isptec.aplm.geskitinfo.ui.tecnico.receber

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ao.co.isptec.aplm.geskitinfo.data.model.Departamento
import ao.co.isptec.aplm.geskitinfo.data.model.Equipamento
import ao.co.isptec.aplm.geskitinfo.data.model.EstadoEntrega
import ao.co.isptec.aplm.geskitinfo.data.model.EstadoPedido
import ao.co.isptec.aplm.geskitinfo.data.model.Pedido
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.CampoPesquisa
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.EtiquetaEntrega
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.LeitorQrSimulado
import ao.co.isptec.aplm.geskitinfo.ui.theme.Background
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.GesKitInfoTheme
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary

@Composable
fun ReceberScreen(
    receberViewModel: ReceberViewModel = viewModel(),
    onVoltar: () -> Unit = {},
    onPedidoSelecionado: (String) -> Unit = {},
) {
    val uiState by receberViewModel.uiState.collectAsStateWithLifecycle()

    ReceberContent(
        uiState = uiState,
        onVoltar = onVoltar,
        onPesquisaChange = receberViewModel::onPesquisaChange,
        onAlternarLanterna = receberViewModel::onAlternarLanterna,
        onSimularLeitura = {
            receberViewModel.simularLeituraCodigo()?.let(onPedidoSelecionado)
        },
        onPedidoClick = onPedidoSelecionado,
    )
}

@Composable
private fun ReceberContent(
    uiState: ReceberUiState,
    onVoltar: () -> Unit,
    onPesquisaChange: (String) -> Unit,
    onAlternarLanterna: () -> Unit,
    onSimularLeitura: () -> Unit,
    onPedidoClick: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
    ) {
        BarraSuperiorReceber(onVoltar = onVoltar)

        LeitorQrSimulado(
            instrucao = "Leia o código no telemóvel do solicitante",
            lanternaAtiva = uiState.lanternaAtiva,
            onSimularLeitura = onSimularLeitura,
            onAlternarLanterna = onAlternarLanterna,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            CampoPesquisa(
                valor = uiState.consultaPesquisa,
                onValorChange = onPesquisaChange,
                placeholder = "Ou pesquise: número ou nome",
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "PEDIDOS PENDENTES (${uiState.pedidosPendentes.size})",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp,
                color = TextSecondary,
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (uiState.pedidosPendentes.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Divider),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    val mensagem = if (uiState.consultaPesquisa.isBlank()) {
                        "Não existem pedidos pendentes para recepção."
                    } else {
                        "Nenhum pedido encontrado para \"${uiState.consultaPesquisa.trim()}\"."
                    }
                    Text(
                        text = mensagem,
                        fontSize = 13.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(
                        items = uiState.pedidosPendentes,
                        key = { it.pedido.codigo },
                    ) { item ->
                        CartaoPedidoReceber(
                            item = item,
                            onClick = { onPedidoClick(item.pedido.codigo) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BarraSuperiorReceber(onVoltar: () -> Unit) {
    Surface(
        color = Color.White,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onVoltar) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar",
                        tint = TextPrimary,
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Receber equipamento",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                )
            }
            HorizontalDivider(thickness = 1.dp, color = Divider)
        }
    }
}

@Composable
private fun CartaoPedidoReceber(
    item: PedidoReceberItem,
    onClick: () -> Unit,
) {
    val pedido = item.pedido
    val qtd = pedido.equipamentos.size
    val textoItens = if (qtd == 1) "1 item" else "$qtd itens"

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Divider),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pedido.codigo,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${pedido.solicitante} · $textoItens",
                    fontSize = 13.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            EtiquetaEntrega(
                estadoEntrega = item.estadoEntrega,
                diasEmAtraso = item.diasEmAtraso,
            )
        }
    }
}

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp")
@Composable
private fun ReceberScreenPreview() {
    val eq = Equipamento("EQ-1003", "Projector Epson EB-X51", "X5LK1204588")
    val agora = 1_700_000_000_000L
    val dia = 24L * 60 * 60 * 1000
    fun mockPedido(codigo: String, nome: String, itens: Int) = Pedido(
        codigo = codigo,
        dataPedido = agora - 7 * dia,
        tecnico = "Mário Kiala",
        solicitante = nome,
        departamento = Departamento.EINF,
        dataLevantamento = agora - 7 * dia,
        prazoDevolucao = agora + dia,
        localDevolucao = "Balcão do DTI",
        equipamentos = List(itens) { eq },
        estado = EstadoPedido.PENDENTE,
    )

    GesKitInfoTheme(darkTheme = false, dynamicColor = false) {
        ReceberContent(
            uiState = ReceberUiState(
                pedidosPendentes = listOf(
                    PedidoReceberItem(mockPedido("3056 - 1842", "Ana Domingos", 2), EstadoEntrega.ATRASADA, 3),
                    PedidoReceberItem(mockPedido("2775 - 9031", "Esperança Neto", 1), EstadoEntrega.ATRASADA, 1),
                    PedidoReceberItem(mockPedido("3947 - 2815", "Joaquim Mbala", 2), EstadoEntrega.NORMAL, 0),
                    PedidoReceberItem(mockPedido("5440 - 1927", "Kátia Fernandes", 2), EstadoEntrega.NORMAL, 0),
                ),
            ),
            onVoltar = {},
            onPesquisaChange = {},
            onAlternarLanterna = {},
            onSimularLeitura = {},
            onPedidoClick = {},
        )
    }
}
