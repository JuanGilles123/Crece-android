package com.example.crece.ui.screens.dashboard

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.crece.data.models.Producto
import com.example.crece.data.models.Venta
import com.example.crece.data.models.VentaItem
import com.example.crece.data.models.VentaItemUpdateDto
import com.example.crece.data.repository.ProductosRepository
import com.example.crece.data.repository.VentasRepository
import com.example.crece.ui.auth.AuthViewModel
import com.example.crece.ui.components.LottieLoading
import com.example.crece.ui.components.ReciboFacturaDialog
import com.example.crece.ui.components.ReciboFacturaInput
import com.example.crece.ui.components.ReciboFacturaItem
import com.example.crece.ui.components.StaggeredAnimatedItem
import com.example.crece.ui.components.bounceClick
import com.example.crece.util.formatCop
import com.example.crece.util.formatFechaVenta
import com.example.crece.util.localDateFromIso
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

// ── Design tokens ──────────────────────────────────────────────
private val GradientStart = Color(0xFF667EEA)
private val GradientEnd = Color(0xFF764BA2)
private val BgColor = Color(0xFFF8F9FC)
private val CardBg = Color.White
private val TextPrimary = Color(0xFF1E293B)
private val TextSecondary = Color(0xFF64748B)
private val TextMuted = Color(0xFF94A3B8)
private val BorderColor = Color(0xFFE2E8F0)
private val AccentGreen = Color(0xFF10B981)
private val AccentOrange = Color(0xFFF59E0B)
private val AccentPurple = Color(0xFF7C3AED)
private val AccentRed = Color(0xFFEF4444)
private val AccentBlue = Color(0xFF3B82F6)
private val PremiumGradient = Brush.horizontalGradient(listOf(GradientStart, GradientEnd))

// ── Data helpers ───────────────────────────────────────────────
private data class ItemDevolucion(val id: String, val nombre: String, val precioVenta: Double, val qtyVendida: Double, var qty: Double)
private data class ItemCambioNuevo(val id: String, val nombre: String, val precioVenta: Double, val stockDisponible: Double, var qty: Double)

