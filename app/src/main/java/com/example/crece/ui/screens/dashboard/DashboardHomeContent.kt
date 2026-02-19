package com.example.crece.ui.screens.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import com.example.crece.ui.components.LottieLoading
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crece.data.repository.EgresosRepository
import com.example.crece.ui.components.StaggeredAnimatedItem
import com.example.crece.ui.components.bounceClick
import com.example.crece.ui.components.entranceBounce
import com.example.crece.ui.components.floatIn
import com.example.crece.ui.components.tilt3D
import com.example.crece.ui.theme.CreceAnimations
import com.example.crece.data.repository.VentasRepository
import com.example.crece.ui.auth.AuthViewModel
import com.example.crece.ui.components.animatedCopValue
import com.example.crece.util.formatCop
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardHomeContent(
    authViewModel: AuthViewModel,
    onNavigateTo: (String) -> Unit
) {
    val state = authViewModel.state.value
    val orgId = state.orgId
    var ventasHoy by remember { mutableStateOf(0.0) }
    var ventasMes by remember { mutableStateOf(0.0) }
    var egresosHoy by remember { mutableStateOf(0.0) }
    var egresosMes by remember { mutableStateOf(0.0) }
    var cantidadVentasHoy by remember { mutableStateOf(0) }
    var loading by remember { mutableStateOf(true) }

    suspend fun fetchFinanciero() {
        val oid = orgId ?: return
        val resumen = VentasRepository.fetchVentasResumen(oid)
        ventasHoy = resumen.ventasHoy
        ventasMes = resumen.ventasMes
        cantidadVentasHoy = resumen.cantidadVentasHoy
        egresosHoy = EgresosRepository.egresosHoy(oid)
        egresosMes = EgresosRepository.egresosMes(oid)
    }

    LaunchedEffect(orgId) {
        if (orgId == null) {
            loading = false
            return@LaunchedEffect
        }
        loading = true
        fetchFinanciero()
        loading = false
        while (true) {
            delay(15_000)
            fetchFinanciero()
        }
    }

    val utilidadHoy = ventasHoy - egresosHoy
    val utilidadMes = ventasMes - egresosMes
    val scrollState = rememberScrollState()
    val primerNombre = state.profile?.fullName
        ?.split(" ")?.firstOrNull()
        ?.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        ?: state.user?.email?.split("@")?.firstOrNull() ?: "Usuario"
    val orgName = state.organization?.name ?: "Tu Negocio"
    val fechaStr = remember {
        SimpleDateFormat("EEEE, d 'de' MMMM", Locale.forLanguageTag("es-ES")).format(Date())
            .split(" ").joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        AnimatedVisibility(
            visible = true,
            enter = fadeIn(tween(CreceAnimations.DURATION_NORMAL)) +
                slideInVertically(
                    initialOffsetY = { it / 8 },
                    animationSpec = tween(CreceAnimations.DURATION_NORMAL)
                )
        ) {
            WelcomeBlock(
                primerNombre = primerNombre,
                orgName = orgName,
                fechaStr = fechaStr,
                planLabel = planLabelFromState(state.isVip, state.subscriptionPlan)
            )
        }
        AnimatedVisibility(
            visible = true,
            enter = fadeIn(
                animationSpec = tween(CreceAnimations.DURATION_NORMAL, delayMillis = CreceAnimations.STAGGER_DELAY)
            ) + slideInVertically(
                initialOffsetY = { it / 6 },
                animationSpec = tween(CreceAnimations.DURATION_NORMAL, delayMillis = CreceAnimations.STAGGER_DELAY)
            )
        ) {
            AccesosSection(onNavigateTo = onNavigateTo)
        }

        if (loading && ventasHoy == 0.0 && ventasMes == 0.0) {
            Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                LottieLoading(size = 80.dp)
            }
        } else {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(
                    animationSpec = tween(CreceAnimations.DURATION_NORMAL, delayMillis = CreceAnimations.STAGGER_DELAY * 2)
                ) + slideInVertically(
                    initialOffsetY = { it / 5 },
                    animationSpec = tween(CreceAnimations.DURATION_NORMAL, delayMillis = CreceAnimations.STAGGER_DELAY * 2)
                )
            ) {
            ResumenFinancieroSection(
                ventasHoy = ventasHoy,
                ventasMes = ventasMes,
                utilidadHoy = utilidadHoy,
                utilidadMes = utilidadMes,
                egresosHoy = egresosHoy,
                egresosMes = egresosMes,
                cantidadVentasHoy = cantidadVentasHoy,
                onNavigateTo = onNavigateTo
            )
            }
        }
    }
}

