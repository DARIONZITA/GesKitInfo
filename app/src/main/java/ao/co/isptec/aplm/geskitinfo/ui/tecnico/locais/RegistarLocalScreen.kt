package ao.co.isptec.aplm.geskitinfo.ui.tecnico.locais

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.BarraSuperiorTecnico
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.Error
import ao.co.isptec.aplm.geskitinfo.ui.theme.GesKitInfoTheme
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary

private val FundoAzulSelecionado = Color(0xFFE3F0FC)
private val BordaCampo = Color(0xFFC4C7CC)
private val PlaceholderCor = Color(0xFF80868B)

@Composable
fun RegistarLocalScreen(
    registarViewModel: RegistarLocalViewModel = viewModel(),
    onVoltar: () -> Unit = {},
    onLocalGuardado: () -> Unit = {},
) {
    val uiState by registarViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.guardadoComSucesso) {
        if (uiState.guardadoComSucesso) {
            onLocalGuardado()
        }
    }

    RegistarLocalContent(
        uiState = uiState,
        onVoltar = { if (!uiState.aGuardar) onVoltar() },
        onNomeChange = registarViewModel::onNomeChange,
        onTipoChange = registarViewModel::onTipoChange,
        onUsarLocalizacaoClick = registarViewModel::usarLocalizacaoActual,
        onLatitudeChange = registarViewModel::onLatitudeChange,
        onLongitudeChange = registarViewModel::onLongitudeChange,
        onRaioChange = registarViewModel::onRaioChange,
        onSsidChange = registarViewModel::onSsidChange,
        onAdicionarSsidClick = registarViewModel::adicionarSsidDigitado,
        onAlternarRedeSugerida = registarViewModel::alternarRedeSugerida,
        onRemoverRede = registarViewModel::removerRede,
        onMarcarComoDtiChange = registarViewModel::onMarcarComoDtiChange,
        onGuardarClick = registarViewModel::guardarLocal,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RegistarLocalContent(
    uiState: RegistarLocalUiState,
    onVoltar: () -> Unit,
    onNomeChange: (String) -> Unit,
    onTipoChange: (TipoLocalizacaoForm) -> Unit,
    onUsarLocalizacaoClick: () -> Unit,
    onLatitudeChange: (String) -> Unit,
    onLongitudeChange: (String) -> Unit,
    onRaioChange: (String) -> Unit,
    onSsidChange: (String) -> Unit,
    onAdicionarSsidClick: () -> Unit,
    onAlternarRedeSugerida: (String) -> Unit,
    onRemoverRede: (String) -> Unit,
    onMarcarComoDtiChange: (Boolean) -> Unit,
    onGuardarClick: () -> Unit,
) {
    val editavel = !uiState.aGuardar

    Scaffold(
        containerColor = Color.White,
        topBar = {
            BarraSuperiorTecnico(
                titulo = "Registar local",
                onVoltar = onVoltar,
            )
        },
        bottomBar = {
            Surface(color = Color.White) {
                Column {
                    HorizontalDivider(thickness = 1.dp, color = Divider)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        Button(
                            onClick = onGuardarClick,
                            enabled = !uiState.aGuardar,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Primary,
                                contentColor = OnPrimary,
                                disabledContainerColor = Primary.copy(alpha = 0.75f),
                                disabledContentColor = OnPrimary,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            if (uiState.aGuardar) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = OnPrimary,
                                    strokeWidth = 2.dp,
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "A guardar local...",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Save,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Guardar local",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }
        },
    ) { paddingInterno ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingInterno)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 18.dp),
        ) {
            RotuloCampo("Nome do local")
            Spacer(modifier = Modifier.height(6.dp))
            CampoTextoLocal(
                valor = uiState.nome,
                onValorChange = onNomeChange,
                placeholder = "Ex.: Edifício B · Sala B204",
                habilitado = editavel,
                ehErro = uiState.erroNome != null,
                imeAction = ImeAction.Next,
            )
            if (uiState.erroNome != null) {
                TextoErroCampo(uiState.erroNome)
            }

            Spacer(modifier = Modifier.height(18.dp))

            RotuloCampo("Tipo de localização")
            Spacer(modifier = Modifier.height(6.dp))
            SeletorTipoLocalizacao(
                selecionado = uiState.tipo,
                habilitado = editavel,
                onSelecionar = onTipoChange,
            )

            Spacer(modifier = Modifier.height(18.dp))

            when (uiState.tipo) {
                TipoLocalizacaoForm.GPS -> {
                    SecaoGps(
                        uiState = uiState,
                        editavel = editavel,
                        onUsarLocalizacaoClick = onUsarLocalizacaoClick,
                        onLatitudeChange = onLatitudeChange,
                        onLongitudeChange = onLongitudeChange,
                        onRaioChange = onRaioChange,
                    )
                }

                TipoLocalizacaoForm.WIFI -> {
                    SecaoWifiBeacon(
                        uiState = uiState,
                        editavel = editavel,
                        onSsidChange = onSsidChange,
                        onAdicionarSsidClick = onAdicionarSsidClick,
                        onAlternarRedeSugerida = onAlternarRedeSugerida,
                        onRemoverRede = onRemoverRede,
                    )
                }
            }

            if (!uiState.existeLocalDti) {
                Spacer(modifier = Modifier.height(18.dp))
                CartaoDefinirComoDti(
                    marcado = uiState.marcarComoDti,
                    habilitado = editavel,
                    onCheckedChange = onMarcarComoDtiChange,
                )
            }
        }
    }
}

@Composable
private fun SeletorTipoLocalizacao(
    selecionado: TipoLocalizacaoForm,
    habilitado: Boolean,
    onSelecionar: (TipoLocalizacaoForm) -> Unit,
) {
    val gpsAtivo = selecionado == TipoLocalizacaoForm.GPS
    val wifiAtivo = selecionado == TipoLocalizacaoForm.WIFI

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BordaCampo),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp))
                    .background(if (gpsAtivo) FundoAzulSelecionado else Color.White)
                    .clickable(enabled = habilitado) { onSelecionar(TipoLocalizacaoForm.GPS) },
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (gpsAtivo) Icons.Filled.Check else Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = if (gpsAtivo) Primary else TextPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "GPS",
                        fontSize = 14.sp,
                        fontWeight = if (gpsAtivo) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (gpsAtivo) Primary else TextPrimary,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(if (gpsAtivo || wifiAtivo) Primary.copy(alpha = 0.55f) else BordaCampo),
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(topEnd = 10.dp, bottomEnd = 10.dp))
                    .background(if (wifiAtivo) FundoAzulSelecionado else Color.White)
                    .clickable(enabled = habilitado) { onSelecionar(TipoLocalizacaoForm.WIFI) },
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (wifiAtivo) Icons.Filled.Check else Icons.Filled.Wifi,
                        contentDescription = null,
                        tint = if (wifiAtivo) Primary else TextPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "WiFi / Beacon",
                        fontSize = 14.sp,
                        fontWeight = if (wifiAtivo) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (wifiAtivo) Primary else TextPrimary,
                    )
                }
            }
        }
    }
}

