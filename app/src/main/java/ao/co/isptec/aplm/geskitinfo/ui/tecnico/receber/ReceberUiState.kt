package ao.co.isptec.aplm.geskitinfo.ui.tecnico.receber

import ao.co.isptec.aplm.geskitinfo.data.model.EstadoEntrega
import ao.co.isptec.aplm.geskitinfo.data.model.Pedido

data class PedidoReceberItem(
    val pedido: Pedido,
    val estadoEntrega: EstadoEntrega,
    val diasEmAtraso: Int,
)

data class ReceberUiState(
    val consultaPesquisa: String = "",
    val pedidosPendentes: List<PedidoReceberItem> = emptyList(),
    val lanternaAtiva: Boolean = false,
)
