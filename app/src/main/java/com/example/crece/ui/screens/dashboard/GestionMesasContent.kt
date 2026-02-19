package com.example.crece.ui.screens.dashboard

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import com.example.crece.ui.components.LottieLoading
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.window.Dialog
import com.example.crece.data.models.Mesa
import com.example.crece.data.models.MesaInsert
import com.example.crece.data.repository.PedidosRepository
import com.example.crece.ui.auth.AuthViewModel
import com.example.crece.ui.components.StaggeredAnimatedItem
import com.example.crece.ui.components.bounceClick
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

private data class EstadoInfo(val label: String, val color: Color, val bgColor: Color, val icon: ImageVector)

private val estados = mapOf(
    "disponible" to EstadoInfo("Disponible", Color(0xFF16A34A), Color(0xFFDCFCE7), Icons.Default.Check),
    "ocupada" to EstadoInfo("Ocupada", Color(0xFFDC2626), Color(0xFFFEE2E2), Icons.Default.Person),
    "reservada" to EstadoInfo("Reservada", Color(0xFF7C3AED), Color(0xFFEDE9FE), Icons.Default.Restaurant),
    "mantenimiento" to EstadoInfo("Mantenimiento", Color(0xFFF97316), Color(0xFFFFF7ED), Icons.Default.Build)
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GestionMesasContent(authViewModel: AuthViewModel) {
    val orgId = authViewModel.state.value.orgId
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var mesas by remember { mutableStateOf<List<Mesa>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var showDialog by remember { mutableStateOf(false) }
    var mesaEditando by remember { mutableStateOf<Mesa?>(null) }

    LaunchedEffect(orgId) {
        if (orgId == null) return@LaunchedEffect
        loading = true
        mesas = withContext(Dispatchers.IO) { PedidosRepository.fetchMesas(orgId) }
        loading = false
    }

    fun refreshMesas() {
        scope.launch {
            loading = true
            mesas = withContext(Dispatchers.IO) { PedidosRepository.fetchMesas(orgId!!) }
            loading = false
        }
    }

    val conteos = remember(mesas) {
        mapOf(
            "disponible" to mesas.count { it.estado == "disponible" },
            "ocupada" to mesas.count { it.estado == "ocupada" },
            "reservada" to mesas.count { it.estado == "reservada" },
            "mantenimiento" to mesas.count { it.estado == "mantenimiento" }
        )
    }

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
                            "Gestión de Mesas",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 22.sp),
                            color = Color.White
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${mesas.size} mesas configuradas",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                            .bounceClick(onClick = {
                                mesaEditando = null
                                showDialog = true
                            })
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Add, null, Modifier.size(16.dp), tint = Color.White)
                            Text("Nueva", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = Color.White)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── Estado Legend + Counters ──
        StaggeredAnimatedItem(index = 0) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Estado de Mesas",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        estados.forEach { (key, info) ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(info.bgColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "${conteos[key] ?: 0}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = info.color
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    info.label,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── Mesa Grid ──
        if (loading) {
            Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                LottieLoading(size = 80.dp)
            }
        } else if (mesas.isEmpty()) {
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
                        Icon(Icons.Default.LocationOn, null, Modifier.size(56.dp), tint = TextMuted)
                        Spacer(Modifier.height(12.dp))
                        Text("Sin mesas configuradas", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = TextPrimary)
                        Text("Toca \"Nueva\" para agregar una mesa", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(mesas) { mesa ->
                    PremiumMesaMapaCard(
                        mesa = mesa,
                        onClick = {
                            mesaEditando = mesa
                            showDialog = true
                        },
                        onDelete = {
                            scope.launch {
                                try {
                                    withContext(Dispatchers.IO) { PedidosRepository.deleteMesa(mesa.id) }
                                    Toast.makeText(context, "Mesa eliminada", Toast.LENGTH_SHORT).show()
                                    refreshMesas()
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    // ── Dialog ──
    if (showDialog) {
        NuevaMesaDialogPremium(
            mesa = mesaEditando,
            onDismiss = { showDialog = false },
            onSave = { mesaInsert ->
                scope.launch {
                    try {
                        if (mesaEditando != null) {
                            withContext(Dispatchers.IO) {
                                PedidosRepository.updateMesa(
                                    mesaId = mesaEditando!!.id,
                                    numero = mesaInsert.numero,
                                    capacidad = mesaInsert.capacidad,
                                    estado = mesaInsert.estado,
                                    tipoElemento = mesaInsert.tipoElemento,
                                    formaMesa = mesaInsert.formaMesa
                                )
                            }
                            Toast.makeText(context, "Mesa actualizada", Toast.LENGTH_SHORT).show()
                        } else {
                            withContext(Dispatchers.IO) { PedidosRepository.insertMesa(mesaInsert) }
                            Toast.makeText(context, "Mesa creada", Toast.LENGTH_SHORT).show()
                        }
                        showDialog = false
                        refreshMesas()
                    } catch (e: Exception) {
                        Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            organizationId = orgId ?: ""
        )
    }
}

// ─── Premium Mesa Card ──────────────────────────────────────────

@Composable
private fun PremiumMesaMapaCard(
    mesa: Mesa,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val estadoInfo = estados[mesa.estado] ?: estados["disponible"]!!

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Status indicator bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(estadoInfo.color)
                )
                Spacer(Modifier.height(10.dp))

                // Mesa number — extract digits or show full text
                val displayNum = mesa.numero.filter { it.isDigit() }.ifEmpty { mesa.numero }
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(estadoInfo.bgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        displayNum,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = if (displayNum.length <= 2) 22.sp else 14.sp
                        ),
                        color = estadoInfo.color,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(8.dp))

                // Tipo
                val tipoLabel = when (mesa.tipoElemento) {
                    "mesa" -> "Mesa"
                    "barra" -> "Barra"
                    "terraza" -> "Terraza"
                    "privado" -> "Privado"
                    else -> "Mesa"
                }
                Text(
                    tipoLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )

                // Capacity
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.Person, null, Modifier.size(12.dp), tint = TextMuted)
                    Text(
                        "${mesa.capacidad}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = TextSecondary
                    )
                }

                Spacer(Modifier.height(6.dp))

                // Estado pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(estadoInfo.bgColor)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        estadoInfo.label,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp, fontWeight = FontWeight.SemiBold),
                        color = estadoInfo.color
                    )
                }
            }

            // Delete button
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(28.dp)
                    .padding(4.dp)
            ) {
                Icon(Icons.Default.Close, null, Modifier.size(14.dp), tint = TextMuted)
            }
        }
    }
}

