package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CompanionChoice
import com.example.data.KanaStrokeMath
import com.example.data.KanaWritingCatalog
import com.example.data.StrokePoint
import com.example.ui.KokoroUiState
import com.example.ui.components.ChibiMood
import com.example.ui.components.ChibiSprite
import com.example.ui.components.KokoroPanel
import com.example.ui.theme.KokoroIcons
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.NotoSerifJpFamily
import kotlinx.coroutines.delay

/**
 * Writing Studio 2.0:
 * Guided hiragana tracing across 10 kana with animated stroke-order demo,
 * washi crosshair canvas, persisted progress + XP awards, and honest non-OCR notice.
 */
@Composable
fun WritingScreen(
    uiState: KokoroUiState,
    onCompleteKana: (String) -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val reduceMotion = KokoroThemeTokens.reduceMotion
    val t = uiState::t
    val haptic = LocalHapticFeedback.current

    var selectedIndex by remember { mutableIntStateOf(0) }
    val kana = KanaWritingCatalog.items[selectedIndex]
    var completedStrokes by remember(selectedIndex) { mutableIntStateOf(0) }
    var feedbackKey by remember(selectedIndex) { mutableStateOf<String?>(null) }
    var feedbackOk by remember(selectedIndex) { mutableStateOf(true) }
    val activeDragPoints = remember { mutableStateListOf<StrokePoint>() }

    // Stroke-order demo animation state
    var demoPlaying by remember(selectedIndex) { mutableStateOf(false) }
    var demoStrokeIdx by remember(selectedIndex) { mutableIntStateOf(0) }
    var demoProgress by remember(selectedIndex) { mutableFloatStateOf(0f) }

    LaunchedEffect(demoPlaying, selectedIndex) {
        if (!demoPlaying) return@LaunchedEffect
        for (s in kana.guides.indices) {
            demoStrokeIdx = s
            if (reduceMotion) {
                demoProgress = 1f
                delay(550L)
            } else {
                val steps = 22
                for (i in 1..steps) {
                    demoProgress = i.toFloat() / steps
                    delay(28L)
                }
                delay(220L)
            }
        }
        demoPlaying = false
    }

    val isDone = completedStrokes >= kana.guides.size
    val chibiMood = when {
        isDone -> ChibiMood.WIN
        feedbackKey != null && !feedbackOk -> ChibiMood.THINK
        completedStrokes > 0 -> ChibiMood.SUPPORT
        else -> ChibiMood.HAPPY
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.paper),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "writing_header") {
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = t("writing"),
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.ink
                        )
                        Text(
                            text = "${uiState.completedWritingKana.size} / ${KanaWritingCatalog.items.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.accent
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

                // 10-kana selector ribbon with persisted checkmark indicator
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KanaWritingCatalog.items.forEachIndexed { idx, item ->
                        val active = idx == selectedIndex
                        val persistedDone = item.romaji in uiState.completedWritingKana
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = when {
                                active -> colors.action
                                persistedDone -> colors.feedbackRight.copy(alpha = 0.14f)
                                else -> colors.card
                            },
                            border = BorderStroke(
                                1.dp,
                                when {
                                    active -> colors.action
                                    persistedDone -> colors.feedbackRight
                                    else -> colors.line
                                }
                            ),
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .testTag("writing_kana_${item.romaji}")
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedIndex = idx
                                    activeDragPoints.clear()
                                }
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = item.glyph,
                                    fontFamily = NotoSerifJpFamily,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else colors.ink
                                )
                                Text(
                                    text = item.romaji,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = if (active) Color.White.copy(alpha = 0.9f) else colors.soft
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "writing_canvas") {
            KokoroPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${kana.glyph} · ${kana.romaji}",
                        fontFamily = NotoSerifJpFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = colors.ink
                    )
                    Text(
                        text = "${completedStrokes.coerceAtMost(kana.guides.size)} / ${kana.guides.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isDone) colors.feedbackRight else colors.accent
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Washi tracing canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(colors.paperSubtle)
                        .testTag("writing_canvas")
                        .pointerInput(selectedIndex, completedStrokes, demoPlaying) {
                            if (demoPlaying || completedStrokes >= kana.guides.size) return@pointerInput
                            detectDragGestures(
                                onDragStart = { offset ->
                                    activeDragPoints.clear()
                                    val w = size.width.toFloat().coerceAtLeast(1f)
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    activeDragPoints.add(StrokePoint(offset.x / w * 100f, offset.y / h * 100f))
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val w = size.width.toFloat().coerceAtLeast(1f)
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    activeDragPoints.add(
                                        StrokePoint(
                                            (change.position.x / w * 100f).coerceIn(0f, 100f),
                                            (change.position.y / h * 100f).coerceIn(0f, 100f)
                                        )
                                    )
                                },
                                onDragEnd = {
                                    val guide = kana.guides.getOrNull(completedStrokes)
                                    if (guide != null && KanaStrokeMath.follows(activeDragPoints.toList(), guide)) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        completedStrokes++
                                        if (completedStrokes >= kana.guides.size) {
                                            feedbackKey = "writingComplete"
                                            feedbackOk = true
                                            onCompleteKana(kana.romaji)
                                        } else {
                                            feedbackKey = "writingSuccess"
                                            feedbackOk = true
                                        }
                                    } else {
                                        feedbackKey = "writingRetry"
                                        feedbackOk = false
                                    }
                                    activeDragPoints.clear()
                                }
                            )
                        }
                ) {
                    val guideLineColor = colors.line
                    val doneStrokeColor = colors.ink
                    val nextStrokeColor = colors.accent
                    val activeDrawColor = colors.action

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        fun toOffset(pt: StrokePoint) = Offset(pt.x / 100f * w, pt.y / 100f * h)

                        // Washi calligraphy crosshairs
                        val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 12f))
                        drawLine(guideLineColor, Offset(w / 2f, 0f), Offset(w / 2f, h), strokeWidth = 1.5.dp.toPx(), pathEffect = dash)
                        drawLine(guideLineColor, Offset(0f, h / 2f), Offset(w, h / 2f), strokeWidth = 1.5.dp.toPx(), pathEffect = dash)

                        // Faint ghost guides for all strokes
                        kana.guides.forEachIndexed { idx, pts ->
                            if (pts.size < 2) return@forEachIndexed
                            val path = Path().apply {
                                val first = toOffset(pts.first())
                                moveTo(first.x, first.y)
                                pts.drop(1).forEach { p ->
                                    val o = toOffset(p)
                                    lineTo(o.x, o.y)
                                }
                            }
                            val strokeColor = when {
                                idx < completedStrokes -> doneStrokeColor
                                idx == completedStrokes && !demoPlaying -> nextStrokeColor.copy(alpha = 0.28f)
                                else -> guideLineColor.copy(alpha = 0.7f)
                            }
                            drawPath(
                                path = path,
                                color = strokeColor,
                                style = Stroke(
                                    width = if (idx < completedStrokes) 12.dp.toPx() else 10.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }

                        // Animated stroke-order demo overlay
                        if (demoPlaying) {
                            kana.guides.forEachIndexed { idx, pts ->
                                if (idx > demoStrokeIdx || pts.size < 2) return@forEachIndexed
                                val limit = if (idx < demoStrokeIdx) pts.size
                                else (pts.size * demoProgress).toInt().coerceIn(2, pts.size)
                                val sub = pts.take(limit)
                                val path = Path().apply {
                                    val first = toOffset(sub.first())
                                    moveTo(first.x, first.y)
                                    sub.drop(1).forEach { p ->
                                        val o = toOffset(p)
                                        lineTo(o.x, o.y)
                                    }
                                }
                                drawPath(
                                    path = path,
                                    color = nextStrokeColor,
                                    style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }
                        } else if (completedStrokes < kana.guides.size) {
                            // Starting target dot for next stroke
                            val startPt = toOffset(kana.guides[completedStrokes].first())
                            drawCircle(color = nextStrokeColor.copy(alpha = 0.25f), radius = 16.dp.toPx(), center = startPt)
                            drawCircle(color = nextStrokeColor, radius = 7.dp.toPx(), center = startPt)
                        }

                        // Live user brush stroke
                        if (activeDragPoints.size >= 2) {
                            val userPath = Path().apply {
                                val f = toOffset(activeDragPoints.first())
                                moveTo(f.x, f.y)
                                activeDragPoints.drop(1).forEach { p ->
                                    val o = toOffset(p)
                                    lineTo(o.x, o.y)
                                }
                            }
                            drawPath(
                                path = userPath,
                                color = activeDrawColor,
                                style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (feedbackKey != null) {
                    Text(
                        text = t(feedbackKey!!),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (feedbackOk) colors.feedbackRight else colors.feedbackWrong
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = colors.tint,
                        border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .testTag("writing_demo_button")
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                demoPlaying = true
                            }
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Icon(
                                imageVector = KokoroIcons.Play,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = t("writingDemo"),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.accent
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = colors.paperSubtle,
                        border = BorderStroke(1.dp, colors.line),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .testTag("writing_clear_button")
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                completedStrokes = 0
                                feedbackKey = null
                                activeDragPoints.clear()
                                demoPlaying = false
                            }
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Icon(
                                imageVector = KokoroIcons.Refresh,
                                contentDescription = null,
                                tint = colors.ink,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = t("clear"),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.ink
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = t("writingNote"),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.soft
                )
            }
        }
    }
}
