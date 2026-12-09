package ao.co.isptec.aplm.geskitinfo.data.mock

/**
 * Dados codificados (mock) para simular interação com servidor/beacons.
 * Usado apenas para preencher as telas na fase de GUI (Tarefa #2).
 */
object MockData {

    // Utilizador demo (solicitante)
    const val USER_NOME = "Ana Domingos"
    const val USER_EMAIL = "ana.domingos@isptec.co.ao"
    const val USER_DEPARTAMENTO = "Engenharia Informática"
    const val USER_PERFIL = "Solicitante"

    // Local onde os equipamentos são levantados e devolvidos
    const val LOCAL_DEVOLUCAO = "Balcão do DTI · Edifício A, piso 0"

    // Exemplos de pedidos (para listas/detalhes)
    val pedidos = listOf(
        PedidoMock("88214056", "AGUARDA", "09/12/2026, 14:30", "16/12/2026, 17:00", "Mário Kiala", listOf("Portátil Dell Latitude 5420", "Carregador USB-C 65 W"), registadoEm = "09/12/2026, 14:20"),
        PedidoMock("30561842", "PENDENTE", "30/11/2026, 09:15", "04/12/2026, 17:00", "Mário Kiala", listOf("Projector Epson EB-X51", "Cabo HDMI 3 m"), atrasado = true, registadoEm = "30/11/2026, 09:05"),
        PedidoMock("71920463", "PENDENTE", "05/12/2026, 08:40", "12/12/2026, 17:00", "Mário Kiala", listOf("Portátil Dell Latitude 5420", "Carregador USB-C 65 W"), registadoEm = "05/12/2026, 08:31"),
        PedidoMock("62034518", "PENDENTE", "20/11/2026, 10:10", "15/12/2026, 17:00", "Teresa Lukamba", listOf("Portátil HP ProBook 450 G8"), repassado = true, registadoEm = "20/11/2026, 10:02", responsavel = "Joaquim Mbala", responsavelDepartamento = "Engenharia Electrotécnica", repassadoEm = "25/11/2026, 14:30"),
        PedidoMock("15287690", "DEVOLVIDO", "10/11/2026, 09:00", "17/11/2026, 17:00", "Mário Kiala", listOf("Webcam Logitech C920"), devolvidoEm = "17/11/2026, 11:20", registadoEm = "10/11/2026, 08:50", recebidoPor = "Teresa Lukamba"),
        PedidoMock("90813356", "ARQUIVADO", "14/09/2026, 14:20", "21/09/2026, 17:00", "Mário Kiala", listOf("Coluna JBL Go 3"), devolvidoEm = "20/09/2026, 10:05", observacao = "Pedido arquivado após confirmação da devolução.", registadoEm = "14/09/2026, 14:12", recebidoPor = "Mário Kiala"),
        PedidoMock("66120987", "CANCELADO", "06/12/2026, 15:10", "-", "Mário Kiala", listOf("Adaptador USB-C para HDMI"), observacao = "Cancelado pelo solicitante antes do levantamento.", registadoEm = "06/12/2026, 15:10", canceladoEm = "06/12/2026, 15:30")
    )

    // Exemplos de equipamentos (para detalhe)
    val equipamentos = listOf(
        EquipamentoMock("EQ-1001", "Portátil Dell Latitude 5420", "Computador portátil", "7HX2KD3", "Inclui mala de transporte."),
        EquipamentoMock("EQ-1003", "Projector Epson EB-X51", "Projector", "X5LK1204588", "Inclui cabo de alimentação e comando."),
        EquipamentoMock("EQ-1007", "Cabo HDMI 3 m", "Cabo", "HD3-0077", null),
        EquipamentoMock("EQ-1005", "Carregador USB-C 65 W", "Acessório", "CH65-0412", null)
    )

    // Colegas (para repasse/ajuda)
    val colegas = listOf(
        ColegaMock("Paulo Sebastião", "Engenharia Informática", "paulo.sebastiao@isptec.co.ao"),
        ColegaMock("Joaquim Mbala", "Engenharia Electrotécnica", "joaquim.mbala@isptec.co.ao"),
        ColegaMock("Kátia Fernandes", "Ciências Económicas e Gestão", "katia.fernandes@isptec.co.ao"),
        ColegaMock("Esperança Neto", "Geociências", "esperanca.neto@isptec.co.ao")
    )

    // Ajuda recebida (mock) para a aba Repasses e ajudas
    val ajudaRecebida = AjudaMock(
        solicitante = colegas.first { it.nome == "Paulo Sebastião" },
        pedido = PedidoMock(
            "44710582",
            "PENDENTE",
            "30/11/2026, 09:15",
            "04/12/2026, 17:00",
            "Mário Kiala",
            listOf("Projector Epson EB-X51", "Cabo HDMI 3 m"),
            atrasado = true,
            registadoEm = "30/11/2026, 09:05",
            responsavel = "Paulo Sebastião",
            responsavelDepartamento = "Engenharia Informática"
        )
    )

    // Repasse recebido (mock) para o separador Repasses: Paulo passa o pedido à Ana.
    val repasseRecebido = RepasseMock(
        passante = colegas.first { it.nome == "Paulo Sebastião" },
        pedido = PedidoMock(
            "60214783",
            "PENDENTE",
            "30/11/2026, 09:15",
            "05/12/2026, 17:00",
            "Mário Kiala",
            listOf("Portátil Dell Latitude 5420", "Carregador USB-C 65 W"),
            registadoEm = "30/11/2026, 09:05",
            responsavel = "Paulo Sebastião",
            responsavelDepartamento = "Engenharia Informática"
        )
    )

    // Notificações (para centro de notificações)
    val notificacoes = listOf(
        NotificacaoMock("Devolução em atraso há 3 dias", "Devolva o Projector Epson EB-X51 e o Cabo HDMI 3 m no balcão do DTI.", "Hoje, 08:00", urgente = true),
        NotificacaoMock("Lembrete de devolução", "Tem 2 equipamentos por devolver ao DTI até 12/12/2026, 17:00.", "Hoje, 09:00")
    )
}

// Estruturas simples apenas para organizar os dados mock da UI (sem lógica de negócio).
data class PedidoMock(
    val id: String,
    val status: String,
    val levantadoEm: String,
    val prazo: String,
    val tecnico: String,
    val equipamentos: List<String>,
    val atrasado: Boolean = false,
    val repassado: Boolean = false,
    val devolvidoEm: String? = null,
    val observacao: String? = null,
    val registadoEm: String? = null,
    val recebidoPor: String? = null,
    val canceladoEm: String? = null,
    val responsavel: String? = null,
    val responsavelDepartamento: String? = null,
    val repassadoEm: String? = null
)

data class EquipamentoMock(
    val codigo: String,
    val nome: String,
    val categoria: String,
    val numeroSerie: String,
    val observacoes: String?
)

data class ColegaMock(
    val nome: String,
    val departamento: String,
    val email: String
)

/** Pedido de ajuda mock: um colega pede ajuda para devolver o seu pedido. */
data class AjudaMock(
    val solicitante: ColegaMock,
    val pedido: PedidoMock
)

/** Repasse mock: o passante transfere a responsabilidade para o novo solicitante. */
data class RepasseMock(
    val passante: ColegaMock,
    val pedido: PedidoMock
)

data class NotificacaoMock(
    val titulo: String,
    val texto: String,
    val quando: String,
    val urgente: Boolean = false
)
