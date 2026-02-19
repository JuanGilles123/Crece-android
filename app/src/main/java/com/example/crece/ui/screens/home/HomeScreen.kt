package com.example.crece.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crece.ui.theme.Amber400
import com.example.crece.ui.theme.Amber500
import com.example.crece.ui.theme.PurpleEnd
import com.example.crece.ui.theme.PurpleStart
import com.example.crece.ui.theme.White
import com.example.crece.ui.theme.White90
import com.example.crece.ui.theme.CreceAnimations
import com.example.crece.ui.theme.White20

@Composable
fun HomeScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToRegistro: () -> Unit
) {
    val gradient = Brush.linearGradient(listOf(PurpleStart, PurpleEnd))
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 28.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(tween(CreceAnimations.DURATION_NORMAL)) +
                    slideInVertically(
                        initialOffsetY = { it / 4 },
                        animationSpec = tween(CreceAnimations.DURATION_NORMAL)
                    ),
                exit = fadeOut(tween(CreceAnimations.DURATION_FAST))
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = White,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Text(
                        text = "Crece+",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = White,
                        fontSize = 36.sp,
                        maxLines = 1
                    )
                    Text(
                        text = "La plataforma más completa",
                        style = MaterialTheme.typography.titleMedium,
                        color = White90,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                    Text(
                        text = "para inventario, ventas y reportes. Diseñada para hacer crecer tu negocio.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = White90,
                        textAlign = TextAlign.Center,
                        lineHeight = 24.sp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(40.dp))
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(
                    animationSpec = tween(CreceAnimations.DURATION_NORMAL, delayMillis = 150)
                ) + slideInVertically(
                    initialOffsetY = { it / 3 },
                    animationSpec = tween(CreceAnimations.DURATION_NORMAL, delayMillis = 150)
                ),
                exit = fadeOut(tween(CreceAnimations.DURATION_FAST))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick = onNavigateToRegistro,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Amber500),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Text("Comenzar gratis", fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                    onClick = onNavigateToLogin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = White),
                    border = ButtonDefaults.outlinedButtonBorder.copy(brush = Brush.linearGradient(listOf(White20, White20)))
                ) {
                        Text("Iniciar sesión", fontWeight = FontWeight.Medium)
                    }
                }
            }
            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}
