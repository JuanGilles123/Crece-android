package com.example.crece.util

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

/**
 * Helper para autenticación biométrica (huella dactilar / reconocimiento facial).
 * Solo funciona si:
 * 1. El dispositivo tiene hardware biométrico
 * 2. El usuario ha registrado al menos una huella/rostro en el sistema
 * 3. Ya se hizo un login previo exitoso (hay credenciales guardadas)
 */
object BiometricHelper {

    /**
     * Verifica si la biometría está disponible en el dispositivo.
     * Chequea hardware + huellas/rostros registrados.
     */
    fun isBiometricAvailable(context: Context): Boolean {
        val biometricManager = BiometricManager.from(context)
        return biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.BIOMETRIC_WEAK
        ) == BiometricManager.BIOMETRIC_SUCCESS
    }

    /**
     * Verifica si se puede usar el login biométrico:
     * - Dispositivo tiene biometría
     * - Hay credenciales guardadas de un login previo
     */
    fun canUseBiometricLogin(context: Context): Boolean {
        return isBiometricAvailable(context) &&
               BiometricCredentialManager.hasCredentials(context)
    }

    /**
     * Lanza el prompt de autenticación biométrica.
     * @param activity La FragmentActivity actual (necesaria para BiometricPrompt)
     * @param onSuccess Callback cuando la autenticación biométrica es exitosa
     * @param onError Callback con mensaje de error
     * @param onCancel Callback cuando el usuario cancela
     */
    fun authenticate(
        activity: FragmentActivity,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
        onCancel: () -> Unit = {}
    ) {
        val executor = ContextCompat.getMainExecutor(activity)

        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                when (errorCode) {
                    BiometricPrompt.ERROR_USER_CANCELED,
                    BiometricPrompt.ERROR_NEGATIVE_BUTTON,
                    BiometricPrompt.ERROR_CANCELED -> onCancel()
                    else -> onError(errString.toString())
                }
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                // No hacer nada, el sistema mostrará su propio mensaje.
                // Se llama cada vez que un intento falla pero el usuario puede reintentar.
            }
        }

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Iniciar sesión con biometría")
            .setSubtitle("Usa tu huella dactilar para acceder a Crece+")
            .setNegativeButtonText("Usar contraseña")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK
            )
            .build()

        val biometricPrompt = BiometricPrompt(activity, executor, callback)
        biometricPrompt.authenticate(promptInfo)
    }
}
