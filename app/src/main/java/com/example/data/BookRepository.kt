package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class BookRepository(
    private val chapterDao: ChapterDao,
    private val messageDao: MessageDao,
    private val photoDao: BookPhotoDao
) {
    val allChapters: Flow<List<ChapterEntity>> = chapterDao.getAllChapters()
    val allMessages: Flow<List<MessageEntity>> = messageDao.getAllMessages()
    val allPhotos: Flow<List<BookPhotoEntity>> = photoDao.getAllPhotos()

    suspend fun seedIfEmpty() = withContext(Dispatchers.IO) {
        if (chapterDao.getCount() == 0) {
            seedAllDefaultContent()
        } else {
            messageDao.updateDefaultSignatures(DEFAULT_SIGNATURE)
            ensureUploadedPhotosAndPageAttachments()
        }
    }

    private suspend fun ensureUploadedPhotosAndPageAttachments() {
        val extras = listOf(
            BookPhotoEntity(
                sourcePath = "drawable:img_aljumahtz_portrait",
                caption = "aljumahtz — With All My Heart",
                frameStyle = "GOLD_OVAL",
                isAnimatedHero = false
            ),
            BookPhotoEntity(
                sourcePath = "drawable:img_neema_graduation",
                caption = "Neema — Proud Graduation Day",
                frameStyle = "ROSE_ARCH",
                isAnimatedHero = false
            ),
            BookPhotoEntity(
                sourcePath = "drawable:img_neema_cake",
                caption = "Neema — Sweet Cake Celebration",
                frameStyle = "GOLD_OVAL",
                isAnimatedHero = false
            )
        )
        extras.forEach { photo ->
            if (photoDao.countByPath(photo.sourcePath) == 0) {
                photoDao.insertPhoto(photo)
            }
        }
        // Gently attach to key empty pages so they shine as users turn through the book
        messageDao.attachPhotoIfEmpty("Masomo Mema, Neema", "drawable:img_neema_graduation", "ROSE_ARCH")
        messageDao.attachPhotoIfEmpty("Your Future Glows", "drawable:img_neema_graduation", "GOLD_OVAL")
        messageDao.attachPhotoIfEmpty("Nakupenda Sana", "drawable:img_aljumahtz_portrait", "ROSE_ARCH")
        messageDao.attachPhotoIfEmpty("Forever in My Prayers", "drawable:img_aljumahtz_portrait", "GOLD_OVAL")
        messageDao.attachPhotoIfEmpty("A Memory Worth Keeping", "drawable:img_neema_cake", "ROSE_ARCH")
        messageDao.attachPhotoIfEmpty("Treasured Moments", "drawable:img_neema_graduation", "WREATH")
    }

    suspend fun resetToDefaults() = withContext(Dispatchers.IO) {
        messageDao.clearAll()
        chapterDao.clearAll()
        photoDao.clearAll()
        seedAllDefaultContent()
    }

    suspend fun deleteAllUserData() = withContext(Dispatchers.IO) {
        messageDao.clearAll()
        chapterDao.clearAll()
        photoDao.clearAll()
    }

    private suspend fun seedAllDefaultContent() {
        val chapters = listOf(
            ChapterEntity(
                title = "Welcome to Your Special Book",
                subtitle = "A heartfelt opening crafted for Neema",
                iconName = "auto_stories",
                musicMood = "LULLABY",
                accentHex = 0xFF8F2E52,
                orderIndex = 0,
                isBuiltIn = true
            ),
            ChapterEntity(
                title = "Masomo Mema",
                subtitle = "30 wishes for excellence & bright studies",
                iconName = "school",
                musicMood = "MORNING",
                accentHex = 0xFFB06D2F,
                orderIndex = 1,
                isBuiltIn = true
            ),
            ChapterEntity(
                title = "How Much I Love You",
                subtitle = "30 romantic notes straight from the heart",
                iconName = "favorite",
                musicMood = "WALTZ",
                accentHex = 0xFFA52A54,
                orderIndex = 2,
                isBuiltIn = true
            ),
            ChapterEntity(
                title = "Islamic Duas & Blessings",
                subtitle = "20 verified Quranic & Prophetic supplications",
                iconName = "nights_stay",
                musicMood = "PEACE",
                accentHex = 0xFF1F5D4E,
                orderIndex = 3,
                isBuiltIn = true
            ),
            ChapterEntity(
                title = "Never Give Up",
                subtitle = "20 inspirational messages of resilience",
                iconName = "wb_sunny",
                musicMood = "HOPE",
                accentHex = 0xFF9E7B23,
                orderIndex = 4,
                isBuiltIn = true
            ),
            ChapterEntity(
                title = "Beautiful Memories & Wishes",
                subtitle = "20 appreciation notes & favorite moments",
                iconName = "photo_album",
                musicMood = "LULLABY",
                accentHex = 0xFFB75D77,
                orderIndex = 5,
                isBuiltIn = true
            ),
            ChapterEntity(
                title = "Safe Journey Wishes",
                subtitle = "20 prayers & wishes for peaceful travel",
                iconName = "flight_takeoff",
                musicMood = "MORNING",
                accentHex = 0xFF8B5E83,
                orderIndex = 6,
                isBuiltIn = true
            ),
            ChapterEntity(
                title = "With Love",
                subtitle = "A cinematic closing blessing for Neema",
                iconName = "flare",
                musicMood = "SUNSET",
                accentHex = 0xFF6D1F3E,
                orderIndex = 7,
                isBuiltIn = true
            )
        )

        val ids = chapterDao.insertChapters(chapters)
        val allMsgs = buildList {
            addAll(SeedContent.welcomePage(ids[0]))
            addAll(SeedContent.masomoMemaMessages(ids[1]))
            addAll(SeedContent.loveMessages(ids[2]))
            addAll(SeedDuas.buildDuas(ids[3]))
            addAll(SeedContentMore.motivationalMessages(ids[4]))
            addAll(SeedContentMore.appreciationMessages(ids[5]))
            addAll(SeedContentMore.safeJourneyMessages(ids[6]))
            addAll(SeedContentMore.finalChapterPage(ids[7]))
        }
        messageDao.insertMessages(allMsgs)

        photoDao.insertPhoto(
            BookPhotoEntity(
                sourcePath = "drawable:img_neema_portrait",
                caption = "Neema — Animated Keepsake Portrait",
                frameStyle = "GOLD_OVAL",
                isAnimatedHero = true
            )
        )
        ensureUploadedPhotosAndPageAttachments()
    }

    suspend fun insertChapter(chapter: ChapterEntity): Long = chapterDao.insertChapter(chapter)
    suspend fun updateChapter(chapter: ChapterEntity) = chapterDao.updateChapter(chapter)
    suspend fun deleteChapter(chapter: ChapterEntity) = chapterDao.deleteChapter(chapter)

    suspend fun insertMessage(message: MessageEntity): Long = messageDao.insertMessage(message)
    suspend fun updateMessage(message: MessageEntity) = messageDao.updateMessage(message)
    suspend fun updateMessages(messages: List<MessageEntity>) = messageDao.updateMessages(messages)
    suspend fun deleteMessage(message: MessageEntity) = messageDao.deleteMessage(message)

    suspend fun duplicateMessage(message: MessageEntity): Long {
        val copy = message.copy(
            id = 0,
            title = "${message.title} (Copy)",
            orderIndex = message.orderIndex + 1,
            createdAt = System.currentTimeMillis()
        )
        return messageDao.insertMessage(copy)
    }

    suspend fun insertPhoto(photo: BookPhotoEntity): Long = photoDao.insertPhoto(photo)
    suspend fun updatePhoto(photo: BookPhotoEntity) = photoDao.updatePhoto(photo)
    suspend fun deletePhoto(photo: BookPhotoEntity) = photoDao.deletePhoto(photo)
}
