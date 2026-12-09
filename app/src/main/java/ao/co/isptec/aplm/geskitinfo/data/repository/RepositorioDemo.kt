package ao.co.isptec.aplm.geskitinfo.data.repository

import ao.co.isptec.aplm.geskitinfo.data.model.CategoriaEquipamento
import ao.co.isptec.aplm.geskitinfo.data.model.Departamento
import ao.co.isptec.aplm.geskitinfo.data.model.Equipamento
import ao.co.isptec.aplm.geskitinfo.data.model.EstadoPedido
import ao.co.isptec.aplm.geskitinfo.data.model.Local
import ao.co.isptec.aplm.geskitinfo.data.model.Localizacao
import ao.co.isptec.aplm.geskitinfo.data.model.Pedido
import ao.co.isptec.aplm.geskitinfo.data.model.PerfilUtilizador
import ao.co.isptec.aplm.geskitinfo.data.model.Utilizador
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update


object RepositorioDemo {

    private const val HORA = 60L * 60 * 1000
    private const val DIA = 24 * HORA
    private const val LOCAL_DEVOLUCAO = "Balcão do DTI · Edifício A, piso 0"

    private val agora = System.currentTimeMillis()

    private fun atras(dias: Int, horas: Int = 0): Long = agora - dias * DIA - horas * HORA
    private fun depois(dias: Int): Long = agora + dias * DIA

    // ---------- Equipamentos ----------
    private val projector = Equipamento("EQ-1003", "Projector Epson EB-X51", "X5LK1204588", CategoriaEquipamento.PROJECTOR)
    private val caboHdmi = Equipamento("EQ-1007", "Cabo HDMI 3 m", "HD3-0077", CategoriaEquipamento.CABO)
    private val portatil = Equipamento("EQ-1001", "Portátil Dell Latitude 5420", "DL5420-7741", CategoriaEquipamento.PORTATIL)
    private val projectorBenq = Equipamento("EQ-1015", "Projector BenQ MX550", "BQ550-2290", CategoriaEquipamento.PROJECTOR)
    private val caboVga = Equipamento("EQ-1018", "Cabo VGA 5 m", "VGA5-0042", CategoriaEquipamento.CABO)
    private val portatilHp = Equipamento("EQ-1020", "Portátil HP ProBook 450", "HP450-9916", CategoriaEquipamento.PORTATIL)
    private val rato = Equipamento("EQ-1012", "Rato sem fios Logitech", "LG-M185-5521")
    private val extensao = Equipamento("EQ-1010", "Extensão eléctrica 5 m", "EX5-0310")
    private val adaptador = Equipamento("EQ-1022", "Adaptador USB-C para HDMI", "UC-HD-3388", CategoriaEquipamento.CABO)
    private val colunas = Equipamento("EQ-1025", "Colunas Logitech Z120", "Z120-7403")
    private val webcam = Equipamento("EQ-1028", "Câmara web Logitech C920", "C920-1157")

    /** Equipamentos livres no DTI (usados para simular a leitura no Novo pedido). */
    val equipamentosDisponiveis: List<Equipamento> = listOf(
        Equipamento("EQ-1030", "Portátil Lenovo ThinkPad E14", "TP-E14-2201", CategoriaEquipamento.PORTATIL),
        Equipamento("EQ-1031", "Ponteiro laser", "PL-0988"),
        Equipamento("EQ-1032", "Cabo de rede 10 m", "CR10-0457", CategoriaEquipamento.CABO),
        Equipamento("EQ-1033", "Projector Epson EB-E01", "E01-5532", CategoriaEquipamento.PROJECTOR),
    )

    // ---------- Utilizador autenticado (técnico) ----------
    val tecnico = Utilizador(
        nome = "Mário Kiala",
        email = "mario.kiala@isptec.co.ao",
        departamento = Departamento.DTI,
        perfil = PerfilUtilizador.TECNICO_DTI,
    )

    // ---------- Pedidos ----------
    private val _pedidos = MutableStateFlow(criarPedidos())
    val pedidos: StateFlow<List<Pedido>> = _pedidos.asStateFlow()

    private fun pedido(
        codigo: String,
        solicitante: String,
        departamento: Departamento,
        equipamentos: List<Equipamento>,
        estado: EstadoPedido,
        dataPedido: Long,
        prazoDevolucao: Long,
        comAjudador: Boolean = false,
    ) = Pedido(
        codigo = codigo,
        dataPedido = dataPedido,
        tecnico = tecnico.nome,
        solicitante = solicitante,
        departamento = departamento,
        dataLevantamento = dataPedido + 10L * 60 * 1000, // levantado 10 min depois
        prazoDevolucao = prazoDevolucao,
        localDevolucao = LOCAL_DEVOLUCAO,
        equipamentos = equipamentos,
        estado = estado,
        comAjudador = comAjudador,
    )

