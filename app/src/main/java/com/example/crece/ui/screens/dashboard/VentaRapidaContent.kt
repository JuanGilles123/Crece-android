package com.example.crece.ui.screens.dashboard

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crece.data.models.VentaInsert
import com.example.crece.data.repository.VentasRepository
import com.example.crece.ui.auth.AuthViewModel
import com.example.crece.ui.components.StaggeredAnimatedItem
import com.example.crece.ui.components.bounceClick
import com.example.crece.util.formatCop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// ─── Design Tokens ──────────────────────────────────────────────────
private val GradientStart = Color(0xFF667EEA)
private val GradientEnd = Color(0xFF764BA2)
private val BgColor = Color(0xFFF8F9FC)
private val CardBg = Color.White
private val TextPrimary = Color(0xFF1E293B)
private val TextSecondary = Color(0xFF64748B)
private val TextMuted = Color(0xFF94A3B8)
private val BorderColor = Color(0xFFE2E8F0)
private val AccentGreen = Color(0xFF10B981)

private val MONTOS_RAPIDOS = listOf(5000.0, 10000.0, 20000.0, 50000.0, 100000.0, 200000.0)

private data class MetodoPagoRapido(val id: String, val titulo: String, val icon: ImageVector)

@Composable
fun VentaRapidaContent(authViewModel: AuthViewModel) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val orgId = authViewModel.state.value.orgId
    val userId = authViewModel.state.value.user?.id

    var montoTexto by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var metodoPago by remember { mutableStateOf("efectivo") }
    var procesando by remember { mutableStateOf(false) }
    var showExito by remember { mutableStateOf(false) }
    var exitoMonto by remember { mutableStateOf(0.0) }

    val montoNumerico = remember(montoTexto) {
        montoTexto.replace(Regex("[^\\d]"), "").toDoubleOrNull() ?: 0.0
    }

    val metodos = listOf(
        MetodoPagoRapido("efectivo", "Efectivo", Icons.Default.Payments),
        MetodoPagoRapido("tarjeta", "Tarjeta", Icons.Default.CreditCard),
        MetodoPagoRapido("transferencia", "Transferencia", Icons.Default.AccountBalance),
        MetodoPagoRapido("otro", "Otro", Icons.Default.Refresh),
    )

    fun prefixCodigo(m: String) = when (m) {
        "efectivo" -> "EF"
        "tarjeta" -> "TA"
        "transferencia" -> "TR"
        else -> "VT"
    }

    fun limpiar() {
        montoTexto = ""
        descripcion = ""
        metodoPago = "efectivo"
    }

    fun registrarVenta() {
        if (orgId == null || userId == null) return
        if (montoNumerico <= 0) return
        scope.launch {
            procesando = true
            val now = java.util.Calendar.getInstance()
            val ordenNum = "${prefixCodigo(metodoPago)}-${java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(now.time)}-${String.format("%03d", (1..999).random())}"
            val ventaInsert = VentaInsert(
                organizationId = orgId,
                userId = userId,
                total = montoNumerico,
                subtotal = montoNumerico,
                metodoPago = metodoPago.replaceFirstChar { it.uppercase() },
                items = emptyList(),
                fecha = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.US).apply {
                    timeZone = java.util.TimeZone.getTimeZone("UTC")
                }.format(java.util.Date()),
                pagoCliente = montoNumerico,
                tipoVenta = "rapida",
                numeroVenta = ordenNum,
                descripcion = descripcion.trim().ifBlank { "Venta rápida" }
            )
            val ok = withContext(Dispatchers.IO) {
                VentasRepository.insertVenta(ventaInsert)
            }
            procesando = false
            if (ok) {
                exitoMonto = montoNumerico
                showExito = true
                limpiar()
                delay(2500)
                showExito = false
            } else {
                Toast.makeText(context, "Error al registrar la venta", Toast.LENGTH_LONG).show()
            }
        }
    }

    Box(Modifier.fillMaxSize().background(BgColor)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // ── Premium Gradient Header ──
            StaggeredAnimatedItem(index = 0) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(GradientStart, GradientEnd)))
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.FlashOn, null, Modifier.size(26.dp), tint = Color.White)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Venta Rápida",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 22.sp),
                                    color = Color.White
                                )
                                Text(
                                    "Registra ventas sin usar el inventario",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Monto de la Venta ──
            StaggeredAnimatedItem(index = 1) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(AccentGreen.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.AttachMoney, null, Modifier.size(20.dp), tint = AccentGreen)
                            }
                            Text("Monto de la Venta", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        }

                        Spacer(Modifier.height(14.dp))

                        // Monto display grande
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (montoNumerico > 0) Brush.linearGradient(
                                        listOf(GradientStart.copy(alpha = 0.06f), GradientEnd.copy(alpha = 0.06f))
                                    ) else Brush.linearGradient(
                                        listOf(Color(0xFFF1F5F9), Color(0xFFF1F5F9))
                                    )
                                )
                                .border(
                                    1.dp,
                                    if (montoNumerico > 0) GradientStart.copy(alpha = 0.3f) else BorderColor,
                                    RoundedCornerShape(16.dp)
                                )
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "$",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 28.sp
                                    ),
                                    color = if (montoNumerico > 0) GradientStart else TextMuted
                                )
                                Spacer(Modifier.width(4.dp))
                                BasicTextField(
                                    value = montoTexto,
                                    onValueChange = { montoTexto = it.filter { c -> c.isDigit() || c == ',' || c == '.' } },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.headlineMedium.copy(
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 28.sp
                                    ),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    decorationBox = { inner ->
                                        if (montoTexto.isEmpty()) {
                                            Text(
                                                "0",
                                                style = MaterialTheme.typography.headlineMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 28.sp
                                                ),
                                                color = TextMuted.copy(alpha = 0.4f)
                                            )
                                        }
                                        inner()
                                    }
                                )
                            }
                        }

                        if (montoNumerico > 0) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                formatCop(montoNumerico),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = AccentGreen,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.End
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        // Montos rápidos
                        Text("Montos comunes", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                        Spacer(Modifier.height(8.dp))

                        // Fila 1
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MONTOS_RAPIDOS.take(3).forEach { v ->
                                val isSelected = montoNumerico == v
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) GradientStart.copy(alpha = 0.1f) else Color(0xFFF1F5F9))
                                        .border(
                                            if (isSelected) 1.5.dp else 0.dp,
                                            if (isSelected) GradientStart.copy(alpha = 0.4f) else Color.Transparent,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .bounceClick(onClick = { montoTexto = v.toLong().toString() })
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        formatCop(v),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (isSelected) GradientStart else TextSecondary
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        // Fila 2
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MONTOS_RAPIDOS.drop(3).forEach { v ->
                                val isSelected = montoNumerico == v
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) GradientStart.copy(alpha = 0.1f) else Color(0xFFF1F5F9))
                                        .border(
                                            if (isSelected) 1.5.dp else 0.dp,
                                            if (isSelected) GradientStart.copy(alpha = 0.4f) else Color.Transparent,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .bounceClick(onClick = { montoTexto = v.toLong().toString() })
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        formatCop(v),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (isSelected) GradientStart else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── Descripción ──
            StaggeredAnimatedItem(index = 2) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(GradientStart.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Description, null, Modifier.size(20.dp), tint = GradientStart)
                            }
                            Text("Descripción (Opcional)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        }

                        Spacer(Modifier.height(14.dp))

                        BasicTextField(
                            value = descripcion,
                            onValueChange = { if (it.length <= 200) descripcion = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 80.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFF1F5F9))
                                .border(1.dp, BorderColor, RoundedCornerShape(14.dp))
                                .padding(16.dp),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                            decorationBox = { inner ->
                                Box {
                                    if (descripcion.isEmpty()) {
                                        Text(
                                            "Ej: Servicio técnico, Consultoría, Producto sin inventario...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextMuted.copy(alpha = 0.5f)
                                        )
                                    }
                                    inner()
                                }
                            }
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "${descripcion.length}/200",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.End
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── Método de Pago ──
            StaggeredAnimatedItem(index = 3) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFF59E0B).copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.CreditCard, null, Modifier.size(20.dp), tint = Color(0xFFF59E0B))
                            }
                            Text("Método de Pago", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        }

                        Spacer(Modifier.height(14.dp))

                        // Fila 1
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            metodos.take(2).forEach { m ->
                                PremiumMetodoPagoChip(
                                    metodo = m,
                                    isSelected = metodoPago == m.id,
                                    onClick = { metodoPago = m.id },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        // Fila 2
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            metodos.drop(2).forEach { m ->
                                PremiumMetodoPagoChip(
                                    metodo = m,
                                    isSelected = metodoPago == m.id,
                                    onClick = { metodoPago = m.id },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Resumen + Botones ──
            StaggeredAnimatedItem(index = 4) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        // Resumen
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = TextSecondary)
                            Text(
                                formatCop(montoNumerico),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 24.sp),
                                color = if (montoNumerico > 0) GradientStart else TextMuted
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Método", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            Text(
                                metodos.first { it.id == metodoPago }.titulo,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = TextSecondary
                            )
                        }

                        Spacer(Modifier.height(16.dp))
                        HorizontalDivider(color = BorderColor)
                        Spacer(Modifier.height(16.dp))

                        // Botones
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Limpiar
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(1.5.dp, BorderColor, RoundedCornerShape(14.dp))
                                    .bounceClick(onClick = { limpiar() }),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.Close, null, Modifier.size(18.dp), tint = TextSecondary)
                                    Text("Limpiar", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = TextSecondary)
                                }
                            }

                            // Registrar
                            Button(
                                onClick = { if (!procesando && montoNumerico > 0) registrarVenta() },
                                modifier = Modifier.weight(1.5f).height(50.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                contentPadding = PaddingValues(0.dp),
                                enabled = montoNumerico > 0 && !procesando
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            if (montoNumerico > 0 && !procesando)
                                                Brush.linearGradient(listOf(GradientStart, GradientEnd))
                                            else
                                                Brush.linearGradient(listOf(Color(0xFFE2E8F0), Color(0xFFE2E8F0)))
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Check, null, Modifier.size(20.dp),
                                            tint = if (montoNumerico > 0 && !procesando) Color.White else TextMuted
                                        )
                                        Text(
                                            if (procesando) "Procesando..." else "Registrar",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (montoNumerico > 0 && !procesando) Color.White else TextMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── Tip Card ──
            StaggeredAnimatedItem(index = 5) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = GradientStart.copy(alpha = 0.06f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(GradientStart.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Info, null, Modifier.size(18.dp), tint = GradientStart)
                        }
                        Text(
                            "Úsala para registrar ventas de servicios, productos no inventariados o cualquier ingreso que no esté en tu catálogo.",
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                            color = GradientStart.copy(alpha = 0.8f),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
        }

        // ── Overlay de Éxito ──
        AnimatedVisibility(
            visible = showExito,
            enter = fadeIn() + scaleIn(initialScale = 0.8f),
            exit = fadeOut() + scaleOut(targetScale = 0.8f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(AccentGreen.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Check, null, Modifier.size(36.dp), tint = AccentGreen)
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "¡Venta Registrada!",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            formatCop(exitoMonto),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 28.sp),
                            color = AccentGreen
                        )
                    }
                }
            }
        }
    }
}

// ─── Premium Método de Pago Chip ─────────────────────────────────

@Composable
private fun PremiumMetodoPagoChip(
    metodo: MetodoPagoRapido,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isSelected)
                    Brush.linearGradient(listOf(GradientStart.copy(alpha = 0.08f), GradientEnd.copy(alpha = 0.08f)))
                else
                    Brush.linearGradient(listOf(Color(0xFFF8F9FC), Color(0xFFF8F9FC)))
            )
            .border(
                if (isSelected) 2.dp else 1.dp,
                if (isSelected) GradientStart.copy(alpha = 0.5f) else BorderColor,
                RoundedCornerShape(14.dp)
            )
            .bounceClick(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (isSelected) GradientStart.copy(alpha = 0.15f) else Color(0xFFE2E8F0).copy(alpha = 0.5f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    metodo.icon, null, Modifier.size(18.dp),
                    tint = if (isSelected) GradientStart else TextMuted
                )
            }
            Text(
                metodo.titulo,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (isSelected) GradientStart else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (isSelected) {
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(GradientStart),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Check, null, Modifier.size(12.dp), tint = Color.White)
                }
            }
        }
    }
}
