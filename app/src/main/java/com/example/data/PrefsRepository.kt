package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.i18n.KokoroLocale
import com.example.ui.theme.KokoroAccent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class CompanionChoice(val key: String) {
    SAKURA("sakura"),
    AOI("aoi"),
    YUZU("yuzu"),
    HIDE("hide");

    companion object {
        fun fromKey(key: String): CompanionChoice =
            entries.firstOrNull { it.key == key } ?: SAKURA
    }
}

enum class CompanionCharm(
    val key: String,
    val symbol: String,
    val requiredLessons: Int,
    val requiredStreak: Int = 0
) {
    PLAIN("plain", "", 0),
    SAKURA("sakura", "✿", 1),
    STAR("star", "★", 2),
    MOON("moon", "☾", 3),
    TORII("charmTorii", "鳥", 5),
    BLOSSOM("charmStreak", "陽", 0, requiredStreak = 7),
    FUJI("charmFuji", "富", 10);

    fun isUnlocked(completedLessons: Int, bestStreak: Int): Boolean {
        if (requiredStreak > 0) return bestStreak >= requiredStreak
        return completedLessons >= requiredLessons
    }

    companion object {
        fun fromKey(key: String): CompanionCharm =
            entries.firstOrNull { it.key == key } ?: PLAIN
    }
}

enum class ReviewMode(val key: String) {
    CHOICE("choice"),
    TYPE("type"),
    SELF("self");

    companion object {
        fun fromKey(key: String): ReviewMode =
            entries.firstOrNull { it.key == key } ?: CHOICE
    }
}

data class UserPrefs(
    val locale: KokoroLocale = KokoroLocale.RU,
    val dark: Boolean = false,
    val accent: KokoroAccent = KokoroAccent.RED,
    val friend: CompanionChoice = CompanionChoice.SAKURA,
    val charm: CompanionCharm = CompanionCharm.PLAIN,
    val showFurigana: Boolean = true,
    val showRomaji: Boolean = true,
    val kanaOnly: Boolean = false,
    val reduceMotion: Boolean = false,
    val dailyTarget: Int = 8,
    val dailyNewLimit: Int = 10,
    val dailyReviewLimit: Int = 40,
    val reviewReverse: Boolean = false,
    val reviewMode: ReviewMode = ReviewMode.CHOICE,
    val currentLessonSlug: String = "introductions",
    val hasLaunchedBefore: Boolean = false
)

private val Context.kokoroPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "kokoro_prefs")

class PrefsRepository(private val context: Context) {
    private object Keys {
        val LANG = stringPreferencesKey("lang")
        val DARK = booleanPreferencesKey("dark")
        val ACCENT = stringPreferencesKey("accent")
        val FRIEND = stringPreferencesKey("friend")
        val CHARM = stringPreferencesKey("charm")
        val SHOW_FURIGANA = booleanPreferencesKey("show_furigana")
        val SHOW_ROMAJI = booleanPreferencesKey("show_romaji")
        val KANA_ONLY = booleanPreferencesKey("kana_only")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val DAILY_TARGET = intPreferencesKey("daily_target")
        val DAILY_NEW_LIMIT = intPreferencesKey("daily_new_limit")
        val DAILY_REVIEW_LIMIT = intPreferencesKey("daily_review_limit")
        val REVIEW_REVERSE = booleanPreferencesKey("review_reverse")
        val REVIEW_MODE = stringPreferencesKey("review_mode")
        val CURRENT_LESSON_SLUG = stringPreferencesKey("current_lesson_slug")
        val HAS_LAUNCHED_BEFORE = booleanPreferencesKey("has_launched_before")
    }

