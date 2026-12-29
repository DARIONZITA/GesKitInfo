package ao.co.isptec.aplm.geskitinfo.server.security

import ao.co.isptec.aplm.geskitinfo.server.config.ApiError
import ao.co.isptec.aplm.geskitinfo.server.config.ApiException
import ao.co.isptec.aplm.geskitinfo.server.config.ErroBody
import ao.co.isptec.aplm.geskitinfo.server.dto.UsuarioAutenticado
import ao.co.isptec.aplm.geskitinfo.server.service.AuthService
import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

/**
 * Protege todos os endpoints sob /api/ (F3–F8) com o cabeçalho X-Session-Id.
 * Os endpoints públicos de registo/login e /api/health passam sem sessão.
 * O utilizador autenticado fica disponível no request via UsuarioAutenticado.doRequest(request).
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
class SessaoFilter(
    private val authService: AuthService,
    private val objectMapper: ObjectMapper,
) : OncePerRequestFilter() {

    companion object {
        const val HEADER = "X-Session-Id"
        private val CAMINHOS_PUBLICOS = setOf(
            "/api/health",
            "/api/registo",
            "/api/auth/registar",
            "/api/auth/login",
            "/api/auth/google",
        )
    }

    override fun shouldNotFilter(request: HttpServletRequest): Boolean {
        if (request.method.equals("OPTIONS", ignoreCase = true)) return true
        val caminho = request.requestURI.removeSuffix("/")
        return !caminho.startsWith("/api/") || caminho in CAMINHOS_PUBLICOS
    }

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        val sessao = request.getHeader(HEADER)?.trim()
        if (sessao.isNullOrBlank()) {
            escreverErro(response, 401, "SESSAO_INVALIDA", "Cabeçalho X-Session-Id em falta.")
            return
        }
        val usuario = try {
            authService.validarSessao(sessao)
        } catch (ex: ApiException) {
            escreverErro(response, ex.status.value(), ex.codigo, ex.message ?: "Sessão inválida.")
            return
        }
        UsuarioAutenticado.colocarNoRequest(request, usuario)
        filterChain.doFilter(request, response)
    }

    private fun escreverErro(response: HttpServletResponse, status: Int, codigo: String, mensagem: String) {
        response.status = status
        response.contentType = MediaType.APPLICATION_JSON_VALUE
        response.characterEncoding = "UTF-8"
        objectMapper.writeValue(response.writer, ApiError(ErroBody(codigo, mensagem)))
    }
}
