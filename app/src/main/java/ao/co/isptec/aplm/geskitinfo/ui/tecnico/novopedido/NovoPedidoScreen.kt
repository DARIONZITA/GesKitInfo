package ao.co.isptec.aplm.geskitinfo.ui.tecnico.novopedido

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ao.co.isptec.aplm.geskitinfo.data.model.CategoriaEquipamento
import ao.co.isptec.aplm.geskitinfo.data.model.Departamento
import ao.co.isptec.aplm.geskitinfo.data.model.Equipamento
import ao.co.isptec.aplm.geskitinfo.data.model.Local
import ao.co.isptec.aplm.geskitinfo.data.model.Localizacao
import ao.co.isptec.aplm.geskitinfo.data.repository.RepositorioDemo
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.BarraSuperiorTecnico
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.LeitorQrSimulado
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.LinhaEquipamento
import ao.co.isptec.aplm.geskitinfo.ui.theme.Background
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.Error
import ao.co.isptec.aplm.geskitinfo.ui.theme.GesKitInfoTheme
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Success
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Warning

private val FundoVerdeSuave = Color(0xFFE8F5E9)
private val FundoAmbarSuave = Color(0xFFFFF8E1)
private val BotaoDesativadoBg = Color(0xFFE0E0E0)
private val BotaoDesativadoTexto = Color(0xFF757575)

@Composable
fun NovoPedidoScreen(
    novoPedidoViewModel: NovoPedidoViewModel = viewModel(),
    onVoltar: () -> Unit = {},
    onEquipamentoClick: (String) -> Unit = {},
    onPedidoRegistadoVerDetalhe: (String) -> Unit = {},
) {
    val uiState by novoPedidoViewModel.uiState.collectAsStateWithLifecycle()

    NovoPedidoContent(
        uiState = uiState,
        onVoltar = onVoltar,
        onSimularLeitura = novoPedidoViewModel::simularLeituraQr,
        onAlternarLanterna = novoPedidoViewModel::alternarLanterna,
        onAbrirManual = novoPedidoViewModel::abrirEntradaManual,
        onEquipamentoClick = onEquipamentoClick,
        onRemoverEquipamento = novoPedidoViewModel::removerEquipamento,
        onRegistarClick = novoPedidoViewModel::abrirConfirmarRegisto,
    )

    if (uiState.mostrarEntradaManual) {
        DialogoCodigoManual(
            codigo = uiState.codigoManual,
            erro = uiState.erroManual,
            onCodigoChange = novoPedidoViewModel::onCodigoManualChange,
            onSelecionarSugestao = { novoPedidoViewModel.adicionarPorCodigoManual(it) },
            onConfirmar = { novoPedidoViewModel.adicionarPorCodigoManual() },
            onFechar = novoPedidoViewModel::fecharEntradaManual,
        )
    }

    if (uiState.mostrarConfirmarRegisto) {
        DialogoSelecionarSolicitante(
            solicitantes = RepositorioDemo.solicitantesDemo,
            selecionado = uiState.solicitanteSelecionado,
            quantidadeEquipamentos = uiState.equipamentosLidos.size,
            onSelecionar = novoPedidoViewModel::selecionarSolicitante,
            onConfirmar = novoPedidoViewModel::confirmarRegistoPedido,
            onFechar = novoPedidoViewModel::fecharConfirmarRegisto,
        )
    }

    uiState.pedidoRegistado?.let { pedido ->
        AlertDialog(
            onDismissRequest = {
                novoPedidoViewModel.limparPedidoRegistado()
                onVoltar()
            },
            containerColor = Color.White,
            icon = {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = Success,
                    modifier = Modifier.size(32.dp),
                )
            },
            title = {
                Text(
                    text = "Pedido registado",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                )
            },
            text = {
                Text(
                    text = "Pedido ${pedido.codigo} criado para ${pedido.solicitante} (${pedido.departamento.codigo}) com ${pedido.equipamentos.size} equipamento(s).",
                    fontSize = 14.sp,
                    color = TextSecondary,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        novoPedidoViewModel.limparPedidoRegistado()
                        onPedidoRegistadoVerDetalhe(pedido.codigo)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Primary),
                ) {
                    Text("Ver detalhe")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        novoPedidoViewModel.limparPedidoRegistado()
                        onVoltar()
                    },
                ) {
                    Text("Voltar ao Início", color = Primary)
                }
            },
        )
    }
}

