package ao.co.isptec.aplm.geskitinfo.ui.tecnico.locais

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ao.co.isptec.aplm.geskitinfo.data.model.Local
import ao.co.isptec.aplm.geskitinfo.data.model.Localizacao
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.BarraSuperiorTecnico
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.CampoPesquisa
import ao.co.isptec.aplm.geskitinfo.ui.theme.Background
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.GesKitInfoTheme
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary
import java.util.Locale

private val FundoAzulSuave = Color(0xFFE8F1FA)

@Composable
fun LocaisScreen(
    locaisViewModel: LocaisViewModel = viewModel(),
    onLocalClick: ((String) -> Unit)? = null,
    onAdicionarLocalClick: () -> Unit = {},
) {
    val uiState by locaisViewModel.uiState.collectAsStateWithLifecycle()
    var localEmVisualizacao by remember { mutableStateOf<Local?>(null) }

    LocaisContent(
        uiState = uiState,
        onPesquisaChange = locaisViewModel::onPesquisaChange,
        onLocalClick = { local ->
            if (onLocalClick != null) {
                onLocalClick(local.id)
            } else {
                localEmVisualizacao = local
            }
        },
        onAdicionarLocalClick = onAdicionarLocalClick,
    )

    localEmVisualizacao?.let { local ->
        DialogDetalheLocal(
            local = local,
            onFechar = { localEmVisualizacao = null },
        )
    }
}

@Composable
private fun LocaisContent(
    uiState: LocaisUiState,
    onPesquisaChange: (String) -> Unit,
    onLocalClick: (Local) -> Unit,
    onAdicionarLocalClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            BarraSuperiorTecnico(titulo = "Locais")

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 14.dp, bottom = 92.dp),
            ) {
                item {
                    CampoPesquisa(
                        valor = uiState.consultaPesquisa,
                        onValorChange = onPesquisaChange,
                        placeholder = "Pesquisar local",
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Locais partilhados por todos os técnicos.",
                        fontSize = 12.sp,
                        color = TextSecondary,
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                }

                item {
                    if (uiState.locaisVisiveis.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Divider),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Nenhum local encontrado para a pesquisa.",
                                fontSize = 13.sp,
                                color = TextSecondary,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Divider),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column {
                                uiState.locaisVisiveis.forEachIndexed { index, local ->
                                    LinhaLocal(
                                        local = local,
                                        onClick = { onLocalClick(local) },
                                    )
                                    if (index < uiState.locaisVisiveis.lastIndex) {
                                        HorizontalDivider(thickness = 1.dp, color = Divider)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAdicionarLocalClick,
            shape = RoundedCornerShape(16.dp),
            containerColor = Primary,
            contentColor = OnPrimary,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 16.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Registar local",
            )
        }
    }
}

@Composable
private fun LinhaLocal(
    local: Local,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = CircleShape,
            color = FundoAzulSuave,
            modifier = Modifier.size(38.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = when (local.localizacao) {
                        is Localizacao.Gps -> Icons.Outlined.LocationOn
                        is Localizacao.Wifi -> Icons.Filled.Wifi
                    },
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = local.nome,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtituloLocal(local.localizacao),
                fontSize = 12.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (local.ehDti) {
            Spacer(modifier = Modifier.width(8.dp))
            EtiquetaDti()
        }

        Spacer(modifier = Modifier.width(6.dp))

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = "Ver detalhe do local",
            tint = TextSecondary,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun EtiquetaDti() {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = FundoAzulSuave,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = Primary,
                modifier = Modifier.size(12.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "DTI",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Primary,
            )
        }
    }
}

@Composable
private fun DialogDetalheLocal(
    local: Local,
    onFechar: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onFechar,
        containerColor = Color.White,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = local.nome,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (local.ehDti) {
                    EtiquetaDti()
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                when (val loc = local.localizacao) {
                    is Localizacao.Gps -> {
                        Text(
                            text = "Tipo: GPS",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary,
                        )
                        Text(
                            text = String.format(
                                Locale.US,
                                "Coordenadas: %.6f, %.6f",
                                loc.latitude,
                                loc.longitude,
                            ),
                            fontSize = 13.sp,
                            color = TextSecondary,
                        )
                        Text(
                            text = "Raio de deteção: ${loc.raioMetros} m",
                            fontSize = 13.sp,
                            color = TextSecondary,
                        )
                    }

                    is Localizacao.Wifi -> {
                        Text(
                            text = "Tipo: WiFi / Beacon",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary,
                        )
                        Text(
                            text = "Redes registadas (${loc.ids.size}):",
                            fontSize = 13.sp,
                            color = TextSecondary,
                        )
                        loc.ids.forEach { ssid ->
                            Text(
                                text = "• $ssid",
                                fontSize = 13.sp,
                                color = TextPrimary,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onFechar) {
                Text(text = "Fechar", color = Primary)
            }
        },
    )
}

private fun subtituloLocal(localizacao: Localizacao): String = when (localizacao) {
    is Localizacao.Gps -> "GPS · raio de ${localizacao.raioMetros} m"
    is Localizacao.Wifi -> {
        val sufixo = if (localizacao.ids.size == 1) "rede" else "redes"
        "WiFi/Beacon · ${localizacao.ids.size} $sufixo"
    }
}

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp")
@Composable
private fun LocaisScreenPreview() {
    GesKitInfoTheme(darkTheme = false, dynamicColor = false) {
        LocaisContent(
            uiState = LocaisUiState(
                locaisVisiveis = listOf(
                    Local("loc-1", "DTI · Balcão de atendimento", Localizacao.Gps(-8.920412, 13.186207, 50), ehDti = true),
                    Local("loc-2", "Auditório Principal", Localizacao.Gps(-8.920880, 13.186540, 60)),
                    Local("loc-3", "Biblioteca · Piso 1", Localizacao.Wifi(listOf("ISPTEC-BIB-1", "ISPTEC-BIB-2"))),
                    Local("loc-4", "Edifício B · Sala B204", Localizacao.Gps(-8.920100, 13.185900, 30)),
                    Local("loc-5", "Laboratório de Redes · Edifício C", Localizacao.Wifi(listOf("ISPTEC-LAB-REDES", "ISPTEC-LAB-REDES-5G"))),
                ),
            ),
            onPesquisaChange = {},
            onLocalClick = {},
            onAdicionarLocalClick = {},
        )
    }
}
