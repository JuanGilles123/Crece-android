package com.example.crece.data.repository

import android.util.Log
import com.example.crece.data.SupabaseClient
import com.example.crece.data.models.Venta
import com.example.crece.data.models.DetallesPagoMixtoResponse
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
private const val TAG = "Crece.CierreCaja"

data class CierreCajaData(
    val ventasHoy: List<Venta>,
    val ventasCreditoHoy: List<Venta>,
    val cotizacionesHoy: List<Venta>,
    val desgloseSistema: DesgloseMetodos,
    val totalSistema: Double,
    val montoInicialApertura: Double,
    val yaCerrado: Boolean,
)

data class DesgloseMetodos(
    val efectivo: Double,
    val transferencias: Double,
    val tarjeta: Double,
    val mixto: Double,
)

@Serializable
data class CierreCajaInsert(
    @SerialName("organization_id") val organizationId: String,
    @SerialName("user_id") val userId: String,
    val fecha: String,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("sistema_efectivo") val sistemaEfectivo: Double,
    @SerialName("sistema_transferencias") val sistemaTransferencias: Double,
    @SerialName("sistema_tarjeta") val sistemaTarjeta: Double,
    @SerialName("sistema_otros") val sistemaOtros: Double = 0.0,
    @SerialName("total_sistema") val totalSistema: Double,
    @SerialName("real_efectivo") val realEfectivo: Double,
    @SerialName("real_transferencias") val realTransferencias: Double,
    @SerialName("real_tarjeta") val realTarjeta: Double,
    @SerialName("real_otros") val realOtros: Double = 0.0,
    @SerialName("total_real") val totalReal: Double,
    val diferencia: Double?,
    @SerialName("cantidad_ventas") val cantidadVentas: Int,
)

object CierreCajaRepository {
    private val client get() = SupabaseClient.client

