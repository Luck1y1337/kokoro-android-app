package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.KanaStrokeMath
import com.example.data.KanaWritingCatalog
import com.example.data.RinAudioCatalog
import com.example.data.StrokePoint
import com.example.ui.KokoroUiState
import com.example.ui.components.JapaneseReadingText
import com.example.ui.components.KokoroBannerHeader
import com.example.ui.components.KokoroPanel
import com.example.ui.components.KokoroPrimaryButton
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.NotoSansJpFamily

/**
 * Interactive Kana Stroke Tracing studio using the exact 10 hiragana paths from strokes.ts.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WritingScreen(
    uiState: KokoroUiState,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    val haptics = LocalHapticFeedback.current
    var kanaIndex by remember { mutableIntStateOf(0) }
    val kanaItem = KanaWritingCatalog.items[kanaIndex]
    var activeStroke by remember(kanaIndex) { mutableIntStateOf(0) }
    val completedStrokes = remember(kanaIndex) { mutableStateListOf<Int>() }
    val currentDrag = remember(kanaIndex, activeStroke) { mutableStateListOf<StrokePoint>() }
    var feedbackKey by remember(kanaIndex) { mutableStateOf<String?>(null) }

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
                title = uiState.t("writing"),
                subtitle = "${kanaItem.glyph} · ${kanaItem.romaji}"
            )

            // Kana selector grid (10 kana from strokes.ts)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KanaWritingCatalog.items.forEachIndexed { idx, item ->
                    val selected = idx == kanaIndex
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) colors.action else colors.card,
                        border = BorderStroke(1.dp, if (selected) colors.action else colors.line),
                        modifier = Modifier
                            .size(54.dp)
                            .testTag("writing_kana_${item.romaji}")
                            .clickable { kanaIndex = idx }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = item.glyph,
                                fontFamily = NotoSansJpFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = if (selected) Color.White else colors.ink
                            )
                        }
                    }
                }
            }

            KokoroPanel(shape = RoundedCornerShape(24.dp)) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = uiState.t("trace"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.soft,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // 100x100 normalized tracing canvas with crosshair grid
                    val guideColor = colors.line
                    val activeGuideColor = colors.accent.copy(alpha = 0.42f)
                    val doneColor = colors.feedbackRight
                    val inkColor = colors.ink
                    val startDotColor = colors.action

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 310.dp)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(colors.paper)
                            .border(1.5.dp, colors.line, RoundedCornerShape(20.dp))
                            .testTag("writing_canvas")
                            .pointerInput(kanaIndex, activeStroke) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        currentDrag.clear()
                                        currentDrag.add(
                                            StrokePoint(
                                                x = (offset.x / size.width) * 100f,
                                                y = (offset.y / size.height) * 100f
                                            )
                                        )
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        val pos = change.position
                                        currentDrag.add(
                                            StrokePoint(
                                                x = (pos.x / size.width) * 100f,
                                                y = (pos.y / size.height) * 100f
                                            )
                                        )
                                    },
                                    onDragEnd = {
                                        val guide = kanaItem.guides[activeStroke]
                                        val matched = KanaStrokeMath.follows(currentDrag.toList(), guide)
                                        if (matched) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            if (activeStroke !in completedStrokes) {
                                                completedStrokes.add(activeStroke)
                                            }
                                            if (activeStroke < kanaItem.guides.lastIndex) {
                                                activeStroke += 1
                                                feedbackKey = "writingSuccess"
                                            } else {
                                                feedbackKey = "writingComplete"
                                            }
                                        } else {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            feedbackKey = "writingRetry"
                                        }
                                        currentDrag.clear()
                                    },
                                    onDragCancel = { currentDrag.clear() }
                                )
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))

                            // Crosshair grid
                            drawLine(
                                color = guideColor,
                                start = Offset(w / 2f, 0f),
                                end = Offset(w / 2f, h),
                                strokeWidth = 1.5.dp.toPx(),
                                pathEffect = dash
                            )
                            drawLine(
                                color = guideColor,
                                start = Offset(0f, h / 2f),
                                end = Offset(w, h / 2f),
                                strokeWidth = 1.5.dp.toPx(),
                                pathEffect = dash
                            )

                            // Draw each guide stroke
                            kanaItem.guides.forEachIndexed { sIdx, pts ->
                                if (pts.size < 2) return@forEachIndexed
                                val path = Path().apply {
                                    moveTo(pts.first().x / 100f * w, pts.first().y / 100f * h)
                                    for (i in 1 until pts.size) {
                                        lineTo(pts[i].x / 100f * w, pts[i].y / 100f * h)
                                    }
                                }
                                val strokeColor = when {
                                    sIdx in completedStrokes -> doneColor
                                    sIdx == activeStroke -> activeGuideColor
                                    else -> guideColor
                                }
                                drawPath(
                                    path = path,
                                    color = strokeColor,
                                    style = Stroke(
                                        width = if (sIdx == activeStroke) 12.dp.toPx() else 9.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
                            }

                            // Active stroke starting dot
                            val activeGuide = kanaItem.guides[activeStroke]
                            if (activeGuide.isNotEmpty()) {
                                val start = activeGuide.first()
                                drawCircle(
                                    color = startDotColor,
                                    radius = 8.dp.toPx(),
                                    center = Offset(start.x / 100f * w, start.y / 100f * h)
                                )
                            }

                            // User's live traced finger stroke
                            if (currentDrag.size >= 2) {
                                val userPath = Path().apply {
                                    moveTo(currentDrag.first().x / 100f * w, currentDrag.first().y / 100f * h)
                                    for (i in 1 until currentDrag.size) {
                                        lineTo(currentDrag[i].x / 100f * w, currentDrag[i].y / 100f * h)
                                    }
                                }
                                drawPath(
                                    path = userPath,
                                    color = inkColor,
                                    style = Stroke(
                                        width = 8.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
                            }
                        }
                    }

                    if (feedbackKey != null) {
                        val isPositive = feedbackKey != "writingRetry"
                        Text(
                            text = uiState.t(feedbackKey!!),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (isPositive) colors.feedbackRight else colors.feedbackWrong
                        )
                    }

                    // Stroke buttons + Clear
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        kanaItem.guides.indices.forEach { sIdx ->
                            val selected = sIdx == activeStroke
                            val done = sIdx in completedStrokes
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) colors.action else colors.paper,
                                border = BorderStroke(
                                    1.dp,
                                    if (done) colors.feedbackRight else if (selected) colors.action else colors.line
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clickable {
                                        activeStroke = sIdx
                                        currentDrag.clear()
                                    }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = "${uiState.t("stroke")} ${sIdx + 1}${if (done) " ✓" else ""}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) Color.White else colors.ink
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.tint,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("writing_clear_button")
                                .clickable {
                                    completedStrokes.clear()
                                    currentDrag.clear()
                                    activeStroke = 0
                                    feedbackKey = null
                                }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = uiState.t("clear"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.accent
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

/**
 * Transparent Listening screen showing all 20 official Rin N5 transcripts, readings, translations,
 * and noncommercial attribution. Does NOT fabricate or synthesize audio since MP3s are not embedded.
 */
