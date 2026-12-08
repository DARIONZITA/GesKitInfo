package ao.co.isptec.aplm.geskitinfo.ui.cadastrar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ao.co.isptec.aplm.geskitinfo.R
import ao.co.isptec.aplm.geskitinfo.ui.theme.Background
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.PrimaryDark
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary
import ao.co.isptec.aplm.geskitinfo.ui.utls.DepartamentoSelector
import ao.co.isptec.aplm.geskitinfo.ui.utls.DividerComTexto
import ao.co.isptec.aplm.geskitinfo.ui.utls.HeaderSkip

@Composable
fun signupScreen (
    signupViewModel: signupViewModel = viewModel(),
    onBackClick: () -> Unit = {}
) {
    val uiState by signupViewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            HeaderSkip(
                titulo = "Criar Conta",
                onBackClick = onBackClick,
                Modifier.statusBarsPadding()
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Button(
                    onClick = signupViewModel::signup,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = OnPrimary
                    )
                ) {
                    Text("Criar conta")
                }
            }
        },
        containerColor = Color.White
    ) { innerPadding ->
        // O innerPadding garante que o conteúdo não fica por baixo do HeaderSkip fixo
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .background(Background)
                .padding(24.dp)
                .imePadding()
        ) {
            Text("Use o email do ISPTEC", color = TextSecondary)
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

                    Text("Registrar com Google", color = TextPrimary,fontSize = 16.sp)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            DividerComTexto(
                texto = "OU",
                thickness = 2.dp,
                color = Color.LightGray
            )
            Spacer(modifier = Modifier.height(32.dp))
            OutlinedTextField(
                value = uiState.email,
                onValueChange = signupViewModel::onEmailChange,
                label = {
                    Text(
                        text = "Email institucional"
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("nome@isptec.co.ao") },
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedTextColor = TextPrimary,
                    focusedTextColor = TextPrimary,
                    focusedBorderColor = PrimaryDark,
                    unfocusedBorderColor = TextSecondary,
                    focusedLabelColor = PrimaryDark,
                    unfocusedLabelColor = TextPrimary
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            DepartamentoSelector(
                selecionado = uiState.departamento,
                opcoes = uiState.departamentoOptions,
                onSelect = signupViewModel::onDepartamentoChange
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = uiState.password,
                onValueChange = signupViewModel::onPasswordChange,
                label = {
                    Text(
                        text = "Palavra-passe"
                    )
                },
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
                    imeAction = ImeAction.Next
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
                    IconButton(onClick = signupViewModel::onPasswordVisibleChange
                    ) {
                        Icon(
                            imageVector = image,
                            contentDescription = "Alternar visibilidade da palavra-passe"
                        )
                    }
                }
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = uiState.ConfirmPassword,
                onValueChange = signupViewModel::onConfirmPasswordChange,
                label = {
                    Text(
                        text = "Confirmar Palavra-passe"
                    )
                },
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
                    IconButton(onClick = signupViewModel::onPasswordVisibleChange
                    ) {
                        Icon(
                            imageVector = image,
                            contentDescription = "Alternar visibilidade da palavra-passe"
                        )
                    }
                }
            )
            Spacer(modifier = Modifier.height(32.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Já tem conta?",
                    color = TextSecondary
                )
                TextButton(
                    onClick = onBackClick,
                    contentPadding = PaddingValues(start = 4.dp)
                ) {
                    Text(
                        text = " Entrar",
                        color = Primary
                    )
                }
            }

        }
    }

}