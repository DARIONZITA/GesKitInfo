package ao.co.isptec.aplm.geskitinfo.ui.requests

import androidx.lifecycle.ViewModel
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.data.mock.PedidoMock
import ao.co.isptec.aplm.geskitinfo.data.model.ProblemaReportado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RequestsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(RequestsUiState())
    val uiState: StateFlow<RequestsUiState> = _uiState.asStateFlow()

    /** Pedidos mock visíveis no filtro atual. */
    fun pedidos(): List<PedidoMock> =
        MockData.pedidos.filter { it.correspondeA(_uiState.value.filtro) }

    fun onFiltroChange(filtro: PedidosFiltro) {
        _uiState.value = _uiState.value.copy(filtro = filtro)
    }

    fun onAbrirPedido(pedido: PedidoMock) {
        _uiState.value = _uiState.value.copy(pedidoSelecionado = pedido)
    }

    fun onFecharPedido() {
        _uiState.value = _uiState.value.copy(pedidoSelecionado = null)
    }

    fun onAbrirEquipamento(nome: String) {
        _uiState.value = _uiState.value.copy(equipamentoSelecionado = nome)
    }

    fun onVoltarDoEquipamento() {
        _uiState.value = _uiState.value.copy(equipamentoSelecionado = null)
    }

    fun onDevolver(pedido: PedidoMock) {
        _uiState.value = _uiState.value.copy(pedidoEmDevolucao = pedido)
    }

    fun onFecharDevolucao() {
        _uiState.value = _uiState.value.copy(pedidoEmDevolucao = null)
    }

    fun onAbrirNotificacoes() {
        _uiState.value = _uiState.value.copy(notificacoesAbertas = true)
    }

    fun onFecharNotificacoes() {
        _uiState.value = _uiState.value.copy(notificacoesAbertas = false)
    }

    fun onReportarProblema(nome: String, tipo: String, descricao: String) {
        val atual = _uiState.value.problemasReportados.toMutableMap()
        atual[nome] = ProblemaReportado(tipo = tipo, descricao = descricao)
        _uiState.value = _uiState.value.copy(problemasReportados = atual)
    }
}
