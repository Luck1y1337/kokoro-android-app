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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AudioPlaybackState
import com.example.data.CompanionChoice
import com.example.data.Lesson
import com.example.data.RinAudioPlayer
import com.example.ui.KokoroRoutes
import com.example.ui.KokoroUiState
import com.example.ui.components.ChibiMood
import com.example.ui.components.ChibiSprite
import com.example.ui.components.JapaneseReadingText
import com.example.ui.components.KokoroBannerHeader
import com.example.ui.components.KokoroPanel
import com.example.ui.components.KokoroPrimaryButton
import com.example.ui.components.LessonPickerBar
import com.example.ui.components.ReadingToggleBar
import com.example.ui.components.RinInlinePlayButton
import com.example.i18n.KokoroStrings
import com.example.ui.theme.KokoroIcons
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.NotoSansJpFamily
import com.example.ui.theme.NotoSerifJpFamily
import kotlinx.coroutines.launch

/**
 * Immersive Lesson Experience (4.7):
 * 7 structured sections with horizontal jump rail (Intro / Vocab / Grammar / Examples / Check / Practice / Summary),
 * interactive expandable vocabulary cards with POS/association hints, Grammar Studio link, personal notes, and Rin audio.
 */
@Composable
fun LessonScreen(
    uiState: KokoroUiState,
    audioState: AudioPlaybackState,
    onSelectLesson: (Lesson) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onToggleFurigana: () -> Unit,
    onToggleRomaji: () -> Unit,
    onToggleKanaOnly: () -> Unit,
    onToggleAudio: (String) -> Unit,
    onSaveNote: (String, String) -> Unit = { _, _ -> },
    onStartPractice: () -> Unit,
    onNavigateRoute: (String) -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val t = uiState::t
    val lesson = uiState.currentLesson
    val stats = uiState.statsFor(lesson)
    val locale = uiState.prefs.locale
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var expandedWordId by remember(lesson.id) { mutableStateOf<String?>(null) }
    val checkSelections = remember(lesson.id) { mutableStateMapOf<String, Int>() }
    var activeSectionIndex by remember(lesson.id) { mutableIntStateOf(0) }

    val completedSlugs = remember(uiState.creditsByQuestionId) {
        uiState.lessons.filter { uiState.statsFor(it).done }.map { it.slug }.toSet()
    }

    // Extract short Japanese grammar keywords for subtle visual highlighting in examples
    val grammarTokens = remember(lesson.id) {
        lesson.grammar.flatMap { g ->
            Regex("[\\u3040-\\u30FF\\u4E00-\\u9FFF]+").findAll(g.pattern)
                .map { it.value }
                .filter { it.length in 1..4 }
                .toList()
        }.distinct()
    }

    // Section list keys mapped to exact LazyColumn item indices
    val sectionAnchors = remember(lesson.id) {
        listOf(
            "secIntro" to 1,
            "secVocab" to 2,
            "secGrammar" to 3,
            "secExamples" to 4,
            "secCheck" to 5,
            "secPractice" to 6,
            "secSummary" to 7
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.paper),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Sticky compact 7-section jump rail
        Surface(
            color = colors.paper,
            border = BorderStroke(0.5.dp, colors.line.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                sectionAnchors.forEachIndexed { idx, (labelKey, targetItemIndex) ->
                    val selected = activeSectionIndex == idx
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) colors.tint else Color.Transparent,
                        border = BorderStroke(
                            1.dp,
                            if (selected) colors.accent else colors.line.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .testTag("lesson_jump_$labelKey")
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                activeSectionIndex = idx
                                scope.launch {
                                    listState.animateScrollToItem(targetItemIndex)
                                }
                            }
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = t(labelKey),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                                ),
                                color = if (selected) colors.accent else colors.soft
                            )
                        }
                    }
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Item 0: Lesson picker & reading switches
            item(key = "lesson_controls") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LessonPickerBar(
                        lessons = uiState.lessons,
                        currentSlug = lesson.slug,
                        locale = locale,
                        completedSlugs = completedSlugs,
                        onSelect = onSelectLesson
                    )
                    ReadingToggleBar(
                        prefs = uiState.prefs,
                        t = t,
                        onToggleFurigana = onToggleFurigana,
                        onToggleRomaji = onToggleRomaji,
                        onToggleKanaOnly = onToggleKanaOnly
                    )
                }
            }

            // Item 1: Section 1 — Intro
            item(key = "sec_intro") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    KokoroBannerHeader(
                        drawableRes = R.drawable.art_gate,
                        eyebrow = "${t("courseName")} · N5 / ${t("lesson")} ${lesson.order}",
                        title = lesson.title.forLocale(locale),
                        subtitle = lesson.objective.forLocale(locale),
                        height = 160.dp
                    )
                    KokoroPanel(padding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${t("progress")}: ${stats.percent}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (stats.done) colors.feedbackRight else colors.accent
                            )
                            Text(
                                text = "${KokoroStrings.pluralWords(lesson.vocabulary.size, locale)} · ${lesson.grammar.size} ${t("grammar").lowercase()}",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.soft
                            )
                        }
                    }
                }
            }

            // Item 2: Section 2 — Interactive Vocabulary
            item(key = "sec_vocab") {
                KokoroPanel {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = t("secVocab"),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.ink
                        )
                        Text(
                            text = "${lesson.vocabulary.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.accent
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = t("tapWordHint"),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.soft
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        lesson.vocabulary.forEach { word ->
                            val isSaved = word.id in uiState.bookmarkedWordIds
                            val isExpanded = expandedWordId == word.id
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isExpanded) colors.tint.copy(alpha = 0.55f) else colors.paperSubtle,
                                border = BorderStroke(
                                    1.dp,
                                    if (isExpanded) colors.accent else colors.line
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .testTag("lesson_word_${word.id}")
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        expandedWordId = if (isExpanded) null else word.id
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            JapaneseReadingText(
                                                text = word.kanji,
                                                prefs = uiState.prefs,
                                                latinOverride = word.romaji,
                                                fontSize = 20.sp,
                                                fontFamily = NotoSerifJpFamily
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = word.meaning.forLocale(locale),
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = colors.ink
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onToggleBookmark(word.id)
                                            },
                                            modifier = Modifier.testTag("bookmark_${word.id}")
                                        ) {
                                            Icon(
                                                imageVector = if (isSaved) KokoroIcons.Bookmark else KokoroIcons.BookmarkBorder,
                                                contentDescription = t("save"),
                                                tint = if (isSaved) colors.accent else colors.soft
                                            )
                                        }
                                    }

                                    AnimatedVisibility(visible = isExpanded) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 4.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            HorizontalDivider(color = colors.line)
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = word.kana,
                                                    fontFamily = NotoSansJpFamily,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = colors.accent
                                                )
                                                Text(
                                                    text = word.romaji,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = colors.soft
                                                )
                                            }
                                            val posText = word.partOfSpeech?.forLocale(locale).orEmpty()
                                            val catText = word.category?.forLocale(locale).orEmpty()
                                            if (posText.isNotBlank() || catText.isNotBlank()) {
                                                Text(
                                                    text = listOf(posText, catText).filter { it.isNotBlank() }.joinToString(" · "),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.soft
                                                )
                                            }
                                            word.association?.forLocale(locale)?.takeIf { it.isNotBlank() }?.let { cue ->
                                                Text(
                                                    text = "${t("associationMode")}: $cue",
                                                    style = MaterialTheme.typography.bodySmall,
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

            // Item 3: Section 3 — Grammar
            item(key = "sec_grammar") {
                KokoroPanel {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = t("secGrammar"),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.ink
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = colors.tint,
                            border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .testTag("lesson_open_grammar_studio")
                                .clickable { onNavigateRoute(KokoroRoutes.GRAMMAR) }
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = t("grammarStudio"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.accent
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        lesson.grammar.forEach { block ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = colors.paperSubtle,
                                border = BorderStroke(1.dp, colors.line),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Box(
                                        modifier = Modifier
                                            .width(4.dp)
                                            .heightIn(min = 68.dp)
                                            .background(colors.action)
                                    )
                                    Column(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = block.pattern,
                                            fontFamily = NotoSerifJpFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 17.sp,
                                            color = colors.accent
                                        )
                                        Text(
                                            text = block.text.forLocale(locale),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.ink
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Item 4: Section 4 — Examples with grammar highlight & inline Rin audio
            item(key = "sec_examples") {
                KokoroPanel {
                    Text(
                        text = t("secExamples"),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.ink
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        lesson.examples.forEachIndexed { idx, ex ->
                            val clipKey = "${lesson.slug}-$idx"
                            val hasAudio = RinAudioPlayer.RAW_BY_KEY.containsKey(clipKey)
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = colors.paperSubtle,
                                border = BorderStroke(1.dp, colors.line),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        JapaneseReadingText(
                                            text = ex.kanji,
                                            prefs = uiState.prefs,
                                            latinOverride = ex.romaji,
                                            highlightTokens = grammarTokens,
                                            fontSize = 19.sp,
                                            fontFamily = NotoSerifJpFamily
                                        )
                                        Text(
                                            text = ex.meaning.forLocale(locale),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.ink
                                        )
                                    }
                                    if (hasAudio) {
                                        RinInlinePlayButton(
                                            audioKey = clipKey,
                                            audioState = audioState,
                                            playLabel = t("play"),
                                            pauseLabel = t("pause"),
                                            onTogglePlay = onToggleAudio
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Item 5: Section 5 — Inline Quick Self-Check
            item(key = "sec_check") {
                if (lesson.checks.isNotEmpty()) {
                    KokoroPanel {
                        Text(
                            text = t("secCheck"),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.ink
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            lesson.checks.forEach { q ->
                                val picked = checkSelections[q.id]
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = q.prompt.forLocale(locale),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.ink
                                    )
                                    q.options.forEachIndexed { optIdx, opt ->
                                        val isChosen = picked == optIdx
                                        val isCorrect = optIdx == q.answer
                                        val bg = when {
                                            isChosen && isCorrect -> colors.feedbackRight.copy(alpha = 0.14f)
                                            isChosen && !isCorrect -> colors.feedbackWrong.copy(alpha = 0.14f)
                                            else -> colors.paperSubtle
                                        }
                                        val border = when {
                                            isChosen && isCorrect -> colors.feedbackRight
                                            isChosen && !isCorrect -> colors.feedbackWrong
                                            else -> colors.line
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = bg,
                                            border = BorderStroke(1.dp, border),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 50.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .testTag("lesson_check_${q.id}_$optIdx")
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    checkSelections[q.id] = optIdx
                                                }
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                                contentAlignment = Alignment.CenterStart
                                            ) {
                                                JapaneseReadingText(
                                                    text = opt,
                                                    prefs = uiState.prefs,
                                                    fontSize = 17.sp
                                                )
                                            }
                                        }
                                    }
                                    if (picked != null) {
                                        val ok = picked == q.answer
                                        Text(
                                            text = if (ok) t("correct") else t("tryAgain"),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (ok) colors.feedbackRight else colors.feedbackWrong
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Item 6: Section 6 — Practice & Quiz launchpad
            item(key = "sec_practice") {
                KokoroPanel {
                    Text(
                        text = t("secPractice"),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.ink
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val exDone = lesson.exercises.count { it.id in uiState.creditsByQuestionId }
                        val qzDone = lesson.quiz.count { it.id in uiState.creditsByQuestionId }
                        StageLaunchTile(
                            title = t("practice"),
                            countLabel = "$exDone / ${lesson.exercises.size}",
                            done = stats.exercisesDone,
                            icon = KokoroIcons.Edit,
                            tag = "lesson_open_practice",
                            onClick = onStartPractice,
                            modifier = Modifier.weight(1f)
                        )
                        StageLaunchTile(
                            title = t("quiz"),
                            countLabel = "$qzDone / ${lesson.quiz.size}",
                            done = stats.quizDone,
                            icon = KokoroIcons.Checklist,
                            tag = "lesson_open_quiz",
                            onClick = { onNavigateRoute(KokoroRoutes.QUIZ) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    KokoroPrimaryButton(
                        text = if (stats.exercisesDone) t("quiz") else t("startPractice"),
                        icon = KokoroIcons.Play,
                        onClick = {
                            if (stats.exercisesDone) onNavigateRoute(KokoroRoutes.QUIZ)
                            else onStartPractice()
                        },
                        testTag = "lesson_primary_practice_cta"
                    )
                }
            }

            // Item 7: Section 7 — Summary & Next Station
            item(key = "sec_summary") {
                val nextLesson = uiState.lessons.firstOrNull { it.order == lesson.order + 1 }
                KokoroPanel(
                    containerColor = if (stats.done) colors.tint.copy(alpha = 0.55f) else colors.card,
                    borderColor = if (stats.done) colors.accent.copy(alpha = 0.5f) else colors.line
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (uiState.prefs.friend != CompanionChoice.HIDE) {
                            ChibiSprite(
                                friend = uiState.prefs.friend,
                                mood = if (stats.done) ChibiMood.WIN else ChibiMood.SUPPORT,
                                charm = uiState.prefs.charm,
                                size = 76.dp
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = t("secSummary"),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.ink
                            )
                            Text(
                                text = "${t("progress")}: ${stats.percent}% · ${stats.knownWords}/${KokoroStrings.pluralWords(lesson.vocabulary.size, locale)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.soft
                            )
                            if (nextLesson != null) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = colors.card,
                                    border = BorderStroke(1.dp, colors.accent),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .testTag("lesson_next_station")
                                        .clickable { onSelectLesson(nextLesson) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "${t("lesson")} ${nextLesson.order}: ${nextLesson.title.forLocale(locale)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.accent,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Icon(
                                            imageVector = KokoroIcons.ChevronRight,
                                            contentDescription = null,
                                            tint = colors.accent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    val noteKey = "lesson:${lesson.id}"
                    val savedNote = uiState.userNotesByKey[noteKey]?.note.orEmpty()
                    var noteDraft by remember(lesson.id, savedNote) { mutableStateOf(savedNote) }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = colors.line)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = t("personalNotes"),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.ink
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        placeholder = { Text(t("addNotePlaceholder")) },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lesson_note_input")
                    )
                    if (noteDraft != savedNote) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = colors.action,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .testTag("lesson_note_save")
                                .clickable { onSaveNote(noteKey, noteDraft) }
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 18.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = t("saveNote"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StageLaunchTile(
    title: String,
    countLabel: String,
    done: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    val haptic = LocalHapticFeedback.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (done) colors.feedbackRight.copy(alpha = 0.12f) else colors.paperSubtle,
        border = BorderStroke(1.dp, if (done) colors.feedbackRight else colors.line),
        modifier = modifier
            .heightIn(min = 76.dp)
            .clip(RoundedCornerShape(16.dp))
            .testTag(tag)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (done) colors.feedbackRight else colors.accent,
                    modifier = Modifier.size(20.dp)
                )
                if (done) {
                    Icon(
                        imageVector = KokoroIcons.Check,
                        contentDescription = null,
                        tint = colors.feedbackRight,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.ink
            )
            Text(
                text = countLabel,
                style = MaterialTheme.typography.labelMedium,
                color = if (done) colors.feedbackRight else colors.soft
            )
        }
    }
}
