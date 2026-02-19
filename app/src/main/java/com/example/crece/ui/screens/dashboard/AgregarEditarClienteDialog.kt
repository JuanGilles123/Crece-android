package com.example.crece.ui.screens.dashboard

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.crece.data.models.Cliente
import com.example.crece.data.models.ClienteInsert
import com.example.crece.data.models.ClienteUpdate
import com.example.crece.data.repository.ClientesRepository
import com.example.crece.ui.auth.AuthViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarEditarClienteDialog(
    cliente: Cliente?,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit,
    authViewModel: AuthViewModel? = null
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val orgId = authViewModel?.state?.value?.orgId

    val isEditing = cliente != null

    var nombre by remember(cliente) { mutableStateOf(cliente?.nombre ?: "") }
    var documento by remember(cliente) { mutableStateOf(cliente?.documento ?: "") }
    var telefono by remember(cliente) { mutableStateOf(cliente?.telefono ?: "") }
    var email by remember(cliente) { mutableStateOf(cliente?.email ?: "") }
    var direccion by remember(cliente) { mutableStateOf(cliente?.direccion ?: "") }
    var notas by remember(cliente) { mutableStateOf(cliente?.notas ?: "") }
    var saving by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        if (isEditing) "Editar Cliente" else "Nuevo Cliente",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .size(32.dp, 3.dp)
                            .background(
                                androidx.compose.ui.graphics.Brush.horizontalGradient(
                                    listOf(Color(0xFF667EEA), Color(0xFF764BA2))
                                ),
                                RoundedCornerShape(2.dp)
                            )
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color(0xFF64748B))
                }
            }

            Spacer(Modifier.height(24.dp))

            // Nombre *
            InputField(
                label = "Nombre *",
                value = nombre,
                onValueChange = { nombre = it },
                placeholder = "Nombre completo"
            )
            Spacer(Modifier.height(16.dp))

            // Documento
            InputField(
                label = "Documento",
                value = documento,
                onValueChange = { documento = it },
                placeholder = "Cédula, NIT, etc."
            )
            Spacer(Modifier.height(16.dp))

            // Teléfono y Email en la misma fila
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InputField(
                    label = "Teléfono",
                    value = telefono,
                    onValueChange = { telefono = it },
                    placeholder = "Teléfono de contacto",
                    modifier = Modifier.weight(1f)
                )
                InputField(
                    label = "Email",
                    value = email,
                    onValueChange = { email = it },
                    placeholder = "correo@ejemplo.com",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(16.dp))

            // Dirección (multilinea)
            MultilineInputField(
                label = "Dirección",
                value = direccion,
                onValueChange = { direccion = it },
                placeholder = "Dirección"
            )
            Spacer(Modifier.height(16.dp))

            // Notas (multilinea)
            MultilineInputField(
                label = "Notas",
                value = notas,
                onValueChange = { notas = it },
                placeholder = "Notas adicionales sobre el cliente"
            )
            Spacer(Modifier.height(24.dp))

            // Botones
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp, max = 56.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cancelar", maxLines = 1, color = Color(0xFF64748B))
                }
                Button(
                    onClick = {
                        if (nombre.isBlank()) {
                            Toast.makeText(ctx, "El nombre es requerido", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (orgId == null) {
                            Toast.makeText(ctx, "Error: organización no encontrada", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        scope.launch {
                            saving = true
                            val result = withContext(Dispatchers.IO) {
                                if (isEditing) {
                                    ClientesRepository.updateCliente(
                                        cliente!!.id,
                                        ClienteUpdate(
                                            nombre = nombre.trim(),
                                            documento = documento.takeIf { it.isNotBlank() },
                                            telefono = telefono.takeIf { it.isNotBlank() },
                                            email = email.takeIf { it.isNotBlank() },
                                            direccion = direccion.takeIf { it.isNotBlank() },
                                            notas = notas.takeIf { it.isNotBlank() }
                                        )
                                    )
                                } else {
                                    ClientesRepository.insertCliente(
                                        ClienteInsert(
                                            organizationId = orgId,
                                            nombre = nombre.trim(),
                                            documento = documento.takeIf { it.isNotBlank() },
                                            telefono = telefono.takeIf { it.isNotBlank() },
                                            email = email.takeIf { it.isNotBlank() },
                                            direccion = direccion.takeIf { it.isNotBlank() },
                                            notas = notas.takeIf { it.isNotBlank() }
                                        )
                                    )
                                }
                            }
                            saving = false
                            if (result.isSuccess) {
                                Toast.makeText(
                                    ctx,
                                    if (isEditing) "Cliente actualizado" else "Cliente creado",
                                    Toast.LENGTH_SHORT
                                ).show()
                                onSuccess()
                            } else {
                                Toast.makeText(ctx, "Error al guardar", Toast.LENGTH_SHORT).show()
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
                    Text(if (saving) "Guardando..." else if (isEditing) "Actualizar" else "Crear Cliente")
                }
            }

            Spacer(Modifier.height(16.dp))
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
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF64748B)
        )
        Spacer(Modifier.height(8.dp))
        TextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = Color(0xFF94A3B8)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedIndicatorColor = Color(0xFF667EEA),
                unfocusedIndicatorColor = Color(0xFFE2E8F0)
            ),
            shape = RoundedCornerShape(12.dp)
        )
    }
}

@Composable
private fun MultilineInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF64748B)
        )
        Spacer(Modifier.height(8.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .background(
                    Color.White,
                    RoundedCornerShape(12.dp)
                )
                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                .padding(14.dp),
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF1E293B)),
            maxLines = 4
        ) { field ->
            Box {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF94A3B8),
                        modifier = Modifier.padding(0.dp)
                    )
                }
                field()
            }
        }
    }
}
