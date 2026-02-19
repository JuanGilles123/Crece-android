package com.example.crece.ui.screens.dashboard

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.crece.data.models.Producto
import com.example.crece.data.repository.ProductosRepository
import com.example.crece.ui.auth.AuthViewModel
import com.example.crece.ui.components.BarcodeScannerDialog
import com.example.crece.util.fetchProductImageUrl
import com.example.crece.util.formatCop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ConsultarPrecioContent(authViewModel: AuthViewModel) {
    val orgId = authViewModel.state.value.orgId ?: return
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    var query by remember { mutableStateOf("") }
    var todosProductos by remember { mutableStateOf<List<Producto>>(emptyList()) }
    var productoSeleccionado by remember { mutableStateOf<Producto?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var showScanner by remember { mutableStateOf(false) }
    val searchFocusRequester = remember { FocusRequester() }

    // Cargar productos
    LaunchedEffect(orgId) {
        isLoading = true
        todosProductos = withContext(Dispatchers.IO) {
            ProductosRepository.fetchProductos(orgId)
        }
        isLoading = false
    }

    // Filtrar por búsqueda
    val resultados = remember(query, todosProductos) {
        if (query.isBlank()) emptyList()
        else {
            val q = query.lowercase().trim()
            todosProductos.filter { p ->
                p.nombre.lowercase().contains(q) ||
                (p.codigo?.lowercase()?.contains(q) == true)
            }.take(15)
        }
    }

    // Scanner
    if (showScanner) {
        BarcodeScannerDialog(
            onBarcodeScanned = { code ->
                showScanner = false
                val found = todosProductos.find {
                    it.codigo?.equals(code, ignoreCase = true) == true
                }
                if (found != null) {
                    productoSeleccionado = found
                    query = ""
                } else {
                    query = code
                    Toast.makeText(context, "Producto no encontrado con código: $code", Toast.LENGTH_LONG).show()
                }
            },
            onDismiss = { showScanner = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FC))
    ) {
        // Header premium con gradiente
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF667EEA), Color(0xFF764BA2))
                    )
                )
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color.White.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Search,
                            null,
                            Modifier.size(26.dp),
                            tint = Color.White
                        )
                    }
                    Column {
                        Text(
                            "Consultar Precio",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp
                            ),
                            color = Color.White
                        )
                        Text(
                            "Busca o escanea un producto",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Barra de búsqueda + botón escáner
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Campo de búsqueda
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Search, null, Modifier.size(20.dp), tint = Color(0xFF94A3B8))
                            Spacer(Modifier.width(10.dp))
                            BasicTextField(
                                value = query,
                                onValueChange = {
                                    query = it
                                    productoSeleccionado = null
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .focusRequester(searchFocusRequester),
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF1E293B)),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = {
                                    focusManager.clearFocus()
                                    // Si hay un solo resultado, seleccionarlo
                                    if (resultados.size == 1) {
                                        productoSeleccionado = resultados.first()
                                        query = ""
                                    }
                                }),
                                decorationBox = { inner ->
                                    Box {
                                        if (query.isEmpty()) {
                                            Text(
                                                "Nombre o código del producto...",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = Color(0xFFCBD5E1)
                                            )
                                        }
                                        inner()
                                    }
                                }
                            )
                            if (query.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        query = ""
                                        productoSeleccionado = null
                                    },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Default.Close, "Limpiar", Modifier.size(16.dp), tint = Color(0xFF94A3B8))
                                }
                            }
                        }
                    }

                    // Botón escáner
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                            .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                            .clickable { showScanner = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.QrCodeScanner,
                            "Escanear código",
                            Modifier.size(24.dp),
                            tint = Color.White
                        )
                    }
                }
            }
        }

        // Contenido principal
        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            if (productoSeleccionado != null) {
                // MODO PRECIO GRANDE — estilo supermercado
                PrecioGrandeView(producto = productoSeleccionado!!)
            } else if (query.isNotEmpty() && resultados.isNotEmpty()) {
                // Lista de resultados
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(resultados) { producto ->
                        ResultadoProductoCard(
                            producto = producto,
                            onClick = {
                                productoSeleccionado = producto
                                query = ""
                                focusManager.clearFocus()
                            }
                        )
                    }
                }
            } else if (query.isNotEmpty() && resultados.isEmpty()) {
                // Sin resultados
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .background(Color(0xFFF0F4FF), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Search,
                                null,
                                Modifier.size(36.dp),
                                tint = Color(0xFF94A3B8)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "No se encontró producto",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color(0xFF64748B)
                        )
                        Text(
                            "Intenta con otro nombre o código",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }
            } else {
                // Estado inicial — instrucciones
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .background(Color(0xFFF0F4FF), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.QrCodeScanner,
                                null,
                                Modifier.size(48.dp),
                                tint = Color(0xFF667EEA)
                            )
                        }
                        Spacer(Modifier.height(24.dp))
                        Text(
                            "Consulta el precio de un producto",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF1E293B),
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Escribe el nombre, código del producto\no escanea el código de barras",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF94A3B8),
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(32.dp))
                        // Acciones rápidas
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            TipCard(
                                icon = Icons.Default.Keyboard,
                                text = "Escribe el\nnombre",
                                onClick = { searchFocusRequester.requestFocus() }
                            )
                            TipCard(
                                icon = Icons.Default.QrCodeScanner,
                                text = "Escanea el\ncódigo",
                                onClick = { showScanner = true }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrecioGrandeView(producto: Producto) {
    var imageUrl by remember(producto.imagen) { mutableStateOf<String?>(null) }
    LaunchedEffect(producto.imagen) {
        imageUrl = fetchProductImageUrl(producto.imagen)
    }

    val animatedScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "priceScale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Imagen del producto
        AnimatedVisibility(
            visible = true,
            enter = fadeIn(tween(300)) + scaleIn(
                initialScale = 0.8f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            )
        ) {
            Card(
                modifier = Modifier.size(180.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF8F9FC)),
                    contentAlignment = Alignment.Center
                ) {
                    if (imageUrl != null) {
                        SubcomposeAsyncImage(
                            model = imageUrl,
                            contentDescription = producto.nombre,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            Icons.Default.Inventory,
                            null,
                            Modifier.size(64.dp),
                            tint = Color(0xFFCBD5E1)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(28.dp))

        // Nombre del producto
        Text(
            producto.nombre,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            ),
            color = Color(0xFF1E293B),
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        if (producto.codigo != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                "Código: ${producto.codigo}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF94A3B8)
            )
        }

        Spacer(Modifier.height(24.dp))

        // PRECIO GRANDE — estilo supermercado
        AnimatedVisibility(
            visible = true,
            enter = fadeIn(tween(400, delayMillis = 200)) + slideInVertically(
                initialOffsetY = { it / 2 },
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            )
        ) {
            Box(
                modifier = Modifier
                    .scale(animatedScale)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF667EEA), Color(0xFF764BA2))
                        )
                    )
                    .padding(horizontal = 40.dp, vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "PRECIO",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 3.sp,
                            fontSize = 12.sp
                        ),
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        formatCop(producto.precioVenta),
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 44.sp,
                            letterSpacing = (-1).sp
                        ),
                        color = Color.White
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // Info adicional
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            InfoChip(
                label = "Stock",
                value = if (producto.stock != null) "${producto.stock.toInt()}" else "N/A",
                color = when {
                    producto.stock == null -> Color(0xFF94A3B8)
                    producto.stock <= 0 -> Color(0xFFEF4444)
                    producto.stock < 10 -> Color(0xFFF59E0B)
                    else -> Color(0xFF10B981)
                }
            )
            InfoChip(
                label = "Tipo",
                value = when (producto.tipo) {
                    "fisico" -> "Físico"
                    "servicio" -> "Servicio"
                    "comida" -> "Comida"
                    "accesorio" -> "Accesorio"
                    else -> producto.tipo ?: "N/A"
                },
                color = Color(0xFF667EEA)
            )
        }
    }
}

