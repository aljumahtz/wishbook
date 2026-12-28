package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiGenState
import com.example.ai.AiMessageRepository
import com.example.audio.BookAudioEngine
import com.example.data.AppPreferences
import com.example.data.BookDatabase
import com.example.data.BookPhotoEntity
import com.example.data.BookRepository
import com.example.data.BookSettings
import com.example.data.ChapterEntity
import com.example.data.MessageEntity
import com.example.export.ExportEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

enum class AppScreen {
    BOOK_STAGE,
    CHAPTERS,
    LIBRARY,
    EDITOR,
    AI_GENERATOR,
    GALLERY,
    EXPORT,
    SETTINGS
}

sealed interface ExportUiState {
    data object Idle : ExportUiState
    data class Working(val label: String, val progress: Float) : ExportUiState
    data class Done(val label: String, val file: File, val mimeType: String) : ExportUiState
    data class Error(val message: String) : ExportUiState
}

class BookViewModel(application: Application) : AndroidViewModel(application) {
    private val db = BookDatabase.getInstance(application)
    val repository = BookRepository(db.chapterDao(), db.messageDao(), db.photoDao())
    private val preferences = AppPreferences(application)
    val audioEngine = BookAudioEngine(application)
    val aiRepository = AiMessageRepository()
    val exportEngine = ExportEngine(application)

