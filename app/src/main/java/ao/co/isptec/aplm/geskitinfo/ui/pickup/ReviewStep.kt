package ao.co.isptec.aplm.geskitinfo.ui.pickup

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.data.mock.PedidoMock
import ao.co.isptec.aplm.geskitinfo.data.model.ProblemaReportado
import ao.co.isptec.aplm.geskitinfo.ui.equipment.InfoLinha
import ao.co.isptec.aplm.geskitinfo.ui.equipment.ProblemTag
import ao.co.isptec.aplm.geskitinfo.ui.equipment.iconForEquipamento
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary
import ao.co.isptec.aplm.geskitinfo.ui.utls.ConfirmarAcaoDialog

@Composable
internal fun ReviewStep(
    pedido: PedidoMock?,
    problemasReportados: Map<String, ProblemaReportado>,
    onBack: () -> Unit,
    onCancelar: () -> Unit,
    onConfirmar: () -> Unit,
    onEquipamentoClick: (String) -> Unit
) {
    if (pedido == null) return

    var mostrarConfirmar by remember { mutableStateOf(false) }
    var mostrarCancelar by remember { mutableStateOf(false) }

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
                text = "Rever pedido",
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
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            StepIndicator(current = 2, labels = listOf("Ler código", "Rever", "Concluído"))

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Divider)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    InfoLinha("Pedido", formatPedidoId(pedido.id), destaque = true)
                    Spacer(modifier = Modifier.height(10.dp))
                    InfoLinha("Técnico", pedido.tecnico)
                    Spacer(modifier = Modifier.height(10.dp))
                    InfoLinha("Registado em", pedido.levantadoEm)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Equipamentos (${pedido.equipamentos.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Confira os equipamentos. Se algum tiver um problema, reporte ao técnico antes de confirmar.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (problemasReportados.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFF8E1), RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFFFFE082), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "${problemasReportados.size} equipamento(s) com problema reportado.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF8D6E00)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Divider)
            ) {
                Column {
                    pedido.equipamentos.forEachIndexed { index, nome ->
                        val eq = MockData.equipamentos.find { it.nome == nome }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onEquipamentoClick(nome) }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color(0xFFE8F1FB), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = iconForEquipamento(nome),
                                    contentDescription = null,
                                    tint = Primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = nome,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (eq != null) "${eq.codigo} • SN ${eq.numeroSerie}" else "Equipamento",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                if (problemasReportados.containsKey(nome)) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    ProblemTag()
                                }
                            }
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = TextSecondary
                            )
                        }
                        if (index < pedido.equipamentos.lastIndex) {
                            HorizontalDivider(color = Divider)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFF8E1), RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFFFFE082), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = "Ao confirmar, fica responsável por estes equipamentos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF8D6E00)
                )
            }
        }

        Surface(shadowElevation = 8.dp, color = Color.White) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { mostrarCancelar = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Cancelar")
                    }
                    Button(
                        onClick = { mostrarConfirmar = true },
                        modifier = Modifier.weight(1.7f),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Primary,
                            contentColor = OnPrimary
                        )
                    ) {
                        Text("Confirmar levantamento")
                    }
                }
            }
        }
    }

    if (mostrarConfirmar) {
        ConfirmarAcaoDialog(
            titulo = "Confirmar levantamento",
            mensagem = "Fica responsável por ${pedido.equipamentos.size} equipamento(s) " +
                "a partir de agora. Confirma o levantamento deste pedido?",
            textoConfirmar = "Confirmar",
            onConfirmar = {
                mostrarConfirmar = false
                onConfirmar()
            },
            onDismiss = { mostrarConfirmar = false }
        )
    }

    if (mostrarCancelar) {
        ConfirmarAcaoDialog(
            titulo = "Cancelar levantamento",
            mensagem = "Os equipamentos não serão levantados e o pedido continua como está. " +
                "Quer cancelar o levantamento?",
            textoConfirmar = "Cancelar levantamento",
            textoCancelar = "Voltar",
            destrutivo = true,
            onConfirmar = {
                mostrarCancelar = false
                onCancelar()
            },
            onDismiss = { mostrarCancelar = false }
        )
    }
}
