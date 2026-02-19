package com.example.crece.ui.screens.dashboard

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.crece.data.AppPreferences
import com.example.crece.data.PreferenciasApp
import com.example.crece.ui.components.bounceClick
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// ── Design Tokens ──
private val GradientStart = Color(0xFF667EEA)
private val GradientEnd = Color(0xFF764BA2)
private val BgColor = Color(0xFFF8F9FC)
private val CardBg = Color.White
private val TextPrimary = Color(0xFF1E293B)
private val TextSecondary = Color(0xFF64748B)
private val TextMuted = Color(0xFF94A3B8)
private val BorderColor = Color(0xFFE2E8F0)
private val AccentGreen = Color(0xFF10B981)
private val PremiumGradient = Brush.horizontalGradient(listOf(GradientStart, GradientEnd))

private val MONEDAS = listOf(
    "COP" to "Peso Colombiano (COP)",
    "USD" to "Dólar Estadounidense (USD)",
    "EUR" to "Euro (EUR)",
    "MXN" to "Peso Mexicano (MXN)",
    "ARS" to "Peso Argentino (ARS)"
)

private val FORMATOS_FECHA = listOf(
    "DD/MM/YYYY" to "DD/MM/YYYY (31/12/2025)",
    "MM/DD/YYYY" to "MM/DD/YYYY (12/31/2025)",
    "YYYY-MM-DD" to "YYYY-MM-DD (2025-12-31)"
)

private val IDIOMAS = listOf(
    "es" to "Español",
    "en" to "English"
)

@Composable
fun PreferenciasAplicacionContent() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var pref by remember { mutableStateOf(PreferenciasApp()) }
    var guardando by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        pref = withContext(Dispatchers.IO) {
            runCatching { AppPreferences.load(ctx) }.getOrElse { PreferenciasApp() }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Título sección
        Text(
            "Preferencias",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary
            )
        )

        PremiumPreferenciaDropdown(
            label = "Moneda",
            helper = "Moneda predeterminada para precios",
            icon = Icons.Default.AttachMoney,
            color = AccentGreen,
            options = MONEDAS,
            selectedValue = pref.moneda,
            onSelect = { pref = pref.copy(moneda = it) }
        )
        PremiumPreferenciaDropdown(
            label = "Formato de Fecha",
            helper = "Formato para mostrar las fechas",
            icon = Icons.Default.CalendarMonth,
            color = Color(0xFF3B82F6),
            options = FORMATOS_FECHA,
            selectedValue = pref.formatoFecha,
            onSelect = { pref = pref.copy(formatoFecha = it) }
        )
        PremiumPreferenciaDropdown(
            label = "Idioma",
            helper = "Idioma de la interfaz",
            icon = Icons.Default.Language,
            color = Color(0xFF7C3AED),
            options = IDIOMAS,
            selectedValue = pref.idioma,
            onSelect = { pref = pref.copy(idioma = it) }
        )

        PremiumPreferenciaSwitch(
            label = "Alertas de Stock Bajo",
            helper = "Notificaciones cuando el stock sea bajo",
            icon = Icons.Default.Notifications,
            color = Color(0xFFF59E0B),
            checked = pref.mostrarStockBajo,
            onCheckedChange = { pref = pref.copy(mostrarStockBajo = it) }
        )

        if (pref.mostrarStockBajo) {
            PremiumPreferenciaNumber(
                label = "Umbral de Stock Bajo",
                helper = "Cantidad mínima para alertar",
                icon = Icons.Default.Inventory,
                color = Color(0xFFF59E0B),
                value = pref.umbralStockBajo,
                onValueChange = { pref = pref.copy(umbralStockBajo = it) }
            )
        }

        PremiumPreferenciaSwitch(
            label = "Factura en Pantalla",
            helper = "Mostrar factura después de cada venta",
            icon = Icons.Default.Receipt,
            color = Color(0xFFEF4444),
            checked = pref.mostrarFacturaPantalla,
            onCheckedChange = { pref = pref.copy(mostrarFacturaPantalla = it) }
        )

        Spacer(Modifier.height(8.dp))

        // Botón guardar premium
        val guardarBrush = if (guardando) Brush.horizontalGradient(listOf(GradientStart.copy(alpha = 0.5f), GradientEnd.copy(alpha = 0.5f))) else PremiumGradient
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(guardarBrush)
                .bounceClick(onClick = {
                    if (guardando) return@bounceClick
                    scope.launch {
                        guardando = true
                        withContext(Dispatchers.IO) { AppPreferences.save(ctx, pref) }
                        Toast.makeText(ctx, "Preferencias guardadas", Toast.LENGTH_SHORT).show()
                        guardando = false
                    }
                })
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Save, null, Modifier.size(18.dp), tint = Color.White)
                Text(
                    if (guardando) "Guardando..." else "Guardar Preferencias",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════
// ── COMPONENTES DE PREFERENCIAS ────────────────────────────
// ═══════════════════════════════════════════════════════════

@Composable
private fun PremiumPreferenciaDropdown(
    label: String,
    helper: String,
    icon: ImageVector,
    color: Color,
    options: List<Pair<String, String>>,
    selectedValue: String,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val displayText = options.find { it.first == selectedValue }?.second ?: selectedValue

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
                        .background(color.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, Modifier.size(16.dp), tint = color)
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        label,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                        color = TextPrimary
                    )
                    Text(helper, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
            }
            Spacer(Modifier.height(12.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expanded = true },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    color = BgColor
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            displayText,
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary)
                        )
                        Icon(Icons.Default.ArrowDropDown, null, Modifier.size(20.dp), tint = TextMuted)
                    }
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    options.forEach { (value, text) ->
                        DropdownMenuItem(
                            text = { Text(text) },
                            onClick = { onSelect(value); expanded = false }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PremiumPreferenciaSwitch(
    label: String,
    helper: String,
    icon: ImageVector,
    color: Color,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(color.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, Modifier.size(16.dp), tint = color)
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        label,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                        color = TextPrimary
                    )
                    Text(helper, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = GradientStart
                )
            )
        }
    }
}

@Composable
private fun PremiumPreferenciaNumber(
    label: String,
    helper: String,
    icon: ImageVector,
    color: Color,
    value: Int,
    onValueChange: (Int) -> Unit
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
                        .background(color.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, Modifier.size(16.dp), tint = color)
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        label,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                        color = TextPrimary
                    )
                    Text(helper, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = value.toString(),
                onValueChange = { onValueChange(it.toIntOrNull()?.coerceIn(1, 100) ?: 10) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GradientStart,
                    unfocusedBorderColor = BorderColor,
                    cursorColor = GradientStart
                )
            )
        }
    }
}
