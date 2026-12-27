package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Lesson
import com.example.domain.LessonStats
import com.example.ui.KokoroUiState
import com.example.ui.components.KokoroBannerHeader
import com.example.ui.theme.BannerSubText
import com.example.ui.theme.BlossomPink
import com.example.ui.theme.KokoroIcons
import com.example.ui.theme.KokoroMotion
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.NightDeep
import com.example.ui.theme.NotoSerifJpFamily

/**
 * Learning Journey 2.0: Scenic Japan pilgrimage map across all 10 N5 stations
 * with Torii Gate, Sakura Garden, and Mount Fuji checkpoints and zero artificial locks.
 */
@Composable
fun CoursesScreen(
    uiState: KokoroUiState,
    onOpenLesson: (Lesson) -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val t = uiState::t
    val completedCount = uiState.completedLessonsCount
    val totalLessons = uiState.lessons.size
    val overallProgress by animateFloatAsState(
        targetValue = if (totalLessons == 0) 0f else completedCount.toFloat() / totalLessons,
        animationSpec = tween(if (KokoroThemeTokens.reduceMotion) 0 else KokoroMotion.EMPHASIZED_MS),
        label = "course_progress"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.paper),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item(key = "course_banner") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KokoroBannerHeader(
                    drawableRes = R.drawable.art_gate,
                    eyebrow = t("journeyTag"),
                    title = "${t("courseName")} · N5",
                    subtitle = "${t("progress")} · $completedCount / $totalLessons",
                    height = 166.dp
                )

                // Overall journey progress ribbon
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Minna no Nihongo 初級 I · 第2版",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.soft,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .width(88.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(colors.paperSubtle)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(overallProgress)
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(colors.action)
                        )
                    }
                }

                // Checkpoint 1: Torii Starting Gate
                JourneyCheckpointBadge(
                    symbol = "鳥",
                    label = t("checkpointGate"),
                    reached = uiState.hasAnyProgress,
                    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                )
            }
        }

        itemsIndexed(
            items = uiState.lessons,
            key = { _, lesson -> lesson.id }
        ) { index, lesson ->
            val stats = uiState.statsFor(lesson)
            val isCurrent = lesson.slug == uiState.currentLesson.slug
            val isLast = index == uiState.lessons.lastIndex

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                // Mid-journey milestones across 25 N5 stations
                when (index) {
                    5 -> JourneyCheckpointBadge(
                        symbol = "桜",
                        label = t("checkpointMid"),
                        reached = completedCount >= 5,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    10 -> JourneyCheckpointBadge(
                        symbol = "橋",
                        label = t("checkpointKyoto"),
                        reached = completedCount >= 10,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    15 -> JourneyCheckpointBadge(
                        symbol = "寺",
                        label = t("checkpointTemple"),
                        reached = completedCount >= 15,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                JourneyStationRow(
                    lesson = lesson,
                    stats = stats,
                    isCurrent = isCurrent,
                    isLast = isLast,
                    locale = uiState.prefs.locale,
                    t = t,
                    onClick = { onOpenLesson(lesson) }
                )
            }
        }

        // Checkpoint 3: Mount Fuji Summit Finale Card
        item(key = "course_fuji_summit") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(top = 12.dp, bottom = 14.dp)
            ) {
                FujiSummitCard(
                    completedCount = completedCount,
                    totalLessons = totalLessons,
                    title = t("checkpointFuji")
                )
            }
        }
    }
}

@Composable
private fun JourneyCheckpointBadge(
    symbol: String,
    label: String,
    reached: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(if (reached) colors.tint else colors.paperSubtle)
                .border(1.dp, if (reached) colors.accent else colors.line, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = symbol,
                fontFamily = NotoSerifJpFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (reached) colors.accent else colors.soft
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = if (reached) colors.accent else colors.soft
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(colors.line)
        )
    }
}

@Composable
private fun JourneyStationRow(
    lesson: Lesson,
    stats: LessonStats,
    isCurrent: Boolean,
    isLast: Boolean,
    locale: com.example.i18n.KokoroLocale,
    t: (String) -> String,
    onClick: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val haptic = LocalHapticFeedback.current
    val circleFill = when {
        stats.done -> colors.feedbackRight
        isCurrent -> colors.action
        stats.count > 0 -> colors.tint
        else -> colors.card
    }
    val circleBorder = when {
        stats.done -> colors.feedbackRight
        isCurrent -> colors.action
        stats.count > 0 -> colors.accent
        else -> colors.line
    }
    val circleTextColor = when {
        stats.done || isCurrent -> Color.White
        stats.count > 0 -> colors.accent
        else -> colors.soft
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Left timeline seal + winding connector rail
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .width(54.dp)
                .padding(top = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(circleFill)
                    .border(
                        width = if (isCurrent) 2.5.dp else 1.5.dp,
                        color = if (isCurrent) colors.accent.copy(alpha = 0.35f) else circleBorder,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (stats.done) {
                    Icon(
                        imageVector = KokoroIcons.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = "%02d".format(lesson.order),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = circleTextColor
                    )
                }
            }

            if (!isLast) {
                val railColor = if (stats.done) colors.feedbackRight else colors.line
                Canvas(
                    modifier = Modifier
                        .width(4.dp)
                        .height(58.dp)
                        .padding(vertical = 4.dp)
                ) {
                    drawLine(
                        color = railColor,
                        start = Offset(size.width / 2f, 0f),
                        end = Offset(size.width / 2f, size.height),
                        strokeWidth = 2.5.dp.toPx(),
                        pathEffect = if (stats.done) null else PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Station card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = if (isCurrent) colors.card else colors.card.copy(alpha = 0.92f),
            border = BorderStroke(
                width = if (isCurrent) 1.5.dp else 1.dp,
                color = if (isCurrent) colors.accent else colors.line
            ),
            shadowElevation = if (isCurrent && !colors.isDark) 4.dp else 0.dp,
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 8.dp)
                .clip(RoundedCornerShape(20.dp))
                .testTag("lesson_station_${lesson.slug}")
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 84.dp)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${t("lesson")} ${lesson.order}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isCurrent) colors.accent else colors.soft
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${stats.percent}%",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (stats.done) colors.feedbackRight else if (isCurrent) colors.accent else colors.soft
                        )
                        Icon(
                            imageVector = KokoroIcons.ChevronRight,
                            contentDescription = null,
                            tint = colors.soft,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Text(
                    text = lesson.title.forLocale(locale),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isCurrent) colors.accent else colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = lesson.objective.forLocale(locale),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.soft,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // Thin inline progress bar when started
                if (stats.percent > 0) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(colors.paperSubtle)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((stats.percent / 100f).coerceIn(0f, 1f))
                                .height(5.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (stats.done) colors.feedbackRight else colors.action)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FujiSummitCard(
    completedCount: Int,
    totalLessons: Int,
    title: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(126.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(NightDeep)
    ) {
        Image(
            painter = painterResource(id = R.drawable.art_fuji),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to NightDeep.copy(alpha = 0.85f),
                        0.65f to NightDeep.copy(alpha = 0.50f),
                        1.0f to NightDeep.copy(alpha = 0.20f)
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "富士山 · N5",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = BlossomPink
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
            Text(
                text = "$completedCount / $totalLessons",
                style = MaterialTheme.typography.labelLarge,
                color = BannerSubText
            )
        }
    }
}
