package ao.co.isptec.aplm.geskitinfo.ui.returns

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ao.co.isptec.aplm.geskitinfo.data.mock.PedidoMock
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.utls.ConfirmarSaidaDialog
import kotlinx.coroutines.delay

/** Tempo (mock) até o técnico simular a leitura do código QR. */
private const val ESPERA_LEITURA_MS = 7000L

/**
 * Ecrã de devolução do solicitante: mostra o QR ao técnico e, após a leitura
 * simulada, o estado "Devolução concluída".
 */
@Composable
fun ReturnScreen(
    pedido: PedidoMock?,
    onFechar: () -> Unit,
    returnViewModel: ReturnViewModel = viewModel(key = "return-${pedido?.id ?: "none"}")
) {
    val uiState by returnViewModel.uiState.collectAsStateWithLifecycle()
    var showConfirmarSaida by remember { mutableStateOf(false) }

    if (pedido == null) {
        LaunchedEffect(Unit) { onFechar() }
        return
    }

    val concluida = pedido.status == "DEVOLVIDO" || uiState.devolucaoConfirmada
    val aguardandoLeitura = !concluida

    BackHandler(enabled = aguardandoLeitura) {
        showConfirmarSaida = true
    }

    val tentarFechar = {
        if (aguardandoLeitura) showConfirmarSaida = true else onFechar()
    }

    if (showConfirmarSaida) {
        ConfirmarSaidaDialog(
            titulo = "A devolução está em curso",
            mensagem = "A devolução ainda está a aguardar a leitura do código pelo técnico. " +
                "Se sair agora, a devolução não fica concluída.",
            onConfirmar = {
                showConfirmarSaida = false
                onFechar()
            },
            onDismiss = { showConfirmarSaida = false }
        )
    }

    LaunchedEffect(pedido.id) {
        if (pedido.status == "PENDENTE" && !uiState.devolucaoConfirmada) {
            delay(ESPERA_LEITURA_MS)
            returnViewModel.onConfirmarDevolucao()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = tentarFechar) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Fechar"
                )
            }
            Text(
                text = if (concluida) "Devolução concluída" else "Devolver equipamentos",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }
        HorizontalDivider(color = Divider)

        if (concluida) {
            ReturnSuccessContent(
                pedido = pedido,
                devolvidoEm = uiState.devolvidoEm,
                modifier = Modifier.weight(1f)
            )
        } else {
            ReturnCodeContent(
                pedido = pedido,
                modifier = Modifier.weight(1f)
            )
        }

        HorizontalDivider(color = Divider)
        Surface(shadowElevation = 8.dp, color = Color.White) {
            Box(modifier = Modifier.padding(16.dp)) {
                if (concluida) {
                    Button(
                        onClick = onFechar,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Primary,
                            contentColor = OnPrimary
                        )
                    ) {
                        Text("Fechar")
                    }
                } else {
                    OutlinedButton(
                        onClick = tentarFechar,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Primary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary)
                    ) {
                        Text("Fechar")
                    }
                }
            }
        }
    }
}
