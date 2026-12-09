package ao.co.isptec.aplm.geskitinfo.ui.tecnico

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.ui.theme.Error
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun RegistarLocalScreen(
    uiState: LocaisUiState,
    onBack: () -> Unit,
    onNomeChange: (String) -> Unit,
    onTipoChange: (String) -> Unit,
    onLatitudeChange: (String) -> Unit,
    onLongitudeChange: (String) -> Unit,
    onRaioChange: (String) -> Unit,
    onUsarLocalizacaoAtual: () -> Unit,
    onSsidInputChange: (String) -> Unit,
    onAdicionarSsid: (String?) -> Unit,
    onRemoverSsid: (String) -> Unit,
    onGuardar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .background(TecnicoBg)
    ) {
        TecnicoTopBar(title = "Registar local", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                FieldLabel("Nome do local")
                Spacer(modifier = Modifier.height(6.dp))
                LocalTextField(
                    value = uiState.nomeForm,
                    onValueChange = onNomeChange,
                    placeholder = "Ex.: Edifício B · Sala B204"
                )
            }

            Column {
                FieldLabel("Tipo de localização")
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TipoSegmentoButton(
                        label = "GPS",
                        icon = Icons.Filled.LocationOn,
                        selected = uiState.tipoForm == "GPS",
                        onClick = { onTipoChange("GPS") },
                        modifier = Modifier.weight(1f)
                    )
                    TipoSegmentoButton(
                        label = "WiFi / Beacon",
                        icon = Icons.Filled.Wifi,
                        selected = uiState.tipoForm == "WIFI",
                        onClick = { onTipoChange("WIFI") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (uiState.tipoForm == "GPS") {
                OutlinedButton(
                    onClick = onUsarLocalizacaoAtual,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Primary),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = Primary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Usar a minha localização actual",
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        FieldLabel("Latitude")
                        Spacer(modifier = Modifier.height(6.dp))
                        LocalTextField(
                            value = uiState.latitudeForm,
                            onValueChange = onLatitudeChange,
                            placeholder = "-8.920412",
                            keyboardType = KeyboardType.Decimal
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        FieldLabel("Longitude")
                        Spacer(modifier = Modifier.height(6.dp))
                        LocalTextField(
                            value = uiState.longitudeForm,
                            onValueChange = onLongitudeChange,
                            placeholder = "13.186207",
                            keyboardType = KeyboardType.Decimal
                        )
                    }
                }

                Column {
                    FieldLabel("Raio (metros)")
                    Spacer(modifier = Modifier.height(6.dp))
                    LocalTextField(
                        value = uiState.raioForm,
                        onValueChange = onRaioChange,
                        placeholder = "50",
                        keyboardType = KeyboardType.Number
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Entre 10 e 1000 m. Recomendado: 50 m para uma sala.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            } else {
                Column {
                    FieldLabel("Nome da rede (SSID)")
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LocalTextField(
                            value = uiState.ssidInputForm,
                            onValueChange = onSsidInputChange,
                            placeholder = "Ex.: ISPTEC-Staff",
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { onAdicionarSsid(null) },
                            enabled = uiState.ssidInputForm.isNotBlank(),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Primary,
                                contentColor = OnPrimary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Adicionar", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Column {
                    Text(
                        text = "Redes detectadas perto de si (toque para adicionar):",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MockData.redesDetectadas.forEach { ssid ->
                            val jaAdicionada = uiState.ssidsForm.any { it.equals(ssid, ignoreCase = true) }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (jaAdicionada) TecnicoBlueSoft else Color.White,
                                border = BorderStroke(
                                    1.dp,
                                    if (jaAdicionada) Primary else TecnicoBorder
                                ),
                                modifier = Modifier.clickable { onAdicionarSsid(ssid) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Wifi,
                                        contentDescription = null,
                                        tint = if (jaAdicionada) Primary else TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = ssid,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = if (jaAdicionada) Primary else TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                Column {
                    FieldLabel("Redes do local (${uiState.ssidsForm.size})")
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White)
                            .border(1.dp, TecnicoBorder, RoundedCornerShape(10.dp))
                    ) {
                        if (uiState.ssidsForm.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Ainda não adicionou nenhuma rede.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        } else {
                            Column {
                                uiState.ssidsForm.forEachIndexed { idx, ssid ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Wifi,
                                            contentDescription = null,
                                            tint = Primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = ssid,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = { onRemoverSsid(ssid) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = "Remover",
                                                tint = TextSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    if (idx < uiState.ssidsForm.lastIndex) {
                                        HorizontalDivider(color = TecnicoBorder)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (uiState.erroForm != null) {
                Text(
                    text = uiState.erroForm,
                    style = MaterialTheme.typography.bodySmall,
                    color = Error
                )
            }
        }

        HorizontalDivider(color = TecnicoBorder)
        Surface(color = Color.White) {
            Box(modifier = Modifier.padding(16.dp)) {
                Button(
                    onClick = onGuardar,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = OnPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Save,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Guardar local", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Medium,
        color = TextPrimary
    )
}

@Composable
private fun LocalTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, color = TextSecondary) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = Primary,
            unfocusedBorderColor = TecnicoBorder,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary
        )
    )
}

@Composable
private fun TipoSegmentoButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(44.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) TecnicoBlueSoft else Color.White,
        border = BorderStroke(1.dp, if (selected) Primary else TecnicoBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (selected) Icons.Filled.Check else icon,
                contentDescription = null,
                tint = if (selected) Primary else TextSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) Primary else TextPrimary
            )
        }
    }
}
