package ao.co.isptec.aplm.geskitinfo.ui.tecnico.pedidos

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ao.co.isptec.aplm.geskitinfo.data.model.CategoriaEquipamento
import ao.co.isptec.aplm.geskitinfo.data.model.Departamento
import ao.co.isptec.aplm.geskitinfo.data.model.Equipamento
import ao.co.isptec.aplm.geskitinfo.data.model.EstadoEntrega
import ao.co.isptec.aplm.geskitinfo.data.model.EstadoPedido
import ao.co.isptec.aplm.geskitinfo.data.model.Pedido
import ao.co.isptec.aplm.geskitinfo.data.repository.RepositorioDemo
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.BarraSuperiorTecnico
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.EtiquetaEstadoPedido
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.LinhaEquipamento
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.formatarDataHora
import ao.co.isptec.aplm.geskitinfo.ui.theme.Background
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.Error
import ao.co.isptec.aplm.geskitinfo.ui.theme.GesKitInfoTheme
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary

@Composable
fun DetalhePedidoScreen(
    codigoPedido: String,
    onVoltar: () -> Unit = {},
    onReceberClick: (String) -> Unit = {},
    onEquipamentoClick: (codigoEquipamento: String, codigoPedido: String) -> Unit = { _, _ -> },
) {
    val pedidos by RepositorioDemo.pedidos.collectAsStateWithLifecycle()
    val pedido = pedidos.firstOrNull { it.codigo == codigoPedido }

    if (pedido == null) {
        Scaffold(
            containerColor = Background,
            topBar = { BarraSuperiorTecnico(titulo = "Detalhe do pedido", onVoltar = onVoltar) },
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Pedido não encontrado.",
                    color = TextSecondary,
                    fontSize = 14.sp,
                )
            }
        }
        return
    }

    DetalhePedidoContent(
        pedido = pedido,
        agora = System.currentTimeMillis(),
        onVoltar = onVoltar,
        onReceberClick = { onReceberClick(pedido.codigo) },
        onEquipamentoClick = { codigoEq -> onEquipamentoClick(codigoEq, pedido.codigo) },
    )
}

