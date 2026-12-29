package ao.co.isptec.aplm.geskitinfo.server.dto

import jakarta.servlet.http.HttpServletRequest

/** Dados do utilizador validados pelo filtro de sessão e colocados no request. */
data class UsuarioAutenticado(
    val sessionId: String,
    val usuarioId: String,
    val perfil: String,
    val departamentoCodigo: String?,
) {
    companion object {
        private const val ATTRIBUTE = "geskitinfo.usuarioAutenticado"

        fun colocarNoRequest(request: HttpServletRequest, usuario: UsuarioAutenticado) {
            request.setAttribute(ATTRIBUTE, usuario)
        }

        fun doRequest(request: HttpServletRequest): UsuarioAutenticado =
            request.getAttribute(ATTRIBUTE) as? UsuarioAutenticado
                ?: throw IllegalStateException("Sessão não validada no filtro.")
    }
}
