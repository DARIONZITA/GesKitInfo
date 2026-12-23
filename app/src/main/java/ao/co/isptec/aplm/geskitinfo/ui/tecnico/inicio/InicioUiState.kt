package ao.co.isptec.aplm.geskitinfo.ui.tecnico.inicio

import ao.co.isptec.aplm.geskitinfo.data.model.Local
import ao.co.isptec.aplm.geskitinfo.data.model.Pedido

data class PedidoAtrasadoItem(
    val pedido: Pedido,
    val diasEmAtraso: Int,
)

data class InicioUiState(
    val nomeTecnico: String = "",
    val localDti: Local? = null,
    val pendentesCount: Int = 0,
    val atrasadosCount: Int = 0,
    val devolvidosCount: Int = 0,
    val pedidosAtrasados: List<PedidoAtrasadoItem> = emptyList(),
)
