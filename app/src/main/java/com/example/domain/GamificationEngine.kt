package com.example.domain

import com.example.data.AttemptLogEntity
import com.example.data.ExamHistoryEntity
import com.example.data.Lesson
import com.example.data.QuestionCreditEntity
import com.example.data.ReviewEventEntity
import com.example.data.SrsCardEntity
import com.example.data.XpLedgerEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * KOKORO 4.6 local gamification domain engine:
 * - Anti-farming deduplicated XP keys
 * - Journey Levels (explicitly decoupled from official JLPT certification)
 * - Local-timezone Streak & 28-day Activity Calendar
 * - 9 real data-driven Achievements
 */
enum class KokoroAchievement(
    val id: String,
    val titleKey: String,
    val descKey: String,
    val symbol: String,
    val xpBonus: Int
) {
    FIRST_LESSON("first_lesson", "achFirstLesson", "achFirstLessonDesc", "✿", 30),
    WORDS_10("words_10", "achWords10", "achWords10Desc", "語", 25),
    WORDS_50("words_50", "achWords50", "achWords50Desc", "漢", 60),
    STREAK_3("streak_3", "achStreak3", "achStreak3Desc", "火", 30),
    STREAK_7("streak_7", "achStreak7", "achStreak7Desc", "陽", 60),
    STREAK_30("streak_30", "achStreak30", "achStreak30Desc", "月", 120),
    FIRST_REVIEW("first_review", "achFirstReview", "achFirstReviewDesc", "葉", 20),
    FIRST_EXAM("first_exam", "achFirstExam", "achFirstExamDesc", "印", 40),
    GRAMMAR_10("grammar_10", "achGrammar10", "achGrammar10Desc", "文", 50),
    ALL_LESSONS("all_lessons", "achAllLessons", "achAllLessonsDesc", "富士", 150);

    companion object {
        fun fromId(id: String): KokoroAchievement? = entries.firstOrNull { it.id == id }
    }
}

data class LevelInfo(
    val level: Int,
    val titleKey: String,
    val totalXp: Int,
    val currentLevelXp: Int,
    val xpForNextLevel: Int
) {
    val progress: Float
        get() = if (xpForNextLevel <= 0) 1f else (currentLevelXp.toFloat() / xpForNextLevel).coerceIn(0f, 1f)
}

data class CalendarDay(
    val dayKey: String,
    val dayOfMonth: Int,
    val activityCount: Int,
    val isToday: Boolean
)

data class StreakStats(
    val currentStreak: Int,
    val bestStreak: Int,
    val activeToday: Boolean,
    val daysSinceLastActive: Int?, // null if never studied
    val totalActiveDays: Int,
    val calendar28: List<CalendarDay>
)

object GamificationEngine {
    const val XP_QUESTION_FIRST = 10
    const val XP_PRACTICE_STAGE = 20
    const val XP_QUIZ_STAGE = 25
    const val XP_LESSON_COMPLETE = 50
    const val XP_REVIEW_CARD = 5
    const val XP_DAILY_GOAL = 15
    const val XP_EXAM_COMPLETE = 40
    const val XP_WRITING_KANA = 15
    const val XP_GRAMMAR_DRILL = 10

    // Deterministic anti-farming ledger keys
    fun questionKey(questionId: String) = "credit:$questionId"
    fun practiceStageKey(lessonId: String) = "stage_practice:$lessonId"
    fun quizStageKey(lessonId: String) = "stage_quiz:$lessonId"
    fun lessonDoneKey(lessonId: String) = "lesson_done:$lessonId"
    fun reviewCardDayKey(dayKey: String, cardKey: String) = "review:$dayKey:$cardKey"
    fun dailyGoalKey(dayKey: String, goalIdx: Int) = "goal:$dayKey:$goalIdx"
    fun examDayKey(dayKey: String) = "exam:$dayKey"
    fun writingKanaKey(romaji: String) = "writing:$romaji"
    fun grammarMasteredKey(grammarId: String) = "grammar:$grammarId"
    fun achievementBonusKey(achievementId: String) = "ach:$achievementId"

    private val levelThresholds = listOf(
        0,     // Lv 1
        100,   // Lv 2
        240,   // Lv 3
        420,   // Lv 4
        650,   // Lv 5
        930,   // Lv 6
        1260,  // Lv 7
        1650,  // Lv 8
        2100,  // Lv 9
        2620,  // Lv 10
        3220,  // Lv 11
        3900   // Lv 12
    )

    private val levelTitleKeys = listOf(
        "lvlTitle1",
        "lvlTitle2",
        "lvlTitle3",
        "lvlTitle4",
        "lvlTitle5",
        "lvlTitle6",
        "lvlTitle7",
        "lvlTitle8",
        "lvlTitle9",
        "lvlTitle10",
        "lvlTitle11",
        "lvlTitle12"
    )

    fun levelForXp(totalXp: Int): LevelInfo {
        val safeXp = totalXp.coerceAtLeast(0)
        var lvlIndex = 0
        for (i in levelThresholds.indices) {
            if (safeXp >= levelThresholds[i]) lvlIndex = i else break
        }
        val currentFloor = levelThresholds[lvlIndex]
        val nextCeiling = levelThresholds.getOrNull(lvlIndex + 1)
        val inLevel = safeXp - currentFloor
        val needed = if (nextCeiling != null) nextCeiling - currentFloor else 800
        return LevelInfo(
            level = lvlIndex + 1,
            titleKey = levelTitleKeys[lvlIndex],
            totalXp = safeXp,
            currentLevelXp = inLevel,
            xpForNextLevel = needed
        )
    }

