package com.example.crece.data.repository

import android.util.Log
import com.example.crece.data.SupabaseClient
import com.example.crece.data.models.*
import com.example.crece.util.localDateFromIso
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.Calendar

private const val TAG = "Crece.Egresos"

@Serializable
private data class GastoVariableRow(
    val monto: Double,
    val fecha: String? = null,
)

@Serializable
private data class GastoFijoRow(
    val monto: Double,
    val frecuencia: String? = null,
)

@Serializable
private data class CreditoProveedorRow(
    @SerialName("monto_pendiente") val montoPendiente: Double,
    val estado: String? = null,
)

object EgresosRepository {
    private val client get() = SupabaseClient.client

    // ============================================
    // PROVEEDORES
    // ============================================

    suspend fun fetchProveedores(organizationId: String, soloActivos: Boolean = true): List<Proveedor> = withContext(Dispatchers.IO) {
        try {
            val list = client.from("proveedores").select() {
                filter {
                    eq("organization_id", organizationId)
                    if (soloActivos) eq("activo", true)
                }
                order(column = "nombre", order = Order.ASCENDING)
            }.decodeList<Proveedor>()
            Log.d(TAG, "fetchProveedores ok count=${list.size}")
            list
        } catch (e: Exception) {
            Log.e(TAG, "fetchProveedores error", e)
            emptyList()
        }
    }

    suspend fun crearProveedor(proveedor: ProveedorInsert): Proveedor? = withContext(Dispatchers.IO) {
        try {
            val result = client.from("proveedores").insert(proveedor) { select() }.decodeSingle<Proveedor>()
            Log.d(TAG, "crearProveedor ok id=${result.id}")
            result
        } catch (e: Exception) {
            Log.e(TAG, "crearProveedor error", e)
            null
        }
    }

    suspend fun actualizarProveedor(id: String, updates: Map<String, Any?>): Boolean = withContext(Dispatchers.IO) {
        try {
            client.from("proveedores").update(updates) { filter { eq("id", id) } }
            Log.d(TAG, "actualizarProveedor ok id=$id")
            true
        } catch (e: Exception) {
            Log.e(TAG, "actualizarProveedor error", e)
            false
        }
    }

    suspend fun eliminarProveedor(id: String): Boolean = withContext(Dispatchers.IO) {
        try {
            client.from("proveedores").delete { filter { eq("id", id) } }
            Log.d(TAG, "eliminarProveedor ok id=$id")
            true
        } catch (e: Exception) {
            Log.e(TAG, "eliminarProveedor error", e)
            false
        }
    }

    // ============================================
    // GASTOS FIJOS
    // ============================================

    suspend fun fetchGastosFijos(organizationId: String, soloActivos: Boolean = true): List<GastoFijo> = withContext(Dispatchers.IO) {
        try {
            val list = client.from("gastos_fijos").select() {
                filter {
                    eq("organization_id", organizationId)
                    if (soloActivos) eq("activo", true)
                }
                order(column = "nombre", order = Order.ASCENDING)
            }.decodeList<GastoFijo>()
            Log.d(TAG, "fetchGastosFijos ok count=${list.size}")
            list
        } catch (e: Exception) {
            Log.e(TAG, "fetchGastosFijos error", e)
            emptyList()
        }
    }

    suspend fun crearGastoFijo(gasto: GastoFijoInsert): GastoFijo? = withContext(Dispatchers.IO) {
        try {
            val result = client.from("gastos_fijos").insert(gasto) { select() }.decodeSingle<GastoFijo>()
            Log.d(TAG, "crearGastoFijo ok id=${result.id}")
            result
        } catch (e: Exception) {
            Log.e(TAG, "crearGastoFijo error", e)
            null
        }
    }

    suspend fun actualizarGastoFijo(id: String, updates: Map<String, Any?>): Boolean = withContext(Dispatchers.IO) {
        try {
            client.from("gastos_fijos").update(updates) { filter { eq("id", id) } }
            Log.d(TAG, "actualizarGastoFijo ok id=$id")
            true
        } catch (e: Exception) {
            Log.e(TAG, "actualizarGastoFijo error", e)
            false
        }
    }

