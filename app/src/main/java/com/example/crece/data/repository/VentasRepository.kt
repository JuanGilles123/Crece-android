package com.example.crece.data.repository

import android.util.Log
import com.example.crece.data.SupabaseClient
import com.example.crece.data.models.Venta
import com.example.crece.data.models.VentaInsert
import com.example.crece.data.models.VentaIdRow
import com.example.crece.data.models.VentaResumenRow
import com.example.crece.data.models.VentaItemUpdateDto
import com.example.crece.data.models.VentaUpdateDto
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import com.example.crece.util.localDateFromIso
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

private const val TAG = "Crece.Ventas"

data class VentasResumen(
    val ventasHoy: Double,
    val ventasMes: Double,
    val cantidadVentasHoy: Int,
)

object VentasRepository {
    private val client get() = SupabaseClient.client

    /**
     * Fetch solo columnas necesarias para resumen; evita decode con items/metodo_pago.
     * organization_id, created_at >= 30 días, limit 1000.
     */
    private suspend fun fetchVentasResumenRaw(
        organizationId: String,
        limit: Int = 1000,
        historyDays: Int? = 30
    ): List<VentaResumenRow> = withContext(Dispatchers.IO) {
        try {
            val cal = Calendar.getInstance()
            if (historyDays != null) cal.add(Calendar.DAY_OF_MONTH, -historyDays)
            val fromDate = if (historyDays != null) {
                "%04d-%02d-%02d".format(
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH) + 1,
                    cal.get(Calendar.DAY_OF_MONTH)
                )
            } else null

            val list = client.from("ventas").select(Columns.list("id", "total", "created_at", "organization_id")) {
                filter { eq("organization_id", organizationId) }
                if (fromDate != null) filter { gte("created_at", fromDate) }
                order(column = "created_at", order = Order.DESCENDING)
                limit(count = limit.toLong())
            }.decodeList<VentaResumenRow>()
            Log.d(TAG, "fetchVentas ok org=$organizationId count=${list.size}")
            return@withContext list
        } catch (e: Exception) {
            Log.e(TAG, "fetchVentas error org=$organizationId msg=${e.message}", e)
            return@withContext emptyList()
        }
    }

    suspend fun fetchVentasResumen(organizationId: String): VentasResumen = withContext(Dispatchers.IO) {
        val list = fetchVentasResumenRaw(organizationId, limit = 1000, historyDays = 30)
        val cal = Calendar.getInstance()
        val hoy = "%04d-%02d-%02d".format(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
        val inicioMes = "%04d-%02d-01".format(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
        val ventasHoyList = list.filter { localDateFromIso(it.createdAt) == hoy }
        val ventasMesList = list.filter { it.createdAt != null && it.createdAt >= inicioMes }
        VentasResumen(
            ventasHoy = ventasHoyList.sumOf { it.total },
            ventasMes = ventasMesList.sumOf { it.total },
            cantidadVentasHoy = ventasHoyList.size
        )
    }

    suspend fun fetchVentas(organizationId: String, limit: Int = 1000, historyDays: Int? = 30): List<Venta> =
        withContext(Dispatchers.IO) {
            try {
                val cal = Calendar.getInstance()
                if (historyDays != null) cal.add(Calendar.DAY_OF_MONTH, -historyDays)
                val fromDate = if (historyDays != null) {
                    "%04d-%02d-%02d".format(
                        cal.get(Calendar.YEAR),
                        cal.get(Calendar.MONTH) + 1,
                        cal.get(Calendar.DAY_OF_MONTH)
                    )
                } else null
                client.from("ventas").select() {
                    filter { eq("organization_id", organizationId) }
                    if (fromDate != null) filter { gte("created_at", fromDate) }
                    order(column = "created_at", order = Order.DESCENDING)
                    limit(count = limit.toLong())
                }.decodeList<Venta>()
            } catch (e: Exception) {
                Log.e(TAG, "fetchVentas error org=$organizationId msg=${e.message}", e)
                emptyList()
            }
        }

    suspend fun fetchVentasHoy(organizationId: String): List<Venta> = withContext(Dispatchers.IO) {
        val list = fetchVentas(organizationId, 1000, 30)
        val cal = Calendar.getInstance()
        val hoy = "%04d-%02d-%02d".format(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
        list.filter { localDateFromIso(it.createdAt) == hoy }
    }

    suspend fun fetchVentasMes(organizationId: String): List<Venta> = withContext(Dispatchers.IO) {
        val list = fetchVentas(organizationId, 1000, 30)
        val cal = Calendar.getInstance()
        val inicioMes = "%04d-%02d-01".format(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
        list.filter { it.createdAt != null && it.createdAt >= inicioMes }
    }

    /**
     * Inserta una venta en Supabase igual que la web: .insert([data]).select().
     * Retorna el id de la venta creada o null si falló.
     */
    suspend fun insertVentaAndReturnId(data: VentaInsert): String? = withContext(Dispatchers.IO) {
        try {
            val list = client.from("ventas").insert(data) {
                select()
            }.decodeList<VentaIdRow>()
            val inserted = list.firstOrNull()
            Log.d(TAG, "insertVenta ok id=${inserted?.id}")
            inserted?.id
        } catch (e: Exception) {
            Log.e(TAG, "insertVentaAndReturnId error: ${e.message}", e)
            null
        }
    }

    /**
     * Inserta una venta en Supabase. Retorna true si tuvo éxito.
     */
    suspend fun insertVenta(data: VentaInsert): Boolean = withContext(Dispatchers.IO) {
        try {
            client.from("ventas").insert(data)
            Log.d(TAG, "insertVenta ok")
            true
        } catch (e: Exception) {
            Log.e(TAG, "insertVenta error: ${e.message}", e)
            false
        }
    }

    /**
     * Actualiza una venta (items, total). Usado para devoluciones y cambios.
     * items en formato compatible con la web (id, nombre, precio_venta, qty).
     */
    suspend fun updateVenta(ventaId: String, items: List<VentaItemUpdateDto>, total: Double): Boolean =
        withContext(Dispatchers.IO) {
            try {
                client.from("ventas").update(VentaUpdateDto(items = items, total = total)) {
                    filter { eq("id", ventaId) }
                }
                Log.d(TAG, "updateVenta ok id=$ventaId")
                true
            } catch (e: Exception) {
                Log.e(TAG, "updateVenta error: ${e.message}", e)
                false
            }
        }
}
