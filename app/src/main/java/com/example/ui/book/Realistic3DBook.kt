package com.example.ui.book

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.MessageEntity
import com.example.ui.components.AnimatedPortraitFrame
import com.example.ui.components.JesusWalkingGuide
import com.example.ui.components.OrnamentalRoseDivider
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamParchment
import com.example.ui.theme.GreatVibesFontFamily
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.PaleGold
import com.example.ui.theme.PaperShadowEdge
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.RoseGold
import com.example.ui.theme.SoftVellum
import com.example.ui.theme.VelvetRose
import com.example.ui.theme.VelvetRoseDeep
import com.example.ui.theme.WarmGoldGlow
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Interactive 3D hardcover book with:
 * - Physical hardcover depth, raised gold-ribbed spine, gilded stacked pages
 * - Floating ambient camera motion + shimmer sweep across gold lettering
 * - Physical cover rotation around spine when opening ("Open My Book")
 * - True curved page-curl physics with dynamic shadow, specular highlight ridge,
 *   reverse parchment underside, and smooth touch-drag/button page turning.
 */
@Composable
fun Realistic3DBook(
    isOpen: Boolean,
    pages: List<MessageEntity>,
    chapterTitleFor: (Long) -> String,
    currentIndex: Int,
    animatePortrait: Boolean,
    penTypingEnabled: Boolean = true,
    showJesusGuide: Boolean = true,
    requestedTurnSeq: Int = 0,
    requestedTurnDir: Int = 0,
    onRequestOpen: () -> Unit,
    onPageChanged: (Int) -> Unit,
    onTurnSound: () -> Unit,
    onPenTick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()

    // Page-curl turn state: turnDir = 1 (next), -1 (prev), 0 (idle)
    val curlAnim = remember { Animatable(0f) }
    var turnDir by remember { mutableIntStateOf(0) }
    var targetIndex by remember { mutableIntStateOf(currentIndex) }
    var dragAccumulator by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }

    // Full multi-stage opening timeline: 0f = closed hardcover -> 1f = cover + 3 cascading flyleaves fully open
    val openTimeline = remember { Animatable(if (isOpen) 1f else 0f) }
    LaunchedEffect(isOpen) {
        if (isOpen) {
            openTimeline.animateTo(1f, tween(durationMillis = 2450, easing = EaseInOutCubic))
        } else {
            turnDir = 0
            curlAnim.snapTo(0f)
            openTimeline.animateTo(0f, tween(durationMillis = 1150, easing = FastOutSlowInEasing))
        }
    }

    val openT = openTimeline.value
    val coverProgressVal = (openT / 0.48f).coerceIn(0f, 1f)
    val leaf1Progress = ((openT - 0.28f) / 0.36f).coerceIn(0f, 1f)
    val leaf2Progress = ((openT - 0.44f) / 0.38f).coerceIn(0f, 1f)
    val leaf3Progress = ((openT - 0.62f) / 0.36f).coerceIn(0f, 1f)

    // Floating breathing animation for the closed 3D book
    val ambient = rememberInfiniteTransition(label = "book_ambient")
    val floatY by ambient.animateFloat(
        initialValue = -6f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(tween(3600, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "floatY"
    )
    val tiltY by ambient.animateFloat(
        initialValue = -11f,
        targetValue = -4f,
        animationSpec = infiniteRepeatable(tween(5200, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "tiltY"
    )
    val shimmerX by ambient.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmer"
    )

    val ribbonSway by ambient.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(3400, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "ribbonSway"
    )

    LaunchedEffect(currentIndex) {
        if (!isDragging && turnDir == 0) {
            targetIndex = currentIndex
        }
    }

    val safeIndex = currentIndex.coerceIn(0, (pages.size - 1).coerceAtLeast(0))
    val activePage = pages.getOrNull(safeIndex)
    val underlyingPage = pages.getOrNull(targetIndex.coerceIn(0, (pages.size - 1).coerceAtLeast(0))) ?: activePage

    fun finishTurn(dir: Int, nextIdx: Int) {
        if (dir == 0 || pages.isEmpty()) return
        scope.launch {
            onTurnSound()
            curlAnim.animateTo(1f, tween(durationMillis = 560, easing = FastOutSlowInEasing))
            onPageChanged(nextIdx.coerceIn(0, pages.lastIndex))
            turnDir = 0
            curlAnim.snapTo(0f)
        }
    }

    // Trigger real animated curved page-curl when user taps Next / Previous buttons!
    LaunchedEffect(requestedTurnSeq) {
        if (requestedTurnSeq > 0 && isOpen && openT > 0.9f && turnDir == 0 && !isDragging && pages.size > 1) {
            val nextIdx = (safeIndex + requestedTurnDir).coerceIn(0, pages.lastIndex)
            if (nextIdx != safeIndex) {
                targetIndex = nextIdx
                turnDir = requestedTurnDir
                curlAnim.snapTo(0f)
                finishTurn(requestedTurnDir, nextIdx)
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val bookWidth: Dp = (maxWidth * 0.88f).coerceIn(220.dp, 480.dp).coerceAtMost(maxWidth)
        val bookHeight: Dp = (maxHeight * 0.90f).coerceIn(200.dp, 620.dp).coerceAtMost(maxHeight)
        val closed = coverProgressVal < 0.04f
        val openScale = 0.93f + 0.07f * coverProgressVal
        val depthShiftY = if (closed) floatY else floatY * 0.22f
        val bookTiltY = tiltY * (1f - coverProgressVal)
        val bookTiltX = 6.5f * (1f - coverProgressVal)

        // Ground contact shadow beneath floating 3D book
        Canvas(
            modifier = Modifier
                .width(bookWidth * 1.05f)
                .height(34.dp)
                .align(Alignment.BottomCenter)
                .offset(y = (-6).dp)
        ) {
            val shadowScale = 1f - (depthShiftY / 60f)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        VelvetRoseDeep.copy(alpha = 0.28f * shadowScale),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.width * 0.48f
                ),
                topLeft = Offset(size.width * 0.08f, size.height * 0.2f),
                size = Size(size.width * 0.84f, size.height * 0.7f)
            )
        }

        // Main 3D book container
        Box(
            modifier = Modifier
                .width(bookWidth)
                .height(bookHeight)
                .graphicsLayer {
                    translationY = depthShiftY
                    scaleX = openScale
                    scaleY = openScale
                    rotationY = bookTiltY
                    rotationX = bookTiltX
                    cameraDistance = 18f * density
                }
                .pointerInput(isOpen, safeIndex, pages.size) {
                    if (!isOpen || pages.size <= 1) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = {
                            isDragging = true
                            dragAccumulator = 0f
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            dragAccumulator += dragAmount
                            val w = size.width.toFloat().coerceAtLeast(1f)
                            if (dragAccumulator < -8f && safeIndex < pages.lastIndex) {
                                turnDir = 1
                                targetIndex = safeIndex + 1
                                val p = (-dragAccumulator / (w * 0.75f)).coerceIn(0f, 0.96f)
                                scope.launch { curlAnim.snapTo(p) }
                            } else if (dragAccumulator > 8f && safeIndex > 0) {
                                turnDir = -1
                                targetIndex = safeIndex - 1
                                val p = (dragAccumulator / (w * 0.75f)).coerceIn(0f, 0.96f)
                                scope.launch { curlAnim.snapTo(p) }
                            }
                        },
                        onDragEnd = {
                            isDragging = false
                            if (turnDir != 0) {
                                val p = curlAnim.value
                                if (p > 0.22f) {
                                    finishTurn(turnDir, targetIndex)
                                } else {
                                    scope.launch {
                                        curlAnim.animateTo(0f, tween(260))
                                        turnDir = 0
                                    }
                                }
                            }
                        },
                        onDragCancel = {
                            isDragging = false
                            scope.launch {
                                curlAnim.animateTo(0f, tween(220))
                                turnDir = 0
                            }
                        }
                    )
                }
        ) {
            // 1. Back cover & thickness block (right gilded stacked pages + bottom gilded edge)
            val thicknessDp = 18.dp
            val pageProgressRatio = if (pages.size > 1) safeIndex.toFloat() / pages.lastIndex else 0f
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(x = thicknessDp * 0.55f, y = thicknessDp * 0.45f)
                    .clip(RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp, topStart = 8.dp, bottomStart = 8.dp))
                    .background(VelvetRoseDeep)
                    .border(
                        1.dp,
                        ChampagneGold.copy(alpha = 0.5f),
                        RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp, topStart = 8.dp, bottomStart = 8.dp)
                    )
            )

            // Visible cream gilded stacked paper block
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 4.dp)
                    .offset(x = 8.dp, y = 4.dp)
                    .clip(RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp, topStart = 4.dp, bottomStart = 4.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(CreamParchment, SoftVellum, PaperShadowEdge)
                        )
                    )
                    // Fine horizontal/vertical paper leaf striations
                    val lines = 9
                    for (i in 1..lines) {
                        val x = size.width - (i * 1.4f).dp.toPx()
                        drawLine(
                            color = if (i % 2 == 0) ChampagneGold.copy(alpha = 0.35f) else PaperShadowEdge.copy(alpha = 0.65f),
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = 0.8.dp.toPx()
                        )
                    }
                    // Bottom paper edge striations
                    for (j in 1..5) {
                        val y = size.height - (j * 1.3f).dp.toPx()
                        drawLine(
                            color = PaperShadowEdge.copy(alpha = 0.55f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 0.8.dp.toPx()
                        )
                    }
                    // Left thickness representing already-turned pages
                    if (isOpen && pageProgressRatio > 0.01f) {
                        val leftStackW = (10f * pageProgressRatio).dp.toPx()
                        drawRect(
                            color = CreamParchment.copy(alpha = 0.9f),
                            topLeft = Offset(0f, 0f),
                            size = Size(leftStackW, size.height)
                        )
                    }
                }
            }

            // 2. Exposed underlying interior page (revealed as cover opens OR page curls away)
            if (underlyingPage != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp)
                        .shadow(10.dp, RoundedCornerShape(topEnd = 14.dp, bottomEnd = 14.dp))
                ) {
                    val basePage = if (turnDir == 1) underlyingPage else activePage!!
                    val basePageIdx = if (turnDir == 1) targetIndex else safeIndex
                    BookPageSurface(
                        message = basePage,
                        chapterTitle = chapterTitleFor(basePage.chapterId),
                        pageNumber = basePageIdx + 1,
                        totalPages = pages.size.coerceAtLeast(1),
                        animatePortrait = animatePortrait && openT > 0.72f,
                        animateTextReveal = isOpen && openT > 0.94f && turnDir == 0,
                        penTypingEnabled = penTypingEnabled,
                        reserveGuideSpace = showJesusGuide && isOpen,
                        onPenTick = onPenTick
                    )
                    // Dynamic cast shadow falling onto Page 1 while cover/flyleaves swing open
                    if (openT < 0.99f) {
                        val openingShadow = ((1f - openT) * 0.55f).coerceIn(0f, 0.55f)
                        val lightEdge = openT.coerceIn(0f, 1f)
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF31101C).copy(alpha = openingShadow),
                                        WarmGoldGlow.copy(alpha = 0.14f * (1f - lightEdge)),
                                        Color.Transparent
                                    )
                                )
                            )
                        }
                    }
                    // Dynamic cast shadow falling onto underlying page during curl
                    if (turnDir != 0) {
                        val shadowAlpha = (1f - curlAnim.value) * 0.42f
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val foldX = if (turnDir == 1) size.width * (1f - curlAnim.value) else size.width * curlAnim.value
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color.Black.copy(alpha = shadowAlpha), Color.Transparent),
                                    startX = (foldX - 24.dp.toPx()).coerceAtLeast(0f),
                                    endX = (foldX + 76.dp.toPx()).coerceAtMost(size.width)
                                )
                            )
                        }
                    }
                }
            }

            // 2b. Real Jesus Christ holding Neema walking lovingly from one page after another
            if (isOpen && openT > 0.88f && showJesusGuide) {
                JesusWalkingGuide(
                    visible = true,
                    currentPageIndex = safeIndex,
                    turnDir = turnDir,
                    curlProgress = curlAnim.value,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp)
                )
            }

            // 3. Actively turning curled page mesh (visible during drag or animated turn)
            if (turnDir != 0 && activePage != null && openT > 0.92f) {
                val p = curlAnim.value.coerceIn(0f, 1f)
                val curlRotY = if (turnDir == 1) -p * 175f else -(1f - p) * 175f
                val bowScaleY = 1f + sin(p * PI.toFloat()) * 0.035f
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp)
                        .graphicsLayer {
                            transformOrigin = TransformOrigin(0f, 0.5f)
                            rotationY = curlRotY
                            scaleY = bowScaleY
                            cameraDistance = 20f * density
                        }
                        .shadow(elevation = (8f + 14f * sin(p * PI.toFloat())).dp, RoundedCornerShape(14.dp))
                ) {
                    if (kotlin.math.abs(curlRotY) < 90f) {
                        // Front face of curling page (current page turning forward, or previous page returning back)
                        val frontPage = if (turnDir == -1 && underlyingPage != null) underlyingPage else activePage
                        val frontPageIdx = if (turnDir == -1) targetIndex else safeIndex
                        BookPageSurface(
                            message = frontPage,
                            chapterTitle = chapterTitleFor(frontPage.chapterId),
                            pageNumber = frontPageIdx + 1,
                            totalPages = pages.size.coerceAtLeast(1),
                            animatePortrait = false,
                            animateTextReveal = false
                        )
                    } else {
                        // Realistic cream-vellum underside reverse face of turning paper
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(SoftVellum, CreamParchment, IvoryPaper, SoftVellum)
                                    )
                                )
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val ridgeX = size.width * (0.28f + 0.4f * (1f - p))
                                drawRect(
                                    brush = Brush.horizontalGradient(
                                        listOf(
                                            Color.Transparent,
                                            Color.White.copy(alpha = 0.55f),
                                            PaperShadowEdge.copy(alpha = 0.45f),
                                            Color.Transparent
                                        ),
                                        startX = ridgeX - 40.dp.toPx(),
                                        endX = ridgeX + 55.dp.toPx()
                                    )
                                )
                            }
                        }
                    }

                    // Dynamic cylindrical specular highlight + curl shadow across the turning sheet
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val sheen = sin(p * PI.toFloat()).coerceIn(0f, 1f)
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.14f * sheen),
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.36f * sheen),
                                    Color.Black.copy(alpha = 0.18f * sheen)
                                )
                            )
                        )
                    }
                }
            }

            // 4. Cylindrical curl-edge ribbon sliding across viewport during turn (enhances 3D bend illusion)
            if (turnDir != 0 && openT > 0.92f) {
                val p = curlAnim.value.coerceIn(0f, 1f)
                val edgeIntensity = sin(p * PI.toFloat())
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp)
                ) {
                    val xPos = if (turnDir == 1) size.width * (1f - p) else size.width * p
                    val curlWidth = (18f + 26f * edgeIntensity).dp.toPx()
                    val curve = Path().apply {
                        moveTo(xPos, 0f)
                        quadraticTo(xPos + curlWidth * 0.45f, size.height * 0.5f, xPos, size.height)
                        lineTo((xPos - curlWidth * 0.55f).coerceAtLeast(0f), size.height)
                        quadraticTo(
                            (xPos - curlWidth * 0.1f).coerceAtLeast(0f),
                            size.height * 0.5f,
                            (xPos - curlWidth * 0.55f).coerceAtLeast(0f),
                            0f
                        )
                        close()
                    }
                    drawPath(
                        path = curve,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.18f * edgeIntensity),
                                IvoryPaper.copy(alpha = 0.72f * edgeIntensity),
                                ChampagneGold.copy(alpha = 0.25f * edgeIntensity)
                            ),
                            startX = (xPos - curlWidth).coerceAtLeast(0f),
                            endX = xPos + curlWidth
                        )
                    )
                }
            }

            // 4b. Swaying velvet burgundy silk ribbon bookmark hanging from the spine
            if (openT > 0.5f) {
                val ribAlpha = ((openT - 0.5f) / 0.5f).coerceIn(0f, 1f)
                Canvas(
                    modifier = Modifier
                        .width(18.dp)
                        .height(bookHeight + 22.dp)
                        .align(Alignment.TopStart)
                        .offset(x = 24.dp, y = 0.dp)
                        .alpha(ribAlpha)
                        .graphicsLayer {
                            transformOrigin = TransformOrigin(0.5f, 0f)
                            rotationZ = ribbonSway * 0.45f
                        }
                ) {
                    val ribW = size.width
                    val ribH = size.height
                    val ribPath = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(ribW, 0f)
                        lineTo(ribW, ribH)
                        lineTo(ribW * 0.5f, ribH - 12.dp.toPx())
                        lineTo(0f, ribH)
                        close()
                    }
                    drawPath(
                        path = ribPath,
                        brush = Brush.horizontalGradient(
                            listOf(VelvetRoseDeep, VelvetRose, Color(0xFFB33B67), VelvetRoseDeep)
                        )
                    )
                    drawLine(
                        color = PaleGold.copy(alpha = 0.72f),
                        start = Offset(ribW * 0.2f, 0f),
                        end = Offset(ribW * 0.2f, ribH - 6.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawLine(
                        color = PaleGold.copy(alpha = 0.72f),
                        start = Offset(ribW * 0.8f, 0f),
                        end = Offset(ribW * 0.8f, ribH - 6.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }

            // 4c. REAL CASCADING OPENING PAGES (3 staggered leaves fanning past after hardcover lifts!)
            // Leaf 3 (closest to Page 1 — cotton flyleaf turning last)
            if (leaf3Progress in 0f..0.98f && openT > 0.02f) {
                OpeningFlyleafSheet(
                    progress = leaf3Progress,
                    title = "",
                    subtitle = "",
                    isVellum = false,
                    alphaBase = 1f,
                    modifier = Modifier.fillMaxSize().padding(start = 10.dp)
                )
            }
            // Leaf 2 (Dedicated Half-Title Ex-Libris Sheet — "Dedicated to Neema")
            if (leaf2Progress in 0f..0.98f && openT > 0.02f) {
                OpeningFlyleafSheet(
                    progress = leaf2Progress,
                    title = "Dedicated to Neema",
                    subtitle = "From aljumahtz\nthe one who adores you the most ❤️",
                    isVellum = false,
                    alphaBase = 1f,
                    cameoPhotoPath = "drawable:img_aljumahtz_portrait",
                    modifier = Modifier.fillMaxSize().padding(start = 10.dp)
                )
            }
            // Leaf 1 (Sheer translucent ivory tissue-vellum guard sheet flipping open first!)
            if (leaf1Progress in 0f..0.98f && openT > 0.02f) {
                OpeningFlyleafSheet(
                    progress = leaf1Progress,
                    title = "✦",
                    subtitle = "A Keepsake Storybook",
                    isVellum = true,
                    alphaBase = 0.82f,
                    modifier = Modifier.fillMaxSize().padding(start = 10.dp)
                )
            }

            // 5. Realistic velvet ribbed left spine
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .fillMaxHeight()
                    .align(Alignment.CenterStart)
                    .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(VelvetRoseDeep, VelvetRose, Color(0xFFA74267), VelvetRoseDeep)
                        )
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    listOf(0.14f, 0.26f, 0.74f, 0.86f).forEach { frac ->
                        val y = size.height * frac
                        drawLine(
                            brush = Brush.horizontalGradient(
                                listOf(AntiqueGold, PaleGold, ChampagneGold, AntiqueGold)
                            ),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 3.dp.toPx()
                        )
                    }
                }
            }

            // 6. Front Hardcover physically rotating open around the spine with inside bookplate!
            if (coverProgressVal < 0.99f) {
                val rotAngle = -coverProgressVal * 176f
                val showBackEndpaper = rotAngle < -90f
                val coverAlpha = (1f - ((coverProgressVal - 0.80f) / 0.20f).coerceIn(0f, 1f))

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 8.dp)
                        .graphicsLayer {
                            transformOrigin = TransformOrigin(0f, 0.5f)
                            rotationY = rotAngle
                            cameraDistance = 22f * density
                            alpha = coverAlpha
                        }
                        .shadow(20.dp, RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp, topStart = 6.dp, bottomStart = 6.dp))
                        .clip(RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp, topStart = 6.dp, bottomStart = 6.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = !isOpen
                        ) { onRequestOpen() }
                        .testTag("book_front_cover")
                ) {
                    if (!showBackEndpaper) {
                        LuxuryHardcoverFront(
                            shimmerX = shimmerX,
                            animatePortrait = animatePortrait
                        )
                    } else {
                        // Marbled rose-gold inside endpaper & gold bookplate seen as cover hinges open
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(VelvetRoseDeep, VelvetRose, Color(0xFFA74267), VelvetRoseDeep)
                                    )
                                )
                                .border(2.dp, ChampagneGold.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.68f)
                                    .border(1.dp, PaleGold.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                                    .background(VelvetRoseDeep.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                    .padding(18.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Ex Libris\nNeema",
                                    fontFamily = GreatVibesFontFamily,
                                    fontSize = 30.sp,
                                    color = PaleGold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Individual curling flyleaf sheet used in the real book opening cascade.
 */
@Composable
private fun OpeningFlyleafSheet(
    progress: Float,
    title: String,
    subtitle: String,
    isVellum: Boolean,
    alphaBase: Float,
    cameoPhotoPath: String = "",
    modifier: Modifier = Modifier
) {
    val p = progress.coerceIn(0f, 1f)
    val rotY = -p * 174f
    val bowY = 1f + sin(p * PI.toFloat()) * 0.042f
    val sheen = sin(p * PI.toFloat()).coerceIn(0f, 1f)
    val fadeOut = (1f - ((p - 0.80f) / 0.20f).coerceIn(0f, 1f)) * alphaBase
    val showingBack = rotY < -90f

    Box(
        modifier = modifier
            .graphicsLayer {
                transformOrigin = TransformOrigin(0f, 0.5f)
                rotationY = rotY
                scaleY = bowY
                cameraDistance = 20f * density
                alpha = fadeOut
            }
            .shadow(
                elevation = (4f + 14f * sheen).dp,
                shape = RoundedCornerShape(topEnd = 14.dp, bottomEnd = 14.dp)
            )
            .clip(RoundedCornerShape(topEnd = 14.dp, bottomEnd = 14.dp))
            .background(
                if (isVellum) {
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xE8FFFDF9),
                            Color(0xCCFFF6EA),
                            Color(0xE0FBF0E4)
                        )
                    )
                } else {
                    Brush.horizontalGradient(
                        listOf(SoftVellum, IvoryPaper, CreamParchment, IvoryPaper)
                    )
                }
            )
            .border(
                width = 1.dp,
                color = ChampagneGold.copy(alpha = if (isVellum) 0.35f else 0.55f),
                shape = RoundedCornerShape(topEnd = 14.dp, bottomEnd = 14.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!showingBack && title.isNotBlank()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp)
            ) {
                OrnamentalRoseDivider(
                    modifier = Modifier.fillMaxWidth(0.65f).height(18.dp),
                    color = ChampagneGold
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = title,
                    fontFamily = if (isVellum) PlayfairDisplayFontFamily else GreatVibesFontFamily,
                    fontSize = if (isVellum) 28.sp else 36.sp,
                    color = if (isVellum) ChampagneGold else VelvetRoseDeep,
                    textAlign = TextAlign.Center
                )
                if (cameoPhotoPath.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    AnimatedPortraitFrame(
                        photoPath = cameoPhotoPath,
                        frameStyle = "GOLD_OVAL",
                        animated = true,
                        contentDescription = "Portrait of aljumahtz",
                        modifier = Modifier.size(92.dp)
                    )
                }
                if (subtitle.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = subtitle,
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = RoseGold,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(Modifier.height(14.dp))
                OrnamentalRoseDivider(
                    modifier = Modifier.fillMaxWidth(0.65f).height(18.dp),
                    color = ChampagneGold
                )
            }
        }

        // Dynamic cylindrical curved page sheen & shadow moving along leaf fold
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF421C2A).copy(alpha = 0.22f * (1f - p * 0.5f)),
                        Color.Transparent,
                        Color.White.copy(alpha = 0.48f * sheen),
                        Color.Black.copy(alpha = 0.16f * sheen)
                    )
                )
            )
            // Delicate gilded leaf edge
            drawLine(
                color = ChampagneGold.copy(alpha = 0.55f),
                start = Offset(size.width - 1.dp.toPx(), 0f),
                end = Offset(size.width - 1.dp.toPx(), size.height),
                strokeWidth = 2.dp.toPx()
            )
        }
    }
}

