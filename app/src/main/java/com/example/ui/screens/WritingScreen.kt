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
import com.example.data.StrokePoint
import com.example.data.WritingCatalog
import com.example.data.WritingCategory
import com.example.ui.KokoroUiState
import com.example.ui.components.ChibiMood
import com.example.ui.components.ChibiSprite
import com.example.ui.components.KokoroPanel
import com.example.ui.theme.KokoroIcons
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.NotoSerifJpFamily
import kotlinx.coroutines.delay

/**
 * Writing Studio 2.0 (Phase 8):
 * - Full 46 Hiragana, 46 Katakana, 20 Dakuten/Handakuten/Yoon, and 30 Starter N5 Kanji (142 total).
 * - Guided Trace mode (stroke-order validation + persisted XP) AND Freehand practice mode.
 * - Animated stroke-order playback, guide toggle, prev/next stepping, and honest non-OCR notice.
 */
@Composable
fun WritingScreen(
    uiState: KokoroUiState,
    onCompleteKana: (String) -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val reduceMotion = KokoroThemeTokens.reduceMotion
    val t = uiState::t
    val locale = uiState.prefs.locale
    val haptic = LocalHapticFeedback.current

    var category by remember { mutableStateOf(WritingCategory.HIRAGANA) }
    val items = remember(category) { WritingCatalog.itemsFor(category) }
    var selectedIndex by remember(category) { mutableIntStateOf(0) }
    val charItem = items[selectedIndex.coerceIn(0, items.lastIndex)]

    var freehandMode by remember { mutableStateOf(false) }
    var showGuides by remember { mutableStateOf(true) }
    var completedStrokes by remember(category, selectedIndex) { mutableIntStateOf(0) }
    var feedbackKey by remember(category, selectedIndex) { mutableStateOf<String?>(null) }
    var feedbackOk by remember(category, selectedIndex) { mutableStateOf(true) }
    val activeDragPoints = remember { mutableStateListOf<StrokePoint>() }
    val freehandStrokes = remember(category, selectedIndex) { mutableStateListOf<List<StrokePoint>>() }

    var demoPlaying by remember(category, selectedIndex) { mutableStateOf(false) }
    var demoStrokeIdx by remember(category, selectedIndex) { mutableIntStateOf(0) }
    var demoProgress by remember(category, selectedIndex) { mutableFloatStateOf(0f) }

    LaunchedEffect(demoPlaying, category, selectedIndex) {
        if (!demoPlaying) return@LaunchedEffect
        for (s in charItem.guides.indices) {
            demoStrokeIdx = s
            if (reduceMotion) {
                demoProgress = 1f
                delay(520L)
            } else {
                val steps = 20
                for (i in 1..steps) {
                    demoProgress = i.toFloat() / steps
                    delay(26L)
                }
                delay(200L)
            }
        }
        demoPlaying = false
    }

    val isDone = !freehandMode && completedStrokes >= charItem.guides.size
    val chibiMood = when {
        isDone -> ChibiMood.WIN
        feedbackKey != null && !feedbackOk -> ChibiMood.THINK
        completedStrokes > 0 || freehandStrokes.isNotEmpty() -> ChibiMood.SUPPORT
        else -> ChibiMood.HAPPY
    }

    val categoryCompletedCount = remember(items, uiState.completedWritingKana) {
        items.count { "${it.category.name.lowercase()}_${it.glyph}" in uiState.completedWritingKana || it.romaji in uiState.completedWritingKana }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.paper),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                            text = "$categoryCompletedCount / ${items.size} · ${t("writingTotalMastered")}: ${uiState.completedWritingKana.size}",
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

                // 4 Category Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WritingCategory.entries.forEach { cat ->
                        val active = cat == category
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) colors.action else colors.card,
                            border = BorderStroke(1.dp, if (active) colors.action else colors.line),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .testTag("writing_cat_${cat.name.lowercase()}")
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    category = cat
                                    selectedIndex = 0
                                    activeDragPoints.clear()
                                    freehandStrokes.clear()
                                }
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${t(cat.key)} (${WritingCatalog.itemsFor(cat).size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) Color.White else colors.ink
                                )
                            }
                        }
                    }
                }

                // Character selector ribbon
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items.forEachIndexed { idx, item ->
                        val active = idx == selectedIndex
                        val persistedDone = "${item.category.name.lowercase()}_${item.glyph}" in uiState.completedWritingKana ||
                            (item.category == WritingCategory.HIRAGANA && item.romaji in uiState.completedWritingKana)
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
                                    freehandStrokes.clear()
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
                                    color = if (active) Color.White.copy(alpha = 0.9f) else colors.soft,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "writing_canvas_panel") {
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${charItem.glyph} · ${charItem.romaji}",
                            fontFamily = NotoSerifJpFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = colors.ink
                        )
                        val meaning = charItem.meaning(locale)
                        val sub = listOf(meaning, charItem.readingHint).filter { it.isNotBlank() }.joinToString(" · ")
                        if (sub.isNotBlank()) {
                            Text(
                                text = sub,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.soft
                            )
                        }
                    }
                    Text(
                        text = if (freehandMode) "${freehandStrokes.size}" else "${completedStrokes.coerceAtMost(charItem.guides.size)} / ${charItem.guides.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isDone) colors.feedbackRight else colors.accent
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Mode toggles: Trace vs Freehand + Show Guides
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WritingModePill(
                        label = t("writingModeTrace"),
                        selected = !freehandMode,
                        tag = "writing_mode_trace",
                        onClick = {
                            freehandMode = false
                            freehandStrokes.clear()
                        }
                    )
                    WritingModePill(
                        label = t("writingModeFreehand"),
                        selected = freehandMode,
                        tag = "writing_mode_freehand",
                        onClick = {
                            freehandMode = true
                            completedStrokes = 0
                            feedbackKey = null
                        }
                    )
                    WritingModePill(
                        label = t("writingToggleGuides"),
                        selected = showGuides,
                        tag = "writing_toggle_guides",
                        onClick = { showGuides = !showGuides }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(colors.paperSubtle)
                        .testTag("writing_canvas")
                        .pointerInput(category, selectedIndex, completedStrokes, demoPlaying, freehandMode) {
                            if (demoPlaying) return@pointerInput
                            if (!freehandMode && completedStrokes >= charItem.guides.size) return@pointerInput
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
                                    val drawn = activeDragPoints.toList()
                                    if (freehandMode) {
                                        if (drawn.size >= 2) {
                                            freehandStrokes.add(drawn)
                                        }
                                    } else {
                                        val guide = charItem.guides.getOrNull(completedStrokes)
                                        if (guide != null && KanaStrokeMath.follows(drawn, guide)) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            completedStrokes++
                                            if (completedStrokes >= charItem.guides.size) {
                                                feedbackKey = "writingComplete"
                                                feedbackOk = true
                                                val key = if (charItem.category == WritingCategory.HIRAGANA) {
                                                    charItem.romaji
                                                } else {
                                                    "${charItem.category.name.lowercase()}_${charItem.glyph}"
                                                }
                                                onCompleteKana(key)
                                            } else {
                                                feedbackKey = "writingSuccess"
                                                feedbackOk = true
                                            }
                                        } else {
                                            feedbackKey = "writingRetry"
                                            feedbackOk = false
                                        }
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

                        val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 12f))
                        drawLine(guideLineColor, Offset(w / 2f, 0f), Offset(w / 2f, h), strokeWidth = 1.5.dp.toPx(), pathEffect = dash)
                        drawLine(guideLineColor, Offset(0f, h / 2f), Offset(w, h / 2f), strokeWidth = 1.5.dp.toPx(), pathEffect = dash)

                        if (showGuides || demoPlaying || !freehandMode) {
                            charItem.guides.forEachIndexed { idx, pts ->
                                if (pts.size < 2) return@forEachIndexed
                                val drawThis = when {
                                    !freehandMode && idx < completedStrokes -> true
                                    showGuides -> true
                                    else -> false
                                }
                                if (!drawThis) return@forEachIndexed
                                val path = Path().apply {
                                    val first = toOffset(pts.first())
                                    moveTo(first.x, first.y)
                                    pts.drop(1).forEach { p ->
                                        val o = toOffset(p)
                                        lineTo(o.x, o.y)
                                    }
                                }
                                val strokeColor = when {
                                    !freehandMode && idx < completedStrokes -> doneStrokeColor
                                    !freehandMode && idx == completedStrokes && !demoPlaying -> nextStrokeColor.copy(alpha = 0.28f)
                                    else -> guideLineColor.copy(alpha = 0.65f)
                                }
                                drawPath(
                                    path = path,
                                    color = strokeColor,
                                    style = Stroke(
                                        width = if (!freehandMode && idx < completedStrokes) 12.dp.toPx() else 10.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
                            }
                        }

                        if (freehandMode) {
                            freehandStrokes.forEach { stroke ->
                                if (stroke.size < 2) return@forEach
                                val path = Path().apply {
                                    val f = toOffset(stroke.first())
                                    moveTo(f.x, f.y)
                                    stroke.drop(1).forEach { p ->
                                        val o = toOffset(p)
                                        lineTo(o.x, o.y)
                                    }
                                }
                                drawPath(
                                    path = path,
                                    color = doneStrokeColor,
                                    style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }
                        }

                        if (demoPlaying) {
                            charItem.guides.forEachIndexed { idx, pts ->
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
                        } else if (!freehandMode && completedStrokes < charItem.guides.size && showGuides) {
                            val startPt = toOffset(charItem.guides[completedStrokes].first())
                            drawCircle(color = nextStrokeColor.copy(alpha = 0.25f), radius = 16.dp.toPx(), center = startPt)
                            drawCircle(color = nextStrokeColor, radius = 7.dp.toPx(), center = startPt)
                        }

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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = colors.tint,
                        border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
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
                            modifier = Modifier.padding(horizontal = 10.dp)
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
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .testTag("writing_clear_button")
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                completedStrokes = 0
                                feedbackKey = null
                                activeDragPoints.clear()
                                freehandStrokes.clear()
                                demoPlaying = false
                            }
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp)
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

                Spacer(modifier = Modifier.height(8.dp))

                // Prev / Next character step buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = colors.paperSubtle,
                        border = BorderStroke(1.dp, colors.line),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .testTag("writing_prev_char")
                            .clickable(enabled = selectedIndex > 0) {
                                selectedIndex = (selectedIndex - 1).coerceAtLeast(0)
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = t("prev"),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selectedIndex > 0) colors.ink else colors.soft
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = colors.paperSubtle,
                        border = BorderStroke(1.dp, colors.line),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .testTag("writing_next_char")
                            .clickable(enabled = selectedIndex < items.lastIndex) {
                                selectedIndex = (selectedIndex + 1).coerceAtMost(items.lastIndex)
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = t("next"),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selectedIndex < items.lastIndex) colors.ink else colors.soft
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

@Composable
private fun WritingModePill(
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (selected) colors.tint else colors.paperSubtle,
        border = BorderStroke(1.dp, if (selected) colors.accent else colors.line),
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
                color = if (selected) colors.accent else colors.ink
            )
        }
    }
}
