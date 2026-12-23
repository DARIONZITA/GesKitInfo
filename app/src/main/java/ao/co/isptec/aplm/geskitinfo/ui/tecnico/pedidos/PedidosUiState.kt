package ao.co.isptec.aplm.geskitinfo.ui.tecnico.pedidos

import ao.co.isptec.aplm.geskitinfo.data.model.EstadoPedido
import ao.co.isptec.aplm.geskitinfo.data.model.Pedido

enum class FiltroPedidos(val rotulo: String, val estado: EstadoPedido?) {
    TODOS("Todos", null),
    PENDENTES("Pendentes", EstadoPedido.PENDENTE),
    DEVOLVIDOS("Devolvidos", EstadoPedido.DEVOLVIDO),
    REPASSADOS("Repassados", EstadoPedido.REPASSADO),
    ARQUIVADOS("Arquivados", EstadoPedido.ARQUIVADO),
}

data class PedidoListaItem(
    val pedido: Pedido,
    val atrasado: Boolean,
    val diasEmAtraso: Int,
)

data class PedidosUiState(
    val consultaPesquisa: String = "",
    val filtroSelecionado: FiltroPedidos = FiltroPedidos.TODOS,
    val contagens: Map<FiltroPedidos, Int> = emptyMap(),
    val pedidosVisiveis: List<PedidoListaItem> = emptyList(),
)
