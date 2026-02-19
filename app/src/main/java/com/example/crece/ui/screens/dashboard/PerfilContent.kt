package com.example.crece.ui.screens.dashboard

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.crece.data.repository.AuthRepository
import com.example.crece.data.repository.ProfileStorageRepository
import com.example.crece.ui.auth.AuthViewModel
import com.example.crece.ui.components.StaggeredAnimatedItem
import com.example.crece.ui.components.bounceClick
import com.example.crece.ui.components.entranceBounce
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale

// ── Design Tokens ──────────────────────────────────────────
private val GradientStart = Color(0xFF667EEA)
private val GradientEnd = Color(0xFF764BA2)
private val BgColor = Color(0xFFF8F9FC)
private val CardBg = Color.White
private val TextPrimary = Color(0xFF1E293B)
private val TextSecondary = Color(0xFF64748B)
private val TextMuted = Color(0xFF94A3B8)
private val BorderColor = Color(0xFFE2E8F0)
private val AccentGreen = Color(0xFF10B981)
private val AccentRed = Color(0xFFEF4444)
private val AccentOrange = Color(0xFFF59E0B)
private val PremiumGradient = Brush.horizontalGradient(listOf(GradientStart, GradientEnd))

@OptIn(kotlin.time.ExperimentalTime::class)
@Composable
fun PerfilContent(
    authViewModel: AuthViewModel,
    onLogout: () -> Unit
) {
    val state = authViewModel.state.value
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    val fullName = state.profile?.fullName ?: "Usuario"
    val email = state.user?.email ?: ""
    val orgName = state.organization?.name ?: "Tu negocio"
    val userId = state.user?.id ?: ""
    val orgId = state.organization?.id ?: ""

    var activeTab by remember { mutableStateOf("datos") }
    var editandoNombre by remember { mutableStateOf(false) }
    var editandoNegocio by remember { mutableStateOf(false) }
    var nombreCompleto by remember { mutableStateOf(fullName) }
    var nombreNegocio by remember { mutableStateOf(orgName) }
    var guardando by remember { mutableStateOf(false) }
    var activeConfigSection by remember { mutableStateOf<String?>(null) }

    // --- Foto de perfil ---
    var avatarUrl by remember { mutableStateOf(state.profile?.avatarUrl) }
    var subiendoFoto by remember { mutableStateOf(false) }
    var showAvatarMenu by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null && userId.isNotBlank()) {
            subiendoFoto = true
            scope.launch {
                val url = withContext(Dispatchers.IO) {
                    ProfileStorageRepository.uploadAvatar(ctx, uri, userId)
                }
                if (url != null) {
                    withContext(Dispatchers.IO) { AuthRepository.updateAvatarUrl(userId, url) }
                    avatarUrl = url
                    authViewModel.refresh()
                    Toast.makeText(ctx, "Foto actualizada", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(ctx, "Error al subir la foto", Toast.LENGTH_LONG).show()
                }
                subiendoFoto = false
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null && userId.isNotBlank()) {
            subiendoFoto = true
            scope.launch {
                val file = java.io.File(ctx.cacheDir, "camera_avatar_${System.currentTimeMillis()}.jpg")
                withContext(Dispatchers.IO) {
                    file.outputStream().use { out ->
                        bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, out)
                    }
                }
                val uri = Uri.fromFile(file)
                val url = withContext(Dispatchers.IO) {
                    ProfileStorageRepository.uploadAvatar(ctx, uri, userId)
                }
                if (url != null) {
                    withContext(Dispatchers.IO) { AuthRepository.updateAvatarUrl(userId, url) }
                    avatarUrl = url
                    authViewModel.refresh()
                    Toast.makeText(ctx, "Foto actualizada", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(ctx, "Error al subir la foto", Toast.LENGTH_LONG).show()
                }
                subiendoFoto = false
                file.delete()
            }
        }
    }

    val isVIP = email == "juanjosegilarbelaez@gmail.com"

    val fechaRegistro = remember(state.user) {
        runCatching {
            val u = state.user ?: return@runCatching "No disponible"
            val createdStr = u.createdAt?.toString() ?: return@runCatching "No disponible"
            val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
            val date = isoFormat.parse(createdStr.take(19)) ?: return@runCatching "No disponible"
            SimpleDateFormat("d/M/yyyy", Locale.forLanguageTag("es")).format(date)
        }.getOrElse { "No disponible" }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // ══════════════════════════════════════════════
            // ── HEADER CON GRADIENTE + AVATAR ─────────────
            // ══════════════════════════════════════════════
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(GradientStart, GradientEnd),
                            startY = 0f,
                            endY = 500f
                        )
                    )
            ) {
                // Botón cerrar sesión arriba a la derecha
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 16.dp, end = 16.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                        .bounceClick(onClick = onLogout)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Logout,
                            null,
                            Modifier.size(16.dp),
                            tint = Color.White
                        )
                        Text(
                            "Salir",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        )
                    }
                }

                // Contenido del header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(top = 48.dp, bottom = 80.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Avatar premium
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.entranceBounce(initialScale = 0.4f)
                    ) {
                        // Ring exterior
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                                .border(
                                    3.dp,
                                    Color.White.copy(alpha = 0.4f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(82.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.3f))
                                    .clickable { showAvatarMenu = true },
                                contentAlignment = Alignment.Center
                            ) {
                                if (avatarUrl != null) {
                                    SubcomposeAsyncImage(
                                        model = avatarUrl,
                                        contentDescription = "Foto de perfil",
                                        modifier = Modifier
                                            .size(82.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop,
                                        loading = {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(24.dp),
                                                color = Color.White,
                                                strokeWidth = 2.dp
                                            )
                                        },
                                        error = {
                                            Icon(Icons.Default.Person, null, Modifier.size(40.dp), tint = Color.White)
                                        }
                                    )
                                } else {
                                    Icon(Icons.Default.Person, null, Modifier.size(40.dp), tint = Color.White)
                                }
                                if (subiendoFoto) {
                                    Box(
                                        modifier = Modifier
                                            .size(82.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.5f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(24.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                    }
                                }
                            }
                        }
                        // Ícono cámara
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = (-2).dp, y = (-2).dp)
                                .size(28.dp)
                                .shadow(4.dp, CircleShape)
                                .clip(CircleShape)
                                .background(Color.White)
                                .clickable { showAvatarMenu = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.CameraAlt, null, Modifier.size(14.dp), tint = GradientStart)
                        }
                        // Menu avatar
                        DropdownMenu(
                            expanded = showAvatarMenu,
                            onDismissRequest = { showAvatarMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Default.PhotoLibrary, null, Modifier.size(18.dp), tint = GradientStart)
                                        Text("Galería")
                                    }
                                },
                                onClick = { showAvatarMenu = false; galleryLauncher.launch("image/*") }
                            )
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Default.CameraAlt, null, Modifier.size(18.dp), tint = GradientStart)
                                        Text("Cámara")
                                    }
                                },
                                onClick = { showAvatarMenu = false; cameraLauncher.launch(null) }
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        fullName,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = (-0.5).sp
                        )
                    )
                    Text(
                        email,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color.White.copy(alpha = 0.75f)
                        )
                    )
                    Spacer(Modifier.height(8.dp))
                    // Badge rol
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.2f)
                    ) {
                        Text(
                            "Administrador",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        )
                    }
                }
            }

            // ══════════════════════════════════════════════
            // ── TABS PREMIUM SOBRE EL GRADIENTE ──────────
            // ══════════════════════════════════════════════
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-36).dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    PremiumTabChip(
                        label = "Datos Personales",
                        icon = Icons.Default.Person,
                        selected = activeTab == "datos",
                        onClick = { activeTab = "datos" },
                        modifier = Modifier.weight(1f)
                    )
                    PremiumTabChip(
                        label = "Configuración",
                        icon = Icons.Default.Settings,
                        selected = activeTab == "configuracion",
                        onClick = { activeTab = "configuracion" },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // ══════════════════════════════════════════════
            // ── CONTENIDO DE LAS TABS ────────────────────
            // ══════════════════════════════════════════════
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-20).dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (activeTab) {
                    "datos" -> DatosPersonalesTab(
                        fullName = fullName,
                        email = email,
                        orgName = orgName,
                        userId = userId,
                        orgId = orgId,
                        isVIP = isVIP,
                        fechaRegistro = fechaRegistro,
                        editandoNombre = editandoNombre,
                        editandoNegocio = editandoNegocio,
                        nombreCompleto = nombreCompleto,
                        nombreNegocio = nombreNegocio,
                        guardando = guardando,
                        onEditarNombre = { editandoNombre = true; nombreCompleto = fullName },
                        onCancelarNombre = { editandoNombre = false },
                        onGuardarNombre = {
                            scope.launch {
                                guardando = true
                                val r = withContext(Dispatchers.IO) { AuthRepository.updateUserProfileFullName(userId, nombreCompleto.trim()) }
                                if (r.isSuccess) {
                                    Toast.makeText(ctx, "Nombre actualizado", Toast.LENGTH_SHORT).show()
                                    editandoNombre = false
                                    authViewModel.refresh()
                                } else {
                                    Toast.makeText(ctx, "Error al actualizar", Toast.LENGTH_SHORT).show()
                                }
                                guardando = false
                            }
                        },
                        onNombreChange = { nombreCompleto = it },
                        onEditarNegocio = { editandoNegocio = true; nombreNegocio = orgName },
                        onCancelarNegocio = { editandoNegocio = false },
                        onGuardarNegocio = {
                            scope.launch {
                                guardando = true
                                val r = withContext(Dispatchers.IO) { AuthRepository.updateOrganizationName(orgId, nombreNegocio.trim()) }
                                if (r.isSuccess) {
                                    Toast.makeText(ctx, "Nombre actualizado", Toast.LENGTH_SHORT).show()
                                    editandoNegocio = false
                                    authViewModel.refresh()
                                } else {
                                    Toast.makeText(ctx, "Error al actualizar", Toast.LENGTH_SHORT).show()
                                }
                                guardando = false
                            }
                        },
                        onNegocioChange = { nombreNegocio = it }
                    )

                    "configuracion" -> ConfiguracionTab(
                        activeConfigSection = activeConfigSection,
                        onSectionChange = { activeConfigSection = it },
                        authViewModel = authViewModel,
                        email = email,
                        onLogout = onLogout
                    )
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════
// ── TAB DATOS PERSONALES ───────────────────────────────────
// ═══════════════════════════════════════════════════════════

@Composable
private fun DatosPersonalesTab(
    fullName: String, email: String, orgName: String,
    userId: String, orgId: String, isVIP: Boolean, fechaRegistro: String,
    editandoNombre: Boolean, editandoNegocio: Boolean,
    nombreCompleto: String, nombreNegocio: String, guardando: Boolean,
    onEditarNombre: () -> Unit, onCancelarNombre: () -> Unit, onGuardarNombre: () -> Unit,
    onNombreChange: (String) -> Unit,
    onEditarNegocio: () -> Unit, onCancelarNegocio: () -> Unit, onGuardarNegocio: () -> Unit,
    onNegocioChange: (String) -> Unit
) {
    // VIP Badge
    if (isVIP) {
        StaggeredAnimatedItem(index = 0) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFFEF3C7),
                border = BorderStroke(1.dp, AccentOrange.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(AccentOrange.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Star, null, Modifier.size(22.dp), tint = AccentOrange)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "VIP Developer Access",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            "Acceso ilimitado a todas las funciones como desarrollador VIP.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }

    // Card Nombre del Negocio
    StaggeredAnimatedItem(index = 1) {
        PremiumDatoCard(
            label = "Nombre del Negocio",
            value = if (editandoNegocio) nombreNegocio else orgName,
            icon = Icons.Default.Store,
            editando = editandoNegocio,
            onEditar = onEditarNegocio,
            onCancelar = onCancelarNegocio,
            onGuardar = onGuardarNegocio,
            valueState = nombreNegocio,
            onValueChange = onNegocioChange,
            guardando = guardando
        )
    }

    // Card Nombre Completo
    StaggeredAnimatedItem(index = 2) {
        PremiumDatoCard(
            label = "Nombre Completo",
            value = if (editandoNombre) nombreCompleto else fullName,
            icon = Icons.Default.Person,
            editando = editandoNombre,
            onEditar = onEditarNombre,
            onCancelar = onCancelarNombre,
            onGuardar = onGuardarNombre,
            valueState = nombreCompleto,
            onValueChange = onNombreChange,
            guardando = guardando
        )
    }

    // Cards de solo lectura
    StaggeredAnimatedItem(index = 3) {
        PremiumDatoReadOnly("Email", email, Icons.Default.Email)
    }
    StaggeredAnimatedItem(index = 4) {
        PremiumDatoReadOnly("ID de Usuario", userId, Icons.Default.Fingerprint)
    }
    StaggeredAnimatedItem(index = 5) {
        PremiumDatoReadOnly("Fecha de Registro", fechaRegistro, Icons.Default.CalendarToday)
    }
}

// ═══════════════════════════════════════════════════════════
// ── TAB CONFIGURACIÓN ─────────────────────────────────────
// ═══════════════════════════════════════════════════════════

@Composable
private fun ConfiguracionTab(
    activeConfigSection: String?,
    onSectionChange: (String?) -> Unit,
    authViewModel: AuthViewModel,
    email: String,
    onLogout: () -> Unit
) {
    if (activeConfigSection == "preferencias") {
        // Botón volver
        Surface(
            modifier = Modifier
                .bounceClick(onClick = { onSectionChange(null) }),
            shape = RoundedCornerShape(10.dp),
            color = GradientStart.copy(alpha = 0.08f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.ArrowBack, null, Modifier.size(16.dp), tint = GradientStart)
                Text(
                    "Volver a Configuración",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = GradientStart
                    )
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        PreferenciasAplicacionContent()
    } else {
        // Cambiar Contraseña
        StaggeredAnimatedItem(index = 0) {
            PremiumCambiarContrasenaCard(authViewModel = authViewModel)
        }

        // Recuperación de Cuenta
        StaggeredAnimatedItem(index = 1) {
            PremiumRecuperacionCard(email = email, authViewModel = authViewModel)
        }

        // Sesiones Activas
        StaggeredAnimatedItem(index = 2) {
            PremiumSesionesCard(authViewModel = authViewModel, onLogout = onLogout)
        }

        // Divider
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 4.dp),
            color = BorderColor
        )

        // Preferencias de la App
        StaggeredAnimatedItem(index = 3) {
            PremiumConfigOptionCard(
                title = "Preferencias de la Aplicación",
                subtitle = "Moneda, idioma, alertas y más",
                icon = Icons.Default.Tune,
                color = GradientStart,
                onClick = { onSectionChange("preferencias") }
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════
// ── COMPONENTES PREMIUM ────────────────────────────────────
// ═══════════════════════════════════════════════════════════

@Composable
private fun PremiumTabChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (selected) GradientStart else Color.Transparent
    val textColor = if (selected) Color.White else TextMuted

    Surface(
        modifier = modifier
            .padding(4.dp)
            .clip(RoundedCornerShape(12.dp))
            .bounceClick(onClick = onClick),
        color = bgColor,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, Modifier.size(16.dp), tint = textColor)
            Spacer(Modifier.width(6.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = textColor
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PremiumDatoCard(
    label: String,
    value: String,
    icon: ImageVector,
    editando: Boolean,
    onEditar: () -> Unit,
    onCancelar: () -> Unit,
    onGuardar: () -> Unit,
    valueState: String,
    onValueChange: (String) -> Unit,
    guardando: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(GradientStart.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, Modifier.size(16.dp), tint = GradientStart)
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextMuted
                )
            }
            Spacer(Modifier.height(10.dp))

            if (editando) {
                BasicTextField(
                    value = valueState,
                    onValueChange = onValueChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(BgColor)
                        .border(1.dp, GradientStart.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                        .padding(14.dp),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary),
                    singleLine = true
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val guardarBrush = if (guardando) Brush.horizontalGradient(listOf(GradientStart.copy(alpha = 0.5f), GradientEnd.copy(alpha = 0.5f))) else PremiumGradient
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(guardarBrush)
                            .bounceClick(onClick = { if (!guardando) onGuardar() }),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (guardando) "Guardando..." else "Guardar",
                            modifier = Modifier.padding(vertical = 12.dp),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .bounceClick(onClick = onCancelar),
                        shape = RoundedCornerShape(12.dp),
                        color = BgColor,
                        border = BorderStroke(1.dp, BorderColor)
                    ) {
                        Text(
                            "Cancelar",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = TextSecondary
                            )
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        value,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        ),
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        modifier = Modifier.bounceClick(onClick = onEditar),
                        shape = RoundedCornerShape(8.dp),
                        color = GradientStart.copy(alpha = 0.08f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Edit, null, Modifier.size(14.dp), tint = GradientStart)
                            Text(
                                "Editar",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = GradientStart
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PremiumDatoReadOnly(label: String, value: String, icon: ImageVector) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(GradientStart.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, Modifier.size(16.dp), tint = GradientStart)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                Text(
                    value,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PremiumConfigOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color = GradientStart,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(color.copy(alpha = 0.12f), GradientEnd.copy(alpha = 0.12f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, Modifier.size(20.dp), tint = color)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
            Icon(
                Icons.Default.ChevronRight,
                null,
                Modifier.size(20.dp),
                tint = TextMuted
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════
// ── CARDS DE CONFIGURACIÓN ─────────────────────────────────
// ═══════════════════════════════════════════════════════════

@Composable
private fun PremiumCambiarContrasenaCard(authViewModel: AuthViewModel) {
    val ctx = LocalContext.current
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showNew by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var success by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val hasMinLength = newPassword.length >= 8
    val hasUpper = newPassword.any { it.isUpperCase() }
    val hasLower = newPassword.any { it.isLowerCase() }
    val hasDigit = newPassword.any { it.isDigit() }
    val isValid = hasMinLength && hasUpper && hasLower && hasDigit
    val passwordsMatch = newPassword == confirmPassword && confirmPassword.isNotEmpty()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GradientStart.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Lock, null, Modifier.size(20.dp), tint = GradientStart)
                }
                Column {
                    Text(
                        "Cambiar contraseña",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary
                    )
                    Text(
                        "Protege tu cuenta con una contraseña segura",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            if (success) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = AccentGreen.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, AccentGreen.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, null, Modifier.size(20.dp), tint = AccentGreen)
                        Text(
                            "Contraseña actualizada correctamente",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = AccentGreen
                        )
                    }
                }
            } else {
                Text(
                    "Nueva contraseña",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextSecondary
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it; errorMsg = null; success = false },
                    placeholder = { Text("Mínimo 8 caracteres", color = TextMuted) },
                    singleLine = true,
                    visualTransformation = if (showNew) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { showNew = !showNew }) {
                            Icon(
                                if (showNew) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                null, tint = TextMuted
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GradientStart,
                        unfocusedBorderColor = BorderColor,
                        cursorColor = GradientStart
                    )
                )

                Spacer(Modifier.height(14.dp))

                Text(
                    "Confirmar contraseña",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextSecondary
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it; errorMsg = null },
                    placeholder = { Text("Repite la contraseña", color = TextMuted) },
                    singleLine = true,
                    visualTransformation = if (showConfirm) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { showConfirm = !showConfirm }) {
                            Icon(
                                if (showConfirm) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                null, tint = TextMuted
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GradientStart,
                        unfocusedBorderColor = BorderColor,
                        cursorColor = GradientStart
                    )
                )

                Spacer(Modifier.height(8.dp))

                if (newPassword.isNotEmpty()) {
                    Text(
                        "Debe incluir mayúsculas, minúsculas y números.",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isValid) AccentGreen else TextMuted
                    )
                }
                if (confirmPassword.isNotEmpty() && !passwordsMatch) {
                    Text(
                        "Las contraseñas no coinciden",
                        style = MaterialTheme.typography.bodySmall,
                        color = AccentRed
                    )
                }
                errorMsg?.let {
                    Spacer(Modifier.height(4.dp))
                    Text(it, style = MaterialTheme.typography.bodySmall, color = AccentRed)
                }

                Spacer(Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .align(Alignment.End)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (!loading && isValid && passwordsMatch) PremiumGradient
                            else Brush.horizontalGradient(listOf(BorderColor, BorderColor))
                        )
                        .bounceClick(onClick = {
                            if (loading || !isValid || !passwordsMatch) return@bounceClick
                            if (!isValid) { errorMsg = "La contraseña debe tener mínimo 8 caracteres, mayúsculas, minúsculas y números"; return@bounceClick }
                            if (!passwordsMatch) { errorMsg = "Las contraseñas no coinciden"; return@bounceClick }
                            loading = true; errorMsg = null
                            authViewModel.updatePassword(
                                newPassword = newPassword,
                                onSuccess = {
                                    loading = false; success = true; newPassword = ""; confirmPassword = ""
                                    Toast.makeText(ctx, "Contraseña actualizada", Toast.LENGTH_SHORT).show()
                                },
                                onError = { msg -> loading = false; errorMsg = msg }
                            )
                        })
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(
                        if (loading) "Actualizando..." else "Actualizar contraseña",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = if (!loading && isValid && passwordsMatch) Color.White else TextMuted
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun PremiumRecuperacionCard(email: String, authViewModel: AuthViewModel) {
    val ctx = LocalContext.current
    var loading by remember { mutableStateOf(false) }
    var sent by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF3B82F6).copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Email, null, Modifier.size(20.dp), tint = Color(0xFF3B82F6))
                }
                Column {
                    Text(
                        "Recuperación de cuenta",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary
                    )
                    Text(
                        "Envía un enlace de restablecimiento",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Correo
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(BgColor)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.AlternateEmail, null, Modifier.size(16.dp), tint = TextMuted)
                Spacer(Modifier.width(8.dp))
                Text(
                    email,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = TextPrimary
                )
            }

            Spacer(Modifier.height(14.dp))

            if (sent) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = AccentGreen.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, AccentGreen.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, null, Modifier.size(20.dp), tint = AccentGreen)
                        Text(
                            "Enlace enviado. Revisa tu correo.",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = AccentGreen
                        )
                    }
                }
            } else {
                Surface(
                    modifier = Modifier
                        .align(Alignment.End)
                        .bounceClick(onClick = {
                            if (loading) return@bounceClick
                            loading = true
                            authViewModel.resetPassword(
                                email = email,
                                onSuccess = {
                                    loading = false; sent = true
                                    Toast.makeText(ctx, "Enlace enviado a $email", Toast.LENGTH_LONG).show()
                                },
                                onError = {
                                    loading = false
                                    Toast.makeText(ctx, "Error al enviar enlace", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }),
                    shape = RoundedCornerShape(12.dp),
                    color = BgColor,
                    border = BorderStroke(1.dp, BorderColor)
                ) {
                    Text(
                        if (loading) "Enviando..." else "Enviar enlace de recuperación",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun PremiumSesionesCard(authViewModel: AuthViewModel, onLogout: () -> Unit) {
    val ctx = LocalContext.current
    var loading by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AccentRed.copy(alpha = 0.08f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.DevicesOther, null, Modifier.size(20.dp), tint = AccentRed)
                }
                Column {
                    Text(
                        "Sesiones activas",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary
                    )
                    Text(
                        "Cierra sesiones en otros dispositivos",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            if (done) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = AccentGreen.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, AccentGreen.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, null, Modifier.size(20.dp), tint = AccentGreen)
                        Text(
                            "Otras sesiones cerradas correctamente",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = AccentGreen
                        )
                    }
                }
            } else {
                Surface(
                    modifier = Modifier
                        .align(Alignment.End)
                        .bounceClick(onClick = {
                            if (loading) return@bounceClick
                            loading = true
                            Toast.makeText(ctx, "Cerrando otras sesiones...", Toast.LENGTH_SHORT).show()
                            authViewModel.signOut()
                            loading = false; done = true
                            onLogout()
                        }),
                    shape = RoundedCornerShape(12.dp),
                    color = AccentRed.copy(alpha = 0.06f),
                    border = BorderStroke(1.dp, AccentRed.copy(alpha = 0.2f))
                ) {
                    Text(
                        if (loading) "Cerrando..." else "Cerrar otras sesiones",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = AccentRed
                        )
                    )
                }
            }
        }
    }
}