// ─── Nueva Mesa Dialog Premium ──────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NuevaMesaDialogPremium(
    mesa: Mesa?,
    onDismiss: () -> Unit,
    onSave: (MesaInsert) -> Unit,
    organizationId: String
) {
    var numero by remember { mutableStateOf(mesa?.numero?.toString() ?: "") }
    var capacidad by remember { mutableStateOf(mesa?.capacidad?.toString() ?: "4") }
    var tipoElemento by remember { mutableStateOf(mesa?.tipoElemento ?: "mesa") }
    var formaMesa by remember { mutableStateOf(mesa?.formaMesa ?: "cuadrada") }
    var estado by remember { mutableStateOf(mesa?.estado ?: "disponible") }
    var expandedEstado by remember { mutableStateOf(false) }

    val tipoOpciones = listOf("mesa", "barra", "terraza", "privado")
    val formaOpciones = listOf("cuadrada", "redonda", "rectangular")
    val estadoOpciones = listOf("disponible", "ocupada", "reservada", "mantenimiento")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = BgColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.linearGradient(listOf(GradientStart, GradientEnd))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (mesa != null) Icons.Default.Edit else Icons.Default.Add,
                                null,
                                Modifier.size(22.dp),
                                tint = Color.White
                            )
                        }
                        Text(
                            if (mesa != null) "Editar Mesa" else "Nueva Mesa",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444).copy(alpha = 0.1f))
                    ) {
                        Icon(Icons.Default.Close, null, Modifier.size(16.dp), tint = Color(0xFFEF4444))
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Numero
                Text("Número de Mesa", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = TextSecondary)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = numero,
                    onValueChange = { numero = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Ej: 1, 2, 3...", color = TextMuted) },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GradientStart,
                        unfocusedBorderColor = BorderColor,
                        cursorColor = GradientStart
                    )
                )

                Spacer(Modifier.height(16.dp))

                // Capacidad
                Text("Capacidad (personas)", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = TextSecondary)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = capacidad,
                    onValueChange = { capacidad = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Ej: 4", color = TextMuted) },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GradientStart,
                        unfocusedBorderColor = BorderColor,
                        cursorColor = GradientStart
                    )
                )

                Spacer(Modifier.height(16.dp))

                // Tipo Elemento
                Text("Tipo de Elemento", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = TextSecondary)
                Spacer(Modifier.height(8.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    tipoOpciones.forEachIndexed { idx, tipo ->
                        SegmentedButton(
                            selected = tipoElemento == tipo,
                            onClick = { tipoElemento = tipo },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = tipoOpciones.size),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = GradientStart,
                                activeContentColor = Color.White,
                                inactiveContainerColor = CardBg,
                                inactiveContentColor = TextSecondary
                            )
                        ) {
                            Text(
                                tipo.replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Forma
                Text("Forma de Mesa", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = TextSecondary)
                Spacer(Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        formaOpciones.forEach { forma ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.bounceClick(onClick = { formaMesa = forma })
                            ) {
                                RadioButton(
                                    selected = formaMesa == forma,
                                    onClick = { formaMesa = forma },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = GradientStart,
                                        unselectedColor = TextMuted
                                    )
                                )
                                Text(
                                    forma.replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = if (formaMesa == forma) TextPrimary else TextSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Estado
                Text("Estado", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = TextSecondary)
                Spacer(Modifier.height(6.dp))
                ExposedDropdownMenuBox(
                    expanded = expandedEstado,
                    onExpandedChange = { expandedEstado = !expandedEstado }
                ) {
                    val estadoInfo = estados[estado]
                    OutlinedTextField(
                        value = estadoInfo?.label ?: estado,
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedEstado) },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GradientStart,
                            unfocusedBorderColor = BorderColor
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = expandedEstado,
                        onDismissRequest = { expandedEstado = false }
                    ) {
                        estadoOpciones.forEach { opt ->
                            val info = estados[opt]!!
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(info.color)
                                        )
                                        Text(info.label, style = MaterialTheme.typography.bodyMedium)
                                    }
                                },
                                onClick = {
                                    estado = opt
                                    expandedEstado = false
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BorderColor)
                    ) {
                        Text("Cancelar", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = TextSecondary)
                    }
                    Button(
                        onClick = {
                            if (numero.isBlank()) return@Button
                            val c = capacidad.toIntOrNull() ?: return@Button
                            onSave(
                                MesaInsert(
                                    organizationId = organizationId,
                                    numero = numero,
                                    capacidad = c,
                                    estado = estado,
                                    activa = true,
                                    tipoElemento = tipoElemento,
                                    formaMesa = formaMesa
                                )
                            )
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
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
                            Text(
                                if (mesa != null) "Actualizar" else "Crear Mesa",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
