package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.ai.configureAppCheck
import com.example.ui.AppScreen
import com.example.ui.BookViewModel
import com.example.ui.components.AngelsFlightOverlay
import com.example.ui.components.AnimatedPortraitFrame
import com.example.ui.components.EnchantedAtmosphereLayer
import com.example.ui.screens.AiGeneratorScreen
import com.example.ui.screens.AnimatedGalleryScreen
import com.example.ui.screens.BookStageScreen
import com.example.ui.screens.ChaptersScreen
import com.example.ui.screens.ExportShareScreen
import com.example.ui.screens.MessageEditorScreen
import com.example.ui.screens.MessageLibraryScreen
import com.example.ui.screens.StudioSettingsScreen
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GreatVibesFontFamily
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.MutedRoseInk
import com.example.ui.theme.NeemaBookTheme
import com.example.ui.theme.PaleGold
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.RoseGold
import com.example.ui.theme.VelvetRose
import com.example.ui.theme.VelvetRoseDeep
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val viewModel: BookViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before UI / ViewModels / Firebase ops
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            NeemaBookTheme {
                NeemaBookRootApp(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.audioEngine.onResume()
    }

    override fun onPause() {
        super.onPause()
        viewModel.audioEngine.onPause()
    }
}

@Composable
private fun NeemaBookRootApp(viewModel: BookViewModel) {
    val screen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val chapters by viewModel.chapters.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val photos by viewModel.photos.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val isBookOpen by viewModel.isBookOpen.collectAsStateWithLifecycle()
    val pageIndex by viewModel.currentPageIndex.collectAsStateWithLifecycle()
    val celebration by viewModel.celebrationBurst.collectAsStateWithLifecycle()
    val editingMsg by viewModel.editingMessage.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val exportState by viewModel.exportState.collectAsStateWithLifecycle()
    val toastMsg by viewModel.toastMessage.collectAsStateWithLifecycle()
    val currentTrackIdx by viewModel.currentTrackIndex.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(1750)
        showSplash = false
    }

    LaunchedEffect(toastMsg) {
        if (!toastMsg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(toastMsg!!)
            viewModel.clearToast()
        }
    }

    val previewBackdrop = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_sanctuary_backdrop)
    } else null

    Box(modifier = Modifier.fillMaxSize()) {
        // Dreamy pearl-pink-champagne sanctuary backdrop
        AsyncImage(
            model = R.drawable.img_sanctuary_backdrop,
            contentDescription = null,
            placeholder = previewBackdrop,
            error = previewBackdrop,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            IvoryPaper.copy(alpha = 0.25f),
                            Color.Transparent,
                            BlushPink.copy(alpha = 0.28f)
                        )
                    )
                )
        )

        // Dedicated environmental animation layer (butterflies, petals, sparkles, hearts, light rays, clouds)
        EnchantedAtmosphereLayer(
            settings = settings,
            boostCelebration = celebration,
            showClouds = !isBookOpen && screen == AppScreen.BOOK_STAGE,
            modifier = Modifier.fillMaxSize()
        )

        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (screen != AppScreen.EDITOR && !showSplash) {
                    LuxuryBottomDock(
                        current = screen,
                        onNavigate = viewModel::navigateTo
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(innerPadding)
            ) {
                AnimatedContent(
                    targetState = screen,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "screen_transition"
                ) { target ->
                    when (target) {
                        AppScreen.BOOK_STAGE -> BookStageScreen(
                            isOpen = isBookOpen,
                            pages = messages,
                            chapters = chapters,
                            currentIndex = pageIndex,
                            settings = settings,
                            onOpenBook = viewModel::openBook,
                            onCloseBook = viewModel::closeBook,
                            onPageChanged = viewModel::setPageIndex,
                            onToggleMusic = {
                                viewModel.updateSettings { it.copy(musicEnabled = !it.musicEnabled) }
                            },
                            onToggleFavorite = viewModel::toggleFavorite,
                            onEditMessage = viewModel::startEditMessage,
                            onShareMessage = viewModel::shareMessageText,
                            onTurnSound = { viewModel.audioEngine.playPageTurnSfx() },
                            onPenTick = { viewModel.audioEngine.playPenScratchTick() }
                        )

                        AppScreen.CHAPTERS -> ChaptersScreen(
                            chapters = chapters,
                            messages = messages,
                            onBack = { viewModel.navigateTo(AppScreen.BOOK_STAGE) },
                            onSelectChapter = { viewModel.jumpToChapter(it.id) },
                            onAddChapter = viewModel::addChapter,
                            onUpdateChapter = viewModel::updateChapter,
                            onDeleteChapter = viewModel::deleteChapter,
                            onShareChapter = viewModel::shareChapterText
                        )

                        AppScreen.LIBRARY -> MessageLibraryScreen(
                            messages = messages,
                            chapters = chapters,
                            onBack = { viewModel.navigateTo(AppScreen.BOOK_STAGE) },
                            onOpenMessage = { viewModel.jumpToMessage(it.id) },
                            onAddMessage = { viewModel.startEditMessage(null) },
                            onEditMessage = viewModel::startEditMessage,
                            onDuplicate = viewModel::duplicateMessage,
                            onDelete = viewModel::deleteMessage,
                            onMoveMessage = viewModel::moveMessageInChapter,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onShare = viewModel::shareMessageText
                        )

                        AppScreen.EDITOR -> MessageEditorScreen(
                            initial = editingMsg,
                            chapters = chapters,
                            onBack = { viewModel.navigateTo(AppScreen.BOOK_STAGE) },
                            onSave = viewModel::saveMessage,
                            onImportPhoto = { uri, cap, onSaved ->
                                viewModel.importPhotoFromPicker(uri, cap, onSaved = onSaved)
                            }
                        )

                        AppScreen.AI_GENERATOR -> AiGeneratorScreen(
                            aiState = aiState,
                            chapters = chapters,
                            onBack = { viewModel.navigateTo(AppScreen.BOOK_STAGE) },
                            onGenerateAi = viewModel::generateWithAi,
                            onGenerateOffline = viewModel::generateOffline,
                            onSaveToBook = viewModel::saveMessage
                        )

                        AppScreen.GALLERY -> AnimatedGalleryScreen(
                            photos = photos,
                            animatePortrait = settings.animatePortrait,
                            onBack = { viewModel.navigateTo(AppScreen.BOOK_STAGE) },
                            onImportPhoto = { uri, cap -> viewModel.importPhotoFromPicker(uri, cap) },
                            onUpdatePhoto = viewModel::updatePhoto,
                            onDeletePhoto = viewModel::deletePhoto
                        )

                        AppScreen.EXPORT -> ExportShareScreen(
                            currentMessage = messages.getOrNull(pageIndex),
                            chapters = chapters,
                            totalPages = messages.size,
                            exportState = exportState,
                            onBack = { viewModel.navigateTo(AppScreen.BOOK_STAGE) },
                            onShareMessage = viewModel::shareMessageText,
                            onShareChapter = viewModel::shareChapterText,
                            onExportPng = viewModel::exportCurrentPagePng,
                            onExportPdf = viewModel::exportEntireBookPdf,
                            onExportHtml = viewModel::exportWebsiteHtml,
                            onOpenWebsite = viewModel::openExportedWebsite,
                            onExportMp4 = viewModel::exportAnimatedVideoMp4,
                            onShareFile = viewModel::shareExportedFile,
                            onResetExport = viewModel::resetExportState
                        )

                        AppScreen.SETTINGS -> StudioSettingsScreen(
                            settings = settings,
                            currentTrackLabel = viewModel.audioEngine.trackDisplayName(currentTrackIdx),
                            onSwitchTrack = viewModel::switchSoundtrack,
                            onBack = { viewModel.navigateTo(AppScreen.BOOK_STAGE) },
                            onUpdateSettings = viewModel::updateSettings,
                            onResetDefaults = viewModel::resetBookToDefaults,
                            onDeleteAllData = viewModel::deleteAllData
                        )
                    }
                }
            }
        }

        // Radiant angels with articulated flapping wings soaring across the upper sanctuary
        if (!showSplash && screen == AppScreen.BOOK_STAGE) {
            AngelsFlightOverlay(
                enabled = settings.showAngels,
                boostCelebration = celebration,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Cinematic Luxury Splash Overlay with Neema's Animated Portrait
        AnimatedVisibility(
            visible = showSplash,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(VelvetRoseDeep, VelvetRose, Color(0xFFA74267))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AnimatedPortraitFrame(
                        photoPath = "drawable:img_neema_portrait",
                        frameStyle = "GOLD_OVAL",
                        animated = true,
                        contentDescription = "A Special Book for Neema",
                        modifier = Modifier.size(168.dp)
                    )
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = "A Special Book for",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 15.sp,
                        letterSpacing = 2.sp,
                        color = PaleGold.copy(alpha = 0.9f)
                    )
                    Text(
                        text = "Neema",
                        fontFamily = GreatVibesFontFamily,
                        fontSize = 58.sp,
                        color = PaleGold
                    )
                    Text(
                        text = "From aljumahtz",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = IvoryPaper.copy(alpha = 0.95f)
                    )
                    Text(
                        text = "the one who adores you the most ❤️",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 12.sp,
                        color = PaleGold.copy(alpha = 0.88f)
                    )
                }
            }
        }
    }
}

