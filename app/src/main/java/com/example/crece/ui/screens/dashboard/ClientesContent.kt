package com.example.crece.ui.screens.dashboard

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crece.data.models.Cliente
import com.example.crece.data.repository.ClientesRepository
import com.example.crece.ui.auth.AuthViewModel
import com.example.crece.ui.components.LottieLoading
import com.example.crece.ui.components.StaggeredAnimatedItem
import com.example.crece.ui.components.bounceClick
import com.example.crece.ui.components.floatIn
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
private val AccentBlue = Color(0xFF667EEA)
private val AccentGreen = Color(0xFF10B981)

private val avatarColors = listOf(
    Color(0xFF667EEA), Color(0xFF10B981), Color(0xFFF59E0B),
    Color(0xFFEF4444), Color(0xFF8B5CF6), Color(0xFF06B6D4), Color(0xFFEC4899)
)

@Composable
fun ClientesContent(authViewModel: AuthViewModel) {
    val orgId = authViewModel.state.value.orgId
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var clientes by remember { mutableStateOf<List<Cliente>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var busqueda by remember { mutableStateOf("") }
    var showAgregarCliente by remember { mutableStateOf(false) }
    var clienteEditando by remember { mutableStateOf<Cliente?>(null) }
    var clienteEliminando by remember { mutableStateOf<Cliente?>(null) }

    fun load() {
        if (orgId == null) return
        scope.launch {
            loading = true
            val result = withContext(Dispatchers.IO) { ClientesRepository.fetchClientes(orgId) }
            if (result.isSuccess) {
                clientes = result.getOrNull() ?: emptyList()
            } else {
                Toast.makeText(context, "Error al cargar clientes", Toast.LENGTH_SHORT).show()
            }
            loading = false
        }
    }

    LaunchedEffect(orgId) {
        if (orgId == null) { loading = false; return@LaunchedEffect }
        load()
    }

    val clientesFiltrados = remember(clientes, busqueda) {
        if (busqueda.isBlank()) clientes
        else {
            val q = busqueda.lowercase()
            clientes.filter { c ->
                c.nombre.lowercase().contains(q) ||
                c.documento?.lowercase()?.contains(q) == true ||
                c.telefono?.lowercase()?.contains(q) == true ||
                c.email?.lowercase()?.contains(q) == true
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
        ClientesGradientHeader(
            totalClientes = clientes.size,
            onRefresh = { load() },
            onNuevo = {
                clienteEditando = null
                showAgregarCliente = true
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
            clientes.isEmpty() && busqueda.isBlank() -> {
                StaggeredAnimatedItem(index = 0) {
                    EmptyClientesCard(onCrear = { showAgregarCliente = true })
                }
            }
            else -> {
                // ── Search Bar ──
                StaggeredAnimatedItem(index = 0) {
                    ClientesSearchBar(
                        value = busqueda,
                        onValueChange = { busqueda = it }
                    )
                }

                // ── Metrics ──
                StaggeredAnimatedItem(index = 1) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ClienteMetricCard(
                            label = "Total Clientes",
                            value = clientes.size.toString(),
                            color = AccentBlue,
                            modifier = Modifier.weight(1f)
                        )
                        val conTel = clientes.count { !it.telefono.isNullOrBlank() }
                        ClienteMetricCard(
                            label = "Con Teléfono",
                            value = conTel.toString(),
                            color = AccentGreen,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // ── Empty Search ──
                if (clientesFiltrados.isEmpty()) {
                    StaggeredAnimatedItem(index = 2) {
                        Card(
                            Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = CardBg),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(
                                Modifier.fillMaxWidth().padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    Icons.Default.Search,
                                    null,
                                    Modifier.size(40.dp),
                                    tint = TextMuted
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "No se encontraron clientes",
                                    fontSize = 15.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                // ── Client List ──
                clientesFiltrados.forEachIndexed { idx, cliente ->
                    StaggeredAnimatedItem(index = idx + 2, delayPerItem = 50) {
                        PremiumClienteCard(
                            cliente = cliente,
                            colorIndex = idx,
                            onEditar = {
                                clienteEditando = cliente
                                showAgregarCliente = true
                            },
                            onEliminar = { clienteEliminando = cliente }
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
            }
        }
    }

    // ── Dialogs ──
    if (showAgregarCliente) {
        AgregarEditarClienteDialog(
            cliente = clienteEditando,
            onDismiss = {
                showAgregarCliente = false
                clienteEditando = null
            },
            onSuccess = {
                load()
                showAgregarCliente = false
                clienteEditando = null
            },
            authViewModel = authViewModel
        )
    }

    clienteEliminando?.let { cliente ->
        AlertDialog(
            onDismissRequest = { clienteEliminando = null },
            title = {
                Text(
                    "Eliminar Cliente",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    "¿Estás seguro de eliminar al cliente \"${cliente.nombre}\"?",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            val result = withContext(Dispatchers.IO) {
                                ClientesRepository.deleteCliente(cliente.id)
                            }
                            if (result.isSuccess) {
                                Toast.makeText(context, "Cliente eliminado", Toast.LENGTH_SHORT).show()
                                load()
                            } else {
                                Toast.makeText(context, "Error al eliminar", Toast.LENGTH_SHORT).show()
                            }
                            clienteEliminando = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFEF4444)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 40.dp, max = 56.dp)
                ) {
                    Text("Eliminar", maxLines = 1)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { clienteEliminando = null },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 40.dp, max = 56.dp)
                ) {
                    Text("Cancelar", maxLines = 1)
                }
            },
            containerColor = CardBg,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

// ── ClientesGradientHeader ──
@Composable
private fun ClientesGradientHeader(
    totalClientes: Int,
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
                            "Clientes",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "$totalClientes clientes registrados",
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
                            "Nuevo Cliente",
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

// ── ClientesSearchBar ──
@Composable
private fun ClientesSearchBar(
    value: String,
    onValueChange: (String) -> Unit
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
}

// ── ClienteMetricCard ──
@Composable
private fun ClienteMetricCard(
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
                    Icons.Default.Person,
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

// ── EmptyClientesCard ──
@Composable
private fun EmptyClientesCard(onCrear: () -> Unit) {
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
                            listOf(
                                GradientStart.copy(alpha = 0.1f),
                                GradientEnd.copy(alpha = 0.1f)
                            )
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Person,
                    null,
                    modifier = Modifier.size(32.dp),
                    tint = GradientStart
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "No hay clientes creados",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Crea tu primer cliente para gestionar tus ventas",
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
                        "Crear Primer Cliente",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

// ── PremiumClienteCard ──
@Composable
private fun PremiumClienteCard(
    cliente: Cliente,
    colorIndex: Int,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    val color = avatarColors[colorIndex % avatarColors.size]

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar gradient
            Box(
                Modifier
                    .size(48.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(color, color.copy(alpha = 0.6f))
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    cliente.nombre.take(1).uppercase(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(Modifier.width(14.dp))

            // Info
            Column(Modifier.weight(1f)) {
                Text(
                    cliente.nombre,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))

                if (!cliente.documento.isNullOrBlank()) {
                    Text(
                        "Doc: ${cliente.documento}",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!cliente.telefono.isNullOrBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Phone,
                                null,
                                Modifier.size(12.dp),
                                tint = AccentGreen
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                cliente.telefono,
                                fontSize = 11.sp,
                                color = TextSecondary,
                                maxLines = 1
                            )
                        }
                    }
                    if (!cliente.email.isNullOrBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Email,
                                null,
                                Modifier.size(12.dp),
                                tint = AccentBlue
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                cliente.email,
                                fontSize = 11.sp,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Actions
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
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
