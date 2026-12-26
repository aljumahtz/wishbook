package com.example.ui.components

import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.PaleGold
import com.example.ui.theme.RoseGold
import com.example.ui.theme.VelvetRose
import com.example.ui.theme.VelvetRoseDeep
import com.example.ui.theme.WarmGoldGlow
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.sin

/**
 * Renders text with a realistic fountain-pen handwriting typing animation:
 * - Zero layout shift by keeping unwritten characters transparent so wrapping stays fixed
 * - Luxury gold & velvet fountain pen tracks the exact pixel cursor position of every character
 * - Natural human writing cadence (subtle pauses on spaces, commas, sentences, and newlines)
 * - Micro hand wobble, cast shadow on paper, golden ink sparkle trail & optional soft scratch audio
 */
@Composable
fun HandwritingPenText(
    text: String,
    active: Boolean,
    enabled: Boolean,
    skipSignal: Int,
    replayKey: Any,
    fontFamily: FontFamily,
    fontSize: TextUnit,
    lineHeight: TextUnit,
    color: Color,
    textAlign: TextAlign = TextAlign.Center,
    accentColor: Color = VelvetRose,
    onPenTick: (() -> Unit)? = null,
    onFinished: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val totalChars = text.length
    var visibleCount by remember(text, replayKey, enabled) {
        mutableIntStateOf(if (!enabled) totalChars else 0)
    }
    var isTyping by remember(text, replayKey, enabled) {
        mutableStateOf(enabled && totalChars > 0)
    }
    var layoutResult by remember(text) { mutableStateOf<TextLayoutResult?>(null) }

    // Instant reveal if user taps the page to skip
    LaunchedEffect(skipSignal) {
        if (skipSignal > 0 && visibleCount < totalChars) {
            visibleCount = totalChars
            isTyping = false
            onFinished?.invoke()
        }
    }

    // Character-by-character human fountain pen cadence
    LaunchedEffect(text, replayKey, active, enabled) {
        if (!enabled) {
            visibleCount = totalChars
            isTyping = false
            return@LaunchedEffect
        }
        if (!active) return@LaunchedEffect
        if (visibleCount >= totalChars) {
            isTyping = false
            return@LaunchedEffect
        }

        // Adapt typing pace gently for longer romantic messages
        val baseDelayMs = when {
            totalChars > 280 -> 20L
            totalChars > 140 -> 28L
            else -> 38L
        }

        isTyping = true
        var lastTickTime = 0L
        while (visibleCount < totalChars) {
            val ch = text[visibleCount]
            visibleCount += 1

            // Subtle fountain-pen scratch tick (throttled cleanly to ~85-120ms for realistic flow)
            if (!ch.isWhitespace()) {
                val now = System.currentTimeMillis()
                if (now - lastTickTime > 95L) {
                    onPenTick?.invoke()
                    lastTickTime = now
                }
            }

            val pause = when (ch) {
                '\n' -> 190L
                '.', '!', '?' -> 220L
                ',', ';', ':' -> 105L
                ' ' -> baseDelayMs + 12L
                else -> baseDelayMs + ((abs(sin(visibleCount * 1.7)) * 14).toLong())
            }
            delay(pause)
        }
        isTyping = false
        onFinished?.invoke()
    }

    // Freshly written trailing glow window (last 2 characters shimmer subtly like wet ink)
    val annotated = remember(text, visibleCount, color, accentColor) {
        buildAnnotatedString {
            val clamped = visibleCount.coerceIn(0, text.length)
            if (clamped > 0) {
                val wetStart = (clamped - 2).coerceAtLeast(0)
                if (wetStart > 0) {
                    withStyle(SpanStyle(color = color)) {
                        append(text.substring(0, wetStart))
                    }
                }
                if (clamped < text.length) {
                    withStyle(SpanStyle(color = accentColor)) {
                        append(text.substring(wetStart, clamped))
                    }
                } else {
                    withStyle(SpanStyle(color = color)) {
                        append(text.substring(wetStart, clamped))
                    }
                }
            }
            if (clamped < text.length) {
                withStyle(SpanStyle(color = Color.Transparent)) {
                    append(text.substring(clamped))
                }
            }
        }
    }

    // Compute exact pixel coordinate for the golden fountain pen nib tip
    val rawTipOffset = remember(layoutResult, visibleCount, text) {
        val res = layoutResult
        if (res == null || text.isEmpty() || visibleCount <= 0) {
            Offset.Zero
        } else {
            val idx = (visibleCount - 1).coerceIn(0, text.lastIndex)
            val rect = res.getCursorRect(idx)
            val endRect = if (visibleCount < text.length) res.getCursorRect(visibleCount) else rect
            // Use the right edge of the last written character on the same line, so nib stays exact
            val x = if (abs(endRect.top - rect.top) < 6f && endRect.left >= rect.left) endRect.left else rect.right
            val y = rect.bottom - (rect.height * 0.22f)
            Offset(x, y)
        }
    }

    val smoothTip by animateOffsetAsState(
        targetValue = rawTipOffset,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 900f),
        label = "pen_tip"
    )

    val wobbleAngle = remember(visibleCount) {
        (sin(visibleCount * 1.9) * 3.8).toFloat()
    }
    val liftY = remember(visibleCount) {
        if (visibleCount in 1 until totalChars && text[visibleCount - 1] == ' ') -2.5f else 0f
    }

    Box(modifier = modifier.fillMaxWidth()) {
        Text(
            text = annotated,
            fontFamily = fontFamily,
            fontSize = fontSize,
            lineHeight = lineHeight,
            textAlign = textAlign,
            onTextLayout = { layoutResult = it },
            modifier = Modifier.fillMaxWidth()
        )

        if (active && enabled && isTyping && layoutResult != null && visibleCount > 0) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val tip = Offset(smoothTip.x, smoothTip.y + liftY.dp.toPx())
                drawInkSparkles(tip, visibleCount)
                drawLuxuryFountainPen(
                    tip = tip,
                    wobbleDeg = wobbleAngle,
                    barrelPrimary = VelvetRoseDeep,
                    barrelHighlight = VelvetRose
                )
            }
        }
    }
}

