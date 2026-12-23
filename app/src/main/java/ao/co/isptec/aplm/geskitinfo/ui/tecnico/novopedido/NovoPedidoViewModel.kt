package ao.co.isptec.aplm.geskitinfo.ui.tecnico.novopedido

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.geskitinfo.data.model.Departamento
import ao.co.isptec.aplm.geskitinfo.data.model.Equipamento
import ao.co.isptec.aplm.geskitinfo.data.repository.RepositorioDemo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NovoPedidoViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        NovoPedidoUiState(localDti = RepositorioDemo.locais.value.firstOrNull { it.ehDti })
    )
    val uiState: StateFlow<NovoPedidoUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            RepositorioDemo.locais.collect { locais ->
                _uiState.update { it.copy(localDti = locais.firstOrNull { loc -> loc.ehDti }) }
            }
        }
    }

    fun alternarLanterna() {
        _uiState.update { it.copy(lanternaAtiva = !it.lanternaAtiva) }
    }

    fun simularLeituraQr() {
        val lidosCodigos = _uiState.value.equipamentosLidos.map { it.codigo }.toSet()
        val proximo = RepositorioDemo.equipamentosDisponiveis.firstOrNull { it.codigo !in lidosCodigos }

        if (proximo == null) {
            _uiState.update {
                it.copy(avisoLeitura = "Todos os equipamentos de exemplo já foram adicionados.")
            }
            return
        }

        _uiState.update {
            it.copy(
                equipamentosLidos = it.equipamentosLidos + proximo,
                avisoLeitura = null,
            )
        }
    }

    fun abrirEntradaManual() {
        _uiState.update {
            it.copy(mostrarEntradaManual = true, codigoManual = "", erroManual = null)
        }
    }

    fun fecharEntradaManual() {
        _uiState.update {
            it.copy(mostrarEntradaManual = false, erroManual = null)
        }
    }

    fun onCodigoManualChange(valor: String) {
        _uiState.update { it.copy(codigoManual = valor, erroManual = null) }
    }

    fun adicionarPorCodigoManual(codigoInformado: String = _uiState.value.codigoManual) {
        val limpo = codigoInformado.trim().uppercase()
        if (limpo.isEmpty()) {
            _uiState.update { it.copy(erroManual = "Introduza o código do equipamento.") }
            return
        }

        val jaExiste = _uiState.value.equipamentosLidos.any { it.codigo.equals(limpo, ignoreCase = true) }
        if (jaExiste) {
            _uiState.update { it.copy(erroManual = "O equipamento $limpo já está na lista.") }
            return
        }

        val equipamento = RepositorioDemo.equipamentosDisponiveis
            .firstOrNull { it.codigo.equals(limpo, ignoreCase = true) }
            ?: Equipamento(
                codigo = limpo,
                nome = "Equipamento $limpo",
                numeroSerie = "SN-$limpo",
            )

        _uiState.update {
            it.copy(
                equipamentosLidos = it.equipamentosLidos + equipamento,
                mostrarEntradaManual = false,
                codigoManual = "",
                erroManual = null,
                avisoLeitura = null,
            )
        }
    }

    fun removerEquipamento(codigo: String) {
        _uiState.update { state ->
            state.copy(
                equipamentosLidos = state.equipamentosLidos.filterNot { it.codigo == codigo },
                avisoLeitura = null,
            )
        }
    }

    fun abrirConfirmarRegisto() {
        if (_uiState.value.equipamentosLidos.isEmpty()) return
        _uiState.update { it.copy(mostrarConfirmarRegisto = true) }
    }

    fun fecharConfirmarRegisto() {
        _uiState.update { it.copy(mostrarConfirmarRegisto = false) }
    }

    fun selecionarSolicitante(solicitante: Pair<String, Departamento>) {
        _uiState.update { it.copy(solicitanteSelecionado = solicitante) }
    }

    fun confirmarRegistoPedido() {
        val state = _uiState.value
        if (state.equipamentosLidos.isEmpty()) return

        val (nomeSolicitante, departamento) = state.solicitanteSelecionado
        val pedido = RepositorioDemo.criarNovoPedido(
            equipamentos = state.equipamentosLidos,
            solicitante = nomeSolicitante,
            departamento = departamento,
        )
        _uiState.update {
            it.copy(
                mostrarConfirmarRegisto = false,
                pedidoRegistado = pedido,
                equipamentosLidos = emptyList(),
            )
        }
    }

    fun limparPedidoRegistado() {
        _uiState.update { it.copy(pedidoRegistado = null) }
    }
}
