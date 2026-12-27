package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CompanionChoice
import com.example.data.Lesson
import com.example.data.ReviewMode
import com.example.data.VocabWord
import com.example.domain.SrsScheduler
import com.example.i18n.KokoroLocale
import com.example.ui.KokoroUiState
import com.example.ui.components.ChibiMood
import com.example.ui.components.ChibiSprite
import com.example.ui.components.JapaneseReadingText
import com.example.ui.components.KokoroPanel
import com.example.ui.components.KokoroPrimaryButton
import com.example.ui.theme.KokoroIcons
import com.example.ui.theme.KokoroMotion
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.NotoSerifJpFamily
import kotlin.math.roundToInt

private enum class ReviewQueueFilter(val key: String, val labelKey: String) {
    ALL("all", "reviewFilterAll"),
    DIFFICULT("difficult", "reviewFilterDifficult"),
    MISTAKES("mistakes", "reviewFilterMistakes")
}

/**
 * Flashcards & SRS Review 3.0 (KOKORO 4.7):
 * - 7-day due forecast & retention rate analytics panel
 * - Queue filters: All due, Difficult only, Recent mistakes
 * - Per-word review history bottom sheet (SM-2 reps, ease, lapses, recall latency)
 * - 3D Y-axis card flip in Self-check mode (instant under Reduce Motion)
 * - Real response latency tracking into WordTelemetry
 * - Clean layout without inline experimental disclaimer clutter (housed in Settings)
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreen(
    uiState: KokoroUiState,
    onSelectLesson: (Lesson) -> Unit,
    onSetReverse: (Boolean) -> Unit,
    onSetMode: (ReviewMode) -> Unit,
    onCommitReview: (String, Int, Long) -> Unit,
    onNavigateHome: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val reduceMotion = KokoroThemeTokens.reduceMotion
    val t = uiState::t
    val locale = uiState.prefs.locale
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current.density

    var queueFilter by remember { mutableStateOf(ReviewQueueFilter.ALL) }
    var shuffled by remember { mutableStateOf(false) }
    var shuffleSeed by remember { mutableIntStateOf(0) }
    var retryMistakesOnly by remember { mutableStateOf(false) }
    var showForecastExpanded by remember { mutableStateOf(true) }
    var historyWord by remember { mutableStateOf<VocabWord?>(null) }

    // Session metrics
    var sessionReviewed by remember { mutableIntStateOf(0) }
    var sessionGoodOrEasy by remember { mutableIntStateOf(0) }
    val trickyWords = remember { mutableStateListOf<VocabWord>() }
    val retryQueue = remember { mutableStateListOf<VocabWord>() }

    val difficultWordIds = remember(uiState.difficultWords) {
        uiState.difficultWords.map { it.first.id }.toSet()
    }
    val recentMistakeWordIds = remember(uiState.reviewEvents) {
        uiState.reviewEvents
            .filter { it.grade <= 2 }
            .take(30)
            .map { it.wordId }
            .toSet()
    }

    val scopeWords = remember(queueFilter, uiState.allWords, difficultWordIds, recentMistakeWordIds) {
        when (queueFilter) {
            ReviewQueueFilter.ALL -> uiState.allWords
            ReviewQueueFilter.DIFFICULT -> uiState.allWords.filter { it.id in difficultWordIds }
            ReviewQueueFilter.MISTAKES -> uiState.allWords.filter { it.id in recentMistakeWordIds }
        }
    }

    val nowMs = remember(uiState.reviewEvents.size, uiState.srsCardsByKey.size, queueFilter, shuffleSeed) {
        System.currentTimeMillis()
    }
    val rawDueQueue = remember(scopeWords, uiState.srsCardsByKey, uiState.reviewEvents, uiState.prefs, nowMs, queueFilter) {
        if (queueFilter == ReviewQueueFilter.ALL) {
            SrsScheduler.dueQueue(
                words = scopeWords,
                cardsByKey = uiState.srsCardsByKey,
                events = uiState.reviewEvents,
                prefs = uiState.prefs,
                nowMs = nowMs
            )
        } else {
            // In Difficult / Recent Mistakes modes, include due items first, then remaining items in scope
            val due = SrsScheduler.dueQueue(
                words = scopeWords,
                cardsByKey = uiState.srsCardsByKey,
                events = uiState.reviewEvents,
                prefs = uiState.prefs,
                nowMs = nowMs
            )
            if (due.isNotEmpty()) due else scopeWords.take(uiState.prefs.dailyTarget.coerceAtLeast(8))
        }
    }

    val activeQueue = remember(rawDueQueue, shuffled, shuffleSeed, retryMistakesOnly, retryQueue.size) {
        if (retryMistakesOnly) retryQueue.toList()
        else if (shuffled) rawDueQueue.shuffled(kotlin.random.Random(shuffleSeed))
        else rawDueQueue
    }

    val currentWord = activeQueue.firstOrNull()
    val totalBatch = (sessionReviewed + activeQueue.size).coerceAtLeast(1)

    var cardShownAtMs by remember(currentWord?.id, uiState.prefs.reviewMode, uiState.prefs.reviewReverse) {
        mutableLongStateOf(System.currentTimeMillis())
    }
    var revealed by remember(currentWord?.id, uiState.prefs.reviewMode, uiState.prefs.reviewReverse) {
        mutableStateOf(false)
    }
    var selectedChoiceIndex by remember(currentWord?.id, uiState.prefs.reviewMode, uiState.prefs.reviewReverse) {
        mutableStateOf<Int?>(null)
    }
    var typedInput by remember(currentWord?.id, uiState.prefs.reviewMode, uiState.prefs.reviewReverse) {
        mutableStateOf("")
    }
    var typedMatched by remember(currentWord?.id, uiState.prefs.reviewMode, uiState.prefs.reviewReverse) {
        mutableStateOf<Boolean?>(null)
    }

    val choices: List<VocabWord> = remember(currentWord?.id, uiState.allWords) {
        if (currentWord == null) emptyList()
        else {
            val distractors = uiState.allWords
                .filter { it.id != currentWord.id }
                .shuffled(kotlin.random.Random(currentWord.id.hashCode()))
                .take(3)
            (distractors + currentWord).shuffled(kotlin.random.Random(currentWord.id.hashCode() + 31))
        }
    }

    val chibiMood = when {
        currentWord == null -> ChibiMood.WIN
        typedMatched == true -> ChibiMood.WIN
        typedMatched == false -> ChibiMood.THINK
        selectedChoiceIndex != null && choices.getOrNull(selectedChoiceIndex!!)?.id == currentWord.id -> ChibiMood.WIN
        selectedChoiceIndex != null -> ChibiMood.THINK
        revealed -> ChibiMood.SUPPORT
        else -> ChibiMood.HAPPY
    }

    fun submitGrade(word: VocabWord, score: Int) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val elapsedMs = (System.currentTimeMillis() - cardShownAtMs).coerceIn(300L, 45_000L)
        sessionReviewed++
        if (score >= 3) {
            sessionGoodOrEasy++
        } else if (trickyWords.none { it.id == word.id }) {
            trickyWords.add(word)
        }
        if (retryMistakesOnly) {
            retryQueue.removeAll { it.id == word.id }
            if (score == 1) retryQueue.add(word)
            if (retryQueue.isEmpty()) retryMistakesOnly = false
        }
        onCommitReview(word.id, score, elapsedMs)
        revealed = false
        selectedChoiceIndex = null
        typedInput = ""
        typedMatched = null
        cardShownAtMs = System.currentTimeMillis()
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
        // Controls header: Mode, Direction, Filter, Shuffle
        item(key = "review_controls") {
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
                        text = t("review"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.ink
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (shuffled) colors.tint else colors.card,
                        border = BorderStroke(1.dp, if (shuffled) colors.accent else colors.line),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .testTag("review_shuffle_toggle")
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                shuffled = !shuffled
                                shuffleSeed++
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = KokoroIcons.Shuffle,
                                contentDescription = t("shuffle"),
                                tint = if (shuffled) colors.accent else colors.soft,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${activeQueue.size} ${t("remaining")}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (shuffled) colors.accent else colors.ink
                            )
                        }
                    }
                }

                // Queue filter chips (All due / Difficult / Recent mistakes)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReviewQueueFilter.entries.forEach { f ->
                        val active = queueFilter == f
                        val badgeCount = when (f) {
                            ReviewQueueFilter.ALL -> null
                            ReviewQueueFilter.DIFFICULT -> difficultWordIds.size
                            ReviewQueueFilter.MISTAKES -> recentMistakeWordIds.size
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) colors.tint else colors.card,
                            border = BorderStroke(1.dp, if (active) colors.accent else colors.line),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .testTag("review_filter_${f.key}")
                                .clickable {
                                    queueFilter = f
                                    retryMistakesOnly = false
                                }
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 13.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (badgeCount != null) "${t(f.labelKey)} ($badgeCount)" else t(f.labelKey),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) colors.accent else colors.ink
                                )
                            }
                        }
                    }
                }

                // Mode chips & Direction toggle
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        ReviewMode.SELF to "selfCheck",
                        ReviewMode.CHOICE to "choice",
                        ReviewMode.TYPE to "type"
                    ).forEach { (mode, labelKey) ->
                        val active = uiState.prefs.reviewMode == mode
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) colors.action else colors.card,
                            border = BorderStroke(1.dp, if (active) colors.action else colors.line),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .testTag("review_mode_${mode.key}")
                                .clickable { onSetMode(mode) }
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = t(labelKey),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) Color.White else colors.ink
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (uiState.prefs.reviewReverse) colors.tint else colors.card,
                        border = BorderStroke(
                            1.dp,
                            if (uiState.prefs.reviewReverse) colors.accent else colors.line
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .testTag("review_direction_toggle")
                            .clickable { onSetReverse(!uiState.prefs.reviewReverse) }
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (uiState.prefs.reviewReverse) t("reverse") else t("forward"),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (uiState.prefs.reviewReverse) colors.accent else colors.ink
                            )
                        }
                    }
                }

                // Progress bar across batch
                if (activeQueue.isNotEmpty() || sessionReviewed > 0) {
                    val fraction = (sessionReviewed.toFloat() / totalBatch).coerceIn(0f, 1f)
                    val animFrac by animateFloatAsState(
                        targetValue = fraction,
                        animationSpec = tween(if (reduceMotion) 0 else KokoroMotion.STANDARD_MS),
                        label = "review_progress"
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(colors.paperSubtle)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animFrac)
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(colors.action)
                        )
                    }
                }
            }
        }

        // Main Flashcard or Session Summary
        item(key = "review_stage") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                if (currentWord == null) {
                    ReviewSessionSummaryCard(
                        uiState = uiState,
                        sessionReviewed = sessionReviewed,
                        sessionGoodOrEasy = sessionGoodOrEasy,
                        trickyWords = trickyWords,
                        nextDueMs = SrsScheduler.nextDueTimestamp(
                            words = scopeWords,
                            cardsByKey = uiState.srsCardsByKey,
                            reverse = uiState.prefs.reviewReverse,
                            nowMs = nowMs
                        ),
                        nowMs = nowMs,
                        onRetryTricky = {
                            retryQueue.clear()
                            retryQueue.addAll(trickyWords)
                            retryMistakesOnly = true
                        },
                        onNavigateHome = onNavigateHome
                    )
                } else {
                    val cardKey = SrsScheduler.cardKey(currentWord.id, uiState.prefs.reviewReverse)
                    val existingCard = uiState.srsCardsByKey[cardKey]

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (uiState.prefs.reviewMode == ReviewMode.SELF) {
                            val targetRotation = if (revealed) 180f else 0f
                            val rotation by animateFloatAsState(
                                targetValue = targetRotation,
                                animationSpec = tween(if (reduceMotion) 0 else KokoroMotion.FLIP_MS),
                                label = "card_flip"
                            )
                            val showingBack = rotation >= 90f

                            Surface(
                                shape = RoundedCornerShape(26.dp),
                                color = colors.card,
                                border = BorderStroke(1.dp, if (showingBack) colors.accent else colors.line),
                                shadowElevation = if (colors.isDark) 0.dp else 4.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 246.dp)
                                    .graphicsLayer {
                                        rotationY = rotation
                                        cameraDistance = 12f * density
                                    }
                                    .clip(RoundedCornerShape(26.dp))
                                    .testTag("review_flashcard_flip")
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        revealed = !revealed
                                    }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp)
                                        .graphicsLayer {
                                            if (showingBack) rotationY = 180f
                                        }
                                ) {
                                    // Per-word history info trigger in top-end corner
                                    IconButton(
                                        onClick = { historyWord = currentWord },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .testTag("review_card_history")
                                    ) {
                                        Icon(
                                            imageVector = KokoroIcons.Info,
                                            contentDescription = t("reviewWordHistory"),
                                            tint = colors.soft,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        if (uiState.prefs.friend != CompanionChoice.HIDE) {
                                            ChibiSprite(
                                                friend = uiState.prefs.friend,
                                                mood = chibiMood,
                                                charm = uiState.prefs.charm,
                                                size = 64.dp
                                            )
                                        }
                                        if (!showingBack) {
                                            if (uiState.prefs.reviewReverse) {
                                                Text(
                                                    text = currentWord.meaning.forLocale(locale),
                                                    style = MaterialTheme.typography.headlineMedium,
                                                    color = colors.ink,
                                                    textAlign = TextAlign.Center
                                                )
                                            } else {
                                                JapaneseReadingText(
                                                    text = currentWord.kanji,
                                                    prefs = uiState.prefs,
                                                    latinOverride = currentWord.romaji,
                                                    fontSize = 34.sp,
                                                    fontFamily = NotoSerifJpFamily,
                                                    centered = true
                                                )
                                            }
                                            Text(
                                                text = t("showAnswer"),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = colors.accent
                                            )
                                        } else {
                                            JapaneseReadingText(
                                                text = currentWord.kanji,
                                                prefs = uiState.prefs,
                                                latinOverride = currentWord.romaji,
                                                fontSize = 30.sp,
                                                fontFamily = NotoSerifJpFamily,
                                                centered = true
                                            )
                                            Text(
                                                text = currentWord.meaning.forLocale(locale),
                                                style = MaterialTheme.typography.titleLarge,
                                                color = colors.accent,
                                                textAlign = TextAlign.Center
                                            )
                                            currentWord.association?.forLocale(locale)?.takeIf { it.isNotBlank() }?.let { hint ->
                                                Text(
                                                    text = hint,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = colors.soft,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            // Choice or Type prompt card
                            KokoroPanel {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (uiState.prefs.reviewReverse) {
                                            Text(
                                                text = currentWord.meaning.forLocale(locale),
                                                style = MaterialTheme.typography.headlineMedium,
                                                color = colors.ink
                                            )
                                        } else {
                                            JapaneseReadingText(
                                                text = currentWord.kanji,
                                                prefs = uiState.prefs,
                                                latinOverride = currentWord.romaji,
                                                fontSize = 30.sp,
                                                fontFamily = NotoSerifJpFamily
                                            )
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { historyWord = currentWord },
                                            modifier = Modifier.testTag("review_card_history")
                                        ) {
                                            Icon(
                                                imageVector = KokoroIcons.Info,
                                                contentDescription = t("reviewWordHistory"),
                                                tint = colors.soft,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        if (uiState.prefs.friend != CompanionChoice.HIDE) {
                                            ChibiSprite(
                                                friend = uiState.prefs.friend,
                                                mood = chibiMood,
                                                charm = uiState.prefs.charm,
                                                size = 64.dp
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                if (uiState.prefs.reviewMode == ReviewMode.CHOICE) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        choices.forEachIndexed { idx, opt ->
                                            val isSelected = selectedChoiceIndex == idx
                                            val isCorrect = opt.id == currentWord.id
                                            val bg = when {
                                                selectedChoiceIndex != null && isCorrect -> colors.feedbackRight.copy(alpha = 0.14f)
                                                isSelected && !isCorrect -> colors.feedbackWrong.copy(alpha = 0.14f)
                                                else -> colors.paperSubtle
                                            }
                                            val border = when {
                                                selectedChoiceIndex != null && isCorrect -> colors.feedbackRight
                                                isSelected && !isCorrect -> colors.feedbackWrong
                                                else -> colors.line
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(15.dp),
                                                color = bg,
                                                border = BorderStroke(1.dp, border),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 52.dp)
                                                    .clip(RoundedCornerShape(15.dp))
                                                    .testTag("review_choice_$idx")
                                                    .clickable(enabled = selectedChoiceIndex == null) {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        selectedChoiceIndex = idx
                                                        revealed = true
                                                    }
                                            ) {
                                                Box(
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                                    contentAlignment = Alignment.CenterStart
                                                ) {
                                                    if (uiState.prefs.reviewReverse) {
                                                        JapaneseReadingText(
                                                            text = opt.kanji,
                                                            prefs = uiState.prefs,
                                                            latinOverride = opt.romaji,
                                                            fontSize = 18.sp
                                                        )
                                                    } else {
                                                        Text(
                                                            text = opt.meaning.forLocale(locale),
                                                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                                            color = colors.ink
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    OutlinedTextField(
                                        value = typedInput,
                                        onValueChange = { typedInput = it },
                                        singleLine = true,
                                        placeholder = { Text(t("typePlaceholder")) },
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                        keyboardActions = KeyboardActions(onDone = {
                                            if (!revealed && typedInput.isNotBlank()) {
                                                typedMatched = SrsScheduler.matchesAnswer(
                                                    currentWord, typedInput, uiState.prefs.reviewReverse, locale
                                                )
                                                revealed = true
                                            }
                                        }),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("review_type_input")
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    if (!revealed) {
                                        KokoroPrimaryButton(
                                            text = t("check"),
                                            onClick = {
                                                typedMatched = SrsScheduler.matchesAnswer(
                                                    currentWord, typedInput, uiState.prefs.reviewReverse, locale
                                                )
                                                revealed = true
                                            },
                                            testTag = "review_type_check"
                                        )
                                    } else {
                                        Text(
                                            text = if (typedMatched == true) t("correct")
                                            else "${currentWord.kanji} · ${currentWord.meaning.forLocale(locale)}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (typedMatched == true) colors.feedbackRight else colors.feedbackWrong
                                        )
                                    }
                                }
                            }
                        }

                        // Real-interval grading bar (Again / Hard / Good / Easy)
                        if (revealed) {
                            val gradeSpecs = listOf(
                                Triple(1, "again", colors.feedbackWrong),
                                Triple(2, "hard", colors.streakAmber),
                                Triple(3, "good", colors.feedbackRight),
                                Triple(4, "easy", colors.accent)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                gradeSpecs.forEach { (score, labelKey, tint) ->
                                    val previewCard = remember(existingCard, score, nowMs) {
                                        SrsScheduler.grade(existingCard, currentWord.id, uiState.prefs.reviewReverse, score, nowMs)
                                    }
                                    val intervalText = formatIntervalPreview(previewCard.dueAt - nowMs, locale)
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = tint.copy(alpha = 0.13f),
                                        border = BorderStroke(1.dp, tint.copy(alpha = 0.55f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 60.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .testTag("review_grade_$score")
                                            .clickable { submitGrade(currentWord, score) }
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = t(labelKey),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = tint,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = intervalText,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.soft,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        } else if (uiState.prefs.reviewMode == ReviewMode.SELF) {
                            KokoroPrimaryButton(
                                text = t("showAnswer"),
                                onClick = { revealed = true },
                                testTag = "review_show_answer"
                            )
                        }
                    }
                }
            }
        }

        // 7-day Forecast & Retention Analytics card
        item(key = "review_analytics") {
            val analytics = uiState.reviewAnalytics
            KokoroPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable { showForecastExpanded = !showForecastExpanded },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = t("reviewForecastTitle"),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.ink
                    )
                    Icon(
                        imageVector = if (showForecastExpanded) KokoroIcons.ChevronUp else KokoroIcons.ChevronDown,
                        contentDescription = null,
                        tint = colors.soft,
                        modifier = Modifier.size(20.dp)
                    )
                }

                AnimatedVisibility(visible = showForecastExpanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SummaryStatPill(
                                label = t("retentionRate"),
                                value = if (analytics.totalReviews == 0) "—" else "${analytics.retentionPercent}%",
                                modifier = Modifier.weight(1f)
                            )
                            SummaryStatPill(
                                label = t("dueToday"),
                                value = "${analytics.dueTodayCount}",
                                modifier = Modifier.weight(1f)
                            )
                            SummaryStatPill(
                                label = t("masteredCards"),
                                value = "${analytics.masteredCardsCount}",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // 7-day bar chart
                        val maxDue = (analytics.forecast7Days.maxOfOrNull { it.dueCount } ?: 1).coerceAtLeast(1)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(86.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            analytics.forecast7Days.forEach { day ->
                                val barFraction = (day.dueCount.toFloat() / maxDue).coerceIn(0.08f, 1f)
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom
                                ) {
                                    Text(
                                        text = "${day.dueCount}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (day.dayOffset == 0) colors.accent else colors.soft
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.65f)
                                            .height((44f * barFraction).dp)
                                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                            .background(if (day.dayOffset == 0) colors.action else colors.accent.copy(alpha = 0.35f))
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (day.dayOffset == 0) t("todayShort") else "+${day.dayOffset}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.soft,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Per-word Review History bottom sheet
    historyWord?.let { word ->
        val cardKey = SrsScheduler.cardKey(word.id, uiState.prefs.reviewReverse)
        val card = uiState.srsCardsByKey[cardKey]
        val telemetry = uiState.wordTelemetryByWordId[word.id]
        val wordEvents = uiState.reviewEvents.filter { it.wordId == word.id }.take(8)
        ModalBottomSheet(
            onDismissRequest = { historyWord = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.card,
            contentColor = colors.ink,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = t("reviewWordHistory"),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink
                )
                Text(
                    text = "${word.kanji} (${word.kana}) · ${word.meaning.forLocale(locale)}",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.accent
                )
                HorizontalDivider(color = colors.line)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryStatPill(
                        label = t("srsReps"),
                        value = "${card?.repetitions ?: 0}",
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatPill(
                        label = t("srsEase"),
                        value = card?.let { "%.2f".format(it.easeFactor) } ?: "2.50",
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatPill(
                        label = t("srsLapses"),
                        value = "${card?.lapses ?: 0}",
                        modifier = Modifier.weight(1f)
                    )
                }
                if (telemetry != null) {
                    Text(
                        text = "${t("avgRecallTime")}: ${"%.1f".format(telemetry.avgResponseMs / 1000.0)}s · ${t("wrongCountLabel")}: ${telemetry.wrongCount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.soft
                    )
                }
                if (wordEvents.isEmpty()) {
                    Text(
                        text = t("noReviewHistoryYet"),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.soft
                    )
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        wordEvents.forEach { ev ->
                            val (lblKey, tint) = when (ev.grade) {
                                1 -> "again" to colors.feedbackWrong
                                2 -> "hard" to colors.streakAmber
                                3 -> "good" to colors.feedbackRight
                                else -> "easy" to colors.accent
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = tint.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, tint.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = t(lblKey),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tint,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun ReviewSessionSummaryCard(
    uiState: KokoroUiState,
    sessionReviewed: Int,
    sessionGoodOrEasy: Int,
    trickyWords: List<VocabWord>,
    nextDueMs: Long?,
    nowMs: Long,
    onRetryTricky: () -> Unit,
    onNavigateHome: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val t = uiState::t
    val accuracy = if (sessionReviewed == 0) 100 else ((100f * sessionGoodOrEasy) / sessionReviewed).roundToInt()

    KokoroPanel {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.prefs.friend != CompanionChoice.HIDE) {
                ChibiSprite(
                    friend = uiState.prefs.friend,
                    mood = ChibiMood.WIN,
                    charm = uiState.prefs.charm,
                    size = 92.dp
                )
            }
            Text(
                text = if (sessionReviewed > 0) t("sessionSummary") else t("allCaughtUp"),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.ink,
                textAlign = TextAlign.Center
            )

            if (sessionReviewed > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryStatPill(
                        label = t("cardsReviewed"),
                        value = "$sessionReviewed",
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatPill(
                        label = t("accuracy"),
                        value = "$accuracy%",
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatPill(
                        label = t("hardWords"),
                        value = "${trickyWords.size}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (nextDueMs != null && nextDueMs > nowMs) {
                Text(
                    text = "${t("nextDue")}: ${formatIntervalPreview(nextDueMs - nowMs, uiState.prefs.locale)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.soft
                )
            }

            if (trickyWords.isNotEmpty()) {
                KokoroPrimaryButton(
                    text = "${t("retryMistakes")} (${trickyWords.size})",
                    icon = KokoroIcons.Refresh,
                    onClick = onRetryTricky,
                    testTag = "review_retry_mistakes"
                )
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = colors.paperSubtle,
                border = BorderStroke(1.dp, colors.line),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .testTag("review_back_home")
                    .clickable(onClick = onNavigateHome)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = t("home"),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.ink
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryStatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.paperSubtle,
        border = BorderStroke(1.dp, colors.line),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = colors.accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.soft,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatIntervalPreview(deltaMs: Long, locale: KokoroLocale): String {
    val minutes = (deltaMs / 60_000L).coerceAtLeast(1L)
    if (minutes < 60L) {
        return when (locale) {
            KokoroLocale.RU -> "${minutes}м"
            KokoroLocale.UZ -> "${minutes}d"
            KokoroLocale.EN -> "${minutes}m"
        }
    }
    val hours = minutes / 60L
    if (hours < 24L) {
        return when (locale) {
            KokoroLocale.RU -> "${hours}ч"
            KokoroLocale.UZ -> "${hours}s"
            KokoroLocale.EN -> "${hours}h"
        }
    }
    val days = (hours / 24L).coerceAtLeast(1L)
    return when (locale) {
        KokoroLocale.RU -> "${days}д"
        KokoroLocale.UZ -> "${days}k"
        KokoroLocale.EN -> "${days}d"
    }
}
