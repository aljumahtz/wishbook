package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChapterDao {
    @Query("SELECT * FROM chapters ORDER BY orderIndex ASC, id ASC")
    fun getAllChapters(): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters ORDER BY orderIndex ASC, id ASC")
    suspend fun getAllChaptersOnce(): List<ChapterEntity>

    @Query("SELECT COUNT(*) FROM chapters")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapter(chapter: ChapterEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapters(chapters: List<ChapterEntity>): List<Long>

    @Update
    suspend fun updateChapter(chapter: ChapterEntity)

    @Delete
    suspend fun deleteChapter(chapter: ChapterEntity)

    @Query("DELETE FROM chapters")
    suspend fun clearAll()
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages ORDER BY chapterId ASC, orderIndex ASC, id ASC")
    fun getAllMessages(): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages ORDER BY chapterId ASC, orderIndex ASC, id ASC")
    suspend fun getAllMessagesOnce(): List<MessageEntity>

    @Query("SELECT * FROM messages WHERE chapterId = :chapterId ORDER BY orderIndex ASC, id ASC")
    fun getMessagesForChapter(chapterId: Long): Flow<List<MessageEntity>>

    @Query("SELECT COUNT(*) FROM messages")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<MessageEntity>)

    @Update
    suspend fun updateMessage(message: MessageEntity)

    @Update
    suspend fun updateMessages(messages: List<MessageEntity>)

    @Delete
    suspend fun deleteMessage(message: MessageEntity)

    @Query("DELETE FROM messages WHERE id = :id")
    suspend fun deleteMessageById(id: Long)

    @Query("UPDATE messages SET signature = :newSignature WHERE signature IN ('With Love ❤️', 'Made Just for You ❤️', 'With Pride & Wishes', 'With Prayers & Love', 'Keep Rising ✨', 'With Gratitude ❤️', 'Safe Travels & Love')")
    suspend fun updateDefaultSignatures(newSignature: String)

    @Query("UPDATE messages SET photoPath = :photoPath, photoFrame = :frameStyle WHERE title = :title AND (photoPath = '' OR photoPath IS NULL)")
    suspend fun attachPhotoIfEmpty(title: String, photoPath: String, frameStyle: String)

    @Query("DELETE FROM messages")
    suspend fun clearAll()
}

@Dao
interface BookPhotoDao {
    @Query("SELECT * FROM book_photos ORDER BY isAnimatedHero DESC, addedAt DESC")
    fun getAllPhotos(): Flow<List<BookPhotoEntity>>

    @Query("SELECT COUNT(*) FROM book_photos")
    suspend fun getCount(): Int

    @Query("SELECT COUNT(*) FROM book_photos WHERE sourcePath = :path")
    suspend fun countByPath(path: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoto(photo: BookPhotoEntity): Long

    @Update
    suspend fun updatePhoto(photo: BookPhotoEntity)

    @Delete
    suspend fun deletePhoto(photo: BookPhotoEntity)

    @Query("DELETE FROM book_photos")
    suspend fun clearAll()
}