    suspend fun fetchCierreCajaData(organizationId: String): CierreCajaData = withContext(Dispatchers.IO) {
        var montoInicial = 0.0
        var desdeAt: String? = null
        var aperturaActiva: AperturaRow? = null

        var hayAperturaActiva = false
        try {
            val aperturasAbiertas = client.from("aperturas_caja").select() {
                filter { eq("organization_id", organizationId) }
                filter { eq("estado", "abierta") }
                order(column = "created_at", order = Order.DESCENDING)
                limit(10)
            }.decodeList<AperturaRow>()
            aperturaActiva = aperturasAbiertas.firstOrNull { it.cierreId == null }
            hayAperturaActiva = aperturaActiva != null
            montoInicial = aperturaActiva?.montoInicial ?: 0.0
            desdeAt = aperturaActiva?.createdAt
        } catch (e: Exception) {
            Log.w(TAG, "aperturas_caja: ${e.message}")
        }

        if (!hayAperturaActiva) {
            return@withContext CierreCajaData(
                ventasHoy = emptyList(),
                ventasCreditoHoy = emptyList(),
                cotizacionesHoy = emptyList(),
                desgloseSistema = DesgloseMetodos(0.0, 0.0, 0.0, 0.0),
                totalSistema = 0.0,
                montoInicialApertura = 0.0,
                yaCerrado = true
            )
        }

        // Solo ventas desde que se abrió la caja. No usamos inicioHoy ni último cierre.
        desdeAt = aperturaActiva?.createdAt
        if (desdeAt.isNullOrBlank()) {
            return@withContext CierreCajaData(
                ventasHoy = emptyList(),
                ventasCreditoHoy = emptyList(),
                cotizacionesHoy = emptyList(),
                desgloseSistema = DesgloseMetodos(0.0, 0.0, 0.0, 0.0),
                totalSistema = 0.0,
                montoInicialApertura = montoInicial,
                yaCerrado = false
            )
        }

        val ventasRaw = client.from("ventas").select() {
            filter { eq("organization_id", organizationId) }
            filter { gt("created_at", desdeAt!!) }
            filter { neq("metodo_pago", "COTIZACION") }
            order(column = "created_at", order = Order.DESCENDING)
        }.decodeList<Venta>()

        val ventasReales = ventasRaw.filter { v ->
            val metodo = (v.metodoPago ?: "").uppercase()
            val esCred = v.esCredito == true || metodo == "CREDITO"
            metodo != "COTIZACION" && metodo != "CREDITO" && !esCred
        }
        val ventasCredito = ventasRaw.filter { v ->
            val metodo = (v.metodoPago ?: "").uppercase()
            v.esCredito == true || metodo == "CREDITO"
        }

        var desglosePagosCredito = DesgloseMetodos(0.0, 0.0, 0.0, 0.0)
        var totalPagosCredito = 0.0
        try {
            var pagosQuery = client.from("pagos_creditos").select() {
                filter { eq("organization_id", organizationId) }
                filter { gt("created_at", desdeAt!!) }
                order(column = "created_at", order = Order.DESCENDING)
            }
            val pagos = pagosQuery.decodeList<PagoCreditoRow>()
            totalPagosCredito = pagos.sumOf { it.monto ?: 0.0 }
            pagos.forEach { p ->
                val m = (p.metodoPago ?: "").lowercase()
                val monto = p.monto ?: 0.0
                when (m) {
                    "efectivo" -> desglosePagosCredito = desglosePagosCredito.copy(efectivo = desglosePagosCredito.efectivo + monto)
                    "transferencia", "nequi" -> desglosePagosCredito = desglosePagosCredito.copy(transferencias = desglosePagosCredito.transferencias + monto)
                    "tarjeta" -> desglosePagosCredito = desglosePagosCredito.copy(tarjeta = desglosePagosCredito.tarjeta + monto)
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "pagos_creditos: ${e.message}")
        }

        val desgloseVentas = calcularDesgloseVentas(ventasReales)
        val desgloseFinal = DesgloseMetodos(
            efectivo = desgloseVentas.efectivo + desglosePagosCredito.efectivo,
            transferencias = desgloseVentas.transferencias + desglosePagosCredito.transferencias,
            tarjeta = desgloseVentas.tarjeta + desglosePagosCredito.tarjeta,
            mixto = desgloseVentas.mixto
        )
        val totalSistema = ventasReales.sumOf { it.total } + totalPagosCredito

        var cotizaciones = emptyList<Venta>()
        try {
            var cotQuery = client.from("ventas").select() {
                filter { eq("organization_id", organizationId) }
                filter { eq("metodo_pago", "COTIZACION") }
                filter { gt("created_at", desdeAt!!) }
                order(column = "created_at", order = Order.DESCENDING)
            }
            cotizaciones = cotQuery.decodeList<Venta>()
        } catch (_: Exception) {}

        // yaCerrado = NO hay apertura activa. Si hay apertura abierta, podemos hacer cierre.
        // Alineado con la web: con apertura activa siempre se puede hacer cierre.
        CierreCajaData(
            ventasHoy = ventasReales,
            ventasCreditoHoy = ventasCredito,
            cotizacionesHoy = cotizaciones,
            desgloseSistema = desgloseFinal,
            totalSistema = totalSistema,
            montoInicialApertura = montoInicial,
            yaCerrado = !hayAperturaActiva
        )
    }

    private fun calcularDesgloseVentas(ventas: List<Venta>): DesgloseMetodos {
        var e = 0.0
        var t = 0.0
        var tar = 0.0
        var m = 0.0
        ventas.forEach { v ->
            val det = v.detallesPagoMixto
            if (det != null && (det.monto1 != null || det.monto2 != null)) {
                val metodo1 = (det.metodo1 ?: "").lowercase()
                val m1 = det.monto1 ?: 0.0
                when (metodo1) {
                    "efectivo" -> e += m1
                    "transferencia", "nequi" -> t += m1
                    "tarjeta" -> tar += m1
                    else -> m += m1
                }
                val metodo2 = (det.metodo2 ?: "").lowercase()
                val m2 = det.monto2 ?: 0.0
                when (metodo2) {
                    "efectivo" -> e += m2
                    "transferencia", "nequi" -> t += m2
                    "tarjeta" -> tar += m2
                    else -> m += m2
                }
            } else {
                val metodo = (v.metodoPago ?: "").lowercase()
                val total = v.total
                when (metodo) {
                    "efectivo" -> e += total
                    "transferencia", "nequi" -> t += total
                    "tarjeta" -> tar += total
                    else -> m += total
                }
            }
        }
        return DesgloseMetodos(e, t, tar, m)
    }

    suspend fun insertCierreCaja(data: CierreCajaInsert): String? = withContext(Dispatchers.IO) {
        try {
            client.from("cierres_caja").insert(data)
            val list = client.from("cierres_caja").select(Columns.list("id")) {
                filter { eq("organization_id", data.organizationId) }
                order(column = "created_at", order = Order.DESCENDING)
                limit(1)
            }.decodeList<CierreIdResponse>()
            list.firstOrNull()?.id
        } catch (e: Exception) {
            Log.e(TAG, "insertCierreCaja: ${e.message}", e)
            null
        }
    }

    suspend fun cerrarApertura(aperturaId: String, cierreId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            client.from("aperturas_caja").update(mapOf(
                "cierre_id" to cierreId,
                "estado" to "cerrada"
            )) {
                filter { eq("id", aperturaId) }
            }
            true
        } catch (e: Exception) {
            Log.w(TAG, "cerrarApertura: ${e.message}")
            false
        }
    }

