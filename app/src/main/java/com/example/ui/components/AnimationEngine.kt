package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import com.example.data.AnimationQuality
import com.example.data.BookSettings
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.PaleGold
import com.example.ui.theme.RoseGold
import com.example.ui.theme.SoftRosePink
import com.example.ui.theme.VelvetRose
import com.example.ui.theme.WarmGoldGlow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class PetalSpec(val x: Float, val phase: Float, val speed: Float, val size: Float, val sway: Float, val colorIdx: Int)
private data class SparkSpec(val x: Float, val y: Float, val phase: Float, val speed: Float, val radius: Float)
private data class ButterflySpec(val baseY: Float, val phase: Float, val speed: Float, val size: Float, val flapRate: Float, val goldTint: Boolean)
private data class HeartSpec(val x: Float, val phase: Float, val speed: Float, val size: Float)
private data class AngelSpec(
    val baseY: Float,
    val phase: Float,
    val speed: Float,
    val size: Float,
    val flapFreq: Float,
    val leftToRight: Boolean,
    val ampY: Float,
    val alpha: Float
)

/**
 * Full-screen optimized atmospheric animation engine:
 * butterflies, falling rose petals, golden dust particles, twinkling stars,
 * glowing rising hearts, soft drifting light rays & gentle clouds.
 */
