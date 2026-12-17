package ao.co.isptec.aplm.geskitinfo.ui.tecnico.receber

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ao.co.isptec.aplm.geskitinfo.data.model.CategoriaEquipamento
import ao.co.isptec.aplm.geskitinfo.data.model.Departamento
import ao.co.isptec.aplm.geskitinfo.data.model.Equipamento
import ao.co.isptec.aplm.geskitinfo.data.model.EstadoEntrega
import ao.co.isptec.aplm.geskitinfo.data.model.EstadoPedido
import ao.co.isptec.aplm.geskitinfo.data.model.Pedido
import ao.co.isptec.aplm.geskitinfo.data.model.TipoProblema
import ao.co.isptec.aplm.geskitinfo.data.repository.RepositorioDemo
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.BarraSuperiorTecnico
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.EtiquetaEntrega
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
fun ConfirmarRecepcaoScreen(
    codigoPedido: String,
    confirmarViewModel: ConfirmarRecepcaoViewModel = viewModel(),
    onVoltar: () -> Unit = {},
    onRecepcaoConfirmada: (String) -> Unit = {},
) {
    val pedidos by RepositorioDemo.pedidos.collectAsStateWithLifecycle()
    val uiState by confirmarViewModel.uiState.collectAsStateWithLifecycle()
    val pedido = pedidos.firstOrNull { it.codigo == codigoPedido }
    val agora = remember { System.currentTimeMillis() }

    if (pedido == null) {
        Scaffold(
            containerColor = Background,
            topBar = { BarraSuperiorTecnico(titulo = "Confirmar recepção", onVoltar = onVoltar) },
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Pedido não encontrado.", color = TextSecondary, fontSize = 14.sp)
            }
        }
        return
    }

    ConfirmarRecepcaoContent(
        pedido = pedido,
        agora = agora,
        uiState = uiState,
        onVoltar = onVoltar,
        onReportarClick = confirmarViewModel::abrirReporte,
        onRegistarRecepcao = {
            confirmarViewModel.confirmarRecepcao(pedido.codigo)
            onRecepcaoConfirmada(pedido.codigo)
        },
    )

    uiState.equipamentoEmReporte?.let { eq ->
        DialogoReportarProblema(
            equipamento = eq,
            tipoSelecionado = uiState.tipoSelecionado,
            descricao = uiState.descricaoProblema,
            jaReportado = uiState.problemasPorEquipamento.containsKey(eq.codigo),
            onTipoChange = confirmarViewModel::onTipoChange,
            onDescricaoChange = confirmarViewModel::onDescricaoChange,
            onGuardar = confirmarViewModel::guardarReporte,
            onRemover = { confirmarViewModel.removerReporte(eq.codigo) },
            onFechar = confirmarViewModel::fecharReporte,
        )
    }
}

