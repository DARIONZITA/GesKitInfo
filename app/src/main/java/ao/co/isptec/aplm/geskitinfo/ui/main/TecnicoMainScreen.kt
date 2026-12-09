package ao.co.isptec.aplm.geskitinfo.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import ao.co.isptec.aplm.geskitinfo.ui.pickup.PickupScreen
import ao.co.isptec.aplm.geskitinfo.ui.profile.ProfileScreen
import ao.co.isptec.aplm.geskitinfo.ui.requests.RequestsScreen
import ao.co.isptec.aplm.geskitinfo.ui.transfers.TransfersScreen

private enum class TecnicoMainTab(
    val label: String,
    val icon: ImageVector
) {
    PEDIDOS("Pedidos", Icons.AutoMirrored.Filled.ListAlt),
    LEVANTAR("Levantar", Icons.Filled.QrCodeScanner),
    REPASSES_AJUDAS("Repasses/Ajuda", Icons.Filled.SwapHoriz),
    PERFIL("Perfil", Icons.Filled.Person)
}

/**
 * Shell do técnico (placeholder): bottom nav com os ecrãs atuais do
 * solicitante, a substituir pelas páginas de técnico.
 */
@Composable
fun TecnicoMainScreen(
    onLogout: () -> Unit = {}
) {
    var selectedTab by rememberSaveable { mutableStateOf(TecnicoMainTab.PEDIDOS) }

    BackHandler(enabled = selectedTab != TecnicoMainTab.PEDIDOS) {
        selectedTab = TecnicoMainTab.PEDIDOS
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                TecnicoMainTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label, textAlign = TextAlign.Center) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                TecnicoMainTab.PEDIDOS -> RequestsScreen()
                TecnicoMainTab.LEVANTAR -> PickupScreen()
                TecnicoMainTab.REPASSES_AJUDAS -> TransfersScreen()
                TecnicoMainTab.PERFIL -> ProfileScreen(onLogout = onLogout)
            }
        }
    }
}