@Composable
fun EnchantedAtmosphereLayer(
    settings: BookSettings,
    modifier: Modifier = Modifier,
    boostCelebration: Boolean = false,
    showClouds: Boolean = false
) {
    val qualityMult = when (settings.quality) {
        AnimationQuality.LOW -> 0.45f
        AnimationQuality.BALANCED -> 0.75f
        AnimationQuality.ULTRA -> 1f
    }
    val burstMult = if (boostCelebration) 1.35f else 1f

    val petals = remember {
        val r = Random(42)
        List(22) {
            PetalSpec(
                x = r.nextFloat(),
                phase = r.nextFloat(),
                speed = 0.04f + r.nextFloat() * 0.045f,
                size = 7f + r.nextFloat() * 8f,
                sway = 0.03f + r.nextFloat() * 0.05f,
                colorIdx = it % 3
            )
        }
    }
    val sparks = remember {
        val r = Random(77)
        List(36) {
            SparkSpec(
                x = r.nextFloat(),
                y = r.nextFloat(),
                phase = r.nextFloat(),
                speed = 0.015f + r.nextFloat() * 0.03f,
                radius = 1.6f + r.nextFloat() * 2.8f
            )
        }
    }
    val butterflies = remember {
        listOf(
            ButterflySpec(0.20f, 0.05f, 0.055f, 15f, 14f, true),
            ButterflySpec(0.68f, 0.42f, 0.048f, 13f, 16f, false),
            ButterflySpec(0.38f, 0.76f, 0.062f, 12f, 15f, true),
            ButterflySpec(0.80f, 0.25f, 0.042f, 14f, 12f, false)
        )
    }
    val hearts = remember {
        val r = Random(99)
        List(10) {
            HeartSpec(
                x = 0.08f + r.nextFloat() * 0.84f,
                phase = r.nextFloat(),
                speed = 0.035f + r.nextFloat() * 0.03f,
                size = 8f + r.nextFloat() * 7f
            )
        }
    }
    val backgroundAngels = remember {
        listOf(
            AngelSpec(baseY = 0.14f, phase = 0.08f, speed = 0.055f, size = 34f, flapFreq = 10f, leftToRight = true, ampY = 0.045f, alpha = 0.86f),
            AngelSpec(baseY = 0.28f, phase = 0.56f, speed = 0.048f, size = 28f, flapFreq = 12f, leftToRight = false, ampY = 0.040f, alpha = 0.78f),
            AngelSpec(baseY = 0.76f, phase = 0.32f, speed = 0.042f, size = 30f, flapFreq = 9f, leftToRight = true, ampY = 0.038f, alpha = 0.80f)
        )
    }

    val transition = rememberInfiniteTransition(label = "atmosphere_clock")
    val clock by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "clock"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val t = clock * (2f * PI.toFloat())

        if (settings.showLightRays) {
            drawLightRays(w, h, t, if (boostCelebration) 0.22f else 0.13f)
        }

        if (showClouds) {
            drawSoftClouds(w, h, clock)
        }

        if (settings.showParticles) {
            val count = (sparks.size * qualityMult * burstMult).toInt().coerceAtMost(sparks.size)
            for (i in 0 until count) {
                val s = sparks[i]
                val py = ((s.y - clock * s.speed * 18f) % 1f + 1f) % 1f
                val px = s.x + sin(t * 2f + s.phase * 12f) * 0.025f
                val twinkle = 0.35f + 0.65f * ((sin(t * 6f + s.phase * 25f) + 1f) * 0.5f)
                val cx = px * w
                val cy = py * h
                drawCircle(
                    color = WarmGoldGlow.copy(alpha = twinkle * 0.42f),
                    radius = s.radius * density * 1.4f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = ChampagneGold.copy(alpha = twinkle * 0.85f),
                    radius = s.radius * density * 0.55f,
                    center = Offset(cx, cy)
                )
            }
        }

        if (settings.showHearts) {
            val count = (hearts.size * qualityMult * burstMult).toInt().coerceAtMost(hearts.size)
            for (i in 0 until count) {
                val hr = hearts[i]
                val p = (hr.phase + clock * hr.speed * 16f) % 1f
                val cy = h * (1.05f - p * 1.15f)
                val cx = w * (hr.x + sin(t * 3f + hr.phase * 10f) * 0.035f)
                val alpha = sin(p * PI).toFloat().coerceIn(0f, 1f) * if (boostCelebration) 0.58f else 0.36f
                drawHeart(Offset(cx, cy), hr.size * density * 0.72f, SoftRosePink.copy(alpha = alpha))
                drawHeart(Offset(cx, cy), hr.size * density * 0.45f, ChampagneGold.copy(alpha = alpha * 0.65f))
            }
        }

        if (settings.showPetals) {
            val count = (petals.size * qualityMult * burstMult).toInt().coerceAtMost(petals.size)
            val petalColors = listOf(
                Color(0xFFF3B2C5),
                Color(0xFFE78BA6),
                Color(0xFFFBE2E9)
            )
            for (i in 0 until count) {
                val pt = petals[i]
                val p = (pt.phase + clock * pt.speed * 16f) % 1f
                val cy = h * (-0.06f + p * 1.12f)
                val cx = w * (pt.x + sin(p * PI.toFloat() * 3f + pt.phase * 10f) * pt.sway)
                val angle = (p * 360f + pt.phase * 180f)
                val tumble = 0.45f + 0.55f * kotlin.math.abs(cos(p * PI.toFloat() * 5f + pt.phase * 8f))
                val sz = pt.size * density * 0.62f
                val alpha = (sin(p * PI).toFloat().coerceIn(0f, 1f) * 0.78f)
                rotate(degrees = angle, pivot = Offset(cx, cy)) {
                    drawOval(
                        color = petalColors[pt.colorIdx].copy(alpha = alpha),
                        topLeft = Offset(cx - sz, cy - sz * 0.6f * tumble),
                        size = Size(sz * 2f, sz * 1.2f * tumble)
                    )
                }
            }
        }

        if (settings.showButterflies) {
            val count = (butterflies.size * qualityMult).toInt().coerceAtLeast(1).coerceAtMost(butterflies.size)
            for (i in 0 until count) {
                val b = butterflies[i]
                val p = (b.phase + clock * b.speed * 14f) % 1f
                val cx = w * (-0.1f + p * 1.2f)
                val cy = h * (b.baseY + sin(p * PI.toFloat() * 4f + b.phase * 9f) * 0.085f)
                val wingOpen = 0.25f + 0.75f * kotlin.math.abs(sin(t * b.flapRate + b.phase * 20f))
                val bodyColor = if (b.goldTint) ChampagneGold else VelvetRose
                val wingColor = if (b.goldTint) PaleGold.copy(alpha = 0.88f) else SoftRosePink.copy(alpha = 0.88f)
                drawButterfly(Offset(cx, cy), b.size * density * 0.62f, wingOpen, wingColor, bodyColor)
            }
        }

        if (settings.showAngels) {
            val count = (backgroundAngels.size * qualityMult).toInt().coerceAtLeast(1).coerceAtMost(backgroundAngels.size)
            for (i in 0 until count) {
                val a = backgroundAngels[i]
                val p = (a.phase + clock * a.speed * 13f) % 1f
                val xNorm = if (a.leftToRight) (-0.16f + p * 1.32f) else (1.16f - p * 1.32f)
                val flapPhase = t * a.flapFreq + a.phase * 18f
                val liftOffset = -sin(flapPhase) * 8f * density * 0.35f
                val cx = w * xNorm
                val cy = h * (a.baseY + sin(p * PI.toFloat() * 3f + a.phase * 8f) * a.ampY) + liftOffset
                val bankAngle = cos(p * PI.toFloat() * 3f + a.phase * 8f) * if (a.leftToRight) 8f else -8f
                val fadeEdge = (sin(p * PI).toFloat().coerceIn(0f, 1f) * 1.6f).coerceIn(0f, 1f)
                val boostAlpha = if (boostCelebration) 1f else a.alpha
                drawFlyingAngel(
                    center = Offset(cx, cy),
                    s = a.size * density * 0.66f,
                    flapPhase = flapPhase,
                    facingRight = a.leftToRight,
                    bankDegrees = bankAngle,
                    alpha = boostAlpha * fadeEdge
                )
            }
        }
    }
}

