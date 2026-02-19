package com.example.crece.ui.screens.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.crece.data.models.*
import com.example.crece.data.repository.EgresosRepository
import com.example.crece.ui.auth.AuthViewModel
import com.example.crece.util.formatCop
import com.example.crece.util.formatMilesInput
import com.example.crece.util.parseMilesInput
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// ============================================
// TABS
// ============================================

private enum class EgresoTab(val label: String, val icon: ImageVector) {
    GASTOS_FIJOS("Gastos Fijos", Icons.Default.CalendarMonth),
    GASTOS_VARIABLES("Gastos Variables", Icons.Default.MoneyOff),
    PROVEEDORES("Proveedores", Icons.Default.Store),
    ORDENES_COMPRA("Órdenes", Icons.Default.ShoppingCart),
    CREDITOS_PROV("Créditos Prov.", Icons.Default.CreditCard),
}

// ============================================
// MAIN COMPOSABLE
// ============================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EgresosContent(authViewModel: AuthViewModel) {
    val state = authViewModel.state.value
    val orgId = state.organization?.id ?: return
    val userId = state.user?.id ?: ""
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableStateOf(EgresoTab.GASTOS_VARIABLES) }
    var isLoading by remember { mutableStateOf(true) }

    // Data
    var estadisticas by remember { mutableStateOf(EstadisticasEgresos()) }
    var gastosFijos by remember { mutableStateOf<List<GastoFijo>>(emptyList()) }
    var gastosVariables by remember { mutableStateOf<List<GastoVariable>>(emptyList()) }
    var proveedores by remember { mutableStateOf<List<Proveedor>>(emptyList()) }
    var ordenesCompra by remember { mutableStateOf<List<OrdenCompraCompleta>>(emptyList()) }
    var creditosProveedores by remember { mutableStateOf<List<CreditoProveedor>>(emptyList()) }

    // Modals
    var showGastoFijoSheet by remember { mutableStateOf(false) }
    var editGastoFijo by remember { mutableStateOf<GastoFijo?>(null) }
    var showGastoVariableSheet by remember { mutableStateOf(false) }
    var editGastoVariable by remember { mutableStateOf<GastoVariable?>(null) }
    var showProveedorSheet by remember { mutableStateOf(false) }
    var editProveedor by remember { mutableStateOf<Proveedor?>(null) }
    var showOrdenCompraSheet by remember { mutableStateOf(false) }
    var editOrdenCompra by remember { mutableStateOf<OrdenCompraCompleta?>(null) }
    var showCreditoSheet by remember { mutableStateOf(false) }
    var showPagoSheet by remember { mutableStateOf<CreditoProveedor?>(null) } // crédito al que se le hace pago
    var showDeleteDialog by remember { mutableStateOf<Pair<String, String>?>(null) } // (type, id)

    fun refreshAll() {
        scope.launch {
            isLoading = true
            estadisticas = EgresosRepository.fetchEstadisticas(orgId)
            gastosFijos = EgresosRepository.fetchGastosFijos(orgId)
            gastosVariables = EgresosRepository.fetchGastosVariables(orgId)
            proveedores = EgresosRepository.fetchProveedores(orgId)
            ordenesCompra = EgresosRepository.fetchOrdenesCompra(orgId)
            creditosProveedores = EgresosRepository.fetchCreditosProveedores(orgId)
            isLoading = false
        }
    }

    LaunchedEffect(orgId) { refreshAll() }

    // Delete confirmation dialog
    showDeleteDialog?.let { (type, id) ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Confirmar eliminación") },
            text = { Text("¿Estás seguro de que deseas eliminar este registro?") },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            when (type) {
                                "gasto_fijo" -> EgresosRepository.eliminarGastoFijo(id)
                                "gasto_variable" -> EgresosRepository.eliminarGastoVariable(id)
                                "proveedor" -> EgresosRepository.eliminarProveedor(id)
                                "orden_compra" -> EgresosRepository.eliminarOrdenCompra(id)
                            }
                            showDeleteDialog = null
                            refreshAll()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) { Text("Cancelar") }
            }
        )
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    when (selectedTab) {
                        EgresoTab.GASTOS_FIJOS -> { editGastoFijo = null; showGastoFijoSheet = true }
                        EgresoTab.GASTOS_VARIABLES -> { editGastoVariable = null; showGastoVariableSheet = true }
                        EgresoTab.PROVEEDORES -> { editProveedor = null; showProveedorSheet = true }
                        EgresoTab.ORDENES_COMPRA -> { editOrdenCompra = null; showOrdenCompraSheet = true }
                        EgresoTab.CREDITOS_PROV -> { showCreditoSheet = true }
                    }
                },
                containerColor = Color(0xFF667EEA),
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, "Agregar")
            }
        },
        containerColor = Color.Transparent
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Gestión de Egresos",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF1E293B)
                )
                Spacer(Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .width(32.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            androidx.compose.ui.graphics.Brush.horizontalGradient(
                                listOf(Color(0xFF667EEA), Color(0xFF764BA2))
                            )
                        )
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Administra gastos, proveedores y compras",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF94A3B8)
                )
                Spacer(Modifier.height(4.dp))
            }

            // Estadísticas cards
            item {
                StatsRow(estadisticas)
            }

            // Tabs
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EgresoTab.entries.forEach { tab ->
                        val count = when (tab) {
                            EgresoTab.GASTOS_FIJOS -> gastosFijos.size
                            EgresoTab.GASTOS_VARIABLES -> gastosVariables.size
                            EgresoTab.PROVEEDORES -> proveedores.size
                            EgresoTab.ORDENES_COMPRA -> ordenesCompra.size
                            EgresoTab.CREDITOS_PROV -> creditosProveedores.size
                        }
                        FilterChip(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            label = { Text("${tab.label} ($count)") },
                            leadingIcon = { Icon(tab.icon, null, modifier = Modifier.size(16.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                            )
                        )
                    }
                }
            }

            // Loading
            if (isLoading) {
                item {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else {
                // Content by tab
                when (selectedTab) {
                    EgresoTab.GASTOS_FIJOS -> {
                        if (gastosFijos.isEmpty()) {
                            item { EmptyState("No hay gastos fijos registrados", Icons.Default.CalendarMonth) }
                        } else {
                            items(gastosFijos, key = { it.id }) { gasto ->
                                GastoFijoCard(
                                    gasto = gasto,
                                    proveedores = proveedores,
                                    onEdit = { editGastoFijo = gasto; showGastoFijoSheet = true },
                                    onDelete = { showDeleteDialog = "gasto_fijo" to gasto.id }
                                )
                            }
                        }
                    }
                    EgresoTab.GASTOS_VARIABLES -> {
                        if (gastosVariables.isEmpty()) {
                            item { EmptyState("No hay gastos variables registrados", Icons.Default.MoneyOff) }
                        } else {
                            items(gastosVariables, key = { it.id }) { gasto ->
                                GastoVariableCard(
                                    gasto = gasto,
                                    proveedores = proveedores,
                                    onEdit = { editGastoVariable = gasto; showGastoVariableSheet = true },
                                    onDelete = { showDeleteDialog = "gasto_variable" to gasto.id }
                                )
                            }
                        }
                    }
                    EgresoTab.PROVEEDORES -> {
                        if (proveedores.isEmpty()) {
                            item { EmptyState("No hay proveedores registrados", Icons.Default.Store) }
                        } else {
                            items(proveedores, key = { it.id }) { prov ->
                                ProveedorCard(
                                    proveedor = prov,
                                    onEdit = { editProveedor = prov; showProveedorSheet = true },
                                    onDelete = { showDeleteDialog = "proveedor" to prov.id }
                                )
                            }
                        }
                    }
                    EgresoTab.ORDENES_COMPRA -> {
                        if (ordenesCompra.isEmpty()) {
                            item { EmptyState("No hay órdenes de compra", Icons.Default.ShoppingCart) }
                        } else {
                            items(ordenesCompra, key = { it.id }) { orden ->
                                OrdenCompraCard(
                                    orden = orden,
                                    proveedores = proveedores,
                                    onEdit = { editOrdenCompra = orden; showOrdenCompraSheet = true },
                                    onDelete = { showDeleteDialog = "orden_compra" to orden.id }
                                )
                            }
                        }
                    }
                    EgresoTab.CREDITOS_PROV -> {
                        if (creditosProveedores.isEmpty()) {
                            item { EmptyState("No hay créditos con proveedores", Icons.Default.CreditCard) }
                        } else {
                            items(creditosProveedores, key = { it.id }) { credito ->
                                CreditoProveedorCard(
                                    credito = credito,
                                    proveedores = proveedores,
                                    onPagar = { showPagoSheet = credito }
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }

    // Bottom Sheets
    if (showGastoFijoSheet) {
        GastoFijoFormSheet(
            gasto = editGastoFijo,
            orgId = orgId,
            proveedores = proveedores,
            onDismiss = { showGastoFijoSheet = false },
            onSaved = { showGastoFijoSheet = false; refreshAll() }
        )
    }
    if (showGastoVariableSheet) {
        GastoVariableFormSheet(
            gasto = editGastoVariable,
            orgId = orgId,
            userId = userId,
            proveedores = proveedores,
            onDismiss = { showGastoVariableSheet = false },
            onSaved = { showGastoVariableSheet = false; refreshAll() }
        )
    }
    if (showProveedorSheet) {
        ProveedorFormSheet(
            proveedor = editProveedor,
            orgId = orgId,
            onDismiss = { showProveedorSheet = false },
            onSaved = { showProveedorSheet = false; refreshAll() }
        )
    }
    if (showOrdenCompraSheet) {
        OrdenCompraFormSheet(
            orden = editOrdenCompra,
            orgId = orgId,
            proveedores = proveedores,
            onDismiss = { showOrdenCompraSheet = false },
            onSaved = { showOrdenCompraSheet = false; refreshAll() }
        )
    }
    if (showCreditoSheet) {
        CreditoProveedorFormSheet(
            orgId = orgId,
            proveedores = proveedores,
            ordenesCompra = ordenesCompra,
            onDismiss = { showCreditoSheet = false },
            onSaved = { showCreditoSheet = false; refreshAll() }
        )
    }
    showPagoSheet?.let { credito ->
        PagoProveedorFormSheet(
            credito = credito,
            orgId = orgId,
            userId = userId,
            proveedores = proveedores,
            onDismiss = { showPagoSheet = null },
            onSaved = { showPagoSheet = null; refreshAll() }
        )
    }
}

// ============================================
// STATS ROW
// ============================================

@Composable
private fun StatsRow(stats: EstadisticasEgresos) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatCard("Total Egresos", formatCop(stats.totalEgresos), Color(0xFFDC2626), Icons.Default.MoneyOff)
        StatCard("G. Variables", formatCop(stats.totalGastosVariables), Color(0xFFD97706), Icons.Default.Payment, "${stats.cantidadGastosVariables} reg.")
        StatCard("G. Fijos (Proy.)", formatCop(stats.totalGastosFijos), Color(0xFF1E40AF), Icons.Default.CalendarMonth, "${stats.cantidadGastosFijos} activos")
        StatCard("Créditos Pend.", formatCop(stats.totalCreditosPendientes), Color(0xFFDC2626), Icons.Default.Warning, "${stats.cantidadCreditos} créditos")
    }
}

@Composable
private fun StatCard(title: String, value: String, color: Color, icon: ImageVector, subtitle: String? = null) {
    Card(
        modifier = Modifier.width(160.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis, color = Color(0xFF1E293B))
            Text(title, style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
            }
        }
    }
}

@Composable
private fun EmptyState(message: String, icon: ImageVector) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF1F5F9)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, modifier = Modifier.size(28.dp), tint = Color(0xFFCBD5E1))
            }
            Text(message, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF94A3B8))
        }
    }
}

