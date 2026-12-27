package com.example.ui.theme

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.navigation.NavBackStackEntry
import kotlinx.coroutines.delay

/**
 * KOKORO 4.7 Motion Engine 2.0:
 * - Directional Slide + Fade transitions for NavHost (forward open vs pop back vs bottom tab switch).
 * - Tactile spring press scale modifier (`kokoroPressScale`).
 * - Staggered subtle reveal (`kokoroStaggerReveal`).
 * - Strictly honors Reduced Motion (both in-app toggle and Android system animator duration scale).
 */
object KokoroMotionEngine {
    private val tabOrder = mapOf(
        "home" to 0,
        "courses" to 1,
        "review" to 2,
        "practice" to 3
    )

    fun enterTransition(
        scope: AnimatedContentTransitionScope<NavBackStackEntry>,
        reduceMotion: Boolean
    ): EnterTransition {
        if (reduceMotion) return EnterTransition.None
        val from = scope.initialState.destination.route
        val to = scope.targetState.destination.route
        val fromTab = tabOrder[from]
        val toTab = tabOrder[to]
        return if (fromTab != null && toTab != null) {
            val dir = if (toTab >= fromTab) 1 else -1
            slideInHorizontally(
                animationSpec = tween(220, easing = FastOutSlowInEasing),
                initialOffsetX = { full -> (full * 0.08f * dir).toInt() }
            ) + fadeIn(tween(200))
        } else {
            slideInHorizontally(
                animationSpec = tween(KokoroMotion.STANDARD_MS, easing = FastOutSlowInEasing),
                initialOffsetX = { full -> (full * 0.18f).toInt() }
            ) + fadeIn(tween(210))
        }
    }

    fun exitTransition(
        scope: AnimatedContentTransitionScope<NavBackStackEntry>,
        reduceMotion: Boolean
    ): ExitTransition {
        if (reduceMotion) return ExitTransition.None
        val from = scope.initialState.destination.route
        val to = scope.targetState.destination.route
        val fromTab = tabOrder[from]
        val toTab = tabOrder[to]
        return if (fromTab != null && toTab != null) {
            val dir = if (toTab >= fromTab) -1 else 1
            slideOutHorizontally(
                animationSpec = tween(180, easing = FastOutSlowInEasing),
                targetOffsetX = { full -> (full * 0.06f * dir).toInt() }
            ) + fadeOut(tween(150))
        } else {
            slideOutHorizontally(
                animationSpec = tween(200, easing = FastOutSlowInEasing),
                targetOffsetX = { full -> -(full * 0.08f).toInt() }
            ) + fadeOut(tween(160))
        }
    }

    fun popEnterTransition(reduceMotion: Boolean): EnterTransition {
        if (reduceMotion) return EnterTransition.None
        return slideInHorizontally(
            animationSpec = tween(220, easing = FastOutSlowInEasing),
            initialOffsetX = { full -> -(full * 0.12f).toInt() }
        ) + fadeIn(tween(200))
    }

    fun popExitTransition(reduceMotion: Boolean): ExitTransition {
        if (reduceMotion) return ExitTransition.None
        return slideOutHorizontally(
            animationSpec = tween(220, easing = FastOutSlowInEasing),
            targetOffsetX = { full -> (full * 0.22f).toInt() }
        ) + fadeOut(tween(170))
    }

    fun questionEnter(reduceMotion: Boolean): EnterTransition {
        if (reduceMotion) return EnterTransition.None
        return slideInHorizontally(
            animationSpec = tween(220, easing = FastOutSlowInEasing),
            initialOffsetX = { (it * 0.12f).toInt() }
        ) + fadeIn(tween(200))
    }

    fun questionExit(reduceMotion: Boolean): ExitTransition {
        if (reduceMotion) return ExitTransition.None
        return slideOutHorizontally(
            animationSpec = tween(160, easing = FastOutSlowInEasing),
            targetOffsetX = { -(it * 0.10f).toInt() }
        ) + fadeOut(tween(140))
    }

    fun celebrationEnter(reduceMotion: Boolean): EnterTransition {
        if (reduceMotion) return EnterTransition.None
        return scaleIn(
            initialScale = 0.92f,
            animationSpec = KokoroMotion.playfulSpring()
        ) + fadeIn(tween(240))
    }
}

/**
 * Tactile spring press scale (0.97f while held) that cleanly releases and honors Reduced Motion.
 */
fun Modifier.kokoroPressScale(pressedScale: Float = 0.97f): Modifier = composed {
    val reduceMotion = KokoroThemeTokens.reduceMotion
    if (reduceMotion) return@composed this
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = KokoroMotion.tactileSpring(),
        label = "kokoro_press_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(Unit) {
            while (true) {
                awaitPointerEventScope {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    waitForUpOrCancellation()
                    pressed = false
                }
            }
        }
}

/**
 * Subtle staggered vertical entrance reveal for list/section cards (disabled under Reduced Motion).
 */
fun Modifier.kokoroStaggerReveal(index: Int, maxDelayMs: Int = 180): Modifier = composed {
    val reduceMotion = KokoroThemeTokens.reduceMotion
    if (reduceMotion) return@composed this
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val wait = (index.coerceAtLeast(0) * 35).coerceAtMost(maxDelayMs)
        if (wait > 0) delay(wait.toLong())
        visible = true
    }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "stagger_alpha"
    )
    val translationY by animateFloatAsState(
        targetValue = if (visible) 0f else 14f,
        animationSpec = tween(240, easing = FastOutSlowInEasing),
        label = "stagger_y"
    )
    this.graphicsLayer {
        this.alpha = alpha
        this.translationY = translationY
    }
}
