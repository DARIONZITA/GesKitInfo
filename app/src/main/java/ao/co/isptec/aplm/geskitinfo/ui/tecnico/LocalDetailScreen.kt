package ao.co.isptec.aplm.geskitinfo.ui.tecnico

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ao.co.isptec.aplm.geskitinfo.data.mock.LocalMock
import ao.co.isptec.aplm.geskitinfo.ui.equipment.InfoLinha
import ao.co.isptec.aplm.geskitinfo.ui.theme.Error
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary
import ao.co.isptec.aplm.geskitinfo.ui.utls.ConfirmarAcaoDialog

@Composable
internal fun LocalDetailScreen(
    local: LocalMock?,
    onBack: () -> Unit,
    onExcluir: () -> Unit
) {
    var mostrarExcluir by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TecnicoBg)
    ) {
        TecnicoTopBar(title = "Detalhe do local", onBack = onBack)

        if (local == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Local não encontrado", color = TextSecondary)
            }
            return@Column
        }

        val isGps = local.tipo == "GPS"

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                Text(
                    text = local.nome,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TecnicoBlueBadge(
                        text = if (isGps) "GPS" else "WiFi / Beacon",
                        icon = if (isGps) Icons.Filled.LocationOn else Icons.Filled.Wifi
                    )
                    if (local.isDti) {
                        TecnicoBlueBadge(
                            text = "LOCAL DO DTI",
                            icon = Icons.Filled.Star
                        )
                    }
                }
            }

            if (local.isDti) {
                TecnicoWarningCard(
                    titulo = "Local usado para registar pedidos",
                    mensagem = "Os técnicos só podem registar pedidos dentro deste local. " +
                        "Se o excluir, ninguém consegue registar pedidos até ser criado outro."
                )
            }

            if (isGps) {
                MapaEsquematico(raioMetros = local.raioMetros ?: 50)
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, TecnicoBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    if (isGps) {
                        val coords = "${local.latitude ?: -8.92035}, ${local.longitude ?: 13.18612}"
                        InfoLinha("Latitude, longitude", coords, icon = Icons.Filled.LocationOn)
                        HorizontalDivider(color = TecnicoBorder, modifier = Modifier.padding(horizontal = 12.dp))
                        InfoLinha("Raio", "${local.raioMetros ?: 50} m", icon = Icons.Filled.Radar)
                    } else {
                        InfoLinha(
                            "Redes configuradas (${local.ssids.size})",
                            local.ssids.joinToString(", ").ifEmpty { "Nenhuma" },
                            icon = Icons.Filled.Wifi
                        )
                    }
                    HorizontalDivider(color = TecnicoBorder, modifier = Modifier.padding(horizontal = 12.dp))
                    InfoLinha("Criado por", local.criadoPor, icon = Icons.Filled.Person)
                    HorizontalDivider(color = TecnicoBorder, modifier = Modifier.padding(horizontal = 12.dp))
                    InfoLinha("Criado em", local.criadoEm, icon = Icons.Filled.DateRange)
                }
            }
        }

        HorizontalDivider(color = TecnicoBorder)
        Surface(color = Color.White) {
            Box(modifier = Modifier.padding(16.dp)) {
                Button(
                    onClick = { mostrarExcluir = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Error,
                        contentColor = OnPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Excluir local", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (mostrarExcluir && local != null) {
        ConfirmarAcaoDialog(
            titulo = "Excluir local",
            mensagem = if (local.isDti) {
                "Este é o local do balcão do DTI usado para registar pedidos. Tem a certeza que pretende excluí-lo?"
            } else {
                "Tem a certeza que pretende excluir \"${local.nome}\"?"
            },
            textoConfirmar = "Excluir",
            destrutivo = true,
            onConfirmar = {
                mostrarExcluir = false
                onExcluir()
            },
            onDismiss = { mostrarExcluir = false }
        )
    }
}

/** Mapa esquemático claro com pino vermelho ao centro e círculo de raio azul translúcido. */
@Composable
private fun MapaEsquematico(raioMetros: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFEEF3F7))
            .border(1.dp, TecnicoBorder, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Quarteirões suaves
            drawRect(
                color = Color(0xFFE3EBF1),
                topLeft = Offset(w * 0.06f, h * 0.12f),
                size = androidx.compose.ui.geometry.Size(w * 0.24f, h * 0.30f)
            )
            drawRect(
                color = Color(0xFFE3EBF1),
                topLeft = Offset(w * 0.66f, h * 0.14f),
                size = androidx.compose.ui.geometry.Size(w * 0.26f, h * 0.28f)
            )
            drawRect(
                color = Color(0xFFE3EBF1),
                topLeft = Offset(w * 0.10f, h * 0.58f),
                size = androidx.compose.ui.geometry.Size(w * 0.28f, h * 0.28f)
            )
            drawRect(
                color = Color(0xFFE3EBF1),
                topLeft = Offset(w * 0.62f, h * 0.56f),
                size = androidx.compose.ui.geometry.Size(w * 0.30f, h * 0.30f)
            )

            // Vias principais e secundárias
            val roadColor = Color.White
            drawLine(roadColor, Offset(0f, h * 0.48f), Offset(w, h * 0.48f), strokeWidth = 14f, cap = StrokeCap.Round)
            drawLine(roadColor, Offset(w * 0.46f, 0f), Offset(w * 0.46f, h), strokeWidth = 14f, cap = StrokeCap.Round)
            drawLine(roadColor, Offset(0f, h * 0.84f), Offset(w, h * 0.72f), strokeWidth = 8f)
            drawLine(roadColor, Offset(w * 0.22f, 0f), Offset(w * 0.28f, h), strokeWidth = 8f)

            val center = Offset(w / 2f, h / 2f)
            val radiusPx = (h * 0.34f).coerceAtLeast(36f)
            drawCircle(
                color = Primary.copy(alpha = 0.16f),
                radius = radiusPx,
                center = center
            )
            drawCircle(
                color = Primary.copy(alpha = 0.55f),
                radius = radiusPx,
                center = center,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f)
            )
        }

        Icon(
            imageVector = Icons.Filled.LocationOn,
            contentDescription = null,
            tint = Error,
            modifier = Modifier
                .size(34.dp)
                .offset(y = (-12).dp)
        )

        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp),
            shape = RoundedCornerShape(6.dp),
            color = Color.White.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, TecnicoBorder)
        ) {
            Text(
                text = "Raio ~${raioMetros} m",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}
