package ao.co.isptec.aplm.geskitinfo.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoveToInbox
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.LocaisScreen
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.LocaisViewModel
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.TecnicoBlueSoft
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.TecnicoBorder
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.TecnicoNovoPedidoScreen
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.TecnicoPedidosScreen
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.TecnicoPedidosViewModel
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.TecnicoProfileScreen
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.TecnicoReceberScreen
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary

private enum class TecnicoMainTab(
    val label: String,
    val icon: ImageVector
) {
    NOVO_PEDIDO("Novo pedido", Icons.Filled.AddBox),
    RECEBER("Receber", Icons.Filled.MoveToInbox),
    PEDIDOS("Pedidos", Icons.AutoMirrored.Filled.ListAlt),
    LOCAIS("Locais", Icons.Filled.LocationOn),
    PERFIL("Perfil", Icons.Filled.Person)
}

/**
 * Shell principal do técnico com 5 separadores na barra inferior:
 * Novo pedido, Receber, Pedidos, Locais e Perfil.
 */
@Composable
fun TecnicoMainScreen(
    onLogout: () -> Unit = {},
    pedidosViewModel: TecnicoPedidosViewModel = viewModel(),
    locaisViewModel: LocaisViewModel = viewModel()
) {
    var selectedTab by rememberSaveable { mutableStateOf(TecnicoMainTab.NOVO_PEDIDO) }
    val pedidosState by pedidosViewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = selectedTab != TecnicoMainTab.NOVO_PEDIDO) {
        selectedTab = TecnicoMainTab.NOVO_PEDIDO
    }

    Scaffold(
        containerColor = Color.White,
        bottomBar = {
            Column {
                HorizontalDivider(color = TecnicoBorder)
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 0.dp
                ) {
                    TecnicoMainTab.entries.forEach { tab ->
                        val selected = selectedTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { selectedTab = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Primary,
                                selectedTextColor = Primary,
                                indicatorColor = TecnicoBlueSoft,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextPrimary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                TecnicoMainTab.NOVO_PEDIDO -> TecnicoNovoPedidoScreen(
                    onPedidoRegistado = pedidosViewModel::adicionarPedido
                )

                TecnicoMainTab.RECEBER -> TecnicoReceberScreen(
                    pedidosDisponiveis = pedidosState.pedidos,
                    onEncontrarPedido = pedidosViewModel::encontrarPedidoPorCodigo,
                    onConfirmarRecepcao = { id -> pedidosViewModel.marcarDevolvido(id) }
                )

                TecnicoMainTab.PEDIDOS -> TecnicoPedidosScreen(
                    pedidosViewModel = pedidosViewModel,
                    onIrParaReceber = { selectedTab = TecnicoMainTab.RECEBER }
                )

                TecnicoMainTab.LOCAIS -> LocaisScreen(
                    locaisViewModel = locaisViewModel
                )

                TecnicoMainTab.PERFIL -> TecnicoProfileScreen(
                    onLogout = onLogout
                )
            }
        }
    }
}
