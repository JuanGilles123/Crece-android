package com.example.crece.data.repository

import android.util.Log
import com.example.crece.data.SupabaseClient
import com.example.crece.data.models.AbonoCredito
import com.example.crece.data.models.AbonoCreditoInsert
import com.example.crece.data.models.Cliente
import com.example.crece.data.models.Credito
import com.example.crece.data.models.EstadisticasCreditos
import com.example.crece.data.models.Venta
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.Calendar

private const val TAG = "Crece.Creditos"

object CreditosRepository {
    private val client get() = SupabaseClient.client

    suspend fun fetchCreditos(organizationId: String, estado: String? = null): List<Credito> = withContext(Dispatchers.IO) {
        try {
            var query = client.from("creditos").select(
                Columns.list(
                    "id", "organization_id", "cliente_id", "venta_id",
                    "monto_total", "monto_pagado", "monto_pendiente",
                    "estado", "fecha_vencimiento", "notas",
                    "created_at", "updated_at"
                )
            ) {
                filter { eq("organization_id", organizationId) }
                if (estado != null && estado != "todos") {
                    filter { eq("estado", estado) }
                }
                order(column = "created_at", order = Order.DESCENDING)
            }

            val creditosData = query.decodeList<Credito>()

            // Cargar clientes y ventas por separado
            val clienteIds = creditosData.mapNotNull { it.clienteId }.distinct()
            val ventaIds = creditosData.mapNotNull { it.ventaId }.distinct()

            val clientesMap = if (clienteIds.isNotEmpty()) {
                val clientes = clienteIds.flatMap { id ->
                    try {
                        client.from("clientes").select() {
                            filter { eq("id", id) }
                        }.decodeList<Cliente>()
                    } catch (e: Exception) {
                        emptyList()
                    }
                }
                clientes.associateBy { it.id }
            } else {
                emptyMap()
            }

            val ventasMap = if (ventaIds.isNotEmpty()) {
                val ventas = ventaIds.flatMap { id ->
                    try {
                        client.from("ventas").select(
                            Columns.list("id", "numero_venta", "total", "created_at", "items")
                        ) {
                            filter { eq("id", id) }
                        }.decodeList<Venta>()
                    } catch (e: Exception) {
                        emptyList()
                    }
                }
                ventas.associateBy { it.id }
            } else {
                emptyMap()
            }

            val creditos = creditosData.map { credito ->
                credito.copy(
                    cliente = credito.clienteId?.let { clientesMap[it] },
                    venta = credito.ventaId?.let { ventasMap[it] }
                )
            }

            Log.d(TAG, "fetchCreditos ok org=$organizationId count=${creditos.size}")
            return@withContext creditos
        } catch (e: Exception) {
            Log.e(TAG, "fetchCreditos error org=$organizationId", e)
            return@withContext emptyList()
        }
    }

    suspend fun fetchEstadisticas(organizationId: String): EstadisticasCreditos? = withContext(Dispatchers.IO) {
        try {
            val creditos = client.from("creditos").select(
                Columns.list("monto_total", "monto_pagado", "monto_pendiente", "estado", "fecha_vencimiento")
            ) {
                filter { eq("organization_id", organizationId) }
            }.decodeList<Credito>()

            val hoy = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            val totalPendiente = creditos
                .filter { it.estado != "pagado" && it.estado != "cancelado" }
                .sumOf { it.montoPendiente }

            val totalPagado = creditos
                .filter { it.estado == "pagado" }
                .sumOf { it.montoTotal }

            val vencidos = creditos.filter { credito ->
                if (credito.fechaVencimiento == null) return@filter false
                val fechaVenc = try {
                    java.time.LocalDate.parse(credito.fechaVencimiento)
                } catch (e: Exception) {
                    return@filter false
                }
                val hoyDate = java.time.LocalDate.now()
                fechaVenc < hoyDate && credito.estado != "pagado" && credito.estado != "cancelado"
            }

            val totalVencido = vencidos.sumOf { it.montoPendiente }

            val stats = EstadisticasCreditos(
                totalCreditos = creditos.size,
                totalPendiente = totalPendiente,
                totalPagado = totalPagado,
                creditosVencidos = vencidos.size,
                totalVencido = totalVencido
            )

            Log.d(TAG, "fetchEstadisticas ok org=$organizationId")
            return@withContext stats
        } catch (e: Exception) {
            Log.e(TAG, "fetchEstadisticas error org=$organizationId", e)
            return@withContext null
        }
    }