    val chapters: StateFlow<List<ChapterEntity>> = repository.allChapters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val messages: StateFlow<List<MessageEntity>> = repository.allMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val photos: StateFlow<List<BookPhotoEntity>> = repository.allPhotos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<BookSettings> = preferences.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BookSettings())

    private val _currentScreen = MutableStateFlow(AppScreen.BOOK_STAGE)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _isBookOpen = MutableStateFlow(false)
    val isBookOpen: StateFlow<Boolean> = _isBookOpen.asStateFlow()

    private val _currentPageIndex = MutableStateFlow(0)
    val currentPageIndex: StateFlow<Int> = _currentPageIndex.asStateFlow()

    private val _celebrationBurst = MutableStateFlow(false)
    val celebrationBurst: StateFlow<Boolean> = _celebrationBurst.asStateFlow()

    private val _editingMessage = MutableStateFlow<MessageEntity?>(null)
    val editingMessage: StateFlow<MessageEntity?> = _editingMessage.asStateFlow()

    private val _aiState = MutableStateFlow<AiGenState>(AiGenState.Idle)
    val aiState: StateFlow<AiGenState> = _aiState.asStateFlow()

    private val _exportState = MutableStateFlow<ExportUiState>(ExportUiState.Idle)
    val exportState: StateFlow<ExportUiState> = _exportState.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val currentTrackIndex: StateFlow<Int> = audioEngine.currentTrackIndex

    private var aiJob: Job? = null

    init {
        viewModelScope.launch {
            repository.seedIfEmpty()
        }
        viewModelScope.launch {
            preferences.settingsFlow.collect { s ->
                audioEngine.configure(s.musicEnabled, s.sfxEnabled, s.musicVolume)
            }
        }
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun openBook() {
        _isBookOpen.value = true
        _celebrationBurst.value = true
        audioEngine.playBookOpenChime()
        audioEngine.playBookOpeningFlutter()
        audioEngine.startMusic()
        updateMoodForCurrentPage()
        viewModelScope.launch {
            kotlinx.coroutines.delay(2800)
            _celebrationBurst.value = false
        }
    }

    fun closeBook() {
        _isBookOpen.value = false
        audioEngine.playPageTurnSfx()
    }

    fun setPageIndex(index: Int) {
        val list = messages.value
        if (list.isEmpty()) return
        val clamped = index.coerceIn(0, list.lastIndex)
        _currentPageIndex.value = clamped
        updateMoodForCurrentPage()
    }

    fun jumpToChapter(chapterId: Long) {
        val idx = messages.value.indexOfFirst { it.chapterId == chapterId }
        if (idx >= 0) {
            _currentPageIndex.value = idx
        }
        _currentScreen.value = AppScreen.BOOK_STAGE
        if (!_isBookOpen.value) {
            openBook()
        } else {
            audioEngine.playPageTurnSfx()
            updateMoodForCurrentPage()
        }
    }

    fun jumpToMessage(messageId: Long) {
        val idx = messages.value.indexOfFirst { it.id == messageId }
        if (idx >= 0) {
            _currentPageIndex.value = idx
        }
        _currentScreen.value = AppScreen.BOOK_STAGE
        if (!_isBookOpen.value) openBook() else updateMoodForCurrentPage()
    }

    private fun updateMoodForCurrentPage() {
        val msg = messages.value.getOrNull(_currentPageIndex.value) ?: return
        val ch = chapters.value.firstOrNull { it.id == msg.chapterId } ?: return
        audioEngine.setMood(ch.musicMood)
    }

    fun switchSoundtrack() {
        audioEngine.switchTrack()
        showToast("Switched to ${audioEngine.trackDisplayName()}")
    }

    fun updateSettings(transform: (BookSettings) -> BookSettings) {
        viewModelScope.launch {
            preferences.updateSettings(transform)
        }
    }

    // Chapter CRUD
    fun addChapter(title: String, subtitle: String, mood: String) {
        viewModelScope.launch {
            val nextIdx = (chapters.value.maxOfOrNull { it.orderIndex } ?: -1) + 1
            repository.insertChapter(
                ChapterEntity(
                    title = title.trim().ifEmpty { "New Chapter" },
                    subtitle = subtitle.trim().ifEmpty { "Custom wishes & notes" },
                    musicMood = mood,
                    orderIndex = nextIdx,
                    isBuiltIn = false
                )
            )
            showToast("Chapter created")
        }
    }

    fun updateChapter(chapter: ChapterEntity) {
        viewModelScope.launch {
            repository.updateChapter(chapter)
            showToast("Chapter updated")
        }
    }

    fun deleteChapter(chapter: ChapterEntity) {
        viewModelScope.launch {
            repository.deleteChapter(chapter)
            showToast("Chapter removed")
        }
    }

    // Message CRUD & Reordering
    fun startEditMessage(message: MessageEntity?) {
        _editingMessage.value = message
        _currentScreen.value = AppScreen.EDITOR
    }

    fun saveMessage(message: MessageEntity) {
        viewModelScope.launch {
            if (message.id == 0L) {
                val maxOrder = messages.value.filter { it.chapterId == message.chapterId }
                    .maxOfOrNull { it.orderIndex } ?: -1
                repository.insertMessage(message.copy(orderIndex = maxOrder + 1))
                showToast("New wish added to your book")
            } else {
                repository.updateMessage(message)
                showToast("Page updated")
            }
            _editingMessage.value = null
            _currentScreen.value = AppScreen.BOOK_STAGE
        }
    }

    fun toggleFavorite(message: MessageEntity) {
        viewModelScope.launch {
            repository.updateMessage(message.copy(isFavorite = !message.isFavorite))
        }
    }

    fun duplicateMessage(message: MessageEntity) {
        viewModelScope.launch {
            repository.duplicateMessage(message)
            showToast("Page duplicated")
        }
    }

    fun deleteMessage(message: MessageEntity) {
        viewModelScope.launch {
            repository.deleteMessage(message)
            val newMax = (messages.value.size - 2).coerceAtLeast(0)
            if (_currentPageIndex.value > newMax) _currentPageIndex.value = newMax
            showToast("Page deleted")
        }
    }

    fun moveMessageInChapter(message: MessageEntity, moveUp: Boolean) {
        viewModelScope.launch {
            val siblings = messages.value.filter { it.chapterId == message.chapterId }
                .sortedWith(compareBy({ it.orderIndex }, { it.id }))
                .toMutableList()
            val pos = siblings.indexOfFirst { it.id == message.id }
            val swapPos = if (moveUp) pos - 1 else pos + 1
            if (pos in siblings.indices && swapPos in siblings.indices) {
                val temp = siblings[pos]
                siblings[pos] = siblings[swapPos]
                siblings[swapPos] = temp
                val reindexed = siblings.mapIndexed { idx, item -> item.copy(orderIndex = idx) }
                repository.updateMessages(reindexed)
            }
        }
    }

    // Photos
    fun importPhotoFromPicker(uri: Uri, caption: String, quality: Int = 85, onSaved: ((String) -> Unit)? = null) {
        viewModelScope.launch {
            val res = exportEngine.importPhoto(uri, quality)
            res.onSuccess { path ->
                repository.insertPhoto(
                    BookPhotoEntity(
                        sourcePath = path,
                        caption = caption.ifBlank { "Sweet Memory" },
                        frameStyle = "GOLD_OVAL"
                    )
                )
                showToast("Photo added securely offline")
                onSaved?.invoke(path)
            }.onFailure {
                showToast(it.localizedMessage ?: "Failed to import photo")
            }
        }
    }

    fun updatePhoto(photo: BookPhotoEntity) {
        viewModelScope.launch {
            repository.updatePhoto(photo)
        }
    }

    fun deletePhoto(photo: BookPhotoEntity) {
        viewModelScope.launch {
            repository.deletePhoto(photo)
            showToast("Photo removed")
        }
    }

    // AI & Offline Generator
    fun generateWithAi(categories: List<String>, language: String, tone: String, note: String) {
        if (settings.value.localOnlyMode) {
            _aiState.value = AiGenState.Error("Local-only mode is active. Switch off Local-Only Mode in Settings or use Offline Composer.")
            return
        }
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            aiRepository.streamGeneratedMessage(categories, language, tone, note).collect { state ->
                _aiState.value = state
            }
        }
    }

    fun generateOffline(categories: List<String>, language: String) {
        aiJob?.cancel()
        val composed = aiRepository.composeOfflineFromLibrary(messages.value, categories, language)
        _aiState.value = AiGenState.Success(composed)
    }

    fun resetAiState() {
        _aiState.value = AiGenState.Idle
    }

    // Export & Sharing
    fun shareMessageText(message: MessageEntity) {
        val text = buildString {
            appendLine("✨ ${message.title} ✨")
            appendLine()
            if (message.arabicText.isNotBlank()) {
                appendLine(message.arabicText)
                appendLine(message.transliteration)
                appendLine("EN: ${message.englishTranslation}")
                appendLine("SW: ${message.swahiliTranslation}")
                appendLine("(${message.referenceSource})")
                appendLine()
            }
            appendLine(message.body)
            appendLine()
            append(message.signature)
        }
        exportEngine.shareText(text, message.title)
    }

    fun shareChapterText(chapter: ChapterEntity) {
        val chMsgs = messages.value.filter { it.chapterId == chapter.id }
        val text = buildString {
            appendLine("📖 ${chapter.title}")
            appendLine("— A Special Book for Neema —")
            appendLine()
            chMsgs.forEachIndexed { idx, m ->
                appendLine("${idx + 1}. ${m.title}")
                if (m.arabicText.isNotBlank()) appendLine(m.arabicText)
                appendLine(m.body)
                appendLine()
            }
            append("From aljumahtz, the one who adores you the most ❤️")
        }
        exportEngine.shareText(text, chapter.title)
    }

    fun exportCurrentPagePng(message: MessageEntity) {
        viewModelScope.launch {
            _exportState.value = ExportUiState.Working("Rendering high-res page image...", 0.5f)
            val chTitle = chapters.value.firstOrNull { it.id == message.chapterId }?.title ?: "A Special Book"
            exportEngine.exportPagePng(message, chTitle)
                .onSuccess { file ->
                    _exportState.value = ExportUiState.Done("Page image ready", file, "image/png")
                }
                .onFailure {
                    _exportState.value = ExportUiState.Error(it.localizedMessage ?: "Image export failed.")
                }
        }
    }

    fun exportEntireBookPdf() {
        viewModelScope.launch {
            _exportState.value = ExportUiState.Working("Generating luxury PDF book...", 0.45f)
            exportEngine.exportBookPdf(chapters.value, messages.value)
                .onSuccess { file ->
                    _exportState.value = ExportUiState.Done("Full Book PDF ready", file, "application/pdf")
                }
                .onFailure {
                    _exportState.value = ExportUiState.Error(it.localizedMessage ?: "PDF export failed.")
                }
        }
    }

    fun exportWebsiteHtml() {
        viewModelScope.launch {
            _exportState.value = ExportUiState.Working("Building interactive website edition...", 0.55f)
            exportEngine.exportBookHtml(chapters.value, messages.value)
                .onSuccess { file ->
                    _exportState.value = ExportUiState.Done("Interactive Website (HTML) ready", file, "text/html")
                }
                .onFailure {
                    _exportState.value = ExportUiState.Error(it.localizedMessage ?: "Website export failed.")
                }
        }
    }

    fun openExportedWebsite(file: File) {
        if (!exportEngine.openHtmlInBrowser(file)) {
            showToast("No web browser found on this device. Use Share to send the HTML file.")
        }
    }

    fun exportAnimatedVideoMp4() {
        viewModelScope.launch {
            _exportState.value = ExportUiState.Working("Rendering animated 3D frames...", 0.05f)
            val all = messages.value
            val featured = buildList {
                all.firstOrNull()?.let { add(it) }
                all.firstOrNull { it.category == "Educational" }?.let { add(it) }
                all.firstOrNull { it.category == "Romantic" }?.let { add(it) }
                all.firstOrNull { it.arabicText.isNotBlank() }?.let { add(it) }
                all.firstOrNull { it.category == "Motivational" }?.let { add(it) }
                all.lastOrNull { it.isFinalPage }?.let { add(it) }
            }.distinctBy { it.id }

            val chMap = chapters.value.associate { it.id to it.title }
            exportEngine.exportAnimatedMp4(featured, chMap) { p ->
                _exportState.value = ExportUiState.Working(
                    "Encoding animated MP4 video (${(p * 100).toInt()}%)...", p
                )
            }.onSuccess { file ->
                _exportState.value = ExportUiState.Done("Animated MP4 video ready", file, "video/mp4")
            }.onFailure {
                _exportState.value = ExportUiState.Error(
                    it.localizedMessage ?: "MP4 video export unavailable on this device encoder."
                )
            }
        }
    }

    fun resetExportState() {
        _exportState.value = ExportUiState.Idle
    }

    fun shareExportedFile(file: File, mimeType: String, preferWhatsApp: Boolean = false) {
        exportEngine.shareFile(file, mimeType, "Share from A Special Book for Neema", preferWhatsApp)
    }

    fun resetBookToDefaults() {
        viewModelScope.launch {
            repository.resetToDefaults()
            _currentPageIndex.value = 0
            showToast("Restored all 142 original wishes & duas")
        }
    }

    fun deleteAllData() {
        viewModelScope.launch {
            repository.deleteAllUserData()
            _currentPageIndex.value = 0
            _isBookOpen.value = false
            showToast("All book data deleted")
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }
}
