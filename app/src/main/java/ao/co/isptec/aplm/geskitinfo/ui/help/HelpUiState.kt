package ao.co.isptec.aplm.geskitinfo.ui.help

import ao.co.isptec.aplm.geskitinfo.data.mock.ColegaMock
import ao.co.isptec.aplm.geskitinfo.data.mock.PedidoMock

/** Ecrã atual da aba Ajudas (só UI/navegação, sem lógica de servidor). */
sealed interface HelpEcra {
    data object Lista : HelpEcra
    data object PedirAjuda : HelpEcra
    data class AjudaEnviada(val pedido: PedidoMock, val ajudante: ColegaMock) : HelpEcra
    data object AjudaRecebida : HelpEcra
    data object AjudaAceite : HelpEcra
}

data class HelpUiState(
    val ecra: HelpEcra = HelpEcra.Lista
)
