package com.example.crece.ui.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.crece.data.models.Credito
import com.example.crece.data.models.CreditoProveedor
import com.example.crece.data.models.Pedido
import com.example.crece.data.models.Producto
import com.example.crece.data.models.Proveedor
import com.example.crece.util.formatCop

// ─── Data Classes ───

data class NotificationGroup(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val color: Color,
    val items: List<NotificationItem>
)

data class NotificationItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String
)

// ─── Builder de Notificaciones (misma lógica que la web) ───

fun buildNotificationGroups(
    productos: List<Producto>,
    creditosVencidos: List<Credito>,
    creditosProveedores: List<CreditoProveedor>,
    proveedoresMap: Map<String, Proveedor> = emptyMap(),
    pedidosPendientes: List<Pedido> = emptyList(),
    umbralStockBajo: Int = 10
): List<NotificationGroup> {
    val groups = mutableListOf<NotificationGroup>()

    // ── Pedidos pendientes de cobro ──
    val pedidosSinPagar = pedidosPendientes.filter { p ->
        (p.estado == "pendiente" || p.estado == "listo" || p.estado == "en_preparacion") &&
        p.ventaId == null && p.items.isNotEmpty()
    }
    if (pedidosSinPagar.isNotEmpty()) {
        groups.add(
            NotificationGroup(
                id = "pedidos-pendientes",
                title = "Pedidos por cobrar (${pedidosSinPagar.size})",
                icon = Icons.Default.Restaurant,
                color = Color(0xFF7C3AED),
                items = pedidosSinPagar.map { p ->
                    val estadoLabel = when (p.estado) {
                        "pendiente" -> "Pendiente"
                        "en_preparacion" -> "En preparación"
                        "listo" -> "Listo para cobrar"
                        else -> p.estado
                    }
                    val mesaInfo = p.mesa?.numero?.let { " • Mesa $it" } ?: ""
                    NotificationItem(
                        id = "pedido-${p.id}",
                        title = "Pedido #${p.numeroPedido}$mesaInfo",
                        subtitle = "$estadoLabel — ${formatCop(p.total)}",
                        category = "Pedido"
                    )
                }
            )
        )
    }

    // Stock físico (excluir servicios)
    val stockNumerico = productos
        .filter { it.tipo != "servicio" }
        .map { it to (it.stock ?: 0.0) }

    val agotados = stockNumerico.filter { (_, stock) -> stock <= 0 }
    val bajos = stockNumerico.filter { (_, stock) -> stock > 0 && stock <= umbralStockBajo }

    if (agotados.isNotEmpty()) {
        groups.add(
            NotificationGroup(
                id = "stock-sin",
                title = "Productos sin stock (${agotados.size})",
                icon = Icons.Default.Warning,
                color = Color(0xFFDC2626),
                items = agotados.map { (p, stock) ->
                    NotificationItem(
                        id = "producto-${p.id}",
                        title = p.nombre,
                        subtitle = "Stock: ${stock.toInt()}",
                        category = "Producto"
                    )
                }
            )
        )
    }

    if (bajos.isNotEmpty()) {
        groups.add(
            NotificationGroup(
                id = "stock-bajo",
                title = "Stock bajo (${bajos.size})",
                icon = Icons.Default.Inventory,
                color = Color(0xFFF59E0B),
                items = bajos.map { (p, stock) ->
                    NotificationItem(
                        id = "producto-${p.id}",
                        title = p.nombre,
                        subtitle = "Stock: ${stock.toInt()}",
                        category = "Producto"
                    )
                }
            )
        )
    }

    // Créditos vencidos de clientes
    if (creditosVencidos.isNotEmpty()) {
        groups.add(
            NotificationGroup(
                id = "creditos-vencidos",
                title = "Créditos vencidos (${creditosVencidos.size})",
                icon = Icons.Default.CreditCard,
                color = Color(0xFFDC2626),
                items = creditosVencidos.map { c ->
                    NotificationItem(
                        id = "credito-${c.id}",
                        title = c.cliente?.nombre ?: "Cliente sin nombre",
                        subtitle = "Pendiente: ${formatCop(c.montoPendiente)}",
                        category = "Cliente"
                    )
                }
            )
        )
    }

    // Créditos de proveedores vencidos o próximos a vencer
    val ahora = System.currentTimeMillis()
    val dosDias = 2 * 24 * 60 * 60 * 1000L
    val proveedoresAlerta = creditosProveedores.filter { cp ->
        if (cp.montoPendiente <= 0) return@filter false
        val estado = cp.estado.lowercase()
        if (estado == "vencido") return@filter true
        val fv = cp.fechaVencimiento ?: return@filter false
        try {
            val fecha = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).parse(fv.take(10))
            fecha != null && fecha.time <= ahora + dosDias
        } catch (_: Exception) { false }
    }

    if (proveedoresAlerta.isNotEmpty()) {
        groups.add(
            NotificationGroup(
                id = "proveedores-alertas",
                title = "Proveedores por vencer (${proveedoresAlerta.size})",
                icon = Icons.Default.LocalShipping,
                color = Color(0xFFEA580C),
                items = proveedoresAlerta.map { cp ->
                    val nombreProv = cp.proveedorId?.let { proveedoresMap[it]?.nombre } ?: "Proveedor"
                    NotificationItem(
                        id = "proveedor-${cp.id}",
                        title = nombreProv,
                        subtitle = "Pendiente: ${formatCop(cp.montoPendiente)}",
                        category = "Proveedor"
                    )
                }
            )
        )
    }

    return groups
}

fun totalNotificationCount(groups: List<NotificationGroup>): Int {
    return groups.sumOf { it.items.size }
}

// ─── UI ───

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificacionesSheet(
    sheetState: SheetState,
    groups: List<NotificationGroup>,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Notifications, null,
                    Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    "Notificaciones",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                val total = totalNotificationCount(groups)
                if (total > 0) {
                    Spacer(Modifier.width(8.dp))
                    Badge(
                        containerColor = Color(0xFFDC2626),
                        contentColor = Color.White
                    ) {
                        Text("$total")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))

            if (groups.isEmpty()) {
                // Sin notificaciones
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.Notifications, null,
                        Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "No hay notificaciones",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Todo está al día",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            } else {
                groups.forEach { group ->
                    NotificationGroupSection(group)
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun NotificationGroupSection(group: NotificationGroup) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = group.color.copy(alpha = 0.06f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Group header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = CircleShape,
                    color = group.color.copy(alpha = 0.15f),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) {
                        Icon(group.icon, null, Modifier.size(18.dp), tint = group.color)
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    group.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = group.color
                )
            }

            Spacer(Modifier.height(10.dp))

            // Items
            group.items.forEachIndexed { index, item ->
                if (index > 0) {
                    HorizontalDivider(
                        color = group.color.copy(alpha = 0.1f),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        group.icon, null,
                        Modifier.size(16.dp),
                        tint = group.color.copy(alpha = 0.6f)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            item.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "${item.category} • ${item.subtitle}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
