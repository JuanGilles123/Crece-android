package com.example.crece.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import com.example.crece.util.formatCop
import kotlin.math.roundToInt

/**
 * Devuelve un String animado en formato COP que cuenta desde 0 hasta [targetValue].
 * Se puede usar directamente como parámetro `value` en FinCard, PremiumStatCard, etc.
 *
 * @param targetValue El valor Double al que se anima
 * @param durationMs Duración de la animación en ms (default 1200)
 */
@Composable
fun animatedCopValue(
    targetValue: Double,
    durationMs: Int = 1200
): String {
    val animatable = remember { Animatable(0f) }

    LaunchedEffect(targetValue) {
        animatable.snapTo(0f)
        animatable.animateTo(
            targetValue = targetValue.toFloat(),
            animationSpec = tween(
                durationMillis = durationMs,
                easing = FastOutSlowInEasing
            )
        )
    }

    return formatCop(animatable.value.toDouble())
}

/**
 * Devuelve un String animado de un entero que cuenta desde 0 hasta [targetValue].
 * Útil para contadores como "5 ventas", "12 cierres", etc.
 *
 * @param targetValue El valor Int al que se anima
 * @param durationMs Duración de la animación en ms (default 800)
 */
@Composable
fun animatedIntValue(
    targetValue: Int,
    durationMs: Int = 800
): String {
    val animatable = remember { Animatable(0f) }

    LaunchedEffect(targetValue) {
        animatable.snapTo(0f)
        animatable.animateTo(
            targetValue = targetValue.toFloat(),
            animationSpec = tween(
                durationMillis = durationMs,
                easing = FastOutSlowInEasing
            )
        )
    }

    return animatable.value.roundToInt().toString()
}

/**
 * Text composable con contador animado en formato COP.
 * Versión directa para usar en lugar de Text(formatCop(x), ...)
 */
@Composable
fun AnimatedCopText(
    targetValue: Double,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleLarge,
    color: Color = MaterialTheme.colorScheme.onSurface,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    durationMs: Int = 1200
) {
    val displayValue = animatedCopValue(targetValue, durationMs)
    Text(
        text = displayValue,
        modifier = modifier,
        style = style,
        color = color,
        maxLines = maxLines,
        overflow = overflow
    )
}

/**
 * Text composable con contador animado de enteros.
 * Versión directa para usar en lugar de Text("$count", ...)
 */
@Composable
fun AnimatedIntText(
    targetValue: Int,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleMedium,
    color: Color = MaterialTheme.colorScheme.onSurface,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    durationMs: Int = 800
) {
    val displayValue = animatedIntValue(targetValue, durationMs)
    Text(
        text = displayValue,
        modifier = modifier,
        style = style,
        color = color,
        maxLines = maxLines,
        overflow = overflow
    )
}