private data class DockItem(val screen: AppScreen, val label: String, val icon: ImageVector, val tag: String)

@Composable
private fun LuxuryBottomDock(
    current: AppScreen,
    onNavigate: (AppScreen) -> Unit
) {
    val items = listOf(
        DockItem(AppScreen.BOOK_STAGE, "Book", Icons.Rounded.AutoStories, "nav_book"),
        DockItem(AppScreen.CHAPTERS, "Chapters", Icons.AutoMirrored.Rounded.MenuBook, "nav_chapters"),
        DockItem(AppScreen.LIBRARY, "Wishes", Icons.Rounded.CollectionsBookmark, "nav_library"),
        DockItem(AppScreen.AI_GENERATOR, "Create", Icons.Rounded.AutoAwesome, "nav_ai"),
        DockItem(AppScreen.GALLERY, "Gallery", Icons.Rounded.PhotoLibrary, "nav_gallery"),
        DockItem(AppScreen.EXPORT, "Share", Icons.Rounded.Share, "nav_export"),
        DockItem(AppScreen.SETTINGS, "More", Icons.Rounded.Settings, "nav_settings")
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = IvoryPaper.copy(alpha = 0.94f),
            shadowElevation = 10.dp,
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .border(1.dp, RoseGold.copy(alpha = 0.35f), RoundedCornerShape(28.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = current == item.screen
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selected) BlushPink.copy(alpha = 0.8f) else Color.Transparent)
                            .clickable { onNavigate(item.screen) }
                            .padding(vertical = 6.dp)
                            .testTag(item.tag)
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = if (selected) VelvetRoseDeep else MutedRoseInk.copy(alpha = 0.78f),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = item.label,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 9.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) VelvetRoseDeep else MutedRoseInk,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
