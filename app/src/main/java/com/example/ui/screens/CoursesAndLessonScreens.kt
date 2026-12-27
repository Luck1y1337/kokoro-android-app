package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Lesson
import com.example.data.Question
import com.example.ui.KokoroUiState
import com.example.ui.components.JapaneseReadingText
import com.example.ui.components.KokoroBannerHeader
import com.example.ui.components.KokoroPanel
import com.example.ui.components.KokoroPrimaryButton
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.NotoSansJpFamily

@Composable
fun CoursesScreen(
    uiState: KokoroUiState,
    onOpenLesson: (Lesson) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    val completedCount = uiState.completedLessonsCount
    val currentSlug = uiState.currentLesson.slug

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
            Text(
                text = "${uiState.t("courses")} · N5",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.ink
            )

            KokoroBannerHeader(
                title = "${uiState.t("course")} · N5",
                subtitle = "${uiState.t("progress")} · $completedCount / ${uiState.lessons.size}"
            )

            Text(
                text = "Minna no Nihongo 初級 I · 第2版",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = NotoSansJpFamily,
                    fontWeight = FontWeight.Medium
                ),
                color = colors.soft,
                modifier = Modifier.padding(top = 2.dp, bottom = 4.dp)
            )

            // Vertical station journey matching KOKORO-REF-Course.png
            Column(modifier = Modifier.fillMaxWidth()) {
                uiState.lessons.forEachIndexed { idx, lesson ->
                    val stats = uiState.statsFor(lesson)
                    val isCurrent = lesson.slug == currentSlug
                    val isLast = idx == uiState.lessons.lastIndex

                    LessonStationRow(
                        lesson = lesson,
                        lessonLabel = "${uiState.t("lesson")} ${lesson.order}",
                        title = lesson.title.forLocale(uiState.prefs.locale),
                        objective = lesson.objective.forLocale(uiState.prefs.locale),
                        percent = stats.percent,
                        isDone = stats.done,
                        isCurrent = isCurrent,
                        showConnectorBelow = !isLast,
                        onClick = { onOpenLesson(lesson) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun LessonStationRow(
    lesson: Lesson,
    lessonLabel: String,
    title: String,
    objective: String,
    percent: Int,
    isDone: Boolean,
    isCurrent: Boolean,
    showConnectorBelow: Boolean,
    onClick: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val stationText = lesson.order.toString().padStart(2, '0')
    val lineColor = colors.line

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(16.dp))
            .testTag("lesson_station_${lesson.slug}")
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Left timeline column (station circle + dashed line)
        Column(
            modifier = Modifier
                .width(52.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isCurrent) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(colors.tint)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isCurrent -> colors.action
                                isDone -> colors.feedbackRight
                                else -> colors.tint
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isDone && !isCurrent) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = stationText,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (isCurrent) Color.White else colors.accent
                        )
                    }
                }
            }

            if (showConnectorBelow) {
                Canvas(
                    modifier = Modifier
                        .width(2.dp)
                        .weight(1f)
                        .padding(top = 6.dp)
                ) {
                    drawLine(
                        color = lineColor,
                        start = Offset(size.width / 2f, 0f),
                        end = Offset(size.width / 2f, size.height),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )
                }
            }
        }

        // Right content column
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (showConnectorBelow) 14.dp else 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = lessonLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.soft
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        ),
                        color = if (isCurrent) colors.accent else colors.ink
                    )
                }
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (isDone) colors.feedbackRight else colors.ink
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = colors.soft,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = objective,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.soft
            )
        }
    }
}