    fun localDayKey(timestampMs: Long, tz: TimeZone = TimeZone.getDefault()): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        fmt.timeZone = tz
        return fmt.format(Date(timestampMs))
    }

    /**
     * Calculates current streak, best streak, comeback gap, and 28-day activity calendar
     * using device local timezone day boundaries so DST/timezone transitions remain consistent.
     */
    fun computeStreak(
        attempts: List<AttemptLogEntity>,
        reviewEvents: List<ReviewEventEntity>,
        xpLedger: List<XpLedgerEntity>,
        nowMs: Long = System.currentTimeMillis(),
        tz: TimeZone = TimeZone.getDefault()
    ): StreakStats {
        val countsByDay = mutableMapOf<String, Int>()
        attempts.forEach { a ->
            val dk = localDayKey(a.timestamp, tz)
            countsByDay[dk] = (countsByDay[dk] ?: 0) + 1
        }
        reviewEvents.forEach { r ->
            val dk = localDayKey(r.reviewedAt, tz)
            countsByDay[dk] = (countsByDay[dk] ?: 0) + 1
        }
        xpLedger.forEach { x ->
            val dk = if (x.dayKey.length == 10) x.dayKey else localDayKey(x.earnedAt, tz)
            countsByDay[dk] = (countsByDay[dk] ?: 0) + 1
        }

        val todayCal = Calendar.getInstance(tz).apply {
            timeInMillis = nowMs
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val todayKey = localDayKey(todayCal.timeInMillis, tz)
        val activeDays = countsByDay.keys.sorted()
        val activeSet = countsByDay.keys
        val activeToday = todayKey in activeSet

        // Build 28-day calendar ending today
        val calendar28 = (27 downTo 0).map { offset ->
            val cal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val dk = localDayKey(cal.timeInMillis, tz)
            CalendarDay(
                dayKey = dk,
                dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
                activityCount = countsByDay[dk] ?: 0,
                isToday = offset == 0
            )
        }

        // Current streak (counts consecutively back from today, or from yesterday if user hasn't studied yet today)
        var currentStreak = 0
        val cursor = todayCal.clone() as Calendar
        if (!activeToday) {
            cursor.add(Calendar.DAY_OF_YEAR, -1)
        }
        while (localDayKey(cursor.timeInMillis, tz) in activeSet) {
            currentStreak++
            cursor.add(Calendar.DAY_OF_YEAR, -1)
        }

        // Best streak across all recorded active days
        var bestStreak = currentStreak
        if (activeDays.isNotEmpty()) {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = tz }
            var run = 1
            var prevDayEpoch = parseDayOrdinal(activeDays.first(), fmt, tz)
            for (i in 1 until activeDays.size) {
                val curDayEpoch = parseDayOrdinal(activeDays[i], fmt, tz)
                if (curDayEpoch == prevDayEpoch + 1) {
                    run++
                } else if (curDayEpoch > prevDayEpoch + 1) {
                    run = 1
                }
                if (run > bestStreak) bestStreak = run
                prevDayEpoch = curDayEpoch
            }
            if (run > bestStreak) bestStreak = run
        }

        val daysSinceLastActive = if (activeDays.isEmpty()) {
            null
        } else {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = tz }
            val todayOrd = parseDayOrdinal(todayKey, fmt, tz)
            val lastOrd = parseDayOrdinal(activeDays.last(), fmt, tz)
            (todayOrd - lastOrd).coerceAtLeast(0).toInt()
        }

        return StreakStats(
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            activeToday = activeToday,
            daysSinceLastActive = daysSinceLastActive,
            totalActiveDays = activeDays.size,
            calendar28 = calendar28
        )
    }

    private fun parseDayOrdinal(dayKey: String, fmt: SimpleDateFormat, tz: TimeZone): Long {
        val d = fmt.parse(dayKey) ?: return 0L
        val cal = Calendar.getInstance(tz).apply {
            time = d
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        // Safe local-noon epoch day index immune to DST 23h/25h shifts
        return (cal.timeInMillis + tz.getOffset(cal.timeInMillis)) / 86_400_000L
    }

    /**
     * Evaluates which achievements are earned based strictly on real persisted study records.
     */
    fun evaluateAchievements(
        lessons: List<Lesson>,
        creditsByQuestionId: Map<String, QuestionCreditEntity>,
        srsCards: List<SrsCardEntity>,
        reviewEvents: List<ReviewEventEntity>,
        examHistory: List<ExamHistoryEntity>,
        streak: StreakStats,
        masteredGrammarCount: Int = 0
    ): Set<KokoroAchievement> {
        val reviewedWordIds = srsCards.map { it.wordId }.toSet()
        val completedLessons = lessons.count { l ->
            ProgressCalculator.lessonStats(l, creditsByQuestionId, reviewedWordIds).done
        }
        val earned = mutableSetOf<KokoroAchievement>()
        if (completedLessons >= 1) earned.add(KokoroAchievement.FIRST_LESSON)
        if (reviewedWordIds.size >= 10) earned.add(KokoroAchievement.WORDS_10)
        if (reviewedWordIds.size >= 50) earned.add(KokoroAchievement.WORDS_50)
        if (streak.bestStreak >= 3) earned.add(KokoroAchievement.STREAK_3)
        if (streak.bestStreak >= 7) earned.add(KokoroAchievement.STREAK_7)
        if (streak.bestStreak >= 30) earned.add(KokoroAchievement.STREAK_30)
        if (reviewEvents.isNotEmpty()) earned.add(KokoroAchievement.FIRST_REVIEW)
        if (examHistory.isNotEmpty()) earned.add(KokoroAchievement.FIRST_EXAM)
        if (masteredGrammarCount >= 10) earned.add(KokoroAchievement.GRAMMAR_10)
        if (lessons.isNotEmpty() && completedLessons >= lessons.size) earned.add(KokoroAchievement.ALL_LESSONS)
        return earned
    }
}
