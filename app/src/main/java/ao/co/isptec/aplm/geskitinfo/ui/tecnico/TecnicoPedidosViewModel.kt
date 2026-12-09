package ao.co.isptec.aplm.geskitinfo.ui.tecnico

import androidx.lifecycle.ViewModel
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.data.mock.PedidoMock
import ao.co.isptec.aplm.geskitinfo.data.model.ProblemaReportado
import ao.co.isptec.aplm.geskitinfo.ui.requests.PedidosFiltro
import ao.co.isptec.aplm.geskitinfo.ui.requests.correspondeA
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class TecnicoPedidosUiState(
    val pedidos: List<PedidoMock> = MockData.pedidosTecnico,
    val filtro: PedidosFiltro = PedidosFiltro.TODOS,
    val pesquisa: String = "",
    val pedidoSelecionado: PedidoMock? = null,
    val equipamentoSelecionado: String? = null,
    val problemasReportados: Map<String, ProblemaReportado> = emptyMap()
)

class TecnicoPedidosViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(TecnicoPedidosUiState())
    val uiState: StateFlow<TecnicoPedidosUiState> = _uiState.asStateFlow()

    fun pedidosFiltrados(): List<PedidoMock> {
        val s = _uiState.value
        val q = s.pesquisa.trim()
        return s.pedidos.filter { pedido ->
            val matchFiltro = pedido.correspondeA(s.filtro)
            val matchQuery = q.isEmpty() ||
                pedido.id.contains(q, ignoreCase = true) ||
                (pedido.solicitante?.contains(q, ignoreCase = true) == true) ||
                pedido.equipamentos.any { it.contains(q, ignoreCase = true) }
            matchFiltro && matchQuery
        }
    }

    fun onFiltroChange(filtro: PedidosFiltro) {
        _uiState.value = _uiState.value.copy(filtro = filtro)
    }

    fun onPesquisaChange(query: String) {
        _uiState.value = _uiState.value.copy(pesquisa = query)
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

    fun onReportarProblema(nome: String, tipo: String, descricao: String) {
        val atual = _uiState.value.problemasReportados.toMutableMap()
        atual[nome] = ProblemaReportado(tipo = tipo, descricao = descricao)
        _uiState.value = _uiState.value.copy(problemasReportados = atual)
    }

    fun adicionarPedido(pedido: PedidoMock) {
        _uiState.value = _uiState.value.copy(
            pedidos = listOf(pedido) + _uiState.value.pedidos
        )
    }

    fun encontrarPedidoPorCodigo(codigo8Digitos: String): PedidoMock? {
        val digits = codigo8Digitos.filter { it.isDigit() }
        return _uiState.value.pedidos.find { it.id == digits }
            ?: MockData.pedidos.find { it.id == digits }
    }

    fun marcarDevolvido(pedidoId: String, devolvidoEm: String = "09/12/2026, 10:50"): PedidoMock? {
        var atualizado: PedidoMock? = null
        val novaLista = _uiState.value.pedidos.map { p ->
            if (p.id == pedidoId) {
                p.copy(
                    status = "DEVOLVIDO",
                    atrasado = false,
                    devolvidoEm = devolvidoEm,
                    recebidoPor = MockData.TECNICO_NOME
                ).also { atualizado = it }
            } else p
        }
        _uiState.value = _uiState.value.copy(
            pedidos = novaLista,
            pedidoSelecionado = if (_uiState.value.pedidoSelecionado?.id == pedidoId) atualizado else _uiState.value.pedidoSelecionado
        )
        return atualizado
    }

    fun cancelarPedido(pedidoId: String) {
        var atualizado: PedidoMock? = null
        val novaLista = _uiState.value.pedidos.map { p ->
            if (p.id == pedidoId) {
                p.copy(
                    status = "CANCELADO",
                    canceladoEm = "09/12/2026, 10:50",
                    observacao = "Cancelado pelo técnico antes do levantamento."
                ).also { atualizado = it }
            } else p
        }
        _uiState.value = _uiState.value.copy(
            pedidos = novaLista,
            pedidoSelecionado = if (_uiState.value.pedidoSelecionado?.id == pedidoId) atualizado else _uiState.value.pedidoSelecionado
        )
    }

    fun arquivarPedido(pedidoId: String) {
        var atualizado: PedidoMock? = null
        val novaLista = _uiState.value.pedidos.map { p ->
            if (p.id == pedidoId) {
                p.copy(
                    status = "ARQUIVADO",
                    observacao = p.observacao ?: "Pedido arquivado após confirmação da devolução."
                ).also { atualizado = it }
            } else p
        }
        _uiState.value = _uiState.value.copy(
            pedidos = novaLista,
            pedidoSelecionado = if (_uiState.value.pedidoSelecionado?.id == pedidoId) atualizado else _uiState.value.pedidoSelecionado
        )
    }
}
