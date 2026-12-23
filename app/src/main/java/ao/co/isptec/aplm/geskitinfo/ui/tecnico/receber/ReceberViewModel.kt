package ao.co.isptec.aplm.geskitinfo.ui.tecnico.receber

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.geskitinfo.data.model.EstadoEntrega
import ao.co.isptec.aplm.geskitinfo.data.model.EstadoPedido
import ao.co.isptec.aplm.geskitinfo.data.repository.RepositorioDemo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class ReceberViewModel : ViewModel() {

    private val consultaPesquisa = MutableStateFlow("")
    private val lanternaAtiva = MutableStateFlow(false)

    val uiState: StateFlow<ReceberUiState> = combine(
        RepositorioDemo.pedidos,
        consultaPesquisa,
        lanternaAtiva,
    ) { pedidos, pesquisa, lanterna ->
        val agora = System.currentTimeMillis()
        val termo = pesquisa.trim().lowercase()

        val itens = pedidos
            .filter { it.estado == EstadoPedido.PENDENTE }
            .filter { pedido ->
                termo.isEmpty() ||
                    pedido.codigo.lowercase().contains(termo) ||
                    pedido.solicitante.lowercase().contains(termo) ||
                    pedido.departamento.codigo.lowercase().contains(termo)
            }
            .map { pedido ->
                PedidoReceberItem(
                    pedido = pedido,
                    estadoEntrega = pedido.estadoEntrega(agora),
                    diasEmAtraso = pedido.diasEmAtraso(agora),
                )
            }
            .sortedWith(
                compareByDescending<PedidoReceberItem> { it.estadoEntrega == EstadoEntrega.ATRASADA }
                    .thenByDescending { it.diasEmAtraso }
            )

        ReceberUiState(
            consultaPesquisa = pesquisa,
            pedidosPendentes = itens,
            lanternaAtiva = lanterna,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ReceberUiState(),
    )

    fun onPesquisaChange(valor: String) {
        consultaPesquisa.value = valor
    }

    fun onAlternarLanterna() {
        lanternaAtiva.value = !lanternaAtiva.value
    }

    /** Na Etapa 2 simula a leitura do código QR escolhendo o primeiro pedido pendente disponível. */
    fun simularLeituraCodigo(): String? =
        uiState.value.pedidosPendentes.firstOrNull()?.pedido?.codigo
}
