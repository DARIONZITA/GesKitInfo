package ao.co.isptec.aplm.geskitinfo.server.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.Instant

/** Sessão gerida pelo servidor; o cliente envia o id no cabeçalho X-Session-Id. */
@Entity
@Table(name = "sessoes", schema = "public")
class Sessao(
    @Id
    @Column(name = "id", nullable = false)
    var id: String = "",

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    var usuario: Usuario = Usuario(),

    @Column(name = "criado_em", nullable = false)
    var criadoEm: Instant = Instant.now(),

    @Column(name = "encerrado_em")
    var encerradoEm: Instant? = null,

    @Column(name = "ultimo_acesso_em", nullable = false)
    var ultimoAcessoEm: Instant = Instant.now(),
)
