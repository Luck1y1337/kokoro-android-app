package com.example.domain

import com.example.data.GrammarMasteryEntity
import com.example.data.Lesson
import com.example.data.QuestionCreditEntity
import com.example.data.ReviewEventEntity
import com.example.data.SrsCardEntity
import com.example.data.UserPrefs
import com.example.data.VocabWord
import com.example.data.WordTelemetryEntity
import com.example.i18n.KokoroStrings
import java.util.Calendar
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Automatically detects difficult words from real persisted learner signals:
 * - Error count & consecutive misses
 * - Frequent Again (1) / Hard (2) SRS ratings
 * - Low SM-2 ease factor / lapses
 * - Slow recall latency (> 6s average)
 */
object DifficultWordsEngine {
    fun scoreWord(
        telemetry: WordTelemetryEntity?,
        cards: List<SrsCardEntity>,
        events: List<ReviewEventEntity>
    ): Double {
        var score = 0.0
        if (telemetry != null) {
            score += telemetry.wrongCount * 2.0
            score += telemetry.consecutiveWrong * 3.0
            score += telemetry.againHardCount * 1.8
            if (telemetry.avgResponseMs > 6_000L) {
                score += ((telemetry.avgResponseMs - 6_000L) / 4_000.0).coerceAtMost(3.0)
            }
        }
        for (c in cards) {
            score += c.lapses * 2.5
            if (c.easeFactor < 2.2) {
                score += (2.2 - c.easeFactor) * 4.0
            }
        }
        val recentHard = events.take(6).count { it.grade <= 2 }
        score += recentHard * 1.2
        return score
    }

    fun isDifficult(
        telemetry: WordTelemetryEntity?,
        cards: List<SrsCardEntity>,
        events: List<ReviewEventEntity>
    ): Boolean = scoreWord(telemetry, cards, events) >= 2.5

    fun difficultWords(
        allWords: List<VocabWord>,
        telemetryByWordId: Map<String, WordTelemetryEntity>,
        srsCards: Collection<SrsCardEntity>,
        reviewEvents: List<ReviewEventEntity>
    ): List<Pair<VocabWord, Double>> {
        val cardsByWord = srsCards.groupBy { it.wordId }
        val eventsByWord = reviewEvents.groupBy { it.wordId }
        return allWords.mapNotNull { w ->
            val s = scoreWord(
                telemetry = telemetryByWordId[w.id],
                cards = cardsByWord[w.id].orEmpty(),
                events = eventsByWord[w.id].orEmpty()
            )
            if (s >= 2.5) w to s else null
        }.sortedByDescending { it.second }
    }

    fun updateTelemetry(
        existing: WordTelemetryEntity?,
        wordId: String,
        wasWrong: Boolean,
        againOrHard: Boolean,
        responseMs: Long,
        nowMs: Long
    ): WordTelemetryEntity {
        val prev = existing ?: WordTelemetryEntity(wordId = wordId)
        val clampedMs = responseMs.coerceIn(300L, 45_000L)
        val newAvg = if (prev.avgResponseMs == 0L) clampedMs else (prev.avgResponseMs * 3 + clampedMs) / 4
        val nextWrong = prev.wrongCount + if (wasWrong) 1 else 0
        val nextConsec = if (wasWrong || againOrHard) prev.consecutiveWrong + 1 else 0
        val nextAgainHard = prev.againHardCount + if (againOrHard) 1 else 0
        val lastWrong = if (wasWrong || againOrHard) nowMs else prev.lastWrongAt
        val rawScore = nextWrong * 2.0 + nextConsec * 3.0 + nextAgainHard * 1.8 +
            if (newAvg > 6_000L) ((newAvg - 6_000L) / 4_000.0).coerceAtMost(3.0) else 0.0
        val adjusted = if (!wasWrong && !againOrHard) max(0.0, rawScore * 0.65) else rawScore
        return WordTelemetryEntity(
            wordId = wordId,
            wrongCount = nextWrong,
            consecutiveWrong = nextConsec,
            againHardCount = nextAgainHard,
            avgResponseMs = newAvg,
            lastWrongAt = lastWrong,
            difficultyScore = adjusted
        )
    }
}

