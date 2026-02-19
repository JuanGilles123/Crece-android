package com.example.crece.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Convierte un ISO timestamp UTC (ej. "2025-01-29T20:30:00.000Z") a la fecha local
 * del dispositivo como "YYYY-MM-DD". Usar para filtrar "hoy" sin errores de timezone.
 */
fun localDateFromIso(iso: String?): String? {
    if (iso.isNullOrBlank()) return null
    val s = iso.trim()
    if (s.length < 10) return null
    return try {
        val (norm, pattern) = when {
            s.length >= 23 && s.getOrNull(19) == '.' && s.getOrNull(10) == 'T' ->
                Pair(s.take(23), "yyyy-MM-dd'T'HH:mm:ss.SSS")
            s.length >= 19 && s.getOrNull(10) == 'T' ->
                Pair(s.take(19), "yyyy-MM-dd'T'HH:mm:ss")
            s.length >= 19 && s.getOrNull(10) == ' ' -> // Postgres: "2026-01-30 23:49:45"
                Pair(s.take(19), "yyyy-MM-dd HH:mm:ss")
            else -> return s.take(10)
        }
        val f = SimpleDateFormat(pattern, Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
        val millis = f.parse(norm)?.time ?: return null
        val cal = Calendar.getInstance()
        cal.timeInMillis = millis
        "%04d-%02d-%02d".format(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
    } catch (_: Exception) {
        null
    }
}

/**
 * Retorna la medianoche de hoy en zona local, como ISO UTC (igual que la web).
 * Ej: en Colombia 30-ene 00:00 → "2026-01-30T05:00:00.000Z"
 */
fun inicioHoyIso(): String {
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    val f = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
    f.timeZone = TimeZone.getTimeZone("UTC")
    return f.format(cal.time)
}

/** Formato corto para cierres: "30/01/2026 20:14" (dd/MM/yyyy HH:mm local) */
fun formatFechaCierre(iso: String?): String {
    if (iso.isNullOrBlank()) return "N/A"
    return try {
        val norm = iso.replace(" ", "T").take(19)
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
        val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es", "CO"))
        formatter.format(parser.parse(norm) ?: return "N/A")
    } catch (_: Exception) { iso.take(19) }
}

/** Formato legible para historial: "30 de ene de 2026, 06:03 p. m." */
fun formatFechaVenta(iso: String?): String {
    if (iso.isNullOrBlank()) return "N/A"
    return try {
        val f = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
        val d = f.parse(iso.take(19)) ?: return "N/A"
        val out = SimpleDateFormat("d 'de' MMM 'de' yyyy, hh:mm a", Locale("es", "CO"))
        out.format(d)
    } catch (_: Exception) {
        iso.take(19)
    }
}
