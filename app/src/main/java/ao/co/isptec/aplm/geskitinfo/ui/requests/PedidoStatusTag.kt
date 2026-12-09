package ao.co.isptec.aplm.geskitinfo.ui.requests

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ao.co.isptec.aplm.geskitinfo.data.mock.PedidoMock

/** Etiqueta de estado do pedido (visual do protótipo). */
@Composable
internal fun StatusTag(pedido: PedidoMock) {
    val (label, fg, bg, icon) = when {
        pedido.status == "REPASSADO" ->
            StatusVisual("Repassado", Color(0xFF4A6FA5), Color(0xFFE6EDF6), Icons.Filled.Refresh)
        pedido.atrasado && pedido.status == "PENDENTE" ->
            StatusVisual("Atrasada", Color(0xFFC62828), Color(0xFFFFEBEE), Icons.Filled.Warning)
        pedido.repassado && pedido.status == "PENDENTE" ->
            StatusVisual("Repassado", Color(0xFF1565C0), Color(0xFFE3F2FD), Icons.Filled.Refresh)
        pedido.status == "AGUARDA" ->
            StatusVisual("A aguardar", Color(0xFF212121), Color(0xFFFFF8E1), Icons.Filled.Info)
        pedido.status == "PENDENTE" ->
            StatusVisual("Pendente", Color(0xFFBF360C), Color(0xFFFFF3E0), Icons.Filled.DateRange)
        pedido.status == "DEVOLVIDO" ->
            StatusVisual("Devolvido", Color(0xFF2E7D32), Color(0xFFE8F5E9), Icons.Filled.CheckCircle)
        pedido.status == "ARQUIVADO" ->
            StatusVisual("Arquivado", Color(0xFF616161), Color(0xFFEEEEEE), Icons.Filled.List)
        else ->
            StatusVisual("Cancelado", Color(0xFF616161), Color(0xFFEEEEEE), Icons.Filled.Close)
    }

    Row(
        modifier = Modifier
            .background(bg, RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold
        )
    }
}

internal fun formatPedidoCodigo(id: String): String {
    return if (id.length == 8) "${id.take(4)}-${id.drop(4)}" else id
}

private data class StatusVisual(
    val label: String,
    val fg: Color,
    val bg: Color,
    val icon: ImageVector
)
