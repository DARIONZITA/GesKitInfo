package ao.co.isptec.aplm.geskitinfo.ui.pickup

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.ui.equipment.EquipmentDetailScreen
import ao.co.isptec.aplm.geskitinfo.ui.requests.PedidoDetailScreen
import ao.co.isptec.aplm.geskitinfo.ui.utls.mostrarToast
import ao.co.isptec.aplm.geskitinfo.ui.utls.PermissionRequestScreen
import ao.co.isptec.aplm.geskitinfo.ui.utls.PermissionType

@Composable
fun PickupScreen(
    pickupViewModel: PickupViewModel = viewModel()
) {
    val uiState by pickupViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var locationGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var cameraGrantedState by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var showLocationRationale by rememberSaveable { mutableStateOf(true) }
    var showCameraRationale by rememberSaveable { mutableStateOf(true) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        locationGranted = isGranted
        showLocationRationale = false
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        cameraGrantedState = isGranted
        pickupViewModel.onCameraPermissionResult(isGranted)
        showCameraRationale = false
    }

    LaunchedEffect(Unit) {
        val hasCamera = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        cameraGrantedState = hasCamera
        pickupViewModel.onCameraPermissionResult(hasCamera)

        locationGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    // Se a permissão de localização ainda não foi concedida nem dispensada, mostra primeiro a página de permissão
    if (!locationGranted && showLocationRationale) {
        PermissionRequestScreen(
            type = PermissionType.LOCATION,
            onContinuar = {
                locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            },
            onAgoraNao = {
                showLocationRationale = false
            }
        )
        return
    }

    // Se a permissão da câmara ainda não foi concedida nem dispensada, mostra a página de permissão da câmara
    if (!cameraGrantedState && showCameraRationale) {
        PermissionRequestScreen(
            type = PermissionType.CAMERA,
            onContinuar = {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            },
            onAgoraNao = {
                showCameraRationale = false
            }
        )
        return
    }

    BackHandler(enabled = uiState.step != PickupStep.SCAN) {
        when (uiState.step) {
            PickupStep.SCAN -> Unit
            PickupStep.REVIEW -> pickupViewModel.onVoltarParaScan()
            PickupStep.EQUIPMENT_DETAIL -> pickupViewModel.onVoltarDoEquipamento()
            PickupStep.SUCCESS -> pickupViewModel.onFecharSucesso()
            PickupStep.PEDIDO_DETAIL -> pickupViewModel.onVoltarDoPedido()
        }
    }

    when (uiState.step) {
        PickupStep.SCAN -> ScanStep(
            uiState = uiState,
            onCodigoChange = pickupViewModel::onCodigoChange,
            onCameraEnabledChange = pickupViewModel::onCameraEnabledChange,
            onAllowCamera = {
                showCameraRationale = true
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            },
            onContinuar = pickupViewModel::onContinuar
        )

        PickupStep.REVIEW -> ReviewStep(
            pedido = uiState.pedido,
            problemasReportados = uiState.problemasReportados,
            onBack = pickupViewModel::onVoltarParaScan,
            onCancelar = pickupViewModel::onCancelarLevantamento,
            onConfirmar = pickupViewModel::onConfirmarLevantamento,
            onEquipamentoClick = pickupViewModel::onAbrirEquipamento
        )

        PickupStep.EQUIPMENT_DETAIL -> {
            val nome = uiState.equipamentoSelecionado
            if (nome != null) {
                EquipmentDetailScreen(
                    nome = nome,
                    equipamento = MockData.equipamentos.find { it.nome == nome },
                    problemaReportado = uiState.problemasReportados[nome],
                    onBack = pickupViewModel::onVoltarDoEquipamento,
                    onReportar = { tipo, descricao ->
                        mostrarToast(context, "Problema reportado.")
                        pickupViewModel.onReportarProblema(nome, tipo, descricao)
                    }
                )
            }
        }

        PickupStep.SUCCESS -> SuccessStep(
            pedido = uiState.pedido,
            onFechar = pickupViewModel::onFecharSucesso,
            onVerPedido = pickupViewModel::onAbrirPedido,
            onActivarLembretes = { /* próximos passos: notificações */ }
        )

        PickupStep.PEDIDO_DETAIL -> PedidoDetailScreen(
            pedido = uiState.pedido,
            onBack = pickupViewModel::onVoltarDoPedido,
            problemasReportados = uiState.problemasReportados,
            onEquipamentoClick = pickupViewModel::onAbrirEquipamento
        )
    }
}
