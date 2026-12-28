package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AnimationQuality
import com.example.data.BookSettings
import com.example.data.ChapterEntity
import com.example.data.MessageEntity
import com.example.ui.ExportUiState
import com.example.ui.components.AnimatedPortraitFrame
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.GreatVibesFontFamily
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.MutedRoseInk
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.RoseGold
import com.example.ui.theme.VelvetRose
import com.example.ui.theme.VelvetRoseDeep
import java.io.File

@Composable
fun ExportShareScreen(
    currentMessage: MessageEntity?,
    chapters: List<ChapterEntity>,
    totalPages: Int,
    exportState: ExportUiState,
    onBack: () -> Unit,
    onShareMessage: (MessageEntity) -> Unit,
    onShareChapter: (ChapterEntity) -> Unit,
    onExportPng: (MessageEntity) -> Unit,
    onExportPdf: () -> Unit,
    onExportHtml: () -> Unit,
    onOpenWebsite: (File) -> Unit,
    onExportMp4: () -> Unit,
    onShareFile: (File, String, Boolean) -> Unit,
    onResetExport: () -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        ScreenHeader(
            title = "Export & Share",
            subtitle = "Save websites (HTML), PDFs, page images, or animated MP4 videos"
        )

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (exportState) {
                is ExportUiState.Working -> {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = IvoryPaper,
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth().border(1.dp, ChampagneGold.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(exportState.label, fontWeight = FontWeight.SemiBold, color = VelvetRoseDeep)
                            LinearProgressIndicator(
                                progress = { exportState.progress.coerceIn(0f, 1f) },
                                color = VelvetRose,
                                trackColor = BlushPink,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                is ExportUiState.Done -> {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = BlushPink.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth().border(1.dp, VelvetRose.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("${exportState.label}!", fontWeight = FontWeight.Bold, color = VelvetRoseDeep, fontSize = 15.sp)
                            Text("Saved locally: ${exportState.file.name}", fontSize = 11.5.sp, color = MutedRoseInk)
                            if (exportState.mimeType == "text/html") {
                                Button(
                                    onClick = { onOpenWebsite(exportState.file) },
                                    colors = ButtonDefaults.buttonColors(containerColor = VelvetRoseDeep),
                                    shape = CircleShape,
                                    modifier = Modifier.testTag("open_website_button")
                                ) {
                                    Icon(Icons.Rounded.Language, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Open in Browser")
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onShareFile(exportState.file, exportState.mimeType, false) },
                                    colors = ButtonDefaults.buttonColors(containerColor = VelvetRose),
                                    shape = CircleShape
                                ) {
                                    Icon(Icons.Rounded.Share, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Share")
                                }
                                OutlinedButton(
                                    onClick = { onShareFile(exportState.file, exportState.mimeType, true) },
                                    shape = CircleShape
                                ) {
                                    Text("WhatsApp", color = VelvetRoseDeep)
                                }
                                TextButton(onClick = onResetExport) { Text("Dismiss") }
                            }
                        }
                    }
                }
                is ExportUiState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = BlushPink.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Export Error", fontWeight = FontWeight.Bold, color = VelvetRoseDeep)
                            Text(exportState.message, fontSize = 12.sp, color = EspressoInk)
                            TextButton(onClick = onResetExport) { Text("Close") }
                        }
                    }
                }
                ExportUiState.Idle -> {}
            }

            ExportActionCard(
                icon = Icons.Rounded.Language,
                title = "Export Interactive Website (HTML)",
                subtitle = "Builds a standalone web-ready storybook with chapters, all $totalPages wishes & verified duas, portraits, and page controls — open in any browser or host online.",
                buttonLabel = "Create Website",
                tag = "export_html_button",
                onClick = onExportHtml
            )

            ExportActionCard(
                icon = Icons.Rounded.Movie,
                title = "Export Animated Book Video (MP4)",
                subtitle = "Renders real animated frames: opening cover, page-turn curls, floating petals, golden sparkles & Neema's portrait.",
                buttonLabel = "Create MP4",
                tag = "export_mp4_button",
                onClick = onExportMp4
            )

            ExportActionCard(
                icon = Icons.Rounded.PictureAsPdf,
                title = "Export Entire Book (PDF)",
                subtitle = "Creates a styled luxury keepsake PDF with cover and all $totalPages wishes & verified duas.",
                buttonLabel = "Export PDF",
                tag = "export_pdf_button",
                onClick = onExportPdf
            )

            if (currentMessage != null) {
                ExportActionCard(
                    icon = Icons.Rounded.Image,
                    title = "Export Current Page (High-Res PNG)",
                    subtitle = "\"${currentMessage.title}\" rendered at 1080×1440 with gold borders & fonts.",
                    buttonLabel = "Save PNG",
                    tag = "export_png_button",
                    onClick = { onExportPng(currentMessage) }
                )

                ExportActionCard(
                    icon = Icons.Rounded.Share,
                    title = "Share Current Wish Text",
                    subtitle = "Send \"${currentMessage.title}\" directly to WhatsApp, SMS, or any app.",
                    buttonLabel = "Share Text",
                    tag = "share_text_button",
                    onClick = { onShareMessage(currentMessage) }
                )
            }

            chapters.firstOrNull { it.title.contains("Love", true) }?.let { loveCh ->
                ExportActionCard(
                    icon = Icons.Rounded.Share,
                    title = "Share Love Chapter",
                    subtitle = "Formats all messages inside \"${loveCh.title}\" for easy sharing.",
                    buttonLabel = "Share Chapter",
                    tag = "share_chapter_button",
                    onClick = { onShareChapter(loveCh) }
                )
            }
        }
    }
}

