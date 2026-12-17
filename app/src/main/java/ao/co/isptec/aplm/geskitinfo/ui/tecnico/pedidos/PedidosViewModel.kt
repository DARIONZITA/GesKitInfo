package ao.co.isptec.aplm.geskitinfo.ui.tecnico.pedidos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.geskitinfo.data.model.EstadoEntrega
import ao.co.isptec.aplm.geskitinfo.data.repository.RepositorioDemo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class PedidosViewModel : ViewModel() {

    private val consultaPesquisa = MutableStateFlow("")
    private val filtroSelecionado = MutableStateFlow(FiltroPedidos.TODOS)
    private val relogioAtual = MutableStateFlow(System.currentTimeMillis())

    val uiState: StateFlow<PedidosUiState> = combine(
        RepositorioDemo.pedidos,
        consultaPesquisa,
        filtroSelecionado,
        relogioAtual,
    ) { pedidos, pesquisa, filtro, agora ->
        val contagens = FiltroPedidos.entries.associateWith { itemFiltro ->
            if (itemFiltro.estado == null) {
                pedidos.size
            } else {
                pedidos.count { it.estado == itemFiltro.estado }
            }
        }

        val termo = pesquisa.trim().lowercase()
        val visiveis = pedidos
            .filter { filtro.estado == null || it.estado == filtro.estado }
            .filter { pedido ->
                termo.isEmpty() ||
                    pedido.codigo.lowercase().contains(termo) ||
                    pedido.solicitante.lowercase().contains(termo) ||
                    pedido.responsavelActual.lowercase().contains(termo) ||
                    pedido.departamento.codigo.lowercase().contains(termo)
            }
            .map { pedido ->
                PedidoListaItem(
                    pedido = pedido,
                    atrasado = pedido.estadoEntrega(agora) == EstadoEntrega.ATRASADA,
                    diasEmAtraso = pedido.diasEmAtraso(agora),
                )
            }
            .sortedWith(
                compareByDescending<PedidoListaItem> { it.atrasado }
                    .thenByDescending { it.diasEmAtraso }
                    .thenByDescending { it.pedido.dataPedido }
            )

        PedidosUiState(
            consultaPesquisa = pesquisa,
            filtroSelecionado = filtro,
            contagens = contagens,
            pedidosVisiveis = visiveis,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PedidosUiState(),
    )

    fun onPesquisaChange(valor: String) {
        consultaPesquisa.value = valor
    }

    fun onFiltroClick(filtro: FiltroPedidos) {
        filtroSelecionado.value = filtro
    }

    fun atualizarLista() {
        relogioAtual.value = System.currentTimeMillis()
    }
}
