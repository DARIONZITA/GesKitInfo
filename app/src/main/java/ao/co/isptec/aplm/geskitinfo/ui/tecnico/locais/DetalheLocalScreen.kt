package ao.co.isptec.aplm.geskitinfo.ui.tecnico.locais

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.RadioButtonChecked
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ao.co.isptec.aplm.geskitinfo.data.model.Local
import ao.co.isptec.aplm.geskitinfo.data.model.Localizacao
import ao.co.isptec.aplm.geskitinfo.data.repository.RepositorioDemo
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.BarraSuperiorTecnico
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.formatarDataHora
import ao.co.isptec.aplm.geskitinfo.ui.theme.Background
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.Error
import ao.co.isptec.aplm.geskitinfo.ui.theme.GesKitInfoTheme
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Warning
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

private val FundoAzulChip = Color(0xFFE3F0FC)
private val FundoAmbarAviso = Color(0xFFFFF8E1)
private val IconeAmbarAviso = Color(0xFF9E6B00)
private val MapaFundo = Color(0xFFEAF0E4)
private val MapaQuarteirao = Color(0xFFDEE5D7)
private val MapaEdificio = Color(0xFFC4CED1)
private val FundoWifiBanner = Color(0xFFF0F5FB)

@Composable
fun DetalheLocalScreen(
    idLocal: String,
    onVoltar: () -> Unit = {},
) {
    val locais by RepositorioDemo.locais.collectAsStateWithLifecycle()
    val localActual = locais.firstOrNull { it.id == idLocal }
    var ultimoLocalValido by remember(idLocal) { mutableStateOf(localActual) }
    LaunchedEffect(localActual) {
        if (localActual != null) {
            ultimoLocalValido = localActual
        }
    }

    var mostrarConfirmacaoExclusao by remember { mutableStateOf(false) }
    var aExcluir by remember { mutableStateOf(false) }
    var excluidoComSucesso by remember { mutableStateOf(false) }
    val escopo = rememberCoroutineScope()

    val local = localActual ?: if (excluidoComSucesso) ultimoLocalValido else null

    if (local == null) {
        Scaffold(
            containerColor = Background,
            topBar = { BarraSuperiorTecnico(titulo = "Detalhe do local", onVoltar = onVoltar) },
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Local não encontrado.",
                    color = TextSecondary,
                    fontSize = 14.sp,
                )
            }
        }
        return
    }

    DetalheLocalContent(
        local = local,
        onVoltar = { if (!aExcluir) onVoltar() },
        onExcluirClick = { if (!aExcluir) mostrarConfirmacaoExclusao = true },
    )

    if (mostrarConfirmacaoExclusao) {
        DialogConfirmarExclusaoLocal(
            local = local,
            aExcluir = aExcluir,
            onCancelar = { if (!aExcluir) mostrarConfirmacaoExclusao = false },
            onConfirmar = {
                if (!aExcluir) {
                    escopo.launch {
                        aExcluir = true
                        delay(700)
                        excluidoComSucesso = true
                        RepositorioDemo.removerLocal(local.id)
                        aExcluir = false
                        mostrarConfirmacaoExclusao = false
                        onVoltar()
                    }
                }
            },
        )
    }
}

