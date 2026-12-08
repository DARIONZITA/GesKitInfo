package ao.co.isptec.aplm.geskitinfo.ui.pickup

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.DevicesOther
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.data.mock.PedidoMock
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.Error
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.PrimaryDark
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary

@Composable
fun PickupScreen(
    pickupViewModel: PickupViewModel = viewModel()
) {
    val uiState by pickupViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        pickupViewModel.onCameraPermissionResult(granted)
    }

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        pickupViewModel.onCameraPermissionResult(granted)
    }

    when (uiState.step) {
        PickupStep.SCAN -> ScanStep(
            uiState = uiState,
            onCodigoChange = pickupViewModel::onCodigoChange,
            onCameraEnabledChange = pickupViewModel::onCameraEnabledChange,
            onAllowCamera = { permissionLauncher.launch(Manifest.permission.CAMERA) },
            onContinuar = pickupViewModel::onContinuar
        )

        PickupStep.REVIEW -> ReviewStep(
            pedido = uiState.pedido,
            problemasReportados = uiState.problemasReportados,
            onBack = pickupViewModel::onVoltarParaScan,
            onCancelar = pickupViewModel::onCancelarLevantamento,
            onConfirmar = { /* próxima etapa: sucesso */ },
            onEquipamentoClick = pickupViewModel::onAbrirEquipamento
        )

        PickupStep.EQUIPMENT_DETAIL -> EquipmentDetailStep(
            nomeEquipamento = uiState.equipamentoSelecionado,
            problemaReportado = uiState.equipamentoSelecionado?.let { uiState.problemasReportados[it] },
            onBack = pickupViewModel::onVoltarParaReview,
            onReportar = { tipo, descricao ->
                uiState.equipamentoSelecionado?.let { pickupViewModel.onReportarProblema(it, tipo, descricao) }
            }
        )
    }
}

@Composable
private fun ScanStep(
    uiState: PickupUiState,
    onCodigoChange: (String) -> Unit,
    onCameraEnabledChange: (Boolean) -> Unit,
    onAllowCamera: () -> Unit,
    onContinuar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Text(
            text = "Levantar equipamentos",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
        HorizontalDivider(color = Divider)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            StepIndicator(current = 1, labels = listOf("Ler código", "Rever", "Concluído"))

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Câmara",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium
                )
                Switch(
                    checked = uiState.cameraEnabled,
                    onCheckedChange = onCameraEnabledChange
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (!uiState.cameraGranted) {
                CameraPermissionBox(onAllow = onAllowCamera)
            } else if (uiState.cameraEnabled) {
                CameraPreview(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, Divider, RoundedCornerShape(12.dp))
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Aponte para o código QR no ecrã do técnico",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                CameraOffBox()
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Ou introduza o número do pedido",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = uiState.codigo,
                onValueChange = onCodigoChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("0000 0000") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryDark,
                    unfocusedBorderColor = Divider,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "8 algarismos, por baixo do QR no ecrã do técnico.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Filled.Storefront,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "O levantamento é feito presencialmente, no balcão do DTI.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        Surface(shadowElevation = 8.dp, color = Color.White) {
            Box(modifier = Modifier.padding(16.dp)) {
                Button(
                    onClick = onContinuar,
                    enabled = uiState.codigo.filter { it.isDigit() }.length == 8,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = OnPrimary
                    )
                ) {
                    Text("Continuar")
                }
            }
        }
    }
}

