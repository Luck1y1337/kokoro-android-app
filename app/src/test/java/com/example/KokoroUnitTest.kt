package com.example

import com.example.data.ExamCatalog
import com.example.data.KanaStrokeMath
import com.example.data.KanaWritingCatalog
import com.example.data.LocalizedText
import com.example.data.RinAudioCatalog
import com.example.data.UserPrefs
import com.example.data.VocabWord
import com.example.domain.ReadingsEngine
import com.example.domain.SrsScheduler
import com.example.i18n.KokoroLocale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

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

        // Exact guide points should pass the stroke evaluator
        val firstGuide = KanaWritingCatalog.items.first().guides.first()
        assertTrue(KanaStrokeMath.follows(firstGuide, firstGuide))
    }
}
