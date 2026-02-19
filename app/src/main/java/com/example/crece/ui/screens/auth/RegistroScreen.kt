package com.example.crece.ui.screens.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.crece.data.MONEDAS_REGISTRO
import com.example.crece.ui.auth.AuthViewModel
import com.example.crece.ui.theme.CreceAnimations
import com.example.crece.ui.theme.PurpleEnd
import com.example.crece.ui.theme.PurpleStart
import com.example.crece.ui.theme.White
import com.example.crece.ui.theme.White90
import com.example.crece.util.formatearTelefonoCompleto
import com.example.crece.util.getPaisesParaRegistro
import com.example.crece.util.validarTelefono

private const val STEPS_TOTAL = 3

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(
    authViewModel: AuthViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onRegistroSuccess: () -> Unit,
    onNeedsEmailConfirmation: () -> Unit = {}
) {
    var currentStep by rememberSaveable { mutableStateOf(1) }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var phoneRegion by rememberSaveable { mutableStateOf("CO") }
    var phoneNumber by rememberSaveable { mutableStateOf("") }
    var currency by rememberSaveable { mutableStateOf("COP") }
    var acceptTerms by rememberSaveable { mutableStateOf(false) }
    var showTermsModal by rememberSaveable { mutableStateOf(false) }
    var loading by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val authState by authViewModel.state.collectAsState()
    val paises = remember { getPaisesParaRegistro() }

    LaunchedEffect(authState.authError) {
        authState.authError?.let { error = it }
    }

    val gradient = Brush.linearGradient(listOf(Color(0xFF667EEA), Color(0xFF764BA2)))

    if (showTermsModal) {
        TerminosDialog(onDismiss = { showTermsModal = false })
    }

    Box(modifier = Modifier.fillMaxSize().background(gradient)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            Text(
                "Crece+",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                when (currentStep) {
                    1 -> "Correo y contraseña"
                    2 -> "Teléfono y moneda"
                    else -> "Términos"
                },
                style = MaterialTheme.typography.titleMedium,
                color = White90,
                maxLines = 1
            )
            Text(
                when (currentStep) {
                    1 -> "Paso 1 de $STEPS_TOTAL"
                    2 -> "Paso 2 de $STEPS_TOTAL"
                    else -> "Paso $STEPS_TOTAL de $STEPS_TOTAL"
                },
                style = MaterialTheme.typography.bodySmall,
                color = White90.copy(alpha = 0.8f),
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            StepIndicator(currentStep = currentStep, totalSteps = STEPS_TOTAL)

            Spacer(modifier = Modifier.height(24.dp))

            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    val direction = if (targetState > initialState) 1 else -1
                    (slideInHorizontally { it * direction } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it * direction } + fadeOut())
                },
                label = "registro_steps"
            ) { step ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        when (step) {
                            1 -> RegistroPaso1(
                                email = email,
                                onEmailChange = { email = it; error = null; authViewModel.clearError() },
                                password = password,
                                onPasswordChange = { password = it; error = null; authViewModel.clearError() },
                                passwordVisible = passwordVisible,
                                onPasswordVisibleToggle = { passwordVisible = !passwordVisible },
                                onSiguiente = {
                                    val err = validateStep1(email, password)
                                    if (err != null) error = err
                                    else { currentStep = 2; error = null }
                                }
                            )
                            2 -> RegistroPaso2(
                                paises = paises,
                                phoneRegion = phoneRegion,
                                onRegionChange = { phoneRegion = it },
                                phoneNumber = phoneNumber,
                                onPhoneChange = { phoneNumber = it.filter { c -> c.isDigit() } },
                                currency = currency,
                                onCurrencySelect = { currency = it },
                                onErrorClear = { error = null; authViewModel.clearError() },
                                onSiguiente = {
                                    val err = validateStep2(phoneRegion, phoneNumber, currency)
                                    if (err != null) error = err
                                    else { currentStep = 3; error = null }
                                }
                            )
                            else -> RegistroPaso3(
                                acceptTerms = acceptTerms,
                                onAcceptTermsChange = { acceptTerms = it },
                                showTermsModal = { showTermsModal = true },
                                error = error ?: authState.authError,
                                loading = loading,
                                onCrearCuenta = {
                                    error = null
                                    authViewModel.clearError()
                                    val validationError = validateForm(
                                        email, password, phoneRegion, phoneNumber, currency, acceptTerms
                                    )
                                    if (validationError != null) {
                                        error = validationError
                                        return@RegistroPaso3
                                    }
                                    loading = true
                                    authViewModel.signUp(
                                        email = email.trim(),
                                        password = password,
                                        fullName = null,
                                        phone = formatearTelefonoCompleto(phoneRegion, phoneNumber),
                                        currency = currency,
                                        onSuccess = { loading = false; onRegistroSuccess() },
                                        onNeedsEmailConfirmation = { loading = false; onNeedsEmailConfirmation() },
                                        onError = { loading = false }
                                    )
                                }
                            )
                        }

                        if (step < STEPS_TOTAL) {
                            TextButton(
                                onClick = onNavigateToLogin,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                            ) {
                                Text("¿Ya tienes cuenta? ", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Inicia sesión", color = Color(0xFF667EEA), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            if (currentStep == STEPS_TOTAL) {
                Spacer(modifier = Modifier.height(16.dp))
                TextButton(onClick = onNavigateToLogin) {
                    Text("¿Ya tienes cuenta? ", color = White)
                    Text("Inicia sesión aquí", color = White, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        IconButton(
            onClick = {
                if (currentStep > 1) {
                    currentStep--
                    error = null
                } else onNavigateBack()
            },
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .zIndex(1f)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = White)
        }
    }
}

@Composable
private fun RegistroPaso1(
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    passwordVisible: Boolean,
    onPasswordVisibleToggle: () -> Unit,
    onSiguiente: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text("Correo electrónico") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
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
            shape = RoundedCornerShape(14.dp)
        )
        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text("Contraseña (mín. 8 caracteres)") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = onPasswordVisibleToggle) {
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
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF667EEA),
                unfocusedBorderColor = Color(0xFFE2E8F0),
                focusedLabelColor = Color(0xFF667EEA),
                cursorColor = Color(0xFF667EEA),
                focusedLeadingIconColor = Color(0xFF667EEA)
            ),
            shape = RoundedCornerShape(14.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onSiguiente,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF667EEA)),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Siguiente", fontWeight = FontWeight.SemiBold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RegistroPaso2(
    paises: List<Triple<String, String, String>>,
    phoneRegion: String,
    onRegionChange: (String) -> Unit,
    phoneNumber: String,
    onPhoneChange: (String) -> Unit,
    currency: String,
    onCurrencySelect: (String) -> Unit,
    onErrorClear: () -> Unit,
    onSiguiente: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        PhoneInputField(
            paises = paises,
            selectedRegion = phoneRegion,
            onRegionChange = onRegionChange,
            phoneNumber = phoneNumber,
            onPhoneChange = onPhoneChange,
            onErrorClear = onErrorClear
        )
        CurrencyDropdown(
            selected = currency,
            onSelect = onCurrencySelect,
            onErrorClear = onErrorClear
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onSiguiente,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF667EEA)),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Siguiente", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun RegistroPaso3(
    acceptTerms: Boolean,
    onAcceptTermsChange: (Boolean) -> Unit,
    showTermsModal: () -> Unit,
    error: String?,
    loading: Boolean,
    onCrearCuenta: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onAcceptTermsChange(!acceptTerms) },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = acceptTerms,
                onCheckedChange = onAcceptTermsChange
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Acepto los ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "términos y condiciones",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF667EEA),
                    modifier = Modifier.clickable { showTermsModal() }
                )
            }
        }
        if (error != null) {
            Text(
                error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 3
            )
        }
        Button(
            onClick = onCrearCuenta,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            enabled = !loading,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF667EEA)),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                if (loading) "Creando cuenta..." else "Crear cuenta",
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun StepIndicator(currentStep: Int, totalSteps: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(totalSteps) { index ->
            val isActive = index + 1 == currentStep
            val isPast = index + 1 < currentStep
            Box(
                modifier = Modifier
                    .size(if (isActive) 12.dp else 8.dp)
                    .background(
                        color = when {
                            isActive -> White
                            isPast -> White90
                            else -> White.copy(alpha = 0.4f)
                        },
                        shape = CircleShape
                    )
            )
        }
    }
}

