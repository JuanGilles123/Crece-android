package com.example.crece.data.repository

import android.util.Log
import com.example.crece.data.SupabaseClient
import com.example.crece.data.models.Producto
import com.example.crece.data.models.ProductoInsert
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ProductosRepository {
    private val client get() = SupabaseClient.client

    suspend fun fetchProducto(productoId: String): Producto? = withContext(Dispatchers.IO) {
        try {
            client.from("productos").select() {
                filter { eq("id", productoId) }
            }.decodeList<Producto>().firstOrNull()
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchProductos(organizationId: String, limit: Int = 200): List<Producto> = withContext(Dispatchers.IO) {
        try {
            client.from("productos").select() {
                filter { eq("organization_id", organizationId) }
                limit(count = limit.toLong())
            }.decodeList<Producto>()
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun countProductos(organizationId: String): Int = withContext(Dispatchers.IO) {
        try {
            fetchProductos(organizationId).size
        } catch (_: Exception) {
            0
        }
    }

    suspend fun countBajoStock(organizationId: String, umbral: Double = 10.0): Int = withContext(Dispatchers.IO) {
        try {
            client.from("productos").select() {
                filter {
                    eq("organization_id", organizationId)
                    lt("stock", umbral)
                }
            }.decodeList<Producto>().size
        } catch (_: Exception) {
            0
        }
    }

    /**
     * Actualiza el stock de un producto. Retorna true si tuvo éxito.
     */
    suspend fun uploadProductImage(organizationId: String, bytes: ByteArray): String? = withContext(Dispatchers.IO) {
        try {
            val path = "$organizationId/${System.currentTimeMillis()}.jpg"
            client.storage.from("productos").upload(path, bytes)
            path
        } catch (e: Exception) {
            Log.e("Crece.Productos", "uploadProductImage: ${e.message}", e)
            null
        }
    }

    suspend fun insertProducto(data: ProductoInsert): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            client.from("productos").insert(data)
            Log.d("Crece.Productos", "insertProducto ok")
            Unit
        }.onFailure { e ->
            Log.e("Crece.Productos", "insertProducto: ${e.message}", e)
        }
    }

    suspend fun updateStock(productoId: String, nuevoStock: Double): Boolean = withContext(Dispatchers.IO) {
        try {
            client.from("productos").update(mapOf("stock" to nuevoStock)) {
                filter { eq("id", productoId) }
            }
            true
        } catch (e: Exception) {
            android.util.Log.e("Crece.Productos", "updateStock error: ${e.message}", e)
            false
        }
    }
}
