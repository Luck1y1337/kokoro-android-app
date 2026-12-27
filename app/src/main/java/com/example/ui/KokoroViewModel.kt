package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AttemptLogEntity
import com.example.data.AudioPlaybackState
import com.example.data.CompanionCharm
import com.example.data.CompanionChoice
import com.example.data.CourseData
import com.example.data.ExamCatalog
import com.example.data.ExamHistoryEntity
import com.example.data.GrammarMasteryEntity
import com.example.data.KokoroRepository
import com.example.data.Lesson
import com.example.data.MutationReward
import com.example.data.PersonalDeckEntity
import com.example.data.PersonalWordEntity
import com.example.data.QuestionCreditEntity
import com.example.data.ReviewEventEntity
import com.example.data.ReviewMode
import com.example.data.RinAudioPlayer
import com.example.data.SrsCardEntity
import com.example.data.StudyReminderScheduler
import com.example.data.UnlockedAchievementEntity
import com.example.data.UserNoteEntity
import com.example.data.UserPrefs
import com.example.data.VocabWord
import com.example.data.WordTelemetryEntity
import com.example.data.XpLedgerEntity
import com.example.domain.CollectionsSerializer
import com.example.domain.CompanionDialogueEngine
import com.example.domain.CompanionTrigger
import com.example.domain.DayAtmosphere
import com.example.domain.DifficultWordsEngine
import com.example.domain.GamificationEngine
import com.example.domain.KokoroAchievement
import com.example.domain.LessonStats
import com.example.domain.LevelInfo
import com.example.domain.ProgressCalculator
import com.example.domain.ReviewAnalytics
import com.example.domain.ReviewAnalyticsSnapshot
import com.example.domain.SrsScheduler
import com.example.domain.StreakStats
import com.example.i18n.KokoroLocale
import com.example.i18n.KokoroStrings
import com.example.ui.components.ChibiMood
import com.example.ui.theme.KokoroAccent
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExamAttemptState(
    val setId: String = "mock-1",
    val deadlineMs: Long,
    val index: Int = 0,
    val answers: List<Int> = List(ExamCatalog.questions.size) { -1 },
    val submitted: Boolean = false,
    val restoredFromDisk: Boolean = false
)

data class CompanionInteractionState(
    val trigger: CompanionTrigger = CompanionTrigger.TIME_OF_DAY,
    val seed: Int = 0,
    val lastVariantIndex: Int = -1,
    val mood: ChibiMood = ChibiMood.HAPPY,
    val rewardXpBanner: Int? = null,
    val rewardAchievement: KokoroAchievement? = null
)

