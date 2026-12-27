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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VocabWord
import com.example.i18n.KokoroStrings
import com.example.ui.KokoroUiState
import com.example.ui.components.JapaneseReadingText
import com.example.ui.components.KokoroPanel
import com.example.ui.components.KokoroPrimaryButton
import com.example.ui.theme.KokoroIcons
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.NotoSansJpFamily
import com.example.ui.theme.NotoSerifJpFamily

private enum class VocabTab(val key: String) {
    ALL("allWordsTab"),
    SAVED("saved"),
    DIFFICULT("difficultOnly"),
    STUDY("studyBatchTab")
}

private enum class BatchQuizMode(val key: String) {
    CHOICE("batchQuizChoice"),
    TYPE("batchQuizType"),
    SELF_CHECK("batchQuizSelf")
}

/**
 * Smart Vocabulary Studio (Phase 5):
 * - Full 207-word N5 catalog with search, lesson filter, saved filter, and auto-detected Difficult Words tab.
 * - Batch Study mode (5–10 words), Association Mode toggle, and built-in Mini-Quiz (Choice / Type / Self-check, Forward/Reverse).
 * - Tap any word for rich detail sheet (POS, category, difficulty, association cue, example, personal note).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VocabularyScreen(
    uiState: KokoroUiState,
    onToggleBookmark: (String) -> Unit,
    onRecordWordDrill: (wordId: String, correct: Boolean, responseMs: Long) -> Unit = { _, _, _ -> },
    onSaveNote: (String, String) -> Unit = { _, _ -> },
    onOpenReview: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val t = uiState::t
    val locale = uiState.prefs.locale
    val haptic = LocalHapticFeedback.current

    var activeTab by remember { mutableStateOf(VocabTab.ALL) }
    var query by remember { mutableStateOf("") }
    var selectedLessonSlug by remember { mutableStateOf<String?>(null) }
    var associationMode by remember { mutableStateOf(true) }
    var inspectedWord by remember { mutableStateOf<VocabWord?>(null) }

    val difficultMap = remember(uiState.difficultWords) {
        uiState.difficultWords.associate { it.first.id to it.second }
    }

    val filteredWords = remember(
        activeTab,
        query,
        selectedLessonSlug,
        uiState.allWords,
        uiState.bookmarkedWordIds,
        difficultMap,
        locale
    ) {
        val q = query.trim().lowercase()
        val base = when (activeTab) {
            VocabTab.DIFFICULT -> uiState.difficultWords.map { it.first }
            else -> if (selectedLessonSlug == null) uiState.allWords
            else uiState.lessons.firstOrNull { it.slug == selectedLessonSlug }?.vocabulary ?: emptyList()
        }
        base.filter { w ->
            val tabOk = when (activeTab) {
                VocabTab.SAVED -> w.id in uiState.bookmarkedWordIds
                else -> true
            }
            val queryOk = q.isEmpty() ||
                w.kanji.lowercase().contains(q) ||
                w.kana.lowercase().contains(q) ||
                w.romaji.lowercase().contains(q) ||
                w.meaning.forLocale(locale).lowercase().contains(q)
            tabOk && queryOk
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
                    FilterChipPill(
                        label = t("associationMode"),
                        selected = associationMode,
                        tag = "vocab_association_toggle",
                        onClick = { associationMode = !associationMode }
                    )
                }

                // 4 Smart Vocabulary mode tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChipPill(
                        label = "${t("allWordsTab")} (${uiState.allWords.size})",
                        selected = activeTab == VocabTab.ALL,
                        tag = "vocab_tab_all",
                        onClick = { activeTab = VocabTab.ALL }
                    )
                    FilterChipPill(
                        label = "${t("saved")} (${uiState.bookmarkedWordIds.size})",
                        selected = activeTab == VocabTab.SAVED,
                        tag = "vocab_saved_filter",
                        onClick = { activeTab = VocabTab.SAVED }
                    )
                    FilterChipPill(
                        label = "${t("difficultOnly")} (${uiState.difficultWords.size})",
                        selected = activeTab == VocabTab.DIFFICULT,
                        tag = "vocab_tab_difficult",
                        onClick = { activeTab = VocabTab.DIFFICULT }
                    )
                    FilterChipPill(
                        label = t("studyBatchTab"),
                        selected = activeTab == VocabTab.STUDY,
                        tag = "vocab_tab_study",
                        onClick = { activeTab = VocabTab.STUDY }
                    )
                }

                if (activeTab != VocabTab.STUDY) {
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

                    if (activeTab != VocabTab.DIFFICULT) {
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
                    }

                    KokoroPrimaryButton(
                        text = t("review"),
                        icon = KokoroIcons.Layers,
                        onClick = onOpenReview,
                        testTag = "vocab_open_review"
                    )
                }
            }
        }

        if (activeTab == VocabTab.STUDY) {
            item(key = "vocab_batch_studio") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                ) {
                    SmartVocabBatchStudio(
                        uiState = uiState,
                        associationMode = associationMode,
                        onRecordWordDrill = onRecordWordDrill
                    )
                }
            }
        } else if (filteredWords.isEmpty()) {
            item(key = "vocab_empty") {
                KokoroPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                ) {
                    Text(
                        text = if (activeTab == VocabTab.DIFFICULT) t("noDifficultWords") else t("noSearchResults"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.soft
                    )
                }
            }
        } else {
            items(
                items = filteredWords,
                key = { it.id }
            ) { word ->
                val saved = word.id in uiState.bookmarkedWordIds
                val reviewed = word.id in uiState.reviewedWordIds
                val isDifficult = difficultMap.containsKey(word.id)
                val hasNote = !uiState.userNotesByKey["word:${word.id}"]?.note.isNullOrBlank()

                KokoroPanel(
                    padding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    borderColor = if (isDifficult) colors.streakAmber.copy(alpha = 0.7f) else colors.line,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .testTag("vocab_word_card_${word.id}")
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            inspectedWord = word
                        }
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
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                if (isDifficult) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = colors.streakAmber.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = t("difficultTag"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.streakAmber,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                if (hasNote) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = colors.tint
                                    ) {
                                        Text(
                                            text = "✎",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.accent,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                            if (associationMode) {
                                word.association?.forLocale(locale)?.takeIf { it.isNotBlank() }?.let { cue ->
                                    Text(
                                        text = cue,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.soft,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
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

    inspectedWord?.let { word ->
        val noteKey = "word:${word.id}"
        val savedNote = uiState.userNotesByKey[noteKey]?.note.orEmpty()
        var noteDraft by remember(word.id, savedNote) { mutableStateOf(savedNote) }

        ModalBottomSheet(
            onDismissRequest = { inspectedWord = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.card,
            contentColor = colors.ink,
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                JapaneseReadingText(
                    text = word.kanji,
                    prefs = uiState.prefs,
                    latinOverride = word.romaji,
                    fontSize = 28.sp,
                    fontFamily = NotoSerifJpFamily
                )
                Text(
                    text = "${word.kana} · ${word.romaji}",
                    fontFamily = NotoSansJpFamily,
                    fontSize = 15.sp,
                    color = colors.accent
                )
                Text(
                    text = word.meaning.forLocale(locale),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    word.partOfSpeech?.forLocale(locale)?.takeIf { it.isNotBlank() }?.let { pos ->
                        Surface(shape = RoundedCornerShape(999.dp), color = colors.paperSubtle) {
                            Text(
                                text = pos,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.soft,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    word.category?.forLocale(locale)?.takeIf { it.isNotBlank() }?.let { cat ->
                        Surface(shape = RoundedCornerShape(999.dp), color = colors.tint) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.accent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                word.association?.forLocale(locale)?.takeIf { it.isNotBlank() }?.let { cue ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.tint.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = t("associationMode"),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.accent
                            )
                            Text(
                                text = cue,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.ink
                            )
                        }
                    }
                }
                word.example?.let { ex ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.paperSubtle,
                        border = BorderStroke(1.dp, colors.line),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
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
                HorizontalDivider(color = colors.line)
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    label = { Text(t("personalNotes")) },
                    placeholder = { Text(t("addNotePlaceholder")) },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                KokoroPrimaryButton(
                    text = t("saveNote"),
                    onClick = {
                        onSaveNote(noteKey, noteDraft)
                        inspectedWord = null
                    },
                    testTag = "vocab_detail_save_note"
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun SmartVocabBatchStudio(
    uiState: KokoroUiState,
    associationMode: Boolean,
    onRecordWordDrill: (wordId: String, correct: Boolean, responseMs: Long) -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val t = uiState::t
    val locale = uiState.prefs.locale
    val haptic = LocalHapticFeedback.current

    var batchSize by remember(uiState.prefs.studyBatchSize) { mutableIntStateOf(uiState.prefs.studyBatchSize.coerceIn(5, 10)) }
    var reverseDirection by remember { mutableStateOf(false) }
    var quizMode by remember { mutableStateOf(BatchQuizMode.CHOICE) }
    var stageQuiz by remember { mutableStateOf(false) }
    var quizIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var typedInput by remember { mutableStateOf("") }
    var selfRevealed by remember { mutableStateOf(false) }
    var lastResult by remember { mutableStateOf<Boolean?>(null) }
    var questionShownAt by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val batchWords = remember(uiState.currentLesson.id, batchSize, uiState.difficultWords) {
        val lessonWords = uiState.currentLesson.vocabulary
        val pool = if (lessonWords.size >= batchSize) lessonWords else (lessonWords + uiState.allWords).distinctBy { it.id }
        pool.take(batchSize)
    }

    KokoroPanel {
        Text(
            text = "${t("studyBatchTab")} · ${KokoroStrings.pluralWords(batchWords.size, locale)}",
            style = MaterialTheme.typography.titleLarge,
            color = colors.ink
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${t("lesson")} ${uiState.currentLesson.order}: ${uiState.currentLesson.title.forLocale(locale)}",
            style = MaterialTheme.typography.bodySmall,
            color = colors.soft
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Batch size selector (5..10) + Direction toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(5, 7, 10).forEach { sz ->
                FilterChipPill(
                    label = "$sz",
                    selected = batchSize == sz,
                    tag = "batch_size_$sz",
                    onClick = {
                        batchSize = sz
                        stageQuiz = false
                        quizIndex = 0
                        score = 0
                    }
                )
            }
            FilterChipPill(
                label = if (reverseDirection) t("reverseDir") else t("forwardDir"),
                selected = reverseDirection,
                tag = "batch_direction_toggle",
                onClick = { reverseDirection = !reverseDirection }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!stageQuiz) {
            // Preview batch cards before quiz
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                batchWords.forEach { w ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.paperSubtle,
                        border = BorderStroke(1.dp, colors.line),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${w.kanji} (${w.kana})",
                                    fontFamily = NotoSerifJpFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = colors.ink
                                )
                                Text(
                                    text = w.romaji,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.soft
                                )
                            }
                            Text(
                                text = w.meaning.forLocale(locale),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.accent
                            )
                            if (associationMode) {
                                w.association?.forLocale(locale)?.takeIf { it.isNotBlank() }?.let { cue ->
                                    Text(
                                        text = cue,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.soft
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BatchQuizMode.entries.forEach { m ->
                    FilterChipPill(
                        label = t(m.key),
                        selected = quizMode == m,
                        tag = "batch_mode_${m.name.lowercase()}",
                        onClick = { quizMode = m }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            KokoroPrimaryButton(
                text = t("startBatchQuiz"),
                icon = KokoroIcons.Play,
                onClick = {
                    stageQuiz = true
                    quizIndex = 0
                    score = 0
                    lastResult = null
                    typedInput = ""
                    selfRevealed = false
                    questionShownAt = System.currentTimeMillis()
                },
                testTag = "batch_start_quiz"
            )
        } else if (quizIndex >= batchWords.size) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = t("batchQuizDone"),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink
                )
                Text(
                    text = "$score / ${batchWords.size}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.accent
                )
                KokoroPrimaryButton(
                    text = t("replay"),
                    icon = KokoroIcons.Refresh,
                    onClick = {
                        stageQuiz = false
                        quizIndex = 0
                        score = 0
                        lastResult = null
                    },
                    testTag = "batch_quiz_replay"
                )
            }
        } else {
            val target = batchWords[quizIndex]
            val promptText = if (reverseDirection) target.meaning.forLocale(locale) else target.kanji
            val answerText = if (reverseDirection) "${target.kanji} (${target.kana})" else target.meaning.forLocale(locale)

            Text(
                text = "${quizIndex + 1} / ${batchWords.size}",
                style = MaterialTheme.typography.labelMedium,
                color = colors.accent
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = promptText,
                fontFamily = NotoSerifJpFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = colors.ink
            )
            if (!reverseDirection && uiState.prefs.showFurigana) {
                Text(
                    text = target.kana,
                    fontFamily = NotoSansJpFamily,
                    fontSize = 14.sp,
                    color = colors.soft
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            fun submitAnswer(ok: Boolean) {
                val elapsed = (System.currentTimeMillis() - questionShownAt).coerceAtLeast(300L)
                onRecordWordDrill(target.id, ok, elapsed)
                if (ok) score++
                lastResult = ok
            }

            when (quizMode) {
                BatchQuizMode.CHOICE -> {
                    val distractors = remember(target.id, reverseDirection, uiState.allWords) {
                        val others = uiState.allWords.filter { it.id != target.id }.shuffled().take(3)
                        (others + target).shuffled()
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        distractors.forEachIndexed { idx, opt ->
                            val label = if (reverseDirection) "${opt.kanji} · ${opt.kana}" else opt.meaning.forLocale(locale)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.paperSubtle,
                                border = BorderStroke(1.dp, colors.line),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .testTag("batch_choice_$idx")
                                    .clickable(enabled = lastResult == null) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        submitAnswer(opt.id == target.id)
                                    }
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(text = label, style = MaterialTheme.typography.bodyMedium, color = colors.ink)
                                }
                            }
                        }
                    }
                }
                BatchQuizMode.TYPE -> {
                    OutlinedTextField(
                        value = typedInput,
                        onValueChange = { typedInput = it },
                        singleLine = true,
                        placeholder = { Text(t("typeAnswerPlaceholder")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (lastResult == null) {
                        KokoroPrimaryButton(
                            text = t("checkAnswer"),
                            onClick = {
                                val norm = typedInput.trim().lowercase()
                                val ok = if (reverseDirection) {
                                    norm == target.kanji.lowercase() ||
                                        norm == target.kana.lowercase() ||
                                        norm == target.romaji.lowercase()
                                } else {
                                    target.meaning.forLocale(locale).lowercase().contains(norm) && norm.length >= 2
                                }
                                submitAnswer(ok)
                            },
                            enabled = typedInput.isNotBlank(),
                            testTag = "batch_type_check"
                        )
                    }
                }
                BatchQuizMode.SELF_CHECK -> {
                    if (!selfRevealed) {
                        KokoroPrimaryButton(
                            text = t("showAnswer"),
                            onClick = { selfRevealed = true },
                            testTag = "batch_self_reveal"
                        )
                    } else {
                        Text(
                            text = answerText,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.accent
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        if (lastResult == null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChipPill(
                                    label = t("again"),
                                    selected = false,
                                    tag = "batch_self_miss",
                                    onClick = { submitAnswer(false) }
                                )
                                FilterChipPill(
                                    label = t("good"),
                                    selected = true,
                                    tag = "batch_self_hit",
                                    onClick = { submitAnswer(true) }
                                )
                            }
                        }
                    }
                }
            }

            if (lastResult != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (lastResult == true) t("correct") else "${t("tryAgain")} · $answerText",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (lastResult == true) colors.feedbackRight else colors.feedbackWrong
                )
                Spacer(modifier = Modifier.height(8.dp))
                KokoroPrimaryButton(
                    text = t("next"),
                    icon = KokoroIcons.ArrowForward,
                    onClick = {
                        quizIndex++
                        lastResult = null
                        typedInput = ""
                        selfRevealed = false
                        questionShownAt = System.currentTimeMillis()
                    },
                    testTag = "batch_next"
                )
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