    suspend fun eliminarGastoFijo(id: String): Boolean = withContext(Dispatchers.IO) {
        try {
            client.from("gastos_fijos").delete { filter { eq("id", id) } }
            Log.d(TAG, "eliminarGastoFijo ok id=$id")
            true
        } catch (e: Exception) {
            Log.e(TAG, "eliminarGastoFijo error", e)
            false
        }
    }

    // ============================================
    // GASTOS VARIABLES
    // ============================================

    suspend fun fetchGastosVariables(
        organizationId: String,
        fechaDesde: String? = null,
        fechaHasta: String? = null
    ): List<GastoVariable> = withContext(Dispatchers.IO) {
        try {
            val list = client.from("gastos_variables").select() {
                filter {
                    eq("organization_id", organizationId)
                    if (fechaDesde != null) gte("fecha", fechaDesde)
                    if (fechaHasta != null) lte("fecha", fechaHasta)
                }
                order(column = "fecha", order = Order.DESCENDING)
            }.decodeList<GastoVariable>()
            Log.d(TAG, "fetchGastosVariables ok count=${list.size}")
            list
        } catch (e: Exception) {
            Log.e(TAG, "fetchGastosVariables error", e)
            emptyList()
        }
    }

    suspend fun crearGastoVariable(gasto: GastoVariableInsert): GastoVariable? = withContext(Dispatchers.IO) {
        try {
            val result = client.from("gastos_variables").insert(gasto) { select() }.decodeSingle<GastoVariable>()
            Log.d(TAG, "crearGastoVariable ok id=${result.id}")
            result
        } catch (e: Exception) {
            Log.e(TAG, "crearGastoVariable error", e)
            null
        }
    }

    suspend fun actualizarGastoVariable(id: String, updates: Map<String, Any?>): Boolean = withContext(Dispatchers.IO) {
        try {
            client.from("gastos_variables").update(updates) { filter { eq("id", id) } }
            Log.d(TAG, "actualizarGastoVariable ok id=$id")
            true
        } catch (e: Exception) {
            Log.e(TAG, "actualizarGastoVariable error", e)
            false
        }
    }

    suspend fun eliminarGastoVariable(id: String): Boolean = withContext(Dispatchers.IO) {
        try {
            client.from("gastos_variables").delete { filter { eq("id", id) } }
            Log.d(TAG, "eliminarGastoVariable ok id=$id")
            true
        } catch (e: Exception) {
            Log.e(TAG, "eliminarGastoVariable error", e)
            false
        }
    }

    // ============================================
    // ÓRDENES DE COMPRA
    // ============================================

    suspend fun fetchOrdenesCompra(organizationId: String, estado: String? = null): List<OrdenCompraCompleta> = withContext(Dispatchers.IO) {
        try {
            val list = client.from("ordenes_compra").select() {
                filter {
                    eq("organization_id", organizationId)
                    if (estado != null) eq("estado", estado)
                }
                order(column = "created_at", order = Order.DESCENDING)
                limit(count = 500)
            }.decodeList<OrdenCompraCompleta>()
            Log.d(TAG, "fetchOrdenesCompra ok count=${list.size}")
            list
        } catch (e: Exception) {
            Log.e(TAG, "fetchOrdenesCompra error", e)
            emptyList()
        }
    }

    suspend fun crearOrdenCompra(orden: OrdenCompraInsert): OrdenCompraCompleta? = withContext(Dispatchers.IO) {
        try {
            val result = client.from("ordenes_compra").insert(orden) { select() }.decodeSingle<OrdenCompraCompleta>()
            Log.d(TAG, "crearOrdenCompra ok id=${result.id}")
            result
        } catch (e: Exception) {
            Log.e(TAG, "crearOrdenCompra error", e)
            null
        }
    }

