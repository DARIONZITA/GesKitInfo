package ao.co.isptec.aplm.geskitinfo.ui.tecnico.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.geskitinfo.data.model.EstadoEntrega
import ao.co.isptec.aplm.geskitinfo.data.model.EstadoPedido
import ao.co.isptec.aplm.geskitinfo.data.repository.RepositorioDemo
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class InicioViewModel : ViewModel() {

    val uiState: StateFlow<InicioUiState> = combine(
        RepositorioDemo.pedidos,
        RepositorioDemo.locais,
    ) { pedidos, locais ->
        val agora = System.currentTimeMillis()
        val atrasados = pedidos
            .filter { it.estadoEntrega(agora) == EstadoEntrega.ATRASADA }
            .sortedByDescending { it.diasEmAtraso(agora) }
            .map { pedido ->
                PedidoAtrasadoItem(
                    pedido = pedido,
                    diasEmAtraso = pedido.diasEmAtraso(agora),
                )
            }

        InicioUiState(
            nomeTecnico = RepositorioDemo.tecnico.nome,
            localDti = locais.firstOrNull { it.ehDti },
            pendentesCount = pedidos.count { it.estado == EstadoPedido.PENDENTE },
            atrasadosCount = atrasados.size,
            devolvidosCount = pedidos.count { it.estado == EstadoPedido.DEVOLVIDO },
            pedidosAtrasados = atrasados,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = InicioUiState(nomeTecnico = RepositorioDemo.tecnico.nome),
    )
}
