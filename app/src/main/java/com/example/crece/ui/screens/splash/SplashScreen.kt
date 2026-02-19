package com.example.crece.ui.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.crece.R
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// ── Design Tokens ──
private val BgDark = Color(0xFF0F172A)       // Fondo oscuro slate-900
private val BgAccent = Color(0xFF1E293B)      // Tono más claro para gradiente sutil
private val GradientStart = Color(0xFF667EEA)
private val GradientEnd = Color(0xFF764BA2)
private val BallColor = Color.White
private val ParticleColors = listOf(
    Color(0xFF667EEA),
    Color(0xFF764BA2),
    Color(0xFFa78bfa),
    Color(0xFF93c5fd),
    Color.White
)

// ── Duración de fases ──
private const val PHASE_FALL_MS = 600          // Bola cae
private const val PHASE_BOUNCE_MS = 400        // Rebote
private const val PHASE_PARTICLES_MS = 500     // Partículas dispersándose
private const val PHASE_EXPAND_MS = 600        // Bola se expande y revela logo
private const val PHASE_LOGO_SHOW_MS = 800     // Logo visible
private const val PHASE_SHRINK_MS = 500        // Todo se encoge y desaparece
private const val PHASE_FADEOUT_MS = 300        // Fade final

private const val TOTAL_DURATION_MS =
    PHASE_FALL_MS + PHASE_BOUNCE_MS + PHASE_PARTICLES_MS +
    PHASE_EXPAND_MS + PHASE_LOGO_SHOW_MS + PHASE_SHRINK_MS + PHASE_FADEOUT_MS

