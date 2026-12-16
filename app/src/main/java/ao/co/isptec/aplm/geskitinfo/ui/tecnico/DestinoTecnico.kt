package ao.co.isptec.aplm.geskitinfo.ui.tecnico

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

/** As 5 abas da barra inferior do técnico (iguais ao protótipo). */
enum class DestinoTecnico(
    val rota: String,
    val rotulo: String,
    val icone: ImageVector,
) {
    NOVO_PEDIDO("novo_pedido", "Novo pedido", Icons.Filled.AddBox),
    RECEBER("receber", "Receber", Icons.Filled.Download),
    PEDIDOS("pedidos", "Pedidos", Icons.AutoMirrored.Filled.ListAlt),
    LOCAIS("locais", "Locais", Icons.Filled.LocationOn),
    PERFIL("perfil", "Perfil", Icons.Filled.Person),
}