package com.example.crece.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

data class ReciboPdfInput(
    val negocioNombre: String,
    val direccion: String,
    val telefono: String,
    val email: String,
    val reciboId: String,
    val fechaHora: String,
    val ordenNumero: String,
    val items: List<ReciboItem>,
    val subtotal: Double,
    val total: Double,
    val metodoPago: String,
    val pagoCliente: Double,
    val cambio: Double,
    val detallesPagoMixto: ReciboDetallesPagoMixto? = null
)

data class ReciboDetallesPagoMixto(val metodo1: String, val monto1: Double, val metodo2: String, val monto2: Double)

data class ReciboItem(val nombre: String, val cantidad: Int, val precioTotal: Double)

/**
 * Genera un PDF de la factura/recibo y lo guarda en el archivo indicado.
 * @return File si tuvo éxito, null si falló
 */
fun generateReciboPdf(context: Context, input: ReciboPdfInput, outputFile: File): File? {
    return try {
        val pageWidth = 595
        val pageHeight = 842
        val margin = 40
        var y = margin.toFloat()

        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        val paintTitle = Paint().apply {
            textSize = 18f
            isFakeBoldText = true
            setARGB(255, 0, 0, 0)
        }
        val paintNormal = Paint().apply {
            textSize = 11f
            setARGB(255, 60, 60, 60)
        }
        val paintSmall = Paint().apply {
            textSize = 9f
            setARGB(255, 100, 100, 100)
        }

        fun drawText(text: String, paint: Paint) {
            canvas.drawText(text, margin.toFloat(), y, paint)
            y += paint.textSize + 4
        }

        drawText(input.negocioNombre, paintTitle)
        if (input.direccion.isNotBlank()) drawText(input.direccion, paintSmall)
        if (input.telefono.isNotBlank()) drawText("Tel: ${input.telefono}", paintSmall)
        if (input.email.isNotBlank()) drawText("Email: ${input.email}", paintSmall)
        y += 10

        drawText("--- Venta registrada ---", paintNormal)
        drawText("Recibo #${input.reciboId.take(8)}", paintSmall)
        drawText(input.fechaHora, paintSmall)
        drawText("Caja Principal · Cajero: Usuario", paintSmall)
        drawText("Orden: ${input.ordenNumero}", paintSmall)
        y += 10

        drawText("Detalle de la venta:", paintNormal)
        y += 4
        input.items.forEach { item ->
            val line = "${item.cantidad} ${item.nombre}"
            val precioStr = formatCop(item.precioTotal)
            canvas.drawText(line, margin.toFloat(), y, paintSmall)
            canvas.drawText(precioStr, (pageWidth - margin - paintSmall.measureText(precioStr)).toFloat(), y, paintSmall)
            y += paintSmall.textSize + 2
        }
        y += 6

        drawText("Subtotal ${formatCop(input.subtotal)}", paintNormal)
        drawText("TOTAL ${formatCop(input.total)}", paintTitle)
        y += 10

        drawText("Método de pago: ${input.metodoPago}", paintSmall)
        if (input.detallesPagoMixto != null) {
            y += 4
            drawText("Desglose: ${input.detallesPagoMixto.metodo1} ${formatCop(input.detallesPagoMixto.monto1)} + ${input.detallesPagoMixto.metodo2} ${formatCop(input.detallesPagoMixto.monto2)}", paintSmall)
        }
        drawText("Pago del cliente: ${formatCop(input.pagoCliente)}", paintSmall)
        drawText("Cambio: ${formatCop(input.cambio)}", paintSmall)
        y += 12

        val paintSuccess = Paint().apply {
            textSize = 12f
            setARGB(255, 52, 199, 89)
        }
        drawText("¡Gracias por su compra!", paintSuccess)
        drawText("Conserve este recibo como comprobante de pago", paintSmall)

        pdf.finishPage(page)
        FileOutputStream(outputFile).use { pdf.writeTo(it) }
        pdf.close()
        outputFile
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

/**
 * Obtiene un archivo en la carpeta de caché para el PDF (para compartir).
 */
fun getReciboPdfCacheFile(context: Context, ordenNumero: String): File {
    val dir = File(context.cacheDir, "recibos")
    dir.mkdirs()
    val safeName = ordenNumero.replace(Regex("[^a-zA-Z0-9-]"), "_")
    return File(dir, "Recibo_$safeName.pdf")
}

/**
 * Guarda el PDF en la carpeta Descargas del dispositivo (visible en la app Archivos).
 * Retorna mensaje para mostrar al usuario.
 */
fun saveReciboPdfToDownloads(context: Context, input: ReciboPdfInput, ordenNumero: String): String {
    val safeName = ordenNumero.replace(Regex("[^a-zA-Z0-9-]"), "_")
    val fileName = "Recibo_$safeName.pdf"
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { out: OutputStream ->
                    val tempDir = File(context.cacheDir, "recibos").apply { mkdirs() }
                    val temp = File(tempDir, fileName)
                    if (generateReciboPdf(context, input, temp) != null) {
                        temp.inputStream().use { it.copyTo(out) }
                        temp.delete()
                    }
                }
                "Factura guardada en Descargas"
            } else {
                val fallback = getReciboPdfDownloadsFile(context, ordenNumero)
                if (generateReciboPdf(context, input, fallback) != null)
                    "Factura guardada en Archivos → Crece → Documentos → Recibos"
                else "Error al generar el PDF"
            }
        } else {
            @Suppress("DEPRECATION")
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val file = File(downloadsDir, fileName)
            if (generateReciboPdf(context, input, file) != null)
                "Factura guardada en Descargas"
            else "Error al generar el PDF"
        }
    } catch (e: Exception) {
        e.printStackTrace()
        val fallback = getReciboPdfDownloadsFile(context, ordenNumero)
        if (generateReciboPdf(context, input, fallback) != null)
            "Factura guardada en Documentos/Recibos"
        else "Error: ${e.message}"
    }
}

/**
 * Obtiene un archivo en Documents del app (fallback).
 */
fun getReciboPdfDownloadsFile(context: Context, ordenNumero: String): File {
    val safeName = ordenNumero.replace(Regex("[^a-zA-Z0-9-]"), "_")
    val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
    val docsDir = File(dir, "Recibos")
    docsDir.mkdirs()
    return File(docsDir, "Recibo_$safeName.pdf")
}

/**
 * Obtiene la URI content:// para compartir el archivo (requiere FileProvider).
 */
fun getUriForReciboPdf(context: Context, file: File): android.net.Uri {
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}
