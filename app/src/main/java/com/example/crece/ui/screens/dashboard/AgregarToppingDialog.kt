package com.example.crece.ui.screens.dashboard

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.crece.data.models.Topping
import com.example.crece.data.models.ToppingInsert
import com.example.crece.data.models.ToppingUpdate
import com.example.crece.data.repository.ToppingsRepository
import com.example.crece.util.parseMilesInput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val CATEGORIAS = listOf(
    "salsas" to "🌶️ Salsas",
    "adiciones" to "➕ Adiciones",
    "bebidas" to "🥤 Bebidas",
    "quesos" to "🧀 Quesos",
    "carnes" to "🥩 Carnes",
    "vegetales" to "🥬 Vegetales",
    "extras" to "⭐ Extras",
    "general" to "📦 General"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarToppingDialog(
    onDismiss: () -> Unit,
    orgId: String,
    toppingExistente: Topping?,
    onGuardado: () -> Unit
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val isEditing = toppingExistente != null

    var nombre by remember(toppingExistente) { mutableStateOf(toppingExistente?.nombre ?: "") }
    var precio by remember(toppingExistente) { mutableStateOf(toppingExistente?.precio?.toString() ?: "") }
    var precioCompra by remember(toppingExistente) { mutableStateOf(toppingExistente?.precioCompra?.toString() ?: "") }
    var stock by remember(toppingExistente) { mutableStateOf(toppingExistente?.stock?.toInt()?.toString() ?: "") }
    var categoria by remember(toppingExistente) { mutableStateOf(toppingExistente?.categoria ?: "general") }
    var imagenUri by remember(toppingExistente) { mutableStateOf<Uri?>(null) }
    var imagenUrl by remember(toppingExistente) { mutableStateOf(toppingExistente?.imagenUrl ?: "") }
    var categoriaExpandida by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        imagenUri = uri
        imagenUrl = ""
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = Color.White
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        if (isEditing) "Editar Topping" else "Nuevo Topping",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .size(32.dp, 3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                androidx.compose.ui.graphics.Brush.horizontalGradient(
                                    listOf(Color(0xFF667EEA), Color(0xFF764BA2))
                                )
                            )
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color(0xFF64748B))
                }
            }
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Spacer(Modifier.height(8.dp))

                InputField("Nombre del Topping *", nombre, { nombre = it }, "Ej: Queso, Tocino, Lechuga...")
                Spacer(Modifier.height(12.dp))

                InputField("Precio de Venta (COP) *", precio, { precio = it.filter { c -> c.isDigit() } }, "0")
                Spacer(Modifier.height(12.dp))

                Column {
                    InputField("Precio de Compra (COP)", precioCompra, { precioCompra = it.filter { c -> c.isDigit() } }, "0")
                    Text(
                        "Precio al que compras este topping para calcular la ganancia",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Spacer(Modifier.height(12.dp))

                // Categoría dropdown
                ExposedDropdownMenuBox(
                    expanded = categoriaExpandida,
                    onExpandedChange = { categoriaExpandida = it }
                ) {
                    TextField(
                        value = CATEGORIAS.find { it.first == categoria }?.second ?: categoria,
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        label = { Text("Categoría") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoriaExpandida) }
                    )
                    DropdownMenu(
                        expanded = categoriaExpandida,
                        onDismissRequest = { categoriaExpandida = false }
                    ) {
                        CATEGORIAS.forEach { (id, label) ->
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    categoria = id
                                    categoriaExpandida = false
                                }
                            )
                        }
                    }
                }
                Text(
                    "Organiza tus toppings por categorías (salsas, adiciones, etc.)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    modifier = Modifier.padding(top = 4.dp)
                )
                Spacer(Modifier.height(12.dp))

                InputField("Stock Inicial *", stock, { stock = it.filter { c -> c.isDigit() } }, "0")
                Spacer(Modifier.height(16.dp))

                Text("Imagen (Opcional)", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { imagePicker.launch("image/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Upload, null, Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text(if (imagenUri != null) "Imagen seleccionada" else "Subir imagen")
                }
                Spacer(Modifier.height(8.dp))
                InputField("URL de imagen (Opcional)", imagenUrl, { imagenUrl = it; if (it.isNotBlank()) imagenUri = null }, "https://...")

                Spacer(Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancelar", color = Color(0xFF64748B))
                    }
                    Button(
                        onClick = {
                            if (nombre.isBlank()) {
                                Toast.makeText(ctx, "El nombre es requerido", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            val precioNum = parseMilesInput(precio)
                            if (precio.isBlank() || precioNum < 0) {
                                Toast.makeText(ctx, "El precio de venta es requerido", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (!isEditing && stock.isBlank()) {
                                Toast.makeText(ctx, "El stock inicial es requerido", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            saving = true
                            scope.launch {
                                try {
                                    var imagenPath: String? = toppingExistente?.imagenUrl
                                    if (imagenUri != null) {
                                        val bytes = withContext(Dispatchers.IO) {
                                            ctx.contentResolver.openInputStream(imagenUri!!)?.readBytes()
                                        }
                                        if (bytes != null) {
                                            imagenPath = withContext(Dispatchers.IO) {
                                                ToppingsRepository.uploadToppingImage(orgId, bytes)
                                            }
                                        }
                                    } else if (imagenUrl.isNotBlank()) {
                                        imagenPath = imagenUrl
                                    }

                                    val stockNum = if (stock.isBlank()) null else parseMilesInput(stock).coerceAtLeast(0.0)
                                    val precioCompraNum = parseMilesInput(precioCompra)

                                    if (isEditing) {
                                        val r = withContext(Dispatchers.IO) {
                                            ToppingsRepository.updateTopping(
                                                toppingExistente!!.id,
                                                ToppingUpdate(
                                                    nombre = nombre.trim(),
                                                    precio = precioNum,
                                                    precioCompra = precioCompraNum,
                                                    stock = stockNum,
                                                    imagenUrl = imagenPath,
                                                    categoria = categoria
                                                )
                                            )
                                        }
                                        if (r.isSuccess) {
                                            Toast.makeText(ctx, "Topping actualizado", Toast.LENGTH_SHORT).show()
                                            onGuardado()
                                        } else {
                                            Toast.makeText(ctx, "Error al actualizar", Toast.LENGTH_SHORT).show()
                                        }
                                    } else {
                                        val r = withContext(Dispatchers.IO) {
                                            ToppingsRepository.insertTopping(
                                                ToppingInsert(
                                                    organizationId = orgId,
                                                    nombre = nombre.trim(),
                                                    precio = precioNum,
                                                    precioCompra = precioCompraNum,
                                                    stock = stockNum,
                                                    imagenUrl = imagenPath,
                                                    categoria = categoria
                                                )
                                            )
                                        }
                                        if (r.isSuccess) {
                                            Toast.makeText(ctx, "Topping creado", Toast.LENGTH_SHORT).show()
                                            onGuardado()
                                        } else {
                                            Toast.makeText(ctx, "Error al crear: ${r.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(ctx, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                                } finally {
                                    saving = false
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = !saving,
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF667EEA)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (saving) {
                            androidx.compose.material3.CircularProgressIndicator(Modifier.size(20.dp))
                        } else {
                            Text(if (isEditing) "Actualizar" else "Crear")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Color(0xFF64748B))
        Spacer(Modifier.height(6.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 14.dp),
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF1E293B)),
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty()) {
                        Text(
                            placeholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF94A3B8)
                        )
                    }
                    inner()
                }
            }
        )
    }
}
