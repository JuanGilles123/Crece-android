package com.example.crece.ui.screens.dashboard

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import com.example.crece.ui.components.StaggeredAnimatedItem
import com.example.crece.ui.components.bounceClick
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import com.example.crece.ui.components.LottieLoading
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyColumn
import coil.compose.SubcomposeAsyncImage
import com.example.crece.data.models.Producto
import com.example.crece.data.repository.ProductosRepository
import com.example.crece.ui.auth.AuthViewModel
import com.example.crece.util.formatCop
import com.example.crece.util.fetchProductImageUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun InventarioContent(authViewModel: AuthViewModel) {
    val orgId = authViewModel.state.value.orgId
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var productos by remember { mutableStateOf<List<Producto>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var busqueda by remember { mutableStateOf("") }
    var seleccionarTodo by remember { mutableStateOf(false) }
    var seleccionados by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showFilterMenu by remember { mutableStateOf(false) }
    var showAgregarProducto by remember { mutableStateOf(false) }
    var filtroTipo by remember { mutableStateOf<String?>(null) } // fisico, servicio, comida, accesorio
    var filtroStockBajo by remember { mutableStateOf<Boolean?>(null) } // true = solo stock < 10
    var filtroSinStock by remember { mutableStateOf<Boolean?>(null) } // true = solo sin stock

    fun load() {
        if (orgId == null) return
        scope.launch {
            loading = true
            productos = withContext(Dispatchers.IO) { ProductosRepository.fetchProductos(orgId, 500) }
            loading = false
        }
    }

    LaunchedEffect(orgId) {
        if (orgId == null) { loading = false; return@LaunchedEffect }
        load()
    }

    val productosFiltrados = remember(productos, busqueda, filtroTipo, filtroStockBajo, filtroSinStock) {
        var list = productos
        if (busqueda.isNotBlank()) {
            val t = busqueda.lowercase()
            list = list.filter { p ->
                p.nombre.lowercase().contains(t) ||
                (p.codigo?.lowercase()?.contains(t) == true)
            }
        }
        filtroTipo?.let { tipo ->
            list = list.filter { (it.tipo ?: "fisico") == tipo }
        }
        if (filtroStockBajo == true) {
            list = list.filter { val s = it.stock ?: 0.0; s > 0 && s < 10 }
        }
        if (filtroSinStock == true) {
            list = list.filter { val s = it.stock; s == null || s <= 0 }
        }
        list
    }

    // Métricas
    val totalProductos = productosFiltrados.size
    val stockTotal = productosFiltrados.sumOf { (it.stock ?: 0.0).toDouble() }.toLong()
    val costoEnStock = productosFiltrados.sumOf { (it.stock ?: 0.0) * it.precioCompra }
    val utilidadPotencial = productosFiltrados.sumOf { (it.stock ?: 0.0) * (it.precioVenta - it.precioCompra) }
    val margenUtilidad = if (costoEnStock > 0) (utilidadPotencial / costoEnStock) * 100 else 0.0
    val stockBajo = productosFiltrados.count { val s = it.stock ?: 0.0; s > 0 && s < 10 }
    val sinStock = productosFiltrados.count { val s = it.stock; s == null || s <= 0 }

    LaunchedEffect(seleccionarTodo, productosFiltrados) {
        seleccionados = if (seleccionarTodo) productosFiltrados.map { it.id }.toSet() else seleccionados
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Dashboard de métricas - grid uniforme 2 columnas
        val metricSpacing = 8.dp
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(metricSpacing)
        ) {
            MetricCard(
                label = "Total Productos",
                value = totalProductos.toString(),
                icon = Icons.Default.Inventory,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "Stock Total",
                value = stockTotal.toString(),
                icon = Icons.Default.Inventory,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(metricSpacing))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(metricSpacing)
        ) {
            MetricCard(
                label = "Costo en Stock",
                value = formatCop(costoEnStock),
                icon = Icons.Default.Inventory,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "Utilidad Potencial",
                value = formatCop(utilidadPotencial),
                icon = Icons.Default.TrendingUp,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(metricSpacing))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(metricSpacing)
        ) {
            MetricCard(
                label = "Margen",
                value = "%.1f%%".format(margenUtilidad),
                icon = Icons.Default.TrendingUp,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "Stock Bajo (<10)",
                value = stockBajo.toString(),
                icon = Icons.Default.Warning,
                modifier = Modifier.weight(1f),
                isWarning = stockBajo > 0
            )
        }
        Spacer(Modifier.height(metricSpacing))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(metricSpacing)
        ) {
            MetricCard(
                label = "Sin Stock",
                value = sinStock.toString(),
                icon = Icons.Default.Warning,
                modifier = Modifier.weight(1f),
                isWarning = sinStock > 0
            )
            Spacer(modifier = Modifier.weight(1f))
        }

        Spacer(Modifier.height(20.dp))

        // Barra de acciones
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Botón principal con gradiente
            Button(
                onClick = { showAgregarProducto = true },
                modifier = Modifier.height(42.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .height(42.dp)
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xFF667EEA), Color(0xFF764BA2))),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Add, null, Modifier.size(18.dp), tint = Color.White)
                        Text("Nuevo producto", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
                    }
                }
            }
            // Refresh
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF1F5F9))
                    .clickable { load() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Refresh, "Actualizar", Modifier.size(20.dp), tint = Color(0xFF64748B))
            }
            OutlinedButton(
                onClick = { Toast.makeText(context, "Entrada Inventario - Próximamente", Toast.LENGTH_SHORT).show() },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(42.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Icon(Icons.Default.Inventory, null, Modifier.size(16.dp), tint = Color(0xFF64748B))
                Spacer(Modifier.width(4.dp))
                Text("Entrada", color = Color(0xFF475569))
            }
            OutlinedButton(
                onClick = { Toast.makeText(context, "Importar CSV - Próximamente", Toast.LENGTH_SHORT).show() },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(42.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Icon(Icons.Default.Download, null, Modifier.size(16.dp), tint = Color(0xFF64748B))
                Spacer(Modifier.width(4.dp))
                Text("Importar", color = Color(0xFF475569))
            }
            OutlinedButton(
                onClick = { Toast.makeText(context, "Exportar - Próximamente", Toast.LENGTH_SHORT).show() },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(42.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Icon(Icons.Default.Download, null, Modifier.size(16.dp), tint = Color(0xFF64748B))
                Spacer(Modifier.width(4.dp))
                Text("Exportar", color = Color(0xFF475569))
            }
            Spacer(Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = seleccionarTodo,
                    onCheckedChange = { seleccionarTodo = it },
                    modifier = Modifier.size(20.dp),
                    colors = CheckboxDefaults.colors(
                        checkedColor = Color(0xFF667EEA),
                        uncheckedColor = Color(0xFFCBD5E1)
                    )
                )
                Text("Seleccionar todo", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
            }
        }

        Spacer(Modifier.height(16.dp))

        // Búsqueda premium
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White)
                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Search, null, Modifier.size(20.dp), tint = Color(0xFF94A3B8))
                Spacer(Modifier.size(12.dp))
                BasicTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    decorationBox = { inner ->
                        Box(Modifier.padding(vertical = 2.dp)) {
                            if (busqueda.isEmpty()) {
                                Text(
                                    "Buscar producto...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFCBD5E1)
                                )
                            }
                            inner()
                        }
                    },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF1E293B))
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF1F5F9))
                        .clickable { showFilterMenu = !showFilterMenu }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.FilterList, "Filtros", Modifier.size(16.dp), tint = Color(0xFF64748B))
                        Text("Filtros", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                    }
                }
                if (showFilterMenu) {
                    FiltrosBottomSheet(
                        onDismiss = { showFilterMenu = false },
                        filtroTipo = filtroTipo,
                        onFiltroTipoChange = { filtroTipo = it; showFilterMenu = false },
                        filtroStockBajo = filtroStockBajo,
                        onFiltroStockBajoChange = { filtroStockBajo = it; showFilterMenu = false },
                        filtroSinStock = filtroSinStock,
                        onFiltroSinStockChange = { filtroSinStock = it; showFilterMenu = false },
                        onLimpiarFiltros = {
                            filtroTipo = null
                            filtroStockBajo = null
                            filtroSinStock = null
                            showFilterMenu = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Grid de productos
        when {
            loading -> Box(
                modifier = Modifier.fillMaxWidth().height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                LottieLoading(size = 80.dp)
            }
            productosFiltrados.isEmpty() -> Box(
                modifier = Modifier.fillMaxWidth().height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (busqueda.isNotBlank()) "No se encontraron productos para \"$busqueda\"" else "No hay productos",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            else -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                productosFiltrados.chunked(2).forEachIndexed { rowIndex, chunk ->
                    StaggeredAnimatedItem(index = rowIndex, delayPerItem = 60) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        chunk.forEach { p ->
                            Box(modifier = Modifier.weight(1f)) {
                                ProductoCard(
                                    producto = p,
                                    isSelected = seleccionados.contains(p.id),
                                    onSelectedChange = {
                                        seleccionados = if (it) seleccionados + p.id else seleccionados - p.id
                                    },
                                    onEditar = { Toast.makeText(context, "Editar - Próximamente", Toast.LENGTH_SHORT).show() },
                                    onEliminar = { Toast.makeText(context, "Eliminar - Próximamente", Toast.LENGTH_SHORT).show() }
                                )
                            }
                        }
                        if (chunk.size == 1) Spacer(Modifier.weight(1f))
                    }
                    }
                }
            }
        }

        if (showAgregarProducto && orgId != null) {
            val userId = authViewModel.state.value.user?.id
            if (userId != null) {
                AgregarProductoDialog(
                    onDismiss = { showAgregarProducto = false },
                    userId = userId,
                    orgId = orgId,
                    onProductoAgregado = { load() }
                )
            }
        }
    }
}

