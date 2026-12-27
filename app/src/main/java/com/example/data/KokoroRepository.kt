package com.example.data

import android.content.Context
import com.example.domain.DifficultWordsEngine
import com.example.domain.GamificationEngine
import com.example.domain.KokoroAchievement
import com.example.domain.KokoroBackupPayload
import com.example.domain.ProgressCalculator
import com.example.domain.SrsScheduler
import kotlinx.coroutines.flow.Flow
import java.util.UUID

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
    val wordTelemetry: Flow<List<WordTelemetryEntity>> = dao.observeWordTelemetry()
    val grammarMastery: Flow<List<GrammarMasteryEntity>> = dao.observeGrammarMastery()
    val personalDecks: Flow<List<PersonalDeckEntity>> = dao.observePersonalDecks()
    val personalWords: Flow<List<PersonalWordEntity>> = dao.observePersonalWords()
    val userNotes: Flow<List<UserNoteEntity>> = dao.observeUserNotes()

    suspend fun updatePrefs(transform: (UserPrefs) -> UserPrefs) {
        prefsRepository.update(transform)
    }

    /**
     * Backfills deduplicated XP & achievements for users upgrading from KOKORO 4.5/4.6 to 4.7
     * without duplicating any already-recorded entries or triggering false today-goal toasts.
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

        val (goalXp, allGoalsJustDone) = awardDailyGoalsXp(
            course.lessons,
            credits,
            dao.getReviewEventsOnce(),
            dailyTarget,
            nowMs
        )
        xpGained += goalXp
        val (newAchs, achXp) = syncAchievements(nowMs)
        xpGained += achXp

        return MutationReward(
            xpGained = xpGained,
            lessonJustCompleted = lessonJustDone,
            dailyGoalJustCompleted = allGoalsJustDone,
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
        responseMs: Long = 2_500L,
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
        // Update difficult-words telemetry
        val prevTelemetry = dao.getWordTelemetryOnce(wordId)
        val nextTelemetry = DifficultWordsEngine.updateTelemetry(
            existing = prevTelemetry,
            wordId = wordId,
            wasWrong = score == 1,
            againOrHard = score <= 2,
            responseMs = responseMs,
            nowMs = nowMs
        )
        dao.upsertWordTelemetry(nextTelemetry)

        val dayKey = GamificationEngine.localDayKey(nowMs)
        var xpGained = awardXpOnce(
            GamificationEngine.reviewCardDayKey(dayKey, nextCard.cardKey),
            "review",
            GamificationEngine.XP_REVIEW_CARD,
            nowMs,
            dayKey
        )
        val (goalXp, allGoalsJustDone) = awardDailyGoalsXp(
            getCourse().lessons,
            dao.getCreditsOnce(),
            dao.getReviewEventsOnce(),
            dailyTarget,
            nowMs
        )
        xpGained += goalXp
        val (newAchs, achXp) = syncAchievements(nowMs)
        xpGained += achXp
        return MutationReward(
            xpGained = xpGained,
            dailyGoalJustCompleted = allGoalsJustDone,
            newlyUnlockedAchievements = newAchs
        )
    }

    suspend fun recordWordDrillResult(
        wordId: String,
        correct: Boolean,
        responseMs: Long = 2_500L,
        nowMs: Long = System.currentTimeMillis()
    ) {
        val prev = dao.getWordTelemetryOnce(wordId)
        val next = DifficultWordsEngine.updateTelemetry(
            existing = prev,
            wordId = wordId,
            wasWrong = !correct,
            againOrHard = !correct,
            responseMs = responseMs,
            nowMs = nowMs
        )
        dao.upsertWordTelemetry(next)
    }

    suspend fun toggleGrammarFavorite(grammarId: String) {
        val prev = dao.getGrammarMasteryOnce(grammarId) ?: GrammarMasteryEntity(grammarId = grammarId)
        dao.upsertGrammarMastery(prev.copy(favorite = !prev.favorite))
    }

    suspend fun recordGrammarPractice(
        grammarId: String,
        correct: Boolean,
        nowMs: Long = System.currentTimeMillis()
    ): MutationReward {
        val prev = dao.getGrammarMasteryOnce(grammarId) ?: GrammarMasteryEntity(grammarId = grammarId)
        val nextAttempts = prev.attempts + 1
        val nextCorrect = prev.correctCount + if (correct) 1 else 0
        val nextMastered = prev.mastered || nextCorrect >= 2
        dao.upsertGrammarMastery(
            prev.copy(
                attempts = nextAttempts,
                correctCount = nextCorrect,
                mastered = nextMastered,
                lastPracticedAt = nowMs
            )
        )
        var xp = 0
        if (correct && nextMastered) {
            xp += awardXpOnce(
                GamificationEngine.grammarMasteredKey(grammarId),
                "grammar",
                GamificationEngine.XP_GRAMMAR_DRILL,
                nowMs
            )
        }
        val (newAchs, achXp) = syncAchievements(nowMs)
        return MutationReward(xpGained = xp + achXp, newlyUnlockedAchievements = newAchs)
    }

    suspend fun createPersonalDeck(name: String, description: String = ""): PersonalDeckEntity {
        val deck = PersonalDeckEntity(
            id = "deck_${UUID.randomUUID().toString().take(10)}",
            name = name.trim(),
            description = description.trim(),
            createdAt = System.currentTimeMillis()
        )
        dao.upsertPersonalDeck(deck)
        return deck
    }

    suspend fun deletePersonalDeck(deckId: String) {
        dao.deletePersonalWordsByDeck(deckId)
        dao.deletePersonalDeck(deckId)
    }

    suspend fun addPersonalWord(
        deckId: String,
        kanji: String,
        kana: String,
        romaji: String,
        meaningRu: String,
        meaningUz: String,
        meaningEn: String,
        note: String = ""
    ) {
        val entity = PersonalWordEntity(
            id = "pw_${UUID.randomUUID().toString().take(12)}",
            deckId = deckId,
            kanji = kanji.trim(),
            kana = kana.trim().ifBlank { kanji.trim() },
            romaji = romaji.trim(),
            meaningRu = meaningRu.trim(),
            meaningUz = meaningUz.trim().ifBlank { meaningRu.trim() },
            meaningEn = meaningEn.trim().ifBlank { meaningRu.trim() },
            note = note.trim(),
            createdAt = System.currentTimeMillis()
        )
        dao.upsertPersonalWord(entity)
    }

    suspend fun importPersonalWords(words: List<PersonalWordEntity>) {
        words.forEach { dao.upsertPersonalWord(it) }
    }

    suspend fun deletePersonalWord(wordId: String) {
        dao.deletePersonalWord(wordId)
    }

    suspend fun saveUserNote(targetKey: String, note: String) {
        val trimmed = note.trim()
        if (trimmed.isEmpty()) {
            dao.deleteUserNote(targetKey)
        } else {
            dao.upsertUserNote(
                UserNoteEntity(
                    targetKey = targetKey,
                    note = trimmed,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun exportBackupPayload(nowMs: Long = System.currentTimeMillis()): KokoroBackupPayload {
        return KokoroBackupPayload(
            formatVersion = 1,
            exportedAt = nowMs,
            credits = dao.getCreditsOnce(),
            bookmarks = dao.getBookmarksOnce(),
            srsCards = dao.getSrsCardsOnce(),
            xpLedger = dao.getXpLedgerOnce(),
            unlockedAchievements = dao.getAchievementsOnce(),
            examHistory = dao.getExamHistoryOnce(),
            wordTelemetry = dao.getAllWordTelemetryOnce(),
            grammarMastery = dao.getAllGrammarMasteryOnce(),
            personalDecks = dao.getPersonalDecksOnce(),
            personalWords = dao.getPersonalWordsOnce(),
            userNotes = dao.getUserNotesOnce()
        )
    }

    suspend fun restoreBackupPayload(payload: KokoroBackupPayload) {
        resetAllProgress()
        payload.credits.forEach { dao.upsertCredit(it) }
        payload.bookmarks.forEach { dao.insertBookmark(it) }
        payload.srsCards.forEach { dao.upsertSrsCard(it) }
        payload.xpLedger.forEach { dao.upsertXp(it) }
        payload.unlockedAchievements.forEach { dao.insertAchievementIfAbsent(it) }
        payload.examHistory.forEach { dao.insertExamHistory(it.copy(id = 0)) }
        payload.wordTelemetry.forEach { dao.upsertWordTelemetry(it) }
        payload.grammarMastery.forEach { dao.upsertGrammarMastery(it) }
        payload.personalDecks.forEach { dao.upsertPersonalDeck(it) }
        payload.personalWords.forEach { dao.upsertPersonalWord(it) }
        payload.userNotes.forEach { dao.upsertUserNote(it) }
    }

    suspend fun recordWritingKana(key: String, nowMs: Long = System.currentTimeMillis()): MutationReward {
        val xp = awardXpOnce(
            GamificationEngine.writingKanaKey(key),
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
        saveExamDraftRaw(deadlineMs, currentIndex, answers.joinToString(","), submitted)
    }

    suspend fun saveExamDraftRaw(
        deadlineMs: Long,
        currentIndex: Int,
        answersCsv: String,
        submitted: Boolean
    ) {
        dao.upsertExamDraft(
            ExamDraftEntity(
                id = 1,
                deadlineMs = deadlineMs,
                currentIndex = currentIndex,
                answersCsv = answersCsv,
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
        dao.clearWordTelemetry()
        dao.clearGrammarMastery()
        dao.clearPersonalDecks()
        dao.clearPersonalWords()
        dao.clearUserNotes()
    }

    /**
     * Awards XP for newly completed individual daily goals, and returns `allGoalsJustCompleted = true`
     * ONLY when all 4 daily goals are satisfied and at least one goal was newly earned on this action.
     * Fixes the 4.6 bug where finishing 1 of 4 goals fired "All today's goals completed!".
     */
    private suspend fun awardDailyGoalsXp(
        lessons: List<Lesson>,
        credits: List<QuestionCreditEntity>,
        reviewEvents: List<ReviewEventEntity>,
        dailyTarget: Int,
        nowMs: Long
    ): Pair<Int, Boolean> {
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
        val allMet = flags.isNotEmpty() && flags.all { it }
        val allGoalsJustCompleted = allMet && gained > 0
        return gained to allGoalsJustCompleted
    }

    private suspend fun syncAchievements(nowMs: Long): Pair<List<KokoroAchievement>, Int> {
        val course = getCourse()
        val credits = dao.getCreditsOnce().associateBy { it.questionId }
        val attempts = dao.getAttemptsOnce()
        val cards = dao.getSrsCardsOnce()
        val reviews = dao.getReviewEventsOnce()
        val xpEntries = dao.getXpLedgerOnce()
        val exams = dao.getExamHistoryOnce()
        val masteredGrammar = dao.getAllGrammarMasteryOnce().count { it.mastered }

        val fullStreak = GamificationEngine.computeStreak(
            attempts = attempts,
            reviewEvents = reviews,
            xpLedger = xpEntries,
            nowMs = nowMs
        )
        val earned = GamificationEngine.evaluateAchievements(
            lessons = course.lessons,
            creditsByQuestionId = credits,
            srsCards = cards,
            reviewEvents = reviews,
            examHistory = exams,
            streak = fullStreak,
            masteredGrammarCount = masteredGrammar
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
