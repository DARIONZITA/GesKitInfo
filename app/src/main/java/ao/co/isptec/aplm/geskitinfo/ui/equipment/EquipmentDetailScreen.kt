package ao.co.isptec.aplm.geskitinfo.ui.equipment

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Report
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ao.co.isptec.aplm.geskitinfo.data.mock.EquipamentoMock
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.data.model.ProblemaReportado
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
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
@Composable
fun EquipmentDetailScreen(
    nome: String,
    equipamento: EquipamentoMock?,
    problemaReportado: ProblemaReportado?,
    onBack: () -> Unit,
    onReportar: (tipo: String, descricao: String) -> Unit
) {
    var mostrarSheet by remember { mutableStateOf(false) }

    if (mostrarSheet) {
        ReportarProblemaSheet(
            equipamentos = listOf(nome),
            onDismiss = { mostrarSheet = false },
            onReportar = { _, tipo, descricao ->
                mostrarSheet = false
                onReportar(tipo, descricao)
            }
        )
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
