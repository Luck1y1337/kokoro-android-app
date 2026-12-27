package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Lesson
import com.example.ui.KokoroUiState
import com.example.ui.components.ChibiMood
import com.example.ui.components.ChibiSprite
import com.example.ui.components.JapaneseReadingText
import com.example.ui.components.KokoroPanel
import com.example.ui.components.KokoroPrimaryButton
import com.example.ui.theme.KokoroThemeTokens

/**
 * Practice (exercises) & Quiz screen matching KOKORO-REF-Practice.png.
 * Credits correct answers persistently to Room and updates chibi companion reactions.
 */
@Composable
fun ActivityScreen(
    isQuiz: Boolean,
    uiState: KokoroUiState,
    onSelectLesson: (Lesson) -> Unit,
    onRecordAnswer: (lessonId: String, questionId: String, correct: Boolean) -> Unit,
    onNavigateNextRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    val haptics = LocalHapticFeedback.current
    val lesson = uiState.currentLesson
    val sourceList = if (isQuiz) lesson.quiz else lesson.exercises

    // Build stable queue for this session (unanswered questions first, or full list if replaying)
    val initialQueue = remember(lesson.id, isQuiz) {
        val remaining = sourceList.filter { !uiState.creditsByQuestionId.containsKey(it.id) }
        if (remaining.isNotEmpty()) remaining else sourceList
    }
    val wasAlreadyDone = remember(lesson.id, isQuiz) {
        uiState.statsFor(lesson).done && !isQuiz
    }

    var index by remember(lesson.id, isQuiz) { mutableIntStateOf(0) }
    var selectedChoice by remember(lesson.id, isQuiz, index) { mutableStateOf<Int?>(null) }

    LaunchedEffect(lesson.id, isQuiz) {
        index = 0
        selectedChoice = null
    }

    val currentQuestion = initialQueue.getOrNull(index) ?: sourceList.first()
    val isCorrect = selectedChoice == currentQuestion.answer
    val lessonStats = uiState.statsFor(lesson)

    val chibiMood = when {
        selectedChoice == null -> ChibiMood.THINK
        !isCorrect -> ChibiMood.SUPPORT
        index == initialQueue.lastIndex -> ChibiMood.WIN
        else -> ChibiMood.HAPPY
    }

    val targetProgress = (index + if (isCorrect) 1 else 0).toFloat() / initialQueue.size.coerceAtLeast(1)
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        label = "activityProgress"
    )

    val nextStageRoute = when {
        wasAlreadyDone -> "quiz"
        lessonStats.done -> "review"
        lessonStats.exercisesDone -> "quiz"
        else -> "practice"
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
                .widthIn(max = 760.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LessonSelectorBar(uiState = uiState, onSelectLesson = onSelectLesson)

            // Main rounded Practice/Quiz card matching KOKORO-REF-Practice.png
            KokoroPanel(shape = RoundedCornerShape(24.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${uiState.t(if (isQuiz) "quiz" else "exercise")} · ${index + 1}/${initialQueue.size}",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 23.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = colors.ink,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("activity_heading")
                        )
                        ChibiSprite(
                            friend = uiState.prefs.friend,
                            mood = chibiMood,
                            charm = uiState.prefs.charm,
                            size = 86.dp
                        )
                    }

                    LinearProgressIndicator(
                        progress = { if (uiState.prefs.reduceMotion) targetProgress else animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(9.dp)),
                        color = colors.accent,
                        trackColor = colors.line,
                        strokeCap = StrokeCap.Round
                    )

                    Text(
                        text = uiState.t("pick"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.soft
                    )

                    Text(
                        text = currentQuestion.prompt.forLocale(uiState.prefs.locale),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 26.sp,
                            lineHeight = 32.sp
                        ),
                        color = colors.ink,
                        modifier = Modifier.testTag("activity_prompt")
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        currentQuestion.options.forEachIndexed { optionIdx, optionText ->
                            val isSelected = selectedChoice == optionIdx
                            val borderColor = when {
                                isSelected && isCorrect -> colors.feedbackRight
                                isSelected && !isCorrect -> colors.feedbackWrong
                                else -> colors.line
                            }
                            val bgColor = when {
                                isSelected && isCorrect -> colors.feedbackRight.copy(alpha = 0.11f)
                                isSelected && !isCorrect -> colors.feedbackWrong.copy(alpha = 0.11f)
                                else -> colors.card
                            }

                            Surface(
                                shape = RoundedCornerShape(19.dp),
                                color = bgColor,
                                border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 64.dp)
                                    .testTag("activity_option_$optionIdx")
                                    .clickable(enabled = !isCorrect) {
                                        selectedChoice = optionIdx
                                        val ok = optionIdx == currentQuestion.answer
                                        haptics.performHapticFeedback(
                                            if (ok) HapticFeedbackType.TextHandleMove else HapticFeedbackType.LongPress
                                        )
                                        onRecordAnswer(lesson.id, currentQuestion.id, ok)
                                    }
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                                ) {
                                    JapaneseReadingText(
                                        text = optionText,
                                        prefs = uiState.prefs,
                                        fontSize = 22.sp
                                    )
                                }
                            }
                        }
                    }

                    // Status feedback text
                    if (selectedChoice != null) {
                        val statusText = when {
                            !isCorrect -> uiState.t("wrong")
                            index == initialQueue.lastIndex && lessonStats.done && !wasAlreadyDone -> uiState.t("done")
                            else -> uiState.t("right")
                        }
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (isCorrect) colors.feedbackRight else colors.feedbackWrong,
                            modifier = Modifier.testTag("activity_feedback")
                        )
                    }

                    AnimatedVisibility(visible = isCorrect) {
                        if (index < initialQueue.lastIndex) {
                            KokoroPrimaryButton(
                                text = uiState.t("next"),
                                onClick = {
                                    index += 1
                                    selectedChoice = null
                                },
                                testTag = "activity_next_button"
                            )
                        } else {
                            KokoroPrimaryButton(
                                text = uiState.t(nextStageRoute),
                                onClick = { onNavigateNextRoute(nextStageRoute) },
                                testTag = "activity_finish_button"
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
