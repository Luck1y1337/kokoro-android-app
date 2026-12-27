package com.example.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.domain.CompanionTrigger
import com.example.ui.components.ChibiMood
import com.example.ui.components.RewardToastOverlay
import com.example.ui.screens.ActivityScreen
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.DeferredFeatureScreen
import com.example.ui.screens.ExamScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LessonScreen
import com.example.ui.screens.ListeningScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.ReviewScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VocabularyScreen
import com.example.ui.screens.WritingScreen
import com.example.ui.theme.BannerSubText
import com.example.ui.theme.KokoroIcons
import com.example.ui.theme.KokoroMotion
import com.example.ui.theme.KokoroTheme
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.NightIndigo
import com.example.ui.theme.NotoSerifJpFamily

object KokoroRoutes {
    const val HOME = "home"
    const val COURSES = "courses"
    const val LESSON = "lesson"
    const val WORDS = "words"
    const val REVIEW = "review"
    const val PRACTICE = "practice"
    const val QUIZ = "quiz"
    const val EXAM = "exam"
    const val LISTEN = "listen"
    const val WRITING = "writing"
    const val SPEAK = "speak"
    const val TUTOR = "tutor"
    const val CLOUD = "cloud"
    const val PROGRESS = "progress"
    const val SEARCH = "search"
    const val SETTINGS = "settings"
}

