package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.CourseRepository
import com.example.data.KokoroDatabase
import com.example.data.KokoroRepository
import com.example.data.PrefsRepository
import com.example.domain.ProgressCalculator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36]) // Keep pinned to 36; Robolectric 4.16.1 does not support API 37
class ExampleRobolectricTest {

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
    fun roomPersistence_completesLessonReviewsWordAndPersistsState() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, KokoroDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        try {
            val repo = KokoroRepository(
                courseRepository = CourseRepository(context),
                dao = db.kokoroDao(),
                prefsRepository = PrefsRepository(context)
            )
            val lesson1 = repo.getCourse().lessons.first()
            assertEquals("n5-01", lesson1.id)

            // Answer all exercise and quiz questions correctly
            val now = 1_700_000_000_000L
            for (q in lesson1.exercises + lesson1.quiz) {
                repo.recordAnswer(lesson1.id, q.id, correct = true, nowMs = now)
            }
            // Review first word with Good (3)
            val firstWord = lesson1.vocabulary.first()
            repo.commitReview(existing = null, wordId = firstWord.id, reverse = false, score = 3, nowMs = now)
            // Bookmark first word
            repo.toggleBookmark(firstWord.id, currentlyBookmarked = false)

            val credits = repo.credits.first().associateBy { it.questionId }
            val cards = repo.srsCards.first()
            val events = repo.reviewEvents.first()
            val bookmarks = repo.bookmarks.first()

            val stats = ProgressCalculator.lessonStats(
                lesson = lesson1,
                creditsByQuestionId = credits,
                reviewedWordIds = cards.map { it.wordId }.toSet()
            )
            assertTrue(stats.done)
            assertEquals(100, stats.percent)
            assertEquals(1, stats.knownWords)
            assertEquals(1, events.size)
            assertEquals(listOf(firstWord.id), bookmarks.map { it.wordId })

            // Verify Lesson 2 remains 0% (no fabricated progress)
            val lesson2Stats = ProgressCalculator.lessonStats(
                lesson = repo.getCourse().lessons[1],
                creditsByQuestionId = credits,
                reviewedWordIds = cards.map { it.wordId }.toSet()
            )
            assertFalse(lesson2Stats.done)
            assertEquals(0, lesson2Stats.percent)
        } finally {
            db.close()
        }
    }
}
