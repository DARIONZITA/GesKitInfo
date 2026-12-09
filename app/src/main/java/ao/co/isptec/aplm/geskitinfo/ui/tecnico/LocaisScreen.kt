package ao.co.isptec.aplm.geskitinfo.ui.tecnico

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ao.co.isptec.aplm.geskitinfo.data.mock.LocalMock
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary
import ao.co.isptec.aplm.geskitinfo.ui.utls.mostrarToast

/**
 * Aba "Locais" do técnico: lista partilhada de locais (GPS/WiFi),
 * registo de novo local e detalhe/exclusão.
 */
@Composable
fun LocaisScreen(
    locaisViewModel: LocaisViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by locaisViewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = uiState.step != LocaisStep.LISTA) {
        locaisViewModel.onVoltarLista()
    }

    when (uiState.step) {
        LocaisStep.REGISTAR -> RegistarLocalScreen(
            uiState = uiState,
            onBack = locaisViewModel::onVoltarLista,
            onNomeChange = locaisViewModel::onNomeFormChange,
            onTipoChange = locaisViewModel::onTipoFormChange,
            onLatitudeChange = locaisViewModel::onLatitudeChange,
            onLongitudeChange = locaisViewModel::onLongitudeChange,
            onRaioChange = locaisViewModel::onRaioChange,
            onUsarLocalizacaoAtual = {
                locaisViewModel.onUsarLocalizacaoAtual()
                mostrarToast(context, "Localização atual preenchida.")
            },
            onSsidInputChange = locaisViewModel::onSsidInputChange,
            onAdicionarSsid = locaisViewModel::onAdicionarSsid,
            onRemoverSsid = locaisViewModel::onRemoverSsid,
            onGuardar = {
                if (locaisViewModel.onGuardarLocal()) {
                    mostrarToast(context, "Local registado.")
                }
            }
        )

        LocaisStep.DETALHE -> LocalDetailScreen(
            local = uiState.localSelecionado,
            onBack = locaisViewModel::onVoltarLista,
            onExcluir = {
                locaisViewModel.onExcluirLocalSelecionado()
                mostrarToast(context, "Local excluído.")
            }
        )

        LocaisStep.LISTA -> {
            val lista = locaisViewModel.locaisFiltrados()
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TecnicoBg)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    TecnicoTopBar(title = "Locais")

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 88.dp)
                    ) {
                        TecnicoSearchPill(
                            query = uiState.pesquisa,
                            onQueryChange = locaisViewModel::onPesquisaChange,
                            placeholder = "Pesquisar local"
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Locais partilhados por todos os técnicos",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        if (lista.isEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, TecnicoBorder),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Nenhum local encontrado.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                        } else {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, TecnicoBorder),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Column {
                                    lista.forEachIndexed { index, local ->
                                        LocalRow(
                                            local = local,
                                            onClick = { locaisViewModel.onAbrirDetalhe(local) }
                                        )
                                        if (index < lista.lastIndex) {
                                            HorizontalDivider(
                                                color = TecnicoBorder,
                                                modifier = Modifier.padding(horizontal = 16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                FloatingActionButton(
                    onClick = locaisViewModel::onAbrirRegistar,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    containerColor = Primary,
                    contentColor = OnPrimary,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Registar local"
                    )
                }
            }
        }
    }
}

@Composable
private fun LocalRow(
    local: LocalMock,
    onClick: () -> Unit
) {
    val isGps = local.tipo == "GPS"
    val subtitulo = if (isGps) {
        "GPS · raio de ${local.raioMetros ?: 50} m"
    } else {
        val count = local.ssids.size
        "WiFi/Beacon · $count ${if (count == 1) "rede" else "redes"}"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(TecnicoBlueSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isGps) Icons.Filled.LocationOn else Icons.Filled.Wifi,
                contentDescription = null,
                tint = Primary,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = local.nome,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (local.isDti) {
                    Spacer(modifier = Modifier.width(8.dp))
                    TecnicoBlueBadge(
                        text = "DTI",
                        icon = Icons.Filled.Star
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = TextSecondary
        )
    }
}
