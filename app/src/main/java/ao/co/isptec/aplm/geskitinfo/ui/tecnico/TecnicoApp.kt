package ao.co.isptec.aplm.geskitinfo.ui.tecnico

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import ao.co.isptec.aplm.geskitinfo.ui.theme.GesKitInfoTheme

/** Área do técnico do DTI: barra inferior com 5 abas + navegação interna. */
@Composable
fun TecnicoApp(
    onLogout: () -> Unit = {},
) {
    val navController = rememberNavController()
    val entradaActual by navController.currentBackStackEntryAsState()
    val destinoActual = entradaActual?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                DestinoTecnico.entries.forEach { destino ->
                    NavigationBarItem(
                        selected = destinoActual?.hierarchy?.any { it.route == destino.rota } == true,
                        onClick = {
                            navController.navigate(destino.rota) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(destino.icone, contentDescription = destino.rotulo) },
                        label = { Text(destino.rotulo) },
                    )
                }
            }
        },
    ) { paddingInterno ->
        NavHost(
            navController = navController,
            startDestination = DestinoTecnico.NOVO_PEDIDO.rota,
            modifier = Modifier.padding(paddingInterno),
        ) {
            // Telas provisórias: vamos substituindo uma a uma nos próximos commits.
            DestinoTecnico.entries.forEach { destino ->
                composable(destino.rota) { TelaProvisoria(destino.rotulo) }
            }
        }
    }
}

@Composable
private fun TelaProvisoria(titulo: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = titulo)
    }
}

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp")
@Composable
private fun TecnicoAppPreview() {
    GesKitInfoTheme(dynamicColor = false) {
        TecnicoApp()
    }
}

