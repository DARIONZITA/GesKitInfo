package ao.co.isptec.aplm.geskitinfo.ui.cadastrar

import ao.co.isptec.aplm.geskitinfo.data.model.Departamento

data class signupUiState(
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val ConfirmPassword: String = "",
    val departamento: Departamento? = null,
    val departamentoOptions: List<Departamento> = Departamento.values().toList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
