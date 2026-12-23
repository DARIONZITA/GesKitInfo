package ao.co.isptec.aplm.geskitinfo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ao.co.isptec.aplm.geskitinfo.ui.cadastrar.signupScreen
import ao.co.isptec.aplm.geskitinfo.ui.login.LoginScreen
import ao.co.isptec.aplm.geskitinfo.ui.main.MainScreen
import ao.co.isptec.aplm.geskitinfo.ui.permissoes.PermissoesScreen
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.TecnicoApp
import ao.co.isptec.aplm.geskitinfo.ui.theme.GesKitInfoTheme
import ao.co.isptec.aplm.geskitinfo.ui.utls.ToastOverlay
import ao.co.isptec.aplm.geskitinfo.ui.utls.mostrarToast

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GesKitInfoTheme(darkTheme = false, dynamicColor = false) {
                Box(modifier = Modifier.fillMaxSize()) {
                    GesKitInfoApp()
                    ToastOverlay()
                }
            }
        }
    }
}

@Composable
fun GesKitInfoApp() {
    val navController = rememberNavController()
    val contexto = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            LoginScreen(
                onNavigateToRegister = { navController.navigate("register") },
                onLoginSuccess = { perfil ->
                    val tecnico = perfil == "tecnico"
                    mostrarToast(
                        contexto,
                        if (tecnico) "Sessão iniciada como Técnico." else "Sessão iniciada como Solicitante."
                    )
                    navController.navigate(if (tecnico) "permissoes" else "main") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable("permissoes") {
            PermissoesScreen(
                onConcluido = {
                    navController.navigate("tecnico") {
                        popUpTo("permissoes") { inclusive = true }
                    }
                }
            )
        }
        composable("register") {
            signupScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
        composable("main") {
            MainScreen(
                onLogout = {
                    mostrarToast(contexto, "Sessão terminada.")
                    navController.navigate("login") {
                        popUpTo("main") { inclusive = true }
                    }
                }
            )
        }
        composable("tecnico") {
            TecnicoApp(
                onLogout = {
                    mostrarToast(contexto, "Sessão terminada.")
                    navController.navigate("login") {
                        popUpTo("tecnico") { inclusive = true }
                    }
                }
            )
        }
    }
}
