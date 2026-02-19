package com.example.crece.ui.screens.dashboard

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.crece.data.models.Topping
import com.example.crece.data.repository.ToppingsRepository
import com.example.crece.ui.auth.AuthViewModel
import com.example.crece.ui.components.LottieLoading
import com.example.crece.ui.components.StaggeredAnimatedItem
import com.example.crece.ui.components.bounceClick
import com.example.crece.ui.components.floatIn
import com.example.crece.util.formatCop
import com.example.crece.util.fetchProductImageUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

@Composable
fun ToppingsContent(authViewModel: AuthViewModel) {
    val orgId = authViewModel.state.value.orgId
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var toppings by remember { mutableStateOf<List<Topping>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var busqueda by remember { mutableStateOf("") }
    var showAgregarTopping by remember { mutableStateOf(false) }
    var toppingEditando by remember { mutableStateOf<Topping?>(null) }
    var toppingEliminando by remember { mutableStateOf<Topping?>(null) }

    fun load() {
        if (orgId == null) return
        scope.launch {
            loading = true
            toppings = withContext(Dispatchers.IO) { ToppingsRepository.fetchToppings(orgId) }
            loading = false
        }
    }

    LaunchedEffect(orgId) {
        if (orgId == null) { loading = false; return@LaunchedEffect }
        load()
    }

    val toppingsFiltrados = remember(toppings, busqueda) {
        if (busqueda.isBlank()) toppings
        else {
            val q = busqueda.lowercase()
            toppings.filter { t ->
                t.nombre.lowercase().contains(q) ||
                (t.categoria?.lowercase()?.contains(q) == true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── Gradient Header ──
        ToppingsGradientHeader(
            totalToppings = toppings.size,
            onRefresh = { load() },
            onNuevo = {
                toppingEditando = null
                showAgregarTopping = true
            }
        )

        when {
            loading -> {
                Box(
                    Modifier.fillMaxWidth().height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LottieLoading(size = 80.dp)
                }
            }
            toppings.isEmpty() -> {
                StaggeredAnimatedItem(index = 0) {
                    EmptyToppingsCard(onCrear = { showAgregarTopping = true })
                }
            }
            else -> {
                // ── Search Bar Premium ──
                StaggeredAnimatedItem(index = 0) {
                    PremiumSearchBar(
                        value = busqueda,
                        onValueChange = { busqueda = it },
                        placeholder = "Buscar por nombre o categoría..."
                    )
                }

                // ── Metrics Row ──
                StaggeredAnimatedItem(index = 1) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ToppingMetricCard(
                            label = "Total Toppings",
                            value = toppings.size.toString(),
                            color = GradientStart,
                            modifier = Modifier.weight(1f)
                        )
                        val conStock = toppings.count { it.stock != null && it.stock > 0 }
                        ToppingMetricCard(
                            label = "Con Stock",
                            value = conStock.toString(),
                            color = AccentGreen,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // ── Grid de Toppings ──
                toppingsFiltrados.chunked(2).forEachIndexed { rowIdx, chunk ->
                    StaggeredAnimatedItem(index = rowIdx + 2, delayPerItem = 60) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            chunk.forEach { topping ->
                                Box(modifier = Modifier.weight(1f)) {
                                    PremiumToppingCard(
                                        topping = topping,
                                        onEditar = {
                                            toppingEditando = topping
                                            showAgregarTopping = true
                                        },
                                        onEliminar = { toppingEliminando = topping }
                                    )
                                }
                            }
                            if (chunk.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
            }
        }
    }

    // ── Dialogs ──
    if (showAgregarTopping && orgId != null) {
        AgregarToppingDialog(
            onDismiss = {
                showAgregarTopping = false
                toppingEditando = null
            },
            orgId = orgId,
            toppingExistente = toppingEditando,
            onGuardado = {
                load()
                showAgregarTopping = false
                toppingEditando = null
            }
        )
    }

    if (toppingEliminando != null) {
        AlertDialog(
            onDismissRequest = { toppingEliminando = null },
            title = {
                Text(
                    "¿Eliminar topping?",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    "Estás a punto de eliminar \"${toppingEliminando?.nombre}\". Esta acción no se puede deshacer.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val t = toppingEliminando ?: return@TextButton
                        scope.launch {
                            val r = withContext(Dispatchers.IO) { ToppingsRepository.deleteTopping(t.id) }
                            if (r.isSuccess) {
                                Toast.makeText(context, "Topping eliminado", Toast.LENGTH_SHORT).show()
                                load()
                            } else {
                                Toast.makeText(context, "Error al eliminar", Toast.LENGTH_SHORT).show()
                            }
                            toppingEliminando = null
                        }
                    }
                ) {
                    Text("Eliminar", color = Color(0xFFEF4444), fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { toppingEliminando = null }) {
                    Text("Cancelar", color = TextSecondary)
                }
            },
            containerColor = CardBg,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

// ── ToppingsGradientHeader ──
@Composable
private fun ToppingsGradientHeader(
    totalToppings: Int,
    onRefresh: () -> Unit,
    onNuevo: () -> Unit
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
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Gestión de Toppings",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "$totalToppings toppings registrados",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 13.sp
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .bounceClick(onClick = onRefresh),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.2f)
                    ) {
                        Box(
                            Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Refresh,
                                "Recargar",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Surface(
                    modifier = Modifier.bounceClick(onClick = onNuevo),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White
                ) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Add,
                            null,
                            tint = GradientStart,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Nuevo Topping",
                            color = GradientStart,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

// ── PremiumSearchBar (reutilizable) ──
@Composable
private fun PremiumSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(32.dp)
                    .background(GradientStart.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Search,
                    null,
                    tint = GradientStart,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                decorationBox = { inner ->
                    Box {
                        if (value.isEmpty()) {
                            Text(
                                placeholder,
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
}

// ── ToppingMetricCard ──
@Composable
private fun ToppingMetricCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Box(
                Modifier
                    .size(32.dp)
                    .background(color.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Restaurant,
                    null,
                    tint = color,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                label,
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
    }
}

// ── EmptyToppingsCard ──
@Composable
private fun EmptyToppingsCard(onCrear: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier
                    .size(64.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(GradientStart.copy(alpha = 0.1f), GradientEnd.copy(alpha = 0.1f))
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Restaurant,
                    null,
                    modifier = Modifier.size(32.dp),
                    tint = GradientStart
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "No hay toppings creados",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Crea tu primer topping para usarlo en las ventas",
                fontSize = 13.sp,
                color = TextSecondary
            )
            Spacer(Modifier.height(20.dp))
            Surface(
                modifier = Modifier.bounceClick(onClick = onCrear),
                shape = RoundedCornerShape(12.dp),
                color = GradientStart
            ) {
                Row(
                    Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Add,
                        null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Crear Primer Topping",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

// ── PremiumToppingCard ──
@Composable
private fun PremiumToppingCard(
    topping: Topping,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    var imageUrl by remember(topping.imagenUrl) { mutableStateOf<String?>(null) }
    LaunchedEffect(topping.imagenUrl) {
        imageUrl = fetchProductImageUrl(topping.imagenUrl)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column {
            // Image area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.2f)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .background(Color(0xFFF1F5F9))
            ) {
                if (imageUrl != null) {
                    SubcomposeAsyncImage(
                        model = imageUrl,
                        contentDescription = topping.nombre,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        loading = {
                            Box(
                                Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                LottieLoading(size = 32.dp)
                            }
                        },
                        error = {
                            ToppingImagePlaceholder()
                        }
                    )
                } else {
                    ToppingImagePlaceholder()
                }

                // Category badge
                topping.categoria?.let { cat ->
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = GradientStart.copy(alpha = 0.9f)
                    ) {
                        Text(
                            cat,
                            modifier = Modifier.padding(
                                horizontal = 8.dp,
                                vertical = 4.dp
                            ),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Content
            Column(Modifier.padding(14.dp)) {
                Text(
                    topping.nombre,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))

                // Price badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AccentGreen.copy(alpha = 0.1f)
                ) {
                    Text(
                        formatCop(topping.precio),
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 4.dp
                        ),
                        color = AccentGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(6.dp))

                // Stock info
                val stockText = if (topping.tipo == "servicio" || topping.stock == null) {
                    "Stock: N/A"
                } else {
                    "Stock: %.0f uds".format(topping.stock)
                }
                val stockColor = when {
                    topping.stock == null -> TextMuted
                    topping.stock <= 0 -> Color(0xFFEF4444)
                    topping.stock < 10 -> AccentOrange
                    else -> TextSecondary
                }
                Text(
                    stockText,
                    fontSize = 11.sp,
                    color = stockColor
                )

                Spacer(Modifier.height(10.dp))

                // Action buttons
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .size(32.dp)
                            .bounceClick(onClick = onEditar),
                        shape = CircleShape,
                        color = GradientStart.copy(alpha = 0.1f)
                    ) {
                        Box(
                            Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Edit,
                                "Editar",
                                modifier = Modifier.size(16.dp),
                                tint = GradientStart
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        modifier = Modifier
                            .size(32.dp)
                            .bounceClick(onClick = onEliminar),
                        shape = CircleShape,
                        color = Color(0xFFEF4444).copy(alpha = 0.1f)
                    ) {
                        Box(
                            Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                "Eliminar",
                                modifier = Modifier.size(16.dp),
                                tint = Color(0xFFEF4444)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToppingImagePlaceholder() {
    Box(
        Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .size(48.dp)
                .background(
                    Brush.linearGradient(
                        listOf(GradientStart.copy(alpha = 0.15f), GradientEnd.copy(alpha = 0.15f))
                    ),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Restaurant,
                null,
                modifier = Modifier.size(24.dp),
                tint = GradientStart.copy(alpha = 0.5f)
            )
        }
    }
}
