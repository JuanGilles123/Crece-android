package com.example.crece.data

import android.content.Context
import android.content.SharedPreferences

data class PreferenciasApp(
    val moneda: String = "COP",
    val formatoFecha: String = "DD/MM/YYYY",
    val idioma: String = "es",
    val mostrarStockBajo: Boolean = true,
    val umbralStockBajo: Int = 10,
    val mostrarFacturaPantalla: Boolean = false
)

object AppPreferences {
    private const val PREFS_NAME = "crece_preferencias"
    private const val KEY_MONEDA = "moneda"
    private const val KEY_FORMATO_FECHA = "formatoFecha"
    private const val KEY_IDIOMA = "idioma"
    private const val KEY_MOSTRAR_STOCK_BAJO = "mostrarStockBajo"
    private const val KEY_UMBRAL_STOCK_BAJO = "umbralStockBajo"
    private const val KEY_MOSTRAR_FACTURA_PANTALLA = "mostrarFacturaPantalla"

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs == null) prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private fun ensureInit(context: Context) {
        if (prefs == null) init(context)
    }

    fun load(context: Context): PreferenciasApp {
        return try {
            ensureInit(context)
            val p = prefs ?: return PreferenciasApp()
            PreferenciasApp(
            moneda = p.getString(KEY_MONEDA, "COP") ?: "COP",
            formatoFecha = p.getString(KEY_FORMATO_FECHA, "DD/MM/YYYY") ?: "DD/MM/YYYY",
            idioma = p.getString(KEY_IDIOMA, "es") ?: "es",
            mostrarStockBajo = p.getBoolean(KEY_MOSTRAR_STOCK_BAJO, true),
            umbralStockBajo = p.getInt(KEY_UMBRAL_STOCK_BAJO, 10),
            mostrarFacturaPantalla = p.getBoolean(KEY_MOSTRAR_FACTURA_PANTALLA, false)
        )
        } catch (e: Exception) {
            PreferenciasApp()
        }
    }

    fun save(context: Context, pref: PreferenciasApp) {
        ensureInit(context)
        prefs?.edit()?.apply {
            putString(KEY_MONEDA, pref.moneda)
            putString(KEY_FORMATO_FECHA, pref.formatoFecha)
            putString(KEY_IDIOMA, pref.idioma)
            putBoolean(KEY_MOSTRAR_STOCK_BAJO, pref.mostrarStockBajo)
            putInt(KEY_UMBRAL_STOCK_BAJO, pref.umbralStockBajo)
            putBoolean(KEY_MOSTRAR_FACTURA_PANTALLA, pref.mostrarFacturaPantalla)
            apply()
        }
    }

    /** Obtener preferencias actuales (requiere init previo o context). */
    fun get(context: Context): PreferenciasApp = load(context)
}