/**
 * Lightweight non-interactive sky overlay rendering radiant angels soaring across the upper
 * sanctuary corners and around the open 3D book without blocking reading or touch gestures.
 */
@Composable
fun AngelsFlightOverlay(
    enabled: Boolean,
    boostCelebration: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled) return

    val fgAngels = remember {
        listOf(
            AngelSpec(baseY = 0.115f, phase = 0.18f, speed = 0.068f, size = 36f, flapFreq = 11f, leftToRight = true, ampY = 0.028f, alpha = 0.92f),
            AngelSpec(baseY = 0.165f, phase = 0.68f, speed = 0.058f, size = 27f, flapFreq = 13f, leftToRight = false, ampY = 0.026f, alpha = 0.85f)
        )
    }

    val transition = rememberInfiniteTransition(label = "angels_fg_clock")
    val clock by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 19000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fgClock"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val t = clock * (2f * PI.toFloat())
        for (a in fgAngels) {
            val p = (a.phase + clock * a.speed * 13f) % 1f
            val xNorm = if (a.leftToRight) (-0.18f + p * 1.36f) else (1.18f - p * 1.36f)
            val flapPhase = t * a.flapFreq + a.phase * 15f
            val liftOffset = -sin(flapPhase) * 7f * density * 0.35f
            val cx = w * xNorm
            val cy = h * (a.baseY + sin(p * PI.toFloat() * 3f + a.phase * 6f) * a.ampY) + liftOffset
            val bankAngle = cos(p * PI.toFloat() * 3f + a.phase * 6f) * if (a.leftToRight) 7f else -7f
            val fadeEdge = (sin(p * PI).toFloat().coerceIn(0f, 1f) * 1.8f).coerceIn(0f, 1f)
            drawFlyingAngel(
                center = Offset(cx, cy),
                s = a.size * density * 0.72f,
                flapPhase = flapPhase,
                facingRight = a.leftToRight,
                bankDegrees = bankAngle,
                alpha = (if (boostCelebration) 1f else a.alpha) * fadeEdge
            )
        }
    }
}

