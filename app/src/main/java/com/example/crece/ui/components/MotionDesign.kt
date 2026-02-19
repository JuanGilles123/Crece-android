package com.example.crece.ui.components

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ═══════════════════════════════════════════════════════════════
// 🎯 CRECE+ MOTION DESIGN SYSTEM
// Micro-interacciones y animaciones que hacen la app "viva"
// ═══════════════════════════════════════════════════════════════

/**
 * Bounce Click: Efecto de rebote al presionar, como iOS.
 * La tarjeta/botón se encoge ligeramente al presionar y rebota al soltar.
 * Incluye feedback háptico sutil.
 *
 * Uso: Modifier.bounceClick { onClick() }
 */
fun Modifier.bounceClick(
    scaleDown: Float = 0.95f,
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val view = LocalView.current
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) scaleDown else 1f,
        animationSpec = spring(
            dampingRatio = 0.4f,
            stiffness = 400f
        ),
        label = "bounceScale"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(enabled) {
            if (!enabled) return@pointerInput
            detectTapGestures(
                onPress = {
                    isPressed = true
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    tryAwaitRelease()
                    isPressed = false
                },
                onTap = {
                    onClick()
                }
            )
        }
}

/**
 * Press & Hold effect: Escala continua mientras se mantiene presionado.
 * Más agresivo que bounceClick — para elementos interactivos primarios.
 *
 * Uso: Modifier.pressEffect(interactionSource)
 */
fun Modifier.pressEffect(
    interactionSource: MutableInteractionSource,
    pressScale: Float = 0.92f
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.5f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "pressScale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Shimmer Effect: Brillo que recorre el componente de izq a der.
 * Ideal para estados de carga o para dar un efecto "premium" a tarjetas.
 *
 * Uso: Modifier.shimmerEffect()
 */
fun Modifier.shimmerEffect(
    shimmerColor: Color = Color.White.copy(alpha = 0.3f),
    durationMillis: Int = 1500
): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerTranslate"
    )

    this.drawWithContent {
        drawContent()
        val width = size.width
        val height = size.height
        val shimmerStart = translateAnim * width
        val shimmerBrush = Brush.linearGradient(
            colors = listOf(
                Color.Transparent,
                shimmerColor,
                Color.Transparent
            ),
            start = Offset(shimmerStart, 0f),
            end = Offset(shimmerStart + width * 0.5f, height)
        )
        drawRect(brush = shimmerBrush)
    }
}

/**
 * Pulse Glow: Efecto de respiración luminosa.
 * Escala suavemente entre 1.0 y 1.05 con alpha pulsante.
 *
 * Uso: Modifier.pulseGlow()
 */
fun Modifier.pulseGlow(
    minScale: Float = 1f,
    maxScale: Float = 1.03f,
    durationMillis: Int = 2000
): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "pulse")
    val scale by transition.animateFloat(
        initialValue = minScale,
        targetValue = maxScale,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Tilt 3D: Efecto de inclinación 3D sutil al presionar.
 * Da sensación de profundidad física a las tarjetas.
 *
 * Uso: Modifier.tilt3D { onClick() }
 */
fun Modifier.tilt3D(
    maxTiltDeg: Float = 4f,
    scaleDown: Float = 0.97f,
    onClick: () -> Unit
): Modifier = composed {
    val view = LocalView.current
    var pressOffset by remember { mutableStateOf(Offset.Zero) }
    var isPressed by remember { mutableStateOf(false) }
    var componentSize by remember { mutableStateOf(Offset(1f, 1f)) }

    val animScale by animateFloatAsState(
        targetValue = if (isPressed) scaleDown else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 400f),
        label = "tiltScale"
    )
    val animRotX by animateFloatAsState(
        targetValue = if (isPressed) {
            val normalizedY = (pressOffset.y / componentSize.y - 0.5f) * 2f
            -normalizedY * maxTiltDeg
        } else 0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 300f),
        label = "tiltRotX"
    )
    val animRotY by animateFloatAsState(
        targetValue = if (isPressed) {
            val normalizedX = (pressOffset.x / componentSize.x - 0.5f) * 2f
            normalizedX * maxTiltDeg
        } else 0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 300f),
        label = "tiltRotY"
    )

    this
        .graphicsLayer {
            componentSize = Offset(size.width, size.height)
            scaleX = animScale
            scaleY = animScale
            rotationX = animRotX
            rotationY = animRotY
            cameraDistance = 12 * density
        }
        .pointerInput(Unit) {
            detectTapGestures(
                onPress = { offset ->
                    pressOffset = offset
                    isPressed = true
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    tryAwaitRelease()
                    isPressed = false
                },
                onTap = { onClick() }
            )
        }
}