data class ForecastDay(
    val dayOffset: Int,
    val label: String,
    val dueCount: Int
)

data class ReviewAnalyticsSnapshot(
    val retentionPercent: Int,
    val totalReviews: Int,
    val dueTodayCount: Int,
    val masteredCardsCount: Int,
    val forecast7Days: List<ForecastDay>
)

object ReviewAnalytics {
    private const val DAY_MS = 86_400_000L

    fun compute(
        cards: Collection<SrsCardEntity>,
        events: List<ReviewEventEntity>,
        nowMs: Long = System.currentTimeMillis()
    ): ReviewAnalyticsSnapshot {
        val total = events.size
        val passed = events.count { it.grade >= 3 }
        val retention = if (total == 0) 0 else ((passed * 100.0) / total).roundToInt()
        val dueNow = cards.count { it.dueAt <= nowMs }
        val mastered = cards.count { it.repetitions >= 3 && it.intervalDays >= 5.0 }

        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMs
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        val endOfToday = cal.timeInMillis

        val forecast = (0..6).map { offset ->
            val windowStart = if (offset == 0) Long.MIN_VALUE else endOfToday + (offset - 1) * DAY_MS + 1
            val windowEnd = endOfToday + offset * DAY_MS
            val count = cards.count { it.dueAt in windowStart..windowEnd }
            val label = if (offset == 0) "0d" else "+${offset}d"
            ForecastDay(dayOffset = offset, label = label, dueCount = count)
        }

        return ReviewAnalyticsSnapshot(
            retentionPercent = retention,
            totalReviews = total,
            dueTodayCount = dueNow,
            masteredCardsCount = mastered,
            forecast7Days = forecast
        )
    }
}

enum class StudySessionMode(val key: String, val minutes: Int, val labelKey: String) {
    QUICK_5("quick5", 5, "planQuick5"),
    STANDARD_15("standard15", 15, "planStandard15"),
    INTENSIVE_30("intensive30", 30, "planIntensive30"),
    REVIEW_ONLY("reviewOnly", 10, "planReviewOnly"),
    DIFFICULT_ONLY("difficultOnly", 8, "planDifficultOnly")
}

data class StudyPlanStep(
    val id: String,
    val titleKey: String,
    val detail: String,
    val minutes: Int,
    val targetRoute: String,
    val completed: Boolean
)

