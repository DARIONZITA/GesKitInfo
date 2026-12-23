package ao.co.isptec.aplm.geskitinfo.ui.utls

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Toast personalizado (Compose): pílula escura em baixo, com ícone de visto
 * em círculo verde + mensagem, a desaparecer ao fim de ~2,2 s.
 * Renderizado uma única vez em [ao.co.isptec.aplm.geskitinfo.MainActivity]
 * através de [ToastOverlay]; os chamadores continuam a usar [mostrarToast].
 */
object ToastOverlayState {
    var mensagem by mutableStateOf<String?>(null)
        private set
    var id by mutableStateOf(0)
        private set

    fun mostrar(mensagem: String) {
        this.mensagem = mensagem
        id++
    }

    fun limpar() {
        mensagem = null
    }
}

/** Mostra um toast de confirmação (apenas UI/mock). O [contexto] é mantido por compatibilidade com os chamadores. */
fun mostrarToast(contexto: Context, mensagem: String) {
    ToastOverlayState.mostrar(mensagem)
}

/** Sobreposição do toast: colocar na raiz do conteúdo para aparecer sobre qualquer ecrã. */
@Composable
fun ToastOverlay(modifier: Modifier = Modifier) {
    val texto = ToastOverlayState.mensagem ?: return
    val id = ToastOverlayState.id

    LaunchedEffect(id) {
        delay(2200)
        ToastOverlayState.limpar()
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .padding(bottom = 72.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF263238))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .background(Color(0xFF2E7D32), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = texto,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                modifier = Modifier.padding(start = 10.dp)
            )
        }
    }
}
