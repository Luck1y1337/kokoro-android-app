package com.example.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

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

    fun <T> snappySpring() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium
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
    val accentColor = when (accent) {
        KokoroAccent.RED -> if (darkTheme) VermilionDark else VermilionLight
        KokoroAccent.TEAL -> if (darkTheme) TealDark else TealLight
        KokoroAccent.GOLD -> if (darkTheme) GoldDark else GoldLight
        KokoroAccent.VIOLET -> if (darkTheme) VioletDark else VioletLight
    }
    val actionColor = when (accent) {
        KokoroAccent.RED -> VermilionAction
        KokoroAccent.TEAL -> TealAction
        KokoroAccent.GOLD -> GoldAction
        KokoroAccent.VIOLET -> VioletAction
    }
    val actionDeep = when (accent) {
        KokoroAccent.RED -> VermilionActionDeep
        KokoroAccent.TEAL -> TealActionDeep
        KokoroAccent.GOLD -> GoldActionDeep
        KokoroAccent.VIOLET -> VioletActionDeep
    }
    val tintColor = when (accent) {
        KokoroAccent.RED -> if (darkTheme) VermilionTintDark else VermilionTintLight
        KokoroAccent.TEAL -> if (darkTheme) TealTintDark else TealTintLight
        KokoroAccent.GOLD -> if (darkTheme) GoldTintDark else GoldTintLight
        KokoroAccent.VIOLET -> if (darkTheme) VioletTintDark else VioletTintLight
    }

    val kokoroColors = KokoroColors(
        isDark = darkTheme,
        paper = if (darkTheme) PaperDark else WashiLight,
        paperSubtle = if (darkTheme) PaperSubtleDark else WashiSubtleLight,
        card = if (darkTheme) CardDark else CardLight,
        ink = if (darkTheme) InkDark else InkLight,
        soft = if (darkTheme) SoftDark else SoftLight,
        line = if (darkTheme) LineDark else LineLight,
        accent = accentColor,
        action = actionColor,
        actionDeep = actionDeep,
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
            background = PaperDark,
            onBackground = InkDark,
            surface = CardDark,
            onSurface = InkDark,
            surfaceVariant = PaperSubtleDark,
            onSurfaceVariant = SoftDark,
            outline = LineDark,
            outlineVariant = LineDark,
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
            background = WashiLight,
            onBackground = InkLight,
            surface = CardLight,
            onSurface = InkLight,
            surfaceVariant = WashiSubtleLight,
            onSurfaceVariant = SoftLight,
            outline = LineLight,
            outlineVariant = LineLight,
            error = FeedbackWrongLight
        )
    }

    CompositionLocalProvider(
        LocalKokoroColors provides kokoroColors,
        LocalReduceMotion provides reduceMotion
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = Typography,
            content = content
        )
    }
}
