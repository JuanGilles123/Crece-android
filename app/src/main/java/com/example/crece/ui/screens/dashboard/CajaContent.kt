package com.example.crece.ui.screens.dashboard

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import com.example.crece.ui.components.LottieLoading
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import kotlinx.coroutines.delay
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import android.content.Intent
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage
import com.example.crece.data.models.Pedido
import com.example.crece.data.models.Producto
import com.example.crece.data.models.VentaInsert
import com.example.crece.data.models.VentaItemInsert
import com.example.crece.data.repository.PedidosRepository
import com.example.crece.ui.state.PedidoPendienteHolder
import com.example.crece.ui.state.PedidoPendienteParaCaja
import com.example.crece.data.repository.CierreCajaRepository
import com.example.crece.data.repository.ProductosRepository
import com.example.crece.data.repository.VentasRepository
import com.example.crece.ui.auth.AuthViewModel
import com.example.crece.ui.components.BarcodeScannerDialog
import com.example.crece.ui.theme.EgresosOrange
import com.example.crece.ui.theme.Success
import com.example.crece.ui.theme.White
import com.example.crece.util.ReciboItem
import com.example.crece.util.ReciboPdfInput
import com.example.crece.util.fetchProductImageUrl
import com.example.crece.util.formatCop
import com.example.crece.util.parseMilesInput
import com.example.crece.util.ReciboDetallesPagoMixto
import com.example.crece.util.generateReciboPdf
import com.example.crece.util.getReciboPdfCacheFile
import com.example.crece.util.getUriForReciboPdf
import com.example.crece.util.saveReciboPdfToDownloads
import kotlinx.coroutines.launch

private data class CartItem(
    val productId: String,
    val nombre: String,
    val imagen: String?,
    val precioUnitario: Double,
    val cantidad: Int
) {
    val precioTotal: Double get() {
        val p = if (precioUnitario.isNaN()) 0.0 else precioUnitario
        val c = cantidad.coerceAtLeast(0)
        val r = p * c
        return if (r.isNaN()) 0.0 else r
    }
}

private data class ReciboData(
    val items: List<CartItem>,
    val subtotal: Double,
    val total: Double,
    val metodoPago: String,
    val pagoCliente: Double,
    val cambio: Double,
    val reciboId: String,
    val ordenNumero: String,
    val fechaHora: String,
    val detallesPagoMixto: DetallesPagoMixto? = null
)

private data class DetallesPagoMixto(
    val metodo1: String,
    val monto1: Double,
    val metodo2: String,
    val monto2: Double
)

