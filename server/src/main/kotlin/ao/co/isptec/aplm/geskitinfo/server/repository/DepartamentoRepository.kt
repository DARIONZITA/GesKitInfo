package ao.co.isptec.aplm.geskitinfo.server.repository

import ao.co.isptec.aplm.geskitinfo.server.entity.Departamento
import org.springframework.data.jpa.repository.JpaRepository

interface DepartamentoRepository : JpaRepository<Departamento, String> {
    fun existsByCodigoIgnoreCase(codigo: String): Boolean
    fun findByCodigoIgnoreCase(codigo: String): Departamento?
}
