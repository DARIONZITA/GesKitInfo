package ao.co.isptec.aplm.geskitinfo.ui.tecnico

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NoPhotography
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import ao.co.isptec.aplm.geskitinfo.data.mock.EquipamentoMock
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.data.mock.PedidoMock
import ao.co.isptec.aplm.geskitinfo.data.model.ProblemaReportado
import ao.co.isptec.aplm.geskitinfo.ui.equipment.EquipmentDetailScreen
import ao.co.isptec.aplm.geskitinfo.ui.equipment.InfoLinha
import ao.co.isptec.aplm.geskitinfo.ui.equipment.ProblemTag
import ao.co.isptec.aplm.geskitinfo.ui.equipment.iconForEquipamento
import ao.co.isptec.aplm.geskitinfo.ui.pickup.CameraPreview
import ao.co.isptec.aplm.geskitinfo.ui.pickup.formatPedidoId
import ao.co.isptec.aplm.geskitinfo.ui.returns.LiveDot
import ao.co.isptec.aplm.geskitinfo.ui.theme.Error
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary
import ao.co.isptec.aplm.geskitinfo.ui.utls.ConfirmarAcaoDialog
import ao.co.isptec.aplm.geskitinfo.ui.utls.QrCodeMock
import ao.co.isptec.aplm.geskitinfo.ui.utls.SuccessHero
import ao.co.isptec.aplm.geskitinfo.ui.utls.mostrarToast

private enum class NovoPedidoStep {
    SCAN_EQUIPAMENTOS,
    EQUIPMENT_DETAIL,
    QR_AGUARDAR_LEVANTAMENTO,
    COMPROVATIVO
}

/**
 * Aba "Novo pedido" do técnico:
 * 1) Lê etiquetas QR (CameraX + simulação) ou código manual dos equipamentos e compõe a lista;
 * 2) Regista o pedido e apresenta o QR/código ao solicitante (com retroceder, cancelar ou levantar em nome próprio);
 * 3) Comprovativo após confirmação do levantamento.
 */