@Composable
private fun SecaoGps(
    uiState: RegistarLocalUiState,
    editavel: Boolean,
    onUsarLocalizacaoClick: () -> Unit,
    onLatitudeChange: (String) -> Unit,
    onLongitudeChange: (String) -> Unit,
    onRaioChange: (String) -> Unit,
) {
    OutlinedButton(
        onClick = onUsarLocalizacaoClick,
        enabled = editavel && !uiState.aObterGps,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, Primary.copy(alpha = 0.65f)),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = Primary,
            containerColor = Color.White,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp),
    ) {
        if (uiState.aObterGps) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                color = Primary,
                strokeWidth = 2.dp,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "A obter localização...",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
            )
        } else {
            Icon(
                imageVector = Icons.Outlined.MyLocation,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Usar a minha localização actual",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            RotuloCampo("Latitude")
            Spacer(modifier = Modifier.height(6.dp))
            CampoTextoLocal(
                valor = uiState.latitude,
                onValorChange = onLatitudeChange,
                placeholder = "-8.920412",
                habilitado = editavel,
                ehErro = uiState.erroCoordenadas != null,
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Next,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            RotuloCampo("Longitude")
            Spacer(modifier = Modifier.height(6.dp))
            CampoTextoLocal(
                valor = uiState.longitude,
                onValorChange = onLongitudeChange,
                placeholder = "13.186207",
                habilitado = editavel,
                ehErro = uiState.erroCoordenadas != null,
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Next,
            )
        }
    }
    if (uiState.erroCoordenadas != null) {
        TextoErroCampo(uiState.erroCoordenadas)
    }

    Spacer(modifier = Modifier.height(16.dp))

    RotuloCampo("Raio (metros)")
    Spacer(modifier = Modifier.height(6.dp))
    CampoTextoLocal(
        valor = uiState.raioMetros,
        onValorChange = onRaioChange,
        placeholder = "50",
        habilitado = editavel,
        ehErro = uiState.erroRaio != null,
        keyboardType = KeyboardType.Number,
        imeAction = ImeAction.Done,
    )
    if (uiState.erroRaio != null) {
        TextoErroCampo(uiState.erroRaio)
    } else {
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Entre 10 e 1000 m. Recomendado: 50 m para uma sala.",
            fontSize = 12.sp,
            lineHeight = 16.sp,
            color = TextSecondary,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SecaoWifiBeacon(
    uiState: RegistarLocalUiState,
    editavel: Boolean,
    onSsidChange: (String) -> Unit,
    onAdicionarSsidClick: () -> Unit,
    onAlternarRedeSugerida: (String) -> Unit,
    onRemoverRede: (String) -> Unit,
) {
    RotuloCampo("Nome da rede (SSID)")
    Spacer(modifier = Modifier.height(6.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CampoTextoLocal(
            valor = uiState.ssidDigitado,
            onValorChange = onSsidChange,
            placeholder = "Ex.: ISPTEC-Staff",
            habilitado = editavel,
            ehErro = uiState.erroRedes != null && uiState.redesAdicionadas.isEmpty(),
            imeAction = ImeAction.Done,
            onDone = onAdicionarSsidClick,
            modifier = Modifier.weight(1f),
        )
        Button(
            onClick = onAdicionarSsidClick,
            enabled = editavel,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Primary,
                contentColor = OnPrimary,
            ),
            modifier = Modifier.height(50.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Adicionar",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Text(
        text = "Redes detectadas perto de si (toque para adicionar):",
        fontSize = 12.5.sp,
        color = TextSecondary,
    )
    Spacer(modifier = Modifier.height(8.dp))

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        uiState.redesSugeridas.forEach { rede ->
            val selecionada = uiState.redesAdicionadas.any { it.equals(rede, ignoreCase = true) }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (selecionada) FundoAzulSelecionado else Color.White,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (selecionada) Primary else BordaCampo,
                ),
                modifier = Modifier.clickable(enabled = editavel) { onAlternarRedeSugerida(rede) },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (selecionada) Icons.Filled.Check else Icons.Filled.Wifi,
                        contentDescription = null,
                        tint = if (selecionada) Primary else TextPrimary,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = rede,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (selecionada) Primary else TextPrimary,
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(18.dp))

    RotuloCampo("Redes do local (${uiState.redesAdicionadas.size})")
    Spacer(modifier = Modifier.height(8.dp))

    if (uiState.redesAdicionadas.isEmpty()) {
        val corTracejada = if (uiState.erroRedes != null) Error else BordaCampo
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .drawBehind {
                    drawRoundRect(
                        color = corTracejada,
                        cornerRadius = CornerRadius(10.dp.toPx()),
                        style = Stroke(
                            width = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
                        ),
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Ainda não adicionou nenhuma rede.",
                fontSize = 13.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
            )
        }
    } else {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Divider),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                uiState.redesAdicionadas.forEachIndexed { index, ssid ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Wifi,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = ssid,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = { onRemoverRede(ssid) },
                            enabled = editavel,
                            modifier = Modifier.size(34.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Remover rede",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    if (index < uiState.redesAdicionadas.lastIndex) {
                        HorizontalDivider(thickness = 1.dp, color = Divider)
                    }
                }
            }
        }
    }

    if (uiState.erroRedes != null) {
        TextoErroCampo(uiState.erroRedes)
    }
}

