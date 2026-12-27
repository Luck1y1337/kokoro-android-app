package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.CompanionCharm
import com.example.data.CompanionChoice
import com.example.data.Lesson
import com.example.domain.ProgressCalculator
import com.example.domain.SrsScheduler
import com.example.ui.KokoroUiState
import com.example.ui.components.CharmPinBadge
import com.example.ui.components.CompanionRewardsCard
import com.example.ui.components.CompanionSwitcherCard
import com.example.ui.components.KokoroPanel
import com.example.ui.components.KokoroPrimaryButton
import com.example.ui.components.ProgressSummaryCard
import com.example.ui.components.companionDrawableRes
import com.example.ui.theme.BlossomPink
import com.example.ui.theme.GoalCheckGreen
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.NightIndigo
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
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    val currentLesson = uiState.currentLesson
    val currentStats = uiState.statsFor(currentLesson)
    val nextUndone = uiState.lessons.firstOrNull { !uiState.statsFor(it).done }
    val dueCount = remember(
        currentLesson.id,
        uiState.srsCardsByKey,
        uiState.reviewEvents,
        uiState.prefs.reviewReverse,
        uiState.prefs.dailyNewLimit,
        uiState.prefs.dailyReviewLimit
    ) {
        SrsScheduler.dueQueue(
            words = currentLesson.vocabulary,
            cardsByKey = uiState.srsCardsByKey,
            events = uiState.reviewEvents,
            prefs = uiState.prefs,
            nowMs = System.currentTimeMillis()
        ).size
    }

    val (dailyGoalFlags, reviewedTodayCount) = remember(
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

    var goalsExpanded by rememberSaveable { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
    ) {
        val isWide = maxWidth >= 680.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Illustrated nighttime torii hero + overlapping cream continue card (matches KOKORO-REF-Home.png)
            Box(modifier = Modifier.fillMaxWidth()) {
                // Hero Scenery Band
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isWide) 276.dp else 258.dp)
                        .background(NightIndigo)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.art_gate),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Top indigo blend into dark header + left readable gradient
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to NightIndigo,
                                    0.28f to Color.Transparent,
                                    1.0f to Color(0x44121827)
                                )
                            )
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0.0f to Color(0xBD172235),
                                    0.65f to Color(0x30172235),
                                    1.0f to Color.Transparent
                                )
                            )
                    )

                    if (!uiState.prefs.reduceMotion) {
                        FallingPetalsLayer(modifier = Modifier.fillMaxSize())
                    }

                    // Selected Mascot over the torii scenery (right side, exact aspect & alpha)
                    if (uiState.prefs.friend != CompanionChoice.HIDE) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .fillMaxHeight(0.97f)
                                .fillMaxWidth(if (isWide) 0.42f else 0.56f)
                        ) {
                            Image(
                                painter = painterResource(id = companionDrawableRes(uiState.prefs.friend)),
                                contentDescription = uiState.t(uiState.prefs.friend.key),
                                contentScale = ContentScale.Fit,
                                alignment = Alignment.BottomEnd,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 6.dp)
                            )
                            if (uiState.prefs.charm != CompanionCharm.PLAIN) {
                                CharmPinBadge(
                                    symbol = uiState.prefs.charm.symbol,
                                    badgeSize = 26.dp,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(end = 26.dp, bottom = 52.dp)
                                )
                            }
                        }
                    }

                    // Greeting copy (left side)
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .fillMaxWidth(if (uiState.prefs.friend == CompanionChoice.HIDE) 0.9f else 0.54f)
                            .padding(start = 20.dp, top = 28.dp, end = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (uiState.hasAnyProgress) "おかえり！" else "ようこそ！",
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFamily = NotoSerifJpFamily,
                                fontSize = if (isWide) 40.sp else 32.sp,
                                lineHeight = if (isWide) 46.sp else 38.sp,
                                color = Color(0xFFFFF9EE),
                                shadow = Shadow(
                                    color = Color(0xCC10182D),
                                    offset = Offset(0f, 3f),
                                    blurRadius = 12f
                                )
                            ),
                            modifier = Modifier.testTag("home_greeting_jp")
                        )
                        Text(
                            text = uiState.t(if (uiState.hasAnyProgress) "back" else "welcome"),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = if (isWide) 18.sp else 15.sp,
                                lineHeight = 22.sp,
                                color = WarmCreamText,
                                fontWeight = FontWeight.Bold,
                                shadow = Shadow(
                                    color = Color(0xE0081326),
                                    offset = Offset(0f, 2f),
                                    blurRadius = 10f
                                )
                            )
                        )
                    }
                }

                // Overlapping Cream Continue Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = if (isWide) 232.dp else 214.dp)
                        .padding(horizontal = 18.dp)
                        .zIndex(2f),
                    contentAlignment = Alignment.Center
                ) {
                    ContinueLessonCard(
                        uiState = uiState,
                        lesson = currentLesson,
                        statsPercent = currentStats.percent,
                        isDone = currentStats.done,
                        hasStarted = currentStats.count > 0,
                        exercisesDone = currentStats.exercisesDone,
                        nextUndone = nextUndone,
                        onAction = onContinueLesson,
                        modifier = Modifier.widthIn(max = 820.dp)
                    )
                }
            }

            // Main Dashboard Body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Expandable Daily Goals Row
                DailyGoalsSection(
                    t = uiState::t,
                    goals = dailyGoalFlags,
                    reviewedToday = reviewedTodayCount,
                    dailyTarget = uiState.prefs.dailyTarget,
                    expanded = goalsExpanded,
                    onToggle = { goalsExpanded = !goalsExpanded }
                )

                HorizontalDivider(color = colors.line)

                // Quick Practice 2-Column Grid (matching KOKORO-REF-Home.png)
                Text(
                    text = uiState.t("quick"),
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 21.sp),
                    color = colors.ink
                )

                QuickPracticeGrid(
                    t = uiState::t,
                    isWide = isWide,
                    onNavigate = onNavigateRoute
                )

                // Review Due Card with decorative Fuji flashcard stack
                ReviewDueCard(
                    t = uiState::t,
                    dueCount = dueCount,
                    onStartReview = { onNavigateRoute("review") }
                )

                // Progress + Companion Summary
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ProgressSummaryCard(
                            uiState = uiState,
                            onOpenLesson = onOpenLesson,
                            modifier = Modifier.weight(1f)
                        )
                        CompanionSwitcherCard(
                            prefs = uiState.prefs,
                            t = uiState::t,
                            onSelectFriend = onSelectFriend,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    ProgressSummaryCard(
                        uiState = uiState,
                        onOpenLesson = onOpenLesson
                    )
                    CompanionSwitcherCard(
                        prefs = uiState.prefs,
                        t = uiState::t,
                        onSelectFriend = onSelectFriend
                    )
                }

                CompanionRewardsCard(
                    uiState = uiState,
                    onSelectCharm = onSelectCharm
                )

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ContinueLessonCard(
    uiState: KokoroUiState,
    lesson: Lesson,
    statsPercent: Int,
    isDone: Boolean,
    hasStarted: Boolean,
    exercisesDone: Boolean,
    nextUndone: Lesson?,
    onAction: (Lesson, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    val targetLesson = if (isDone && nextUndone != null) nextUndone else lesson
    val targetRoute = when {
        isDone && nextUndone != null -> "lesson"
        !hasStarted || isDone -> "lesson"
        exercisesDone -> "quiz"
        else -> "practice"
    }
    val ctaKey = when {
        isDone && nextUndone != null -> "newLesson"
        isDone -> "repeat"
        hasStarted -> "resume"
        else -> "start"
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = colors.card,
        border = BorderStroke(1.dp, colors.line),
        shadowElevation = if (colors.isDark) 2.dp else 8.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "${uiState.t("course")} · N5 / ${uiState.t("lesson")} ${lesson.order}",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = colors.accent
            )
            Text(
                text = lesson.title.forLocale(uiState.prefs.locale),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 26.sp,
                    lineHeight = 31.sp
                ),
                color = colors.ink
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LinearProgressIndicator(
                    progress = { (statsPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .weight(1f)
                        .height(9.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    color = colors.accent,
                    trackColor = colors.line,
                    strokeCap = StrokeCap.Round
                )
                Text(
                    text = "$statsPercent%",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.soft
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            KokoroPrimaryButton(
                text = uiState.t(ctaKey),
                onClick = { onAction(targetLesson, targetRoute) },
                testTag = "home_continue_cta",
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
        }
    }
}

@Composable
private fun DailyGoalsSection(
    t: (String) -> String,
    goals: List<Boolean>,
    reviewedToday: Int,
    dailyTarget: Int,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val completedCount = goals.count { it }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "goalChevron"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .clip(RoundedCornerShape(14.dp))
                .testTag("daily_goals_toggle")
                .clickable(onClick = onToggle)
                .padding(horizontal = 4.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = t("goals"),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = colors.ink,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.tint
            ) {
                Text(
                    text = "$completedCount / ${goals.size}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = colors.accent,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = colors.ink,
                modifier = Modifier
                    .size(24.dp)
                    .rotate(chevronRotation)
            )
        }

        AnimatedVisibility(visible = expanded) {
            KokoroPanel(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                modifier = Modifier.padding(top = 6.dp)
            ) {
                Column {
                    listOf("goal1", "goal2", "goal3", "goal4").forEachIndexed { idx, key ->
                        if (idx > 0) HorizontalDivider(color = colors.line)
                        val checked = goals.getOrElse(idx) { false }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (checked) GoalCheckGreen else Color.Transparent)
                                    .border(
                                        2.dp,
                                        if (checked) GoalCheckGreen else colors.soft.copy(alpha = 0.6f),
                                        RoundedCornerShape(6.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (checked) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (idx == 2) "${t(key)} $reviewedToday/$dailyTarget" else t(key),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.ink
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
    val pastelRow: Boolean,
    val colorSlot: Int,
    val deferred: Boolean = false
)

@Composable
private fun QuickPracticeGrid(
    t: (String) -> String,
    isWide: Boolean,
    onNavigate: (String) -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val tiles = listOf(
        QuickTileSpec("listen", "listen", Icons.Default.Headphones, true, 0),
        QuickTileSpec("speak", "speak", Icons.Default.Mic, true, 1, deferred = true),
        QuickTileSpec("writing", "writing", Icons.Default.Brush, true, 2),
        QuickTileSpec("tutor", "tutor", Icons.Default.Forum, true, 3, deferred = true),
        QuickTileSpec("words", "words", Icons.Default.Book, false, 0),
        QuickTileSpec("lesson", "grammar", Icons.AutoMirrored.Filled.MenuBook, false, 1),
        QuickTileSpec("practice", "practice", Icons.Default.Edit, false, 2),
        QuickTileSpec("quiz", "quiz", Icons.Default.Checklist, false, 3)
    )

    val columns = if (isWide) 4 else 2
    val rows = tiles.chunked(columns)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { rowTiles ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowTiles.forEach { spec ->
                    val (bgColor, iconBg, iconTint) = tilePalette(
                        slot = spec.colorSlot,
                        pastel = spec.pastelRow,
                        isDark = colors.isDark,
                        defaultCard = colors.card
                    )
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = if (spec.pastelRow) 66.dp else 58.dp)
                            .testTag("quick_tile_${spec.route}")
                            .clickable { onNavigate(spec.route) },
                        shape = RoundedCornerShape(18.dp),
                        color = bgColor,
                        border = BorderStroke(1.dp, colors.line)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(iconBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = spec.icon,
                                    contentDescription = null,
                                    tint = iconTint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = t(spec.labelKey),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    ),
                                    color = colors.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (spec.deferred) {
                                    Text(
                                        text = t("deferredBadge"),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = colors.soft,
                                        maxLines = 1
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

private fun tilePalette(
    slot: Int,
    pastel: Boolean,
    isDark: Boolean,
    defaultCard: Color
): Triple<Color, Color, Color> = when (slot) {
    0 -> if (isDark) Triple(
        if (pastel) TileCoralBgDark else defaultCard,
        TileCoralIconBgDark,
        TileCoralIconDark
    ) else Triple(
        if (pastel) TileCoralBgLight else defaultCard,
        TileCoralIconBgLight,
        TileCoralIconLight
    )
    1 -> if (isDark) Triple(
        if (pastel) TileMintBgDark else defaultCard,
        TileMintIconBgDark,
        TileMintIconDark
    ) else Triple(
        if (pastel) TileMintBgLight else defaultCard,
        TileMintIconBgLight,
        TileMintIconLight
    )
    2 -> if (isDark) Triple(
        if (pastel) TileAmberBgDark else defaultCard,
        TileAmberIconBgDark,
        TileAmberIconDark
    ) else Triple(
        if (pastel) TileAmberBgLight else defaultCard,
        TileAmberIconBgLight,
        TileAmberIconLight
    )
    else -> if (isDark) Triple(
        if (pastel) TileLavenderBgDark else defaultCard,
        TileLavenderIconBgDark,
        TileLavenderIconDark
    ) else Triple(
        if (pastel) TileLavenderBgLight else defaultCard,
        TileLavenderIconBgLight,
        TileLavenderIconLight
    )
}

@Composable
private fun ReviewDueCard(
    t: (String) -> String,
    dueCount: Int,
    onStartReview: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    KokoroPanel {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Layers,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = t("review"),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.ink
                    )
                }
                Text(
                    text = "${t("due")} · $dueCount",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.soft
                )
                KokoroPrimaryButton(
                    text = t("reviewStart"),
                    onClick = onStartReview,
                    testTag = "home_review_cta",
                    modifier = Modifier.widthIn(max = 220.dp)
                )
            }

            // Decorative Japanese flashcard stack motif using original KOKORO-ART-Fuji.png
            Box(
                modifier = Modifier
                    .size(width = 70.dp, height = 88.dp)
                    .padding(end = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 58.dp, height = 74.dp)
                        .offset(x = (-6).dp, y = 5.dp)
                        .rotate(6f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF9E2C9))
                        .border(1.dp, Color(0xFFCCA285), RoundedCornerShape(10.dp))
                )
                Box(
                    modifier = Modifier
                        .size(width = 58.dp, height = 74.dp)
                        .rotate(12f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFFFF2E0))
                        .border(1.dp, Color(0xFFD2B8A3), RoundedCornerShape(10.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.art_fuji),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.BottomEnd,
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.55f)
                            .align(Alignment.BottomCenter)
                    )
                    Text(
                        text = "あ",
                        fontFamily = NotoSerifJpFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = Color(0xFF341917),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FallingPetalsLayer(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "petals")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "petalProgress"
    )
    val seeds = remember {
        listOf(
            0.12f to 0.0f,
            0.28f to 0.25f,
            0.46f to 0.55f,
            0.62f to 0.78f,
            0.76f to 0.14f,
            0.88f to 0.42f
        )
    }

    Canvas(modifier = modifier) {
        seeds.forEach { (xFraction, phase) ->
            val t = (progress + phase) % 1f
            val x = size.width * xFraction - 28f * kotlin.math.sin(t * Math.PI * 2).toFloat()
            val y = -16f + (size.height + 32f) * t
            val alpha = when {
                t < 0.15f -> (t / 0.15f) * 0.72f
                t > 0.75f -> ((1f - t) / 0.25f) * 0.72f
                else -> 0.72f
            }
            rotate(degrees = t * 320f, pivot = Offset(x, y)) {
                drawOval(
                    color = BlossomPink.copy(alpha = alpha),
                    topLeft = Offset(x - 4.dp.toPx(), y - 6.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(8.dp.toPx(), 12.dp.toPx())
                )
            }
        }
    }
}
