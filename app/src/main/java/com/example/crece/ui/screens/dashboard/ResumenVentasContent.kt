package com.example.crece.ui.screens.dashboard

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crece.data.models.Venta
import com.example.crece.data.repository.AuthRepository
import com.example.crece.data.repository.VentasRepository
import com.example.crece.ui.auth.AuthViewModel
import com.example.crece.ui.components.LottieLoading
import com.example.crece.ui.components.StaggeredAnimatedItem
import com.example.crece.ui.components.bounceClick
import com.example.crece.ui.components.floatIn
import com.example.crece.util.formatCop
import com.example.crece.util.localDateFromIso
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLine
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.compose.common.fill
import com.patrykandpatrick.vico.compose.common.shader.verticalGradient
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import com.patrykandpatrick.vico.core.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.core.common.data.ExtraStore
import com.patrykandpatrick.vico.core.common.shader.DynamicShader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import kotlin.math.min

private val GradientStart = Color(0xFF667EEA)
private val GradientEnd = Color(0xFF764BA2)
private val BgColor = Color(0xFFF8F9FC)
private val CardBg = Color.White
private val TextPrimary = Color(0xFF1E293B)
private val TextSecondary = Color(0xFF64748B)
private val TextMuted = Color(0xFF94A3B8)
private val BorderColor = Color(0xFFE2E8F0)
private val AccentBlue = Color(0xFF667EEA)
private val AccentPurple = Color(0xFF764BA2)
private val AccentGreen = Color(0xFF10B981)
private val AccentOrange = Color(0xFFF59E0B)
private val AccentRed = Color(0xFFEF4444)
private val AccentCyan = Color(0xFF06B6D4)
private val ChartLine1 = Color(0xFF667EEA)
private val ChartAreaAlpha = 0.25f

private val metodoColores = listOf(
    Color(0xFF667EEA), Color(0xFF10B981), Color(0xFFF59E0B),
    Color(0xFFEF4444), Color(0xFF8B5CF6), Color(0xFF06B6D4), Color(0xFFEC4899)
)

private val BottomAxisLabelKey = ExtraStore.Key<List<String>>()

