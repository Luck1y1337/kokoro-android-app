package com.example.ui.screens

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CompanionCharm
import com.example.data.Lesson
import com.example.data.WritingCatalog
import com.example.i18n.KokoroStrings
import com.example.ui.KokoroUiState
import com.example.ui.components.AchievementsCard
import com.example.ui.components.CompanionRewardsCard
import com.example.ui.components.KokoroPanel
import com.example.ui.components.StreakCalendarCard
import com.example.ui.components.XpLevelStrip
import com.example.ui.theme.KokoroIcons
import com.example.ui.theme.KokoroThemeTokens
import kotlin.math.roundToInt

@Composable
fun ProgressScreen(
    uiState: KokoroUiState,
    onOpenLesson: (Lesson) -> Unit,
    onSelectCharm: (CompanionCharm) -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val t = uiState::t
    val locale = uiState.prefs.locale

    val totalAttempts = uiState.attempts.size
    val rightAttempts = uiState.attempts.count { it.correct }
    val accuracy = if (totalAttempts == 0) 0 else ((100f * rightAttempts) / totalAttempts).roundToInt()
    val totalGrammar = uiState.lessons.sumOf { it.grammar.size }
    val totalWriting = WritingCatalog.allCharacters.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.paper),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "progress_level") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = t("progress"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.ink
                )
                XpLevelStrip(
                    levelInfo = uiState.levelInfo,
                    streak = uiState.streak,
                    t = t
                )
                Text(
                    text = t("levelNote"),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.soft,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }

        item(key = "progress_stats_row") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricBox(
                        value = "${uiState.completedLessonsCount}/${uiState.lessons.size}",
                        label = t("courses"),
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        value = "${uiState.reviewedWordIds.size}/${uiState.allWords.size}",
                        label = t("words"),
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        value = if (totalAttempts == 0) "—" else "$accuracy%",
                        label = t("accuracy"),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricBox(
                        value = "${uiState.masteredGrammarCount}/$totalGrammar",
                        label = t("grammar"),
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        value = "${uiState.completedWritingKana.size}/$totalWriting",
                        label = t("writing"),
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        value = if (uiState.reviewAnalytics.totalReviews == 0) "—"
                        else "${uiState.reviewAnalytics.retentionPercent}%",
                        label = t("retentionRate"),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item(key = "progress_calendar") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                StreakCalendarCard(streak = uiState.streak, t = t)
            }
        }

        item(key = "progress_achievements") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                AchievementsCard(
                    unlockedIds = uiState.unlockedAchievementIds,
                    t = t
                )
            }
        }

        item(key = "progress_rewards") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                CompanionRewardsCard(
                    selectedCharm = uiState.prefs.charm,
                    completedLessons = uiState.completedLessonsCount,
                    bestStreak = uiState.streak.bestStreak,
                    t = t,
                    onSelectCharm = onSelectCharm
                )
            }
        }

        item(key = "progress_lessons") {
            KokoroPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Text(
                    text = "${t("courseName")} · N5",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.lessons.forEach { lesson ->
                        val st = uiState.statsFor(lesson)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.paperSubtle,
                            border = BorderStroke(1.dp, colors.line),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenLesson(lesson) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "%02d · %s".format(lesson.order, lesson.title.forLocale(locale)),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${st.knownWords} / ${KokoroStrings.pluralWords(lesson.vocabulary.size, locale)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.soft
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${st.percent}%",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = if (st.done) colors.feedbackRight else colors.accent
                                    )
                                    Icon(
                                        imageVector = KokoroIcons.ChevronRight,
                                        contentDescription = null,
                                        tint = colors.soft,
                                        modifier = Modifier.size(18.dp)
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

@Composable
private fun MetricBox(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.card,
        border = BorderStroke(1.dp, colors.line),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = colors.accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.soft,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
