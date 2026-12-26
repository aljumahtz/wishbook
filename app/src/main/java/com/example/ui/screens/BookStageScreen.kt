package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BookSettings
import com.example.data.ChapterEntity
import com.example.data.MessageEntity
import com.example.ui.book.Realistic3DBook
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.GreatVibesFontFamily
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.MutedRoseInk
import com.example.ui.theme.PaleGold
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.RoseGold
import com.example.ui.theme.VelvetRose
import com.example.ui.theme.VelvetRoseDeep

@Composable
fun BookStageScreen(
    isOpen: Boolean,
    pages: List<MessageEntity>,
    chapters: List<ChapterEntity>,
    currentIndex: Int,
    settings: BookSettings,
    onOpenBook: () -> Unit,
    onCloseBook: () -> Unit,
    onPageChanged: (Int) -> Unit,
    onToggleMusic: () -> Unit,
    onToggleFavorite: (MessageEntity) -> Unit,
    onEditMessage: (MessageEntity) -> Unit,
    onShareMessage: (MessageEntity) -> Unit,
    onTurnSound: () -> Unit,
    onPenTick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val safeIndex = currentIndex.coerceIn(0, (pages.size - 1).coerceAtLeast(0))
    val currentMsg = pages.getOrNull(safeIndex)
    val chapterMap = chapters.associateBy { it.id }
    val currentChapterTitle = currentMsg?.let { chapterMap[it.chapterId]?.title } ?: "A Special Book"

    var turnSeq by remember { mutableIntStateOf(0) }
    var turnDir by remember { mutableIntStateOf(1) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Minimal Luxury Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (isOpen) {
                IconButton(
                    onClick = onCloseBook,
                    modifier = Modifier.testTag("close_book_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close book cover",
                        tint = VelvetRoseDeep
                    )
                }
            } else {
                Spacer(Modifier.size(48.dp))
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = if (isOpen) currentChapterTitle else "A Special Book for Neema",
                    fontFamily = if (isOpen) PlayfairDisplayFontFamily else GreatVibesFontFamily,
                    fontSize = if (isOpen) 16.sp else 28.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VelvetRoseDeep,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                if (isOpen && pages.isNotEmpty()) {
                    Text(
                        text = "${safeIndex + 1} / ${pages.size} • Swipe page edge to turn",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 10.5.sp,
                        color = MutedRoseInk
                    )
                }
            }

            IconButton(
                onClick = onToggleMusic,
                modifier = Modifier.testTag("toggle_music_button")
            ) {
                Icon(
                    imageVector = if (settings.musicEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                    contentDescription = if (settings.musicEnabled) "Mute background music" else "Play background music",
                    tint = if (settings.musicEnabled) VelvetRose else MutedRoseInk
                )
            }
        }

        // Central 3D Interactive Book
        Realistic3DBook(
            isOpen = isOpen,
            pages = pages,
            chapterTitleFor = { id -> chapterMap[id]?.title ?: "A Special Book" },
            currentIndex = safeIndex,
            animatePortrait = settings.animatePortrait,
            penTypingEnabled = settings.penTypingEffect,
            showJesusGuide = settings.showJesusGuide,
            requestedTurnSeq = turnSeq,
            requestedTurnDir = turnDir,
            onRequestOpen = onOpenBook,
            onPageChanged = onPageChanged,
            onTurnSound = onTurnSound,
            onPenTick = onPenTick,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        // Closed state primary CTA: "Open My Book"
        AnimatedVisibility(
            visible = !isOpen,
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut()
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Button(
                    onClick = onOpenBook,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VelvetRose,
                        contentColor = IvoryPaper
                    ),
                    modifier = Modifier
                        .height(54.dp)
                        .shadow(14.dp, CircleShape, ambientColor = VelvetRose.copy(alpha = 0.4f))
                        .border(
                            1.5.dp,
                            Brush.horizontalGradient(listOf(PaleGold, ChampagneGold, AntiqueGold)),
                            CircleShape
                        )
                        .testTag("open_my_book_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoStories,
                        contentDescription = null,
                        tint = PaleGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Open My Book",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = IvoryPaper
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Tap cover or button to begin with music & petals",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.sp,
                    color = MutedRoseInk
                )
            }
        }

        // Open state controls: Previous / Favorite / Edit / Share / Next
        AnimatedVisibility(
            visible = isOpen && currentMsg != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            if (currentMsg != null) {
                Surface(
                    shape = CircleShape,
                    color = IvoryPaper.copy(alpha = 0.92f),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .border(1.dp, RoseGold.copy(alpha = 0.35f), CircleShape)
                        .padding(horizontal = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(
                            onClick = {
                                if (safeIndex > 0) {
                                    turnDir = -1
                                    turnSeq++
                                }
                            },
                            enabled = safeIndex > 0,
                            modifier = Modifier.testTag("prev_page_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Previous page",
                                tint = if (safeIndex > 0) VelvetRoseDeep else MutedRoseInk.copy(alpha = 0.35f)
                            )
                        }

                        IconButton(
                            onClick = { onToggleFavorite(currentMsg) },
                            modifier = Modifier.testTag("favorite_page_button")
                        ) {
                            Icon(
                                imageVector = if (currentMsg.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Toggle favorite",
                                tint = VelvetRose
                            )
                        }

                        IconButton(
                            onClick = { onEditMessage(currentMsg) },
                            modifier = Modifier.testTag("edit_page_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit this page",
                                tint = EspressoInk
                            )
                        }

                        IconButton(
                            onClick = { onShareMessage(currentMsg) },
                            modifier = Modifier.testTag("share_page_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Share this wish",
                                tint = ChampagneGold
                            )
                        }

                        IconButton(
                            onClick = {
                                if (safeIndex < pages.lastIndex) {
                                    turnDir = 1
                                    turnSeq++
                                }
                            },
                            enabled = safeIndex < pages.lastIndex,
                            modifier = Modifier.testTag("next_page_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Next page",
                                tint = if (safeIndex < pages.lastIndex) VelvetRoseDeep else MutedRoseInk.copy(alpha = 0.35f)
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
    }
}
