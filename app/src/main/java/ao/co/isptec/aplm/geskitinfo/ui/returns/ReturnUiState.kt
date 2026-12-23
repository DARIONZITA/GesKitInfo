package ao.co.isptec.aplm.geskitinfo.ui.returns

/** Estado do ecrã de devolução (apenas UI, com leitura simulada). */
data class ReturnUiState(
    val devolucaoConfirmada: Boolean = false,
    val devolvidoEm: String? = null
)