// ── Fases ──
private enum class SplashPhase {
    FALLING, BOUNCING, PARTICLES, EXPANDING, LOGO_VISIBLE, SHRINKING, FADING_OUT, DONE
}

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var phase by remember { mutableStateOf(SplashPhase.FALLING) }

    // Controlar fases con delays
    LaunchedEffect(Unit) {
        delay(PHASE_FALL_MS.toLong())
        phase = SplashPhase.BOUNCING
        delay(PHASE_BOUNCE_MS.toLong())
        phase = SplashPhase.PARTICLES
        delay(PHASE_PARTICLES_MS.toLong())
        phase = SplashPhase.EXPANDING
        delay(PHASE_EXPAND_MS.toLong())
        phase = SplashPhase.LOGO_VISIBLE
        delay(PHASE_LOGO_SHOW_MS.toLong())
        phase = SplashPhase.SHRINKING
        delay(PHASE_SHRINK_MS.toLong())
        phase = SplashPhase.FADING_OUT
        delay(PHASE_FADEOUT_MS.toLong())
        phase = SplashPhase.DONE
        onFinished()
    }

    // ── Animaciones ──

    // 1. Caída de la bola (desde arriba al centro)
    val fallProgress by animateFloatAsState(
        targetValue = if (phase >= SplashPhase.BOUNCING) 1f else 0f,
        animationSpec = tween(PHASE_FALL_MS, easing = FastOutSlowInEasing),
        label = "fall"
    )

    // 2. Rebote (escala Y al impactar — aplastamiento/estiramiento)
    val bounceScaleY by animateFloatAsState(
        targetValue = when {
            phase == SplashPhase.BOUNCING -> 0.7f
            phase >= SplashPhase.PARTICLES -> 1f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = 0.3f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bounceY"
    )
    val bounceScaleX by animateFloatAsState(
        targetValue = when {
            phase == SplashPhase.BOUNCING -> 1.3f
            phase >= SplashPhase.PARTICLES -> 1f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = 0.3f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bounceX"
    )

    // 3. Expansión de la bola (de tamaño bola a tamaño grande revelando logo)
    val expandScale by animateFloatAsState(
        targetValue = when {
            phase >= SplashPhase.SHRINKING -> 0.6f
            phase >= SplashPhase.EXPANDING -> 3.2f
            else -> 1f
        },
        animationSpec = if (phase >= SplashPhase.SHRINKING)
            tween(PHASE_SHRINK_MS, easing = FastOutSlowInEasing)
        else
            spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessLow),
        label = "expand"
    )

    // 4. Alpha del logo (aparece durante expansión)
    val logoAlpha by animateFloatAsState(
        targetValue = when {
            phase >= SplashPhase.FADING_OUT -> 0f
            phase >= SplashPhase.EXPANDING -> 1f
            else -> 0f
        },
        animationSpec = tween(
            durationMillis = if (phase >= SplashPhase.FADING_OUT) PHASE_FADEOUT_MS else PHASE_EXPAND_MS
        ),
        label = "logoAlpha"
    )

    // 5. Alpha de la bola (se vuelve transparente al expandirse)
    val ballAlpha by animateFloatAsState(
        targetValue = when {
            phase >= SplashPhase.FADING_OUT -> 0f
            phase >= SplashPhase.EXPANDING -> 0.15f
            else -> 1f
        },
        animationSpec = tween(
            durationMillis = if (phase >= SplashPhase.FADING_OUT) PHASE_FADEOUT_MS else PHASE_EXPAND_MS
        ),
        label = "ballAlpha"
    )

    // 6. Fade global
    val globalAlpha by animateFloatAsState(
        targetValue = if (phase == SplashPhase.FADING_OUT || phase == SplashPhase.DONE) 0f else 1f,
        animationSpec = tween(PHASE_FADEOUT_MS),
        label = "globalAlpha"
    )

    // ── Partículas ──
    val particles = remember {
        List(18) {
            val angle = (360f / 18f) * it + Random.nextFloat() * 20f
            val speed = 2f + Random.nextFloat() * 3f
            val size = 3f + Random.nextFloat() * 5f
            val color = ParticleColors[Random.nextInt(ParticleColors.size)]
            Particle(angle, speed, size, color)
        }
    }

    val particleProgress by animateFloatAsState(
        targetValue = if (phase >= SplashPhase.PARTICLES) 1f else 0f,
        animationSpec = tween(PHASE_PARTICLES_MS, easing = LinearOutSlowInEasing),
        label = "particles"
    )

    val particleAlpha by animateFloatAsState(
        targetValue = if (phase >= SplashPhase.EXPANDING) 0f else 1f,
        animationSpec = tween(300),
        label = "particleAlpha"
    )

    val density = LocalDensity.current
    val ballSizeDp = 70.dp
    val ballSizePx = with(density) { ballSizeDp.toPx() }

    // ── UI ──
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(BgDark, BgAccent, BgDark))
            )
            .alpha(globalAlpha),
        contentAlignment = Alignment.Center
    ) {
        // Partículas
        if (phase >= SplashPhase.PARTICLES && particleAlpha > 0f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                particles.forEach { p ->
                    val radians = Math.toRadians(p.angle.toDouble())
                    val dist = p.speed * particleProgress * 120f
                    val px = cx + (cos(radians) * dist).toFloat()
                    val py = cy + (sin(radians) * dist).toFloat()
                    drawCircle(
                        color = p.color.copy(alpha = particleAlpha * (1f - particleProgress * 0.7f)),
                        radius = p.size * (1f - particleProgress * 0.5f),
                        center = Offset(px, py)
                    )
                }
            }
        }

        // Bola + Logo
        Box(contentAlignment = Alignment.Center) {
            // Posición Y de caída: de -400dp a 0
            val offsetY = (-400f * (1f - fallProgress)).dp

            // Glow detrás de la bola
            if (fallProgress > 0.5f) {
                Canvas(
                    modifier = Modifier
                        .size(200.dp)
                        .offset(y = offsetY)
                        .scale(expandScale)
                        .alpha(ballAlpha * 0.4f)
                ) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(
                                GradientStart.copy(alpha = 0.4f),
                                GradientEnd.copy(alpha = 0.1f),
                                Color.Transparent
                            )
                        ),
                        radius = size.minDimension / 2f
                    )
                }
            }

            Box(
                modifier = Modifier
                    .offset(y = offsetY)
                    .scale(scaleX = bounceScaleX * expandScale, scaleY = bounceScaleY * expandScale),
                contentAlignment = Alignment.Center
            ) {
                // Bola con gradiente marca
                Box(
                    modifier = Modifier
                        .size(ballSizeDp)
                        .alpha(ballAlpha)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    Color.White,
                                    Color(0xFFE0E7FF),
                                    Color(0xFFc7d2fe)
                                )
                            )
                        )
                )

                // Logo dentro de la bola (aparece al expandirse)
                Image(
                    painter = painterResource(R.drawable.logo_crece),
                    contentDescription = "Crece+",
                    modifier = Modifier
                        .size(50.dp)
                        .alpha(logoAlpha),
                    contentScale = ContentScale.Fit
                )
            }
        }

        // Anillo de impacto al rebotar
        if (phase == SplashPhase.BOUNCING || phase == SplashPhase.PARTICLES) {
            val ringScale by animateFloatAsState(
                targetValue = if (phase >= SplashPhase.BOUNCING) 2.5f else 0f,
                animationSpec = tween(PHASE_BOUNCE_MS + PHASE_PARTICLES_MS, easing = FastOutSlowInEasing),
                label = "ring"
            )
            val ringAlpha by animateFloatAsState(
                targetValue = if (phase >= SplashPhase.PARTICLES) 0f else 0.5f,
                animationSpec = tween(PHASE_PARTICLES_MS),
                label = "ringAlpha"
            )
            Canvas(modifier = Modifier.size(ballSizeDp).scale(ringScale).alpha(ringAlpha)) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.3f),
                    radius = size.minDimension / 2f,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
                )
            }
        }
    }
}

private data class Particle(
    val angle: Float,
    val speed: Float,
    val size: Float,
    val color: Color
)
