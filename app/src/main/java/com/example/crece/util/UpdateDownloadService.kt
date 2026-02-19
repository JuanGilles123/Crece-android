package com.example.crece.util

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.util.Log
import androidx.core.content.FileProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

data class DownloadProgress(
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val downloadSpeed: Float = 0f,
    val timeRemaining: Long = 0L,
    val status: DownloadStatus = DownloadStatus.IDLE,
    val downloadId: Long? = null
)

enum class DownloadStatus {
    IDLE, DOWNLOADING, PAUSED, COMPLETED, FAILED, CANCELLED
}

object UpdateDownloadService {

    private const val TAG = "UpdateDownloadService"

    private val _downloadProgress = MutableStateFlow(DownloadProgress())
    val downloadProgress: StateFlow<DownloadProgress> = _downloadProgress.asStateFlow()

    private var downloadManager: DownloadManager? = null
    private var downloadReceiver: BroadcastReceiver? = null
    private var downloadId: Long? = null
    private var speedSamples = mutableListOf<Float>()
    private var lastPollTime: Long = 0L
    private var lastPollBytes: Long = 0L
    private var pollingHandler: android.os.Handler? = null
    private var pollingRunnable: Runnable? = null
    private var savedFileName: String? = null
    private var appContext: Context? = null

