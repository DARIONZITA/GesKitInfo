package ao.co.isptec.aplm.geskitinfo.ui.equipment

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ao.co.isptec.aplm.geskitinfo.data.mock.EquipamentoMock
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.data.model.ProblemaReportado
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.Error
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.PrimaryDark
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary

/**
 * Ecrã de detalhe de um equipamento, com a opção de reportar problema.
 * Independente do fluxo que o abre (levantamento, meus pedidos, repasses...).
 *
 * @param nome nome do equipamento (usado quando não há registo em [MockData]).
 * @param equipamento registo completo do equipamento, se existir.
 * @param problemaReportado problema já reportado, se houver.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipmentDetailScreen(
    nome: String,
    equipamento: EquipamentoMock?,
    problemaReportado: ProblemaReportado?,
    onBack: () -> Unit,
    onReportar: (tipo: String, descricao: String) -> Unit
) {
    var mostrarSheet by remember { mutableStateOf(false) }
    var tipoSelecionado by remember { mutableStateOf("") }
    var descricao by remember { mutableStateOf("") }
    var erroTipo by remember { mutableStateOf<String?>(null) }
    var erroDesc by remember { mutableStateOf<String?>(null) }
    val tiposProblema = listOf(
        "Dano físico",
        "Não liga",
        "Ecrã danificado",
        "Bateria fraca",
        "Peça ou acessório em falta",
        "Outro"
    )

    if (mostrarSheet) {
        ModalBottomSheet(
            onDismissRequest = { mostrarSheet = false },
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
                    text = "$nome • ${equipamento?.codigo ?: ""}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Tipo de problema",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    tiposProblema.chunked(2).forEach { linha ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            linha.forEach { tipo ->
                                ProblemOption(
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
                            onReportar(tipoSelecionado, descricao.trim())
                            tipoSelecionado = ""
                            descricao = ""
                            mostrarSheet = false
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
                    onClick = { mostrarSheet = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancelar", color = Primary)
                }
            }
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
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Voltar"
                )
            }
            Text(
                text = "Equipamento",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }
        HorizontalDivider(color = Divider)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(Color(0xFFE8F1FB), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = iconForEquipamento(nome),
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(44.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = nome,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = equipamento?.codigo ?: "—",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            if (problemaReportado != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFF8E1), RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFFFFE082), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = "Problema reportado: ${problemaReportado.tipo}",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "\"${problemaReportado.descricao}\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${MockData.USER_NOME} · agora",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Divider)
            ) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    InfoLinha("Categoria", equipamento?.categoria ?: "—", icon = Icons.Filled.Category)
                    HorizontalDivider(color = Divider, modifier = Modifier.padding(horizontal = 12.dp))
                    InfoLinha("Número de série", equipamento?.numeroSerie ?: "—", icon = Icons.Filled.LocalOffer)
                    HorizontalDivider(color = Divider, modifier = Modifier.padding(horizontal = 12.dp))
                    InfoLinha(
                        "Estado",
                        "Emprestado (a confirmar no levantamento)",
                        icon = Icons.Filled.LockClock
                    )
                    if (!equipamento?.observacoes.isNullOrBlank()) {
                        HorizontalDivider(color = Divider, modifier = Modifier.padding(horizontal = 12.dp))
                        InfoLinha("Observações", equipamento?.observacoes ?: "", icon = Icons.Filled.Notes)
                    }
                }
            }
        }

        if (problemaReportado == null) {
            Surface(shadowElevation = 8.dp, color = Color.White) {
                Box(modifier = Modifier.padding(16.dp)) {
                    OutlinedButton(
                        onClick = { mostrarSheet = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Filled.Report, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reportar problema")
                    }
                }
            }
        }
    }
}

@Composable
private fun ProblemOption(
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
