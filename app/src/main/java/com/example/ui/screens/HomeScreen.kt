package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.data.CompanionCharm
import com.example.data.CompanionChoice
import com.example.data.Lesson
import com.example.domain.DayAtmosphere
import com.example.domain.ProgressCalculator
import com.example.domain.SrsScheduler
import com.example.i18n.KokoroStrings
import com.example.ui.KokoroRoutes
import com.example.ui.KokoroUiState
import com.example.ui.components.AtmosphereParticlesLayer
import com.example.ui.components.CompanionRewardsCard
import com.example.ui.components.CompanionSpeechBubble
import com.example.ui.components.CompanionSwitcherCard
import com.example.ui.components.KokoroPanel
import com.example.ui.components.KokoroPrimaryButton
import com.example.ui.components.LivingCompanionPortrait
import com.example.ui.components.XpLevelStrip
import com.example.ui.components.companionNameKey
import com.example.ui.theme.BannerSubText
import com.example.ui.theme.BlossomPink
import com.example.ui.theme.DayMistTint
import com.example.ui.theme.DaySkyTint
import com.example.ui.theme.EveningMistTint
import com.example.ui.theme.EveningSkyTint
import com.example.ui.theme.GoalCheckGreen
import com.example.ui.theme.KokoroIcons
import com.example.ui.theme.KokoroMotion
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.MorningMistTint
import com.example.ui.theme.MorningSkyTint
import com.example.ui.theme.NightDeep
import com.example.ui.theme.NightIndigo
import com.example.ui.theme.NightMistTint
import com.example.ui.theme.NightSkyTint
import com.example.ui.theme.NotoSerifJpFamily
import com.example.ui.theme.TileAmberBgDark
import com.example.ui.theme.TileAmberBgLight
import com.example.ui.theme.TileAmberIconBgDark
import com.example.ui.theme.TileAmberIconBgLight
import com.example.ui.theme.TileAmberIconDark
import com.example.ui.theme.TileAmberIconLight
import com.example.ui.theme.TileCoralBgDark
import com.example.ui.theme.TileCoralBgLight
import com.example.ui.theme.TileCoralIconBgDark
import com.example.ui.theme.TileCoralIconBgLight
import com.example.ui.theme.TileCoralIconDark
import com.example.ui.theme.TileCoralIconLight
import com.example.ui.theme.TileLavenderBgDark
import com.example.ui.theme.TileLavenderBgLight
import com.example.ui.theme.TileLavenderIconBgDark
import com.example.ui.theme.TileLavenderIconBgLight
import com.example.ui.theme.TileLavenderIconDark
import com.example.ui.theme.TileLavenderIconLight
import com.example.ui.theme.TileMintBgDark
import com.example.ui.theme.TileMintBgLight
import com.example.ui.theme.TileMintIconBgDark
import com.example.ui.theme.TileMintIconBgLight
import com.example.ui.theme.TileMintIconDark
import com.example.ui.theme.TileMintIconLight
import com.example.ui.theme.WarmCreamText