private fun DrawScope.drawInkSparkles(tip: Offset, step: Int) {
    // Soft wet-ink radial bloom right beneath nib tip
    drawCircle(
        brush = Brush.radialGradient(
            listOf(WarmGoldGlow.copy(alpha = 0.55f), RoseGold.copy(alpha = 0.16f), Color.Transparent),
            center = tip,
            radius = 12.dp.toPx()
        ),
        radius = 12.dp.toPx(),
        center = tip
    )
    // Two delicate trailing golden ink dust motes behind nib
    for (i in 1..2) {
        val dx = -(i * 5.dp.toPx() + (sin(step + i.toDouble()) * 2.5f).toFloat().dp.toPx())
        val dy = -((i * 2.5f).dp.toPx())
        drawCircle(
            color = ChampagneGold.copy(alpha = 0.72f / i),
            radius = (1.9f / i).dp.toPx(),
            center = Offset(tip.x + dx, tip.y + dy)
        )
    }
}

private fun DrawScope.drawLuxuryFountainPen(
    tip: Offset,
    wobbleDeg: Float,
    barrelPrimary: Color,
    barrelHighlight: Color
) {
    val s = density

    // Soft cast shadow falling onto cotton paper to give true 3D height off the page
    rotate(degrees = 46f + wobbleDeg, pivot = Offset(tip.x + 2.5f * s, tip.y + 3.5f * s)) {
        drawOval(
            color = Color(0x283A1A26),
            topLeft = Offset(tip.x + 2f * s, tip.y + 1f * s),
            size = Size(54f * s, 6f * s)
        )
    }

    // Rotate whole pen body around exact writing nib point (angled gracefully ~ -42 deg up-right)
    rotate(degrees = -42f + wobbleDeg, pivot = tip) {
        // 1. Metallic champagne-gold nib triangle
        val nibPath = Path().apply {
            moveTo(tip.x, tip.y)
            lineTo(tip.x + 11.5f * s, tip.y - 4.6f * s)
            lineTo(tip.x + 15.5f * s, tip.y - 3.6f * s)
            lineTo(tip.x + 15.5f * s, tip.y + 3.6f * s)
            lineTo(tip.x + 11.5f * s, tip.y + 4.6f * s)
            close()
        }
        drawPath(
            path = nibPath,
            brush = Brush.verticalGradient(
                colors = listOf(PaleGold, ChampagneGold, AntiqueGold, PaleGold),
                startY = tip.y - 4.6f * s,
                endY = tip.y + 4.6f * s
            )
        )
        // Dark ink slit + breather hole on nib
        drawLine(
            color = Color(0xFF3E202C),
            start = tip,
            end = Offset(tip.x + 9.2f * s, tip.y),
            strokeWidth = 0.85f * s
        )
        drawCircle(
            color = Color(0xFF3E202C),
            radius = 1.15f * s,
            center = Offset(tip.x + 9.4f * s, tip.y)
        )
        // Tiny wet ink bead at exact point
        drawCircle(
            color = VelvetRoseDeep,
            radius = 1.1f * s,
            center = tip
        )

        // 2. Rose-gold grip section ring
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(PaleGold, RoseGold, AntiqueGold),
                startY = tip.y - 3.9f * s,
                endY = tip.y + 3.9f * s
            ),
            topLeft = Offset(tip.x + 15.2f * s, tip.y - 3.9f * s),
            size = Size(5.5f * s, 7.8f * s),
            cornerRadius = CornerRadius(1.2f * s, 1.2f * s)
        )

        // 3. Velvet burgundy lacquered fountain pen barrel
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(barrelHighlight, barrelPrimary, Color(0xFF421024), barrelHighlight),
                startY = tip.y - 4.5f * s,
                endY = tip.y + 4.5f * s
            ),
            topLeft = Offset(tip.x + 20.5f * s, tip.y - 4.3f * s),
            size = Size(34f * s, 8.6f * s),
            cornerRadius = CornerRadius(3.2f * s, 3.2f * s)
        )

        // 4. Glossy lacquer specular highlight line along barrel
        drawLine(
            color = Color.White.copy(alpha = 0.42f),
            start = Offset(tip.x + 22f * s, tip.y - 2.3f * s),
            end = Offset(tip.x + 51f * s, tip.y - 2.3f * s),
            strokeWidth = 1.1f * s
        )

        // 5. Champagne gold decorative band & finial cap
        drawRect(
            brush = Brush.verticalGradient(listOf(PaleGold, ChampagneGold, AntiqueGold)),
            topLeft = Offset(tip.x + 45f * s, tip.y - 4.4f * s),
            size = Size(2.4f * s, 8.8f * s)
        )
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(PaleGold, ChampagneGold, AntiqueGold)),
            topLeft = Offset(tip.x + 53.5f * s, tip.y - 3.6f * s),
            size = Size(4.2f * s, 7.2f * s),
            cornerRadius = CornerRadius(2.5f * s, 2.5f * s)
        )
    }
}