/** Igual que web: VIP primero, luego plan real desde subscriptions */
private fun planLabelFromState(isVip: Boolean, subscriptionPlan: com.example.crece.data.models.SubscriptionPlanInfo?): String {
    if (isVip) return "Acceso VIP"
    val name = subscriptionPlan?.name
    val slug = subscriptionPlan?.slug?.lowercase()
    return when {
        name != null && name != "Gratis" -> "Plan $name"
        slug == "professional" -> "Plan Profesional"
        slug == "enterprise" || slug == "empresarial" -> "Plan Empresarial"
        slug == "free" || slug == "gratis" -> "Plan Gratuito"
        else -> "Plan Gratuito"
    }
}

@Composable
private fun WelcomeBlock(
    primerNombre: String,
    orgName: String,
    fechaStr: String,
    planLabel: String = "Plan Gratuito"
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .floatIn(offsetY = 40f, durationMs = 500),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF667EEA), Color(0xFF764BA2))
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(20.dp)
        ) {
            Column {
                Text(
                    "Hola, $primerNombre 👋",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        letterSpacing = (-0.5).sp
                    ),
                    color = Color.White
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    orgName,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp
                    ),
                    color = Color.White.copy(alpha = 0.85f)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    fechaStr,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    color = Color.White.copy(alpha = 0.7f)
                )
                Spacer(Modifier.height(12.dp))
                val isVip = planLabel.contains("VIP", ignoreCase = true)
                val isPaid = isVip || planLabel.contains("Profesional") || planLabel.contains("Empresarial")
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isPaid) Color.White.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.15f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isPaid) {
                            Text("👑", fontSize = 12.sp)
                        }
                        Text(
                            planLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AccesosSection(onNavigateTo: (String) -> Unit) {
    data class AccesoItem(
        val label: String,
        val icon: ImageVector,
        val route: String,
        val gradientColors: List<Color>
    )
    val accesos = listOf(
        AccesoItem("Caja", Icons.Outlined.PointOfSale, DashboardRoute.Caja.route,
            listOf(Color(0xFF667EEA), Color(0xFF764BA2))),
        AccesoItem("Inventario", Icons.Outlined.Inventory2, DashboardRoute.Inventario.route,
            listOf(Color(0xFF0EA5E9), Color(0xFF6366F1))),
        AccesoItem("Precios", Icons.Default.QrCodeScanner, CajaSubRoutes.CONSULTAR_PRECIO,
            listOf(Color(0xFFEC4899), Color(0xFFBE185D))),
        AccesoItem("Reportes", Icons.Outlined.TrendingUp, DashboardRoute.Reportes.route,
            listOf(Color(0xFF10B981), Color(0xFF059669))),
        AccesoItem("Perfil", Icons.Outlined.Person, DashboardRoute.Perfil.route,
            listOf(Color(0xFFF59E0B), Color(0xFFD97706)))
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            "Accesos rápidos",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                letterSpacing = 0.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            accesos.forEachIndexed { idx, item ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .entranceBounce(initialScale = 0.5f, delayMs = idx * 60L)
                        .bounceClick { onNavigateTo(item.route) }
                        .padding(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(item.gradientColors)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            item.icon, null,
                            modifier = Modifier.size(24.dp),
                            tint = Color.White
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        item.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun ResumenFinancieroSection(
    ventasHoy: Double,
    ventasMes: Double,
    utilidadHoy: Double,
    utilidadMes: Double,
    egresosHoy: Double,
    egresosMes: Double,
    cantidadVentasHoy: Int,
    onNavigateTo: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            "Resumen financiero",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                letterSpacing = 0.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))

        StaggeredAnimatedItem(index = 0) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FinCard(
                modifier = Modifier.weight(1f),
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                value = animatedCopValue(ventasHoy),
                label = "Ventas hoy",
                badge = if (cantidadVentasHoy > 0) "$cantidadVentasHoy ventas" else null,
                iconBg = listOf(Color(0xFF667EEA), Color(0xFF764BA2)),
                onClick = { onNavigateTo(DashboardRoute.Caja.route) }
            )
            FinCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.CalendarMonth,
                value = animatedCopValue(ventasMes),
                label = "Ventas del mes",
                iconBg = listOf(Color(0xFF0EA5E9), Color(0xFF6366F1)),
                onClick = { onNavigateTo(DashboardRoute.Caja.route) }
            )
        }
        }
        Spacer(Modifier.height(12.dp))
        StaggeredAnimatedItem(index = 1) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FinCard(
                modifier = Modifier.weight(1f),
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                value = animatedCopValue(utilidadHoy),
                label = "Utilidad hoy",
                subtitle = "Ingresos − Egresos",
                positive = utilidadHoy >= 0,
                iconBg = if (utilidadHoy >= 0)
                    listOf(Color(0xFF10B981), Color(0xFF059669))
                else
                    listOf(Color(0xFFEF4444), Color(0xFFDC2626)),
                onClick = null
            )
            FinCard(
                modifier = Modifier.weight(1f),
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                value = animatedCopValue(utilidadMes),
                label = "Utilidad del mes",
                positive = utilidadMes >= 0,
                iconBg = if (utilidadMes >= 0)
                    listOf(Color(0xFF10B981), Color(0xFF059669))
                else
                    listOf(Color(0xFFEF4444), Color(0xFFDC2626)),
                onClick = null
            )
        }
        }
        Spacer(Modifier.height(12.dp))
        StaggeredAnimatedItem(index = 2) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FinCard(
                modifier = Modifier.weight(1f),
                icon = Icons.AutoMirrored.Filled.TrendingDown,
                value = animatedCopValue(egresosHoy),
                label = "Egresos hoy",
                iconBg = listOf(Color(0xFFEF4444), Color(0xFFDC2626)),
                onClick = null
            )
            FinCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.Receipt,
                value = animatedCopValue(egresosMes),
                label = "Egresos del mes",
                iconBg = listOf(Color(0xFFEF4444), Color(0xFFDC2626)),
                onClick = null
            )
        }
        }
    }
}

@Composable
private fun FinCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    value: String,
    label: String,
    subtitle: String? = null,
    badge: String? = null,
    positive: Boolean? = null,
    iconBg: List<Color> = listOf(Color(0xFF667EEA), Color(0xFF764BA2)),
    onClick: (() -> Unit)?
) {
    val cardMod = modifier
        .clip(RoundedCornerShape(18.dp))
        .then(if (onClick != null) Modifier.tilt3D { onClick() } else Modifier)

    Card(
        modifier = cardMod,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF8F9FC)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Ícono con gradiente circular
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(iconBg)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, modifier = Modifier.size(18.dp), tint = Color.White)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    letterSpacing = (-0.3).sp
                ),
                color = when {
                    positive == true -> Color(0xFF059669)
                    positive == false -> Color(0xFFDC2626)
                    else -> MaterialTheme.colorScheme.onSurface
                }
            )
            Spacer(Modifier.height(2.dp))
            Text(
                label,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
            if (badge != null) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF667EEA).copy(alpha = 0.1f)
                ) {
                    Text(
                        badge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp
                        ),
                        color = Color(0xFF667EEA),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            if (subtitle != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        }
    }
}
