package ao.co.isptec.aplm.geskitinfo.server.repository

import ao.co.isptec.aplm.geskitinfo.server.entity.Sessao
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

interface SessaoRepository : JpaRepository<Sessao, String> {

    /** Sessão exclusiva: ao iniciar uma nova, as anteriores do mesmo utilizador são encerradas. */
    @Modifying
    @Transactional
    @Query("update Sessao s set s.encerradoEm = :agora where s.usuario.id = :usuarioId and s.encerradoEm is null")
    fun encerrarSessoesAtivasDoUsuario(usuarioId: UUID, agora: Instant): Int

    @Modifying
    @Transactional
    @Query("update Sessao s set s.ultimoAcessoEm = :agora where s.id = :id")
    fun registarAcesso(id: String, agora: Instant): Int

    /** Devolve o número de sessões atualizadas (0 se já estava encerrada ou não existe). */
    @Modifying
    @Transactional
    @Query("update Sessao s set s.encerradoEm = :agora where s.id = :id and s.encerradoEm is null")
    fun encerrarSessao(id: String, agora: Instant): Int
}
