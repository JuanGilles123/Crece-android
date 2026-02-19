package com.example.crece.ui.screens.dashboard

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crece.data.models.Venta
import com.example.crece.data.repository.CierreCajaData
import com.example.crece.data.repository.CierreCajaInsert
import com.example.crece.data.repository.CierreCajaRepository
import com.example.crece.ui.auth.AuthViewModel
import com.example.crece.ui.components.LottieLoading
import com.example.crece.ui.components.animatedCopValue
import com.example.crece.ui.components.animatedIntValue
import com.example.crece.ui.components.bounceClick
import com.example.crece.util.formatCop
import com.example.crece.util.parseMilesInput
import com.example.crece.util.NotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// ── Design tokens ──────────────────────────────────────────────
private val GradientStart = Color(0xFF667EEA)
private val GradientEnd = Color(0xFF764BA2)
private val BgColor = Color(0xFFF8F9FC)
private val CardBg = Color.White
private val TextPrimary = Color(0xFF1E293B)
private val TextSecondary = Color(0xFF64748B)
private val TextMuted = Color(0xFF94A3B8)
private val BorderColor = Color(0xFFE2E8F0)
private val AccentGreen = Color(0xFF10B981)
private val AccentOrange = Color(0xFFF59E0B)
private val AccentRed = Color(0xFFEF4444)
private val AccentBlue = Color(0xFF3B82F6)
private val PremiumGradient = Brush.horizontalGradient(listOf(GradientStart, GradientEnd))