// ============================================
// CARDS
// ============================================

@Composable
private fun GastoFijoCard(gasto: GastoFijo, proveedores: List<Proveedor>, onEdit: () -> Unit, onDelete: () -> Unit) {
    val provNombre = proveedores.find { it.id == gasto.proveedorId }?.nombre
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(gasto.nombre, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    if (provNombre != null) Text("Proveedor: $provNombre", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row {
                    StatusBadge(if (gasto.activo) "Activo" else "Inactivo", if (gasto.activo) Color(0xFF16A34A) else Color(0xFF9CA3AF))
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Monto", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatCop(gasto.monto), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Frecuencia", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(gasto.frecuencia.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Editar", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) }
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "Eliminar", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp)) }
            }
        }
    }
}

@Composable
private fun GastoVariableCard(gasto: GastoVariable, proveedores: List<Proveedor>, onEdit: () -> Unit, onDelete: () -> Unit) {
    val provNombre = proveedores.find { it.id == gasto.proveedorId }?.nombre
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(gasto.nombre, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(formatFecha(gasto.fecha), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(formatCop(gasto.monto), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
            }
            if (provNombre != null) {
                Text("Proveedor: $provNombre", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (!gasto.metodoPago.isNullOrBlank()) {
                Text("Pago: ${gasto.metodoPago.replaceFirstChar { it.uppercase() }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Editar", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) }
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "Eliminar", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp)) }
            }
        }
    }
}

@Composable
private fun ProveedorCard(proveedor: Proveedor, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFF0F4FF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Store, null, tint = Color(0xFF667EEA), modifier = Modifier.size(20.dp))
                    }
                    Column {
                        Text(proveedor.nombre, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        if (!proveedor.nit.isNullOrBlank()) Text("NIT: ${proveedor.nit}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                StatusBadge(if (proveedor.activo) "Activo" else "Inactivo", if (proveedor.activo) Color(0xFF16A34A) else Color(0xFF9CA3AF))
            }
            Spacer(Modifier.height(8.dp))
            if (!proveedor.contactoNombre.isNullOrBlank()) Text("Contacto: ${proveedor.contactoNombre}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (!proveedor.telefono.isNullOrBlank()) Text("Tel: ${proveedor.telefono}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (!proveedor.email.isNullOrBlank()) Text("Email: ${proveedor.email}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Editar", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) }
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "Eliminar", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp)) }
            }
        }
    }
}

@Composable
private fun OrdenCompraCard(orden: OrdenCompraCompleta, proveedores: List<Proveedor>, onEdit: () -> Unit, onDelete: () -> Unit) {
    val provNombre = proveedores.find { it.id == orden.proveedorId }?.nombre
    val estadoColor = when (orden.estado) {
        "borrador" -> Color(0xFF9CA3AF)
        "enviada" -> Color(0xFF2563EB)
        "recibida" -> Color(0xFF16A34A)
        "facturada" -> Color(0xFF7C3AED)
        "cancelada" -> Color(0xFFDC2626)
        else -> Color(0xFF9CA3AF)
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(orden.numeroOrden ?: "Sin número", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                    if (provNombre != null) Text(provNombre, style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                }
                StatusBadge(orden.estado.replaceFirstChar { it.uppercase() }, estadoColor)
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total: ${formatCop(orden.total)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                if (orden.fechaOrden != null) Text(formatFecha(orden.fechaOrden), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Editar", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) }
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "Eliminar", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp)) }
            }
        }
    }
}