/**
 * Staggered appearance: Aparición escalonada de elementos en una lista.
 * Cada item entra con un delay basado en su index.
 *
 * Uso: StaggeredAnimatedItem(index = idx) { content() }
 */
@Composable
fun StaggeredAnimatedItem(
    index: Int,
    delayPerItem: Int = 50,
    maxDelay: Int = 400,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    val itemDelay = (index * delayPerItem).coerceAtMost(maxDelay)

    LaunchedEffect(Unit) {
        delay(itemDelay.toLong())
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(
            animationSpec = tween(280, easing = FastOutSlowInEasing)
        ) + slideInVertically(
            initialOffsetY = { it / 4 },
            animationSpec = tween(320, easing = FastOutSlowInEasing)
        ) + scaleIn(
            initialScale = 0.92f,
            animationSpec = tween(280, easing = FastOutSlowInEasing)
        )
    ) {
        content()
    }
}

/**
 * Slide-in lateral con fade: Para transiciones de pantalla.
 */
object CreceMotionTransitions {

    // Entrada desde la derecha (push)
    val slideInFromRight: EnterTransition =
        slideInHorizontally(
            initialOffsetX = { it / 3 },
            animationSpec = tween(350, easing = FastOutSlowInEasing)
        ) + fadeIn(tween(250))

    val slideOutToLeft: ExitTransition =
        slideOutHorizontally(
            targetOffsetX = { -it / 4 },
            animationSpec = tween(300, easing = FastOutSlowInEasing)
        ) + fadeOut(tween(200))

    // Entrada desde abajo (modal)
    val slideInFromBottom: EnterTransition =
        slideInVertically(
            initialOffsetY = { it / 3 },
            animationSpec = tween(400, easing = FastOutSlowInEasing)
        ) + fadeIn(tween(300))

    val slideOutToBottom: ExitTransition =
        slideOutVertically(
            targetOffsetY = { it / 3 },
            animationSpec = tween(300, easing = FastOutSlowInEasing)
        ) + fadeOut(tween(200))

    // Scale + Fade (para dialogs y overlays)
    val scaleIn: EnterTransition =
        scaleIn(
            initialScale = 0.85f,
            animationSpec = spring(dampingRatio = 0.6f, stiffness = 300f)
        ) + fadeIn(tween(200))

    val scaleOut: ExitTransition =
        scaleOut(
            targetScale = 0.85f,
            animationSpec = tween(200)
        ) + fadeOut(tween(150))

    // Transiciones para NavHost
    val navEnterTransition: EnterTransition =
        fadeIn(tween(300)) +
        slideInHorizontally(
            initialOffsetX = { (it * 0.08f).toInt() },
            animationSpec = tween(350, easing = FastOutSlowInEasing)
        )

    val navExitTransition: ExitTransition =
        fadeOut(tween(200)) +
        slideOutHorizontally(
            targetOffsetX = { -(it * 0.05f).toInt() },
            animationSpec = tween(300, easing = FastOutSlowInEasing)
        )

    val navPopEnterTransition: EnterTransition =
        fadeIn(tween(300)) +
        slideInHorizontally(
            initialOffsetX = { -(it * 0.08f).toInt() },
            animationSpec = tween(350, easing = FastOutSlowInEasing)
        )

