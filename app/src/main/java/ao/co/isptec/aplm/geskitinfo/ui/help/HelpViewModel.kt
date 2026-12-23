package ao.co.isptec.aplm.geskitinfo.ui.help

import androidx.lifecycle.ViewModel
import ao.co.isptec.aplm.geskitinfo.data.mock.ColegaMock
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.data.mock.PedidoMock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ViewModel do fluxo de ajudas (apenas UI/mock): navega entre a lista da aba,
 * o pedido de ajuda, o estado "enviado" e o pedido recebido de um colega.
 */
class HelpViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HelpUiState())
    val uiState: StateFlow<HelpUiState> = _uiState.asStateFlow()

    /** Pedidos em nome do utilizador que ainda podem receber um ajudador. */
    fun pedidosParaAjuda(): List<PedidoMock> =
        MockData.pedidos.filter {
            it.status == "PENDENTE" &&
                !it.repassado &&
                it.id != MockData.ajudaRecebida.pedido.id
        }

    fun onPedirAjuda() {
        _uiState.value = HelpUiState(ecra = HelpEcra.PedirAjuda)
    }

    fun onAbrirAjudaRecebida() {
        _uiState.value = HelpUiState(ecra = HelpEcra.AjudaRecebida)
    }

    fun onEnviarPedidoAjuda(pedido: PedidoMock, ajudante: ColegaMock) {
        _uiState.value = HelpUiState(ecra = HelpEcra.AjudaEnviada(pedido, ajudante))
    }

    fun onAceitarAjuda() {
        _uiState.value = HelpUiState(ecra = HelpEcra.AjudaAceite)
    }

    fun onRecusarAjuda() {
        voltarALista()
    }

    fun onVoltar() {
        voltarALista()
    }

    private fun voltarALista() {
        _uiState.value = HelpUiState(ecra = HelpEcra.Lista)
    }
}
