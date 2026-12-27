package com.example.ui.theme

import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

enum class KokoroAccent(val key: String) {
    RED("red"),
    TEAL("teal"),
    GOLD("gold"),
    VIOLET("violet");

    companion object {
        fun fromKey(key: String): KokoroAccent =
            entries.firstOrNull { it.key == key } ?: RED
    }
}

@Immutable
data class KokoroColors(
    val isDark: Boolean,
    val paper: Color,
    val paperSubtle: Color,
    val card: Color,
    val ink: Color,
    val soft: Color,
    val line: Color,
    val accent: Color,
    val action: Color,
    val actionDeep: Color,
    val tint: Color,
    val night: Color,
    val feedbackRight: Color,
    val feedbackWrong: Color,
    val streakAmber: Color,
    val xpGold: Color
)

object KokoroMotion {
    const val QUICK_MS = 160
    const val STANDARD_MS = 240
    const val EMPHASIZED_MS = 320
    const val FLIP_MS = 340
    const val THEME_MS = 260

    fun <T> snappySpring() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium
    )

    fun <T> tactileSpring() = spring<T>(
        dampingRatio = 0.72f,
        stiffness = Spring.StiffnessMediumLow
    )

    fun <T> playfulSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMediumLow
    )
}

val LocalKokoroColors = staticCompositionLocalOf {
    KokoroColors(
        isDark = false,
        paper = WashiLight,
        paperSubtle = WashiSubtleLight,
        card = CardLight,
        ink = InkLight,
        soft = SoftLight,
        line = LineLight,
        accent = VermilionLight,
        action = VermilionAction,
        actionDeep = VermilionActionDeep,
        tint = VermilionTintLight,
        night = NightIndigo,
        feedbackRight = FeedbackRightLight,
        feedbackWrong = FeedbackWrongLight,
        streakAmber = StreakAmberLight,
        xpGold = XpGoldLight
    )
}

val LocalReduceMotion = staticCompositionLocalOf { false }

object KokoroThemeTokens {
    val colors: KokoroColors
        @Composable get() = LocalKokoroColors.current

    val reduceMotion: Boolean
        @Composable get() = LocalReduceMotion.current
}

@Composable
fun KokoroTheme(
    darkTheme: Boolean = false,
    accent: KokoroAccent = KokoroAccent.RED,
    reduceMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemAnimDisabled = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }
    val effectiveReduceMotion = reduceMotion || systemAnimDisabled

    val accentTarget = when (accent) {
        KokoroAccent.RED -> if (darkTheme) VermilionDark else VermilionLight
        KokoroAccent.TEAL -> if (darkTheme) TealDark else TealLight
        KokoroAccent.GOLD -> if (darkTheme) GoldDark else GoldLight
        KokoroAccent.VIOLET -> if (darkTheme) VioletDark else VioletLight
    }
    val actionTarget = when (accent) {
        KokoroAccent.RED -> VermilionAction
        KokoroAccent.TEAL -> TealAction
        KokoroAccent.GOLD -> GoldAction
        KokoroAccent.VIOLET -> VioletAction
    }
    val actionDeepTarget = when (accent) {
        KokoroAccent.RED -> VermilionActionDeep
        KokoroAccent.TEAL -> TealActionDeep
        KokoroAccent.GOLD -> GoldActionDeep
        KokoroAccent.VIOLET -> VioletActionDeep
    }
    val tintTarget = when (accent) {
        KokoroAccent.RED -> if (darkTheme) VermilionTintDark else VermilionTintLight
        KokoroAccent.TEAL -> if (darkTheme) TealTintDark else TealTintLight
        KokoroAccent.GOLD -> if (darkTheme) GoldTintDark else GoldTintLight
        KokoroAccent.VIOLET -> if (darkTheme) VioletTintDark else VioletTintLight
    }

    val dur = if (effectiveReduceMotion) 0 else KokoroMotion.THEME_MS
    val paperColor = animateColorAsState(if (darkTheme) PaperDark else WashiLight, tween(dur), label = "paper").value
    val paperSubtleColor = animateColorAsState(if (darkTheme) PaperSubtleDark else WashiSubtleLight, tween(dur), label = "paperSubtle").value
    val cardColor = animateColorAsState(if (darkTheme) CardDark else CardLight, tween(dur), label = "card").value
    val inkColor = animateColorAsState(if (darkTheme) InkDark else InkLight, tween(dur), label = "ink").value
    val softColor = animateColorAsState(if (darkTheme) SoftDark else SoftLight, tween(dur), label = "soft").value
    val lineColor = animateColorAsState(if (darkTheme) LineDark else LineLight, tween(dur), label = "line").value
    val accentColor = animateColorAsState(accentTarget, tween(dur), label = "accent").value
    val actionColor = animateColorAsState(actionTarget, tween(dur), label = "action").value
    val actionDeepColor = animateColorAsState(actionDeepTarget, tween(dur), label = "actionDeep").value
    val tintColor = animateColorAsState(tintTarget, tween(dur), label = "tint").value

    val kokoroColors = KokoroColors(
        isDark = darkTheme,
        paper = paperColor,
        paperSubtle = paperSubtleColor,
        card = cardColor,
        ink = inkColor,
        soft = softColor,
        line = lineColor,
        accent = accentColor,
        action = actionColor,
        actionDeep = actionDeepColor,
        tint = tintColor,
        night = if (darkTheme) NightDeep else NightIndigo,
        feedbackRight = if (darkTheme) FeedbackRightDark else FeedbackRightLight,
        feedbackWrong = if (darkTheme) FeedbackWrongDark else FeedbackWrongLight,
        streakAmber = if (darkTheme) StreakAmberDark else StreakAmberLight,
        xpGold = if (darkTheme) XpGoldDark else XpGoldLight
    )

    val m3Scheme = if (darkTheme) {
        darkColorScheme(
            primary = actionColor,
            onPrimary = Color.White,
            primaryContainer = tintColor,
            onPrimaryContainer = accentColor,
            secondary = accentColor,
            onSecondary = PaperDark,
            background = paperColor,
            onBackground = inkColor,
            surface = cardColor,
            onSurface = inkColor,
            surfaceVariant = paperSubtleColor,
            onSurfaceVariant = softColor,
            outline = lineColor,
            outlineVariant = lineColor,
            error = FeedbackWrongDark
        )
    } else {
        lightColorScheme(
            primary = actionColor,
            onPrimary = Color.White,
            primaryContainer = tintColor,
            onPrimaryContainer = accentColor,
            secondary = accentColor,
            onSecondary = Color.White,
            background = paperColor,
            onBackground = inkColor,
            surface = cardColor,
            onSurface = inkColor,
            surfaceVariant = paperSubtleColor,
            onSurfaceVariant = softColor,
            outline = lineColor,
            outlineVariant = lineColor,
            error = FeedbackWrongLight
        )
    }

    CompositionLocalProvider(
        LocalKokoroColors provides kokoroColors,
        LocalReduceMotion provides effectiveReduceMotion
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = Typography,
            content = content
        )
    }
}
