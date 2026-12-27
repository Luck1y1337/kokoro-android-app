package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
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
import com.example.domain.CompanionTrigger
import com.example.ui.components.ChibiMood
import com.example.ui.components.RewardToastOverlay
import com.example.ui.navigation.KokoroBottomBar
import com.example.ui.navigation.KokoroMoreSheet
import com.example.ui.navigation.KokoroSidebar
import com.example.ui.navigation.KokoroTopBar
import com.example.ui.navigation.NavDestinationItem
import com.example.ui.screens.ActivityScreen
import com.example.ui.screens.CollectionsScreen
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.DeferredFeatureScreen
import com.example.ui.screens.ExamScreen
import com.example.ui.screens.GrammarStudioScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LessonScreen
import com.example.ui.screens.ListeningScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.ReviewScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudyPlanScreen
import com.example.ui.screens.VocabularyScreen
import com.example.ui.screens.WritingScreen
import com.example.ui.theme.KokoroIcons
import com.example.ui.theme.KokoroMotionEngine
import com.example.ui.theme.KokoroTheme
import com.example.ui.theme.KokoroThemeTokens

object KokoroRoutes {
    const val HOME = "home"
    const val COURSES = "courses"
    const val LESSON = "lesson"
    const val WORDS = "words"
    const val GRAMMAR = "grammar"
    const val REVIEW = "review"
    const val PRACTICE = "practice"
    const val QUIZ = "quiz"
    const val EXAM = "exam"
    const val LISTEN = "listen"
    const val WRITING = "writing"
    const val STUDY_PLAN = "study_plan"
    const val COLLECTIONS = "collections"
    const val SPEAK = "speak"
    const val TUTOR = "tutor"
    const val CLOUD = "cloud"
    const val PROGRESS = "progress"
    const val SEARCH = "search"
    const val SETTINGS = "settings"
}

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
    val appContext = LocalContext.current.applicationContext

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
            NavDestinationItem(KokoroRoutes.STUDY_PLAN, "studyPlan", KokoroIcons.Target),
            NavDestinationItem(KokoroRoutes.GRAMMAR, "grammarStudio", KokoroIcons.Book),
            NavDestinationItem(KokoroRoutes.WORDS, "words", KokoroIcons.Translate),
            NavDestinationItem(KokoroRoutes.REVIEW, "review", KokoroIcons.Layers),
            NavDestinationItem(KokoroRoutes.PRACTICE, "practice", KokoroIcons.Edit),
            NavDestinationItem(KokoroRoutes.QUIZ, "quiz", KokoroIcons.Checklist),
            NavDestinationItem(KokoroRoutes.EXAM, "jlptCenter", KokoroIcons.Assignment),
            NavDestinationItem(KokoroRoutes.LISTEN, "listen", KokoroIcons.Headphones),
            NavDestinationItem(KokoroRoutes.WRITING, "writing", KokoroIcons.Brush),
            NavDestinationItem(KokoroRoutes.COLLECTIONS, "collections", KokoroIcons.Folder),
            NavDestinationItem(KokoroRoutes.PROGRESS, "progress", KokoroIcons.BarChart),
            NavDestinationItem(KokoroRoutes.SETTINGS, "settings", KokoroIcons.Settings),
            NavDestinationItem(KokoroRoutes.SPEAK, "speak", KokoroIcons.Mic, deferred = true),
            NavDestinationItem(KokoroRoutes.TUTOR, "tutor", KokoroIcons.Forum, deferred = true),
            NavDestinationItem(KokoroRoutes.CLOUD, "cloud", KokoroIcons.CloudOff, deferred = true)
        )
    }

    KokoroTheme(
        darkTheme = uiState.prefs.dark,
        accent = uiState.prefs.accent,
        reduceMotion = uiState.prefs.reduceMotion
    ) {
        val colors = KokoroThemeTokens.colors
        val effectiveReduceMotion = KokoroThemeTokens.reduceMotion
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
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = KokoroRoutes.HOME,
                            enterTransition = { KokoroMotionEngine.enterTransition(this, effectiveReduceMotion) },
                            exitTransition = { KokoroMotionEngine.exitTransition(this, effectiveReduceMotion) },
                            popEnterTransition = { KokoroMotionEngine.popEnterTransition(effectiveReduceMotion) },
                            popExitTransition = { KokoroMotionEngine.popExitTransition(effectiveReduceMotion) },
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
                                    onSaveNote = { key, note -> viewModel.saveUserNote(key, note) },
                                    onStartPractice = { navigateTo(KokoroRoutes.PRACTICE) },
                                    onNavigateRoute = { navigateTo(it) }
                                )
                            }
                            composable(KokoroRoutes.GRAMMAR) {
                                GrammarStudioScreen(
                                    uiState = uiState,
                                    onToggleFavorite = { viewModel.toggleGrammarFavorite(it) },
                                    onRecordPractice = { id, ok -> viewModel.recordGrammarPractice(id, ok) }
                                )
                            }
                            composable(KokoroRoutes.STUDY_PLAN) {
                                StudyPlanScreen(
                                    uiState = uiState,
                                    onNavigateRoute = { navigateTo(it) },
                                    onUpdateReminder = { enabled, hour, minute ->
                                        viewModel.updateStudyReminder(appContext, enabled, hour, minute)
                                    }
                                )
                            }
                            composable(KokoroRoutes.COLLECTIONS) {
                                CollectionsScreen(
                                    uiState = uiState,
                                    onCreateDeck = { name, desc -> viewModel.createPersonalDeck(name, desc) },
                                    onDeleteDeck = { viewModel.deletePersonalDeck(it) },
                                    onAddPersonalWord = { deckId, kanji, kana, romaji, ru, uz, en, note ->
                                        viewModel.addPersonalWord(deckId, kanji, kana, romaji, ru, uz, en, note)
                                    },
                                    onDeletePersonalWord = { viewModel.deletePersonalWord(it) },
                                    onToggleBookmark = { viewModel.toggleBookmark(it) },
                                    onToggleGrammarFavorite = { viewModel.toggleGrammarFavorite(it) },
                                    onSaveNote = { key, note -> viewModel.saveUserNote(key, note) },
                                    onExportDeckCsv = { deckId -> viewModel.exportDeckCsv(deckId) },
                                    onImportCsvIntoDeck = { deckId, csv, cb ->
                                        viewModel.importCsvIntoDeck(deckId, csv, cb)
                                    },
                                    onBuildBackupJson = { cb -> viewModel.buildBackupJson(cb) },
                                    onRestoreBackupJson = { json, cb -> viewModel.restoreBackupJson(json, cb) }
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
                                    onCommitReview = { wordId, score, responseMs ->
                                        viewModel.commitReview(wordId, score, responseMs)
                                    },
                                    onNavigateHome = { navigateTo(KokoroRoutes.HOME) }
                                )
                            }
                            composable(KokoroRoutes.WORDS) {
                                VocabularyScreen(
                                    uiState = uiState,
                                    onToggleBookmark = { viewModel.toggleBookmark(it) },
                                    onRecordWordDrill = { id, ok, ms ->
                                        viewModel.recordWordDrillResult(id, ok, ms)
                                    },
                                    onSaveNote = { key, note -> viewModel.saveUserNote(key, note) },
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
                                    onStart = { setId -> viewModel.startExam(setId) },
                                    onExit = { viewModel.exitExam() },
                                    onAnswer = { qIdx, cIdx -> viewModel.answerExamQuestion(qIdx, cIdx) },
                                    onNavigateIndex = { viewModel.setExamIndex(it) },
                                    onSubmit = { viewModel.submitExam() },
                                    onToggleAudio = { viewModel.toggleAudio(it) },
                                    onReplayAudio = { viewModel.replayAudio(it) },
                                    onSetAudioSpeed = { viewModel.setAudioSpeed(it) },
                                    onNavigateRoute = { navigateTo(it) }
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
                                    onSetStudyBatchSize = { viewModel.setStudyBatchSize(it) },
                                    onUpdateReminder = { enabled, hour, minute ->
                                        viewModel.updateStudyReminder(appContext, enabled, hour, minute)
                                    },
                                    onOpenCollections = { navigateTo(KokoroRoutes.COLLECTIONS) },
                                    onResetProgress = { viewModel.resetAllProgress() }
                                )
                            }
                        }

                        // Non-overlapping bottom XP / Achievement pill toast (tap to dismiss)
                        RewardToastOverlay(
                            xpGained = uiState.companionState.rewardXpBanner,
                            achievement = uiState.companionState.rewardAchievement,
                            t = uiState::t,
                            onDismiss = { viewModel.dismissRewardToast() },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 14.dp)
                        )
                    }
                }
            }

            if (showMoreSheet) {
                KokoroMoreSheet(
                    currentRoute = currentRoute,
                    destinations = allDestinations,
                    t = uiState::t,
                    onDismiss = { showMoreSheet = false },
                    onSelect = { navigateTo(it) }
                )
            }
        }
    }
}
