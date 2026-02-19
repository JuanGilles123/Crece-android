package com.example.crece.ui.screens.dashboard

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import com.example.crece.ui.components.LottieLoading
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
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
import com.example.crece.data.models.AbonoCredito
import com.example.crece.data.models.Credito
import com.example.crece.data.models.EstadisticasCreditos
import com.example.crece.data.repository.CreditosRepository
import com.example.crece.ui.auth.AuthViewModel
import com.example.crece.ui.components.StaggeredAnimatedItem
import com.example.crece.ui.components.bounceClick
import com.example.crece.util.formatCop
import com.example.crece.util.parseMilesInput
import com.example.crece.util.formatMilesInput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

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
private val AccentRed = Color(0xFFEF4444)
private val AccentBlue = Color(0xFF667EEA)
private val AccentCyan = Color(0xFF06B6D4)
private val AccentPurple = Color(0xFF764BA2)

private val avatarColors = listOf(
    Color(0xFF667EEA), Color(0xFF10B981), Color(0xFFF59E0B),
    Color(0xFFEF4444), Color(0xFF8B5CF6), Color(0xFF06B6D4),
    Color(0xFFEC4899)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreditosContent(authViewModel: AuthViewModel) {
    val orgId = authViewModel.state.value.orgId
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current

    var creditos by remember { mutableStateOf<List<Credito>>(emptyList()) }
    var estadisticas by remember { mutableStateOf<EstadisticasCreditos?>(null) }
    var loading by remember { mutableStateOf(true) }
    var busqueda by remember { mutableStateOf("") }
    var filtroEstado by remember { mutableStateOf("todos") }
    var creditoSeleccionado by remember { mutableStateOf<Credito?>(null) }
    var showDetalle by remember { mutableStateOf(false) }
    var showRegistrarPago by remember { mutableStateOf(false) }
    var expandedFiltro by remember { mutableStateOf(false) }

    fun load() {
        if (orgId == null) return
        scope.launch {
            loading = true
            val estadoFiltro = if (filtroEstado == "todos") null else filtroEstado
            val resultCreditos = withContext(Dispatchers.IO) {
                CreditosRepository.fetchCreditos(orgId, estadoFiltro)
            }
            val resultStats = withContext(Dispatchers.IO) {
                CreditosRepository.fetchEstadisticas(orgId)
            }
            creditos = resultCreditos
            estadisticas = resultStats
            loading = false
        }
    }

    LaunchedEffect(orgId, filtroEstado) {
        if (orgId == null) {
            loading = false
            return@LaunchedEffect
        }
        load()
    }

    val creditosFiltrados = remember(creditos, busqueda) {
        if (busqueda.isBlank()) creditos
        else {
            val q = busqueda.lowercase()
            creditos.filter { credito ->
                credito.cliente?.nombre?.lowercase()?.contains(q) == true ||
                credito.cliente?.documento?.lowercase()?.contains(q) == true ||
                credito.cliente?.telefono?.lowercase()?.contains(q) == true ||
                credito.cliente?.email?.lowercase()?.contains(q) == true ||
                credito.venta?.numeroVenta?.lowercase()?.contains(q) == true
            }
        }
    }

    // Agrupar créditos por cliente
    val creditosAgrupados = remember(creditosFiltrados) {
        val agrupados = mutableMapOf<String, MutableList<Credito>>()
        creditosFiltrados.forEach { credito ->
            val clienteId = credito.clienteId ?: "sin-cliente"
            if (!agrupados.containsKey(clienteId)) {
                agrupados[clienteId] = mutableListOf()
            }
            agrupados[clienteId]!!.add(credito)
        }
        agrupados.map { (clienteId, creditosList) ->
            val cliente = creditosList.firstOrNull()?.cliente
            GrupoCreditoCliente(
                cliente = cliente,
                clienteId = clienteId,
                creditos = creditosList,
                totalPendiente = creditosList.sumOf { it.montoPendiente },
                totalPagado = creditosList.sumOf { it.montoPagado },
                totalCredito = creditosList.sumOf { it.montoTotal }
            )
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
        CreditosGradientHeader(onRefresh = { load() })

        Spacer(Modifier.height(20.dp))

        // ── Estadísticas Premium ──
        if (estadisticas != null) {
            StaggeredAnimatedItem(index = 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PremiumEstadisticaCard(
                        icon = Icons.Default.Description,
                        iconGradient = listOf(AccentBlue, AccentPurple),
                        label = "Total Créditos",
                        value = estadisticas!!.totalCreditos.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    PremiumEstadisticaCard(
                        icon = Icons.Default.Receipt,
                        iconGradient = listOf(AccentOrange, Color(0xFFE67E22)),
                        label = "Total Pendiente",
                        value = formatCop(estadisticas!!.totalPendiente),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            StaggeredAnimatedItem(index = 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PremiumEstadisticaCard(
                        icon = Icons.Default.CheckCircle,
                        iconGradient = listOf(AccentGreen, Color(0xFF059669)),
                        label = "Total Pagado",
                        value = formatCop(estadisticas!!.totalPagado),
                        modifier = Modifier.weight(1f)
                    )
                    PremiumEstadisticaCard(
                        icon = Icons.Default.Warning,
                        iconGradient = listOf(AccentRed, Color(0xFFDC2626)),
                        label = "Vencidos",
                        value = estadisticas!!.creditosVencidos.toString(),
                        subvalue = formatCop(estadisticas!!.totalVencido),
                        modifier = Modifier.weight(1f),
                        isDanger = true
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── Búsqueda y filtros premium ──
        StaggeredAnimatedItem(index = 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Search bar premium
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(GradientStart, GradientEnd))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Search, null, Modifier.size(16.dp), tint = Color.White)
                        }
                        Spacer(Modifier.width(10.dp))
                        BasicTextField(
                            value = busqueda,
                            onValueChange = { busqueda = it },
                            modifier = Modifier.weight(1f),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                            singleLine = true,
                            decorationBox = { inner ->
                                Box {
                                    if (busqueda.isEmpty()) {
                                        Text(
                                            "Buscar cliente...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextMuted
                                        )
                                    }
                                    inner()
                                }
                            }
                        )
                    }
                }
                // Filtro premium
                Box {
                    Card(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { expandedFiltro = true },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardBg),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.FilterList, null, Modifier.size(18.dp), tint = GradientStart)
                            Text(
                                when (filtroEstado) {
                                    "todos" -> "Todos"
                                    "pendiente" -> "Pendientes"
                                    "parcial" -> "Parciales"
                                    "pagado" -> "Pagados"
                                    "vencido" -> "Vencidos"
                                    else -> "Todos"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = TextPrimary
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = expandedFiltro,
                        onDismissRequest = { expandedFiltro = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Todos los estados") },
                            onClick = { filtroEstado = "todos"; expandedFiltro = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Pendientes") },
                            onClick = { filtroEstado = "pendiente"; expandedFiltro = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Parciales") },
                            onClick = { filtroEstado = "parcial"; expandedFiltro = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Pagados") },
                            onClick = { filtroEstado = "pagado"; expandedFiltro = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Vencidos") },
                            onClick = { filtroEstado = "vencido"; expandedFiltro = false }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── Lista de créditos ──
        if (loading) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                LottieLoading(size = 80.dp)
            }
        } else if (creditosAgrupados.isEmpty()) {
            StaggeredAnimatedItem(index = 3) {
                EmptyCreditosCard()
            }
        } else {
            var itemIndex = 3
            creditosAgrupados.forEach { grupo ->
                if (grupo.creditos.size > 1) {
                    StaggeredAnimatedItem(index = itemIndex++) {
                        PremiumGrupoHeader(
                            grupo = grupo,
                            onRecordarPago = { generarMensajeWhatsApp(grupo, context) }
                        )
                    }
                }
                grupo.creditos.forEach { credito ->
                    StaggeredAnimatedItem(index = itemIndex++) {
                        PremiumCreditoCard(
                            credito = credito,
                            onVerDetalle = {
                                creditoSeleccionado = credito
                                showDetalle = true
                            },
                            onRecordarPago = {
                                generarMensajeWhatsApp(
                                    GrupoCreditoCliente(
                                        cliente = credito.cliente,
                                        clienteId = credito.clienteId ?: "",
                                        creditos = listOf(credito),
                                        totalPendiente = credito.montoPendiente,
                                        totalPagado = credito.montoPagado,
                                        totalCredito = credito.montoTotal
                                    ),
                                    context
                                )
                            },
                            onRegistrarPago = {
                                creditoSeleccionado = credito
                                showRegistrarPago = true
                            },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(80.dp))
    }

    // Dialog de detalle
    if (showDetalle && creditoSeleccionado != null) {
        DetalleCreditoDialog(
            credito = creditoSeleccionado!!,
            onDismiss = {
                showDetalle = false
                creditoSeleccionado = null
            },
            onEliminarAbono = { abonoId ->
                scope.launch {
                    val result = withContext(Dispatchers.IO) {
                        CreditosRepository.deleteAbono(abonoId, creditoSeleccionado!!.id)
                    }
                    if (result.isSuccess) {
                        Toast.makeText(context, "Pago eliminado", Toast.LENGTH_SHORT).show()
                        load()
                    } else {
                        Toast.makeText(context, "Error al eliminar pago", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            authViewModel = authViewModel
        )
    }

    // Dialog de registrar pago
    if (showRegistrarPago && creditoSeleccionado != null) {
        RegistrarPagoDialog(
            credito = creditoSeleccionado!!,
            onDismiss = {
                showRegistrarPago = false
                creditoSeleccionado = null
            },
            onSuccess = {
                load()
                showRegistrarPago = false
                creditoSeleccionado = null
            },
            orgId = orgId ?: "",
            userId = authViewModel.state.value.user?.id
        )
    }
}

// ─── Data Classes ───────────────────────────────────────────────────
private data class GrupoCreditoCliente(
    val cliente: com.example.crece.data.models.Cliente?,
    val clienteId: String,
    val creditos: List<Credito>,
    var totalPendiente: Double,
    var totalPagado: Double,
    var totalCredito: Double
)

private data class EstadoBadge(
    val label: String,
    val color: Color,
    val icon: ImageVector
)

// ─── Premium Gradient Header ────────────────────────────────────────
@Composable
private fun CreditosGradientHeader(onRefresh: () -> Unit) {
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
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Gestión de Créditos",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp
                            ),
                            color = Color.White
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Administra y realiza seguimiento de las cuentas por cobrar",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                            .bounceClick(onClick = onRefresh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Refresh, null,
                            Modifier.size(20.dp),
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

// ─── Premium Estadistica Card ───────────────────────────────────────
@Composable
private fun PremiumEstadisticaCard(
    icon: ImageVector,
    iconGradient: List<Color>,
    label: String,
    value: String,
    subvalue: String? = null,
    modifier: Modifier = Modifier,
    isDanger: Boolean = false
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(iconGradient)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, Modifier.size(18.dp), tint = Color.White)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (isDanger) AccentRed else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
            if (subvalue != null) {
                Text(
                    subvalue,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDanger) AccentRed.copy(alpha = 0.8f) else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ─── Empty State Card ───────────────────────────────────────────────
@Composable
private fun EmptyCreditosCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 48.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(GradientStart.copy(alpha = 0.15f), GradientEnd.copy(alpha = 0.15f)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Description, null,
                    Modifier.size(32.dp),
                    tint = GradientStart
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "No se encontraron créditos",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Los créditos aparecerán aquí cuando se registren ventas a crédito",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ─── Premium Grupo Header ───────────────────────────────────────────
@Composable
private fun PremiumGrupoHeader(
    grupo: GrupoCreditoCliente,
    onRecordarPago: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Gradient avatar
                val initial = (grupo.cliente?.nombre?.firstOrNull() ?: '?').uppercaseChar()
                val colorIdx = (grupo.clienteId.hashCode().and(0x7FFFFFFF)) % avatarColors.size
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(avatarColors[colorIdx], avatarColors[(colorIdx + 1) % avatarColors.size])
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        initial.toString(),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        ),
                        color = Color.White
                    )
                }
                Column {
                    Text(
                        grupo.cliente?.nombre ?: "Cliente sin nombre",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        grupo.cliente?.documento?.let {
                            Text("Doc: $it", style = MaterialTheme.typography.bodySmall, color = TextMuted, maxLines = 1)
                        }
                        grupo.cliente?.telefono?.let {
                            Text("Tel: $it", style = MaterialTheme.typography.bodySmall, color = TextMuted, maxLines = 1)
                        }
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "Total Pendiente:",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                Text(
                    formatCop(grupo.totalPendiente),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = AccentRed
                )
                if (grupo.cliente?.telefono != null && grupo.totalPendiente > 0) {
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(AccentGreen)
                            .bounceClick(onClick = onRecordarPago)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Message, null, Modifier.size(14.dp), tint = Color.White)
                            Text(
                                "Recordar",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─── Premium Credito Card ───────────────────────────────────────────
@Composable
private fun PremiumCreditoCard(
    credito: Credito,
    onVerDetalle: () -> Unit,
    onRecordarPago: () -> Unit,
    onRegistrarPago: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cliente = credito.cliente
    val porcentajePagado = if (credito.montoTotal > 0) {
        (credito.montoPagado / credito.montoTotal) * 100
    } else 0.0

    val estadoBadge = when {
        credito.estado == "pagado" -> EstadoBadge("Pagado", AccentGreen, Icons.Default.CheckCircle)
        credito.estado == "parcial" -> EstadoBadge("Parcial", AccentOrange, Icons.Default.Receipt)
        else -> {
            val fechaVenc = credito.fechaVencimiento?.let {
                try { java.time.LocalDate.parse(it) } catch (e: Exception) { null }
            }
            val estaVencido = fechaVenc != null && fechaVenc < java.time.LocalDate.now()
            if (estaVencido) {
                EstadoBadge("Vencido", AccentRed, Icons.Default.Warning)
            } else {
                EstadoBadge("Pendiente", AccentOrange, Icons.Default.Receipt)
            }
        }
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header con avatar + estado
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Gradient avatar
                    val initial = (cliente?.nombre?.firstOrNull() ?: '?').uppercaseChar()
                    val colorIdx = ((credito.clienteId ?: "").hashCode().and(0x7FFFFFFF)) % avatarColors.size
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(avatarColors[colorIdx], avatarColors[(colorIdx + 1) % avatarColors.size])
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            initial.toString(),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    Column {
                        Text(
                            cliente?.nombre ?: "Cliente sin nombre",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            credito.venta?.numeroVenta?.let {
                                Text(
                                    "Venta: $it",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted,
                                    maxLines = 1
                                )
                            }
                            cliente?.telefono?.let {
                                Text("Tel: $it", style = MaterialTheme.typography.bodySmall, color = TextMuted, maxLines = 1)
                            }
                        }
                    }
                }
                // Estado badge premium
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(estadoBadge.color.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(estadoBadge.icon, null, Modifier.size(13.dp), tint = estadoBadge.color)
                        Text(
                            estadoBadge.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = estadoBadge.color
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Montos en cards pequeñas
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Total
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF0F4FF))
                        .padding(10.dp)
                ) {
                    Column {
                        Text("Total", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(
                            formatCop(credito.montoTotal),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                // Pagado
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AccentGreen.copy(alpha = 0.08f))
                        .padding(10.dp)
                ) {
                    Column {
                        Text("Pagado", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(
                            formatCop(credito.montoPagado),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = AccentGreen,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                // Pendiente
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AccentRed.copy(alpha = 0.08f))
                        .padding(10.dp)
                ) {
                    Column {
                        Text("Pendiente", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(
                            formatCop(credito.montoPendiente),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = AccentRed,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Barra de progreso gradient
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(BorderColor)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((porcentajePagado / 100.0).toFloat())
                            .fillMaxSize()
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                Brush.horizontalGradient(listOf(GradientStart, GradientEnd))
                            )
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "${porcentajePagado.toInt()}% pagado",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }

            // Fecha de vencimiento
            credito.fechaVencimiento?.let {
                Spacer(Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.CalendarToday, null, Modifier.size(14.dp), tint = TextMuted)
                    val fechaFormateada = remember(it) {
                        try {
                            val fecha = java.time.LocalDate.parse(it)
                            val meses = arrayOf(
                                "enero", "febrero", "marzo", "abril", "mayo", "junio",
                                "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
                            )
                            "${fecha.dayOfMonth} de ${meses[fecha.monthValue - 1]} de ${fecha.year}"
                        } catch (e: Exception) { it }
                    }
                    Text(
                        "Vence: $fechaFormateada",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Botones de acción premium circulares
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Ver Detalle
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                        .bounceClick(onClick = onVerDetalle)
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Visibility, null, Modifier.size(15.dp), tint = GradientStart)
                        Text(
                            "Ver Detalle",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = GradientStart,
                            maxLines = 1
                        )
                    }
                }
                if (credito.montoPendiente > 0) {
                    if (cliente?.telefono != null) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AccentGreen)
                                .bounceClick(onClick = onRecordarPago)
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Message, null, Modifier.size(15.dp), tint = Color.White)
                                Text(
                                    "Recordar",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(listOf(GradientStart, GradientEnd)))
                            .bounceClick(onClick = onRegistrarPago)
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Add, null, Modifier.size(15.dp), tint = Color.White)
                            Text(
                                "Pagar",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─── WhatsApp Helper ────────────────────────────────────────────────
private fun generarMensajeWhatsApp(grupo: GrupoCreditoCliente, context: android.content.Context) {
    val cliente = grupo.cliente
    val telefono = cliente?.telefono

    if (telefono.isNullOrBlank()) {
        Toast.makeText(context, "El cliente no tiene número de teléfono registrado", Toast.LENGTH_LONG).show()
        return
    }

    val telefonoLimpio = telefono.replace(Regex("[^0-9]"), "")

    val mensaje = buildString {
        append("Hola ${cliente.nombre}, te recordamos que tienes ${grupo.creditos.size} ")
        append(if (grupo.creditos.size == 1) "crédito pendiente:\n\n" else "créditos pendientes:\n\n")

        grupo.creditos.forEachIndexed { index, credito ->
            append("${index + 1}. Crédito ${credito.venta?.numeroVenta ?: "N/A"}\n")
            append("   Total: ${formatCop(credito.montoTotal)}\n")
            append("   Pagado: ${formatCop(credito.montoPagado)}\n")
            append("   Pendiente: ${formatCop(credito.montoPendiente)}\n")
            credito.fechaVencimiento?.let {
                try {
                    val fecha = java.time.LocalDate.parse(it)
                    val fechaFormateada = "${fecha.dayOfMonth.toString().padStart(2, '0')}/${fecha.monthValue.toString().padStart(2, '0')}/${fecha.year}"
                    append("   Vence: $fechaFormateada\n")
                } catch (e: Exception) {
                    append("   Vence: $it\n")
                }
            }
            append("\n")
        }

        append("Total pendiente: ${formatCop(grupo.totalPendiente)}\n\n")
        append("Por favor, coordina el pago a la brevedad posible. Gracias.")
    }

    val intent = Intent(Intent.ACTION_VIEW).apply {
        data = Uri.parse("https://wa.me/$telefonoLimpio?text=${Uri.encode(mensaje)}")
    }

    try {
        context.startActivity(intent)
        Toast.makeText(context, "Abriendo WhatsApp", Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        Toast.makeText(context, "Error al abrir WhatsApp", Toast.LENGTH_LONG).show()
    }
}

// ─── Detalle Credito Dialog ─────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetalleCreditoDialog(
    credito: Credito,
    onDismiss: () -> Unit,
    onEliminarAbono: (String) -> Unit,
    authViewModel: AuthViewModel
) {
    var pestañaActiva by remember { mutableStateOf("resumen") }
    var abonos by remember { mutableStateOf<List<AbonoCredito>>(emptyList()) }
    var loadingAbonos by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(credito.id) {
        scope.launch {
            loadingAbonos = true
            abonos = withContext(Dispatchers.IO) {
                CreditosRepository.fetchAbonos(credito.id)
            }
            loadingAbonos = false
        }
    }

    val porcentajePagado = if (credito.montoTotal > 0) {
        (credito.montoPagado / credito.montoTotal) * 100
    } else 0.0

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxSize(0.9f),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Detalle del Crédito",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, "Cerrar")
                    }
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    TabButton(
                        label = "Resumen",
                        icon = Icons.Default.Description,
                        selected = pestañaActiva == "resumen",
                        onClick = { pestañaActiva = "resumen" },
                        modifier = Modifier.weight(1f)
                    )
                    TabButton(
                        label = "Abonos (${abonos.size})",
                        icon = Icons.Default.Receipt,
                        selected = pestañaActiva == "abonos",
                        onClick = { pestañaActiva = "abonos" },
                        modifier = Modifier.weight(1f)
                    )
                    TabButton(
                        label = "Productos (${credito.venta?.items?.size ?: 0})",
                        icon = Icons.Default.ShoppingCart,
                        selected = pestañaActiva == "productos",
                        onClick = { pestañaActiva = "productos" },
                        modifier = Modifier.weight(1f),
                        enabled = credito.venta?.items != null && credito.venta.items.isNotEmpty()
                    )
                }

                HorizontalDivider()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    when (pestañaActiva) {
                        "resumen" -> DetalleResumenTab(credito, porcentajePagado)
                        "abonos" -> DetalleAbonosTab(
                            abonos = abonos,
                            loading = loadingAbonos,
                            credito = credito,
                            onEliminarAbono = onEliminarAbono
                        )
                        "productos" -> DetalleProductosTab(credito)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.heightIn(min = 44.dp, max = 56.dp)
                    ) {
                        Text("Cerrar", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun TabButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val backgroundColor = if (selected) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
    } else {
        Color.Transparent
    }
    val textColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = modifier
            .heightIn(min = 48.dp, max = 56.dp)
            .clickable(enabled = enabled) { onClick() },
        color = backgroundColor
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, null, Modifier.size(20.dp), tint = textColor)
            Spacer(Modifier.height(4.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = textColor,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1
            )
            if (selected) {
                Spacer(Modifier.height(4.dp))
                HorizontalDivider(
                    modifier = Modifier.fillMaxWidth(0.8f),
                    thickness = 2.dp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// ─── Detalle Resumen Tab ────────────────────────────────────────────
@Composable
private fun DetalleResumenTab(credito: Credito, porcentajePagado: Double) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Información del Cliente",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text("Nombre: ${credito.cliente?.nombre ?: "N/A"}")
            credito.cliente?.documento?.let { Text("Documento: $it") }
            credito.cliente?.telefono?.let { Text("Teléfono: $it") }
            credito.cliente?.email?.let { Text("Email: $it") }
        }

        HorizontalDivider()

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Información del Crédito",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            credito.createdAt?.let { createdAt ->
                val fechaFormateada = remember(createdAt) {
                    try {
                        val fecha = java.time.LocalDateTime.parse(createdAt.replace(" ", "T"))
                        val meses = arrayOf(
                            "enero", "febrero", "marzo", "abril", "mayo", "junio",
                            "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
                        )
                        "${fecha.dayOfMonth} de ${meses[fecha.monthValue - 1]} de ${fecha.year} a las ${fecha.hour.toString().padStart(2, '0')}:${fecha.minute.toString().padStart(2, '0')}"
                    } catch (e: Exception) { createdAt }
                }
                Text("Fecha de Creación: $fechaFormateada")
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFf0f9ff),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFbae6fd))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Monto Total", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(formatCop(credito.montoTotal), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Monto Pagado", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(formatCop(credito.montoPagado), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFF16a34a))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Monto Pendiente", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(formatCop(credito.montoPendiente), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFFdc2626))
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Progreso de pago", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${porcentajePagado.toInt()}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth().height(12.dp),
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth((porcentajePagado / 100.0).toFloat()).fillMaxSize(),
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primary
                            ) {}
                        }
                    }
                }
            }

            credito.fechaVencimiento?.let { fechaVenc ->
                val fechaFormateada = remember(fechaVenc) {
                    try {
                        val fecha = java.time.LocalDate.parse(fechaVenc)
                        val meses = arrayOf(
                            "enero", "febrero", "marzo", "abril", "mayo", "junio",
                            "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
                        )
                        "${fecha.dayOfMonth} de ${meses[fecha.monthValue - 1]} de ${fecha.year}"
                    } catch (e: Exception) { fechaVenc }
                }
                Text("Fecha de Vencimiento: $fechaFormateada")
            }
            Text("Estado: ${when (credito.estado) {
                "pagado" -> "Pagado"
                "parcial" -> "Pago Parcial"
                "vencido" -> "Vencido"
                else -> "Pendiente"
            }}")
            credito.notas?.let { Text("Notas: $it") }
        }

        HorizontalDivider()

        credito.venta?.let { venta ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Información de la Venta",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text("Número de Venta: ${venta.numeroVenta}")
                venta.createdAt?.let { createdAt ->
                    val fechaFormateada = remember(createdAt) {
                        try {
                            val fecha = java.time.LocalDateTime.parse(createdAt.replace(" ", "T"))
                            val meses = arrayOf(
                                "enero", "febrero", "marzo", "abril", "mayo", "junio",
                                "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
                            )
                            "${fecha.dayOfMonth} de ${meses[fecha.monthValue - 1]} de ${fecha.year} a las ${fecha.hour.toString().padStart(2, '0')}:${fecha.minute.toString().padStart(2, '0')}"
                        } catch (e: Exception) { createdAt }
                    }
                    Text("Fecha: $fechaFormateada")
                }
            }
        }
    }
}

// ─── Detalle Abonos Tab ─────────────────────────────────────────────
@Composable
private fun DetalleAbonosTab(
    abonos: List<AbonoCredito>,
    loading: Boolean,
    credito: Credito,
    onEliminarAbono: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            "Historial de Abonos y Pagos",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        if (loading) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                LottieLoading(size = 64.dp)
            }
        } else if (abonos.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Receipt, null,
                        Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "No se han registrado abonos aún",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }
            }
        } else {
            abonos.forEach { abono ->
                AbonoCard(
                    abono = abono,
                    credito = credito,
                    abonos = abonos,
                    onEliminar = { onEliminarAbono(abono.id) }
                )
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

// ─── Abono Card ─────────────────────────────────────────────────────
@Composable
private fun AbonoCard(
    abono: AbonoCredito,
    credito: Credito,
    abonos: List<AbonoCredito>,
    onEliminar: () -> Unit
) {
    val pagosOrdenados = abonos.sortedBy { it.createdAt ?: "" }
    val indicePago = pagosOrdenados.indexOfFirst { it.id == abono.id }
    val montoPagadoAntes = pagosOrdenados.take(indicePago).sumOf { it.monto }
    val montoPendienteAntes = credito.montoTotal - montoPagadoAntes
    val montoPago = abono.monto
    val esPagoTotal = montoPago >= montoPendienteAntes
    val montoPendienteDespues = (montoPendienteAntes - montoPago).coerceAtLeast(0.0)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        formatCop(abono.monto),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "- ${abono.metodoPago}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (esPagoTotal) Color(0xFF16a34a).copy(alpha = 0.15f) else Color(0xFFd97706).copy(alpha = 0.15f)
                    ) {
                        Text(
                            if (esPagoTotal) "Pago Total" else "Abono Parcial",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (esPagoTotal) Color(0xFF16a34a) else Color(0xFFd97706),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.CalendarToday, null, Modifier.size(16.dp), tint = Color(0xFF0284c7))
                    Text(
                        remember(abono.createdAt) {
                            abono.createdAt?.let {
                                try {
                                    val fecha = java.time.LocalDateTime.parse(it.replace(" ", "T"))
                                    val meses = arrayOf(
                                        "enero", "febrero", "marzo", "abril", "mayo", "junio",
                                        "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
                                    )
                                    "${fecha.dayOfMonth} de ${meses[fecha.monthValue - 1]} de ${fecha.year} a las ${fecha.hour.toString().padStart(2, '0')}:${fecha.minute.toString().padStart(2, '0')}"
                                } catch (e: Exception) { it }
                            } ?: "Fecha no disponible"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF0c4a6e),
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Pendiente antes: ${formatCop(montoPendienteAntes)}", style = MaterialTheme.typography.bodySmall)
                        Text("Pendiente después: ${formatCop(montoPendienteDespues)}", style = MaterialTheme.typography.bodySmall)
                        if (!esPagoTotal) {
                            Text(
                                "⚠️ Este es un abono parcial. Quedan ${formatCop(montoPendienteDespues)} pendientes.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFd97706),
                                fontWeight = FontWeight.Medium
                            )
                        } else {
                            Text(
                                "✅ Este pago completó el crédito.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF16a34a),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                abono.notas?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Notas: $it",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onEliminar) {
                Icon(Icons.Default.Delete, "Eliminar", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

// ─── Detalle Productos Tab ──────────────────────────────────────────
@Composable
private fun DetalleProductosTab(credito: Credito) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            "Productos de la Venta",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        val items = credito.venta?.items ?: emptyList()
        if (items.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.ShoppingCart, null,
                        Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "No hay productos registrados para esta venta",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }
            }
        } else {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(12.dp)
                ) {
                    Text("Producto", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Text("Cantidad", modifier = Modifier.width(80.dp), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End)
                    Text("Precio Unit.", modifier = Modifier.width(100.dp), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End)
                    Text("Subtotal", modifier = Modifier.width(100.dp), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End)
                }
                HorizontalDivider()
                items.forEach { item ->
                    val precioUnitario = item.precioVenta ?: item.precioUnitarioEffective
                    val cantidad = item.cantidadEffective.toInt()
                    val subtotal = item.precioTotal

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.nombre, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        }
                        Text(cantidad.toString(), modifier = Modifier.width(80.dp), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.End)
                        Text(formatCop(precioUnitario), modifier = Modifier.width(100.dp), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.End)
                        Text(formatCop(subtotal), modifier = Modifier.width(100.dp), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End)
                    }
                    HorizontalDivider()
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFf0f9ff))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(formatCop(credito.montoTotal), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ─── Registrar Pago Dialog ──────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RegistrarPagoDialog(
    credito: Credito,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit,
    orgId: String,
    userId: String?
) {
    var montoTexto by remember { mutableStateOf("") }
    var metodoPago by remember { mutableStateOf("Efectivo") }
    var notas by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current

    val montoNum = remember(montoTexto) { parseMilesInput(montoTexto) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Registrar Pago",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, "Cerrar")
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Cliente: ${credito.cliente?.nombre ?: "N/A"}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            softWrap = true
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Pendiente: ${formatCop(credito.montoPendiente)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Column {
                    Text("Monto a pagar *", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = montoTexto,
                        onValueChange = { nuevoTexto ->
                            val soloNumeros = nuevoTexto.replace(Regex("[^\\d]"), "")
                            montoTexto = soloNumeros
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("0") },
                        singleLine = true,
                        visualTransformation = androidx.compose.ui.text.input.VisualTransformation { originalText ->
                            val numeros = originalText.text.replace(Regex("[^\\d]"), "")
                            if (numeros.isEmpty()) {
                                TransformedText(
                                    androidx.compose.ui.text.AnnotatedString(""),
                                    OffsetMapping.Identity
                                )
                            } else {
                                val formateado = formatMilesInput(numeros)
                                TransformedText(
                                    androidx.compose.ui.text.AnnotatedString(formateado),
                                    object : OffsetMapping {
                                        override fun originalToTransformed(offset: Int): Int = formateado.length
                                        override fun transformedToOriginal(offset: Int): Int = numeros.length
                                    }
                                )
                            }
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }

                var expandedMetodo by remember { mutableStateOf(false) }
                Column {
                    Text("Método de pago *", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(8.dp))
                    Box {
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { expandedMetodo = true },
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(metodoPago, style = MaterialTheme.typography.bodyLarge, maxLines = 1, softWrap = false)
                                Icon(Icons.Default.ArrowDropDown, null)
                            }
                        }
                        DropdownMenu(
                            expanded = expandedMetodo,
                            onDismissRequest = { expandedMetodo = false }
                        ) {
                            listOf("Efectivo", "Transferencia", "Tarjeta", "Nequi").forEach { metodo ->
                                DropdownMenuItem(
                                    text = { Text(metodo) },
                                    onClick = { metodoPago = metodo; expandedMetodo = false }
                                )
                            }
                        }
                    }
                }

                Column {
                    Text("Notas (opcional)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = notas,
                        onValueChange = { notas = it },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp, max = 150.dp),
                        placeholder = { Text("Notas adicionales sobre el pago...") },
                        maxLines = 4,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).heightIn(min = 44.dp, max = 56.dp)
                    ) {
                        Text("Cancelar", maxLines = 1, softWrap = false, style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = {
                            val monto = parseMilesInput(montoTexto)
                            if (monto <= 0) {
                                Toast.makeText(context, "El monto debe ser mayor a cero", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (monto > credito.montoPendiente) {
                                Toast.makeText(
                                    context,
                                    "El monto no puede ser mayor al pendiente (${formatCop(credito.montoPendiente)})",
                                    Toast.LENGTH_LONG
                                ).show()
                                return@Button
                            }
                            scope.launch {
                                try {
                                    saving = true
                                    val result = withContext(Dispatchers.IO) {
                                        CreditosRepository.insertAbono(
                                            com.example.crece.data.models.AbonoCreditoInsert(
                                                creditoId = credito.id,
                                                organizationId = orgId,
                                                monto = monto,
                                                metodoPago = metodoPago,
                                                notas = notas.takeIf { it.isNotBlank() },
                                                userId = userId,
                                                fechaPago = null
                                            )
                                        )
                                    }
                                    saving = false
                                    if (result.isSuccess) {
                                        Toast.makeText(context, "Pago registrado exitosamente", Toast.LENGTH_SHORT).show()
                                        montoTexto = ""
                                        notas = ""
                                        onSuccess()
                                    } else {
                                        val errorMsg = result.exceptionOrNull()?.message ?: "Error desconocido"
                                        Toast.makeText(context, "Error al registrar pago: $errorMsg", Toast.LENGTH_LONG).show()
                                    }
                                } catch (e: Exception) {
                                    saving = false
                                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 44.dp, max = 56.dp),
                        enabled = !saving && parseMilesInput(montoTexto) > 0
                    ) {
                        if (saving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text("Registrar Pago", maxLines = 1, softWrap = false, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}
