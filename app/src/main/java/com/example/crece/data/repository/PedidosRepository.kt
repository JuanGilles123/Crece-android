package com.example.crece.data.repository

import android.util.Log
import com.example.crece.data.SupabaseClient
import com.example.crece.data.models.Mesa
import com.example.crece.data.models.Pedido
import com.example.crece.data.models.PedidoInsert
import com.example.crece.data.models.PedidoItem
import com.example.crece.data.models.PedidoItemInsert
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

private const val TAG = "Crece.Pedidos"

object PedidosRepository {
    private val client get() = SupabaseClient.client

    suspend fun fetchPedidos(organizationId: String, estado: String? = null): List<Pedido> = withContext(Dispatchers.IO) {
        try {
            val pedidosData = client.from("pedidos").select(
                Columns.list(
                    "id", "organization_id", "mesa_id", "numero_pedido", "estado",
                    "total", "notas", "mesero_id", "chef_id", "tipo_pedido",
                    "cliente_nombre", "cliente_telefono", "direccion_entrega",
                    "costo_envio", "hora_estimada", "numero_personas", "prioridad",
                    "pago_inmediato", "venta_id", "completado_at", "created_at", "updated_at"
                )
            ) {
                filter { eq("organization_id", organizationId) }
                if (estado != null) {
                    filter { eq("estado", estado) }
                }
                order(column = "created_at", order = Order.DESCENDING)
            }.decodeList<Pedido>()

            // Cargar mesas en batch (una sola query)
            val mesaIds = pedidosData.mapNotNull { it.mesaId }.distinct()
            val mesasMap = if (mesaIds.isNotEmpty()) {
                try {
                    val mesas = client.from("mesas").select() {
                        filter { isIn("id", mesaIds) }
                    }.decodeList<Mesa>()
                    mesas.associateBy { it.id }
                } catch (e: Exception) {
                    Log.w(TAG, "Error cargando mesas batch", e)
                    emptyMap()
                }
            } else {
                emptyMap()
            }

            // Cargar items en batch (una sola query)
            val pedidoIds = pedidosData.map { it.id }
            val itemsMap = if (pedidoIds.isNotEmpty()) {
                try {
                    val items = client.from("pedido_items").select(
                        Columns.list(
                            "id", "pedido_id", "producto_id", "cantidad",
                            "precio_unitario", "precio_total", "toppings",
                            "variaciones_seleccionadas", "notas_item", "created_at"
                        )
                    ) {
                        filter { isIn("pedido_id", pedidoIds) }
                    }.decodeList<PedidoItem>()

                    // Cargar productos en batch (una sola query)
                    val productoIds = items.map { it.productoId }.distinct()
                    val productosMap = if (productoIds.isNotEmpty()) {
                        try {
                            val productos = client.from("productos").select() {
                                filter { isIn("id", productoIds) }
                            }.decodeList<com.example.crece.data.models.Producto>()
                            productos.associateBy { it.id }
                        } catch (e: Exception) {
                            Log.w(TAG, "Error cargando productos batch", e)
                            emptyMap()
                        }
                    } else {
                        emptyMap()
                    }

                    // Asociar productos a items y agrupar por pedido
                    items.map { item ->
                        item.copy(producto = productosMap[item.productoId])
                    }.groupBy { it.pedidoId }
                } catch (e: Exception) {
                    Log.w(TAG, "Error cargando items batch", e)
                    emptyMap()
                }
            } else {
                emptyMap()
            }

            val pedidos = pedidosData.map { pedido ->
                pedido.copy(
                    mesa = pedido.mesaId?.let { mesasMap[it] },
                    items = itemsMap[pedido.id] ?: emptyList()
                )
            }

            Log.d(TAG, "fetchPedidos ok org=$organizationId count=${pedidos.size}")
            return@withContext pedidos
        } catch (e: Exception) {
            Log.e(TAG, "fetchPedidos error org=$organizationId", e)
            return@withContext emptyList()
        }
    }

    suspend fun fetchMesas(organizationId: String): List<Mesa> = withContext(Dispatchers.IO) {
        try {
            val mesas = client.from("mesas").select() {
                filter { eq("organization_id", organizationId) }
                filter { eq("activa", true) }
                order(column = "numero", order = Order.ASCENDING)
            }.decodeList<Mesa>()
            
            Log.d(TAG, "fetchMesas ok org=$organizationId count=${mesas.size}")
            return@withContext mesas
        } catch (e: Exception) {
            Log.e(TAG, "fetchMesas error org=$organizationId", e)
            return@withContext emptyList()
        }
    }

