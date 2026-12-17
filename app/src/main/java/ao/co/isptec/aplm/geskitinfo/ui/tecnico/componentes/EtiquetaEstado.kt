package ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.co.isptec.aplm.geskitinfo.data.model.EstadoEntrega
import ao.co.isptec.aplm.geskitinfo.ui.theme.Success

private val FundoAtrasada = Color(0xFFFCE8E6)
private val TextoAtrasada = Color(0xFFB3261E)
private val FundoNormal = Color(0xFFE8F5E9)

/** Etiqueta visual do estado da entrega (NORMAL ou ATRASADA X DIAS). */
@Composable
fun EtiquetaEntrega(
    estadoEntrega: EstadoEntrega,
    diasEmAtraso: Int = 0,
    modifier: Modifier = Modifier,
) {
    val atrasada = estadoEntrega == EstadoEntrega.ATRASADA
    val corFundo = if (atrasada) FundoAtrasada else FundoNormal
    val corTexto = if (atrasada) TextoAtrasada else Success
    val texto = if (atrasada) {
        val sufixoDia = if (diasEmAtraso == 1) "DIA" else "DIAS"
        "ATRASADA $diasEmAtraso $sufixoDia"
    } else {
        "NORMAL"
    }

    Surface(
        shape = RoundedCornerShape(6.dp),
        color = corFundo,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (atrasada) Icons.Filled.Warning else Icons.Filled.Check,
                contentDescription = null,
                tint = corTexto,
                modifier = Modifier.size(13.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = texto,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = corTexto,
                letterSpacing = 0.3.sp,
            )
        }
    }
}
