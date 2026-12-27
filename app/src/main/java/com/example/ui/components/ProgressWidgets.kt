package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.KokoroAchievement
import com.example.domain.LevelInfo
import com.example.domain.StreakStats
import com.example.ui.theme.KokoroIcons
import com.example.ui.theme.KokoroMotion
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.NotoSerifJpFamily

/**
 * Compact Journey Level + XP progress bar + Daily Streak pill for Home & Progress screens.
 */
@Composable
fun XpLevelStrip(
    levelInfo: LevelInfo,
    streak: StreakStats,
    t: (String) -> String,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    val animatedProgress by animateFloatAsState(
        targetValue = levelInfo.progress,
        animationSpec = tween(if (KokoroThemeTokens.reduceMotion) 0 else KokoroMotion.EMPHASIZED_MS),
        label = "xp_level_progress"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.card,
        border = BorderStroke(1.dp, colors.line),
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .testTag("xp_level_strip")
                        .clickable(onClick = onClick)
                } else Modifier
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Level hanko seal circle
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(colors.tint)
                    .border(1.5.dp, colors.accent.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${levelInfo.level}",
                    fontFamily = NotoSerifJpFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = colors.accent
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${t("level")} ${levelInfo.level} · ${t(levelInfo.titleKey)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${levelInfo.totalXp} XP",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = colors.xpGold
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.paperSubtle)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress.coerceAtLeast(if (levelInfo.totalXp > 0) 0.04f else 0f))
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(colors.action)
                    )
                }
            }

            // Streak badge
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (streak.currentStreak > 0) colors.streakAmber.copy(alpha = 0.14f) else colors.paperSubtle,
                border = BorderStroke(
                    1.dp,
                    if (streak.currentStreak > 0) colors.streakAmber.copy(alpha = 0.45f) else colors.line
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = KokoroIcons.Flame,
                        contentDescription = t("streak"),
                        tint = if (streak.currentStreak > 0) colors.streakAmber else colors.soft,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${streak.currentStreak}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (streak.currentStreak > 0) colors.streakAmber else colors.soft
                    )
                }
            }
        }
    }
}

/**
 * 28-day activity calendar heatmap with current & best streak metrics.
 */
@Composable
fun StreakCalendarCard(
    streak: StreakStats,
    t: (String) -> String,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    KokoroPanel(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = t("activityCalendar"),
                style = MaterialTheme.typography.titleMedium,
                color = colors.ink
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = KokoroIcons.Flame,
                        contentDescription = null,
                        tint = colors.streakAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${streak.currentStreak} ${t("daysShort")}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = colors.ink
                    )
                }
                Text(
                    text = "${t("bestStreak")}: ${streak.bestStreak}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.soft
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 4 weeks x 7 days
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            streak.calendar28.chunked(7).forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    week.forEach { day ->
                        val bg = when {
                            day.activityCount >= 6 -> colors.action
                            day.activityCount >= 3 -> colors.action.copy(alpha = 0.65f)
                            day.activityCount >= 1 -> colors.action.copy(alpha = 0.30f)
                            else -> colors.paperSubtle
                        }
                        val labelColor = if (day.activityCount >= 3) Color.White else colors.soft
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(bg)
                                .then(
                                    if (day.isToday) {
                                        Modifier.border(1.5.dp, colors.accent, RoundedCornerShape(9.dp))
                                    } else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${day.dayOfMonth}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (day.isToday || day.activityCount > 0) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 10.sp
                                ),
                                color = labelColor
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 9 real data-driven achievements rendered with Japanese hanko-style Kanji seals.
 */
@Composable
fun AchievementsCard(
    unlockedIds: Set<String>,
    t: (String) -> String,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    KokoroPanel(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = t("achievements"),
                style = MaterialTheme.typography.titleMedium,
                color = colors.ink
            )
            Text(
                text = "${unlockedIds.size} / ${KokoroAchievement.entries.size}",
                style = MaterialTheme.typography.labelLarge,
                color = colors.accent
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            KokoroAchievement.entries.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { ach ->
                        val unlocked = ach.id in unlockedIds
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (unlocked) colors.tint else colors.paperSubtle,
                            border = BorderStroke(
                                1.dp,
                                if (unlocked) colors.accent.copy(alpha = 0.55f) else colors.line
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("achievement_${ach.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(if (unlocked) colors.action else colors.card)
                                        .border(
                                            1.dp,
                                            if (unlocked) colors.action else colors.line,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = ach.symbol,
                                        fontFamily = NotoSerifJpFamily,
                                        fontSize = if (ach.symbol.length > 1) 13.sp else 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (unlocked) Color.White else colors.soft.copy(alpha = 0.5f)
                                    )
                                }
                                Text(
                                    text = t(ach.titleKey),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 14.sp
                                    ),
                                    color = if (unlocked) colors.ink else colors.soft,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "+${ach.xpBonus} XP",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = if (unlocked) colors.xpGold else colors.soft.copy(alpha = 0.65f)
                                )
                            }
                        }
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
