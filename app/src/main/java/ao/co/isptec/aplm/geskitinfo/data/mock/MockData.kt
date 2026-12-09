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

    // Utilizador demo (técnico)
    const val TECNICO_NOME = "Mário Kiala"
    const val TECNICO_EMAIL = "mario.kiala@isptec.co.ao"
    const val TECNICO_DEPARTAMENTO = "DTI"
    const val TECNICO_PERFIL = "Técnico do DTI"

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

    // Exemplos de equipamentos (para detalhe e novo pedido)
    val equipamentos = listOf(
        EquipamentoMock("EQ-1001", "Portátil Dell Latitude 5420", "Computador portátil", "7HX2KD3", "Inclui mala de transporte."),
        EquipamentoMock("EQ-1003", "Projector Epson EB-X51", "Projector", "X5LK1204588", "Inclui cabo de alimentação e comando."),
        EquipamentoMock("EQ-1007", "Cabo HDMI 3 m", "Cabo", "HD3-0077", null),
        EquipamentoMock("EQ-1005", "Carregador USB-C 65 W", "Acessório", "CH65-0412", null),
        EquipamentoMock("EQ-1009", "Webcam Logitech C920", "Periférico", "LG920-3341", "Inclui tampa de privacidade."),
        EquipamentoMock("EQ-1012", "Coluna JBL Go 3", "Periférico", "JBL3-8820", null),
        EquipamentoMock("EQ-1015", "Adaptador USB-C para HDMI", "Acessório", "ADPT-1190", null)
    )

    // Colegas (para repasse/ajuda)
    val colegas = listOf(
        ColegaMock("Paulo Sebastião", "Engenharia Informática", "paulo.sebastiao@isptec.co.ao"),
        ColegaMock("Joaquim Mbala", "Engenharia Electrotécnica", "joaquim.mbala@isptec.co.ao"),
        ColegaMock("Kátia Fernandes", "Ciências Económicas e Gestão", "katia.fernandes@isptec.co.ao"),
        ColegaMock("Esperança Neto", "Geociências", "esperanca.neto@isptec.co.ao")
    )

    // Solicitantes recentes/disponíveis para o técnico registar pedidos
    val solicitantesTecnico = listOf(
        ColegaMock("Kátia Fernandes", "Ciências Económicas e Gestão", "katia.fernandes@isptec.co.ao"),
        ColegaMock("Paulo Sebastião", "Engenharia Informática", "paulo.sebastiao@isptec.co.ao"),
        ColegaMock("Joaquim Mbala", "Engenharia Electrotécnica", "joaquim.mbala@isptec.co.ao"),
        ColegaMock("Ana Domingos", "Engenharia Informática", "ana.domingos@isptec.co.ao"),
        ColegaMock("Esperança Neto", "Geociências", "esperanca.neto@isptec.co.ao")
    )

    // Pedidos geridos pelo técnico (de vários solicitantes)
    val pedidosTecnico = listOf(
        PedidoMock(
            id = "88214056",
            status = "AGUARDA",
            levantadoEm = "09/12/2026, 14:30",
            prazo = "16/12/2026, 17:00",
            tecnico = "Mário Kiala",
            equipamentos = listOf("Portátil Dell Latitude 5420", "Carregador USB-C 65 W"),
            registadoEm = "09/12/2026, 14:20",
            solicitante = "Ana Domingos",
            solicitanteDepartamento = "Engenharia Informática"
        ),
        PedidoMock(
            id = "44710582",
            status = "PENDENTE",
            levantadoEm = "30/11/2026, 09:15",
            prazo = "04/12/2026, 17:00",
            tecnico = "Mário Kiala",
            equipamentos = listOf("Projector Epson EB-X51", "Cabo HDMI 3 m"),
            atrasado = true,
            registadoEm = "30/11/2026, 09:05",
            responsavel = "Paulo Sebastião",
            responsavelDepartamento = "Engenharia Informática",
            solicitante = "Paulo Sebastião",
            solicitanteDepartamento = "Engenharia Informática",
            ajudador = "Ana Domingos"
        ),
        PedidoMock(
            id = "71920463",
            status = "PENDENTE",
            levantadoEm = "05/12/2026, 08:40",
            prazo = "12/12/2026, 17:00",
            tecnico = "Mário Kiala",
            equipamentos = listOf("Portátil Dell Latitude 5420", "Carregador USB-C 65 W"),
            registadoEm = "05/12/2026, 08:31",
            solicitante = "Ana Domingos",
            solicitanteDepartamento = "Engenharia Informática"
        ),
        PedidoMock(
            id = "62034518",
            status = "PENDENTE",
            levantadoEm = "20/11/2026, 10:10",
            prazo = "15/12/2026, 17:00",
            tecnico = "Teresa Lukamba",
            equipamentos = listOf("Portátil HP ProBook 450 G8"),
            repassado = true,
            registadoEm = "20/11/2026, 10:02",
            responsavel = "Joaquim Mbala",
            responsavelDepartamento = "Engenharia Electrotécnica",
            repassadoEm = "25/11/2026, 14:30",
            solicitante = "Ana Domingos",
            solicitanteDepartamento = "Engenharia Informática"
        ),
        PedidoMock(
            id = "51903421",
            status = "PENDENTE",
            levantadoEm = "07/12/2026, 11:00",
            prazo = "14/12/2026, 17:00",
            tecnico = "Mário Kiala",
            equipamentos = listOf("Webcam Logitech C920"),
            registadoEm = "07/12/2026, 10:50",
            solicitante = "Kátia Fernandes",
            solicitanteDepartamento = "Ciências Económicas e Gestão"
        ),
        PedidoMock(
            id = "15287690",
            status = "DEVOLVIDO",
            levantadoEm = "10/11/2026, 09:00",
            prazo = "17/11/2026, 17:00",
            tecnico = "Mário Kiala",
            equipamentos = listOf("Webcam Logitech C920"),
            devolvidoEm = "17/11/2026, 11:20",
            registadoEm = "10/11/2026, 08:50",
            recebidoPor = "Teresa Lukamba",
            solicitante = "Esperança Neto",
            solicitanteDepartamento = "Geociências"
        ),
        PedidoMock(
            id = "90813356",
            status = "ARQUIVADO",
            levantadoEm = "14/09/2026, 14:20",
            prazo = "21/09/2026, 17:00",
            tecnico = "Mário Kiala",
            equipamentos = listOf("Coluna JBL Go 3"),
            devolvidoEm = "20/09/2026, 10:05",
            observacao = "Pedido arquivado após confirmação da devolução.",
            registadoEm = "14/09/2026, 14:12",
            recebidoPor = "Mário Kiala",
            solicitante = "Joaquim Mbala",
            solicitanteDepartamento = "Engenharia Electrotécnica"
        ),
        PedidoMock(
            id = "66120987",
            status = "CANCELADO",
            levantadoEm = "06/12/2026, 15:10",
            prazo = "-",
            tecnico = "Mário Kiala",
            equipamentos = listOf("Adaptador USB-C para HDMI"),
            observacao = "Cancelado pelo solicitante antes do levantamento.",
            registadoEm = "06/12/2026, 15:10",
            canceladoEm = "06/12/2026, 15:30",
            solicitante = "Ana Domingos",
            solicitanteDepartamento = "Engenharia Informática"
        )
    )

    // Locais partilhados pelos técnicos (GPS e WiFi/Beacon)
    val locais = listOf(
        LocalMock(
            id = "loc-dti",
            nome = "DTI · Balcão de atendimento",
            tipo = "GPS",
            latitude = -8.92035,
            longitude = 13.18612,
            raioMetros = 50,
            isDti = true,
            criadoPor = "Mário Kiala",
            criadoEm = "15/11/2026, 09:00"
        ),
        LocalMock(
            id = "loc-auditorio",
            nome = "Auditório Principal",
            tipo = "GPS",
            latitude = -8.92080,
            longitude = 13.18540,
            raioMetros = 60,
            criadoPor = "Mário Kiala",
            criadoEm = "18/11/2026, 11:20"
        ),
        LocalMock(
            id = "loc-biblioteca",
            nome = "Biblioteca · Piso 1",
            tipo = "WIFI",
            ssids = listOf("ISPTEC-Staff", "eduroam"),
            criadoPor = "Teresa Lukamba",
            criadoEm = "20/11/2026, 14:10"
        ),
        LocalMock(
            id = "loc-b204",
            nome = "Edifício B · Sala B204",
            tipo = "GPS",
            latitude = -8.92115,
            longitude = 13.18695,
            raioMetros = 30,
            criadoPor = "Mário Kiala",
            criadoEm = "22/11/2026, 16:45"
        ),
        LocalMock(
            id = "loc-lab-redes",
            nome = "Laboratório de Redes · Edifício C",
            tipo = "WIFI",
            ssids = listOf("ISPTEC-Staff", "DTI-Balcao"),
            criadoPor = "Teresa Lukamba",
            criadoEm = "25/11/2026, 10:05"
        )
    )

    val redesDetectadas = listOf("ISPTEC-Staff", "eduroam", "ISPTEC-Guest", "DTI-Balcao")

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
    val repassadoEm: String? = null,
    val solicitante: String? = null,
    val solicitanteDepartamento: String? = null,
    val ajudador: String? = null
)

data class LocalMock(
    val id: String,
    val nome: String,
    val tipo: String, // "GPS" ou "WIFI"
    val latitude: Double? = null,
    val longitude: Double? = null,
    val raioMetros: Int? = null,
    val ssids: List<String> = emptyList(),
    val isDti: Boolean = false,
    val criadoPor: String = "Mário Kiala",
    val criadoEm: String = "09/12/2026, 10:00"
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
