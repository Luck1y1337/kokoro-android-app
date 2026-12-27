package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.data.ExamCatalog
import com.example.ui.ExamAttemptState
import com.example.ui.KokoroUiState
import com.example.ui.components.KokoroBannerHeader
import com.example.ui.components.KokoroPanel
import com.example.ui.components.KokoroPrimaryButton
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.NotoSansJpFamily
import kotlinx.coroutines.delay
import kotlin.math.ceil

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExamScreen(
    uiState: KokoroUiState,
    attempt: ExamAttemptState?,
    onStart: () -> Unit,
    onAnswer: (questionIndex: Int, choiceIndex: Int) -> Unit,
    onNavigateIndex: (Int) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    val haptics = LocalHapticFeedback.current
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val secondsLeft = if (attempt != null) {
        maxOf(0, ceil((attempt.deadlineMs - nowMs) / 1000.0).toInt())
    } else 0
    val isRunning = attempt != null && !attempt.submitted && secondsLeft > 0

    LaunchedEffect(isRunning) {
        while (isRunning) {
            delay(500L)
            nowMs = System.currentTimeMillis()
        }
    }

    val questions = ExamCatalog.questions
    val sectionScores = remember(attempt?.answers) {
        ExamCatalog.sections.map { section ->
            val items = questions.mapIndexedNotNull { idx, q ->
                if (q.section == section) (attempt?.answers?.getOrNull(idx) == q.answer) else null
            }
            Triple(section, items.count { it }, items.size)
        }
    }
    val totalScore = sectionScores.sumOf { it.second }
    val expandedDetails = remember(attempt) { mutableStateMapOf<Int, Boolean>() }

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
            KokoroBannerHeader(
                eyebrow = uiState.t("unofficialBadge"),
                trailingBadge = if (isRunning) formatTimer(secondsLeft) else "N5",
                title = "${uiState.t("exam")} N5",
                subtitle = uiState.t("examDuration")
            )

            KokoroPanel(shape = RoundedCornerShape(24.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (attempt == null || !isRunning) {
                        // Start / Results Screen
                        if (attempt != null) {
                            val timePrefix = if (!attempt.submitted) "${uiState.t("examTime")} · " else ""
                            Text(
                                text = uiState.t("examDone"),
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.ink
                            )
                            Text(
                                text = "$timePrefix$totalScore / ${questions.size}",
                                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 30.sp),
                                color = colors.accent,
                                modifier = Modifier.testTag("exam_final_score")
                            )
                        } else {
                            Text(
                                text = uiState.t("examInfo"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.ink
                            )
                        }

                        // 4 Skill Section Breakdown
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            sectionScores.chunked(2).forEach { rowPair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowPair.forEach { (section, score, total) ->
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = colors.paper,
                                            border = BorderStroke(1.dp, colors.line),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = uiState.t(section),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = colors.ink
                                                )
                                                Text(
                                                    text = if (attempt != null) "$score / $total" else "$total",
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                    color = colors.accent
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Text(
                            text = "${uiState.t("draft")} · Rin · elevenlabs.io",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.soft
                        )

                        KokoroPrimaryButton(
                            text = uiState.t(if (attempt != null) "retry" else "examStart"),
                            testTag = "exam_start_button",
                            onClick = {
                                nowMs = System.currentTimeMillis()
                                onStart()
                            }
                        )

                        // Detailed review explanations after completion
                        if (attempt != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            questions.forEachIndexed { idx, q ->
                                val userChoice = attempt.answers.getOrElse(idx) { -1 }
                                val ok = userChoice == q.answer
                                val open = expandedDetails[idx] ?: !ok
                                HorizontalDivider(color = colors.line)
                                Column {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .clickable { expandedDetails[idx] = !open }
                                            .padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${idx + 1}. ${uiState.t(q.section)} · ${if (ok) "1/1" else "0/1"}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (ok) colors.feedbackRight else colors.feedbackWrong
                                        )
                                        Icon(
                                            imageVector = if (open) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = colors.soft
                                        )
                                    }
                                    AnimatedVisibility(visible = open) {
                                        Column(
                                            modifier = Modifier.padding(bottom = 12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = q.prompt,
                                                fontFamily = NotoSansJpFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 17.sp,
                                                color = colors.ink
                                            )
                                            if (q.transcript != null) {
                                                Text(
                                                    text = "${uiState.t("transcript")}: ${q.transcript} (Rin · elevenlabs.io)",
                                                    fontFamily = NotoSansJpFamily,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = colors.soft
                                                )
                                            }
                                            Text(
                                                text = "${uiState.t("examYours")} · ${q.choices.getOrNull(userChoice) ?: "—"}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = colors.soft
                                            )
                                            Text(
                                                text = "${uiState.t("examRight")} · ${q.choices[q.answer]}",
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = colors.feedbackRight
                                            )
                                            Text(
                                                text = q.explanation(uiState.prefs.locale),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = colors.ink
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Active Exam Question or Pre-Submit Review Grid
                        val currentIdx = attempt.index
                        val currentQ = questions.getOrNull(currentIdx)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (currentQ != null) {
                                    "${uiState.t(currentQ.section)} · ${currentIdx + 1}/${questions.size}"
                                } else {
                                    uiState.t("examSend")
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.ink
                            )
                            Text(
                                text = formatTimer(secondsLeft),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (secondsLeft <= 60) colors.feedbackWrong else colors.accent,
                                modifier = Modifier.testTag("exam_timer")
                            )
                        }

                        LinearProgressIndicator(
                            progress = { currentIdx.toFloat() / questions.size.toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = colors.accent,
                            trackColor = colors.line,
                            strokeCap = StrokeCap.Round
                        )

                        if (currentQ != null) {
                            Text(
                                text = currentQ.prompt,
                                fontFamily = NotoSansJpFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                                lineHeight = 32.sp,
                                color = colors.ink,
                                modifier = Modifier.testTag("exam_question_prompt")
                            )

                            if (currentQ.audioKey != null && currentQ.transcript != null) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.tint,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Headphones,
                                                contentDescription = null,
                                                tint = colors.accent
                                            )
                                            Text(
                                                text = "Rin · elevenlabs.io · ${currentQ.audioKey}.mp3",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = colors.accent
                                            )
                                        }
                                        Text(
                                            text = uiState.t("examListenDeferred"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.soft
                                        )
                                        Text(
                                            text = currentQ.transcript,
                                            fontFamily = NotoSansJpFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = colors.ink
                                        )
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                currentQ.choices.forEachIndexed { choiceIdx, choiceText ->
                                    val selected = attempt.answers[currentIdx] == choiceIdx
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) colors.tint else colors.paper,
                                        border = BorderStroke(
                                            if (selected) 2.dp else 1.dp,
                                            if (selected) colors.accent else colors.line
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 54.dp)
                                            .testTag("exam_choice_$choiceIdx")
                                            .clickable {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onAnswer(currentIdx, choiceIdx)
                                            }
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                                        ) {
                                            Text(
                                                text = choiceText,
                                                fontFamily = NotoSansJpFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 19.sp,
                                                color = colors.ink
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            // Review unanswered grid before final submit
                            val missed = attempt.answers.count { it == -1 }
                            Text(
                                text = "${uiState.t("examLeft")} · $missed",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.ink
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                attempt.answers.forEachIndexed { idx, ans ->
                                    val answered = ans != -1
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (answered) colors.tint else colors.paper,
                                        border = BorderStroke(
                                            1.dp,
                                            if (answered) colors.accent else colors.line
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .widthIn(min = 66.dp)
                                            .clickable { onNavigateIndex(idx) }
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                        ) {
                                            Text(
                                                text = "${idx + 1} ${if (answered) "✓" else "—"}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (answered) colors.accent else colors.soft
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Previous / Next / Submit navigation row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.paper,
                                border = BorderStroke(1.dp, colors.line),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 50.dp)
                                    .clickable(enabled = currentIdx > 0) {
                                        onNavigateIndex(currentIdx - 1)
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = uiState.t("examPrev"),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (currentIdx > 0) colors.ink else colors.soft.copy(alpha = 0.45f)
                                    )
                                }
                            }

                            KokoroPrimaryButton(
                                text = when {
                                    currentQ == null -> uiState.t("examSend")
                                    currentIdx == questions.lastIndex -> uiState.t("examCheck")
                                    else -> uiState.t("next")
                                },
                                testTag = "exam_next_or_submit",
                                onClick = {
                                    if (currentQ != null) onNavigateIndex(currentIdx + 1)
                                    else onSubmit()
                                },
                                modifier = Modifier.weight(1.3f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

private fun formatTimer(totalSeconds: Int): String {
    val m = totalSeconds / 60
    val s = totalSeconds % 60
    return "${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
}
