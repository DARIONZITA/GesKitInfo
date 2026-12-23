package ao.co.isptec.aplm.geskitinfo.ui.tecnico.receber

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ao.co.isptec.aplm.geskitinfo.data.model.Departamento
import ao.co.isptec.aplm.geskitinfo.data.model.Equipamento
import ao.co.isptec.aplm.geskitinfo.data.model.EstadoPedido
import ao.co.isptec.aplm.geskitinfo.data.model.Pedido
import ao.co.isptec.aplm.geskitinfo.data.repository.RepositorioDemo
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.BarraSuperiorTecnico
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.formatarDataHora
import ao.co.isptec.aplm.geskitinfo.ui.theme.Background
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.GesKitInfoTheme
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Success
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary

private val FundoSucessoSuave = Color(0xFFE8F5E9)
private val FundoAvisoAmbar = Color(0xFFFFF6DB)
private val BarraAmbar = Color(0xFFD99B00)
private val TextoAmbar = Color(0xFF5D4300)

@Composable
fun RecepcaoConcluidaScreen(
    codigoPedido: String,
    onReceberOutro: () -> Unit = {},
    onVerPedido: (String) -> Unit = {},
) {
    val pedidos by RepositorioDemo.pedidos.collectAsStateWithLifecycle()
    val pedido = pedidos.firstOrNull { it.codigo == codigoPedido }

    BackHandler(onBack = onReceberOutro)

    if (pedido == null) {
        Scaffold(
            containerColor = Background,
            topBar = { BarraSuperiorTecnico(titulo = "Recepção concluída") },
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                Text("Pedido não encontrado.", color = TextSecondary)
            }
        }
        return
    }

    RecepcaoConcluidaContent(
        pedido = pedido,
        onReceberOutro = onReceberOutro,
        onVerPedido = { onVerPedido(pedido.codigo) },
    )
}

@Composable
private fun RecepcaoConcluidaContent(
    pedido: Pedido,
    onReceberOutro: () -> Unit,
    onVerPedido: () -> Unit,
) {
    val dataRecepcao = pedido.dataDevolucao ?: System.currentTimeMillis()
    val devolvidoComAtraso = dataRecepcao > pedido.prazoDevolucao
    val qtd = pedido.equipamentos.size
    val textoEquipamentos = if (qtd == 1) "1 equipamento devolvido" else "$qtd equipamentos devolvidos"

    Scaffold(
        containerColor = Background,
        topBar = {
            BarraSuperiorTecnico(titulo = "Recepção concluída")
        },
        bottomBar = {
            Surface(
                color = Color.White,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.navigationBarsPadding()) {
                    HorizontalDivider(thickness = 1.dp, color = Divider)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onReceberOutro,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Primary,
                                contentColor = OnPrimary,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.QrCode2,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Receber outro",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }

                        OutlinedButton(
                            onClick = onVerPedido,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Divider),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White,
                                contentColor = Primary,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Text(
                                text = "Ver pedido",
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
                .padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = CircleShape,
                color = FundoSucessoSuave,
                modifier = Modifier.size(72.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Surface(
                        shape = CircleShape,
                        color = Success,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Recepção realizada com\nsucesso.",
                fontSize = 20.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "$textoEquipamentos por ${pedido.responsavelActual}.",
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
            )

            if (devolvidoComAtraso) {
                Spacer(modifier = Modifier.height(18.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = FundoAvisoAmbar,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .fillMaxHeight()
                                .background(BarraAmbar),
                        )
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = null,
                                tint = BarraAmbar,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Devolvido com atraso (prazo: ${formatarDataHora(pedido.prazoDevolucao)}).",
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                color = TextoAmbar,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Divider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    LinhaComprovativo(
                        icone = Icons.Outlined.Tag,
                        rotulo = "Pedido",
                        valor = pedido.codigo,
                    )
                    LinhaComprovativo(
                        icone = Icons.Outlined.Person,
                        rotulo = "Solicitante",
                        valor = "${pedido.responsavelActual} · ${pedido.departamentoResponsavel.nome}",
                    )
                    LinhaComprovativo(
                        icone = Icons.Outlined.Schedule,
                        rotulo = "Recebido em",
                        valor = formatarDataHora(dataRecepcao),
                    )
                    LinhaComprovativo(
                        icone = Icons.Outlined.Badge,
                        rotulo = "Recebido por",
                        valor = pedido.recebidoPor ?: RepositorioDemo.tecnico.nome,
                    )
                    if (pedido.problemas.isNotEmpty()) {
                        Text(
                            text = "Problemas reportados nesta recepção: ${pedido.problemas.size}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFB3261E),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LinhaComprovativo(
    icone: ImageVector,
    rotulo: String,
    valor: String,
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icone,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = rotulo,
                fontSize = 12.sp,
                color = TextSecondary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = valor,
                fontSize = 14.sp,
                color = TextPrimary,
            )
        }
    }
}

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp")
@Composable
private fun RecepcaoConcluidaPreview() {
    val agora = 1_700_000_000_000L
    val dia = 24L * 60 * 60 * 1000
    val pedido = Pedido(
        codigo = "2775 - 9031",
        dataPedido = agora - 8 * dia,
        tecnico = "Mário Kiala",
        solicitante = "Esperança Neto",
        departamento = Departamento.GEO,
        dataLevantamento = agora - 8 * dia,
        prazoDevolucao = agora - dia,
        localDevolucao = "Balcão do DTI · Edifício A, piso 0",
        equipamentos = listOf(Equipamento("EQ-1001", "Portátil Dell Latitude 5420", "DL5420-7741")),
        estado = EstadoPedido.DEVOLVIDO,
        dataDevolucao = agora,
        recebidoPor = "Mário Kiala",
    )

    GesKitInfoTheme(darkTheme = false, dynamicColor = false) {
        RecepcaoConcluidaContent(
            pedido = pedido,
            onReceberOutro = {},
            onVerPedido = {},
        )
    }
}