// ═══════════════════════════════════════════════════════════════
//  PANTALLA PRINCIPAL
// ═══════════════════════════════════════════════════════════════
@Composable
fun HistorialVentasContent(authViewModel: AuthViewModel) {
    val orgId = authViewModel.state.value.orgId
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var ventas by remember { mutableStateOf<List<Venta>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var busqueda by remember { mutableStateOf("") }
    var filtroFecha by remember { mutableStateOf("todos") }
    var ventaVer by remember { mutableStateOf<Venta?>(null) }
    var ventaImprimir by remember { mutableStateOf<Venta?>(null) }
    var ventaDevolver by remember { mutableStateOf<Venta?>(null) }
    var ventaCambio by remember { mutableStateOf<Venta?>(null) }

    LaunchedEffect(orgId) {
        if (orgId == null) { loading = false; return@LaunchedEffect }
        loading = true
        ventas = withContext(Dispatchers.IO) { VentasRepository.fetchVentas(orgId, 500, 30) }
        loading = false
    }

    fun refetch() {
        if (orgId == null) return
        scope.launch {
            loading = true
            ventas = withContext(Dispatchers.IO) { VentasRepository.fetchVentas(orgId, 500, 30) }
            loading = false
        }
    }

    val ventasFiltradas = remember(ventas, busqueda, filtroFecha) {
        var list = ventas
        if (busqueda.isNotBlank()) {
            val t = busqueda.lowercase()
            list = list.filter { v ->
                v.numeroVenta?.lowercase()?.contains(t) == true ||
                v.id.lowercase().contains(t) ||
                v.metodoPago.lowercase().contains(t) ||
                v.items.any { it.nombre.lowercase().contains(t) }
            }
        }
        if (filtroFecha != "todos") {
            val cal = Calendar.getInstance()
            val hoy = "%04d-%02d-%02d".format(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
            list = when (filtroFecha) {
                "hoy" -> list.filter { localDateFromIso(it.createdAt) == hoy }
                "ayer" -> {
                    cal.add(Calendar.DAY_OF_MONTH, -1)
                    val ayer = "%04d-%02d-%02d".format(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
                    list.filter { localDateFromIso(it.createdAt) == ayer }
                }
                "semana" -> {
                    cal.add(Calendar.DAY_OF_MONTH, -7)
                    val desde = "%04d-%02d-%02d".format(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
                    list.filter { (localDateFromIso(it.createdAt) ?: "") >= desde }
                }
                "mes" -> {
                    cal.add(Calendar.MONTH, -1)
                    val desde = "%04d-%02d-%02d".format(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
                    list.filter { (localDateFromIso(it.createdAt) ?: "") >= desde }
                }
                else -> list
            }
        }
        list
    }

    val state = authViewModel.state.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
    ) {
        // ── Gradient Header ──────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(GradientStart.copy(alpha = 0.08f), Color.Transparent)
                    )
                )
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PremiumGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Receipt,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = Color.White
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                "Historial de Ventas",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp
                                ),
                                color = TextPrimary
                            )
                            Box(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .width(48.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(PremiumGradient)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Gestiona devoluciones, cambios y reimprime recibos",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        modifier = Modifier.padding(start = 52.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CardBg)
                        .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                        .bounceClick(onClick = { refetch() }),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = "Actualizar",
                        modifier = Modifier.size(20.dp),
                        tint = TextSecondary
                    )
                }
            }
        }

        // ── Resumen rápido ───────────────────────────────────────
        if (!loading && ventasFiltradas.isNotEmpty()) {
            val totalVentas = ventasFiltradas.sumOf { it.total }
            val cantVentas = ventasFiltradas.size
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PremiumMiniStat(
                    label = "Ventas",
                    value = "$cantVentas",
                    color = AccentBlue,
                    modifier = Modifier.weight(1f)
                )
                PremiumMiniStat(
                    label = "Total",
                    value = formatCop(totalVentas),
                    color = AccentGreen,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(12.dp))
        }

        // ── Search bar ───────────────────────────────────────────
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(14.dp),
            color = CardBg,
            border = BorderStroke(1.dp, BorderColor),
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Search, null, tint = TextMuted, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                BasicTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                    decorationBox = { inner ->
                        Box {
                            if (busqueda.isEmpty()) {
                                Text(
                                    "Buscar por ID, producto o método...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted
                                )
                            }
                            inner()
                        }
                    }
                )
                if (busqueda.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF1F5F9))
                            .clickable { busqueda = "" },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Close, null, Modifier.size(14.dp), tint = TextMuted)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // ── Filter chips ─────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "todos" to "Todas",
                "hoy" to "Hoy",
                "ayer" to "Ayer",
                "semana" to "Semana",
                "mes" to "Mes"
            ).forEach { (key, label) ->
                val selected = filtroFecha == key
                val bgColor by animateColorAsState(
                    targetValue = if (selected) GradientStart.copy(alpha = 0.12f) else CardBg,
                    animationSpec = tween(200),
                    label = "chipBg"
                )
                val borderCol by animateColorAsState(
                    targetValue = if (selected) GradientStart.copy(alpha = 0.4f) else BorderColor,
                    animationSpec = tween(200),
                    label = "chipBorder"
                )
                val textCol by animateColorAsState(
                    targetValue = if (selected) GradientStart else TextMuted,
                    animationSpec = tween(200),
                    label = "chipText"
                )
                Surface(
                    onClick = { filtroFecha = key },
                    shape = RoundedCornerShape(10.dp),
                    color = bgColor,
                    border = BorderStroke(1.dp, borderCol)
                ) {
                    Text(
                        label,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = textCol
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Contenido ────────────────────────────────────────────
        if (loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                LottieLoading(size = 80.dp)
            }
        } else if (ventasFiltradas.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(GradientStart.copy(alpha = 0.1f), Color.Transparent)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.History,
                            null,
                            Modifier.size(36.dp),
                            tint = TextMuted
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "No se encontraron ventas",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = TextSecondary
                    )
                    Text(
                        "Intenta cambiar el filtro o la búsqueda",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(ventasFiltradas) { index, venta ->
                    StaggeredAnimatedItem(index = index) {
                        PremiumVentaCard(
                            venta = venta,
                            onVer = { ventaVer = venta },
                            onImprimir = { ventaImprimir = venta },
                            onDevolver = { ventaDevolver = venta },
                            onCambiar = { ventaCambio = venta }
                        )
                    }
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }

    // ── Diálogos ─────────────────────────────────────────────
    ventaVer?.let { v ->
        PremiumDetallesDialog(venta = v, onDismiss = { ventaVer = null })
    }

    ventaImprimir?.let { v ->
        val items = v.items.map { ReciboFacturaItem(it.nombre, it.cantidadEffective.toInt(), it.precioTotal) }
        val input = ReciboFacturaInput(
            items = items,
            subtotal = v.total,
            total = v.total,
            metodoPago = v.metodoPago,
            pagoCliente = v.pagoCliente ?: v.total,
            cambio = 0.0,
            reciboId = v.id,
            ordenNumero = v.numeroVenta ?: v.id.take(8),
            fechaHora = formatFechaVenta(v.createdAt),
            detallesPagoMixto = null
        )
        ReciboFacturaDialog(
            input = input,
            negocioNombre = state.profile?.fullName ?: state.organization?.name ?: "Negocio",
            direccion = state.organization?.name ?: "",
            telefono = state.profile?.phone ?: state.user?.email ?: "",
            email = state.user?.email ?: "",
            onCerrar = { ventaImprimir = null }
        )
    }

    ventaDevolver?.let { v ->
        PremiumModalDevolucion(
            venta = v,
            onConfirmar = { venta, items ->
                scope.launch {
                    val ok = procesarDevolucion(venta, items)
                    if (ok) {
                        Toast.makeText(context, "Devolución procesada", Toast.LENGTH_SHORT).show()
                        ventaDevolver = null
                        refetch()
                    } else {
                        Toast.makeText(context, "Error al procesar devolución", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onCancelar = { ventaDevolver = null }
        )
    }

    ventaCambio?.let { v ->
        PremiumModalCambio(
            venta = v,
            orgId = orgId ?: "",
            onConfirmar = { venta, itemsCambiar, itemsNuevos ->
                scope.launch {
                    val ok = procesarCambio(venta, itemsCambiar, itemsNuevos)
                    if (ok) {
                        Toast.makeText(context, "Cambio procesado", Toast.LENGTH_SHORT).show()
                        ventaCambio = null
                        refetch()
                    } else {
                        Toast.makeText(context, "Error al procesar cambio", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onCancelar = { ventaCambio = null }
        )
    }
}

// ═══════════════════════════════════════════════════════════════
//  COMPONENTES PREMIUM
// ═══════════════════════════════════════════════════════════════

@Composable
private fun PremiumMiniStat(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.15f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Spacer(Modifier.width(6.dp))
            Text(
                value,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ── Tarjeta de venta premium ─────────────────────────────────
@Composable
private fun PremiumVentaCard(
    venta: Venta,
    onVer: () -> Unit,
    onImprimir: () -> Unit,
    onDevolver: () -> Unit,
    onCambiar: () -> Unit
) {
    val puedeAccion = venta.total > 0 && venta.items.isNotEmpty()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Column {
            // Gradient accent top
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(PremiumGradient)
            )

            Column(Modifier.padding(16.dp)) {
                // Cabecera: número + total
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(GradientStart.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.ShoppingBag,
                                    null,
                                    Modifier.size(16.dp),
                                    tint = GradientStart
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    "Venta #${venta.numeroVenta ?: venta.id.take(8)}",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.CalendarMonth,
                                        null,
                                        Modifier.size(12.dp),
                                        tint = TextMuted
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        formatFechaVenta(venta.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }

                    // Total con fondo degradado
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AccentGreen.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, AccentGreen.copy(alpha = 0.2f))
                    ) {
                        Text(
                            formatCop(venta.total),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = AccentGreen
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Método de pago chip
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AccentBlue.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.15f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(AccentBlue)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            venta.metodoPago,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = AccentBlue
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Productos
                HorizontalDivider(color = BorderColor, thickness = 0.5.dp)
                Spacer(Modifier.height(8.dp))

                Text(
                    "${venta.items.size} producto(s)",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextSecondary
                )
                Spacer(Modifier.height(4.dp))
                venta.items.take(3).forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 1.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "${item.nombre} x${item.cantidadEffective.toInt()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            formatCop(item.precioUnitarioEffective * item.cantidadEffective),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = TextSecondary
                        )
                    }
                }
                if (venta.items.size > 3) {
                    Text(
                        "+${venta.items.size - 3} más",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Spacer(Modifier.height(12.dp))

                // Botones de acción
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PremiumActionChip(
                        icon = Icons.Default.Visibility,
                        label = "Ver",
                        color = AccentBlue,
                        onClick = onVer
                    )
                    PremiumActionChip(
                        icon = Icons.Default.Print,
                        label = "Imprimir",
                        color = TextSecondary,
                        onClick = onImprimir
                    )
                    if (puedeAccion) {
                        PremiumActionChip(
                            icon = Icons.Default.Refresh,
                            label = "Devolver",
                            color = AccentOrange,
                            onClick = onDevolver
                        )
                        PremiumActionChip(
                            icon = Icons.Default.SwapHoriz,
                            label = "Cambiar",
                            color = AccentPurple,
                            onClick = onCambiar
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PremiumActionChip(icon: ImageVector, label: String, color: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.bounceClick(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.15f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, Modifier.size(14.dp), tint = color)
            Spacer(Modifier.width(4.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = color
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════
//  DIÁLOGO DETALLES PREMIUM
// ═══════════════════════════════════════════════════════════════
@Composable
private fun PremiumDetallesDialog(venta: Venta, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.92f),
            shape = RoundedCornerShape(20.dp),
            color = CardBg,
            shadowElevation = 8.dp
        ) {
            Column {
                // Header gradient
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(GradientStart, GradientEnd)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Receipt, null, Modifier.size(18.dp), tint = Color.White)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        "Detalles de Venta",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Text(
                                        "#${venta.numeroVenta ?: venta.id.take(8)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.2f))
                                    .clickable { onDismiss() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Close, null, Modifier.size(16.dp), tint = Color.White)
                            }
                        }
                    }
                }

                // Contenido
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Info cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PremiumInfoCard(
                            label = "Fecha",
                            value = formatFechaVenta(venta.createdAt),
                            icon = Icons.Default.CalendarMonth,
                            color = AccentBlue,
                            modifier = Modifier.weight(1f)
                        )
                        PremiumInfoCard(
                            label = "Método",
                            value = venta.metodoPago,
                            icon = Icons.Default.Receipt,
                            color = AccentPurple,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    // Total card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = AccentGreen.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, AccentGreen.copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Total",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = TextSecondary
                            )
                            Text(
                                formatCop(venta.total),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = AccentGreen
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Productos
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(GradientStart.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.ShoppingBag, null, Modifier.size(14.dp), tint = GradientStart)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Productos",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    venta.items.forEachIndexed { idx, item ->
                        val cant = item.cantidadEffective
                        val prec = item.precioUnitarioEffective
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = if (idx < venta.items.size - 1) 6.dp else 0.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = BgColor,
                            border = BorderStroke(0.5.dp, BorderColor)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(GradientStart.copy(alpha = 0.08f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "${cant.toInt()}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = GradientStart
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        item.nombre,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${formatCop(prec)} c/u",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                                Text(
                                    formatCop(prec * cant),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    // Botón cerrar
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F5F9)),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Text("Cerrar", color = TextSecondary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun PremiumInfoCard(label: String, value: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.12f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(icon, null, Modifier.size(18.dp), tint = color)
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(
                value,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════
//  MODAL DEVOLUCIÓN PREMIUM
// ═══════════════════════════════════════════════════════════════
@Composable
private fun PremiumModalDevolucion(
    venta: Venta,
    onConfirmar: (Venta, List<ItemDevolucion>) -> Unit,
    onCancelar: () -> Unit
) {
    val itemsAgrupados = remember(venta) {
        venta.items.groupBy { it.id ?: it.nombre }.map { (_, list) ->
            val first = list.first()
            val qty = list.sumOf { it.cantidadEffective }
            ItemDevolucion(
                id = first.id ?: first.nombre,
                nombre = first.nombre,
                precioVenta = first.precioUnitarioEffective,
                qtyVendida = qty,
                qty = qty
            )
        }
    }
    var seleccionados by remember { mutableStateOf<List<ItemDevolucion>>(emptyList()) }

    fun toggle(item: ItemDevolucion) {
        seleccionados = if (seleccionados.any { it.id == item.id }) seleccionados.filter { it.id != item.id }
        else seleccionados + item.copy(qty = item.qtyVendida)
    }

    fun actualizarCantidad(id: String, nueva: Double) {
        seleccionados = seleccionados.map {
            if (it.id == id) {
                val orig = itemsAgrupados.find { o -> o.id == id } ?: it
                it.copy(qty = nueva.coerceIn(1.0, orig.qtyVendida))
            } else it
        }
    }

    val totalDev = seleccionados.sumOf { it.precioVenta * it.qty }

    Dialog(
        onDismissRequest = onCancelar,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.92f),
            shape = RoundedCornerShape(20.dp),
            color = CardBg,
            shadowElevation = 8.dp
        ) {
            Column {
                // Header gradient naranja
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(AccentOrange, Color(0xFFEF4444))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Refresh, null, Modifier.size(18.dp), tint = Color.White)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    "Procesar Devolución",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    "Selecciona los productos a devolver",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                                .clickable { onCancelar() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Close, null, Modifier.size(16.dp), tint = Color.White)
                        }
                    }
                }

                Column(Modifier.padding(20.dp)) {
                    itemsAgrupados.forEach { item ->
                        val sel = seleccionados.find { it.id == item.id }
                        val isSelected = sel != null

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .bounceClick(onClick = { toggle(item) }),
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) AccentOrange.copy(alpha = 0.06f) else BgColor,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) AccentOrange.copy(alpha = 0.3f) else BorderColor
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { toggle(item) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = AccentOrange,
                                        uncheckedColor = TextMuted
                                    )
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        item.nombre,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = TextPrimary
                                    )
                                    Text(
                                        "${formatCop(item.precioVenta)} · Cant. vendida: ${item.qtyVendida.toInt()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                                if (isSelected && sel != null) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        PremiumQtyButton("-") { actualizarCantidad(item.id, sel.qty - 1) }
                                        Text(
                                            "${sel.qty.toInt()}",
                                            modifier = Modifier.padding(horizontal = 10.dp),
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = TextPrimary
                                        )
                                        PremiumQtyButton("+") { actualizarCantidad(item.id, sel.qty + 1) }
                                    }
                                }
                            }
                        }
                    }

                    if (seleccionados.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = AccentGreen.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, AccentGreen.copy(alpha = 0.2f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Total a devolver:",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = TextSecondary
                                )
                                Text(
                                    formatCop(totalDev),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = AccentGreen
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Botones
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCancelar,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderColor)
                        ) {
                            Text("Cancelar", color = TextSecondary)
                        }

                        Button(
                            onClick = { if (seleccionados.isNotEmpty()) onConfirmar(venta, seleccionados) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            enabled = seleccionados.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentOrange,
                                disabledContainerColor = Color(0xFFE2E8F0)
                            ),
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Icon(Icons.Default.Refresh, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Devolver", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PremiumQtyButton(text: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.bounceClick(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = CardBg,
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Box(
            modifier = Modifier.size(30.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════
//  MODAL CAMBIO PREMIUM
// ═══════════════════════════════════════════════════════════════
@Composable
private fun PremiumModalCambio(
    venta: Venta,
    orgId: String,
    onConfirmar: (Venta, List<ItemDevolucion>, List<ItemCambioNuevo>) -> Unit,
    onCancelar: () -> Unit
) {
    var paso by remember { mutableStateOf(1) }
    var productos by remember { mutableStateOf<List<Producto>>(emptyList()) }
    var busquedaProd by remember { mutableStateOf("") }

    LaunchedEffect(orgId) {
        if (orgId.isNotBlank()) productos = withContext(Dispatchers.IO) { ProductosRepository.fetchProductos(orgId) }
    }

    val itemsAgrupados = remember(venta) {
        venta.items.groupBy { it.id ?: it.nombre }.map { (_, list) ->
            val first = list.first()
            ItemDevolucion(first.id ?: first.nombre, first.nombre, first.precioUnitarioEffective, list.sumOf { it.cantidadEffective }, list.sumOf { it.cantidadEffective })
        }
    }
    var itemsACambiar by remember { mutableStateOf<List<ItemDevolucion>>(emptyList()) }
    var itemsNuevos by remember { mutableStateOf<List<ItemCambioNuevo>>(emptyList()) }

    fun toggleCambio(item: ItemDevolucion) {
        itemsACambiar = if (itemsACambiar.any { it.id == item.id }) itemsACambiar.filter { it.id != item.id }
        else itemsACambiar + item.copy(qty = item.qtyVendida)
    }

    val totalCambiar = itemsACambiar.sumOf { it.precioVenta * it.qty }
    val productosFiltrados = remember(productos, busquedaProd) {
        if (busquedaProd.isBlank()) productos
        else productos.filter { it.nombre.contains(busquedaProd, ignoreCase = true) || (it.codigo?.contains(busquedaProd, ignoreCase = true) == true) }
    }
    val totalNuevo = itemsNuevos.sumOf { it.precioVenta * it.qty }
    val diferencia = totalNuevo - totalCambiar

    Dialog(
        onDismissRequest = onCancelar,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 620.dp),
            shape = RoundedCornerShape(20.dp),
            color = CardBg,
            shadowElevation = 8.dp
        ) {
            Column {
                // Header gradient púrpura
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(AccentPurple, GradientEnd)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.SwapHoriz, null, Modifier.size(18.dp), tint = Color.White)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    "Cambio de Productos",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    if (paso == 1) "Paso 1: Selecciona productos a cambiar"
                                    else "Paso 2: Selecciona productos nuevos",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                                .clickable { onCancelar() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Close, null, Modifier.size(16.dp), tint = Color.White)
                        }
                    }
                }

                // Step indicator
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StepDot(active = true, completed = paso > 1)
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(2.dp)
                            .background(if (paso > 1) AccentPurple else BorderColor)
                    )
                    StepDot(active = paso == 2, completed = false)
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    if (paso == 1) {
                        // Paso 1: Seleccionar productos a cambiar
                        itemsAgrupados.forEach { item ->
                            val sel = itemsACambiar.find { it.id == item.id }
                            val isSelected = sel != null

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                                    .bounceClick(onClick = { toggleCambio(item) }),
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) AccentPurple.copy(alpha = 0.06f) else BgColor,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) AccentPurple.copy(alpha = 0.3f) else BorderColor
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = isSelected,
                                        onCheckedChange = { toggleCambio(item) },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = AccentPurple,
                                            uncheckedColor = TextMuted
                                        )
                                    )
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            item.nombre,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                            color = TextPrimary
                                        )
                                        Text(
                                            "${formatCop(item.precioVenta)} · Cant. vendida: ${item.qtyVendida.toInt()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted
                                        )
                                    }
                                }
                            }
                        }
                        if (itemsACambiar.isNotEmpty()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = AccentPurple.copy(alpha = 0.06f),
                                border = BorderStroke(1.dp, AccentPurple.copy(alpha = 0.15f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Total a cambiar:", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                    Text(
                                        formatCop(totalCambiar),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = AccentPurple
                                    )
                                }
                            }
                        }
                    } else {
                        // Paso 2: Buscar y seleccionar productos nuevos
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = BgColor,
                            border = BorderStroke(1.dp, BorderColor)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Search, null, Modifier.size(18.dp), tint = TextMuted)
                                Spacer(Modifier.width(8.dp))
                                BasicTextField(
                                    value = busquedaProd,
                                    onValueChange = { busquedaProd = it },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                                    decorationBox = { inner ->
                                        Box {
                                            if (busquedaProd.isEmpty()) Text("Buscar producto...", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                                            inner()
                                        }
                                    }
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // Info total a cambiar
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = AccentPurple.copy(alpha = 0.06f)
                        ) {
                            Text(
                                "Total a cambiar: ${formatCop(totalCambiar)}",
                                modifier = Modifier.padding(10.dp),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = AccentPurple
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        productosFiltrados.take(15).forEach { p ->
                            val yaSel = itemsNuevos.find { it.id == p.id }
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 6.dp)
                                    .bounceClick(onClick = {
                                        if (yaSel == null) {
                                            itemsNuevos = itemsNuevos + ItemCambioNuevo(p.id, p.nombre, p.precioVenta, p.stock ?: 0.0, 1.0)
                                        }
                                    }),
                                shape = RoundedCornerShape(12.dp),
                                color = if (yaSel != null) AccentGreen.copy(alpha = 0.06f) else BgColor,
                                border = BorderStroke(
                                    1.dp,
                                    if (yaSel != null) AccentGreen.copy(alpha = 0.25f) else BorderColor
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            p.nombre,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "${formatCop(p.precioVenta)} · Stock: ${(p.stock ?: 0).toInt()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted
                                        )
                                    }
                                    if (yaSel != null) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(AccentGreen),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Check, null, Modifier.size(14.dp), tint = Color.White)
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // Resumen
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = BgColor,
                            border = BorderStroke(1.dp, BorderColor)
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Total productos nuevos:", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Text(
                                        formatCop(totalNuevo),
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = AccentGreen
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                HorizontalDivider(color = BorderColor, thickness = 0.5.dp)
                                Spacer(Modifier.height(4.dp))
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Diferencia:", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = TextPrimary)
                                    Text(
                                        when {
                                            diferencia > 0 -> "Cliente paga: ${formatCop(diferencia)}"
                                            diferencia < 0 -> "Cliente recibe: ${formatCop(-diferencia)}"
                                            else -> "Total equivalente"
                                        },
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = when {
                                            diferencia > 0 -> AccentRed
                                            diferencia < 0 -> AccentGreen
                                            else -> TextSecondary
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Botones footer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancelar,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderColor)
                    ) {
                        Text("Cancelar", color = TextSecondary)
                    }

                    if (paso == 2) {
                        OutlinedButton(
                            onClick = { paso = 1 },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, AccentPurple.copy(alpha = 0.3f))
                        ) {
                            Text("Atrás", color = AccentPurple)
                        }
                    }

                    Button(
                        onClick = {
                            when (paso) {
                                1 -> if (itemsACambiar.isNotEmpty()) paso = 2
                                2 -> if (itemsNuevos.isNotEmpty()) onConfirmar(venta, itemsACambiar, itemsNuevos)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        enabled = if (paso == 1) itemsACambiar.isNotEmpty() else itemsNuevos.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentPurple,
                            disabledContainerColor = Color(0xFFE2E8F0)
                        ),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Icon(
                            if (paso == 1) Icons.Default.SwapHoriz else Icons.Default.Check,
                            null,
                            Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (paso == 1) "Continuar" else "Confirmar",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepDot(active: Boolean, completed: Boolean) {
    val bgColor = when {
        completed -> AccentPurple
        active -> AccentPurple
        else -> BorderColor
    }
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        if (completed) {
            Icon(Icons.Default.Check, null, Modifier.size(14.dp), tint = Color.White)
        } else {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (active) Color.White else TextMuted)
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════
//  FUNCIONES DE PROCESAMIENTO
// ═══════════════════════════════════════════════════════════════
private suspend fun procesarDevolucion(venta: Venta, itemsDevolver: List<ItemDevolucion>): Boolean {
    val totalDev = itemsDevolver.sumOf { it.precioVenta * it.qty }
    val itemsOriginales = venta.items
    val devolverMap = itemsDevolver.associate { it.id to it.qty }
    val itemsActualizados = itemsOriginales.mapNotNull { it ->
        val cantDev = devolverMap[it.id ?: it.nombre] ?: 0.0
        val cantOrig = it.cantidadEffective
        val restante = cantOrig - cantDev
        if (restante > 0) it.copy(cantidad = restante, precioTotal = it.precioUnitarioEffective * restante) else null
    }
    val nuevoTotal = itemsActualizados.sumOf { it.precioTotal }
    val updateItems = itemsActualizados.map {
        VentaItemUpdateDto(
            id = it.id ?: it.nombre,
            nombre = it.nombre,
            precioVenta = it.precioUnitarioEffective,
            precio = it.precioUnitarioEffective,
            qty = it.cantidadEffective
        )
    }
    val ok = VentasRepository.updateVenta(venta.id, updateItems, nuevoTotal)
    if (ok) {
        for (item in itemsDevolver) {
            val prod = ProductosRepository.fetchProducto(item.id)
            if (prod != null) {
                ProductosRepository.updateStock(item.id, (prod.stock ?: 0.0) + item.qty)
            }
        }
    }
    return ok
}

private suspend fun procesarCambio(venta: Venta, itemsACambiar: List<ItemDevolucion>, itemsNuevos: List<ItemCambioNuevo>): Boolean {
    val itemsOriginales = venta.items
    val cambiarMap = itemsACambiar.associate { it.id to it.qty }
    val itemsRestantes = itemsOriginales.mapNotNull { it ->
        val cant = cambiarMap[it.id ?: it.nombre] ?: 0.0
        val restante = it.cantidadEffective - cant
        if (restante > 0) it.copy(cantidad = restante, precioTotal = it.precioUnitarioEffective * restante) else null
    }
    val itemsFinales = itemsRestantes.toMutableList()
    for (n in itemsNuevos) {
        val exist = itemsFinales.find { (it.id ?: it.nombre) == n.id }
        if (exist != null) {
            val idx = itemsFinales.indexOf(exist)
            val newQty = exist.cantidadEffective + n.qty
            itemsFinales[idx] = exist.copy(cantidad = newQty, precioTotal = exist.precioUnitarioEffective * newQty)
        } else {
            itemsFinales.add(
                VentaItem(id = n.id, nombre = n.nombre, cantidad = n.qty, precioUnitario = n.precioVenta, precioTotal = n.precioVenta * n.qty)
            )
        }
    }
    val nuevoTotal = itemsFinales.sumOf { it.precioTotal }
    val updateItems = itemsFinales.map {
        VentaItemUpdateDto(
            id = it.id ?: it.nombre,
            nombre = it.nombre,
            precioVenta = it.precioUnitarioEffective,
            precio = it.precioUnitarioEffective,
            qty = it.cantidadEffective
        )
    }
    val ok = VentasRepository.updateVenta(venta.id, updateItems, nuevoTotal)
    if (ok) {
        for (item in itemsACambiar) {
            val prod = ProductosRepository.fetchProducto(item.id)
            if (prod != null) ProductosRepository.updateStock(item.id, (prod.stock ?: 0.0) + item.qty)
        }
        for (item in itemsNuevos) {
            val prod = ProductosRepository.fetchProducto(item.id)
            if (prod != null) ProductosRepository.updateStock(item.id, (prod.stock ?: 0.0) - item.qty)
        }
    }
    return ok
}
