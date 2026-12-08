package ao.co.isptec.aplm.geskitinfo.ui.pickup

import ao.co.isptec.aplm.geskitinfo.data.mock.PedidoMock

enum class PickupStep { SCAN, REVIEW, EQUIPMENT_DETAIL }

/** Problema reportado num equipamento do pedido (tipo + descrição). */
data class ProblemaReportado(
    val tipo: String,
    val descricao: String
)

data class PickupUiState(
    val step: PickupStep = PickupStep.SCAN,
    val codigo: String = "",
    val cameraGranted: Boolean = false,
    val cameraEnabled: Boolean = true,
    val pedido: PedidoMock? = null,
    val equipamentoSelecionado: String? = null,
    val problemasReportados: Map<String, ProblemaReportado> = emptyMap()
)
