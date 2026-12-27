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
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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

// --- KOKORO 4.6 ALIVE (Schema v2, non-destructive MIGRATION_1_2) ---

@Entity(tableName = "xp_ledger")
data class XpLedgerEntity(
    @PrimaryKey val eventKey: String, // Deduplicated key prevents infinite XP farming
    val source: String,
    val xp: Int,
    val earnedAt: Long,
    val dayKey: String
)

@Entity(tableName = "unlocked_achievements")
data class UnlockedAchievementEntity(
    @PrimaryKey val achievementId: String,
    val unlockedAt: Long
)

@Entity(tableName = "exam_drafts")
data class ExamDraftEntity(
    @PrimaryKey val id: Int = 1,
    val deadlineMs: Long,
    val currentIndex: Int,
    val answersCsv: String,
    val submitted: Boolean
)

@Entity(tableName = "exam_history")
data class ExamHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val score: Int,
    val total: Int,
    val completedAt: Long,
    val sectionSummary: String
)

@Dao
interface KokoroDao {
    @Query("SELECT * FROM question_credits")
    fun observeCredits(): Flow<List<QuestionCreditEntity>>

    @Query("SELECT * FROM question_credits")
    suspend fun getCreditsOnce(): List<QuestionCreditEntity>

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

    @Query("SELECT * FROM srs_cards")
    suspend fun getSrsCardsOnce(): List<SrsCardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSrsCard(entity: SrsCardEntity)

    @Query("SELECT * FROM review_events ORDER BY reviewedAt DESC LIMIT 500")
    fun observeReviewEvents(): Flow<List<ReviewEventEntity>>

    @Query("SELECT * FROM review_events")
    suspend fun getReviewEventsOnce(): List<ReviewEventEntity>

    @Insert
    suspend fun insertReviewEvent(entity: ReviewEventEntity)

    // --- v2 Gamification & Exam Persistence ---
    @Query("SELECT * FROM xp_ledger ORDER BY earnedAt DESC")
    fun observeXpLedger(): Flow<List<XpLedgerEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertXpIfAbsent(entity: XpLedgerEntity): Long

    @Query("SELECT * FROM unlocked_achievements ORDER BY unlockedAt DESC")
    fun observeAchievements(): Flow<List<UnlockedAchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievementIfAbsent(entity: UnlockedAchievementEntity): Long

    @Query("SELECT * FROM exam_drafts WHERE id = 1 LIMIT 1")
    fun observeExamDraft(): Flow<ExamDraftEntity?>

    @Query("SELECT * FROM exam_drafts WHERE id = 1 LIMIT 1")
    suspend fun getExamDraftOnce(): ExamDraftEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExamDraft(entity: ExamDraftEntity)

    @Query("DELETE FROM exam_drafts")
    suspend fun clearExamDraft()

    @Query("SELECT * FROM exam_history ORDER BY completedAt DESC LIMIT 50")
    fun observeExamHistory(): Flow<List<ExamHistoryEntity>>

    @Query("SELECT * FROM exam_history")
    suspend fun getExamHistoryOnce(): List<ExamHistoryEntity>

    @Insert
    suspend fun insertExamHistory(entity: ExamHistoryEntity)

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

    @Query("DELETE FROM xp_ledger")
    suspend fun clearXpLedger()

    @Query("DELETE FROM unlocked_achievements")
    suspend fun clearAchievements()

    @Query("DELETE FROM exam_history")
    suspend fun clearExamHistory()
}

@Database(
    entities = [
        QuestionCreditEntity::class,
        AttemptLogEntity::class,
        BookmarkEntity::class,
        SrsCardEntity::class,
        ReviewEventEntity::class,
        XpLedgerEntity::class,
        UnlockedAchievementEntity::class,
        ExamDraftEntity::class,
        ExamHistoryEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class KokoroDatabase : RoomDatabase() {
    abstract fun kokoroDao(): KokoroDao

    companion object {
        /**
         * Safe non-destructive migration from KOKORO 4.5 (v1) to KOKORO 4.6 ALIVE (v2).
         * Preserves 100% of existing question_credits, attempt_logs, bookmarks, srs_cards, and review_events.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `xp_ledger` (
                        `eventKey` TEXT NOT NULL,
                        `source` TEXT NOT NULL,
                        `xp` INTEGER NOT NULL,
                        `earnedAt` INTEGER NOT NULL,
                        `dayKey` TEXT NOT NULL,
                        PRIMARY KEY(`eventKey`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `unlocked_achievements` (
                        `achievementId` TEXT NOT NULL,
                        `unlockedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`achievementId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `exam_drafts` (
                        `id` INTEGER NOT NULL,
                        `deadlineMs` INTEGER NOT NULL,
                        `currentIndex` INTEGER NOT NULL,
                        `answersCsv` TEXT NOT NULL,
                        `submitted` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `exam_history` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `score` INTEGER NOT NULL,
                        `total` INTEGER NOT NULL,
                        `completedAt` INTEGER NOT NULL,
                        `sectionSummary` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var instance: KokoroDatabase? = null

        fun getInstance(context: Context): KokoroDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    KokoroDatabase::class.java,
                    "kokoro_local.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
