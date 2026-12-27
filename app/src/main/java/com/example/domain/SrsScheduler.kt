package com.example.domain

import com.example.data.Lesson
import com.example.data.QuestionCreditEntity
import com.example.data.ReviewEventEntity
import com.example.data.SrsCardEntity
import com.example.data.UserPrefs
import com.example.data.VocabWord
import com.example.i18n.KokoroLocale
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Experimental local spaced-repetition scheduler (SM-2-inspired).
 * Reuses KOKORO directional card key semantics ("f:<wordId>" / "r:<wordId>"), due-queue ordering,
 * daily new/review limits, and Again (1) / Hard (2) / Good (3) / Easy (4) ratings.
 * Explicitly labeled experimental in the UI; does not claim parity with the web FSRS library.
 */
object SrsScheduler {
    private const val MINUTE_MS = 60_000L
    private const val DAY_MS = 86_400_000L

    fun cardKey(wordId: String, reverse: Boolean): String =
        "${if (reverse) "r" else "f"}:$wordId"

    fun localDayKey(timestampMs: Long = System.currentTimeMillis()): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(Date(timestampMs))
    }

    fun dueQueue(
        words: List<VocabWord>,
        cardsByKey: Map<String, SrsCardEntity>,
        events: List<ReviewEventEntity>,
        prefs: UserPrefs,
        nowMs: Long
    ): List<VocabWord> {
        val today = localDayKey(nowMs)
        val todayEvents = events.filter { localDayKey(it.reviewedAt) == today }
        val reviewsDoneToday = todayEvents.size
        val remainingReviews = max(0, prefs.dailyReviewLimit - reviewsDoneToday)
        if (remainingReviews == 0) return emptyList()

        val dueReviewCards = mutableListOf<Pair<VocabWord, Long>>()
        val unseenWords = mutableListOf<VocabWord>()

        for (w in words) {
            val key = cardKey(w.id, prefs.reviewReverse)
            val card = cardsByKey[key]
            if (card == null) {
                unseenWords.add(w)
            } else if (card.dueAt <= nowMs) {
                dueReviewCards.add(w to card.dueAt)
            }
        }

        val orderedDue = dueReviewCards.sortedBy { it.second }.map { it.first }
        val newReviewedToday = todayEvents.map { it.cardKey }.distinct().count { key ->
            val card = cardsByKey[key]
            card != null && card.repetitions <= 1
        }
        val newAllowed = max(0, prefs.dailyNewLimit - newReviewedToday)
        val combined = orderedDue + unseenWords.take(newAllowed)
        return combined.take(remainingReviews)
    }

    fun nextDueTimestamp(
        words: List<VocabWord>,
        cardsByKey: Map<String, SrsCardEntity>,
        reverse: Boolean,
        nowMs: Long
    ): Long? {
        return words.mapNotNull { w ->
            cardsByKey[cardKey(w.id, reverse)]?.dueAt
        }.filter { it > nowMs }.minOrNull()
    }

    fun grade(
        existing: SrsCardEntity?,
        wordId: String,
        reverse: Boolean,
        score: Int, // 1=Again, 2=Hard, 3=Good, 4=Easy
        nowMs: Long
    ): SrsCardEntity {
        val key = cardKey(wordId, reverse)
        val prevEase = existing?.easeFactor ?: 2.5
        val prevInterval = existing?.intervalDays ?: 0.0
        val prevReps = existing?.repetitions ?: 0
        val prevLapses = existing?.lapses ?: 0

        val nextEase = when (score) {
            1 -> max(1.3, prevEase - 0.20)
            2 -> max(1.3, prevEase - 0.15)
            3 -> prevEase
            else -> prevEase + 0.15
        }

        val (nextReps, nextLapses, nextIntervalDays, dueOffsetMs) = when (score) {
            1 -> Quad(0, prevLapses + 1, 0.0, 2 * MINUTE_MS)
            2 -> {
                val interval = if (prevReps == 0) 0.5 else max(1.0, prevInterval * 1.2)
                val offset = if (prevReps == 0) 12 * 60 * MINUTE_MS else (interval * DAY_MS).toLong()
                Quad(prevReps + 1, prevLapses, interval, offset)
            }
            3 -> {
                val interval = when (prevReps) {
                    0 -> 1.0
                    1 -> 3.0
                    else -> max(1.0, prevInterval * nextEase)
                }
                Quad(prevReps + 1, prevLapses, interval, (interval * DAY_MS).toLong())
            }
            else -> {
                val interval = when (prevReps) {
                    0 -> 4.0
                    else -> max(2.0, prevInterval * nextEase * 1.3)
                }
                Quad(prevReps + 1, prevLapses, interval, (interval * DAY_MS).toLong())
            }
        }

        return SrsCardEntity(
            cardKey = key,
            wordId = wordId,
            reverse = reverse,
            intervalDays = nextIntervalDays,
            easeFactor = nextEase,
            repetitions = nextReps,
            lapses = nextLapses,
            dueAt = nowMs + dueOffsetMs,
            lastReviewAt = nowMs
        )
    }

    private data class Quad(
        val reps: Int,
        val lapses: Int,
        val interval: Double,
        val offsetMs: Long
    )

    fun normalizeAnswer(raw: String): String {
        return raw.trim()
            .lowercase(Locale.ROOT)
            .replace("ō", "ou")
            .replace("ū", "uu")
            .replace("ā", "aa")
            .replace("ī", "ii")
            .replace("ē", "ee")
            .replace("’", "'")
            .replace("‘", "'")
            .replace("ё", "е")
            .replace(Regex("[.,!?。、（）()]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun matchesAnswer(
        word: VocabWord,
        input: String,
        reverse: Boolean,
        locale: KokoroLocale
    ): Boolean {
        val normInput = normalizeAnswer(input)
        if (normInput.isEmpty()) return false
        return if (reverse) {
            val accepted = listOf(
                normalizeAnswer(word.kanji),
                normalizeAnswer(word.kana),
                normalizeAnswer(word.romaji),
                normalizeAnswer(word.romaji.replace("ō", "o").replace("ū", "u"))
            )
            normInput in accepted
        } else {
            val target = normalizeAnswer(word.meaning.forLocale(locale))
            if (normInput == target) return true
            // Also accept base text before parenthetical clarification like "Старый (о предмете)"
            val baseTarget = normalizeAnswer(word.meaning.forLocale(locale).substringBefore("("))
            normInput == baseTarget && baseTarget.isNotEmpty()
        }
    }
}

data class LessonStats(
    val count: Int,
    val total: Int,
    val percent: Int,
    val done: Boolean,
    val exercisesDone: Boolean,
    val quizDone: Boolean,
    val knownWords: Int
)

object ProgressCalculator {
    fun lessonStats(
        lesson: Lesson,
        creditsByQuestionId: Map<String, QuestionCreditEntity>,
        reviewedWordIds: Set<String>
    ): LessonStats {
        val total = lesson.exercises.size + lesson.quiz.size
        val exCount = lesson.exercises.count { creditsByQuestionId.containsKey(it.id) }
        val quizCount = lesson.quiz.count { creditsByQuestionId.containsKey(it.id) }
        val count = exCount + quizCount
        val percent = if (total == 0) 0 else ((100.0 * count) / total).roundToInt()
        val exercisesDone = exCount == lesson.exercises.size
        val quizDone = quizCount == lesson.quiz.size
        val done = exercisesDone && quizDone
        val knownWords = lesson.vocabulary.count { it.id in reviewedWordIds }
        return LessonStats(
            count = count,
            total = total,
            percent = percent,
            done = done,
            exercisesDone = exercisesDone,
            quizDone = quizDone,
            knownWords = knownWords
        )
    }

    /**
     * Derives the 4 daily goals strictly from actual persisted Room events for the local date:
     * 0: Finish an exercise today
     * 1: Pass a quiz today
     * 2: Review `dailyTarget` distinct cards today
     * 3: Finish a lesson today
     */
    fun dailyGoals(
        lessons: List<Lesson>,
        credits: List<QuestionCreditEntity>,
        reviewEvents: List<ReviewEventEntity>,
        dailyTarget: Int,
        todayKey: String = SrsScheduler.localDayKey()
    ): Pair<List<Boolean>, Int> {
        val creditsById = credits.associateBy { it.questionId }
        val todayCreditIds = credits
            .filter { SrsScheduler.localDayKey(it.completedAt) == todayKey }
            .map { it.questionId }
            .toSet()

        val finishedExerciseToday = lessons.any { l ->
            l.exercises.all { it.id in creditsById } && l.exercises.any { it.id in todayCreditIds }
        }
        val passedQuizToday = lessons.any { l ->
            l.quiz.all { it.id in creditsById } && l.quiz.any { it.id in todayCreditIds }
        }
        val finishedLessonToday = lessons.any { l ->
            val allIds = (l.exercises + l.quiz).map { it.id }
            allIds.all { it in creditsById } && allIds.any { it in todayCreditIds }
        }
        val distinctCardsToday = reviewEvents
            .filter { SrsScheduler.localDayKey(it.reviewedAt) == todayKey }
            .map { it.cardKey }
            .toSet()
            .size

        val goalFlags = listOf(
            finishedExerciseToday,
            passedQuizToday,
            distinctCardsToday >= dailyTarget,
            finishedLessonToday
        )
        return goalFlags to distinctCardsToday
    }
}