@Composable
private fun AperturaCajaDialog(
    userEmail: String,
    orgName: String,
    onDismiss: () -> Unit,
    onAbrirCaja: (montoInicial: Double, onComplete: (Boolean) -> Unit) -> Unit
) {
    var montoTexto by remember { mutableStateOf("") }
    var enviando by remember { mutableStateOf(false) }
    val montoNum = remember(montoTexto) { parseMilesInput(montoTexto) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AttachMoney, contentDescription = null, modifier = Modifier.size(28.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text("Abrir Caja", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
                Spacer(Modifier.height(16.dp))
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(8.dp))
                        Text("Usuario:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(userEmail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(start = 26.dp).fillMaxWidth(), maxLines = 2)
                }
                Spacer(Modifier.height(8.dp))
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Organización:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(orgName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.fillMaxWidth(), maxLines = 2)
                }
                Spacer(Modifier.height(20.dp))
                Text("Monto Inicial *", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("$", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.padding(4.dp))
                    BasicTextField(
                        value = montoTexto,
                        onValueChange = { montoTexto = it.filter { c -> c.isDigit() } },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        decorationBox = { inner ->
                            if (montoTexto.isEmpty()) {
                                Text("0", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                            }
                            inner()
                        }
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text("Ingresa el monto inicial con el que abres la caja hoy", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !enviando,
                        modifier = Modifier.heightIn(min = 40.dp, max = 56.dp)
                    ) {
                        Text("Cancelar", maxLines = 1)
                    }
                    Spacer(Modifier.width(12.dp))
                    androidx.compose.material3.Button(
                        onClick = {
                            enviando = true
                            onAbrirCaja(montoNum) { success ->
                                if (!success) enviando = false
                            }
                        },
                        enabled = !enviando && montoNum >= 0,
                        modifier = Modifier.heightIn(min = 40.dp, max = 56.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Abrir Caja", maxLines = 1)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CajaContent(authViewModel: AuthViewModel) {
    val orgId = authViewModel.state.value.orgId
    var productos by remember { mutableStateOf<List<Producto>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var query by remember { mutableStateOf("") }
    var cart by remember { mutableStateOf<List<CartItem>>(emptyList()) }
    var isGridView by remember { mutableStateOf(true) }
    var showCartSheet by remember { mutableStateOf(false) }
    var showPaymentDialog by remember { mutableStateOf(false) }
    var showPagoEfectivo by remember { mutableStateOf(false) }
    var showPagoMixto by remember { mutableStateOf(false) }
    var reciboData by remember { mutableStateOf<ReciboData?>(null) }
    var aperturaActiva by remember { mutableStateOf<Boolean?>(null) }
    var showAperturaDialog by remember { mutableStateOf(false) }
    var pedidoIdsParaCobrar by remember { mutableStateOf<List<String>>(emptyList()) } // IDs de pedidos al cobrar (listos)
    var pedidoPendienteDeTomarPedido by remember { mutableStateOf<PedidoPendienteParaCaja?>(null) }
    var pedidosListosParaPagar by remember { mutableStateOf<List<Pedido>>(emptyList()) }
    var pedidosListosReloadKey by remember { mutableStateOf(0) }
    var showPedidosListosSheet by remember { mutableStateOf(false) }
    var queryPedidosListos by remember { mutableStateOf("") }
    var showBarcodeScanner by remember { mutableStateOf(false) }
    // Estados para botones del carrito
    var clienteNombre by remember { mutableStateOf("") }
    var notaVenta by remember { mutableStateOf("") }
    var descuentoPorcentaje by remember { mutableStateOf(0.0) }
    var showClienteDialog by remember { mutableStateOf(false) }
    var showNotaDialog by remember { mutableStateOf(false) }
    var showDescuentoDialog by remember { mutableStateOf(false) }
    var showVentaExitosa by remember { mutableStateOf(false) }
    var ventaExitosaMetodo by remember { mutableStateOf("") }
    var ventaExitosaTotal by remember { mutableStateOf(0.0) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val organization = authViewModel.state.value.organization
    val mostrarPedidosListos = (organization?.businessType == "food" && (organization?.pedidosHabilitados == true))
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(orgId) {
        if (orgId == null) {
            loading = false
            aperturaActiva = false
            return@LaunchedEffect
        }
        loading = true
        productos = ProductosRepository.fetchProductos(orgId)
        val tieneApertura = withContext(Dispatchers.IO) { CierreCajaRepository.fetchAperturaActivaId(orgId) != null }
        aperturaActiva = tieneApertura
        showAperturaDialog = !tieneApertura
        // Si hay pedido pendiente de Tomar Pedido (Pagar Ahora), cargar en carrito y abrir pago
        val pendiente = PedidoPendienteHolder.takePedido()
        if (pendiente != null) {
            pedidoPendienteDeTomarPedido = pendiente
            cart = pendiente.cartItems.map { c ->
                CartItem(c.productId, c.nombre, c.imagen, c.precioUnitario, c.cantidad)
            }
            showCartSheet = true
            showPaymentDialog = true
        }
        loading = false
    }

    // Cargar pedidos listos para pagar (cuando pedidos habilitados)
    LaunchedEffect(orgId, mostrarPedidosListos, pedidosListosReloadKey) {
        if (orgId == null || !mostrarPedidosListos) return@LaunchedEffect
        pedidosListosParaPagar = withContext(Dispatchers.IO) {
            PedidosRepository.fetchPedidos(orgId).filter { p ->
                (p.estado == "listo" || p.estado == "pendiente" || p.estado == "en_preparacion") &&
                p.ventaId == null && p.items.isNotEmpty()
            }
        }
    }

    val pedidosListosFiltrados = remember(pedidosListosParaPagar, queryPedidosListos) {
        if (queryPedidosListos.isBlank()) pedidosListosParaPagar
        else {
            val q = queryPedidosListos.lowercase()
            pedidosListosParaPagar.filter { p ->
                p.numeroPedido.lowercase().contains(q) ||
                p.clienteNombre?.lowercase()?.contains(q) == true ||
                p.clienteTelefono?.contains(q) == true ||
                p.mesa?.numero?.contains(q) == true
            }
        }
    }

    val filtered = remember(productos, query) {
        if (query.isBlank()) productos
        else productos.filter {
            it.nombre.contains(query, ignoreCase = true) ||
                (it.codigo?.contains(query, ignoreCase = true) == true)
        }
    }

    fun addToCart(p: Producto) {
        if (aperturaActiva != true) {
            Toast.makeText(context, "Debes abrir la caja para hacer ventas", Toast.LENGTH_LONG).show()
            showAperturaDialog = true
            return
        }
        // Bloquear productos sin stock (tipo físico)
        val esFisico = p.tipo == null || p.tipo == "fisico"
        val stockDisponible = p.stock ?: 0.0
        if (esFisico && stockDisponible <= 0) {
            Toast.makeText(context, "${p.nombre} no tiene stock disponible", Toast.LENGTH_SHORT).show()
            return
        }
        val existing = cart.indexOfFirst { it.productId == p.id }
        if (existing >= 0) {
            val cantidadActual = cart[existing].cantidad
            // No permitir superar el stock disponible (solo productos físicos)
            if (esFisico && cantidadActual >= stockDisponible.toInt()) {
                Toast.makeText(context, "Stock máximo: ${stockDisponible.toInt()} unidades", Toast.LENGTH_SHORT).show()
                return
            }
            cart = cart.mapIndexed { i, item ->
                if (i == existing) item.copy(cantidad = item.cantidad + 1) else item
            }
        } else {
            val precio = if (p.precioVenta.isNaN()) 0.0 else p.precioVenta
            cart = cart + CartItem(p.id, p.nombre, p.imagen, precio, 1)
        }
    }

    fun updateCartQty(index: Int, delta: Int) {
        val list = cart.toMutableList()
        val item = list[index]
        val newQty = (item.cantidad + delta).coerceAtLeast(0)
        // Verificar stock al incrementar
        if (delta > 0) {
            val prod = productos.find { it.id == item.productId }
            val esFisico = prod?.tipo == null || prod.tipo == "fisico"
            val stockDisponible = prod?.stock ?: 0.0
            if (esFisico && newQty > stockDisponible.toInt()) {
                Toast.makeText(context, "Stock máximo: ${stockDisponible.toInt()} unidades", Toast.LENGTH_SHORT).show()
                return
            }
        }
        if (newQty == 0) list.removeAt(index) else list[index] = item.copy(cantidad = newQty)
        cart = list
    }

    val subtotal = cart.sumOf { it.precioTotal }
    val descuentoMonto = subtotal * (descuentoPorcentaje / 100.0)
    val total = (subtotal - descuentoMonto).coerceAtLeast(0.0)
    val cartCount = cart.sumOf { it.cantidad }

    suspend fun procesarVenta(
        cartItems: List<CartItem>,
        totalVenta: Double,
        metodoPago: String,
        pagoCliente: Double,
        ordenNumero: String,
        detallesPagoMixto: com.example.crece.data.models.DetallesPagoMixtoInsert? = null,
        pedidoPendiente: PedidoPendienteParaCaja? = null,
        pedidoIdsListos: List<String> = emptyList(),
        descripcion: String? = null,
        subtotalVenta: Double? = null
    ): Boolean {
        val oid = orgId ?: return false
        val uid = authViewModel.state.value.user?.id ?: return false
        val ventaInsert = VentaInsert(
            organizationId = oid,
            userId = uid,
            total = totalVenta,
            subtotal = subtotalVenta ?: totalVenta,
            metodoPago = metodoPago,
            items = cartItems.map {
                VentaItemInsert(
                    id = it.productId,
                    nombre = it.nombre,
                    precioVenta = it.precioUnitario,
                    qty = it.cantidad.toDouble()
                )
            },
            fecha = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.US).apply {
                timeZone = java.util.TimeZone.getTimeZone("UTC")
            }.format(java.util.Date()),
            pagoCliente = pagoCliente,
            detallesPagoMixto = detallesPagoMixto,
            numeroVenta = ordenNumero,
            esCredito = false,
            descripcion = descripcion?.takeIf { it.isNotBlank() }
        )
        var ventaId = VentasRepository.insertVentaAndReturnId(ventaInsert)
        // Si insertVentaAndReturnId retorna null, puede ser:
        //   a) La inserción sí se ejecutó pero el decode de la respuesta falló
        //   b) La inserción realmente falló (ej: error de red)
        // Intentamos insert simple como fallback. Si falla (duplicado o error),
        // asumimos que la venta ya se creó en el primer intento.
        if (ventaId == null) {
            VentasRepository.insertVenta(ventaInsert) // best-effort
            ventaId = "" // Continuamos sin ID para asociar pedidos
        }
        // Si hay pedido pendiente (Pagar Ahora desde Tomar Pedido), crear pedido y asociar venta
        if (ventaId.isNotEmpty() && pedidoPendiente != null) {
            val result = PedidosRepository.insertPedido(pedidoPendiente.pedidoInsert, pedidoPendiente.itemsInsert)
            result.getOrNull()?.let { pedidoCreado ->
                PedidosRepository.updatePedido(pedidoCreado.id, estado = "pendiente", ventaId = ventaId)
            }
        }
        // Si hay pedidos listos (cargados desde "Pedidos Listos para Pagar"), actualizar con venta y completado
        if (ventaId.isNotEmpty()) {
        for (pid in pedidoIdsListos) {
            PedidosRepository.updatePedido(pid, estado = "completado", ventaId = ventaId)
        }
        }
        for (item in cartItems) {
            val prod = productos.find { it.id == item.productId }
            val stockActual = (prod?.stock ?: 0.0)
            val nuevoStock = (stockActual - item.cantidad).coerceAtLeast(0.0)
            ProductosRepository.updateStock(item.productId, nuevoStock)
        }
        productos = ProductosRepository.fetchProductos(oid)
        return true
    }

    Box(Modifier.fillMaxSize().background(Color(0xFFF8F9FC))) {
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.weight(1f).padding(horizontal = 20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Caja",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF1E293B)
                    )
                    if (mostrarPedidosListos && pedidosListosParaPagar.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFF0FDF4))
                                .clickable { showPedidosListosSheet = true }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.CheckCircle, null, Modifier.size(16.dp), tint = Color(0xFF22C55E))
                                Text(
                                    "${pedidosListosParaPagar.size} pedidos listos",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color(0xFF16A34A)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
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
                if (mostrarPedidosListos && pedidosListosParaPagar.isNotEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showPedidosListosSheet = true }
                            .padding(vertical = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF22C55E))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Pedidos Listos para Pagar", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${pedidosListosParaPagar.size} pedido(s) esperando cobro", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Default.List, null, Modifier.size(24.dp))
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                SearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    isGridView = isGridView,
                    onToggleView = { isGridView = !isGridView },
                    onScanBarcode = { showBarcodeScanner = true }
                )
                Spacer(Modifier.height(8.dp))
                if (isGridView) {
                    ProductGrid(
                        products = filtered,
                        loading = loading,
                        onProductClick = ::addToCart,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    ProductList(
                        products = filtered,
                        loading = loading,
                        onProductClick = ::addToCart,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = {
                if (aperturaActiva != true) {
                    Toast.makeText(context, "Debes abrir la caja para hacer ventas", Toast.LENGTH_LONG).show()
                    showAperturaDialog = true
                } else {
                    showCartSheet = true
                }
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 24.dp),
            containerColor = Color(0xFF667EEA),
            contentColor = Color.White,
            shape = CircleShape
        ) {
            Box {
                Icon(Icons.Default.ShoppingCart, contentDescription = "Carrito")
                if (cartCount > 0) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 6.dp, y = (-6).dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.error
                    ) {
                        Text(
                            text = if (cartCount > 99) "99+" else cartCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onError,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        if (!loading && orgId != null && aperturaActiva != true && !showAperturaDialog) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp)
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(56.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(16.dp))
                    Text("Caja Cerrada", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    Spacer(Modifier.height(8.dp))
                    Text("Debes abrir la caja antes de realizar ventas", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(24.dp))
                    androidx.compose.material3.Button(
                        onClick = { showAperturaDialog = true }
                    ) {
                        Text("Abrir Caja")
                    }
                }
            }
        }
    }

    if (showAperturaDialog) {
        AperturaCajaDialog(
            userEmail = authViewModel.state.value.user?.email ?: "Usuario",
            orgName = authViewModel.state.value.organization?.name ?: "Organización",
            onDismiss = { showAperturaDialog = false },
            onAbrirCaja = { montoInicial, onComplete ->
                scope.launch {
                    val ok = withContext(Dispatchers.IO) {
                        orgId != null && authViewModel.state.value.user?.id != null &&
                        CierreCajaRepository.crearApertura(orgId!!, authViewModel.state.value.user!!.id!!, montoInicial)
                    }
                    if (ok) {
                        aperturaActiva = true
                        showAperturaDialog = false
                        Toast.makeText(context, "Caja abierta correctamente", Toast.LENGTH_SHORT).show()
                        onComplete(true)
                    } else {
                        Toast.makeText(context, "Error al abrir la caja", Toast.LENGTH_LONG).show()
                        onComplete(false)
                    }
                }
            }
        )
    }

    // Barcode Scanner Dialog
    if (showBarcodeScanner) {
        BarcodeScannerDialog(
            onBarcodeScanned = { code ->
                showBarcodeScanner = false
                // Buscar producto por código
                val productoEncontrado = productos.find { it.codigo?.equals(code, ignoreCase = true) == true }
                if (productoEncontrado != null) {
                    addToCart(productoEncontrado)
                    Toast.makeText(context, "✅ ${productoEncontrado.nombre} agregado", Toast.LENGTH_SHORT).show()
                } else {
                    // Poner código en la búsqueda para que el usuario vea que no se encontró
                    query = code
                    Toast.makeText(context, "Producto no encontrado con código: $code", Toast.LENGTH_LONG).show()
                }
            },
            onDismiss = { showBarcodeScanner = false }
        )
    }

    if (showPedidosListosSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPedidosListosSheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text("Pedidos Listos para Pagar", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = queryPedidosListos,
                    onValueChange = { queryPedidosListos = it },
                    placeholder = { Text("Buscar por pedido, cliente, telé...") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))
                if (pedidosListosFiltrados.isEmpty()) {
                    Text(
                        if (queryPedidosListos.isNotBlank()) "No se encontraron pedidos" else "No hay pedidos listos para pagar",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(pedidosListosFiltrados) { pedido ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        cart = pedido.items.map { item ->
                                            val prod = productos.find { it.id == item.productoId } ?: item.producto
                                            CartItem(
                                                productId = item.productoId,
                                                nombre = prod?.nombre ?: "Producto",
                                                imagen = prod?.imagen ?: item.producto?.imagen,
                                                precioUnitario = item.precioUnitario,
                                                cantidad = item.cantidad.toInt().coerceAtLeast(1)
                                            )
                                        }
                                        pedidoIdsParaCobrar = listOf(pedido.id)
                                        showPedidosListosSheet = false
                                        showCartSheet = true
                                        showPaymentDialog = true
                                    },
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFDCFCE7)),
                                border = BorderStroke(2.dp, Color(0xFF22C55E))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(pedido.numeroPedido, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            pedido.mesa?.let { m ->
                                                Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                                                    Text("Mesa ${m.numero}", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall)
                                                }
                                            }
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text("${pedido.items.size} item(s)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Total: ${formatCop(pedido.total)}", style = MaterialTheme.typography.titleSmall, color = Color(0xFF2563EB), fontWeight = FontWeight.Bold)
                                    }
                                    Icon(Icons.Default.Add, null, Modifier.size(32.dp), tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCartSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCartSheet = false },
            sheetState = sheetState
        ) {
            CartSheetContent(
                cart = cart,
                subtotal = subtotal,
                total = total,
                descuentoPorcentaje = descuentoPorcentaje,
                descuentoMonto = descuentoMonto,
                clienteNombre = clienteNombre,
                notaVenta = notaVenta,
                onContinuar = {
                    showPaymentDialog = true
                },
                onPlus = { updateCartQty(it, 1) },
                onMinus = { updateCartQty(it, -1) },
                onClearCart = {
                    cart = emptyList()
                    clienteNombre = ""
                    notaVenta = ""
                    descuentoPorcentaje = 0.0
                },
                onClienteClick = { showClienteDialog = true },
                onNotaClick = { showNotaDialog = true },
                onDescuentoClick = { showDescuentoDialog = true }
            )
        }
    }

    // ── Diálogo Cliente ──
    if (showClienteDialog) {
        ClienteDialog(
            clienteActual = clienteNombre,
            onDismiss = { showClienteDialog = false },
            onConfirm = { nombre ->
                clienteNombre = nombre
                showClienteDialog = false
            }
        )
    }

    // ── Diálogo Nota ──
    if (showNotaDialog) {
        NotaVentaDialog(
            notaActual = notaVenta,
            onDismiss = { showNotaDialog = false },
            onConfirm = { nota ->
                notaVenta = nota
                showNotaDialog = false
            }
        )
    }

    // ── Diálogo Descuento ──
    if (showDescuentoDialog) {
        DescuentoDialog(
            descuentoActual = descuentoPorcentaje,
            subtotal = subtotal,
            onDismiss = { showDescuentoDialog = false },
            onConfirm = { porcentaje ->
                descuentoPorcentaje = porcentaje
                showDescuentoDialog = false
            }
        )
    }

    if (showPaymentDialog) {
        PaymentMethodDialog(
            total = total,
            onDismiss = { showPaymentDialog = false },
            onCancel = { showPaymentDialog = false },
            onConfirm = { metodo ->
                when (metodo) {
                    MetodoPago.EFECTIVO -> {
                        showPaymentDialog = false
                        showPagoEfectivo = true
                    }
                    MetodoPago.TRANSFERENCIA, MetodoPago.NEQUI -> {
                        val cartCopy = cart.toList()
                        val totalFinal = total
                        val subFinal = subtotal
                        val descFinal = descuentoPorcentaje
                        val notaFinal = notaVenta
                        val clienteFinal = clienteNombre
                        val prefijo = if (metodo == MetodoPago.TRANSFERENCIA) "TR" else "NE"
                        val now = java.util.Calendar.getInstance()
                        val ordenNum = "$prefijo-${java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(now.time)}-${String.format("%03d", (1..999).random())}"
                        showPaymentDialog = false
                        scope.launch {
                            try {
                                val pend = pedidoPendienteDeTomarPedido
                                val idsListos = pedidoIdsParaCobrar
                                val desc = buildString {
                                    if (clienteFinal.isNotBlank()) append("Cliente: $clienteFinal")
                                    if (notaFinal.isNotBlank()) { if (isNotEmpty()) append(" | "); append(notaFinal) }
                                    if (descFinal > 0) { if (isNotEmpty()) append(" | "); append("Descuento: ${descFinal.toInt()}%") }
                                }
                                val ok = withContext(Dispatchers.IO) {
                                    procesarVenta(cartCopy, totalFinal, metodo.titulo, totalFinal, ordenNum,
                                        pedidoPendiente = pend, pedidoIdsListos = idsListos,
                                        descripcion = desc.takeIf { it.isNotBlank() },
                                        subtotalVenta = subFinal)
                                }
                                if (ok) {
                                    pedidoPendienteDeTomarPedido = null
                                    pedidoIdsParaCobrar = emptyList()
                                    pedidosListosReloadKey++
                                    val sdf = java.text.SimpleDateFormat("d/M/yyyy — h:mm:ss a", java.util.Locale.forLanguageTag("es"))
                                    val recibo = ReciboData(
                                        items = cartCopy,
                                        subtotal = subFinal,
                                        total = totalFinal,
                                        metodoPago = metodo.titulo,
                                        pagoCliente = totalFinal,
                                        cambio = 0.0,
                                        reciboId = java.util.UUID.randomUUID().toString(),
                                        ordenNumero = ordenNum,
                                        fechaHora = sdf.format(now.time)
                                    )
                                    showCartSheet = false
                                    cart = emptyList()
                                    clienteNombre = ""
                                    notaVenta = ""
                                    descuentoPorcentaje = 0.0
                                    ventaExitosaMetodo = metodo.titulo
                                    ventaExitosaTotal = totalFinal
                                    showVentaExitosa = true
                                    delay(2200)
                                    showVentaExitosa = false
                                    reciboData = recibo
                                } else {
                                    Toast.makeText(context, "Error al guardar la venta", Toast.LENGTH_LONG).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                    MetodoPago.MIXTO -> {
                        showPaymentDialog = false
                        showPagoMixto = true
                    }
                    else -> {
                        showPaymentDialog = false
                        showCartSheet = false
                        cart = emptyList()
                    }
                }
            }
        )
    }

    if (showPagoMixto) {
        PagoMixtoDialog(
            total = total,
            onDismiss = { showPagoMixto = false; showPaymentDialog = true },
            onCancel = { showPagoMixto = false; showPaymentDialog = true },
            onConfirm = { monto1, monto2, metodo1, metodo2 ->
                val cartCopy = cart.toList()
                val pagoTotal = monto1 + monto2
                val cambio = (pagoTotal - total).coerceAtLeast(0.0)
                val now = java.util.Calendar.getInstance()
                val ordenNum = "MX-${java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(now.time)}-${String.format("%03d", (1..999).random())}"
                scope.launch {
                    val pend = pedidoPendienteDeTomarPedido
                    val idsListos = pedidoIdsParaCobrar
                    val ok = withContext(Dispatchers.IO) {
                        procesarVenta(cartCopy, total, "Mixto", pagoTotal, ordenNum,
                            com.example.crece.data.models.DetallesPagoMixtoInsert(metodo1, monto1, metodo2, monto2),
                            pedidoPendiente = pend, pedidoIdsListos = idsListos)
                    }
                    if (ok) {
                        pedidoPendienteDeTomarPedido = null
                        pedidoIdsParaCobrar = emptyList()
                        pedidosListosReloadKey++
                        val sdf = java.text.SimpleDateFormat("d/M/yyyy — h:mm:ss a", java.util.Locale.forLanguageTag("es"))
                        val recibo = ReciboData(
                            items = cartCopy,
                            subtotal = total,
                            total = total,
                            metodoPago = "Mixto",
                            pagoCliente = pagoTotal,
                            cambio = cambio,
                            reciboId = java.util.UUID.randomUUID().toString(),
                            ordenNumero = ordenNum,
                            fechaHora = sdf.format(now.time),
                            detallesPagoMixto = DetallesPagoMixto(metodo1 = metodo1, monto1 = monto1, metodo2 = metodo2, monto2 = monto2)
                        )
                        showPagoMixto = false
                        showCartSheet = false
                        cart = emptyList()
                        ventaExitosaMetodo = "Mixto"
                        ventaExitosaTotal = total
                        showVentaExitosa = true
                        delay(2200)
                        showVentaExitosa = false
                        reciboData = recibo
                    } else {
                        Toast.makeText(context, "Error al guardar la venta", Toast.LENGTH_LONG).show()
                    }
                }
            }
        )
    }

    if (showPagoEfectivo) {
        PagoEfectivoDialog(
            total = total,
            onDismiss = { showPagoEfectivo = false; showPaymentDialog = true },
            onCancel = { showPagoEfectivo = false; showPaymentDialog = true },
            onConfirm = { montoRecibido ->
                val cartCopy = cart.toList()
                val cambio = montoRecibido - total
                val now = java.util.Calendar.getInstance()
                val ordenNum = "EF-${java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(now.time)}-${String.format("%03d", (1..999).random())}"
                scope.launch {
                    val pend = pedidoPendienteDeTomarPedido
                    val idsListos = pedidoIdsParaCobrar
                    val ok = withContext(Dispatchers.IO) {
                        procesarVenta(cartCopy, total, "Efectivo", montoRecibido, ordenNum,
                            pedidoPendiente = pend, pedidoIdsListos = idsListos)
                    }
                    if (ok) {
                        pedidoPendienteDeTomarPedido = null
                        pedidoIdsParaCobrar = emptyList()
                        pedidosListosReloadKey++
                        val sdf = java.text.SimpleDateFormat("d/M/yyyy — h:mm:ss a", java.util.Locale.forLanguageTag("es"))
                        val recibo = ReciboData(
                            items = cartCopy,
                            subtotal = total,
                            total = total,
                            metodoPago = "Efectivo",
                            pagoCliente = montoRecibido,
                            cambio = cambio,
                            reciboId = java.util.UUID.randomUUID().toString(),
                            ordenNumero = ordenNum,
                            fechaHora = sdf.format(now.time)
                        )
                        showPagoEfectivo = false
                        showCartSheet = false
                        cart = emptyList()
                        ventaExitosaMetodo = "Efectivo"
                        ventaExitosaTotal = total
                        showVentaExitosa = true
                        delay(2200)
                        showVentaExitosa = false
                        reciboData = recibo
                    } else {
                        Toast.makeText(context, "Error al guardar la venta", Toast.LENGTH_LONG).show()
                    }
                }
            }
        )
    }

    // --- Animación de venta exitosa ---
    VentaExitosaOverlay(
        visible = showVentaExitosa,
        metodoPago = ventaExitosaMetodo,
        total = ventaExitosaTotal
    )

    reciboData?.let { data ->
        ReciboFacturaDialog(
            recibo = data,
            authViewModel = authViewModel,
            onCerrar = { reciboData = null }
        )
    }
}

private enum class MetodoPago(
    val titulo: String,
    val subtitulo: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    EFECTIVO("Efectivo", "Pago en efectivo", Icons.Default.Payments),
    TRANSFERENCIA("Transferencia", "Transferencia bancaria", Icons.Default.AccountBalance),
    NEQUI("Nequi", "Pago móvil", Icons.Default.PhoneAndroid),
    MIXTO("Mixto", "Varios métodos", Icons.Default.AccountBalanceWallet),
    CREDITO("Crédito", "Venta a crédito / Fiado", Icons.Default.CreditCard)
}

@Composable
private fun PaymentMethodDialog(
    total: Double,
    onDismiss: () -> Unit,
    onCancel: () -> Unit,
    onConfirm: (MetodoPago) -> Unit
) {
    var selected by remember { mutableStateOf<MetodoPago?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        AnimatedVisibility(
            visible = true,
            enter = fadeIn() + scaleIn(initialScale = 0.9f),
            exit = fadeOut() + scaleOut(targetScale = 0.9f)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .padding(24.dp),
                shape = RoundedCornerShape(20.dp),
                color = White
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Text(
                        "Selecciona el método de pago",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Total a pagar:",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            formatCop(total),
                            style = MaterialTheme.typography.titleMedium,
                            color = Success
                        )
                    }

                    val methods = MetodoPago.entries
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        methods.take(2).forEachIndexed { index, metodo ->
                            PaymentOptionCard(
                                metodo = metodo,
                                selected = selected == metodo,
                                onClick = { selected = metodo },
                                modifier = Modifier.weight(1f),
                                index = index
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        methods.drop(2).take(2).forEachIndexed { index, metodo ->
                            PaymentOptionCard(
                                metodo = metodo,
                                selected = selected == metodo,
                                onClick = { selected = metodo },
                                modifier = Modifier.weight(1f),
                                index = index + 2
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        PaymentOptionCard(
                            metodo = methods[4],
                            selected = selected == methods[4],
                            onClick = { selected = methods[4] },
                            modifier = Modifier.fillMaxWidth(0.5f),
                            index = 4
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            onClick = onCancel,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp, max = 56.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = EgresosOrange
                        ) {
                            Text(
                                "Cancelar",
                                style = MaterialTheme.typography.labelLarge,
                                color = White,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp),
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                        Surface(
                            onClick = { selected?.let { onConfirm(it) } },
                            enabled = selected != null,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp, max = 56.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                "Continuar",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected != null) White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp),
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentOptionCard(
    metodo: MetodoPago,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    index: Int
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.02f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale"
    )
    val borderColor = if (selected) Success else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)

    Surface(
        onClick = onClick,
        modifier = modifier.scale(scale),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                metodo.icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.onSurface
            )
            Text(
                metodo.titulo,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                metodo.subtitulo,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PagoEfectivoDialog(
    total: Double,
    onDismiss: () -> Unit,
    onCancel: () -> Unit,
    onConfirm: (montoRecibido: Double) -> Unit
) {
    var montoTexto by remember { mutableStateOf("") }
    val monto = remember(montoTexto) {
        montoTexto.replace(Regex("[^\\d]"), "").toDoubleOrNull() ?: 0.0
    }
    val cambio = monto - total
    val valoresComunes = listOf(1000.0, 5000.0, 10000.0, 20000.0, 50000.0, 100000.0)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        AnimatedVisibility(
            visible = true,
            enter = fadeIn() + scaleIn(initialScale = 0.9f),
            exit = fadeOut() + scaleOut(targetScale = 0.9f)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .padding(24.dp),
                shape = RoundedCornerShape(20.dp),
                color = White
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Text(
                        "Pago en Efectivo",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "Total a pagar: ${formatCop(total)}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        "Monto entregado por el cliente",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    BasicTextField(
                        value = montoTexto,
                        onValueChange = { montoTexto = it.filter { c -> c.isDigit() || c == ',' || c == '.' } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        decorationBox = { inner ->
                            Box {
                                if (montoTexto.isEmpty()) {
                                    Text(
                                        "Ingresa el monto",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                }
                                inner()
                            }
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Valores comunes:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            onClick = { montoTexto = "" },
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        ) {
                            Text(
                                "Limpiar",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        valoresComunes.chunked(3).first().forEach { valor ->
                            Surface(
                                onClick = {
                                    val actual = montoTexto.replace(Regex("[^\\d]"), "").toDoubleOrNull() ?: 0.0
                                    montoTexto = (actual + valor).toLong().toString()
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    formatCop(valor),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        valoresComunes.chunked(3).last().forEach { valor ->
                            Surface(
                                onClick = {
                                    val actual = montoTexto.replace(Regex("[^\\d]"), "").toDoubleOrNull() ?: 0.0
                                    montoTexto = (actual + valor).toLong().toString()
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    formatCop(valor),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    if (monto > 0) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Monto entregado:", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(formatCop(monto), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Total a pagar:", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(formatCop(total), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Cambio:", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        if (cambio < 0) "Faltan ${formatCop(-cambio)}" else formatCop(cambio),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (cambio < 0) MaterialTheme.colorScheme.error else Success
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            onClick = onCancel,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = EgresosOrange
                        ) {
                            Text(
                                "Cancelar",
                                style = MaterialTheme.typography.labelLarge,
                                color = White,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                        Surface(
                            onClick = { if (monto >= total) onConfirm(monto) },
                            enabled = monto >= total,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = if (monto >= total) Success else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                "Confirmar Pago",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (monto >= total) White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

private val METODOS_PARA_MIXTO = listOf("Efectivo", "Transferencia", "Tarjeta", "Nequi")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PagoMixtoDialog(
    total: Double,
    onDismiss: () -> Unit,
    onCancel: () -> Unit,
    onConfirm: (monto1: Double, monto2: Double, metodo1: String, metodo2: String) -> Unit
) {
    var metodo1 by remember { mutableStateOf("Efectivo") }
    var metodo2 by remember { mutableStateOf("Transferencia") }
    var monto1Texto by remember { mutableStateOf("") }
    var monto2Texto by remember { mutableStateOf("") }
    val monto1 = remember(monto1Texto) { monto1Texto.replace(Regex("[^\\d]"), "").toDoubleOrNull() ?: 0.0 }
    val monto2 = remember(monto2Texto) { monto2Texto.replace(Regex("[^\\d]"), "").toDoubleOrNull() ?: 0.0 }
    val suma = monto1 + monto2
    val hayEfectivo = metodo1 == "Efectivo" || metodo2 == "Efectivo"
    val cambio = if (hayEfectivo && suma > total) suma - total else 0.0
    val faltan = (total - suma).coerceAtLeast(0.0)
    val canConfirm = suma >= total

    LaunchedEffect(monto1) {
        if (monto1 > 0 && monto1 < total) {
            monto2Texto = (total - monto1).toLong().toString()
        }
    }
    LaunchedEffect(monto2) {
        if (monto2 > 0 && monto2 < total) {
            monto1Texto = (total - monto2).toLong().toString()
        }
    }
    val valoresRapidos = listOf(10000.0, 20000.0, 50000.0, 100000.0)
    var expanded1 by remember { mutableStateOf(false) }
    var expanded2 by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        AnimatedVisibility(
            visible = true,
            enter = fadeIn() + scaleIn(initialScale = 0.9f),
            exit = fadeOut() + scaleOut(targetScale = 0.9f)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                shape = RoundedCornerShape(20.dp),
                color = White
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        "Pago Mixto",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "Total a pagar: ${formatCop(total)}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Success
                    )

                    Text("Primer método de pago:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                    ExposedDropdownMenuBox(expanded = expanded1, onExpandedChange = { expanded1 = it }) {
                        OutlinedTextField(
                            value = metodo1,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded1) },
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(expanded = expanded1, onDismissRequest = { expanded1 = false }) {
                            METODOS_PARA_MIXTO.filter { it != metodo2 }.forEach { opt ->
                                DropdownMenuItem(text = { Text(opt) }, onClick = {
                                    metodo1 = opt
                                    expanded1 = false
                                })
                            }
                        }
                    }
                    Text("Monto del primer método:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                    BasicTextField(
                        value = monto1Texto,
                        onValueChange = { monto1Texto = it.filter { c -> c.isDigit() || c == ',' || c == '.' } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        decorationBox = { inner ->
                            Box {
                                if (monto1Texto.isEmpty()) {
                                    Text("Ingresa el monto", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                                }
                                inner()
                            }
                        }
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        valoresRapidos.forEach { v ->
                            Surface(
                                onClick = { monto1Texto = (monto1 + v).toLong().toString() },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ) {
                                Text(formatCop(v), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp), textAlign = TextAlign.Center)
                            }
                        }
                    }

                    Text("Segundo método de pago:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                    ExposedDropdownMenuBox(expanded = expanded2, onExpandedChange = { expanded2 = it }) {
                        OutlinedTextField(
                            value = metodo2,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded2) },
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(expanded = expanded2, onDismissRequest = { expanded2 = false }) {
                            METODOS_PARA_MIXTO.filter { it != metodo1 }.forEach { opt ->
                                DropdownMenuItem(text = { Text(opt) }, onClick = {
                                    metodo2 = opt
                                    expanded2 = false
                                })
                            }
                        }
                    }
                    Text("Monto del segundo método:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                    BasicTextField(
                        value = monto2Texto,
                        onValueChange = { monto2Texto = it.filter { c -> c.isDigit() || c == ',' || c == '.' } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        decorationBox = { inner ->
                            Box {
                                if (monto2Texto.isEmpty()) {
                                    Text("Ingresa el monto", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                                }
                                inner()
                            }
                        }
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        valoresRapidos.forEach { v ->
                            Surface(
                                onClick = { monto2Texto = (monto2 + v).toLong().toString() },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ) {
                                Text(formatCop(v), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp), textAlign = TextAlign.Center)
                            }
                        }
                    }

                    if (monto1 > 0 || monto2 > 0) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("$metodo1:", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(formatCop(monto1), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("$metodo2:", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(formatCop(monto2), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Suma:", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(formatCop(suma), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Total a pagar:", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(formatCop(total), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                }
                                if (hayEfectivo && cambio > 0) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Cambio a devolver:", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                        Text(formatCop(cambio), style = MaterialTheme.typography.titleSmall, color = Success)
                                    }
                                }
                                if (faltan > 0) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Faltan:", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                        Text(formatCop(faltan), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            onClick = onCancel,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = EgresosOrange
                        ) {
                            Text("Cancelar", style = MaterialTheme.typography.labelLarge, color = White, modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp), textAlign = TextAlign.Center)
                        }
                        val metodosValidos = metodo1 != metodo2
                        Surface(
                            onClick = { if (canConfirm && metodosValidos) onConfirm(monto1, monto2, metodo1, metodo2) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = if (canConfirm && metodosValidos) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                "Confirmar Pago Mixto",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (canConfirm && metodosValidos) White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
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

@Composable
private fun ReciboFacturaDialog(
    recibo: ReciboData,
    authViewModel: AuthViewModel,
    onCerrar: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val state = authViewModel.state.value
    val negocioNombre = state.profile?.fullName ?: state.organization?.name ?: "Negocio"
    val direccion = state.organization?.name ?: ""
    val telefono = state.profile?.phone ?: state.user?.email ?: ""
    val email = state.user?.email ?: ""

    val pdfInput = ReciboPdfInput(
        negocioNombre = negocioNombre,
        direccion = direccion,
        telefono = telefono,
        email = email,
        reciboId = recibo.reciboId,
        fechaHora = recibo.fechaHora,
        ordenNumero = recibo.ordenNumero,
        items = recibo.items.map { ReciboItem(it.nombre, it.cantidad, it.precioTotal) },
        subtotal = recibo.subtotal,
        total = recibo.total,
        metodoPago = recibo.metodoPago,
        pagoCliente = recibo.pagoCliente,
        cambio = recibo.cambio,
        detallesPagoMixto = recibo.detallesPagoMixto?.let { ReciboDetallesPagoMixto(it.metodo1, it.monto1, it.metodo2, it.monto2) }
    )

    fun compartir() {
        scope.launch {
            val file = getReciboPdfCacheFile(context, recibo.ordenNumero)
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
                saveReciboPdfToDownloads(context, pdfInput, recibo.ordenNumero)
            }
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
        }
    }

    Dialog(
        onDismissRequest = onCerrar,
        properties = DialogProperties(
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
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Check, null, modifier = Modifier.size(32.dp), tint = Success)
                        }
                    }
                    Text("Venta registrada", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text("Recibo #${recibo.reciboId.take(8)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(recibo.fechaHora, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Caja Principal · Cajero: Usuario", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Orden: ${recibo.ordenNumero}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    Text("Detalle de la venta", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Cant.", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Producto", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                        Text("Total", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.End)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    recibo.items.forEach { item ->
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
                        Text(formatCop(recibo.subtotal), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("TOTAL", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        Text(formatCop(recibo.total), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Método de pago:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(recibo.metodoPago, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                    if (recibo.detallesPagoMixto != null) {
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
                                        Icon(iconoMetodoPago(recibo.detallesPagoMixto.metodo1), null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurface)
                                        Spacer(Modifier.width(6.dp))
                                        Text(recibo.detallesPagoMixto.metodo1, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                    Text(formatCop(recibo.detallesPagoMixto.monto1), style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = Color(0xFF0284C7))
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(iconoMetodoPago(recibo.detallesPagoMixto.metodo2), null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurface)
                                        Spacer(Modifier.width(6.dp))
                                        Text(recibo.detallesPagoMixto.metodo2, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                    Text(formatCop(recibo.detallesPagoMixto.monto2), style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = Color(0xFF0284C7))
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Pago del cliente:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatCop(recibo.pagoCliente), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Cambio:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatCop(recibo.cambio), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("¡Gracias por su compra!", style = MaterialTheme.typography.bodyMedium, color = Success)
                    Text("Conserve este recibo como comprobante de pago", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReciboActionButton(icon = Icons.Default.IosShare, label = "Compartir", modifier = Modifier.weight(1f)) { compartir() }
                        ReciboActionButton(icon = Icons.Default.Print, label = "Imprimir", modifier = Modifier.weight(1f)) { /* TODO */ }
                        ReciboActionButton(icon = Icons.Default.PictureAsPdf, label = "PDF", modifier = Modifier.weight(1f)) { descargarPdf() }
                    }
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        onClick = onCerrar,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 44.dp, max = 56.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = Success
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Close, null, Modifier.size(20.dp), tint = White)
                            Spacer(Modifier.width(8.dp))
                            Text("Cerrar", style = MaterialTheme.typography.labelLarge, color = White, maxLines = 1)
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
        modifier = modifier.heightIn(min = 48.dp, max = 64.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    isGridView: Boolean,
    onToggleView: () -> Unit,
    onScanBarcode: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Search, contentDescription = null, Modifier.size(20.dp), tint = Color(0xFF94A3B8))
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF1E293B)),
                decorationBox = { inner ->
                    Box {
                        if (query.isEmpty()) {
                            Text(
                                "Buscar producto...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFCBD5E1)
                            )
                        }
                        inner()
                    }
                },
                visualTransformation = VisualTransformation.None
            )
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF1F5F9))
                    .clickable { onToggleView() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isGridView) Icons.AutoMirrored.Filled.ViewList else Icons.Default.ViewModule,
                    contentDescription = if (isGridView) "Ver como lista" else "Ver como cuadrícula",
                    Modifier.size(20.dp),
                    tint = Color(0xFF667EEA)
                )
            }
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF0F4FF))
                    .clickable { onScanBarcode() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = "Escanear código de barras", Modifier.size(20.dp), tint = Color(0xFF667EEA))
            }
        }
    }
}

@Composable
private fun ProductGrid(
    products: List<Producto>,
    loading: Boolean,
    onProductClick: (Producto) -> Unit,
    modifier: Modifier = Modifier
) {
    if (loading) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            LottieLoading()
        }
        return
    }
    val columns = if (LocalConfiguration.current.screenWidthDp >= 600) 3 else 2
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = {
            items(products) { p ->
                ProductCard(product = p, onClick = { onProductClick(p) }, grid = true)
            }
        }
    )
}

@Composable
private fun ProductList(
    products: List<Producto>,
    loading: Boolean,
    onProductClick: (Producto) -> Unit,
    modifier: Modifier = Modifier
) {
    if (loading) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            LottieLoading()
        }
        return
    }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = {
            items(products) { p ->
                ProductCard(product = p, onClick = { onProductClick(p) }, grid = false)
            }
        }
    )
}

@Composable
private fun ProductCard(
    product: Producto,
    onClick: () -> Unit,
    grid: Boolean
) {
    val stockValue = product.stock ?: 0.0
    val stockColor = when {
        stockValue <= 0 -> Color(0xFFEF4444)
        stockValue < 10 -> Color(0xFFF59E0B)
        else -> Color(0xFF10B981)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        if (grid) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(2.2f)
                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                        .background(Color(0xFFF1F5F9))
                ) {
                    ProductImage(imagen = product.imagen, contentDescription = product.nombre)
                    // Stock badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(stockColor.copy(alpha = 0.1f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            if (stockValue <= 0) "Sin stock" else "${stockValue.toInt()}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = stockColor
                        )
                    }
                }
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        product.nombre,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFF1E293B),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        formatCop(product.precioVenta),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF10B981)
                    )
                }
            }
        } else {
            Row(
                Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF1F5F9))
                ) {
                    ProductImage(imagen = product.imagen, contentDescription = product.nombre)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        product.nombre,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFF1E293B),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(stockColor.copy(alpha = 0.1f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                if (stockValue <= 0) "Sin stock" else "Stock: ${stockValue.toInt()}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                color = stockColor
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        formatCop(product.precioVenta),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF10B981)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductImage(imagen: String?, contentDescription: String?) {
    var url by remember(imagen) { mutableStateOf<String?>(null) }
    LaunchedEffect(imagen) {
        url = fetchProductImageUrl(imagen)
    }
    val placeholder = @Composable {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color(0xFFF1F5F9)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.ShoppingCart,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = Color(0xFFCBD5E1)
            )
        }
    }
    if (url == null) {
        placeholder()
        return
    }
    SubcomposeAsyncImage(
        model = url,
        contentDescription = contentDescription,
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop,
        loading = { placeholder() },
        error = { placeholder() }
    )
}

@Composable
private fun IconActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(40.dp),
        shape = RoundedCornerShape(10.dp),
        color = if (active) Color(0xFF667EEA).copy(alpha = 0.15f)
               else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(
            1.dp,
            if (active) Color(0xFF667EEA).copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(20.dp),
                tint = if (active) Color(0xFF667EEA)
                       else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CartSheetContent(
    cart: List<CartItem>,
    subtotal: Double,
    total: Double,
    descuentoPorcentaje: Double,
    descuentoMonto: Double,
    clienteNombre: String,
    notaVenta: String,
    onPlus: (Int) -> Unit,
    onMinus: (Int) -> Unit,
    onContinuar: () -> Unit,
    onClearCart: () -> Unit,
    onClienteClick: () -> Unit,
    onNotaClick: () -> Unit,
    onDescuentoClick: () -> Unit
) {
    val cartCount = cart.sumOf { it.cantidad }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("Carrito de Venta", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                if (cartCount > 0) {
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = if (cartCount > 99) "99+" else cartCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconActionButton(
                    Icons.Default.Person,
                    "Cliente",
                    active = clienteNombre.isNotBlank()
                ) { onClienteClick() }
                IconActionButton(
                    Icons.Default.Receipt,
                    "Notas",
                    active = notaVenta.isNotBlank()
                ) { onNotaClick() }
                IconActionButton(
                    Icons.Default.Percent,
                    "Descuento",
                    active = descuentoPorcentaje > 0
                ) { onDescuentoClick() }
                IconActionButton(Icons.Default.Delete, "Vaciar") { onClearCart() }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (cart.isEmpty()) {
            Text(
                "Aún no has agregado productos.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.heightIn(max = 300.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(cart.size) { i ->
                    val item = cart[i]
                    CartLine(
                        nombre = item.nombre,
                        imagen = item.imagen,
                        cantidad = item.cantidad,
                        precioUnitario = item.precioUnitario,
                        precioTotal = item.precioTotal,
                        onPlus = { onPlus(i) },
                        onMinus = { onMinus(i) }
                    )
                }
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 12.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
        // Info de cliente, nota, descuento
        if (clienteNombre.isNotBlank()) {
            Row(
                Modifier.fillMaxWidth().padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Cliente", style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                Text(clienteNombre, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), color = Color(0xFF667EEA))
            }
        }
        if (notaVenta.isNotBlank()) {
            Row(
                Modifier.fillMaxWidth().padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Nota", style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                Text(notaVenta, style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false).padding(start = 8.dp), textAlign = TextAlign.End)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Subtotal", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(formatCop(subtotal), style = MaterialTheme.typography.bodyMedium, color = Success)
        }
        if (descuentoPorcentaje > 0) {
            Spacer(Modifier.height(2.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Descuento (${descuentoPorcentaje.toInt()}%)", style = MaterialTheme.typography.bodySmall, color = Color(0xFFEF4444))
                Text("-${formatCop(descuentoMonto)}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), color = Color(0xFFEF4444))
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Total", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(formatCop(total), style = MaterialTheme.typography.titleMedium, color = Success)
        }
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 12.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
        Spacer(Modifier.height(8.dp))
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(enabled = cart.isNotEmpty()) { onContinuar() },
            color = Color.Transparent,
            shape = RoundedCornerShape(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (cart.isNotEmpty())
                            androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0xFF667EEA), Color(0xFF764BA2)))
                        else
                            androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0xFFE2E8F0), Color(0xFFE2E8F0)))
                    )
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Continuar", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun CartLine(
    nombre: String,
    imagen: String?,
    cantidad: Int,
    precioUnitario: Double,
    precioTotal: Double,
    onPlus: () -> Unit,
    onMinus: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                ProductImage(imagen = imagen, contentDescription = nombre)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    nombre.uppercase(),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        onClick = onMinus,
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Quitar", modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.error)
                    }
                    Text(
                        "$cantidad",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    Surface(
                        onClick = onPlus,
                        shape = RoundedCornerShape(8.dp),
                        color = Success.copy(alpha = 0.15f)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Agregar", modifier = Modifier.size(20.dp), tint = Success)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text("${formatCop(precioUnitario)} c/u", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(formatCop(precioTotal), style = MaterialTheme.typography.titleSmall, color = Success)
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════
// Diálogos de Cliente, Nota y Descuento
// ═══════════════════════════════════════════════════════════

@Composable
private fun ClienteDialog(
    clienteActual: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var nombre by remember { mutableStateOf(clienteActual) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.9f),
            shape = RoundedCornerShape(20.dp),
            color = Color.White
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(Color(0xFFF0F4FF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, null, Modifier.size(20.dp), tint = Color(0xFF667EEA))
                    }
                    Text(
                        "Asignar Cliente",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF1E293B)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "Nombre del cliente",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color(0xFF475569)
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    placeholder = { Text("Ej: Juan Pérez") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF667EEA),
                        unfocusedBorderColor = Color(0xFFE2E8F0),
                        cursorColor = Color(0xFF667EEA)
                    )
                )
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (clienteActual.isNotBlank()) {
                        OutlinedButton(
                            onClick = { onConfirm("") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.5f))
                        ) {
                            Text("Quitar", color = Color(0xFFEF4444), fontWeight = FontWeight.SemiBold)
                        }
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Text("Cancelar", color = Color(0xFF64748B))
                    }
                    androidx.compose.material3.Button(
                        onClick = { onConfirm(nombre.trim()) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFF667EEA))
                    ) {
                        Text("Guardar", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun NotaVentaDialog(
    notaActual: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var nota by remember { mutableStateOf(notaActual) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.9f),
            shape = RoundedCornerShape(20.dp),
            color = Color.White
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(Color(0xFFF0F4FF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Receipt, null, Modifier.size(20.dp), tint = Color(0xFF667EEA))
                    }
                    Text(
                        "Nota de Venta",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF1E293B)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "Agregar una nota a esta venta",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color(0xFF475569)
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = nota,
                    onValueChange = { nota = it },
                    placeholder = { Text("Ej: Pedido especial, entrega a domicilio...") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF667EEA),
                        unfocusedBorderColor = Color(0xFFE2E8F0),
                        cursorColor = Color(0xFF667EEA)
                    )
                )
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (notaActual.isNotBlank()) {
                        OutlinedButton(
                            onClick = { onConfirm("") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.5f))
                        ) {
                            Text("Quitar", color = Color(0xFFEF4444), fontWeight = FontWeight.SemiBold)
                        }
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Text("Cancelar", color = Color(0xFF64748B))
                    }
                    androidx.compose.material3.Button(
                        onClick = { onConfirm(nota.trim()) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFF667EEA))
                    ) {
                        Text("Guardar", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun DescuentoDialog(
    descuentoActual: Double,
    subtotal: Double,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var porcentajeStr by remember { mutableStateOf(if (descuentoActual > 0) descuentoActual.toInt().toString() else "") }
    val porcentaje = porcentajeStr.toDoubleOrNull() ?: 0.0
    val montoDescuento = subtotal * (porcentaje / 100.0)
    val totalConDescuento = (subtotal - montoDescuento).coerceAtLeast(0.0)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.9f),
            shape = RoundedCornerShape(20.dp),
            color = Color.White
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(Color(0xFFFEF3C7)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Percent, null, Modifier.size(20.dp), tint = Color(0xFFD97706))
                    }
                    Text(
                        "Aplicar Descuento",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF1E293B)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "Porcentaje de descuento",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color(0xFF475569)
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = porcentajeStr,
                    onValueChange = {
                        val filtered = it.filter { c -> c.isDigit() || c == '.' }
                        val num = filtered.toDoubleOrNull()
                        if (num == null || num <= 100) porcentajeStr = filtered
                    },
                    placeholder = { Text("Ej: 10") },
                    suffix = { Text("%", color = Color(0xFF94A3B8)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF667EEA),
                        unfocusedBorderColor = Color(0xFFE2E8F0),
                        cursorColor = Color(0xFF667EEA)
                    )
                )
                Spacer(Modifier.height(12.dp))
                // Botones rápidos
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(5, 10, 15, 20, 25).forEach { pct ->
                        Surface(
                            onClick = { porcentajeStr = pct.toString() },
                            shape = RoundedCornerShape(10.dp),
                            color = if (porcentaje.toInt() == pct) Color(0xFF667EEA) else Color(0xFFF1F5F9),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                "$pct%",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (porcentaje.toInt() == pct) Color.White else Color(0xFF64748B),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }
                if (porcentaje > 0) {
                    Spacer(Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2))
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Subtotal", style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                                Text(formatCop(subtotal), style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Descuento (${porcentaje.toInt()}%)", style = MaterialTheme.typography.bodySmall, color = Color(0xFFEF4444))
                                Text("-${formatCop(montoDescuento)}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), color = Color(0xFFEF4444))
                            }
                            HorizontalDivider(Modifier.padding(vertical = 4.dp), color = Color(0xFFE2E8F0))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF1E293B))
                                Text(formatCop(totalConDescuento), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = Success)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (descuentoActual > 0) {
                        OutlinedButton(
                            onClick = { onConfirm(0.0) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.5f))
                        ) {
                            Text("Quitar", color = Color(0xFFEF4444), fontWeight = FontWeight.SemiBold)
                        }
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Text("Cancelar", color = Color(0xFF64748B))
                    }
                    androidx.compose.material3.Button(
                        onClick = { onConfirm(porcentaje) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        enabled = porcentaje > 0 || descuentoActual > 0,
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFF667EEA))
                    ) {
                        Text("Aplicar", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

// ─── Animación de Venta Exitosa ────────────────────────────────
@Composable
private fun VentaExitosaOverlay(
    visible: Boolean,
    metodoPago: String,
    total: Double
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(300)),
        exit = fadeOut(tween(400))
    ) {
        Dialog(
            onDismissRequest = {},
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF667EEA).copy(alpha = 0.15f),
                                    Color(0xFF764BA2).copy(alpha = 0.10f)
                                )
                            )
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                VentaExitosaContent(metodoPago = metodoPago, total = total)
            }
        }
    }
}

@Composable
private fun VentaExitosaContent(metodoPago: String, total: Double) {
    val checkScale = remember { Animatable(0f) }
    val cardScale = remember { Animatable(0.8f) }
    val cardAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val shimmerOffset = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Fase 1: Card aparece
        launch { cardScale.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow)) }
        launch { cardAlpha.animateTo(1f, tween(300)) }
        delay(200)
        // Fase 2: Check aparece con bounce
        launch { checkScale.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMedium)) }
        delay(150)
        // Fase 3: Texto
        launch { textAlpha.animateTo(1f, tween(400, easing = FastOutSlowInEasing)) }
        // Shimmer sutil
        launch { shimmerOffset.animateTo(1f, tween(1000)) }
    }

    Column(
        modifier = Modifier
            .scale(cardScale.value)
            .alpha(cardAlpha.value)
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Tarjeta principal
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp, horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Círculo de check animado
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .scale(checkScale.value)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF667EEA), Color(0xFF764BA2))
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Spacer(Modifier.height(24.dp))

                // Título
                Text(
                    "¡Venta Exitosa!",
                    modifier = Modifier.alpha(textAlpha.value),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                )

                Spacer(Modifier.height(8.dp))

                // Subtítulo
                Text(
                    "La venta se registró correctamente",
                    modifier = Modifier.alpha(textAlpha.value),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFF94A3B8)
                    )
                )

                Spacer(Modifier.height(24.dp))

                // Total
                Box(
                    modifier = Modifier
                        .alpha(textAlpha.value)
                        .background(
                            color = Color(0xFF667EEA).copy(alpha = 0.08f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 32.dp, vertical = 14.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "Total",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = Color(0xFF667EEA),
                                fontWeight = FontWeight.Medium
                            )
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            formatCop(total),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF667EEA)
                            )
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Método de pago
                Row(
                    modifier = Modifier
                        .alpha(textAlpha.value)
                        .background(
                            color = Color(0xFFF0F4FF),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        when (metodoPago) {
                            "Efectivo" -> Icons.Default.Payments
                            "Transferencia" -> Icons.Default.AccountBalance
                            "Nequi" -> Icons.Default.PhoneAndroid
                            "Mixto" -> Icons.Default.AccountBalanceWallet
                            else -> Icons.Default.CreditCard
                        },
                        contentDescription = null,
                        tint = Color(0xFF667EEA),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        metodoPago,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFF667EEA),
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
    }
}
