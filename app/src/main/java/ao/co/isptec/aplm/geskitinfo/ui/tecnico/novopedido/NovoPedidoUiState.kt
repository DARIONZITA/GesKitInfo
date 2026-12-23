package ao.co.isptec.aplm.geskitinfo.ui.tecnico.novopedido

import ao.co.isptec.aplm.geskitinfo.data.model.Departamento
import ao.co.isptec.aplm.geskitinfo.data.model.Equipamento
import ao.co.isptec.aplm.geskitinfo.data.model.Local
import ao.co.isptec.aplm.geskitinfo.data.model.Pedido
import ao.co.isptec.aplm.geskitinfo.data.repository.RepositorioDemo

data class NovoPedidoUiState(
    val localDti: Local? = null,
    val equipamentosLidos: List<Equipamento> = emptyList(),
    val lanternaAtiva: Boolean = false,
    val avisoLeitura: String? = null,
    val mostrarEntradaManual: Boolean = false,
    val codigoManual: String = "",
    val erroManual: String? = null,
    val mostrarConfirmarRegisto: Boolean = false,
    val solicitanteSelecionado: Pair<String, Departamento> = RepositorioDemo.solicitantesDemo.first(),
    val pedidoRegistado: Pedido? = null,
)
