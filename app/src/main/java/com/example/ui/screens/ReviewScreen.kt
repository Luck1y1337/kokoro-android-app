package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Lesson
import com.example.data.ReviewMode
import com.example.data.VocabWord
import com.example.domain.SrsScheduler
import com.example.ui.KokoroUiState
import com.example.ui.components.ChibiMood
import com.example.ui.components.ChibiSprite
import com.example.ui.components.JapaneseReadingText
import com.example.ui.components.KokoroBannerHeader
import com.example.ui.components.KokoroPanel
import com.example.ui.components.KokoroPrimaryButton
import com.example.ui.theme.BannerSubText
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.NightDeep
import com.example.ui.theme.NotoSerifJpFamily
import kotlinx.coroutines.delay
import java.text.DateFormat
import java.util.Date

@Composable
fun ReviewScreen(
    uiState: KokoroUiState,
    onSelectLesson: (Lesson) -> Unit,
    onSetReverse: (Boolean) -> Unit,
    onSetMode: (ReviewMode) -> Unit,
    onCommitReview: (wordId: String, score: Int) -> Unit,
    onNavigateHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    val haptics = LocalHapticFeedback.current
    val lesson = uiState.currentLesson
    val words = lesson.vocabulary

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(5_000L)
            nowMs = System.currentTimeMillis()
        }
    }

    var freePracticeQueue by remember(lesson.id, uiState.prefs.reviewReverse) {
        mutableStateOf<List<VocabWord>?>(null)
    }
    var sessionTick by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showHistory by rememberSaveable { mutableStateOf(false) }

    val dueList = remember(
        words,
        uiState.srsCardsByKey,
        uiState.reviewEvents,
        uiState.prefs.reviewReverse,
        uiState.prefs.dailyNewLimit,
        uiState.prefs.dailyReviewLimit,
        nowMs,
        sessionTick
    ) {
        SrsScheduler.dueQueue(
            words = words,
            cardsByKey = uiState.srsCardsByKey,
            events = uiState.reviewEvents,
            prefs = uiState.prefs,
            nowMs = maxOf(nowMs, sessionTick)
        )
    }

    val isFree = freePracticeQueue != null
    val activeQueue = freePracticeQueue ?: dueList
    val currentWord = activeQueue.firstOrNull()
    val nextDueAt = remember(words, uiState.srsCardsByKey, uiState.prefs.reviewReverse, nowMs) {
        SrsScheduler.nextDueTimestamp(words, uiState.srsCardsByKey, uiState.prefs.reviewReverse, nowMs)
    }

    // Per-card interaction state keyed by word + mode + direction + sessionTick
    val cardStateKey = "${currentWord?.id}_${uiState.prefs.reviewReverse}_${uiState.prefs.reviewMode}_${isFree}_$sessionTick"
    var typedAnswer by remember(cardStateKey) { mutableStateOf("") }
    var answerResult by remember(cardStateKey) { mutableStateOf<Boolean?>(null) }

    // Deterministic choices list (up to 4 options including the target word)
    val choiceOptions = remember(cardStateKey) {
        if (currentWord == null) emptyList()
        else {
            val distractors = words.filter { it.id != currentWord.id }.take(3)
            (listOf(currentWord) + distractors).sortedBy { (it.id + cardStateKey).hashCode() }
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
                .widthIn(max = 780.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LessonSelectorBar(uiState = uiState, onSelectLesson = onSelectLesson)

            KokoroBannerHeader(
                title = uiState.t("review"),
                trailingBadge = "${uiState.t(if (isFree) "free" else "due")} · ${activeQueue.size}",
                subtitle = uiState.t("srsNote")
            )

            // Direction & Mode Switchers
            KokoroPanel(contentPadding = PaddingValues(14.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SegmentedSwitchRow(
                        options = listOf(
                            false to uiState.t("forward"),
                            true to uiState.t("reverse")
                        ),
                        selected = uiState.prefs.reviewReverse,
                        onSelect = { rev ->
                            freePracticeQueue = null
                            sessionTick = System.currentTimeMillis()
                            onSetReverse(rev)
                        }
                    )
                    SegmentedSwitchRow(
                        options = listOf(
                            ReviewMode.CHOICE to uiState.t("choice"),
                            ReviewMode.TYPE to uiState.t("type"),
                            ReviewMode.SELF to uiState.t("self")
                        ),
                        selected = uiState.prefs.reviewMode,
                        onSelect = { mode -> onSetMode(mode) }
                    )
                }
            }

            // Flashcard Body
            if (currentWord != null) {
                KokoroPanel(shape = RoundedCornerShape(24.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Illustrated Dark Torii Prompt Card
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 148.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(NightDeep),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.art_gate),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xF0152035), Color(0xBC152035))
                                        )
                                    )
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (uiState.prefs.reviewReverse) {
                                    Text(
                                        text = currentWord.meaning.forLocale(uiState.prefs.locale),
                                        style = MaterialTheme.typography.headlineLarge.copy(
                                            fontSize = 28.sp,
                                            color = Color.White,
                                            textAlign = TextAlign.Center
                                        ),
                                        modifier = Modifier.testTag("review_card_prompt")
                                    )
                                } else {
                                    JapaneseReadingText(
                                        text = currentWord.kanji,
                                        prefs = uiState.prefs,
                                        latinOverride = currentWord.romaji,
                                        fontSize = 36.sp,
                                        fontFamily = NotoSerifJpFamily,
                                        textColor = Color.White,
                                        furiganaColor = BannerSubText,
                                        romajiColor = BannerSubText,
                                        centered = true,
                                        modifier = Modifier.testTag("review_card_prompt")
                                    )
                                }
                            }
                        }

                        if (answerResult == null) {
                            when (uiState.prefs.reviewMode) {
                                ReviewMode.CHOICE -> {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        choiceOptions.forEachIndexed { idx, opt ->
                                            Surface(
                                                shape = RoundedCornerShape(16.dp),
                                                color = colors.paper,
                                                border = BorderStroke(1.dp, colors.line),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 56.dp)
                                                    .testTag("review_choice_$idx")
                                                    .clickable {
                                                        val ok = opt.id == currentWord.id
                                                        haptics.performHapticFeedback(
                                                            if (ok) HapticFeedbackType.TextHandleMove else HapticFeedbackType.LongPress
                                                        )
                                                        answerResult = ok
                                                    }
                                            ) {
                                                Box(
                                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (uiState.prefs.reviewReverse) {
                                                        JapaneseReadingText(
                                                            text = opt.kanji,
                                                            prefs = uiState.prefs,
                                                            latinOverride = opt.romaji,
                                                            fontSize = 20.sp,
                                                            centered = true
                                                        )
                                                    } else {
                                                        Text(
                                                            text = opt.meaning.forLocale(uiState.prefs.locale),
                                                            style = MaterialTheme.typography.titleMedium,
                                                            color = colors.ink,
                                                            textAlign = TextAlign.Center
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                ReviewMode.TYPE -> {
                                    OutlinedTextField(
                                        value = typedAnswer,
                                        onValueChange = { typedAnswer = it },
                                        label = { Text(uiState.t("answer")) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                        keyboardActions = KeyboardActions(
                                            onDone = {
                                                if (typedAnswer.isNotBlank()) {
                                                    answerResult = SrsScheduler.matchesAnswer(
                                                        word = currentWord,
                                                        input = typedAnswer,
                                                        reverse = uiState.prefs.reviewReverse,
                                                        locale = uiState.prefs.locale
                                                    )
                                                }
                                            }
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("review_type_input")
                                    )
                                    KokoroPrimaryButton(
                                        text = uiState.t("check"),
                                        enabled = typedAnswer.isNotBlank(),
                                        testTag = "review_type_check",
                                        onClick = {
                                            answerResult = SrsScheduler.matchesAnswer(
                                                word = currentWord,
                                                input = typedAnswer,
                                                reverse = uiState.prefs.reviewReverse,
                                                locale = uiState.prefs.locale
                                            )
                                        }
                                    )
                                }

                                ReviewMode.SELF -> {
                                    KokoroPrimaryButton(
                                        text = uiState.t("flip"),
                                        testTag = "review_reveal_button",
                                        onClick = { answerResult = true }
                                    )
                                }
                            }
                        } else {
                            // Feedback + Original Chibi Artwork + Again/Hard/Good/Easy Ratings
                            val wasRight = answerResult == true
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                ChibiSprite(
                                    friend = uiState.prefs.friend,
                                    mood = if (wasRight) ChibiMood.HAPPY else ChibiMood.SUPPORT,
                                    charm = uiState.prefs.charm,
                                    size = 76.dp
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (uiState.prefs.reviewMode != ReviewMode.SELF) {
                                        Text(
                                            text = uiState.t(if (wasRight) "right" else "miss"),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = if (wasRight) colors.feedbackRight else colors.feedbackWrong
                                        )
                                    }
                                    JapaneseReadingText(
                                        text = currentWord.kanji,
                                        prefs = uiState.prefs,
                                        latinOverride = currentWord.romaji,
                                        fontSize = 22.sp
                                    )
                                    Text(
                                        text = currentWord.meaning.forLocale(uiState.prefs.locale),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = colors.ink
                                    )
                                }
                            }

                            if (isFree) {
                                KokoroPrimaryButton(
                                    text = uiState.t("next"),
                                    testTag = "review_free_next",
                                    onClick = {
                                        freePracticeQueue = freePracticeQueue?.drop(1)
                                        sessionTick = System.currentTimeMillis()
                                    }
                                )
                            } else {
                                Text(
                                    text = uiState.t("grade"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.soft
                                )
                                val gradeItems = listOf(
                                    1 to "again",
                                    2 to "hard",
                                    3 to "good",
                                    4 to "easy"
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    gradeItems.forEach { (score, key) ->
                                        val enabled = wasRight || score == 1
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (score == 1 && !wasRight) colors.tint else colors.paper,
                                            border = BorderStroke(
                                                1.dp,
                                                if (score == 1 && !wasRight) colors.accent else colors.line
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 52.dp)
                                                .testTag("review_grade_$key")
                                                .clickable(enabled = enabled) {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    val now = System.currentTimeMillis()
                                                    onCommitReview(currentWord.id, score)
                                                    sessionTick = now
                                                }
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp)
                                            ) {
                                                Text(
                                                    text = uiState.t(key),
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = FontWeight.ExtraBold
                                                    ),
                                                    color = when {
                                                        !enabled -> colors.soft.copy(alpha = 0.4f)
                                                        score == 1 -> colors.feedbackWrong
                                                        score == 3 || score == 4 -> colors.feedbackRight
                                                        else -> colors.ink
                                                    },
                                                    textAlign = TextAlign.Center,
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
            } else {
                // Review queue finished state
                KokoroPanel {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ChibiSprite(
                            friend = uiState.prefs.friend,
                            mood = ChibiMood.WIN,
                            charm = uiState.prefs.charm,
                            size = 92.dp
                        )
                        Text(
                            text = uiState.t("finished"),
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.ink,
                            textAlign = TextAlign.Center
                        )
                        if (nextDueAt != null) {
                            val formatted = remember(nextDueAt) {
                                DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                                    .format(Date(nextDueAt))
                            }
                            Text(
                                text = "${uiState.t("later")} · $formatted",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.soft,
                                textAlign = TextAlign.Center
                            )
                        }
                        KokoroPrimaryButton(
                            text = uiState.t("home"),
                            onClick = onNavigateHome,
                            modifier = Modifier.widthIn(max = 260.dp)
                        )
                    }
                }
            }

            // Free practice / Scheduled toggle
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.card,
                border = BorderStroke(1.dp, colors.line),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("review_toggle_free_mode")
                    .clickable {
                        freePracticeQueue = if (isFree) null else words
                        sessionTick = System.currentTimeMillis()
                    }
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        text = uiState.t(if (isFree) "schedule" else "free"),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.accent
                    )
                }
            }

            // Expandable Review History
            if (uiState.reviewEvents.isNotEmpty()) {
                KokoroPanel(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { showHistory = !showHistory },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${uiState.t("history")} · ${uiState.reviewEvents.size}",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.accent
                            )
                            Icon(
                                imageVector = if (showHistory) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = colors.accent
                            )
                        }
                        AnimatedVisibility(visible = showHistory) {
                            val wordsById = remember(uiState.allWords) { uiState.allWords.associateBy { it.id } }
                            val gradeKeys = listOf("again", "hard", "good", "easy")
                            val fmt = remember { DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT) }
                            Column {
                                uiState.reviewEvents.take(25).forEach { ev ->
                                    HorizontalDivider(color = colors.line)
                                    val w = wordsById[ev.wordId]
                                    val dirKey = if (ev.cardKey.startsWith("r:")) "reverse" else "forward"
                                    val gradeKey = gradeKeys.getOrElse(ev.grade - 1) { "good" }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${w?.kanji ?: ev.wordId} · ${uiState.t(dirKey)}",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = colors.ink
                                            )
                                            Text(
                                                text = "${fmt.format(Date(ev.reviewedAt))} → ${fmt.format(Date(ev.nextDueAt))}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.soft
                                            )
                                        }
                                        Text(
                                            text = uiState.t(gradeKey),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (ev.grade == 1) colors.feedbackWrong else colors.feedbackRight
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun <T> SegmentedSwitchRow(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    val colors = KokoroThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.paper)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { (value, label) ->
            val active = value == selected
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (active) colors.action else Color.Transparent,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clickable { onSelect(value) }
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (active) Color.White else colors.ink,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                }
            }
        }
    }
}
