package ao.co.isptec.aplm.geskitinfo.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.value = _uiState.value.copy(email = email)
    }

    fun onPasswordVisibleChange() {
        _uiState.value = _uiState.value.copy(
            passwordVisible = !_uiState.value.passwordVisible,
        )
    }

    fun onPasswordChange(password: String) {
        _uiState.value = _uiState.value.copy(password = password)
    }

    fun onPerfilChange(perfil: String) {
        _uiState.value = _uiState.value.copy(perfil = perfil)
    }

    /** Entrada apenas UI/mock: não valida campos, avança para o perfil selecionado. */
    fun login(onSuccess: (String) -> Unit) {
        val perfil = _uiState.value.perfil
        processarEntrada(
            mensagemConfirmacao = if (perfil == "tecnico") {
                "Sessão iniciada como Técnico."
            } else {
                "Sessão iniciada como Solicitante."
            },
            perfil = perfil,
            onSuccess = onSuccess,
        )
    }

    fun loginComGoogle(onSuccess: (String) -> Unit) {
        val perfil = _uiState.value.perfil
        processarEntrada(
            mensagemConfirmacao = if (perfil == "tecnico") {
                "Conta Google validada! A entrar como Técnico."
            } else {
                "Conta Google validada! A entrar como Solicitante."
            },
            perfil = perfil,
            onSuccess = onSuccess,
        )
    }

    private fun processarEntrada(
        mensagemConfirmacao: String,
        perfil: String,
        onSuccess: (String) -> Unit,
    ) {
        if (_uiState.value.isLoading || _uiState.value.successMessage != null) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null,
            )
            delay(550)

            _uiState.value = _uiState.value.copy(
                isLoading = false,
                successMessage = mensagemConfirmacao,
            )
            delay(750)

            _uiState.value = _uiState.value.copy(successMessage = null)
            onSuccess(perfil)
        }
    }
}
