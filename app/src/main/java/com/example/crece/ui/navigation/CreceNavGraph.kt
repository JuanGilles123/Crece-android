package com.example.crece.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.crece.ui.auth.AuthViewModel
import com.example.crece.ui.screens.auth.AccesoEmpleadosScreen
import com.example.crece.ui.screens.auth.ConfirmacionCorreoScreen
import com.example.crece.ui.screens.auth.LoginScreen
import com.example.crece.ui.screens.auth.RecuperarScreen
import com.example.crece.ui.screens.auth.RegistroScreen
import com.example.crece.ui.screens.dashboard.DashboardScaffold
import com.example.crece.ui.screens.home.HomeScreen
import com.example.crece.ui.screens.splash.SplashScreen
import com.example.crece.ui.theme.CreceAnimations
import com.example.crece.util.NotificationCheckWorker
import androidx.compose.ui.platform.LocalContext

object Routes {
    const val Splash = "splash"
    const val Home = "home"
    const val Login = "login"
    const val Registro = "registro"
    const val Recuperar = "recuperar"
    const val ConfirmacionCorreo = "confirmacion_correo"
    const val AccesoEmpleados = "acceso_empleados"
    const val Dashboard = "dashboard"
}

@Composable
fun CreceNavGraph(
    authViewModel: AuthViewModel,
    navController: NavHostController = rememberNavController()
) {
    val authState by authViewModel.state.collectAsState()

    LaunchedEffect(authState.isLoading, authState.isLoggedIn) {
        if (authState.isLoading) return@LaunchedEffect
        if (authState.isLoggedIn) {
            val cur = navController.currentBackStackEntry?.destination?.route
            if (cur == Routes.Home || cur == Routes.Splash || cur == null) {
                navController.navigate(Routes.Dashboard) {
                    popUpTo(Routes.Home) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.Splash,
        enterTransition = {
            fadeIn(animationSpec = tween(CreceAnimations.DURATION_NORMAL)) +
                slideInHorizontally(
                    initialOffsetX = { it },
                    animationSpec = tween(CreceAnimations.DURATION_NORMAL)
                )
        },
        exitTransition = {
            fadeOut(animationSpec = tween(CreceAnimations.DURATION_NORMAL)) +
                slideOutHorizontally(
                    targetOffsetX = { -it },
                    animationSpec = tween(CreceAnimations.DURATION_NORMAL)
                )
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(CreceAnimations.DURATION_NORMAL)) +
                slideInHorizontally(
                    initialOffsetX = { -it },
                    animationSpec = tween(CreceAnimations.DURATION_NORMAL)
                )
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(CreceAnimations.DURATION_NORMAL)) +
                slideOutHorizontally(
                    targetOffsetX = { it },
                    animationSpec = tween(CreceAnimations.DURATION_NORMAL)
                )
        }
    ) {
        composable(Routes.Splash) {
            SplashScreen(
                onFinished = {
                    navController.navigate(Routes.Home) {
                        popUpTo(Routes.Splash) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.Home) {
            HomeScreen(
                onNavigateToLogin = { navController.navigate(Routes.Login) },
                onNavigateToRegistro = { navController.navigate(Routes.Registro) }
            )
        }
        composable(Routes.Login) {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToRegistro = { navController.navigate(Routes.Registro) },
                onNavigateToRecuperar = { navController.navigate(Routes.Recuperar) },
                onNavigateToEmpleados = { navController.navigate(Routes.AccesoEmpleados) },
                onLoginSuccess = {
                    navController.navigate(Routes.Dashboard) { popUpTo(Routes.Home) { inclusive = true } }
                }
            )
        }
        composable(Routes.AccesoEmpleados) {
            AccesoEmpleadosScreen(
                onNavigateToLogin = { navController.popBackStack() }
            )
        }
        composable(Routes.Registro) {
            RegistroScreen(
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToLogin = { navController.navigate(Routes.Login) { popUpTo(Routes.Registro) { inclusive = true } } },
                onRegistroSuccess = {
                    navController.navigate(Routes.Dashboard) { popUpTo(Routes.Home) { inclusive = true } }
                },
                onNeedsEmailConfirmation = {
                    navController.navigate(Routes.ConfirmacionCorreo) {
                        popUpTo(Routes.Registro) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.ConfirmacionCorreo) {
            ConfirmacionCorreoScreen(
                onIrALogin = {
                    navController.navigate(Routes.Login) {
                        popUpTo(Routes.Home) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.Recuperar) {
            RecuperarScreen(
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Routes.Dashboard) {
            val ctx = LocalContext.current.applicationContext
            DashboardScaffold(
                authViewModel = authViewModel,
                onLogout = {
                    NotificationCheckWorker.cancel(ctx)
                    authViewModel.signOut()
                    navController.navigate(Routes.Home) { popUpTo(0) { inclusive = true } }
                }
            )
        }
    }
}
