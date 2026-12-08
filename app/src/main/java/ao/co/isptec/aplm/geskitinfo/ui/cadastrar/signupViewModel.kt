package ao.co.isptec.aplm.geskitinfo.ui.cadastrar


import androidx.lifecycle.ViewModel
import ao.co.isptec.aplm.geskitinfo.data.model.Departamento
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class signupViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(signupUiState())
    val uiState: StateFlow<signupUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.value = _uiState.value.copy(email = email)
    }

    fun onPasswordChange(password: String) {
        _uiState.value = _uiState.value.copy(password = password)
    }

    fun onConfirmPasswordChange(ConfirmPassword: String) {
        _uiState.value = _uiState.value.copy(ConfirmPassword = ConfirmPassword)
    }

    fun onDepartamentoChange(departamento: Departamento) {
        _uiState.value = _uiState.value.copy(departamento = departamento)
    }

    fun onPasswordVisibleChange() {
        _uiState.value = _uiState.value.copy(
            passwordVisible = !_uiState.value.passwordVisible
        )
    }

    fun signup() {
        val state = _uiState.value

        if (state.email.isBlank() || state.password.isBlank()) {
            _uiState.value = state.copy(
                errorMessage = "Preencha todos os campos."
            )
            return
        }

        // Aqui será implementada a autenticação.
    }
}
