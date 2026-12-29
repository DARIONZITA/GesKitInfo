package ao.co.isptec.aplm.geskitinfo.server.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "departamentos", schema = "public")
class Departamento(
    @Id
    @Column(name = "codigo", nullable = false)
    var codigo: String = "",

    @Column(name = "nome", nullable = false)
    var nome: String = "",
)
