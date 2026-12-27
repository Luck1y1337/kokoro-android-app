package com.example

import com.example.data.AttemptLogEntity
import com.example.data.CompanionChoice
import com.example.data.ExamCatalog
import com.example.data.ExamHistoryEntity
import com.example.data.KanaStrokeMath
import com.example.data.KanaWritingCatalog
import com.example.data.Lesson
import com.example.data.LocalizedText
import com.example.data.Question
import com.example.data.QuestionCreditEntity
import com.example.data.ReviewEventEntity
import com.example.data.RinAudioCatalog
import com.example.data.SrsCardEntity
import com.example.data.UserPrefs
import com.example.data.VocabWord
import com.example.domain.CompanionDialogueEngine
import com.example.domain.CompanionTrigger
import com.example.domain.DayAtmosphere
import com.example.domain.GamificationEngine
import com.example.domain.KokoroAchievement
import com.example.domain.ReadingsEngine
import com.example.domain.SrsScheduler
import com.example.i18n.KokoroLocale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class KokoroUnitTest {

    @Test
    fun readingsEngine_producesExpectedFuriganaAndRomaji() {
        val res = ReadingsEngine.analyze("私は学生です。")
        assertEquals("わたしはがくせいです。", ReadingsEngine.toKanaOnly("私は学生です。"))
        assertEquals("watashi wa gakusei desu.", res.latin)

        val yen = ReadingsEngine.analyze("三百円です。")
        assertEquals("さんびゃくえんです。", ReadingsEngine.toKanaOnly("三百円です。"))
        assertEquals("sanbyaku en desu.", yen.latin)
    }

    @Test
    fun srsScheduler_usesDirectionalKeysAndDeterministicIntervals() {
        val now = 1_700_000_000_000L
        assertEquals("f:student", SrsScheduler.cardKey("student", reverse = false))
        assertEquals("r:student", SrsScheduler.cardKey("student", reverse = true))

        val againCard = SrsScheduler.grade(null, "student", reverse = false, score = 1, nowMs = now)
        assertEquals(0, againCard.repetitions)
        assertEquals(1, againCard.lapses)
        assertEquals(now + 120_000L, againCard.dueAt)

        val good1 = SrsScheduler.grade(null, "student", reverse = false, score = 3, nowMs = now)
        assertEquals(1, good1.repetitions)
        assertEquals(1.0, good1.intervalDays, 0.001)

        val good2 = SrsScheduler.grade(good1, "student", reverse = false, score = 3, nowMs = good1.dueAt)
        assertEquals(2, good2.repetitions)
        assertEquals(3.0, good2.intervalDays, 0.001)

        val easy = SrsScheduler.grade(null, "student", reverse = true, score = 4, nowMs = now)
        assertEquals(4.0, easy.intervalDays, 0.001)
    }

    @Test
    fun srsScheduler_matchesTypedAnswersAcrossMacronsAndScripts() {
        val word = VocabWord(
            id = "travel-w0",
            kanji = "学校",
            kana = "がっこう",
            romaji = "gakkō",
            meaning = LocalizedText(ru = "Школа", uzLatn = "Maktab", en = "School")
        )
        assertTrue(SrsScheduler.matchesAnswer(word, "gakkou", reverse = true, locale = KokoroLocale.EN))
        assertTrue(SrsScheduler.matchesAnswer(word, "がっこう", reverse = true, locale = KokoroLocale.RU))
        assertTrue(SrsScheduler.matchesAnswer(word, "学校", reverse = true, locale = KokoroLocale.UZ))
        assertTrue(SrsScheduler.matchesAnswer(word, "  школа ", reverse = false, locale = KokoroLocale.RU))
        assertFalse(SrsScheduler.matchesAnswer(word, "station", reverse = false, locale = KokoroLocale.EN))
    }

    @Test
    fun srsScheduler_dueQueueOrdersOverdueBeforeNewAndRespectsLimits() {
        val now = 1_700_000_000_000L
        val words = listOf(
            VocabWord("w1", "私", "わたし", "watashi", LocalizedText("Я", "Men", "I")),
            VocabWord("w2", "本", "ほん", "hon", LocalizedText("Книга", "Kitob", "Book")),
            VocabWord("w3", "水", "みず", "mizu", LocalizedText("Вода", "Suv", "Water"))
        )
        val overdueCard = SrsScheduler.grade(null, "w2", reverse = false, score = 1, nowMs = now - 600_000L)
        val futureCard = SrsScheduler.grade(null, "w1", reverse = false, score = 3, nowMs = now)
        val prefs = UserPrefs(dailyNewLimit = 1, dailyReviewLimit = 10, reviewReverse = false)

        val queue = SrsScheduler.dueQueue(
            words = words,
            cardsByKey = mapOf(overdueCard.cardKey to overdueCard, futureCard.cardKey to futureCard),
            events = emptyList(),
            prefs = prefs,
            nowMs = now
        )
        assertEquals(listOf("w2", "w3"), queue.map { it.id })
    }

    @Test
    fun examAndRinAndWritingCatalogs_haveCanonicalCounts() {
        assertEquals(12, ExamCatalog.questions.size)
        assertEquals(4, ExamCatalog.sections.size)
        assertEquals(20, RinAudioCatalog.clips.size)
        assertEquals(10, KanaWritingCatalog.items.size)

        val firstGuide = KanaWritingCatalog.items.first().guides.first()
        assertTrue(KanaStrokeMath.follows(firstGuide, firstGuide))
    }

    @Test
    fun companionDialogueEngine_coversAllCharactersTriggersAndLocalesWithAntiRepeat() {
        val companions = listOf(CompanionChoice.SAKURA, CompanionChoice.AOI, CompanionChoice.YUZU)
        for (comp in companions) {
            for (trigger in CompanionTrigger.entries) {
                for (locale in KokoroLocale.entries) {
                    val line = CompanionDialogueEngine.pick(
                        companion = comp,
                        trigger = trigger,
                        locale = locale,
                        seed = 0,
                        atmosphere = DayAtmosphere.EVENING
                    )
                    assertTrue(
                        "Empty dialogue for $comp / $trigger / $locale",
                        line.text.isNotBlank()
                    )
                }
            }
        }
        // Distinct personalities for same trigger
        val sLine = CompanionDialogueEngine.pick(CompanionChoice.SAKURA, CompanionTrigger.FIRST_LAUNCH, KokoroLocale.EN, seed = 0)
        val aLine = CompanionDialogueEngine.pick(CompanionChoice.AOI, CompanionTrigger.FIRST_LAUNCH, KokoroLocale.EN, seed = 0)
        val yLine = CompanionDialogueEngine.pick(CompanionChoice.YUZU, CompanionTrigger.FIRST_LAUNCH, KokoroLocale.EN, seed = 0)
        assertNotEquals(sLine.text, aLine.text)
        assertNotEquals(sLine.text, yLine.text)
        assertNotEquals(aLine.text, yLine.text)

        // Anti-repeat shifts index when seed collides with lastIndex
        val firstTap = CompanionDialogueEngine.pick(CompanionChoice.SAKURA, CompanionTrigger.TAP_INTERACTION, KokoroLocale.RU, seed = 0)
        val secondTap = CompanionDialogueEngine.pick(
            CompanionChoice.SAKURA,
            CompanionTrigger.TAP_INTERACTION,
            KokoroLocale.RU,
            seed = 0,
            lastIndex = firstTap.variantIndex
        )
        assertNotEquals(firstTap.variantIndex, secondTap.variantIndex)

        // Time-of-day atmosphere boundaries
        assertEquals(DayAtmosphere.MORNING, DayAtmosphere.fromHour(7))
        assertEquals(DayAtmosphere.DAY, DayAtmosphere.fromHour(14))
        assertEquals(DayAtmosphere.EVENING, DayAtmosphere.fromHour(19))
        assertEquals(DayAtmosphere.NIGHT, DayAtmosphere.fromHour(23))
        assertEquals(DayAtmosphere.NIGHT, DayAtmosphere.fromHour(3))
    }

    @Test
    fun gamificationEngine_levelsStreakAndAchievementsWorkAccurately() {
        val lvl1 = GamificationEngine.levelForXp(0)
        assertEquals(1, lvl1.level)
        assertEquals(0f, lvl1.progress, 0.001f)

        val lvl2 = GamificationEngine.levelForXp(100)
        assertEquals(2, lvl2.level)
        assertEquals(0, lvl2.currentLevelXp)

        val lvl12 = GamificationEngine.levelForXp(4500)
        assertEquals(12, lvl12.level)

        // Build 3 consecutive local days ending today
        val tz = TimeZone.getTimeZone("Asia/Tashkent")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.MAY, 15, 14, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val day0 = cal.timeInMillis
        val dayMinus1 = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }.timeInMillis
        val dayMinus2 = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -2) }.timeInMillis

        val attempts = listOf(
            AttemptLogEntity(questionId = "q1", lessonId = "n5-01", correct = true, timestamp = dayMinus2),
            AttemptLogEntity(questionId = "q2", lessonId = "n5-01", correct = true, timestamp = dayMinus1),
            AttemptLogEntity(questionId = "q3", lessonId = "n5-01", correct = true, timestamp = day0)
        )
        val streak = GamificationEngine.computeStreak(attempts, emptyList(), emptyList(), nowMs = day0, tz = tz)
        assertEquals(3, streak.currentStreak)
        assertEquals(3, streak.bestStreak)
        assertTrue(streak.activeToday)
        assertEquals(0, streak.daysSinceLastActive)
        assertEquals(28, streak.calendar28.size)
        assertTrue(streak.calendar28.last().isToday)

        // Achievement evaluation
        val dummyLesson = Lesson(
            id = "n5-01",
            slug = "introductions",
            order = 1,
            status = "ready",
            title = LocalizedText("T", "T", "T"),
            objective = LocalizedText("O", "O", "O"),
            vocabulary = (1..10).map { VocabWord("w$it", "本", "ほん", "hon", LocalizedText("к", "k", "b")) },
            grammar = emptyList(),
            examples = emptyList(),
            checks = emptyList(),
            exercises = listOf(Question("e1", LocalizedText("p", "p", "p"), listOf("a", "b"), 0)),
            quiz = listOf(Question("q1", LocalizedText("p", "p", "p"), listOf("a", "b"), 0)),
            completion = "ok"
        )
        val credits = mapOf(
            "e1" to QuestionCreditEntity("e1", "n5-01", day0),
            "q1" to QuestionCreditEntity("q1", "n5-01", day0)
        )
        val cards = (1..10).map {
            SrsCardEntity("f:w$it", "w$it", false, 1.0, 2.5, 1, 0, day0 + 86_400_000L, day0)
        }
        val reviews = listOf(ReviewEventEntity(cardKey = "f:w1", wordId = "w1", grade = 3, reviewedAt = day0, nextDueAt = day0 + 1000L))
        val exams = listOf(ExamHistoryEntity(score = 10, total = 12, completedAt = day0, sectionSummary = "lexicon:3/3"))

        val earned = GamificationEngine.evaluateAchievements(
            lessons = listOf(dummyLesson),
            creditsByQuestionId = credits,
            srsCards = cards,
            reviewEvents = reviews,
            examHistory = exams,
            streak = streak
        )
        assertTrue(KokoroAchievement.FIRST_LESSON in earned)
        assertTrue(KokoroAchievement.ALL_LESSONS in earned)
        assertTrue(KokoroAchievement.WORDS_10 in earned)
        assertTrue(KokoroAchievement.STREAK_3 in earned)
        assertTrue(KokoroAchievement.FIRST_REVIEW in earned)
        assertTrue(KokoroAchievement.FIRST_EXAM in earned)
        assertFalse(KokoroAchievement.STREAK_30 in earned)
    }
}