@Composable
private fun CreditoProveedorCard(credito: CreditoProveedor, proveedores: List<Proveedor>, onPagar: () -> Unit) {
    val provNombre = proveedores.find { it.id == credito.proveedorId }?.nombre
    val estadoColor = when (credito.estado) {
        "pendiente" -> Color(0xFFD97706)
        "parcial" -> Color(0xFF2563EB)
        "pagado" -> Color(0xFF16A34A)
        "vencido" -> Color(0xFFDC2626)
        else -> Color(0xFF9CA3AF)
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(provNombre ?: "Proveedor", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    if (!credito.facturaNumero.isNullOrBlank()) Text("Factura: ${credito.facturaNumero}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (credito.fechaVencimiento != null) Text("Vence: ${formatFecha(credito.fechaVencimiento)}", style = MaterialTheme.typography.bodySmall, color = if (credito.estado == "vencido") Color(0xFFDC2626) else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                StatusBadge(credito.estado.replaceFirstChar { it.uppercase() }, estadoColor)
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Total", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatCop(credito.montoTotal), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Pagado", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatCop(credito.montoPagado), style = MaterialTheme.typography.bodyMedium, color = Color(0xFF16A34A))
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Pendiente", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatCop(credito.montoPendiente), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                }
            }
            // Botón de pago si tiene pendiente
            if (credito.montoPendiente > 0 && credito.estado != "pagado") {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onPagar,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                ) {
                    Icon(Icons.Default.Payment, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Registrar Pago")
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(text: String, color: Color) {
    Text(
        text,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = color,
        modifier = Modifier
            .background(color.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

// ============================================
// FORM BOTTOM SHEETS
// ============================================

private val FRECUENCIAS = listOf("diario", "semanal", "quincenal", "mensual", "bimestral", "trimestral", "semestral", "anual")
private val METODOS_PAGO = listOf("efectivo", "transferencia", "tarjeta", "cheque")
private val ESTADOS_ORDEN = listOf("borrador", "enviada", "recibida", "facturada", "cancelada")

// Categorías predefinidas comunes para negocios (igual que la web)
private val CATEGORIAS_PREDEFINIDAS = listOf(
    "Alquiler", "Servicios Públicos", "Agua", "Luz", "Gas",
    "Internet", "Teléfono", "Nómina", "Salarios", "Seguros",
    "Impuestos", "Marketing", "Publicidad", "Mantenimiento",
    "Suministros de Oficina", "Limpieza", "Seguridad", "Software",
    "Suscripciones", "Transporte", "Logística", "Contabilidad",
    "Legal", "Servicios Profesionales", "Capacitación", "Eventos",
    "Donaciones", "Otros"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GastoFijoFormSheet(gasto: GastoFijo?, orgId: String, proveedores: List<Proveedor>, onDismiss: () -> Unit, onSaved: () -> Unit) {
    val scope = rememberCoroutineScope()
    // Campos del formulario — siguiendo exactamente GastoFijoModal.js de la web
    var nombre by remember { mutableStateOf(gasto?.nombre ?: "") }
    var descripcion by remember { mutableStateOf(gasto?.descripcion ?: "") }
    var montoDisplay by remember { mutableStateOf(
        gasto?.monto?.let { formatMilesInput(if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()) } ?: ""
    ) }
    var frecuencia by remember { mutableStateOf(gasto?.frecuencia ?: "mensual") }
    var diaPago by remember { mutableStateOf(gasto?.diaPago ?: "") }
    var metodoPago by remember { mutableStateOf(gasto?.metodoPago ?: "transferencia") }
    var fechaInicio by remember { mutableStateOf(gasto?.fechaInicio ?: todayString()) }
    var fechaFin by remember { mutableStateOf(gasto?.fechaFin ?: "") }
    var categoria by remember { mutableStateOf(gasto?.categoriaId ?: "") }
    var proveedorId by remember { mutableStateOf(gasto?.proveedorId) }
    var notas by remember { mutableStateOf(gasto?.notas ?: "") }
    var activo by remember { mutableStateOf(gasto?.activo ?: true) }
    var saving by remember { mutableStateOf(false) }

    // Proyección mensual calculada en tiempo real
    val montoNumerico = parseMilesInput(montoDisplay)
    val proyeccionMensual = remember(montoNumerico, frecuencia) {
        when (frecuencia) {
            "diario" -> montoNumerico * 30
            "semanal" -> montoNumerico * 4.33
            "quincenal" -> montoNumerico * 2
            "mensual" -> montoNumerico
            "bimestral" -> montoNumerico * 0.5
            "trimestral" -> montoNumerico / 3
            "semestral" -> montoNumerico / 6
            "anual" -> montoNumerico / 12
            else -> montoNumerico
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    if (gasto == null) "Nuevo Gasto Fijo" else "Editar Gasto Fijo",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                HorizontalDivider(Modifier.padding(top = 8.dp))
            }

            // ─── Sección: Información Básica ───
            item {
                Text("Información Básica", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            }
            item {
                OutlinedTextField(
                    value = nombre, onValueChange = { nombre = it },
                    label = { Text("Nombre *") },
                    placeholder = { Text("Ej: Alquiler, Servicios públicos, etc.") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
            }
            item {
                OutlinedTextField(
                    value = descripcion, onValueChange = { descripcion = it },
                    label = { Text("Descripción") },
                    placeholder = { Text("Descripción del gasto") },
                    modifier = Modifier.fillMaxWidth(), minLines = 2
                )
            }
            // Monto + Frecuencia en fila
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = montoDisplay,
                        onValueChange = { raw ->
                            val nums = raw.filter { it.isDigit() }
                            montoDisplay = formatMilesInput(nums)
                        },
                        label = { Text("Monto *") },
                        prefix = { Text("$ ") },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                    Box(Modifier.weight(1f)) {
                        DropdownField("Frecuencia *", frecuencia, FRECUENCIAS) { frecuencia = it }
                    }
                }
            }
            // Proyección mensual
            if (montoNumerico > 0) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E40AF).copy(alpha = 0.08f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Proyección mensual:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(formatCop(proyeccionMensual), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Color(0xFF1E40AF))
                        }
                    }
                }
            }
            // Día de Pago + Método de Pago en fila
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = diaPago,
                        onValueChange = { v ->
                            val filtered = v.filter { it.isDigit() }.take(2)
                            val num = filtered.toIntOrNull()
                            if (num == null || num in 1..31) diaPago = filtered
                        },
                        label = { Text("Día de Pago") },
                        placeholder = { Text("1-31") },
                        supportingText = { Text("Día del mes en que se realiza el pago", style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                    Box(Modifier.weight(1f)) {
                        DropdownField("Método de Pago", metodoPago, METODOS_PAGO) { metodoPago = it }
                    }
                }
            }

            // ─── Sección: Fechas ───
            item {
                Spacer(Modifier.height(4.dp))
                Text("Fechas", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = fechaInicio, onValueChange = { fechaInicio = it },
                        label = { Text("Fecha de Inicio *") },
                        placeholder = { Text("YYYY-MM-DD") },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                    OutlinedTextField(
                        value = fechaFin, onValueChange = { fechaFin = it },
                        label = { Text("Fecha de Finalización") },
                        placeholder = { Text("YYYY-MM-DD") },
                        supportingText = { Text("Dejar vacío si es permanente", style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                }
            }

            // ─── Sección: Clasificación ───
            item {
                Spacer(Modifier.height(4.dp))
                Text("Clasificación", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.weight(1f)) {
                        DropdownField(
                            "Categoría",
                            if (categoria.isBlank()) "Sin categoría" else categoria,
                            listOf("Sin categoría") + CATEGORIAS_PREDEFINIDAS
                        ) { selected ->
                            categoria = if (selected == "Sin categoría") "" else selected
                        }
                    }
                    Box(Modifier.weight(1f)) {
                        DropdownField(
                            "Proveedor",
                            proveedores.find { it.id == proveedorId }?.nombre ?: "Sin proveedor",
                            listOf("Sin proveedor") + proveedores.map { it.nombre }
                        ) { selected ->
                            proveedorId = if (selected == "Sin proveedor") null else proveedores.find { it.nombre == selected }?.id
                        }
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = notas, onValueChange = { notas = it },
                    label = { Text("Notas") },
                    placeholder = { Text("Notas adicionales") },
                    modifier = Modifier.fillMaxWidth(), minLines = 2
                )
            }
            // Checkbox Activo
            item {
                Row(
                    Modifier.fillMaxWidth().clickable { activo = !activo }.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    androidx.compose.material3.Checkbox(checked = activo, onCheckedChange = { activo = it })
                    Text("Gasto activo", style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Botones
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) { Text("Cancelar") }
                    Button(
                        onClick = {
                            val m = parseMilesInput(montoDisplay)
                            if (m <= 0 || nombre.isBlank()) return@Button
                            saving = true
                            scope.launch {
                                // Misma lógica de categoría que la web:
                                // Si es texto predefinido, guardarlo en notas si no hay tabla categorias_gastos
                                val categoriaId: String? = null
                                val notasFinal = if (categoria.isNotBlank() && notas.isBlank()) {
                                    "Categoría: $categoria"
                                } else if (categoria.isNotBlank() && notas.isNotBlank()) {
                                    "$notas\nCategoría: $categoria"
                                } else {
                                    notas.ifBlank { null }
                                }

                                if (gasto == null) {
                                    EgresosRepository.crearGastoFijo(GastoFijoInsert(
                                        organizationId = orgId,
                                        nombre = nombre.trim(),
                                        descripcion = descripcion.ifBlank { null },
                                        monto = m,
                                        frecuencia = frecuencia,
                                        diaPago = diaPago.ifBlank { null },
                                        metodoPago = metodoPago,
                                        fechaInicio = fechaInicio.ifBlank { todayString() },
                                        fechaFin = fechaFin.ifBlank { null },
                                        categoriaId = categoriaId,
                                        proveedorId = proveedorId,
                                        notas = notasFinal,
                                        activo = activo
                                    ))
                                } else {
                                    EgresosRepository.actualizarGastoFijo(gasto.id, buildMap {
                                        put("nombre", nombre.trim())
                                        put("descripcion", descripcion.ifBlank { null })
                                        put("monto", m)
                                        put("frecuencia", frecuencia)
                                        put("dia_pago", diaPago.ifBlank { null })
                                        put("metodo_pago", metodoPago)
                                        put("fecha_inicio", fechaInicio.ifBlank { null })
                                        put("fecha_fin", fechaFin.ifBlank { null })
                                        put("categoria_id", categoriaId)
                                        put("proveedor_id", proveedorId)
                                        put("notas", notasFinal)
                                        put("activo", activo)
                                        put("updated_at", nowIso())
                                    })
                                }
                                saving = false; onSaved()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = nombre.isNotBlank() && parseMilesInput(montoDisplay) > 0 && !saving
                    ) { Text(if (saving) "Guardando..." else if (gasto == null) "Crear" else "Actualizar") }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GastoVariableFormSheet(gasto: GastoVariable?, orgId: String, userId: String, proveedores: List<Proveedor>, onDismiss: () -> Unit, onSaved: () -> Unit) {
    val scope = rememberCoroutineScope()
    // Campos — siguiendo exactamente GastoVariableModal.js de la web
    var nombre by remember { mutableStateOf(gasto?.nombre ?: "") }
    var descripcion by remember { mutableStateOf(gasto?.descripcion ?: "") }
    var montoDisplay by remember { mutableStateOf(
        gasto?.monto?.let { formatMilesInput(if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()) } ?: ""
    ) }
    var fecha by remember { mutableStateOf(gasto?.fecha ?: todayString()) }
    var metodoPago by remember { mutableStateOf(gasto?.metodoPago ?: "efectivo") }
    // Facturación
    var facturaNumero by remember { mutableStateOf(gasto?.facturaNumero ?: "") }
    var facturaFecha by remember { mutableStateOf(gasto?.facturaFecha ?: "") }
    var comprobanteUrl by remember { mutableStateOf(gasto?.comprobanteUrl ?: "") }
    // Clasificación
    var categoria by remember { mutableStateOf("") }
    var proveedorId by remember { mutableStateOf(gasto?.proveedorId) }
    var notas by remember { mutableStateOf(gasto?.notas ?: "") }
    var saving by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    if (gasto == null) "Nuevo Gasto Variable" else "Editar Gasto Variable",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                HorizontalDivider(Modifier.padding(top = 8.dp))
            }

            // ─── Sección: Información Básica ───
            item {
                Text("Información Básica", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            }
            item {
                OutlinedTextField(
                    value = nombre, onValueChange = { nombre = it },
                    label = { Text("Nombre *") },
                    placeholder = { Text("Descripción del gasto") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
            }
            item {
                OutlinedTextField(
                    value = descripcion, onValueChange = { descripcion = it },
                    label = { Text("Descripción") },
                    placeholder = { Text("Descripción detallada del gasto") },
                    modifier = Modifier.fillMaxWidth(), minLines = 2
                )
            }
            // Monto + Fecha en fila
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = montoDisplay,
                        onValueChange = { raw ->
                            val nums = raw.filter { it.isDigit() }
                            montoDisplay = formatMilesInput(nums)
                        },
                        label = { Text("Monto *") },
                        prefix = { Text("$ ") },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                    OutlinedTextField(
                        value = fecha, onValueChange = { fecha = it },
                        label = { Text("Fecha *") },
                        placeholder = { Text("YYYY-MM-DD") },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                }
            }
            // Método de Pago
            item {
                DropdownField("Método de Pago", metodoPago, METODOS_PAGO + "credito") { metodoPago = it }
            }

            // ─── Sección: Facturación ───
            item {
                Spacer(Modifier.height(4.dp))
                Text("Facturación", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = facturaNumero, onValueChange = { facturaNumero = it },
                        label = { Text("Número de Factura") },
                        placeholder = { Text("Número de factura") },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                    OutlinedTextField(
                        value = facturaFecha, onValueChange = { facturaFecha = it },
                        label = { Text("Fecha de Factura") },
                        placeholder = { Text("YYYY-MM-DD") },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                }
            }
            item {
                OutlinedTextField(
                    value = comprobanteUrl, onValueChange = { comprobanteUrl = it },
                    label = { Text("URL del Comprobante") },
                    placeholder = { Text("https://...") },
                    supportingText = { Text("URL del comprobante escaneado o subido", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
            }

            // ─── Sección: Clasificación ───
            item {
                Spacer(Modifier.height(4.dp))
                Text("Clasificación", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.weight(1f)) {
                        DropdownField(
                            "Categoría",
                            if (categoria.isBlank()) "Sin categoría" else categoria,
                            listOf("Sin categoría") + CATEGORIAS_PREDEFINIDAS
                        ) { selected ->
                            categoria = if (selected == "Sin categoría") "" else selected
                        }
                    }
                    Box(Modifier.weight(1f)) {
                        DropdownField(
                            "Proveedor",
                            proveedores.find { it.id == proveedorId }?.nombre ?: "Sin proveedor",
                            listOf("Sin proveedor") + proveedores.map { it.nombre }
                        ) { selected ->
                            proveedorId = if (selected == "Sin proveedor") null else proveedores.find { it.nombre == selected }?.id
                        }
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = notas, onValueChange = { notas = it },
                    label = { Text("Notas") },
                    placeholder = { Text("Notas adicionales") },
                    modifier = Modifier.fillMaxWidth(), minLines = 2
                )
            }

            // Botones
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) { Text("Cancelar") }
                    Button(
                        onClick = {
                            val m = parseMilesInput(montoDisplay)
                            if (m <= 0 || nombre.isBlank() || fecha.isBlank()) return@Button
                            saving = true
                            scope.launch {
                                // Misma lógica de categoría que la web
                                val categoriaId: String? = null
                                val notasFinal = if (categoria.isNotBlank() && notas.isBlank()) {
                                    "Categoría: $categoria"
                                } else if (categoria.isNotBlank() && notas.isNotBlank()) {
                                    "$notas\nCategoría: $categoria"
                                } else {
                                    notas.ifBlank { null }
                                }

                                if (gasto == null) {
                                    EgresosRepository.crearGastoVariable(GastoVariableInsert(
                                        organizationId = orgId,
                                        nombre = nombre.trim(),
                                        descripcion = descripcion.ifBlank { null },
                                        monto = m,
                                        fecha = fecha,
                                        metodoPago = metodoPago,
                                        facturaNumero = facturaNumero.ifBlank { null },
                                        facturaFecha = facturaFecha.ifBlank { null },
                                        comprobanteUrl = comprobanteUrl.ifBlank { null },
                                        categoriaId = categoriaId,
                                        proveedorId = proveedorId,
                                        notas = notasFinal,
                                        userId = userId
                                    ))
                                } else {
                                    EgresosRepository.actualizarGastoVariable(gasto.id, buildMap {
                                        put("nombre", nombre.trim())
                                        put("descripcion", descripcion.ifBlank { null })
                                        put("monto", m)
                                        put("fecha", fecha)
                                        put("metodo_pago", metodoPago)
                                        put("factura_numero", facturaNumero.ifBlank { null })
                                        put("factura_fecha", facturaFecha.ifBlank { null })
                                        put("comprobante_url", comprobanteUrl.ifBlank { null })
                                        put("categoria_id", categoriaId)
                                        put("proveedor_id", proveedorId)
                                        put("notas", notasFinal)
                                        put("updated_at", nowIso())
                                    })
                                }
                                saving = false; onSaved()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = nombre.isNotBlank() && parseMilesInput(montoDisplay) > 0 && fecha.isNotBlank() && !saving
                    ) { Text(if (saving) "Guardando..." else if (gasto == null) "Registrar" else "Actualizar") }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

private val TIPOS_PROVEEDOR = listOf("productos", "servicios", "insumos", "otros")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProveedorFormSheet(proveedor: Proveedor?, orgId: String, onDismiss: () -> Unit, onSaved: () -> Unit) {
    val scope = rememberCoroutineScope()
    // Campos — siguiendo exactamente ProveedorModal.js de la web
    var nombre by remember { mutableStateOf(proveedor?.nombre ?: "") }
    var nit by remember { mutableStateOf(proveedor?.nit ?: "") }
    var tipoProveedor by remember { mutableStateOf(proveedor?.tipoProveedor ?: "productos") }
    var contacto by remember { mutableStateOf(proveedor?.contactoNombre ?: "") }
    var telefono by remember { mutableStateOf(proveedor?.telefono ?: "") }
    var email by remember { mutableStateOf(proveedor?.email ?: "") }
    var direccion by remember { mutableStateOf(proveedor?.direccion ?: "") }
    var ciudad by remember { mutableStateOf(proveedor?.ciudad ?: "") }
    var pais by remember { mutableStateOf(proveedor?.pais ?: "Colombia") }
    var condicionesPago by remember { mutableStateOf(proveedor?.condicionesPago ?: "") }
    var notas by remember { mutableStateOf(proveedor?.notas ?: "") }
    var activo by remember { mutableStateOf(proveedor?.activo ?: true) }
    var saving by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    if (proveedor == null) "Nuevo Proveedor" else "Editar Proveedor",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                HorizontalDivider(Modifier.padding(top = 8.dp))
            }

            // ─── Sección: Información Básica ───
            item {
                Text("Información Básica", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            }
            item {
                OutlinedTextField(
                    value = nombre, onValueChange = { nombre = it },
                    label = { Text("Nombre del Proveedor *") },
                    placeholder = { Text("Ej: Distribuidora XYZ") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = nit, onValueChange = { nit = it },
                        label = { Text("NIT / CC") },
                        placeholder = { Text("Número de identificación") },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                    Box(Modifier.weight(1f)) {
                        DropdownField("Tipo de Proveedor", tipoProveedor, TIPOS_PROVEEDOR) { tipoProveedor = it }
                    }
                }
            }

            // ─── Sección: Contacto ───
            item {
                Spacer(Modifier.height(4.dp))
                Text("Contacto", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            }
            item {
                OutlinedTextField(
                    value = contacto, onValueChange = { contacto = it },
                    label = { Text("Nombre de Contacto") },
                    placeholder = { Text("Persona de contacto") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = telefono, onValueChange = { telefono = it },
                        label = { Text("Teléfono") },
                        placeholder = { Text("Número de teléfono") },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                    OutlinedTextField(
                        value = email, onValueChange = { email = it },
                        label = { Text("Email") },
                        placeholder = { Text("correo@ejemplo.com") },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                }
            }

            // ─── Sección: Dirección ───
            item {
                Spacer(Modifier.height(4.dp))
                Text("Dirección", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            }
            item {
                OutlinedTextField(
                    value = direccion, onValueChange = { direccion = it },
                    label = { Text("Dirección") },
                    placeholder = { Text("Dirección del proveedor") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = ciudad, onValueChange = { ciudad = it },
                        label = { Text("Ciudad") },
                        placeholder = { Text("Ciudad") },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                    OutlinedTextField(
                        value = pais, onValueChange = { pais = it },
                        label = { Text("País") },
                        placeholder = { Text("País") },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                }
            }

            // ─── Sección: Información Adicional ───
            item {
                Spacer(Modifier.height(4.dp))
                Text("Información Adicional", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            }
            item {
                OutlinedTextField(
                    value = condicionesPago, onValueChange = { condicionesPago = it },
                    label = { Text("Condiciones de Pago") },
                    placeholder = { Text("Ej: Pago a 30 días, contado, etc.") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
            }
            item {
                OutlinedTextField(
                    value = notas, onValueChange = { notas = it },
                    label = { Text("Notas") },
                    placeholder = { Text("Notas adicionales sobre el proveedor") },
                    modifier = Modifier.fillMaxWidth(), minLines = 2
                )
            }
            // Checkbox Activo
            item {
                Row(
                    Modifier.fillMaxWidth().clickable { activo = !activo }.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    androidx.compose.material3.Checkbox(checked = activo, onCheckedChange = { activo = it })
                    Text("Proveedor activo", style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Botones
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) { Text("Cancelar") }
                    Button(
                        onClick = {
                            if (nombre.isBlank()) return@Button
                            saving = true
                            scope.launch {
                                if (proveedor == null) {
                                    EgresosRepository.crearProveedor(ProveedorInsert(
                                        organizationId = orgId,
                                        nombre = nombre.trim(),
                                        nit = nit.ifBlank { null },
                                        tipoProveedor = tipoProveedor,
                                        contactoNombre = contacto.ifBlank { null },
                                        telefono = telefono.ifBlank { null },
                                        email = email.ifBlank { null },
                                        direccion = direccion.ifBlank { null },
                                        ciudad = ciudad.ifBlank { null },
                                        pais = pais.ifBlank { "Colombia" },
                                        condicionesPago = condicionesPago.ifBlank { null },
                                        notas = notas.ifBlank { null },
                                        activo = activo
                                    ))
                                } else {
                                    EgresosRepository.actualizarProveedor(proveedor.id, buildMap {
                                        put("nombre", nombre.trim())
                                        put("nit", nit.ifBlank { null })
                                        put("tipo_proveedor", tipoProveedor)
                                        put("contacto_nombre", contacto.ifBlank { null })
                                        put("telefono", telefono.ifBlank { null })
                                        put("email", email.ifBlank { null })
                                        put("direccion", direccion.ifBlank { null })
                                        put("ciudad", ciudad.ifBlank { null })
                                        put("pais", pais.ifBlank { "Colombia" })
                                        put("condiciones_pago", condicionesPago.ifBlank { null })
                                        put("notas", notas.ifBlank { null })
                                        put("activo", activo)
                                        put("updated_at", nowIso())
                                    })
                                }
                                saving = false; onSaved()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = nombre.isNotBlank() && !saving
                    ) { Text(if (saving) "Guardando..." else if (proveedor == null) "Crear" else "Actualizar") }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OrdenCompraFormSheet(orden: OrdenCompraCompleta?, orgId: String, proveedores: List<Proveedor>, onDismiss: () -> Unit, onSaved: () -> Unit) {
    val scope = rememberCoroutineScope()
    // Campos — siguiendo OrdenCompraModal.js de la web (adaptado para móvil)
    var numeroOrden by remember { mutableStateOf(orden?.numeroOrden ?: "") }
    var proveedorId by remember { mutableStateOf(orden?.proveedorId) }
    var estado by remember { mutableStateOf(orden?.estado ?: "borrador") }
    var fechaOrden by remember { mutableStateOf(orden?.fechaOrden?.take(10) ?: todayString()) }
    var fechaEsperada by remember { mutableStateOf(orden?.fechaEsperada?.take(10) ?: "") }
    var condicionesPago by remember { mutableStateOf(orden?.condicionesPago ?: "") }
    // Montos con formato COP
    var subtotalDisplay by remember { mutableStateOf(
        orden?.subtotal?.let { formatMilesInput(if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()) } ?: ""
    ) }
    var descuentoDisplay by remember { mutableStateOf(
        orden?.descuento?.let { if (it > 0) formatMilesInput(if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()) else "" } ?: ""
    ) }
    var impuestosDisplay by remember { mutableStateOf(
        orden?.impuestos?.let { if (it > 0) formatMilesInput(if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()) else "" } ?: ""
    ) }
    var notas by remember { mutableStateOf(orden?.notas ?: "") }
    var saving by remember { mutableStateOf(false) }

    // Totales calculados en tiempo real
    val subtotalVal = parseMilesInput(subtotalDisplay)
    val descuentoVal = parseMilesInput(descuentoDisplay)
    val impuestosVal = parseMilesInput(impuestosDisplay)
    val totalCalculado = remember(subtotalVal, descuentoVal, impuestosVal) {
        subtotalVal - descuentoVal + impuestosVal
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    if (orden == null) "Nueva Orden de Compra" else "Editar Orden de Compra",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                HorizontalDivider(Modifier.padding(top = 8.dp))
            }

            // ─── Sección: Información General ───
            item {
                Text("Información General", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = numeroOrden, onValueChange = { numeroOrden = it },
                        label = { Text("Número de Orden *") },
                        placeholder = { Text("OC-001") },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                    Box(Modifier.weight(1f)) {
                        DropdownField("Estado", estado, ESTADOS_ORDEN) { estado = it }
                    }
                }
            }
            item {
                DropdownField(
                    "Proveedor *",
                    proveedores.find { it.id == proveedorId }?.nombre ?: "Seleccionar proveedor",
                    listOf("Seleccionar proveedor") + proveedores.filter { it.activo }.map { it.nombre }
                ) { selected ->
                    proveedorId = if (selected == "Seleccionar proveedor") null else proveedores.find { it.nombre == selected }?.id
                }
            }

            // ─── Sección: Fechas ───
            item {
                Spacer(Modifier.height(4.dp))
                Text("Fechas", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = fechaOrden, onValueChange = { fechaOrden = it },
                        label = { Text("Fecha de Orden *") },
                        placeholder = { Text("YYYY-MM-DD") },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                    OutlinedTextField(
                        value = fechaEsperada, onValueChange = { fechaEsperada = it },
                        label = { Text("Fecha Esperada") },
                        placeholder = { Text("YYYY-MM-DD") },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                }
            }

            // ─── Sección: Montos ───
            item {
                Spacer(Modifier.height(4.dp))
                Text("Montos", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            }
            item {
                OutlinedTextField(
                    value = subtotalDisplay,
                    onValueChange = { raw ->
                        val nums = raw.filter { it.isDigit() }
                        subtotalDisplay = formatMilesInput(nums)
                    },
                    label = { Text("Subtotal *") },
                    prefix = { Text("$ ") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = descuentoDisplay,
                        onValueChange = { raw ->
                            val nums = raw.filter { it.isDigit() }
                            descuentoDisplay = formatMilesInput(nums)
                        },
                        label = { Text("Descuento") },
                        prefix = { Text("$ ") },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                    OutlinedTextField(
                        value = impuestosDisplay,
                        onValueChange = { raw ->
                            val nums = raw.filter { it.isDigit() }
                            impuestosDisplay = formatMilesInput(nums)
                        },
                        label = { Text("Impuestos") },
                        prefix = { Text("$ ") },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                }
            }
            // Total calculado
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (totalCalculado > 0) Color(0xFF16A34A).copy(alpha = 0.08f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(12.dp)) {
                        if (subtotalVal > 0) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Subtotal:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatCop(subtotalVal), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        if (descuentoVal > 0) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Descuento:", style = MaterialTheme.typography.bodySmall, color = Color(0xFFDC2626))
                                Text("- ${formatCop(descuentoVal)}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFDC2626))
                            }
                        }
                        if (impuestosVal > 0) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Impuestos:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("+ ${formatCop(impuestosVal)}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        HorizontalDivider(Modifier.padding(vertical = 4.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(formatCop(totalCalculado), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                        }
                    }
                }
            }

            // ─── Sección: Información Adicional ───
            item {
                Spacer(Modifier.height(4.dp))
                Text("Información Adicional", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            }
            item {
                OutlinedTextField(
                    value = condicionesPago, onValueChange = { condicionesPago = it },
                    label = { Text("Condiciones de Pago") },
                    placeholder = { Text("Ej: Pago a 30 días, contado, etc.") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
            }
            item {
                OutlinedTextField(
                    value = notas, onValueChange = { notas = it },
                    label = { Text("Notas") },
                    placeholder = { Text("Observaciones sobre la orden") },
                    modifier = Modifier.fillMaxWidth(), minLines = 2
                )
            }

            // Botones
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) { Text("Cancelar") }
                    Button(
                        onClick = {
                            if (subtotalVal <= 0 || proveedorId == null) return@Button
                            saving = true
                            scope.launch {
                                if (orden == null) {
                                    EgresosRepository.crearOrdenCompra(OrdenCompraInsert(
                                        organizationId = orgId,
                                        proveedorId = proveedorId,
                                        numeroOrden = numeroOrden.ifBlank { null },
                                        estado = estado,
                                        subtotal = subtotalVal,
                                        descuento = descuentoVal,
                                        impuestos = impuestosVal,
                                        total = totalCalculado,
                                        condicionesPago = condicionesPago.ifBlank { null },
                                        notas = notas.ifBlank { null },
                                        fechaOrden = fechaOrden.ifBlank { todayString() },
                                        fechaEsperada = fechaEsperada.ifBlank { null }
                                    ))
                                } else {
                                    EgresosRepository.actualizarOrdenCompra(orden.id, buildMap {
                                        put("proveedor_id", proveedorId)
                                        put("numero_orden", numeroOrden.ifBlank { null })
                                        put("estado", estado)
                                        put("subtotal", subtotalVal)
                                        put("descuento", descuentoVal)
                                        put("impuestos", impuestosVal)
                                        put("total", totalCalculado)
                                        put("condiciones_pago", condicionesPago.ifBlank { null })
                                        put("notas", notas.ifBlank { null })
                                        put("fecha_orden", fechaOrden.ifBlank { null })
                                        put("fecha_esperada", fechaEsperada.ifBlank { null })
                                        put("updated_at", nowIso())
                                    })
                                }
                                saving = false; onSaved()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = subtotalVal > 0 && proveedorId != null && !saving
                    ) { Text(if (saving) "Guardando..." else if (orden == null) "Crear" else "Actualizar") }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreditoProveedorFormSheet(
    orgId: String,
    proveedores: List<Proveedor>,
    ordenesCompra: List<OrdenCompraCompleta>,
    onDismiss: () -> Unit,
    onSaved: () -> Unit
) {
    val scope = rememberCoroutineScope()
    // Campos — siguiendo exactamente CreditoProveedorModal.js de la web
    var proveedorId by remember { mutableStateOf<String?>(null) }
    var montoDisplay by remember { mutableStateOf("") }
    var fechaEmision by remember { mutableStateOf(todayString()) }
    var fechaVencimiento by remember { mutableStateOf("") }
    var facturaNumero by remember { mutableStateOf("") }
    var ordenCompraId by remember { mutableStateOf<String?>(null) }
    var notas by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }

    // Órdenes del proveedor seleccionado (como hace la web para auto-sugerir)
    val ordenesProveedor = remember(proveedorId, ordenesCompra) {
        if (proveedorId != null) ordenesCompra.filter { it.proveedorId == proveedorId } else emptyList()
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Nuevo Crédito con Proveedor",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                HorizontalDivider(Modifier.padding(top = 8.dp))
            }

            // ─── Sección: Proveedor ───
            item {
                Text("Proveedor", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            }
            item {
                DropdownField(
                    "Proveedor *",
                    proveedores.find { it.id == proveedorId }?.nombre ?: "Seleccionar proveedor",
                    listOf("Seleccionar proveedor") + proveedores.filter { it.activo }.map { it.nombre }
                ) { selected ->
                    proveedorId = if (selected == "Seleccionar proveedor") null else proveedores.find { it.nombre == selected }?.id
                    // Al cambiar proveedor, limpiar OC
                    ordenCompraId = null
                }
            }

            // ─── Sección: Monto y Fechas ───
            item {
                Spacer(Modifier.height(4.dp))
                Text("Monto y Fechas", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            }
            item {
                OutlinedTextField(
                    value = montoDisplay,
                    onValueChange = { raw ->
                        val nums = raw.filter { it.isDigit() }
                        montoDisplay = formatMilesInput(nums)
                    },
                    label = { Text("Monto Total *") },
                    prefix = { Text("$ ") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = fechaEmision, onValueChange = { fechaEmision = it },
                        label = { Text("Fecha de Emisión *") },
                        placeholder = { Text("YYYY-MM-DD") },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                    OutlinedTextField(
                        value = fechaVencimiento, onValueChange = { fechaVencimiento = it },
                        label = { Text("Fecha de Vencimiento") },
                        placeholder = { Text("YYYY-MM-DD") },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                }
            }

            // ─── Sección: Facturación ───
            item {
                Spacer(Modifier.height(4.dp))
                Text("Facturación", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            }
            item {
                OutlinedTextField(
                    value = facturaNumero, onValueChange = { facturaNumero = it },
                    label = { Text("Número de Factura") },
                    placeholder = { Text("Número de factura del proveedor") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
            }
            // Orden de compra vinculada (como la web)
            if (ordenesProveedor.isNotEmpty()) {
                item {
                    DropdownField(
                        "Vincular a Orden de Compra",
                        ordenesCompra.find { it.id == ordenCompraId }?.let { "${it.numeroOrden ?: "Sin número"} - ${formatCop(it.total)}" } ?: "Sin vincular",
                        listOf("Sin vincular") + ordenesProveedor.map { "${it.numeroOrden ?: "Sin número"} - ${formatCop(it.total)}" }
                    ) { selected ->
                        if (selected == "Sin vincular") {
                            ordenCompraId = null
                        } else {
                            val oc = ordenesProveedor.find { "${it.numeroOrden ?: "Sin número"} - ${formatCop(it.total)}" == selected }
                            ordenCompraId = oc?.id
                            // Auto-sugerir monto de la OC (como la web)
                            if (oc != null && parseMilesInput(montoDisplay) == 0.0) {
                                montoDisplay = formatMilesInput(if (oc.total % 1.0 == 0.0) oc.total.toLong().toString() else oc.total.toString())
                            }
                        }
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = notas, onValueChange = { notas = it },
                    label = { Text("Notas") },
                    placeholder = { Text("Notas adicionales") },
                    modifier = Modifier.fillMaxWidth(), minLines = 2
                )
            }

            // Resumen
            val montoVal = parseMilesInput(montoDisplay)
            if (montoVal > 0) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFD97706).copy(alpha = 0.08f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(12.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Monto Total:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                Text(formatCop(montoVal), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Color(0xFFD97706))
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Estado inicial:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Pendiente", style = MaterialTheme.typography.bodySmall, color = Color(0xFFD97706))
                            }
                        }
                    }
                }
            }

            // Botones
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) { Text("Cancelar") }
                    Button(
                        onClick = {
                            val m = parseMilesInput(montoDisplay)
                            if (m <= 0) return@Button
                            saving = true
                            scope.launch {
                                EgresosRepository.crearCreditoProveedor(CreditoProveedorInsert(
                                    organizationId = orgId,
                                    proveedorId = proveedorId,
                                    montoTotal = m,
                                    montoPagado = 0.0,
                                    montoPendiente = m,
                                    estado = "pendiente",
                                    fechaEmision = fechaEmision.ifBlank { todayString() },
                                    fechaVencimiento = fechaVencimiento.ifBlank { null },
                                    facturaNumero = facturaNumero.ifBlank { null },
                                    ordenCompraId = ordenCompraId,
                                    notas = notas.ifBlank { null }
                                ))
                                saving = false; onSaved()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = parseMilesInput(montoDisplay) > 0 && !saving
                    ) { Text(if (saving) "Guardando..." else "Crear Crédito") }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

// ============================================
// PAGO PROVEEDOR FORM - siguiendo PagoProveedorModal.js de la web
// ============================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PagoProveedorFormSheet(
    credito: CreditoProveedor,
    orgId: String,
    userId: String,
    proveedores: List<Proveedor>,
    onDismiss: () -> Unit,
    onSaved: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val provNombre = proveedores.find { it.id == credito.proveedorId }?.nombre ?: "Proveedor"

    // Campos — siguiendo PagoProveedorModal.js
    var montoDisplay by remember {
        mutableStateOf(formatMilesInput(
            if (credito.montoPendiente % 1.0 == 0.0) credito.montoPendiente.toLong().toString()
            else credito.montoPendiente.toString()
        ))
    }
    var metodoPago by remember { mutableStateOf("transferencia") }
    var fechaPago by remember { mutableStateOf(todayString()) }
    var numeroComprobante by remember { mutableStateOf("") }
    var comprobanteUrl by remember { mutableStateOf("") }
    var notas by remember { mutableStateOf("") }
    var registrarEnEgresos by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }

    val montoVal = parseMilesInput(montoDisplay)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Registrar Pago a Proveedor",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                HorizontalDivider(Modifier.padding(top = 8.dp))
            }

            // ─── Info del Crédito (como la web muestra la tarjeta info) ───
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2563EB).copy(alpha = 0.08f)),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFF2563EB).copy(alpha = 0.2f))
                ) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Crédito: $provNombre", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = Color(0xFF2563EB))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Total", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatCop(credito.montoTotal), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Pagado", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatCop(credito.montoPagado), style = MaterialTheme.typography.bodySmall, color = Color(0xFF16A34A))
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Pendiente", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatCop(credito.montoPendiente), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                            }
                        }
                    }
                }
            }

            // ─── Sección: Datos del Pago ───
            item {
                Text("Datos del Pago", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            }
            item {
                OutlinedTextField(
                    value = montoDisplay,
                    onValueChange = { raw ->
                        val nums = raw.filter { it.isDigit() }
                        montoDisplay = formatMilesInput(nums)
                    },
                    label = { Text("Monto del Pago *") },
                    prefix = { Text("$ ") },
                    supportingText = {
                        if (montoVal > credito.montoPendiente) {
                            Text("⚠ El monto supera el pendiente (${formatCop(credito.montoPendiente)})", color = Color(0xFFDC2626), style = MaterialTheme.typography.labelSmall)
                        } else {
                            Text("Pendiente: ${formatCop(credito.montoPendiente)}", style = MaterialTheme.typography.labelSmall)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.weight(1f)) {
                        DropdownField("Método de Pago", metodoPago, METODOS_PAGO) { metodoPago = it }
                    }
                    OutlinedTextField(
                        value = fechaPago, onValueChange = { fechaPago = it },
                        label = { Text("Fecha de Pago *") },
                        placeholder = { Text("YYYY-MM-DD") },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                }
            }

            // ─── Sección: Comprobante ───
            item {
                Spacer(Modifier.height(4.dp))
                Text("Comprobante", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            }
            item {
                OutlinedTextField(
                    value = numeroComprobante, onValueChange = { numeroComprobante = it },
                    label = { Text("Número de Comprobante") },
                    placeholder = { Text("Número de recibo o transferencia") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
            }
            item {
                OutlinedTextField(
                    value = comprobanteUrl, onValueChange = { comprobanteUrl = it },
                    label = { Text("URL del Comprobante") },
                    placeholder = { Text("https://...") },
                    supportingText = { Text("URL del comprobante escaneado o subido", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
            }
            item {
                OutlinedTextField(
                    value = notas, onValueChange = { notas = it },
                    label = { Text("Notas") },
                    placeholder = { Text("Notas adicionales del pago") },
                    modifier = Modifier.fillMaxWidth(), minLines = 2
                )
            }

            // Checkbox "Registrar en Egresos" (como la web)
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF16A34A).copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().clickable { registrarEnEgresos = !registrarEnEgresos }.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        androidx.compose.material3.Checkbox(checked = registrarEnEgresos, onCheckedChange = { registrarEnEgresos = it })
                        Column {
                            Text("Registrar en Egresos", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("También crear un gasto variable por este pago", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Botones
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) { Text("Cancelar") }
                    Button(
                        onClick = {
                            if (montoVal <= 0 || fechaPago.isBlank()) return@Button
                            saving = true
                            scope.launch {
                                // 1. Crear el pago
                                EgresosRepository.crearPagoProveedor(PagoProveedorInsert(
                                    creditoProveedorId = credito.id,
                                    organizationId = orgId,
                                    monto = montoVal,
                                    metodoPago = metodoPago,
                                    fechaPago = fechaPago,
                                    numeroComprobante = numeroComprobante.ifBlank { null },
                                    comprobanteUrl = comprobanteUrl.ifBlank { null },
                                    notas = notas.ifBlank { null },
                                    userId = userId
                                ))

                                // 2. Actualizar montos del crédito
                                val nuevoPagado = credito.montoPagado + montoVal
                                val nuevoPendiente = (credito.montoTotal - nuevoPagado).coerceAtLeast(0.0)
                                val nuevoEstado = when {
                                    nuevoPendiente <= 0 -> "pagado"
                                    nuevoPagado > 0 -> "parcial"
                                    else -> "pendiente"
                                }
                                EgresosRepository.actualizarCreditoProveedor(credito.id, buildMap {
                                    put("monto_pagado", nuevoPagado)
                                    put("monto_pendiente", nuevoPendiente)
                                    put("estado", nuevoEstado)
                                    put("updated_at", nowIso())
                                })

                                // 3. Si checkbox activo, crear gasto variable (como la web)
                                if (registrarEnEgresos) {
                                    EgresosRepository.crearGastoVariable(GastoVariableInsert(
                                        organizationId = orgId,
                                        nombre = "Pago a Proveedor: $provNombre",
                                        descripcion = "Pago de crédito - ${facturaOrCredito(credito)}",
                                        monto = montoVal,
                                        fecha = fechaPago,
                                        metodoPago = metodoPago,
                                        proveedorId = credito.proveedorId,
                                        notas = notas.ifBlank { null },
                                        userId = userId
                                    ))
                                }
                                saving = false; onSaved()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = montoVal > 0 && fechaPago.isNotBlank() && !saving
                    ) { Text(if (saving) "Guardando..." else "Registrar Pago") }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

private fun facturaOrCredito(credito: CreditoProveedor): String {
    return if (!credito.facturaNumero.isNullOrBlank()) "Factura: ${credito.facturaNumero}" else "Crédito ID: ${credito.id.take(8)}"
}

// ============================================
// DROPDOWN REUSABLE
// ============================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownField(label: String, selected: String, options: List<String>, onSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
        OutlinedTextField(
            value = selected.replaceFirstChar { it.uppercase() },
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.replaceFirstChar { it.uppercase() }) },
                    onClick = { onSelected(option); expanded = false }
                )
            }
        }
    }
}

// ============================================
// UTILS
// ============================================

private fun todayString(): String {
    val cal = Calendar.getInstance()
    return "%04d-%02d-%02d".format(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
}

private fun nowIso(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
    return sdf.format(Date())
}

private fun formatFecha(fecha: String): String {
    return try {
        val parts = fecha.take(10).split("-")
        if (parts.size == 3) "${parts[2]}/${parts[1]}/${parts[0]}" else fecha
    } catch (_: Exception) { fecha }
}
