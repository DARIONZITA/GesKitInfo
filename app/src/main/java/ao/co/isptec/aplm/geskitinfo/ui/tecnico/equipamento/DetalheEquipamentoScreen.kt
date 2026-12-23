package ao.co.isptec.aplm.geskitinfo.ui.tecnico.equipamento

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.LockClock
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ao.co.isptec.aplm.geskitinfo.data.model.CategoriaEquipamento
import ao.co.isptec.aplm.geskitinfo.data.model.Equipamento
import ao.co.isptec.aplm.geskitinfo.data.model.EstadoPedido
import ao.co.isptec.aplm.geskitinfo.data.model.Problema
import ao.co.isptec.aplm.geskitinfo.data.repository.RepositorioDemo
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.BarraSuperiorTecnico
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.formatarDataHora
import ao.co.isptec.aplm.geskitinfo.ui.tecnico.componentes.iconePorCategoria
import ao.co.isptec.aplm.geskitinfo.ui.theme.Background
import ao.co.isptec.aplm.geskitinfo.ui.theme.Divider
import ao.co.isptec.aplm.geskitinfo.ui.theme.Error
import ao.co.isptec.aplm.geskitinfo.ui.theme.GesKitInfoTheme
import ao.co.isptec.aplm.geskitinfo.ui.theme.Primary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextPrimary
import ao.co.isptec.aplm.geskitinfo.ui.theme.TextSecondary

private val CaixaGrandeAzul = Color(0xFFE8F1FA)
private val FundoProblema = Color(0xFFFDF2F2)
private val BordaProblema = Color(0xFFF2C6C6)

@Composable
fun DetalheEquipamentoScreen(
    codigoEquipamento: String,
    codigoPedido: String? = null,
    onVoltar: () -> Unit = {},
) {
    val pedidos by RepositorioDemo.pedidos.collectAsStateWithLifecycle()
    val pedido = codigoPedido?.let { cod -> pedidos.firstOrNull { it.codigo == cod } }
    val equipamento = pedido?.equipamentos?.firstOrNull { it.codigo == codigoEquipamento }
        ?: RepositorioDemo.equipamentoPorCodigo(codigoEquipamento)

    if (equipamento == null) {
        Scaffold(
            containerColor = Background,
            topBar = { BarraSuperiorTecnico(titulo = "Equipamento", onVoltar = onVoltar) },
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Equipamento não encontrado.",
                    color = TextSecondary,
                    fontSize = 14.sp,
                )
            }
        }
        return
    }

    val estadoTexto = when {
        pedido != null && (pedido.estado == EstadoPedido.PENDENTE || pedido.estado == EstadoPedido.REPASSADO) ->
            "Emprestado · pedido ${pedido.codigo}"
        else ->
            "Disponível no DTI"
    }
    val problema = pedido?.problemas?.firstOrNull { it.equipamentoCodigo == equipamento.codigo }

    DetalheEquipamentoContent(
        equipamento = equipamento,
        estadoTexto = estadoTexto,
        problema = problema,
        onVoltar = onVoltar,
    )
}

@Composable
private fun DetalheEquipamentoContent(
    equipamento: Equipamento,
    estadoTexto: String,
    problema: Problema?,
    onVoltar: () -> Unit,
) {
    Scaffold(
        containerColor = Background,
        topBar = {
            BarraSuperiorTecnico(
                titulo = "Equipamento",
                onVoltar = onVoltar,
            )
        },
    ) { paddingInterno ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingInterno)
                .navigationBarsPadding()
                .background(Color.White)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CaixaGrandeAzul,
                modifier = Modifier.size(72.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = iconePorCategoria(equipamento.categoria),
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = equipamento.nome,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = equipamento.codigo,
                fontSize = 13.sp,
                color = TextSecondary,
            )

            Spacer(modifier = Modifier.height(24.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Divider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    LinhaMetadadoEquipamento(
                        icone = Icons.Outlined.Category,
                        rotulo = "Categoria",
                        valor = equipamento.categoria.rotulo,
                    )
                    LinhaMetadadoEquipamento(
                        icone = Icons.Outlined.Tag,
                        rotulo = "Número de série",
                        valor = equipamento.numeroSerie,
                    )
                    LinhaMetadadoEquipamento(
                        icone = Icons.Outlined.LockClock,
                        rotulo = "Estado",
                        valor = estadoTexto,
                    )
                }
            }

            if (problema != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = FundoProblema,
                    border = BorderStroke(1.dp, BordaProblema),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = Error,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Problema reportado · ${problema.tipo.rotulo}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Error,
                            )
                            if (problema.descricao.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = problema.descricao,
                                    fontSize = 13.sp,
                                    color = TextPrimary,
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Por ${problema.reportadoPor} · ${formatarDataHora(problema.dataHora)}",
                                fontSize = 11.sp,
                                color = TextSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LinhaMetadadoEquipamento(
    icone: ImageVector,
    rotulo: String,
    valor: String,
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icone,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Text(
                text = rotulo,
                fontSize = 12.sp,
                color = TextSecondary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = valor,
                fontSize = 15.sp,
                color = TextPrimary,
            )
        }
    }
}

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp")
@Composable
private fun DetalheEquipamentoPreview() {
    GesKitInfoTheme(darkTheme = false, dynamicColor = false) {
        DetalheEquipamentoContent(
            equipamento = Equipamento(
                codigo = "EQ-1004",
                nome = "Rato sem fios Logitech M185",
                numeroSerie = "2118LZ0A9",
                categoria = CategoriaEquipamento.PERIFERICO,
            ),
            estadoTexto = "Emprestado · pedido 8264 - 5190",
            problema = null,
            onVoltar = {},
        )
    }
}
