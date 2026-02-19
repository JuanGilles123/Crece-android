package com.example.crece.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat

/**
 * Permisos necesarios para multimedia según la versión de Android:
 * - Android 13+ (API 33): READ_MEDIA_IMAGES, READ_MEDIA_VIDEO
 * - Android 12 y menor: READ_EXTERNAL_STORAGE
 */
object PermissionsHelper {

    /** Permisos de multimedia/archivos según la versión del SO */
    fun getMediaPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO
            )
        } else {
            arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE
            )
        }
    }

    /** Permisos de cámara */
    fun getCameraPermissions(): Array<String> {
        return arrayOf(Manifest.permission.CAMERA)
    }

    /** Todos los permisos de multimedia + cámara */
    fun getAllMediaAndCameraPermissions(): Array<String> {
        return getMediaPermissions() + getCameraPermissions()
    }

    /** Verificar si un permiso está concedido */
    fun isPermissionGranted(context: Context, permission: String): Boolean {
        return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }

    /** Verificar si todos los permisos de multimedia están concedidos */
    fun hasMediaPermissions(context: Context): Boolean {
        return getMediaPermissions().all { isPermissionGranted(context, it) }
    }

    /** Verificar si el permiso de cámara está concedido */
    fun hasCameraPermission(context: Context): Boolean {
        return isPermissionGranted(context, Manifest.permission.CAMERA)
    }

    /** Verificar si todos los permisos (multimedia + cámara) están concedidos */
    fun hasAllPermissions(context: Context): Boolean {
        return hasMediaPermissions(context) && hasCameraPermission(context)
    }
}

/**
 * Estado de los permisos de la app
 */
data class PermissionsState(
    val cameraGranted: Boolean = false,
    val mediaGranted: Boolean = false
) {
    val allGranted: Boolean get() = cameraGranted && mediaGranted
}

/**
 * Composable que solicita permisos de cámara y multimedia al montarse.
 * Uso:
 *   RequestMediaAndCameraPermissions { state ->
 *       // state.cameraGranted, state.mediaGranted
 *   }
 */
@Composable
fun RequestMediaAndCameraPermissions(
    onPermissionsResult: (PermissionsState) -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var permissionsState by remember {
        mutableStateOf(
            PermissionsState(
                cameraGranted = PermissionsHelper.hasCameraPermission(context),
                mediaGranted = PermissionsHelper.hasMediaPermissions(context)
            )
        )
    }

    val allPermissions = remember { PermissionsHelper.getAllMediaAndCameraPermissions() }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val cameraGranted = results[Manifest.permission.CAMERA] ?: false
        val mediaGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            (results[Manifest.permission.READ_MEDIA_IMAGES] ?: false) &&
                    (results[Manifest.permission.READ_MEDIA_VIDEO] ?: false)
        } else {
            results[Manifest.permission.READ_EXTERNAL_STORAGE] ?: false
        }
        permissionsState = PermissionsState(cameraGranted = cameraGranted, mediaGranted = mediaGranted)
        onPermissionsResult(permissionsState)
    }

    // Solicitar permisos si no están todos concedidos
    LaunchedEffect(Unit) {
        if (!permissionsState.allGranted) {
            launcher.launch(allPermissions)
        } else {
            onPermissionsResult(permissionsState)
        }
    }
}

/**
 * Composable que provee un launcher para solicitar permisos bajo demanda.
 * Retorna una función que al ser llamada solicita los permisos.
 *
 * Uso:
 *   val requestPermissions = rememberPermissionLauncher { state -> ... }
 *   Button(onClick = { requestPermissions() }) { Text("Abrir cámara") }
 */
@Composable
fun rememberPermissionLauncher(
    permissions: Array<String> = PermissionsHelper.getAllMediaAndCameraPermissions(),
    onResult: (PermissionsState) -> Unit = {}
): () -> Unit {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val cameraGranted = results[Manifest.permission.CAMERA] ?: false
        val mediaGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            (results[Manifest.permission.READ_MEDIA_IMAGES] ?: false) &&
                    (results[Manifest.permission.READ_MEDIA_VIDEO] ?: false)
        } else {
            results[Manifest.permission.READ_EXTERNAL_STORAGE] ?: false
        }
        onResult(PermissionsState(cameraGranted = cameraGranted, mediaGranted = mediaGranted))
    }

    return remember { { launcher.launch(permissions) } }
}
