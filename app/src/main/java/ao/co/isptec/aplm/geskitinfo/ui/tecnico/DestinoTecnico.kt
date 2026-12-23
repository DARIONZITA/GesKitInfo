package ao.co.isptec.aplm.geskitinfo.ui.tecnico

import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.graphics.vector.ImageVector

/** Os 4 separadores da barra inferior do técnico (Início, Pedidos, Locais, Perfil). */
enum class DestinoTecnico(
    val rota: String,
    val rotulo: String,
    val icone: ImageVector,
    val iconeSeleccionado: ImageVector,
) {
    INICIO("inicio", "Início", Icons.Outlined.Home, Icons.Filled.Home),
    PEDIDOS("pedidos", "Pedidos", Icons.AutoMirrored.Outlined.ListAlt, Icons.AutoMirrored.Filled.ListAlt),
    LOCAIS("locais", "Locais", Icons.Outlined.LocationOn, Icons.Filled.LocationOn),
    PERFIL("perfil", "Perfil", Icons.Outlined.Person, Icons.Filled.Person),
}

/** Rotas secundárias da área do técnico (abrem por cima sem barra inferior). */
object RotasTecnico {
    const val NOVO_PEDIDO = "novo_pedido"
    const val RECEBER = "receber"
    const val REGISTAR_LOCAL = "registar_local"

    private const val DETALHE_PEDIDO_BASE = "detalhe_pedido"
    const val DETALHE_PEDIDO = "$DETALHE_PEDIDO_BASE/{codigo}"

    private const val CONFIRMAR_RECEPCAO_BASE = "confirmar_recepcao"
    const val CONFIRMAR_RECEPCAO = "$CONFIRMAR_RECEPCAO_BASE/{codigo}"

    private const val RECEPCAO_CONCLUIDA_BASE = "recepcao_concluida"
    const val RECEPCAO_CONCLUIDA = "$RECEPCAO_CONCLUIDA_BASE/{codigo}"

    private const val DETALHE_EQUIPAMENTO_BASE = "detalhe_equipamento"
    const val DETALHE_EQUIPAMENTO = "$DETALHE_EQUIPAMENTO_BASE/{codigoEquipamento}?pedido={codigoPedido}"

    private const val DETALHE_LOCAL_BASE = "detalhe_local"
    const val DETALHE_LOCAL = "$DETALHE_LOCAL_BASE/{idLocal}"

    fun detalhePedido(codigo: String): String =
        "$DETALHE_PEDIDO_BASE/${Uri.encode(codigo)}"

    fun confirmarRecepcao(codigo: String): String =
        "$CONFIRMAR_RECEPCAO_BASE/${Uri.encode(codigo)}"

    fun recepcaoConcluida(codigo: String): String =
        "$RECEPCAO_CONCLUIDA_BASE/${Uri.encode(codigo)}"

    fun detalheEquipamento(codigoEquipamento: String, codigoPedido: String? = null): String {
        val eq = Uri.encode(codigoEquipamento)
        val ped = Uri.encode(codigoPedido.orEmpty())
        return "$DETALHE_EQUIPAMENTO_BASE/$eq?pedido=$ped"
    }

    fun detalheLocal(idLocal: String): String =
        "$DETALHE_LOCAL_BASE/${Uri.encode(idLocal)}"
}
