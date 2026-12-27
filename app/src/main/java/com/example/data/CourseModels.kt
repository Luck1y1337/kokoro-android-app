package com.example.data

import com.example.i18n.KokoroLocale
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LocalizedText(
    val ru: String,
    @param:Json(name = "uz-Latn")
    @field:Json(name = "uz-Latn")
    val uzLatn: String,
    val en: String
) {
    fun forLocale(locale: KokoroLocale): String = when (locale) {
        KokoroLocale.RU -> ru
        KokoroLocale.UZ -> uzLatn
        KokoroLocale.EN -> en
    }
}

@JsonClass(generateAdapter = true)
data class VocabWord(
    val id: String,
    val kanji: String,
    val kana: String,
    val romaji: String,
    val meaning: LocalizedText,
    val partOfSpeech: LocalizedText? = null,
    val category: LocalizedText? = null,
    val difficulty: Int = 1,
    val example: ExampleSentence? = null,
    val association: LocalizedText? = null
)

@JsonClass(generateAdapter = true)
data class GrammarDrill(
    val id: String,
    val type: String, // "fill" | "particle" | "builder" | "translate"
    val prompt: LocalizedText,
    val sentence: String = "",
    val options: List<String> = emptyList(),
    val answer: Int = 0,
    val tokens: List<String> = emptyList(),
    val expectedOrder: List<String> = emptyList(),
    val explanation: LocalizedText
)

@JsonClass(generateAdapter = true)
data class GrammarBlock(
    val id: String,
    val pattern: String,
    val text: LocalizedText,
    val structure: String? = null,
    val commonMistake: LocalizedText? = null,
    val drills: List<GrammarDrill> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ExampleSentence(
    val kanji: String,
    val kana: String,
    val romaji: String,
    val meaning: LocalizedText
)

@JsonClass(generateAdapter = true)
data class Question(
    val id: String,
    val prompt: LocalizedText,
    val options: List<String>,
    val answer: Int,
    val grammarId: String? = null,
    val explanation: LocalizedText? = null
)

@JsonClass(generateAdapter = true)
data class Lesson(
    val id: String,
    val slug: String,
    val order: Int,
    val status: String,
    val title: LocalizedText,
    val objective: LocalizedText,
    val vocabulary: List<VocabWord>,
    val grammar: List<GrammarBlock>,
    val examples: List<ExampleSentence>,
    val checks: List<Question> = emptyList(),
    val exercises: List<Question>,
    val quiz: List<Question>,
    val completion: String
)

@JsonClass(generateAdapter = true)
data class CourseData(
    val id: String,
    val level: String,
    val lessons: List<Lesson>
)

@JsonClass(generateAdapter = true)
data class QuestionBinding(
    val grammarId: String? = null,
    val explanation: LocalizedText? = null
)

@JsonClass(generateAdapter = true)
data class WordEnrichment(
    val partOfSpeech: LocalizedText? = null,
    val category: LocalizedText? = null,
    val difficulty: Int = 1,
    val association: LocalizedText? = null
)

@JsonClass(generateAdapter = true)
data class GrammarEnrichment(
    val structure: String? = null,
    val commonMistake: LocalizedText? = null,
    val drills: List<GrammarDrill> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ExtendedCourseOverlay(
    val questionBindings: Map<String, QuestionBinding> = emptyMap(),
    val wordEnrichments: Map<String, WordEnrichment> = emptyMap(),
    val grammarEnrichments: Map<String, GrammarEnrichment> = emptyMap(),
    val extraLessons: List<Lesson> = emptyList()
)