data class KokoroUiState(
    val course: CourseData,
    val prefs: UserPrefs = UserPrefs(),
    val creditsByQuestionId: Map<String, QuestionCreditEntity> = emptyMap(),
    val creditsList: List<QuestionCreditEntity> = emptyList(),
    val attempts: List<AttemptLogEntity> = emptyList(),
    val bookmarkedWordIds: Set<String> = emptySet(),
    val srsCardsByKey: Map<String, SrsCardEntity> = emptyMap(),
    val reviewEvents: List<ReviewEventEntity> = emptyList(),
    val xpLedger: List<XpLedgerEntity> = emptyList(),
    val unlockedAchievements: List<UnlockedAchievementEntity> = emptyList(),
    val examHistory: List<ExamHistoryEntity> = emptyList(),
    val wordTelemetryByWordId: Map<String, WordTelemetryEntity> = emptyMap(),
    val grammarMasteryById: Map<String, GrammarMasteryEntity> = emptyMap(),
    val personalDecks: List<PersonalDeckEntity> = emptyList(),
    val personalWords: List<PersonalWordEntity> = emptyList(),
    val userNotesByKey: Map<String, UserNoteEntity> = emptyMap(),
    val atmosphere: DayAtmosphere = DayAtmosphere.current(),
    val companionState: CompanionInteractionState = CompanionInteractionState(),
    val isLoaded: Boolean = false
) {
    val lessons: List<Lesson> get() = course.lessons
    val allWords: List<VocabWord> get() = lessons.flatMap { it.vocabulary }
    val currentLesson: Lesson
        get() = lessons.firstOrNull { it.slug == prefs.currentLessonSlug } ?: lessons.first()

    val reviewedWordIds: Set<String>
        get() = srsCardsByKey.values.map { it.wordId }.toSet()

    val hasAnyProgress: Boolean
        get() = creditsByQuestionId.isNotEmpty() || reviewEvents.isNotEmpty() || xpLedger.isNotEmpty()

    val totalXp: Int
        get() = xpLedger.sumOf { it.xp }

    val levelInfo: LevelInfo
        get() = GamificationEngine.levelForXp(totalXp)

    val streak: StreakStats
        get() = GamificationEngine.computeStreak(attempts, reviewEvents, xpLedger)

    val unlockedAchievementIds: Set<String>
        get() = unlockedAchievements.map { it.achievementId }.toSet()

    val completedWritingKana: Set<String>
        get() = xpLedger.asSequence()
            .map { it.eventKey }
            .filter { it.startsWith("writing:") }
            .map { it.removePrefix("writing:") }
            .toSet()

    val masteredGrammarCount: Int
        get() = grammarMasteryById.values.count { it.mastered }

    val difficultWords: List<Pair<VocabWord, Double>>
        get() = DifficultWordsEngine.difficultWords(
            allWords = allWords,
            telemetryByWordId = wordTelemetryByWordId,
            srsCards = srsCardsByKey.values,
            reviewEvents = reviewEvents
        )

    val reviewAnalytics: ReviewAnalyticsSnapshot
        get() = ReviewAnalytics.compute(
            cards = srsCardsByKey.values,
            events = reviewEvents
        )

    val companionBubbleText: String
        get() = CompanionDialogueEngine.pick(
            companion = prefs.friend,
            trigger = companionState.trigger,
            locale = prefs.locale,
            seed = companionState.seed,
            atmosphere = atmosphere,
            lastIndex = companionState.lastVariantIndex
        ).text

    fun statsFor(lesson: Lesson): LessonStats =
        ProgressCalculator.lessonStats(lesson, creditsByQuestionId, reviewedWordIds)

    val completedLessonsCount: Int
        get() = lessons.count { statsFor(it).done }

    fun t(key: String): String = KokoroStrings.get(key, prefs.locale)
}