@Composable
private fun LuxuryHardcoverFront(
    shimmerX: Float,
    animatePortrait: Boolean
) {
    val previewCover = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_book_cover_roses)
    } else null

    Box(modifier = Modifier.fillMaxSize()) {
        AsyncImage(
            model = R.drawable.img_book_cover_roses,
            contentDescription = "A Special Book for Neema hardcover",
            placeholder = previewCover,
            error = previewCover,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Deep velvet radial vignette so gold embossed text pops gloriously
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            VelvetRoseDeep.copy(alpha = 0.62f),
                            VelvetRoseDeep.copy(alpha = 0.25f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Double embossed champagne gold frame
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
                .border(
                    width = 1.6.dp,
                    brush = Brush.linearGradient(listOf(PaleGold, ChampagneGold, AntiqueGold, PaleGold)),
                    shape = RoundedCornerShape(10.dp)
                )
                .padding(4.dp)
                .border(
                    width = 0.8.dp,
                    color = PaleGold.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(8.dp)
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "A SPECIAL BOOK FOR",
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.8.sp,
                color = PaleGold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Neema",
                fontFamily = GreatVibesFontFamily,
                fontSize = 54.sp,
                color = WarmGoldGlow,
                textAlign = TextAlign.Center,
                modifier = Modifier.offset(y = (-4).dp)
            )

            OrnamentalRoseDivider(
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(20.dp),
                color = PaleGold
            )

            Spacer(Modifier.height(10.dp))

            // Animated Portrait Cameo of Neema shining right on the luxury cover!
            AnimatedPortraitFrame(
                photoPath = "drawable:img_neema_portrait",
                frameStyle = "GOLD_OVAL",
                animated = animatePortrait,
                contentDescription = "Animated portrait of Neema on book cover",
                modifier = Modifier.size(134.dp)
            )

            Spacer(Modifier.height(12.dp))
            Text(
                text = "Love • Masomo Mema • Duas",
                fontFamily = PlayfairDisplayFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.8.sp,
                color = PaleGold.copy(alpha = 0.95f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "From aljumahtz",
                fontFamily = GreatVibesFontFamily,
                fontSize = 25.sp,
                color = WarmGoldGlow,
                textAlign = TextAlign.Center
            )
            Text(
                text = "the one who adores you the most ❤️",
                fontFamily = PlayfairDisplayFontFamily,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.4.sp,
                color = PaleGold.copy(alpha = 0.95f),
                textAlign = TextAlign.Center
            )
        }

        // Animated sweeping metallic gold sheen across the hardcover
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sx = size.width * shimmerX
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        WarmGoldGlow.copy(alpha = 0.16f),
                        Color.White.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    start = Offset(sx - size.width * 0.25f, 0f),
                    end = Offset(sx + size.width * 0.2f, size.height)
                )
            )
        }
    }
}