@Composable
fun LessonSelectorBar(
    uiState: KokoroUiState,
    onSelectLesson: (Lesson) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    var expanded by remember { mutableStateOf(false) }
    val current = uiState.currentLesson

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${uiState.t("courses")} · N5",
            style = MaterialTheme.typography.titleMedium,
            color = colors.ink
        )
        Box {
            Surface(
                shape = RoundedCornerShape(15.dp),
                color = colors.card,
                border = BorderStroke(1.dp, colors.line),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("lesson_selector_dropdown")
                    .clickable { expanded = true }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${current.order} · ${current.title.forLocale(uiState.prefs.locale)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 200.dp)
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = colors.ink,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(colors.card)
            ) {
                uiState.lessons.forEach { lesson ->
                    val stats = uiState.statsFor(lesson)
                    DropdownMenuItem(
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${lesson.order}. ${lesson.title.forLocale(uiState.prefs.locale)}",
                                    color = if (lesson.slug == current.slug) colors.accent else colors.ink,
                                    fontWeight = if (lesson.slug == current.slug) FontWeight.Bold else FontWeight.Normal
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "${stats.percent}%",
                                    color = colors.soft,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        },
                        onClick = {
                            expanded = false
                            onSelectLesson(lesson)
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LessonScreen(
    uiState: KokoroUiState,
    onSelectLesson: (Lesson) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onToggleFurigana: () -> Unit,
    onToggleRomaji: () -> Unit,
    onToggleKanaOnly: () -> Unit,
    onStartPractice: () -> Unit,
    onNavigateRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    val haptics = LocalHapticFeedback.current
    val lesson = uiState.currentLesson
    val stats = uiState.statsFor(lesson)
    val checkSelections = remember(lesson.id) { mutableStateMapOf<String, Int>() }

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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LessonSelectorBar(uiState = uiState, onSelectLesson = onSelectLesson)

            KokoroBannerHeader(
                eyebrow = "Minna no Nihongo I · ${uiState.t("lesson")} ${lesson.order}",
                trailingBadge = "${stats.percent}%",
                title = lesson.title.forLocale(uiState.prefs.locale),
                subtitle = lesson.objective.forLocale(uiState.prefs.locale)
            )

            // Reading display quick toggles (Furigana / Romaji / Kana-only)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.prefs.showFurigana && !uiState.prefs.kanaOnly,
                    onClick = onToggleFurigana,
                    enabled = !uiState.prefs.kanaOnly,
                    label = { Text(uiState.t("showFurigana")) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.tint,
                        selectedLabelColor = colors.accent
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                FilterChip(
                    selected = uiState.prefs.showRomaji,
                    onClick = onToggleRomaji,
                    label = { Text(uiState.t("showRomaji")) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.tint,
                        selectedLabelColor = colors.accent
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                FilterChip(
                    selected = uiState.prefs.kanaOnly,
                    onClick = onToggleKanaOnly,
                    label = { Text(uiState.t("kana")) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.tint,
                        selectedLabelColor = colors.accent
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }

            // Vocabulary section
            Text(
                text = uiState.t("words"),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.ink
            )
            KokoroPanel(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)) {
                Column {
                    lesson.vocabulary.forEachIndexed { idx, word ->
                        if (idx > 0) HorizontalDivider(color = colors.line)
                        val bookmarked = word.id in uiState.bookmarkedWordIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            JapaneseReadingText(
                                text = word.kanji,
                                prefs = uiState.prefs,
                                latinOverride = word.romaji,
                                fontSize = 20.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = word.meaning.forLocale(uiState.prefs.locale),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.soft,
                                modifier = Modifier.weight(0.9f)
                            )
                            IconButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleBookmark(word.id)
                                },
                                modifier = Modifier.testTag("bookmark_word_${word.id}")
                            ) {
                                Icon(
                                    imageVector = if (bookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = uiState.t("saved"),
                                    tint = if (bookmarked) colors.accent else colors.soft
                                )
                            }
                        }
                    }
                }
            }

            // Grammar section
            Text(
                text = uiState.t("grammar"),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.ink
            )
            KokoroPanel {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    lesson.grammar.forEachIndexed { idx, block ->
                        if (idx > 0) HorizontalDivider(color = colors.line)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.5.dp)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(colors.accent.copy(alpha = 0.65f))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                JapaneseReadingText(
                                    text = block.pattern,
                                    prefs = uiState.prefs,
                                    fontSize = 18.sp
                                )
                                Text(
                                    text = block.text.forLocale(uiState.prefs.locale),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.soft
                                )
                            }
                        }
                    }
                }
            }

            // Examples section
            Text(
                text = uiState.t("examples"),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.ink
            )
            KokoroPanel(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)) {
                Column {
                    lesson.examples.forEachIndexed { idx, ex ->
                        if (idx > 0) HorizontalDivider(color = colors.line)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            JapaneseReadingText(
                                text = ex.kanji,
                                prefs = uiState.prefs,
                                latinOverride = ex.romaji,
                                fontSize = 19.sp
                            )
                            Text(
                                text = ex.meaning.forLocale(uiState.prefs.locale),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.soft
                            )
                        }
                    }
                }
            }

            // Inline Self-Checks (28 across 10 lessons)
            if (lesson.checks.isNotEmpty()) {
                Text(
                    text = uiState.t("chapterCheck"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.ink
                )
                lesson.checks.forEach { check ->
                    InlineChapterCheck(
                        question = check,
                        selectedIndex = checkSelections[check.id],
                        uiState = uiState,
                        onSelect = { idx ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            checkSelections[check.id] = idx
                        }
                    )
                }
            }

            // Quick study shortcuts
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("listen", "writing", "review", "quiz").forEach { route ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.card,
                        border = BorderStroke(1.dp, colors.line),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable { onNavigateRoute(route) }
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = uiState.t(route),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.ink
                            )
                        }
                    }
                }
            }

            Text(
                text = uiState.t("rule"),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.soft
            )

            KokoroPrimaryButton(
                text = uiState.t("exercise"),
                onClick = onStartPractice,
                testTag = "lesson_start_exercise_cta",
                trailingIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun InlineChapterCheck(
    question: Question,
    selectedIndex: Int?,
    uiState: KokoroUiState,
    onSelect: (Int) -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val isCorrect = selectedIndex != null && selectedIndex == question.answer

    KokoroPanel {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = question.prompt.forLocale(uiState.prefs.locale),
                style = MaterialTheme.typography.titleMedium,
                color = colors.ink
            )
            question.options.forEachIndexed { idx, opt ->
                val isSelected = selectedIndex == idx
                val borderColor = when {
                    isSelected && isCorrect -> colors.feedbackRight
                    isSelected && !isCorrect -> colors.feedbackWrong
                    else -> colors.line
                }
                val bgColor = when {
                    isSelected && isCorrect -> colors.feedbackRight.copy(alpha = 0.12f)
                    isSelected && !isCorrect -> colors.feedbackWrong.copy(alpha = 0.12f)
                    else -> colors.paper
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = bgColor,
                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("chapter_check_${question.id}_$idx")
                        .clickable { onSelect(idx) }
                ) {
                    Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        JapaneseReadingText(
                            text = opt,
                            prefs = uiState.prefs,
                            fontSize = 18.sp
                        )
                    }
                }
            }
            if (selectedIndex != null) {
                Text(
                    text = uiState.t(if (isCorrect) "right" else "wrong"),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isCorrect) colors.feedbackRight else colors.feedbackWrong
                )
            }
        }
    }
}
