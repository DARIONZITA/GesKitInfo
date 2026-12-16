package ao.co.isptec.aplm.geskitinfo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ao.co.isptec.aplm.geskitinfo.ui.cadastrar.signupScreen
import ao.co.isptec.aplm.geskitinfo.ui.login.LoginScreen
import ao.co.isptec.aplm.geskitinfo.ui.permissoes.PermissoesScreen
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.TecnicoApp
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
fun GesKitInfoApp()
{
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ){
        composable("login"){
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("permissoes") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate("register")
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
        composable("register"){
            signupScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("tecnico") {
            TecnicoApp(
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("tecnico") { inclusive = true }
                    }
                }
            )
        }
    }
}


@PreviewScreenSizes
@Composable
fun GesKitInfoAppHome() {

    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.HOME) }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = {
                        Icon(
                            painterResource(it.icon),
                            contentDescription = it.label
                        )
                    },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = { currentDestination = it }
                )
            }
        }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            Greeting(
                name = "Android",
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: Int,
) {
    HOME("Home", R.drawable.ic_home),
    FAVORITES("Favorites", R.drawable.ic_favorite),
    PROFILE("Profile", R.drawable.ic_account_box),
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    GesKitInfoTheme {
        Greeting("Android")
    }
}