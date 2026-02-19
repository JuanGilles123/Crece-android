package com.example.crece.ui.screens.dashboard

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.crece.data.repository.CierreCajaHistorialRow
import com.example.crece.data.repository.CierreCajaRepository
import com.example.crece.ui.auth.AuthViewModel
import com.example.crece.ui.components.LottieLoading
import com.example.crece.ui.components.StaggeredAnimatedItem
import com.example.crece.ui.components.animatedCopValue
import com.example.crece.ui.components.animatedIntValue
import com.example.crece.ui.components.bounceClick
import com.example.crece.util.formatCop
import com.example.crece.util.formatFechaCierre
import com.example.crece.util.formatFechaVenta
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

// ── Design Tokens ──────────────────────────────────────────
private val GradientStart = Color(0xFF667EEA)
private val GradientEnd = Color(0xFF764BA2)
private val BgColor = Color(0xFFF8F9FC)
private val CardBg = Color.White
private val TextPrimary = Color(0xFF1E293B)
private val TextSecondary = Color(0xFF64748B)
private val TextMuted = Color(0xFF94A3B8)
private val BorderColor = Color(0xFFE2E8F0)
private val AccentGreen = Color(0xFF10B981)
private val AccentBlue = Color(0xFF3B82F6)
private val AccentRed = Color(0xFFEF4444)
private val AccentPurple = Color(0xFF7C3AED)
private val PremiumGradient = Brush.horizontalGradient(listOf(GradientStart, GradientEnd))