    suspend fun insertAbono(abono: AbonoCreditoInsert): Result<AbonoCredito> = withContext(Dispatchers.IO) {
        runCatching {
            val abonoData = client.from("pagos_creditos").insert(abono).decodeSingle<AbonoCredito>()
            
            // Actualizar el crédito después de insertar el abono
            val creditoActual = client.from("creditos").select() {
                filter { eq("id", abono.creditoId) }
            }.decodeSingle<Credito>()

            val nuevoMontoPagado = creditoActual.montoPagado + abono.monto
            val nuevoMontoPendiente = (creditoActual.montoTotal - nuevoMontoPagado).coerceAtLeast(0.0)
            val nuevoEstado = when {
                nuevoMontoPendiente <= 0.0 -> "pagado"
                nuevoMontoPagado > 0.0 -> "parcial"
                else -> "pendiente"
            }

            client.from("creditos").update(buildJsonObject {
                put("monto_pagado", nuevoMontoPagado)
                put("monto_pendiente", nuevoMontoPendiente)
                put("estado", nuevoEstado)
            }) {
                filter { eq("id", abono.creditoId) }
            }

            Log.d(TAG, "insertAbono ok credito=${abono.creditoId}")
            abonoData
        }.onFailure { e ->
            Log.e(TAG, "insertAbono error credito=${abono.creditoId}", e)
        }
    }

    suspend fun fetchAbonos(creditoId: String): List<AbonoCredito> = withContext(Dispatchers.IO) {
        try {
            val abonos = client.from("pagos_creditos").select() {
                filter { eq("credito_id", creditoId) }
                order(column = "created_at", order = Order.DESCENDING)
            }.decodeList<AbonoCredito>()
            
            Log.d(TAG, "fetchAbonos ok credito=$creditoId count=${abonos.size}")
            return@withContext abonos
        } catch (e: Exception) {
            Log.e(TAG, "fetchAbonos error credito=$creditoId", e)
            return@withContext emptyList()
        }
    }

    suspend fun deleteAbono(abonoId: String, creditoId: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            // Obtener el abono antes de eliminarlo
            val abono = client.from("pagos_creditos").select() {
                filter { eq("id", abonoId) }
            }.decodeSingle<AbonoCredito>()

            // Eliminar el abono
            client.from("pagos_creditos").delete {
                filter { eq("id", abonoId) }
            }

            // Recalcular montos del crédito
            val abonosRestantes = fetchAbonos(creditoId)
            val creditoActual = client.from("creditos").select() {
                filter { eq("id", creditoId) }
            }.decodeSingle<Credito>()

            val nuevoMontoPagado = abonosRestantes.sumOf { it.monto }
            val nuevoMontoPendiente = (creditoActual.montoTotal - nuevoMontoPagado).coerceAtLeast(0.0)
            val nuevoEstado = when {
                nuevoMontoPendiente <= 0.0 -> "pagado"
                nuevoMontoPagado > 0.0 -> "parcial"
                else -> "pendiente"
            }

            client.from("creditos").update(buildJsonObject {
                put("monto_pagado", nuevoMontoPagado)
                put("monto_pendiente", nuevoMontoPendiente)
                put("estado", nuevoEstado)
            }) {
                filter { eq("id", creditoId) }
            }

            Log.d(TAG, "deleteAbono ok abono=$abonoId")
            Unit
        }.onFailure { e ->
            Log.e(TAG, "deleteAbono error abono=$abonoId", e)
        }
    }
}