object StudyPlanEngine {
    fun buildPlan(
        mode: StudySessionMode,
        currentLesson: Lesson,
        currentLessonStats: LessonStats,
        dueCount: Int,
        difficultCount: Int,
        grammarMastery: Map<String, GrammarMasteryEntity>,
        writingMasteredCount: Int,
        prefs: UserPrefs
    ): List<StudyPlanStep> {
        val steps = mutableListOf<StudyPlanStep>()
        val loc = prefs.locale
        val unmasteredGrammar = currentLesson.grammar.count { g ->
            grammarMastery[g.id]?.mastered != true
        }
        val grammarWord = KokoroStrings.get("grammar", loc).lowercase()
        val masteredLabel = KokoroStrings.get("writingMasteredShort", loc)
        val drillLabel = KokoroStrings.get("jlptMiniDrillLabel", loc)

        when (mode) {
            StudySessionMode.REVIEW_ONLY -> {
                val count = max(dueCount, prefs.dailyTarget)
                steps.add(
                    StudyPlanStep(
                        id = "plan_review",
                        titleKey = "review",
                        detail = KokoroStrings.pluralCards(count, loc),
                        minutes = 10,
                        targetRoute = "review",
                        completed = dueCount == 0
                    )
                )
            }
            StudySessionMode.DIFFICULT_ONLY -> {
                steps.add(
                    StudyPlanStep(
                        id = "plan_difficult",
                        titleKey = "difficultOnly",
                        detail = KokoroStrings.pluralWords(difficultCount, loc),
                        minutes = 8,
                        targetRoute = "words",
                        completed = difficultCount == 0
                    )
                )
            }
            StudySessionMode.QUICK_5 -> {
                val cards = minOf(max(dueCount, 5), 8)
                steps.add(
                    StudyPlanStep(
                        id = "plan_quick_rev",
                        titleKey = "review",
                        detail = KokoroStrings.pluralCards(cards, loc),
                        minutes = 3,
                        targetRoute = "review",
                        completed = dueCount == 0
                    )
                )
                steps.add(
                    StudyPlanStep(
                        id = "plan_quick_pr",
                        titleKey = if (currentLessonStats.exercisesDone) "quiz" else "practice",
                        detail = currentLesson.title.forLocale(loc),
                        minutes = 2,
                        targetRoute = if (currentLessonStats.exercisesDone) "quiz" else "practice",
                        completed = currentLessonStats.done
                    )
                )
            }
            StudySessionMode.STANDARD_15 -> {
                val cards = max(dueCount, prefs.dailyTarget)
                steps.add(
                    StudyPlanStep(
                        id = "plan_std_rev",
                        titleKey = "review",
                        detail = KokoroStrings.pluralCards(cards, loc),
                        minutes = 5,
                        targetRoute = "review",
                        completed = dueCount == 0
                    )
                )
                steps.add(
                    StudyPlanStep(
                        id = "plan_std_lesson",
                        titleKey = "lesson",
                        detail = "${currentLesson.order}. ${currentLesson.title.forLocale(loc)}",
                        minutes = 5,
                        targetRoute = "lesson",
                        completed = currentLessonStats.done
                    )
                )
                steps.add(
                    StudyPlanStep(
                        id = "plan_std_grammar",
                        titleKey = "grammarStudio",
                        detail = "$unmasteredGrammar · $grammarWord",
                        minutes = 5,
                        targetRoute = "grammar",
                        completed = unmasteredGrammar == 0
                    )
                )
            }
            StudySessionMode.INTENSIVE_30 -> {
                val cards = max(dueCount, prefs.dailyTarget + 6)
                steps.add(
                    StudyPlanStep(
                        id = "plan_int_rev",
                        titleKey = "review",
                        detail = KokoroStrings.pluralCards(cards, loc),
                        minutes = 8,
                        targetRoute = "review",
                        completed = dueCount == 0
                    )
                )
                steps.add(
                    StudyPlanStep(
                        id = "plan_int_lesson",
                        titleKey = "lesson",
                        detail = "${currentLesson.order}. ${currentLesson.title.forLocale(loc)}",
                        minutes = 8,
                        targetRoute = "lesson",
                        completed = currentLessonStats.done
                    )
                )
                steps.add(
                    StudyPlanStep(
                        id = "plan_int_grammar",
                        titleKey = "grammarStudio",
                        detail = "$unmasteredGrammar · $grammarWord",
                        minutes = 6,
                        targetRoute = "grammar",
                        completed = unmasteredGrammar == 0
                    )
                )
                steps.add(
                    StudyPlanStep(
                        id = "plan_int_writing",
                        titleKey = "writing",
                        detail = "$writingMasteredCount $masteredLabel",
                        minutes = 4,
                        targetRoute = "writing",
                        completed = writingMasteredCount >= 10
                    )
                )
                steps.add(
                    StudyPlanStep(
                        id = "plan_int_exam",
                        titleKey = "jlptCenter",
                        detail = drillLabel,
                        minutes = 4,
                        targetRoute = "exam",
                        completed = false
                    )
                )
            }
        }
        return steps
    }
}
