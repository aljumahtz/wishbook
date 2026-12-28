package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.OfflineBolt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ai.AiGenState
import com.example.data.BookPhotoEntity
import com.example.data.ChapterEntity
import com.example.data.MessageEntity
import com.example.ui.components.AnimatedPortraitFrame
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.GreatVibesFontFamily
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.MutedRoseInk
import com.example.ui.theme.NightPlum
import com.example.ui.theme.PaleGold
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.RoseGold
import com.example.ui.theme.VelvetRose
import com.example.ui.theme.VelvetRoseDeep

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiGeneratorScreen(
    aiState: AiGenState,
    chapters: List<ChapterEntity>,
    onBack: () -> Unit,
    onGenerateAi: (List<String>, String, String, String) -> Unit,
    onGenerateOffline: (List<String>, String) -> Unit,
    onSaveToBook: (MessageEntity) -> Unit
) {
    BackHandler(onBack = onBack)

    val allCategories = listOf(
        "Romantic", "Emotional", "Motivational", "Islamic",
        "Educational", "Friendship", "Appreciation",
        "Good Luck", "Safe Journey", "Special Encouragement"
    )
    val selectedCategories = remember { mutableStateListOf("Romantic", "Educational") }
    var language by remember { mutableStateOf("Bilingual") }
    var tone by remember { mutableStateOf("Warm & Heartfelt") }
    var note by remember { mutableStateOf("") }
    var targetChapterId by remember { mutableStateOf(chapters.firstOrNull()?.id ?: 0L) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        ScreenHeader(
            title = "Wish Composer",
            subtitle = "Optional Gemini AI + 100% offline built-in wish generator"
        )

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Blend Categories", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = VelvetRoseDeep)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                allCategories.forEach { cat ->
                    val sel = selectedCategories.contains(cat)
                    FilterChip(
                        selected = sel,
                        onClick = {
                            if (sel && selectedCategories.size > 1) selectedCategories.remove(cat)
                            else if (!sel) selectedCategories.add(cat)
                        },
                        label = { Text(cat, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = BlushPink)
                    )
                }
            }

            Text("Language", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = VelvetRoseDeep)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("English", "Kiswahili", "Bilingual").forEach { lang ->
                    FilterChip(
                        selected = language == lang,
                        onClick = { language = lang },
                        label = { Text(lang) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = BlushPink)
                    )
                }
            }

            Text("Emotional Tone", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = VelvetRoseDeep)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Warm & Heartfelt", "Poetic", "Gentle & Calm", "Joyful", "Deeply Romantic").forEach { t ->
                    FilterChip(
                        selected = tone == t,
                        onClick = { tone = t },
                        label = { Text(t, fontSize = 12.sp) }
                    )
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Personal note (optional, e.g. exam week, boarding school)") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onGenerateAi(selectedCategories.toList(), language, tone, note) },
                    colors = ButtonDefaults.buttonColors(containerColor = VelvetRose),
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("generate_ai_button")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, null, tint = PaleGold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Create with AI", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = { onGenerateOffline(selectedCategories.toList(), language) },
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("generate_offline_button")
                ) {
                    Icon(Icons.Rounded.OfflineBolt, null, tint = VelvetRose, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Offline Mix", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = VelvetRoseDeep)
                }
            }

            // Output Card
            when (aiState) {
                is AiGenState.Idle -> {
                    Surface(
                        color = IvoryPaper.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, RoseGold.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                    ) {
                        Text(
                            text = "Select any combination (like Romantic + Educational or Islamic + Motivational) and tap Create with AI or Offline Mix.",
                            fontFamily = LoraFontFamily,
                            fontSize = 13.5.sp,
                            color = MutedRoseInk,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
                is AiGenState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = VelvetRose)
                            Spacer(Modifier.height(10.dp))
                            Text("Crafting something beautiful for Neema...", fontSize = 13.sp, color = MutedRoseInk)
                        }
                    }
                }
                is AiGenState.Streaming, is AiGenState.Success -> {
                    val resultText = if (aiState is AiGenState.Streaming) aiState.text else (aiState as AiGenState.Success).text
                    Surface(
                        color = IvoryPaper,
                        shadowElevation = 6.dp,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth().border(1.4.dp, ChampagneGold.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = resultText,
                                fontFamily = LoraFontFamily,
                                fontSize = 15.sp,
                                lineHeight = 24.sp,
                                color = EspressoInk
                            )
                            if (aiState is AiGenState.Success) {
                                Spacer(Modifier.height(14.dp))
                                Text("Save into Chapter:", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = MutedRoseInk)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    chapters.take(6).forEach { ch ->
                                        FilterChip(
                                            selected = (targetChapterId == ch.id) || (targetChapterId == 0L && ch == chapters.firstOrNull()),
                                            onClick = { targetChapterId = ch.id },
                                            label = { Text(ch.title, fontSize = 11.sp, maxLines = 1) }
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        val cid = targetChapterId.takeIf { it != 0L } ?: chapters.firstOrNull()?.id ?: 0L
                                        onSaveToBook(
                                            MessageEntity(
                                                chapterId = cid,
                                                title = selectedCategories.joinToString(" & "),
                                                body = resultText,
                                                category = selectedCategories.firstOrNull() ?: "Romantic",
                                                language = language,
                                                signature = "From aljumahtz, the one who adores you the most ❤️",
                                                fontStyle = "HANDWRITTEN",
                                                bgTheme = "BLUSH"
                                            )
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = VelvetRose),
                                    shape = CircleShape,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.BookmarkAdd, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Add Page to Neema's Book")
                                }
                            }
                        }
                    }
                }
                is AiGenState.Error -> {
                    Surface(
                        color = BlushPink.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, VelvetRose.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Unable to generate online", fontWeight = FontWeight.Bold, color = VelvetRoseDeep)
                            Spacer(Modifier.height(4.dp))
                            Text(aiState.message, fontSize = 12.5.sp, color = EspressoInk)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Tip: Tap 'Offline Mix' anytime to blend messages instantly from your local library.",
                                fontSize = 11.5.sp,
                                color = MutedRoseInk
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedGalleryScreen(
    photos: List<BookPhotoEntity>,
    animatePortrait: Boolean,
    onBack: () -> Unit,
    onImportPhoto: (Uri, String) -> Unit,
    onUpdatePhoto: (BookPhotoEntity) -> Unit,
    onDeletePhoto: (BookPhotoEntity) -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedPhoto by remember { mutableStateOf<BookPhotoEntity?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImportPhoto(uri, "Beautiful Memory")
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(
                title = "Animated Gallery",
                subtitle = "Neema, aljumahtz, graduation & treasured cake memories"
            )

            // Featured Animated Moving Portrait Hero
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = IvoryPaper.copy(alpha = 0.92f),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.2.dp, ChampagneGold.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                    .clickable {
                        selectedPhoto = photos.firstOrNull { it.isAnimatedHero }
                            ?: BookPhotoEntity(sourcePath = "drawable:img_neema_portrait", caption = "Neema — Living Portrait", isAnimatedHero = true)
                    }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimatedPortraitFrame(
                        photoPath = "drawable:img_neema_portrait",
                        frameStyle = "GOLD_OVAL",
                        animated = animatePortrait,
                        contentDescription = "Animated moving portrait of Neema",
                        modifier = Modifier.size(116.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Neema in Motion",
                            fontFamily = GreatVibesFontFamily,
                            fontSize = 30.sp,
                            color = VelvetRoseDeep
                        )
                        Text(
                            text = "Tap to watch full-screen cinematic animation with 3D motion, golden rays, rose petals & butterflies.",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            color = MutedRoseInk,
                            lineHeight = 17.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(photos, key = { it.id }) { photo ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = IvoryPaper.copy(alpha = 0.94f),
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, RoseGold.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
                            .clickable { selectedPhoto = photo }
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AnimatedPortraitFrame(
                                photoPath = photo.sourcePath,
                                frameStyle = photo.frameStyle,
                                animated = animatePortrait,
                                contentDescription = photo.caption,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = photo.caption,
                                fontFamily = PlayfairDisplayFontFamily,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = EspressoInk,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                runCatching {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            },
            containerColor = VelvetRose,
            contentColor = IvoryPaper,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 18.dp)
                .testTag("add_photo_fab")
        ) {
            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = "Add photo from gallery")
        }
    }

    selectedPhoto?.let { photo ->
        Dialog(onDismissRequest = { selectedPhoto = null }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(NightPlum, VelvetRoseDeep, NightPlum)),
                        RoundedCornerShape(26.dp)
                    )
                    .border(1.5.dp, ChampagneGold.copy(alpha = 0.7f), RoundedCornerShape(26.dp))
                    .padding(18.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = photo.caption,
                            fontFamily = PlayfairDisplayFontFamily,
                            color = PaleGold,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { selectedPhoto = null }) {
                            Icon(Icons.Rounded.Close, "Close", tint = IvoryPaper)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    AnimatedPortraitFrame(
                        photoPath = photo.sourcePath,
                        frameStyle = photo.frameStyle,
                        animated = true,
                        contentDescription = photo.caption,
                        modifier = Modifier.size(250.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("GOLD_OVAL" to "Oval", "ROSE_ARCH" to "Arch", "WREATH" to "Wreath").forEach { (f, lbl) ->
                            FilterChip(
                                selected = photo.frameStyle == f,
                                onClick = {
                                    val updated = photo.copy(frameStyle = f)
                                    selectedPhoto = updated
                                    if (photo.id != 0L) onUpdatePhoto(updated)
                                },
                                label = { Text(lbl, fontSize = 11.sp) }
                            )
                        }
                        if (!photo.isAnimatedHero && photo.id != 0L) {
                            IconButton(onClick = {
                                onDeletePhoto(photo)
                                selectedPhoto = null
                            }) {
                                Icon(Icons.Rounded.Delete, "Delete photo", tint = Color(0xFFFFB2C2))
                            }
                        }
                    }
                    Text(
                        text = "From aljumahtz, the one who adores you the most ❤️",
                        fontFamily = GreatVibesFontFamily,
                        fontSize = 22.sp,
                        color = PaleGold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
