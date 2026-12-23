package ao.co.isptec.aplm.geskitinfo.ui.utls

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private const val QR_MODULES = 29
private const val QR_QUIET_ZONE = 2

/**
 * Código QR apenas visual (mock), gerado de forma determinística a partir do
 * número do pedido. Reproduz o padrão do protótipo (marcadores de posição,
 * linhas de sincronização e marcador de alinhamento) sem codificar dados reais.
 */
@Composable
fun QrCodeMock(
    value: String,
    size: Dp = 200.dp,
    modifier: Modifier = Modifier
) {
    val matriz = remember(value) { gerarMatrizQr(value) }

    Canvas(modifier = modifier.size(size)) {
        val total = QR_MODULES + QR_QUIET_ZONE * 2
        val passo = this.size.minDimension / total
        for (y in 0 until QR_MODULES) {
            for (x in 0 until QR_MODULES) {
                if (!matriz[y][x]) continue
                drawRect(
                    color = Color.Black,
                    topLeft = Offset(
                        x = (x + QR_QUIET_ZONE) * passo,
                        y = (y + QR_QUIET_ZONE) * passo
                    ),
                    size = Size(passo, passo)
                )
            }
        }
    }
}

private fun gerarMatrizQr(value: String): Array<BooleanArray> {
    var h = 2166136261L.toInt()
    value.forEach { ch -> h = (h xor ch.code) * 16777619 }

    fun rnd(): Double {
        h = h xor (h shl 13)
        h = h xor (h ushr 17)
        h = h xor (h shl 5)
        return ((h.toLong() and 0xFFFFFFFFL) % 1000) / 1000.0
    }

    val g = Array(QR_MODULES) { BooleanArray(QR_MODULES) { rnd() > 0.52 } }

    fun marcador(ox: Int, oy: Int) {
        for (y in -1..7) {
            for (x in -1..7) {
                val px = ox + x
                val py = oy + y
                if (px !in 0 until QR_MODULES || py !in 0 until QR_MODULES) continue
                val borda = x == 0 || x == 6 || y == 0 || y == 6
                val nucleo = x in 2..4 && y in 2..4
                g[py][px] = x in 0..6 && y in 0..6 && (borda || nucleo)
            }
        }
    }

    marcador(0, 0)
    marcador(QR_MODULES - 7, 0)
    marcador(0, QR_MODULES - 7)

    for (i in 8 until QR_MODULES - 8) {
        g[6][i] = i % 2 == 0
        g[i][6] = i % 2 == 0
    }

    val alinhamento = QR_MODULES - 9
    for (y in -2..2) {
        for (x in -2..2) {
            g[alinhamento + y][alinhamento + x] =
                maxOf(kotlin.math.abs(x), kotlin.math.abs(y)) != 1
        }
    }

    return g
}
