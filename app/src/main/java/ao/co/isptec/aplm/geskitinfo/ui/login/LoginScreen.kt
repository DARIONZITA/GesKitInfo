package ao.co.isptec.aplm.geskitinfo.ui.login

import ao.co.isptec.aplm.geskitinfo.R
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.PrimaryDark
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary
import ao.co.isptec.aplm.geskitinfo.ui.utls.DividerComTexto
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Preview
@Composable
fun LoginScreen(
    loginViewModel: LoginViewModel = viewModel(),
    onNavigateToRegister: () -> Unit = {},
    onLoginSuccess: (String) -> Unit = {},
) {
    val uiState by loginViewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Primary,
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "GK",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = "GesKitInfo",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Empréstimo de equipamentos ·",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Text(
                    text = "DTI/ISPTEC",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Iniciar Sessão",
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Start
            )

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = uiState.email,
                onValueChange = loginViewModel::onEmailChange,
                label = { Text("Email institucional") },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("nome@isptec.co.ao") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = uiState.password,
                onValueChange = loginViewModel::onPasswordChange,
                label = { Text("Palavra-passe") },
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedTextColor = TextPrimary,
                    focusedTextColor = TextPrimary,
                    focusedBorderColor = PrimaryDark,
                    unfocusedBorderColor = TextSecondary,
                    focusedLabelColor = PrimaryDark,
                    unfocusedLabelColor = TextPrimary
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                visualTransformation = (if (uiState.passwordVisible)
                    VisualTransformation.None
                else
                    PasswordVisualTransformation()) as VisualTransformation,
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    val image = if (uiState.passwordVisible)
                        Icons.Filled.Visibility
                    else
                        Icons.Filled.VisibilityOff
                    IconButton(onClick = loginViewModel::onPasswordVisibleChange) {
                        Icon(
                            imageVector = image,
                            contentDescription = "Alternar visibilidade da palavra-passe"
                        )
                    }
                },
            )

            Spacer(modifier = Modifier.height(16.dp))

            uiState.errorMessage?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Perfil:", color = TextSecondary)

                val solicitanteSelecionado = uiState.perfil == "solicitante"
                OutlinedButton(
                    onClick = { loginViewModel.onPerfilChange("solicitante") },
                    modifier = Modifier.width(100.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (solicitanteSelecionado) Primary else Color.Transparent,
                        contentColor = if (solicitanteSelecionado) OnPrimary else TextPrimary
                    ),
                    border = BorderStroke(1.dp, if (solicitanteSelecionado) Primary else TextSecondary)
                ) {
                    Text("Solicitante", style = MaterialTheme.typography.bodySmall)
                }

                OutlinedButton(
                    onClick = { loginViewModel.onPerfilChange("tecnico") },
                    modifier = Modifier.width(100.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (!solicitanteSelecionado) Primary else Color.Transparent,
                        contentColor = if (!solicitanteSelecionado) OnPrimary else TextPrimary
                    ),
                    border = BorderStroke(1.dp, if (!solicitanteSelecionado) Primary else TextSecondary)
                ) {
                    Text("Técnico", style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (loginViewModel.login()) onLoginSuccess(uiState.perfil)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = OnPrimary
                )
            ) {
                Text("Entrar")
            }

            Spacer(modifier = Modifier.height(16.dp))
            DividerComTexto(texto = "OU", thickness = 2.dp, color = Color.LightGray)

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OnPrimary,
                    contentColor = TextPrimary,
                    disabledContainerColor = Color.LightGray,
                    disabledContentColor = TextSecondary
                ),
                contentPadding = PaddingValues(16.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = PrimaryDark
                ),
                onClick = { }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.google_logo),
                        contentDescription = "Google",
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text("Entrar com Google")
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ainda não tem conta?",
                    color = TextSecondary
                )
                TextButton(
                    onClick = onNavigateToRegister,
                    contentPadding = PaddingValues(start = 4.dp)
                ) {
                    Text(
                        text = "Registe-se",
                        color = Primary
                    )
                }
            }

        }
    }
}
