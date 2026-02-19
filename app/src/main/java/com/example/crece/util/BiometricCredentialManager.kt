package com.example.crece.util

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys

/**
 * Gestiona credenciales de usuario encriptadas para login biométrico.
 * Usa EncryptedSharedPreferences con AES-256 para máxima seguridad.
 *
 * Flujo:
 * 1. Al hacer login exitoso → se guardan email + password encriptados
 * 2. Al siguiente login → se verifican huellas → se leen credenciales → login automático
 * 3. Al cerrar sesión → se pueden borrar las credenciales (opcional)
 */
object BiometricCredentialManager {

    private const val PREFS_NAME = "crece_biometric_credentials"
    private const val KEY_EMAIL = "bio_email"
    private const val KEY_PASSWORD = "bio_password"
    private const val KEY_BIOMETRIC_ENABLED = "bio_enabled"

    private fun getEncryptedPrefs(context: Context) =
        EncryptedSharedPreferences.create(
            PREFS_NAME,
            MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC),
            context,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )

    /** Guarda email y password encriptados tras un login exitoso */
    fun saveCredentials(context: Context, email: String, password: String) {
        getEncryptedPrefs(context).edit()
            .putString(KEY_EMAIL, email)
            .putString(KEY_PASSWORD, password)
            .putBoolean(KEY_BIOMETRIC_ENABLED, true)
            .apply()
    }

    /** Devuelve true si hay credenciales guardadas para biometría */
    fun hasCredentials(context: Context): Boolean {
        val prefs = getEncryptedPrefs(context)
        return prefs.getBoolean(KEY_BIOMETRIC_ENABLED, false) &&
               !prefs.getString(KEY_EMAIL, null).isNullOrBlank() &&
               !prefs.getString(KEY_PASSWORD, null).isNullOrBlank()
    }

    /** Lee las credenciales guardadas (email, password) */
    fun getCredentials(context: Context): Pair<String, String>? {
        val prefs = getEncryptedPrefs(context)
        val email = prefs.getString(KEY_EMAIL, null)
        val password = prefs.getString(KEY_PASSWORD, null)
        return if (!email.isNullOrBlank() && !password.isNullOrBlank()) {
            email to password
        } else null
    }

    /** Obtiene el email guardado (para mostrar en la UI sin revelar la contraseña) */
    fun getSavedEmail(context: Context): String? {
        return getEncryptedPrefs(context).getString(KEY_EMAIL, null)
    }

    /** Borra todas las credenciales biométricas */
    fun clearCredentials(context: Context) {
        getEncryptedPrefs(context).edit().clear().apply()
    }
}
