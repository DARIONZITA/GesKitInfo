package ao.co.isptec.aplm.geskitinfo.data.model

enum class TipoProblema(val rotulo: String) {
    DANO_FISICO("Dano físico"),
    NAO_LIGA("Não liga / falha eléctrica"),
    FALTA_ACESSORIO("Falta acessório / cabo"),
    COMPONENTE_DANIFICADO("Ecrã / lente danificada"),
    OUTRO("Outro problema"),
}

data class Problema(
    val equipamentoCodigo: String,
    val tipo: TipoProblema,
    val descricao: String,
    val reportadoPor: String,
    val dataHora: Long,
)
