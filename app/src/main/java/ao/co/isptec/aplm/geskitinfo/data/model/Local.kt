package ao.co.isptec.aplm.geskitinfo.data.model

/** Um local pode ser definido por GPS ou por IDs de WiFi/Beacon. */
sealed interface Localizacao {
    data class Gps(
        val latitude: Double,
        val longitude: Double,
        val raioMetros: Int,
    ) : Localizacao

    data class Wifi(val ids: List<String>) : Localizacao
}

data class Local(
    val id: String,
    val nome: String,
    val localizacao: Localizacao,
    val ehDti: Boolean = false,   // mostra a etiqueta ★ DTI
    val criadoPor: String = "Mário Kiala",
    val criadoEm: Long = 0L,
)