package ao.co.isptec.aplm.geskitinfo.server

import ao.co.isptec.aplm.geskitinfo.server.entity.Departamento
import ao.co.isptec.aplm.geskitinfo.server.entity.Usuario
import ao.co.isptec.aplm.geskitinfo.server.repository.DepartamentoRepository
import ao.co.isptec.aplm.geskitinfo.server.repository.SessaoRepository
import ao.co.isptec.aplm.geskitinfo.server.repository.UsuarioRepository
import ao.co.isptec.aplm.geskitinfo.server.service.AuthService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import java.time.Instant
import java.util.UUID

@SpringBootTest
@ActiveProfiles("test")
class SessaoJpaTest {

    @Autowired
    lateinit var authService: AuthService

    @Autowired
    lateinit var departamentoRepository: DepartamentoRepository

    @Autowired
    lateinit var usuarioRepository: UsuarioRepository

    @Autowired
    lateinit var sessaoRepository: SessaoRepository

    @Test
    fun `criar sessao exclusiva validar e terminar`() {
        departamentoRepository.save(Departamento(codigo = "EINF", nome = "Engenharia Informática"))
        val usuario = usuarioRepository.save(
            Usuario(
                id = UUID.randomUUID(),
                nome = "Teste",
                email = "teste@isptec.co.ao",
                departamento = departamentoRepository.findById("EINF").orElseThrow(),
                perfil = "SOLICITANTE",
                google = false,
                criadoEm = Instant.now(),
            ),
        )

        val primeiro = authService.criarSessaoExclusiva(usuario)
        assertThat(authService.validarSessao(primeiro.sessionId).usuarioId).isEqualTo(usuario.id.toString())

        val segundo = authService.criarSessaoExclusiva(usuario)
        assertThat(sessaoRepository.findById(primeiro.sessionId).orElseThrow().encerradoEm).isNotNull()

        val logout = authService.logout(segundo.sessionId)
        assertThat(logout.encerradoEm).isNotBlank()
        assertThat(sessaoRepository.findById(segundo.sessionId).orElseThrow().encerradoEm).isNotNull()
    }
}
