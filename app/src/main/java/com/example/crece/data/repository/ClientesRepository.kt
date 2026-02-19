package com.example.crece.data.repository

import android.util.Log
import com.example.crece.data.SupabaseClient
import com.example.crece.data.models.Cliente
import com.example.crece.data.models.ClienteInsert
import com.example.crece.data.models.ClienteUpdate
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

private const val TAG = "Crece.Clientes"

object ClientesRepository {
    private val client get() = SupabaseClient.client

    suspend fun fetchClientes(organizationId: String): Result<List<Cliente>> = withContext(Dispatchers.IO) {
        runCatching {
            val list = client.from("clientes").select() {
                filter { eq("organization_id", organizationId) }
                filter { eq("activo", true) }
                order(column = "nombre", order = Order.ASCENDING)
            }.decodeList<Cliente>()
            Log.d(TAG, "fetchClientes ok: ${list.size}")
            list
        }.onFailure { e -> Log.e(TAG, "fetchClientes: ${e.message}", e) }
    }

    suspend fun insertCliente(data: ClienteInsert): Result<Cliente> = withContext(Dispatchers.IO) {
        runCatching {
            val inserted = client.from("clientes").insert(data) {
                select()
            }.decodeSingle<Cliente>()
            Log.d(TAG, "insertCliente ok: ${inserted.id}")
            inserted
        }.onFailure { e -> Log.e(TAG, "insertCliente: ${e.message}", e) }
    }

    suspend fun updateCliente(id: String, data: ClienteUpdate): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val map = buildJsonObject {
                data.nombre?.let { put("nombre", it) }
                data.documento?.let { put("documento", it) }
                data.telefono?.let { put("telefono", it) }
                data.email?.let { put("email", it) }
                data.direccion?.let { put("direccion", it) }
                data.notas?.let { put("notas", it) }
                data.activo?.let { put("activo", it) }
            }
            if (map.keys.isNotEmpty()) {
                client.from("clientes").update(map) {
                    filter { eq("id", id) }
                }
            }
            Log.d(TAG, "updateCliente ok")
            Unit
        }.onFailure { e -> Log.e(TAG, "updateCliente: ${e.message}", e) }
    }

    suspend fun deleteCliente(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            client.from("clientes").update(buildJsonObject { put("activo", false) }) {
                filter { eq("id", id) }
            }
            Log.d(TAG, "deleteCliente ok")
            Unit
        }.onFailure { e -> Log.e(TAG, "deleteCliente: ${e.message}", e) }
    }
}