    suspend fun insertPedido(pedido: PedidoInsert, items: List<PedidoItemInsert>): Result<Pedido> = withContext(Dispatchers.IO) {
        runCatching {
            // Generar número de pedido único con retry en caso de duplicado
            var nuevoNumero: String
            var intentos = 0
            val maxIntentos = 10
            
            do {
                val ultimoPedido = try {
                    client.from("pedidos").select(Columns.list("numero_pedido")) {
                        filter { eq("organization_id", pedido.organizationId) }
                        order(column = "created_at", order = Order.DESCENDING)
                        limit(count = 1)
                    }.decodeList<Pedido>().firstOrNull()
                } catch (e: Exception) {
                    Log.w(TAG, "Error al obtener último pedido", e)
                    null
                }

                nuevoNumero = if (ultimoPedido?.numeroPedido != null) {
                    val ultimoNum = ultimoPedido.numeroPedido.replace("PED-", "").toIntOrNull() ?: 0
                    "PED-${String.format("%03d", ultimoNum + 1 + intentos)}"
                } else {
                    "PED-${String.format("%03d", 1 + intentos)}"
                }
                
                // Verificar si el número ya existe
                val existeNumero = try {
                    val pedidoExistente = client.from("pedidos").select(Columns.list("id")) {
                        filter { eq("organization_id", pedido.organizationId) }
                        filter { eq("numero_pedido", nuevoNumero) }
                        limit(count = 1)
                    }.decodeList<Pedido>()
                    pedidoExistente.isNotEmpty()
                } catch (e: Exception) {
                    false
                }
                
                if (!existeNumero) {
                    break
                }
                
                intentos++
                Log.w(TAG, "Número de pedido $nuevoNumero ya existe, intentando siguiente...")
            } while (intentos < maxIntentos)
            
            if (intentos >= maxIntentos) {
                throw Exception("No se pudo generar un número de pedido único después de $maxIntentos intentos")
            }

            val pedidoConNumero = pedido.copy(numeroPedido = nuevoNumero)

            // Crear pedido
            val pedidoCreado = try {
                client.from("pedidos").insert(pedidoConNumero).decodeSingle<Pedido>()
            } catch (e: Exception) {
                // Si aún falla por duplicado, intentar con timestamp
                if (e.message?.contains("duplicate") == true || e.message?.contains("unique constraint") == true) {
                    Log.w(TAG, "Error de duplicado, generando número con timestamp")
                    val timestamp = System.currentTimeMillis().toString().takeLast(6)
                    val numeroConTimestamp = "PED-${timestamp}"
                    val pedidoConTimestamp = pedido.copy(numeroPedido = numeroConTimestamp)
                    client.from("pedidos").insert(pedidoConTimestamp).decodeSingle<Pedido>()
                } else {
                    throw e
                }
            }

            // Crear items del pedido
            val itemsConPedidoId = items.map { it.copy(pedidoId = pedidoCreado.id) }
            
            // Convertir items a JsonObject para insertar
            val itemsData = itemsConPedidoId.map { item ->
                buildJsonObject {
                    put("pedido_id", item.pedidoId)
                    put("producto_id", item.productoId)
                    put("cantidad", item.cantidad)
                    put("precio_unitario", item.precioUnitario)
                    put("precio_total", item.precioTotal)
                    item.toppings?.let {
                        put("toppings", kotlinx.serialization.json.JsonArray(it))
                    }
                    item.variacionesSeleccionadas?.let {
                        put("variaciones_seleccionadas", it)
                    }
                    item.notasItem?.let { put("notas_item", it) }
                }
            }

            client.from("pedido_items").insert(itemsData)

            // Actualizar estado de mesa si hay mesa seleccionada
            pedido.mesaId?.let { mesaId ->
                try {
                    client.from("mesas").update(buildJsonObject {
                        put("estado", "ocupada")
                    }) {
                        filter { eq("id", mesaId) }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "No se pudo actualizar estado de mesa", e)
                }
            }

            Log.d(TAG, "insertPedido ok pedido=${pedidoCreado.id}")
            pedidoCreado.copy(items = itemsConPedidoId.map { 
                PedidoItem(
                    id = "",
                    pedidoId = it.pedidoId,
                    productoId = it.productoId,
                    cantidad = it.cantidad,
                    precioUnitario = it.precioUnitario,
                    precioTotal = it.precioTotal,
                    toppings = it.toppings,
                    variacionesSeleccionadas = it.variacionesSeleccionadas,
                    notasItem = it.notasItem,
                    createdAt = null,
                    producto = null
                )
            })
        }.onFailure { e ->
            Log.e(TAG, "insertPedido error", e)
        }
    }

