package com.example.crece.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.util.Locale

/** Formato COP alineado con la web (Intl.NumberFormat es-CO, currency COP, 0 decimales). */
fun formatCop(value: Double): String {
    val safe = if (value.isNaN() || value.isInfinite()) 0.0 else value
    return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO")).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }.format(safe)
}

/** Formatea número con separador de miles (punto) para inputs. Ej: 1000000 -> "1.000.000" */
fun formatMilesInput(value: String): String {
    val nums = value.replace(Regex("[^\\d]"), "")
    if (nums.isEmpty()) return ""
    return nums.reversed().chunked(3).joinToString(".").reversed()
}

/** Parsea string formateado con miles a Double. Ej: "1.000.000" -> 1000000.0 */
fun parseMilesInput(value: String): Double =
    value.replace(Regex("[^\\d]"), "").toDoubleOrNull() ?: 0.0