@Composable
fun HomeScreen(
    uiState: KokoroUiState,
    onContinueLesson: (Lesson, String) -> Unit,
    onOpenLesson: (Lesson) -> Unit,
    onNavigateRoute: (String) -> Unit,
    onSelectFriend: (CompanionChoice) -> Unit,
    onSelectCharm: (CompanionCharm) -> Unit,
    onTapCompanion: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val t = uiState::t
    val locale = uiState.prefs.locale
    val lesson = uiState.currentLesson
    val lessonStats = uiState.statsFor(lesson)
    val nowMs = remember(uiState.reviewEvents.size, uiState.srsCardsByKey.size) {
        System.currentTimeMillis()
    }
    val dueQueue = remember(uiState.allWords, uiState.srsCardsByKey, uiState.reviewEvents, uiState.prefs) {
        SrsScheduler.dueQueue(
            words = uiState.allWords,
            cardsByKey = uiState.srsCardsByKey,
            events = uiState.reviewEvents,
            prefs = uiState.prefs,
            nowMs = nowMs
        )
    }
    val (goalFlags, cardsToday) = remember(
        uiState.lessons,
        uiState.creditsList,
        uiState.reviewEvents,
        uiState.prefs.dailyTarget
    ) {
        ProgressCalculator.dailyGoals(
            lessons = uiState.lessons,
            credits = uiState.creditsList,
            reviewEvents = uiState.reviewEvents,
            dailyTarget = uiState.prefs.dailyTarget
        )
    }
    val goalsDoneCount = goalFlags.count { it }
    var goalsExpanded by rememberSaveable { mutableStateOf(false) }

    val primaryTargetRoute = when {
        lessonStats.done -> KokoroRoutes.COURSES
        lessonStats.exercisesDone -> KokoroRoutes.QUIZ
        lessonStats.count > 0 -> KokoroRoutes.PRACTICE
        else -> KokoroRoutes.LESSON
    }
    val primaryButtonLabel = when {
        lessonStats.count == 0 -> t("startLesson")
        lessonStats.done -> t("openCourse")
        else -> t("continueLesson")
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.paper),
        contentPadding = PaddingValues(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Adaptive Atmospheric Torii Hero + Non-Overlapping Warm Cream Lesson Card
        item(key = "home_hero") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                HomeAtmosphericHero(
                    uiState = uiState,
                    onTapCompanion = onTapCompanion
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp)
                ) {
                    HeroLessonCard(
                        uiState = uiState,
                        lesson = lesson,
                        percent = lessonStats.percent,
                        ctaLabel = primaryButtonLabel,
                        onCtaClick = { onContinueLesson(lesson, primaryTargetRoute) },
                        onOpenDetails = { onOpenLesson(lesson) }
                    )
                }
            }
        }

        // 2. Journey Level, XP & Streak strip
        item(key = "home_xp_strip") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 16.dp)
            ) {
                XpLevelStrip(
                    levelInfo = uiState.levelInfo,
                    streak = uiState.streak,
                    t = t,
                    onClick = { onNavigateRoute(KokoroRoutes.PROGRESS) }
                )
            }
        }

        // 3. Adaptive Study Plan Launcher Card
        item(key = "home_study_plan") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 16.dp)
            ) {
                StudyPlanQuickCard(
                    dueCount = dueQueue.size,
                    difficultCount = uiState.difficultWords.size,
                    locale = locale,
                    t = t,
                    onClick = { onNavigateRoute(KokoroRoutes.STUDY_PLAN) }
                )
            }
        }

        // 4. Expandable Daily Goals
        item(key = "home_daily_goals") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 16.dp)
            ) {
                DailyGoalsCard(
                    expanded = goalsExpanded,
                    doneCount = goalsDoneCount,
                    goalFlags = goalFlags,
                    cardsToday = cardsToday,
                    dailyTarget = uiState.prefs.dailyTarget,
                    t = t,
                    onToggle = { goalsExpanded = !goalsExpanded }
                )
            }
        }

        // 5. Two-Column Quick Practice Editorial Tiles (all live 4.7 modules)
        item(key = "home_quick_practice") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = t("quickPractice"),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
                QuickPracticeGrid(
                    isDark = colors.isDark,
                    difficultCount = uiState.difficultWords.size,
                    t = t,
                    onNavigate = onNavigateRoute
                )
            }
        }

        // 6. Scenic Fuji Review Queue Card
        item(key = "home_fuji_review") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 16.dp)
            ) {
                FujiReviewCard(
                    dueCount = dueQueue.size,
                    reviewedTotal = uiState.reviewedWordIds.size,
                    totalWords = uiState.allWords.size,
                    locale = locale,
                    t = t,
                    onOpenReview = { onNavigateRoute(KokoroRoutes.REVIEW) }
                )
            }
        }

        // 7. Companion Switcher
        item(key = "home_companion_switcher") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 16.dp)
            ) {
                CompanionSwitcherCard(
                    selected = uiState.prefs.friend,
                    t = t,
                    onSelect = onSelectFriend
                )
            }
        }

        // 8. Companion Rewards / Unlockable Pins
        item(key = "home_companion_rewards") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 16.dp)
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
    }
}

/**
 * Adaptive Torii Hero:
 * Phase 0 fix — uses `height(IntrinsicSize.Min)` + `heightIn(min = ...)` so text and speech bubble
 * NEVER clip at 360dp width or fontScale 1.3f, while original torii art & companion stay full-bleed.
 */
