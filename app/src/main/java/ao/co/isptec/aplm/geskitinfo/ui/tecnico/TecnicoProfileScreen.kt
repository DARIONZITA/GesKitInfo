package ao.co.isptec.aplm.geskitinfo.ui.tecnico

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import ao.co.isptec.aplm.geskitinfo.ui.profile.ProfilePermissionItem
import ao.co.isptec.aplm.geskitinfo.ui.profile.ProfileScreen
import ao.co.isptec.aplm.geskitinfo.ui.theme.Error

/**
 * Perfil do técnico: reutiliza [ProfileScreen] com os dados e permissões
 * do Técnico do DTI (Mário Kiala).
 */
@Composable
fun TecnicoProfileScreen(
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current

    var cameraGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var locationGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> cameraGranted = granted }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> locationGranted = granted }

    ProfileScreen(
        onLogout = onLogout,
        nome = MockData.TECNICO_NOME,
        email = MockData.TECNICO_EMAIL,
        departamento = MockData.TECNICO_DEPARTAMENTO,
        perfilLabel = MockData.TECNICO_PERFIL,
        badgeText = "TÉCNICO DO DTI",
        badgeIcon = Icons.Filled.Build,
        avatarColor = TecnicoAvatarBrown,
        showPerfilRow = false,
        permissoesUppercase = true,
        permissoes = listOf(
            ProfilePermissionItem(
                icon = Icons.Filled.PhotoCamera,
                label = "Câmara",
                estado = if (cameraGranted) "Permitida" else "Recusada",
                estadoColor = if (cameraGranted) TecnicoGreen else Error,
                onClick = if (!cameraGranted) {
                    { cameraLauncher.launch(Manifest.permission.CAMERA) }
                } else null
            ),
            ProfilePermissionItem(
                icon = Icons.Filled.MyLocation,
                label = "Localização",
                estado = if (locationGranted) "Permitida" else "Recusada",
                estadoColor = if (locationGranted) TecnicoGreen else Error,
                onClick = if (!locationGranted) {
                    { locationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) }
                } else null
            )
        )
    )
}
