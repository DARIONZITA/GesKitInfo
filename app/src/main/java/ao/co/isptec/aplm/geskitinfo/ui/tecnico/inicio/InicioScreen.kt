package ao.co.isptec.aplm.geskitinfo.ui.tecnico.inicio

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ao.co.isptec.aplm.geskitinfo.data.model.Departamento
import ao.co.isptec.aplm.geskitinfo.data.model.Equipamento
import ao.co.isptec.aplm.geskitinfo.data.model.EstadoPedido
import ao.co.isptec.aplm.geskitinfo.data.model.Local
import ao.co.isptec.aplm.geskitinfo.data.model.Localizacao
import ao.co.isptec.aplm.geskitinfo.data.model.Pedido
import ao.co.isptec.aplm.geskitinfo.ui.theme.Background
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.Error
import ao.co.isptec.aplm.geskitinfo.ui.theme.GesKitInfoTheme
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Success
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Warning

private val FundoVerdeSuave = Color(0xFFE8F5E9)
private val FundoAmbarSuave = Color(0xFFFFF8E1)
private val FundoVermelhoSuave = Color(0xFFFDF2F2)
private val BordaVermelhoSuave = Color(0xFFF2C6C6)
private val BadgeVermelhoFundo = Color(0xFFFCE8E6)
private val BadgeVermelhoTexto = Color(0xFF8C1D18)
private val BordaNeutra = Color(0xFFDADCE0)

@Composable
fun InicioScreen(
    inicioViewModel: InicioViewModel = viewModel(),
    onNovoPedidoClick: () -> Unit = {},
    onReceberClick: () -> Unit = {},
    onVerTodosPedidosClick: () -> Unit = {},
    onPedidoAtrasadoClick: (String) -> Unit = {},
) {
    val uiState by inicioViewModel.uiState.collectAsStateWithLifecycle()

    InicioContent(
        uiState = uiState,
        onNovoPedidoClick = onNovoPedidoClick,
        onReceberClick = onReceberClick,
        onVerTodosPedidosClick = onVerTodosPedidosClick,
        onPedidoAtrasadoClick = onPedidoAtrasadoClick,
    )
}

@Composable
private fun InicioContent(
    uiState: InicioUiState,
    onNovoPedidoClick: () -> Unit,
    onReceberClick: () -> Unit,
    onVerTodosPedidosClick: () -> Unit,
    onPedidoAtrasadoClick: (String) -> Unit,
) {
    var mostrarAlertas by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
    ) {
        BarraSuperiorInicio(
            onNotificacoesClick = { mostrarAlertas = true },
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 18.dp),
        ) {
            Text(
                text = "Bom dia, ${uiState.nomeTecnico}",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Técnico · DTI/ISPTEC",
                fontSize = 13.sp,
                color = TextSecondary,
            )

            Spacer(modifier = Modifier.height(14.dp))

            BannerLocalizacaoDti(localDti = uiState.localDti)

            Spacer(modifier = Modifier.height(16.dp))

            CartaoAcaoNovoPedido(
                habilitado = uiState.localDti != null,
                onClick = onNovoPedidoClick,
            )

            Spacer(modifier = Modifier.height(12.dp))

            CartaoAcaoReceberEquipamento(onClick = onReceberClick)

            Spacer(modifier = Modifier.height(22.dp))

            TituloSecao("RESUMO DE HOJE")
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CartaoMetrica(
                    valor = uiState.pendentesCount,
                    rotulo = "Pendentes",
                    destaqueErro = false,
                    onClick = onVerTodosPedidosClick,
                    modifier = Modifier.weight(1f),
                )
                CartaoMetrica(
                    valor = uiState.atrasadosCount,
                    rotulo = "Atrasados",
                    destaqueErro = true,
                    onClick = onVerTodosPedidosClick,
                    modifier = Modifier.weight(1f),
                )
                CartaoMetrica(
                    valor = uiState.devolvidosCount,
                    rotulo = "Devolvidos",
                    destaqueErro = false,
                    onClick = onVerTodosPedidosClick,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            TituloSecao("PEDIDOS ATRASADOS")
            Spacer(modifier = Modifier.height(10.dp))

            if (uiState.pedidosAtrasados.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Divider),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Sem pedidos atrasados de momento.",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.pedidosAtrasados.forEach { item ->
                        CartaoPedidoAtrasado(
                            item = item,
                            onClick = { onPedidoAtrasadoClick(item.pedido.codigo) },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Ver todos os pedidos",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Primary,
                modifier = Modifier
                    .clickable(onClick = onVerTodosPedidosClick)
                    .padding(vertical = 4.dp),
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (mostrarAlertas) {
        AlertDialog(
            onDismissRequest = { mostrarAlertas = false },
            containerColor = Color.White,
            title = {
                Text(
                    text = "Alertas do DTI",
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                )
            },
            text = {
                val texto = if (uiState.atrasadosCount > 0) {
                    "Existem ${uiState.atrasadosCount} pedido(s) com devolução em atraso. Pode consultá-los na secção Pedidos Atrasados ou na aba Pedidos."
                } else {
                    "Não há alertas pendentes de devoluções em atraso."
                }
                Text(text = texto, color = TextSecondary, fontSize = 14.sp)
            },
            confirmButton = {
                TextButton(onClick = { mostrarAlertas = false }) {
                    Text("Fechar", color = Primary)
                }
            },
        )
    }
}

@Composable
private fun BarraSuperiorInicio(
    onNotificacoesClick: () -> Unit,
) {
    Surface(
        color = Color.White,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 20.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Início",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                )
                IconButton(onClick = onNotificacoesClick) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Alertas",
                        tint = TextPrimary,
                    )
                }
            }
            HorizontalDivider(thickness = 1.dp, color = Divider)
        }
    }
}

