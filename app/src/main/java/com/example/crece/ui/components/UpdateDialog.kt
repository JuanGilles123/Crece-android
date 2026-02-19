package com.example.crece.ui.components

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.crece.util.DownloadStatus
import com.example.crece.util.UpdateDownloadService
import com.example.crece.util.UpdateInfo
import java.text.DecimalFormat

@Composable
fun UpdateDialog(
    updateInfo: UpdateInfo,
    onDismiss: () -> Unit,
    onUpdateComplete: () -> Unit = {}
) {
    val context = LocalContext.current
    val downloadProgress by UpdateDownloadService.downloadProgress.collectAsState()
    var permissionGranted by remember { mutableStateOf(false) }

    // Reset estado previo si venía de un fallo anterior
    LaunchedEffect(Unit) {
        val st = downloadProgress.status
        if (st == DownloadStatus.FAILED || st == DownloadStatus.CANCELLED) {
            UpdateDownloadService.reset()
        }
    }

    // Verificar permisos de instalación de paquetes desconocidos
    val canInstallPackages = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else true
    }

    val installPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        permissionGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else true
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !canInstallPackages) {
            try {
                val intent = android.content.Intent(
                    android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES
                ).apply {
                    data = android.net.Uri.parse("package:${context.packageName}")
                }
                installPermissionLauncher.launch(intent)
            } catch (_: Exception) {
                permissionGranted = true
            }
        } else {
            permissionGranted = true
        }
    }

    // Detectar descarga completada
    LaunchedEffect(downloadProgress.status) {
        if (downloadProgress.status == DownloadStatus.COMPLETED) {
            onUpdateComplete()
        }
    }

    Dialog(
        onDismissRequest = {
            if (downloadProgress.status != DownloadStatus.DOWNLOADING) onDismiss()
        },
        properties = DialogProperties(
            dismissOnBackPress = downloadProgress.status != DownloadStatus.DOWNLOADING,
            dismissOnClickOutside = false
        )
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Actualización Disponible",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (downloadProgress.status != DownloadStatus.DOWNLOADING) {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, "Cerrar")
                        }
                    }
                }

                HorizontalDivider()

                // Info de la versión
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Nueva versión: ${updateInfo.versionName}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (updateInfo.releaseNotes != null) {
                        Text(
                            updateInfo.releaseNotes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (updateInfo.fileSize != null && updateInfo.fileSize > 0) {
                        Text(
                            "Tamaño: ${formatFileSize(updateInfo.fileSize)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Progreso de descarga
                when (downloadProgress.status) {
                    DownloadStatus.DOWNLOADING -> {
                        DownloadProgressSection(
                            downloaded = downloadProgress.downloadedBytes,
                            total = downloadProgress.totalBytes,
                            speed = downloadProgress.downloadSpeed,
                            timeRemaining = downloadProgress.timeRemaining
                        )
                    }
                    DownloadStatus.COMPLETED -> {
                        CompletedSection()
                    }
                    DownloadStatus.FAILED -> {
                        FailedSection()
                    }
                    DownloadStatus.PAUSED -> {
                        PausedSection(
                            downloaded = downloadProgress.downloadedBytes,
                            total = downloadProgress.totalBytes
                        )
                    }
                    else -> {
                        // IDLE — no mostrar nada extra
                    }
                }

                // Botones
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (downloadProgress.status) {
                        DownloadStatus.DOWNLOADING -> {
                            OutlinedButton(
                                onClick = {
                                    UpdateDownloadService.cancelDownload(context)
                                    onDismiss()
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Cancelar") }
                        }
                        DownloadStatus.FAILED -> {
                            OutlinedButton(
                                onClick = onDismiss,
                                modifier = Modifier.weight(1f)
                            ) { Text("Cerrar") }
                            Button(
                                onClick = {
                                    UpdateDownloadService.startDownload(
                                        context,
                                        updateInfo.downloadUrl,
                                        "crece-update-${updateInfo.versionCode}.apk"
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Reintentar") }
                        }
                        DownloadStatus.COMPLETED -> {
                            Button(
                                onClick = onDismiss,
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Cerrar") }
                        }
                        else -> {
                            OutlinedButton(
                                onClick = onDismiss,
                                modifier = Modifier.weight(1f)
                            ) { Text("Más tarde") }
                            Button(
                                onClick = {
                                    if (permissionGranted || canInstallPackages) {
                                        UpdateDownloadService.startDownload(
                                            context,
                                            updateInfo.downloadUrl,
                                            "crece-update-${updateInfo.versionCode}.apk"
                                        )
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                enabled = permissionGranted || canInstallPackages
                            ) {
                                Icon(Icons.Default.Download, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Actualizar")
                            }
                        }
                    }
                }
            }
        }
    }
}

// =============================================
// SECCIONES DE PROGRESO
// =============================================

@Composable
private fun DownloadProgressSection(
    downloaded: Long,
    total: Long,
    speed: Float,
    timeRemaining: Long
) {
    val rawProgress = if (total > 0) downloaded.toFloat() / total.toFloat() else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(300),
        label = "progress"
    )
    val percent = (rawProgress * 100).toInt()

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Porcentaje grande
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    "Descargando...",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "$percent%",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Barra de progreso
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )

            // Bytes descargados / total
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "${formatFileSize(downloaded)} / ${formatFileSize(total)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Velocidad y tiempo restante
            if (speed > 0 || timeRemaining > 0) {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            formatSpeed(speed),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (timeRemaining > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                formatTime(timeRemaining),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompletedSection() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF16A34A).copy(alpha = 0.1f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                Icons.Default.CheckCircle, null,
                Modifier.size(48.dp),
                tint = Color(0xFF16A34A)
            )
            Text(
                "Descarga completada!",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF16A34A)
            )
            Text(
                "La instalacion comenzara automaticamente...",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FailedSection() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.ErrorOutline, null,
                Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.error
            )
            Column {
                Text(
                    "Error en la descarga",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    "Por favor, verifica tu conexion e intentalo de nuevo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PausedSection(downloaded: Long, total: Long) {
    val rawProgress = if (total > 0) downloaded.toFloat() / total.toFloat() else 0f

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "Descarga pausada - ${(rawProgress * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LinearProgressIndicator(
                progress = { rawProgress },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
            )
        }
    }
}

// =============================================
// HELPERS DE FORMATO
// =============================================

private fun formatFileSize(bytes: Long): String {
    if (bytes <= 0) return "0 B"
    val kb = bytes / 1024.0
    if (kb < 1024) return "${DecimalFormat("#.##").format(kb)} KB"
    val mb = kb / 1024.0
    if (mb < 1024) return "${DecimalFormat("#.##").format(mb)} MB"
    val gb = mb / 1024.0
    return "${DecimalFormat("#.##").format(gb)} GB"
}

private fun formatSpeed(bytesPerSecond: Float): String {
    if (bytesPerSecond <= 0) return "0 KB/s"
    return "${formatFileSize(bytesPerSecond.toLong())}/s"
}

private fun formatTime(seconds: Long): String {
    if (seconds <= 0) return "calculando..."
    if (seconds < 60) return "${seconds}s"
    val min = seconds / 60
    val sec = seconds % 60
    if (min < 60) return "${min}m ${sec}s"
    val h = min / 60
    val m = min % 60
    return "${h}h ${m}m"
}