private val FILTROS_OPCIONES = listOf(
    "Nombre", "Código", "Tipo", "Precio Venta", "Precio Compra", "Stock",
    "Fecha Creación", "Fecha Vencimiento", "Margen Utilidad (%)", "Alta Utilidad",
    "Categoría", "Marca", "Color", "Talla", "Material", "Alérgenos", "Porción",
    "Duración del Servicio", "Descripción", "Ingredientes", "Variaciones",
    "Peso", "Calorías", "Dimensiones (L x A x H)"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FiltrosBottomSheet(
    onDismiss: () -> Unit,
    filtroTipo: String?,
    onFiltroTipoChange: (String?) -> Unit,
    filtroStockBajo: Boolean?,
    onFiltroStockBajoChange: (Boolean?) -> Unit,
    filtroSinStock: Boolean?,
    onFiltroSinStockChange: (Boolean?) -> Unit,
    onLimpiarFiltros: () -> Unit
) {
    val ctx = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.FilterList, null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(12.dp))
                Text("Filtros", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            if (filtroTipo != null || filtroStockBajo == true || filtroSinStock == true) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onLimpiarFiltros() }
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Limpiar filtros", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyLarge)
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("✓ + Agregar filtro", fontWeight = if (filtroTipo != null || filtroStockBajo == true || filtroSinStock == true) FontWeight.Bold else FontWeight.Normal)
            }
            listOf("fisico" to "Físico", "servicio" to "Servicio", "comida" to "Comida", "accesorio" to "Accesorio").forEach { (valor, label) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onFiltroTipoChange(if (filtroTipo == valor) null else valor) }
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (filtroTipo == valor) Text("✓ ", color = MaterialTheme.colorScheme.primary)
                    Text("Tipo: $label", style = MaterialTheme.typography.bodyLarge)
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onFiltroStockBajoChange(if (filtroStockBajo == true) null else true) }
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (filtroStockBajo == true) Text("✓ ", color = MaterialTheme.colorScheme.primary)
                Text("Stock Bajo (<10)", style = MaterialTheme.typography.bodyLarge)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onFiltroSinStockChange(if (filtroSinStock == true) null else true) }
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (filtroSinStock == true) Text("✓ ", color = MaterialTheme.colorScheme.primary)
                Text("Sin Stock", style = MaterialTheme.typography.bodyLarge)
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            FILTROS_OPCIONES.forEach { opcion ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { Toast.makeText(ctx, "$opcion - Próximamente", Toast.LENGTH_SHORT).show() }
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(opcion, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    isWarning: Boolean = false
) {
    val gradientColors = if (isWarning)
        listOf(Color(0xFFF59E0B), Color(0xFFD97706))
    else
        listOf(Color(0xFF667EEA), Color(0xFF764BA2))

    Card(
        modifier = modifier.heightIn(min = 92.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isWarning) Color(0xFFFFFBEB) else Color(0xFFF8F9FC)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(
                        Brush.verticalGradient(gradientColors)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, Modifier.size(16.dp), tint = Color.White)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ProductoCard(
    producto: Producto,
    isSelected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    var imageUrl by remember(producto.imagen) { mutableStateOf<String?>(null) }
    LaunchedEffect(producto.imagen) {
        imageUrl = fetchProductImageUrl(producto.imagen)
    }

    val stockValue = producto.stock ?: 0.0
    val stockColor = when {
        stockValue <= 0 -> Color(0xFFEF4444)
        stockValue < 10 -> Color(0xFFF59E0B)
        else -> Color(0xFF10B981)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(scaleDown = 0.96f) { onSelectedChange(!isSelected) }
            .then(
                if (isSelected) Modifier.border(
                    2.dp,
                    Brush.verticalGradient(listOf(Color(0xFF667EEA), Color(0xFF764BA2))),
                    RoundedCornerShape(16.dp)
                ) else Modifier
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Image
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                        .background(Color(0xFFF1F5F9))
                ) {
                    if (imageUrl != null) {
                        SubcomposeAsyncImage(
                            model = imageUrl,
                            contentDescription = producto.nombre,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            loading = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { LottieLoading(size = 32.dp) } },
                            error = {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Outlined.Inventory2, null, Modifier.size(40.dp), tint = Color(0xFFCBD5E1))
                                }
                            }
                        )
                    } else {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Inventory2, null, Modifier.size(40.dp), tint = Color(0xFFCBD5E1))
                        }
                    }
                }
                // Checkbox
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .size(28.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(Color.White.copy(alpha = 0.9f)),
                    contentAlignment = Alignment.Center
                ) {
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = onSelectedChange,
                        modifier = Modifier.size(20.dp),
                        colors = CheckboxDefaults.colors(
                            checkedColor = Color(0xFF667EEA),
                            uncheckedColor = Color(0xFFCBD5E1)
                        )
                    )
                }
                // Stock badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(stockColor.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (stockValue <= 0) "Sin stock" else "%.0f".format(stockValue),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = stockColor
                    )
                }
            }
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    producto.nombre,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = Color(0xFF1E293B)
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Compra", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                        Text(
                            formatCop(producto.precioCompra),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color(0xFF3B82F6)
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Venta", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                        Text(
                            formatCop(producto.precioVenta),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color(0xFF10B981)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = Color(0xFFF1F5F9))
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF0F4FF))
                            .clickable { onEditar() }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Outlined.Edit, null, Modifier.size(14.dp), tint = Color(0xFF667EEA))
                        Text("Editar", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium), color = Color(0xFF667EEA))
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFFEF2F2))
                            .clickable { onEliminar() }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Outlined.Delete, null, Modifier.size(14.dp), tint = Color(0xFFEF4444))
                        Text("Eliminar", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium), color = Color(0xFFEF4444))
                    }
                }
            }
        }
    }
}
