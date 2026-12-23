package ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.co.isptec.aplm.geskitinfo.data.model.EstadoEntrega
import ao.co.isptec.aplm.geskitinfo.data.model.EstadoPedido
import ao.co.isptec.aplm.geskitinfo.ui.theme.Success
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary

private val FundoAtrasada = Color(0xFFFCE8E6)
private val TextoAtrasada = Color(0xFFB3261E)
private val FundoNormal = Color(0xFFE8F5E9)
private val FundoPendente = Color(0xFFFFF3E0)
private val TextoPendente = Color(0xFFE65100)
private val FundoRepassado = Color(0xFFE6EDF6)
private val TextoRepassado = Color(0xFF4A6FA5)
private val FundoArquivado = Color(0xFFF1F3F4)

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

    ChipEstado(
        texto = texto,
        icone = if (atrasada) Icons.Filled.Warning else Icons.Filled.Check,
        corFundo = corFundo,
        corTexto = corTexto,
        modifier = modifier,
    )
}

/** Etiqueta visual do estado do pedido (ATRASADA, PENDENTE, DEVOLVIDO, REPASSADO, ARQUIVADO). */
@Composable
fun EtiquetaEstadoPedido(
    estado: EstadoPedido,
    atrasado: Boolean,
    modifier: Modifier = Modifier,
) {
    when {
        estado == EstadoPedido.PENDENTE && atrasado -> ChipEstado(
            texto = "ATRASADA",
            icone = Icons.Filled.Warning,
            corFundo = FundoAtrasada,
            corTexto = TextoAtrasada,
            modifier = modifier,
        )

        estado == EstadoPedido.PENDENTE -> ChipEstado(
            texto = "PENDENTE",
            icone = Icons.Filled.Schedule,
            corFundo = FundoPendente,
            corTexto = TextoPendente,
            modifier = modifier,
        )

        estado == EstadoPedido.DEVOLVIDO -> ChipEstado(
            texto = "DEVOLVIDO",
            icone = Icons.Filled.Check,
            corFundo = FundoNormal,
            corTexto = Success,
            modifier = modifier,
        )

        estado == EstadoPedido.REPASSADO -> ChipEstado(
            texto = "REPASSADO",
            icone = Icons.AutoMirrored.Filled.Reply,
            corFundo = FundoRepassado,
            corTexto = TextoRepassado,
            modifier = modifier,
        )

        else -> ChipEstado(
            texto = "ARQUIVADO",
            icone = Icons.Filled.Inventory2,
            corFundo = FundoArquivado,
            corTexto = TextSecondary,
            modifier = modifier,
        )
    }
}

@Composable
private fun ChipEstado(
    texto: String,
    icone: ImageVector,
    corFundo: Color,
    corTexto: Color,
    modifier: Modifier = Modifier,
) {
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
                imageVector = icone,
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
