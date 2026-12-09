package ao.co.isptec.aplm.geskitinfo.ui.utls

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import ao.co.isptec.aplm.geskitinfo.ui.theme.Error
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary

/**
 * Modal de confirmação para ações importantes (avançar num fluxo ou
 * cancelar algo em curso). Por omissão confirma em cor primária; usar
 * [destrutivo] para destacar a ação em cor de erro.
 */
@Composable
internal fun ConfirmarAcaoDialog(
    titulo: String,
    mensagem: String,
    onConfirmar: () -> Unit,
    onDismiss: () -> Unit,
    textoConfirmar: String = "Confirmar",
    textoCancelar: String = "Cancelar",
    destrutivo: Boolean = false
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(titulo) },
        text = { Text(mensagem) },
        confirmButton = {
            TextButton(onClick = onConfirmar) {
                Text(
                    text = textoConfirmar,
                    color = if (destrutivo) Error else Primary
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = textoCancelar, color = Primary)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}
