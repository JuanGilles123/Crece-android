package com.example.crece.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class UserProfile(
    val id: String,
    @SerialName("user_id") val userId: String,
    val role: String = "owner",
    @SerialName("full_name") val fullName: String? = null,
    val phone: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("organization_id") val organizationId: String? = null,
    val email: String? = null,
)

@Serializable
data class Organization(
    val id: String,
    @SerialName("owner_id") val ownerId: String,
    val name: String,
    @SerialName("business_type") val businessType: String? = null,
    @SerialName("subscription_plan") val subscriptionPlan: String? = "free",
    @SerialName("owner_email") val ownerEmail: String? = null,
    @SerialName("pedidos_habilitados") val pedidosHabilitados: Boolean? = false,
    @SerialName("mesas_habilitadas") val mesasHabilitadas: Boolean? = false,
)

@Serializable
data class PermissionsRpc(
    val permissions: Map<String, Boolean> = emptyMap()
)

/** Plan real desde tabla subscriptions (igual que web) */
@Serializable
data class SubscriptionPlanInfo(
    val name: String? = null,
    val slug: String? = null
)

@Serializable
data class ProductoInsert(
    @SerialName("user_id") val userId: String,
    @SerialName("organization_id") val organizationId: String,
    val codigo: String,
    val nombre: String,
    @SerialName("precio_venta") val precioVenta: Double,
    @SerialName("precio_compra") val precioCompra: Double = 0.0,
    val stock: Double? = null,
    val imagen: String? = null,
    val tipo: String = "comida",
    @SerialName("fecha_vencimiento") val fechaVencimiento: String? = null,
)

