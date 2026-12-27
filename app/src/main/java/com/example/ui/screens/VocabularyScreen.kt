package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.KokoroUiState
import com.example.ui.components.JapaneseReadingText
import com.example.ui.components.KokoroPanel
import com.example.ui.components.KokoroPrimaryButton
import com.example.ui.theme.KokoroIcons
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.NotoSerifJpFamily

@Composable
fun VocabularyScreen(
    uiState: KokoroUiState,
    onToggleBookmark: (String) -> Unit,
    onOpenReview: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val t = uiState::t
    val locale = uiState.prefs.locale
    val haptic = LocalHapticFeedback.current

    var query by remember { mutableStateOf("") }
    var selectedLessonSlug by remember { mutableStateOf<String?>(null) }
    var savedOnly by remember { mutableStateOf(false) }

    val filteredWords = remember(query, selectedLessonSlug, savedOnly, uiState.allWords, uiState.bookmarkedWordIds, locale) {
        val q = query.trim().lowercase()
        val base = if (selectedLessonSlug == null) uiState.allWords
        else uiState.lessons.firstOrNull { it.slug == selectedLessonSlug }?.vocabulary ?: emptyList()
        base.filter { w ->
            val savedOk = !savedOnly || w.id in uiState.bookmarkedWordIds
            val queryOk = q.isEmpty() ||
                w.kanji.lowercase().contains(q) ||
                w.kana.lowercase().contains(q) ||
                w.romaji.lowercase().contains(q) ||
                w.meaning.forLocale(locale).lowercase().contains(q)
            savedOk && queryOk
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
        item(key = "vocab_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${t("words")} · ${filteredWords.size}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.ink
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (savedOnly) colors.action else colors.card,
                        border = BorderStroke(1.dp, if (savedOnly) colors.action else colors.line),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .testTag("vocab_saved_filter")
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                savedOnly = !savedOnly
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (savedOnly) KokoroIcons.Bookmark else KokoroIcons.BookmarkBorder,
                                contentDescription = t("saved"),
                                tint = if (savedOnly) Color.White else colors.accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${t("saved")} (${uiState.bookmarkedWordIds.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (savedOnly) Color.White else colors.ink
                            )
                        }
                    }
                }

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
                        .testTag("vocab_search_input")
                )

                // Lesson filter chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChipPill(
                        label = t("allLessons"),
                        selected = selectedLessonSlug == null,
                        tag = "vocab_filter_all",
                        onClick = { selectedLessonSlug = null }
                    )
                    uiState.lessons.forEach { l ->
                        FilterChipPill(
                            label = "%02d".format(l.order),
                            selected = selectedLessonSlug == l.slug,
                            tag = "vocab_filter_${l.slug}",
                            onClick = { selectedLessonSlug = l.slug }
                        )
                    }
                }

                KokoroPrimaryButton(
                    text = t("review"),
                    icon = KokoroIcons.Layers,
                    onClick = onOpenReview,
                    testTag = "vocab_open_review"
                )
            }
        }

        items(
            items = filteredWords,
            key = { it.id }
        ) { word ->
            val saved = word.id in uiState.bookmarkedWordIds
            val reviewed = word.id in uiState.reviewedWordIds
            KokoroPanel(
                padding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        JapaneseReadingText(
                            text = word.kanji,
                            prefs = uiState.prefs,
                            latinOverride = word.romaji,
                            fontSize = 20.sp,
                            fontFamily = NotoSerifJpFamily
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = word.meaning.forLocale(locale),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.ink
                            )
                            if (reviewed) {
                                Icon(
                                    imageVector = KokoroIcons.Check,
                                    contentDescription = null,
                                    tint = colors.feedbackRight,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleBookmark(word.id)
                        },
                        modifier = Modifier.testTag("vocab_bookmark_${word.id}")
                    ) {
                        Icon(
                            imageVector = if (saved) KokoroIcons.Bookmark else KokoroIcons.BookmarkBorder,
                            contentDescription = t("save"),
                            tint = if (saved) colors.accent else colors.soft
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (selected) colors.action else colors.card,
        border = BorderStroke(1.dp, if (selected) colors.action else colors.line),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(999.dp))
            .testTag(tag)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else colors.ink
            )
        }
    }
}