    suspend fun actualizarOrdenCompra(id: String, updates: Map<String, Any?>): Boolean = withContext(Dispatchers.IO) {
        try {
            client.from("ordenes_compra").update(updates) { filter { eq("id", id) } }
            Log.d(TAG, "actualizarOrdenCompra ok id=$id")
            true
        } catch (e: Exception) {
            Log.e(TAG, "actualizarOrdenCompra error", e)
            false
        }
    }

    suspend fun eliminarOrdenCompra(id: String): Boolean = withContext(Dispatchers.IO) {
        try {
            client.from("ordenes_compra").delete { filter { eq("id", id) } }
            Log.d(TAG, "eliminarOrdenCompra ok id=$id")
            true
        } catch (e: Exception) {
            Log.e(TAG, "eliminarOrdenCompra error", e)
            false
        }
    }

    // ============================================
    // CRÉDITOS PROVEEDORES
    // ============================================

    suspend fun fetchCreditosProveedores(organizationId: String, estado: String? = null): List<CreditoProveedor> = withContext(Dispatchers.IO) {
        try {
            val list = client.from("creditos_proveedores").select() {
                filter {
                    eq("organization_id", organizationId)
                    if (estado != null) eq("estado", estado)
                }
                order(column = "created_at", order = Order.DESCENDING)
            }.decodeList<CreditoProveedor>()
            Log.d(TAG, "fetchCreditosProveedores ok count=${list.size}")
            list
        } catch (e: Exception) {
            Log.e(TAG, "fetchCreditosProveedores error", e)
            emptyList()
        }
    }

    suspend fun crearCreditoProveedor(credito: CreditoProveedorInsert): CreditoProveedor? = withContext(Dispatchers.IO) {
        try {
            val result = client.from("creditos_proveedores").insert(credito) { select() }.decodeSingle<CreditoProveedor>()
            Log.d(TAG, "crearCreditoProveedor ok id=${result.id}")
            result
        } catch (e: Exception) {
            Log.e(TAG, "crearCreditoProveedor error", e)
            null
        }
    }

    suspend fun actualizarCreditoProveedor(id: String, updates: Map<String, Any?>): Boolean = withContext(Dispatchers.IO) {
        try {
            client.from("creditos_proveedores").update(updates) { filter { eq("id", id) } }
            Log.d(TAG, "actualizarCreditoProveedor ok id=$id")
            true
        } catch (e: Exception) {
            Log.e(TAG, "actualizarCreditoProveedor error", e)
            false
        }
    }

    // ============================================
    // PAGOS PROVEEDORES
    // ============================================

    suspend fun fetchPagosProveedor(creditoId: String): List<PagoProveedor> = withContext(Dispatchers.IO) {
        try {
            val list = client.from("pagos_proveedores").select() {
                filter { eq("credito_proveedor_id", creditoId) }
                order(column = "fecha_pago", order = Order.DESCENDING)
            }.decodeList<PagoProveedor>()
            Log.d(TAG, "fetchPagosProveedor ok count=${list.size}")
            list
        } catch (e: Exception) {
            Log.e(TAG, "fetchPagosProveedor error", e)
            emptyList()
        }
    }

    suspend fun crearPagoProveedor(pago: PagoProveedorInsert): PagoProveedor? = withContext(Dispatchers.IO) {
        try {
            val result = client.from("pagos_proveedores").insert(pago) { select() }.decodeSingle<PagoProveedor>()
            Log.d(TAG, "crearPagoProveedor ok id=${result.id}")
            result
        } catch (e: Exception) {
            Log.e(TAG, "crearPagoProveedor error", e)
            null
        }
    }

    suspend fun eliminarPagoProveedor(id: String): Boolean = withContext(Dispatchers.IO) {
        try {
            client.from("pagos_proveedores").delete { filter { eq("id", id) } }
            Log.d(TAG, "eliminarPagoProveedor ok id=$id")
            true
        } catch (e: Exception) {
            Log.e(TAG, "eliminarPagoProveedor error", e)
            false
        }
    }

