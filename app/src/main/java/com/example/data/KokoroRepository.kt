package com.example.data

import android.content.Context
import com.example.domain.GamificationEngine
import com.example.domain.KokoroAchievement
import com.example.domain.ProgressCalculator
import com.example.domain.SrsScheduler
import kotlinx.coroutines.flow.Flow

data class MutationReward(
    val xpGained: Int = 0,
    val lessonJustCompleted: Boolean = false,
    val dailyGoalJustCompleted: Boolean = false,
    val newlyUnlockedAchievements: List<KokoroAchievement> = emptyList()
)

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
    val xpLedger: Flow<List<XpLedgerEntity>> = dao.observeXpLedger()
    val unlockedAchievements: Flow<List<UnlockedAchievementEntity>> = dao.observeAchievements()
    val examDraft: Flow<ExamDraftEntity?> = dao.observeExamDraft()
    val examHistory: Flow<List<ExamHistoryEntity>> = dao.observeExamHistory()

    suspend fun updatePrefs(transform: (UserPrefs) -> UserPrefs) {
        prefsRepository.update(transform)
    }

    /**
     * Backfills deduplicated XP & achievements for users upgrading from KOKORO 4.5 (v1) to 4.6 (v2)
     * without duplicating any already-recorded entries.
     */
    suspend fun backfillGamificationFromExisting(nowMs: Long = System.currentTimeMillis()) {
        val course = getCourse()
        val existingCredits = dao.getCreditsOnce()
        val existingReviews = dao.getReviewEventsOnce()
        val creditsMap = existingCredits.associateBy { it.questionId }

        for (credit in existingCredits) {
            val dk = GamificationEngine.localDayKey(credit.completedAt)
            awardXpOnce(
                eventKey = GamificationEngine.questionKey(credit.questionId),
                source = "question",
                xp = GamificationEngine.XP_QUESTION_FIRST,
                nowMs = credit.completedAt,
                dayKey = dk
            )
        }
        for (lesson in course.lessons) {
            val exDone = lesson.exercises.all { it.id in creditsMap }
            val qzDone = lesson.quiz.all { it.id in creditsMap }
            if (exDone) {
                val ts = lesson.exercises.maxOfOrNull { creditsMap[it.id]?.completedAt ?: nowMs } ?: nowMs
                awardXpOnce(
                    GamificationEngine.practiceStageKey(lesson.id),
                    "practice",
                    GamificationEngine.XP_PRACTICE_STAGE,
                    ts
                )
            }
            if (qzDone) {
                val ts = lesson.quiz.maxOfOrNull { creditsMap[it.id]?.completedAt ?: nowMs } ?: nowMs
                awardXpOnce(
                    GamificationEngine.quizStageKey(lesson.id),
                    "quiz",
                    GamificationEngine.XP_QUIZ_STAGE,
                    ts
                )
            }
            if (exDone && qzDone) {
                val ts = (lesson.exercises + lesson.quiz).maxOfOrNull { creditsMap[it.id]?.completedAt ?: nowMs } ?: nowMs
                awardXpOnce(
                    GamificationEngine.lessonDoneKey(lesson.id),
                    "lesson",
                    GamificationEngine.XP_LESSON_COMPLETE,
                    ts
                )
            }
        }
        for (ev in existingReviews) {
            val dk = GamificationEngine.localDayKey(ev.reviewedAt)
            awardXpOnce(
                GamificationEngine.reviewCardDayKey(dk, ev.cardKey),
                "review",
                GamificationEngine.XP_REVIEW_CARD,
                ev.reviewedAt,
                dk
            )
        }
        syncAchievements(nowMs)
    }

    suspend fun recordAnswer(
        lessonId: String,
        questionId: String,
        correct: Boolean,
        dailyTarget: Int = 8,
        nowMs: Long = System.currentTimeMillis()
    ): MutationReward {
        dao.insertAttempt(
            AttemptLogEntity(
                questionId = questionId,
                lessonId = lessonId,
                correct = correct,
                timestamp = nowMs
            )
        )
        if (!correct) return MutationReward()

        var xpGained = 0
        var lessonJustDone = false
        var goalJustDone = false

        dao.upsertCredit(
            QuestionCreditEntity(
                questionId = questionId,
                lessonId = lessonId,
                completedAt = nowMs
            )
        )
        xpGained += awardXpOnce(
            GamificationEngine.questionKey(questionId),
            "question",
            GamificationEngine.XP_QUESTION_FIRST,
            nowMs
        )

        val course = getCourse()
        val lesson = course.lessons.firstOrNull { it.id == lessonId }
        val credits = dao.getCreditsOnce()
        val creditsById = credits.associateBy { it.questionId }

        if (lesson != null) {
            val exDone = lesson.exercises.all { it.id in creditsById }
            val qzDone = lesson.quiz.all { it.id in creditsById }
            if (exDone) {
                xpGained += awardXpOnce(
                    GamificationEngine.practiceStageKey(lesson.id),
                    "practice",
                    GamificationEngine.XP_PRACTICE_STAGE,
                    nowMs
                )
            }
            if (qzDone) {
                xpGained += awardXpOnce(
                    GamificationEngine.quizStageKey(lesson.id),
                    "quiz",
                    GamificationEngine.XP_QUIZ_STAGE,
                    nowMs
                )
            }
            if (exDone && qzDone) {
                val added = awardXpOnce(
                    GamificationEngine.lessonDoneKey(lesson.id),
                    "lesson",
                    GamificationEngine.XP_LESSON_COMPLETE,
                    nowMs
                )
                if (added > 0) {
                    xpGained += added
                    lessonJustDone = true
                }
            }
        }

        val goalXp = awardDailyGoalsXp(course.lessons, credits, dao.getReviewEventsOnce(), dailyTarget, nowMs)
        if (goalXp > 0) {
            xpGained += goalXp
            goalJustDone = true
        }
        val (newAchs, achXp) = syncAchievements(nowMs)
        xpGained += achXp

        return MutationReward(
            xpGained = xpGained,
            lessonJustCompleted = lessonJustDone,
            dailyGoalJustCompleted = goalJustDone,
            newlyUnlockedAchievements = newAchs
        )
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
        dailyTarget: Int = 8,
        nowMs: Long = System.currentTimeMillis()
    ): MutationReward {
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
        val dayKey = GamificationEngine.localDayKey(nowMs)
        var xpGained = awardXpOnce(
            GamificationEngine.reviewCardDayKey(dayKey, nextCard.cardKey),
            "review",
            GamificationEngine.XP_REVIEW_CARD,
            nowMs,
            dayKey
        )
        val goalXp = awardDailyGoalsXp(
            getCourse().lessons,
            dao.getCreditsOnce(),
            dao.getReviewEventsOnce(),
            dailyTarget,
            nowMs
        )
        val goalJustDone = goalXp > 0
        xpGained += goalXp
        val (newAchs, achXp) = syncAchievements(nowMs)
        xpGained += achXp
        return MutationReward(
            xpGained = xpGained,
            dailyGoalJustCompleted = goalJustDone,
            newlyUnlockedAchievements = newAchs
        )
    }

    suspend fun recordWritingKana(romaji: String, nowMs: Long = System.currentTimeMillis()): MutationReward {
        val xp = awardXpOnce(
            GamificationEngine.writingKanaKey(romaji),
            "writing",
            GamificationEngine.XP_WRITING_KANA,
            nowMs
        )
        val (newAchs, achXp) = syncAchievements(nowMs)
        return MutationReward(xpGained = xp + achXp, newlyUnlockedAchievements = newAchs)
    }

    suspend fun saveExamDraft(
        deadlineMs: Long,
        currentIndex: Int,
        answers: List<Int>,
        submitted: Boolean
    ) {
        dao.upsertExamDraft(
            ExamDraftEntity(
                id = 1,
                deadlineMs = deadlineMs,
                currentIndex = currentIndex,
                answersCsv = answers.joinToString(","),
                submitted = submitted
            )
        )
    }

    suspend fun recordExamCompletion(
        score: Int,
        total: Int,
        sectionSummary: String,
        nowMs: Long = System.currentTimeMillis()
    ): MutationReward {
        dao.insertExamHistory(
            ExamHistoryEntity(
                score = score,
                total = total,
                completedAt = nowMs,
                sectionSummary = sectionSummary
            )
        )
        val dayKey = GamificationEngine.localDayKey(nowMs)
        var xp = awardXpOnce(
            GamificationEngine.examDayKey(dayKey),
            "exam",
            GamificationEngine.XP_EXAM_COMPLETE,
            nowMs,
            dayKey
        )
        val (newAchs, achXp) = syncAchievements(nowMs)
        xp += achXp
        return MutationReward(xpGained = xp, newlyUnlockedAchievements = newAchs)
    }

    suspend fun clearExamDraft() {
        dao.clearExamDraft()
    }

    suspend fun resetAllProgress() {
        dao.clearCredits()
        dao.clearAttempts()
        dao.clearBookmarks()
        dao.clearSrsCards()
        dao.clearReviewEvents()
        dao.clearXpLedger()
        dao.clearAchievements()
        dao.clearExamDraft()
        dao.clearExamHistory()
    }

    private suspend fun awardDailyGoalsXp(
        lessons: List<Lesson>,
        credits: List<QuestionCreditEntity>,
        reviewEvents: List<ReviewEventEntity>,
        dailyTarget: Int,
        nowMs: Long
    ): Int {
        val dayKey = GamificationEngine.localDayKey(nowMs)
        val (flags, _) = ProgressCalculator.dailyGoals(lessons, credits, reviewEvents, dailyTarget, dayKey)
        var gained = 0
        flags.forEachIndexed { idx, met ->
            if (met) {
                gained += awardXpOnce(
                    GamificationEngine.dailyGoalKey(dayKey, idx),
                    "daily_goal",
                    GamificationEngine.XP_DAILY_GOAL,
                    nowMs,
                    dayKey
                )
            }
        }
        return gained
    }

    private suspend fun syncAchievements(nowMs: Long): Pair<List<KokoroAchievement>, Int> {
        val course = getCourse()
        val credits = dao.getCreditsOnce().associateBy { it.questionId }
        val cards = dao.getSrsCardsOnce()
        val reviews = dao.getReviewEventsOnce()
        val exams = dao.getExamHistoryOnce()
        val streak = GamificationEngine.computeStreak(
            attempts = emptyList(),
            reviewEvents = reviews,
            xpLedger = emptyList(),
            nowMs = nowMs
        )
        // Also incorporate credit timestamps into streak for achievement checks
        val creditAttempts = credits.values.map {
            AttemptLogEntity(questionId = it.questionId, lessonId = it.lessonId, correct = true, timestamp = it.completedAt)
        }
        val fullStreak = GamificationEngine.computeStreak(
            attempts = creditAttempts,
            reviewEvents = reviews,
            xpLedger = emptyList(),
            nowMs = nowMs
        )
        val bestStreakStats = if (fullStreak.bestStreak >= streak.bestStreak) fullStreak else streak
        val earned = GamificationEngine.evaluateAchievements(
            lessons = course.lessons,
            creditsByQuestionId = credits,
            srsCards = cards,
            reviewEvents = reviews,
            examHistory = exams,
            streak = bestStreakStats
        )
        val newlyUnlocked = mutableListOf<KokoroAchievement>()
        var bonusXp = 0
        for (ach in earned) {
            val rowId = dao.insertAchievementIfAbsent(
                UnlockedAchievementEntity(achievementId = ach.id, unlockedAt = nowMs)
            )
            if (rowId != -1L) {
                newlyUnlocked.add(ach)
                bonusXp += awardXpOnce(
                    GamificationEngine.achievementBonusKey(ach.id),
                    "achievement",
                    ach.xpBonus,
                    nowMs
                )
            }
        }
        return newlyUnlocked to bonusXp
    }

    private suspend fun awardXpOnce(
        eventKey: String,
        source: String,
        xp: Int,
        nowMs: Long,
        dayKey: String = GamificationEngine.localDayKey(nowMs)
    ): Int {
        val inserted = dao.insertXpIfAbsent(
            XpLedgerEntity(
                eventKey = eventKey,
                source = source,
                xp = xp,
                earnedAt = nowMs,
                dayKey = dayKey
            )
        )
        return if (inserted != -1L) xp else 0
    }
}

class KokoroAppContainer(context: Context) {
    private val appContext = context.applicationContext
    val database: KokoroDatabase = KokoroDatabase.getInstance(appContext)
    val courseRepository: CourseRepository = CourseRepository(appContext)
    val prefsRepository: PrefsRepository = PrefsRepository(appContext)
    val audioPlayer: RinAudioPlayer = RinAudioPlayer(appContext)
    val repository: KokoroRepository = KokoroRepository(
        courseRepository = courseRepository,
        dao = database.kokoroDao(),
        prefsRepository = prefsRepository
    )
}