    val navPopExitTransition: ExitTransition =
        fadeOut(tween(200)) +
        slideOutHorizontally(
            targetOffsetX = { (it * 0.05f).toInt() },
            animationSpec = tween(300, easing = FastOutSlowInEasing)
        )
}

/**
 * Counter Animation: Anima un valor numérico con interpolación.
 * Ideal para totales, contadores, precios.
 *
 * Uso: val animValue = animateCounterFloat(targetValue = total)
 */
@Composable
fun animateCounterFloat(
    targetValue: Float,
    durationMillis: Int = 600
): Float {
    val animatable = remember { Animatable(0f) }
    LaunchedEffect(targetValue) {
        animatable.animateTo(
            targetValue,
            animationSpec = tween(durationMillis, easing = FastOutSlowInEasing)
        )
    }
    return animatable.value
}

/**
 * Entrance Bounce: El composable entra con una animación bounce.
 * Se ejecuta una sola vez cuando el composable se monta.
 */
fun Modifier.entranceBounce(
    initialScale: Float = 0.6f,
    delayMs: Long = 0
): Modifier = composed {
    val scale = remember { Animatable(initialScale) }

    LaunchedEffect(Unit) {
        if (delayMs > 0) delay(delayMs)
        scale.animateTo(
            1f,
            animationSpec = spring(
                dampingRatio = 0.45f,
                stiffness = 300f
            )
        )
    }

    this.graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}

/**
 * Float In: Animación de entrada suave con fade + slide-up.
 * Se ejecuta una sola vez.
 */
fun Modifier.floatIn(
    delayMs: Long = 0,
    offsetY: Float = 30f,
    durationMs: Int = 400
): Modifier = composed {
    val alpha = remember { Animatable(0f) }
    val translateY = remember { Animatable(offsetY) }

    LaunchedEffect(Unit) {
        if (delayMs > 0) delay(delayMs)
        launch {
            alpha.animateTo(
                1f,
                animationSpec = tween(durationMs, easing = FastOutSlowInEasing)
            )
        }
        launch {
            translateY.animateTo(
                0f,
                animationSpec = tween(durationMs, easing = FastOutSlowInEasing)
            )
        }
    }

    this.graphicsLayer {
        this.alpha = alpha.value
        this.translationY = translateY.value
    }
}

/**
 * Haptic feedback helper para usar con cualquier composable.
 */
fun Modifier.hapticClick(
    feedbackType: Int = HapticFeedbackConstants.CLOCK_TICK
): Modifier = composed {
    val view = LocalView.current
    this.clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null
    ) {
        view.performHapticFeedback(feedbackType)
    }
}

/**
 * AnimatedScreenWrapper: Envuelve cualquier pantalla con la animación
 * de entrada tipo "float in" con scale bounce — el mismo efecto
 * que los accesos rápidos del Home pero aplicado a la pantalla completa.
 *
 * Incluye: fade-in + slide-up suave + scale desde 0.96 con spring bounce.
 * Se ejecuta una sola vez al montar (key = route).
 */
@Composable
fun AnimatedScreenWrapper(
    content: @Composable () -> Unit
) {
    val alpha = remember { Animatable(0f) }
    val translationY = remember { Animatable(24f) }
    val scale = remember { Animatable(0.97f) }

    LaunchedEffect(Unit) {
        launch {
            alpha.animateTo(
                1f,
                animationSpec = tween(320, easing = FastOutSlowInEasing)
            )
        }
        launch {
            translationY.animateTo(
                0f,
                animationSpec = tween(360, easing = FastOutSlowInEasing)
            )
        }
        launch {
            scale.animateTo(
                1f,
                animationSpec = spring(
                    dampingRatio = 0.7f,
                    stiffness = 300f
                )
            )
        }
    }

    Box(
        modifier = Modifier.graphicsLayer {
            this.alpha = alpha.value
            this.translationY = translationY.value
            this.scaleX = scale.value
            this.scaleY = scale.value
        }
    ) {
        content()
    }
}
