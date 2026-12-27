package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Lesson
import com.example.ui.KokoroUiState
import com.example.ui.components.JapaneseReadingText
import com.example.ui.theme.KokoroIcons
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.NotoSerifJpFamily

private sealed class SearchHit {
    data class LessonHit(val lesson: Lesson) : SearchHit()
    data class WordHit(val lesson: Lesson, val kanji: String, val romaji: String, val meaning: String, val id: String) : SearchHit()
    data class GrammarHit(val lesson: Lesson, val pattern: String, val text: String, val id: String) : SearchHit()
}

@Composable
fun SearchScreen(
    uiState: KokoroUiState,
    onOpenLesson: (Lesson) -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val t = uiState::t
    val locale = uiState.prefs.locale
    var query by remember { mutableStateOf("") }

    val hits = remember(query, uiState.lessons, locale) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            uiState.lessons.map { SearchHit.LessonHit(it) }
        } else {
            val results = mutableListOf<SearchHit>()
            uiState.lessons.forEach { lesson ->
                if (lesson.title.forLocale(locale).lowercase().contains(q) ||
                    lesson.objective.forLocale(locale).lowercase().contains(q)
                ) {
                    results.add(SearchHit.LessonHit(lesson))
                }
                lesson.vocabulary.forEach { w ->
                    if (w.kanji.lowercase().contains(q) ||
                        w.kana.lowercase().contains(q) ||
                        w.romaji.lowercase().contains(q) ||
                        w.meaning.ru.lowercase().contains(q) ||
                        w.meaning.uzLatn.lowercase().contains(q) ||
                        w.meaning.en.lowercase().contains(q)
                    ) {
                        results.add(
                            SearchHit.WordHit(
                                lesson = lesson,
                                kanji = w.kanji,
                                romaji = w.romaji,
                                meaning = w.meaning.forLocale(locale),
                                id = w.id
                            )
                        )
                    }
                }
                lesson.grammar.forEach { g ->
                    if (g.pattern.lowercase().contains(q) ||
                        g.text.forLocale(locale).lowercase().contains(q)
                    ) {
                        results.add(
                            SearchHit.GrammarHit(
                                lesson = lesson,
                                pattern = g.pattern,
                                text = g.text.forLocale(locale),
                                id = g.id
                            )
                        )
                    }
                }
            }
            results
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.paper)
            .imePadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "search_box") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = t("search"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.ink
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text(t("searchPlaceholder")) },
                    leadingIcon = {
                        Icon(
                            imageVector = KokoroIcons.Search,
                            contentDescription = null,
                            tint = colors.soft
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("global_search_input")
                )
            }
        }

        items(
            items = hits,
            key = { hit ->
                when (hit) {
                    is SearchHit.LessonHit -> "l_${hit.lesson.id}"
                    is SearchHit.WordHit -> "w_${hit.id}"
                    is SearchHit.GrammarHit -> "g_${hit.id}"
                }
            }
        ) { hit ->
            val targetLesson = when (hit) {
                is SearchHit.LessonHit -> hit.lesson
                is SearchHit.WordHit -> hit.lesson
                is SearchHit.GrammarHit -> hit.lesson
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.card,
                border = BorderStroke(1.dp, colors.line),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onOpenLesson(targetLesson) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${t("lesson")} ${targetLesson.order} · ${targetLesson.title.forLocale(locale)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.accent
                        )
                        when (hit) {
                            is SearchHit.LessonHit -> {
                                Text(
                                    text = hit.lesson.objective.forLocale(locale),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.ink
                                )
                            }
                            is SearchHit.WordHit -> {
                                JapaneseReadingText(
                                    text = hit.kanji,
                                    prefs = uiState.prefs,
                                    latinOverride = hit.romaji,
                                    fontSize = 18.sp,
                                    fontFamily = NotoSerifJpFamily
                                )
                                Text(
                                    text = hit.meaning,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.ink
                                )
                            }
                            is SearchHit.GrammarHit -> {
                                Text(
                                    text = hit.pattern,
                                    fontFamily = NotoSerifJpFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = colors.ink
                                )
                                Text(
                                    text = hit.text,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.soft
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Icon(
                        imageVector = KokoroIcons.ChevronRight,
                        contentDescription = null,
                        tint = colors.soft,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
