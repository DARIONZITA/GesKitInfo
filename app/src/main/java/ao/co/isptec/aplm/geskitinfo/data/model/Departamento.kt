package ao.co.isptec.aplm.geskitinfo.data.model

// data/model/Departamento.kt
enum class Departamento(val codigo: String, val nome: String) {
    EINF("EINF", "Engenharia Informática"),
    EELE("EELE", "Engenharia Electrotécnica"),
    EMEC("EMEC", "Engenharia Mecânica"),
    EQUI("EQUI", "Engenharia Química"),
    ECIV("ECIV", "Engenharia Civil"),
    GEO("GEO", "Geociências"),
    ARQ("ARQ", "Arquitectura"),
    CEG("CEG", "Ciências Económicas e Gestão"),
    CSH("CSH", "Ciências Sociais e Humanas"),
    BIB("BIB", "Biblioteca"),
    SEC("SEC", "Secretaria Académica"),
    DTI("DTI", "DTI"),
}