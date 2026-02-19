package com.example.crece.util

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.crece.data.repository.CreditosRepository
import com.example.crece.data.repository.EgresosRepository
import com.example.crece.data.repository.PedidosRepository
import com.example.crece.data.repository.ProductosRepository
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.TimeUnit

private const val TAG = "Crece.NotifWorker"
private const val PREFS_NAME = "crece_notif_prefs"
private const val KEY_ORG_ID = "notification_org_id"
private const val KEY_LAST_STOCK_HASH = "last_stock_hash"
private const val KEY_LAST_CREDITOS_HASH = "last_creditos_hash"
private const val KEY_LAST_PEDIDOS_HASH = "last_pedidos_hash"

/**
 * Worker que chequea periódicamente stock y créditos y envía notificaciones
 * del sistema cuando hay alertas nuevas.
 */
class NotificationCheckWorker(
    private val context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val orgId = prefs.getString(KEY_ORG_ID, null) ?: return Result.success()

        try {
            checkStockAlerts(orgId, prefs)
            checkCreditosAlerts(orgId, prefs)
            checkProveedoresAlerts(orgId)
            checkPedidosAlerts(orgId, prefs)
        } catch (e: Exception) {
            Log.e(TAG, "Error en chequeo de notificaciones", e)
        }

        return Result.success()
    }

    private suspend fun checkStockAlerts(orgId: String, prefs: SharedPreferences) {
        val productos = ProductosRepository.fetchProductos(orgId)
        val sinStock = productos.filter { it.tipo != "servicio" && (it.stock ?: 0.0) <= 0 }
        val stockBajo = productos.filter {
            it.tipo != "servicio" && (it.stock ?: 0.0) > 0 && (it.stock ?: 0.0) <= 10
        }

        val currentHash = "${sinStock.size}-${stockBajo.size}"
        val lastHash = prefs.getString(KEY_LAST_STOCK_HASH, "")

        if (currentHash != lastHash) {
            prefs.edit().putString(KEY_LAST_STOCK_HASH, currentHash).apply()

            if (sinStock.isNotEmpty()) {
                val nombres = sinStock.take(3).joinToString(", ") { it.nombre }
                val extra = if (sinStock.size > 3) " y ${sinStock.size - 3} más" else ""
                NotificationHelper.showNotification(
                    context = context,
                    id = 100,
                    title = "⚠️ ${sinStock.size} productos sin stock",
                    text = "$nombres$extra"
                )
            }

            if (stockBajo.isNotEmpty()) {
                val nombres = stockBajo.take(3).joinToString(", ") { it.nombre }
                val extra = if (stockBajo.size > 3) " y ${stockBajo.size - 3} más" else ""
                NotificationHelper.showNotification(
                    context = context,
                    id = 101,
                    title = "📦 ${stockBajo.size} productos con stock bajo",
                    text = "$nombres$extra"
                )
            }
        }
    }

    private suspend fun checkCreditosAlerts(orgId: String, prefs: SharedPreferences) {
        val vencidos = CreditosRepository.fetchCreditos(orgId, "vencido")

        val currentHash = "${vencidos.size}"
        val lastHash = prefs.getString(KEY_LAST_CREDITOS_HASH, "")

        if (currentHash != lastHash) {
            prefs.edit().putString(KEY_LAST_CREDITOS_HASH, currentHash).apply()

            if (vencidos.isNotEmpty()) {
                val nombres = vencidos.take(3).joinToString(", ") { it.cliente?.nombre ?: "Cliente" }
                val extra = if (vencidos.size > 3) " y ${vencidos.size - 3} más" else ""
                NotificationHelper.showNotification(
                    context = context,
                    id = 102,
                    title = "💳 ${vencidos.size} créditos vencidos",
                    text = "$nombres$extra"
                )
            }
        }
    }

    private suspend fun checkProveedoresAlerts(orgId: String) {
        val creditos = EgresosRepository.fetchCreditosProveedores(orgId)
        val ahora = System.currentTimeMillis()
        val dosDias = 2 * 24 * 60 * 60 * 1000L
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        val alertas = creditos.filter { cp ->
            if (cp.montoPendiente <= 0) return@filter false
            if (cp.estado.lowercase() == "vencido") return@filter true
            val fv = cp.fechaVencimiento ?: return@filter false
            try {
                val fecha = sdf.parse(fv.take(10))
                fecha != null && fecha.time <= ahora + dosDias
            } catch (_: Exception) { false }
        }

        if (alertas.isNotEmpty()) {
            NotificationHelper.showNotification(
                context = context,
                id = 103,
                title = "🏭 ${alertas.size} créditos de proveedores por vencer",
                text = "Tienes créditos de proveedores que requieren atención"
            )
        }
    }

    private suspend fun checkPedidosAlerts(orgId: String, prefs: SharedPreferences) {
        val pedidos = PedidosRepository.fetchPedidos(orgId)
        val pendientes = pedidos.filter { p ->
            (p.estado == "pendiente" || p.estado == "listo" || p.estado == "en_preparacion") &&
            p.ventaId == null && p.items.isNotEmpty()
        }

        val currentHash = "${pendientes.size}"
        val lastHash = prefs.getString(KEY_LAST_PEDIDOS_HASH, "")

        if (currentHash != lastHash) {
            prefs.edit().putString(KEY_LAST_PEDIDOS_HASH, currentHash).apply()

            if (pendientes.isNotEmpty()) {
                val listos = pendientes.count { it.estado == "listo" }
                val enPrep = pendientes.count { it.estado == "en_preparacion" }
                val pend = pendientes.count { it.estado == "pendiente" }
                val detalles = buildList {
                    if (listos > 0) add("$listos listo(s)")
                    if (enPrep > 0) add("$enPrep en preparación")
                    if (pend > 0) add("$pend pendiente(s)")
                }.joinToString(" • ")
                NotificationHelper.showNotification(
                    context = context,
                    id = 104,
                    title = "🍽️ ${pendientes.size} pedido(s) por cobrar",
                    text = detalles
                )
            }
        }
    }

    companion object {
        private const val WORK_NAME = "crece_notification_check"

        /**
         * Programa el chequeo periódico (cada 2 horas).
         * Llama esto desde DashboardScaffold cuando el usuario inicia sesión.
         */
        fun schedule(context: Context, orgId: String) {
            // Guardar orgId para el worker
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_ORG_ID, orgId)
                .apply()

            val request = PeriodicWorkRequestBuilder<NotificationCheckWorker>(
                2, TimeUnit.HOURS,
                30, TimeUnit.MINUTES // flex interval
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )

            Log.d(TAG, "Chequeo de notificaciones programado para org=$orgId")
        }

        /**
         * Cancela el chequeo periódico (al cerrar sesión).
         */
        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
            Log.d(TAG, "Chequeo de notificaciones cancelado")
        }
    }
}