@Composable
private fun CartaoDefinirComoDti(
    marcado: Boolean,
    habilitado: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = FundoAzulSelecionado.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, Primary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = Primary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Definir como local do DTI",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                )
                Text(
                    text = "Necessário para que os técnicos possam registar novos pedidos.",
                    fontSize = 12.sp,
                    color = TextSecondary,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = marcado,
                onCheckedChange = onCheckedChange,
                enabled = habilitado,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = OnPrimary,
                    checkedTrackColor = Primary,
                ),
            )
        }
    }
}

@Composable
private fun RotuloCampo(texto: String) {
    Text(
        text = texto,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextPrimary,
    )
}

@Composable
private fun TextoErroCampo(texto: String) {
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = texto,
        fontSize = 12.sp,
        color = Error,
    )
}

@Composable
private fun CampoTextoLocal(
    valor: String,
    onValorChange: (String) -> Unit,
    placeholder: String,
    habilitado: Boolean,
    ehErro: Boolean,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Default,
    onDone: () -> Unit = {},
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValorChange,
        enabled = habilitado,
        singleLine = true,
        isError = ehErro,
        placeholder = {
            Text(
                text = placeholder,
                color = PlaceholderCor,
                fontSize = 14.sp,
            )
        },
        shape = RoundedCornerShape(10.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction,
        ),
        keyboardActions = KeyboardActions(
            onDone = { onDone() },
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Primary,
            unfocusedBorderColor = BordaCampo,
            errorBorderColor = Error,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            disabledContainerColor = Color(0xFFF5F5F5),
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = Primary,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp")
@Composable
private fun RegistarLocalGpsPreview() {
    GesKitInfoTheme(darkTheme = false, dynamicColor = false) {
        RegistarLocalContent(
            uiState = RegistarLocalUiState(tipo = TipoLocalizacaoForm.GPS),
            onVoltar = {},
            onNomeChange = {},
            onTipoChange = {},
            onUsarLocalizacaoClick = {},
            onLatitudeChange = {},
            onLongitudeChange = {},
            onRaioChange = {},
            onSsidChange = {},
            onAdicionarSsidClick = {},
            onAlternarRedeSugerida = {},
            onRemoverRede = {},
            onMarcarComoDtiChange = {},
            onGuardarClick = {},
        )
    }
}

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp")
@Composable
private fun RegistarLocalWifiPreview() {
    GesKitInfoTheme(darkTheme = false, dynamicColor = false) {
        RegistarLocalContent(
            uiState = RegistarLocalUiState(tipo = TipoLocalizacaoForm.WIFI),
            onVoltar = {},
            onNomeChange = {},
            onTipoChange = {},
            onUsarLocalizacaoClick = {},
            onLatitudeChange = {},
            onLongitudeChange = {},
            onRaioChange = {},
            onSsidChange = {},
            onAdicionarSsidClick = {},
            onAlternarRedeSugerida = {},
            onRemoverRede = {},
            onMarcarComoDtiChange = {},
            onGuardarClick = {},
        )
    }
}
