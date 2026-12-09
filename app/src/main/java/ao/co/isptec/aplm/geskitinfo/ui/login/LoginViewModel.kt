package ao.co.isptec.aplm.geskitinfo.ui.login

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LoginViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.value = _uiState.value.copy(email = email)
    }

    fun onPasswordVisibleChange() {
        _uiState.value = _uiState.value.copy(
            passwordVisible = !_uiState.value.passwordVisible
        )
    }

    fun onPasswordChange(password: String) {
        _uiState.value = _uiState.value.copy(password = password)
    }

    fun onPerfilChange(perfil: String) {
        _uiState.value = _uiState.value.copy(perfil = perfil)
    }

    /** Entrada apenas UI/mock: não valida campos, avança para o perfil selecionado. */
    fun login(): Boolean {
        _uiState.value = _uiState.value.copy(errorMessage = null)
        return true
    }
}