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

// --- KOKORO 4.7 AWAKENING (Schema v3, non-destructive MIGRATION_2_3) ---

@Entity(tableName = "word_telemetry")
data class WordTelemetryEntity(
    @PrimaryKey val wordId: String,
    val wrongCount: Int = 0,
    val consecutiveWrong: Int = 0,
    val againHardCount: Int = 0,
    val avgResponseMs: Long = 0L,
    val lastWrongAt: Long = 0L,
    val difficultyScore: Double = 0.0
)

@Entity(tableName = "grammar_mastery")
data class GrammarMasteryEntity(
    @PrimaryKey val grammarId: String,
    val favorite: Boolean = false,
    val attempts: Int = 0,
    val correctCount: Int = 0,
    val mastered: Boolean = false,
    val lastPracticedAt: Long = 0L
)

@Entity(tableName = "personal_decks")
data class PersonalDeckEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String = "",
    val createdAt: Long
)

@Entity(tableName = "personal_words")
data class PersonalWordEntity(
    @PrimaryKey val id: String,
    val deckId: String,
    val kanji: String,
    val kana: String,
    val romaji: String,
    val meaningRu: String,
    val meaningUz: String,
    val meaningEn: String,
    val note: String = "",
    val createdAt: Long
)

@Entity(tableName = "user_notes")
data class UserNoteEntity(
    @PrimaryKey val targetKey: String, // e.g., "word:<id>", "grammar:<id>", "lesson:<id>"
    val note: String,
    val updatedAt: Long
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

    @Query("SELECT * FROM attempt_logs ORDER BY timestamp DESC")
    suspend fun getAttemptsOnce(): List<AttemptLogEntity>

    @Insert
    suspend fun insertAttempt(entity: AttemptLogEntity)

    @Query("SELECT * FROM bookmarks")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks")
    suspend fun getBookmarksOnce(): List<BookmarkEntity>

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

    @Query("SELECT * FROM xp_ledger")
    suspend fun getXpLedgerOnce(): List<XpLedgerEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertXpIfAbsent(entity: XpLedgerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertXp(entity: XpLedgerEntity)

    @Query("SELECT * FROM unlocked_achievements ORDER BY unlockedAt DESC")
    fun observeAchievements(): Flow<List<UnlockedAchievementEntity>>

    @Query("SELECT * FROM unlocked_achievements")
    suspend fun getAchievementsOnce(): List<UnlockedAchievementEntity>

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

    // --- v3 Word Telemetry, Grammar Mastery, Personal Collections, Notes ---
    @Query("SELECT * FROM word_telemetry")
    fun observeWordTelemetry(): Flow<List<WordTelemetryEntity>>

    @Query("SELECT * FROM word_telemetry WHERE wordId = :wordId LIMIT 1")
    suspend fun getWordTelemetryOnce(wordId: String): WordTelemetryEntity?

    @Query("SELECT * FROM word_telemetry")
    suspend fun getAllWordTelemetryOnce(): List<WordTelemetryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWordTelemetry(entity: WordTelemetryEntity)

    @Query("SELECT * FROM grammar_mastery")
    fun observeGrammarMastery(): Flow<List<GrammarMasteryEntity>>

    @Query("SELECT * FROM grammar_mastery WHERE grammarId = :grammarId LIMIT 1")
    suspend fun getGrammarMasteryOnce(grammarId: String): GrammarMasteryEntity?

    @Query("SELECT * FROM grammar_mastery")
    suspend fun getAllGrammarMasteryOnce(): List<GrammarMasteryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGrammarMastery(entity: GrammarMasteryEntity)

    @Query("SELECT * FROM personal_decks ORDER BY createdAt DESC")
    fun observePersonalDecks(): Flow<List<PersonalDeckEntity>>

    @Query("SELECT * FROM personal_decks")
    suspend fun getPersonalDecksOnce(): List<PersonalDeckEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPersonalDeck(entity: PersonalDeckEntity)

    @Query("DELETE FROM personal_decks WHERE id = :deckId")
    suspend fun deletePersonalDeck(deckId: String)

    @Query("SELECT * FROM personal_words ORDER BY createdAt DESC")
    fun observePersonalWords(): Flow<List<PersonalWordEntity>>

    @Query("SELECT * FROM personal_words")
    suspend fun getPersonalWordsOnce(): List<PersonalWordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPersonalWord(entity: PersonalWordEntity)

    @Query("DELETE FROM personal_words WHERE id = :wordId")
    suspend fun deletePersonalWord(wordId: String)

    @Query("DELETE FROM personal_words WHERE deckId = :deckId")
    suspend fun deletePersonalWordsByDeck(deckId: String)

    @Query("SELECT * FROM user_notes ORDER BY updatedAt DESC")
    fun observeUserNotes(): Flow<List<UserNoteEntity>>

    @Query("SELECT * FROM user_notes")
    suspend fun getUserNotesOnce(): List<UserNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserNote(entity: UserNoteEntity)

    @Query("DELETE FROM user_notes WHERE targetKey = :targetKey")
    suspend fun deleteUserNote(targetKey: String)

    // Clear helpers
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

    @Query("DELETE FROM word_telemetry")
    suspend fun clearWordTelemetry()

    @Query("DELETE FROM grammar_mastery")
    suspend fun clearGrammarMastery()

    @Query("DELETE FROM personal_decks")
    suspend fun clearPersonalDecks()

    @Query("DELETE FROM personal_words")
    suspend fun clearPersonalWords()

    @Query("DELETE FROM user_notes")
    suspend fun clearUserNotes()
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
        ExamHistoryEntity::class,
        WordTelemetryEntity::class,
        GrammarMasteryEntity::class,
        PersonalDeckEntity::class,
        PersonalWordEntity::class,
        UserNoteEntity::class
    ],
    version = 3,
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

        /**
         * Safe non-destructive migration from KOKORO 4.6 ALIVE (v2) to KOKORO 4.7 AWAKENING (v3).
         * Preserves 100% of all v1 and v2 user progress, SRS history, XP ledger, achievements, and exam data.
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `word_telemetry` (
                        `wordId` TEXT NOT NULL,
                        `wrongCount` INTEGER NOT NULL,
                        `consecutiveWrong` INTEGER NOT NULL,
                        `againHardCount` INTEGER NOT NULL,
                        `avgResponseMs` INTEGER NOT NULL,
                        `lastWrongAt` INTEGER NOT NULL,
                        `difficultyScore` REAL NOT NULL,
                        PRIMARY KEY(`wordId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `grammar_mastery` (
                        `grammarId` TEXT NOT NULL,
                        `favorite` INTEGER NOT NULL,
                        `attempts` INTEGER NOT NULL,
                        `correctCount` INTEGER NOT NULL,
                        `mastered` INTEGER NOT NULL,
                        `lastPracticedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`grammarId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `personal_decks` (
                        `id` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `personal_words` (
                        `id` TEXT NOT NULL,
                        `deckId` TEXT NOT NULL,
                        `kanji` TEXT NOT NULL,
                        `kana` TEXT NOT NULL,
                        `romaji` TEXT NOT NULL,
                        `meaningRu` TEXT NOT NULL,
                        `meaningUz` TEXT NOT NULL,
                        `meaningEn` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `user_notes` (
                        `targetKey` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`targetKey`)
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
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
