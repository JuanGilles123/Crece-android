package com.example.crece.ui.screens.dashboard

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.crece.data.models.ProductoInsert
import com.example.crece.data.repository.ProductosRepository
import com.example.crece.util.parseMilesInput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarProductoDialog(
    onDismiss: () -> Unit,
    userId: String,
    orgId: String,
    onProductoAgregado: () -> Unit
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var paso by remember { mutableStateOf(1) }
    var codigo by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var precioCompra by remember { mutableStateOf("") }
    var precioVenta by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }
    var permiteToppings by remember { mutableStateOf(true) }
    var imagenUrl by remember { mutableStateOf("") }
    var imagenUri by remember { mutableStateOf<Uri?>(null) }
    var ingredientes by remember { mutableStateOf("") }
    var alergenos by remember { mutableStateOf("") }
    var calorias by remember { mutableStateOf("") }
    var porcion by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }
    var variaciones by remember { mutableStateOf("") }
    var camposAdicionales by remember { mutableStateOf<Set<String>>(emptySet()) }
    var camposValores by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var saving by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        imagenUri = uri
        imagenUrl = "" // si seleccionó archivo, limpiamos URL
    }

    val tipoInferido = "Alimentación"
    val stepLabels = listOf("Básico + Imagen", "Opciones y variantes", "Adicionales")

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
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    if (paso == 1) onDismiss() else paso--
                }) {
                    Icon(Icons.Default.ArrowBack, null)
                }
                Text(
                    if (paso == 1) "Cancelar" else "Atrás",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text(
                    "Agregar comida / alimento",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Tipo inferido de: $tipoInferido",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    stepLabels.forEachIndexed { idx, label ->
                        val stepNum = idx + 1
                        val isActive = paso == stepNum
                        val isCompleted = paso > stepNum
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    when {
                                        isActive -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                        isCompleted -> Color(0xFF22C55E).copy(alpha = 0.15f)
                                        else -> Color(0xFFF1F5F9)
                                    }
                                )
                                .clickable { paso = stepNum }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        when {
                                            isCompleted -> Color(0xFF22C55E)
                                            isActive -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    if (isCompleted) "✓" else "$stepNum",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                            Spacer(Modifier.size(6.dp))
                            Text(
                                label,
                                style = MaterialTheme.typography.labelSmall,
                                color = when {
                                    isActive -> MaterialTheme.colorScheme.primary
                                    isCompleted -> Color(0xFF22C55E)
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                when (paso) {
                    1 -> {
                        Text("Información Básica e Imagen", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(12.dp))
                        InputField("Código *", codigo, { codigo = it }, "Ej: SKU123")
                        Spacer(Modifier.height(8.dp))
                        InputField("Nombre", nombre, { nombre = it }, "Nombre del producto")
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            InputField("Precio Compra *", precioCompra, { precioCompra = it.filter { c -> c.isDigit() } }, "Ej: 30.000", Modifier.weight(1f))
                            InputField("Precio Venta *", precioVenta, { precioVenta = it.filter { c -> c.isDigit() } }, "Ej: 50.000", Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(8.dp))
                        InputField("Stock *", stock, { stock = it.filter { c -> c.isDigit() || c == '.' } }, "Cantidad en stock")
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = permiteToppings, onCheckedChange = { permiteToppings = it })
                            Text("Permitir agregar toppings/adicionales a este producto", style = MaterialTheme.typography.bodyMedium)
                        }
                        Spacer(Modifier.height(16.dp))
                        Text("Imagen del Producto", style = MaterialTheme.typography.titleSmall)
                        Text("Agrega una imagen (Opcional)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { imagePicker.launch("image/*") },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Upload, null, Modifier.size(18.dp))
                            Spacer(Modifier.size(8.dp))
                            Text(if (imagenUri != null) "Imagen seleccionada" else "Seleccionar imagen")
                        }
                        Spacer(Modifier.height(8.dp))
                        InputField("URL de imagen (Opcional)", imagenUrl, { imagenUrl = it; if (it.isNotBlank()) imagenUri = null }, "https://...")
                        if (imagenUrl.isNotBlank()) {
                            Text("Si pegas una URL, se usará esa imagen sin subir archivo.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    2 -> {
                        Text("Opciones y Variantes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Configura variaciones del cliente y variantes con stock.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(12.dp))
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text("Ingredientes (Opcional)", style = MaterialTheme.typography.labelMedium)
                            Spacer(Modifier.height(4.dp))
                            BasicTextField(
                                value = ingredientes,
                                onValueChange = { ingredientes = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(80.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF1F5F9))
                                    .padding(12.dp),
                                decorationBox = { inner ->
                                    Box {
                                        if (ingredientes.isEmpty()) Text("Lista separada por comas", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                                        inner()
                                    }
                                },
                                textStyle = MaterialTheme.typography.bodyMedium
                            )
                        }
                        InputField("Alérgenos (Opcional)", alergenos, { alergenos = it }, "Ej: Gluten, Lactosa")
                        InputField("Calorías (Opcional)", calorias, { calorias = it.filter { c -> c.isDigit() } }, "Ej: 250")
                        InputField("Porción (Opcional)", porcion, { porcion = it }, "Ej: 1 unidad, 100g")
                        InputField("Categoría (Opcional)", categoria, { categoria = it }, "Ej: Ropa, Electrónica")
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text("Variaciones (Opcional)", style = MaterialTheme.typography.labelMedium)
                            Spacer(Modifier.height(4.dp))
                            BasicTextField(
                                value = variaciones,
                                onValueChange = { variaciones = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(80.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF1F5F9))
                                    .padding(12.dp),
                                decorationBox = { inner ->
                                    Box {
                                        if (variaciones.isEmpty()) Text("Ej: Tamaño: Pequeño, Mediano, Grande", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                                        inner()
                                    }
                                },
                                textStyle = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        Text("Variaciones del Producto", style = MaterialTheme.typography.titleSmall)
                        Text("Vincula variaciones existentes o crea nuevas", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { Toast.makeText(ctx, "Vincular variaciones - Próximamente", Toast.LENGTH_SHORT).show() }) {
                                Text("Vincular Variaciones")
                            }
                            Button(onClick = { Toast.makeText(ctx, "Crear nueva - Próximamente", Toast.LENGTH_SHORT).show() }) {
                                Icon(Icons.Default.Add, null, Modifier.size(16.dp))
                                Spacer(Modifier.size(4.dp))
                                Text("Crear Nueva")
                            }
                        }
                        Text("No hay variaciones configuradas", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    3 -> {
                        Text("Campos Adicionales", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Agrega información extra si lo necesitas", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(12.dp))
                        camposAdicionales.forEach { fieldId ->
                            val label = when (fieldId) {
                                "peso" -> "Peso"
                                "unidad_peso" -> "Unidad de Peso"
                                "dimensiones" -> "Dimensiones (L x A x H)"
                                "marca" -> "Marca"
                                "modelo" -> "Modelo"
                                "color" -> "Color"
                                "talla" -> "Talla"
                                "material" -> "Material"
                                "duracion" -> "Duración del Servicio"
                                "descripcion" -> "Descripción"
                                else -> fieldId
                            }
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                InputField(label, camposValores[fieldId] ?: "", { camposValores = camposValores + (fieldId to it) }, "Opcional", Modifier.weight(1f))
                                IconButton(onClick = { camposAdicionales = camposAdicionales - fieldId; camposValores = camposValores - fieldId }) {
                                    Icon(Icons.Default.Close, "Quitar")
                                }
                            }
                        }
                        Text("Agregar campos adicionales", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(8.dp))
                        val todos = listOf("peso", "unidad_peso", "dimensiones", "marca", "modelo", "color", "talla", "material", "duracion", "descripcion")
                        val disponibles = todos.filter { it !in camposAdicionales }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            disponibles.take(3).forEach { fid ->
                                val lbl = when (fid) {
                                    "peso" -> "Peso"
                                    "unidad_peso" -> "Unidad"
                                    "dimensiones" -> "Dimensiones"
                                    "marca" -> "Marca"
                                    "modelo" -> "Modelo"
                                    "color" -> "Color"
                                    "talla" -> "Talla"
                                    "material" -> "Material"
                                    "duracion" -> "Duración"
                                    "descripcion" -> "Descripción"
                                    else -> fid
                                }
                                OutlinedButton(onClick = { camposAdicionales = camposAdicionales + fid }) {
                                    Icon(Icons.Default.Add, null, Modifier.size(14.dp))
                                    Spacer(Modifier.size(4.dp))
                                    Text(lbl, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        if (disponibles.size > 3) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                disponibles.drop(3).take(3).forEach { fid ->
                                    val lbl = when (fid) { "peso" -> "Peso" "unidad_peso" -> "Unidad" "dimensiones" -> "Dimensiones" "marca" -> "Marca" "modelo" -> "Modelo" "color" -> "Color" "talla" -> "Talla" "material" -> "Material" "duracion" -> "Duración" "descripcion" -> "Descripción" else -> fid }
                                    OutlinedButton(onClick = { camposAdicionales = camposAdicionales + fid }) {
                                        Icon(Icons.Default.Add, null, Modifier.size(14.dp))
                                        Spacer(Modifier.size(4.dp))
                                        Text(lbl, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
                HorizontalDivider()
                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancelar")
                    }
                    if (paso < 3) {
                        Button(
                            onClick = {
                                when (paso) {
                                    1 -> {
                                        if (codigo.isBlank() || nombre.isBlank() || precioVenta.isBlank() || precioCompra.isBlank() || stock.isBlank()) {
                                            Toast.makeText(ctx, "Completa todos los campos requeridos", Toast.LENGTH_SHORT).show()
                                        } else paso = 2
                                    }
                                    2 -> paso = 3
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Siguiente →")
                        }
                    } else {
                        Button(
                            onClick = {
                                if (codigo.isBlank() || nombre.isBlank() || precioVenta.isBlank()) {
                                    Toast.makeText(ctx, "Completa código, nombre y precio de venta", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                saving = true
                                scope.launch {
                                    try {
                                        var imagenPath: String? = null
                                        if (imagenUri != null) {
                                            try {
                                                ctx.contentResolver.openInputStream(imagenUri!!)?.use { stream ->
                                                    val bytes = stream.readBytes()
                                                    imagenPath = withContext(Dispatchers.IO) {
                                                        ProductosRepository.uploadProductImage(orgId, bytes)
                                                    }
                                                }
                                                if (imagenPath == null && imagenUri != null) {
                                                    withContext(Dispatchers.Main) {
                                                        Toast.makeText(ctx, "No se pudo subir imagen, continuando sin ella", Toast.LENGTH_LONG).show()
                                                    }
                                                }
                                            } catch (e: Exception) {
                                                withContext(Dispatchers.Main) {
                                                    Toast.makeText(ctx, "Imagen: ${e.message}. Continuando sin imagen.", Toast.LENGTH_LONG).show()
                                                }
                                            }
                                        } else if (imagenUrl.isNotBlank()) {
                                            imagenPath = imagenUrl.trim()
                                        }
                                        val data = ProductoInsert(
                                            userId = userId,
                                            organizationId = orgId,
                                            codigo = codigo.trim(),
                                            nombre = nombre.trim(),
                                            precioVenta = parseMilesInput(precioVenta),
                                            precioCompra = parseMilesInput(precioCompra),
                                            stock = stock.trim().toDoubleOrNull() ?: 0.0,
                                            imagen = imagenPath,
                                            tipo = "comida"
                                        )
                                        val result = ProductosRepository.insertProducto(data)
                                        withContext(Dispatchers.Main) {
                                            if (result.isSuccess) {
                                                Toast.makeText(ctx, "¡Producto agregado!", Toast.LENGTH_SHORT).show()
                                                onProductoAgregado()
                                                onDismiss()
                                            } else {
                                                val msg = result.exceptionOrNull()?.message ?: "Error al guardar"
                                                Toast.makeText(ctx, "Error: $msg", Toast.LENGTH_LONG).show()
                                            }
                                        }
                                    } catch (e: Exception) {
                                        withContext(Dispatchers.Main) {
                                            Toast.makeText(ctx, "Error: ${e.message ?: "Desconocido"}", Toast.LENGTH_LONG).show()
                                        }
                                    } finally {
                                        saving = false
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            enabled = !saving
                        ) {
                            if (saving) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White)
                            else Text("Agregar Producto")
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
    Column(modifier = modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Spacer(Modifier.height(4.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFF1F5F9))
                .padding(12.dp),
            singleLine = label != "Ingredientes (Opcional)" && label != "Variaciones (Opcional)" && label != "Descripción",
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty()) {
                        Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                    }
                    inner()
                }
            },
            textStyle = MaterialTheme.typography.bodyMedium
        )
    }
}
