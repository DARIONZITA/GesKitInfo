package ao.co.isptec.aplm.geskitinfo.server.repository

import ao.co.isptec.aplm.geskitinfo.server.entity.Usuario
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface UsuarioRepository : JpaRepository<Usuario, UUID> {
    fun existsByEmailIgnoreCase(email: String): Boolean
    fun findByEmailIgnoreCase(email: String): Usuario?
}