@Composable
fun ResumenVentasContent(authViewModel: AuthViewModel) {
    val orgId = authViewModel.state.value.orgId
    val scope = rememberCoroutineScope()
    var ventas by remember { mutableStateOf<List<Venta>>(emptyList()) }
    var vendedoresMap by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var loading by remember { mutableStateOf(true) }
    var filtroDias by remember { mutableStateOf(30) }

    fun load() {
        if (orgId == null) return
        scope.launch {
            loading = true
            ventas = withContext(Dispatchers.IO) { VentasRepository.fetchVentas(orgId, limit = 2000, historyDays = filtroDias) }
            vendedoresMap = withContext(Dispatchers.IO) { AuthRepository.loadVendedoresMap(orgId) }
            loading = false
        }
    }

    LaunchedEffect(orgId, filtroDias) {
        if (orgId == null) { loading = false; return@LaunchedEffect }
        load()
    }

    val metricas = remember(ventas) {
        val total = ventas.sumOf { it.total }
        val count = ventas.size
        val promedio = if (count > 0) total / count else 0.0
        var costoTotal = 0.0
        var ventaTotal = 0.0
        ventas.forEach { v ->
            v.items.forEach { item ->
                val cant = item.cantidadEffective
                val pv = item.precioUnitarioEffective
                val pc = item.precioCompra ?: 0.0
                ventaTotal += pv * cant
                costoTotal += pc * cant
            }
        }
        val utilidad = ventaTotal - costoTotal
        val margen = if (ventaTotal > 0) (utilidad / ventaTotal) * 100 else 0.0
        ResumenMetricas(total, count, promedio, utilidad, margen)
    }

    val topProductos = remember(ventas) {
        val map = mutableMapOf<String, ProductoVendido>()
        ventas.flatMap { it.items }.forEach { item ->
            val id = item.id ?: item.nombre
            val prev = map[id]
            val cant = item.cantidadEffective
            val total = (item.precioTotal.takeIf { it > 0 } ?: item.precioUnitarioEffective * cant)
            if (prev != null) map[id] = prev.copy(cantidad = prev.cantidad + cant, total = prev.total + total)
            else map[id] = ProductoVendido(item.nombre, cant, total)
        }
        map.values.sortedByDescending { it.cantidad }.take(10)
    }

    val porMetodo = remember(ventas) {
        ventas.groupBy { normalizarMetodo(it.metodoPago) }.map { (metodo, list) ->
            MetodoPagoResumen(metodo, list.size, list.sumOf { it.total })
        }.sortedByDescending { it.total }
    }

    val topVendedores = remember(ventas, vendedoresMap) {
        ventas.filter { it.userId != null }
            .groupBy { vendedoresMap[it.userId] ?: "Vendedor" }
            .map { (nombre, list) -> VendedorResumen(nombre, list.size, list.sumOf { it.total }) }
            .sortedByDescending { it.total }.take(5)
    }

    val ventasPorDia = remember(ventas, filtroDias) {
        val cal = Calendar.getInstance()
        val dias = (0 until filtroDias).map {
            val fecha = "%04d-%02d-%02d".format(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
            cal.add(Calendar.DAY_OF_MONTH, -1)
            fecha
        }.reversed()
        dias.map { fecha ->
            val total = ventas.filter { localDateFromIso(it.createdAt) == fecha }.sumOf { it.total }
            fecha to total
        }
    }

    val chartModelProducer = remember { CartesianChartModelProducer() }
    LaunchedEffect(ventasPorDia) {
        if (ventasPorDia.isEmpty()) return@LaunchedEffect
        val last14 = ventasPorDia.takeLast(14)
        val labels = last14.map { it.first.takeLast(5) }
        val values = last14.map { it.second.coerceAtLeast(0.0) }
        chartModelProducer.runTransaction {
            lineSeries { series(values) }
            extras { it[BottomAxisLabelKey] = labels }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(BgColor)
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GradientHeaderCard(filtroDias, onRefresh = { load() }, onFilterChange = { filtroDias = it })

        if (loading) {
            Box(Modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
                LottieLoading(size = 80.dp)
            }
        } else {
            StaggeredAnimatedItem(index = 0) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SparklineMetricCard("Total Ventas", formatCop(metricas.total), Icons.Default.AttachMoney, AccentBlue, ventasPorDia.takeLast(7).map { it.second.toFloat() }, Modifier.weight(1f))
                    SparklineMetricCard("Transacciones", metricas.cantidad.toString(), Icons.Default.ShoppingCart, AccentPurple, null, Modifier.weight(1f))
                }
            }
            StaggeredAnimatedItem(index = 1) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SparklineMetricCard("Ticket Promedio", formatCop(metricas.promedio), Icons.Default.BarChart, AccentOrange, null, Modifier.weight(1f))
                    SparklineMetricCard("Utilidad", formatCop(metricas.utilidad), Icons.AutoMirrored.Filled.TrendingUp, AccentGreen, null, Modifier.weight(1f))
                }
            }
            StaggeredAnimatedItem(index = 2) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val margenColor = if (metricas.margen >= 30) AccentGreen else AccentRed
                    SparklineMetricCard("Margen", "%.1f%%".format(metricas.margen), Icons.Default.Percent, margenColor, null, Modifier.weight(1f))
                    Spacer(Modifier.weight(1f))
                }
            }
            StaggeredAnimatedItem(index = 3, delayPerItem = 80) {
                PremiumLineChartCard(ventasPorDia, chartModelProducer)
            }
            StaggeredAnimatedItem(index = 4, delayPerItem = 80) {
                BarChartCard(ventasPorDia.takeLast(7))
            }
            StaggeredAnimatedItem(index = 5, delayPerItem = 80) {
                DonutChartCard(porMetodo)
            }
            if (porMetodo.size >= 2) {
                StaggeredAnimatedItem(index = 6, delayPerItem = 80) {
                    CircularProgressCard(porMetodo, metricas.total)
                }
            }
            StaggeredAnimatedItem(index = 7, delayPerItem = 80) {
                TopProductosCard(topProductos)
            }
            StaggeredAnimatedItem(index = 8, delayPerItem = 80) {
                TopVendedoresCard(topVendedores)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

// ── Data models ──
private data class ResumenMetricas(val total: Double, val cantidad: Int, val promedio: Double, val utilidad: Double, val margen: Double)
private data class ProductoVendido(val nombre: String, val cantidad: Double, val total: Double)
private data class MetodoPagoResumen(val metodo: String, val cantidad: Int, val total: Double)
private data class VendedorResumen(val nombre: String, val cantidad: Int, val total: Double)

private fun normalizarMetodo(m: String?): String {
    val low = (m ?: "Otro").lowercase().trim()
    return when {
        low.contains("efec") -> "Efectivo"
        low.contains("tarj") || low.contains("card") || low.contains("cred") || low.contains("deb") -> "Tarjeta"
        low.contains("trans") || low.contains("pse") || low.contains("nequi") || low.contains("davip") -> "Transferencia"
        low.contains("qr") || low.contains("digit") -> "QR/Digital"
        low.contains("mixt") || low.contains("combin") -> "Mixto"
        else -> m ?: "Otro"
    }
}

// ── GradientHeaderCard ──
@Composable
private fun GradientHeaderCard(
    filtroDias: Int,
    onRefresh: () -> Unit,
    onFilterChange: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().floatIn(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(GradientStart, GradientEnd)))
                .padding(20.dp)
        ) {
            Column {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Resumen de Ventas", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text("Analítica en tiempo real", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                    }
                    Surface(
                        modifier = Modifier.size(40.dp).bounceClick(onClick = onRefresh),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.2f)
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Refresh, "Recargar", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(7 to "7D", 30 to "30D", 90 to "90D").forEach { (dias, label) ->
                        val selected = filtroDias == dias
                        Surface(
                            modifier = Modifier.bounceClick(onClick = { onFilterChange(dias) }),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.15f)
                        ) {
                            Text(
                                label,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                color = if (selected) GradientStart else Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── SparklineMetricCard ──
@Composable
private fun SparklineMetricCard(
    label: String,
    value: String,
    icon: ImageVector,
    color: Color,
    sparkData: List<Float>?,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(32.dp)
                        .background(color.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text(label, fontSize = 11.sp, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (sparkData != null && sparkData.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                MiniSparkline(sparkData, color, Modifier.fillMaxWidth().height(32.dp))
            }
        }
    }
}

// ── MiniSparkline (Canvas) ──
@Composable
private fun MiniSparkline(data: List<Float>, color: Color, modifier: Modifier = Modifier) {
    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(data) { animProgress.snapTo(0f); animProgress.animateTo(1f, tween(800, easing = FastOutSlowInEasing)) }
    Canvas(modifier) {
        if (data.size < 2) return@Canvas
        val maxVal = data.max().coerceAtLeast(1f)
        val minVal = data.min().coerceAtLeast(0f)
        val range = (maxVal - minVal).coerceAtLeast(1f)
        val w = size.width
        val h = size.height
        val stepX = w / (data.size - 1)
        val path = Path()
        val areaPath = Path()
        data.forEachIndexed { i, v ->
            val x = i * stepX
            val y = h - ((v - minVal) / range) * h * 0.85f
            if (i == 0) { path.moveTo(x, y); areaPath.moveTo(x, h); areaPath.lineTo(x, y) }
            else { path.lineTo(x, y); areaPath.lineTo(x, y) }
        }
        areaPath.lineTo(w, h)
        areaPath.close()
        clipRect(right = w * animProgress.value) {
            drawPath(areaPath, Brush.verticalGradient(listOf(color.copy(alpha = 0.3f), Color.Transparent)))
            drawPath(path, color, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
        }
    }
}

// ── ChartSectionCard ──
@Composable
private fun ChartSectionCard(
    title: String,
    icon: ImageVector,
    iconColor: Color,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(36.dp)
                        .background(
                            Brush.linearGradient(listOf(iconColor, iconColor.copy(alpha = 0.6f))),
                            RoundedCornerShape(10.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(12.dp))
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            }
            Spacer(Modifier.height(16.dp))
            content()
        }
    }
}

// ── PremiumLineChartCard (Vico) ──
@Composable
private fun PremiumLineChartCard(
    ventasPorDia: List<Pair<String, Double>>,
    modelProducer: CartesianChartModelProducer
) {
    ChartSectionCard("Tendencia de Ventas", Icons.AutoMirrored.Filled.TrendingUp, AccentBlue) {
        if (ventasPorDia.all { it.second == 0.0 }) {
            EmptyChartPlaceholder()
        } else {
            val bottomFormatter = CartesianValueFormatter { context, value, _ ->
                context.model.extraStore.getOrNull(BottomAxisLabelKey)
                    ?.getOrNull(value.toInt()) ?: ""
            }
            CartesianChartHost(
                chart = rememberCartesianChart(
                    rememberLineCartesianLayer(
                        lineProvider = LineCartesianLayer.LineProvider.series(
                            LineCartesianLayer.rememberLine(
                                fill = LineCartesianLayer.LineFill.single(fill(ChartLine1)),
                                areaFill = LineCartesianLayer.AreaFill.single(
                                    fill(
                                        DynamicShader.verticalGradient(
                                            arrayOf(
                                                ChartLine1.copy(alpha = ChartAreaAlpha),
                                                Color.Transparent
                                            )
                                        )
                                    )
                                ),
                                pointConnector = remember {
                                    LineCartesianLayer.PointConnector.cubic()
                                }
                            )
                        )
                    ),
                    startAxis = VerticalAxis.rememberStart(),
                    bottomAxis = HorizontalAxis.rememberBottom(valueFormatter = bottomFormatter)
                ),
                modelProducer = modelProducer,
                modifier = Modifier.fillMaxWidth().height(220.dp),
                scrollState = rememberVicoScrollState(scrollEnabled = false)
            )
        }
    }
}

// ── EmptyChartPlaceholder ──
@Composable
private fun EmptyChartPlaceholder() {
    Box(
        Modifier.fillMaxWidth().height(120.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Default.BarChart,
                null,
                tint = TextMuted,
                modifier = Modifier.size(40.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Sin datos para mostrar",
                color = TextMuted,
                fontSize = 13.sp
            )
        }
    }
}

// ── BarChartCard (Canvas) ──
@Composable
private fun BarChartCard(data: List<Pair<String, Double>>) {
    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(data) {
        animProgress.snapTo(0f)
        animProgress.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
    }
    val textMeasurer = rememberTextMeasurer()

    ChartSectionCard("Ventas por Día", Icons.Default.BarChart, AccentPurple) {
        if (data.all { it.second == 0.0 }) {
            EmptyChartPlaceholder()
        } else {
            Canvas(Modifier.fillMaxWidth().height(200.dp)) {
                val maxVal = data.maxOf { it.second }.coerceAtLeast(1.0)
                val barCount = data.size
                val totalSpacing = 12.dp.toPx() * (barCount - 1)
                val barWidth = (size.width - totalSpacing) / barCount
                val chartH = size.height - 24.dp.toPx()

                data.forEachIndexed { i, (label, value) ->
                    val x = i * (barWidth + 12.dp.toPx())
                    val barH = ((value / maxVal) * chartH * animProgress.value).toFloat()
                    val y = chartH - barH

                    val barBrush = Brush.verticalGradient(
                        listOf(GradientStart, GradientEnd),
                        startY = y,
                        endY = chartH
                    )
                    drawRoundRect(
                        brush = barBrush,
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barH),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )

                    val shortLabel = label.takeLast(5)
                    val measured = textMeasurer.measure(
                        shortLabel,
                        TextStyle(fontSize = 9.sp, color = TextMuted)
                    )
                    drawText(
                        measured,
                        topLeft = Offset(
                            x + (barWidth - measured.size.width) / 2f,
                            chartH + 4.dp.toPx()
                        )
                    )
                }
            }
        }
    }
}

// ── DonutChartCard (Canvas) ──
@Composable
private fun DonutChartCard(metodos: List<MetodoPagoResumen>) {
    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(metodos) {
        animProgress.snapTo(0f)
        animProgress.animateTo(1f, tween(1000, easing = FastOutSlowInEasing))
    }
    ChartSectionCard("Métodos de Pago", Icons.Default.PieChart, AccentGreen) {
        if (metodos.isEmpty()) {
            EmptyChartPlaceholder()
        } else {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val totalVal = metodos.sumOf { it.total }
                    Canvas(Modifier.fillMaxSize().padding(8.dp)) {
                        val strokeW = 24.dp.toPx()
                        var startAngle = -90f
                        metodos.forEachIndexed { i, m ->
                            val sweep = ((m.total / totalVal) * 360f * animProgress.value).toFloat()
                            val color = metodoColores[i % metodoColores.size]
                            drawArc(
                                color = color,
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = false,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round),
                                topLeft = Offset(strokeW / 2, strokeW / 2),
                                size = Size(
                                    size.width - strokeW,
                                    size.height - strokeW
                                )
                            )
                            startAngle += sweep
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            metodos.size.toString(),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            "métodos",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }
                Spacer(Modifier.width(16.dp))
                Column(
                    Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    metodos.take(5).forEachIndexed { i, m ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(10.dp)
                                    .background(
                                        metodoColores[i % metodoColores.size],
                                        CircleShape
                                    )
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                m.metodo,
                                fontSize = 12.sp,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                formatCop(m.total),
                                fontSize = 12.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── CircularProgressCard ──
@Composable
private fun CircularProgressCard(
    metodos: List<MetodoPagoResumen>,
    totalGeneral: Double
) {
    ChartSectionCard("Distribución", Icons.Default.Payments, AccentCyan) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            metodos.take(min(3, metodos.size)).forEachIndexed { i, m ->
                val pct = if (totalGeneral > 0) (m.total / totalGeneral).toFloat() else 0f
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressRing(
                        progress = pct,
                        color = metodoColores[i % metodoColores.size],
                        size = 70.dp,
                        strokeWidth = 6.dp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        m.metodo,
                        fontSize = 11.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "%.0f%%".format(pct * 100),
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

// ── CircularProgressRing ──
@Composable
private fun CircularProgressRing(
    progress: Float,
    color: Color,
    size: androidx.compose.ui.unit.Dp,
    strokeWidth: androidx.compose.ui.unit.Dp
) {
    val animProg by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "ring"
    )
    Canvas(Modifier.size(size)) {
        val sw = strokeWidth.toPx()
        drawArc(
            color = color.copy(alpha = 0.15f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            style = Stroke(width = sw, cap = StrokeCap.Round),
            topLeft = Offset(sw / 2, sw / 2),
            size = Size(this.size.width - sw, this.size.height - sw)
        )
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 360f * animProg,
            useCenter = false,
            style = Stroke(width = sw, cap = StrokeCap.Round),
            topLeft = Offset(sw / 2, sw / 2),
            size = Size(this.size.width - sw, this.size.height - sw)
        )
    }
}

// ── TopProductosCard ──
@Composable
private fun TopProductosCard(productos: List<ProductoVendido>) {
    ChartSectionCard("Top Productos", Icons.Default.Star, AccentOrange) {
        if (productos.isEmpty()) {
            EmptyChartPlaceholder()
        } else {
            val maxCant = productos.maxOf { it.cantidad }.coerceAtLeast(1.0)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                productos.take(5).forEachIndexed { i, prod ->
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(28.dp)
                                .background(
                                    if (i < 3) Brush.linearGradient(
                                        listOf(GradientStart, GradientEnd)
                                    ) else Brush.linearGradient(
                                        listOf(BorderColor, BorderColor)
                                    ),
                                    RoundedCornerShape(8.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "${i + 1}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (i < 3) Color.White else TextSecondary
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                prod.nombre,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { (prod.cantidad / maxCant).toFloat() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                                color = metodoColores[i % metodoColores.size],
                                trackColor = BorderColor
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "%.0f".format(prod.cantidad),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                formatCop(prod.total),
                                fontSize = 10.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── TopVendedoresCard ──
@Composable
private fun TopVendedoresCard(vendedores: List<VendedorResumen>) {
    ChartSectionCard("Top Vendedores", Icons.Default.Person, AccentPurple) {
        if (vendedores.isEmpty()) {
            EmptyChartPlaceholder()
        } else {
            val maxTotal = vendedores.maxOf { it.total }.coerceAtLeast(1.0)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                vendedores.forEachIndexed { i, v ->
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(36.dp)
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            metodoColores[i % metodoColores.size],
                                            metodoColores[i % metodoColores.size].copy(alpha = 0.6f)
                                        )
                                    ),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                v.nombre.take(1).uppercase(),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                v.nombre,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { (v.total / maxTotal).toFloat() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                                color = metodoColores[i % metodoColores.size],
                                trackColor = BorderColor
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                formatCop(v.total),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                "${v.cantidad} ventas",
                                fontSize = 10.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
