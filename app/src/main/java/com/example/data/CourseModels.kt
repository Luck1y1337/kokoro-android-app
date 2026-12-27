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
    val meaning: LocalizedText
)

@JsonClass(generateAdapter = true)
data class GrammarBlock(
    val id: String,
    val pattern: String,
    val text: LocalizedText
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
    val answer: Int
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