@Composable
private fun NovoPedidoContent(
    uiState: NovoPedidoUiState,
    onVoltar: () -> Unit,
    onSimularLeitura: () -> Unit,
    onAlternarLanterna: () -> Unit,
    onAbrirManual: () -> Unit,
    onEquipamentoClick: (String) -> Unit,
    onRemoverEquipamento: (String) -> Unit,
    onRegistarClick: () -> Unit,
) {
    Scaffold(
        containerColor = Background,
        topBar = {
            BarraSuperiorTecnico(
                titulo = "Novo pedido",
                onVoltar = onVoltar,
            )
        },
        bottomBar = {
            RodapeNovoPedido(
                quantidade = uiState.equipamentosLidos.size,
                habilitado = uiState.equipamentosLidos.isNotEmpty() && uiState.localDti != null,
                onRegistarClick = onRegistarClick,
            )
        },
    ) { paddingInterno ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingInterno)
                .background(Background),
        ) {
            BannerLocalDti(localDti = uiState.localDti)

            LeitorQrSimulado(
                instrucao = "Aponte para a etiqueta QR do equipamento",
                lanternaAtiva = uiState.lanternaAtiva,
                onSimularLeitura = onSimularLeitura,
                onAlternarLanterna = onAlternarLanterna,
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .clickable(onClick = onAbrirManual)
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Keyboard,
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Introduzir código manualmente",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Primary,
                    )
                }

                if (uiState.avisoLeitura != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = uiState.avisoLeitura,
                        fontSize = 12.sp,
                        color = TextSecondary,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "EQUIPAMENTOS LIDOS (${uiState.equipamentosLidos.size})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.6.sp,
                    color = TextSecondary,
                )

                Spacer(modifier = Modifier.height(10.dp))

                if (uiState.equipamentosLidos.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Divider),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Ainda não leu nenhum equipamento. Aponte a câmara para a etiqueta QR colada no equipamento.",
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 16.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(
                            items = uiState.equipamentosLidos,
                            key = { it.codigo },
                        ) { equipamento ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, Divider),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                LinhaEquipamento(
                                    equipamento = equipamento,
                                    modifier = Modifier.clickable { onEquipamentoClick(equipamento.codigo) },
                                    acaoDireita = {
                                        IconButton(
                                            onClick = { onRemoverEquipamento(equipamento.codigo) },
                                            modifier = Modifier.size(32.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Close,
                                                contentDescription = "Remover equipamento",
                                                tint = TextSecondary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BannerLocalDti(localDti: Local?) {
    val noDti = localDti != null
    val fundo = if (noDti) FundoVerdeSuave else FundoAmbarSuave
    val corTexto = if (noDti) Success else Color(0xFF8A5A00)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(fundo)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (noDti) Icons.Filled.LocationOn else Icons.Filled.Warning,
            contentDescription = null,
            tint = if (noDti) Success else Warning,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = corTexto)) {
                    append(if (noDti) "No DTI" else "Fora do DTI")
                }
                withStyle(SpanStyle(color = corTexto)) {
                    append(
                        if (localDti != null) {
                            " · ${localDti.nome}"
                        } else {
                            " · Necessário local do DTI para registar"
                        }
                    )
                }
            },
            fontSize = 12.sp,
        )
    }
}