@Composable
fun HistorialCierresContent(authViewModel: AuthViewModel) {
    val orgId = authViewModel.state.value.orgId
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var cierres by remember { mutableStateOf<List<CierreCajaHistorialRow>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var busqueda by remember { mutableStateOf("") }
    var cierreDetalle by remember { mutableStateOf<CierreCajaHistorialRow?>(null) }

    fun load() {
        if (orgId == null) return
        scope.launch {
            loading = true
            cierres = withContext(Dispatchers.IO) { CierreCajaRepository.fetchHistorialCierres(orgId, 200) }
            loading = false
        }
    }

    LaunchedEffect(orgId) {
        if (orgId == null) { loading = false; return@LaunchedEffect }
        load()
    }

    val cierresFiltrados = remember(cierres, busqueda) {
        if (busqueda.isBlank()) return@remember cierres
        val t = busqueda.lowercase()
        cierres.filter { c ->
            formatFechaCierre(c.createdAt).contains(t, ignoreCase = true) ||
                    (c.id?.take(8)?.lowercase()?.contains(t) == true)
        }
    }

    // ── Estadísticas generales ──
    val totalCierres = cierres.size
    val totalVentas = cierres.sumOf { it.cantidadVentas ?: 0 }
    val totalIngresado = cierres.sumOf { it.totalSistema ?: 0.0 }
    val cierresConDiferencia = cierres.count { (it.diferencia ?: 0.0) != 0.0 }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // ── Header con Gradiente + Total Acumulado ──
            item {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(GradientStart, GradientEnd),
                                    startY = 0f,
                                    endY = 600f
                                )
                            )
                            .padding(horizontal = 20.dp)
                            .padding(top = 28.dp, bottom = 28.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Historial de Cierres",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        letterSpacing = (-0.5).sp
                                    )
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Revisa todos los cierres realizados",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.2f))
                                    .bounceClick(onClick = { load() }),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Refresh,
                                    contentDescription = "Actualizar",
                                    modifier = Modifier.size(22.dp),
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // ── Total Acumulado Card ──
            item {
                StaggeredAnimatedItem(index = 0) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(top = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardBg),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(GradientStart.copy(alpha = 0.15f), GradientEnd.copy(alpha = 0.15f))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.AccountBalanceWallet,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp),
                                    tint = GradientStart
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Total acumulado registrado",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                                Text(
                                    animatedCopValue(totalIngresado),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        letterSpacing = (-0.5).sp
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // ── Stats Cards ──
            item {
                StaggeredAnimatedItem(index = 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(top = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PremiumMiniStatCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Description,
                            label = "Cierres",
                            value = animatedIntValue(totalCierres),
                            color = AccentPurple
                        )
                        PremiumMiniStatCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.ShoppingCart,
                            label = "Ventas",
                            value = animatedIntValue(totalVentas),
                            color = AccentBlue
                        )
                        PremiumMiniStatCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Warning,
                            label = "Con dif.",
                            value = animatedIntValue(cierresConDiferencia),
                            color = if (cierresConDiferencia > 0) AccentRed else AccentGreen
                        )
                    }
                }
            }

            // ── Barra de Búsqueda ──
            item {
                StaggeredAnimatedItem(index = 2) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = CardBg,
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
                    ) {
                        Row(
                            Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Search, null, Modifier.size(20.dp), tint = TextMuted)
                            Spacer(Modifier.width(12.dp))
                            BasicTextField(
                                value = busqueda,
                                onValueChange = { busqueda = it },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                decorationBox = { inner ->
                                    Box {
                                        if (busqueda.isEmpty()) {
                                            Text(
                                                "Buscar por fecha o ID...",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TextMuted
                                            )
                                        }
                                        inner()
                                    }
                                },
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary)
                            )
                        }
                    }
                }
            }

            // ── Content ──
            when {
                loading -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            LottieLoading(size = 80.dp)
                            Spacer(Modifier.height(16.dp))
                            Text(
                                "Cargando historial...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        }
                    }
                }

                cierresFiltrados.isEmpty() -> item {
                    StaggeredAnimatedItem(index = 3) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(GradientStart.copy(alpha = 0.1f), GradientEnd.copy(alpha = 0.1f))
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Description,
                                        null,
                                        Modifier.size(36.dp),
                                        tint = TextMuted
                                    )
                                }
                                Spacer(Modifier.height(16.dp))
                                Text(
                                    "No se encontraron cierres",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = TextSecondary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    if (busqueda.isNotBlank()) "Intenta con otra búsqueda" else "Aún no hay cierres de caja registrados",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }

                else -> {
                    // ── Sección título ──
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Cierres realizados",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextSecondary
                                )
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = GradientStart.copy(alpha = 0.1f)
                            ) {
                                Text(
                                    "${cierresFiltrados.size}",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = GradientStart
                                    )
                                )
                            }
                        }
                    }

                    // ── Lista de Cierres ──
                    itemsIndexed(cierresFiltrados) { index, cierre ->
                        StaggeredAnimatedItem(index = index + 3) {
                            PremiumCierreCard(
                                cierre = cierre,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                                onVerDetalles = { cierreDetalle = cierre },
                                onDescargar = {
                                    compartirCierre(context, cierre)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // ── Diálogo de Detalles ──
    if (cierreDetalle != null) {
        PremiumCierreDetalleDialog(
            cierre = cierreDetalle!!,
            onDismiss = { cierreDetalle = null },
            onDescargar = {
                compartirCierre(context, cierreDetalle!!)
                cierreDetalle = null
            }
        )
    }
}

// ── Función compartir cierre ──
private fun compartirCierre(context: android.content.Context, cierre: CierreCajaHistorialRow) {
    val texto = generarTextoCierreHistorial(cierre)
    try {
        val file = File(context.cacheDir, "cierre-caja-${cierre.id?.take(8) ?: "temp"}.txt")
        file.writeText(texto)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Compartir cierre de caja"))
        Toast.makeText(context, "Archivo generado", Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        Toast.makeText(context, "Error al generar archivo", Toast.LENGTH_SHORT).show()
    }
}

// ═══════════════════════════════════════════════════════════
// ── COMPONENTES PREMIUM ────────────────────────────────────
// ═══════════════════════════════════════════════════════════

@Composable
private fun PremiumMiniStatCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    value: String,
    color: Color
) {
    Card(
        modifier = modifier.shadow(4.dp, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, Modifier.size(18.dp), tint = color)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PremiumCierreCard(
    cierre: CierreCajaHistorialRow,
    modifier: Modifier = Modifier,
    onVerDetalles: () -> Unit,
    onDescargar: () -> Unit
) {
    val diferencia = cierre.diferencia ?: 0.0
    val cuadra = diferencia == 0.0
    val esSobrante = diferencia > 0

    val statusColor = when {
        cuadra -> AccentGreen
        esSobrante -> AccentBlue
        else -> AccentRed
    }
    val statusText = when {
        cuadra -> "Cuadra"
        esSobrante -> "Sobrante"
        else -> "Faltante"
    }
    val statusIcon = when {
        cuadra -> Icons.Default.CheckCircle
        esSobrante -> Icons.AutoMirrored.Filled.TrendingUp
        else -> Icons.Default.TrendingDown
    }

    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
        ) {
            // ── Header del Card ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .bounceClick(onClick = { expanded = !expanded })
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Ícono calendario
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(GradientStart.copy(alpha = 0.12f), GradientEnd.copy(alpha = 0.12f))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.CalendarToday,
                            null,
                            Modifier.size(20.dp),
                            tint = GradientStart
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            formatFechaCierre(cierre.createdAt),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "ID: ${cierre.id?.take(8) ?: "-"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }

                // Badge de estado
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusColor.copy(alpha = 0.12f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(statusIcon, null, Modifier.size(14.dp), tint = statusColor)
                        Text(
                            statusText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = statusColor
                            )
                        )
                    }
                }
            }

            // ── Totales Row ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgColor)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PremiumTotalItem(
                    label = "Sistema",
                    value = formatCop(cierre.totalSistema ?: 0.0),
                    alignment = Alignment.Start
                )
                PremiumTotalItem(
                    label = "Real",
                    value = formatCop(cierre.totalReal ?: 0.0),
                    alignment = Alignment.CenterHorizontally
                )
                PremiumTotalItem(
                    label = "Diferencia",
                    value = when {
                        diferencia == 0.0 -> "$0"
                        diferencia > 0 -> "+${formatCop(diferencia)}"
                        else -> formatCop(diferencia)
                    },
                    valueColor = statusColor,
                    alignment = Alignment.End
                )
            }

            // ── Expandible: Detalles ──
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp)
                ) {
                    HorizontalDivider(color = BorderColor, modifier = Modifier.padding(bottom = 12.dp))

                    Text(
                        "Desglose por método",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        ),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Efectivo
                    PremiumDesgloseMetodoRow(
                        icono = Icons.Default.Payments,
                        metodo = "Efectivo",
                        sistema = formatCop(cierre.sistemaEfectivo ?: 0.0),
                        real = formatCop(cierre.realEfectivo ?: 0.0),
                        color = AccentGreen
                    )
                    Spacer(Modifier.height(8.dp))
                    // Transferencias
                    PremiumDesgloseMetodoRow(
                        icono = Icons.Default.PhoneAndroid,
                        metodo = "Transferencias",
                        sistema = formatCop(cierre.sistemaTransferencias ?: 0.0),
                        real = formatCop(cierre.realTransferencias ?: 0.0),
                        color = AccentBlue
                    )
                    Spacer(Modifier.height(8.dp))
                    // Tarjeta
                    PremiumDesgloseMetodoRow(
                        icono = Icons.Default.CreditCard,
                        metodo = "Tarjeta",
                        sistema = formatCop(cierre.sistemaTarjeta ?: 0.0),
                        real = formatCop(cierre.realTarjeta ?: 0.0),
                        color = AccentPurple
                    )

                    Spacer(Modifier.height(8.dp))

                    // Info ventas
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(BgColor)
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.ShoppingCart,
                            null,
                            Modifier.size(16.dp),
                            tint = TextMuted
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Total de ventas: ${cierre.cantidadVentas ?: 0}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium,
                                color = TextSecondary
                            )
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    // Botones
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Ver detalles
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .bounceClick(onClick = onVerDetalles),
                            shape = RoundedCornerShape(12.dp),
                            color = BgColor,
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Visibility,
                                    null,
                                    Modifier.size(16.dp),
                                    tint = TextSecondary
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "Detalles",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextSecondary
                                    )
                                )
                            }
                        }

                        // Compartir
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PremiumGradient)
                                .bounceClick(onClick = onDescargar),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Share,
                                    null,
                                    Modifier.size(16.dp),
                                    tint = Color.White
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "Compartir",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // ── Expand indicator ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .bounceClick(onClick = { expanded = !expanded })
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Cerrar" else "Expandir",
                    modifier = Modifier.size(20.dp),
                    tint = TextMuted
                )
            }
        }
    }
}