@Composable
private fun ReviewStep(
    pedido: PedidoMock?,
    problemasReportados: Map<String, ProblemaReportado>,
    onBack: () -> Unit,
    onCancelar: () -> Unit,
    onConfirmar: () -> Unit,
    onEquipamentoClick: (String) -> Unit
) {
    if (pedido == null) return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Voltar"
                )
            }
            Text(
                text = "Rever pedido",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }
        HorizontalDivider(color = Divider)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            StepIndicator(current = 2, labels = listOf("Ler código", "Rever", "Concluído"))

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Divider)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    InfoLinha("Pedido", formatPedidoId(pedido.id), destaque = true)
                    Spacer(modifier = Modifier.height(10.dp))
                    InfoLinha("Técnico", pedido.tecnico)
                    Spacer(modifier = Modifier.height(10.dp))
                    InfoLinha("Registado em", pedido.levantadoEm)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Equipamentos (${pedido.equipamentos.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Confira os equipamentos. Se algum tiver um problema, reporte ao técnico antes de confirmar.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (problemasReportados.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFF8E1), RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFFFFE082), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "${problemasReportados.size} equipamento(s) com problema reportado.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF8D6E00)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Divider)
            ) {
                Column {
                    pedido.equipamentos.forEachIndexed { index, nome ->
                        val eq = MockData.equipamentos.find { it.nome == nome }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onEquipamentoClick(nome) }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color(0xFFE8F1FB), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = iconForEquipamento(nome),
                                    contentDescription = null,
                                    tint = Primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = nome,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (eq != null) "${eq.codigo} • SN ${eq.numeroSerie}" else "Equipamento",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                if (problemasReportados.containsKey(nome)) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    ProblemTag()
                                }
                            }
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = TextSecondary
                            )
                        }
                        if (index < pedido.equipamentos.lastIndex) {
                            HorizontalDivider(color = Divider)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFF8E1), RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFFFFE082), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = "Ao confirmar, fica responsável por estes equipamentos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF8D6E00)
                )
            }
        }

        Surface(shadowElevation = 8.dp, color = Color.White) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onCancelar,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Cancelar")
                    }
                    Button(
                        onClick = onConfirmar,
                        modifier = Modifier.weight(1.7f),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Primary,
                            contentColor = OnPrimary
                        )
                    ) {
                        Text("Confirmar levantamento")
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoLinha(
    label: String,
    value: String,
    destaque: Boolean = false,
    icon: ImageVector? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = if (icon != null) 12.dp else 0.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
        }
        Column {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = if (destaque) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge,
                fontWeight = if (destaque) FontWeight.Bold else FontWeight.Normal,
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun ProblemTag() {
    Row(
        modifier = Modifier
            .background(Color(0xFFFFF3C4), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.Report,
            contentDescription = null,
            tint = TextPrimary,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "PROBLEMA REPORTADO",
            style = MaterialTheme.typography.labelSmall,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ProblemOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .defaultMinSize(minHeight = 48.dp)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (selected) Icons.Filled.RadioButtonChecked else Icons.Filled.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (selected) Primary else TextSecondary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary
        )
    }
}

@Composable
private fun StepIndicator(current: Int, labels: List<String>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        labels.forEachIndexed { index, label ->
            val step = index + 1
            val completed = step < current
            val active = step <= current

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (index > 0) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(2.dp)
                                .background(if (step <= current) Primary else Color(0xFFE0E0E0))
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(
                                color = if (active) Primary else Color(0xFFE0E0E0),
                                shape = RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (completed) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Text(
                                text = step.toString(),
                                color = if (active) Color.White else TextSecondary,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (index < labels.lastIndex) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(2.dp)
                                .background(if (step < current) Primary else Color(0xFFE0E0E0))
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (step == current) PrimaryDark else TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun CameraPreview(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    DisposableEffect(lifecycleOwner) {
        onDispose {
            try {
                cameraProviderFuture.get().unbindAll()
            } catch (_: Exception) {
            }
        }
    }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            }
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview
                    )
                } catch (_: Exception) {
                    // Preview indisponível (ex.: emulador sem câmara)
                }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        },
        modifier = modifier
    )
}

@Composable
private fun CameraOffBox() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .background(Color(0xFFF5F7FA), RoundedCornerShape(12.dp))
            .border(1.dp, Divider, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Filled.CameraAlt,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Câmara desligada",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Ligue a câmara para ler o código QR.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CameraPermissionBox(onAllow: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 200.dp)
            .background(Color(0xFFF5F7FA), RoundedCornerShape(12.dp))
            .border(1.dp, Divider, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.CameraAlt,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Permissão da câmara necessária",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Para ler o código QR do pedido, permita o acesso à câmara.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onAllow,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = OnPrimary
                )
            ) {
                Text("Permitir câmara", maxLines = 1)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EquipmentDetailStep(
    nomeEquipamento: String?,
    problemaReportado: ProblemaReportado?,
    onBack: () -> Unit,
    onReportar: (String, String) -> Unit
) {
    if (nomeEquipamento == null) return
    val eq = MockData.equipamentos.find { it.nome == nomeEquipamento }
    var mostrarSheet by remember { mutableStateOf(false) }
    var tipoSelecionado by remember { mutableStateOf("") }
    var descricao by remember { mutableStateOf("") }
    var erroTipo by remember { mutableStateOf<String?>(null) }
    var erroDesc by remember { mutableStateOf<String?>(null) }
    val tiposProblema = listOf(
        "Dano físico",
        "Não liga",
        "Ecrã danificado",
        "Bateria fraca",
        "Peça ou acessório em falta",
        "Outro"
    )

    if (mostrarSheet) {
        ModalBottomSheet(
            onDismissRequest = { mostrarSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Reportar problema",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$nomeEquipamento • ${eq?.codigo ?: ""}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Tipo de problema",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    tiposProblema.chunked(2).forEach { linha ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            linha.forEach { tipo ->
                                ProblemOption(
                                    label = tipo,
                                    selected = tipoSelecionado == tipo,
                                    onClick = {
                                        tipoSelecionado = tipo
                                        erroTipo = null
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (linha.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                if (erroTipo != null) {
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Error,
                            contentDescription = null,
                            tint = Error,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = erroTipo ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = Error
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Descrição",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = descricao,
                    onValueChange = {
                        if (it.length <= 300) {
                            descricao = it
                            erroDesc = null
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Ex.: o ecrã tem um risco no canto superior.") },
                    minLines = 4,
                    isError = erroDesc != null,
                    supportingText = { Text(erroDesc ?: "${descricao.length}/300") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryDark,
                        unfocusedBorderColor = Color(0xFF757575),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        errorBorderColor = Error,
                        errorTextColor = TextPrimary,
                        errorSupportingTextColor = Error
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        val tipoOk = tipoSelecionado.isNotBlank()
                        val descOk = descricao.trim().length >= 10
                        erroTipo = if (tipoOk) null else "Escolha o tipo de problema."
                        erroDesc = if (descOk) null else "Descreva o problema (mínimo de 10 caracteres)."
                        if (tipoOk && descOk) {
                            onReportar(tipoSelecionado, descricao.trim())
                            tipoSelecionado = ""
                            descricao = ""
                            mostrarSheet = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = OnPrimary)
                ) {
                    Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Enviar reporte")
                }
                Spacer(modifier = Modifier.height(4.dp))
                TextButton(
                    onClick = { mostrarSheet = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancelar", color = Primary)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Voltar"
                )
            }
            Text(
                text = "Equipamento",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }
        HorizontalDivider(color = Divider)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(Color(0xFFE8F1FB), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = iconForEquipamento(nomeEquipamento),
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(44.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = nomeEquipamento,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = eq?.codigo ?: "—",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            if (problemaReportado != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFF8E1), RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFFFFE082), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = "Problema reportado: ${problemaReportado.tipo}",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "\"${problemaReportado.descricao}\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${MockData.USER_NOME} · agora",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Divider)
            ) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    InfoLinha("Categoria", eq?.categoria ?: "—", icon = Icons.Filled.Category)
                    HorizontalDivider(color = Divider, modifier = Modifier.padding(horizontal = 12.dp))
                    InfoLinha("Número de série", eq?.numeroSerie ?: "—", icon = Icons.Filled.LocalOffer)
                    HorizontalDivider(color = Divider, modifier = Modifier.padding(horizontal = 12.dp))
                    InfoLinha(
                        "Estado",
                        "Emprestado (a confirmar no levantamento)",
                        icon = Icons.Filled.LockClock
                    )
                    if (!eq?.observacoes.isNullOrBlank()) {
                        HorizontalDivider(color = Divider, modifier = Modifier.padding(horizontal = 12.dp))
                        InfoLinha("Observações", eq?.observacoes ?: "", icon = Icons.Filled.Notes)
                    }
                }
            }
        }

        if (problemaReportado == null) {
            Surface(shadowElevation = 8.dp, color = Color.White) {
                Box(modifier = Modifier.padding(16.dp)) {
                    OutlinedButton(
                        onClick = { mostrarSheet = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Filled.Report, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reportar problema")
                    }
                }
            }
        }
    }
}

private fun iconForEquipamento(nome: String): ImageVector {
    return when {
        nome.contains("portátil", ignoreCase = true) || nome.contains("computador", ignoreCase = true) -> Icons.Filled.Computer
        nome.contains("projector", ignoreCase = true) -> Icons.Filled.Videocam
        nome.contains("cabo", ignoreCase = true) || nome.contains("carregador", ignoreCase = true) || nome.contains("adaptador", ignoreCase = true) -> Icons.Filled.Power
        else -> Icons.Filled.DevicesOther
    }
}

private fun formatPedidoId(id: String): String {
    return if (id.length == 8) "${id.take(4)}-${id.drop(4)}" else id
}
