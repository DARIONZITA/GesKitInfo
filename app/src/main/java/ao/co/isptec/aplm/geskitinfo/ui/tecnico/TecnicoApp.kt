package ao.co.isptec.aplm.geskitinfo.ui.tecnico

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.equipamento.DetalheEquipamentoScreen
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.inicio.InicioScreen
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.locais.DetalheLocalScreen
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.locais.LocaisScreen
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.locais.RegistarLocalScreen
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.novopedido.NovoPedidoScreen
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.pedidos.DetalhePedidoScreen
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.pedidos.PedidosScreen
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.perfil.PerfilScreen
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.receber.ConfirmarRecepcaoScreen
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.receber.RecepcaoConcluidaScreen
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.receber.ReceberScreen
import ao.co.isptec.aplm.geskitinfo.ui.theme.Background
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.GesKitInfoTheme
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary

private val PilaAtivaAzul = Color(0xFFE8F1FA)

/** Área do técnico do DTI: barra inferior com 4 abas + navegação interna. */
@Composable
fun TecnicoApp(
    onLogout: () -> Unit = {},
) {
    val navController = rememberNavController()
    val entradaActual by navController.currentBackStackEntryAsState()
    val destinoActual = entradaActual?.destination
    val rotasPrincipais = DestinoTecnico.entries.map { it.rota }
    val mostrarBarraInferior = destinoActual?.route in rotasPrincipais

    fun navegarParaAba(rota: String) {
        navController.navigate(rota) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = Background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (mostrarBarraInferior) {
                Column(modifier = Modifier.background(Color.White)) {
                    HorizontalDivider(thickness = 1.dp, color = Divider)
                    NavigationBar(
                        containerColor = Color.White,
                        tonalElevation = 0.dp,
                    ) {
                        DestinoTecnico.entries.forEach { destino ->
                            val selecionado =
                                destinoActual?.hierarchy?.any { it.route == destino.rota } == true
                            NavigationBarItem(
                                selected = selecionado,
                                onClick = { navegarParaAba(destino.rota) },
                                icon = {
                                    Icon(
                                        imageVector = if (selecionado) {
                                            destino.iconeSeleccionado
                                        } else {
                                            destino.icone
                                        },
                                        contentDescription = destino.rotulo,
                                    )
                                },
                                label = {
                                    Text(
                                        text = destino.rotulo,
                                        fontSize = 12.sp,
                                        fontWeight = if (selecionado) {
                                            FontWeight.SemiBold
                                        } else {
                                            FontWeight.Normal
                                        },
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Primary,
                                    selectedTextColor = Primary,
                                    indicatorColor = PilaAtivaAzul,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary,
                                ),
                            )
                        }
                    }
                }
            }
        },
    ) { paddingInterno ->
        NavHost(
            navController = navController,
            startDestination = DestinoTecnico.INICIO.rota,
            modifier = Modifier
                .padding(paddingInterno)
                .consumeWindowInsets(paddingInterno),
        ) {
            composable(DestinoTecnico.INICIO.rota) {
                InicioScreen(
                    onNovoPedidoClick = { navController.navigate(RotasTecnico.NOVO_PEDIDO) },
                    onReceberClick = { navController.navigate(RotasTecnico.RECEBER) },
                    onVerTodosPedidosClick = { navegarParaAba(DestinoTecnico.PEDIDOS.rota) },
                    onPedidoAtrasadoClick = { codigo ->
                        navController.navigate(RotasTecnico.detalhePedido(codigo))
                    },
                )
            }

            composable(DestinoTecnico.PEDIDOS.rota) {
                PedidosScreen(
                    onPedidoClick = { codigo ->
                        navController.navigate(RotasTecnico.detalhePedido(codigo))
                    },
                )
            }

            composable(DestinoTecnico.LOCAIS.rota) {
                LocaisScreen(
                    onLocalClick = { idLocal ->
                        navController.navigate(RotasTecnico.detalheLocal(idLocal))
                    },
                    onAdicionarLocalClick = {
                        navController.navigate(RotasTecnico.REGISTAR_LOCAL)
                    },
                )
            }

            composable(DestinoTecnico.PERFIL.rota) {
                PerfilScreen(onLogout = onLogout)
            }

            composable(RotasTecnico.NOVO_PEDIDO) {
                NovoPedidoScreen(
                    onVoltar = { navController.popBackStack() },
                    onEquipamentoClick = { codigoEq ->
                        navController.navigate(RotasTecnico.detalheEquipamento(codigoEq))
                    },
                    onPedidoRegistadoVerDetalhe = { codigo ->
                        navController.navigate(RotasTecnico.detalhePedido(codigo)) {
                            popUpTo(RotasTecnico.NOVO_PEDIDO) { inclusive = true }
                        }
                    },
                )
            }

            composable(RotasTecnico.RECEBER) {
                ReceberScreen(
                    onVoltar = { navController.popBackStack() },
                    onPedidoSelecionado = { codigo ->
                        navController.navigate(RotasTecnico.confirmarRecepcao(codigo))
                    },
                )
            }

            composable(
                route = RotasTecnico.DETALHE_PEDIDO,
                arguments = listOf(navArgument("codigo") { type = NavType.StringType }),
            ) { entrada ->
                val codigo = Uri.decode(entrada.arguments?.getString("codigo").orEmpty())
                DetalhePedidoScreen(
                    codigoPedido = codigo,
                    onVoltar = { navController.popBackStack() },
                    onReceberClick = { cod ->
                        navController.navigate(RotasTecnico.confirmarRecepcao(cod))
                    },
                    onEquipamentoClick = { codigoEq, codigoPed ->
                        navController.navigate(
                            RotasTecnico.detalheEquipamento(codigoEq, codigoPed)
                        )
                    },
                )
            }

            composable(
                route = RotasTecnico.CONFIRMAR_RECEPCAO,
                arguments = listOf(navArgument("codigo") { type = NavType.StringType }),
            ) { entrada ->
                val codigo = Uri.decode(entrada.arguments?.getString("codigo").orEmpty())
                ConfirmarRecepcaoScreen(
                    codigoPedido = codigo,
                    onVoltar = { navController.popBackStack() },
                    onRecepcaoConfirmada = { cod ->
                        navController.navigate(RotasTecnico.recepcaoConcluida(cod)) {
                            popUpTo(RotasTecnico.CONFIRMAR_RECEPCAO) { inclusive = true }
                        }
                    },
                )
            }

            composable(
                route = RotasTecnico.RECEPCAO_CONCLUIDA,
                arguments = listOf(navArgument("codigo") { type = NavType.StringType }),
            ) { entrada ->
                val codigo = Uri.decode(entrada.arguments?.getString("codigo").orEmpty())
                RecepcaoConcluidaScreen(
                    codigoPedido = codigo,
                    onReceberOutro = {
                        val voltou = navController.popBackStack(RotasTecnico.RECEBER, inclusive = false)
                        if (!voltou) {
                            navController.navigate(RotasTecnico.RECEBER) {
                                popUpTo(RotasTecnico.RECEPCAO_CONCLUIDA) { inclusive = true }
                            }
                        }
                    },
                    onVerPedido = { cod ->
                        navController.navigate(RotasTecnico.detalhePedido(cod)) {
                            popUpTo(RotasTecnico.RECEPCAO_CONCLUIDA) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                )
            }

            composable(
                route = RotasTecnico.DETALHE_EQUIPAMENTO,
                arguments = listOf(
                    navArgument("codigoEquipamento") { type = NavType.StringType },
                    navArgument("codigoPedido") {
                        type = NavType.StringType
                        defaultValue = ""
                    },
                ),
            ) { entrada ->
                val codigoEq = Uri.decode(entrada.arguments?.getString("codigoEquipamento").orEmpty())
                val codigoPed = Uri.decode(entrada.arguments?.getString("codigoPedido").orEmpty())
                    .ifBlank { null }
                DetalheEquipamentoScreen(
                    codigoEquipamento = codigoEq,
                    codigoPedido = codigoPed,
                    onVoltar = { navController.popBackStack() },
                )
            }

            composable(
                route = RotasTecnico.DETALHE_LOCAL,
                arguments = listOf(navArgument("idLocal") { type = NavType.StringType }),
            ) { entrada ->
                val idLocal = Uri.decode(entrada.arguments?.getString("idLocal").orEmpty())
                DetalheLocalScreen(
                    idLocal = idLocal,
                    onVoltar = { navController.popBackStack() },
                )
            }

            composable(RotasTecnico.REGISTAR_LOCAL) {
                RegistarLocalScreen(
                    onVoltar = { navController.popBackStack() },
                    onLocalGuardado = { navController.popBackStack() },
                )
            }
        }
    }
}

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp")
@Composable
private fun TecnicoAppPreview() {
    GesKitInfoTheme(darkTheme = false, dynamicColor = false) {
        TecnicoApp()
    }
}
