package com.example.crece.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.crece.ui.theme.Success
import com.example.crece.ui.theme.White
import com.example.crece.util.ReciboDetallesPagoMixto
import androidx.compose.foundation.layout.Box
import com.example.crece.util.ReciboPdfInput
import com.example.crece.util.formatCop
import com.example.crece.util.generateReciboPdf
import com.example.crece.util.getReciboPdfCacheFile
import com.example.crece.util.getUriForReciboPdf
import com.example.crece.util.saveReciboPdfToDownloads
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.content.Intent
import android.widget.Toast

data class ReciboFacturaInput(
    val items: List<ReciboFacturaItem>,
    val subtotal: Double,
    val total: Double,
    val metodoPago: String,
    val pagoCliente: Double,
    val cambio: Double,
    val reciboId: String,
    val ordenNumero: String,
    val fechaHora: String,
    val detallesPagoMixto: ReciboDetallesPagoMixto? = null
)

data class ReciboFacturaItem(val nombre: String, val cantidad: Int, val precioTotal: Double)

@Composable
fun ReciboFacturaDialog(
    input: ReciboFacturaInput,
    negocioNombre: String,
    direccion: String,
    telefono: String,
    email: String,
    onCerrar: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val pdfInput = ReciboPdfInput(
        negocioNombre = negocioNombre,
        direccion = direccion,
        telefono = telefono,
        email = email,
        reciboId = input.reciboId,
        fechaHora = input.fechaHora,
        ordenNumero = input.ordenNumero,
        items = input.items.map { com.example.crece.util.ReciboItem(it.nombre, it.cantidad, it.precioTotal) },
        subtotal = input.subtotal,
        total = input.total,
        metodoPago = input.metodoPago,
        pagoCliente = input.pagoCliente,
        cambio = input.cambio,
        detallesPagoMixto = input.detallesPagoMixto
    )

    fun compartir() {
        scope.launch {
            val file = getReciboPdfCacheFile(context, input.ordenNumero)
            withContext(Dispatchers.IO) {
                generateReciboPdf(context, pdfInput, file)
            }?.let { f ->
                val uri = getUriForReciboPdf(context, f)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(intent, "Compartir factura PDF"))
            } ?: Toast.makeText(context, "Error al generar PDF", Toast.LENGTH_SHORT).show()
        }
    }

    fun descargarPdf() {
        scope.launch {
            val msg = withContext(Dispatchers.IO) {
                saveReciboPdfToDownloads(context, pdfInput, input.ordenNumero)
            }
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
        }
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onCerrar,
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        AnimatedVisibility(
            visible = true,
            enter = fadeIn(animationSpec = tween(400)) + scaleIn(initialScale = 0.9f, animationSpec = tween(400)),
            exit = fadeOut(animationSpec = tween(300)) + scaleOut(targetScale = 0.9f, animationSpec = tween(300))
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                color = White,
                shadowElevation = 16.dp
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(negocioNombre, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    if (direccion.isNotBlank()) Text(direccion, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (telefono.isNotBlank()) Text("Tel: $telefono", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (email.isNotBlank()) Text("Email: $email", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    Surface(modifier = Modifier.size(56.dp), shape = CircleShape, color = Success.copy(alpha = 0.15f)) {
                        androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Check, null, modifier = Modifier.size(32.dp), tint = Success)
                        }
                    }
                    Text("Venta registrada", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text("Recibo #${input.reciboId.take(8)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(input.fechaHora, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Caja Principal · Cajero: Usuario", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Orden: ${input.ordenNumero}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    Text("Detalle de la venta", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Cant.", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Producto", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                        Text("Total", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.End)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    input.items.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text("${item.cantidad}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            Text(item.nombre, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f).padding(horizontal = 8.dp))
                            Text(formatCop(item.precioTotal), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.End)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Subtotal", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatCop(input.subtotal), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("TOTAL", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        Text(formatCop(input.total), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Método de pago:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(input.metodoPago, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                    if (input.detallesPagoMixto != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F9FF)),
                            border = BorderStroke(1.dp, Color(0xFF0EA5E9))
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Desglose de Pago Mixto", style = MaterialTheme.typography.labelMedium, color = Color(0xFF0C4A6E))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(iconoMetodoPago(input.detallesPagoMixto.metodo1), null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurface)
                                        Spacer(Modifier.size(6.dp))
                                        Text(input.detallesPagoMixto.metodo1, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                    Text(formatCop(input.detallesPagoMixto.monto1), style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = Color(0xFF0284C7))
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(iconoMetodoPago(input.detallesPagoMixto.metodo2), null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurface)
                                        Spacer(Modifier.size(6.dp))
                                        Text(input.detallesPagoMixto.metodo2, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                    Text(formatCop(input.detallesPagoMixto.monto2), style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = Color(0xFF0284C7))
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Pago del cliente:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatCop(input.pagoCliente), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Cambio:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatCop(input.cambio), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("¡Gracias por su compra!", style = MaterialTheme.typography.bodyMedium, color = Success)
                    Text("Conserve este recibo como comprobante de pago", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReciboActionButton(icon = Icons.Default.IosShare, label = "Compartir", modifier = Modifier.weight(1f)) { compartir() }
                        ReciboActionButton(icon = Icons.Default.Print, label = "Imprimir", modifier = Modifier.weight(1f)) { /* TODO */ }
                        ReciboActionButton(icon = Icons.Default.PictureAsPdf, label = "PDF", modifier = Modifier.weight(1f)) { descargarPdf() }
                    }
                    Spacer(Modifier.height(8.dp))
                    Surface(onClick = onCerrar, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), color = Success) {
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Close, null, Modifier.size(20.dp), tint = White)
                            Spacer(Modifier.size(8.dp))
                            Text("Cerrar", style = MaterialTheme.typography.labelLarge, color = White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReciboActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun iconoMetodoPago(metodo: String): androidx.compose.ui.graphics.vector.ImageVector = when (metodo.lowercase()) {
    "efectivo" -> Icons.Default.Payments
    "transferencia" -> Icons.Default.AccountBalance
    "tarjeta" -> Icons.Default.CreditCard
    "nequi" -> Icons.Default.PhoneAndroid
    else -> Icons.Default.AccountBalanceWallet
}