    val prefs: Flow<UserPrefs> = context.kokoroPrefsDataStore.data.map { p ->
        UserPrefs(
            locale = KokoroLocale.fromCode(p[Keys.LANG] ?: KokoroLocale.RU.code),
            dark = p[Keys.DARK] ?: false,
            accent = KokoroAccent.fromKey(p[Keys.ACCENT] ?: KokoroAccent.RED.key),
            friend = CompanionChoice.fromKey(p[Keys.FRIEND] ?: CompanionChoice.SAKURA.key),
            charm = CompanionCharm.fromKey(p[Keys.CHARM] ?: CompanionCharm.PLAIN.key),
            showFurigana = p[Keys.SHOW_FURIGANA] ?: true,
            showRomaji = p[Keys.SHOW_ROMAJI] ?: true,
            kanaOnly = p[Keys.KANA_ONLY] ?: false,
            reduceMotion = p[Keys.REDUCE_MOTION] ?: false,
            dailyTarget = (p[Keys.DAILY_TARGET] ?: 8).coerceIn(1, 50),
            dailyNewLimit = (p[Keys.DAILY_NEW_LIMIT] ?: 10).coerceIn(1, 50),
            dailyReviewLimit = (p[Keys.DAILY_REVIEW_LIMIT] ?: 40).coerceIn(5, 150),
            reviewReverse = p[Keys.REVIEW_REVERSE] ?: false,
            reviewMode = ReviewMode.fromKey(p[Keys.REVIEW_MODE] ?: ReviewMode.CHOICE.key),
            currentLessonSlug = p[Keys.CURRENT_LESSON_SLUG] ?: "introductions",
            hasLaunchedBefore = p[Keys.HAS_LAUNCHED_BEFORE] ?: false
        )
    }

    suspend fun update(transform: (UserPrefs) -> UserPrefs) {
        context.kokoroPrefsDataStore.edit { mutable ->
            val current = UserPrefs(
                locale = KokoroLocale.fromCode(mutable[Keys.LANG] ?: KokoroLocale.RU.code),
                dark = mutable[Keys.DARK] ?: false,
                accent = KokoroAccent.fromKey(mutable[Keys.ACCENT] ?: KokoroAccent.RED.key),
                friend = CompanionChoice.fromKey(mutable[Keys.FRIEND] ?: CompanionChoice.SAKURA.key),
                charm = CompanionCharm.fromKey(mutable[Keys.CHARM] ?: CompanionCharm.PLAIN.key),
                showFurigana = mutable[Keys.SHOW_FURIGANA] ?: true,
                showRomaji = mutable[Keys.SHOW_ROMAJI] ?: true,
                kanaOnly = mutable[Keys.KANA_ONLY] ?: false,
                reduceMotion = mutable[Keys.REDUCE_MOTION] ?: false,
                dailyTarget = (mutable[Keys.DAILY_TARGET] ?: 8).coerceIn(1, 50),
                dailyNewLimit = (mutable[Keys.DAILY_NEW_LIMIT] ?: 10).coerceIn(1, 50),
                dailyReviewLimit = (mutable[Keys.DAILY_REVIEW_LIMIT] ?: 40).coerceIn(5, 150),
                reviewReverse = mutable[Keys.REVIEW_REVERSE] ?: false,
                reviewMode = ReviewMode.fromKey(mutable[Keys.REVIEW_MODE] ?: ReviewMode.CHOICE.key),
                currentLessonSlug = mutable[Keys.CURRENT_LESSON_SLUG] ?: "introductions",
                hasLaunchedBefore = mutable[Keys.HAS_LAUNCHED_BEFORE] ?: false
            )
            val next = transform(current)
            mutable[Keys.LANG] = next.locale.code
            mutable[Keys.DARK] = next.dark
            mutable[Keys.ACCENT] = next.accent.key
            mutable[Keys.FRIEND] = next.friend.key
            mutable[Keys.CHARM] = next.charm.key
            mutable[Keys.SHOW_FURIGANA] = next.showFurigana
            mutable[Keys.SHOW_ROMAJI] = next.showRomaji
            mutable[Keys.KANA_ONLY] = next.kanaOnly
            mutable[Keys.REDUCE_MOTION] = next.reduceMotion
            mutable[Keys.DAILY_TARGET] = next.dailyTarget
            mutable[Keys.DAILY_NEW_LIMIT] = next.dailyNewLimit
            mutable[Keys.DAILY_REVIEW_LIMIT] = next.dailyReviewLimit
            mutable[Keys.REVIEW_REVERSE] = next.reviewReverse
            mutable[Keys.REVIEW_MODE] = next.reviewMode.key
            mutable[Keys.CURRENT_LESSON_SLUG] = next.currentLessonSlug
            mutable[Keys.HAS_LAUNCHED_BEFORE] = next.hasLaunchedBefore
        }
    }
}
