package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChapterEntity
import com.example.data.MessageEntity
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamParchment
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.MutedRoseInk
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.RoseGold
import com.example.ui.theme.VelvetRose
import com.example.ui.theme.VelvetRoseDeep

@Composable
fun ChaptersScreen(
    chapters: List<ChapterEntity>,
    messages: List<MessageEntity>,
    onBack: () -> Unit,
    onSelectChapter: (ChapterEntity) -> Unit,
    onAddChapter: (title: String, subtitle: String, mood: String) -> Unit,
    onUpdateChapter: (ChapterEntity) -> Unit,
    onDeleteChapter: (ChapterEntity) -> Unit,
    onShareChapter: (ChapterEntity) -> Unit
) {
    BackHandler(onBack = onBack)
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingChapter by remember { mutableStateOf<ChapterEntity?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(
                title = "Chapters",
                subtitle = "${chapters.size} chapters • ${messages.size} wishes & verified duas"
            )

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(chapters, key = { it.id }) { chapter ->
                    val count = messages.count { it.chapterId == chapter.id }
                    val accent = Color(chapter.accentHex.takeIf { it != 0L } ?: 0xFF8F2E52)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = IvoryPaper.copy(alpha = 0.94f),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
                            .clickable { onSelectChapter(chapter) }
                            .testTag("chapter_card_${chapter.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.linearGradient(listOf(accent.copy(alpha = 0.9f), accent.copy(alpha = 0.65f)))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = chapterIcon(chapter.iconName),
                                    contentDescription = null,
                                    tint = IvoryPaper,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = chapter.title,
                                    fontFamily = PlayfairDisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.5.sp,
                                    color = EspressoInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = chapter.subtitle,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.sp,
                                    color = MutedRoseInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "$count pages • Mood: ${chapter.musicMood.lowercase().replaceFirstChar { it.uppercase() }}",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = accent
                                )
                            }
                            IconButton(onClick = { onShareChapter(chapter) }) {
                                Icon(Icons.Rounded.Share, "Share chapter", tint = ChampagneGold, modifier = Modifier.size(20.dp))
                            }
                            IconButton(onClick = { editingChapter = chapter }) {
                                Icon(Icons.Rounded.Edit, "Rename chapter", tint = MutedRoseInk, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showCreateDialog = true },
            containerColor = VelvetRose,
            contentColor = IvoryPaper,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 18.dp)
                .testTag("add_chapter_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Create new chapter")
        }
    }

    if (showCreateDialog) {
        ChapterEditDialog(
            initial = null,
            onDismiss = { showCreateDialog = false },
            onSave = { title, sub, mood ->
                onAddChapter(title, sub, mood)
                showCreateDialog = false
            },
            onDelete = null
        )
    }
    editingChapter?.let { ch ->
        ChapterEditDialog(
            initial = ch,
            onDismiss = { editingChapter = null },
            onSave = { title, sub, mood ->
                onUpdateChapter(ch.copy(title = title, subtitle = sub, musicMood = mood))
                editingChapter = null
            },
            onDelete = if (!ch.isBuiltIn) {
                {
                    onDeleteChapter(ch)
                    editingChapter = null
                }
            } else null
        )
    }
}

