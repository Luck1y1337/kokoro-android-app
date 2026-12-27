package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Lesson
import com.example.ui.KokoroUiState
import com.example.ui.components.JapaneseReadingText
import com.example.ui.components.KokoroBannerHeader
import com.example.ui.components.KokoroPanel
import com.example.ui.components.KokoroPrimaryButton
import com.example.ui.theme.KokoroThemeTokens

@Composable
fun VocabularyScreen(
    uiState: KokoroUiState,
    onToggleBookmark: (String) -> Unit,
    onOpenReview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    var query by rememberSaveable { mutableStateOf("") }
    var onlySaved by rememberSaveable { mutableStateOf(false) }
    var selectedLessonSlug by rememberSaveable { mutableStateOf<String?>(null) }

    val filtered = remember(uiState.lessons, uiState.bookmarkedWordIds, query, onlySaved, selectedLessonSlug) {
        val q = query.trim().lowercase()
        uiState.lessons
            .filter { selectedLessonSlug == null || it.slug == selectedLessonSlug }
            .flatMap { lesson -> lesson.vocabulary.map { lesson to it } }
            .filter { (_, word) -> !onlySaved || word.id in uiState.bookmarkedWordIds }
            .filter { (_, word) ->
                if (q.isEmpty()) true
                else word.kanji.lowercase().contains(q) ||
                    word.kana.lowercase().contains(q) ||
                    word.romaji.lowercase().contains(q) ||
                    word.meaning.ru.lowercase().contains(q) ||
                    word.meaning.uzLatn.lowercase().contains(q) ||
                    word.meaning.en.lowercase().contains(q)
            }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 820.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            KokoroBannerHeader(
                title = uiState.t("words"),
                subtitle = "${uiState.t("all")} · ${uiState.allWords.size}"
            )

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(uiState.t("search")) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Close, contentDescription = uiState.t("clear"))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(15.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vocab_search_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !onlySaved,
                    onClick = { onlySaved = false },
                    label = { Text("${uiState.t("all")} (${uiState.allWords.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.tint,
                        selectedLabelColor = colors.accent
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                FilterChip(
                    selected = onlySaved,
                    onClick = { onlySaved = true },
                    label = { Text("${uiState.t("saved")} (${uiState.bookmarkedWordIds.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.tint,
                        selectedLabelColor = colors.accent
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                FilterChip(
                    selected = selectedLessonSlug == null,
                    onClick = { selectedLessonSlug = null },
                    label = { Text(uiState.t("allLessons")) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.tint,
                        selectedLabelColor = colors.accent
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                uiState.lessons.forEach { lesson ->
                    FilterChip(
                        selected = selectedLessonSlug == lesson.slug,
                        onClick = {
                            selectedLessonSlug = if (selectedLessonSlug == lesson.slug) null else lesson.slug
                        },
                        label = { Text("${uiState.t("lesson")} ${lesson.order}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.tint,
                            selectedLabelColor = colors.accent
                        ),
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            if (filtered.isEmpty()) {
                KokoroPanel {
                    Text(
                        text = uiState.t("none"),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.soft
                    )
                }
            } else {
                KokoroPanel(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)) {
                    Column {
                        filtered.forEachIndexed { idx, (lesson, word) ->
                            if (idx > 0) HorizontalDivider(color = colors.line)
                            val saved = word.id in uiState.bookmarkedWordIds
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    JapaneseReadingText(
                                        text = word.kanji,
                                        prefs = uiState.prefs,
                                        latinOverride = word.romaji,
                                        fontSize = 19.sp
                                    )
                                    Text(
                                        text = "${uiState.t("lesson")} ${lesson.order}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.soft
                                    )
                                }
                                Text(
                                    text = word.meaning.forLocale(uiState.prefs.locale),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.ink,
                                    modifier = Modifier.weight(0.9f)
                                )
                                IconButton(
                                    onClick = { onToggleBookmark(word.id) },
                                    modifier = Modifier.testTag("vocab_bookmark_${word.id}")
                                ) {
                                    Icon(
                                        imageVector = if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                        contentDescription = uiState.t("saved"),
                                        tint = if (saved) colors.accent else colors.soft
                                    )
                                }
                            }
                        }
                    }
                }
            }

            KokoroPrimaryButton(
                text = uiState.t("reviewStart"),
                onClick = onOpenReview
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun SearchScreen(
    uiState: KokoroUiState,
    onOpenLesson: (Lesson) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    var query by rememberSaveable { mutableStateOf("") }
    val q = query.trim().lowercase()

    val matchedLessons = remember(uiState.lessons, q) {
        if (q.isEmpty()) uiState.lessons
        else uiState.lessons.filter { l ->
            l.title.ru.lowercase().contains(q) ||
                l.title.uzLatn.lowercase().contains(q) ||
                l.title.en.lowercase().contains(q) ||
                l.objective.ru.lowercase().contains(q) ||
                l.objective.uzLatn.lowercase().contains(q) ||
                l.objective.en.lowercase().contains(q)
        }
    }

    val matchedWords = remember(uiState.lessons, q) {
        if (q.isEmpty()) emptyList()
        else uiState.lessons.flatMap { l -> l.vocabulary.map { l to it } }.filter { (_, w) ->
            w.kanji.lowercase().contains(q) ||
                w.kana.lowercase().contains(q) ||
                w.romaji.lowercase().contains(q) ||
                w.meaning.ru.lowercase().contains(q) ||
                w.meaning.uzLatn.lowercase().contains(q) ||
                w.meaning.en.lowercase().contains(q)
        }
    }

    val matchedGrammar = remember(uiState.lessons, q) {
        if (q.isEmpty()) emptyList()
        else uiState.lessons.flatMap { l -> l.grammar.map { l to it } }.filter { (_, g) ->
            g.pattern.lowercase().contains(q) ||
                g.text.ru.lowercase().contains(q) ||
                g.text.uzLatn.lowercase().contains(q) ||
                g.text.en.lowercase().contains(q)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 820.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(uiState.t("search")) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Close, contentDescription = uiState.t("clear"))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(15.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("global_search_input")
            )

            if (matchedLessons.isEmpty() && matchedWords.isEmpty() && matchedGrammar.isEmpty()) {
                KokoroPanel {
                    Text(
                        text = uiState.t("none"),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.soft
                    )
                }
            }

            if (matchedLessons.isNotEmpty()) {
                Text(
                    text = uiState.t("courses"),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink
                )
                matchedLessons.forEach { lesson ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.card,
                        border = BorderStroke(1.dp, colors.line),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clickable { onOpenLesson(lesson) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "${uiState.t("lesson")} ${lesson.order} · ${lesson.title.forLocale(uiState.prefs.locale)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.ink
                            )
                            Text(
                                text = lesson.objective.forLocale(uiState.prefs.locale),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.soft
                            )
                        }
                    }
                }
            }

            if (matchedWords.isNotEmpty()) {
                Text(
                    text = uiState.t("words"),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink
                )
                KokoroPanel(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)) {
                    Column {
                        matchedWords.forEachIndexed { idx, (lesson, word) ->
                            if (idx > 0) HorizontalDivider(color = colors.line)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 54.dp)
                                    .clickable { onOpenLesson(lesson) }
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                JapaneseReadingText(
                                    text = word.kanji,
                                    prefs = uiState.prefs,
                                    latinOverride = word.romaji,
                                    fontSize = 18.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = word.meaning.forLocale(uiState.prefs.locale),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.soft
                                )
                            }
                        }
                    }
                }
            }

            if (matchedGrammar.isNotEmpty()) {
                Text(
                    text = uiState.t("grammar"),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink
                )
                KokoroPanel(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)) {
                    Column {
                        matchedGrammar.forEachIndexed { idx, (lesson, g) ->
                            if (idx > 0) HorizontalDivider(color = colors.line)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenLesson(lesson) }
                                    .padding(vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                JapaneseReadingText(text = g.pattern, prefs = uiState.prefs, fontSize = 17.sp)
                                Text(
                                    text = g.text.forLocale(uiState.prefs.locale),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.soft
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
