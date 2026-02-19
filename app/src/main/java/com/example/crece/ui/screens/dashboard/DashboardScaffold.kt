package com.example.crece.ui.screens.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.crece.ui.auth.AuthViewModel
import com.example.crece.ui.components.CreceBottomBar
import com.example.crece.ui.components.CreceBottomBarItem
import com.example.crece.ui.components.CreceLogo
import com.example.crece.ui.components.CreceMotionTransitions
import com.example.crece.ui.components.AnimatedScreenWrapper
import com.example.crece.ui.components.NotificacionesSheet
import com.example.crece.ui.components.buildNotificationGroups
import com.example.crece.ui.components.totalNotificationCount
import com.example.crece.ui.theme.CreceAnimations
import com.example.crece.ui.theme.White
import com.example.crece.data.repository.ProductosRepository
import com.example.crece.data.repository.PedidosRepository
import com.example.crece.data.repository.CreditosRepository
import com.example.crece.data.repository.EgresosRepository
import com.example.crece.data.models.Producto
import com.example.crece.data.models.Credito
import com.example.crece.data.models.CreditoProveedor
import com.example.crece.data.models.Proveedor
import com.example.crece.ui.components.NotificationGroup
import com.example.crece.util.NotificationCheckWorker
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext

sealed class DashboardRoute(val route: String, val label: String, val icon: ImageVector) {
    data object Home : DashboardRoute("dashboard_home", "Inicio", Icons.Default.BarChart)
    data object Caja : DashboardRoute("dashboard_caja", "Caja", Icons.Default.CreditCard)
    data object Inventario : DashboardRoute("dashboard_inventario", "Inventario", Icons.Default.Inventory)
    data object Pedidos : DashboardRoute("dashboard_pedidos", "Pedidos", Icons.Default.Assignment)
    data object Reportes : DashboardRoute("dashboard_reportes", "Reportes", Icons.AutoMirrored.Filled.TrendingUp)
    data object Perfil : DashboardRoute("dashboard_perfil", "Perfil", Icons.Default.Person)
}

object CajaSubRoutes {
    const val CAJA = "dashboard_caja"
    const val VENTA_RAPIDA = "dashboard_venta_rapida"
    const val HISTORIAL_VENTAS = "dashboard_historial_ventas"
    const val CIERRE_CAJA = "dashboard_cierre_caja"
    const val HISTORIAL_CIERRES = "dashboard_historial_cierres"
    const val CONSULTAR_PRECIO = "dashboard_consultar_precio"
    val ALL = setOf(CAJA, VENTA_RAPIDA, HISTORIAL_VENTAS, CIERRE_CAJA, HISTORIAL_CIERRES, CONSULTAR_PRECIO)
}

object InventarioSubRoutes {
    const val PRODUCTOS = "dashboard_inventario_productos"
    const val TOPPINGS = "dashboard_inventario_toppings"
    const val CLIENTES = "dashboard_inventario_clientes"
    const val CREDITOS = "dashboard_inventario_creditos"
    val ALL = setOf(PRODUCTOS, TOPPINGS, CLIENTES, CREDITOS)
}

object PedidosSubRoutes {
    const val TOMAR_PEDIDO = "dashboard_pedidos_tomar"
    const val GESTION_MESAS = "dashboard_pedidos_mesas"
    const val PANEL_COCINA = "dashboard_pedidos_cocina"
    val ALL = setOf(TOMAR_PEDIDO, GESTION_MESAS, PANEL_COCINA)
}

object ReportesSubRoutes {
    const val RESUMEN_VENTAS = "dashboard_resumen_ventas"
    const val ANALYTICS = "dashboard_analytics"
    const val EGRESOS = "dashboard_egresos"
    val ALL = setOf(RESUMEN_VENTAS, ANALYTICS, EGRESOS)
}

data class CajaOpcion(val route: String, val label: String, val icon: ImageVector)

data class InventarioOpcion(val route: String, val label: String, val icon: ImageVector)

data class PedidosOpcion(val route: String, val label: String, val icon: ImageVector)

