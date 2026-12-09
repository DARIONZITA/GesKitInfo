package ao.co.isptec.aplm.geskitinfo.ui.equipment

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.Error
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.PrimaryDark
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary

/**
 * Formulário de reporte de problema em bottom sheet, reutilizável por qualquer
 * ecrã que mostre equipamentos (detalhe do equipamento, detalhe do pedido...).
 *
 * @param equipamentos nomes dos equipamentos onde o problema pode ser reportado.
 * @param onReportar devolve o equipamento escolhido, o tipo e a descrição.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportarProblemaSheet(
    equipamentos: List<String>,
    onDismiss: () -> Unit,
    onReportar: (equipamento: String, tipo: String, descricao: String) -> Unit,
    equipamentoInicial: String? = null
) {
    var equipamentoSelecionado by remember(equipamentos, equipamentoInicial) {
        mutableStateOf(equipamentoInicial ?: equipamentos.firstOrNull().orEmpty())
    }
    var tipoSelecionado by remember { mutableStateOf("") }
    var descricao by remember { mutableStateOf("") }
    var erroTipo by remember { mutableStateOf<String?>(null) }
    var erroDesc by remember { mutableStateOf<String?>(null) }

    val codigo = MockData.equipamentos.firstOrNull { it.nome == equipamentoSelecionado }?.codigo

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Reportar problema",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (codigo.isNullOrBlank()) equipamentoSelecionado else "$equipamentoSelecionado • $codigo",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (equipamentos.size > 1) {
                Text(
                    text = "Equipamento",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Column(modifier = Modifier.fillMaxWidth()) {
                    equipamentos.forEach { nome ->
                        OpcaoSelecionavel(
                            label = nome,
                            selected = equipamentoSelecionado == nome,
                            onClick = { equipamentoSelecionado = nome }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                HorizontalDivider(color = Divider)
                Spacer(modifier = Modifier.height(12.dp))
            }

            Text(
                text = "Tipo de problema",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                TIPOS_PROBLEMA.chunked(2).forEach { linha ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        linha.forEach { tipo ->
                            OpcaoSelecionavel(
                                label = tipo,
                                selected = tipoSelecionado == tipo,
                                onClick = {
                                    tipoSelecionado = tipo
                                    erroTipo = null
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (linha.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            if (erroTipo != null) {
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Error,
                        contentDescription = null,
                        tint = Error,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = erroTipo ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = Error
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Descrição",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = descricao,
                onValueChange = {
                    if (it.length <= 300) {
                        descricao = it
                        erroDesc = null
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Ex.: o ecrã tem um risco no canto superior.") },
                minLines = 4,
                isError = erroDesc != null,
                supportingText = { Text(erroDesc ?: "${descricao.length}/300") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryDark,
                    unfocusedBorderColor = Color(0xFF757575),
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    errorBorderColor = Error,
                    errorTextColor = TextPrimary,
                    errorSupportingTextColor = Error
                )
            )

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    val tipoOk = tipoSelecionado.isNotBlank()
                    val descOk = descricao.trim().length >= 10
                    erroTipo = if (tipoOk) null else "Escolha o tipo de problema."
                    erroDesc = if (descOk) null else "Descreva o problema (mínimo de 10 caracteres)."
                    if (tipoOk && descOk) {
                        onReportar(equipamentoSelecionado, tipoSelecionado, descricao.trim())
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = OnPrimary)
            ) {
                Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Enviar reporte")
            }
            Spacer(modifier = Modifier.height(4.dp))
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancelar", color = Primary)
            }
        }
    }
}

private val TIPOS_PROBLEMA = listOf(
    "Dano físico",
    "Não liga",
    "Ecrã danificado",
    "Bateria fraca",
    "Peça ou acessório em falta",
    "Outro"
)

@Composable
private fun OpcaoSelecionavel(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .defaultMinSize(minHeight = 48.dp)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (selected) Icons.Filled.RadioButtonChecked else Icons.Filled.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (selected) Primary else TextSecondary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary
        )
    }
}
