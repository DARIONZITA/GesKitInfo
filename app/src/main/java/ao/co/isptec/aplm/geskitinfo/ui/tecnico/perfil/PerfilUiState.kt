package ao.co.isptec.aplm.geskitinfo.ui.tecnico.perfil

import ao.co.isptec.aplm.geskitinfo.data.model.Utilizador
import ao.co.isptec.aplm.geskitinfo.data.repository.RepositorioDemo

data class PerfilUiState(
    val utilizador: Utilizador = RepositorioDemo.tecnico,
    val camaraPermitida: Boolean = false,
    val localizacaoPermitida: Boolean = false,
    val mostrarConfirmacaoLogout: Boolean = false,
    val aTerminarSessao: Boolean = false,
)