@Composable
private fun PremiumTotalItem(
    label: String,
    value: String,
    alignment: Alignment.Horizontal = Alignment.Start,
    valueColor: Color = TextPrimary
) {
    Column(horizontalAlignment = alignment) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = valueColor
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PremiumDesgloseMetodoRow(
    icono: ImageVector,
    metodo: String,
    sistema: String,
    real: String,
    color: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.05f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(color.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icono, null, Modifier.size(14.dp), tint = color)
        }
        Spacer(Modifier.width(10.dp))
        Text(
            metodo,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            ),
            modifier = Modifier.weight(1f)
        )
        Column(horizontalAlignment = Alignment.End) {
            Text(
                "S: $sistema",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            Text(
                "R: $real",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════
// ── DIÁLOGO DE DETALLES PREMIUM ────────────────────────────
// ═══════════════════════════════════════════════════════════

@Composable
private fun PremiumCierreDetalleDialog(
    cierre: CierreCajaHistorialRow,
    onDismiss: () -> Unit,
    onDescargar: () -> Unit
) {
    val diferencia = cierre.diferencia ?: 0.0
    val cuadra = diferencia == 0.0
    val esSobrante = diferencia > 0

    val statusColor = when {
        cuadra -> AccentGreen
        esSobrante -> AccentBlue
        else -> AccentRed
    }
    val statusText = when {
        cuadra -> "Cuadra exacto"
        esSobrante -> "Sobrante"
        else -> "Faltante"
    }

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg)
        ) {
            Column {
                // ── Header del diálogo ──
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(GradientStart, GradientEnd))
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Detalle del Cierre",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.2f))
                                    .bounceClick(onClick = onDismiss),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Close, null, Modifier.size(16.dp), tint = Color.White)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarToday, null, Modifier.size(14.dp), tint = Color.White.copy(alpha = 0.8f))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                formatFechaCierre(cierre.createdAt),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            )
                        }
                        Text(
                            "ID: ${cierre.id ?: "-"}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }

                Column(modifier = Modifier.padding(20.dp)) {
                    // ── Estado ──
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = statusColor.copy(alpha = 0.08f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, statusColor.copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(statusColor.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    when {
                                        cuadra -> Icons.Default.CheckCircle
                                        esSobrante -> Icons.AutoMirrored.Filled.TrendingUp
                                        else -> Icons.Default.TrendingDown
                                    },
                                    null,
                                    Modifier.size(20.dp),
                                    tint = statusColor
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    statusText,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = statusColor
                                    )
                                )
                                if (!cuadra) {
                                    Text(
                                        "Diferencia: ${if (diferencia > 0) "+" else ""}${formatCop(diferencia)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = statusColor.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // ── Totales ──
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PremiumDialogTotalCard(
                            modifier = Modifier.weight(1f),
                            label = "Total Sistema",
                            value = formatCop(cierre.totalSistema ?: 0.0),
                            icon = Icons.Default.Calculate,
                            color = GradientStart
                        )
                        PremiumDialogTotalCard(
                            modifier = Modifier.weight(1f),
                            label = "Total Real",
                            value = formatCop(cierre.totalReal ?: 0.0),
                            icon = Icons.Default.AccountBalanceWallet,
                            color = AccentGreen
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    // ── Desglose detallado ──
                    Text(
                        "Desglose por método",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        ),
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    PremiumDesgloseDialogRow("Efectivo", cierre.sistemaEfectivo ?: 0.0, cierre.realEfectivo ?: 0.0, Icons.Default.Payments, AccentGreen)
                    Spacer(Modifier.height(6.dp))
                    PremiumDesgloseDialogRow("Transferencias", cierre.sistemaTransferencias ?: 0.0, cierre.realTransferencias ?: 0.0, Icons.Default.PhoneAndroid, AccentBlue)
                    Spacer(Modifier.height(6.dp))
                    PremiumDesgloseDialogRow("Tarjeta", cierre.sistemaTarjeta ?: 0.0, cierre.realTarjeta ?: 0.0, Icons.Default.CreditCard, AccentPurple)

                    Spacer(Modifier.height(12.dp))

                    // Ventas info
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(BgColor)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.ShoppingCart, null, Modifier.size(18.dp), tint = TextMuted)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Total de ventas registradas: ${cierre.cantidadVentas ?: 0}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium,
                                color = TextSecondary
                            )
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    // ── Botones ──
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .bounceClick(onClick = onDismiss),
                            shape = RoundedCornerShape(12.dp),
                            color = BgColor,
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
                        ) {
                            Text(
                                "Cerrar",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextSecondary
                                )
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PremiumGradient)
                                .bounceClick(onClick = onDescargar),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Share, null, Modifier.size(16.dp), tint = Color.White)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "Compartir",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PremiumDialogTotalCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    icon: ImageVector,
    color: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.06f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.15f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, Modifier.size(16.dp), tint = color)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            Text(
                value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PremiumDesgloseDialogRow(
    metodo: String,
    sistema: Double,
    real: Double,
    icono: ImageVector,
    color: Color
) {
    val diff = real - sistema

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.04f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(color.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icono, null, Modifier.size(15.dp), tint = color)
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                metodo,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "S: ${formatCop(sistema)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                Text(
                    "R: ${formatCop(real)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary
                )
            }
        }
        if (diff != 0.0) {
            Text(
                "${if (diff > 0) "+" else ""}${formatCop(diff)}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (diff > 0) AccentBlue else AccentRed
                )
            )
        } else {
            Icon(Icons.Default.CheckCircle, null, Modifier.size(16.dp), tint = AccentGreen)
        }
    }
}

