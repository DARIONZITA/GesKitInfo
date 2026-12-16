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
        _uiState.value = _uiState.value.copy(
            email = email,
            errorMessage = null,
        )
    }

    fun onPasswordVisibleChange() {
        _uiState.value = _uiState.value.copy(
            passwordVisible = !_uiState.value.passwordVisible,
        )
    }

    fun onPasswordChange(password: String) {
        _uiState.value = _uiState.value.copy(
            password = password,
            errorMessage = null,
        )
    }

    fun login(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.isLoading || state.successMessage != null) return

        val emailLimpo = state.email.trim()
        if (emailLimpo.isEmpty() || state.password.isBlank()) {
            _uiState.value = state.copy(
                errorMessage = "Preencha o email institucional e a palavra-passe.",
            )
            return
        }

        if (!emailLimpo.contains("@") || !emailLimpo.contains(".")) {
            _uiState.value = state.copy(
                errorMessage = "Introduza um email institucional válido (ex.: nome@isptec.co.ao).",
            )
            return
        }

        if (state.password.length < 4) {
            _uiState.value = state.copy(
                errorMessage = "A palavra-passe deve ter pelo menos 4 caracteres.",
            )
            return
        }

        processarEntrada(
            mensagemConfirmacao = "Dados aceites! Sessão iniciada como Técnico.",
            onSuccess = onSuccess,
        )
    }

    fun loginComGoogle(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.isLoading || state.successMessage != null) return

        processarEntrada(
            mensagemConfirmacao = "Conta Google validada! A entrar como Técnico.",
            onSuccess = onSuccess,
        )
    }

    private fun processarEntrada(
        mensagemConfirmacao: String,
        onSuccess: () -> Unit,
    ) {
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
            onSuccess()
        }
    }
}