private val CAJA_OPCIONES = listOf(
    CajaOpcion(CajaSubRoutes.CAJA, "Caja", Icons.Default.ShoppingCart),
    CajaOpcion(CajaSubRoutes.VENTA_RAPIDA, "Venta Rápida", Icons.Default.Speed),
    CajaOpcion(CajaSubRoutes.HISTORIAL_VENTAS, "Historial de Ventas", Icons.Default.History),
    CajaOpcion(CajaSubRoutes.CIERRE_CAJA, "Cierre de Caja", Icons.Default.Calculate),
    CajaOpcion(CajaSubRoutes.HISTORIAL_CIERRES, "Historial de Cierres", Icons.Default.Receipt),
)

private val INVENTARIO_OPCIONES = listOf(
    InventarioOpcion(InventarioSubRoutes.PRODUCTOS, "Productos", Icons.Default.Inventory),
    InventarioOpcion(InventarioSubRoutes.TOPPINGS, "Toppings", Icons.Default.Restaurant),
    InventarioOpcion(InventarioSubRoutes.CLIENTES, "Clientes", Icons.Default.Person),
    InventarioOpcion(InventarioSubRoutes.CREDITOS, "Gestión de Créditos", Icons.Default.CreditCard),
)

private val PEDIDOS_OPCIONES = listOf(
    PedidosOpcion(PedidosSubRoutes.TOMAR_PEDIDO, "Tomar Pedido", Icons.Default.Add),
    PedidosOpcion(PedidosSubRoutes.GESTION_MESAS, "Gestión de Mesas", Icons.Default.Restaurant),
    PedidosOpcion(PedidosSubRoutes.PANEL_COCINA, "Panel Cocina", Icons.Default.Restaurant),
)