internal fun DrawScope.drawFlyingAngel(
    center: Offset,
    s: Float,
    flapPhase: Float,
    facingRight: Boolean,
    bankDegrees: Float,
    alpha: Float
) {
    if (alpha <= 0.02f) return
    val dir = if (facingRight) 1f else -1f

    // 1. Trailing golden stardust & floating tiny white feathers behind flight path
    for (i in 1..4) {
        val trailX = center.x - dir * (s * (0.75f + i * 0.55f))
        val trailY = center.y + sin(flapPhase + i * 1.1f) * (s * 0.16f) + i * s * 0.04f
        val ta = (alpha * (0.72f - i * 0.14f)).coerceIn(0f, 1f)
        drawCircle(
            color = WarmGoldGlow.copy(alpha = ta * 0.55f),
            radius = s * (0.11f - i * 0.015f).coerceAtLeast(0.03f),
            center = Offset(trailX, trailY)
        )
        drawCircle(
            color = Color.White.copy(alpha = ta * 0.85f),
            radius = s * (0.045f - i * 0.006f).coerceAtLeast(0.018f),
            center = Offset(trailX, trailY)
        )
    }

    // 2. Soft celestial radial aura around the flying angel
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                WarmGoldGlow.copy(alpha = 0.42f * alpha),
                PaleGold.copy(alpha = 0.16f * alpha),
                Color.Transparent
            ),
            center = center,
            radius = s * 1.55f
        ),
        center = center,
        radius = s * 1.55f
    )

    rotate(degrees = bankDegrees, pivot = center) {
        scale(scaleX = dir, scaleY = 1f, pivot = center) {
            val shoulder = Offset(center.x - s * 0.04f, center.y - s * 0.08f)
            val flapSin = sin(flapPhase)
            val wingLift = -26f * flapSin // negative angle raises wings up
            val tipLag = -18f * sin(flapPhase - 0.65f) // lagged flex on outer feathers

            // Back (far) articulated feathered wing
            rotate(degrees = wingLift * 0.85f - 10f, pivot = shoulder) {
                drawFeatheredWing(
                    origin = shoulder,
                    span = s * 1.38f,
                    tipBend = tipLag * 0.008f,
                    featherColor = PaleGold.copy(alpha = 0.72f * alpha),
                    rimColor = ChampagneGold.copy(alpha = 0.82f * alpha),
                    flipX = -1f
                )
            }

            // Flowing celestial robe & trailing hem waving softly in the breeze
            val hemWave = sin(flapPhase - 0.9f) * s * 0.08f
            val robePath = Path().apply {
                moveTo(center.x + s * 0.10f, center.y - s * 0.18f)
                cubicTo(
                    center.x - s * 0.18f, center.y + s * 0.05f,
                    center.x - s * 0.68f, center.y + s * 0.18f + hemWave,
                    center.x - s * 0.96f, center.y + s * 0.04f + hemWave * 1.2f
                )
                quadraticTo(
                    center.x - s * 0.82f, center.y + s * 0.34f + hemWave * 0.5f,
                    center.x - s * 0.42f, center.y + s * 0.30f
                )
                cubicTo(
                    center.x - s * 0.06f, center.y + s * 0.25f,
                    center.x + s * 0.22f, center.y + s * 0.06f,
                    center.x + s * 0.10f, center.y - s * 0.18f
                )
                close()
            }
            drawPath(
                path = robePath,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.96f * alpha),
                        Color(0xFFFFF3E4).copy(alpha = 0.90f * alpha),
                        SoftRosePink.copy(alpha = 0.58f * alpha)
                    ),
                    start = Offset(center.x + s * 0.15f, center.y - s * 0.18f),
                    end = Offset(center.x - s * 0.96f, center.y + s * 0.3f)
                )
            )

            // Delicate outstretched arms reaching forward with grace
            val armPath = Path().apply {
                moveTo(center.x + s * 0.08f, center.y - s * 0.12f)
                quadraticTo(
                    center.x + s * 0.34f, center.y - s * 0.16f,
                    center.x + s * 0.52f, center.y - s * 0.08f
                )
            }
            drawPath(
                path = armPath,
                color = Color(0xFFFFF9F0).copy(alpha = 0.92f * alpha),
                style = Stroke(width = s * 0.09f, cap = StrokeCap.Round)
            )

            // Head silhouette & golden hair glow
            val headCenter = Offset(center.x + s * 0.20f, center.y - s * 0.32f)
            drawCircle(
                color = Color(0xFFFFF5E8).copy(alpha = 0.96f * alpha),
                radius = s * 0.155f,
                center = headCenter
            )
            // Soft warm hair arc
            drawArc(
                color = ChampagneGold.copy(alpha = 0.85f * alpha),
                startAngle = 150f,
                sweepAngle = 165f,
                useCenter = false,
                topLeft = Offset(headCenter.x - s * 0.17f, headCenter.y - s * 0.17f),
                size = Size(s * 0.34f, s * 0.34f),
                style = Stroke(width = s * 0.065f, cap = StrokeCap.Round)
            )

            // Radiant golden halo floating smoothly above head
            drawOval(
                color = PaleGold.copy(alpha = 0.95f * alpha),
                topLeft = Offset(headCenter.x - s * 0.21f, headCenter.y - s * 0.30f),
                size = Size(s * 0.42f, s * 0.11f),
                style = Stroke(width = s * 0.038f)
            )

            // Front (near) main articulated multi-layered feathered wing
            rotate(degrees = wingLift + 4f, pivot = shoulder) {
                drawFeatheredWing(
                    origin = shoulder,
                    span = s * 1.56f,
                    tipBend = tipLag * 0.01f,
                    featherColor = Color.White.copy(alpha = 0.95f * alpha),
                    rimColor = ChampagneGold.copy(alpha = 0.90f * alpha),
                    flipX = -1f
                )
            }
        }
    }
}

