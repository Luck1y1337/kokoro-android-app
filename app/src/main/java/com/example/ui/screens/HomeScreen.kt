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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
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
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Atmospheric Torii Hero + Overlapping Continue Card
        item(key = "home_hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HomeAtmosphericHero(
                        uiState = uiState,
                        onTapCompanion = onTapCompanion
                    )
                    // Overlapping warm cream lesson card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset(y = (-34).dp)
                            .padding(horizontal = 16.dp)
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
        }

        // 2. Journey Level, XP & Streak strip
        item(key = "home_xp_strip") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 16.dp)
                    .offset(y = (-18).dp)
            ) {
                XpLevelStrip(
                    levelInfo = uiState.levelInfo,
                    streak = uiState.streak,
                    t = t,
                    onClick = { onNavigateRoute(KokoroRoutes.PROGRESS) }
                )
            }
        }

        // 3. Expandable Daily Goals
        item(key = "home_daily_goals") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 14.dp)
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

        // 4. Two-Column Quick Practice Editorial Tiles
        item(key = "home_quick_practice") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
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
                    t = t,
                    onNavigate = onNavigateRoute
                )
            }
        }

        // 5. Scenic Fuji Review Queue Card
        item(key = "home_fuji_review") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp)
            ) {
                FujiReviewCard(
                    dueCount = dueQueue.size,
                    reviewedTotal = uiState.reviewedWordIds.size,
                    totalWords = uiState.allWords.size,
                    t = t,
                    onOpenReview = { onNavigateRoute(KokoroRoutes.REVIEW) }
                )
            }
        }

        // 6. Companion Switcher
        item(key = "home_companion_switcher") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 14.dp)
            ) {
                CompanionSwitcherCard(
                    selected = uiState.prefs.friend,
                    t = t,
                    onSelect = onSelectFriend
                )
            }
        }

        // 7. Companion Rewards / Unlockable Pins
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
            .height(if (showCompanion) 292.dp else 216.dp)
            .background(NightIndigo)
    ) {
        // Original nighttime torii scenery
        Image(
            painter = painterResource(id = R.drawable.art_gate),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        )
        // Subtle time-of-day atmospheric color grade + readable editorial scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to NightIndigo.copy(alpha = 0.72f),
                        0.42f to skyTint,
                        1.0f to mistTint
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to NightDeep.copy(alpha = 0.78f),
                        0.55f to NightDeep.copy(alpha = 0.25f),
                        1.0f to Color.Transparent
                    )
                )
        )

        // Subtle animated atmosphere particles (petals / lantern motes)
        AtmosphereParticlesLayer(
            atmosphere = atmo,
            modifier = Modifier.fillMaxSize()
        )

        // Living companion artwork anchored cleanly on the right
        if (showCompanion) {
            LivingCompanionPortrait(
                friend = uiState.prefs.friend,
                charm = uiState.prefs.charm,
                contentDescription = t(companionNameKey(uiState.prefs.friend)),
                onTap = onTapCompanion,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .width(205.dp)
                    .fillMaxHeight(0.92f)
                    .padding(end = 4.dp)
            )
        }

        // Left editorial greeting + live companion speech bubble
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth(if (showCompanion) 0.64f else 0.92f)
                .padding(start = 18.dp, top = 14.dp, end = 12.dp, bottom = 46.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Subtle time-of-day atmosphere tag
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = NightDeep.copy(alpha = 0.52f),
                border = BorderStroke(1.dp, BlossomPink.copy(alpha = 0.35f))
            ) {
                Text(
                    text = "${atmo.jpGreeting} · ${t(atmo.key)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = WarmCreamText,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Text(
                text = if (uiState.hasAnyProgress) "また会えたね！" else "ようこそ！",
                fontFamily = NotoSerifJpFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                lineHeight = 36.sp,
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
                Spacer(modifier = Modifier.height(6.dp))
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
    val progressAnim by animateFloatAsState(
        targetValue = (percent / 100f).coerceIn(0f, 1f),
        animationSpec = tween(if (KokoroThemeTokens.reduceMotion) 0 else KokoroMotion.EMPHASIZED_MS),
        label = "hero_lesson_progress"
    )

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = colors.card,
        border = BorderStroke(1.dp, colors.line),
        shadowElevation = if (colors.isDark) 2.dp else 8.dp,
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
                        .heightIn(min = 32.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .testTag("home_lesson_info")
                        .clickable(onClick = onOpenDetails)
                ) {
                    Text(
                        text = "${lesson.vocabulary.size} ${t("words").lowercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.soft,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = lesson.title.forLocale(uiState.prefs.locale),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.ink
                )
                Text(
                    text = lesson.objective.forLocale(uiState.prefs.locale),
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
    val deferred: Boolean = false
)

@Composable
private fun QuickPracticeGrid(
    isDark: Boolean,
    t: (String) -> String,
    onNavigate: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val tiles = remember {
        listOf(
            QuickTileSpec(KokoroRoutes.LISTEN, "listen", KokoroIcons.Headphones, 0),
            QuickTileSpec(KokoroRoutes.WRITING, "writing", KokoroIcons.Brush, 2),
            QuickTileSpec(KokoroRoutes.WORDS, "words", KokoroIcons.Book, 1),
            QuickTileSpec(KokoroRoutes.EXAM, "exam", KokoroIcons.Assignment, 3),
            QuickTileSpec(KokoroRoutes.SPEAK, "speak", KokoroIcons.Mic, 1, deferred = true),
            QuickTileSpec(KokoroRoutes.TUTOR, "tutor", KokoroIcons.Forum, 3, deferred = true)
        )
    }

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
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (tile.deferred) {
                                    Text(
                                        text = t("deferredBadge"),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = colors.soft,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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
    t: (String) -> String,
    onOpenReview: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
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
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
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
                .fillMaxSize()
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
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$reviewedTotal / $totalWords ${t("words").lowercase()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = BannerSubText
                )
            }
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
