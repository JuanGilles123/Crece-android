package com.example.crece.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.crece.ui.theme.PurpleEnd
import com.example.crece.ui.theme.PurpleStart
import com.example.crece.ui.theme.White
import com.example.crece.ui.theme.White90

@Composable
fun ConfirmacionCorreoScreen(
    onIrALogin: () -> Unit
) {
    val gradient = Brush.linearGradient(listOf(Color(0xFF667EEA), Color(0xFF764BA2)))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Email,
            contentDescription = null,
            tint = White,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        Text(
            text = "Revisa tu correo",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = White
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Te hemos enviado un enlace de confirmación a tu correo electrónico. Haz clic en el enlace para activar tu cuenta.",
            style = MaterialTheme.typography.bodyLarge,
            color = White90,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(40.dp))
        Button(
            onClick = onIrALogin,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = White)
        ) {
            Text("Ir a Iniciar sesión", color = Color(0xFF667EEA), fontWeight = FontWeight.SemiBold)
        }
    }
}