@Composable
private fun ConfirmarRecepcaoContent(
    pedido: Pedido,
    agora: Long,
    uiState: ConfirmarRecepcaoUiState,
    onVoltar: () -> Unit,
    onReportarClick: (Equipamento) -> Unit,
    onRegistarRecepcao: () -> Unit,
) {
    val estadoEntrega = pedido.estadoEntrega(agora)
    val atrasado = estadoEntrega == EstadoEntrega.ATRASADA
    val diasEmAtraso = pedido.diasEmAtraso(agora)

    Scaffold(
        containerColor = Background,
        topBar = {
            BarraSuperiorTecnico(
                titulo = "Confirmar recepção",
                subtitulo = "Pedido ${pedido.codigo}",
                onVoltar = onVoltar,
            )
        },
        bottomBar = {
            Surface(
                color = Color.White,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.navigationBarsPadding()) {
                    HorizontalDivider(thickness = 1.dp, color = Divider)
                    Button(
                        onClick = onRegistarRecepcao,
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
                            text = "Registar recepção",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Solicitante",
                                fontSize = 12.sp,
                                color = TextSecondary,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = pedido.responsavelActual,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary,
                            )
                        }
                        EtiquetaEntrega(
                            estadoEntrega = estadoEntrega,
                            diasEmAtraso = diasEmAtraso,
                        )
                    }

                    LinhaResumoRecepcao(
                        icone = Icons.Outlined.Apartment,
                        rotulo = "Departamento",
                        valor = pedido.departamentoResponsavel.nome,
                    )
                    LinhaResumoRecepcao(
                        icone = Icons.Outlined.PanTool,
                        rotulo = "Levantado em",
                        valor = pedido.dataLevantamento?.let(::formatarDataHora) ?: "-",
                    )
                    LinhaResumoRecepcao(
                        icone = Icons.Outlined.EventBusy,
                        rotulo = "Prazo de devolução",
                        valor = formatarDataHora(pedido.prazoDevolucao),
                        destaqueErro = atrasado,
                    )
                    LinhaResumoRecepcao(
                        icone = Icons.Outlined.Schedule,
                        rotulo = "Recepção agora",
                        valor = formatarDataHora(agora),
                    )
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
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Confira cada equipamento. Se algum tiver problema, reporte-o antes de registar.",
                fontSize = 13.sp,
                lineHeight = 18.sp,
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
                        val temProblema = uiState.problemasPorEquipamento.containsKey(eq.codigo)
                        LinhaEquipamento(
                            equipamento = eq,
                            temProblema = temProblema,
                            modifier = Modifier.clickable { onReportarClick(eq) },
                            acaoDireita = {
                                IconButton(
                                    onClick = { onReportarClick(eq) },
                                    modifier = Modifier.size(34.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ErrorOutline,
                                        contentDescription = "Reportar problema",
                                        tint = if (temProblema) Error else TextSecondary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            },
                        )
                        if (index < pedido.equipamentos.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = Divider)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LinhaResumoRecepcao(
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

@Composable
private fun DialogoReportarProblema(
    equipamento: Equipamento,
    tipoSelecionado: TipoProblema,
    descricao: String,
    jaReportado: Boolean,
    onTipoChange: (TipoProblema) -> Unit,
    onDescricaoChange: (String) -> Unit,
    onGuardar: () -> Unit,
    onRemover: () -> Unit,
    onFechar: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onFechar,
        containerColor = Color.White,
        title = {
            Column {
                Text(
                    text = "Reportar problema",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${equipamento.nome} (${equipamento.codigo})",
                    fontSize = 13.sp,
                    color = TextSecondary,
                )
            }
        },
        text = {
            Column {
                TipoProblema.entries.forEach { tipo ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onTipoChange(tipo) }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = tipo == tipoSelecionado,
                            onClick = { onTipoChange(tipo) },
                        )
                        Text(
                            text = tipo.rotulo,
                            fontSize = 14.sp,
                            color = TextPrimary,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = descricao,
                    onValueChange = onDescricaoChange,
                    label = { Text("Descrição (opcional)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onGuardar,
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            Row {
                if (jaReportado) {
                    TextButton(onClick = onRemover) {
                        Text("Remover", color = Error)
                    }
                }
                TextButton(onClick = onFechar) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        },
    )
}

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp")
@Composable
private fun ConfirmarRecepcaoPreview() {
    val agora = 1_700_000_000_000L
    val dia = 24L * 60 * 60 * 1000
    val pedido = Pedido(
        codigo = "3056 - 1842",
        dataPedido = agora - 7 * dia,
        tecnico = "Mário Kiala",
        solicitante = "Ana Domingos",
        departamento = Departamento.EINF,
        dataLevantamento = agora - 7 * dia,
        prazoDevolucao = agora - 3 * dia,
        localDevolucao = "Balcão do DTI · Edifício A, piso 0",
        equipamentos = listOf(
            Equipamento("EQ-1003", "Projector Epson EB-X51", "X5LK1204588", CategoriaEquipamento.PROJECTOR),
            Equipamento("EQ-1007", "Cabo HDMI 3 m", "HD3-0077", CategoriaEquipamento.CABO),
        ),
        estado = EstadoPedido.PENDENTE,
    )

    GesKitInfoTheme(darkTheme = false, dynamicColor = false) {
        ConfirmarRecepcaoContent(
            pedido = pedido,
            agora = agora,
            uiState = ConfirmarRecepcaoUiState(),
            onVoltar = {},
            onReportarClick = {},
            onRegistarRecepcao = {},
        )
    }
}
