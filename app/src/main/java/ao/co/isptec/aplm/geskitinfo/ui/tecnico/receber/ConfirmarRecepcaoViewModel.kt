package ao.co.isptec.aplm.geskitinfo.ui.tecnico.receber

import androidx.lifecycle.ViewModel
import ao.co.isptec.aplm.geskitinfo.data.model.Equipamento
import ao.co.isptec.aplm.geskitinfo.data.model.Problema
import ao.co.isptec.aplm.geskitinfo.data.model.TipoProblema
import ao.co.isptec.aplm.geskitinfo.data.repository.RepositorioDemo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ConfirmarRecepcaoUiState(
    val problemasPorEquipamento: Map<String, Problema> = emptyMap(),
    val equipamentoEmReporte: Equipamento? = null,
    val tipoSelecionado: TipoProblema = TipoProblema.DANO_FISICO,
    val descricaoProblema: String = "",
)

class ConfirmarRecepcaoViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ConfirmarRecepcaoUiState())
    val uiState: StateFlow<ConfirmarRecepcaoUiState> = _uiState.asStateFlow()

    fun abrirReporte(equipamento: Equipamento) {
        val existente = _uiState.value.problemasPorEquipamento[equipamento.codigo]
        _uiState.update {
            it.copy(
                equipamentoEmReporte = equipamento,
                tipoSelecionado = existente?.tipo ?: TipoProblema.DANO_FISICO,
                descricaoProblema = existente?.descricao ?: "",
            )
        }
    }

    fun fecharReporte() {
        _uiState.update { it.copy(equipamentoEmReporte = null) }
    }

    fun onTipoChange(tipo: TipoProblema) {
        _uiState.update { it.copy(tipoSelecionado = tipo) }
    }

    fun onDescricaoChange(descricao: String) {
        _uiState.update { it.copy(descricaoProblema = descricao.take(300)) }
    }

    fun guardarReporte() {
        val state = _uiState.value
        val eq = state.equipamentoEmReporte ?: return
        val novo = Problema(
            equipamentoCodigo = eq.codigo,
            tipo = state.tipoSelecionado,
            descricao = state.descricaoProblema.trim(),
            reportadoPor = RepositorioDemo.tecnico.nome,
            dataHora = System.currentTimeMillis(),
        )
        _uiState.update {
            it.copy(
                problemasPorEquipamento = it.problemasPorEquipamento + (eq.codigo to novo),
                equipamentoEmReporte = null,
            )
        }
    }

    fun removerReporte(codigoEquipamento: String) {
        _uiState.update {
            it.copy(
                problemasPorEquipamento = it.problemasPorEquipamento - codigoEquipamento,
                equipamentoEmReporte = null,
            )
        }
    }

    fun confirmarRecepcao(codigoPedido: String) {
        val problemas = _uiState.value.problemasPorEquipamento.values.toList()
        RepositorioDemo.registarDevolucao(codigoPedido, problemas)
    }
}
