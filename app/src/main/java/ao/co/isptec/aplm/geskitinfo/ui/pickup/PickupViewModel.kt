package ao.co.isptec.aplm.geskitinfo.ui.pickup

import androidx.lifecycle.ViewModel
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
        _uiState.value = _uiState.value.copy(codigo = "3056 1842")
    }

    fun onCameraEnabledChange(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(cameraEnabled = enabled)
    }
}
