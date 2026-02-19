package com.example.crece.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crece.R

@Composable
fun CreceLogo(
    modifier: Modifier = Modifier,
    planLabel: String? = null
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Crece",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                letterSpacing = (-0.5).sp
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
        // El "+" con gradiente
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF667EEA), Color(0xFF764BA2))
                    )
                )
                .padding(horizontal = 6.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "+",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                ),
                color = Color.White
            )
        }
        // Badge del plan
        if (planLabel != null) {
            val isVip = planLabel.contains("VIP", ignoreCase = true)
            val isPro = planLabel.contains("Profesional", ignoreCase = true) || planLabel.contains("Professional", ignoreCase = true)
            val isEnterprise = planLabel.contains("Empresarial", ignoreCase = true) || planLabel.contains("Enterprise", ignoreCase = true)
            val isPaid = isVip || isPro || isEnterprise

            val badgeBrush = when {
                isVip -> Brush.horizontalGradient(listOf(Color(0xFFD97706), Color(0xFFF59E0B)))
                isPro -> Brush.horizontalGradient(listOf(Color(0xFF667EEA), Color(0xFF764BA2)))
                isEnterprise -> Brush.horizontalGradient(listOf(Color(0xFF0EA5E9), Color(0xFF6366F1)))
                else -> Brush.horizontalGradient(listOf(Color(0xFF9CA3AF), Color(0xFF6B7280)))
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(badgeBrush)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    if (isPaid) {
                        Text(
                            text = "👑",
                            fontSize = 10.sp
                        )
                    }
                    Text(
                        text = if (isVip) "VIP" else planLabel.replace("Plan ", ""),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = Color.White
                    )
                }
            }
        }
    }
}