    suspend fun fetchAperturaActivaId(organizationId: String): String? = withContext(Dispatchers.IO) {
        try {
            val list = client.from("aperturas_caja").select() {
                filter { eq("organization_id", organizationId) }
                filter { eq("estado", "abierta") }
                order(column = "created_at", order = Order.DESCENDING)
                limit(10)
            }.decodeList<AperturaRow>()
            list.firstOrNull { it.cierreId == null }?.id
        } catch (_: Exception) {
            null
        }
    }

    suspend fun crearApertura(organizationId: String, userId: String, montoInicial: Double): Boolean = withContext(Dispatchers.IO) {
        try {
            val existente = client.from("aperturas_caja").select(Columns.list("cierre_id")) {
                filter { eq("organization_id", organizationId) }
                order(column = "created_at", order = Order.DESCENDING)
                limit(5)
            }.decodeList<AperturaConCierre>()
            if (existente.any { it.cierreId == null }) {
                Log.w(TAG, "crearApertura: ya existe apertura activa")
                return@withContext false
            }
            val data = AperturaInsert(
                organizationId = organizationId,
                userId = userId,
                montoInicial = montoInicial,
                estado = "abierta"
            )
            client.from("aperturas_caja").insert(data)
            Log.d(TAG, "crearApertura: ok org=$organizationId monto=$montoInicial")
            true
        } catch (e: Exception) {
            Log.e(TAG, "crearApertura: ${e.message}", e)
            false
        }
    }

    suspend fun fetchHistorialCierres(organizationId: String, limit: Int = 200): List<CierreCajaHistorialRow> = withContext(Dispatchers.IO) {
        try {
            client.from("cierres_caja").select() {
                filter { eq("organization_id", organizationId) }
                order(column = "created_at", order = Order.DESCENDING)
                limit(count = limit.toLong())
            }.decodeList<CierreCajaHistorialRow>()
        } catch (e: Exception) {
            Log.w(TAG, "fetchHistorialCierres: ${e.message}")
            emptyList()
        }
    }
}

@Serializable
private data class AperturaRow(
    val id: String? = null,
    @SerialName("monto_inicial") val montoInicial: Double? = null,
    @SerialName("cierre_id") val cierreId: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
private data class AperturaInsert(
    @SerialName("organization_id") val organizationId: String,
    @SerialName("user_id") val userId: String,
    @SerialName("monto_inicial") val montoInicial: Double,
    val estado: String = "abierta"
)

@Serializable
private data class AperturaConCierre(@SerialName("cierre_id") val cierreId: String? = null)

@Serializable
private data class CierreRowConFecha(
    @SerialName("created_at") val createdAt: String? = null,
    val fecha: String? = null,
)

@Serializable
private data class PagoCreditoRow(
    @SerialName("metodo_pago") val metodoPago: String? = null,
    val monto: Double? = null,
)

@Serializable
private data class CierreIdResponse(val id: String)

@Serializable
private data class CierreCreatedAt(@SerialName("created_at") val createdAt: String? = null)

@Serializable
data class CierreCajaHistorialRow(
    val id: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("total_sistema") val totalSistema: Double? = null,
    @SerialName("total_real") val totalReal: Double? = null,
    val diferencia: Double? = null,
    @SerialName("cantidad_ventas") val cantidadVentas: Int? = null,
    @SerialName("sistema_efectivo") val sistemaEfectivo: Double? = null,
    @SerialName("real_efectivo") val realEfectivo: Double? = null,
    @SerialName("sistema_transferencias") val sistemaTransferencias: Double? = null,
    @SerialName("real_transferencias") val realTransferencias: Double? = null,
    @SerialName("sistema_tarjeta") val sistemaTarjeta: Double? = null,
    @SerialName("real_tarjeta") val realTarjeta: Double? = null,
)