@Composable
private fun HomeAtmosphericHero(
    uiState: KokoroUiState,
    onTapCompanion: () -> Unit
) {
    val t = uiState::t
    val atmo = uiState.atmosphere
    val showCompanion = uiState.prefs.friend != CompanionChoice.HIDE
    val skyTint = when (atmo) {
        DayAtmosphere.MORNING -> MorningSkyTint
        DayAtmosphere.DAY -> DaySkyTint
        DayAtmosphere.EVENING -> EveningSkyTint
        DayAtmosphere.NIGHT -> NightSkyTint
    }
    val mistTint = when (atmo) {
        DayAtmosphere.MORNING -> MorningMistTint
        DayAtmosphere.DAY -> DayMistTint
        DayAtmosphere.EVENING -> EveningMistTint
        DayAtmosphere.NIGHT -> NightMistTint
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .heightIn(min = if (showCompanion) 268.dp else 188.dp)
            .background(NightIndigo)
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
                    Brush.verticalGradient(
                        0.0f to NightIndigo.copy(alpha = 0.72f),
                        0.45f to skyTint,
                        1.0f to mistTint
                    )
                )
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to NightDeep.copy(alpha = 0.82f),
                        0.58f to NightDeep.copy(alpha = 0.30f),
                        1.0f to Color.Transparent
                    )
                )
        )

        AtmosphereParticlesLayer(
            atmosphere = atmo,
            modifier = Modifier.matchParentSize()
        )

        if (showCompanion) {
            LivingCompanionPortrait(
                friend = uiState.prefs.friend,
                charm = uiState.prefs.charm,
                contentDescription = t(companionNameKey(uiState.prefs.friend)),
                onTap = onTapCompanion,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .width(190.dp)
                    .fillMaxHeight(0.92f)
                    .padding(end = 2.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth(if (showCompanion) 0.65f else 0.94f)
                .padding(start = 18.dp, top = 14.dp, end = 10.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = NightDeep.copy(alpha = 0.54f),
                border = BorderStroke(1.dp, BlossomPink.copy(alpha = 0.38f))
            ) {
                Text(
                    text = "${atmo.jpGreeting} · ${t(atmo.key)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = WarmCreamText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Text(
                text = if (uiState.hasAnyProgress) "また会えたね！" else "ようこそ！",
                fontFamily = NotoSerifJpFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                color = WarmCreamText
            )

            Text(
                text = if (uiState.hasAnyProgress) t("welcomeBackSub") else t("welcomeSub"),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = BannerSubText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (showCompanion) {
                Spacer(modifier = Modifier.height(4.dp))
                CompanionSpeechBubble(
                    friend = uiState.prefs.friend,
                    name = t(companionNameKey(uiState.prefs.friend)),
                    text = uiState.companionBubbleText,
                    darkSurface = true,
                    onTap = onTapCompanion
                )
            }
        }
    }
}

@Composable
private fun HeroLessonCard(
    uiState: KokoroUiState,
    lesson: Lesson,
    percent: Int,
    ctaLabel: String,
    onCtaClick: () -> Unit,
    onOpenDetails: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val t = uiState::t
    val locale = uiState.prefs.locale
    val progressAnim by animateFloatAsState(
        targetValue = (percent / 100f).coerceIn(0f, 1f),
        animationSpec = tween(if (KokoroThemeTokens.reduceMotion) 0 else KokoroMotion.EMPHASIZED_MS),
        label = "hero_lesson_progress"
    )

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = colors.card,
        border = BorderStroke(1.dp, colors.line),
        shadowElevation = if (colors.isDark) 2.dp else 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${t("courseName")} · N5 / ${t("lesson")} ${lesson.order}",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = colors.paperSubtle,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .testTag("home_lesson_info")
                        .clickable(onClick = onOpenDetails)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = KokoroStrings.pluralWords(lesson.vocabulary.size, locale),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.soft,
                            maxLines = 1
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = lesson.title.forLocale(locale),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.ink
                )
                Text(
                    text = lesson.objective.forLocale(locale),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.soft,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(9.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.paperSubtle)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressAnim)
                            .height(9.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(colors.action)
                    )
                }
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.ink
                )
            }

            KokoroPrimaryButton(
                text = ctaLabel,
                icon = KokoroIcons.Play,
                onClick = onCtaClick,
                testTag = "home_continue_cta",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun StudyPlanQuickCard(
    dueCount: Int,
    difficultCount: Int,
    locale: com.example.i18n.KokoroLocale,
    t: (String) -> String,
    onClick: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val haptic = LocalHapticFeedback.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.card,
        border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .testTag("home_study_plan_card")
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.tint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = KokoroIcons.Target,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = t("studyPlan"),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink
                )
                Text(
                    text = "${KokoroStrings.pluralCards(dueCount, locale)} · ${t("difficultOnly")}: $difficultCount",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.soft,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = KokoroIcons.ChevronRight,
                contentDescription = t("studyPlan"),
                tint = colors.accent,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun DailyGoalsCard(
    expanded: Boolean,
    doneCount: Int,
    goalFlags: List<Boolean>,
    cardsToday: Int,
    dailyTarget: Int,
    t: (String) -> String,
    onToggle: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val haptic = LocalHapticFeedback.current
    val goalLabels = listOf(
        t("goalExercise"),
        t("goalQuiz"),
        "${t("goalReview")} ($cardsToday/$dailyTarget)",
        t("goalLesson")
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.card,
        border = BorderStroke(1.dp, colors.line),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .testTag("daily_goals_toggle")
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggle()
                    }
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = t("dailyGoals"),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (doneCount == 4) GoalCheckGreen.copy(alpha = 0.16f) else colors.tint
                    ) {
                        Text(
                            text = "$doneCount / 4",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (doneCount == 4) GoalCheckGreen else colors.accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Icon(
                        imageVector = if (expanded) KokoroIcons.ChevronUp else KokoroIcons.ChevronDown,
                        contentDescription = null,
                        tint = colors.soft,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    goalLabels.forEachIndexed { idx, label ->
                        val met = goalFlags.getOrElse(idx) { false }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(if (met) GoalCheckGreen else colors.paperSubtle),
                                contentAlignment = Alignment.Center
                            ) {
                                if (met) {
                                    Icon(
                                        imageVector = KokoroIcons.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (met) colors.soft else colors.ink
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class QuickTileSpec(
    val route: String,
    val labelKey: String,
    val icon: ImageVector,
    val palette: Int, // 0 coral, 1 mint, 2 amber, 3 lavender
    val badge: String? = null
)

@Composable
private fun QuickPracticeGrid(
    isDark: Boolean,
    difficultCount: Int,
    t: (String) -> String,
    onNavigate: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val tiles = listOf(
        QuickTileSpec(KokoroRoutes.GRAMMAR, "grammarStudio", KokoroIcons.BookOpen, 1),
        QuickTileSpec(KokoroRoutes.WORDS, "words", KokoroIcons.Book, 0, badge = if (difficultCount > 0) "!$difficultCount" else null),
        QuickTileSpec(KokoroRoutes.WRITING, "writing", KokoroIcons.Brush, 2),
        QuickTileSpec(KokoroRoutes.EXAM, "jlptCenter", KokoroIcons.Assignment, 3),
        QuickTileSpec(KokoroRoutes.LISTEN, "listen", KokoroIcons.Headphones, 0),
        QuickTileSpec(KokoroRoutes.COLLECTIONS, "collections", KokoroIcons.Folder, 2)
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        tiles.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { tile ->
                    val (bg, iconBg, iconTint) = when (tile.palette) {
                        0 -> if (isDark) Triple(TileCoralBgDark, TileCoralIconBgDark, TileCoralIconDark)
                        else Triple(TileCoralBgLight, TileCoralIconBgLight, TileCoralIconLight)
                        1 -> if (isDark) Triple(TileMintBgDark, TileMintIconBgDark, TileMintIconDark)
                        else Triple(TileMintBgLight, TileMintIconBgLight, TileMintIconLight)
                        2 -> if (isDark) Triple(TileAmberBgDark, TileAmberIconBgDark, TileAmberIconDark)
                        else Triple(TileAmberBgLight, TileAmberIconBgLight, TileAmberIconLight)
                        else -> if (isDark) Triple(TileLavenderBgDark, TileLavenderIconBgDark, TileLavenderIconDark)
                        else Triple(TileLavenderBgLight, TileLavenderIconBgLight, TileLavenderIconLight)
                    }
                    val colors = KokoroThemeTokens.colors
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = bg,
                        border = BorderStroke(1.dp, colors.line.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 66.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .testTag("quick_tile_${tile.route}")
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onNavigate(tile.route)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(iconBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = tile.icon,
                                    contentDescription = null,
                                    tint = iconTint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = t(tile.labelKey),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.ink,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (tile.badge != null) {
                                    Text(
                                        text = tile.badge,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = colors.accent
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
private fun FujiReviewCard(
    dueCount: Int,
    reviewedTotal: Int,
    totalWords: Int,
    locale: com.example.i18n.KokoroLocale,
    t: (String) -> String,
    onOpenReview: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 148.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(NightDeep)
            .testTag("home_review_cta")
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onOpenReview()
            }
    ) {
        Image(
            painter = painterResource(id = R.drawable.art_fuji),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to NightDeep.copy(alpha = 0.88f),
                        0.64f to NightDeep.copy(alpha = 0.62f),
                        1.0f to NightDeep.copy(alpha = 0.25f)
                    )
                )
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = t("review"),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = BlossomPink
                )
                Text(
                    text = if (dueCount > 0) "$dueCount ${t("dueNow")}" else t("allCaughtUp"),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$reviewedTotal / ${KokoroStrings.pluralWords(totalWords, locale)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = BannerSubText
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = KokoroIcons.ArrowForward,
                        contentDescription = t("review"),
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
