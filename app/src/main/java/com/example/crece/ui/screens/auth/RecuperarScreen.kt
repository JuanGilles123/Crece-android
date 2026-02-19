package com.example.crece.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.crece.ui.theme.PurpleEnd
import com.example.crece.ui.theme.PurpleStart
import com.example.crece.ui.auth.AuthViewModel
import com.example.crece.ui.theme.White
import com.example.crece.ui.theme.White90

@Composable
fun RecuperarScreen(
    authViewModel: AuthViewModel,
    onNavigateBack: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var loading by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var success by rememberSaveable { mutableStateOf(false) }
    val authState by authViewModel.state.collectAsState()

    LaunchedEffect(authState.authError) {
        authState.authError?.let { error = it }
    }

    val gradient = Brush.linearGradient(listOf(Color(0xFF667EEA), Color(0xFF764BA2)))

    Box(modifier = Modifier.fillMaxSize().background(gradient)) {
        IconButton(
            onClick = onNavigateBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = White)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(56.dp))
            Text(
                "Crece+",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = White
            )
            Text(
                "Recuperar contraseña",
                style = MaterialTheme.typography.titleLarge,
                color = White90,
                modifier = Modifier.padding(top = 8.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = MaterialTheme.shapes.large,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (success) {
                        Text(
                            "Revisa tu correo. Te enviamos un enlace para restablecer tu contraseña.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF667EEA)
                        )
                    } else {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it; error = null; authViewModel.clearError() },
                            label = { Text("Correo electrónico") },
                            leadingIcon = { Icon(Icons.Default.Email, null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF667EEA),
                                unfocusedBorderColor = Color(0xFFE2E8F0),
                                focusedLabelColor = Color(0xFF667EEA),
                                cursorColor = Color(0xFF667EEA),
                                focusedLeadingIconColor = Color(0xFF667EEA)
                            ),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)
                        )
                        if (error != null) {
                            Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = {
                                if (email.isBlank()) return@Button
                                loading = true
                                error = null
                                authViewModel.clearError()
                                authViewModel.resetPassword(
                                    email = email.trim(),
                                    onSuccess = { success = true; loading = false },
                                    onError = { loading = false }
                                )
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            enabled = !loading,
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF667EEA)
                            ),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)
                        ) {
                            Text(if (loading) "Enviando..." else "Enviar enlace", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
