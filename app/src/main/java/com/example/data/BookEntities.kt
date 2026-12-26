package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "chapters")
data class ChapterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subtitle: String,
    val iconName: String = "auto_stories",
    val musicMood: String = "LULLABY",
    val accentHex: Long = 0xFF8F2E52,
    val orderIndex: Int = 0,
    val isBuiltIn: Boolean = false
)

const val DEFAULT_SIGNATURE = "From aljumahtz, the one who adores you the most ❤️"

@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = ChapterEntity::class,
            parentColumns = ["id"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("chapterId")]
)
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chapterId: Long,
    val title: String,
    val body: String,
    val arabicText: String = "",
    val transliteration: String = "",
    val swahiliTranslation: String = "",
    val englishTranslation: String = "",
    val referenceSource: String = "",
    val category: String = "Romantic",
    val language: String = "English",
    val signature: String = DEFAULT_SIGNATURE,
    val fontStyle: String = "HANDWRITTEN", // HANDWRITTEN, SERIF, BODY
    val textColorHex: Long = 0xFF2D1C22,
    val bgTheme: String = "IVORY", // IVORY, BLUSH, GOLD_MIST, EMERALD_PEACE, ROSE_VELLUM
    val photoPath: String = "", // "" or "drawable:img_neema_portrait" or absolute internal file path
    val photoFrame: String = "GOLD_OVAL", // GOLD_OVAL, ROSE_ARCH, POLAROID, WREATH, FILIGREE
    val sticker: String = "rose", // rose, heart, butterfly, star, moon, spark, graduation, none
    val orderIndex: Int = 0,
    val isFavorite: Boolean = false,
    val isFinalPage: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "book_photos")
data class BookPhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourcePath: String, // "drawable:img_neema_portrait" or local file path
    val caption: String,
    val frameStyle: String = "GOLD_OVAL",
    val isAnimatedHero: Boolean = false,
    val addedAt: Long = System.currentTimeMillis()
)