private data class NavDestinationItem(
    val route: String,
    val labelKey: String,
    val icon: ImageVector,
    val deferred: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KokoroApp(
    viewModel: KokoroViewModel,
    navController: NavHostController = rememberNavController()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val examAttempt by viewModel.examAttempt.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: KokoroRoutes.HOME

    var showMoreSheet by remember { mutableStateOf(false) }

    // Refresh time-of-day atmosphere on resume and pause audio cleanly on background
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.refreshAtmosphere()
                Lifecycle.Event.ON_PAUSE -> viewModel.stopAudio()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun navigateTo(route: String) {
        if (currentRoute == route) return
        viewModel.stopAudio()
        navController.navigate(route) {
            if (route == KokoroRoutes.HOME) {
                popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
            }
            launchSingleTop = true
        }
    }

    val allDestinations = remember {
        listOf(
            NavDestinationItem(KokoroRoutes.HOME, "home", KokoroIcons.Home),
            NavDestinationItem(KokoroRoutes.COURSES, "courses", KokoroIcons.BookOpen),
            NavDestinationItem(KokoroRoutes.WORDS, "words", KokoroIcons.Book),
            NavDestinationItem(KokoroRoutes.REVIEW, "review", KokoroIcons.Layers),
            NavDestinationItem(KokoroRoutes.PRACTICE, "practice", KokoroIcons.Edit),
            NavDestinationItem(KokoroRoutes.QUIZ, "quiz", KokoroIcons.Checklist),
            NavDestinationItem(KokoroRoutes.EXAM, "exam", KokoroIcons.Assignment),
            NavDestinationItem(KokoroRoutes.LISTEN, "listen", KokoroIcons.Headphones),
            NavDestinationItem(KokoroRoutes.WRITING, "writing", KokoroIcons.Brush),
            NavDestinationItem(KokoroRoutes.SPEAK, "speak", KokoroIcons.Mic, deferred = true),
            NavDestinationItem(KokoroRoutes.TUTOR, "tutor", KokoroIcons.Forum, deferred = true),
            NavDestinationItem(KokoroRoutes.PROGRESS, "progress", KokoroIcons.BarChart),
            NavDestinationItem(KokoroRoutes.CLOUD, "cloud", KokoroIcons.CloudOff, deferred = true),
            NavDestinationItem(KokoroRoutes.SETTINGS, "settings", KokoroIcons.Settings)
        )
    }

    KokoroTheme(
        darkTheme = uiState.prefs.dark,
        accent = uiState.prefs.accent,
        reduceMotion = uiState.prefs.reduceMotion
    ) {
        val colors = KokoroThemeTokens.colors
        val isHome = currentRoute == KokoroRoutes.HOME

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isTablet = maxWidth >= 740.dp

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.paper)
            ) {
                if (isTablet) {
                    KokoroSidebar(
                        currentRoute = currentRoute,
                        destinations = allDestinations,
                        t = uiState::t,
                        onSelect = { navigateTo(it) }
                    )
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = colors.paper,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    topBar = {
                        KokoroTopBar(
                            isHome = isHome && !isTablet,
                            showBrand = !isTablet,
                            isDark = uiState.prefs.dark,
                            t = uiState::t,
                            onBrandClick = { navigateTo(KokoroRoutes.HOME) },
                            onSearchClick = { navigateTo(KokoroRoutes.SEARCH) },
                            onToggleTheme = { viewModel.toggleDark() },
                            onSettingsClick = { navigateTo(KokoroRoutes.SETTINGS) }
                        )
                    },
                    bottomBar = {
                        if (!isTablet) {
                            KokoroBottomBar(
                                currentRoute = currentRoute,
                                t = uiState::t,
                                onSelect = { navigateTo(it) },
                                onOpenMore = { showMoreSheet = true }
                            )
                        }
                    }
                ) { innerPadding ->
                    val enterAnim = if (uiState.prefs.reduceMotion) EnterTransition.None
                    else fadeIn(tween(KokoroMotion.QUICK_MS))
                    val exitAnim = if (uiState.prefs.reduceMotion) ExitTransition.None
                    else fadeOut(tween(120))

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = KokoroRoutes.HOME,
                            enterTransition = { enterAnim },
                            exitTransition = { exitAnim },
                            popEnterTransition = { enterAnim },
                            popExitTransition = { exitAnim },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            composable(KokoroRoutes.HOME) {
                                HomeScreen(
                                    uiState = uiState,
                                    onContinueLesson = { lesson, targetRoute ->
                                        viewModel.selectLesson(lesson.slug)
                                        viewModel.triggerCompanion(CompanionTrigger.LESSON_START, ChibiMood.HAPPY)
                                        navigateTo(targetRoute)
                                    },
                                    onOpenLesson = { lesson ->
                                        viewModel.selectLesson(lesson.slug)
                                        viewModel.triggerCompanion(CompanionTrigger.LESSON_START, ChibiMood.HAPPY)
                                        navigateTo(KokoroRoutes.LESSON)
                                    },
                                    onNavigateRoute = { navigateTo(it) },
                                    onSelectFriend = { viewModel.setFriend(it) },
                                    onSelectCharm = { viewModel.setCharm(it) },
                                    onTapCompanion = { viewModel.onCompanionTap() }
                                )
                            }
                            composable(KokoroRoutes.COURSES) {
                                CoursesScreen(
                                    uiState = uiState,
                                    onOpenLesson = { lesson ->
                                        viewModel.selectLesson(lesson.slug)
                                        viewModel.triggerCompanion(CompanionTrigger.LESSON_START, ChibiMood.HAPPY)
                                        navigateTo(KokoroRoutes.LESSON)
                                    }
                                )
                            }
                            composable(KokoroRoutes.LESSON) {
                                LessonScreen(
                                    uiState = uiState,
                                    audioState = audioState,
                                    onSelectLesson = { viewModel.selectLesson(it.slug) },
                                    onToggleBookmark = { viewModel.toggleBookmark(it) },
                                    onToggleFurigana = { viewModel.toggleFurigana() },
                                    onToggleRomaji = { viewModel.toggleRomaji() },
                                    onToggleKanaOnly = { viewModel.toggleKanaOnly() },
                                    onToggleAudio = { viewModel.toggleAudio(it) },
                                    onStartPractice = { navigateTo(KokoroRoutes.PRACTICE) },
                                    onNavigateRoute = { navigateTo(it) }
                                )
                            }
                            composable(KokoroRoutes.PRACTICE) {
                                ActivityScreen(
                                    isQuiz = false,
                                    uiState = uiState,
                                    onSelectLesson = { viewModel.selectLesson(it.slug) },
                                    onRecordAnswer = { lessonId, questionId, ok ->
                                        viewModel.recordAnswer(lessonId, questionId, ok)
                                    },
                                    onNavigateNextRoute = { navigateTo(it) }
                                )
                            }
                            composable(KokoroRoutes.QUIZ) {
                                ActivityScreen(
                                    isQuiz = true,
                                    uiState = uiState,
                                    onSelectLesson = { viewModel.selectLesson(it.slug) },
                                    onRecordAnswer = { lessonId, questionId, ok ->
                                        viewModel.recordAnswer(lessonId, questionId, ok)
                                    },
                                    onNavigateNextRoute = { navigateTo(it) }
                                )
                            }
                            composable(KokoroRoutes.REVIEW) {
                                ReviewScreen(
                                    uiState = uiState,
                                    onSelectLesson = { viewModel.selectLesson(it.slug) },
                                    onSetReverse = { viewModel.setReviewReverse(it) },
                                    onSetMode = { viewModel.setReviewMode(it) },
                                    onCommitReview = { wordId, score -> viewModel.commitReview(wordId, score) },
                                    onNavigateHome = { navigateTo(KokoroRoutes.HOME) }
                                )
                            }
                            composable(KokoroRoutes.WORDS) {
                                VocabularyScreen(
                                    uiState = uiState,
                                    onToggleBookmark = { viewModel.toggleBookmark(it) },
                                    onOpenReview = { navigateTo(KokoroRoutes.REVIEW) }
                                )
                            }
                            composable(KokoroRoutes.SEARCH) {
                                SearchScreen(
                                    uiState = uiState,
                                    onOpenLesson = { lesson ->
                                        viewModel.selectLesson(lesson.slug)
                                        navigateTo(KokoroRoutes.LESSON)
                                    }
                                )
                            }
                            composable(KokoroRoutes.EXAM) {
                                ExamScreen(
                                    uiState = uiState,
                                    attempt = examAttempt,
                                    audioState = audioState,
                                    onStart = { viewModel.startExam() },
                                    onAnswer = { qIdx, cIdx -> viewModel.answerExamQuestion(qIdx, cIdx) },
                                    onNavigateIndex = { viewModel.setExamIndex(it) },
                                    onSubmit = { viewModel.submitExam() },
                                    onToggleAudio = { viewModel.toggleAudio(it) },
                                    onReplayAudio = { viewModel.replayAudio(it) },
                                    onSetAudioSpeed = { viewModel.setAudioSpeed(it) }
                                )
                            }
                            composable(KokoroRoutes.WRITING) {
                                WritingScreen(
                                    uiState = uiState,
                                    onCompleteKana = { viewModel.recordWritingKana(it) }
                                )
                            }
                            composable(KokoroRoutes.LISTEN) {
                                ListeningScreen(
                                    uiState = uiState,
                                    audioState = audioState,
                                    onToggleAudio = { viewModel.toggleAudio(it) },
                                    onReplayAudio = { viewModel.replayAudio(it) },
                                    onSetAudioSpeed = { viewModel.setAudioSpeed(it) }
                                )
                            }
                            composable(KokoroRoutes.SPEAK) {
                                DeferredFeatureScreen(
                                    routeKey = "speak",
                                    uiState = uiState,
                                    onBackToLessons = { navigateTo(KokoroRoutes.COURSES) }
                                )
                            }
                            composable(KokoroRoutes.TUTOR) {
                                DeferredFeatureScreen(
                                    routeKey = "tutor",
                                    uiState = uiState,
                                    onBackToLessons = { navigateTo(KokoroRoutes.COURSES) }
                                )
                            }
                            composable(KokoroRoutes.CLOUD) {
                                DeferredFeatureScreen(
                                    routeKey = "cloud",
                                    uiState = uiState,
                                    onBackToLessons = { navigateTo(KokoroRoutes.COURSES) }
                                )
                            }
                            composable(KokoroRoutes.PROGRESS) {
                                ProgressScreen(
                                    uiState = uiState,
                                    onOpenLesson = { lesson ->
                                        viewModel.selectLesson(lesson.slug)
                                        navigateTo(KokoroRoutes.LESSON)
                                    },
                                    onSelectCharm = { viewModel.setCharm(it) }
                                )
                            }
                            composable(KokoroRoutes.SETTINGS) {
                                SettingsScreen(
                                    uiState = uiState,
                                    onSetLocale = { viewModel.setLocale(it) },
                                    onToggleDark = { viewModel.toggleDark() },
                                    onSetAccent = { viewModel.setAccent(it) },
                                    onSelectFriend = { viewModel.setFriend(it) },
                                    onToggleFurigana = { viewModel.toggleFurigana() },
                                    onToggleRomaji = { viewModel.toggleRomaji() },
                                    onToggleKanaOnly = { viewModel.toggleKanaOnly() },
                                    onToggleReduceMotion = { viewModel.toggleReduceMotion() },
                                    onSetDailyTarget = { viewModel.setDailyTarget(it) },
                                    onSetDailyNewLimit = { viewModel.setDailyNewLimit(it) },
                                    onSetDailyReviewLimit = { viewModel.setDailyReviewLimit(it) },
                                    onResetProgress = { viewModel.resetAllProgress() }
                                )
                            }
                        }

                        // Floating XP / Achievement unlocked pill toast
                        RewardToastOverlay(
                            xpGained = uiState.companionState.rewardXpBanner,
                            achievement = uiState.companionState.rewardAchievement,
                            t = uiState::t,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 10.dp)
                        )
                    }
                }
            }

            if (showMoreSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showMoreSheet = false },
                    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                    containerColor = colors.card,
                    contentColor = colors.ink,
                    shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = uiState.t("more"),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.ink,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                        allDestinations.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { dest ->
                                    val selected = currentRoute == dest.route ||
                                        (currentRoute == KokoroRoutes.LESSON && dest.route == KokoroRoutes.COURSES)
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) colors.tint else colors.paperSubtle,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) colors.accent else colors.line
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 50.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .testTag("more_item_${dest.route}")
                                            .clickable {
                                                showMoreSheet = false
                                                navigateTo(dest.route)
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = dest.icon,
                                                contentDescription = null,
                                                tint = if (selected) colors.accent else colors.ink,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = uiState.t(dest.labelKey),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (selected) colors.accent else colors.ink,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (dest.deferred) {
                                                    Text(
                                                        text = uiState.t("deferredBadge"),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = colors.soft
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun KokoroTopBar(
    isHome: Boolean,
    showBrand: Boolean,
    isDark: Boolean,
    t: (String) -> String,
    onBrandClick: () -> Unit,
    onSearchClick: () -> Unit,
    onToggleTheme: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val barBg = if (isHome) NightIndigo else colors.paper
    val contentTint = if (isHome) Color(0xFFFFF5E8) else colors.ink
    val demoTint = if (isHome) BannerSubText else colors.soft

    Surface(
        color = barBg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBrand) {
                Row(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .testTag("top_bar_brand")
                        .clickable(onClick = onBrandClick)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.art_logo),
                        contentDescription = "KOKORO",
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Text(
                        text = "KOKORO",
                        fontFamily = NotoSerifJpFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        letterSpacing = (-0.5).sp,
                        color = contentTint
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = t("demo"),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 13.sp
                ),
                color = demoTint,
                textAlign = TextAlign.Center,
                maxLines = 2,
                modifier = Modifier.padding(end = 4.dp)
            )

            IconButton(
                onClick = onSearchClick,
                modifier = Modifier.testTag("top_bar_search")
            ) {
                Icon(
                    imageVector = KokoroIcons.Search,
                    contentDescription = t("search"),
                    tint = contentTint
                )
            }
            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier.testTag("top_bar_theme_toggle")
            ) {
                Icon(
                    imageVector = if (isDark) KokoroIcons.LightMode else KokoroIcons.DarkMode,
                    contentDescription = t(if (isDark) "light" else "dark"),
                    tint = contentTint
                )
            }
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier.testTag("top_bar_settings")
            ) {
                Icon(
                    imageVector = KokoroIcons.Settings,
                    contentDescription = t("settings"),
                    tint = contentTint
                )
            }
        }
    }
}

