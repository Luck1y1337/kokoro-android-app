package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.R
import com.example.data.GrammarBlock
import com.example.data.Lesson
import com.example.ui.KokoroUiState
import com.example.ui.components.JapaneseReadingText
import com.example.ui.components.KokoroBannerHeader
import com.example.ui.components.KokoroPanel
import com.example.ui.theme.KokoroIcons
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.NotoSerifJpFamily

private data class GrammarCatalogItem(
    val lesson: Lesson,
    val block: GrammarBlock
)

/**
 * Grammar Studio (Phase 6):
 * Full 73-pattern N5 catalog with search, lesson filter, favorites, structure formulas,
 * common mistake callouts, interactive practice drills, and Room-persisted mastery tracking.
 */
@Composable
fun GrammarStudioScreen(
    uiState: KokoroUiState,
    onToggleFavorite: (String) -> Unit,
    onRecordPractice: (grammarId: String, correct: Boolean) -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val t = uiState::t
    val locale = uiState.prefs.locale
    val haptic = LocalHapticFeedback.current

    var query by remember { mutableStateOf("") }
    var selectedLessonOrder by remember { mutableStateOf<Int?>(null) }
    var favoritesOnly by remember { mutableStateOf(false) }
    var expandedGrammarId by remember { mutableStateOf<String?>(null) }
    val drillChoiceState = remember { mutableStateMapOf<String, Int>() }

    val allItems = remember(uiState.lessons) {
        uiState.lessons.flatMap { lesson ->
            lesson.grammar.map { GrammarCatalogItem(lesson, it) }
        }
    }

    val filtered = remember(query, selectedLessonOrder, favoritesOnly, allItems, uiState.grammarMasteryById, locale) {
        val q = query.trim().lowercase()
        allItems.filter { item ->
            val lessonOk = selectedLessonOrder == null || item.lesson.order == selectedLessonOrder
            val favOk = !favoritesOnly || uiState.grammarMasteryById[item.block.id]?.favorite == true
            val queryOk = q.isEmpty() ||
                item.block.pattern.lowercase().contains(q) ||
                item.block.text.forLocale(locale).lowercase().contains(q) ||
                (item.block.structure?.lowercase()?.contains(q) == true)
            lessonOk && favOk && queryOk
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.paper)
            .imePadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "grammar_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KokoroBannerHeader(
                    drawableRes = R.drawable.art_gate,
                    eyebrow = "N5 · ${uiState.masteredGrammarCount} / ${allItems.size} ${t("grammarMastered")}",
                    title = t("grammarStudio"),
                    subtitle = t("grammarStudioSub"),
                    height = 146.dp
                )

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text(t("searchGrammarPlaceholder")) },
                    leadingIcon = {
                        Icon(
                            imageVector = KokoroIcons.Search,
                            contentDescription = null,
                            tint = colors.soft
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("grammar_search_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GrammarFilterChip(
                        label = t("allLessons"),
                        selected = selectedLessonOrder == null && !favoritesOnly,
                        tag = "grammar_filter_all",
                        onClick = {
                            selectedLessonOrder = null
                            favoritesOnly = false
                        }
                    )
                    GrammarFilterChip(
                        label = t("saved"),
                        selected = favoritesOnly,
                        tag = "grammar_filter_favorites",
                        onClick = { favoritesOnly = !favoritesOnly }
                    )
                    uiState.lessons.forEach { l ->
                        GrammarFilterChip(
                            label = "%02d".format(l.order),
                            selected = selectedLessonOrder == l.order,
                            tag = "grammar_filter_l${l.order}",
                            onClick = {
                                selectedLessonOrder = if (selectedLessonOrder == l.order) null else l.order
                            }
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item(key = "grammar_empty") {
                KokoroPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                ) {
                    Text(
                        text = t("noSearchResults"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.soft
                    )
                }
            }
        } else {
            items(items = filtered, key = { it.block.id }) { item ->
                val block = item.block
                val mastery = uiState.grammarMasteryById[block.id]
                val isFav = mastery?.favorite == true
                val isMastered = mastery?.mastered == true
                val isExpanded = expandedGrammarId == block.id

                KokoroPanel(
                    borderColor = when {
                        isMastered -> colors.feedbackRight.copy(alpha = 0.65f)
                        isExpanded -> colors.accent
                        else -> colors.line
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .testTag("grammar_card_${block.id}")
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            expandedGrammarId = if (isExpanded) null else block.id
                        }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${t("lesson")} ${item.lesson.order}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.soft
                                )
                                if (isMastered) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = colors.feedbackRight.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = t("grammarMastered"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.feedbackRight,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = block.pattern,
                                fontFamily = NotoSerifJpFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = colors.accent
                            )
                        }
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleFavorite(block.id)
                            },
                            modifier = Modifier.testTag("grammar_fav_${block.id}")
                        ) {
                            Icon(
                                imageVector = if (isFav) KokoroIcons.Bookmark else KokoroIcons.BookmarkBorder,
                                contentDescription = t("save"),
                                tint = if (isFav) colors.accent else colors.soft
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = block.text.forLocale(locale),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.ink
                    )

                    block.structure?.takeIf { it.isNotBlank() }?.let { formula ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.tint.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text(
                                    text = t("grammarStructure"),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.accent
                                )
                                Text(
                                    text = formula,
                                    fontFamily = NotoSerifJpFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.ink
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = isExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            block.commonMistake?.forLocale(locale)?.takeIf { it.isNotBlank() }?.let { mistake ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.feedbackWrong.copy(alpha = 0.10f),
                                    border = BorderStroke(1.dp, colors.feedbackWrong.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = t("commonMistake"),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = colors.feedbackWrong
                                        )
                                        Text(
                                            text = mistake,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.ink
                                        )
                                    }
                                }
                            }

                            // Interactive drills for this grammar pattern (or fallback to lesson checks/examples)
                            val drills = block.drills.orEmpty()
                            if (drills.isNotEmpty()) {
                                HorizontalDivider(color = colors.line)
                                Text(
                                    text = t("grammarDrillTitle"),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = colors.ink
                                )
                                drills.forEachIndexed { dIdx, drill ->
                                    val drillKey = "${block.id}_$dIdx"
                                    val chosen = drillChoiceState[drillKey]
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = drill.prompt.forLocale(locale),
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = colors.ink
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            drill.options.forEachIndexed { oIdx, opt ->
                                                val isSelected = chosen == oIdx
                                                val isRight = oIdx == drill.answer
                                                val bg = when {
                                                    isSelected && isRight -> colors.feedbackRight.copy(alpha = 0.16f)
                                                    isSelected && !isRight -> colors.feedbackWrong.copy(alpha = 0.16f)
                                                    else -> colors.paperSubtle
                                                }
                                                val border = when {
                                                    isSelected && isRight -> colors.feedbackRight
                                                    isSelected && !isRight -> colors.feedbackWrong
                                                    else -> colors.line
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = bg,
                                                    border = BorderStroke(1.dp, border),
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .testTag("grammar_drill_${drillKey}_$oIdx")
                                                        .clickable {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            drillChoiceState[drillKey] = oIdx
                                                            onRecordPractice(block.id, oIdx == drill.answer)
                                                        }
                                                ) {
                                                    Box(
                                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        JapaneseReadingText(
                                                            text = opt,
                                                            prefs = uiState.prefs,
                                                            fontSize = 16.sp
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        if (chosen != null) {
                                            val ok = chosen == drill.answer
                                            Text(
                                                text = if (ok) {
                                                    "${t("correct")} · ${drill.explanation.forLocale(locale)}"
                                                } else {
                                                    "${t("tryAgain")} · ${drill.explanation.forLocale(locale)}"
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (ok) colors.feedbackRight else colors.feedbackWrong
                                            )
                                        }
                                    }
                                }
                            } else {
                                // Show matching lesson examples + self-mastery button when no separate drill exists
                                item.lesson.examples.take(2).forEach { ex ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = colors.paperSubtle,
                                        border = BorderStroke(1.dp, colors.line),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            JapaneseReadingText(
                                                text = ex.kanji,
                                                prefs = uiState.prefs,
                                                latinOverride = ex.romaji,
                                                fontSize = 17.sp,
                                                fontFamily = NotoSerifJpFamily
                                            )
                                            Text(
                                                text = ex.meaning.forLocale(locale),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.soft
                                            )
                                        }
                                    }
                                }
                                if (!isMastered) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = colors.tint,
                                        border = BorderStroke(1.dp, colors.accent),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .testTag("grammar_mark_mastered_${block.id}")
                                            .clickable {
                                                onRecordPractice(block.id, true)
                                                onRecordPractice(block.id, true)
                                            }
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = t("markGrammarMastered"),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = colors.accent
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GrammarFilterChip(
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
