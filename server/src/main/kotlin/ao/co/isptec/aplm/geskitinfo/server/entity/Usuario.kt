package ao.co.isptec.aplm.geskitinfo.server.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

/** Mapeado a public.usuarios; o ID é o UUID criado no Supabase Auth (auth.users). */
@Entity
@Table(name = "usuarios", schema = "public")
class Usuario(
    @Id
    @Column(name = "id", nullable = false, columnDefinition = "uuid")
    var id: UUID = UUID(0, 0),

    @Column(name = "nome", nullable = false)
    var nome: String = "",

    @Column(name = "email", nullable = false, unique = true)
    var email: String = "",

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "departamento_codigo", referencedColumnName = "codigo")
    var departamento: Departamento? = null,

    @Column(name = "perfil", nullable = false)
    var perfil: String = "SOLICITANTE",

    @Column(name = "google", nullable = false)
    var google: Boolean = false,

    @Column(name = "criado_em", nullable = false)
    var criadoEm: Instant = Instant.now(),
)
