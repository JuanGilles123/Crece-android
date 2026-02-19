package com.example.crece.ui.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.fragment.app.FragmentActivity
import com.example.crece.ui.auth.AuthViewModel
import com.example.crece.ui.theme.CreceAnimations
import com.example.crece.ui.theme.White
import com.example.crece.ui.theme.White90
import com.example.crece.ui.components.entranceBounce
import com.example.crece.ui.components.floatIn
import com.example.crece.ui.components.bounceClick
import com.example.crece.util.BiometricCredentialManager
import com.example.crece.util.BiometricHelper

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToRegistro: () -> Unit,
    onNavigateToRecuperar: () -> Unit,
    onNavigateToEmpleados: () -> Unit = {},
    onLoginSuccess: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var loading by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val authState by authViewModel.state.collectAsState()

    val context = LocalContext.current
    val canUseBiometric = remember { BiometricHelper.canUseBiometricLogin(context) }
    val savedEmail = remember { BiometricCredentialManager.getSavedEmail(context) }

    LaunchedEffect(Unit) {
        authViewModel.clearError()
    }
    LaunchedEffect(authState.authError) {
        authState.authError?.let { error = it }
    }

    // Lanzar biometría automáticamente si hay credenciales guardadas
    val activity = context as? FragmentActivity
    var biometricTriggered by remember { mutableStateOf(false) }
    LaunchedEffect(canUseBiometric) {
        if (canUseBiometric && !biometricTriggered && activity != null) {
            biometricTriggered = true
            BiometricHelper.authenticate(
                activity = activity,
                onSuccess = {
                    loading = true
                    authViewModel.signInWithSavedCredentials(
                        context = context,
                        onSuccess = {
                            loading = false
                            authViewModel.saveCredentialsForBiometric(context)
                            onLoginSuccess()
                        },
                        onError = { msg ->
                            loading = false
                            error = msg
                        }
                    )
                },
                onError = { /* usuario puede usar contraseña */ },
                onCancel = { /* usuario puede usar contraseña */ }
            )
        }
    }

    val gradient = Brush.linearGradient(listOf(Color(0xFF667EEA), Color(0xFF764BA2)))

    Box(modifier = Modifier.fillMaxSize().background(gradient)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(56.dp))
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(tween(CreceAnimations.DURATION_NORMAL)) +
                    slideInVertically(
                        initialOffsetY = { it / 6 },
                        animationSpec = tween(CreceAnimations.DURATION_NORMAL)
                    )
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Crece+",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = White,
                        modifier = Modifier.entranceBounce(initialScale = 0.3f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Iniciar sesión",
                        style = MaterialTheme.typography.titleLarge,
                        color = White90
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(
                    animationSpec = tween(CreceAnimations.DURATION_NORMAL, delayMillis = 100)
                ) + slideInVertically(
                    initialOffsetY = { it / 4 },
                    animationSpec = tween(CreceAnimations.DURATION_NORMAL, delayMillis = 100)
                )
            ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .floatIn(delayMs = 150, offsetY = 50f, durationMs = 450),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; error = null; authViewModel.clearError() },
                        label = { Text("Correo electrónico") },
                        leadingIcon = { Icon(Icons.Default.Email, null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF667EEA),
                            unfocusedBorderColor = Color(0xFFE2E8F0),
                            focusedLabelColor = Color(0xFF667EEA),
                            cursorColor = Color(0xFF667EEA),
                            focusedLeadingIconColor = Color(0xFF667EEA)
                        )
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; error = null; authViewModel.clearError() },
                        label = { Text("Contraseña") },
                        leadingIcon = { Icon(Icons.Default.Lock, null) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF667EEA),
                            unfocusedBorderColor = Color(0xFFE2E8F0),
                            focusedLabelColor = Color(0xFF667EEA),
                            cursorColor = Color(0xFF667EEA),
                            focusedLeadingIconColor = Color(0xFF667EEA)
                        )
                    )
                    TextButton(
                        onClick = onNavigateToRecuperar,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("¿Olvidaste tu contraseña?", color = Color(0xFF667EEA))
                    }
                    val err = error ?: authState.authError
                    if (err != null) {
                        Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    Button(
                        onClick = {
                            if (email.isBlank() || password.isBlank()) return@Button
                            loading = true
                            error = null
                            authViewModel.clearError()
                            authViewModel.signIn(
                                email = email.trim(),
                                password = password,
                                onSuccess = {
                                    loading = false
                                    authViewModel.saveCredentialsForBiometric(context)
                                    onLoginSuccess()
                                },
                                onError = { loading = false }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp, max = 64.dp),
                        enabled = !loading,
                        shape = RoundedCornerShape(14.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFF667EEA))
                    ) {
                        Text(
                            if (loading) "Iniciando sesión..." else "Iniciar sesión",
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }

                    // Botón de login biométrico
                    if (canUseBiometric && activity != null) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                HorizontalDivider(
                                    modifier = Modifier.weight(1f),
                                    color = Color(0xFFE2E8F0)
                                )
                                Text(
                                    "o",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF94A3B8)
                                )
                                HorizontalDivider(
                                    modifier = Modifier.weight(1f),
                                    color = Color(0xFFE2E8F0)
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = {
                                    BiometricHelper.authenticate(
                                        activity = activity,
                                        onSuccess = {
                                            loading = true
                                            authViewModel.signInWithSavedCredentials(
                                                context = context,
                                                onSuccess = {
                                                    loading = false
                                                    authViewModel.saveCredentialsForBiometric(context)
                                                    onLoginSuccess()
                                                },
                                                onError = { msg ->
                                                    loading = false
                                                    error = msg
                                                }
                                            )
                                        },
                                        onError = { msg -> error = msg },
                                        onCancel = { }
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp, max = 64.dp),
                                enabled = !loading,
                                shape = RoundedCornerShape(14.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.5.dp,
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF667EEA), Color(0xFF764BA2))
                                    )
                                )
                            ) {
                                Icon(
                                    Icons.Default.Fingerprint,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                    tint = Color(0xFF667EEA)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        "Iniciar con huella",
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF667EEA),
                                        maxLines = 1
                                    )
                                    savedEmail?.let {
                                        Text(
                                            it,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF94A3B8),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }

            AnimatedVisibility(
                visible = true,
                enter = fadeIn(
                    animationSpec = tween(CreceAnimations.DURATION_NORMAL, delayMillis = 200)
                )
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextButton(onClick = onNavigateToRegistro, modifier = Modifier.padding(top = 8.dp)) {
                        Text("¿No tienes cuenta? Regístrate aquí", color = White)
                    }
                    TextButton(
                        onClick = onNavigateToEmpleados,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 2.dp,
                                color = White90.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(vertical = 14.dp, horizontal = 20.dp)
                    ) {
                        Text(
                            text = "¿Eres empleado? Ir al panel de empleados",
                            color = White,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        IconButton(
            onClick = onNavigateBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .zIndex(1f)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = White)
        }
    }
}
