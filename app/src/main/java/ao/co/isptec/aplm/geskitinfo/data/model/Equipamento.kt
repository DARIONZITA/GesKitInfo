package ao.co.isptec.aplm.geskitinfo.data.model

enum class CategoriaEquipamento {
    PROJECTOR, CABO, PORTATIL, OUTRO
}

data class Equipamento(
    val codigo: String,        // Ex.: "EQ-1003" (o que se lê na etiqueta)
    val nome: String,          // Ex.: "Projector Epson EB-X51"
    val numeroSerie: String,   // Ex.: "X5LK1204588"
    val categoria: CategoriaEquipamento = CategoriaEquipamento.OUTRO,
)