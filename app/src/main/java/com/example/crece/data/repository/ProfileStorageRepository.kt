package com.example.crece.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.example.crece.data.SupabaseClient
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

private const val TAG = "Crece.ProfileStorage"
private const val BUCKET_NAME = "avatars"

object ProfileStorageRepository {
    private val client get() = SupabaseClient.client

    /**
     * Sube una imagen de perfil al bucket 'avatars' de Supabase Storage.
     * La imagen se comprime a JPEG 80% y se redimensiona a max 512px.
     * Retorna la URL pública de la imagen o null si falla.
     */
    suspend fun uploadAvatar(
        context: Context,
        uri: Uri,
        userId: String
    ): String? = withContext(Dispatchers.IO) {
        try {
            // Leer y comprimir la imagen
            val bytes = compressImage(context, uri) ?: return@withContext null

            val fileName = "avatar_$userId.jpg"
            val bucket = client.storage.from(BUCKET_NAME)

            // Intentar eliminar la anterior (ignorar error si no existe)
            try { bucket.delete(fileName) } catch (_: Exception) {}

            // Subir la nueva
            bucket.upload(fileName, bytes) { upsert = true }

            // Construir URL pública
            val url = "${com.example.crece.BuildConfig.SUPABASE_URL}/storage/v1/object/public/$BUCKET_NAME/$fileName"
            Log.d(TAG, "uploadAvatar ok: $url")
            url
        } catch (e: Exception) {
            Log.e(TAG, "uploadAvatar error: ${e.message}", e)
            null
        }
    }

    /**
     * Lee la imagen desde Uri, la redimensiona a max 512px y comprime a JPEG 80%.
     */
    private fun compressImage(context: Context, uri: Uri): ByteArray? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val original = BitmapFactory.decodeStream(inputStream)
            inputStream.close()

            if (original == null) return null

            // Redimensionar a max 512px manteniendo aspect ratio
            val maxSize = 512
            val (newW, newH) = if (original.width > original.height) {
                if (original.width > maxSize) {
                    val ratio = maxSize.toFloat() / original.width
                    Pair(maxSize, (original.height * ratio).toInt())
                } else Pair(original.width, original.height)
            } else {
                if (original.height > maxSize) {
                    val ratio = maxSize.toFloat() / original.height
                    Pair((original.width * ratio).toInt(), maxSize)
                } else Pair(original.width, original.height)
            }

            val scaled = Bitmap.createScaledBitmap(original, newW, newH, true)
            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 80, baos)

            if (scaled != original) scaled.recycle()
            original.recycle()

            baos.toByteArray()
        } catch (e: Exception) {
            Log.e(TAG, "compressImage error: ${e.message}", e)
            null
        }
    }
}