@Composable
private fun KokoroBottomBar(
    currentRoute: String,
    t: (String) -> String,
    onSelect: (String) -> Unit,
    onOpenMore: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val items = listOf(
        Triple(KokoroRoutes.HOME, "home", KokoroIcons.Home),
        Triple(KokoroRoutes.COURSES, "courses", KokoroIcons.BookOpen),
        Triple(KokoroRoutes.REVIEW, "review", KokoroIcons.Layers),
        Triple(KokoroRoutes.PRACTICE, "practice", KokoroIcons.Edit)
    )
    val activeSlot = when (currentRoute) {
        KokoroRoutes.HOME -> 0
        KokoroRoutes.COURSES, KokoroRoutes.LESSON -> 1
        KokoroRoutes.REVIEW -> 2
        KokoroRoutes.PRACTICE, KokoroRoutes.QUIZ -> 3
        else -> 4
    }

    Surface(
        color = colors.card,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        border = BorderStroke(1.dp, colors.line),
        shadowElevation = if (colors.isDark) 0.dp else 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            items.forEachIndexed { idx, (route, labelKey, icon) ->
                BottomNavItem(
                    label = t(labelKey),
                    icon = icon,
                    selected = activeSlot == idx,
                    testTag = "bottom_nav_$route",
                    onClick = { onSelect(route) },
                    modifier = Modifier.weight(1f)
                )
            }
            BottomNavItem(
                label = t("more"),
                icon = KokoroIcons.Menu,
                selected = activeSlot == 4,
                testTag = "bottom_nav_more",
                onClick = onOpenMore,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    val haptic = LocalHapticFeedback.current
    val pillBg by animateColorAsState(
        targetValue = if (selected) colors.tint else Color.Transparent,
        animationSpec = tween(if (KokoroThemeTokens.reduceMotion) 0 else KokoroMotion.QUICK_MS),
        label = "nav_pill"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) colors.accent else colors.ink,
        animationSpec = tween(if (KokoroThemeTokens.reduceMotion) 0 else KokoroMotion.QUICK_MS),
        label = "nav_tint"
    )

    Column(
        modifier = modifier
            .heightIn(min = 60.dp)
            .clip(RoundedCornerShape(14.dp))
            .testTag(testTag)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .width(34.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (selected) colors.accent else Color.Transparent)
        )
        Box(
            modifier = Modifier
                .width(50.dp)
                .height(30.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(pillBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                fontSize = 11.sp
            ),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun KokoroSidebar(
    currentRoute: String,
    destinations: List<NavDestinationItem>,
    t: (String) -> String,
    onSelect: (String) -> Unit
) {
    val colors = KokoroThemeTokens.colors
    Box(
        modifier = Modifier
            .width(236.dp)
            .fillMaxHeight()
            .background(NightIndigo)
    ) {
        Image(
            painter = painterResource(id = R.drawable.art_gate),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter,
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .align(Alignment.BottomCenter)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        0.0f to NightIndigo,
                        0.5f to NightIndigo.copy(alpha = 0.72f),
                        1.0f to NightIndigo.copy(alpha = 0.25f)
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 18.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .clickable { onSelect(KokoroRoutes.HOME) }
            ) {
                Image(
                    painter = painterResource(id = R.drawable.art_logo),
                    contentDescription = "KOKORO",
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Column {
                    Text(
                        text = "KOKORO",
                        fontFamily = NotoSerifJpFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = Color.White
                    )
                    Text(
                        text = "こころ",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 3.sp),
                        color = BannerSubText
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            destinations.forEach { dest ->
                val selected = currentRoute == dest.route ||
                    (currentRoute == KokoroRoutes.LESSON && dest.route == KokoroRoutes.COURSES)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) colors.action else Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable { onSelect(dest.route) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = dest.icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = t(dest.labelKey),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