    suspend fun updatePedido(
        pedidoId: String,
        estado: String? = null,
        chefId: String? = null,
        notas: String? = null,
        ventaId: String? = null
    ): Result<Pedido> = withContext(Dispatchers.IO) {
        runCatching {
            val updateData = buildJsonObject {
                estado?.let { put("estado", it) }
                chefId?.let { put("chef_id", it) }
                notas?.let { put("notas", it) }
                ventaId?.let { put("venta_id", it) }
                if (estado == "completado") {
                    put("completado_at", java.time.LocalDateTime.now().toString())
                }
            }

            val pedidoActualizado = client.from("pedidos").update(updateData) {
                filter { eq("id", pedidoId) }
            }.decodeSingle<Pedido>()

            // Si se completó y tiene mesa, liberar la mesa
            if (estado == "completado") {
                val pedido = client.from("pedidos").select(Columns.list("mesa_id")) {
                    filter { eq("id", pedidoId) }
                }.decodeSingle<Pedido>()
                
                pedido.mesaId?.let { mesaId ->
                    try {
                        client.from("mesas").update(buildJsonObject {
                            put("estado", "disponible")
                        }) {
                            filter { eq("id", mesaId) }
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "No se pudo liberar mesa", e)
                    }
                }
            }

            Log.d(TAG, "updatePedido ok pedido=$pedidoId")
            pedidoActualizado
        }.onFailure { e ->
            Log.e(TAG, "updatePedido error pedido=$pedidoId", e)
        }
    }

    suspend fun deletePedido(pedidoId: String, mesaId: String?): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            client.from("pedidos").delete {
                filter { eq("id", pedidoId) }
            }

            // Liberar mesa si existe
            mesaId?.let {
                try {
                    client.from("mesas").update(buildJsonObject {
                        put("estado", "disponible")
                    }) {
                        filter { eq("id", it) }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "No se pudo liberar mesa", e)
                }
            }

            Log.d(TAG, "deletePedido ok pedido=$pedidoId")
            Unit
        }.onFailure { e ->
            Log.e(TAG, "deletePedido error pedido=$pedidoId", e)
        }
    }

    suspend fun insertMesa(mesa: com.example.crece.data.models.MesaInsert): Result<Mesa> = withContext(Dispatchers.IO) {
        runCatching {
            // Solo enviar columnas que existen en la tabla base de mesas
            val insertData = buildJsonObject {
                put("organization_id", mesa.organizationId)
                put("numero", mesa.numero)
                put("capacidad", mesa.capacidad)
                put("estado", mesa.estado)
                put("activa", mesa.activa)
            }
            val mesaCreada = client.from("mesas").insert(insertData).decodeSingle<Mesa>()
            Log.d(TAG, "insertMesa ok mesa=${mesaCreada.id}")
            mesaCreada
        }.onFailure { e ->
            Log.e(TAG, "insertMesa error", e)
        }
    }

    suspend fun updateMesa(mesaId: String, numero: String? = null, capacidad: Int? = null, estado: String? = null, activa: Boolean? = null, tipoElemento: String? = null, formaMesa: String? = null, posicionX: Double? = null, posicionY: Double? = null): Result<Mesa> = withContext(Dispatchers.IO) {
        runCatching {
            // Solo incluir columnas que existen en la tabla base de mesas (numero, capacidad, estado, activa).
            // Las columnas forma_mesa, tipo_elemento, posicion_x, posicion_y requieren ejecutar
            // ADD_MESAS_POSICION_FORMA.sql en Supabase.
            val updateData = buildJsonObject {
                numero?.let { put("numero", it) }
                capacidad?.let { put("capacidad", it) }
                estado?.let { put("estado", it) }
                activa?.let { put("activa", it) }
            }

            val mesaActualizada = client.from("mesas").update(updateData) {
                filter { eq("id", mesaId) }
                select(Columns.list("id", "organization_id", "numero", "capacidad", "estado", "activa", "created_at", "updated_at"))
            }.decodeSingle<Mesa>()

            Log.d(TAG, "updateMesa ok mesa=$mesaId")
            mesaActualizada
        }.onFailure { e ->
            Log.e(TAG, "updateMesa error mesa=$mesaId", e)
        }
    }

    suspend fun deleteMesa(mesaId: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            client.from("mesas").delete {
                filter { eq("id", mesaId) }
            }
            Log.d(TAG, "deleteMesa ok mesa=$mesaId")
            Unit
        }.onFailure { e ->
            Log.e(TAG, "deleteMesa error mesa=$mesaId", e)
        }
    }
}