    // ============================================
    // ESTADÍSTICAS (misma lógica que useEstadisticasEgresos web)
    // ============================================

    suspend fun fetchEstadisticas(organizationId: String): EstadisticasEgresos = withContext(Dispatchers.IO) {
        try {
            val cal = Calendar.getInstance()
            val y = cal.get(Calendar.YEAR)
            val m = cal.get(Calendar.MONTH) + 1
            val inicio = "%04d-%02d-01".format(y, m)
            val fin = "%04d-%02d-%02d".format(y, m, cal.getActualMaximum(Calendar.DAY_OF_MONTH))

            // Gastos variables del mes
            val vars = client.from("gastos_variables").select(Columns.list("monto", "fecha")) {
                filter {
                    eq("organization_id", organizationId)
                    gte("fecha", inicio)
                    lte("fecha", fin)
                }
            }.decodeList<GastoVariableRow>()
            val totalVar = vars.sumOf { it.monto }

            // Gastos fijos activos (proyección mensual)
            val fijos = client.from("gastos_fijos").select(Columns.list("monto", "frecuencia")) {
                filter {
                    eq("organization_id", organizationId)
                    eq("activo", true)
                }
            }.decodeList<GastoFijoRow>()
            val totalFijos = fijos.sumOf { g ->
                val monto = g.monto
                when (g.frecuencia) {
                    "diario" -> monto * 30
                    "semanal" -> monto * 4.33
                    "quincenal" -> monto * 2
                    "mensual", null -> monto
                    "bimestral" -> monto * 0.5
                    "trimestral" -> monto / 3
                    "semestral" -> monto / 6
                    "anual" -> monto / 12
                    else -> monto
                }
            }

            // Créditos pendientes con proveedores
            val creditos = client.from("creditos_proveedores")
                .select(Columns.list("monto_pendiente", "estado")) {
                    filter {
                        eq("organization_id", organizationId)
                        isIn("estado", listOf("pendiente", "parcial", "vencido"))
                    }
                }.decodeList<CreditoProveedorRow>()
            val totalCreditos = creditos.sumOf { it.montoPendiente }

            val stats = EstadisticasEgresos(
                totalGastosVariables = totalVar,
                totalGastosFijos = totalFijos,
                totalCreditosPendientes = totalCreditos,
                totalEgresos = totalVar + totalFijos,
                cantidadGastosVariables = vars.size,
                cantidadGastosFijos = fijos.size,
                cantidadCreditos = creditos.size,
            )
            Log.d(TAG, "fetchEstadisticas ok total=${stats.totalEgresos}")
            stats
        } catch (e: Exception) {
            Log.e(TAG, "fetchEstadisticas error", e)
            EstadisticasEgresos()
        }
    }

    /** Egresos hoy = gastos variables de hoy */
    suspend fun egresosHoy(organizationId: String): Double = withContext(Dispatchers.IO) {
        try {
            val cal = Calendar.getInstance()
            val hoy = "%04d-%02d-%02d".format(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
            val vars = client.from("gastos_variables").select(Columns.list("monto", "fecha")) {
                filter {
                    eq("organization_id", organizationId)
                    eq("fecha", hoy)
                }
            }.decodeList<GastoVariableRow>()
            val total = vars.sumOf { it.monto }
            Log.d(TAG, "egresosHoy org=$organizationId total=$total")
            total
        } catch (e: Exception) {
            Log.e(TAG, "egresosHoy error", e)
            0.0
        }
    }

    /** Egresos del mes = gastos_variables del mes + proyección gastos_fijos. Igual que useEstadisticasEgresos web. */
    suspend fun egresosMes(organizationId: String): Double = withContext(Dispatchers.IO) {
        try {
            val stats = fetchEstadisticas(organizationId)
            stats.totalEgresos
        } catch (e: Exception) {
            Log.e(TAG, "egresosMes error", e)
            0.0
        }
    }
}