private fun DrawScope.drawFeatheredWing(
    origin: Offset,
    span: Float,
    tipBend: Float,
    featherColor: Color,
    rimColor: Color,
    flipX: Float
) {
    // Upper soaring outer wing silhouette
    val outer = Path().apply {
        moveTo(origin.x, origin.y)
        cubicTo(
            origin.x + flipX * span * 0.28f, origin.y - span * 0.46f,
            origin.x + flipX * span * 0.72f, origin.y - span * (0.58f + tipBend),
            origin.x + flipX * span, origin.y - span * (0.28f + tipBend)
        )
        // Individual scalloped soaring primary feathers along trailing edge
        quadraticTo(
            origin.x + flipX * span * 0.86f, origin.y - span * 0.12f,
            origin.x + flipX * span * 0.78f, origin.y - span * 0.09f
        )
        quadraticTo(
            origin.x + flipX * span * 0.68f, origin.y + span * 0.05f,
            origin.x + flipX * span * 0.56f, origin.y + span * 0.02f
        )
        quadraticTo(
            origin.x + flipX * span * 0.44f, origin.y + span * 0.14f,
            origin.x + flipX * span * 0.30f, origin.y + span * 0.08f
        )
        quadraticTo(
            origin.x + flipX * span * 0.16f, origin.y + span * 0.14f,
            origin.x, origin.y + span * 0.04f
        )
        close()
    }
    drawPath(
        path = outer,
        brush = Brush.linearGradient(
            colors = listOf(featherColor, featherColor.copy(alpha = featherColor.alpha * 0.86f), rimColor),
            start = origin,
            end = Offset(origin.x + flipX * span, origin.y - span * 0.35f)
        )
    )
    // Delicate gold-tinted leading wing ridge accent
    val ridge = Path().apply {
        moveTo(origin.x, origin.y)
        cubicTo(
            origin.x + flipX * span * 0.28f, origin.y - span * 0.44f,
            origin.x + flipX * span * 0.72f, origin.y - span * (0.55f + tipBend),
            origin.x + flipX * span * 0.98f, origin.y - span * (0.28f + tipBend)
        )
    }
    drawPath(
        path = ridge,
        color = rimColor,
        style = Stroke(width = span * 0.024f, cap = StrokeCap.Round)
    )
    // Inner secondary feather strokes for depth and realism
    for (f in 1..3) {
        val frac = f * 0.22f
        drawLine(
            color = rimColor.copy(alpha = rimColor.alpha * 0.42f),
            start = Offset(origin.x + flipX * span * (frac * 0.65f), origin.y - span * (frac * 0.30f)),
            end = Offset(origin.x + flipX * span * (frac + 0.16f), origin.y + span * (0.04f - frac * 0.12f)),
            strokeWidth = span * 0.014f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawLightRays(w: Float, h: Float, t: Float, maxAlpha: Float) {
    val origin = Offset(w * 0.92f, -h * 0.05f)
    for (i in 0..3) {
        val sway = sin(t + i * 1.4f) * 5f
        val angle = 112f + i * 18f + sway
        rotate(degrees = angle, pivot = origin) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        WarmGoldGlow.copy(alpha = maxAlpha),
                        PaleGold.copy(alpha = maxAlpha * 0.3f),
                        Color.Transparent
                    ),
                    startY = origin.y,
                    endY = origin.y + h * 1.1f
                ),
                topLeft = Offset(origin.x - w * 0.08f, origin.y),
                size = Size(w * 0.16f, h * 1.1f)
            )
        }
    }
}

