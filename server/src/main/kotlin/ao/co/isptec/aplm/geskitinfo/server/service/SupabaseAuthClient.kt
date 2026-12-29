package ao.co.isptec.aplm.geskitinfo.server.service

import ao.co.isptec.aplm.geskitinfo.server.config.ApiException
import ao.co.isptec.aplm.geskitinfo.server.config.SupabaseProperties
import ao.co.isptec.aplm.geskitinfo.server.dto.AuthIdentity
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

/**
 * Comunicação HTTP com o Supabase Auth (GoTrue).
 * A chave service_role fica apenas no servidor e nunca é enviada ao cliente Android.
 */
@Component
class SupabaseAuthClient(
    private val propriedades: SupabaseProperties,
    private val objectMapper: ObjectMapper,
) {
    private val client: RestClient = RestClient.builder()
        .baseUrl(propriedades.url.trimEnd('/'))
        .build()

    /** Cria a identidade no Supabase Auth com a chave de serviço. */
    fun criarUtilizador(email: String, password: String): AuthIdentity {
        val resposta = post(
            path = "/auth/v1/admin/users",
            chave = propriedades.serviceRoleKey,
            body = mapOf(
                "email" to email,
                "password" to password,
                "email_confirm" to true,
            ),
            statusPadrao = HttpStatus.BAD_GATEWAY,
            codigoPadrao = "FALHA_AUTENTICACAO",
        )
        val id = resposta["id"]?.toString()
            ?: throw ApiException(HttpStatus.BAD_GATEWAY, "FALHA_AUTENTICACAO", "O Supabase não devolveu o ID do utilizador.")
        return AuthIdentity(id, resposta["email"]?.toString())
    }

    /** Remove a identidade criada no Auth se o registo na BD falhar (compensação). */
    fun eliminarUtilizador(userId: String) {
        client.delete()
            .uri("/auth/v1/admin/users/$userId")
            .header("apikey", propriedades.serviceRoleKey)
            .header("Authorization", "Bearer ${propriedades.serviceRoleKey}")
            .retrieve()
            .toBodilessEntity()
    }

    /** Valida email/palavra-passe e devolve a identidade do Supabase Auth. */
    fun validarCredenciais(email: String, password: String): AuthIdentity {
        val resposta = post(
            path = "/auth/v1/token?grant_type=password",
            chave = propriedades.publishableKey,
            body = mapOf("email" to email, "password" to password),
            statusPadrao = HttpStatus.UNAUTHORIZED,
            codigoPadrao = "CREDENCIAIS_INVALIDAS",
        )
        return extrairIdentidade(resposta)
    }

    /** Valida o id_token do Google Credential Manager e devolve a identidade do utilizador. */
    fun validarGoogle(idToken: String): AuthIdentity {
        val resposta = post(
            path = "/auth/v1/token?grant_type=id_token",
            chave = propriedades.publishableKey,
            body = mapOf("id_token" to idToken, "provider" to "google"),
            statusPadrao = HttpStatus.UNAUTHORIZED,
            codigoPadrao = "GOOGLE_INVALIDO",
        )
        return extrairIdentidade(resposta)
    }

    private fun extrairIdentidade(resposta: Map<Any?, Any?>): AuthIdentity {
        @Suppress("UNCHECKED_CAST")
        val user = resposta["user"] as? Map<*, *>
        val id = user?.get("id")?.toString()
            ?: resposta["sub"]?.toString()
            ?: throw ApiException(HttpStatus.UNAUTHORIZED, "CREDENCIAIS_INVALIDAS", "Não foi possível identificar o utilizador.")
        val email = user?.get("email")?.toString() ?: resposta["email"]?.toString()
        return AuthIdentity(id, email)
    }

    private fun post(
        path: String,
        chave: String,
        body: Any,
        statusPadrao: HttpStatus,
        codigoPadrao: String,
    ): Map<Any?, Any?> {
        if (chave.isBlank()) {
            throw ApiException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "CONFIG_INCOMPLETA",
                "Faltam chaves do Supabase no ficheiro .env do servidor.",
            )
        }
        val resposta: Map<Any?, Any?>? = client.post()
            .uri(path)
            .header("apikey", chave)
            .header("Authorization", "Bearer $chave")
            .contentType(MediaType.APPLICATION_JSON)
            .body(body)
            .exchange { _, response ->
                response.use {
                    val texto = it.body.readBytes().toString(Charsets.UTF_8)
                    if (it.statusCode.isError) {
                        throw mapearErroSupabase(texto, statusPadrao, codigoPadrao)
                    }
                    if (texto.isBlank()) emptyMap<Any?, Any?>()
                    else @Suppress("UNCHECKED_CAST") (objectMapper.readValue(texto, Map::class.java) as Map<Any?, Any?>)
                }
            }
        return resposta ?: emptyMap()
    }

    private fun mapearErroSupabase(
        texto: String,
        statusPadrao: HttpStatus,
        codigoPadrao: String,
    ): ApiException {
        val mensagemSupabase = runCatching {
            @Suppress("UNCHECKED_CAST")
            val json = objectMapper.readValue(texto, Map::class.java) as Map<*, *>
            (json["msg"] ?: json["message"] ?: json["error_description"] ?: json["error"])?.toString()
        }.getOrNull() ?: "O Supabase rejeitou o pedido."

        val normalizada = mensagemSupabase.lowercase()
        return when {
            "already registered" in normalizada || "already exists" in normalizada || "duplicate" in normalizada ->
                ApiException(HttpStatus.CONFLICT, "EMAIL_DUPLICADO", "Este email já está registado.")
            "password" in normalizada && ("short" in normalizada || "weak" in normalizada || "at least" in normalizada) ->
                ApiException(HttpStatus.BAD_REQUEST, "SENHA_FRACA", "A palavra-passe é demasiado fraca (mínimo 6 caracteres).")
            codigoPadrao == "CREDENCIAIS_INVALIDAS" || codigoPadrao == "GOOGLE_INVALIDO" ->
                ApiException(statusPadrao, codigoPadrao, if (codigoPadrao == "GOOGLE_INVALIDO") "Token Google inválido." else "Email ou palavra-passe incorrectos.")
            else ->
                ApiException(statusPadrao, codigoPadrao, mensagemSupabase)
        }
    }
}
