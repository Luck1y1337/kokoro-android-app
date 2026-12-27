package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CompanionCharm
import com.example.data.CompanionChoice
import com.example.data.Lesson
import com.example.data.UserPrefs
import com.example.domain.ReadingsEngine
import com.example.ui.KokoroUiState
import com.example.ui.theme.AoiBackdrop
import com.example.ui.theme.BannerSubText
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.NightDeep
import com.example.ui.theme.NotoSansJpFamily
import com.example.ui.theme.NotoSerifJpFamily
import com.example.ui.theme.PinGoldBg
import com.example.ui.theme.PinGoldInk
import com.example.ui.theme.SakuraBackdrop
import com.example.ui.theme.YuzuBackdrop
import kotlin.math.roundToInt

enum class ChibiMood(val column: Int) {
    HAPPY(0),
    THINK(1),
    SUPPORT(2),
    WIN(3)
}

@DrawableRes
fun companionDrawableRes(friend: CompanionChoice): Int = when (friend) {
    CompanionChoice.SAKURA -> R.drawable.art_sakura
    CompanionChoice.AOI -> R.drawable.art_aoi
    CompanionChoice.YUZU -> R.drawable.art_yuzu
    CompanionChoice.HIDE -> R.drawable.art_sakura
}

fun companionBackdropColor(friend: CompanionChoice): Color = when (friend) {
    CompanionChoice.SAKURA -> SakuraBackdrop
    CompanionChoice.AOI -> AoiBackdrop
    CompanionChoice.YUZU -> YuzuBackdrop
    CompanionChoice.HIDE -> SakuraBackdrop
}

/**
 * Renders original KOKORO-ART-Chibi.png (1024x768 -> 4x3 grid of 256x256 sprites)
 * with exact aspect ratio and alpha preserved.
 */
@Composable
fun ChibiSprite(
    friend: CompanionChoice,
    mood: ChibiMood,
    charm: CompanionCharm = CompanionCharm.PLAIN,
    size: Dp = 84.dp,
    modifier: Modifier = Modifier
) {
    if (friend == CompanionChoice.HIDE) return
    val spriteSheet = ImageBitmap.imageResource(id = R.drawable.art_chibi)
    val row = when (friend) {
        CompanionChoice.SAKURA -> 0
        CompanionChoice.AOI -> 1
        CompanionChoice.YUZU -> 2
        CompanionChoice.HIDE -> 0
    }
    val col = mood.column

    Box(modifier = modifier.size(size)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cellW = spriteSheet.width / 4
            val cellH = spriteSheet.height / 3
            drawImage(
                image = spriteSheet,
                srcOffset = IntOffset(col * cellW, row * cellH),
                srcSize = IntSize(cellW, cellH),
                dstSize = IntSize(this.size.width.roundToInt(), this.size.height.roundToInt())
            )
        }
        if (charm != CompanionCharm.PLAIN) {
            CharmPinBadge(
                symbol = charm.symbol,
                badgeSize = 24.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(2.dp)
            )
        }
    }
}

@Composable
fun CharmPinBadge(
    symbol: String,
    badgeSize: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(badgeSize)
            .clip(CircleShape)
            .background(PinGoldBg)
            .border(2.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            color = PinGoldInk,
            fontSize = (badgeSize.value * 0.56f).sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Renders Japanese text with optional Ruby Furigana perched above kanji words,
 * optional Romaji underneath, and Kana-only mode matching KOKORO 4.5.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JapaneseReadingText(
    text: String,
    prefs: UserPrefs,
    latinOverride: String? = null,
    fontSize: TextUnit = 20.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    fontFamily: FontFamily = NotoSansJpFamily,
    textColor: Color = KokoroThemeTokens.colors.ink,
    furiganaColor: Color = KokoroThemeTokens.colors.accent,
    romajiColor: Color = KokoroThemeTokens.colors.soft,
    centered: Boolean = false,
    modifier: Modifier = Modifier
) {
    val analysis = remember(text) { ReadingsEngine.analyze(text) }
    val romajiLine = latinOverride?.takeIf { it.isNotBlank() } ?: analysis.latin

    Column(
        modifier = modifier,
        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start
    ) {
        if (prefs.kanaOnly) {
            Text(
                text = analysis.parts.joinToString("") { it.sound },
                fontSize = fontSize,
                fontWeight = fontWeight,
                fontFamily = fontFamily,
                color = textColor,
                textAlign = if (centered) TextAlign.Center else TextAlign.Start
            )
        } else if (prefs.showFurigana && analysis.parts.any { it.base != it.sound }) {
            FlowRow(
                horizontalArrangement = if (centered) Arrangement.Center else Arrangement.Start,
                verticalArrangement = Arrangement.Bottom
            ) {
                analysis.parts.forEach { part ->
                    val hasKanjiReading = part.base != part.sound
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(end = if (hasKanjiReading) 2.dp else 0.dp)
                    ) {
                        Text(
                            text = if (hasKanjiReading) part.sound else " ",
                            fontSize = (fontSize.value * 0.52f).coerceIn(10f, 15f).sp,
                            lineHeight = (fontSize.value * 0.65f).coerceIn(12f, 18f).sp,
                            fontFamily = NotoSansJpFamily,
                            fontWeight = FontWeight.Medium,
                            color = if (hasKanjiReading) furiganaColor else Color.Transparent,
                            maxLines = 1
                        )
                        Text(
                            text = part.base,
                            fontSize = fontSize,
                            lineHeight = (fontSize.value * 1.25f).sp,
                            fontWeight = fontWeight,
                            fontFamily = fontFamily,
                            color = textColor
                        )
                    }
                }
            }
        } else {
            Text(
                text = text,
                fontSize = fontSize,
                fontWeight = fontWeight,
                fontFamily = fontFamily,
                color = textColor,
                textAlign = if (centered) TextAlign.Center else TextAlign.Start
            )
        }

        if (prefs.showRomaji && romajiLine.isNotBlank()) {
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = romajiLine,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    color = romajiColor,
                    fontWeight = FontWeight.Medium
                ),
                textAlign = if (centered) TextAlign.Center else TextAlign.Start
            )
        }
    }
}

