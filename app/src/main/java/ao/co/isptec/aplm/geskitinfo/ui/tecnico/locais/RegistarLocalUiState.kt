package ao.co.isptec.aplm.geskitinfo.ui.tecnico.locais

enum class TipoLocalizacaoForm {
    GPS,
    WIFI,
}

data class RegistarLocalUiState(
    val nome: String = "",
    val erroNome: String? = null,
    val tipo: TipoLocalizacaoForm = TipoLocalizacaoForm.GPS,
    val latitude: String = "",
    val longitude: String = "",
    val erroCoordenadas: String? = null,
    val raioMetros: String = "50",
    val erroRaio: String? = null,
    val aObterGps: Boolean = false,
    val ssidDigitado: String = "",
    val redesAdicionadas: List<String> = emptyList(),
    val redesSugeridas: List<String> = listOf(
        "ISPTEC-Staff",
        "eduroam",
        "ISPTEC-Guest",
        "DTI-Balcao",
    ),
    val erroRedes: String? = null,
    val existeLocalDti: Boolean = true,
    val marcarComoDti: Boolean = false,
    val aGuardar: Boolean = false,
    val guardadoComSucesso: Boolean = false,
)
