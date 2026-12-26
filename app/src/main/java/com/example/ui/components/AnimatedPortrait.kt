package com.example.ui.components

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.PaleGold
import com.example.ui.theme.RoseGold
import com.example.ui.theme.SoftRosePink
import com.example.ui.theme.VelvetRose
import com.example.ui.theme.WarmGoldGlow
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Brings Neema's portrait (or any imported photograph) to life with smooth
 * continuous motion: Ken Burns breathing pan/zoom, subtle 3D parallax tilt,
 * sweeping golden light shimmer, orbiting golden sparkles, drifting rose petals,
 * and fluttering butterflies framed in luxury pink-and-gold filigree.
 */
@Composable
fun AnimatedPortraitFrame(
    photoPath: String,
    frameStyle: String = "GOLD_OVAL",
    animated: Boolean = true,
    contentDescription: String = "Animated portrait of Neema",
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "portrait_motion")
    val sway by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sway"
    )
    val zoomPulse by transition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.11f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "zoomPulse"
    )
    val shimmer by transition.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )
    val orbitClock by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit"
    )

    val shape: Shape = when (frameStyle) {
        "GOLD_OVAL", "WREATH" -> CircleShape
        "ROSE_ARCH" -> RoundedCornerShape(topStart = 120.dp, topEnd = 120.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
        "POLAROID" -> RoundedCornerShape(10.dp)
        else -> RoundedCornerShape(22.dp)
    }

    val bundledResId: Int? = when (photoPath) {
        "", "drawable:img_neema_portrait" -> R.drawable.img_neema_portrait
        "drawable:img_aljumahtz_portrait" -> R.drawable.img_aljumahtz_portrait
        "drawable:img_neema_cake" -> R.drawable.img_neema_cake
        "drawable:img_neema_graduation" -> R.drawable.img_neema_graduation
        else -> null
    }
    val model: Any = bundledResId ?: File(photoPath)
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(bundledResId ?: R.drawable.img_neema_portrait)
    } else null

    val effScale = if (animated) zoomPulse else 1.0f
    val effPanX = if (animated) sway * 10f else 0f
    val effPanY = if (animated) cos(orbitClock * 2f * PI.toFloat()) * 6f else 0f
    val effRotY = if (animated) sway * 5.2f else 0f
    val effRotX = if (animated) sin(orbitClock * 2f * PI.toFloat()) * 3.0f else 0f

    Box(
        modifier = modifier
            .graphicsLayer {
                rotationY = effRotY
                rotationX = effRotX
                cameraDistance = 14f * density
            },
        contentAlignment = Alignment.Center
    ) {
        // Outer golden aura halo
        if (animated) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = size.minDimension * 0.50f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            WarmGoldGlow.copy(alpha = 0.42f + 0.12f * kotlin.math.abs(sway)),
                            SoftRosePink.copy(alpha = 0.18f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = r
                    ),
                    radius = r
                )
            }
        }

        // Framed moving image
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = shape,
                    ambientColor = VelvetRose.copy(alpha = 0.35f),
                    spotColor = ChampagneGold.copy(alpha = 0.45f)
                )
                .border(
                    width = if (frameStyle == "WREATH") 4.dp else 3.dp,
                    brush = Brush.sweepGradient(
                        listOf(ChampagneGold, PaleGold, RoseGold, WarmGoldGlow, ChampagneGold)
                    ),
                    shape = shape
                )
                .padding(if (frameStyle == "POLAROID") 8.dp else 3.dp)
                .clip(shape)
        ) {
            AsyncImage(
                model = model,
                contentDescription = contentDescription,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = effScale
                        scaleY = effScale
                        translationX = effPanX
                        translationY = effPanY
                    }
            )

            // Sweeping golden sunlight shimmer across portrait
            if (animated) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val sx = size.width * shimmer
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                WarmGoldGlow.copy(alpha = 0.24f),
                                Color.White.copy(alpha = 0.16f),
                                Color.Transparent
                            ),
                            start = Offset(sx - size.width * 0.32f, 0f),
                            end = Offset(sx + size.width * 0.18f, size.height)
                        )
                    )
                }
            }
        }

        // Orbiting sparkling stars, mini hearts & fluttering butterflies around frame
        if (animated) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val rx = size.width * 0.47f
                val ry = size.height * 0.47f
                val baseAngle = orbitClock * 2f * PI.toFloat()

                // Orbiting gold sparkles
                for (i in 0 until 8) {
                    val a = baseAngle + i * (2f * PI.toFloat() / 8f)
                    val px = cx + cos(a) * rx
                    val py = cy + sin(a) * ry
                    val twinkle = 0.45f + 0.55f * ((sin(baseAngle * 3f + i * 2f) + 1f) * 0.5f)
                    drawCircle(
                        color = WarmGoldGlow.copy(alpha = twinkle * 0.7f),
                        radius = (3.5f + twinkle * 2.5f).dp.toPx(),
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = ChampagneGold.copy(alpha = twinkle),
                        radius = 1.8.dp.toPx(),
                        center = Offset(px, py)
                    )
                }

                // Floating petal accents
                for (i in 0..2) {
                    val a = -baseAngle * 0.8f + i * 2.1f
                    val px = cx + cos(a) * (rx * 0.94f)
                    val py = cy + sin(a) * (ry * 0.94f)
                    drawOval(
                        color = SoftRosePink.copy(alpha = 0.85f),
                        topLeft = Offset(px - 5.dp.toPx(), py - 3.dp.toPx()),
                        size = Size(10.dp.toPx(), 6.dp.toPx())
                    )
                }

                // Delicate fluttering butterfly orbiting Neema's portrait
                val ba = baseAngle * 1.15f + 0.5f
                val bx = cx + cos(ba) * (rx * 0.96f)
                val by = cy + sin(ba) * (ry * 0.88f)
                val wingOpen = 0.25f + 0.75f * kotlin.math.abs(sin(baseAngle * 18f))
                drawButterfly(
                    center = Offset(bx, by),
                    s = 9.5.dp.toPx(),
                    wingOpen = wingOpen,
                    wingColor = PaleGold.copy(alpha = 0.95f),
                    bodyColor = VelvetRose
                )

                // Soft glowing heart at top corner
                val hx = cx + cos(baseAngle + PI.toFloat()) * (rx * 0.92f)
                val hy = cy + sin(baseAngle + PI.toFloat()) * (ry * 0.92f)
                drawHeart(Offset(hx, hy), 6.dp.toPx(), SoftRosePink.copy(alpha = 0.92f))
            }
        }
    }
}
