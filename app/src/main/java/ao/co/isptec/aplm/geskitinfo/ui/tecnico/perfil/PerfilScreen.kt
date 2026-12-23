package ao.co.isptec.aplm.geskitinfo.ui.tecnico.perfil

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ao.co.isptec.aplm.geskitinfo.data.model.PerfilUtilizador
import ao.co.isptec.aplm.geskitinfo.ui.permissoes.temPermissaoCamara
import ao.co.isptec.aplm.geskitinfo.ui.permissoes.temPermissaoLocalizacao
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.BarraSuperiorTecnico
import ao.co.isptec.aplm.geskitinfo.ui.theme.Background
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.Error
import ao.co.isptec.aplm.geskitinfo.ui.theme.GesKitInfoTheme
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Success
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary

private val AvatarFundoCastanho = Color(0xFF4A342E)
private val ChipAzulFundo = Color(0xFFE3F0FC)
private val BordaBotaoTerminarSessao = Color(0xFFD99A9A)
private val CorAvisoNaoPermitida = Color(0xFFB06000)

@Composable
fun PerfilScreen(
    perfilViewModel: PerfilViewModel = viewModel(),
    onLogout: () -> Unit = {},
) {
    val uiState by perfilViewModel.uiState.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    fun sincronizarPermissoes() {
        perfilViewModel.atualizarPermissoes(
            camaraPermitida = temPermissaoCamara(contexto),
            localizacaoPermitida = temPermissaoLocalizacao(contexto),
        )
    }

    LaunchedEffect(Unit) {
        sincronizarPermissoes()
    }

    DisposableEffect(lifecycleOwner) {
        val observador = LifecycleEventObserver { _, evento ->
            if (evento == Lifecycle.Event.ON_RESUME) {
                sincronizarPermissoes()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observador)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observador) }
    }

    val launcherCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) {
        sincronizarPermissoes()
    }

    val launcherLocalizacao = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        sincronizarPermissoes()
    }

    PerfilContent(
        uiState = uiState,
        onCamaraClick = {
            if (!uiState.camaraPermitida) {
                launcherCamara.launch(Manifest.permission.CAMERA)
            }
        },
        onLocalizacaoClick = {
            if (!uiState.localizacaoPermitida) {
                launcherLocalizacao.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                    )
                )
            }
        },
        onTerminarSessaoClick = perfilViewModel::abrirConfirmacaoLogout,
    )

    if (uiState.mostrarConfirmacaoLogout) {
        DialogoTerminarSessao(
            aTerminar = uiState.aTerminarSessao,
            onCancelar = perfilViewModel::fecharConfirmacaoLogout,
            onConfirmar = { perfilViewModel.confirmarLogout(onLogout) },
        )
    }
}

@Composable
private fun PerfilContent(
    uiState: PerfilUiState,
    onCamaraClick: () -> Unit,
    onLocalizacaoClick: () -> Unit,
    onTerminarSessaoClick: () -> Unit,
) {
    val utilizador = uiState.utilizador
    val textoPerfil = when (utilizador.perfil) {
        PerfilUtilizador.TECNICO_DTI -> "TÉCNICO DO DTI"
        PerfilUtilizador.SOLICITANTE -> "SOLICITANTE"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
    ) {
        BarraSuperiorTecnico(titulo = "Perfil")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
        ) {
            // Cabeçalho com avatar, nome, email e etiqueta do perfil
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = AvatarFundoCastanho,
                    modifier = Modifier.size(56.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = utilizador.iniciais,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = utilizador.nome,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = utilizador.email,
                        fontSize = 13.sp,
                        color = TextSecondary,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ChipAzulFundo,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Build,
                                contentDescription = null,
                                tint = Primary,
                                modifier = Modifier.size(12.dp),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = textoPerfil,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Primary,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Cartão Departamento + Email
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Divider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    LinhaInformacaoPerfil(
                        icone = Icons.Outlined.Apartment,
                        rotulo = "Departamento",
                        valor = utilizador.departamento.codigo,
                    )
                    LinhaInformacaoPerfil(
                        icone = Icons.Outlined.Email,
                        rotulo = "Email",
                        valor = utilizador.email,
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "PERMISSÕES",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp,
                color = TextSecondary,
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Cartão Permissões
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Divider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    LinhaPermissao(
                        icone = Icons.Outlined.PhotoCamera,
                        titulo = "Câmara",
                        permitida = uiState.camaraPermitida,
                        onClick = onCamaraClick,
                    )
                    HorizontalDivider(thickness = 1.dp, color = Divider)
                    LinhaPermissao(
                        icone = Icons.Outlined.MyLocation,
                        titulo = "Localização",
                        permitida = uiState.localizacaoPermitida,
                        onClick = onLocalizacaoClick,
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedButton(
                onClick = onTerminarSessaoClick,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, BordaBotaoTerminarSessao),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = Error,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Terminar sessão",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "GesKitInfo 1.0 · DTI/ISPTEC",
                fontSize = 12.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun LinhaInformacaoPerfil(
    icone: ImageVector,
    rotulo: String,
    valor: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = icone,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = rotulo,
                fontSize = 12.sp,
                color = TextSecondary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = valor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
            )
        }
    }
}

@Composable
private fun LinhaPermissao(
    icone: ImageVector,
    titulo: String,
    permitida: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !permitida, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icone,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = titulo,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = if (permitida) "Permitida" else "Não permitida",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = if (permitida) Success else CorAvisoNaoPermitida,
        )
    }
}

@Composable
private fun DialogoTerminarSessao(
    aTerminar: Boolean,
    onCancelar: () -> Unit,
    onConfirmar: () -> Unit,
) {
    Dialog(onDismissRequest = { if (!aTerminar) onCancelar() }) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Logout,
                    contentDescription = null,
                    tint = Error,
                    modifier = Modifier.size(24.dp),
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Terminar sessão?",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Terá de voltar a introduzir o email e a palavra-passe para entrar.",
                    fontSize = 14.sp,
                    color = TextSecondary,
                    lineHeight = 20.sp,
                )

                Spacer(modifier = Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = onCancelar,
                        enabled = !aTerminar,
                    ) {
                        Text(
                            text = "Cancelar",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (aTerminar) TextSecondary else Primary,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onConfirmar,
                        enabled = !aTerminar,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Error,
                            contentColor = OnPrimary,
                            disabledContainerColor = Error.copy(alpha = 0.75f),
                            disabledContentColor = OnPrimary,
                        ),
                    ) {
                        if (aTerminar) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = OnPrimary,
                                strokeWidth = 2.dp,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "A terminar...",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        } else {
                            Text(
                                text = "Terminar sessão",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp")
@Composable
private fun PerfilScreenPreview() {
    GesKitInfoTheme(darkTheme = false, dynamicColor = false) {
        PerfilContent(
            uiState = PerfilUiState(
                camaraPermitida = true,
                localizacaoPermitida = true,
            ),
            onCamaraClick = {},
            onLocalizacaoClick = {},
            onTerminarSessaoClick = {},
        )
    }
}

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp")
@Composable
private fun DialogoTerminarSessaoPreview() {
    GesKitInfoTheme(darkTheme = false, dynamicColor = false) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x66000000)),
        ) {
            DialogoTerminarSessao(
                aTerminar = false,
                onCancelar = {},
                onConfirmar = {},
            )
        }
    }
}
