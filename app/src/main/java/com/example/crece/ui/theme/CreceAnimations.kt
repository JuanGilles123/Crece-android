package com.example.crece.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.Spring.DampingRatioMediumBouncy
import androidx.compose.animation.core.Spring.StiffnessLow
import androidx.compose.animation.core.Spring.StiffnessMedium
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring

/**
 * Especificaciones de animación compartidas para una interfaz fluida y consistente.
 * Uso: CreceAnimations.mediumSpring, CreceAnimations.fadeTween, etc.
 */
object CreceAnimations {

    // Duraciones estándar (ms)
    const val DURATION_FAST = 200
    const val DURATION_NORMAL = 320
    const val DURATION_MEDIUM = 400
    const val DURATION_SLOW = 500

    // Springs fluidos
    val fluidSpring = spring<Float>(
        dampingRatio = 0.8f,
        stiffness = StiffnessMedium
    )
    val gentleSpring = spring<Float>(
        dampingRatio = DampingRatioMediumBouncy,
        stiffness = StiffnessLow
    )
    val snappySpring = spring<Float>(
        dampingRatio = 0.65f,
        stiffness = 400f
    )

    // Tweens para fades y transiciones simples
    val fadeFast = tween<Float>(durationMillis = DURATION_FAST)
    val fadeNormal = tween<Float>(durationMillis = DURATION_NORMAL)
    val fadeMedium = tween<Float>(durationMillis = DURATION_MEDIUM)

    // Delays para stagger (lista de elementos)
    const val STAGGER_DELAY = 40
}