@Composable
private fun InfoChip(label: String, value: String, color: Color) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF94A3B8)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = color
            )
        }
    }
}

@Composable
private fun ResultadoProductoCard(producto: Producto, onClick: () -> Unit) {
    var imageUrl by remember(producto.imagen) { mutableStateOf<String?>(null) }
    LaunchedEffect(producto.imagen) {
        imageUrl = fetchProductImageUrl(producto.imagen)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Mini imagen
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF1F5F9)),
                contentAlignment = Alignment.Center
            ) {
                if (imageUrl != null) {
                    SubcomposeAsyncImage(
                        model = imageUrl,
                        contentDescription = producto.nombre,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        Icons.Default.Inventory,
                        null,
                        Modifier.size(24.dp),
                        tint = Color(0xFFCBD5E1)
                    )
                }
            }

            // Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    producto.nombre,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color(0xFF1E293B),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (producto.codigo != null) {
                    Text(
                        "Código: ${producto.codigo}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF94A3B8)
                    )
                }
            }

            // Precio
            Text(
                formatCop(producto.precioVenta),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                ),
                color = Color(0xFF667EEA)
            )
        }
    }
}

@Composable
private fun TipCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(
            modifier = Modifier
                .width(130.dp)
                .padding(vertical = 24.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(Color(0xFFF0F4FF), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = text,
                    modifier = Modifier.size(26.dp),
                    tint = Color(0xFF667EEA)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color(0xFF475569),
                textAlign = TextAlign.Center
            )
        }
    }
}