@Serializable
data class Producto(
    val id: String,
    val nombre: String,
    @SerialName("precio_venta") val precioVenta: Double,
    @SerialName("precio_compra") val precioCompra: Double = 0.0,
    val stock: Double? = null,
    val codigo: String? = null,
    val imagen: String? = null,
    val tipo: String? = "fisico",
    @SerialName("organization_id") val organizationId: String,
    @SerialName("fecha_vencimiento") val fechaVencimiento: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class Venta(
    val id: String,
    val total: Double,
    @SerialName("metodo_pago") val metodoPago: String,
    val items: List<VentaItem> = emptyList(),
    @SerialName("organization_id") val organizationId: String,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("tipo_venta") val tipoVenta: String? = "normal",
    @SerialName("numero_venta") val numeroVenta: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("pago_cliente") val pagoCliente: Double? = null,
    @SerialName("detalles_pago_mixto") val detallesPagoMixto: DetallesPagoMixtoResponse? = null,
    @SerialName("es_credito") val esCredito: Boolean? = null,
)

@Serializable
data class DetallesPagoMixtoResponse(
    val metodo1: String? = null,
    val monto1: Double? = null,
    val metodo2: String? = null,
    val monto2: Double? = null,
)

@Serializable
data class VentaItem(
    val id: String? = null,
    val nombre: String,
    val cantidad: Double = 0.0,
    @SerialName("qty") val qty: Double? = null,
    @SerialName("precio_unitario") val precioUnitario: Double = 0.0,
    @SerialName("precio_venta") val precioVenta: Double? = null,
    @SerialName("precio_total") val precioTotal: Double = 0.0,
    @SerialName("precio_compra") val precioCompra: Double? = null,
) {
    val cantidadEffective: Double get() = if (cantidad > 0) cantidad else (qty ?: 0.0)
    val precioUnitarioEffective: Double get() = if (precioUnitario > 0) precioUnitario else (precioVenta ?: 0.0)
}

@Serializable
data class DetallesPagoMixtoInsert(
    val metodo1: String,
    val monto1: Double,
    val metodo2: String,
    val monto2: Double,
)

@Serializable
data class VentaInsert(
    @SerialName("organization_id") val organizationId: String,
    @SerialName("user_id") val userId: String,
    val total: Double,
    val subtotal: Double? = null,
    val descuento: kotlinx.serialization.json.JsonElement? = null,
    @SerialName("metodo_pago") val metodoPago: String,
    val items: List<VentaItemInsert>,
    val fecha: String? = null,
    @SerialName("pago_cliente") val pagoCliente: Double? = null,
    @SerialName("detalles_pago_mixto") val detallesPagoMixto: DetallesPagoMixtoInsert? = null,
    @SerialName("numero_venta") val numeroVenta: String,
    @SerialName("cliente_id") val clienteId: String? = null,
    @SerialName("es_credito") val esCredito: Boolean = false,
    @SerialName("tipo_venta") val tipoVenta: String? = null,
    val descripcion: String? = null,
)

@Serializable
data class VentaItemInsert(
    val id: String,
    val nombre: String,
    @SerialName("precio_venta") val precioVenta: Double,
    val qty: Double,
)

/** Solo id, total, created_at para el resumen financiero; evita fallos de decode. */
@Serializable
data class VentaResumenRow(
    val id: String,
    val total: Double,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("organization_id") val organizationId: String,
)

/** Modelo mínimo para obtener solo el id de una venta recién insertada */
@Serializable
data class VentaIdRow(val id: String)

@Serializable
data class VentaItemUpdateDto(
    val id: String,
    val nombre: String,
    @SerialName("precio_venta") val precioVenta: Double,
    val precio: Double,
    val qty: Double
)

@Serializable
data class VentaUpdateDto(
    val items: List<VentaItemUpdateDto>,
    val total: Double
)

@Serializable
data class Topping(
    val id: String,
    val nombre: String,
    val precio: Double = 0.0,
    @SerialName("precio_compra") val precioCompra: Double = 0.0,
    val stock: Double? = null,
    @SerialName("imagen_url") val imagenUrl: String? = null,
    val activo: Boolean = true,
    @SerialName("organization_id") val organizationId: String,
    val tipo: String = "comida",
    val categoria: String? = "general",
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class ToppingInsert(
    @SerialName("organization_id") val organizationId: String,
    val nombre: String,
    val precio: Double,
    @SerialName("precio_compra") val precioCompra: Double = 0.0,
    val stock: Double? = null,
    @SerialName("imagen_url") val imagenUrl: String? = null,
    val activo: Boolean = true,
    val tipo: String = "comida",
    val categoria: String = "general",
)

@Serializable
data class ToppingUpdate(
    val nombre: String? = null,
    val precio: Double? = null,
    @SerialName("precio_compra") val precioCompra: Double? = null,
    val stock: Double? = null,
    @SerialName("imagen_url") val imagenUrl: String? = null,
    val tipo: String? = null,
    val categoria: String? = null,
)

@Serializable
data class OrdenCompra(
    val id: String,
    @SerialName("organization_id") val organizationId: String,
    val estado: String,
    val total: Double,
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class Cliente(
    val id: String,
    val nombre: String,
    val documento: String? = null,
    val telefono: String? = null,
    val email: String? = null,
    val direccion: String? = null,
    val notas: String? = null,
    val activo: Boolean = true,
    @SerialName("organization_id") val organizationId: String,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
)

@Serializable
data class ClienteInsert(
    @SerialName("organization_id") val organizationId: String,
    val nombre: String,
    val documento: String? = null,
    val telefono: String? = null,
    val email: String? = null,
    val direccion: String? = null,
    val notas: String? = null,
    val activo: Boolean = true,
)

@Serializable
data class ClienteUpdate(
    val nombre: String? = null,
    val documento: String? = null,
    val telefono: String? = null,
    val email: String? = null,
    val direccion: String? = null,
    val notas: String? = null,
    val activo: Boolean? = null,
)

@Serializable
data class Credito(
    val id: String,
    @SerialName("organization_id") val organizationId: String,
    @SerialName("cliente_id") val clienteId: String? = null,
    @SerialName("venta_id") val ventaId: String? = null,
    @SerialName("monto_total") val montoTotal: Double,
    @SerialName("monto_pagado") val montoPagado: Double = 0.0,
    @SerialName("monto_pendiente") val montoPendiente: Double,
    val estado: String, // "pendiente", "parcial", "pagado", "vencido"
    @SerialName("fecha_vencimiento") val fechaVencimiento: String? = null,
    val notas: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    // Relaciones (se cargan por separado)
    val cliente: Cliente? = null,
    val venta: Venta? = null,
)

@Serializable
data class CreditoInsert(
    @SerialName("organization_id") val organizationId: String,
    @SerialName("cliente_id") val clienteId: String? = null,
    @SerialName("venta_id") val ventaId: String? = null,
    @SerialName("monto_total") val montoTotal: Double,
    @SerialName("monto_pagado") val montoPagado: Double = 0.0,
    @SerialName("monto_pendiente") val montoPendiente: Double,
    val estado: String = "pendiente",
    @SerialName("fecha_vencimiento") val fechaVencimiento: String? = null,
    val notas: String? = null,
)

@Serializable
data class AbonoCredito(
    val id: String,
    @SerialName("credito_id") val creditoId: String,
    @SerialName("organization_id") val organizationId: String,
    val monto: Double,
    @SerialName("metodo_pago") val metodoPago: String,
    val notas: String? = null,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("fecha_pago") val fechaPago: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class AbonoCreditoInsert(
    @SerialName("credito_id") val creditoId: String,
    @SerialName("organization_id") val organizationId: String,
    val monto: Double,
    @SerialName("metodo_pago") val metodoPago: String,
    val notas: String? = null,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("fecha_pago") val fechaPago: String? = null,
)

@Serializable
data class EstadisticasCreditos(
    val totalCreditos: Int,
    @SerialName("total_pendiente") val totalPendiente: Double,
    @SerialName("total_pagado") val totalPagado: Double,
    @SerialName("creditos_vencidos") val creditosVencidos: Int,
    @SerialName("total_vencido") val totalVencido: Double,
)

@Serializable
data class Pedido(
    val id: String,
    @SerialName("organization_id") val organizationId: String,
    @SerialName("mesa_id") val mesaId: String? = null,
    @SerialName("numero_pedido") val numeroPedido: String,
    val estado: String, // "pendiente", "en_preparacion", "listo", "completado", "cancelado"
    val total: Double,
    val notas: String? = null,
    @SerialName("mesero_id") val meseroId: String? = null,
    @SerialName("chef_id") val chefId: String? = null,
    @SerialName("tipo_pedido") val tipoPedido: String, // "dine_in", "takeout", "delivery", "express"
    @SerialName("cliente_nombre") val clienteNombre: String? = null,
    @SerialName("cliente_telefono") val clienteTelefono: String? = null,
    @SerialName("direccion_entrega") val direccionEntrega: String? = null,
    @SerialName("costo_envio") val costoEnvio: Double = 0.0,
    @SerialName("hora_estimada") val horaEstimada: String? = null,
    @SerialName("numero_personas") val numeroPersonas: Int = 1,
    val prioridad: String = "normal", // "normal", "alta"
    @SerialName("pago_inmediato") val pagoInmediato: Boolean = false,
    @SerialName("venta_id") val ventaId: String? = null,
    @SerialName("completado_at") val completadoAt: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    // Relaciones
    val mesa: Mesa? = null,
    val items: List<PedidoItem> = emptyList(),
)

@Serializable
data class PedidoInsert(
    @SerialName("organization_id") val organizationId: String,
    @SerialName("mesa_id") val mesaId: String? = null,
    @SerialName("numero_pedido") val numeroPedido: String,
    val estado: String = "pendiente",
    val total: Double,
    val notas: String? = null,
    @SerialName("mesero_id") val meseroId: String? = null,
    @SerialName("tipo_pedido") val tipoPedido: String,
    @SerialName("cliente_nombre") val clienteNombre: String? = null,
    @SerialName("cliente_telefono") val clienteTelefono: String? = null,
    @SerialName("direccion_entrega") val direccionEntrega: String? = null,
    @SerialName("costo_envio") val costoEnvio: Double = 0.0,
    @SerialName("hora_estimada") val horaEstimada: String? = null,
    @SerialName("numero_personas") val numeroPersonas: Int = 1,
    val prioridad: String = "normal",
    @SerialName("pago_inmediato") val pagoInmediato: Boolean = false,
)

@Serializable
data class PedidoItem(
    val id: String,
    @SerialName("pedido_id") val pedidoId: String,
    @SerialName("producto_id") val productoId: String,
    val cantidad: Double,
    @SerialName("precio_unitario") val precioUnitario: Double,
    @SerialName("precio_total") val precioTotal: Double,
    val toppings: List<JsonObject>? = null,
    @SerialName("variaciones_seleccionadas") val variacionesSeleccionadas: JsonObject? = null,
    @SerialName("notas_item") val notasItem: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    // Relaciones
    val producto: Producto? = null,
)

@Serializable
data class PedidoItemInsert(
    @SerialName("pedido_id") val pedidoId: String,
    @SerialName("producto_id") val productoId: String,
    val cantidad: Double,
    @SerialName("precio_unitario") val precioUnitario: Double,
    @SerialName("precio_total") val precioTotal: Double,
    val toppings: List<JsonObject>? = null,
    @SerialName("variaciones_seleccionadas") val variacionesSeleccionadas: JsonObject? = null,
    @SerialName("notas_item") val notasItem: String? = null,
)

@Serializable
data class Mesa(
    val id: String,
    @SerialName("organization_id") val organizationId: String,
    val numero: String,
    val capacidad: Int,
    val estado: String, // "disponible", "ocupada", "reservada", "mantenimiento"
    val activa: Boolean = true,
    @SerialName("tipo_elemento") val tipoElemento: String? = "mesa", // "mesa", "barra", "mostrador"
    @SerialName("forma_mesa") val formaMesa: String? = "redonda", // "redonda", "cuadrada"
    @SerialName("posicion_x") val posicionX: Double? = null,
    @SerialName("posicion_y") val posicionY: Double? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
)

@Serializable
data class MesaInsert(
    @SerialName("organization_id") val organizationId: String,
    val numero: String,
    val capacidad: Int,
    val estado: String = "disponible",
    val activa: Boolean = true,
    @SerialName("tipo_elemento") val tipoElemento: String = "mesa",
    @SerialName("forma_mesa") val formaMesa: String = "redonda",
    @SerialName("posicion_x") val posicionX: Double? = null,
    @SerialName("posicion_y") val posicionY: Double? = null,
)

// ============================================
// PROVEEDORES
// ============================================

@Serializable
data class Proveedor(
    val id: String,
    @SerialName("organization_id") val organizationId: String,
    val nombre: String,
    val nit: String? = null,
    @SerialName("contacto_nombre") val contactoNombre: String? = null,
    val telefono: String? = null,
    val email: String? = null,
    val direccion: String? = null,
    val ciudad: String? = null,
    val pais: String? = "Colombia",
    @SerialName("tipo_proveedor") val tipoProveedor: String? = "productos",
    @SerialName("condiciones_pago") val condicionesPago: String? = null,
    val notas: String? = null,
    val activo: Boolean = true,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
)

@Serializable
data class ProveedorInsert(
    @SerialName("organization_id") val organizationId: String,
    val nombre: String,
    val nit: String? = null,
    @SerialName("contacto_nombre") val contactoNombre: String? = null,
    val telefono: String? = null,
    val email: String? = null,
    val direccion: String? = null,
    val ciudad: String? = null,
    val pais: String? = "Colombia",
    @SerialName("tipo_proveedor") val tipoProveedor: String? = "productos",
    @SerialName("condiciones_pago") val condicionesPago: String? = null,
    val notas: String? = null,
    val activo: Boolean = true,
)

// ============================================
// GASTOS FIJOS
// ============================================

@Serializable
data class GastoFijo(
    val id: String,
    @SerialName("organization_id") val organizationId: String,
    val nombre: String,
    val descripcion: String? = null,
    val monto: Double,
    val frecuencia: String = "mensual",
    @SerialName("dia_pago") val diaPago: String? = null,
    @SerialName("metodo_pago") val metodoPago: String? = "transferencia",
    @SerialName("fecha_inicio") val fechaInicio: String? = null,
    @SerialName("fecha_fin") val fechaFin: String? = null,
    @SerialName("categoria_id") val categoriaId: String? = null,
    @SerialName("proveedor_id") val proveedorId: String? = null,
    val notas: String? = null,
    val activo: Boolean = true,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
)

@Serializable
data class GastoFijoInsert(
    @SerialName("organization_id") val organizationId: String,
    val nombre: String,
    val descripcion: String? = null,
    val monto: Double,
    val frecuencia: String = "mensual",
    @SerialName("dia_pago") val diaPago: String? = null,
    @SerialName("metodo_pago") val metodoPago: String? = "transferencia",
    @SerialName("fecha_inicio") val fechaInicio: String? = null,
    @SerialName("fecha_fin") val fechaFin: String? = null,
    @SerialName("categoria_id") val categoriaId: String? = null,
    @SerialName("proveedor_id") val proveedorId: String? = null,
    val notas: String? = null,
    val activo: Boolean = true,
)

// ============================================
// GASTOS VARIABLES
// ============================================

@Serializable
data class GastoVariable(
    val id: String,
    @SerialName("organization_id") val organizationId: String,
    val nombre: String,
    val descripcion: String? = null,
    val monto: Double,
    val fecha: String,
    @SerialName("metodo_pago") val metodoPago: String? = "efectivo",
    @SerialName("factura_numero") val facturaNumero: String? = null,
    @SerialName("factura_fecha") val facturaFecha: String? = null,
    @SerialName("comprobante_url") val comprobanteUrl: String? = null,
    @SerialName("categoria_id") val categoriaId: String? = null,
    @SerialName("proveedor_id") val proveedorId: String? = null,
    @SerialName("orden_compra_id") val ordenCompraId: String? = null,
    val notas: String? = null,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
)

@Serializable
data class GastoVariableInsert(
    @SerialName("organization_id") val organizationId: String,
    val nombre: String,
    val descripcion: String? = null,
    val monto: Double,
    val fecha: String,
    @SerialName("metodo_pago") val metodoPago: String? = "efectivo",
    @SerialName("factura_numero") val facturaNumero: String? = null,
    @SerialName("factura_fecha") val facturaFecha: String? = null,
    @SerialName("comprobante_url") val comprobanteUrl: String? = null,
    @SerialName("categoria_id") val categoriaId: String? = null,
    @SerialName("proveedor_id") val proveedorId: String? = null,
    @SerialName("orden_compra_id") val ordenCompraId: String? = null,
    val notas: String? = null,
    @SerialName("user_id") val userId: String? = null,
)

// ============================================
// ÓRDENES DE COMPRA (completas)
// ============================================

@Serializable
data class OrdenCompraCompleta(
    val id: String,
    @SerialName("organization_id") val organizationId: String,
    @SerialName("proveedor_id") val proveedorId: String? = null,
    @SerialName("numero_orden") val numeroOrden: String? = null,
    val estado: String = "borrador",
    val total: Double = 0.0,
    val subtotal: Double = 0.0,
    val descuento: Double = 0.0,
    val impuestos: Double = 0.0,
    @SerialName("condiciones_pago") val condicionesPago: String? = null,
    val notas: String? = null,
    @SerialName("fecha_orden") val fechaOrden: String? = null,
    @SerialName("fecha_esperada") val fechaEsperada: String? = null,
    @SerialName("fecha_entrega") val fechaEntrega: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
)

@Serializable
data class OrdenCompraInsert(
    @SerialName("organization_id") val organizationId: String,
    @SerialName("proveedor_id") val proveedorId: String? = null,
    @SerialName("numero_orden") val numeroOrden: String? = null,
    val estado: String = "borrador",
    val total: Double = 0.0,
    val subtotal: Double = 0.0,
    val descuento: Double = 0.0,
    val impuestos: Double = 0.0,
    @SerialName("condiciones_pago") val condicionesPago: String? = null,
    val notas: String? = null,
    @SerialName("fecha_orden") val fechaOrden: String? = null,
    @SerialName("fecha_esperada") val fechaEsperada: String? = null,
    @SerialName("fecha_entrega") val fechaEntrega: String? = null,
)

// ============================================
// CRÉDITOS PROVEEDORES
// ============================================

@Serializable
data class CreditoProveedor(
    val id: String,
    @SerialName("organization_id") val organizationId: String,
    @SerialName("proveedor_id") val proveedorId: String? = null,
    @SerialName("monto_total") val montoTotal: Double,
    @SerialName("monto_pagado") val montoPagado: Double = 0.0,
    @SerialName("monto_pendiente") val montoPendiente: Double,
    val estado: String = "pendiente",
    @SerialName("fecha_emision") val fechaEmision: String? = null,
    @SerialName("fecha_vencimiento") val fechaVencimiento: String? = null,
    @SerialName("factura_numero") val facturaNumero: String? = null,
    @SerialName("orden_compra_id") val ordenCompraId: String? = null,
    val notas: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
)

@Serializable
data class CreditoProveedorInsert(
    @SerialName("organization_id") val organizationId: String,
    @SerialName("proveedor_id") val proveedorId: String? = null,
    @SerialName("monto_total") val montoTotal: Double,
    @SerialName("monto_pagado") val montoPagado: Double = 0.0,
    @SerialName("monto_pendiente") val montoPendiente: Double,
    val estado: String = "pendiente",
    @SerialName("fecha_emision") val fechaEmision: String? = null,
    @SerialName("fecha_vencimiento") val fechaVencimiento: String? = null,
    @SerialName("factura_numero") val facturaNumero: String? = null,
    @SerialName("orden_compra_id") val ordenCompraId: String? = null,
    val notas: String? = null,
)

@Serializable
data class PagoProveedor(
    val id: String,
    @SerialName("credito_proveedor_id") val creditoProveedorId: String,
    @SerialName("organization_id") val organizationId: String,
    val monto: Double,
    @SerialName("metodo_pago") val metodoPago: String,
    @SerialName("numero_comprobante") val numeroComprobante: String? = null,
    @SerialName("comprobante_url") val comprobanteUrl: String? = null,
    val notas: String? = null,
    @SerialName("fecha_pago") val fechaPago: String? = null,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class PagoProveedorInsert(
    @SerialName("credito_proveedor_id") val creditoProveedorId: String,
    @SerialName("organization_id") val organizationId: String,
    val monto: Double,
    @SerialName("metodo_pago") val metodoPago: String,
    @SerialName("numero_comprobante") val numeroComprobante: String? = null,
    @SerialName("comprobante_url") val comprobanteUrl: String? = null,
    val notas: String? = null,
    @SerialName("fecha_pago") val fechaPago: String? = null,
    @SerialName("user_id") val userId: String? = null,
)

// ============================================
// ESTADÍSTICAS EGRESOS
// ============================================

data class EstadisticasEgresos(
    val totalGastosVariables: Double = 0.0,
    val totalGastosFijos: Double = 0.0,
    val totalCreditosPendientes: Double = 0.0,
    val totalEgresos: Double = 0.0,
    val cantidadGastosVariables: Int = 0,
    val cantidadGastosFijos: Int = 0,
    val cantidadCreditos: Int = 0,
)
