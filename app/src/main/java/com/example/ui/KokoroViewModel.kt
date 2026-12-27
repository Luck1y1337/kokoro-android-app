package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AttemptLogEntity
import com.example.data.CompanionCharm
import com.example.data.CompanionChoice
import com.example.data.CourseData
import com.example.data.ExamCatalog
import com.example.data.KokoroRepository
import com.example.data.Lesson
import com.example.data.QuestionCreditEntity
import com.example.data.ReviewEventEntity
import com.example.data.ReviewMode
import com.example.data.SrsCardEntity
import com.example.data.UserPrefs
import com.example.data.VocabWord
import com.example.domain.LessonStats
import com.example.domain.ProgressCalculator
import com.example.domain.SrsScheduler
import com.example.i18n.KokoroLocale
import com.example.i18n.KokoroStrings
import com.example.ui.theme.KokoroAccent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExamAttemptState(
    val deadlineMs: Long,
    val index: Int = 0,
    val answers: List<Int> = List(ExamCatalog.questions.size) { -1 },
    val submitted: Boolean = false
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
    val isLoaded: Boolean = false
) {
    val lessons: List<Lesson> get() = course.lessons
    val allWords: List<VocabWord> get() = lessons.flatMap { it.vocabulary }
    val currentLesson: Lesson
        get() = lessons.firstOrNull { it.slug == prefs.currentLessonSlug } ?: lessons.first()

    val reviewedWordIds: Set<String>
        get() = srsCardsByKey.values.map { it.wordId }.toSet()

    val hasAnyProgress: Boolean
        get() = creditsByQuestionId.isNotEmpty() || reviewEvents.isNotEmpty()

    fun statsFor(lesson: Lesson): LessonStats =
        ProgressCalculator.lessonStats(lesson, creditsByQuestionId, reviewedWordIds)

    val completedLessonsCount: Int
        get() = lessons.count { statsFor(it).done }

    fun t(key: String): String = KokoroStrings.get(key, prefs.locale)
}

class KokoroViewModel(
    private val repository: KokoroRepository
) : ViewModel() {

    private val course: CourseData = repository.getCourse()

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

    val uiState: StateFlow<KokoroUiState> = combine(baseFlow, studyFlow) { base, study ->
        val (prefs, credits, attempts) = base
        val (bookmarks, cards, events) = study
        KokoroUiState(
            course = course,
            prefs = prefs,
            creditsByQuestionId = credits.associateBy { it.questionId },
            creditsList = credits,
            attempts = attempts,
            bookmarkedWordIds = bookmarks.map { it.wordId }.toSet(),
            srsCardsByKey = cards.associateBy { it.cardKey },
            reviewEvents = events,
            isLoaded = true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = KokoroUiState(course = course)
    )

    private val _examAttempt = MutableStateFlow<ExamAttemptState?>(null)
    val examAttempt: StateFlow<ExamAttemptState?> = _examAttempt.asStateFlow()

    fun selectLesson(slug: String) {
        viewModelScope.launch {
            repository.updatePrefs { it.copy(currentLessonSlug = slug) }
        }
    }

    fun recordAnswer(lessonId: String, questionId: String, correct: Boolean) {
        viewModelScope.launch {
            repository.recordAnswer(lessonId = lessonId, questionId = questionId, correct = correct)
        }
    }

    fun toggleBookmark(wordId: String) {
        val current = uiState.value.bookmarkedWordIds.contains(wordId)
        viewModelScope.launch {
            repository.toggleBookmark(wordId = wordId, currentlyBookmarked = current)
        }
    }

    fun commitReview(wordId: String, score: Int, nowMs: Long = System.currentTimeMillis()) {
        val state = uiState.value
        val reverse = state.prefs.reviewReverse
        val key = SrsScheduler.cardKey(wordId, reverse)
        val existing = state.srsCardsByKey[key]
        viewModelScope.launch {
            repository.commitReview(
                existing = existing,
                wordId = wordId,
                reverse = reverse,
                score = score,
                nowMs = nowMs
            )
        }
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
        viewModelScope.launch { repository.updatePrefs { it.copy(friend = friend) } }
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

    fun setReviewReverse(reverse: Boolean) {
        viewModelScope.launch { repository.updatePrefs { it.copy(reviewReverse = reverse) } }
    }

    fun setReviewMode(mode: ReviewMode) {
        viewModelScope.launch { repository.updatePrefs { it.copy(reviewMode = mode) } }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            repository.updatePrefs { it.copy(charm = CompanionCharm.PLAIN) }
        }
    }

    // Mock JLPT N5 session state (in-memory, timer continues across tab switches)
    fun startExam(nowMs: Long = System.currentTimeMillis()) {
        _examAttempt.value = ExamAttemptState(
            deadlineMs = nowMs + ExamCatalog.DURATION_MS,
            index = 0,
            answers = List(ExamCatalog.questions.size) { -1 },
            submitted = false
        )
    }

    fun answerExamQuestion(questionIndex: Int, choiceIndex: Int, nowMs: Long = System.currentTimeMillis()) {
        _examAttempt.update { current ->
            if (current == null || current.submitted || nowMs >= current.deadlineMs) current
            else current.copy(
                answers = current.answers.mapIndexed { i, old -> if (i == questionIndex) choiceIndex else old }
            )
        }
    }

    fun setExamIndex(newIndex: Int, nowMs: Long = System.currentTimeMillis()) {
        _examAttempt.update { current ->
            if (current == null || current.submitted || nowMs >= current.deadlineMs) current
            else current.copy(index = newIndex.coerceIn(0, ExamCatalog.questions.size))
        }
    }

    fun submitExam() {
        _examAttempt.update { current -> current?.copy(submitted = true) }
    }

    class Factory(private val repository: KokoroRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return KokoroViewModel(repository) as T
        }
    }
}
