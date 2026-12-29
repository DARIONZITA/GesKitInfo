package ao.co.isptec.aplm.geskitinfo.server.service

import ao.co.isptec.aplm.geskitinfo.server.config.ApiException
import ao.co.isptec.aplm.geskitinfo.server.dto.*
import ao.co.isptec.aplm.geskitinfo.server.entity.Sessao
import ao.co.isptec.aplm.geskitinfo.server.entity.Usuario
import ao.co.isptec.aplm.geskitinfo.server.repository.DepartamentoRepository
import ao.co.isptec.aplm.geskitinfo.server.repository.SessaoRepository
import ao.co.isptec.aplm.geskitinfo.server.repository.UsuarioRepository
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Service
class AuthService(
    private val authClient: SupabaseAuthClient,
    private val departamentoRepository: DepartamentoRepository,
    private val usuarioRepository: UsuarioRepository,
    private val sessaoRepository: SessaoRepository,
) {

    companion object {
        private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
        /** Perfil atribuído sempre pelo servidor; o cliente nunca o envia nem escolhe. */
        private const val PERFIL_INICIAL = "SOLICITANTE"
    }

    fun registar(req: RegistoRequest): RegistoResponse {
        val nome = req.nome.trim()
        val email = req.email.trim().lowercase()
        val departamento = req.departamentoCodigo.trim().uppercase()
        val password = req.password
        val googleToken = req.googleIdToken?.trim()?.takeIf { it.isNotEmpty() }

        if (nome.isBlank() || nome.length > 120) {
            throw ApiException(HttpStatus.BAD_REQUEST, "CAMPOS_INVALIDOS", "Indique um nome válido.")
        }
        if (!EMAIL_REGEX.matches(email)) {
            throw ApiException(HttpStatus.BAD_REQUEST, "CAMPOS_INVALIDOS", "Indique um email institucional válido.")
        }
        if (departamento.isBlank()) {
            throw ApiException(HttpStatus.BAD_REQUEST, "CAMPOS_INVALIDOS", "Indique o departamento.")
        }
        if ((password == null || password.isBlank()) == (googleToken == null)) {
            throw ApiException(
                HttpStatus.BAD_REQUEST,
                "CREDENCIAIS_EM_FALTA",
                "Envie password ou google_id_token (apenas um deles).",
            )
        }
        if (password != null && password.length < 6) {
            throw ApiException(HttpStatus.BAD_REQUEST, "SENHA_FRACA", "A palavra-passe deve ter pelo menos 6 caracteres.")
        }
        val dept = departamentoRepository.findByCodigoIgnoreCase(departamento)
            ?: throw ApiException(HttpStatus.BAD_REQUEST, "DEPARTAMENTO_INVALIDO", "O departamento indicado não existe.")
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw ApiException(HttpStatus.CONFLICT, "EMAIL_DUPLICADO", "Este email já está registado.")
        }

        val comGoogle = googleToken != null
        val identidade = if (googleToken != null) {
            authClient.validarGoogle(googleToken)
        } else {
            authClient.criarUtilizador(email, password!!)
        }
        val usuarioId = parseUuid(identidade.id)

        if (comGoogle && identidade.email != null && identidade.email.lowercase() != email) {
            throw ApiException(
                HttpStatus.BAD_REQUEST,
                "EMAIL_DIVERGENTE",
                "O email da conta Google não coincide com o email indicado.",
            )
        }

        val criadoEm = Instant.now()
        try {
            usuarioRepository.save(
                Usuario(
                    id = usuarioId,
                    nome = nome,
                    email = email,
                    departamento = dept,
                    perfil = PERFIL_INICIAL,
                    google = comGoogle,
                    criadoEm = criadoEm,
                ),
            )
        } catch (ex: Exception) {
            // Se a escrita na BD falhar, não deixamos uma conta órfã no Supabase Auth.
            if (!comGoogle) {
                runCatching { authClient.eliminarUtilizador(identidade.id) }.onFailure { /* conta órfã já removida ou ausente */ }
            }
            if (ex is DataIntegrityViolationException) {
                throw ApiException(HttpStatus.CONFLICT, "EMAIL_DUPLICADO", "Este email já está registado.")
            }
            throw ex
        }

        return RegistoResponse(
            id = identidade.id,
            nome = nome,
            email = email,
            departamentoCodigo = dept.codigo,
            perfil = PERFIL_INICIAL,
            google = comGoogle,
            criadoEm = criadoEm.toString(),
        )
    }

    @Transactional
    open fun login(req: LoginRequest): LoginResponse {
        val email = req.email.trim().lowercase()
        if (email.isBlank() || req.password.isBlank()) {
            throw ApiException(HttpStatus.BAD_REQUEST, "CAMPOS_INVALIDOS", "Indique email e palavra-passe.")
        }
        val identidade = authClient.validarCredenciais(email, req.password)
        val usuario = usuarioRepository.findById(parseUuid(identidade.id)).orElse(null)
            ?: throw ApiException(
                HttpStatus.NOT_FOUND,
                "UTILIZADOR_NAO_ENCONTRADO",
                "A conta não existe na base de dados do GesKitInfo.",
            )
        return criarSessaoExclusiva(usuario)
    }

    @Transactional
    open fun loginGoogle(req: GoogleLoginRequest): LoginResponse {
        val token = req.googleIdToken.trim()
        if (token.isBlank()) {
            throw ApiException(HttpStatus.BAD_REQUEST, "CAMPOS_INVALIDOS", "Indique o token Google.")
        }
        val identidade = authClient.validarGoogle(token)
        val usuario = usuarioRepository.findById(parseUuid(identidade.id)).orElse(null)
            ?: throw ApiException(
                HttpStatus.NOT_FOUND,
                "UTILIZADOR_NAO_ENCONTRADO",
                "A conta não existe na base de dados do GesKitInfo.",
            )
        return criarSessaoExclusiva(usuario)
    }

    /** Valida o X-Session-Id antes de qualquer operação protegida (F3–F8). */
    @Transactional
    open fun validarSessao(sessionId: String): UsuarioAutenticado {
        val sessao = sessaoRepository.findById(sessionId).orElse(null)
            ?: throw ApiException(HttpStatus.UNAUTHORIZED, "SESSAO_INVALIDA", "A sessão não é válida ou já foi encerrada.")
        if (sessao.encerradoEm != null) {
            throw ApiException(HttpStatus.CONFLICT, "SESSAO_INVALIDA", "A sessão não é válida ou já foi encerrada.")
        }
        sessaoRepository.registarAcesso(sessionId, Instant.now())
        return UsuarioAutenticado(
            sessionId = sessao.id,
            usuarioId = sessao.usuario.id.toString(),
            perfil = sessao.usuario.perfil,
            departamentoCodigo = sessao.usuario.departamento?.codigo,
        )
    }

    @Transactional
    open fun logout(sessionId: String): LogoutResponse {
        val encerradoEm = Instant.now()
        val atualizadas = sessaoRepository.encerrarSessao(sessionId, encerradoEm)
        if (atualizadas == 0) {
            throw ApiException(HttpStatus.CONFLICT, "SESSAO_INVALIDA", "A sessão não é válida ou já foi encerrada.")
        }
        return LogoutResponse(encerradoEm = encerradoEm.toString())
    }

    @Transactional
    open fun criarSessaoExclusiva(usuario: Usuario): LoginResponse {
        val sessionId = "sess_" + UUID.randomUUID().toString().replace("-", "")
        val criadoEm = Instant.now()
        sessaoRepository.encerrarSessoesAtivasDoUsuario(usuario.id, criadoEm)
        sessaoRepository.save(
            Sessao(
                id = sessionId,
                usuario = usuario,
                criadoEm = criadoEm,
                ultimoAcessoEm = criadoEm,
            ),
        )
        return LoginResponse(
            sessionId = sessionId,
            usuarioId = usuario.id.toString(),
            nome = usuario.nome,
            perfil = usuario.perfil,
            departamentoCodigo = usuario.departamento?.codigo,
            criadoEm = criadoEm.toString(),
        )
    }

    private fun parseUuid(valor: String): UUID =
        try {
            UUID.fromString(valor)
        } catch (ex: IllegalArgumentException) {
            throw ApiException(HttpStatus.BAD_GATEWAY, "FALHA_AUTENTICACAO", "O Supabase devolveu um identificador inválido.")
        }
}
