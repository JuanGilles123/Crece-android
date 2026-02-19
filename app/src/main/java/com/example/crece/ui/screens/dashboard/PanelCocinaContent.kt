package com.example.crece.ui.screens.dashboard

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import com.example.crece.ui.components.LottieLoading
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crece.data.models.Pedido
import com.example.crece.data.repository.PedidosRepository
import com.example.crece.ui.auth.AuthViewModel
import com.example.crece.ui.components.StaggeredAnimatedItem
import com.example.crece.ui.components.bounceClick
import com.example.crece.util.formatCop
import kotlinx.coroutines.Dispatchers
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
private val AccentOrange = Color(0xFFF59E0B)
private val AccentBlue = Color(0xFF3B82F6)
private val AccentGreen = Color(0xFF10B981)

@Composable
fun PanelCocinaContent(authViewModel: AuthViewModel) {
    val orgId = authViewModel.state.value.orgId
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var pedidos by remember { mutableStateOf<List<Pedido>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    fun loadPedidos() {
        scope.launch {
            loading = true
            val pendientes = withContext(Dispatchers.IO) {
                PedidosRepository.fetchPedidos(orgId!!, estado = "pendiente")
            }
            val enPrep = withContext(Dispatchers.IO) {
                PedidosRepository.fetchPedidos(orgId!!, estado = "en_preparacion")
            }
            pedidos = pendientes + enPrep
            loading = false
        }
    }

    LaunchedEffect(orgId) {
        if (orgId == null) return@LaunchedEffect
        loadPedidos()
    }

    val pedidosPendientes = pedidos.filter { it.estado == "pendiente" }
    val pedidosEnPreparacion = pedidos.filter { it.estado == "en_preparacion" }
    val pedidosActivos = pedidosPendientes + pedidosEnPreparacion

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .padding(20.dp)
    ) {
        // ── Premium Gradient Header ──
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFDC2626))))
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.LocalFireDepartment, null, Modifier.size(28.dp), tint = Color.White)
                            Text(
                                "Panel Cocina",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 22.sp),
                                color = Color.White
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Gestiona los pedidos en tiempo real",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                            .bounceClick(onClick = { loadPedidos() })
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Refresh, null, Modifier.size(16.dp), tint = Color.White)
                            Text("Actualizar", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = Color.White)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Status Counters ──
        StaggeredAnimatedItem(index = 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PremiumCounterCard(
                    label = "Pendientes",
                    count = pedidosPendientes.size,
                    color = AccentOrange,
                    bgColor = Color(0xFFFFF7ED),
                    icon = Icons.Default.Schedule,
                    modifier = Modifier.weight(1f)
                )
                PremiumCounterCard(
                    label = "En Preparación",
                    count = pedidosEnPreparacion.size,
                    color = AccentBlue,
                    bgColor = Color(0xFFEFF6FF),
                    icon = Icons.Default.LocalFireDepartment,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── Pedidos List ──
        if (loading) {
            Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                LottieLoading(size = 80.dp)
            }
        } else if (pedidosActivos.isEmpty()) {
            StaggeredAnimatedItem(index = 1) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Restaurant, null, Modifier.size(56.dp), tint = TextMuted)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Sin pedidos activos",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary
                        )
                        Text(
                            "Los nuevos pedidos aparecerán aquí",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(pedidosActivos) { idx, pedido ->
                    StaggeredAnimatedItem(index = idx + 1) {
                        PremiumPedidoCocinaCard(
                            pedido = pedido,
                            onEstadoChange = { nuevoEstado ->
                                // Actualización optimista: actualizar UI inmediatamente
                                pedidos = pedidos.map { p ->
                                    if (p.id == pedido.id) {
                                        if (nuevoEstado == "listo") {
                                            // Remover de la lista (ya no es activo)
                                            return@map p.copy(estado = nuevoEstado)
                                        }
                                        p.copy(estado = nuevoEstado)
                                    } else p
                                }.filter { it.estado == "pendiente" || it.estado == "en_preparacion" || it.estado == "listo" }
                                // Si marcó como listo, quitarlo de la lista visible
                                if (nuevoEstado == "listo") {
                                    pedidos = pedidos.filter { it.id != pedido.id }
                                }
                                Toast.makeText(
                                    context,
                                    if (nuevoEstado == "en_preparacion") "⏳ Preparando pedido" else "✅ Pedido listo",
                                    Toast.LENGTH_SHORT
                                ).show()
                                // Llamada a la API en background
                                scope.launch {
                                    try {
                                        withContext(Dispatchers.IO) {
                                            PedidosRepository.updatePedido(pedido.id, nuevoEstado)
                                        }
                                    } catch (e: Exception) {
                                        // Si falla, recargar para sincronizar
                                        Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                                        loadPedidos()
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

// ─── Premium Counter Card ───────────────────────────────────────

@Composable
private fun PremiumCounterCard(
    label: String,
    count: Int,
    color: Color,
    bgColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, Modifier.size(22.dp), tint = color)
            }
            Column {
                Text(
                    "$count",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 24.sp),
                    color = color
                )
                Text(
                    label,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ─── Premium Pedido Card ────────────────────────────────────────

@Composable
private fun PremiumPedidoCocinaCard(
    pedido: Pedido,
    onEstadoChange: (String) -> Unit
) {
    val isPendiente = pedido.estado == "pendiente"
    val statusColor = if (isPendiente) AccentOrange else AccentBlue
    val statusBg = if (isPendiente) Color(0xFFFFF7ED) else Color(0xFFEFF6FF)
    val statusLabel = if (isPendiente) "Pendiente" else "En Preparación"
    val statusIcon = if (isPendiente) Icons.Default.Schedule else Icons.Default.LocalFireDepartment

    val tipoIcon = when (pedido.tipoPedido) {
        "dine_in" -> Icons.Default.Restaurant
        "takeout" -> Icons.Default.ShoppingBag
        "delivery" -> Icons.Default.LocalShipping
        "express" -> Icons.Default.FlashOn
        else -> Icons.Default.Restaurant
    }
    val tipoLabel = when (pedido.tipoPedido) {
        "dine_in" -> "Dine In"
        "takeout" -> "Para Llevar"
        "delivery" -> "Domicilio"
        "express" -> "Express"
        else -> pedido.tipoPedido ?: "—"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top color bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(statusColor)
            )

            Column(modifier = Modifier.padding(16.dp)) {
                // Header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(statusBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "#${pedido.numeroPedido ?: "—"}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = statusColor
                            )
                        }
                        Column {
                            Text(
                                "Pedido #${pedido.numeroPedido ?: "—"}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(tipoIcon, null, Modifier.size(12.dp), tint = TextMuted)
                                Text(tipoLabel, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }

                    // Status pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(statusBg)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(statusIcon, null, Modifier.size(12.dp), tint = statusColor)
                            Text(
                                statusLabel,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                                color = statusColor
                            )
                        }
                    }
                }

                // Mesa info
                if (pedido.mesa != null) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Restaurant, null, Modifier.size(14.dp), tint = TextMuted)
                        Text("Mesa: ${pedido.mesa?.numero ?: "—"}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }

                // Client info
                if (!pedido.clienteNombre.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Person, null, Modifier.size(14.dp), tint = TextMuted)
                        Text(pedido.clienteNombre, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = BorderColor)
                Spacer(Modifier.height(12.dp))

                // Items
                val items = pedido.items ?: emptyList()
                items.take(4).forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(GradientStart.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "${item.cantidad.toInt()}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                    color = GradientStart
                                )
                            }
                            Text(
                                item.producto?.nombre ?: "Producto",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (items.size > 4) {
                    Text(
                        "+${items.size - 4} más...",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(Modifier.height(12.dp))

                // Total
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Total", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                    Text(
                        formatCop(pedido.total),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = GradientStart
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Action Button
                if (isPendiente) {
                    Button(
                        onClick = { onEstadoChange("en_preparacion") },
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.linearGradient(listOf(AccentOrange, Color(0xFFD97706)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.PlayArrow, null, Modifier.size(18.dp), tint = Color.White)
                                Text("Iniciar Preparación", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            }
                        }
                    }
                } else {
                    Button(
                        onClick = { onEstadoChange("listo") },
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.linearGradient(listOf(AccentGreen, Color(0xFF059669)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.Check, null, Modifier.size(18.dp), tint = Color.White)
                                Text("Marcar como Listo", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}
