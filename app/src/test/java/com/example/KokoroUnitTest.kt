package com.example

import com.example.data.AttemptLogEntity
import com.example.data.CompanionChoice
import com.example.data.ExamCatalog
import com.example.data.ExamHistoryEntity
import com.example.data.ExamSetKind
import com.example.data.GrammarMasteryEntity
import com.example.data.KanaStrokeMath
import com.example.data.KanaWritingCatalog
import com.example.data.Lesson
import com.example.data.LocalizedText
import com.example.data.PersonalDeckEntity
import com.example.data.PersonalWordEntity
import com.example.data.Question
import com.example.data.QuestionCreditEntity
import com.example.data.ReviewEventEntity
import com.example.data.RinAudioCatalog
import com.example.data.SrsCardEntity
import com.example.data.UserNoteEntity
import com.example.data.UserPrefs
import com.example.data.VocabWord
import com.example.data.WordTelemetryEntity
import com.example.data.WritingCatalog
import com.example.domain.CollectionsSerializer
import com.example.domain.CompanionDialogueEngine
import com.example.domain.CompanionTrigger
import com.example.domain.DayAtmosphere
import com.example.domain.DifficultWordsEngine
import com.example.domain.GamificationEngine
import com.example.domain.KokoroAchievement
import com.example.domain.KokoroBackupPayload
import com.example.domain.LessonStats
import com.example.domain.ReadingsEngine
import com.example.domain.ReviewAnalytics
import com.example.domain.SrsScheduler
import com.example.domain.StudyPlanEngine
import com.example.domain.StudySessionMode
import com.example.i18n.KokoroLocale
import com.example.i18n.KokoroStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class KokoroUnitTest {

    @Test
    fun localizationCatalog_isCompleteSafeAndPluralizesCorrectly() {
        val keys = KokoroStrings.allKeys()
        assertTrue("Expected > 350 localization keys, got ${keys.size}", keys.size > 350)

        for (key in keys) {
            for (loc in KokoroLocale.entries) {
                val value = KokoroStrings.get(key, loc)
                assertTrue("Blank localization for '$key' in $loc", value.isNotBlank())
                assertNotEquals("Raw key leaked for '$key' in $loc", key, value)
            }
        }

        // Unknown keys must NEVER leak raw technical identifiers
        for (loc in KokoroLocale.entries) {
            val fallback = KokoroStrings.get("nonExistentTechnicalKey_404", loc)
            assertNotEquals("nonExistentTechnicalKey_404", fallback)
            assertTrue(fallback.isNotBlank())
        }

        // Russian grammatical pluralization
        assertEquals("1 слово", KokoroStrings.pluralWords(1, KokoroLocale.RU))
        assertEquals("2 слова", KokoroStrings.pluralWords(2, KokoroLocale.RU))
        assertEquals("5 слов", KokoroStrings.pluralWords(5, KokoroLocale.RU))
        assertEquals("11 слов", KokoroStrings.pluralWords(11, KokoroLocale.RU))
        assertEquals("21 слово", KokoroStrings.pluralWords(21, KokoroLocale.RU))
        assertEquals("1 день", KokoroStrings.pluralDays(1, KokoroLocale.RU))
        assertEquals("3 дня", KokoroStrings.pluralDays(3, KokoroLocale.RU))
        assertEquals("7 дней", KokoroStrings.pluralDays(7, KokoroLocale.RU))
        assertEquals("1 минута", KokoroStrings.pluralMinutes(1, KokoroLocale.RU))
        assertEquals("4 минуты", KokoroStrings.pluralMinutes(4, KokoroLocale.RU))
        assertEquals("15 минут", KokoroStrings.pluralMinutes(15, KokoroLocale.RU))

        // Uzbek & English pluralization
        assertEquals("5 ta so‘z", KokoroStrings.pluralWords(5, KokoroLocale.UZ))
        assertEquals("1 word", KokoroStrings.pluralWords(1, KokoroLocale.EN))
        assertEquals("5 words", KokoroStrings.pluralWords(5, KokoroLocale.EN))
    }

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
    fun examAndRinAndWriting2Catalogs_haveCanonicalIntegrity() {
        // Legacy canonical checks preserved
        assertEquals(12, ExamCatalog.questions.size)
        assertEquals(4, ExamCatalog.sections.size)
        assertEquals(20, RinAudioCatalog.clips.size)
        assertEquals(10, KanaWritingCatalog.items.size)

        // KOKORO 4.7 JLPT Practice Center: 3 full mocks + 4 topic drills
        val fullMocks = ExamCatalog.sets.filter { it.kind == ExamSetKind.FULL_MOCK }
        val topicDrills = ExamCatalog.sets.filter { it.kind == ExamSetKind.TOPIC_DRILL }
        assertEquals(3, fullMocks.size)
        assertEquals(4, topicDrills.size)
        for (set in ExamCatalog.sets) {
            assertTrue("Empty set ${set.id}", set.questions.isNotEmpty())
            assertTrue("Missing localized titleKey ${set.titleKey}", KokoroStrings.hasKey(set.titleKey))
            for (q in set.questions) {
                assertTrue("Invalid answer idx in ${set.id}", q.answer in q.choices.indices)
                assertTrue("Blank prompt in ${set.id}", q.prompt.isNotBlank())
                assertTrue("Blank whyRu in ${set.id}", q.whyRu.isNotBlank())
                assertTrue("Blank whyUz in ${set.id}", q.whyUz.isNotBlank())
                assertTrue("Blank whyEn in ${set.id}", q.whyEn.isNotBlank())
                if (q.audioKey != null) {
                    assertTrue(
                        "Unknown Rin audio key ${q.audioKey}",
                        RinAudioCatalog.clips.any { it.key == q.audioKey }
                    )
                }
            }
        }

        // KOKORO 4.7 Writing Studio 2.0: 46 Hiragana + 46 Katakana + 20 Dakuten/Yoon + 30 Kanji = 142
        assertEquals(46, WritingCatalog.hiragana46.size)
        assertEquals(46, WritingCatalog.katakana46.size)
        assertEquals(20, WritingCatalog.dakutenAndYoon.size)
        assertEquals(30, WritingCatalog.starterKanji30.size)
        assertEquals(142, WritingCatalog.allCharacters.size)

        for (ch in WritingCatalog.allCharacters) {
            assertTrue("Character ${ch.glyph} has no strokes", ch.strokePaths.isNotEmpty())
            for (guide in ch.guides) {
                assertTrue("Sampled guide too short for ${ch.glyph}", guide.size >= 10)
                assertTrue("Self-trace failed for ${ch.glyph}", KanaStrokeMath.follows(guide, guide))
            }
        }
    }

    @Test
    fun studyIntelligence_detectsDifficultWordsComputesForecastAndBuildsLocalizedPlans() {
        val now = 1_700_000_000_000L
        val words = listOf(
            VocabWord("w1", "私", "わたし", "watashi", LocalizedText("Я", "Men", "I")),
            VocabWord("w2", "図書館", "としょかん", "toshokan", LocalizedText("Библиотека", "Kutubxona", "Library"))
        )
        val telemetry = mapOf(
            "w2" to WordTelemetryEntity(
                wordId = "w2",
                wrongCount = 3,
                consecutiveWrong = 2,
                againHardCount = 2,
                avgResponseMs = 9_500L,
                lastWrongAt = now,
                difficultyScore = 16.0
            )
        )
        val difficult = DifficultWordsEngine.difficultWords(words, telemetry, emptyList(), emptyList())
        assertEquals(listOf("w2"), difficult.map { it.first.id })

        val cards = listOf(
            SrsCardEntity("f:w1", "w1", false, 7.0, 2.5, 4, 0, now + 2 * 86_400_000L, now),
            SrsCardEntity("f:w2", "w2", false, 1.0, 2.0, 0, 2, now - 60_000L, now - 120_000L)
        )
        val events = listOf(
            ReviewEventEntity(cardKey = "f:w1", wordId = "w1", grade = 3, reviewedAt = now, nextDueAt = now + 86_400_000L),
            ReviewEventEntity(cardKey = "f:w1", wordId = "w1", grade = 4, reviewedAt = now, nextDueAt = now + 172_800_000L),
            ReviewEventEntity(cardKey = "f:w2", wordId = "w2", grade = 1, reviewedAt = now, nextDueAt = now + 120_000L)
        )
        val snapshot = ReviewAnalytics.compute(cards, events, nowMs = now)
        assertEquals(67, snapshot.retentionPercent)
        assertEquals(1, snapshot.dueTodayCount)
        assertEquals(1, snapshot.masteredCardsCount)
        assertEquals(7, snapshot.forecast7Days.size)
        assertTrue(snapshot.forecast7Days[0].dueCount >= 1)

        val dummyLesson = Lesson(
            id = "n5-01",
            slug = "introductions",
            order = 1,
            status = "ready",
            title = LocalizedText("Знакомство", "Tanishish", "Introductions"),
            objective = LocalizedText("O", "O", "O"),
            vocabulary = words,
            grammar = emptyList(),
            examples = emptyList(),
            checks = emptyList(),
            exercises = emptyList(),
            quiz = emptyList(),
            completion = "ok"
        )
        for (loc in KokoroLocale.entries) {
            for (mode in StudySessionMode.entries) {
                val steps = StudyPlanEngine.buildPlan(
                    mode = mode,
                    currentLesson = dummyLesson,
                    currentLessonStats = LessonStats(
                        count = 0,
                        total = 2,
                        percent = 0,
                        done = false,
                        exercisesDone = false,
                        quizDone = false,
                        knownWords = 0
                    ),
                    dueCount = 4,
                    difficultCount = 1,
                    grammarMastery = emptyMap(),
                    writingMasteredCount = 3,
                    prefs = UserPrefs(locale = loc)
                )
                assertTrue("Empty plan for $mode / $loc", steps.isNotEmpty())
                for (step in steps) {
                    assertTrue("Missing titleKey ${step.titleKey}", KokoroStrings.hasKey(step.titleKey))
                    assertTrue("Blank detail in $step", step.detail.isNotBlank())
                }
            }
        }
    }

    @Test
    fun collectionsSerializer_roundTripsCsvAndJsonAndRejectsCorruptedPayloads() {
        val sampleWords = listOf(
            PersonalWordEntity(
                id = "pw1",
                deckId = "deck1",
                kanji = "猫",
                kana = "ねこ",
                romaji = "neko",
                meaningRu = "Кошка, кот",
                meaningUz = "Mushuk",
                meaningEn = "Cat \"pet\"",
                note = "=SUM(A1:A2)",
                createdAt = 1000L
            )
        )
        val csv = CollectionsSerializer.exportWordsToCsv(sampleWords)
        assertTrue("Formula prefix should be neutralized", csv.contains("'=SUM(A1:A2)"))
        val imported = CollectionsSerializer.importWordsFromCsv(csv, "deck2")
        assertTrue(imported.isSuccess)
        val list = imported.getOrThrow()
        assertEquals(1, list.size)
        assertEquals("猫", list[0].kanji)
        assertEquals("Кошка, кот", list[0].meaningRu)
        assertEquals("Cat \"pet\"", list[0].meaningEn)

        val payload = KokoroBackupPayload(
            formatVersion = 1,
            exportedAt = 1_700_000_000_000L,
            personalDecks = listOf(PersonalDeckEntity("deck1", "Cafe", "Drinks", 1000L)),
            personalWords = sampleWords,
            userNotes = listOf(UserNoteEntity("word:n5-01-w1", "Remember kanji!", 1000L)),
            grammarMastery = listOf(
                GrammarMasteryEntity(
                    grammarId = "g1",
                    favorite = true,
                    attempts = 2,
                    correctCount = 2,
                    mastered = true,
                    lastPracticedAt = 1000L
                )
            )
        )
        val json = CollectionsSerializer.exportBackupJson(payload)
        val parsed = CollectionsSerializer.parseBackupJson(json)
        assertTrue(parsed.isSuccess)
        assertEquals(1, parsed.getOrThrow().personalDecks.size)
        assertEquals(1, parsed.getOrThrow().personalWords.size)
        assertEquals(1, parsed.getOrThrow().userNotes.size)
        assertEquals(1, parsed.getOrThrow().grammarMastery.size)

        // Malformed / corrupted payloads must fail cleanly
        assertTrue(CollectionsSerializer.parseBackupJson("{not valid json").isFailure)
        assertTrue(CollectionsSerializer.parseBackupJson("""{"formatVersion":99}""").isFailure)
        assertTrue(CollectionsSerializer.importWordsFromCsv("", "deck1").isFailure)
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
        val sLine = CompanionDialogueEngine.pick(CompanionChoice.SAKURA, CompanionTrigger.FIRST_LAUNCH, KokoroLocale.EN, seed = 0)
        val aLine = CompanionDialogueEngine.pick(CompanionChoice.AOI, CompanionTrigger.FIRST_LAUNCH, KokoroLocale.EN, seed = 0)
        val yLine = CompanionDialogueEngine.pick(CompanionChoice.YUZU, CompanionTrigger.FIRST_LAUNCH, KokoroLocale.EN, seed = 0)
        assertNotEquals(sLine.text, aLine.text)
        assertNotEquals(sLine.text, yLine.text)
        assertNotEquals(aLine.text, yLine.text)

        val firstTap = CompanionDialogueEngine.pick(CompanionChoice.SAKURA, CompanionTrigger.TAP_INTERACTION, KokoroLocale.RU, seed = 0)
        val secondTap = CompanionDialogueEngine.pick(
            CompanionChoice.SAKURA,
            CompanionTrigger.TAP_INTERACTION,
            KokoroLocale.RU,
            seed = 0,
            lastIndex = firstTap.variantIndex
        )
        assertNotEquals(firstTap.variantIndex, secondTap.variantIndex)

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
            streak = streak,
            masteredGrammarCount = 10
        )
        assertTrue(KokoroAchievement.FIRST_LESSON in earned)
        assertTrue(KokoroAchievement.ALL_LESSONS in earned)
        assertTrue(KokoroAchievement.WORDS_10 in earned)
        assertTrue(KokoroAchievement.STREAK_3 in earned)
        assertTrue(KokoroAchievement.FIRST_REVIEW in earned)
        assertTrue(KokoroAchievement.FIRST_EXAM in earned)
        assertTrue(KokoroAchievement.GRAMMAR_10 in earned)
        assertFalse(KokoroAchievement.STREAK_30 in earned)
    }
}
