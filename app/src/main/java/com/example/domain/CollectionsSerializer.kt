package com.example.domain

import com.example.data.BookmarkEntity
import com.example.data.ExamHistoryEntity
import com.example.data.GrammarMasteryEntity
import com.example.data.PersonalDeckEntity
import com.example.data.PersonalWordEntity
import com.example.data.QuestionCreditEntity
import com.example.data.SrsCardEntity
import com.example.data.UnlockedAchievementEntity
import com.example.data.UserNoteEntity
import com.example.data.WordTelemetryEntity
import com.example.data.XpLedgerEntity
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.UUID

@JsonClass(generateAdapter = true)
data class KokoroBackupPayload(
    val formatVersion: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val credits: List<QuestionCreditEntity> = emptyList(),
    val bookmarks: List<BookmarkEntity> = emptyList(),
    val srsCards: List<SrsCardEntity> = emptyList(),
    val xpLedger: List<XpLedgerEntity> = emptyList(),
    val unlockedAchievements: List<UnlockedAchievementEntity> = emptyList(),
    val examHistory: List<ExamHistoryEntity> = emptyList(),
    val wordTelemetry: List<WordTelemetryEntity> = emptyList(),
    val grammarMastery: List<GrammarMasteryEntity> = emptyList(),
    val personalDecks: List<PersonalDeckEntity> = emptyList(),
    val personalWords: List<PersonalWordEntity> = emptyList(),
    val userNotes: List<UserNoteEntity> = emptyList()
)

/**
 * Pure Kotlin CSV & JSON serializer/validator for Personal Collections & Local Progress Backups.
 * Safely escapes CSV formula injection characters and strictly validates imported files.
 */
object CollectionsSerializer {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val backupAdapter = moshi.adapter(KokoroBackupPayload::class.java).indent("  ")

    fun exportWordsToCsv(words: List<PersonalWordEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("kanji,kana,romaji,meaning_ru,meaning_uz,meaning_en,note")
        for (w in words) {
            sb.append(escapeCsv(w.kanji)).append(',')
                .append(escapeCsv(w.kana)).append(',')
                .append(escapeCsv(w.romaji)).append(',')
                .append(escapeCsv(w.meaningRu)).append(',')
                .append(escapeCsv(w.meaningUz)).append(',')
                .append(escapeCsv(w.meaningEn)).append(',')
                .append(escapeCsv(w.note))
                .appendLine()
        }
        return sb.toString()
    }

    fun importWordsFromCsv(
        csvText: String,
        deckId: String,
        nowMs: Long = System.currentTimeMillis()
    ): Result<List<PersonalWordEntity>> {
        val lines = csvText.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toList()
        if (lines.isEmpty()) {
            return Result.failure(IllegalArgumentException("Empty CSV"))
        }
        val startIdx = if (lines.first().lowercase().contains("kanji") && lines.first().contains(",")) 1 else 0
        val parsed = mutableListOf<PersonalWordEntity>()
        for (i in startIdx until lines.size) {
            val cols = parseCsvLine(lines[i])
            if (cols.size < 2) continue
            val kanji = cols.getOrElse(0) { "" }.trim()
            val kana = cols.getOrElse(1) { "" }.trim().ifBlank { kanji }
            val romaji = cols.getOrElse(2) { "" }.trim()
            val ru = cols.getOrElse(3) { "" }.trim()
            val uz = cols.getOrElse(4) { "" }.trim().ifBlank { ru }
            val en = cols.getOrElse(5) { "" }.trim().ifBlank { ru.ifBlank { uz } }
            val note = cols.getOrElse(6) { "" }.trim()
            if (kanji.isBlank() && kana.isBlank()) continue
            if (ru.isBlank() && uz.isBlank() && en.isBlank()) continue
            parsed.add(
                PersonalWordEntity(
                    id = "pw_${UUID.randomUUID().toString().take(12)}",
                    deckId = deckId,
                    kanji = kanji.ifBlank { kana },
                    kana = kana,
                    romaji = romaji,
                    meaningRu = ru.ifBlank { en },
                    meaningUz = uz.ifBlank { en },
                    meaningEn = en.ifBlank { ru },
                    note = note,
                    createdAt = nowMs + i
                )
            )
        }
        return if (parsed.isEmpty()) {
            Result.failure(IllegalArgumentException("No valid word rows found"))
        } else {
            Result.success(parsed)
        }
    }

    fun exportBackupJson(payload: KokoroBackupPayload): String = backupAdapter.toJson(payload)

    fun parseBackupJson(jsonText: String): Result<KokoroBackupPayload> {
        return runCatching {
            val trimmed = jsonText.trim()
            require(trimmed.startsWith("{") && trimmed.endsWith("}")) { "Invalid JSON envelope" }
            val payload = requireNotNull(backupAdapter.fromJson(trimmed)) { "Null backup payload" }
            require(payload.formatVersion == 1) { "Unsupported backup version: ${payload.formatVersion}" }
            payload
        }
    }

    private fun escapeCsv(raw: String): String {
        val safe = if (raw.isNotEmpty() && raw[0] in charArrayOf('=', '+', '-', '@')) "'$raw" else raw
        return if (safe.contains(',') || safe.contains('"') || safe.contains('\n')) {
            "\"${safe.replace("\"", "\"\"")}\""
        } else {
            safe
        }
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val cur = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                inQuotes && ch == '"' -> {
                    if (i + 1 < line.length && line[i + 1] == '"') {
                        cur.append('"')
                        i++
                    } else {
                        inQuotes = false
                    }
                }
                !inQuotes && ch == '"' -> inQuotes = true
                !inQuotes && ch == ',' -> {
                    result.add(cur.toString())
                    cur.clear()
                }
                else -> cur.append(ch)
            }
            i++
        }
        result.add(cur.toString())
        return result
    }
}
