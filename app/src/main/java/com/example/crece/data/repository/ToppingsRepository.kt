package com.example.crece.data.repository

import android.util.Log
import com.example.crece.data.SupabaseClient
import com.example.crece.data.models.Topping
import com.example.crece.data.models.ToppingInsert
import com.example.crece.data.models.ToppingUpdate
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ToppingsRepository {
    private val client get() = SupabaseClient.client

    suspend fun fetchToppings(organizationId: String): List<Topping> = withContext(Dispatchers.IO) {
        try {
            client.from("toppings").select() {
                filter {
                    eq("organization_id", organizationId)
                    eq("activo", true)
                }
                order(column = "categoria", order = Order.ASCENDING)
                order(column = "nombre", order = Order.ASCENDING)
            }.decodeList<Topping>()
        } catch (e: Exception) {
            Log.e("Crece.Toppings", "fetchToppings: ${e.message}", e)
            emptyList()
        }
    }

    suspend fun insertTopping(data: ToppingInsert): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            client.from("toppings").insert(data)
            Log.d("Crece.Toppings", "insertTopping ok")
            Unit
        }.onFailure { e ->
            Log.e("Crece.Toppings", "insertTopping: ${e.message}", e)
        }
    }

    suspend fun updateTopping(id: String, data: ToppingUpdate): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val map = buildMap<String, Any?> {
                data.nombre?.let { put("nombre", it) }
                data.precio?.let { put("precio", it) }
                data.precioCompra?.let { put("precio_compra", it) }
                data.stock?.let { put("stock", it) }
                data.imagenUrl?.let { put("imagen_url", it) }
                data.tipo?.let { put("tipo", it) }
                data.categoria?.let { put("categoria", it) }
            }
            if (map.isNotEmpty()) {
                client.from("toppings").update(map) { filter { eq("id", id) } }
            }
            Log.d("Crece.Toppings", "updateTopping ok")
            Unit
        }.onFailure { e ->
            Log.e("Crece.Toppings", "updateTopping: ${e.message}", e)
        }
    }

    suspend fun deleteTopping(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            client.from("toppings").delete { filter { eq("id", id) } }
            Log.d("Crece.Toppings", "deleteTopping ok")
            Unit
        }.onFailure { e ->
            Log.e("Crece.Toppings", "deleteTopping: ${e.message}", e)
        }
    }

    suspend fun uploadToppingImage(organizationId: String, bytes: ByteArray): String? = withContext(Dispatchers.IO) {
        try {
            val path = "toppings/$organizationId/${System.currentTimeMillis()}.jpg"
            client.storage.from("productos").upload(path, bytes)
            path
        } catch (e: Exception) {
            Log.e("Crece.Toppings", "uploadToppingImage: ${e.message}", e)
            null
        }
    }
}
