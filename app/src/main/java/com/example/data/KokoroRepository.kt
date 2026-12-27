package com.example.data

import android.content.Context
import com.example.domain.SrsScheduler
import kotlinx.coroutines.flow.Flow

class KokoroRepository(
    private val courseRepository: CourseRepository,
    private val dao: KokoroDao,
    private val prefsRepository: PrefsRepository
) {
    fun getCourse(): CourseData = courseRepository.loadCourse()

    val prefs: Flow<UserPrefs> = prefsRepository.prefs
    val credits: Flow<List<QuestionCreditEntity>> = dao.observeCredits()
    val attempts: Flow<List<AttemptLogEntity>> = dao.observeAttempts()
    val bookmarks: Flow<List<BookmarkEntity>> = dao.observeBookmarks()
    val srsCards: Flow<List<SrsCardEntity>> = dao.observeSrsCards()
    val reviewEvents: Flow<List<ReviewEventEntity>> = dao.observeReviewEvents()

    suspend fun updatePrefs(transform: (UserPrefs) -> UserPrefs) {
        prefsRepository.update(transform)
    }

    suspend fun recordAnswer(
        lessonId: String,
        questionId: String,
        correct: Boolean,
        nowMs: Long = System.currentTimeMillis()
    ) {
        dao.insertAttempt(
            AttemptLogEntity(
                questionId = questionId,
                lessonId = lessonId,
                correct = correct,
                timestamp = nowMs
            )
        )
        if (correct) {
            dao.upsertCredit(
                QuestionCreditEntity(
                    questionId = questionId,
                    lessonId = lessonId,
                    completedAt = nowMs
                )
            )
        }
    }

    suspend fun toggleBookmark(wordId: String, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) {
            dao.deleteBookmark(wordId)
        } else {
            dao.insertBookmark(BookmarkEntity(wordId = wordId, savedAt = System.currentTimeMillis()))
        }
    }

    suspend fun commitReview(
        existing: SrsCardEntity?,
        wordId: String,
        reverse: Boolean,
        score: Int,
        nowMs: Long = System.currentTimeMillis()
    ) {
        val nextCard = SrsScheduler.grade(
            existing = existing,
            wordId = wordId,
            reverse = reverse,
            score = score,
            nowMs = nowMs
        )
        dao.upsertSrsCard(nextCard)
        dao.insertReviewEvent(
            ReviewEventEntity(
                cardKey = nextCard.cardKey,
                wordId = wordId,
                grade = score,
                reviewedAt = nowMs,
                nextDueAt = nextCard.dueAt
            )
        )
    }

    suspend fun resetAllProgress() {
        dao.clearCredits()
        dao.clearAttempts()
        dao.clearBookmarks()
        dao.clearSrsCards()
        dao.clearReviewEvents()
    }
}

class KokoroAppContainer(context: Context) {
    private val appContext = context.applicationContext
    val database: KokoroDatabase = KokoroDatabase.getInstance(appContext)
    val courseRepository: CourseRepository = CourseRepository(appContext)
    val prefsRepository: PrefsRepository = PrefsRepository(appContext)
    val repository: KokoroRepository = KokoroRepository(
        courseRepository = courseRepository,
        dao = database.kokoroDao(),
        prefsRepository = prefsRepository
    )
}