@Composable
fun KokoroPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    val colors = KokoroThemeTokens.colors
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(16.dp)
    val gradient = Brush.horizontalGradient(
        colors = listOf(colors.action, colors.actionDeep)
    )

    Button(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = colors.line,
            contentColor = Color.White,
            disabledContentColor = colors.soft
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .heightIn(min = 50.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .clip(shape)
                .then(
                    if (enabled) Modifier.background(gradient)
                    else Modifier.background(colors.line)
                )
                .padding(horizontal = 20.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    ),
                    color = if (enabled) Color.White else colors.soft
                )
                if (trailingIcon != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    trailingIcon()
                }
            }
        }
    }
}

@Composable
fun KokoroPanel(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(22.dp),
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = colors.card,
        border = BorderStroke(1.dp, colors.line),
        shadowElevation = if (colors.isDark) 0.dp else 2.dp
    ) {
        Box(modifier = Modifier.padding(contentPadding)) {
            content()
        }
    }
}

/**
 * Illustrated dark nighttime torii banner matching KOKORO-REF-Course.png and sections.css.
 */
@Composable
fun KokoroBannerHeader(
    title: String,
    subtitle: String? = null,
    eyebrow: String? = null,
    trailingBadge: String? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 128.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(NightDeep)
    ) {
        Image(
            painter = painterResource(id = R.drawable.art_gate),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color(0xF5121D32),
                        0.55f to Color(0xD6162138),
                        1.0f to Color(0x45162138)
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (eyebrow != null || trailingBadge != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (eyebrow != null) {
                        Text(
                            text = eyebrow,
                            style = MaterialTheme.typography.labelMedium,
                            color = BannerSubText
                        )
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }
                    if (trailingBadge != null) {
                        Text(
                            text = trailingBadge,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = BannerSubText
                        )
                    }
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge.copy(
                    color = Color(0xFFFFF9F2),
                    fontSize = 25.sp,
                    lineHeight = 31.sp
                )
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = BannerSubText,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    }
}

@Composable
fun CompanionSwitcherCard(
    prefs: UserPrefs,
    t: (String) -> String,
    onSelectFriend: (CompanionChoice) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    val hidden = prefs.friend == CompanionChoice.HIDE

    KokoroPanel(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = t("friends"),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.tint,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("toggle_mascot_visibility")
                        .clickable {
                            onSelectFriend(if (hidden) CompanionChoice.SAKURA else CompanionChoice.HIDE)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (hidden) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = t(if (hidden) "show" else "hide"),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.accent
                        )
                    }
                }
            }

            if (!hidden) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(
                        CompanionChoice.SAKURA,
                        CompanionChoice.AOI,
                        CompanionChoice.YUZU
                    ).forEach { choice ->
                        val selected = prefs.friend == choice
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .testTag("mascot_${choice.key}")
                                .clickable { onSelectFriend(choice) }
                                .padding(bottom = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.15f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(companionBackdropColor(choice))
                                    .then(
                                        if (selected) Modifier.border(2.5.dp, colors.accent, RoundedCornerShape(14.dp))
                                        else Modifier.border(1.dp, colors.line, RoundedCornerShape(14.dp))
                                    )
                            ) {
                                Image(
                                    painter = painterResource(id = companionDrawableRes(choice)),
                                    contentDescription = t(choice.key),
                                    contentScale = ContentScale.Crop,
                                    alignment = Alignment.TopCenter,
                                    modifier = Modifier.fillMaxSize()
                                )
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(colors.action),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = t(choice.key),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) colors.accent else colors.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            Text(
                text = t("art"),
                style = MaterialTheme.typography.bodySmall,
                color = colors.soft
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompanionRewardsCard(
    uiState: KokoroUiState,
    onSelectCharm: (CompanionCharm) -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.prefs.friend == CompanionChoice.HIDE) return
    val colors = KokoroThemeTokens.colors
    val completed = uiState.completedLessonsCount

    KokoroPanel(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChibiSprite(
                friend = uiState.prefs.friend,
                mood = if (completed > 0) ChibiMood.WIN else ChibiMood.HAPPY,
                charm = uiState.prefs.charm,
                size = 84.dp
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = uiState.t("pins"),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink
                )
                Text(
                    text = "${uiState.t("unlock")} · $completed/${uiState.lessons.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.soft
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompanionCharm.entries.forEach { charm ->
                        val unlocked = completed >= charm.requiredLessons
                        val selected = uiState.prefs.charm == charm
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) colors.tint else colors.paper,
                            border = BorderStroke(
                                1.dp,
                                if (selected) colors.accent else colors.line
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable(enabled = unlocked) { onSelectCharm(charm) }
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val label = buildString {
                                    if (charm.symbol.isNotEmpty()) append("${charm.symbol} ")
                                    append(uiState.t(charm.key))
                                    if (!unlocked) append(" · ${charm.requiredLessons}")
                                }
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = when {
                                        !unlocked -> colors.soft.copy(alpha = 0.55f)
                                        selected -> colors.accent
                                        else -> colors.ink
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProgressSummaryCard(
    uiState: KokoroUiState,
    onOpenLesson: (Lesson) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    val totals = remember(uiState.creditsByQuestionId, uiState.srsCardsByKey) {
        uiState.lessons.map { uiState.statsFor(it) }
    }
    val answeredCount = totals.sumOf { it.count }
    val totalQuestions = totals.sumOf { it.total }.coerceAtLeast(1)
    val knownWords = totals.sumOf { it.knownWords }
    val totalWords = uiState.allWords.size
    val percent = ((100.0 * answeredCount) / totalQuestions).roundToInt()
    val completedLessons = totals.count { it.done }
    val attemptsCount = uiState.attempts.size
    val errorsCount = uiState.attempts.count { !it.correct }

    var showLessons by rememberSaveable { mutableStateOf(false) }
    var showAttempts by rememberSaveable { mutableStateOf(false) }

    KokoroPanel(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(
                text = uiState.t("progress"),
                style = MaterialTheme.typography.titleLarge,
                color = colors.ink
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(104.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val trackColor = colors.line
                    val ringColor = colors.accent
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeW = 10.dp.toPx()
                        val arcSize = Size(size.width - strokeW, size.height - strokeW)
                        val topLeft = Offset(strokeW / 2f, strokeW / 2f)
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round)
                        )
                        if (percent > 0) {
                            drawArc(
                                color = ringColor,
                                startAngle = -90f,
                                sweepAngle = 360f * (percent / 100f),
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "N5",
                            fontFamily = NotoSerifJpFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = colors.soft
                        )
                        Text(
                            text = "$percent%",
                            fontFamily = NotoSerifJpFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = colors.ink
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricLine(
                        icon = Icons.Default.Book,
                        label = uiState.t("completed"),
                        value = "$completedLessons / ${uiState.lessons.size}"
                    )
                    HorizontalDivider(color = colors.line)
                    MetricLine(
                        icon = Icons.Default.CheckBox,
                        label = uiState.t("answers"),
                        value = "$answeredCount / $totalQuestions"
                    )
                    HorizontalDivider(color = colors.line)
                    MetricLine(
                        icon = Icons.Default.Translate,
                        label = uiState.t("known"),
                        value = "$knownWords / $totalWords"
                    )
                }
            }

            // Expandable per-lesson progress
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showLessons = !showLessons }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${uiState.t("courses")} · N5",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.accent
                    )
                    Icon(
                        imageVector = if (showLessons) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = colors.accent
                    )
                }
                AnimatedVisibility(visible = showLessons) {
                    Column {
                        uiState.lessons.forEach { lesson ->
                            val st = uiState.statsFor(lesson)
                            HorizontalDivider(color = colors.line)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable { onOpenLesson(lesson) }
                                    .padding(vertical = 10.dp, horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${lesson.order}. ${lesson.title.forLocale(uiState.prefs.locale)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.ink,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${st.percent}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (st.done) colors.feedbackRight else colors.soft
                                )
                            }
                        }
                    }
                }
            }

            // Expandable attempts / accuracy
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showAttempts = !showAttempts }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${uiState.t("attempts")} · $attemptsCount",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.accent
                    )
                    Icon(
                        imageVector = if (showAttempts) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = colors.accent
                    )
                }
                AnimatedVisibility(visible = showAttempts) {
                    val summary = if (attemptsCount > 0) {
                        val accuracy = ((100.0 * (attemptsCount - errorsCount)) / attemptsCount).roundToInt()
                        "${uiState.t("accuracy")} · $accuracy% · ${uiState.t("errors")} · $errorsCount"
                    } else {
                        uiState.t("noHistory")
                    }
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.soft,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricLine(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    val colors = KokoroThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.accent,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.soft,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = colors.ink
        )
    }
}