    private fun criarPedidos(): List<Pedido> = listOf(
        // Pendentes (7): os dois primeiros estão atrasados
        pedido("3056 - 1842", "Ana Domingos", Departamento.EINF, listOf(projector, caboHdmi),
            EstadoPedido.PENDENTE, dataPedido = atras(7), prazoDevolucao = atras(3, 1)),
        pedido("2775 - 9031", "Esperança Neto", Departamento.EELE, listOf(portatil),
            EstadoPedido.PENDENTE, dataPedido = atras(8), prazoDevolucao = atras(1, 1)),
        pedido("3947 - 2815", "Joaquim Mbala", Departamento.ECIV, listOf(projectorBenq, caboVga),
            EstadoPedido.PENDENTE, dataPedido = atras(2), prazoDevolucao = depois(1)),
        pedido("5440 - 1927", "Kátia Fernandes", Departamento.CEG, listOf(portatilHp, rato),
            EstadoPedido.PENDENTE, dataPedido = atras(4), prazoDevolucao = depois(2), comAjudador = true),
        pedido("8264 - 5190", "Paulo Sebastião", Departamento.ARQ, listOf(extensao, adaptador),
            EstadoPedido.PENDENTE, dataPedido = atras(5), prazoDevolucao = depois(1)),
        pedido("7192 - 0463", "Domingas Chivela", Departamento.EMEC, listOf(colunas),
            EstadoPedido.PENDENTE, dataPedido = atras(1), prazoDevolucao = depois(3)),
        pedido("6103 - 7745", "Edson Cambinda", Departamento.GEO, listOf(webcam),
            EstadoPedido.PENDENTE, dataPedido = atras(6), prazoDevolucao = depois(1)),
        // Devolvidos (2)
        pedido("8330 - 6214", "Mónica Tavares", Departamento.BIB, listOf(portatil),
            EstadoPedido.DEVOLVIDO, dataPedido = atras(12), prazoDevolucao = atras(8)),
        pedido("1528 - 7690", "Celso Quimbundo", Departamento.CSH, listOf(projector),
            EstadoPedido.DEVOLVIDO, dataPedido = atras(27), prazoDevolucao = atras(23)),
        // Repassado (1) e arquivado (1)
        pedido("4471 - 3382", "Rosa Fortunato", Departamento.EINF, listOf(rato),
            EstadoPedido.REPASSADO, dataPedido = atras(10), prazoDevolucao = atras(6)),
        pedido("9025 - 1166", "Nelson Paulino", Departamento.EELE, listOf(extensao),
            EstadoPedido.ARQUIVADO, dataPedido = atras(20), prazoDevolucao = atras(16)),
    )

    fun pedidoPorCodigo(codigo: String): Pedido? =
        _pedidos.value.firstOrNull { it.codigo == codigo }

    /** O técnico confirma a recepção: o pedido passa a DEVOLVIDO. */
    fun registarDevolucao(codigo: String) {
        _pedidos.update { lista ->
            lista.map { if (it.codigo == codigo) it.copy(estado = EstadoPedido.DEVOLVIDO) else it }
        }
    }

    // ---------- Locais ----------
    private val _locais = MutableStateFlow(criarLocais())
    val locais: StateFlow<List<Local>> = _locais.asStateFlow()

    private fun criarLocais(): List<Local> = listOf(
        Local("loc-1", "DTI · Balcão de atendimento", Localizacao.Gps(-8.920412, 13.186207, 50), ehDti = true),
        Local("loc-2", "Auditório Principal", Localizacao.Gps(-8.920880, 13.186540, 60)),
        Local("loc-3", "Biblioteca · Piso 1", Localizacao.Wifi(listOf("ISPTEC-BIB-1", "ISPTEC-BIB-2"))),
        Local("loc-4", "Edifício B · Sala B204", Localizacao.Gps(-8.920100, 13.185900, 30)),
        Local("loc-5", "Laboratório de Redes · Edifício C", Localizacao.Wifi(listOf("ISPTEC-LAB-REDES", "ISPTEC-LAB-REDES-5G"))),
    )

    fun adicionarLocal(local: Local) {
        _locais.update { it + local }
    }

    fun removerLocal(id: String) {
        _locais.update { lista -> lista.filterNot { it.id == id } }
    }
}
