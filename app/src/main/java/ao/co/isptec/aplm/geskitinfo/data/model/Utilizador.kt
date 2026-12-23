package ao.co.isptec.aplm.geskitinfo.data.model

enum class PerfilUtilizador { SOLICITANTE, TECNICO_DTI }

data class Utilizador(
    val nome: String,
    val email: String,
    val departamento: Departamento,
    val perfil: PerfilUtilizador,
) {
    /** Ex.: "Mário Kiala" -> "MK" (usado no avatar do perfil). */
    val iniciais: String
        get() = nome.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
}