package ao.co.isptec.aplm.geskitinfo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ao.co.isptec.aplm.geskitinfo.ui.cadastrar.signupScreen
import ao.co.isptec.aplm.geskitinfo.ui.login.LoginScreen
import ao.co.isptec.aplm.geskitinfo.ui.main.MainScreen
import ao.co.isptec.aplm.geskitinfo.ui.theme.GesKitInfoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GesKitInfoTheme(darkTheme = false, dynamicColor = false) {
                GesKitInfoApp()
            }
        }
    }
}

@Composable
fun GesKitInfoApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            LoginScreen(
                onNavigateToRegister = { navController.navigate("register") },
                onLoginSuccess = {
                    navController.navigate("main") {
                        popUpTo("login") { inclusive = true }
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
                    navController.navigate("login") {
                        popUpTo("main") { inclusive = true }
                    }
                }
            )
        }
    }
}