@Composable
private fun DetalhePedidoContent(
    pedido: Pedido,
    agora: Long,
    onVoltar: () -> Unit,
    onReceberClick: () -> Unit,
    onEquipamentoClick: (String) -> Unit,
) {
    val atrasado = pedido.estadoEntrega(agora) == EstadoEntrega.ATRASADA
    val mostrarReceber = pedido.estado == EstadoPedido.PENDENTE

    Scaffold(
        containerColor = Background,
        topBar = {
            BarraSuperiorTecnico(
                titulo = "Detalhe do pedido",
                onVoltar = onVoltar,
            )
        },
        bottomBar = {
            if (mostrarReceber) {
                Surface(
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.navigationBarsPadding()) {
                        HorizontalDivider(thickness = 1.dp, color = Divider)
                        Button(
                            onClick = onReceberClick,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Primary,
                                contentColor = OnPrimary,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .height(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Receber equipamento",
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
            // Cartão 1: Número e Estado
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Divider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pedido",
                            fontSize = 12.sp,
                            color = TextSecondary,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = pedido.codigo,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                        )
                    }
                    EtiquetaEstadoPedido(
                        estado = pedido.estado,
                        atrasado = atrasado,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Cartão 2: Metadados do pedido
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
                    LinhaDetalhe(
                        icone = Icons.Outlined.CalendarToday,
                        rotulo = "Registado em",
                        valor = formatarDataHora(pedido.dataPedido),
                    )
                    LinhaDetalhe(
                        icone = Icons.Outlined.Badge,
                        rotulo = "Técnico que registou",
                        valor = pedido.tecnico,
                    )
                    LinhaDetalhe(
                        icone = Icons.Outlined.PanTool,
                        rotulo = "Levantado em",
                        valor = pedido.dataLevantamento?.let {
                            "${formatarDataHora(it)} · ${pedido.solicitante}"
                        } ?: "A aguardar levantamento",
                    )
                    LinhaDetalhe(
                        icone = Icons.Outlined.Person,
                        rotulo = "Responsável actual",
                        valor = "${pedido.responsavelActual} · ${pedido.departamentoResponsavel.nome}",
                    )
                    LinhaDetalhe(
                        icone = Icons.Outlined.EventBusy,
                        rotulo = "Prazo de devolução",
                        valor = if (atrasado) {
                            "${formatarDataHora(pedido.prazoDevolucao)} (em atraso)"
                        } else {
                            formatarDataHora(pedido.prazoDevolucao)
                        },
                        destaqueErro = atrasado,
                    )
                    LinhaDetalhe(
                        icone = Icons.Outlined.LocationOn,
                        rotulo = "Local de devolução",
                        valor = pedido.localDevolucao,
                    )
                    if (pedido.dataDevolucao != null) {
                        LinhaDetalhe(
                            icone = Icons.Outlined.CheckCircle,
                            rotulo = "Devolvido em",
                            valor = formatarDataHora(pedido.dataDevolucao),
                        )
                    }
                    if (!pedido.recebidoPor.isNullOrBlank()) {
                        LinhaDetalhe(
                            icone = Icons.Outlined.Badge,
                            rotulo = "Recebido por",
                            valor = pedido.recebidoPor,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "EQUIPAMENTOS (${pedido.equipamentos.size})",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp,
                color = TextSecondary,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Divider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    pedido.equipamentos.forEachIndexed { index, eq ->
                        val problema = pedido.problemas.firstOrNull { it.equipamentoCodigo == eq.codigo }
                        Column(
                            modifier = Modifier.clickable { onEquipamentoClick(eq.codigo) },
                        ) {
                            LinhaEquipamento(
                                equipamento = eq,
                                temProblema = problema != null,
                                acaoDireita = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = "Ver detalhe do equipamento",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                },
                            )
                            if (problema != null) {
                                Text(
                                    text = "${problema.tipo.rotulo}: ${problema.descricao.ifBlank { "Sem descrição adicional." }}",
                                    fontSize = 12.sp,
                                    color = Error,
                                    modifier = Modifier.padding(
                                        start = 64.dp,
                                        end = 14.dp,
                                        bottom = 10.dp,
                                    ),
                                )
                            }
                        }
                        if (index < pedido.equipamentos.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = Divider)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun LinhaDetalhe(
    icone: ImageVector,
    rotulo: String,
    valor: String,
    destaqueErro: Boolean = false,
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icone,
            contentDescription = null,
            tint = if (destaqueErro) Error else TextSecondary,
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
                fontWeight = if (destaqueErro) FontWeight.Medium else FontWeight.Normal,
                color = if (destaqueErro) Error else TextPrimary,
            )
        }
    }
}

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp")
@Composable
private fun DetalhePedidoScreenPreview() {
    val agora = 1_700_000_000_000L
    val dia = 24L * 60 * 60 * 1000
    val pedidoExemplo = Pedido(
        codigo = "3056 - 1842",
        dataPedido = agora - 7 * dia,
        tecnico = "Mário Kiala",
        solicitante = "Ana Domingos",
        departamento = Departamento.EINF,
        dataLevantamento = agora - 7 * dia + 10 * 60 * 1000,
        prazoDevolucao = agora - 3 * dia,
        localDevolucao = "Balcão do DTI · Edifício A, piso 0",
        equipamentos = listOf(
            Equipamento("EQ-1003", "Projector Epson EB-X51", "X5LK1204588", CategoriaEquipamento.PROJECTOR),
            Equipamento("EQ-1007", "Cabo HDMI 3 m", "HD3-0077", CategoriaEquipamento.CABO),
        ),
        estado = EstadoPedido.PENDENTE,
    )

    GesKitInfoTheme(darkTheme = false, dynamicColor = false) {
        DetalhePedidoContent(
            pedido = pedidoExemplo,
            agora = agora,
            onVoltar = {},
            onReceberClick = {},
            onEquipamentoClick = {},
        )
    }
}