// ═══════════════════════════════════════════════════════════
// ── GENERAR TEXTO CIERRE ──────────────────────────────────
// ═══════════════════════════════════════════════════════════

private fun generarTextoCierreHistorial(cierre: CierreCajaHistorialRow): String {
    val fecha = formatFechaVenta(cierre.createdAt)
    val diferencia = cierre.diferencia ?: 0.0
    return buildString {
        appendLine("CIERRE DE CAJA")
        appendLine("===================================")
        appendLine("Fecha: $fecha")
        appendLine("ID: ${cierre.id}")
        appendLine("===================================")
        appendLine()
        appendLine("RESUMEN DEL SISTEMA:")
        appendLine("-----------------------------------")
        appendLine("Efectivo: ${formatCop(cierre.sistemaEfectivo ?: 0.0)}")
        appendLine("Transferencias: ${formatCop(cierre.sistemaTransferencias ?: 0.0)}")
        appendLine("Tarjeta: ${formatCop(cierre.sistemaTarjeta ?: 0.0)}")
        appendLine("-----------------------------------")
        appendLine("TOTAL SISTEMA: ${formatCop(cierre.totalSistema ?: 0.0)}")
        appendLine()
        appendLine("CONTEO REAL:")
        appendLine("-----------------------------------")
        appendLine("Efectivo: ${formatCop(cierre.realEfectivo ?: 0.0)}")
        appendLine("Transferencias: ${formatCop(cierre.realTransferencias ?: 0.0)}")
        appendLine("Tarjeta: ${formatCop(cierre.realTarjeta ?: 0.0)}")
        appendLine("-----------------------------------")
        appendLine("TOTAL REAL: ${formatCop(cierre.totalReal ?: 0.0)}")
        appendLine()
        appendLine("RESULTADO:")
        appendLine("-----------------------------------")
        if (diferencia == 0.0) {
            appendLine("Cuadra exacto")
        } else if (diferencia > 0) {
            appendLine("Sobrante: ${formatCop(kotlin.math.abs(diferencia))}")
        } else {
            appendLine("Faltante: ${formatCop(kotlin.math.abs(diferencia))}")
        }
        appendLine()
        appendLine("Total de ventas: ${cierre.cantidadVentas ?: 0}")
        appendLine()
        appendLine("Generado por Crece+")
    }
}
