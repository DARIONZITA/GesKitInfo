package ao.co.isptec.aplm.geskitinfo.ui.pickup

import ao.co.isptec.aplm.geskitinfo.data.mock.PedidoMock
import ao.co.isptec.aplm.geskitinfo.data.model.ProblemaReportado

enum class PickupStep { SCAN, REVIEW, EQUIPMENT_DETAIL, SUCCESS, PEDIDO_DETAIL }

data class PickupUiState(
    val step: PickupStep = PickupStep.SCAN,
    val codigo: String = "",
    val cameraGranted: Boolean = false,
    val cameraEnabled: Boolean = true,
    val pedido: PedidoMock? = null,
    val equipamentoSelecionado: String? = null,
    val equipamentoVoltaPara: PickupStep = PickupStep.REVIEW,
    val problemasReportados: Map<String, ProblemaReportado> = emptyMap()
)
