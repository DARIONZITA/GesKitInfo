package ao.co.isptec.aplm.geskitinfo.ui.tecnico.pedidos

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Group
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ao.co.isptec.aplm.geskitinfo.data.model.Departamento
import ao.co.isptec.aplm.geskitinfo.data.model.Equipamento
import ao.co.isptec.aplm.geskitinfo.data.model.EstadoPedido
import ao.co.isptec.aplm.geskitinfo.data.model.Pedido
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.BarraSuperiorTecnico
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.CampoPesquisa
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.EtiquetaEstadoPedido
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.formatarDataHora
import ao.co.isptec.aplm.geskitinfo.ui.theme.Background
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.Error
import ao.co.isptec.aplm.geskitinfo.ui.theme.GesKitInfoTheme
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary

private val ChipAtivoFundo = Color(0xFFE8F1FA)
private val ChipAtivoBorda = Color(0xFFBFD7F2)
private val BordaAtrasado = Color(0xFFF2C6C6)
private val AjudadorFundo = Color(0xFFEEEAF6)
private val AjudadorTexto = Color(0xFF6A5A9A)

@Composable
fun PedidosScreen(
    pedidosViewModel: PedidosViewModel = viewModel(),
    onPedidoClick: (String) -> Unit = {},
) {
    val uiState by pedidosViewModel.uiState.collectAsStateWithLifecycle()

    PedidosContent(
        uiState = uiState,
        onPesquisaChange = pedidosViewModel::onPesquisaChange,
        onFiltroClick = pedidosViewModel::onFiltroClick,
        onAtualizarClick = pedidosViewModel::atualizarLista,
        onPedidoClick = onPedidoClick,
    )
}

@Composable
private fun PedidosContent(
    uiState: PedidosUiState,
    onPesquisaChange: (String) -> Unit,
    onFiltroClick: (FiltroPedidos) -> Unit,
    onAtualizarClick: () -> Unit,
    onPedidoClick: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
    ) {
        BarraSuperiorTecnico(
            titulo = "Pedidos",
            acaoDireita = {
                IconButton(onClick = onAtualizarClick) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Atualizar lista",
                        tint = TextPrimary,
                    )
                }
            },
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
                placeholder = "Pesquisar por número ou nome",
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 8.dp),
            ) {
                items(FiltroPedidos.entries) { filtro ->
                    val selecionado = filtro == uiState.filtroSelecionado
                    val total = uiState.contagens[filtro] ?: 0
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selecionado) ChipAtivoFundo else Color.White,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selecionado) ChipAtivoBorda else Divider,
                        ),
                        modifier = Modifier.clickable { onFiltroClick(filtro) },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (selecionado) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = Primary,
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                            }
                            Text(
                                text = "${filtro.rotulo} ($total)",
                                fontSize = 13.sp,
                                fontWeight = if (selecionado) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selecionado) Primary else TextPrimary,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (uiState.pedidosVisiveis.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Divider),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Nenhum pedido encontrado para os filtros atuais.",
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
                        items = uiState.pedidosVisiveis,
                        key = { it.pedido.codigo },
                    ) { item ->
                        CartaoPedidoLista(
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
private fun CartaoPedidoLista(
    item: PedidoListaItem,
    onClick: () -> Unit,
) {
    val pedido = item.pedido
    val textoAtraso = if (item.diasEmAtraso == 1) {
        "Em atraso há 1 dia"
    } else {
        "Em atraso há ${item.diasEmAtraso} dias"
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, if (item.atrasado) BordaAtrasado else Divider),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (item.atrasado) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(Error),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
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
                        text = "${formatarDataHora(pedido.dataPedido)} · ${pedido.solicitante}",
                        fontSize = 12.sp,
                        color = TextSecondary,
                    )
                    if (item.atrasado) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = textoAtraso,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Error,
                        )
                    } else if (pedido.comAjudador && pedido.estado == EstadoPedido.PENDENTE) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = AjudadorFundo,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Group,
                                    contentDescription = null,
                                    tint = AjudadorTexto,
                                    modifier = Modifier.size(13.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "COM AJUDADOR",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AjudadorTexto,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                EtiquetaEstadoPedido(
                    estado = pedido.estado,
                    atrasado = item.atrasado,
                )

                Spacer(modifier = Modifier.width(4.dp))

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp")
@Composable
private fun PedidosScreenPreview() {
    val eq = Equipamento("EQ-1003", "Projector Epson EB-X51", "X5LK1204588")
    val agora = 1_700_000_000_000L
    val dia = 24L * 60 * 60 * 1000
    fun mock(codigo: String, nome: String, estado: EstadoPedido, atrasado: Boolean = false, ajudador: Boolean = false) = Pedido(
        codigo = codigo,
        dataPedido = agora - 5 * dia,
        tecnico = "Mário Kiala",
        solicitante = nome,
        departamento = Departamento.EINF,
        dataLevantamento = agora - 5 * dia,
        prazoDevolucao = if (atrasado) agora - 3 * dia else agora + 2 * dia,
        localDevolucao = "Balcão do DTI",
        equipamentos = listOf(eq),
        estado = estado,
        comAjudador = ajudador,
    )

    GesKitInfoTheme(darkTheme = false, dynamicColor = false) {
        PedidosContent(
            uiState = PedidosUiState(
                contagens = mapOf(
                    FiltroPedidos.TODOS to 11,
                    FiltroPedidos.PENDENTES to 7,
                    FiltroPedidos.DEVOLVIDOS to 2,
                    FiltroPedidos.REPASSADOS to 1,
                    FiltroPedidos.ARQUIVADOS to 1,
                ),
                pedidosVisiveis = listOf(
                    PedidoListaItem(mock("3056 - 1842", "Ana Domingos", EstadoPedido.PENDENTE, atrasado = true), true, 3),
                    PedidoListaItem(mock("2775 - 9031", "Esperança Neto", EstadoPedido.PENDENTE, atrasado = true), true, 1),
                    PedidoListaItem(mock("7192 - 0463", "Domingas Chivela", EstadoPedido.PENDENTE), false, 0),
                    PedidoListaItem(mock("5440 - 1927", "Kátia Fernandes", EstadoPedido.PENDENTE, ajudador = true), false, 0),
                    PedidoListaItem(mock("8330 - 6214", "Mónica Tavares", EstadoPedido.DEVOLVIDO), false, 0),
                ),
            ),
            onPesquisaChange = {},
            onFiltroClick = {},
            onAtualizarClick = {},
            onPedidoClick = {},
        )
    }
}