@Composable
private fun RodapeNovoPedido(
    quantidade: Int,
    habilitado: Boolean,
    onRegistarClick: () -> Unit,
) {
    val rotuloItens = if (quantidade == 1) "1 item" else "$quantidade itens"

    Surface(
        color = Color.White,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(thickness = 1.dp, color = Divider)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Na lista",
                        fontSize = 12.sp,
                        color = TextSecondary,
                    )
                    Text(
                        text = rotuloItens,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                    )
                }

                Button(
                    onClick = onRegistarClick,
                    enabled = habilitado,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = OnPrimary,
                        disabledContainerColor = BotaoDesativadoBg,
                        disabledContentColor = BotaoDesativadoTexto,
                    ),
                    modifier = Modifier.height(44.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Registar pedido",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DialogoCodigoManual(
    codigo: String,
    erro: String?,
    onCodigoChange: (String) -> Unit,
    onSelecionarSugestao: (String) -> Unit,
    onConfirmar: () -> Unit,
    onFechar: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onFechar,
        containerColor = Color.White,
        title = {
            Text(
                text = "Código do equipamento",
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = codigo,
                    onValueChange = onCodigoChange,
                    label = { Text("Ex.: EQ-1030") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (erro != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = erro, color = Error, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Equipamentos disponíveis (toque para adicionar):",
                    fontSize = 12.sp,
                    color = TextSecondary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RepositorioDemo.equipamentosDisponiveis.forEach { eq ->
                        FilterChip(
                            selected = false,
                            onClick = { onSelecionarSugestao(eq.codigo) },
                            label = { Text(eq.codigo, fontSize = 12.sp) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmar,
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
            ) {
                Text("Adicionar")
            }
        },
        dismissButton = {
            TextButton(onClick = onFechar) {
                Text("Cancelar", color = TextSecondary)
            }
        },
    )
}

@Composable
private fun DialogoSelecionarSolicitante(
    solicitantes: List<Pair<String, Departamento>>,
    selecionado: Pair<String, Departamento>,
    quantidadeEquipamentos: Int,
    onSelecionar: (Pair<String, Departamento>) -> Unit,
    onConfirmar: () -> Unit,
    onFechar: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onFechar,
        containerColor = Color.White,
        title = {
            Text(
                text = "Confirmar solicitante",
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
            )
        },
        text = {
            Column {
                Text(
                    text = "Selecione quem está a levantar os $quantidadeEquipamentos equipamento(s):",
                    fontSize = 13.sp,
                    color = TextSecondary,
                )
                Spacer(modifier = Modifier.height(8.dp))
                solicitantes.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelecionar(item) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = item == selecionado,
                            onClick = { onSelecionar(item) },
                        )
                        Column {
                            Text(
                                text = item.first,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary,
                            )
                            Text(
                                text = item.second.nome,
                                fontSize = 12.sp,
                                color = TextSecondary,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmar,
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
            ) {
                Text("Confirmar")
            }
        },
        dismissButton = {
            TextButton(onClick = onFechar) {
                Text("Cancelar", color = TextSecondary)
            }
        },
    )
}

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp")
@Composable
private fun NovoPedidoScreenPreview() {
    GesKitInfoTheme(darkTheme = false, dynamicColor = false) {
        NovoPedidoContent(
            uiState = NovoPedidoUiState(
                localDti = Local(
                    id = "loc-1",
                    nome = "DTI · Balcão de atendimento",
                    localizacao = Localizacao.Gps(-8.920412, 13.186207, 50),
                    ehDti = true,
                ),
                equipamentosLidos = emptyList(),
            ),
            onVoltar = {},
            onSimularLeitura = {},
            onAlternarLanterna = {},
            onAbrirManual = {},
            onEquipamentoClick = {},
            onRemoverEquipamento = {},
            onRegistarClick = {},
        )
    }
}

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp")
@Composable
private fun NovoPedidoComItensPreview() {
    GesKitInfoTheme(darkTheme = false, dynamicColor = false) {
        NovoPedidoContent(
            uiState = NovoPedidoUiState(
                localDti = Local(
                    id = "loc-1",
                    nome = "DTI · Balcão de atendimento",
                    localizacao = Localizacao.Gps(-8.920412, 13.186207, 50),
                    ehDti = true,
                ),
                equipamentosLidos = listOf(
                    Equipamento("EQ-1030", "Portátil Lenovo ThinkPad E14", "TP-E14-2201", CategoriaEquipamento.PORTATIL),
                ),
            ),
            onVoltar = {},
            onSimularLeitura = {},
            onAlternarLanterna = {},
            onAbrirManual = {},
            onEquipamentoClick = {},
            onRemoverEquipamento = {},
            onRegistarClick = {},
        )
    }
}
