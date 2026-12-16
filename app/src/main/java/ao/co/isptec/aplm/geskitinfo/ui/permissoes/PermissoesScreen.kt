package ao.co.isptec.aplm.geskitinfo.ui.permissoes

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.core.content.ContextCompat
import ao.co.isptec.aplm.geskitinfo.ui.theme.GesKitInfoTheme
import ao.co.isptec.aplm.geskitinfo.ui.theme.OnPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.Success
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary

private val CirculoAzulSuave = Color(0xFFE8F1FA)

private enum class EtapaPermissao { LOCALIZACAO, CAMARA }

@Composable
fun PermissoesScreen(
    onConcluido: () -> Unit,
) {
    val contexto = LocalContext.current
    val faltaLocalizacao = remember { !temPermissaoLocalizacao(contexto) }
    val faltaCamara = remember { !temPermissaoCamara(contexto) }

    LaunchedEffect(faltaLocalizacao, faltaCamara) {
        if (!faltaLocalizacao && !faltaCamara) {
            onConcluido()
        }
    }

    if (!faltaLocalizacao && !faltaCamara) {
        Box(modifier = Modifier.fillMaxSize().background(Color.White))
        return
    }

    var etapaAtual by remember {
        mutableStateOf(
            if (faltaLocalizacao) EtapaPermissao.LOCALIZACAO else EtapaPermissao.CAMARA
        )
    }

    fun avancarDaLocalizacao() {
        if (temPermissaoCamara(contexto)) {
            onConcluido()
        } else {
            etapaAtual = EtapaPermissao.CAMARA
        }
    }

    val launcherLocalizacao = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { _ ->
        avancarDaLocalizacao()
    }

    val launcherCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { _ ->
        onConcluido()
    }

    when (etapaAtual) {
        EtapaPermissao.LOCALIZACAO -> ConteudoPedidoPermissao(
            icone = Icons.Outlined.MyLocation,
            titulo = "Permitir o acesso à localização",
            descricao = "A localização confirma que está no balcão do DTI e permite registar locais.",
            garantias = listOf(
                "Só é usada com a app aberta.",
                "Não é partilhada com outros utilizadores.",
            ),
            onContinuar = {
                launcherLocalizacao.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                    )
                )
            },
            onAgoraNao = { avancarDaLocalizacao() },
        )

        EtapaPermissao.CAMARA -> ConteudoPedidoPermissao(
            icone = Icons.Outlined.PhotoCamera,
            titulo = "Permitir o uso da câmara",
            descricao = "A câmara serve apenas para ler os códigos QR dos equipamentos e dos pedidos.",
            garantias = listOf(
                "Não tiramos nem guardamos fotografias.",
                "Se recusar, pode escrever os códigos à mão.",
            ),
            onContinuar = {
                launcherCamara.launch(Manifest.permission.CAMERA)
            },
            onAgoraNao = onConcluido,
        )
    }
}

@Composable
private fun ConteudoPedidoPermissao(
    icone: ImageVector,
    titulo: String,
    descricao: String,
    garantias: List<String>,
    onContinuar: () -> Unit,
    onAgoraNao: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Surface(
                shape = CircleShape,
                color = CirculoAzulSuave,
                modifier = Modifier.size(80.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icone,
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = titulo,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = descricao,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp),
            )

            Spacer(modifier = Modifier.height(22.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                garantias.forEach { texto ->
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = Success,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = texto,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = TextSecondary,
                        )
                    }
                }
            }
        }

        Button(
            onClick = onContinuar,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Primary,
                contentColor = OnPrimary,
            ),
        ) {
            Text(
                text = "Continuar",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Agora não",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Primary,
            modifier = Modifier
                .clickable(onClick = onAgoraNao)
                .padding(horizontal = 16.dp, vertical = 6.dp),
        )
    }
}

fun temPermissaoLocalizacao(contexto: Context): Boolean {
    val fina = ContextCompat.checkSelfPermission(
        contexto,
        Manifest.permission.ACCESS_FINE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED
    val aproximada = ContextCompat.checkSelfPermission(
        contexto,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED
    return fina || aproximada
}

fun temPermissaoCamara(contexto: Context): Boolean =
    ContextCompat.checkSelfPermission(
        contexto,
        Manifest.permission.CAMERA,
    ) == PackageManager.PERMISSION_GRANTED

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp")
@Composable
private fun PermissaoLocalizacaoPreview() {
    GesKitInfoTheme(darkTheme = false, dynamicColor = false) {
        ConteudoPedidoPermissao(
            icone = Icons.Outlined.MyLocation,
            titulo = "Permitir o acesso à localização",
            descricao = "A localização confirma que está no balcão do DTI e permite registar locais.",
            garantias = listOf(
                "Só é usada com a app aberta.",
                "Não é partilhada com outros utilizadores.",
            ),
            onContinuar = {},
            onAgoraNao = {},
        )
    }
}

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp")
@Composable
private fun PermissaoCamaraPreview() {
    GesKitInfoTheme(darkTheme = false, dynamicColor = false) {
        ConteudoPedidoPermissao(
            icone = Icons.Outlined.PhotoCamera,
            titulo = "Permitir o uso da câmara",
            descricao = "A câmara serve apenas para ler os códigos QR dos equipamentos e dos pedidos.",
            garantias = listOf(
                "Não tiramos nem guardamos fotografias.",
                "Se recusar, pode escrever os códigos à mão.",
            ),
            onContinuar = {},
            onAgoraNao = {},
        )
    }
}
