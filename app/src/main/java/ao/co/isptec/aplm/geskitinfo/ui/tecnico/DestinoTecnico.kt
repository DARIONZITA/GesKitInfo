package ao.co.isptec.aplm.geskitinfo.ui.tecnico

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
    const val CONFIRMAR_RECEPCAO_BASE = "confirmar_recepcao"
    const val CONFIRMAR_RECEPCAO = "$CONFIRMAR_RECEPCAO_BASE/{codigo}"

    fun confirmarRecepcao(codigo: String): String = "$CONFIRMAR_RECEPCAO_BASE/$codigo"
}