private fun DrawScope.drawSoftClouds(w: Float, h: Float, clock: Float) {
    val drift = (clock * 0.4f) % 1f
    val c1x = ((0.15f + drift) % 1.3f - 0.15f) * w
    val c2x = ((0.65f + drift * 0.8f) % 1.3f - 0.15f) * w
    drawCloudCluster(Offset(c1x, h * 0.14f), w * 0.18f)
    drawCloudCluster(Offset(c2x, h * 0.24f), w * 0.14f)
}

private fun DrawScope.drawCloudCluster(center: Offset, r: Float) {
    val color = Color.White.copy(alpha = 0.22f)
    drawCircle(color, r * 0.55f, Offset(center.x - r * 0.45f, center.y))
    drawCircle(color, r * 0.7f, Offset(center.x, center.y - r * 0.18f))
    drawCircle(color, r * 0.52f, Offset(center.x + r * 0.48f, center.y + r * 0.04f))
}

internal fun DrawScope.drawHeart(center: Offset, s: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y + s * 0.6f)
        cubicTo(
            center.x - s * 1.15f, center.y - s * 0.05f,
            center.x - s * 0.65f, center.y - s * 0.95f,
            center.x, center.y - s * 0.3f
        )
        cubicTo(
            center.x + s * 0.65f, center.y - s * 0.95f,
            center.x + s * 1.15f, center.y - s * 0.05f,
            center.x, center.y + s * 0.6f
        )
        close()
    }
    drawPath(path, color = color)
}

internal fun DrawScope.drawButterfly(
    center: Offset,
    s: Float,
    wingOpen: Float,
    wingColor: Color,
    bodyColor: Color
) {
    rotate(degrees = -16f, pivot = center) {
        val wx = s * wingOpen
        // Upper wings
        drawOval(
            color = wingColor,
            topLeft = Offset(center.x - wx, center.y - s * 0.85f),
            size = Size(wx, s * 0.9f)
        )
        drawOval(
            color = wingColor,
            topLeft = Offset(center.x, center.y - s * 0.85f),
            size = Size(wx, s * 0.9f)
        )
        // Lower wings
        drawOval(
            color = wingColor.copy(alpha = wingColor.alpha * 0.82f),
            topLeft = Offset(center.x - wx * 0.78f, center.y - s * 0.08f),
            size = Size(wx * 0.78f, s * 0.72f)
        )
        drawOval(
            color = wingColor.copy(alpha = wingColor.alpha * 0.82f),
            topLeft = Offset(center.x, center.y - s * 0.08f),
            size = Size(wx * 0.78f, s * 0.72f)
        )
        // Golden/rose body
        drawOval(
            color = bodyColor,
            topLeft = Offset(center.x - s * 0.1f, center.y - s * 0.55f),
            size = Size(s * 0.2f, s * 1.1f)
        )
    }
}

@Composable
fun OrnamentalRoseDivider(
    modifier: Modifier = Modifier,
    color: Color = ChampagneGold
) {
    Canvas(modifier = modifier) {
        val cy = size.height / 2f
        val cx = size.width / 2f
        val linePad = size.width * 0.08f
        drawLine(
            brush = Brush.horizontalGradient(listOf(Color.Transparent, color)),
            start = Offset(linePad, cy),
            end = Offset(cx - 14.dp.toPx(), cy),
            strokeWidth = 1.2.dp.toPx()
        )
        drawLine(
            brush = Brush.horizontalGradient(listOf(color, Color.Transparent)),
            start = Offset(cx + 14.dp.toPx(), cy),
            end = Offset(size.width - linePad, cy),
            strokeWidth = 1.2.dp.toPx()
        )
        drawHeart(Offset(cx, cy + 1.dp.toPx()), 6.5.dp.toPx(), RoseGold)
        drawCircle(color, 2.2.dp.toPx(), Offset(cx - 10.dp.toPx(), cy))
        drawCircle(color, 2.2.dp.toPx(), Offset(cx + 10.dp.toPx(), cy))
    }
}
