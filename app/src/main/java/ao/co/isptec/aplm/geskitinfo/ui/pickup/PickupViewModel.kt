package ao.co.isptec.aplm.geskitinfo.ui.pickup

import androidx.lifecycle.ViewModel
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.data.model.ProblemaReportado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PickupViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(PickupUiState())
    val uiState: StateFlow<PickupUiState> = _uiState.asStateFlow()

    fun onCodigoChange(input: String) {
        val digits = input.filter { it.isDigit() }.take(8)
        val formatted = if (digits.length > 4) {
            digits.take(4) + " " + digits.drop(4)
        } else {
            digits
        }
        _uiState.value = _uiState.value.copy(codigo = formatted)
    }

    fun onCameraPermissionResult(granted: Boolean) {
        _uiState.value = _uiState.value.copy(cameraGranted = granted)
    }

    fun onSimulateScan() {
        _uiState.value = _uiState.value.copy(codigo = "8821 4056")
    }

    fun onCameraEnabledChange(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(cameraEnabled = enabled)
    }

    fun onContinuar() {
        val digits = _uiState.value.codigo.filter { it.isDigit() }
        val pedido = MockData.pedidos.find { it.id == digits }
            ?: MockData.pedidos.first { it.status == "AGUARDA" }
        _uiState.value = _uiState.value.copy(step = PickupStep.REVIEW, pedido = pedido)
    }

    fun onVoltarParaScan() {
        _uiState.value = _uiState.value.copy(step = PickupStep.SCAN)
    }

    fun onCancelarLevantamento() {
        _uiState.value = _uiState.value.copy(
            step = PickupStep.SCAN,
            codigo = "",
            pedido = null,
            equipamentoSelecionado = null,
            equipamentoVoltaPara = PickupStep.REVIEW,
            problemasReportados = emptyMap()
        )
    }

    fun onAbrirEquipamento(nome: String) {
        _uiState.value = _uiState.value.copy(
            step = PickupStep.EQUIPMENT_DETAIL,
            equipamentoSelecionado = nome,
            equipamentoVoltaPara = _uiState.value.step
        )
    }

    fun onVoltarDoEquipamento() {
        _uiState.value = _uiState.value.copy(step = _uiState.value.equipamentoVoltaPara)
    }

    fun onAbrirPedido() {
        if (_uiState.value.pedido == null) return
        _uiState.value = _uiState.value.copy(step = PickupStep.PEDIDO_DETAIL)
    }

    fun onVoltarDoPedido() {
        _uiState.value = _uiState.value.copy(step = PickupStep.SUCCESS)
    }

    fun onConfirmarLevantamento() {
        if (_uiState.value.pedido == null) return
        _uiState.value = _uiState.value.copy(step = PickupStep.SUCCESS)
    }

    fun onFecharSucesso() {
        _uiState.value = PickupUiState()
    }

    fun onReportarProblema(nome: String, tipo: String, descricao: String) {
        val atual = _uiState.value.problemasReportados.toMutableMap()
        atual[nome] = ProblemaReportado(tipo = tipo, descricao = descricao)
        _uiState.value = _uiState.value.copy(problemasReportados = atual)
    }
}
