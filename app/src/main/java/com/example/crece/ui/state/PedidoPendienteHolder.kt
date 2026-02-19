package com.example.crece.ui.state

import com.example.crece.data.models.PedidoInsert
import com.example.crece.data.models.PedidoItemInsert

/**
 * Datos del pedido pendiente para cargar en Caja (flujo "Pagar Ahora" desde Tomar Pedido).
 * Se usa para pasar el pedido de Tomar Pedido a Caja.
 */
data class PedidoPendienteParaCaja(
    val cartItems: List<CartItemParaPedido>,
    val total: Double,
    val pedidoInsert: PedidoInsert,
    val itemsInsert: List<PedidoItemInsert>,
    val mesaNumero: String?
)

data class CartItemParaPedido(
    val productId: String,
    val nombre: String,
    val imagen: String?,
    val precioUnitario: Double,
    val cantidad: Int
) {
    val precioTotal: Double get() = precioUnitario * cantidad
}

/**
 * Holder estático para pasar pedido pendiente de Tomar Pedido a Caja.
 */
object PedidoPendienteHolder {
    @Volatile
    var pedido: PedidoPendienteParaCaja? = null
        private set

    fun setPedido(p: PedidoPendienteParaCaja?) {
        pedido = p
    }

    fun takePedido(): PedidoPendienteParaCaja? {
        val p = pedido
        pedido = null
        return p
    }

    fun clear() {
        pedido = null
    }
}
