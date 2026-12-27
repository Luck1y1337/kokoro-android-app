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
import com.example.domain.ProgressCalculator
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
    fun appName_andCanonicalN5Dataset_matchExactCounts() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("KOKORO", context.getString(R.string.app_name))

        val course = CourseRepository(context).loadCourse()
        assertEquals("basics", course.id)
        assertEquals("N5", course.level)
        assertEquals(10, course.lessons.size)
        assertEquals(85, course.lessons.sumOf { it.vocabulary.size })
        assertEquals(46, course.lessons.sumOf { it.grammar.size })
        assertEquals(20, course.lessons.sumOf { it.exercises.size })
        assertEquals(20, course.lessons.sumOf { it.quiz.size })
        assertEquals(28, course.lessons.sumOf { it.checks.size })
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
    fun roomMigration1To2_preservesExistingV1DataAndBackfillsGamification() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbFile = File(context.cacheDir, "kokoro_mig_test_${System.nanoTime()}.db")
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

        // 2. Open with Room v2 + real MIGRATION_1_2 (non-destructive)
        val db = Room.databaseBuilder(context, KokoroDatabase::class.java, dbFile.absolutePath)
            .addMigrations(KokoroDatabase.MIGRATION_1_2)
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

            // Backfill twice to verify strict idempotency (no double-awarded XP!)
            repo.backfillGamificationFromExisting(now)
            val xpAfterFirst = repo.xpLedger.first().sumOf { it.xp }
            repo.backfillGamificationFromExisting(now)
            val xpAfterSecond = repo.xpLedger.first().sumOf { it.xp }
            assertTrue("Backfilled XP should be > 0", xpAfterFirst > 0)
            assertEquals("Backfill must be idempotent", xpAfterFirst, xpAfterSecond)

            val unlockedIds = repo.unlockedAchievements.first().map { it.achievementId }.toSet()
            assertTrue(KokoroAchievement.FIRST_REVIEW.id in unlockedIds)
        } finally {
            db.close()
            dbFile.delete()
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

        // Session 1: write real study data + exam draft + writing kana
        val db1 = Room.databaseBuilder(context, KokoroDatabase::class.java, dbFile.absolutePath)
            .addMigrations(KokoroDatabase.MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()
        val expectedXp: Int
        try {
            val repo1 = KokoroRepository(CourseRepository(context), db1.kokoroDao(), PrefsRepository(context))
            val q1 = lesson1.exercises.first()
            // Answer same question 3 times -> anti-farming ensures XP awarded only once
            val r1 = repo1.recordAnswer(lesson1.id, q1.id, correct = true, nowMs = now)
            val r2 = repo1.recordAnswer(lesson1.id, q1.id, correct = true, nowMs = now + 1000L)
            val r3 = repo1.recordAnswer(lesson1.id, q1.id, correct = true, nowMs = now + 2000L)
            assertEquals(GamificationEngine.XP_QUESTION_FIRST, r1.xpGained)
            assertEquals(0, r2.xpGained)
            assertEquals(0, r3.xpGained)

            repo1.recordWritingKana("i", nowMs = now)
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

        // Session 2: cold reopen from disk
        val db2 = Room.databaseBuilder(context, KokoroDatabase::class.java, dbFile.absolutePath)
            .addMigrations(KokoroDatabase.MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()
        try {
            val repo2 = KokoroRepository(CourseRepository(context), db2.kokoroDao(), PrefsRepository(context))
            assertEquals(1, repo2.credits.first().size)
            assertEquals(expectedXp, repo2.xpLedger.first().sumOf { it.xp })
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
    fun composeUi_homeNavigationCompanionAndSettingsFlowsWork() {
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

            composeRule.onNodeWithTag("bottom_nav_practice").performClick()
            composeRule.onNodeWithTag("activity_option_0").assertIsDisplayed()

            // 3. Open Settings from TopBar and toggle theme, accent & language
            composeRule.onNodeWithTag("top_bar_settings").performClick()
            composeRule.onNodeWithTag("lang_en").performClick()
            composeRule.onNodeWithTag("accent_gold").performClick()
            composeRule.onNodeWithTag("settings_dark_switch").performClick()

            // 4. Return to Home and verify hero CTA renders cleanly in Dark + Gold + EN
            composeRule.onNodeWithTag("bottom_nav_home").performClick()
            composeRule.onNodeWithTag("home_continue_cta").assertIsDisplayed()
        } finally {
            db.close()
        }
    }
}
