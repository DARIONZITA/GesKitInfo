package ao.co.isptec.aplm.geskitinfo.data.model

private const val MILIS_POR_DIA = 24L * 60 * 60 * 1000

/** Os 4 estados do pedido definidos no enunciado. */
enum class EstadoPedido(val rotulo: String) {
    PENDENTE("Pendente"),
    DEVOLVIDO("Devolvido"),
    REPASSADO("Repassado"),
    ARQUIVADO("Arquivado"),
}

/** Estado da entrega, calculado a partir do prazo. */
enum class EstadoEntrega { NORMAL, ATRASADA }

data class Pedido(
    val codigo: String,                 // Ex.: "3056 - 1842"
    val dataPedido: Long,               // data/hora em milissegundos
    val tecnico: String,                // técnico que registou o pedido
    val solicitante: String,
    val departamento: Departamento,
    val dataLevantamento: Long?,        // null se ainda não foi levantado
    val prazoDevolucao: Long,
    val localDevolucao: String,
    val equipamentos: List<Equipamento>,
    val estado: EstadoPedido,
    val comAjudador: Boolean = false,
    val responsavelActual: String = solicitante,
    val departamentoResponsavel: Departamento = departamento,
    val dataDevolucao: Long? = null,
    val recebidoPor: String? = null,
    val problemas: List<Problema> = emptyList(),
) {
    /** Só um pedido PENDENTE pode estar atrasado. */
    fun estadoEntrega(agora: Long): EstadoEntrega =
        if (estado == EstadoPedido.PENDENTE && agora > prazoDevolucao) {
            EstadoEntrega.ATRASADA
        } else {
            EstadoEntrega.NORMAL
        }

    /** Dias de atraso (mínimo 1 se estiver atrasado, 0 caso contrário). */
    fun diasEmAtraso(agora: Long): Int =
        if (estadoEntrega(agora) == EstadoEntrega.ATRASADA) {
            ((agora - prazoDevolucao) / MILIS_POR_DIA).toInt().coerceAtLeast(1)
        } else {
            0
        }
}
