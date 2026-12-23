package ao.co.isptec.aplm.geskitinfo.ui.returns

import androidx.lifecycle.ViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ReturnViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ReturnUiState())
    val uiState: StateFlow<ReturnUiState> = _uiState.asStateFlow()

    /** Simula a leitura do código pelo técnico e a recepção dos equipamentos. */
    fun onConfirmarDevolucao() {
        if (_uiState.value.devolucaoConfirmada) return
        _uiState.value = ReturnUiState(
            devolucaoConfirmada = true,
            devolvidoEm = SimpleDateFormat("dd/MM/yyyy, HH:mm", Locale.getDefault()).format(Date())
        )
    }
}
