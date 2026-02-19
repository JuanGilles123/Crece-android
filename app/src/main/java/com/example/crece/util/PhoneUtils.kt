package com.example.crece.util

import com.google.i18n.phonenumbers.PhoneNumberUtil
import java.util.Locale

/**
 * Utilidades para teléfono usando libphonenumber.
 * País por defecto: CO (Colombia).
 */

private val phoneUtil = PhoneNumberUtil.getInstance()

/** Países prioritarios que aparecen primero en el selector */
private val PAISES_PRIORITARIOS = listOf("CO", "US", "MX", "AR", "ES", "CL", "PE", "EC", "VE", "BR")

/** Lista de (código región, código marcación, nombre) para el selector de país */
fun getPaisesParaRegistro(): List<Triple<String, String, String>> {
    val todos = phoneUtil.supportedRegions
        .filter { it.isNotBlank() }
        .mapNotNull { region ->
            val code = phoneUtil.getCountryCodeForRegion(region)
            if (code == 0) return@mapNotNull null
            val locale = Locale("", region)
            val name = locale.getDisplayCountry(Locale("es"))
            Triple(region, "+$code", name)
        }
        .sortedBy { it.third }
    val prioritarios = PAISES_PRIORITARIOS.mapNotNull { code ->
        todos.find { it.first == code }
    }
    val resto = todos.filter { it.first !in PAISES_PRIORITARIOS }
    return prioritarios + resto
}

/** Valida un número con código de país. Retorna null si es válido, mensaje de error si no. */
fun validarTelefono(regionCode: String, numeroLocal: String): String? {
    val limpio = numeroLocal.filter { it.isDigit() }
    if (limpio.length < 8) return "Número de teléfono inválido."
    return try {
        val full = phoneUtil.parse(limpio, regionCode)
        if (!phoneUtil.isValidNumber(full)) "Número de teléfono inválido."
        else null
    } catch (_: Exception) {
        "Número de teléfono inválido."
    }
}

/** Formatea el número completo con + para enviar a Supabase (igual que web: '+' + phone) */
fun formatearTelefonoCompleto(regionCode: String, numeroLocal: String): String {
    val limpio = numeroLocal.filter { it.isDigit() }
    if (limpio.isEmpty()) return ""
    val code = phoneUtil.getCountryCodeForRegion(regionCode)
    return "+$code$limpio"
}
