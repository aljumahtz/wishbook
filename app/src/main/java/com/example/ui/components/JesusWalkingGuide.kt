package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.PaleGold
import com.example.ui.theme.WarmGoldGlow
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Animated sacred companion overlay depicting Jesus Christ gently holding Neema's hand
 * and walking lovingly across each page of the book from one page to another.
 *
 * Non-interactive (passes all vertical scroll and horizontal page-turn gestures straight through).
 */
@Composable
fun JesusWalkingGuide(
    visible: Boolean,
    currentPageIndex: Int,
    turnDir: Int,
    curlProgress: Float,
    modifier: Modifier = Modifier
) {
    if (!visible) return

    var prevPage by remember { mutableIntStateOf(currentPageIndex) }
    val walkX = remember { Animatable(0.76f) } // normalized horizontal position (0 = left edge, 1 = right edge)
    val entranceAlpha = remember { Animatable(0f) }

    LaunchedEffect(visible) {
        entranceAlpha.animateTo(1f, tween(900, easing = EaseInOutSine))
    }

    // Whenever the page changes, walk smoothly across from the opposite side to the new page!
    LaunchedEffect(currentPageIndex) {
        if (currentPageIndex != prevPage) {
            val movingForward = currentPageIndex > prevPage
            prevPage = currentPageIndex
            val startX = if (movingForward) 0.14f else 0.84f
            val restX = if (movingForward) 0.78f else 0.24f
            walkX.snapTo(startX)
            walkX.animateTo(
                targetValue = restX,
                animationSpec = tween(durationMillis = 1950, easing = FastOutSlowInEasing)
            )
        } else {
            // Initial gentle entrance stroll on the opening page
            walkX.snapTo(0.28f)
            walkX.animateTo(
                targetValue = 0.76f,
                animationSpec = tween(durationMillis = 2200, easing = FastOutSlowInEasing)
            )
        }
    }

    val motion = rememberInfiniteTransition(label = "jesus_neema_stride")
    val stridePhase by motion.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = EaseInOutSine),
            repeatMode = RepeatMode.Restart
        ),
        label = "stridePhase"
    )
    val haloPulse by motion.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "haloPulse"
    )
    val gentleDrift by motion.animateFloat(
        initialValue = -0.025f,
        targetValue = 0.025f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gentleDrift"
    )

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_jesus_holding_neema)
    } else null

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .alpha(entranceAlpha.value)
    ) {
        val maxWpx = constraints.maxWidth.toFloat()
        val figureHeightDp = (maxHeight * 0.255f).coerceIn(106.dp, 134.dp)
        val figureWidthDp = figureHeightDp * (438f / 674f)
        val figWpx = with(androidx.compose.ui.platform.LocalDensity.current) { figureWidthDp.toPx() }

        // Blend base walk position with active page-curl sweep so they physically stride across the turn
        val baseFraction = if (turnDir != 0) {
            if (turnDir == 1) {
                (0.74f + curlProgress * 0.22f).coerceIn(0.1f, 0.96f)
            } else {
                (0.26f - curlProgress * 0.18f).coerceIn(0.06f, 0.94f)
            }
        } else {
            (walkX.value + gentleDrift).coerceIn(0.08f, 0.92f)
        }

        val centerXpx = (maxWpx - figWpx) * baseFraction
        val strideBobPx = sin(stridePhase) * 4.5f
        val strideTilt = sin(stridePhase) * 1.4f
        val strideScale = 1f + sin(stridePhase) * 0.015f

        // Subtle golden footpath shimmer sweeping along the bottom margin beneath their steps
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .align(Alignment.BottomCenter)
        ) {
            val trailCenter = centerXpx + figWpx * 0.5f
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        WarmGoldGlow.copy(alpha = 0.55f * haloPulse),
                        PaleGold.copy(alpha = 0.28f),
                        Color.Transparent
                    ),
                    center = Offset(trailCenter, size.height * 0.65f),
                    radius = size.width * 0.34f
                ),
                topLeft = Offset((trailCenter - size.width * 0.34f), size.height * 0.15f),
                size = Size(size.width * 0.68f, size.height * 0.9f)
            )
            // Tiny golden trailing footsteps / light motes behind them
            for (i in 1..4) {
                val trailX = (trailCenter - (i * 24.dp.toPx())).coerceIn(14.dp.toPx(), size.width - 14.dp.toPx())
                val moteAlpha = ((1f - i * 0.2f) * haloPulse * 0.65f).coerceIn(0f, 1f)
                val moteY = size.height * (0.58f + sin(stridePhase + i) * 0.12f)
                drawCircle(
                    color = ChampagneGold.copy(alpha = moteAlpha),
                    radius = (2.6f - i * 0.35f).dp.toPx(),
                    center = Offset(trailX, moteY)
                )
            }
        }

        // Animated figure box positioned smoothly at bottom margin walking page-to-page
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset { IntOffset(centerXpx.roundToInt(), (strideBobPx - 6f).roundToInt()) }
                .width(figureWidthDp)
                .height(figureHeightDp)
                .graphicsLayer {
                    rotationZ = strideTilt
                    scaleX = strideScale
                    scaleY = strideScale
                }
        ) {
            // Soft, reverent pulsing golden halo glow behind Jesus's head & shoulders
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(x = (-figureWidthDp * 0.12f), y = (-figureHeightDp * 0.20f))
            ) {
                val haloCenter = Offset(size.width * 0.45f, size.height * 0.34f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            WarmGoldGlow.copy(alpha = 0.56f * haloPulse),
                            PaleGold.copy(alpha = 0.22f * haloPulse),
                            Color.Transparent
                        ),
                        center = haloCenter,
                        radius = size.width * 0.62f
                    ),
                    center = haloCenter,
                    radius = size.width * 0.62f
                )
            }

            // Realistic transparent-cutout image with bottom heavenly cloud fade mask
            AsyncImage(
                model = R.drawable.img_jesus_holding_neema,
                contentDescription = "Jesus Christ holding Neema and walking across the book pages",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .aspectRatio(438f / 674f)
                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                    .drawWithContent {
                        drawContent()
                        // Smoothly dissolve lower edge into warm golden mist so there is never a hard cut
                        drawRect(
                            brush = Brush.verticalGradient(
                                0.0f to Color.Black,
                                0.80f to Color.Black,
                                0.96f to Color.Black.copy(alpha = 0.25f),
                                1.0f to Color.Transparent
                            ),
                            blendMode = BlendMode.DstIn
                        )
                    }
            )
        }
    }
}