@Composable
fun TecnicoNovoPedidoScreen(
    onPedidoRegistado: (PedidoMock) -> Unit
) {
    val context = LocalContext.current

    var step by remember { mutableStateOf(NovoPedidoStep.SCAN_EQUIPAMENTOS) }
    var cameraGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var flashOn by remember { mutableStateOf(false) }
    var mostrarCodigoManual by remember { mutableStateOf(false) }
    var codigoManualInput by remember { mutableStateOf("") }
    var erroCodigoManual by remember { mutableStateOf<String?>(null) }

    var equipamentosLidos by remember { mutableStateOf(listOf<EquipamentoMock>()) }
    var equipamentoEmDetalhe by remember { mutableStateOf<EquipamentoMock?>(null) }
    var problemasReportados by remember { mutableStateOf(mapOf<String, ProblemaReportado>()) }

    var pedidoAtual by remember { mutableStateOf<PedidoMock?>(null) }
    var solicitanteConfirmadoNome by remember { mutableStateOf(MockData.USER_NOME) }
    var solicitanteConfirmadoDept by remember { mutableStateOf(MockData.USER_DEPARTAMENTO) }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        cameraGranted = granted
    }

    val resetTudo = {
        step = NovoPedidoStep.SCAN_EQUIPAMENTOS
        mostrarCodigoManual = false
        codigoManualInput = ""
        erroCodigoManual = null
        equipamentosLidos = emptyList()
        equipamentoEmDetalhe = null
        problemasReportados = emptyMap()
        pedidoAtual = null
    }

    val adicionarEquipamento: (EquipamentoMock) -> Unit = { eq ->
        if (equipamentosLidos.any { it.codigo == eq.codigo }) {
            mostrarToast(context, "${eq.nome} já está na lista.")
        } else {
            equipamentosLidos = equipamentosLidos + eq
            mostrarToast(context, "${eq.nome} adicionado.")
        }
    }

    val simularProximaLeitura = {
        val proximo = MockData.equipamentos.firstOrNull { cand ->
            equipamentosLidos.none { it.codigo == cand.codigo }
        }
        if (proximo != null) {
            adicionarEquipamento(proximo)
        } else {
            mostrarToast(context, "Todos os equipamentos mock já foram lidos.")
        }
    }

    BackHandler(enabled = step != NovoPedidoStep.SCAN_EQUIPAMENTOS) {
        when (step) {
            NovoPedidoStep.SCAN_EQUIPAMENTOS -> Unit
            NovoPedidoStep.EQUIPMENT_DETAIL -> step = NovoPedidoStep.SCAN_EQUIPAMENTOS
            NovoPedidoStep.QR_AGUARDAR_LEVANTAMENTO -> step = NovoPedidoStep.SCAN_EQUIPAMENTOS
            NovoPedidoStep.COMPROVATIVO -> resetTudo()
        }
    }

    when (step) {
        NovoPedidoStep.EQUIPMENT_DETAIL -> {
            val eq = equipamentoEmDetalhe
            if (eq != null) {
                EquipmentDetailScreen(
                    nome = eq.nome,
                    equipamento = eq,
                    problemaReportado = problemasReportados[eq.nome],
                    onBack = { step = NovoPedidoStep.SCAN_EQUIPAMENTOS },
                    onReportar = { tipo, descricao ->
                        problemasReportados = problemasReportados + (eq.nome to ProblemaReportado(tipo, descricao))
                        mostrarToast(context, "Problema reportado.")
                    }
                )
            }
        }

        NovoPedidoStep.QR_AGUARDAR_LEVANTAMENTO -> {
            val pedido = pedidoAtual ?: return
            AguardarLevantamentoScreen(
                pedido = pedido,
                onRetroceder = { step = NovoPedidoStep.SCAN_EQUIPAMENTOS },
                onCancelarPedido = {
                    mostrarToast(context, "Pedido cancelado.")
                    resetTudo()
                },
                onLevantarEmMeuNome = {
                    val confirmado = pedido.copy(
                        status = "PENDENTE",
                        solicitante = MockData.TECNICO_NOME,
                        solicitanteDepartamento = MockData.TECNICO_DEPARTAMENTO
                    )
                    pedidoAtual = confirmado
                    solicitanteConfirmadoNome = MockData.TECNICO_NOME
                    solicitanteConfirmadoDept = MockData.TECNICO_DEPARTAMENTO
                    onPedidoRegistado(confirmado)
                    mostrarToast(context, "Empréstimo registado em seu nome.")
                    step = NovoPedidoStep.COMPROVATIVO
                },
                onSimularLevantamentoSolicitante = {
                    val confirmado = pedido.copy(
                        status = "PENDENTE",
                        solicitante = MockData.USER_NOME,
                        solicitanteDepartamento = MockData.USER_DEPARTAMENTO
                    )
                    pedidoAtual = confirmado
                    solicitanteConfirmadoNome = MockData.USER_NOME
                    solicitanteConfirmadoDept = MockData.USER_DEPARTAMENTO
                    onPedidoRegistado(confirmado)
                    mostrarToast(context, "Levantamento confirmado pelo solicitante.")
                    step = NovoPedidoStep.COMPROVATIVO
                }
            )
        }

        NovoPedidoStep.COMPROVATIVO -> {
            val pedido = pedidoAtual ?: return
            ComprovativoLevantamentoScreen(
                pedido = pedido,
                solicitanteNome = solicitanteConfirmadoNome,
                solicitanteDepartamento = solicitanteConfirmadoDept,
                onNovoPedido = resetTudo
            )
        }

        NovoPedidoStep.SCAN_EQUIPAMENTOS -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .background(Color.White)
            ) {
                TecnicoTopBar(title = "Novo pedido")

                // Barra de localização do DTI (verde, igual ao protótipo)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFE8F5E9))
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = TecnicoGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "No DTI · DTI · Balcão de atendimento",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = TecnicoGreen
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Área de câmara (CameraX quando permitida, ou bloco escuro sem permissão)
                    if (!cameraGranted) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp)
                                .background(Color(0xFF263238)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.NoPhotography,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Câmara sem permissão",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Pode introduzir o código manualmente em baixo.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFCFD8DC),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedButton(
                                    onClick = { cameraLauncher.launch(Manifest.permission.CAMERA) },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                                ) {
                                    Text("Permitir câmara", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp)
                                .background(Color(0xFF1A2327))
                                .clickable { simularProximaLeitura() }
                        ) {
                            CameraPreview(modifier = Modifier.fillMaxSize())

                            // Sobreposição ligeira + mira verde do protótipo
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.28f))
                            )

                            Surface(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = Color.Black.copy(alpha = 0.55f)
                            ) {
                                Text(
                                    text = "Protótipo: toque para simular leitura",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }

                            IconButton(
                                onClick = { flashOn = !flashOn },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FlashlightOn,
                                    contentDescription = "Lanterna",
                                    tint = if (flashOn) Color(0xFFFFD54F) else Color.White
                                )
                            }

                            ScannerOverlayFrame(
                                modifier = Modifier
                                    .size(120.dp)
                                    .align(Alignment.Center)
                            )

                            Text(
                                text = "Aponte para a etiqueta QR do equipamento",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Medium,
                                color = Color.White,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 12.dp)
                            )
                        }
                    }

                    // Link/secção de introdução manual
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    mostrarCodigoManual = !mostrarCodigoManual
                                    erroCodigoManual = null
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Keyboard,
                                contentDescription = null,
                                tint = Primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Introduzir código manualmente",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Primary
                            )
                        }

                        if (mostrarCodigoManual) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = codigoManualInput,
                                    onValueChange = {
                                        codigoManualInput = it
                                        erroCodigoManual = null
                                    },
                                    modifier = Modifier.weight(1f),
                                    placeholder = { Text("Ex.: EQ-1001") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Primary,
                                        unfocusedBorderColor = TecnicoBorder
                                    )
                                )
                                Button(
                                    onClick = {
                                        val q = codigoManualInput.trim()
                                        val eq = MockData.equipamentos.find {
                                            it.codigo.equals(q, ignoreCase = true) ||
                                                it.codigo.endsWith(q, ignoreCase = true) ||
                                                it.nome.contains(q, ignoreCase = true)
                                        }
                                        if (eq != null) {
                                            adicionarEquipamento(eq)
                                            codigoManualInput = ""
                                            erroCodigoManual = null
                                        } else {
                                            erroCodigoManual = "Código não encontrado (ex.: EQ-1001, EQ-1003, EQ-1005)."
                                        }
                                    },
                                    enabled = codigoManualInput.isNotBlank(),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Primary,
                                        contentColor = OnPrimary
                                    )
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Adicionar")
                                }
                            }
                            if (erroCodigoManual != null) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = erroCodigoManual!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Error
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MockData.equipamentos.take(4).forEach { eq ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = TecnicoBlueSoft,
                                        modifier = Modifier.clickable { adicionarEquipamento(eq) }
                                    ) {
                                        Text(
                                            text = "+ ${eq.codigo}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Primary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TecnicoSectionHeader(text = "Equipamentos lidos (${equipamentosLidos.size})")
                            if (equipamentosLidos.isNotEmpty()) {
                                Text(
                                    text = "Toque para ver detalhes",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (equipamentosLidos.isEmpty()) {
                            DashedEmptyEquipamentosCard()
                        } else {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, TecnicoBorder),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Column {
                                    equipamentosLidos.forEachIndexed { index, eq ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    equipamentoEmDetalhe = eq
                                                    step = NovoPedidoStep.EQUIPMENT_DETAIL
                                                }
                                                .padding(start = 14.dp, end = 6.dp, top = 11.dp, bottom = 11.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .background(TecnicoBlueSoft, RoundedCornerShape(10.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = iconForEquipamento(eq.nome),
                                                    contentDescription = null,
                                                    tint = Primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = eq.nome,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Medium,
                                                    color = TextPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${eq.codigo} · SN ${eq.numeroSerie}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextSecondary
                                                )
                                                if (problemasReportados.containsKey(eq.nome)) {
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    ProblemTag()
                                                }
                                            }
                                            IconButton(
                                                onClick = {
                                                    equipamentosLidos = equipamentosLidos.filterNot { it.codigo == eq.codigo }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Close,
                                                    contentDescription = "Remover",
                                                    tint = TextSecondary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        if (index < equipamentosLidos.lastIndex) {
                                            HorizontalDivider(
                                                color = TecnicoBorder,
                                                modifier = Modifier.padding(horizontal = 14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Rodapé fixo: Na lista (n itens) + Registar pedido
                HorizontalDivider(color = TecnicoBorder)
                Surface(color = Color.White) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.padding(end = 16.dp)) {
                            Text(
                                text = "Na lista",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = if (equipamentosLidos.size == 1) "1 item" else "${equipamentosLidos.size} itens",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                        Button(
                            onClick = {
                                val novoCodigo = (10000000..99999999).random().toString()
                                val novo = PedidoMock(
                                    id = novoCodigo,
                                    status = "AGUARDA",
                                    levantadoEm = "09/12/2026, 11:20",
                                    prazo = "16/12/2026, 17:00",
                                    tecnico = MockData.TECNICO_NOME,
                                    equipamentos = equipamentosLidos.map { it.nome },
                                    registadoEm = "09/12/2026, 11:20"
                                )
                                pedidoAtual = novo
                                step = NovoPedidoStep.QR_AGUARDAR_LEVANTAMENTO
                            },
                            enabled = equipamentosLidos.isNotEmpty(),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Primary,
                                contentColor = OnPrimary,
                                disabledContainerColor = Color(0xFFE0E2E5),
                                disabledContentColor = TextSecondary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Registar pedido", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScannerOverlayFrame(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val corner = 24.dp.toPx()
        val stroke = 3.dp.toPx()
        val green = Color(0xFF4CAF50)

        // Cantos superiores
        drawLine(green, Offset(0f, 0f), Offset(corner, 0f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(green, Offset(0f, 0f), Offset(0f, corner), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(green, Offset(w, 0f), Offset(w - corner, 0f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(green, Offset(w, 0f), Offset(w, corner), strokeWidth = stroke, cap = StrokeCap.Round)

        // Cantos inferiores
        drawLine(green, Offset(0f, h), Offset(corner, h), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(green, Offset(0f, h), Offset(0f, h - corner), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(green, Offset(w, h), Offset(w - corner, h), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(green, Offset(w, h), Offset(w, h - corner), strokeWidth = stroke, cap = StrokeCap.Round)

        // Linha de leitura azul
        drawLine(
            color = Color(0xFF42A5F5),
            start = Offset(10.dp.toPx(), h * 0.8f),
            end = Offset(w - 10.dp.toPx(), h * 0.8f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun DashedEmptyEquipamentosCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFFAFAFB))
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRoundRect(
                color = TecnicoBorder,
                style = Stroke(
                    width = 1.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                ),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx())
            )
        }
        Text(
            text = "Ainda não leu nenhum equipamento. Aponte a câmara para a etiqueta QR colada no equipamento.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)
        )
    }
}

@Composable
private fun AguardarLevantamentoScreen(
    pedido: PedidoMock,
    onRetroceder: () -> Unit,
    onCancelarPedido: () -> Unit,
    onLevantarEmMeuNome: () -> Unit,
    onSimularLevantamentoSolicitante: () -> Unit
) {
    var mostrarCancelar by remember { mutableStateOf(false) }
    var mostrarMeuNome by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TecnicoBg)
    ) {
        TecnicoTopBar(title = "Código do pedido", onBack = onRetroceder)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Mostre este código ao solicitante",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = "O solicitante deve ler o QR ou introduzir o número no ecrã Levantar.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, TecnicoBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    QrCodeMock(value = pedido.id, size = 190.dp)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Número do pedido",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatPedidoId(pedido.id),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LiveDot(texto = "A aguardar leitura pelo solicitante…")
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, TecnicoBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    InfoLinha("Equipamentos (${pedido.equipamentos.size})", pedido.equipamentos.joinToString(", "))
                    HorizontalDivider(color = TecnicoBorder)
                    InfoLinha("Local", MockData.LOCAL_DEVOLUCAO)
                }
            }

            OutlinedButton(
                onClick = onSimularLevantamentoSolicitante,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Primary),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = Primary
                )
            ) {
                Text("Simular confirmação do solicitante", fontWeight = FontWeight.SemiBold)
            }
        }

        HorizontalDivider(color = TecnicoBorder)
        Surface(color = Color.White) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { mostrarMeuNome = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = OnPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Levantar em meu nome", fontWeight = FontWeight.SemiBold)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onRetroceder,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Adicionar itens")
                    }
                    TextButton(
                        onClick = { mostrarCancelar = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancelar pedido", color = Error, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    if (mostrarCancelar) {
        ConfirmarAcaoDialog(
            titulo = "Cancelar pedido",
            mensagem = "O pedido ${formatPedidoId(pedido.id)} será cancelado antes do levantamento.",
            textoConfirmar = "Cancelar pedido",
            destrutivo = true,
            onConfirmar = {
                mostrarCancelar = false
                onCancelarPedido()
            },
            onDismiss = { mostrarCancelar = false }
        )
    }

    if (mostrarMeuNome) {
        ConfirmarAcaoDialog(
            titulo = "Levantar em seu nome",
            mensagem = "Confirma o levantamento dos ${pedido.equipamentos.size} equipamento(s) em nome de ${MockData.TECNICO_NOME}?",
            textoConfirmar = "Confirmar",
            onConfirmar = {
                mostrarMeuNome = false
                onLevantarEmMeuNome()
            },
            onDismiss = { mostrarMeuNome = false }
        )
    }
}

@Composable
private fun ComprovativoLevantamentoScreen(
    pedido: PedidoMock,
    solicitanteNome: String,
    solicitanteDepartamento: String,
    onNovoPedido: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TecnicoBg)
    ) {
        TecnicoTopBar(title = "Comprovativo", onBack = onNovoPedido, closeIcon = true)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SuccessHero(
                title = "Levantamento confirmado",
                text = "O pedido foi confirmado e os equipamentos estão entregues."
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, TecnicoBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    InfoLinha("Código do pedido", formatPedidoId(pedido.id), destaque = true)
                    HorizontalDivider(color = TecnicoBorder)
                    InfoLinha("Solicitante", solicitanteNome)
                    HorizontalDivider(color = TecnicoBorder)
                    InfoLinha("Departamento", solicitanteDepartamento)
                    HorizontalDivider(color = TecnicoBorder)
                    InfoLinha("Data/hora de levantamento", pedido.levantadoEm)
                    HorizontalDivider(color = TecnicoBorder)
                    InfoLinha("Equipamentos", pedido.equipamentos.joinToString(", "))
                }
            }
        }

        HorizontalDivider(color = TecnicoBorder)
        Surface(color = Color.White) {
            Box(modifier = Modifier.padding(16.dp)) {
                Button(
                    onClick = onNovoPedido,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = OnPrimary
                    )
                ) {
                    Text("Novo pedido", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