@Composable
private fun BannerLocalizacaoDti(localDti: Local?) {
    val noDti = localDti != null
    val corFundo = if (noDti) FundoVerdeSuave else FundoAmbarSuave
    val corConteudo = if (noDti) Success else Color(0xFF8A5A00)

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = corFundo,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (noDti) Icons.Filled.LocationOn else Icons.Filled.Warning,
                contentDescription = null,
                tint = if (noDti) Success else Warning,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = corConteudo)) {
                        append(if (noDti) "No DTI" else "Fora do DTI")
                    }
                    withStyle(SpanStyle(color = corConteudo)) {
                        append(
                            if (localDti != null) {
                                " · ${localDti.nome}"
                            } else {
                                " · Registe um local do DTI para emitir pedidos"
                            }
                        )
                    }
                },
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun CartaoAcaoNovoPedido(
    habilitado: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (habilitado) Primary else Primary.copy(alpha = 0.55f),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = habilitado, onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.AddBox,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(28.dp),
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Novo pedido",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Registar equipamentos para um solicitante",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.88f),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun CartaoAcaoReceberEquipamento(onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BordaNeutra),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(28.dp)
                    .border(
                        width = 1.8.dp,
                        color = Primary,
                        shape = RoundedCornerShape(6.dp),
                    ),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Download,
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Receber equipamento",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Registar a devolução de um pedido",
                    fontSize = 13.sp,
                    color = TextSecondary,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun TituloSecao(texto: String) {
    Text(
        text = texto,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.6.sp,
        color = TextSecondary,
    )
}

@Composable
private fun CartaoMetrica(
    valor: Int,
    rotulo: String,
    destaqueErro: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val corFundo = if (destaqueErro && valor > 0) FundoVermelhoSuave else Color.White
    val corBorda = if (destaqueErro && valor > 0) BordaVermelhoSuave else Divider
    val corNumero = if (destaqueErro && valor > 0) Error else TextPrimary

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = corFundo,
        border = BorderStroke(1.dp, corBorda),
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
        ) {
            Text(
                text = valor.toString(),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = corNumero,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = rotulo,
                fontSize = 12.sp,
                color = TextSecondary,
            )
        }
    }
}

@Composable
private fun CartaoPedidoAtrasado(
    item: PedidoAtrasadoItem,
    onClick: () -> Unit,
) {
    val pedido = item.pedido
    val qtd = pedido.equipamentos.size
    val textoEquipamentos = if (qtd == 1) "1 equipamento" else "$qtd equipamentos"
    val textoDias = if (item.diasEmAtraso == 1) "1 dia" else "${item.diasEmAtraso} dias"

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Divider),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${pedido.codigo} · ${pedido.solicitante}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${pedido.departamento.codigo} · $textoEquipamentos",
                    fontSize = 13.sp,
                    color = TextSecondary,
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = BadgeVermelhoFundo,
            ) {
                Text(
                    text = textoDias,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BadgeVermelhoTexto,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp")
@Composable
private fun InicioScreenPreview() {
    val exemploEquipamento = Equipamento("EQ-1003", "Projector Epson EB-X51", "X5LK1204588")
    val agora = 1_700_000_000_000L
    val dia = 24L * 60 * 60 * 1000
    val atrasado1 = Pedido(
        codigo = "3056 - 1842",
        dataPedido = agora - 7 * dia,
        tecnico = "Mário Kiala",
        solicitante = "Ana Domingos",
        departamento = Departamento.EINF,
        dataLevantamento = agora - 7 * dia,
        prazoDevolucao = agora - 3 * dia,
        localDevolucao = "Balcão do DTI",
        equipamentos = listOf(exemploEquipamento, exemploEquipamento),
        estado = EstadoPedido.PENDENTE,
    )
    val atrasado2 = atrasado1.copy(
        codigo = "2775 - 9031",
        solicitante = "Esperança Neto",
        departamento = Departamento.EELE,
        equipamentos = listOf(exemploEquipamento),
    )

    GesKitInfoTheme(darkTheme = false, dynamicColor = false) {
        InicioContent(
            uiState = InicioUiState(
                nomeTecnico = "Mário Kiala",
                localDti = Local(
                    id = "loc-1",
                    nome = "DTI · Balcão de atendimento",
                    localizacao = Localizacao.Gps(-8.920412, 13.186207, 50),
                    ehDti = true,
                ),
                pendentesCount = 12,
                atrasadosCount = 2,
                devolvidosCount = 5,
                pedidosAtrasados = listOf(
                    PedidoAtrasadoItem(atrasado1, diasEmAtraso = 3),
                    PedidoAtrasadoItem(atrasado2, diasEmAtraso = 1),
                ),
            ),
            onNovoPedidoClick = {},
            onReceberClick = {},
            onVerTodosPedidosClick = {},
            onPedidoAtrasadoClick = {},
        )
    }
}