    /**
     * Inicia la descarga del APK usando DownloadManager
     */
    fun startDownload(context: Context, downloadUrl: String, fileName: String = "crece-update.apk"): Long? {
        try {
            reset()
            savedFileName = fileName
            appContext = context.applicationContext

            downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
            if (downloadManager == null) {
                Log.e(TAG, "DownloadManager no disponible")
                _downloadProgress.value = DownloadProgress(status = DownloadStatus.FAILED)
                return null
            }

            val downloadDir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "updates")
            if (!downloadDir.exists()) downloadDir.mkdirs()
            val targetFile = File(downloadDir, fileName)
            if (targetFile.exists()) targetFile.delete()

            Log.d(TAG, "Descargando desde: $downloadUrl -> ${targetFile.absolutePath}")

            val request = DownloadManager.Request(Uri.parse(downloadUrl)).apply {
                setTitle("Actualizando Crece+")
                setDescription("Descargando nueva versión...")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE)
                setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, "updates/$fileName")
                setAllowedOverMetered(true)
                setAllowedOverRoaming(true)
                setMimeType("application/vnd.android.package-archive")
            }

            downloadId = downloadManager?.enqueue(request)
            Log.d(TAG, "Enqueued con id=$downloadId")

            if (downloadId == null || downloadId == 0L) {
                _downloadProgress.value = DownloadProgress(status = DownloadStatus.FAILED)
                return null
            }

            lastPollTime = System.currentTimeMillis()
            lastPollBytes = 0L
            speedSamples.clear()

            _downloadProgress.value = DownloadProgress(
                status = DownloadStatus.DOWNLOADING,
                downloadId = downloadId
            )

            registerDownloadReceiver(context)
            startProgressPolling()

            return downloadId
        } catch (e: Exception) {
            Log.e(TAG, "Error iniciando descarga", e)
            _downloadProgress.value = DownloadProgress(status = DownloadStatus.FAILED)
            return null
        }
    }

    /**
     * Registra BroadcastReceiver para detectar fin de descarga.
     * Compatible con Android 14+ (RECEIVER_NOT_EXPORTED flag).
     */
    private fun registerDownloadReceiver(context: Context) {
        safeUnregisterReceiver(context)

        downloadReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                val id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1)
                if (id != downloadId) return
                Log.d(TAG, "Receiver: descarga $id terminó")
                handleDownloadComplete(ctx, id)
            }
        }

        val filter = IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(downloadReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(downloadReceiver, filter)
        }
    }

    /**
     * Maneja la finalización de la descarga
     */
    private fun handleDownloadComplete(context: Context, id: Long) {
        val manager = downloadManager ?: return
        var cursor: Cursor? = null
        try {
            cursor = manager.query(DownloadManager.Query().setFilterById(id))
            if (cursor != null && cursor.moveToFirst()) {
                val statusCol = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                val totalCol = cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                val status = cursor.getInt(statusCol)
                val total = cursor.getLong(totalCol)

                when (status) {
                    DownloadManager.STATUS_SUCCESSFUL -> {
                        Log.d(TAG, "Descarga exitosa: $total bytes")
                        stopProgressPolling()
                        _downloadProgress.value = DownloadProgress(
                            downloadedBytes = total,
                            totalBytes = total,
                            status = DownloadStatus.COMPLETED,
                            downloadId = downloadId
                        )
                        installApk(context)
                    }
                    DownloadManager.STATUS_FAILED -> {
                        val reasonCol = cursor.getColumnIndex(DownloadManager.COLUMN_REASON)
                        Log.e(TAG, "Descarga fallida, razón: ${cursor.getInt(reasonCol)}")
                        stopProgressPolling()
                        _downloadProgress.value = DownloadProgress(status = DownloadStatus.FAILED)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error procesando resultado", e)
            stopProgressPolling()
            _downloadProgress.value = DownloadProgress(status = DownloadStatus.FAILED)
        } finally {
            cursor?.close()
            safeUnregisterReceiver(context)
        }
    }

    /**
     * Polling de progreso cada 500ms
     */
    private fun startProgressPolling() {
        stopProgressPolling()
        pollingHandler = android.os.Handler(android.os.Looper.getMainLooper())
        pollingRunnable = object : Runnable {
            override fun run() {
                if (_downloadProgress.value.status == DownloadStatus.DOWNLOADING) {
                    pollProgress()
                    pollingHandler?.postDelayed(this, 500)
                }
            }
        }
        pollingHandler?.post(pollingRunnable!!)
    }

    private fun stopProgressPolling() {
        pollingRunnable?.let { pollingHandler?.removeCallbacks(it) }
        pollingRunnable = null
        pollingHandler = null
    }

    /**
     * Lee el progreso actual del DownloadManager y calcula velocidad/tiempo restante
     */
    private fun pollProgress() {
        val id = downloadId ?: return
        val manager = downloadManager ?: return
        var cursor: Cursor? = null
        try {
            cursor = manager.query(DownloadManager.Query().setFilterById(id))
            if (cursor == null || !cursor.moveToFirst()) return

            val statusCol = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
            val dlCol = cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
            val totalCol = cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
            val status = cursor.getInt(statusCol)
            val downloaded = cursor.getLong(dlCol)
            val total = cursor.getLong(totalCol)

            when (status) {
                DownloadManager.STATUS_SUCCESSFUL -> {
                    Log.d(TAG, "Poll detectó descarga completada: $total bytes")
                    stopProgressPolling()
                    _downloadProgress.value = DownloadProgress(
                        downloadedBytes = total,
                        totalBytes = total,
                        status = DownloadStatus.COMPLETED,
                        downloadId = downloadId
                    )
                    appContext?.let { installApk(it) }
                }
                DownloadManager.STATUS_RUNNING -> {
                    val now = System.currentTimeMillis()
                    val dtMs = now - lastPollTime
                    var speed = 0f
                    var eta = 0L

                    if (dtMs > 100 && lastPollTime > 0) {
                        val db = downloaded - lastPollBytes
                        val instant = (db * 1000f) / dtMs
                        if (instant >= 0) {
                            speedSamples.add(instant)
                            if (speedSamples.size > 6) speedSamples.removeAt(0)
                        }
                        speed = if (speedSamples.isNotEmpty()) speedSamples.average().toFloat() else instant
                        val rem = total - downloaded
                        eta = if (speed > 10) (rem / speed).toLong() else 0L
                    }
                    lastPollTime = now
                    lastPollBytes = downloaded

                    _downloadProgress.value = DownloadProgress(
                        downloadedBytes = downloaded,
                        totalBytes = total,
                        downloadSpeed = speed,
                        timeRemaining = eta,
                        status = DownloadStatus.DOWNLOADING,
                        downloadId = downloadId
                    )
                }
                DownloadManager.STATUS_PAUSED -> {
                    _downloadProgress.value = _downloadProgress.value.copy(
                        downloadedBytes = downloaded,
                        totalBytes = total,
                        status = DownloadStatus.PAUSED,
                        downloadSpeed = 0f
                    )
                }
                DownloadManager.STATUS_PENDING -> {
                    _downloadProgress.value = _downloadProgress.value.copy(
                        downloadedBytes = 0,
                        totalBytes = if (total > 0) total else _downloadProgress.value.totalBytes,
                        status = DownloadStatus.DOWNLOADING
                    )
                }
                DownloadManager.STATUS_FAILED -> {
                    val reasonCol = cursor.getColumnIndex(DownloadManager.COLUMN_REASON)
                    Log.e(TAG, "Poll detectó fallo, razón=${cursor.getInt(reasonCol)}")
                    stopProgressPolling()
                    _downloadProgress.value = DownloadProgress(status = DownloadStatus.FAILED)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error en pollProgress", e)
        } finally {
            cursor?.close()
        }
    }

    /**
     * Instala el APK desde el archivo descargado usando FileProvider
     */
    private fun installApk(context: Context) {
        try {
            val fileName = savedFileName ?: "crece-update.apk"
            val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "updates")
            val apk = File(dir, fileName)

            if (apk.exists() && apk.length() > 0) {
                Log.d(TAG, "Instalando ${apk.absolutePath} (${apk.length()} bytes)")
                launchInstallIntent(context, apk)
                return
            }

            // Buscar cualquier APK en el directorio
            val anyApk = dir.listFiles()?.firstOrNull { it.name.endsWith(".apk") && it.length() > 0 }
            if (anyApk != null) {
                Log.d(TAG, "APK alternativo: ${anyApk.name}")
                launchInstallIntent(context, anyApk)
                return
            }

            // Fallback: URI del DownloadManager
            installFromDownloadManager(context)
        } catch (e: Exception) {
            Log.e(TAG, "Error instalando APK", e)
            installFromDownloadManager(context)
        }
    }

    /**
     * Lanza el intent de instalación usando FileProvider
     */
    private fun launchInstallIntent(context: Context, apkFile: File) {
        try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e(TAG, "FileProvider falló, intentando fallback", e)
            installFromDownloadManager(context)
        }
    }

    /**
     * Fallback: usar la URI que DownloadManager da directamente
     */
    private fun installFromDownloadManager(context: Context) {
        try {
            val id = downloadId ?: return
            val uri = downloadManager?.getUriForDownloadedFile(id) ?: return
            Log.d(TAG, "Instalando desde DM URI: $uri")
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Fallback de instalación también falló", e)
        }
    }

    /**
     * Cancela la descarga actual
     */
    fun cancelDownload(context: Context) {
        downloadId?.let { id ->
            downloadManager?.remove(id)
            stopProgressPolling()
            safeUnregisterReceiver(context)
            _downloadProgress.value = DownloadProgress(status = DownloadStatus.CANCELLED)
        }
    }

    /**
     * Desregistra el BroadcastReceiver de forma segura
     */
    private fun safeUnregisterReceiver(context: Context) {
        downloadReceiver?.let {
            try { context.unregisterReceiver(it) } catch (_: Exception) {}
            downloadReceiver = null
        }
    }

    /**
     * Resetea el estado completo
     */
    fun reset() {
        stopProgressPolling()
        downloadId = null
        lastPollTime = 0L
        lastPollBytes = 0L
        speedSamples.clear()
        savedFileName = null
        appContext = null
        _downloadProgress.value = DownloadProgress()
    }
}