@Composable
fun CierreCajaContent(authViewModel: AuthViewModel, currentRoute: String? = null) {
    val orgId = authViewModel.state.value.orgId
    val esVisible = currentRoute == null || currentRoute == CajaSubRoutes.CIERRE_CAJA
    val userId = authViewModel.state.value.user?.id
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var cierreData by remember { mutableStateOf<CierreCajaData?>(null) }
    var loading by remember { mutableStateOf(true) }
    var efectivoTexto by remember { mutableStateOf("") }
    var transferenciasTexto by remember { mutableStateOf("") }
    var tarjetaTexto by remember { mutableStateOf("") }
    var guardando by remember { mutableStateOf(false) }

    fun parseMonto(s: String): Double = parseMilesInput(s)
    val efectivo = parseMonto(efectivoTexto)
    val transferencias = parseMonto(transferenciasTexto)
    val tarjeta = parseMonto(tarjetaTexto)
    val totalReal = efectivo + transferencias + tarjeta
    val totalEsperado = (cierreData?.totalSistema ?: 0.0) + (cierreData?.montoInicialApertura ?: 0.0)
    val diferencia = if (efectivoTexto.isNotBlank() || transferenciasTexto.isNotBlank() || tarjetaTexto.isNotBlank()) totalReal - totalEsperado else null

    fun load() {
        if (orgId == null) return
        scope.launch {
            loading = true
            cierreData = withContext(Dispatchers.IO) { CierreCajaRepository.fetchCierreCajaData(orgId) }
            loading = false
        }
    }

    LaunchedEffect(orgId, esVisible) {
        if (esVisible) load()
    }

    val fechaStr = remember {
        SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", Locale("es", "CO")).format(Calendar.getInstance().time)
    }

    if (loading) {
        Box(
            Modifier
                .fillMaxWidth()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                LottieLoading(size = 64.dp)
                Spacer(Modifier.height(16.dp))
                Text(
                    "Cargando ventas del día...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }
        return
    }

    val data = cierreData ?: return
    val estadoCerrado = data.yaCerrado

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgColor)
            .verticalScroll(rememberScrollState())
    ) {
        // ═══════════════════════════════════════════════════════
        //  HEADER GRADIENT
        // ═══════════════════════════════════════════════════════
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(GradientStart.copy(alpha = 0.08f), Color.Transparent)
                    )
                )
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(PremiumGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Calculate,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                                tint = Color.White
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                "Cierre de Caja",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp
                                ),
                                color = TextPrimary
                            )
                            Box(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .width(48.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(PremiumGradient)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        fechaStr,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        modifier = Modifier.padding(start = 56.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CardBg)
                        .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                        .bounceClick(onClick = { load() }),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = "Actualizar",
                        modifier = Modifier.size(20.dp),
                        tint = TextSecondary
                    )
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        //  ALERTA CIERRE REALIZADO
        // ═══════════════════════════════════════════════════════
        if (estadoCerrado) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(14.dp),
                color = AccentGreen.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, AccentGreen.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(AccentGreen.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Check, null, Modifier.size(18.dp), tint = AccentGreen)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Cierre realizado",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF166534)
                        )
                        Text(
                            "Ya se realizó el cierre de hoy. Las ventas nuevas se mostrarán para el próximo cierre.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF166534).copy(alpha = 0.8f)
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        // ═══════════════════════════════════════════════════════
        //  STATS CARDS
        // ═══════════════════════════════════════════════════════
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PremiumStatCard(
                icon = Icons.Default.ShoppingCart,
                iconBg = if (estadoCerrado) AccentGreen else AccentBlue,
                value = if (estadoCerrado) "0" else animatedIntValue(data.ventasHoy.size),
                label = "Ventas Registradas",
                modifier = Modifier.weight(1f)
            )
            PremiumStatCard(
                icon = Icons.Default.TrendingUp,
                iconBg = AccentGreen,
                value = if (estadoCerrado) formatCop(0.0) else animatedCopValue(data.totalSistema),
                label = "Total Registrado",
                valueColor = AccentGreen,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(20.dp))

        // ═══════════════════════════════════════════════════════
        //  DESGLOSE POR MÉTODO
        // ═══════════════════════════════════════════════════════
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(GradientStart.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Payments, null, Modifier.size(14.dp), tint = GradientStart)
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    "Desglose por Método",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }

            Spacer(Modifier.height(12.dp))

            val desgloseE = if (estadoCerrado) 0.0 else data.desgloseSistema.efectivo
            val desgloseT = if (estadoCerrado) 0.0 else data.desgloseSistema.transferencias
            val desgloseTar = if (estadoCerrado) 0.0 else data.desgloseSistema.tarjeta

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = CardBg,
                border = BorderStroke(1.dp, BorderColor),
                shadowElevation = 2.dp
            ) {
                Column(Modifier.padding(16.dp)) {
                    PremiumDesgloseRow(
                        icon = Icons.Default.Payments,
                        iconColor = AccentGreen,
                        label = "Efectivo registrado en sistema:",
                        monto = desgloseE
                    )
                    HorizontalDivider(
                        color = BorderColor,
                        thickness = 0.5.dp,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                    PremiumDesgloseRow(
                        icon = Icons.Default.AccountBalance,
                        iconColor = AccentBlue,
                        label = "Transferencias registradas en sistema:",
                        monto = desgloseT
                    )
                    HorizontalDivider(
                        color = BorderColor,
                        thickness = 0.5.dp,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                    PremiumDesgloseRow(
                        icon = Icons.Default.CreditCard,
                        iconColor = GradientEnd,
                        label = "Tarjeta registrada en sistema:",
                        monto = desgloseTar
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // ═══════════════════════════════════════════════════════
        //  VENTAS DE HOY
        // ═══════════════════════════════════════════════════════
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(AccentBlue.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.ShoppingCart, null, Modifier.size(14.dp), tint = AccentBlue)
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    "Ventas de Hoy",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }

            Spacer(Modifier.height(10.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 200.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(
                    Modifier
                        .padding(14.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    if (estadoCerrado || data.ventasHoy.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.ShoppingCart,
                                    null,
                                    Modifier.size(28.dp),
                                    tint = TextMuted
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "No hay ventas pendientes de cerrar",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }
                    } else {
                        data.ventasHoy.forEach { v ->
                            PremiumVentaCierreItem(venta = v)
                        }
                    }
                }
            }
        }

        // Ventas a crédito
        if (data.ventasCreditoHoy.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                PremiumInfoSection(
                    title = "Ventas a Crédito (Informativo)",
                    subtitle = "Estas ventas a crédito no se cuentan en el cierre de caja porque el dinero aún no se ha recibido.",
                    color = AccentOrange
                )
                Spacer(Modifier.height(8.dp))
                data.ventasCreditoHoy.take(3).forEach { v ->
                    PremiumVentaCierreItem(venta = v, isCredito = true)
                }
            }
        }

        // Cotizaciones
        if (data.cotizacionesHoy.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                PremiumInfoSection(
                    title = "Cotizaciones Pendientes (Informativo)",
                    subtitle = "Estas cotizaciones no se cuentan en el cierre de caja hasta que se conviertan en ventas efectivas.",
                    color = TextSecondary
                )
                Spacer(Modifier.height(8.dp))
                data.cotizacionesHoy.take(3).forEach { v ->
                    PremiumVentaCierreItem(venta = v, isCotizacion = true)
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        //  CIERRE REAL
        // ═══════════════════════════════════════════════════════
        if (!estadoCerrado) {
            Spacer(Modifier.height(24.dp))

            // Divider decorativo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(1.dp)
                    .background(BorderColor)
            )

            Spacer(Modifier.height(20.dp))

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(PremiumGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Calculate, null, Modifier.size(16.dp), tint = Color.White)
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Cierre Real",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }

                Spacer(Modifier.height(16.dp))

                // Monto inicial apertura
                if (data.montoInicialApertura > 0) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = GradientStart.copy(alpha = 0.06f),
                        border = BorderStroke(1.dp, GradientStart.copy(alpha = 0.15f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "Monto Inicial de Apertura",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                formatCop(data.montoInicialApertura),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = GradientStart
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Este monto ya está incluido cuando cuentas el efectivo físico en caja",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }

                // Inputs de montos
                PremiumInputMonto(
                    label = "Efectivo Real en Caja",
                    icon = Icons.Default.Payments,
                    iconColor = AccentGreen,
                    value = efectivoTexto,
                    onValueChange = { efectivoTexto = it.filter { c -> c.isDigit() } },
                    hint = "Cuenta el efectivo físico en caja",
                    sistemaLabel = "Efectivo registrado en sistema",
                    sistemaMonto = data.desgloseSistema.efectivo
                )

                Spacer(Modifier.height(14.dp))

                PremiumInputMonto(
                    label = "Transferencias Reales Recibidas",
                    icon = Icons.Default.AccountBalance,
                    iconColor = AccentBlue,
                    value = transferenciasTexto,
                    onValueChange = { transferenciasTexto = it.filter { c -> c.isDigit() } },
                    hint = "Verifica las transferencias recibidas",
                    sistemaLabel = "Transferencias registradas en sistema",
                    sistemaMonto = data.desgloseSistema.transferencias
                )

                Spacer(Modifier.height(14.dp))

                PremiumInputMonto(
                    label = "Pago con Tarjetas Real Recibido",
                    icon = Icons.Default.CreditCard,
                    iconColor = GradientEnd,
                    value = tarjetaTexto,
                    onValueChange = { tarjetaTexto = it.filter { c -> c.isDigit() } },
                    hint = "Verifica los pagos con tarjeta",
                    sistemaLabel = "Tarjeta registrada en sistema",
                    sistemaMonto = data.desgloseSistema.tarjeta
                )

                // Total Real
                if (efectivoTexto.isNotBlank() || transferenciasTexto.isNotBlank() || tarjetaTexto.isNotBlank()) {
                    Spacer(Modifier.height(16.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = CardBg,
                        border = BorderStroke(1.dp, BorderColor),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Total Real:",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                color = TextSecondary
                            )
                            Text(
                                formatCop(totalReal),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                        }
                    }
                }

                // Diferencia
                diferencia?.let { diff ->
                    Spacer(Modifier.height(12.dp))
                    val (diffBg, diffBorder, diffIconColor, diffIcon) = when {
                        diff == 0.0 -> listOf(AccentGreen.copy(alpha = 0.08f), AccentGreen.copy(alpha = 0.2f), AccentGreen, Icons.Default.Check)
                        diff > 0 -> listOf(AccentOrange.copy(alpha = 0.08f), AccentOrange.copy(alpha = 0.2f), AccentOrange, Icons.Default.TrendingUp)
                        else -> listOf(AccentRed.copy(alpha = 0.08f), AccentRed.copy(alpha = 0.2f), AccentRed, Icons.Default.Warning)
                    }
                    @Suppress("UNCHECKED_CAST")
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = diffBg as Color,
                        border = BorderStroke(1.dp, diffBorder as Color)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background((diffIconColor as Color).copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(diffIcon as ImageVector, null, Modifier.size(22.dp), tint = diffIconColor)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    when {
                                        diff == 0.0 -> "¡Perfecto! Cuadra exacto"
                                        diff > 0 -> "Sobrante: ${formatCop(diff)}"
                                        else -> "Faltante: ${formatCop(-diff)}"
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = diffIconColor
                                )
                                Text(
                                    when {
                                        diff == 0.0 -> "No hay diferencias"
                                        diff > 0 -> "Hay más efectivo del que indica el sistema"
                                        else -> "Hay menos efectivo del que indica el sistema"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = (diffIconColor).copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }

                // Resumen sistema vs real
                Spacer(Modifier.height(16.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = BgColor,
                    border = BorderStroke(1.dp, BorderColor)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total Registrado en Sistema", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Text(formatCop(data.totalSistema), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        }
                        Spacer(Modifier.height(6.dp))
                        HorizontalDivider(color = BorderColor, thickness = 0.5.dp)
                        Spacer(Modifier.height(6.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total Real", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Text(formatCop(totalReal), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Botón Guardar Cierre
                Button(
                    onClick = {
                        if (guardando) return@Button
                        if (efectivoTexto.isBlank() && transferenciasTexto.isBlank() && tarjetaTexto.isBlank()) {
                            Toast.makeText(context, "Ingresa al menos un monto", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (orgId == null || userId == null) return@Button
                        scope.launch {
                            guardando = true
                            val insert = CierreCajaInsert(
                                organizationId = orgId,
                                userId = userId,
                                fecha = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }.format(java.util.Date()),
                                createdAt = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.US).apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }.format(java.util.Date()),
                                sistemaEfectivo = data.desgloseSistema.efectivo,
                                sistemaTransferencias = data.desgloseSistema.transferencias,
                                sistemaTarjeta = data.desgloseSistema.tarjeta,
                                totalSistema = data.totalSistema,
                                realEfectivo = efectivo,
                                realTransferencias = transferencias,
                                realTarjeta = tarjeta,
                                totalReal = totalReal,
                                diferencia = diferencia,
                                cantidadVentas = data.ventasHoy.size
                            )
                            val cierreId = withContext(Dispatchers.IO) { CierreCajaRepository.insertCierreCaja(insert) }
                            if (cierreId != null) {
                                val aperturaId = withContext(Dispatchers.IO) { CierreCajaRepository.fetchAperturaActivaId(orgId) }
                                aperturaId?.let { CierreCajaRepository.cerrarApertura(it, cierreId) }
                                NotificationHelper.showCierreCajaNotification(context)
                                Toast.makeText(context, "Cierre de caja guardado correctamente", Toast.LENGTH_LONG).show()
                                val texto = generarTextoCierre(data, efectivo, transferencias, tarjeta, totalReal, diferencia)
                                efectivoTexto = ""
                                transferenciasTexto = ""
                                tarjetaTexto = ""
                                load()
                                delay(800)
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, texto)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Compartir cierre"))
                            } else {
                                Toast.makeText(context, "Error al guardar el cierre", Toast.LENGTH_SHORT).show()
                            }
                            guardando = false
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .background(PremiumGradient, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.Save,
                                null,
                                Modifier.size(20.dp),
                                tint = Color.White
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (guardando) "Guardando..." else "Guardar Cierre de Caja",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Nota informativa
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = AccentOrange.copy(alpha = 0.06f),
                    border = BorderStroke(1.dp, AccentOrange.copy(alpha = 0.15f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Info,
                            null,
                            Modifier.size(18.dp),
                            tint = AccentOrange
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Nota: El cierre de caja debe realizarse al final del día. Asegúrate de contar todo el efectivo y verificar transferencias antes de guardar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF854D0E),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

// ═══════════════════════════════════════════════════════════════
//  COMPONENTES PREMIUM
// ═══════════════════════════════════════════════════════════════

@Composable
private fun PremiumStatCard(
    icon: ImageVector,
    iconBg: Color,
    value: String,
    label: String,
    valueColor: Color = TextPrimary,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Column(Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(iconBg.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, Modifier.size(18.dp), tint = iconBg)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                value,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun PremiumDesgloseRow(
    icon: ImageVector,
    iconColor: Color,
    label: String,
    monto: Double
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, Modifier.size(16.dp), tint = iconColor)
            }
            Spacer(Modifier.width(10.dp))
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            formatCop(monto),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary
        )
    }
}

@Composable
private fun PremiumVentaCierreItem(venta: Venta, isCredito: Boolean = false, isCotizacion: Boolean = false) {
    val hora = venta.createdAt?.let {
        try {
            val normalized = it.replace(" ", "T").take(19)
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }
            val formatter = SimpleDateFormat("hh:mm a", Locale("es", "CO"))
            formatter.format(parser.parse(normalized) ?: java.util.Date())
        } catch (_: Exception) { "" }
    } ?: ""

    val metodoColor = when {
        isCredito -> AccentOrange
        isCotizacion -> TextSecondary
        venta.metodoPago.lowercase().contains("efectivo") -> AccentGreen
        venta.metodoPago.lowercase().let { it.contains("transferencia") || it.contains("nequi") } -> AccentBlue
        venta.metodoPago.lowercase().contains("tarjeta") -> GradientEnd
        else -> TextSecondary
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            hora,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            modifier = Modifier.width(80.dp)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(metodoColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    when {
                        isCredito -> Icons.Default.CreditCard
                        isCotizacion -> Icons.Default.Info
                        else -> iconMetodo(venta.metodoPago)
                    },
                    null,
                    Modifier.size(12.dp),
                    tint = metodoColor
                )
            }
            Spacer(Modifier.width(6.dp))
            Text(
                if (isCredito) "Crédito" else if (isCotizacion) "Cotización" else venta.metodoPago,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary
            )
        }

        Text(
            formatCop(venta.total),
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary
        )
    }
}

@Composable
private fun PremiumInfoSection(title: String, subtitle: String, color: Color) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(color.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Info, null, Modifier.size(12.dp), tint = color)
        }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextSecondary
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun PremiumInputMonto(
    label: String,
    icon: ImageVector,
    iconColor: Color,
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    sistemaLabel: String,
    sistemaMonto: Double
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = CardBg,
        border = BorderStroke(1.dp, BorderColor),
        shadowElevation = 1.dp
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(iconColor.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, Modifier.size(16.dp), tint = iconColor)
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
            }

            Spacer(Modifier.height(10.dp))

            BasicTextField(
                value = value,
                onValueChange = { onValueChange(it.filter { c -> c.isDigit() }) },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(BgColor)
                    .border(1.dp, BorderColor, RoundedCornerShape(10.dp))
                    .padding(14.dp),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                decorationBox = { inner ->
                    if (value.isEmpty()) Text(
                        "0",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextMuted
                    )
                    inner()
                }
            )

            Spacer(Modifier.height(6.dp))

            Text(
                hint,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )

            Spacer(Modifier.height(6.dp))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = GradientStart.copy(alpha = 0.06f),
                border = BorderStroke(1.dp, GradientStart.copy(alpha = 0.12f))
            ) {
                Text(
                    "$sistemaLabel: ${formatCop(sistemaMonto)}",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = GradientStart
                )
            }
        }
    }
}

private fun iconMetodo(metodo: String) = when (metodo.lowercase()) {
    "efectivo" -> Icons.Default.Payments
    "transferencia", "nequi" -> Icons.Default.AccountBalance
    "tarjeta" -> Icons.Default.CreditCard
    else -> Icons.Default.Payments
}

private fun generarTextoCierre(data: CierreCajaData, efectivo: Double, transferencias: Double, tarjeta: Double, totalReal: Double, diferencia: Double?): String {
    val fecha = SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", Locale("es", "CO")).format(Calendar.getInstance().time)
    return """
🧾 CIERRE DE CAJA - $fecha
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

📊 RESUMEN REGISTRADO EN SISTEMA:
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
💵 Efectivo: ${formatCop(data.desgloseSistema.efectivo)}
📲 Transferencias: ${formatCop(data.desgloseSistema.transferencias)}
💳 Tarjeta: ${formatCop(data.desgloseSistema.tarjeta)}
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
TOTAL REGISTRADO: ${formatCop(data.totalSistema)}

💰 CONTEO REAL:
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
💵 Efectivo real: ${formatCop(efectivo)}
📲 Transferencias reales: ${formatCop(transferencias)}
💳 Tarjeta real: ${formatCop(tarjeta)}
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
TOTAL REAL: ${formatCop(totalReal)}

${if (diferencia != null) "📈 RESULTADO: ${if (diferencia == 0.0) "✅ Cuadra exacto" else if (diferencia > 0) "⬆️ Sobrante: ${formatCop(diferencia)}" else "⬇️ Faltante: ${formatCop(-diferencia)}"}\n" else ""}
📦 Total de ventas: ${data.ventasHoy.size}

Generado por Crece+ 🚀
    """.trimIndent()
}
