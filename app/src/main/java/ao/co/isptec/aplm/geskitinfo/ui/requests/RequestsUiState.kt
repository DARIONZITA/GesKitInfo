package ao.co.isptec.aplm.geskitinfo.ui.requests

import ao.co.isptec.aplm.geskitinfo.data.mock.PedidoMock
import ao.co.isptec.aplm.geskitinfo.data.model.ProblemaReportado

/** Filtros da lista de pedidos (só UI, sem lógica de negócio). */
enum class PedidosFiltro(val label: String) {
    TODOS("Todos"),
    AGUARDA("A aguardar"),
    PENDENTE("Pendentes"),
    ATRASADO("Em atraso"),
    DEVOLVIDO("Devolvidos"),
    ARQUIVADO("Arquivados")
}

fun PedidoMock.correspondeA(filtro: PedidosFiltro): Boolean = when (filtro) {
    PedidosFiltro.TODOS -> true
    PedidosFiltro.AGUARDA -> status == "AGUARDA"
    PedidosFiltro.PENDENTE -> status == "PENDENTE"
    PedidosFiltro.ATRASADO -> atrasado && status == "PENDENTE"
    PedidosFiltro.DEVOLVIDO -> status == "DEVOLVIDO"
    PedidosFiltro.ARQUIVADO -> status == "ARQUIVADO"
}

data class RequestsUiState(
    val filtro: PedidosFiltro = PedidosFiltro.TODOS,
    val pedidoSelecionado: PedidoMock? = null,
    val equipamentoSelecionado: String? = null,
    val problemasReportados: Map<String, ProblemaReportado> = emptyMap(),
    val notificacoesAbertas: Boolean = false,
    val pedidoEmDevolucao: PedidoMock? = null
)
