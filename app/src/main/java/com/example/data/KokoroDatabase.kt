package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "question_credits")
data class QuestionCreditEntity(
    @PrimaryKey val questionId: String,
    val lessonId: String,
    val completedAt: Long
)

@Entity(tableName = "attempt_logs")
data class AttemptLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val questionId: String,
    val lessonId: String,
    val correct: Boolean,
    val timestamp: Long
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val wordId: String,
    val savedAt: Long
)

@Entity(tableName = "srs_cards")
data class SrsCardEntity(
    @PrimaryKey val cardKey: String, // "f:<wordId>" or "r:<wordId>"
    val wordId: String,
    val reverse: Boolean,
    val intervalDays: Double,
    val easeFactor: Double,
    val repetitions: Int,
    val lapses: Int,
    val dueAt: Long,
    val lastReviewAt: Long
)

@Entity(tableName = "review_events")
data class ReviewEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cardKey: String,
    val wordId: String,
    val grade: Int, // 1=Again, 2=Hard, 3=Good, 4=Easy
    val reviewedAt: Long,
    val nextDueAt: Long
)

@Dao
interface KokoroDao {
    @Query("SELECT * FROM question_credits")
    fun observeCredits(): Flow<List<QuestionCreditEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCredit(entity: QuestionCreditEntity)

    @Query("SELECT * FROM attempt_logs ORDER BY timestamp DESC")
    fun observeAttempts(): Flow<List<AttemptLogEntity>>

    @Insert
    suspend fun insertAttempt(entity: AttemptLogEntity)

    @Query("SELECT * FROM bookmarks")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(entity: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE wordId = :wordId")
    suspend fun deleteBookmark(wordId: String)

    @Query("SELECT * FROM srs_cards")
    fun observeSrsCards(): Flow<List<SrsCardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSrsCard(entity: SrsCardEntity)

    @Query("SELECT * FROM review_events ORDER BY reviewedAt DESC LIMIT 200")
    fun observeReviewEvents(): Flow<List<ReviewEventEntity>>

    @Insert
    suspend fun insertReviewEvent(entity: ReviewEventEntity)

    @Query("DELETE FROM question_credits")
    suspend fun clearCredits()

    @Query("DELETE FROM attempt_logs")
    suspend fun clearAttempts()

    @Query("DELETE FROM bookmarks")
    suspend fun clearBookmarks()

    @Query("DELETE FROM srs_cards")
    suspend fun clearSrsCards()

    @Query("DELETE FROM review_events")
    suspend fun clearReviewEvents()
}

@Database(
    entities = [
        QuestionCreditEntity::class,
        AttemptLogEntity::class,
        BookmarkEntity::class,
        SrsCardEntity::class,
        ReviewEventEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class KokoroDatabase : RoomDatabase() {
    abstract fun kokoroDao(): KokoroDao

    companion object {
        @Volatile
        private var instance: KokoroDatabase? = null

        fun getInstance(context: Context): KokoroDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    KokoroDatabase::class.java,
                    "kokoro_local.db"
                ).build().also { instance = it }
            }
        }
    }
}
