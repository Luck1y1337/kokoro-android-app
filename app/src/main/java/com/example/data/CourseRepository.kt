package com.example.data

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

/**
 * Loads canonical assets/n5.json (Lessons 1-10, 100% preserved IDs/slugs) and merges
 * assets/n5_extended.json (question-explanation bindings, vocabulary enrichments,
 * grammar drills, and Lessons 11-25 for a complete 25-lesson N5 curriculum).
 */
class CourseRepository(private val context: Context) {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    @Volatile
    private var cached: CourseData? = null

    fun loadCourse(): CourseData {
        cached?.let { return it }
        val baseJson = context.assets.open("n5.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val courseAdapter = moshi.adapter(CourseData::class.java)
        val base = requireNotNull(courseAdapter.fromJson(baseJson)) { "Failed to parse n5.json" }

        val overlay = runCatching {
            val extJson = context.assets.open("n5_extended.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            moshi.adapter(ExtendedCourseOverlay::class.java).fromJson(extJson)
        }.getOrNull()

        val merged = if (overlay == null) {
            base
        } else {
            val enrichedBase = base.lessons.map { lesson ->
                val enrichedVocab = lesson.vocabulary.map { w ->
                    val enr = overlay.wordEnrichments[w.id]
                    val exampleFromLesson = w.example ?: lesson.examples.firstOrNull {
                        it.kanji.contains(w.kanji) || it.kana.contains(w.kana)
                    }
                    if (enr != null) {
                        w.copy(
                            partOfSpeech = enr.partOfSpeech ?: w.partOfSpeech,
                            category = enr.category ?: w.category,
                            difficulty = enr.difficulty,
                            association = enr.association ?: w.association,
                            example = exampleFromLesson
                        )
                    } else {
                        w.copy(example = exampleFromLesson)
                    }
                }
                val enrichedGrammar = lesson.grammar.map { g ->
                    val enr = overlay.grammarEnrichments[g.id]
                    if (enr != null) {
                        g.copy(
                            structure = enr.structure ?: g.structure,
                            commonMistake = enr.commonMistake ?: g.commonMistake,
                            drills = if (enr.drills.isNotEmpty()) enr.drills else g.drills
                        )
                    } else g
                }
                fun bindQuestion(q: Question): Question {
                    val b = overlay.questionBindings[q.id]
                    return if (b != null) {
                        q.copy(
                            grammarId = b.grammarId ?: q.grammarId,
                            explanation = b.explanation ?: q.explanation
                        )
                    } else q
                }
                lesson.copy(
                    vocabulary = enrichedVocab,
                    grammar = enrichedGrammar,
                    checks = lesson.checks.map(::bindQuestion),
                    exercises = lesson.exercises.map(::bindQuestion),
                    quiz = lesson.quiz.map(::bindQuestion)
                )
            }

            val combinedLessons = (enrichedBase + overlay.extraLessons)
                .distinctBy { it.id }
                .sortedBy { it.order }

            base.copy(lessons = combinedLessons)
        }

        cached = merged
        return merged
    }
}
