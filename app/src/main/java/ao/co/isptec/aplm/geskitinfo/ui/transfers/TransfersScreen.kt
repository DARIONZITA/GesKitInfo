package ao.co.isptec.aplm.geskitinfo.ui.transfers

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.ui.help.AjudaAceiteScreen
import ao.co.isptec.aplm.geskitinfo.ui.help.AjudaRecebidaScreen
import ao.co.isptec.aplm.geskitinfo.ui.help.HelpEcra
import ao.co.isptec.aplm.geskitinfo.ui.help.HelpViewModel
import ao.co.isptec.aplm.geskitinfo.ui.help.PedidoAjudaEnviadoScreen
import ao.co.isptec.aplm.geskitinfo.ui.help.PedirAjudaScreen
import ao.co.isptec.aplm.geskitinfo.ui.pickup.formatPedidoId
import ao.co.isptec.aplm.geskitinfo.ui.theme.AjudaPurple
import ao.co.isptec.aplm.geskitinfo.ui.theme.AjudaPurpleDark
import ao.co.isptec.aplm.geskitinfo.ui.theme.AjudaPurpleSoft
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary

private enum class TransferTab(val label: String) {
    REPASSES("Repasses"),
    AJUDAS("Ajudas")
}

@Composable
fun TransfersScreen(
    helpViewModel: HelpViewModel = viewModel()
) {
    val helpState by helpViewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = helpState.ecra != HelpEcra.Lista) {
        helpViewModel.onVoltar()
    }

    when (val ecra = helpState.ecra) {
        HelpEcra.Lista -> TransferTabs(helpViewModel)

        HelpEcra.PedirAjuda -> PedirAjudaScreen(
            pedidos = helpViewModel.pedidosParaAjuda(),
            colegas = MockData.colegas,
            onVoltar = helpViewModel::onVoltar,
            onEnviar = helpViewModel::onEnviarPedidoAjuda
        )

        is HelpEcra.AjudaEnviada -> PedidoAjudaEnviadoScreen(
            pedido = ecra.pedido,
            ajudante = ecra.ajudante,
            onFechar = helpViewModel::onVoltar
        )

        HelpEcra.AjudaRecebida -> AjudaRecebidaScreen(
            ajuda = MockData.ajudaRecebida,
            onVoltar = helpViewModel::onVoltar,
            onRecusar = helpViewModel::onRecusarAjuda,
            onAceitar = helpViewModel::onAceitarAjuda
        )

        HelpEcra.AjudaAceite -> AjudaAceiteScreen(
            ajuda = MockData.ajudaRecebida,
            onFechar = helpViewModel::onVoltar
        )
    }
}

@Composable
private fun TransferTabs(helpViewModel: HelpViewModel) {
    var tab by remember { mutableStateOf(TransferTab.AJUDAS) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Text(
            text = "Repasses e ajudas",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
        HorizontalDivider(color = Divider)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
        ) {
            TransferTab.entries.forEach { item ->
                val selected = tab == item
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { tab = item }
                        .padding(top = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) Primary else TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .height(3.dp)
                            .background(
                                if (selected) Primary else Color.Transparent,
                                RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)
                            )
                    )
                }
            }
        }
        HorizontalDivider(color = Divider)

        when (tab) {
            TransferTab.REPASSES -> RepassesTab()
            TransferTab.AJUDAS -> AjudasTab(
                onReverAjuda = helpViewModel::onAbrirAjudaRecebida,
                onPedirAjuda = helpViewModel::onPedirAjuda
            )
        }
    }
}

@Composable
private fun RepassesTab() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "A secção de repasses será implementada em seguida.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}

@Composable
private fun AjudasTab(
    onReverAjuda: () -> Unit,
    onPedirAjuda: () -> Unit
) {
    val roxo = AjudaPurple
    val roxoFundo = AjudaPurpleSoft
    val roxoEscuro = AjudaPurpleDark

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Filled.VolunteerActivism,
                contentDescription = null,
                tint = roxo,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Na ajuda, o colega devolve ao DTI por si, mas a responsabilidade continua sua.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        SectionTitle("Para responder")
        ActionCardAjuda(
            icon = Icons.Filled.VolunteerActivism,
            title = "Pedido de ajuda",
            text = "Paulo Sebastião pede-lhe ajuda para devolver 2 equipamentos.",
            cta = "Rever pedido de ajuda",
            border = roxo,
            background = roxoFundo,
            contentColor = roxoEscuro,
            onClick = onReverAjuda
        )

        SectionTitle("Em curso")
        AjudaRow(
            icon = Icons.AutoMirrored.Filled.DirectionsWalk,
            titulo = "Está a ajudar Paulo Sebastião",
            subtitulo = formatPedidoId(MockData.ajudaRecebida.pedido.id) +
                " • devolver até " + MockData.ajudaRecebida.pedido.prazo,
            tag = "A ajudar Paulo",
            tagColor = roxo,
            tagBg = roxoFundo,
            onClick = {}
        )
        Spacer(modifier = Modifier.height(10.dp))
        AjudaRow(
            icon = Icons.Filled.Person,
            titulo = "Joaquim Mbala está a ajudá-lo(a)",
            subtitulo = "O seu pedido 7192-0463",
            tag = "Com ajudador",
            tagColor = roxo,
            tagBg = roxoFundo,
            onClick = {}
        )

        SectionTitle("O que quer fazer?")
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Button(
                onClick = onPedirAjuda,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.VolunteerActivism,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Pedir ajuda para devolver")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Pode pedir ajuda para um pedido que esteja em seu nome.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }

        SectionTitle("Concluídas")
        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .border(1.dp, Color(0xFFBDBDBD), RoundedCornerShape(10.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "As ajudas que pedir ou der aparecem aqui quando terminarem.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Medium,
        color = TextSecondary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp)
    )
}

@Composable
private fun AjudaRow(
    icon: ImageVector,
    titulo: String,
    subtitulo: String,
    tag: String,
    tagColor: Color,
    tagBg: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .border(1.dp, Divider, RoundedCornerShape(10.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitulo,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .background(tagBg, RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = tag,
                    style = MaterialTheme.typography.labelSmall,
                    color = tagColor,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = TextSecondary
            )
        }
    }
}

@Composable
private fun ActionCardAjuda(
    icon: ImageVector,
    title: String,
    text: String,
    cta: String,
    border: Color,
    background: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .border(1.dp, border, RoundedCornerShape(10.dp))
            .background(background, RoundedCornerShape(10.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        androidx.compose.material3.OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(10.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, border),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor)
        ) {
            Text(cta)
        }
    }
}