@Composable
private fun ExportActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    buttonLabel: String,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = IvoryPaper.copy(alpha = 0.94f),
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, RoseGold.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = VelvetRose, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = VelvetRoseDeep
                    )
                    Text(
                        text = subtitle,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.sp,
                        color = MutedRoseInk,
                        lineHeight = 17.sp
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = VelvetRose),
                shape = CircleShape,
                modifier = Modifier.align(Alignment.End).testTag(tag)
            ) {
                Text(buttonLabel, fontSize = 12.5.sp)
            }
        }
    }
}

@Composable
fun StudioSettingsScreen(
    settings: BookSettings,
    currentTrackLabel: String,
    onSwitchTrack: () -> Unit,
    onBack: () -> Unit,
    onUpdateSettings: ((BookSettings) -> BookSettings) -> Unit,
    onResetDefaults: () -> Unit,
    onDeleteAllData: () -> Unit
) {
    BackHandler(onBack = onBack)
    var confirmDelete by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp)
    ) {
        ScreenHeader(
            title = "Studio Settings",
            subtitle = "Music, animation engine, privacy & about this keepsake"
        )

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Audio Settings
            SettingsSectionCard(icon = Icons.Rounded.MusicNote, title = "Music & Sound") {
                SettingSwitchRow(
                    label = "Inspirational Soundtracks (2-Track Rotation)",
                    checked = settings.musicEnabled,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(musicEnabled = v) } }
                )
                SettingSwitchRow(
                    label = "Page-Turn & Harp Chime SFX",
                    checked = settings.sfxEnabled,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(sfxEnabled = v) } }
                )
                Text("Volume (${(settings.musicVolume * 100).toInt()}%)", fontSize = 12.sp, color = MutedRoseInk)
                Slider(
                    value = settings.musicVolume,
                    onValueChange = { v -> onUpdateSettings { it.copy(musicVolume = v) } },
                    colors = SliderDefaults.colors(thumbColor = VelvetRose, activeTrackColor = VelvetRose)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = currentTrackLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = VelvetRoseDeep,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    OutlinedButton(
                        onClick = onSwitchTrack,
                        shape = CircleShape,
                        modifier = Modifier.testTag("switch_track_button")
                    ) {
                        Icon(Icons.Rounded.SkipNext, null, tint = VelvetRose, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Switch Track", fontSize = 12.sp, color = VelvetRoseDeep)
                    }
                }
                Text(
                    "Both bundled inspirational soundtracks alternate interchangeably one after another alongside page-turn, pen & chime SFX.",
                    fontSize = 11.sp,
                    color = MutedRoseInk
                )
            }

            // Animation Settings
            SettingsSectionCard(icon = Icons.Rounded.AutoAwesome, title = "Animation Engine") {
                Text("Performance Quality", fontSize = 12.sp, color = MutedRoseInk, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AnimationQuality.entries.forEach { q ->
                        FilterChip(
                            selected = settings.quality == q,
                            onClick = { onUpdateSettings { it.copy(quality = q) } },
                            label = { Text(q.name.lowercase().replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
                SettingSwitchRow("Animate Neema's Portrait", settings.animatePortrait) { v ->
                    onUpdateSettings { it.copy(animatePortrait = v) }
                }
                SettingSwitchRow("Real Fountain Pen Writing Effect", settings.penTypingEffect) { v ->
                    onUpdateSettings { it.copy(penTypingEffect = v) }
                }
                SettingSwitchRow("Jesus Holding Neema (Walking Guide)", settings.showJesusGuide) { v ->
                    onUpdateSettings { it.copy(showJesusGuide = v) }
                }
                SettingSwitchRow("Flying Angels with Moving Wings", settings.showAngels) { v ->
                    onUpdateSettings { it.copy(showAngels = v) }
                }
                SettingSwitchRow("Flying Butterflies", settings.showButterflies) { v ->
                    onUpdateSettings { it.copy(showButterflies = v) }
                }
                SettingSwitchRow("Falling Rose Petals", settings.showPetals) { v ->
                    onUpdateSettings { it.copy(showPetals = v) }
                }
                SettingSwitchRow("Golden Particles & Stars", settings.showParticles) { v ->
                    onUpdateSettings { it.copy(showParticles = v) }
                }
                SettingSwitchRow("Floating Glowing Hearts", settings.showHearts) { v ->
                    onUpdateSettings { it.copy(showHearts = v) }
                }
                SettingSwitchRow("Golden Light Rays", settings.showLightRays) { v ->
                    onUpdateSettings { it.copy(showLightRays = v) }
                }
            }

            // Privacy & Data
            SettingsSectionCard(icon = Icons.Rounded.Security, title = "Privacy & Storage") {
                SettingSwitchRow("Local-Only Offline Mode (Disable AI)", settings.localOnlyMode) { v ->
                    onUpdateSettings { it.copy(localOnlyMode = v) }
                }
                Text(
                    "All wishes, edits, and imported photos remain securely on your device.",
                    fontSize = 11.5.sp,
                    color = MutedRoseInk
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onResetDefaults, shape = CircleShape) {
                        Icon(Icons.Rounded.Restore, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Restore 142 Wishes", fontSize = 12.sp)
                    }
                    OutlinedButton(onClick = { confirmDelete = true }, shape = CircleShape) {
                        Icon(Icons.Rounded.DeleteForever, null, tint = VelvetRose, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Delete Data", fontSize = 12.sp, color = VelvetRose)
                    }
                }
            }

            // About
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = BlushPink.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth().border(1.dp, ChampagneGold.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimatedPortraitFrame(
                            photoPath = "drawable:img_neema_portrait",
                            frameStyle = "GOLD_OVAL",
                            animated = settings.animatePortrait,
                            contentDescription = "Neema",
                            modifier = Modifier.size(72.dp)
                        )
                        AnimatedPortraitFrame(
                            photoPath = "drawable:img_aljumahtz_portrait",
                            frameStyle = "GOLD_OVAL",
                            animated = settings.animatePortrait,
                            contentDescription = "aljumahtz",
                            modifier = Modifier.size(72.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "A Special Book for Neema",
                        fontFamily = GreatVibesFontFamily,
                        fontSize = 30.sp,
                        color = VelvetRoseDeep
                    )
                    Text(
                        text = "Dedicated with love, prayers, and Masomo Mema wishes.\nOffline-first luxury 3D storybook • Verified Quranic & Prophetic duas.",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.sp,
                        color = MutedRoseInk,
                        lineHeight = 18.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "From aljumahtz, the one who adores you the most ❤️",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = VelvetRose,
                        fontSize = 12.5.sp
                    )
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = IvoryPaper,
            title = { Text("Delete all local book data?", fontFamily = PlayfairDisplayFontFamily, color = VelvetRoseDeep) },
            text = { Text("This removes all saved chapters, messages, and imported photos from this device. You can restore the original 142 wishes later.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteAllData()
                        confirmDelete = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VelvetRose)
                ) { Text("Delete All") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    icon: ImageVector,
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = IvoryPaper.copy(alpha = 0.94f),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, RoseGold.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = VelvetRose, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = title,
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = VelvetRoseDeep
                )
            }
            content()
        }
    }
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontFamily = PlusJakartaSansFontFamily, fontSize = 13.sp, color = EspressoInk)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = IvoryPaper,
                checkedTrackColor = VelvetRose
            )
        )
    }
}
