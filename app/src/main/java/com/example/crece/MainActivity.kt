package com.example.crece

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.crece.data.SupabaseClient
import com.example.crece.ui.auth.AuthViewModel
import com.example.crece.ui.components.UpdateDialog
import com.example.crece.ui.navigation.CreceNavGraph
import com.example.crece.ui.theme.CreceTheme
import com.example.crece.util.UpdateManager
import com.example.crece.util.UpdateInfo
import com.example.crece.util.PermissionsHelper
import io.github.jan.supabase.auth.handleDeeplinks
import kotlinx.coroutines.delay

class MainActivity : AppCompatActivity() {
    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Usuario aceptó o rechazó */ }

    private val requestMediaCameraPermissions = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { /* Resultados de permisos de cámara y multimedia */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Instalar y cerrar inmediatamente la splash nativa de Android 12+
        installSplashScreen()
        super.onCreate(savedInstanceState)
        // Permiso de notificaciones (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        // Permisos de cámara y multimedia
        if (!PermissionsHelper.hasAllPermissions(this)) {
            requestMediaCameraPermissions.launch(PermissionsHelper.getAllMediaAndCameraPermissions())
        }
        SupabaseClient.client.handleDeeplinks(intent)
        enableEdgeToEdge()
        setContent {
            CreceTheme {
                val authViewModel: AuthViewModel = viewModel()
                Surface(modifier = Modifier.fillMaxSize()) {
                    CreceNavGraph(authViewModel = authViewModel)
                    // Verificar actualizaciones
                    CheckForUpdates()
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        SupabaseClient.client.handleDeeplinks(intent)
    }
}

@Composable
private fun CheckForUpdates() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        // Esperar un poco antes de verificar para no interrumpir el inicio
        delay(2000)
        
        try {
            val update = UpdateManager.checkForUpdate(context)
            if (update != null) {
                updateInfo = update
                showDialog = true
            }
        } catch (e: Exception) {
            // Silenciar errores de verificación de actualización
            android.util.Log.d("UpdateCheck", "No se pudo verificar actualizaciones: ${e.message}")
        }
    }

    updateInfo?.let { info ->
        if (showDialog) {
            UpdateDialog(
                updateInfo = info,
                onDismiss = { showDialog = false },
                onUpdateComplete = {
                    // La instalación se maneja automáticamente
                    showDialog = false
                }
            )
        }
    }
}
