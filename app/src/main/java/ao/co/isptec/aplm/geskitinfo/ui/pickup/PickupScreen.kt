package ao.co.isptec.aplm.geskitinfo.ui.pickup

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.ui.equipment.EquipmentDetailScreen
import ao.co.isptec.aplm.geskitinfo.ui.requests.PedidoDetailScreen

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
            onAllowCamera = { permissionLauncher.launch(Manifest.permission.CAMERA) },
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
