package ao.co.isptec.aplm.geskitinfo.server.controller

import ao.co.isptec.aplm.geskitinfo.server.dto.*
import ao.co.isptec.aplm.geskitinfo.server.service.AuthService
import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

@RestController
class AuthController(
    private val service: AuthService,
) {

    /** Protocolo 01 — o perfil é atribuído pelo servidor; qualquer "perfil" enviado é ignorado. */
    @PostMapping("/api/registo", "/api/auth/registar")
    fun registar(@RequestBody req: RegistoRequest): ResponseEntity<RegistoResponse> =
        ResponseEntity.status(HttpStatus.CREATED).body(service.registar(req))

    /** Protocolo 02 — login com email/palavra-passe do Supabase Auth. */
    @PostMapping("/api/auth/login")
    fun login(@RequestBody req: LoginRequest): LoginResponse = service.login(req)

    /** Protocolo 02 — login com Google Credential Manager. */
    @PostMapping("/api/auth/google")
    fun loginGoogle(@RequestBody req: GoogleLoginRequest): LoginResponse = service.loginGoogle(req)

    /** Protocolo 03 — encerra a sessão validada pelo filtro. */
    @PostMapping("/api/auth/logout")
    fun logout(request: HttpServletRequest): LogoutResponse =
        service.logout(UsuarioAutenticado.doRequest(request).sessionId)
}
