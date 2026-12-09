package ao.co.isptec.aplm.geskitinfo.ui.utls

import androidx.compose.runtime.Composable

/**
 * Modal de confirmação de saída de um ecrã onde algo está em processo.
 * Usa um botão de confirmar destacado (por omissão, em cor de erro).
 */
@Composable
internal fun ConfirmarSaidaDialog(
    titulo: String,
    mensagem: String,
    onConfirmar: () -> Unit,
    onDismiss: () -> Unit,
    textoConfirmar: String = "Sair",
    textoCancelar: String = "Continuar"
) {
    ConfirmarAcaoDialog(
        titulo = titulo,
        mensagem = mensagem,
        onConfirmar = onConfirmar,
        onDismiss = onDismiss,
        textoConfirmar = textoConfirmar,
        textoCancelar = textoCancelar,
        destrutivo = true
    )
}