@Composable
fun ListeningScreen(
    uiState: KokoroUiState,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    val lessonsBySlug = remember(uiState.lessons) { uiState.lessons.associateBy { it.slug } }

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
                .widthIn(max = 820.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            KokoroBannerHeader(
                eyebrow = "Rin · elevenlabs.io",
                title = uiState.t("listen"),
                subtitle = uiState.t("draft")
            )

            // Honest notice about deferred MP3 playback
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.tint,
                border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = colors.accent
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${uiState.t("transcript")} · ${RinAudioCatalog.clips.size}",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.accent
                        )
                        Text(
                            text = uiState.t("audioDeferred"),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.ink
                        )
                    }
                }
            }

            KokoroPanel(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)) {
                Column {
                    RinAudioCatalog.clips.forEachIndexed { idx, clip ->
                        if (idx > 0) HorizontalDivider(color = colors.line)
                        val lesson = lessonsBySlug[clip.lessonSlug]
                        val example = lesson?.examples?.getOrNull(clip.exampleIndex)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${uiState.t("lesson")} ${lesson?.order ?: ""} · ${lesson?.title?.forLocale(uiState.prefs.locale) ?: clip.lessonSlug}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.accent
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Headphones,
                                        contentDescription = null,
                                        tint = colors.soft,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = clip.filename,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.soft
                                    )
                                }
                            }
                            JapaneseReadingText(
                                text = clip.text,
                                prefs = uiState.prefs,
                                latinOverride = example?.romaji,
                                fontSize = 19.sp
                            )
                            if (example != null) {
                                Text(
                                    text = example.meaning.forLocale(uiState.prefs.locale),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.soft
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

/**
 * Honest status screen for modules intentionally deferred from the offline Android MVP
 * (Speaking, AI Tutor, Cloud Account). Uses original KOKORO-ART-Cast.png without fabricating features.
 */
@Composable
fun DeferredFeatureScreen(
    routeKey: String, // "speak" | "tutor" | "cloud"
    uiState: KokoroUiState,
    onBackToLessons: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    val (titleKey, infoKey, icon) = when (routeKey) {
        "speak" -> Triple("speak", "deferredSpeakInfo", Icons.Default.MicOff)
        "tutor" -> Triple("tutor", "deferredTutorInfo", Icons.Default.Forum)
        else -> Triple("cloud", "deferredCloudInfo", Icons.Default.CloudOff)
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            KokoroBannerHeader(
                eyebrow = uiState.t("deferredBadge"),
                title = uiState.t(titleKey)
            )

            KokoroPanel {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.art_cast),
                        contentDescription = uiState.t("art"),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(3f)
                    )
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(34.dp)
                    )
                    Text(
                        text = uiState.t(infoKey),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.ink
                    )
                    KokoroPrimaryButton(
                        text = uiState.t("courses"),
                        onClick = onBackToLessons
                    )
                }
            }
        }
    }
}