@Composable
private fun ChapterEditDialog(
    initial: ChapterEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit,
    onDelete: (() -> Unit)?
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var subtitle by remember { mutableStateOf(initial?.subtitle ?: "") }
    var mood by remember { mutableStateOf(initial?.musicMood ?: "LULLABY") }
    val moods = listOf("LULLABY", "MORNING", "WALTZ", "PEACE", "HOPE", "SUNSET")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = IvoryPaper,
        title = {
            Text(
                if (initial == null) "New Chapter" else "Edit Chapter",
                fontFamily = PlayfairDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                color = VelvetRoseDeep
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Chapter Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Subtitle") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Chapter Music Mood", fontSize = 12.sp, color = MutedRoseInk, fontWeight = FontWeight.SemiBold)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    moods.forEach { m ->
                        FilterChip(
                            selected = mood == m,
                            onClick = { mood = m },
                            label = { Text(m.lowercase().replaceFirstChar { it.uppercase() }, fontSize = 11.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, subtitle, mood) },
                colors = ButtonDefaults.buttonColors(containerColor = VelvetRose)
            ) { Text("Save") }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) { Text("Delete", color = VelvetRose) }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}

@Composable
fun MessageLibraryScreen(
    messages: List<MessageEntity>,
    chapters: List<ChapterEntity>,
    onBack: () -> Unit,
    onOpenMessage: (MessageEntity) -> Unit,
    onAddMessage: () -> Unit,
    onEditMessage: (MessageEntity) -> Unit,
    onDuplicate: (MessageEntity) -> Unit,
    onDelete: (MessageEntity) -> Unit,
    onMoveMessage: (MessageEntity, Boolean) -> Unit,
    onToggleFavorite: (MessageEntity) -> Unit,
    onShare: (MessageEntity) -> Unit
) {
    BackHandler(onBack = onBack)
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var onlyFavorites by remember { mutableStateOf(false) }

    val categories = listOf("All", "Educational", "Romantic", "Islamic", "Motivational", "Appreciation", "Safe Journey")
    val chapterMap = chapters.associateBy { it.id }

    val filtered = remember(messages, search, selectedCategory, onlyFavorites) {
        messages.filter { msg ->
            val catOk = selectedCategory == "All" || msg.category.equals(selectedCategory, true)
            val favOk = !onlyFavorites || msg.isFavorite
            val q = search.trim().lowercase()
            val qOk = q.isEmpty() || msg.title.lowercase().contains(q) || msg.body.lowercase().contains(q) ||
                msg.englishTranslation.lowercase().contains(q) || msg.swahiliTranslation.lowercase().contains(q)
            catOk && favOk && qOk
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(
                title = "Message Library",
                subtitle = "${filtered.size} editable wishes & verified duas"
            )

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search wishes, Kiswahili, or duas...") },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = RoseGold) },
                singleLine = true,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("library_search_input")
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = onlyFavorites,
                    onClick = { onlyFavorites = !onlyFavorites },
                    label = { Text("Favorites") },
                    leadingIcon = {
                        Icon(
                            if (onlyFavorites) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = BlushPink)
                )
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = BlushPink)
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { msg ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = IvoryPaper.copy(alpha = 0.94f),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, RoseGold.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
                            .clickable { onOpenMessage(msg) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = msg.title,
                                    fontFamily = PlayfairDisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.5.sp,
                                    color = VelvetRoseDeep,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = msg.language,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = VelvetRose,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(BlushPink.copy(alpha = 0.7f))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = msg.arabicText.ifBlank { msg.body },
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.5.sp,
                                color = EspressoInk.copy(alpha = 0.85f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = chapterMap[msg.chapterId]?.title ?: msg.category,
                                fontSize = 10.5.sp,
                                color = MutedRoseInk,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                IconButton(onClick = { onToggleFavorite(msg) }) {
                                    Icon(
                                        if (msg.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        "Favorite", tint = VelvetRose, modifier = Modifier.size(19.dp)
                                    )
                                }
                                IconButton(onClick = { onMoveMessage(msg, true) }) {
                                    Icon(Icons.Rounded.ArrowUpward, "Move page earlier", tint = MutedRoseInk, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onMoveMessage(msg, false) }) {
                                    Icon(Icons.Rounded.ArrowDownward, "Move page later", tint = MutedRoseInk, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onDuplicate(msg) }) {
                                    Icon(Icons.Rounded.ContentCopy, "Duplicate", tint = MutedRoseInk, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onEditMessage(msg) }) {
                                    Icon(Icons.Rounded.Edit, "Edit", tint = EspressoInk, modifier = Modifier.size(19.dp))
                                }
                                IconButton(onClick = { onShare(msg) }) {
                                    Icon(Icons.Rounded.Share, "Share", tint = ChampagneGold, modifier = Modifier.size(19.dp))
                                }
                                IconButton(onClick = { onDelete(msg) }) {
                                    Icon(Icons.Rounded.Delete, "Delete", tint = VelvetRose.copy(alpha = 0.75f), modifier = Modifier.size(19.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddMessage,
            containerColor = VelvetRose,
            contentColor = IvoryPaper,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 18.dp)
                .testTag("add_message_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Write new wish")
        }
    }
}

@Composable
fun ScreenHeader(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Text(
            text = title,
            fontFamily = PlayfairDisplayFontFamily,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = VelvetRoseDeep
        )
        Text(
            text = subtitle,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 12.5.sp,
            color = MutedRoseInk
        )
    }
}

private fun chapterIcon(name: String) = when (name) {
    "school" -> Icons.Rounded.School
    "favorite" -> Icons.Rounded.Favorite
    "nights_stay" -> Icons.Rounded.NightsStay
    "wb_sunny" -> Icons.Rounded.WbSunny
    "photo_album" -> Icons.Rounded.PhotoLibrary
    "flight_takeoff" -> Icons.Rounded.FlightTakeoff
    "flare" -> Icons.Rounded.AutoAwesome
    "auto_stories" -> Icons.Rounded.AutoStories
    else -> Icons.AutoMirrored.Rounded.MenuBook
}