@Composable
private fun DetalheLocalContent(
    local: Local,
    onVoltar: () -> Unit,
    onExcluirClick: () -> Unit,
) {
    Scaffold(
        containerColor = Background,
        topBar = {
            BarraSuperiorTecnico(
                titulo = "Detalhe do local",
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
                            onClick = onExcluirClick,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Error,
                                contentColor = OnPrimary,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Excluir local",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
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
                .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            Text(
                text = local.nome,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when (local.localizacao) {
                    is Localizacao.Gps -> EtiquetaDetalheLocal(
                        icone = Icons.Filled.LocationOn,
                        texto = "GPS",
                    )

                    is Localizacao.Wifi -> EtiquetaDetalheLocal(
                        icone = Icons.Filled.Wifi,
                        texto = "WIFI / BEACON",
                    )
                }

                if (local.ehDti) {
                    EtiquetaDetalheLocal(
                        icone = Icons.Filled.Star,
                        texto = "LOCAL DO DTI",
                    )
                }
            }

            if (local.ehDti) {
                Spacer(modifier = Modifier.height(14.dp))
                BannerAvisoLocalDti()
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Divider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    when (val loc = local.localizacao) {
                        is Localizacao.Gps -> MapaSimuladoGps(raioMetros = loc.raioMetros)
                        is Localizacao.Wifi -> VisualizacaoWifiBeacon()
                    }

                    HorizontalDivider(thickness = 1.dp, color = Divider)

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        when (val loc = local.localizacao) {
                            is Localizacao.Gps -> {
                                LinhaMetadadoLocal(
                                    icone = Icons.Outlined.Explore,
                                    rotulo = "Latitude, longitude",
                                    valor = String.format(
                                        Locale.US,
                                        "%.5f, %.5f",
                                        loc.latitude,
                                        loc.longitude,
                                    ),
                                )
                                LinhaMetadadoLocal(
                                    icone = Icons.Outlined.RadioButtonChecked,
                                    rotulo = "Raio",
                                    valor = "${loc.raioMetros} m",
                                )
                            }

                            is Localizacao.Wifi -> {
                                val rotuloRedes = if (loc.ids.size == 1) {
                                    "Rede / Beacon registado"
                                } else {
                                    "Redes / Beacons registados (${loc.ids.size})"
                                }
                                LinhaMetadadoLocal(
                                    icone = Icons.Outlined.Wifi,
                                    rotulo = rotuloRedes,
                                    valor = loc.ids.joinToString("\n"),
                                )
                            }
                        }

                        LinhaMetadadoLocal(
                            icone = Icons.Outlined.Person,
                            rotulo = "Criado por",
                            valor = local.criadoPor,
                        )
                        LinhaMetadadoLocal(
                            icone = Icons.Outlined.CalendarToday,
                            rotulo = "Criado em",
                            valor = if (local.criadoEm > 0L) formatarDataHora(local.criadoEm) else "—",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EtiquetaDetalheLocal(
    icone: ImageVector,
    texto: String,
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = FundoAzulChip,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icone,
                contentDescription = null,
                tint = Primary,
                modifier = Modifier.size(12.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = texto,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Primary,
            )
        }
    }
}

@Composable
private fun BannerAvisoLocalDti() {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = FundoAmbarAviso,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(Warning),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    tint = IconeAmbarAviso,
                    modifier = Modifier
                        .padding(top = 1.dp)
                        .size(20.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Local usado para registar pedidos",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Os técnicos só podem registar pedidos dentro deste local. " +
                            "Se o excluir, ninguém consegue registar pedidos até ser criado outro.",
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = Color(0xFF424242),
                    )
                }
            }
        }
    }
}

@Composable
private fun MapaSimuladoGps(raioMetros: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(155.dp)
            .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
            .background(MapaFundo),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Quarteirões suaves
            drawRect(MapaQuarteirao, topLeft = Offset(0f, 0f), size = Size(w * 0.28f, h * 0.30f))
            drawRect(MapaQuarteirao, topLeft = Offset(w * 0.31f, 0f), size = Size(w * 0.36f, h * 0.30f))
            drawRect(MapaQuarteirao, topLeft = Offset(w * 0.70f, 0f), size = Size(w * 0.30f, h * 0.30f))

            drawRect(MapaQuarteirao, topLeft = Offset(0f, h * 0.34f), size = Size(w * 0.28f, h * 0.38f))
            drawRect(MapaQuarteirao, topLeft = Offset(w * 0.31f, h * 0.34f), size = Size(w * 0.36f, h * 0.38f))
            drawRect(MapaQuarteirao, topLeft = Offset(w * 0.70f, h * 0.34f), size = Size(w * 0.30f, h * 0.38f))

            drawRect(MapaQuarteirao, topLeft = Offset(0f, h * 0.76f), size = Size(w * 0.28f, h * 0.24f))
            drawRect(MapaQuarteirao, topLeft = Offset(w * 0.31f, h * 0.76f), size = Size(w * 0.36f, h * 0.24f))
            drawRect(MapaQuarteirao, topLeft = Offset(w * 0.70f, h * 0.76f), size = Size(w * 0.30f, h * 0.24f))

            // Ruas brancas
            val larguraRua = 5.dp.toPx()
            drawLine(Color.White, Offset(0f, h * 0.32f), Offset(w, h * 0.32f), strokeWidth = larguraRua)
            drawLine(Color.White, Offset(0f, h * 0.74f), Offset(w, h * 0.74f), strokeWidth = larguraRua)
            drawLine(Color.White, Offset(w * 0.295f, 0f), Offset(w * 0.295f, h), strokeWidth = larguraRua)
            drawLine(Color.White, Offset(w * 0.685f, 0f), Offset(w * 0.685f, h), strokeWidth = larguraRua)

            // Edifícios centrais estilizados
            drawRoundRect(
                color = MapaEdificio,
                topLeft = Offset(w * 0.36f, h * 0.43f),
                size = Size(w * 0.11f, h * 0.20f),
                cornerRadius = CornerRadius(4.dp.toPx()),
            )
            drawRoundRect(
                color = MapaEdificio,
                topLeft = Offset(w * 0.51f, h * 0.41f),
                size = Size(w * 0.13f, h * 0.23f),
                cornerRadius = CornerRadius(4.dp.toPx()),
            )

            // Círculo do raio GPS
            val fatorRaio = (raioMetros.coerceIn(20, 120) - 20) / 100f
            val raioPx = (42.dp + (20.dp * fatorRaio)).toPx()
            val centro = Offset(w / 2f, h / 2f)
            drawCircle(
                color = Primary.copy(alpha = 0.15f),
                radius = raioPx,
                center = centro,
            )
            drawCircle(
                color = Primary,
                radius = raioPx,
                center = centro,
                style = Stroke(width = 1.5.dp.toPx()),
            )
        }

        Icon(
            imageVector = Icons.Filled.LocationOn,
            contentDescription = null,
            tint = Error,
            modifier = Modifier
                .size(34.dp)
                .offset(y = (-12).dp),
        )
    }
}

