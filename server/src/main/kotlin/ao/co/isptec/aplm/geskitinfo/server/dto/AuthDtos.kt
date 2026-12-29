package ao.co.isptec.aplm.geskitinfo.server.dto

import com.fasterxml.jackson.annotation.JsonProperty

/** Identidade confirmada pelo Supabase Auth. */
data class AuthIdentity(
    val id: String,
    val email: String? = null,
)

data class RegistoRequest(
    val nome: String = "",
    val email: String = "",
    @param:JsonProperty("departamento_codigo")
    val departamentoCodigo: String = "",
    val password: String? = null,
    @param:JsonProperty("google_id_token")
    val googleIdToken: String? = null,
)

data class LoginRequest(
    val email: String = "",
    val password: String = "",
)

data class GoogleLoginRequest(
    @param:JsonProperty("google_id_token")
    val googleIdToken: String = "",
)

data class RegistoResponse(
    val id: String,
    val nome: String,
    val email: String,
    @param:JsonProperty("departamento_codigo")
    val departamentoCodigo: String?,
    val perfil: String,
    val google: Boolean,
    @param:JsonProperty("criado_em")
    val criadoEm: String,
)

data class LoginResponse(
    @param:JsonProperty("session_id")
    val sessionId: String,
    @param:JsonProperty("usuario_id")
    val usuarioId: String,
    val nome: String,
    val perfil: String,
    @param:JsonProperty("departamento_codigo")
    val departamentoCodigo: String?,
    @param:JsonProperty("criado_em")
    val criadoEm: String,
)

data class LogoutResponse(
    @param:JsonProperty("sessao_encerrada")
    val sessaoEncerrada: Boolean = true,
    @param:JsonProperty("encerrado_em")
    val encerradoEm: String,
)
