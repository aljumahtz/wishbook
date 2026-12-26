package com.example.ui.book

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.MessageEntity
import com.example.ui.components.AnimatedPortraitFrame
import com.example.ui.components.HandwritingPenText
import com.example.ui.components.OrnamentalRoseDivider
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamParchment
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.GreatVibesFontFamily
import com.example.ui.theme.IslamicEmerald
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicParchment
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.MutedRoseInk
import com.example.ui.theme.PaleGold
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.RoseGold
import com.example.ui.theme.VelvetRose
import com.example.ui.theme.VelvetRoseDeep
import com.example.ui.theme.WhisperPink
import kotlinx.coroutines.launch

/**
 * Renders a single luxury storybook page inside the 3D book or in the Editor live preview.
 */
@Composable
fun BookPageSurface(
    message: MessageEntity,
    chapterTitle: String,
    pageNumber: Int,
    totalPages: Int,
    animatePortrait: Boolean = true,
    animateTextReveal: Boolean = true,
    penTypingEnabled: Boolean = true,
    reserveGuideSpace: Boolean = false,
    onPenTick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val usePen = animateTextReveal && penTypingEnabled
    val scrollState = rememberScrollState()
    val scrollScope = rememberCoroutineScope()
    var replayCount by remember(message.id) { mutableIntStateOf(0) }
    var skipSignal by remember(message.id, replayCount) { mutableIntStateOf(0) }
    var bodyFinished by remember(message.id, replayCount, usePen) { mutableStateOf(!usePen) }
    var sigFinished by remember(message.id, replayCount, usePen) { mutableStateOf(!usePen) }

    LaunchedEffect(message.id) {
        scrollState.scrollTo(0)
    }

    val revealAlpha = remember(message.id) { Animatable(if (animateTextReveal) 0f else 1f) }
    LaunchedEffect(message.id, animateTextReveal) {
        if (animateTextReveal) {
            revealAlpha.snapTo(0.25f)
            revealAlpha.animateTo(1f, animationSpec = tween(durationMillis = 520))
        } else {
            revealAlpha.snapTo(1f)
        }
    }

    val isIslamic = message.bgTheme == "EMERALD_PEACE" || message.arabicText.isNotBlank()
    val borderAccent = if (isIslamic) IslamicGold else ChampagneGold
    val titleColor = if (isIslamic) IslamicEmerald else VelvetRoseDeep
    val bodyColor = Color(message.textColorHex.takeIf { it != 0L } ?: 0xFF2D1C22)

    val bgBrush = when (message.bgTheme) {
        "BLUSH" -> Brush.verticalGradient(listOf(IvoryPaper, WhisperPink, BlushPink.copy(alpha = 0.55f)))
        "GOLD_MIST" -> Brush.verticalGradient(listOf(IvoryPaper, PaleGold.copy(alpha = 0.25f), CreamParchment))
        "EMERALD_PEACE" -> Brush.verticalGradient(listOf(IslamicParchment, Color(0xFFEAF3EE), IvoryPaper))
        "ROSE_VELLUM" -> Brush.verticalGradient(listOf(WhisperPink, IvoryPaper, Color(0xFFF5E0E6)))
        else -> Brush.verticalGradient(listOf(IvoryPaper, CreamParchment.copy(alpha = 0.72f), IvoryPaper))
    }

    val bodyFont = when (message.fontStyle) {
        "HANDWRITTEN" -> GreatVibesFontFamily
        "SERIF" -> PlayfairDisplayFontFamily
        else -> LoraFontFamily
    }
    val bodySize = if (message.fontStyle == "HANDWRITTEN") 23.sp else 15.5.sp
    val bodyLineHeight = if (message.fontStyle == "HANDWRITTEN") 32.sp else 24.sp

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_parchment_bg)
    } else null

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(topEnd = 14.dp, bottomEnd = 14.dp, topStart = 4.dp, bottomStart = 4.dp))
            .background(bgBrush)
    ) {
        // Subtle handmade cotton parchment rose background layer
        AsyncImage(
            model = R.drawable.img_parchment_bg,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (isIslamic) 0.16f else 0.42f)
        )

        // Realistic left spine crease shadow
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0x364A2533),
                        Color(0x164A2533),
                        Color.Transparent
                    ),
                    startX = 0f,
                    endX = 34.dp.toPx()
                ),
                size = androidx.compose.ui.geometry.Size(34.dp.toPx(), size.height)
            )
            // Subtle right gilded edge highlight
            drawLine(
                color = ChampagneGold.copy(alpha = 0.5f),
                start = Offset(size.width - 1.5.dp.toPx(), 0f),
                end = Offset(size.width - 1.5.dp.toPx(), size.height),
                strokeWidth = 2.dp.toPx()
            )
        }

        // Inner filigree gold border
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            borderAccent.copy(alpha = 0.65f),
                            borderAccent.copy(alpha = 0.25f),
                            borderAccent.copy(alpha = 0.65f)
                        )
                    ),
                    shape = RoundedCornerShape(10.dp)
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = usePen && (!bodyFinished || !sigFinished)
                ) { skipSignal++ }
                .padding(
                    start = 24.dp,
                    end = 26.dp,
                    top = 22.dp,
                    bottom = if (reserveGuideSpace) 118.dp else 28.dp
                )
                .alpha(revealAlpha.value),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Chapter Header Ribbon
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                StickerBadge(sticker = message.sticker, tint = if (isIslamic) IslamicEmerald else VelvetRose)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = chapterTitle.uppercase(),
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.3.sp,
                    color = MutedRoseInk,
                    maxLines = 1
                )
            }

            Spacer(Modifier.height(10.dp))

            // Page Title
            Text(
                text = message.title,
                fontFamily = if (message.isFinalPage) GreatVibesFontFamily else PlayfairDisplayFontFamily,
                fontSize = if (message.isFinalPage) 36.sp else 21.sp,
                fontWeight = FontWeight.Bold,
                color = titleColor,
                textAlign = TextAlign.Center,
                lineHeight = if (message.isFinalPage) 42.sp else 27.sp
            )

            Spacer(Modifier.height(8.dp))
            OrnamentalRoseDivider(
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .height(18.dp),
                color = borderAccent
            )

            // Animated Portrait Photo if attached
            if (message.photoPath.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                AnimatedPortraitFrame(
                    photoPath = message.photoPath,
                    frameStyle = message.photoFrame,
                    animated = animatePortrait,
                    contentDescription = "Memory photo for ${message.title}",
                    modifier = Modifier.size(if (message.isFinalPage) 168.dp else 148.dp)
                )
                Spacer(Modifier.height(12.dp))
            } else {
                Spacer(Modifier.height(10.dp))
            }

            // Verified Islamic Dua Block (RTL Arabic + Transliteration + Kiswahili + English + Source)
            if (message.arabicText.isNotBlank()) {
                Surface(
                    color = Color.White.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, IslamicGold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = message.arabicText,
                                fontFamily = AmiriFontFamily,
                                fontSize = 23.sp,
                                lineHeight = 38.sp,
                                fontWeight = FontWeight.Bold,
                                color = IslamicEmerald,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (message.transliteration.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "\"${message.transliteration}\"",
                                fontFamily = LoraFontFamily,
                                fontStyle = FontStyle.Italic,
                                fontSize = 13.sp,
                                color = EspressoInk,
                                textAlign = TextAlign.Center
                            )
                        }
                        if (message.englishTranslation.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "EN: ${message.englishTranslation}",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.5.sp,
                                lineHeight = 19.sp,
                                color = EspressoInk,
                                textAlign = TextAlign.Center
                            )
                        }
                        if (message.swahiliTranslation.isNotBlank()) {
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = "SW: ${message.swahiliTranslation}",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.5.sp,
                                lineHeight = 19.sp,
                                color = MutedRoseInk,
                                textAlign = TextAlign.Center
                            )
                        }
                        if (message.referenceSource.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(IslamicEmerald.copy(alpha = 0.1f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = "Verified source",
                                    tint = IslamicEmerald,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = message.referenceSource,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = IslamicEmerald
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            // Main message body written live by the animated golden fountain pen
            HandwritingPenText(
                text = message.body,
                active = animateTextReveal,
                enabled = usePen,
                skipSignal = skipSignal,
                replayKey = Pair(message.id, replayCount),
                fontFamily = if (message.arabicText.isNotBlank()) LoraFontFamily else bodyFont,
                fontSize = if (message.arabicText.isNotBlank()) 13.5.sp else bodySize,
                lineHeight = if (message.arabicText.isNotBlank()) 21.sp else bodyLineHeight,
                color = bodyColor,
                textAlign = TextAlign.Center,
                accentColor = if (isIslamic) IslamicEmerald else VelvetRose,
                onPenTick = onPenTick,
                onFinished = { bodyFinished = true },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(14.dp))

            // Handwritten signature written smoothly right after the body finishes
            if (message.signature.isNotBlank()) {
                HandwritingPenText(
                    text = message.signature,
                    active = animateTextReveal && bodyFinished,
                    enabled = usePen,
                    skipSignal = skipSignal,
                    replayKey = Pair(message.id, replayCount),
                    fontFamily = GreatVibesFontFamily,
                    fontSize = 21.sp,
                    lineHeight = 27.sp,
                    color = if (isIslamic) IslamicEmerald else VelvetRose,
                    textAlign = TextAlign.Center,
                    accentColor = ChampagneGold,
                    onPenTick = onPenTick,
                    onFinished = { sigFinished = true },
                    modifier = Modifier.fillMaxWidth(0.92f)
                )
            }

            if (usePen && bodyFinished && sigFinished) {
                IconButton(
                    onClick = {
                        replayCount++
                        bodyFinished = false
                        sigFinished = false
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Replay pen writing animation",
                        tint = RoseGold.copy(alpha = 0.72f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Footer page number
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(RoseGold.copy(alpha = 0.6f))
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Page $pageNumber of $totalPages",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 10.sp,
                    color = MutedRoseInk,
                    letterSpacing = 0.6.sp
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(RoseGold.copy(alpha = 0.6f))
                )
            }
        }

        // Top soft parchment fade hint when user has scrolled downwards
        if (scrollState.canScrollBackward) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(start = 13.dp, end = 13.dp, top = 13.dp)
                    .height(26.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                (if (isIslamic) IslamicParchment else IvoryPaper).copy(alpha = 0.92f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        // Bottom soft fade hint when message content exceeds downwards
        if (scrollState.canScrollForward) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(start = 13.dp, end = 13.dp, bottom = 13.dp)
                    .height(48.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                (if (isIslamic) IslamicParchment else IvoryPaper).copy(alpha = 0.88f)
                            )
                        )
                    )
            )
            // Tappable "Scroll down" pill positioned cleanly so it never hides text
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 16.dp, bottom = 14.dp)
                    .minimumInteractiveComponentSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        scrollScope.launch {
                            scrollState.animateScrollBy(240f)
                        }
                    }
                    .testTag("page_scroll_more_button"),
                contentAlignment = Alignment.CenterStart
            ) {
                Surface(
                    shape = CircleShape,
                    color = IvoryPaper.copy(alpha = 0.95f),
                    shadowElevation = 3.dp,
                    modifier = Modifier.border(1.dp, ChampagneGold.copy(alpha = 0.65f), CircleShape)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "Scroll",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isIslamic) IslamicEmerald else VelvetRoseDeep
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Scroll down to read more",
                            tint = if (isIslamic) IslamicEmerald else VelvetRose,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        // Delicate rose-gold vertical scrollbar track & thumb when content exceeds page height
        if (scrollState.maxValue > 0) {
            Canvas(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 15.dp, top = 26.dp, bottom = 26.dp)
                    .width(4.dp)
                    .fillMaxHeight()
            ) {
                val trackH = size.height
                drawRoundRect(
                    color = borderAccent.copy(alpha = 0.16f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                val fractionVisible = (trackH / (trackH + scrollState.maxValue.toFloat())).coerceIn(0.18f, 0.78f)
                val thumbH = trackH * fractionVisible
                val scrollFrac = if (scrollState.maxValue > 0) {
                    scrollState.value.toFloat() / scrollState.maxValue.toFloat()
                } else 0f
                val thumbY = (trackH - thumbH) * scrollFrac
                drawRoundRect(
                    color = (if (isIslamic) IslamicGold else RoseGold).copy(alpha = 0.72f),
                    topLeft = Offset(0f, thumbY),
                    size = Size(size.width, thumbH),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
        }
    }
}

@Composable
private fun StickerBadge(sticker: String, tint: Color) {
    val icon = when (sticker) {
        "heart" -> Icons.Rounded.Favorite
        "rose" -> Icons.Rounded.LocalFlorist
        "star" -> Icons.Rounded.Star
        "moon" -> Icons.Rounded.NightsStay
        "graduation" -> Icons.Rounded.School
        "spark", "butterfly" -> Icons.Rounded.AutoAwesome
        else -> return
    }
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint.copy(alpha = 0.8f),
        modifier = Modifier.size(14.dp)
    )
}
