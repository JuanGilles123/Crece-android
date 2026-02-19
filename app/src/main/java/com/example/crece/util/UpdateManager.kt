package com.example.crece.util

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import com.example.crece.BuildConfig
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

@Serializable
data class UpdateInfo(
    @SerialName("version_code") val versionCode: Int,
    @SerialName("version_name") val versionName: String,
    @SerialName("download_url") val downloadUrl: String,
    @SerialName("release_notes") val releaseNotes: String? = null,
    @SerialName("min_required_version") val minRequiredVersion: Int? = null,
    @SerialName("file_size") val fileSize: Long? = null
)

object UpdateManager {
    private const val TAG = "UpdateManager"
    
    /**
     * Obtiene la URL para verificar actualizaciones.
     * Por defecto usa Supabase REST API con la función get_latest_app_version.
     * Puedes cambiar esto para usar otro servidor.
     */
    private fun getUpdateCheckUrl(): String {
        // Opción 1: Usar Supabase REST API (recomendado - ya configurado)
        return "${BuildConfig.SUPABASE_URL}/rest/v1/rpc/get_latest_app_version"
        
        // Opción 2: Usar Supabase Edge Function (si creas una)
        // return "${BuildConfig.SUPABASE_URL}/functions/v1/check-update"
        
        // Opción 3: Usar servidor propio
        // return "https://tu-servidor.com/api/update/check"
    }

    /**
     * Obtiene la versión actual de la app
     */
    fun getCurrentVersionCode(context: Context): Int {
        return try {
            val packageInfo: PackageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                packageInfo.longVersionCode.toInt()
            } else {
                @Suppress("DEPRECATION")
                packageInfo.versionCode
            }
        } catch (e: Exception) {
            0
        }
    }

    fun getCurrentVersionName(context: Context): String {
        return try {
            val packageInfo: PackageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            packageInfo.versionName ?: "1.0"
        } catch (e: Exception) {
            "1.0"
        }
    }

    /**
     * Verifica si hay una actualización disponible
     */
    suspend fun checkForUpdate(context: Context): UpdateInfo? = withContext(Dispatchers.IO) {
        try {
            val updateUrl = getUpdateCheckUrl()
            val url = URL(updateUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("apikey", BuildConfig.SUPABASE_ANON_KEY)
            connection.setRequestProperty("Authorization", "Bearer ${BuildConfig.SUPABASE_ANON_KEY}")
            connection.setRequestProperty("User-Agent", "Crece+ Android App")
            connection.doOutput = true
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            connection.outputStream.use { it.write("{}".toByteArray()) }

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val inputStream = connection.inputStream
                val reader = BufferedReader(InputStreamReader(inputStream))
                val response = reader.readText()
                reader.close()
                inputStream.close()

                // Supabase RPC devuelve un array, tomar el primer elemento
                val json = Json.parseToJsonElement(response)
                val updateInfoJson = when {
                    json is JsonArray && json.isNotEmpty() -> json[0]
                    json is JsonObject -> json
                    else -> return@withContext null
                }
                
                // Usar Json que ignora campos extra (Supabase puede devolver más columnas)
                val jsonDecoder = Json { ignoreUnknownKeys = true }
                val updateInfo = jsonDecoder.decodeFromString<UpdateInfo>(updateInfoJson.toString())
                val currentVersion = getCurrentVersionCode(context)

                // Verificar si hay una nueva versión disponible
                if (updateInfo.versionCode > currentVersion) {
                    android.util.Log.d(TAG, "Update available: ${updateInfo.versionName} (code: ${updateInfo.versionCode})")
                    return@withContext updateInfo
                } else {
                    android.util.Log.d(TAG, "No update available. Current: $currentVersion, Latest: ${updateInfo.versionCode}")
                }
            } else {
                android.util.Log.w(TAG, "Update check failed with code: $responseCode")
            }
            return@withContext null
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error checking for update", e)
            return@withContext null
        }
    }

    /**
     * Obtiene el tamaño del archivo desde la URL
     */
    suspend fun getFileSize(url: String): Long = withContext(Dispatchers.IO) {
        try {
            val connection = URL(url).openConnection()
            connection.connect()
            val contentLength = connection.contentLengthLong
            connection.getInputStream().close()
            return@withContext if (contentLength > 0) contentLength else 0L
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error getting file size", e)
            return@withContext 0L
        }
    }
}