private val REPORTES_OPCIONES = listOf(
    InventarioOpcion(ReportesSubRoutes.RESUMEN_VENTAS, "Resumen de Ventas", Icons.Default.BarChart),
    InventarioOpcion(ReportesSubRoutes.ANALYTICS, "Analytics", Icons.AutoMirrored.Filled.TrendingUp),
    InventarioOpcion(ReportesSubRoutes.EGRESOS, "Egresos y Compras", Icons.Default.MoneyOff),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CajaOpcionesBottomSheet(
    sheetState: SheetState,
    onDismiss: () -> Unit,
    onOpcionSelected: (String) -> Unit
) {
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
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(animationSpec = tween(CreceAnimations.DURATION_NORMAL)) + slideInVertically(
                    initialOffsetY = { -it / 4 },
                    animationSpec = tween(CreceAnimations.DURATION_NORMAL)
                ),
                exit = fadeOut(animationSpec = tween(CreceAnimations.DURATION_FAST))
            ) {
                Text(
                    "Opciones de Caja",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                )
            }
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(animationSpec = tween(CreceAnimations.DURATION_NORMAL, delayMillis = 100)),
                exit = fadeOut(animationSpec = tween(CreceAnimations.DURATION_FAST))
            ) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            }
            CAJA_OPCIONES.forEachIndexed { index, opcion ->
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(animationSpec = tween(CreceAnimations.DURATION_NORMAL, delayMillis = index * CreceAnimations.STAGGER_DELAY)) +
                            slideInVertically(
                                initialOffsetY = { it / 2 },
                                animationSpec = tween(CreceAnimations.DURATION_NORMAL, delayMillis = index * CreceAnimations.STAGGER_DELAY)
                            ) +
                            scaleIn(
                                initialScale = 0.9f,
                                animationSpec = tween(CreceAnimations.DURATION_NORMAL, delayMillis = index * CreceAnimations.STAGGER_DELAY)
                            ),
                    exit = fadeOut(animationSpec = tween(CreceAnimations.DURATION_FAST)) +
                            slideOutVertically(animationSpec = tween(CreceAnimations.DURATION_FAST)) +
                            scaleOut(targetScale = 0.9f, animationSpec = tween(CreceAnimations.DURATION_FAST))
                ) {
                    OpcionItemAnimated(
                        opcion = opcion,
                        index = index,
                        onOpcionSelected = {
                            onOpcionSelected(opcion.route)
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PedidosOpcionesBottomSheet(
    sheetState: SheetState,
    currentRoute: String?,
    onDismiss: () -> Unit,
    onOpcionSelected: (String) -> Unit
) {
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
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(animationSpec = tween(CreceAnimations.DURATION_NORMAL)) + slideInVertically(
                    initialOffsetY = { -it / 4 },
                    animationSpec = tween(CreceAnimations.DURATION_NORMAL)
                ),
                exit = fadeOut(animationSpec = tween(CreceAnimations.DURATION_FAST))
            ) {
                Text(
                    "Opciones de Pedidos",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                )
            }
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(animationSpec = tween(CreceAnimations.DURATION_NORMAL, delayMillis = 100)),
                exit = fadeOut(animationSpec = tween(CreceAnimations.DURATION_FAST))
            ) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            }
            PEDIDOS_OPCIONES.forEachIndexed { index, opcion ->
                val isSelected = currentRoute == opcion.route || (currentRoute == DashboardRoute.Pedidos.route && opcion.route == PedidosSubRoutes.TOMAR_PEDIDO)
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(animationSpec = tween(CreceAnimations.DURATION_NORMAL, delayMillis = index * CreceAnimations.STAGGER_DELAY)) +
                            slideInVertically(
                                initialOffsetY = { it / 2 },
                                animationSpec = tween(CreceAnimations.DURATION_NORMAL, delayMillis = index * CreceAnimations.STAGGER_DELAY)
                            ) +
                            scaleIn(
                                initialScale = 0.9f,
                                animationSpec = tween(CreceAnimations.DURATION_NORMAL, delayMillis = index * CreceAnimations.STAGGER_DELAY)
                            ),
                    exit = fadeOut(animationSpec = tween(CreceAnimations.DURATION_FAST)) +
                            slideOutVertically(animationSpec = tween(CreceAnimations.DURATION_FAST)) +
                            scaleOut(targetScale = 0.9f, animationSpec = tween(CreceAnimations.DURATION_FAST))
                ) {
                    OpcionItemAnimated(
                        opcion = opcion,
                        index = index,
                        isSelected = isSelected,
                        onOpcionSelected = {
                            onOpcionSelected(opcion.route)
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReportesOpcionesBottomSheet(
    sheetState: SheetState,
    currentRoute: String?,
    isVip: Boolean,
    onDismiss: () -> Unit,
    onOpcionSelected: (String) -> Unit
) {
    // Filtrar Analytics si el usuario no es VIP
    val opcionesFiltradas = if (isVip) REPORTES_OPCIONES else REPORTES_OPCIONES.filter { it.route != ReportesSubRoutes.ANALYTICS }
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
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(animationSpec = tween(CreceAnimations.DURATION_NORMAL)) + slideInVertically(
                    initialOffsetY = { -it / 4 },
                    animationSpec = tween(CreceAnimations.DURATION_NORMAL)
                ),
                exit = fadeOut(animationSpec = tween(CreceAnimations.DURATION_FAST))
            ) {
                Text(
                    "Opciones de Reportes",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                )
            }
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(animationSpec = tween(CreceAnimations.DURATION_NORMAL, delayMillis = 100)),
                exit = fadeOut(animationSpec = tween(CreceAnimations.DURATION_FAST))
            ) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            }
            opcionesFiltradas.forEachIndexed { index, opcion ->
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(animationSpec = tween(CreceAnimations.DURATION_NORMAL, delayMillis = index * CreceAnimations.STAGGER_DELAY)) +
                            slideInVertically(
                                initialOffsetY = { it / 2 },
                                animationSpec = tween(CreceAnimations.DURATION_NORMAL, delayMillis = index * CreceAnimations.STAGGER_DELAY)
                            ) +
                            scaleIn(
                                initialScale = 0.9f,
                                animationSpec = tween(CreceAnimations.DURATION_NORMAL, delayMillis = index * CreceAnimations.STAGGER_DELAY)
                            ),
                    exit = fadeOut(animationSpec = tween(CreceAnimations.DURATION_FAST)) +
                            slideOutVertically(animationSpec = tween(CreceAnimations.DURATION_FAST)) +
                            scaleOut(targetScale = 0.9f, animationSpec = tween(CreceAnimations.DURATION_FAST))
                ) {
                    OpcionItemAnimated(
                        opcion = opcion,
                        index = index,
                        onOpcionSelected = {
                            onOpcionSelected(opcion.route)
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InventarioOpcionesBottomSheet(
    sheetState: SheetState,
    currentRoute: String?,
    onDismiss: () -> Unit,
    onOpcionSelected: (String) -> Unit
) {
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
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(animationSpec = tween(CreceAnimations.DURATION_NORMAL)) + slideInVertically(
                    initialOffsetY = { -it / 4 },
                    animationSpec = tween(CreceAnimations.DURATION_NORMAL)
                ),
                exit = fadeOut(animationSpec = tween(CreceAnimations.DURATION_FAST))
            ) {
                Text(
                    "Opciones de Inventario",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                )
            }
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(animationSpec = tween(CreceAnimations.DURATION_NORMAL, delayMillis = 100)),
                exit = fadeOut(animationSpec = tween(CreceAnimations.DURATION_FAST))
            ) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            }
            INVENTARIO_OPCIONES.forEachIndexed { index, opcion ->
                val isSelected = currentRoute == opcion.route || (currentRoute == DashboardRoute.Inventario.route && opcion.route == InventarioSubRoutes.PRODUCTOS)
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(animationSpec = tween(CreceAnimations.DURATION_NORMAL, delayMillis = index * CreceAnimations.STAGGER_DELAY)) +
                            slideInVertically(
                                initialOffsetY = { it / 2 },
                                animationSpec = tween(CreceAnimations.DURATION_NORMAL, delayMillis = index * CreceAnimations.STAGGER_DELAY)
                            ) +
                            scaleIn(
                                initialScale = 0.9f,
                                animationSpec = tween(CreceAnimations.DURATION_NORMAL, delayMillis = index * CreceAnimations.STAGGER_DELAY)
                            ),
                    exit = fadeOut(animationSpec = tween(CreceAnimations.DURATION_FAST)) +
                            slideOutVertically(animationSpec = tween(CreceAnimations.DURATION_FAST)) +
                            scaleOut(targetScale = 0.9f, animationSpec = tween(CreceAnimations.DURATION_FAST))
                ) {
                    OpcionItemAnimated(
                        opcion = opcion,
                        index = index,
                        isSelected = isSelected,
                        onOpcionSelected = {
                            onOpcionSelected(opcion.route)
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScaffold(
    authViewModel: AuthViewModel,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    var showCajaOpciones by remember { mutableStateOf(false) }
    var showInventarioOpciones by remember { mutableStateOf(false) }
    var showPedidosOpciones by remember { mutableStateOf(false) }
    var showReportesOpciones by remember { mutableStateOf(false) }
    val cajaSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val inventarioSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val pedidosSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val reportesSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    
    // Notificaciones
    var showNotificaciones by remember { mutableStateOf(false) }
    val notificacionesSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var notificationGroups by remember { mutableStateOf<List<NotificationGroup>>(emptyList()) }
    var notifLoadKey by remember { mutableStateOf(0) }
    val appContext = LocalContext.current.applicationContext
    // Obtener el tipo de negocio y configuración de pedidos
    val organization = authViewModel.state.value.organization
    val businessType = organization?.businessType
    val pedidosHabilitados = organization?.pedidosHabilitados ?: false
    // La sección de Pedidos se muestra solo si es negocio de comida Y está habilitado desde la web
    val mostrarPedidos = businessType == "food" && pedidosHabilitados
    
    // Cargar datos para notificaciones
    val orgId = organization?.id
    LaunchedEffect(orgId, notifLoadKey) {
        if (orgId != null) {
            try {
                // Programar chequeo periódico de notificaciones del sistema
                NotificationCheckWorker.schedule(appContext, orgId)
                
                val productos = ProductosRepository.fetchProductos(orgId)
                val creditosVencidos = CreditosRepository.fetchCreditos(orgId, "vencido")
                val creditosProv = EgresosRepository.fetchCreditosProveedores(orgId)
                val proveedores = EgresosRepository.fetchProveedores(orgId)
                val proveedoresMap = proveedores.associateBy { it.id }
                // Cargar pedidos pendientes (para notificaciones)
                val pedidosPend = if (mostrarPedidos) {
                    try { PedidosRepository.fetchPedidos(orgId) } catch (_: Exception) { emptyList() }
                } else emptyList()
                notificationGroups = buildNotificationGroups(
                    productos = productos,
                    creditosVencidos = creditosVencidos,
                    creditosProveedores = creditosProv,
                    proveedoresMap = proveedoresMap,
                    pedidosPendientes = pedidosPend
                )
            } catch (_: Exception) { }
        }
    }
    // Construir lista de items dinámicamente según la configuración
    val baseItems = mutableListOf<DashboardRoute>().apply {
        add(DashboardRoute.Home)
        add(DashboardRoute.Inventario)
        if (mostrarPedidos) {
            add(DashboardRoute.Pedidos)
        }
        add(DashboardRoute.Caja)
        add(DashboardRoute.Reportes)
        add(DashboardRoute.Perfil)
    }
    val items = baseItems.toList()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route
    val selectedRoute = when {
        currentRoute in CajaSubRoutes.ALL -> DashboardRoute.Caja.route
        currentRoute in InventarioSubRoutes.ALL -> DashboardRoute.Inventario.route
        currentRoute in PedidosSubRoutes.ALL -> DashboardRoute.Pedidos.route
        currentRoute in ReportesSubRoutes.ALL -> DashboardRoute.Reportes.route
        else -> currentRoute
    }
    val bottomItems = items.map { r ->
        CreceBottomBarItem(
            route = r.route,
            label = r.label,
            icon = r.icon
        )
    }

    if (showCajaOpciones) {
        CajaOpcionesBottomSheet(
            sheetState = cajaSheetState,
            onDismiss = { showCajaOpciones = false },
            onOpcionSelected = { route ->
                navController.navigate(route) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = false }
                    launchSingleTop = true
                    restoreState = false
                }
            }
        )
    }
    if (showInventarioOpciones) {
        InventarioOpcionesBottomSheet(
            sheetState = inventarioSheetState,
            currentRoute = currentRoute,
            onDismiss = { showInventarioOpciones = false },
            onOpcionSelected = { route ->
                navController.navigate(route) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = false }
                    launchSingleTop = true
                    restoreState = false
                }
            }
        )
    }
    if (showPedidosOpciones) {
        PedidosOpcionesBottomSheet(
            sheetState = pedidosSheetState,
            currentRoute = currentRoute,
            onDismiss = { showPedidosOpciones = false },
            onOpcionSelected = { route ->
                navController.navigate(route) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = false }
                    launchSingleTop = true
                    restoreState = false
                }
            }
        )
    }
    if (showReportesOpciones) {
        ReportesOpcionesBottomSheet(
            sheetState = reportesSheetState,
            currentRoute = currentRoute,
            isVip = authViewModel.state.value.isVip,
            onDismiss = { showReportesOpciones = false },
            onOpcionSelected = { route ->
                navController.navigate(route) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = false }
                    launchSingleTop = true
                    restoreState = false
                }
            }
        )
    }
    if (showNotificaciones) {
        NotificacionesSheet(
            sheetState = notificacionesSheetState,
            groups = notificationGroups,
            onDismiss = { showNotificaciones = false }
        )
    }

    Scaffold(
        containerColor = White,
        topBar = {
            val isVip = authViewModel.state.value.isVip
            val subPlan = authViewModel.state.value.subscriptionPlan
            val planLabel = when {
                isVip -> "Acceso VIP"
                subPlan?.slug?.lowercase() == "professional" -> "Plan Profesional"
                subPlan?.slug?.lowercase() == "enterprise" || subPlan?.slug?.lowercase() == "empresarial" -> "Plan Empresarial"
                subPlan != null && subPlan.name != "Gratis" -> "Plan ${subPlan.name}"
                else -> null // No mostrar badge para plan gratuito
            }
            TopAppBar(
                title = { CreceLogo(planLabel = planLabel) },
                actions = {
                    if (currentRoute != DashboardRoute.Perfil.route) {
                        val notifCount = totalNotificationCount(notificationGroups)
                        IconButton(onClick = {
                            // Recargar notificaciones al abrir
                            notifLoadKey++
                            showNotificaciones = true
                        }) {
                            BadgedBox(
                                badge = {
                                    if (notifCount > 0) {
                                        Badge(
                                            containerColor = Color(0xFFDC2626),
                                            contentColor = Color.White
                                        ) {
                                            Text("$notifCount")
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    Icons.Default.Notifications,
                                    contentDescription = "Notificaciones"
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            CreceBottomBar(
                items = bottomItems,
                selectedRoute = selectedRoute,
                onItemClick = { route ->
                    when (route) {
                        DashboardRoute.Caja.route -> showCajaOpciones = true
                        DashboardRoute.Inventario.route -> showInventarioOpciones = true
                        DashboardRoute.Pedidos.route -> showPedidosOpciones = true
                        DashboardRoute.Reportes.route -> showReportesOpciones = true
                        else -> navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = false }
                            launchSingleTop = true
                            restoreState = false
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            NavHost(
                navController = navController,
                startDestination = DashboardRoute.Home.route,
                modifier = Modifier.fillMaxSize(),
                enterTransition = {
                    CreceMotionTransitions.navEnterTransition
                },
                exitTransition = {
                    CreceMotionTransitions.navExitTransition
                },
                popEnterTransition = {
                    CreceMotionTransitions.navPopEnterTransition
                },
                popExitTransition = {
                    CreceMotionTransitions.navPopExitTransition
                }
            ) {
                composable(DashboardRoute.Home.route) {
                    AnimatedScreenWrapper {
                    DashboardHomeContent(
                        authViewModel = authViewModel,
                        onNavigateTo = { route ->
                            when (route) {
                                DashboardRoute.Caja.route -> showCajaOpciones = true
                                DashboardRoute.Inventario.route -> showInventarioOpciones = true
                                DashboardRoute.Pedidos.route -> showPedidosOpciones = true
                                DashboardRoute.Reportes.route -> showReportesOpciones = true
                                else -> navController.navigate(route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = false }
                                    launchSingleTop = true
                                    restoreState = false
                                }
                            }
                        }
                    )
                    }
                }
                composable(DashboardRoute.Caja.route) {
                    AnimatedScreenWrapper { CajaContent(authViewModel = authViewModel) }
                }
                composable(CajaSubRoutes.VENTA_RAPIDA) {
                    AnimatedScreenWrapper { VentaRapidaContent(authViewModel = authViewModel) }
                }
                composable(CajaSubRoutes.HISTORIAL_VENTAS) {
                    AnimatedScreenWrapper { HistorialVentasContent(authViewModel = authViewModel) }
                }
                composable(CajaSubRoutes.CIERRE_CAJA) {
                    AnimatedScreenWrapper { CierreCajaContent(authViewModel = authViewModel, currentRoute = currentRoute) }
                }
                composable(CajaSubRoutes.HISTORIAL_CIERRES) {
                    AnimatedScreenWrapper { HistorialCierresContent(authViewModel = authViewModel) }
                }
                composable(CajaSubRoutes.CONSULTAR_PRECIO) {
                    AnimatedScreenWrapper { ConsultarPrecioContent(authViewModel = authViewModel) }
                }
                composable(DashboardRoute.Inventario.route) {
                    AnimatedScreenWrapper { InventarioContent(authViewModel = authViewModel) }
                }
                composable(InventarioSubRoutes.PRODUCTOS) {
                    AnimatedScreenWrapper { InventarioContent(authViewModel = authViewModel) }
                }
                composable(InventarioSubRoutes.TOPPINGS) {
                    AnimatedScreenWrapper { ToppingsContent(authViewModel = authViewModel) }
                }
                composable(InventarioSubRoutes.CLIENTES) {
                    AnimatedScreenWrapper { ClientesContent(authViewModel = authViewModel) }
                }
                composable(InventarioSubRoutes.CREDITOS) {
                    AnimatedScreenWrapper { CreditosContent(authViewModel = authViewModel) }
                }
                composable(DashboardRoute.Pedidos.route) {
                    AnimatedScreenWrapper { PedidosSubPlaceholderContent("Tomar Pedido", "Gestiona y toma pedidos de tus clientes") }
                }
                composable(PedidosSubRoutes.TOMAR_PEDIDO) {
                    AnimatedScreenWrapper {
                    TomarPedidoContent(
                        authViewModel = authViewModel,
                        onNavigateToGestionMesas = {
                            navController.navigate(PedidosSubRoutes.GESTION_MESAS) {
                                launchSingleTop = true
                            }
                        },
                        onNavigateToCaja = {
                            navController.navigate(DashboardRoute.Caja.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = false }
                                launchSingleTop = true
                                restoreState = false
                            }
                        }
                    )
                    }
                }
                composable(PedidosSubRoutes.GESTION_MESAS) {
                    AnimatedScreenWrapper { GestionMesasContent(authViewModel = authViewModel) }
                }
                composable(PedidosSubRoutes.PANEL_COCINA) {
                    AnimatedScreenWrapper { PanelCocinaContent(authViewModel = authViewModel) }
                }
                composable(DashboardRoute.Reportes.route) {
                    AnimatedScreenWrapper { ResumenVentasContent(authViewModel = authViewModel) }
                }
                composable(ReportesSubRoutes.RESUMEN_VENTAS) {
                    AnimatedScreenWrapper { ResumenVentasContent(authViewModel = authViewModel) }
                }
                composable(ReportesSubRoutes.ANALYTICS) {
                    AnimatedScreenWrapper {
                    if (authViewModel.state.value.isVip) {
                        ReportesSubPlaceholderContent("Analytics", "Analytics de plataforma")
                    } else {
                        VipOnlyContent("Analytics")
                    }
                    }
                }
                composable(ReportesSubRoutes.EGRESOS) {
                    AnimatedScreenWrapper { EgresosContent(authViewModel = authViewModel) }
                }
                composable(DashboardRoute.Perfil.route) {
                    AnimatedScreenWrapper { PerfilContent(authViewModel = authViewModel, onLogout = onLogout) }
                }
            }
        }
    }
}

@Composable
private fun ReportesSubPlaceholderContent(titulo: String, descripcion: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            titulo,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 12.dp),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        )
        Text(
            descripcion,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            "Próximamente",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}

@Composable
private fun VipOnlyContent(featureName: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.AccountBalance,
            contentDescription = null,
            modifier = Modifier.padding(bottom = 16.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        )
        Text(
            featureName,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Esta función está disponible exclusivamente para usuarios VIP.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 32.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Actualiza tu plan para acceder",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun OpcionItemAnimated(
    opcion: CajaOpcion,
    index: Int,
    onOpcionSelected: () -> Unit
) {
    OpcionItemAnimatedInternal(
        icon = opcion.icon,
        label = opcion.label,
        index = index,
        isSelected = false,
        onOpcionSelected = onOpcionSelected
    )
}

@Composable
private fun OpcionItemAnimated(
    opcion: InventarioOpcion,
    index: Int,
    isSelected: Boolean = false,
    onOpcionSelected: () -> Unit
) {
    OpcionItemAnimatedInternal(
        icon = opcion.icon,
        label = opcion.label,
        index = index,
        isSelected = isSelected,
        onOpcionSelected = onOpcionSelected
    )
}

@Composable
private fun OpcionItemAnimated(
    opcion: PedidosOpcion,
    index: Int,
    isSelected: Boolean = false,
    onOpcionSelected: () -> Unit
) {
    OpcionItemAnimatedInternal(
        icon = opcion.icon,
        label = opcion.label,
        index = index,
        isSelected = isSelected,
        onOpcionSelected = onOpcionSelected
    )
}

@Composable
private fun OpcionItemAnimatedInternal(
    icon: ImageVector,
    label: String,
    index: Int,
    isSelected: Boolean,
    onOpcionSelected: () -> Unit
) {
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.4f, stiffness = 400f),
        label = "scale"
    )
    val backgroundColor by animateColorAsState(
        targetValue = when {
            isSelected -> Color(0xFFF0F4FF)
            isPressed -> Color(0xFFF8F9FC)
            else -> Color.Transparent
        },
        animationSpec = tween(CreceAnimations.DURATION_FAST),
        label = "backgroundColor"
    )
    val iconBgColor by animateColorAsState(
        targetValue = if (isSelected) Color(0xFF667EEA) else Color(0xFFF0F4FF),
        animationSpec = tween(CreceAnimations.DURATION_FAST),
        label = "iconBgColor"
    )
    val iconTintColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else Color(0xFF667EEA),
        animationSpec = tween(CreceAnimations.DURATION_FAST),
        label = "iconTintColor"
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) Color(0xFF667EEA) else Color(0xFF1E293B),
        animationSpec = tween(CreceAnimations.DURATION_FAST),
        label = "textColor"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .background(backgroundColor, RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                view.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK)
                onOpcionSelected()
            }
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(iconBgColor, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = iconTintColor
            )
        }
        Text(
            label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = textColor
        )
    }
}

@Composable
private fun PedidosSubPlaceholderContent(titulo: String, descripcion: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            titulo,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(8.dp))
        Text(
            descripcion,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(32.dp))
        Text(
            "Funcionalidad próximamente disponible",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}
