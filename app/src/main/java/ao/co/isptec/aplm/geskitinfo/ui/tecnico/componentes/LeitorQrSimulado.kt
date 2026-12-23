package ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FlashlightOff
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val FundoScannerTopo = Color(0xFF1D242C)
private val FundoScannerBase = Color(0xFF10151B)
private val LinhaScannerAzul = Color(0xFF2979FF)

/**
 * Área de leitura QR simulada para a Etapa 2 (GUI/mock), reutilizável em
 * "Receber equipamento" e "Novo pedido".
 */
@Composable
fun LeitorQrSimulado(
    instrucao: String,
    lanternaAtiva: Boolean,
    onSimularLeitura: () -> Unit,
    onAlternarLanterna: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(216.dp)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(FundoScannerTopo, FundoScannerBase),
                )
            )
            .clickable(onClick = onSimularLeitura)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = Color.Black.copy(alpha = 0.55f),
            modifier = Modifier.align(Alignment.TopStart),
        ) {
            Text(
                text = "Protótipo: toque para simular leitura",
                color = Color.White,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
        }

        IconButton(
            onClick = onAlternarLanterna,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(36.dp),
        ) {
            Icon(
                imageVector = if (lanternaAtiva) {
                    Icons.Outlined.FlashlightOn
                } else {
                    Icons.Outlined.FlashlightOff
                },
                contentDescription = "Alternar lanterna",
                tint = if (lanternaAtiva) Color(0xFFFFD54F) else Color.White,
                modifier = Modifier.size(22.dp),
            )
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(14.dp))
            MolduraQr(modifier = Modifier.size(124.dp))
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = instrucao,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun MolduraQr(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val tamanhoCanto = 24.dp.toPx()
        val espessura = 3.dp.toPx()
        val largura = size.width
        val altura = size.height

        fun canto(inicio: Offset, meio: Offset, fim: Offset) {
            drawLine(Color.White, inicio, meio, strokeWidth = espessura, cap = StrokeCap.Round)
            drawLine(Color.White, meio, fim, strokeWidth = espessura, cap = StrokeCap.Round)
        }

        canto(Offset(0f, tamanhoCanto), Offset(0f, 0f), Offset(tamanhoCanto, 0f))
        canto(Offset(largura - tamanhoCanto, 0f), Offset(largura, 0f), Offset(largura, tamanhoCanto))
        canto(Offset(0f, altura - tamanhoCanto), Offset(0f, altura), Offset(tamanhoCanto, altura))
        canto(Offset(largura - tamanhoCanto, altura), Offset(largura, altura), Offset(largura, altura - tamanhoCanto))

        val yLinha = altura * 0.22f
        drawLine(
            color = LinhaScannerAzul.copy(alpha = 0.45f),
            start = Offset(10.dp.toPx(), yLinha),
            end = Offset(largura - 10.dp.toPx(), yLinha),
            strokeWidth = 6.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawLine(
            color = LinhaScannerAzul,
            start = Offset(12.dp.toPx(), yLinha),
            end = Offset(largura - 12.dp.toPx(), yLinha),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}
