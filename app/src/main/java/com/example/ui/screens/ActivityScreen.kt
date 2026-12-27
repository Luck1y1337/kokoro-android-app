package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CompanionChoice
import com.example.data.Lesson
import com.example.data.Question
import com.example.ui.KokoroRoutes
import com.example.ui.KokoroUiState
import com.example.ui.components.ChibiMood
import com.example.ui.components.ChibiSprite
import com.example.ui.components.JapaneseReadingText
import com.example.ui.components.KokoroPanel
import com.example.ui.components.KokoroPrimaryButton
import com.example.ui.components.LessonPickerBar
import com.example.ui.theme.KokoroIcons
import com.example.ui.theme.KokoroMotion
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.NotoSerifJpFamily

/**
 * Practice & Quiz 2.0:
 * - Animated question transitions (respecting Reduce Motion)
 * - Live Combo streak badge + Chibi companion reactions
 * - Contextual grammar note on feedback
 * - Retry Mistakes pass for missed questions + expressive completion summary
 */
@Composable
fun ActivityScreen(
    isQuiz: Boolean,
    uiState: KokoroUiState,
    onSelectLesson: (Lesson) -> Unit,
    onRecordAnswer: (lessonId: String, questionId: String, correct: Boolean) -> Unit,
    onNavigateNextRoute: (String) -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val reduceMotion = KokoroThemeTokens.reduceMotion
    val t = uiState::t
    val lesson = uiState.currentLesson
    val locale = uiState.prefs.locale
    val haptic = LocalHapticFeedback.current

    val baseQuestions = remember(lesson.id, isQuiz) {
        if (isQuiz) lesson.quiz else lesson.exercises
    }
    var retryQuestions by remember(lesson.id, isQuiz) { mutableStateOf<List<Question>?>(null) }
    val activeQuestions = retryQuestions ?: baseQuestions

    var currentIndex by remember(lesson.id, isQuiz, retryQuestions) { mutableIntStateOf(0) }
    var selectedOption by remember(lesson.id, isQuiz, currentIndex, retryQuestions) { mutableStateOf<Int?>(null) }
    var answeredCorrect by remember(lesson.id, isQuiz, currentIndex, retryQuestions) { mutableStateOf<Boolean?>(null) }
    var combo by remember(lesson.id, isQuiz) { mutableIntStateOf(0) }
    var sessionCorrect by remember(lesson.id, isQuiz, retryQuestions) { mutableIntStateOf(0) }
    val missedQuestions = remember(lesson.id, isQuiz, retryQuestions) { mutableStateListOf<Question>() }

    val completedSlugs = remember(uiState.creditsByQuestionId) {
        uiState.lessons.filter { uiState.statsFor(it).done }.map { it.slug }.toSet()
    }

    val finished = currentIndex >= activeQuestions.size
    val currentQuestion = activeQuestions.getOrNull(currentIndex)

    val chibiMood = when {
        finished -> ChibiMood.WIN
        answeredCorrect == true -> if (combo >= 2) ChibiMood.WIN else ChibiMood.SUPPORT
        answeredCorrect == false -> ChibiMood.THINK
        else -> ChibiMood.HAPPY
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.paper),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "activity_picker") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                LessonPickerBar(
                    lessons = uiState.lessons,
                    currentSlug = lesson.slug,
                    locale = locale,
                    completedSlugs = completedSlugs,
                    onSelect = onSelectLesson
                )
            }
        }

        item(key = "activity_card") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                if (finished || currentQuestion == null) {
                    // Expressive Completion Card
                    val total = activeQuestions.size.coerceAtLeast(1)
                    val nextLesson = uiState.lessons.firstOrNull { it.order == lesson.order + 1 }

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
                                    size = 96.dp
                                )
                            }
                            Text(
                                text = if (isQuiz) t("quizDone") else t("practiceDone"),
                                style = MaterialTheme.typography.headlineSmall,
                                color = colors.ink,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "$sessionCorrect / $total · ${lesson.title.forLocale(locale)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.accent
                            )

                            if (missedQuestions.isNotEmpty()) {
                                KokoroPrimaryButton(
                                    text = "${t("retryMistakes")} (${missedQuestions.size})",
                                    icon = KokoroIcons.Refresh,
                                    onClick = {
                                        retryQuestions = missedQuestions.toList()
                                    },
                                    testTag = "activity_retry_mistakes"
                                )
                            } else {
                                KokoroPrimaryButton(
                                    text = if (!isQuiz) t("quiz")
                                    else if (nextLesson != null) "${t("lesson")} ${nextLesson.order}"
                                    else t("review"),
                                    icon = KokoroIcons.ArrowForward,
                                    onClick = {
                                        if (!isQuiz) {
                                            onNavigateNextRoute(KokoroRoutes.QUIZ)
                                        } else if (nextLesson != null) {
                                            onSelectLesson(nextLesson)
                                            onNavigateNextRoute(KokoroRoutes.LESSON)
                                        } else {
                                            onNavigateNextRoute(KokoroRoutes.REVIEW)
                                        }
                                    },
                                    testTag = "activity_finish_next_cta"
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = colors.paperSubtle,
                                border = BorderStroke(1.dp, colors.line),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .testTag("activity_replay_all")
                                    .clickable {
                                        retryQuestions = null
                                        currentIndex = 0
                                        sessionCorrect = 0
                                        combo = 0
                                        missedQuestions.clear()
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = t("replay"),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.ink
                                    )
                                }
                            }
                        }
                    }
                } else {
                    KokoroPanel {
                        // Top header: title + combo badge + chibi companion
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${if (isQuiz) t("quiz") else t("exercise")} · ${currentIndex + 1}/${activeQuestions.size}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.ink
                                )
                                if (combo >= 2) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = colors.streakAmber.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, colors.streakAmber.copy(alpha = 0.5f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = KokoroIcons.Flame,
                                                contentDescription = null,
                                                tint = colors.streakAmber,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "${t("combo")} ×$combo",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                color = colors.streakAmber
                                            )
                                        }
                                    }
                                }
                            }
                            if (uiState.prefs.friend != CompanionChoice.HIDE) {
                                ChibiSprite(
                                    friend = uiState.prefs.friend,
                                    mood = chibiMood,
                                    charm = uiState.prefs.charm,
                                    size = 76.dp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Progress line
                        val progress = ((currentIndex + if (answeredCorrect == true) 1 else 0).toFloat() / activeQuestions.size).coerceIn(0f, 1f)
                        val animProgress by animateFloatAsState(
                            targetValue = progress,
                            animationSpec = tween(if (reduceMotion) 0 else KokoroMotion.STANDARD_MS),
                            label = "activity_progress"
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(colors.paperSubtle)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animProgress.coerceAtLeast(0.06f))
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(colors.action)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Question prompt & options with AnimatedContent
                        AnimatedContent(
                            targetState = currentQuestion,
                            transitionSpec = {
                                if (reduceMotion) fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                                else fadeIn(tween(KokoroMotion.STANDARD_MS)) togetherWith fadeOut(tween(KokoroMotion.QUICK_MS))
                            },
                            label = "activity_question"
                        ) { q ->
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = t("chooseAnswer"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.soft
                                )
                                Text(
                                    text = q.prompt.forLocale(locale),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = colors.ink
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                q.options.forEachIndexed { idx, opt ->
                                    val isChosen = selectedOption == idx
                                    val isRight = idx == q.answer
                                    val bg = when {
                                        isChosen && isRight -> colors.feedbackRight.copy(alpha = 0.14f)
                                        isChosen && !isRight -> colors.feedbackWrong.copy(alpha = 0.14f)
                                        else -> colors.paperSubtle
                                    }
                                    val border = when {
                                        isChosen && isRight -> colors.feedbackRight
                                        isChosen && !isRight -> colors.feedbackWrong
                                        else -> colors.line
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = bg,
                                        border = BorderStroke(if (isChosen) 1.5.dp else 1.dp, border),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 58.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .testTag("activity_option_$idx")
                                            .clickable(enabled = answeredCorrect != true) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                selectedOption = idx
                                                val ok = idx == q.answer
                                                answeredCorrect = ok
                                                onRecordAnswer(lesson.id, q.id, ok)
                                                if (ok) {
                                                    combo++
                                                    sessionCorrect++
                                                } else {
                                                    combo = 0
                                                    if (missedQuestions.none { it.id == q.id }) {
                                                        missedQuestions.add(q)
                                                    }
                                                }
                                            }
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            JapaneseReadingText(
                                                text = opt,
                                                prefs = uiState.prefs,
                                                fontSize = 19.sp,
                                                fontFamily = NotoSerifJpFamily
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Feedback + Grammar note + Next / Retry CTA
                        if (answeredCorrect != null) {
                            val ok = answeredCorrect == true
                            val grammarNote = lesson.grammar.firstOrNull()
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = if (ok) t("correct") else t("tryAgain"),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (ok) colors.feedbackRight else colors.feedbackWrong
                                )
                                if (grammarNote != null) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = colors.paperSubtle,
                                        border = BorderStroke(1.dp, colors.line),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = grammarNote.pattern,
                                                fontFamily = NotoSerifJpFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = colors.accent
                                            )
                                            Text(
                                                text = grammarNote.text.forLocale(locale),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.soft
                                            )
                                        }
                                    }
                                }
                                if (ok) {
                                    KokoroPrimaryButton(
                                        text = t("next"),
                                        icon = KokoroIcons.ArrowForward,
                                        onClick = {
                                            currentIndex++
                                            selectedOption = null
                                            answeredCorrect = null
                                        },
                                        testTag = "activity_next_button"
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