@Composable
private fun VisualizacaoWifiBeacon() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(135.dp)
            .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
            .background(FundoWifiBanner),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centro = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = Primary.copy(alpha = 0.08f),
                radius = 58.dp.toPx(),
                center = centro,
            )
            drawCircle(
                color = Primary.copy(alpha = 0.14f),
                radius = 40.dp.toPx(),
                center = centro,
            )
        }
        Surface(
            shape = CircleShape,
            color = Color.White,
            border = BorderStroke(1.dp, Primary.copy(alpha = 0.25f)),
            modifier = Modifier.size(52.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Wifi,
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
    }
}

@Composable
private fun LinhaMetadadoLocal(
    icone: ImageVector,
    rotulo: String,
    valor: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = icone,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = rotulo,
                fontSize = 12.sp,
                color = TextSecondary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = valor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                lineHeight = 20.sp,
            )
        }
    }
}

@Composable
private fun DialogConfirmarExclusaoLocal(
    local: Local,
    aExcluir: Boolean,
    onCancelar: () -> Unit,
    onConfirmar: () -> Unit,
) {
    Dialog(onDismissRequest = { if (!aExcluir) onCancelar() }) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = null,
                    tint = Error,
                    modifier = Modifier.size(24.dp),
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Excluir \"${local.nome}\"?",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    lineHeight = 25.sp,
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = TextPrimary)) {
                            append("Esta acção afecta todos os utilizadores")
                        }
                        append(" e não pode ser anulada.")
                    },
                    fontSize = 14.sp,
                    color = TextSecondary,
                    lineHeight = 20.sp,
                )

                if (local.ehDti) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Este é o local do DTI: sem ele, nenhum técnico consegue registar pedidos.",
                        fontSize = 14.sp,
                        color = Error,
                        lineHeight = 20.sp,
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = onCancelar,
                        enabled = !aExcluir,
                    ) {
                        Text(
                            text = "Cancelar",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (aExcluir) TextSecondary else Primary,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onConfirmar,
                        enabled = !aExcluir,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Error,
                            contentColor = OnPrimary,
                            disabledContainerColor = Error.copy(alpha = 0.75f),
                            disabledContentColor = OnPrimary,
                        ),
                    ) {
                        if (aExcluir) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = OnPrimary,
                                strokeWidth = 2.dp,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "A excluir...",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        } else {
                            Text(
                                text = "Excluir local",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp")
@Composable
private fun DetalheLocalGpsDtiPreview() {
    GesKitInfoTheme(darkTheme = false, dynamicColor = false) {
        DetalheLocalContent(
            local = Local(
                id = "loc-1",
                nome = "DTI · Balcão de atendimento",
                localizacao = Localizacao.Gps(-8.920412, 13.186207, 50),
                ehDti = true,
                criadoPor = "Mário Kiala",
                criadoEm = 1_788_339_600_000L,
            ),
            onVoltar = {},
            onExcluirClick = {},
        )
    }
}

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp")
@Composable
private fun DialogExclusaoDtiPreview() {
    GesKitInfoTheme(darkTheme = false, dynamicColor = false) {
        Box(modifier = Modifier.fillMaxSize().background(Color(0x66000000))) {
            DialogConfirmarExclusaoLocal(
                local = Local(
                    id = "loc-1",
                    nome = "DTI · Balcão de atendimento",
                    localizacao = Localizacao.Gps(-8.920412, 13.186207, 50),
                    ehDti = true,
                ),
                aExcluir = false,
                onCancelar = {},
                onConfirmar = {},
            )
        }
    }
}
