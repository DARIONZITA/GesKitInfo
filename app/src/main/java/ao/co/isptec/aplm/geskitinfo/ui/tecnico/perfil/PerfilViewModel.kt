package ao.co.isptec.aplm.geskitinfo.ui.tecnico.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PerfilViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(PerfilUiState())
    val uiState: StateFlow<PerfilUiState> = _uiState.asStateFlow()

    fun atualizarPermissoes(
        camaraPermitida: Boolean,
        localizacaoPermitida: Boolean,
    ) {
        _uiState.update {
            it.copy(
                camaraPermitida = camaraPermitida,
                localizacaoPermitida = localizacaoPermitida,
            )
        }
    }

    fun abrirConfirmacaoLogout() {
        _uiState.update { it.copy(mostrarConfirmacaoLogout = true) }
    }

    fun fecharConfirmacaoLogout() {
        if (_uiState.value.aTerminarSessao) return
        _uiState.update { it.copy(mostrarConfirmacaoLogout = false) }
    }

    fun confirmarLogout(onConcluido: () -> Unit) {
        if (_uiState.value.aTerminarSessao) return
        viewModelScope.launch {
            _uiState.update { it.copy(aTerminarSessao = true) }
            delay(500)
            _uiState.update {
                it.copy(
                    aTerminarSessao = false,
                    mostrarConfirmacaoLogout = false,
                )
            }
            onConcluido()
        }
    }
}
