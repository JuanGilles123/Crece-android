package com.example.crece.ui.screens.dashboard

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import com.example.crece.ui.components.LottieLoading
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.text.input.VisualTransformation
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.crece.data.models.Mesa
import com.example.crece.data.models.PedidoInsert
import com.example.crece.data.models.PedidoItemInsert
import com.example.crece.data.models.Producto
import com.example.crece.ui.state.CartItemParaPedido
import com.example.crece.ui.state.PedidoPendienteHolder
import com.example.crece.ui.state.PedidoPendienteParaCaja
import com.example.crece.data.repository.PedidosRepository
import com.example.crece.data.repository.ProductosRepository
import com.example.crece.ui.auth.AuthViewModel
import com.example.crece.ui.components.StaggeredAnimatedItem
import com.example.crece.ui.components.bounceClick
import com.example.crece.util.formatCop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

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
private val AccentOrange = Color(0xFFF59E0B)
private val AccentBlue = Color(0xFF667EEA)
private val AccentPurple = Color(0xFF764BA2)

// Tipos de pedido disponibles
enum class TipoPedido(val id: String, val label: String, val descripcion: String, val icon: ImageVector) {
    DINE_IN("dine_in", "Comer en el Local", "Cliente come en el establecimiento", Icons.Default.Restaurant),
    TAKEOUT("takeout", "Para Llevar", "Cliente recoge en el local", Icons.Default.ShoppingBag),
    DELIVERY("delivery", "Domicilio", "Entrega a domicilio del cliente", Icons.Default.LocalShipping),
    EXPRESS("express", "Express", "Pedido rápido con prioridad alta", Icons.Default.FlashOn)
}

private val tipoPedidoGradients = mapOf(
    TipoPedido.DINE_IN to listOf(Color(0xFF667EEA), Color(0xFF764BA2)),
    TipoPedido.TAKEOUT to listOf(Color(0xFF10B981), Color(0xFF059669)),
    TipoPedido.DELIVERY to listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8)),
    TipoPedido.EXPRESS to listOf(Color(0xFFF59E0B), Color(0xFFD97706))
)

