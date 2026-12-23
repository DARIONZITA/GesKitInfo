package ao.co.isptec.aplm.geskitinfo.ui.login

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ao.co.isptec.aplm.geskitinfo.R
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.GesKitInfoTheme
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Success
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary
import ao.co.isptec.aplm.geskitinfo.ui.utls.DividerComTexto

private val CampoBordaSuave = Color(0xFFDADCE0)
private val PlaceholderCinza = Color(0xFF9AA0A6)
private val ConfirmacaoFundo = Color(0xFFE8F5E9)

@Composable
fun LoginScreen(
    loginViewModel: LoginViewModel = viewModel(),
    onLoginSuccess: (String) -> Unit = {},
    onNavigateToRegister: () -> Unit = {},
) {
    val uiState by loginViewModel.uiState.collectAsStateWithLifecycle()

    LoginContent(
        uiState = uiState,
        onEmailChange = loginViewModel::onEmailChange,
        onPasswordChange = loginViewModel::onPasswordChange,
        onPerfilChange = loginViewModel::onPerfilChange,
        onTogglePasswordVisibility = loginViewModel::onPasswordVisibleChange,
        onEntrarClick = { loginViewModel.login(onLoginSuccess) },
        onGoogleClick = { loginViewModel.loginComGoogle(onLoginSuccess) },
        onNavigateToRegister = onNavigateToRegister,
    )
}

@Composable
private fun LoginContent(
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onPerfilChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onEntrarClick: () -> Unit,
    onGoogleClick: () -> Unit,
    onNavigateToRegister: () -> Unit,
) {
    val processando = uiState.isLoading || uiState.successMessage != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
    ) {
        CabecalhoMarca()

        Spacer(modifier = Modifier.weight(1f, fill = true))
        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Iniciar sessão",
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary,
        )

        Spacer(modifier = Modifier.height(20.dp))

        RotuloCampo("Email institucional")
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = uiState.email,
            onValueChange = onEmailChange,
            enabled = !processando,
            placeholder = {
                Text(
                    text = "nome@isptec.co.ao",
                    color = PlaceholderCinza,
                    fontSize = 14.sp,
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(8.dp),
            colors = coresCampoLogin(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(14.dp))

        RotuloCampo("Palavra-passe")
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = uiState.password,
            onValueChange = onPasswordChange,
            enabled = !processando,
            singleLine = true,
            shape = RoundedCornerShape(8.dp),
            colors = coresCampoLogin(),
            visualTransformation = if (uiState.passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = { onEntrarClick() },
            ),
            trailingIcon = {
                IconButton(
                    onClick = onTogglePasswordVisibility,
                    enabled = !processando,
                ) {
                    Icon(
                        imageVector = if (uiState.passwordVisible) {
                            Icons.Outlined.Visibility
                        } else {
                            Icons.Outlined.VisibilityOff
                        },
                        contentDescription = "Alternar visibilidade da palavra-passe",
                        tint = TextSecondary,
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(18.dp))

        RotuloCampo("Perfil")
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val solicitanteSelecionado = uiState.perfil == "solicitante"
            OutlinedButton(
                onClick = { onPerfilChange("solicitante") },
                enabled = !processando,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (solicitanteSelecionado) Primary else Color.White,
                    contentColor = if (solicitanteSelecionado) OnPrimary else TextPrimary,
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (solicitanteSelecionado) Primary else CampoBordaSuave,
                ),
            ) {
                Text(
                    text = "Solicitante",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                )
            }

            OutlinedButton(
                onClick = { onPerfilChange("tecnico") },
                enabled = !processando,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (!solicitanteSelecionado) Primary else Color.White,
                    contentColor = if (!solicitanteSelecionado) OnPrimary else TextPrimary,
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (!solicitanteSelecionado) Primary else CampoBordaSuave,
                ),
            ) {
                Text(
                    text = "Técnico",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }

        if (uiState.successMessage != null) {
            Spacer(modifier = Modifier.height(12.dp))
            BannerConfirmacao(mensagem = uiState.successMessage)
        }

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = onEntrarClick,
            enabled = !processando,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Primary,
                contentColor = OnPrimary,
                disabledContainerColor = Primary.copy(alpha = 0.75f),
                disabledContentColor = OnPrimary,
            ),
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = OnPrimary,
                    strokeWidth = 2.dp,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "A entrar...",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            } else {
                Text(
                    text = "Entrar",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        DividerComTexto(
            texto = "ou",
            thickness = 1.dp,
            color = Divider,
            textColor = TextSecondary,
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onGoogleClick,
            enabled = !processando,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(width = 1.dp, color = CampoBordaSuave),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = TextPrimary,
            ),
        ) {
            Image(
                painter = painterResource(R.drawable.google_logo),
                contentDescription = "Google",
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Entrar com Google",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Ainda não tem conta?",
                fontSize = 14.sp,
                color = TextSecondary,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Criar conta",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Primary,
                modifier = Modifier
                    .clickable(enabled = !processando, onClick = onNavigateToRegister)
                    .padding(vertical = 4.dp),
            )
        }

        Spacer(modifier = Modifier.weight(0.6f, fill = true))
    }
}

@Composable
private fun BannerConfirmacao(mensagem: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = ConfirmacaoFundo,
        border = BorderStroke(1.dp, Success.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = Success,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = mensagem,
                color = Success,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun CabecalhoMarca() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = Primary,
            modifier = Modifier.size(48.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.Devices,
                    contentDescription = "Logótipo GesKitInfo",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = "GesKitInfo",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
            )
            Text(
                text = "Empréstimo de equipamentos ·",
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = TextSecondary,
            )
            Text(
                text = "DTI/ISPTEC",
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = TextSecondary,
            )
        }
    }
}

@Composable
private fun RotuloCampo(texto: String) {
    Text(
        text = texto,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        color = TextPrimary,
    )
}

@Composable
private fun coresCampoLogin() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    focusedBorderColor = Primary,
    unfocusedBorderColor = CampoBordaSuave,
    cursorColor = Primary,
)

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp")
@Composable
private fun LoginScreenPreview() {
    GesKitInfoTheme(darkTheme = false, dynamicColor = false) {
        LoginContent(
            uiState = LoginUiState(),
            onEmailChange = {},
            onPasswordChange = {},
            onPerfilChange = {},
            onTogglePasswordVisibility = {},
            onEntrarClick = {},
            onGoogleClick = {},
            onNavigateToRegister = {},
        )
    }
}
