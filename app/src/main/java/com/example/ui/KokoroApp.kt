package com.example.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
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
    val examAttempt by viewModel.examAttempt.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: KokoroRoutes.HOME

    var showMoreSheet by remember { mutableStateOf(false) }

    fun navigateTo(route: String) {
        if (currentRoute == route) return
        navController.navigate(route) {
            if (route == KokoroRoutes.HOME) {
                popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
            }
            launchSingleTop = true
        }
    }

    val allDestinations = remember {
        listOf(
            NavDestinationItem(KokoroRoutes.HOME, "home", Icons.Default.Home),
            NavDestinationItem(KokoroRoutes.COURSES, "courses", Icons.AutoMirrored.Filled.MenuBook),
            NavDestinationItem(KokoroRoutes.WORDS, "words", Icons.Default.Book),
            NavDestinationItem(KokoroRoutes.REVIEW, "review", Icons.Default.Layers),
            NavDestinationItem(KokoroRoutes.PRACTICE, "practice", Icons.Default.Edit),
            NavDestinationItem(KokoroRoutes.QUIZ, "quiz", Icons.Default.Checklist),
            NavDestinationItem(KokoroRoutes.EXAM, "exam", Icons.Default.Assignment),
            NavDestinationItem(KokoroRoutes.LISTEN, "listen", Icons.Default.Headphones),
            NavDestinationItem(KokoroRoutes.WRITING, "writing", Icons.Default.Brush),
            NavDestinationItem(KokoroRoutes.SPEAK, "speak", Icons.Default.Mic, deferred = true),
            NavDestinationItem(KokoroRoutes.TUTOR, "tutor", Icons.Default.Forum, deferred = true),
            NavDestinationItem(KokoroRoutes.PROGRESS, "progress", Icons.Default.BarChart),
            NavDestinationItem(KokoroRoutes.CLOUD, "cloud", Icons.Default.CloudOff, deferred = true),
            NavDestinationItem(KokoroRoutes.SETTINGS, "settings", Icons.Default.Settings)
        )
    }

    KokoroTheme(
        darkTheme = uiState.prefs.dark,
        accent = uiState.prefs.accent
    ) {
        val colors = KokoroThemeTokens.colors
        val isHome = currentRoute == KokoroRoutes.HOME

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isTablet = maxWidth >= 740.dp

            Row(modifier = Modifier.fillMaxSize().background(colors.paper)) {
                // Adaptive Sidebar on Tablets / Expanded screens (matching KOKORO desktop/tablet indigo sidebar)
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
                    val enterAnim = if (uiState.prefs.reduceMotion) EnterTransition.None else fadeIn(tween(180))
                    val exitAnim = if (uiState.prefs.reduceMotion) ExitTransition.None else fadeOut(tween(140))

                    NavHost(
                        navController = navController,
                        startDestination = KokoroRoutes.HOME,
                        enterTransition = { enterAnim },
                        exitTransition = { exitAnim },
                        popEnterTransition = { enterAnim },
                        popExitTransition = { exitAnim },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        composable(KokoroRoutes.HOME) {
                            HomeScreen(
                                uiState = uiState,
                                onContinueLesson = { lesson, targetRoute ->
                                    viewModel.selectLesson(lesson.slug)
                                    navigateTo(targetRoute)
                                },
                                onOpenLesson = { lesson ->
                                    viewModel.selectLesson(lesson.slug)
                                    navigateTo(KokoroRoutes.LESSON)
                                },
                                onNavigateRoute = { navigateTo(it) },
                                onSelectFriend = { viewModel.setFriend(it) },
                                onSelectCharm = { viewModel.setCharm(it) }
                            )
                        }
                        composable(KokoroRoutes.COURSES) {
                            CoursesScreen(
                                uiState = uiState,
                                onOpenLesson = { lesson ->
                                    viewModel.selectLesson(lesson.slug)
                                    navigateTo(KokoroRoutes.LESSON)
                                }
                            )
                        }
                        composable(KokoroRoutes.LESSON) {
                            LessonScreen(
                                uiState = uiState,
                                onSelectLesson = { viewModel.selectLesson(it.slug) },
                                onToggleBookmark = { viewModel.toggleBookmark(it) },
                                onToggleFurigana = { viewModel.toggleFurigana() },
                                onToggleRomaji = { viewModel.toggleRomaji() },
                                onToggleKanaOnly = { viewModel.toggleKanaOnly() },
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
                                onStart = { viewModel.startExam() },
                                onAnswer = { qIdx, cIdx -> viewModel.answerExamQuestion(qIdx, cIdx) },
                                onNavigateIndex = { viewModel.setExamIndex(it) },
                                onSubmit = { viewModel.submitExam() }
                            )
                        }
                        composable(KokoroRoutes.WRITING) {
                            WritingScreen(uiState = uiState)
                        }
                        composable(KokoroRoutes.LISTEN) {
                            ListeningScreen(uiState = uiState)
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
                }
            }

            // "More" Modal Bottom Sheet (matches Shell.tsx dialog on mobile)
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
                                        color = if (selected) colors.tint else colors.paper,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) colors.accent else colors.line
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 50.dp)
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
                    imageVector = Icons.Default.Search,
                    contentDescription = t("search"),
                    tint = contentTint
                )
            }
            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier.testTag("top_bar_theme_toggle")
            ) {
                Icon(
                    imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = t(if (isDark) "light" else "dark"),
                    tint = contentTint
                )
            }
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier.testTag("top_bar_settings")
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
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
        Triple(KokoroRoutes.HOME, "home", Icons.Default.Home),
        Triple(KokoroRoutes.COURSES, "courses", Icons.AutoMirrored.Filled.MenuBook),
        Triple(KokoroRoutes.REVIEW, "review", Icons.Default.Layers),
        Triple(KokoroRoutes.PRACTICE, "practice", Icons.Default.Edit)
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
        shadowElevation = 8.dp,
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
                icon = Icons.Default.Menu,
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
    Column(
        modifier = modifier
            .heightIn(min = 60.dp)
            .clip(RoundedCornerShape(14.dp))
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        // Top crimson active bar matching KOKORO-REF-Home/Course/Practice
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
                .background(if (selected) colors.tint else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) colors.accent else colors.ink,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                fontSize = 11.sp
            ),
            color = if (selected) colors.accent else colors.ink,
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