// Local cart item with product name for display
private data class LocalCartItem(
    val productoId: String,
    val productoNombre: String,
    val productoImagen: String?,
    val cantidad: Int,
    val precioUnitario: Double,
    val precioTotal: Double
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TomarPedidoContent(
    authViewModel: AuthViewModel,
    onNavigateToGestionMesas: () -> Unit = {},
    onNavigateToCaja: () -> Unit = {}
) {
    val orgId = authViewModel.state.value.orgId
    val userId = authViewModel.state.value.user?.id
    val organization = authViewModel.state.value.organization
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current

    var tipoPedidoSeleccionado by remember { mutableStateOf<TipoPedido?>(null) }
    var mesaSeleccionada by remember { mutableStateOf<Mesa?>(null) }
    var productos by remember { mutableStateOf<List<Producto>>(emptyList()) }
    var itemsPedido by remember { mutableStateOf<List<LocalCartItem>>(emptyList()) }
    var loadingProductos by remember { mutableStateOf(false) }
    var loadingMesas by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var showProductosModal by remember { mutableStateOf(false) }
    var busquedaProductos by remember { mutableStateOf("") }

    var clienteNombre by remember { mutableStateOf("") }
    var clienteTelefono by remember { mutableStateOf("") }
    var direccionEntrega by remember { mutableStateOf("") }
    var costoEnvio by remember { mutableStateOf("0") }
    var horaEstimada by remember { mutableStateOf("") }
    var numeroPersonas by remember { mutableStateOf("1") }
    var notas by remember { mutableStateOf("") }

    var mesas by remember { mutableStateOf<List<Mesa>>(emptyList()) }
    val tieneMesasHabilitadas = organization?.mesasHabilitadas == true
    var showModalPagarAhoraDespues by remember { mutableStateOf(false) }

    LaunchedEffect(orgId) {
        if (orgId == null) return@LaunchedEffect
        scope.launch {
            loadingProductos = true
            productos = withContext(Dispatchers.IO) { ProductosRepository.fetchProductos(orgId) }
            loadingProductos = false
            if (tieneMesasHabilitadas) {
                loadingMesas = true
                mesas = withContext(Dispatchers.IO) { PedidosRepository.fetchMesas(orgId) }
                loadingMesas = false
            }
        }
    }

    val productosFiltrados = remember(productos, busquedaProductos) {
        if (busquedaProductos.isBlank()) productos.filter { it.tipo != "servicio" }
        else {
            val q = busquedaProductos.lowercase()
            productos.filter { p ->
                p.tipo != "servicio" && (p.nombre.lowercase().contains(q) || p.codigo?.lowercase()?.contains(q) == true)
            }
        }
    }

    val subtotal = itemsPedido.sumOf { it.precioTotal }
    val total = subtotal + (costoEnvio.toDoubleOrNull() ?: 0.0)

    val camposCompletos = remember(tipoPedidoSeleccionado, clienteNombre, clienteTelefono, direccionEntrega, mesaSeleccionada) {
        when (tipoPedidoSeleccionado) {
            TipoPedido.DINE_IN -> true
            TipoPedido.TAKEOUT -> clienteNombre.isNotBlank() && clienteTelefono.isNotBlank()
            TipoPedido.DELIVERY -> clienteNombre.isNotBlank() && clienteTelefono.isNotBlank() && direccionEntrega.isNotBlank()
            TipoPedido.EXPRESS -> true
            null -> false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .verticalScroll(rememberScrollState())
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
                    .background(Brush.linearGradient(listOf(GradientStart, GradientEnd)))
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Tomar Pedido",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 22.sp),
                            color = Color.White
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Selecciona el tipo y configura tu pedido",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    if (tieneMesasHabilitadas) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                                .bounceClick(onClick = onNavigateToGestionMesas)
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.LocationOn, null, Modifier.size(16.dp), tint = Color.White)
                                Text("Mesas", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // ── Seleccionar tipo de pedido ──
        if (tipoPedidoSeleccionado == null) {
            StaggeredAnimatedItem(index = 0) {
                Text(
                    "Selecciona el Tipo de Pedido",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }
            Spacer(Modifier.height(16.dp))
            StaggeredAnimatedItem(index = 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TipoPedido.values().take(2).forEach { tipo ->
                        PremiumTipoPedidoCard(
                            tipo = tipo,
                            onClick = { tipoPedidoSeleccionado = tipo },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            StaggeredAnimatedItem(index = 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TipoPedido.values().drop(2).forEach { tipo ->
                        PremiumTipoPedidoCard(
                            tipo = tipo,
                            onClick = { tipoPedidoSeleccionado = tipo },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        } else {
            // ── Tipo seleccionado — card resumen + cambiar ──
            StaggeredAnimatedItem(index = 0) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    val gradColors = tipoPedidoGradients[tipoPedidoSeleccionado] ?: listOf(AccentBlue, AccentPurple)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.linearGradient(gradColors)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(tipoPedidoSeleccionado!!.icon, null, Modifier.size(24.dp), tint = Color.White)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                tipoPedidoSeleccionado!!.label,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                tipoPedidoSeleccionado!!.descripcion,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(AccentBlue.copy(alpha = 0.1f))
                                .bounceClick(onClick = {
                                    tipoPedidoSeleccionado = null
                                    mesaSeleccionada = null
                                    itemsPedido = emptyList()
                                    clienteNombre = ""
                                    clienteTelefono = ""
                                    direccionEntrega = ""
                                    costoEnvio = "0"
                                    notas = ""
                                })
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text("Cambiar", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = AccentBlue)
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Mesa selection (if DINE_IN and mesas enabled) ──
            if (tipoPedidoSeleccionado == TipoPedido.DINE_IN && tieneMesasHabilitadas) {
                StaggeredAnimatedItem(index = 1) {
                    Text(
                        "Selecciona una Mesa",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
                Spacer(Modifier.height(10.dp))

                if (loadingMesas) {
                    Box(Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) {
                        LottieLoading(size = 60.dp)
                    }
                } else {
                    val mesasDisponibles = mesas.filter { it.estado == "disponible" }
                    if (mesasDisponibles.isEmpty()) {
                        StaggeredAnimatedItem(index = 2) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = AccentOrange.copy(alpha = 0.1f))
                            ) {
                                Text(
                                    "No hay mesas disponibles",
                                    modifier = Modifier.padding(16.dp),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AccentOrange
                                )
                            }
                        }
                    } else {
                        StaggeredAnimatedItem(index = 2) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                mesasDisponibles.take(6).forEach { mesa ->
                                    val sel = mesaSeleccionada?.id == mesa.id
                                    PremiumMesaCard(
                                        mesa = mesa,
                                        isSelected = sel,
                                        onClick = { mesaSeleccionada = if (sel) null else mesa }
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }

            // ── Form Fields ──
            if (tipoPedidoSeleccionado == TipoPedido.TAKEOUT ||
                tipoPedidoSeleccionado == TipoPedido.DELIVERY) {
                StaggeredAnimatedItem(index = 3) {
                    Text(
                        "Datos del Cliente",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
                Spacer(Modifier.height(10.dp))
                StaggeredAnimatedItem(index = 4) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardBg),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            PremiumFormField(
                                value = clienteNombre,
                                onValueChange = { clienteNombre = it },
                                label = "Nombre del Cliente",
                                icon = Icons.Default.Person
                            )
                            PremiumFormField(
                                value = clienteTelefono,
                                onValueChange = { clienteTelefono = it },
                                label = "Teléfono",
                                icon = Icons.Default.Phone
                            )
                            if (tipoPedidoSeleccionado == TipoPedido.DELIVERY) {
                                PremiumFormField(
                                    value = direccionEntrega,
                                    onValueChange = { direccionEntrega = it },
                                    label = "Dirección de Entrega",
                                    icon = Icons.Default.LocationOn
                                )
                                PremiumFormField(
                                    value = costoEnvio,
                                    onValueChange = { costoEnvio = it },
                                    label = "Costo de Envío",
                                    icon = Icons.Default.LocalShipping
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            // ── Notas ──
            StaggeredAnimatedItem(index = 5) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Notas del Pedido", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = TextSecondary)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = notas,
                            onValueChange = { notas = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Instrucciones especiales...", color = TextMuted) },
                            shape = RoundedCornerShape(12.dp),
                            minLines = 2,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AccentBlue,
                                unfocusedBorderColor = BorderColor,
                                cursorColor = AccentBlue
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Add Products ──
            StaggeredAnimatedItem(index = 6) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Productos del Pedido",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(listOf(GradientStart, GradientEnd)))
                            .bounceClick(onClick = { showProductosModal = true })
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Add, null, Modifier.size(16.dp), tint = Color.White)
                            Text("Agregar", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            if (itemsPedido.isEmpty()) {
                StaggeredAnimatedItem(index = 7) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardBg),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.ShoppingBag, null, Modifier.size(48.dp), tint = TextMuted)
                            Spacer(Modifier.height(8.dp))
                            Text("Sin productos aún", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                            Text("Toca \"Agregar\" para añadir productos", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                    }
                }
            } else {
                itemsPedido.forEachIndexed { idx, item ->
                    StaggeredAnimatedItem(index = 7 + idx) {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = CardBg),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(AccentBlue.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${item.cantidad}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = AccentBlue)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        item.productoNombre,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        formatCop(item.precioUnitario) + " c/u",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                Text(
                                    formatCop(item.precioTotal),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = AccentBlue
                                )
                                IconButton(
                                    onClick = { itemsPedido = itemsPedido.toMutableList().also { it.removeAt(idx) } },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Close, null, Modifier.size(16.dp), tint = Color(0xFFEF4444))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Summary ──
            if (itemsPedido.isNotEmpty()) {
                StaggeredAnimatedItem(index = 8 + itemsPedido.size) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardBg),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Resumen", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                            Spacer(Modifier.height(12.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Subtotal", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                Text(formatCop(subtotal), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = TextPrimary)
                            }
                            if (tipoPedidoSeleccionado == TipoPedido.DELIVERY && (costoEnvio.toDoubleOrNull() ?: 0.0) > 0) {
                                Spacer(Modifier.height(6.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Envío", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                    Text(formatCop(costoEnvio.toDoubleOrNull() ?: 0.0), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = TextPrimary)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            HorizontalDivider(color = BorderColor)
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                Text(formatCop(total), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AccentBlue)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // ── Confirm Button ──
                StaggeredAnimatedItem(index = 9 + itemsPedido.size) {
                    Button(
                        onClick = { showModalPagarAhoraDespues = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        enabled = camposCompletos && itemsPedido.isNotEmpty() && !saving,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            disabledContainerColor = BorderColor
                        ),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    if (camposCompletos && itemsPedido.isNotEmpty()) Brush.linearGradient(listOf(GradientStart, GradientEnd))
                                    else Brush.linearGradient(listOf(BorderColor, BorderColor))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.CreditCard, null, Modifier.size(20.dp), tint = Color.White)
                                Text(
                                    if (saving) "Guardando..." else "Confirmar Pedido",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(80.dp))
    }

    // ── Payment Modal ──
    if (showModalPagarAhoraDespues) {
        Dialog(onDismissRequest = { showModalPagarAhoraDespues = false }) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(GradientStart, GradientEnd))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CreditCard, null, Modifier.size(28.dp), tint = Color.White)
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("Método de Pago", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                    Text(formatCop(total), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 28.sp), color = AccentBlue)
                    Spacer(Modifier.height(20.dp))

                    // ── Pagar Ahora ──
                    Button(
                        onClick = {
                            showModalPagarAhoraDespues = false
                            val numPedido = System.currentTimeMillis().toString().takeLast(6)
                            val cartItems = itemsPedido.map { item ->
                                CartItemParaPedido(
                                    productId = item.productoId,
                                    nombre = item.productoNombre,
                                    imagen = item.productoImagen,
                                    precioUnitario = item.precioUnitario,
                                    cantidad = item.cantidad
                                )
                            }
                            val pedidoIns = PedidoInsert(
                                organizationId = orgId!!,
                                tipoPedido = tipoPedidoSeleccionado!!.id,
                                estado = "pendiente",
                                numeroPedido = numPedido,
                                mesaId = mesaSeleccionada?.id,
                                clienteNombre = clienteNombre.ifBlank { null },
                                clienteTelefono = clienteTelefono.ifBlank { null },
                                direccionEntrega = direccionEntrega.ifBlank { null },
                                costoEnvio = costoEnvio.toDoubleOrNull() ?: 0.0,
                                total = total,
                                notas = notas.ifBlank { null },
                                meseroId = userId
                            )
                            val itemsIns = itemsPedido.map { item ->
                                PedidoItemInsert(
                                    pedidoId = "",
                                    productoId = item.productoId,
                                    cantidad = item.cantidad.toDouble(),
                                    precioUnitario = item.precioUnitario,
                                    precioTotal = item.precioTotal
                                )
                            }
                            PedidoPendienteHolder.setPedido(PedidoPendienteParaCaja(
                                cartItems = cartItems,
                                total = total,
                                pedidoInsert = pedidoIns,
                                itemsInsert = itemsIns,
                                mesaNumero = mesaSeleccionada?.numero
                            ))
                            // Marcar mesa como ocupada si se seleccionó una
                            if (mesaSeleccionada != null) {
                                scope.launch(Dispatchers.IO) {
                                    try {
                                        PedidosRepository.updateMesa(mesaSeleccionada!!.id, estado = "ocupada")
                                    } catch (_: Exception) {}
                                }
                            }
                            // Notificación push local
                            val numPedidoNotif = pedidoIns.numeroPedido
                            com.example.crece.util.NotificationHelper.showNotification(
                                context = context,
                                id = (200 + System.currentTimeMillis() % 10000).toInt(),
                                title = "🍽️ Nuevo pedido #$numPedidoNotif",
                                text = "${itemsPedido.size} producto(s) — ${formatCop(total)}${if (mesaSeleccionada != null) " • Mesa ${mesaSeleccionada!!.numero}" else ""}"
                            )
                            onNavigateToCaja()
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.linearGradient(listOf(GradientStart, GradientEnd))),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.CreditCard, null, Modifier.size(18.dp), tint = Color.White)
                                Text("Pagar Ahora", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // ── Pagar Después ──
                    Button(
                        onClick = {
                            showModalPagarAhoraDespues = false
                            saving = true
                            scope.launch {
                                try {
                                    val numPedido = System.currentTimeMillis().toString().takeLast(6)
                                    val pedido = PedidoInsert(
                                        organizationId = orgId!!,
                                        tipoPedido = tipoPedidoSeleccionado!!.id,
                                        estado = "pendiente",
                                        numeroPedido = numPedido,
                                        mesaId = mesaSeleccionada?.id,
                                        clienteNombre = clienteNombre.ifBlank { null },
                                        clienteTelefono = clienteTelefono.ifBlank { null },
                                        direccionEntrega = direccionEntrega.ifBlank { null },
                                        costoEnvio = costoEnvio.toDoubleOrNull() ?: 0.0,
                                        total = total,
                                        notas = notas.ifBlank { null },
                                        meseroId = userId
                                    )
                                    val itemsIns = itemsPedido.map { item ->
                                        PedidoItemInsert(
                                            pedidoId = "",
                                            productoId = item.productoId,
                                            cantidad = item.cantidad.toDouble(),
                                            precioUnitario = item.precioUnitario,
                                            precioTotal = item.precioTotal
                                        )
                                    }
                                    val result = withContext(Dispatchers.IO) {
                                        PedidosRepository.insertPedido(pedido, itemsIns)
                                    }
                                    if (result != null) {
                                        // Marcar mesa como ocupada si se seleccionó una
                                        if (mesaSeleccionada != null) {
                                            withContext(Dispatchers.IO) {
                                                try {
                                                    PedidosRepository.updateMesa(mesaSeleccionada!!.id, estado = "ocupada")
                                                } catch (_: Exception) {}
                                            }
                                        }
                                        // Notificación push local
                                        com.example.crece.util.NotificationHelper.showNotification(
                                            context = context,
                                            id = (200 + System.currentTimeMillis() % 10000).toInt(),
                                            title = "🍽️ Nuevo pedido #$numPedido",
                                            text = "${itemsPedido.size} producto(s) — ${formatCop(total)}${if (mesaSeleccionada != null) " • Mesa ${mesaSeleccionada!!.numero}" else ""}"
                                        )
                                        Toast.makeText(context, "Pedido creado exitosamente", Toast.LENGTH_SHORT).show()
                                        tipoPedidoSeleccionado = null
                                        mesaSeleccionada = null
                                        itemsPedido = emptyList()
                                        clienteNombre = ""
                                        clienteTelefono = ""
                                        direccionEntrega = ""
                                        costoEnvio = "0"
                                        notas = ""
                                    } else {
                                        Toast.makeText(context, "Error al crear pedido", Toast.LENGTH_SHORT).show()
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                                } finally {
                                    saving = false
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentGreen.copy(alpha = 0.1f)),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Save, null, Modifier.size(18.dp), tint = AccentGreen)
                            Text("Pagar Después", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = AccentGreen)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        "Cancelar",
                        modifier = Modifier
                            .bounceClick(onClick = { showModalPagarAhoraDespues = false })
                            .padding(8.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted
                    )
                }
            }
        }
    }

    // ── Products Modal ──
    if (showProductosModal) {
        ProductosModalPedido(
            productos = productosFiltrados,
            busqueda = busquedaProductos,
            onBusquedaChange = { busquedaProductos = it },
            onDismiss = { showProductosModal = false },
            onProductoSeleccionado = { producto ->
                val existente = itemsPedido.find { it.productoId == producto.id }
                if (existente != null) {
                    itemsPedido = itemsPedido.map {
                        if (it.productoId == producto.id) it.copy(
                            cantidad = it.cantidad + 1,
                            precioTotal = (it.cantidad + 1) * it.precioUnitario
                        ) else it
                    }
                } else {
                    itemsPedido = itemsPedido + LocalCartItem(
                        productoId = producto.id,
                        productoNombre = producto.nombre,
                        productoImagen = producto.imagen,
                        cantidad = 1,
                        precioUnitario = producto.precioVenta,
                        precioTotal = producto.precioVenta
                    )
                }
            },
            loading = loadingProductos
        )
    }
}

// ─── Premium Sub-Components ─────────────────────────────────────

@Composable
private fun PremiumTipoPedidoCard(
    tipo: TipoPedido,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradColors = tipoPedidoGradients[tipo] ?: listOf(AccentBlue, AccentPurple)
    Card(
        modifier = modifier
            .heightIn(min = 160.dp)
            .bounceClick(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(gradColors)),
                contentAlignment = Alignment.Center
            ) {
                Icon(tipo.icon, null, Modifier.size(28.dp), tint = Color.White)
            }
            Spacer(Modifier.height(14.dp))
            Text(
                tipo.label,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
                color = TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                tipo.descripcion,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, lineHeight = 14.sp),
                color = TextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PremiumMesaCard(
    mesa: Mesa,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (isSelected) Brush.linearGradient(listOf(GradientStart, GradientEnd)) else Brush.linearGradient(listOf(CardBg, CardBg))
    val textColor = if (isSelected) Color.White else TextPrimary
    val subColor = if (isSelected) Color.White.copy(alpha = 0.8f) else TextSecondary
    Card(
        modifier = Modifier
            .size(72.dp)
            .bounceClick(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bg)
                .then(if (!isSelected) Modifier.border(1.dp, BorderColor, RoundedCornerShape(16.dp)) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${mesa.numero}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = textColor)
                Text("${mesa.capacidad}p", style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = subColor)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PremiumFormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        leadingIcon = {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AccentBlue.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, Modifier.size(18.dp), tint = AccentBlue)
            }
        },
        shape = RoundedCornerShape(14.dp),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AccentBlue,
            unfocusedBorderColor = BorderColor,
            cursorColor = AccentBlue,
            focusedLabelColor = AccentBlue
        )
    )
}

// ─── Products Modal ─────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductosModalPedido(
    productos: List<Producto>,
    busqueda: String,
    onBusquedaChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onProductoSeleccionado: (Producto) -> Unit,
    loading: Boolean
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 600.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = BgColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Seleccionar Producto",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444).copy(alpha = 0.1f))
                    ) {
                        Icon(Icons.Default.Close, null, Modifier.size(18.dp), tint = Color(0xFFEF4444))
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Search Bar
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Search, null, Modifier.size(20.dp), tint = TextMuted)
                        Spacer(Modifier.width(10.dp))
                        BasicTextField(
                            value = busqueda,
                            onValueChange = onBusquedaChange,
                            modifier = Modifier.weight(1f).padding(vertical = 12.dp),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                            decorationBox = { innerTextField ->
                                if (busqueda.isEmpty()) {
                                    Text("Buscar producto...", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                                }
                                innerTextField()
                            }
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Products List
                if (loading) {
                    Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        LottieLoading(size = 80.dp)
                    }
                } else if (productos.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Search, null, Modifier.size(48.dp), tint = TextMuted)
                            Spacer(Modifier.height(8.dp))
                            Text("No se encontraron productos", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(productos) { producto ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .bounceClick(onClick = { onProductoSeleccionado(producto) }),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = CardBg),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    val avatarColors = listOf(
                                        Color(0xFF667EEA), Color(0xFF10B981), Color(0xFFF59E0B),
                                        Color(0xFFEF4444), Color(0xFF8B5CF6), Color(0xFF06B6D4)
                                    )
                                    val color = avatarColors[producto.nombre.hashCode().mod(avatarColors.size).let { if (it < 0) it + avatarColors.size else it }]
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(color.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            producto.nombre.take(2).uppercase(),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = color
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            producto.nombre,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (!producto.codigo.isNullOrBlank()) {
                                            Text(
                                                producto.codigo,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextMuted
                                            )
                                        }
                                    }
                                    Text(
                                        formatCop(producto.precioVenta),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = AccentBlue
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(GradientStart, GradientEnd))),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Add, null, Modifier.size(16.dp), tint = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
