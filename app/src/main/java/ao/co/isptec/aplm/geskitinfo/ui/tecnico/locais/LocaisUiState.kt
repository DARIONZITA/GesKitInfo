package ao.co.isptec.aplm.geskitinfo.ui.tecnico.locais

import ao.co.isptec.aplm.geskitinfo.data.model.Local

data class LocaisUiState(
    val consultaPesquisa: String = "",
    val locaisVisiveis: List<Local> = emptyList(),
)
