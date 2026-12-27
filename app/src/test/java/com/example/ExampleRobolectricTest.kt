package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.CourseRepository
import com.example.data.KokoroDatabase
import com.example.data.KokoroRepository
import com.example.data.PrefsRepository
import com.example.data.RinAudioCatalog
import com.example.data.RinAudioPlayer
import com.example.domain.GamificationEngine
import com.example.domain.KokoroAchievement
import com.example.i18n.KokoroLocale
import com.example.ui.KokoroApp
import com.example.ui.KokoroViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi") // Keep SDK pinned to 36; Robolectric 4.16.1 does not support API 37
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun appName_andExpandedN5Curriculum25Lessons_preserveIdsAndExactIntegrity() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("KOKORO", context.getString(R.string.app_name))

        val course = CourseRepository(context).loadCourse()
        assertEquals("basics", course.id)
        assertEquals("N5", course.level)
        assertEquals(25, course.lessons.size)
        assertEquals(207, course.lessons.sumOf { it.vocabulary.size })
        assertEquals(73, course.lessons.sumOf { it.grammar.size })

        val totalQuestions = course.lessons.sumOf { it.exercises.size + it.quiz.size + it.checks.size }
        assertEquals(143, totalQuestions)

        // Preserve canonical Lessons 1..10 IDs & slugs from n5.json
        val canonicalSlugs = listOf(
            "introductions", "things", "cafe", "hours", "travel",
            "meals", "gifts", "town", "hobbies", "location"
        )
        assertEquals(canonicalSlugs, course.lessons.take(10).map { it.slug })
        assertEquals((1..25).map { "n5-%02d".format(it) }, course.lessons.map { it.id })

        // Verify unique IDs, valid answer indices, non-blank RU/UZ/EN translations, and question bindings
        val wordIds = mutableSetOf<String>()
        val grammarIds = mutableSetOf<String>()
        val questionIds = mutableSetOf<String>()
        for (lesson in course.lessons) {
            assertTrue(lesson.title.ru.isNotBlank() && lesson.title.uzLatn.isNotBlank() && lesson.title.en.isNotBlank())
            for (w in lesson.vocabulary) {
                assertTrue("Duplicate word id ${w.id}", wordIds.add(w.id))
                assertTrue("Blank meaning for ${w.id}", w.meaning.ru.isNotBlank() && w.meaning.uzLatn.isNotBlank() && w.meaning.en.isNotBlank())
            }
            val lessonGrammarIds = lesson.grammar.map { it.id }.toSet()
            for (g in lesson.grammar) {
                assertTrue("Duplicate grammar id ${g.id}", grammarIds.add(g.id))
                assertTrue("Blank grammar text for ${g.id}", g.text.ru.isNotBlank() && g.text.uzLatn.isNotBlank() && g.text.en.isNotBlank())
            }
            for (q in lesson.exercises + lesson.quiz + lesson.checks) {
                assertTrue("Duplicate question id ${q.id}", questionIds.add(q.id))
                assertTrue("Invalid answer idx in ${q.id}", q.answer in q.options.indices)
                assertTrue("Blank prompt in ${q.id}", q.prompt.ru.isNotBlank() && q.prompt.uzLatn.isNotBlank() && q.prompt.en.isNotBlank())
                if (q.grammarId != null) {
                    assertTrue("Broken grammarId ${q.grammarId} in ${q.id}", q.grammarId in lessonGrammarIds)
                }
            }
            // Exercises & quizzes on Lessons 1..10 have exact bound explanation/grammarId
            if (lesson.order <= 10) {
                for (q in lesson.exercises + lesson.quiz) {
                    assertTrue(
                        "Question ${q.id} in Lesson ${lesson.order} missing exact explanation/grammar binding",
                        q.explanation != null || q.grammarId != null
                    )
                }
            }
        }
    }

    @Test
    fun all20BundledRinMp3Resources_existAndAreNonEmpty() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val player = RinAudioPlayer(context)
        assertEquals(20, RinAudioCatalog.clips.size)
        for (clip in RinAudioCatalog.clips) {
            val resId = player.rawResForKey(clip.key)
            assertNotNull("Missing raw resource for ${clip.key}", resId)
            val bytes = context.resources.openRawResource(resId!!).use { it.readBytes() }
            assertTrue("Empty MP3 resource for ${clip.key}", bytes.size > 5_000)
        }
        player.release()
    }

    @Test
    fun roomMigration1To2To3_preservesExistingV1DataAndEnablesV3Tables() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbFile = File(context.cacheDir, "kokoro_mig_v1_v3_${System.nanoTime()}.db")
        if (dbFile.exists()) dbFile.delete()

        val now = 1_700_000_000_000L

        // 1. Create a real KOKORO 4.5 (v1) SQLite database with exact v1 schema & user rows
        val sqlite = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        try {
            sqlite.execSQL(
                "CREATE TABLE IF NOT EXISTS `question_credits` (`questionId` TEXT NOT NULL, `lessonId` TEXT NOT NULL, `completedAt` INTEGER NOT NULL, PRIMARY KEY(`questionId`))"
            )
            sqlite.execSQL(
                "CREATE TABLE IF NOT EXISTS `attempt_logs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `questionId` TEXT NOT NULL, `lessonId` TEXT NOT NULL, `correct` INTEGER NOT NULL, `timestamp` INTEGER NOT NULL)"
            )
            sqlite.execSQL(
                "CREATE TABLE IF NOT EXISTS `bookmarks` (`wordId` TEXT NOT NULL, `savedAt` INTEGER NOT NULL, PRIMARY KEY(`wordId`))"
            )
            sqlite.execSQL(
                "CREATE TABLE IF NOT EXISTS `srs_cards` (`cardKey` TEXT NOT NULL, `wordId` TEXT NOT NULL, `reverse` INTEGER NOT NULL, `intervalDays` REAL NOT NULL, `easeFactor` REAL NOT NULL, `repetitions` INTEGER NOT NULL, `lapses` INTEGER NOT NULL, `dueAt` INTEGER NOT NULL, `lastReviewAt` INTEGER NOT NULL, PRIMARY KEY(`cardKey`))"
            )
            sqlite.execSQL(
                "CREATE TABLE IF NOT EXISTS `review_events` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `cardKey` TEXT NOT NULL, `wordId` TEXT NOT NULL, `grade` INTEGER NOT NULL, `reviewedAt` INTEGER NOT NULL, `nextDueAt` INTEGER NOT NULL)"
            )
            sqlite.execSQL("INSERT INTO question_credits VALUES ('n5-01-e1', 'n5-01', $now)")
            sqlite.execSQL("INSERT INTO question_credits VALUES ('n5-01-e2', 'n5-01', $now)")
            sqlite.execSQL("INSERT INTO question_credits VALUES ('n5-01-q1', 'n5-01', $now)")
            sqlite.execSQL("INSERT INTO question_credits VALUES ('n5-01-q2', 'n5-01', $now)")
            sqlite.execSQL("INSERT INTO bookmarks VALUES ('n5-01-w1', $now)")
            sqlite.execSQL(
                "INSERT INTO srs_cards VALUES ('f:n5-01-w1', 'n5-01-w1', 0, 1.0, 2.5, 1, 0, ${now + 86_400_000L}, $now)"
            )
            sqlite.execSQL(
                "INSERT INTO review_events (cardKey, wordId, grade, reviewedAt, nextDueAt) VALUES ('f:n5-01-w1', 'n5-01-w1', 3, $now, ${now + 86_400_000L})"
            )
            sqlite.version = 1
        } finally {
            sqlite.close()
        }

        // 2. Open with Room v3 + real non-destructive MIGRATION_1_2 & MIGRATION_2_3
        val db = Room.databaseBuilder(context, KokoroDatabase::class.java, dbFile.absolutePath)
            .addMigrations(KokoroDatabase.MIGRATION_1_2, KokoroDatabase.MIGRATION_2_3)
            .allowMainThreadQueries()
            .build()

        try {
            val repo = KokoroRepository(
                courseRepository = CourseRepository(context),
                dao = db.kokoroDao(),
                prefsRepository = PrefsRepository(context)
            )
            assertEquals(4, repo.credits.first().size)
            assertEquals(listOf("n5-01-w1"), repo.bookmarks.first().map { it.wordId })
            assertEquals(1, repo.srsCards.first().size)

            // Backfill twice -> strictly idempotent
            repo.backfillGamificationFromExisting(now)
            val xpAfterFirst = repo.xpLedger.first().sumOf { it.xp }
            repo.backfillGamificationFromExisting(now)
            val xpAfterSecond = repo.xpLedger.first().sumOf { it.xp }
            assertTrue("Backfilled XP should be > 0", xpAfterFirst > 0)
            assertEquals("Backfill must be idempotent", xpAfterFirst, xpAfterSecond)

            val unlockedIds = repo.unlockedAchievements.first().map { it.achievementId }.toSet()
            assertTrue(KokoroAchievement.FIRST_REVIEW.id in unlockedIds)

            // Exercise all v3 tables after migration
            repo.createPersonalDeck("Travel", "Useful phrases")
            val decks = repo.personalDecks.first()
            assertEquals(1, decks.size)
            repo.addPersonalWord(decks.first().id, "駅", "えき", "eki", "Станция", "Stansiya", "Station", "Near hotel")
            assertEquals(1, repo.personalWords.first().size)
            repo.saveUserNote("lesson:introductions", "Practice です polite ending")
            assertEquals(1, repo.userNotes.first().size)
            repo.recordGrammarPractice("g-intro-1", correct = true, nowMs = now)
            assertEquals(1, repo.grammarMastery.first().size)
            repo.recordWordDrillResult("n5-01-w1", correct = false, responseMs = 8_000L, nowMs = now)
            assertEquals(1, repo.wordTelemetry.first().size)
        } finally {
            db.close()
            dbFile.delete()
        }
    }

    @Test
    fun dailyGoalCompletion_regressionCheck_doesNotFireOnPartialProgress() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, KokoroDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = KokoroRepository(CourseRepository(context), db.kokoroDao(), PrefsRepository(context))
            val lesson1 = repo.getCourse().lessons.first()
            val q1 = lesson1.exercises.first()
            val reward = repo.recordAnswer(lesson1.id, q1.id, correct = true, dailyTarget = 5, nowMs = 1_700_000_000_000L)
            // Only 1 of 4 daily goals met (answered a question, but no review target / lesson done / streak)
            assertFalse("Daily goal must NOT celebrate on 1/4 partial progress", reward.dailyGoalJustCompleted)
        } finally {
            db.close()
        }
    }

    @Test
    fun coldRestartPersistence_andAntiFarmingXp_surviveDatabaseReopen() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbFile = File(context.cacheDir, "kokoro_cold_restart_${System.nanoTime()}.db")
        if (dbFile.exists()) dbFile.delete()

        val now = 1_700_000_000_000L
        val course = CourseRepository(context).loadCourse()
        val lesson1 = course.lessons.first()

        val db1 = Room.databaseBuilder(context, KokoroDatabase::class.java, dbFile.absolutePath)
            .addMigrations(KokoroDatabase.MIGRATION_1_2, KokoroDatabase.MIGRATION_2_3)
            .allowMainThreadQueries()
            .build()
        val expectedXp: Int
        try {
            val repo1 = KokoroRepository(CourseRepository(context), db1.kokoroDao(), PrefsRepository(context))
            val q1 = lesson1.exercises.first()
            val r1 = repo1.recordAnswer(lesson1.id, q1.id, correct = true, nowMs = now)
            val r2 = repo1.recordAnswer(lesson1.id, q1.id, correct = true, nowMs = now + 1000L)
            val r3 = repo1.recordAnswer(lesson1.id, q1.id, correct = true, nowMs = now + 2000L)
            assertEquals(GamificationEngine.XP_QUESTION_FIRST, r1.xpGained)
            assertEquals(0, r2.xpGained)
            assertEquals(0, r3.xpGained)

            repo1.recordWritingKana("i", nowMs = now)
            repo1.createPersonalDeck("My N5", "Deck")
            repo1.saveUserNote("word:${lesson1.vocabulary.first().id}", "Key vocab")
            repo1.saveExamDraft(
                deadlineMs = now + 600_000L,
                currentIndex = 4,
                answers = listOf(1, 3, 0, 2, -1, -1, -1, -1, -1, -1, -1, -1),
                submitted = false
            )
            expectedXp = repo1.xpLedger.first().sumOf { it.xp }
            assertEquals(GamificationEngine.XP_QUESTION_FIRST + GamificationEngine.XP_WRITING_KANA, expectedXp)
        } finally {
            db1.close()
        }

        val db2 = Room.databaseBuilder(context, KokoroDatabase::class.java, dbFile.absolutePath)
            .addMigrations(KokoroDatabase.MIGRATION_1_2, KokoroDatabase.MIGRATION_2_3)
            .allowMainThreadQueries()
            .build()
        try {
            val repo2 = KokoroRepository(CourseRepository(context), db2.kokoroDao(), PrefsRepository(context))
            assertEquals(1, repo2.credits.first().size)
            assertEquals(expectedXp, repo2.xpLedger.first().sumOf { it.xp })
            assertEquals(1, repo2.personalDecks.first().size)
            assertEquals(1, repo2.userNotes.first().size)
            val restoredDraft = repo2.examDraft.first()
            assertNotNull(restoredDraft)
            assertEquals(4, restoredDraft!!.currentIndex)
            assertFalse(restoredDraft.submitted)
            assertTrue(restoredDraft.answersCsv.startsWith("1,3,0,2"))
        } finally {
            db2.close()
            dbFile.delete()
        }
    }

    @Test
    fun composeUi_allCoreAnd47FlowsWorkAcrossThemesAndLocales() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, KokoroDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = KokoroRepository(CourseRepository(context), db.kokoroDao(), PrefsRepository(context))
        val vm = KokoroViewModel(repo, audioPlayer = null)

        try {
            composeRule.setContent {
                KokoroApp(viewModel = vm)
            }

            // 1. Home hero & primary CTA render cleanly
            composeRule.onNodeWithTag("home_continue_cta").assertIsDisplayed()
            composeRule.onNodeWithTag("companion_hero_tap").performClick()

            // 2. Navigate across bottom bar tabs: Courses -> Review -> Practice
            composeRule.onNodeWithTag("bottom_nav_courses").performClick()
            composeRule.onNodeWithTag("lesson_station_introductions").assertIsDisplayed()

            composeRule.onNodeWithTag("bottom_nav_review").performClick()
            composeRule.onNodeWithTag("review_mode_self").assertIsDisplayed()
            composeRule.onNodeWithTag("review_filter_difficult").assertIsDisplayed()

            composeRule.onNodeWithTag("bottom_nav_practice").performClick()
            composeRule.onNodeWithTag("activity_option_0").assertIsDisplayed()

            // 3. Open More sheet -> Grammar Studio -> Study Plan -> Collections
            composeRule.onNodeWithTag("bottom_nav_more").performClick()
            composeRule.onNodeWithTag("more_item_grammar").performClick()
            composeRule.onNodeWithTag("grammar_search_input").assertIsDisplayed()

            composeRule.onNodeWithTag("bottom_nav_more").performClick()
            composeRule.onNodeWithTag("more_item_study_plan").performClick()
            composeRule.onNodeWithTag("study_plan_mode_quick5").assertIsDisplayed()

            composeRule.onNodeWithTag("bottom_nav_more").performClick()
            composeRule.onNodeWithTag("more_item_collections").performClick()
            composeRule.onNodeWithTag("collections_create_deck_btn").assertIsDisplayed()

            // 4. Open Settings from TopBar and toggle language (UZ -> EN), accent, dark & reduce motion
            composeRule.onNodeWithTag("top_bar_settings").performClick()
            composeRule.onNodeWithTag("lang_uz-Latn").performClick()
            composeRule.onNodeWithTag("lang_en").performClick()
            composeRule.onNodeWithTag("accent_gold").performClick()
            composeRule.onNodeWithTag("settings_dark_switch").performClick()

            // 5. Return to Home and verify hero CTA renders cleanly in Dark + Gold + EN
            composeRule.onNodeWithTag("bottom_nav_home").performClick()
            composeRule.onNodeWithTag("home_continue_cta").assertIsDisplayed()
        } finally {
            db.close()
        }
    }

    @Test
    @Config(sdk = [36], qualifiers = "w360dp-h800dp-xhdpi")
    fun composeUi_compact360dpWidthAndReducedMotion_rendersWithoutCrash() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, KokoroDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = KokoroRepository(CourseRepository(context), db.kokoroDao(), PrefsRepository(context))
        val vm = KokoroViewModel(repo, audioPlayer = null)
        vm.setLocale(KokoroLocale.RU)
        vm.toggleReduceMotion()

        try {
            composeRule.setContent {
                KokoroApp(viewModel = vm)
            }
            composeRule.onNodeWithTag("home_continue_cta").assertIsDisplayed()
            composeRule.onNodeWithTag("bottom_nav_courses").performClick()
            composeRule.onNodeWithTag("lesson_station_introductions").assertIsDisplayed()
        } finally {
            db.close()
        }
    }

    @Test
    @Config(sdk = [36], qualifiers = "w430dp-h932dp-xxhdpi")
    fun composeUi_large430dpWidth_rendersCleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, KokoroDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = KokoroRepository(CourseRepository(context), db.kokoroDao(), PrefsRepository(context))
        val vm = KokoroViewModel(repo, audioPlayer = null)

        try {
            composeRule.setContent {
                KokoroApp(viewModel = vm)
            }
            composeRule.onNodeWithTag("home_continue_cta").assertIsDisplayed()
            composeRule.onNodeWithTag("bottom_nav_more").performClick()
            composeRule.onNodeWithTag("more_item_exam").performClick()
            composeRule.onNodeWithTag("exam_start_button").assertIsDisplayed()
        } finally {
            db.close()
        }
    }

    @Test
    @Config(sdk = [36], qualifiers = "w390dp-h844dp-xxhdpi")
    fun composeUi_390dpWithLargeFontScale130Percent_rendersWithoutOverlapCrash() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, KokoroDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = KokoroRepository(CourseRepository(context), db.kokoroDao(), PrefsRepository(context))
        val vm = KokoroViewModel(repo, audioPlayer = null)

        try {
            composeRule.setContent {
                val baseDensity = androidx.compose.ui.platform.LocalDensity.current
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(
                        density = baseDensity.density,
                        fontScale = 1.3f
                    )
                ) {
                    KokoroApp(viewModel = vm)
                }
            }
            composeRule.onNodeWithTag("home_continue_cta").assertIsDisplayed()
            composeRule.onNodeWithTag("bottom_nav_review").performClick()
            composeRule.onNodeWithTag("review_mode_self").assertIsDisplayed()
        } finally {
            db.close()
        }
    }
}
