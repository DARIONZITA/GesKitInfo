package ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Cable
import androidx.compose.material.icons.outlined.DevicesOther
import androidx.compose.material.icons.outlined.Laptop
import androidx.compose.material.icons.outlined.Mouse
import androidx.compose.material.icons.outlined.PresentToAll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import ao.co.isptec.aplm.geskitinfo.data.model.CategoriaEquipamento
import ao.co.isptec.aplm.geskitinfo.data.model.Equipamento
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val CaixaIconeEquipamento = Color(0xFFE8F1FA)

fun formatarDataHora(millis: Long): String {
    val formato = SimpleDateFormat("dd/MM/yyyy, HH:mm", Locale.getDefault())
    return formato.format(Date(millis))
}

fun iconePorCategoria(categoria: CategoriaEquipamento): ImageVector = when (categoria) {
    CategoriaEquipamento.PROJECTOR -> Icons.Outlined.PresentToAll
    CategoriaEquipamento.CABO -> Icons.Outlined.Cable
    CategoriaEquipamento.PORTATIL -> Icons.Outlined.Laptop
    CategoriaEquipamento.PERIFERICO -> Icons.Outlined.Mouse
    CategoriaEquipamento.OUTRO -> Icons.Outlined.DevicesOther
}

/** Barra superior padrão das telas secundárias do técnico (fundo branco, seta ← e divisória). */
@Composable
fun BarraSuperiorTecnico(
    titulo: String,
    subtitulo: String? = null,
    onVoltar: (() -> Unit)? = null,
    acaoDireita: @Composable (() -> Unit)? = null,
) {
    Surface(
        color = Color.White,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(
                        start = if (onVoltar != null) 4.dp else 20.dp,
                        end = 8.dp,
                        top = 8.dp,
                        bottom = 8.dp,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onVoltar != null) {
                    IconButton(onClick = onVoltar) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                            tint = TextPrimary,
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = titulo,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                    )
                    if (subtitulo != null) {
                        Text(
                            text = subtitulo,
                            fontSize = 13.sp,
                            color = TextSecondary,
                        )
                    }
                }
                acaoDireita?.invoke()
            }
            HorizontalDivider(thickness = 1.dp, color = Divider)
        }
    }
}

/** Linha reutilizável de equipamento com ícone por categoria, código, série e ação opcional à direita. */
@Composable
fun LinhaEquipamento(
    equipamento: Equipamento,
    modifier: Modifier = Modifier,
    temProblema: Boolean = false,
    acaoDireita: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = CaixaIconeEquipamento,
            modifier = Modifier.size(38.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = iconePorCategoria(equipamento.categoria),
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = equipamento.nome,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${equipamento.codigo} · SN ${equipamento.numeroSerie}",
                fontSize = 12.sp,
                color = TextSecondary,
            )
            if (temProblema) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Problema reportado",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFB3261E),
                )
            }
        }
        if (acaoDireita != null) {
            Spacer(modifier = Modifier.width(8.dp))
            acaoDireita()
        }
    }
}
