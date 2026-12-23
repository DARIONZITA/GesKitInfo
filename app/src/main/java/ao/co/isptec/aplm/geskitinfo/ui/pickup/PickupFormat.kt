package ao.co.isptec.aplm.geskitinfo.ui.pickup

/** Formata o número do pedido em dois blocos de 4 algarismos (ex.: 8821-4056). */
internal fun formatPedidoId(id: String): String {
    return if (id.length == 8) "${id.take(4)}-${id.drop(4)}" else id
}
