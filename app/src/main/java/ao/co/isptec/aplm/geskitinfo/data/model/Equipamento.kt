package ao.co.isptec.aplm.geskitinfo.data.model

enum class CategoriaEquipamento(val rotulo: String) {
    PROJECTOR("Projector"),
    CABO("Cabo"),
    PORTATIL("Portátil"),
    PERIFERICO("Periférico"),
    OUTRO("Outro"),
}

data class Equipamento(
    val codigo: String,        // Ex.: "EQ-1003" (o que se lê na etiqueta)
    val nome: String,          // Ex.: "Projector Epson EB-X51"
    val numeroSerie: String,   // Ex.: "X5LK1204588"
    val categoria: CategoriaEquipamento = CategoriaEquipamento.OUTRO,
)
