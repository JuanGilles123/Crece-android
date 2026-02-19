package com.example.crece.util

import com.example.crece.data.SupabaseClient
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.hours

private const val BUCKET = "productos"
private const val CACHE_EXPIRY_MS = 50 * 60 * 1000L // 50 min, signed URL lasts 1h

private val cacheLock = Any()
private var urlCache: MutableMap<String, Pair<String, Long>>? = null

private fun cache(): MutableMap<String, Pair<String, Long>> {
    return urlCache ?: synchronized(cacheLock) {
        urlCache ?: mutableMapOf<String, Pair<String, Long>>().also { urlCache = it }
    }
}

/**
 * Extrae la ruta relativa al bucket 'productos' desde [imagen].
 * Si ya es http(s), se devuelve tal cual (no es ruta de bucket).
 */
private fun normalizePath(imagen: String): String {
    var path = imagen.trim()
    when {
        path.startsWith("http://") || path.startsWith("https://") -> return path
        path.contains("/storage/v1/object/public/$BUCKET/") ->
            path = path.substringAfter("/storage/v1/object/public/$BUCKET/")
        path.contains("/storage/v1/object/sign/$BUCKET/") ->
            path = path.substringAfter("/storage/v1/object/sign/$BUCKET/").substringBefore("?")
        path.contains("$BUCKET/") -> {
            val idx = path.indexOf("$BUCKET/") + BUCKET.length + 1
            if (idx <= path.length) path = path.substring(idx)
        }
    }
    return path.trim('/')
}

/**
 * Genera URL para mostrar la imagen de un producto.
 * - Si [imagen] es null/vacío → null.
 * - Si es URL http(s) → se devuelve tal cual.
 * - Si es ruta relativa → signed URL (bucket privado) con cache; fallback a publicUrl.
 */
suspend fun fetchProductImageUrl(imagen: String?): String? = withContext(Dispatchers.IO) {
    if (imagen.isNullOrBlank()) return@withContext null
    val t = imagen.trim()
    if (t == "null" || t == "undefined") return@withContext null
    val path = normalizePath(t)
    if (path.isEmpty()) return@withContext null
    if (path.startsWith("http://") || path.startsWith("https://")) return@withContext path

    val now = System.currentTimeMillis()
    val c = cache()
    synchronized(cacheLock) {
        c[path]?.let { (url, expiry) ->
            if (now < expiry) return@withContext url
        }
    }

    val bucket = SupabaseClient.client.storage.from(BUCKET)
    val url = try {
        bucket.createSignedUrl(path, 1.hours)
    } catch (_: Exception) {
        try {
            bucket.publicUrl(path)
        } catch (_: Exception) {
            return@withContext null
        }
    }
    synchronized(cacheLock) {
        c[path] = url to (now + CACHE_EXPIRY_MS)
    }
    return@withContext url
}

/**
 * Sync helper: solo para URLs completas o null.
 * Para rutas de bucket usa [fetchProductImageUrl] (suspend).
 */
fun productImageUrlSync(imagen: String?): String? {
    if (imagen.isNullOrBlank()) return null
    val t = imagen.trim()
    if (t == "null" || t == "undefined") return null
    val path = normalizePath(t)
    if (path.isEmpty()) return null
    return if (path.startsWith("http://") || path.startsWith("https://")) path else null
}