private fun validateStep1(email: String, password: String): String? {
    if (!email.matches(Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")))
        return "Por favor ingresa un correo válido."
    if (password.length < 8) return "La contraseña debe tener al menos 8 caracteres."
    if (!password.any { it.isUpperCase() }) return "La contraseña debe tener al menos una letra mayúscula."
    if (!password.any { it.isLowerCase() }) return "La contraseña debe tener al menos una letra minúscula."
    if (!password.any { it.isDigit() }) return "La contraseña debe tener al menos un número."
    return null
}

private fun validateStep2(phoneRegion: String, phoneNumber: String, currency: String): String? {
    val phoneErr = validarTelefono(phoneRegion, phoneNumber)
    if (phoneErr != null) return phoneErr
    if (currency.isBlank()) return "Selecciona una moneda."
    return null
}

private fun validateForm(
    email: String,
    password: String,
    phoneRegion: String,
    phoneNumber: String,
    currency: String,
    acceptTerms: Boolean
): String? {
    if (!email.matches(Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")))
        return "Por favor ingresa un correo válido."
    if (password.length < 8) return "La contraseña debe tener al menos 8 caracteres."
    if (!password.any { it.isUpperCase() }) return "La contraseña debe tener al menos una letra mayúscula."
    if (!password.any { it.isLowerCase() }) return "La contraseña debe tener al menos una letra minúscula."
    if (!password.any { it.isDigit() }) return "La contraseña debe tener al menos un número."
    val phoneErr = validarTelefono(phoneRegion, phoneNumber)
    if (phoneErr != null) return phoneErr
    if (currency.isBlank()) return "Selecciona una moneda."
    if (!acceptTerms) return "Debes aceptar los términos y condiciones para continuar."
    return null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PhoneInputField(
    paises: List<Triple<String, String, String>>,
    selectedRegion: String,
    onRegionChange: (String) -> Unit,
    phoneNumber: String,
    onPhoneChange: (String) -> Unit,
    onErrorClear: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = paises.find { it.first == selectedRegion } ?: paises.firstOrNull()
    val displayText = selected?.let { "${it.second} · ${it.third}" } ?: ""

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {
            OutlinedTextField(
                value = displayText,
                onValueChange = {},
                readOnly = true,
                label = { Text("País") },
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF667EEA),
                    unfocusedBorderColor = Color(0xFFE2E8F0),
                    focusedLabelColor = Color(0xFF667EEA),
                    focusedLeadingIconColor = Color(0xFF667EEA)
                ),
                shape = RoundedCornerShape(14.dp)
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                paises.take(80).forEach { (region, dial, name) ->
                    DropdownMenuItem(
                        text = { Text("$dial $name", maxLines = 1) },
                        onClick = {
                            onRegionChange(region)
                            expanded = false
                            onErrorClear()
                        }
                    )
                }
            }
        }
        OutlinedTextField(
            value = phoneNumber,
            onValueChange = { onPhoneChange(it); onErrorClear() },
            label = { Text("Número de teléfono") },
            placeholder = { Text("3001234567") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF667EEA),
                unfocusedBorderColor = Color(0xFFE2E8F0),
                focusedLabelColor = Color(0xFF667EEA)
            ),
            shape = RoundedCornerShape(14.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CurrencyDropdown(
    selected: String,
    onSelect: (String) -> Unit,
    onErrorClear: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val displayText = MONEDAS_REGISTRO.find { it.first == selected }?.second ?: selected

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = displayText,
            onValueChange = {},
            readOnly = true,
            label = { Text("Moneda") },
            leadingIcon = { Icon(Icons.Default.Public, null) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF667EEA),
                unfocusedBorderColor = Color(0xFFE2E8F0),
                focusedLabelColor = Color(0xFF667EEA)
            ),
            shape = RoundedCornerShape(14.dp)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            MONEDAS_REGISTRO.forEach { (code, label) ->
                DropdownMenuItem(
                    text = { Text(label) },
                    onClick = {
                        onSelect(code)
                        expanded = false
                        onErrorClear()
                    }
                )
            }
        }
    }
}

@Composable
private fun TerminosDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Términos y Condiciones", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "1. Aceptación: Al crear una cuenta aceptas estos términos. Si no estás de acuerdo, no uses la aplicación.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "2. Uso del servicio: La aplicación se proporciona \"tal cual\". Nos reservamos el derecho de modificar el servicio.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "3. Responsabilidad: Eres responsable de la veracidad de los datos y del uso que hagas de la plataforma.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "4. Privacidad: Tus datos serán tratados conforme a nuestra política de privacidad.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "5. Propiedad intelectual: Todo el contenido y código son propiedad de la empresa.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "6. Cancelación: Puedes cancelar tu cuenta en cualquier momento.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "7. Contacto: Para dudas, contáctanos a soporte@creceplus.app",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Cerrar") }
        }
    )
}