class KokoroViewModel(
    private val repository: KokoroRepository,
    private val audioPlayer: RinAudioPlayer? = null
) : ViewModel() {

    private val course: CourseData = repository.getCourse()
    private val _atmosphere = MutableStateFlow(DayAtmosphere.current())
    private val _companionState = MutableStateFlow(CompanionInteractionState())

    private val baseFlow = combine(
        repository.prefs,
        repository.credits,
        repository.attempts
    ) { prefs, credits, attempts ->
        Triple(prefs, credits, attempts)
    }

    private val studyFlow = combine(
        repository.bookmarks,
        repository.srsCards,
        repository.reviewEvents
    ) { bookmarks, cards, events ->
        Triple(bookmarks, cards, events)
    }

    private val gamificationFlow = combine(
        repository.xpLedger,
        repository.unlockedAchievements,
        repository.examHistory
    ) { xp, achs, exams ->
        Triple(xp, achs, exams)
    }

    private val knowledgeFlow = combine(
        repository.wordTelemetry,
        repository.grammarMastery,
        repository.personalDecks,
        repository.personalWords,
        repository.userNotes
    ) { telemetry, grammar, decks, words, notes ->
        KnowledgeSlice(telemetry, grammar, decks, words, notes)
    }

    private val liveFlow = combine(_atmosphere, _companionState) { atmo, comp ->
        atmo to comp
    }

    val uiState: StateFlow<KokoroUiState> = combine(
        baseFlow,
        studyFlow,
        gamificationFlow,
        knowledgeFlow,
        liveFlow
    ) { base, study, gami, know, live ->
        val (prefs, credits, attempts) = base
        val (bookmarks, cards, events) = study
        val (xp, achs, exams) = gami
        val (atmo, comp) = live
        KokoroUiState(
            course = course,
            prefs = prefs,
            creditsByQuestionId = credits.associateBy { it.questionId },
            creditsList = credits,
            attempts = attempts,
            bookmarkedWordIds = bookmarks.map { it.wordId }.toSet(),
            srsCardsByKey = cards.associateBy { it.cardKey },
            reviewEvents = events,
            xpLedger = xp,
            unlockedAchievements = achs,
            examHistory = exams,
            wordTelemetryByWordId = know.telemetry.associateBy { it.wordId },
            grammarMasteryById = know.grammar.associateBy { it.grammarId },
            personalDecks = know.decks,
            personalWords = know.words,
            userNotesByKey = know.notes.associateBy { it.targetKey },
            atmosphere = atmo,
            companionState = comp,
            isLoaded = true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = KokoroUiState(course = course)
    )

    val audioState: StateFlow<AudioPlaybackState> =
        audioPlayer?.state ?: MutableStateFlow(AudioPlaybackState()).asStateFlow()

    private val _examAttempt = MutableStateFlow<ExamAttemptState?>(null)
    val examAttempt: StateFlow<ExamAttemptState?> = _examAttempt.asStateFlow()

    private var tapCounter = 0
    private var consecutiveWrongCount = 0
    private var toastJob: Job? = null

    private data class KnowledgeSlice(
        val telemetry: List<WordTelemetryEntity>,
        val grammar: List<GrammarMasteryEntity>,
        val decks: List<PersonalDeckEntity>,
        val words: List<PersonalWordEntity>,
        val notes: List<UserNoteEntity>
    )

    init {
        viewModelScope.launch {
            repository.backfillGamificationFromExisting()
            val prefs = repository.prefs.first()
            val draft = repository.examDraft.first()
            if (draft != null && !draft.submitted && draft.deadlineMs > System.currentTimeMillis()) {
                val (setId, csvBody) = parseDraftCsv(draft.answersCsv)
                val examSet = ExamCatalog.setById(setId)
                val parsedAnswers = csvBody
                    .split(",")
                    .mapNotNull { it.trim().toIntOrNull() }
                    .let { list ->
                        if (list.size == examSet.questions.size) list
                        else List(examSet.questions.size) { i -> list.getOrElse(i) { -1 } }
                    }
                _examAttempt.value = ExamAttemptState(
                    setId = examSet.id,
                    deadlineMs = draft.deadlineMs,
                    index = draft.currentIndex.coerceIn(0, examSet.questions.size),
                    answers = parsedAnswers,
                    submitted = false,
                    restoredFromDisk = true
                )
            }
            val currentStreak = GamificationEngine.computeStreak(
                attempts = repository.attempts.first(),
                reviewEvents = repository.reviewEvents.first(),
                xpLedger = repository.xpLedger.first()
            )
            val initialTrigger = when {
                !prefs.hasLaunchedBefore -> CompanionTrigger.FIRST_LAUNCH
                (currentStreak.daysSinceLastActive ?: 0) >= 3 -> CompanionTrigger.COMEBACK_AFTER_BREAK
                else -> CompanionTrigger.RETURN_APP
            }
            triggerCompanion(initialTrigger, ChibiMood.HAPPY)
            if (!prefs.hasLaunchedBefore) {
                repository.updatePrefs { it.copy(hasLaunchedBefore = true) }
            }
        }
    }

    private fun encodeDraftCsv(setId: String, answers: List<Int>): String =
        if (setId == "mock-1") answers.joinToString(",")
        else "set:$setId|${answers.joinToString(",")}"

    private fun parseDraftCsv(raw: String): Pair<String, String> {
        if (raw.startsWith("set:") && raw.contains("|")) {
            val sep = raw.indexOf('|')
            val setId = raw.substring(4, sep).ifBlank { "mock-1" }
            val body = raw.substring(sep + 1)
            return setId to body
        }
        return "mock-1" to raw
    }

    fun refreshAtmosphere() {
        _atmosphere.value = DayAtmosphere.current()
    }

    fun onCompanionTap() {
        tapCounter++
        val nextMood = when (tapCounter % 3) {
            1 -> ChibiMood.SUPPORT
            2 -> ChibiMood.WIN
            else -> ChibiMood.HAPPY
        }
        triggerCompanion(CompanionTrigger.TAP_INTERACTION, nextMood)
    }

    fun triggerCompanion(trigger: CompanionTrigger, mood: ChibiMood = ChibiMood.HAPPY) {
        val state = uiState.value
        val picked = CompanionDialogueEngine.pick(
            companion = state.prefs.friend,
            trigger = trigger,
            locale = state.prefs.locale,
            seed = ++tapCounter,
            atmosphere = _atmosphere.value,
            lastIndex = _companionState.value.lastVariantIndex
        )
        _companionState.update {
            it.copy(
                trigger = trigger,
                seed = tapCounter,
                lastVariantIndex = picked.variantIndex,
                mood = mood
            )
        }
    }

    fun dismissRewardToast() {
        toastJob?.cancel()
        _companionState.update {
            it.copy(rewardXpBanner = null, rewardAchievement = null)
        }
    }

    private fun handleMutationReward(reward: MutationReward, fallbackTrigger: CompanionTrigger? = null) {
        when {
            reward.newlyUnlockedAchievements.isNotEmpty() -> {
                triggerCompanion(CompanionTrigger.ACHIEVEMENT_UNLOCKED, ChibiMood.WIN)
                showRewardBanner(reward.xpGained, reward.newlyUnlockedAchievements.first())
            }
            reward.lessonJustCompleted -> {
                triggerCompanion(CompanionTrigger.LESSON_COMPLETE, ChibiMood.WIN)
                showRewardBanner(reward.xpGained, null)
            }
            reward.dailyGoalJustCompleted -> {
                triggerCompanion(CompanionTrigger.DAILY_GOAL_COMPLETE, ChibiMood.WIN)
                showRewardBanner(reward.xpGained, null)
            }
            else -> {
                if (fallbackTrigger != null) {
                    triggerCompanion(fallbackTrigger, ChibiMood.SUPPORT)
                }
                if (reward.xpGained > 0) {
                    showRewardBanner(reward.xpGained, null)
                }
            }
        }
    }

    private fun showRewardBanner(xp: Int, achievement: KokoroAchievement?) {
        if (xp <= 0 && achievement == null) return
        toastJob?.cancel()
        _companionState.update {
            it.copy(
                rewardXpBanner = xp.takeIf { v -> v > 0 },
                rewardAchievement = achievement
            )
        }
        toastJob = viewModelScope.launch {
            delay(2_800L)
            _companionState.update {
                it.copy(rewardXpBanner = null, rewardAchievement = null)
            }
        }
    }

    fun selectLesson(slug: String) {
        viewModelScope.launch {
            repository.updatePrefs { it.copy(currentLessonSlug = slug) }
        }
    }

    fun recordAnswer(lessonId: String, questionId: String, correct: Boolean) {
        val dailyTarget = uiState.value.prefs.dailyTarget
        viewModelScope.launch {
            val reward = repository.recordAnswer(
                lessonId = lessonId,
                questionId = questionId,
                correct = correct,
                dailyTarget = dailyTarget
            )
            if (correct) {
                consecutiveWrongCount = 0
                handleMutationReward(reward, CompanionTrigger.ANSWER_CORRECT)
            } else {
                consecutiveWrongCount++
                val trig = if (consecutiveWrongCount >= 2) {
                    CompanionTrigger.ANSWER_WRONG_STREAK
                } else {
                    CompanionTrigger.ANSWER_WRONG
                }
                triggerCompanion(trig, ChibiMood.THINK)
            }
        }
    }

    fun toggleBookmark(wordId: String) {
        val current = uiState.value.bookmarkedWordIds.contains(wordId)
        viewModelScope.launch {
            repository.toggleBookmark(wordId = wordId, currentlyBookmarked = current)
        }
    }

    fun commitReview(
        wordId: String,
        score: Int,
        responseMs: Long = 3_000L,
        nowMs: Long = System.currentTimeMillis()
    ) {
        val state = uiState.value
        val reverse = state.prefs.reviewReverse
        val key = SrsScheduler.cardKey(wordId, reverse)
        val existing = state.srsCardsByKey[key]
        viewModelScope.launch {
            val reward = repository.commitReview(
                existing = existing,
                wordId = wordId,
                reverse = reverse,
                score = score,
                dailyTarget = state.prefs.dailyTarget,
                responseMs = responseMs,
                nowMs = nowMs
            )
            val trigger = if (score <= 2) CompanionTrigger.HARD_WORD_REVIEW else CompanionTrigger.ANSWER_CORRECT
            handleMutationReward(reward, trigger)
        }
    }

    fun recordWordDrillResult(wordId: String, correct: Boolean, responseMs: Long = 2_500L) {
        viewModelScope.launch {
            repository.recordWordDrillResult(wordId = wordId, correct = correct, responseMs = responseMs)
            if (correct) {
                consecutiveWrongCount = 0
                triggerCompanion(CompanionTrigger.ANSWER_CORRECT, ChibiMood.SUPPORT)
            } else {
                consecutiveWrongCount++
                val trig = if (consecutiveWrongCount >= 2) {
                    CompanionTrigger.ANSWER_WRONG_STREAK
                } else {
                    CompanionTrigger.ANSWER_WRONG
                }
                triggerCompanion(trig, ChibiMood.THINK)
            }
        }
    }

    fun toggleGrammarFavorite(grammarId: String) {
        viewModelScope.launch { repository.toggleGrammarFavorite(grammarId) }
    }

    fun recordGrammarPractice(grammarId: String, correct: Boolean) {
        viewModelScope.launch {
            val reward = repository.recordGrammarPractice(grammarId, correct)
            if (correct) {
                consecutiveWrongCount = 0
                handleMutationReward(reward, CompanionTrigger.GRAMMAR_MASTERED)
            } else {
                consecutiveWrongCount++
                val trig = if (consecutiveWrongCount >= 2) {
                    CompanionTrigger.ANSWER_WRONG_STREAK
                } else {
                    CompanionTrigger.ANSWER_WRONG
                }
                triggerCompanion(trig, ChibiMood.THINK)
            }
        }
    }

    fun createPersonalDeck(name: String, description: String = "") {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createPersonalDeck(name, description)
            triggerCompanion(CompanionTrigger.COLLECTION_SAVED, ChibiMood.HAPPY)
        }
    }

    fun deletePersonalDeck(deckId: String) {
        viewModelScope.launch { repository.deletePersonalDeck(deckId) }
    }

    fun addPersonalWord(
        deckId: String,
        kanji: String,
        kana: String,
        romaji: String,
        meaningRu: String,
        meaningUz: String,
        meaningEn: String,
        note: String = ""
    ) {
        if (kanji.isBlank() && kana.isBlank()) return
        viewModelScope.launch {
            repository.addPersonalWord(deckId, kanji, kana, romaji, meaningRu, meaningUz, meaningEn, note)
            triggerCompanion(CompanionTrigger.COLLECTION_SAVED, ChibiMood.HAPPY)
        }
    }

    fun deletePersonalWord(wordId: String) {
        viewModelScope.launch { repository.deletePersonalWord(wordId) }
    }

    fun saveUserNote(targetKey: String, note: String) {
        viewModelScope.launch {
            repository.saveUserNote(targetKey, note)
            if (note.isNotBlank()) {
                triggerCompanion(CompanionTrigger.COLLECTION_SAVED, ChibiMood.SUPPORT)
            }
        }
    }

    fun importCsvIntoDeck(
        deckId: String,
        csvText: String,
        onComplete: (Result<Int>) -> Unit
    ) {
        viewModelScope.launch {
            val parsed = CollectionsSerializer.importWordsFromCsv(csvText, deckId)
            parsed.onSuccess { list ->
                repository.importPersonalWords(list)
                triggerCompanion(CompanionTrigger.COLLECTION_SAVED, ChibiMood.WIN)
                onComplete(Result.success(list.size))
            }.onFailure { err ->
                onComplete(Result.failure(err))
            }
        }
    }

    fun exportDeckCsv(deckId: String?): String {
        val words = uiState.value.personalWords.let { all ->
            if (deckId == null) all else all.filter { it.deckId == deckId }
        }
        return CollectionsSerializer.exportWordsToCsv(words)
    }

    fun buildBackupJson(onReady: (String) -> Unit) {
        viewModelScope.launch {
            val payload = repository.exportBackupPayload()
            onReady(CollectionsSerializer.exportBackupJson(payload))
        }
    }

    fun restoreBackupJson(jsonText: String, onComplete: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val parsed = CollectionsSerializer.parseBackupJson(jsonText)
            parsed.onSuccess { payload ->
                repository.restoreBackupPayload(payload)
                _examAttempt.value = null
                triggerCompanion(CompanionTrigger.COLLECTION_SAVED, ChibiMood.WIN)
                onComplete(Result.success(Unit))
            }.onFailure { err ->
                onComplete(Result.failure(err))
            }
        }
    }

    fun recordWritingKana(key: String) {
        viewModelScope.launch {
            val reward = repository.recordWritingKana(key)
            handleMutationReward(reward, CompanionTrigger.ANSWER_CORRECT)
        }
    }

    // Offline Rin audio controls
    fun toggleAudio(key: String) {
        audioPlayer?.togglePlay(key)
    }

    fun replayAudio(key: String) {
        audioPlayer?.replay(key)
    }

    fun setAudioSpeed(speed: Float) {
        audioPlayer?.setSpeed(speed)
    }

    fun stopAudio() {
        audioPlayer?.stop()
    }

    fun setLocale(locale: KokoroLocale) {
        viewModelScope.launch { repository.updatePrefs { it.copy(locale = locale) } }
    }

    fun toggleDark() {
        viewModelScope.launch { repository.updatePrefs { it.copy(dark = !it.dark) } }
    }

    fun setAccent(accent: KokoroAccent) {
        viewModelScope.launch { repository.updatePrefs { it.copy(accent = accent) } }
    }

    fun setFriend(friend: CompanionChoice) {
        viewModelScope.launch {
            repository.updatePrefs { it.copy(friend = friend) }
            if (friend != CompanionChoice.HIDE) {
                triggerCompanion(CompanionTrigger.TAP_INTERACTION, ChibiMood.HAPPY)
            }
        }
    }

    fun setCharm(charm: CompanionCharm) {
        viewModelScope.launch { repository.updatePrefs { it.copy(charm = charm) } }
    }

    fun toggleFurigana() {
        viewModelScope.launch { repository.updatePrefs { it.copy(showFurigana = !it.showFurigana) } }
    }

    fun toggleRomaji() {
        viewModelScope.launch { repository.updatePrefs { it.copy(showRomaji = !it.showRomaji) } }
    }

    fun toggleKanaOnly() {
        viewModelScope.launch { repository.updatePrefs { it.copy(kanaOnly = !it.kanaOnly) } }
    }

    fun toggleReduceMotion() {
        viewModelScope.launch { repository.updatePrefs { it.copy(reduceMotion = !it.reduceMotion) } }
    }

    fun setDailyTarget(value: Int) {
        viewModelScope.launch { repository.updatePrefs { it.copy(dailyTarget = value.coerceIn(1, 50)) } }
    }

    fun setDailyNewLimit(value: Int) {
        viewModelScope.launch { repository.updatePrefs { it.copy(dailyNewLimit = value.coerceIn(1, 50)) } }
    }

    fun setDailyReviewLimit(value: Int) {
        viewModelScope.launch { repository.updatePrefs { it.copy(dailyReviewLimit = value.coerceIn(5, 150)) } }
    }

    fun setStudyBatchSize(value: Int) {
        viewModelScope.launch { repository.updatePrefs { it.copy(studyBatchSize = value.coerceIn(5, 10)) } }
    }

    fun setReviewReverse(reverse: Boolean) {
        viewModelScope.launch { repository.updatePrefs { it.copy(reviewReverse = reverse) } }
    }

    fun setReviewMode(mode: ReviewMode) {
        viewModelScope.launch { repository.updatePrefs { it.copy(reviewMode = mode) } }
    }

    fun updateStudyReminder(context: Context, enabled: Boolean, hour: Int, minute: Int) {
        val safeHour = hour.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)
        val locale = uiState.value.prefs.locale
        viewModelScope.launch {
            repository.updatePrefs {
                it.copy(
                    reminderEnabled = enabled,
                    reminderHour = safeHour,
                    reminderMinute = safeMinute
                )
            }
            if (enabled) {
                StudyReminderScheduler.scheduleDaily(context, safeHour, safeMinute, locale)
            } else {
                StudyReminderScheduler.cancel(context)
            }
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            audioPlayer?.stop()
            _examAttempt.value = null
            repository.resetAllProgress()
            repository.updatePrefs { it.copy(charm = CompanionCharm.PLAIN) }
        }
    }

    // JLPT N5 Practice Center session state (Room-persisted draft)
    fun startExam(setId: String = "mock-1", nowMs: Long = System.currentTimeMillis()) {
        audioPlayer?.stop()
        val examSet = ExamCatalog.setById(setId)
        val fresh = ExamAttemptState(
            setId = examSet.id,
            deadlineMs = nowMs + examSet.durationMs,
            index = 0,
            answers = List(examSet.questions.size) { -1 },
            submitted = false,
            restoredFromDisk = false
        )
        _examAttempt.value = fresh
        viewModelScope.launch {
            repository.saveExamDraft(
                fresh.deadlineMs,
                fresh.index,
                fresh.answers,
                false
            )
            // Also encode non-default setId cleanly in answersCsv when needed
            if (fresh.setId != "mock-1") {
                repository.saveExamDraftRaw(
                    fresh.deadlineMs,
                    fresh.index,
                    encodeDraftCsv(fresh.setId, fresh.answers),
                    false
                )
            }
        }
    }

    fun exitExam() {
        audioPlayer?.stop()
        _examAttempt.value = null
        viewModelScope.launch { repository.clearExamDraft() }
    }

    fun answerExamQuestion(questionIndex: Int, choiceIndex: Int, nowMs: Long = System.currentTimeMillis()) {
        var updated: ExamAttemptState? = null
        _examAttempt.update { current ->
            if (current == null || current.submitted || nowMs >= current.deadlineMs) current
            else current.copy(
                answers = current.answers.mapIndexed { i, old -> if (i == questionIndex) choiceIndex else old },
                restoredFromDisk = false
            ).also { updated = it }
        }
        updated?.let { st ->
            viewModelScope.launch {
                repository.saveExamDraftRaw(
                    st.deadlineMs,
                    st.index,
                    encodeDraftCsv(st.setId, st.answers),
                    false
                )
            }
        }
    }

    fun setExamIndex(newIndex: Int, nowMs: Long = System.currentTimeMillis()) {
        audioPlayer?.stop()
        var updated: ExamAttemptState? = null
        _examAttempt.update { current ->
            if (current == null || current.submitted || nowMs >= current.deadlineMs) current
            else {
                val maxIdx = ExamCatalog.setById(current.setId).questions.size
                current.copy(
                    index = newIndex.coerceIn(0, maxIdx),
                    restoredFromDisk = false
                ).also { updated = it }
            }
        }
        updated?.let { st ->
            viewModelScope.launch {
                repository.saveExamDraftRaw(
                    st.deadlineMs,
                    st.index,
                    encodeDraftCsv(st.setId, st.answers),
                    false
                )
            }
        }
    }

    fun submitExam(nowMs: Long = System.currentTimeMillis()) {
        audioPlayer?.stop()
        val current = _examAttempt.value ?: return
        if (current.submitted) return
        val finished = current.copy(submitted = true, restoredFromDisk = false)
        _examAttempt.value = finished

        val examSet = ExamCatalog.setById(finished.setId)
        val questions = examSet.questions
        val total = questions.size
        val score = questions.indices.count { i ->
            finished.answers.getOrNull(i) == questions[i].answer
        }
        val activeSections = ExamCatalog.sections.filter { sec -> questions.any { it.section == sec } }
        val sectionSummary = activeSections.joinToString(",") { sec ->
            val idxs = questions.indices.filter { questions[it].section == sec }
            val secScore = idxs.count { finished.answers.getOrNull(it) == questions[it].answer }
            "$sec:$secScore/${idxs.size}"
        }
        viewModelScope.launch {
            repository.clearExamDraft()
            val reward = repository.recordExamCompletion(score, total, sectionSummary, nowMs)
            handleMutationReward(reward, CompanionTrigger.EXAM_COMPLETE)
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer?.release()
    }

    class Factory(
        private val repository: KokoroRepository,
        private val audioPlayer: RinAudioPlayer? = null
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return KokoroViewModel(repository, audioPlayer) as T
        }
    }
}
