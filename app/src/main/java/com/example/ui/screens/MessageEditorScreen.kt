package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Preview
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChapterEntity
import com.example.data.MessageEntity
import com.example.ui.book.BookPageSurface
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.MutedRoseInk
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.RoseGold
import com.example.ui.theme.VelvetRose
import com.example.ui.theme.VelvetRoseDeep

@Composable
fun MessageEditorScreen(
    initial: MessageEntity?,
    chapters: List<ChapterEntity>,
    onBack: () -> Unit,
    onSave: (MessageEntity) -> Unit,
    onImportPhoto: (Uri, String, (String) -> Unit) -> Unit
) {
    BackHandler(onBack = onBack)

    var title by remember { mutableStateOf(initial?.title ?: "") }
    var body by remember { mutableStateOf(initial?.body ?: "") }
    var signature by remember { mutableStateOf(initial?.signature ?: "From aljumahtz, the one who adores you the most ❤️") }
    var chapterId by remember { mutableLongStateOf(initial?.chapterId ?: chapters.firstOrNull()?.id ?: 0L) }
    var category by remember { mutableStateOf(initial?.category ?: "Romantic") }
    var language by remember { mutableStateOf(initial?.language ?: "English") }
    var fontStyle by remember { mutableStateOf(initial?.fontStyle ?: "HANDWRITTEN") }
    var textColorHex by remember { mutableLongStateOf(initial?.textColorHex ?: 0xFF2D1C22) }
    var bgTheme by remember { mutableStateOf(initial?.bgTheme ?: "BLUSH") }
    var sticker by remember { mutableStateOf(initial?.sticker ?: "rose") }
    var photoPath by remember { mutableStateOf(initial?.photoPath ?: "") }
    var photoFrame by remember { mutableStateOf(initial?.photoFrame ?: "GOLD_OVAL") }
    var arabicText by remember { mutableStateOf(initial?.arabicText ?: "") }
    var transliteration by remember { mutableStateOf(initial?.transliteration ?: "") }
    var referenceSource by remember { mutableStateOf(initial?.referenceSource ?: "") }
    var showPreview by remember { mutableStateOf(false) }

    // Zero-permission Android Photo Picker (Play Policy compliant)
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImportPhoto(uri, title.ifBlank { "Special Memory" }) { savedPath ->
                photoPath = savedPath
            }
        }
    }

    val draft = MessageEntity(
        id = initial?.id ?: 0L,
        chapterId = chapterId.takeIf { it != 0L } ?: (chapters.firstOrNull()?.id ?: 0L),
        title = title.ifBlank { "My Special Wish" },
        body = body.ifBlank { "Write your heartfelt words for Neema here..." },
        arabicText = arabicText.trim(),
        transliteration = transliteration.trim(),
        swahiliTranslation = initial?.swahiliTranslation ?: "",
        englishTranslation = initial?.englishTranslation ?: "",
        referenceSource = referenceSource.trim(),
        category = category,
        language = language,
        signature = signature,
        fontStyle = fontStyle,
        textColorHex = textColorHex,
        bgTheme = bgTheme,
        photoPath = photoPath,
        photoFrame = photoFrame,
        sticker = sticker,
        orderIndex = initial?.orderIndex ?: 0,
        isFavorite = initial?.isFavorite ?: false,
        isFinalPage = initial?.isFinalPage ?: false
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Action Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = VelvetRoseDeep)
            }
            Text(
                text = if (initial == null) "Write New Wish" else "Edit Page",
                fontFamily = PlayfairDisplayFontFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = VelvetRoseDeep,
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(
                onClick = { showPreview = !showPreview },
                shape = CircleShape,
                modifier = Modifier.padding(end = 6.dp)
            ) {
                Icon(Icons.Rounded.Preview, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (showPreview) "Edit" else "Preview", fontSize = 12.sp)
            }
            Button(
                onClick = { onSave(draft) },
                colors = ButtonDefaults.buttonColors(containerColor = VelvetRose),
                shape = CircleShape,
                modifier = Modifier.testTag("save_message_button")
            ) {
                Icon(Icons.Rounded.Check, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Save", fontSize = 12.sp)
            }
        }

        if (showPreview) {
            val chTitle = chapters.firstOrNull { it.id == chapterId }?.title ?: "Preview"
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                BookPageSurface(
                    message = draft,
                    chapterTitle = chTitle,
                    pageNumber = 1,
                    totalPages = 1,
                    animatePortrait = true,
                    animateTextReveal = false
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Page Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("editor_title_input")
                )

                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Heartfelt Message") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth().testTag("editor_body_input")
                )

                OutlinedTextField(
                    value = signature,
                    onValueChange = { signature = it },
                    label = { Text("Personal Signature") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                EditorLabel("Chapter")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    chapters.forEach { ch ->
                        FilterChip(
                            selected = chapterId == ch.id,
                            onClick = { chapterId = ch.id },
                            label = { Text(ch.title, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = BlushPink)
                        )
                    }
                }

                EditorLabel("Language & Font Style")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("English", "Kiswahili", "Bilingual").forEach { lang ->
                        FilterChip(
                            selected = language == lang,
                            onClick = { language = lang },
                            label = { Text(lang) }
                        )
                    }
                    listOf("HANDWRITTEN" to "Script", "SERIF" to "Classic Serif", "BODY" to "Book Body").forEach { (key, lbl) ->
                        FilterChip(
                            selected = fontStyle == key,
                            onClick = { fontStyle = key },
                            label = { Text(lbl) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = BlushPink)
                        )
                    }
                }

                EditorLabel("Ink Color")
                val inkSwatches = listOf(0xFF2D1C22L, 0xFF6D1F3EL, 0xFF8F2E52L, 0xFF1F5D4EL, 0xFF7B4F1DL, 0xFF3E345EL)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    inkSwatches.forEach { hex ->
                        val selected = textColorHex == hex
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) ChampagneGold else RoseGold.copy(alpha = 0.4f),
                                    shape = CircleShape
                                )
                                .clickable { textColorHex = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                            )
                        }
                    }
                }

                EditorLabel("Page Background")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("IVORY" to "Ivory", "BLUSH" to "Blush Pink", "GOLD_MIST" to "Gold Mist", "ROSE_VELLUM" to "Rose Vellum", "EMERALD_PEACE" to "Emerald Peace")
                        .forEach { (key, lbl) ->
                            FilterChip(
                                selected = bgTheme == key,
                                onClick = { bgTheme = key },
                                label = { Text(lbl) }
                            )
                        }
                }

                EditorLabel("Sticker Decoration")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("rose", "heart", "butterfly", "star", "moon", "spark", "graduation", "none").forEach { s ->
                        FilterChip(
                            selected = sticker == s,
                            onClick = { sticker = s },
                            label = { Text(s.replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }

                EditorLabel("Photograph & Frame")
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            runCatching {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VelvetRose)
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pick Photo")
                    }
                    OutlinedButton(onClick = { photoPath = "drawable:img_neema_portrait" }) {
                        Text("Use Neema Portrait")
                    }
                    if (photoPath.isNotBlank()) {
                        IconButton(onClick = { photoPath = "" }) {
                            Icon(Icons.Rounded.Close, "Remove photo", tint = VelvetRose)
                        }
                    }
                }
                if (photoPath.isNotBlank()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("GOLD_OVAL" to "Gold Oval", "ROSE_ARCH" to "Rose Arch", "WREATH" to "Wreath", "POLAROID" to "Polaroid").forEach { (f, lbl) ->
                            FilterChip(
                                selected = photoFrame == f,
                                onClick = { photoFrame = f },
                                label = { Text(lbl) }
                            )
                        }
                    }
                }

                // Optional Dua/Arabic section
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = IvoryPaper.copy(alpha = 0.85f),
                    modifier = Modifier.fillMaxWidth().border(1.dp, RoseGold.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Optional Islamic Dua Fields", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MutedRoseInk)
                        OutlinedTextField(
                            value = arabicText,
                            onValueChange = { arabicText = it },
                            label = { Text("Arabic Text") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = transliteration,
                            onValueChange = { transliteration = it },
                            label = { Text("Transliteration") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = referenceSource,
                            onValueChange = { referenceSource = it },
                            label = { Text("Verified Source (e.g. Quran 20:114)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun EditorLabel(text: String) {
    Text(
        text = text,
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 12.5.sp,
        fontWeight = FontWeight.SemiBold,
        color = VelvetRoseDeep
    )
}
