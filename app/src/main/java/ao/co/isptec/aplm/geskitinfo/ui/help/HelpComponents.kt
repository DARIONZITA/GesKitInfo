package ao.co.isptec.aplm.geskitinfo.ui.help

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.co.isptec.aplm.geskitinfo.ui.theme.AjudaPurpleDark
import ao.co.isptec.aplm.geskitinfo.ui.theme.AjudaPurpleSoft
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary

/** Cabeçalho comum dos ecrãs de ajuda (voltar ou fechar + título). */
@Composable
internal fun HelpHeader(
    titulo: String,
    onVoltar: () -> Unit,
    fechar: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onVoltar) {
            Icon(
                imageVector = if (fechar) Icons.Filled.Close else Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = if (fechar) "Fechar" else "Voltar"
            )
        }
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
    }
    HorizontalDivider(color = Divider)
}

/** Círculo com as iniciais do colega (equivalente ao Avatar do protótipo). */
@Composable
internal fun AjudaAvatar(
    nome: String,
    size: Int = 40
) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .background(AjudaPurpleSoft, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = iniciaisDe(nome),
            fontSize = (size / 2.8f).sp,
            fontWeight = FontWeight.Bold,
            color = AjudaPurpleDark
        )
    }
}

/** Título de secção em maiúsculas, igual às secções do protótipo. */
@Composable
internal fun SecaoAjudaTitulo(texto: String) {
    Text(
        text = texto.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Medium,
        color = TextSecondary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp)
    )
}

private fun iniciaisDe(nome: String): String {
    val partes = nome.trim().split(" ").filter { it.isNotBlank() }
    return when {
        partes.size >= 2 -> "${partes.first().first()}${partes.last().first()}"
        partes.size == 1 -> partes.first().take(1)
        else -> "?"
    }
}
