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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AudioPlaybackState
import com.example.data.CompanionChoice
import com.example.data.ExamCatalog
import com.example.ui.ExamAttemptState
import com.example.ui.KokoroUiState
import com.example.ui.components.ChibiMood
import com.example.ui.components.ChibiSprite
import com.example.ui.components.JapaneseReadingText
import com.example.ui.components.KokoroBannerHeader
import com.example.ui.components.KokoroPanel
import com.example.ui.components.KokoroPrimaryButton
import com.example.ui.components.RinAudioPlayerBar
import com.example.ui.theme.KokoroIcons
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.NotoSerifJpFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExamScreen(
    uiState: KokoroUiState,
    attempt: ExamAttemptState?,
    audioState: AudioPlaybackState,
    onStart: () -> Unit,
    onAnswer: (Int, Int) -> Unit,
    onNavigateIndex: (Int) -> Unit,
    onSubmit: () -> Unit,
    onToggleAudio: (String) -> Unit,
    onReplayAudio: (String) -> Unit,
    onSetAudioSpeed: (Float) -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val t = uiState::t
    val locale = uiState.prefs.locale
    val haptic = LocalHapticFeedback.current

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(attempt?.deadlineMs, attempt?.submitted) {
        if (attempt != null && !attempt.submitted) {
            while (true) {
                nowMs = System.currentTimeMillis()
                if (nowMs >= attempt.deadlineMs) {
                    onSubmit()
                    break
                }
                delay(500L)
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.paper),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (attempt == null) {
            // Landing screen + past exam history
            item(key = "exam_landing") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    KokoroBannerHeader(
                        drawableRes = R.drawable.art_fuji,
                        eyebrow = t("unofficialBadge"),
                        title = t("exam"),
                        subtitle = t("examIntro"),
                        height = 162.dp
                    )

                    KokoroPanel {
                        Text(
                            text = t("examIntro"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.ink
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ExamCatalog.sections.forEach { sec ->
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = colors.paperSubtle,
                                    border = BorderStroke(1.dp, colors.line)
                                ) {
                                    Text(
                                        text = "${t("sec_$sec")} · 3",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.ink,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        KokoroPrimaryButton(
                            text = t("startExam"),
                            icon = KokoroIcons.Play,
                            onClick = onStart,
                            testTag = "exam_start_button"
                        )
                    }

                    if (uiState.examHistory.isNotEmpty()) {
                        KokoroPanel {
                            Text(
                                text = t("examHistory"),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.ink
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            val dateFmt = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                uiState.examHistory.take(5).forEach { entry ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = colors.paperSubtle,
                                        border = BorderStroke(1.dp, colors.line),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = dateFmt.format(Date(entry.completedAt)),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.soft
                                            )
                                            Text(
                                                text = "${entry.score} / ${entry.total}",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = if (entry.score * 2 >= entry.total) colors.feedbackRight else colors.accent
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else if (attempt.submitted) {
            // Results & Full Breakdown
            val total = ExamCatalog.questions.size
            val correctCount = ExamCatalog.questions.indices.count { i ->
                attempt.answers.getOrNull(i) == ExamCatalog.questions[i].answer
            }
            item(key = "exam_results") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    KokoroPanel {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (uiState.prefs.friend != CompanionChoice.HIDE) {
                                ChibiSprite(
                                    friend = uiState.prefs.friend,
                                    mood = if (correctCount >= 8) ChibiMood.WIN else ChibiMood.SUPPORT,
                                    charm = uiState.prefs.charm,
                                    size = 86.dp
                                )
                            }
                            Text(
                                text = "$correctCount / $total",
                                fontFamily = NotoSerifJpFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 36.sp,
                                color = colors.accent
                            )
                            Text(
                                text = t("examResultSub"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.soft,
                                textAlign = TextAlign.Center
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ExamCatalog.sections.forEach { sec ->
                                    val idxs = ExamCatalog.questions.indices.filter { ExamCatalog.questions[it].section == sec }
                                    val secCorrect = idxs.count { attempt.answers.getOrNull(it) == ExamCatalog.questions[it].answer }
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = colors.paperSubtle,
                                        border = BorderStroke(1.dp, colors.line),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = "$secCorrect/${idxs.size}",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                color = if (secCorrect == idxs.size) colors.feedbackRight else colors.ink
                                            )
                                            Text(
                                                text = t("sec_$sec"),
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = colors.soft,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            KokoroPrimaryButton(
                                text = t("retakeExam"),
                                icon = KokoroIcons.Refresh,
                                onClick = onStart,
                                testTag = "exam_retake_button"
                            )
                        }
                    }

                    // Detailed question-by-question review
                    KokoroPanel {
                        Text(
                            text = t("explanation"),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.ink
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            ExamCatalog.questions.forEachIndexed { idx, q ->
                                val chosen = attempt.answers.getOrNull(idx) ?: -1
                                val ok = chosen == q.answer
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Q${idx + 1} · ${t("sec_${q.section}")}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.soft
                                        )
                                        Text(
                                            text = if (ok) t("correct") else q.choices[q.answer],
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = if (ok) colors.feedbackRight else colors.feedbackWrong
                                        )
                                    }
                                    Text(
                                        text = q.prompt,
                                        fontFamily = NotoSerifJpFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = colors.ink
                                    )
                                    Text(
                                        text = q.explanation(locale),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.soft
                                    )
                                    if (idx < ExamCatalog.questions.lastIndex) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        HorizontalDivider(color = colors.line)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Active Exam Session
            val remainingMs = (attempt.deadlineMs - nowMs).coerceAtLeast(0L)
            val mins = (remainingMs / 60_000L).toInt()
            val secs = ((remainingMs / 1_000L) % 60L).toInt()
            val qIndex = attempt.index.coerceIn(0, ExamCatalog.questions.lastIndex)
            val question = ExamCatalog.questions[qIndex]
            val selected = attempt.answers.getOrElse(qIndex) { -1 }

            item(key = "exam_active") {
                var showTranscript by remember(qIndex) { mutableStateOf(false) }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (attempt.restoredFromDisk) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.tint,
                            border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = KokoroIcons.Info,
                                    contentDescription = null,
                                    tint = colors.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = t("examRestored"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.accent
                                )
                            }
                        }
                    }

                    // Timer + section pill + question dot jump strip
                    KokoroPanel(padding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = colors.tint
                            ) {
                                Text(
                                    text = "${t("sec_${question.section}")} · ${qIndex + 1}/${ExamCatalog.questions.size}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = colors.accent,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                            Text(
                                text = "%02d:%02d".format(mins, secs),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (remainingMs < 60_000L) colors.feedbackWrong else colors.ink
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ExamCatalog.questions.indices.forEach { idx ->
                                val answered = attempt.answers.getOrElse(idx) { -1 } >= 0
                                val isCur = idx == qIndex
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isCur -> colors.action
                                                answered -> colors.feedbackRight
                                                else -> colors.paperSubtle
                                            }
                                        )
                                        .clickable { onNavigateIndex(idx) }
                                )
                            }
                        }
                    }

                    // Question Card
                    KokoroPanel {
                        if (question.audioKey != null) {
                            RinAudioPlayerBar(
                                audioKey = question.audioKey,
                                audioState = audioState,
                                t = t,
                                onTogglePlay = onToggleAudio,
                                onReplay = onReplayAudio,
                                onSetSpeed = onSetAudioSpeed
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            if (!question.transcript.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = colors.paperSubtle,
                                    border = BorderStroke(1.dp, colors.line),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .testTag("exam_toggle_transcript")
                                        .clickable { showTranscript = !showTranscript }
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (showTranscript) t("hideTranscript") else t("showTranscript"),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.accent
                                        )
                                    }
                                }
                                AnimatedVisibility(visible = showTranscript) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = colors.paperSubtle,
                                        border = BorderStroke(1.dp, colors.line),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp)
                                    ) {
                                        Box(modifier = Modifier.padding(12.dp)) {
                                            JapaneseReadingText(
                                                text = question.transcript,
                                                prefs = uiState.prefs,
                                                fontSize = 18.sp,
                                                fontFamily = NotoSerifJpFamily
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        JapaneseReadingText(
                            text = question.prompt,
                            prefs = uiState.prefs,
                            fontSize = 21.sp,
                            fontFamily = NotoSerifJpFamily
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            question.choices.forEachIndexed { idx, choice ->
                                val isPicked = selected == idx
                                Surface(
                                    shape = RoundedCornerShape(15.dp),
                                    color = if (isPicked) colors.tint else colors.paperSubtle,
                                    border = BorderStroke(
                                        if (isPicked) 1.5.dp else 1.dp,
                                        if (isPicked) colors.accent else colors.line
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp)
                                        .clip(RoundedCornerShape(15.dp))
                                        .testTag("exam_choice_$idx")
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onAnswer(qIndex, idx)
                                        }
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        JapaneseReadingText(
                                            text = choice,
                                            prefs = uiState.prefs,
                                            fontSize = 18.sp
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (qIndex > 0) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = colors.paperSubtle,
                                    border = BorderStroke(1.dp, colors.line),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 52.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .testTag("exam_prev_button")
                                        .clickable { onNavigateIndex(qIndex - 1) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = t("prev"),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = colors.ink
                                        )
                                    }
                                }
                            }
                            if (qIndex < ExamCatalog.questions.lastIndex) {
                                KokoroPrimaryButton(
                                    text = t("next"),
                                    icon = KokoroIcons.ArrowForward,
                                    onClick = { onNavigateIndex(qIndex + 1) },
                                    testTag = "exam_next_button",
                                    modifier = Modifier.weight(1.3f)
                                )
                            } else {
                                KokoroPrimaryButton(
                                    text = t("submitExam"),
                                    icon = KokoroIcons.Check,
                                    onClick = onSubmit,
                                    testTag = "exam_submit_button",
                                    modifier = Modifier.weight(1.3f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
