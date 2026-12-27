package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.example.data.Lesson
import com.example.domain.DayAtmosphere
import com.example.domain.KokoroAchievement
import com.example.i18n.KokoroLocale
import com.example.ui.theme.BannerSubText
import com.example.ui.theme.BlossomPink
import com.example.ui.theme.KokoroIcons
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.LanternGold
import com.example.ui.theme.NightDeep
import kotlin.math.PI
import kotlin.math.sin

/**
 * Editorial washi surface panel with restrained hairline and generous breathing room.
 */
@Composable
fun KokoroPanel(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(18.dp),
    containerColor: Color = KokoroThemeTokens.colors.card,
    borderColor: Color = KokoroThemeTokens.colors.line,
    cornerRadius: Dp = 22.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = if (KokoroThemeTokens.colors.isDark) 0.dp else 1.5.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(padding), content = content)
    }
}

/**
 * Primary KOKORO pill CTA button with tactile vertical gradient, 52dp minimum height, and haptic press.
 */
@Composable
fun KokoroPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val colors = KokoroThemeTokens.colors
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(999.dp)

    Button(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled,
        shape = shape,
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.White,
            disabledContainerColor = colors.line,
            disabledContentColor = colors.soft
        ),
        modifier = modifier
            .heightIn(min = 52.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(shape)
                .background(
                    if (enabled) {
                        Brush.verticalGradient(listOf(colors.action, colors.actionDeep))
                    } else {
                        Brush.verticalGradient(listOf(colors.line, colors.line))
                    }
                )
                .padding(horizontal = 20.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (enabled) Color.White else colors.soft,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    ),
                    color = if (enabled) Color.White else colors.soft,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Scenic KOKORO banner header backed by original landscape artwork (art_gate or art_fuji).
 */
@Composable
fun KokoroBannerHeader(
    @DrawableRes drawableRes: Int,
    eyebrow: String?,
    title: String,
    subtitle: String?,
    height: Dp = 158.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(24.dp))
            .background(NightDeep)
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to NightDeep.copy(alpha = 0.86f),
                        0.58f to NightDeep.copy(alpha = 0.62f),
                        1.0f to NightDeep.copy(alpha = 0.25f)
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (!eyebrow.isNullOrBlank()) {
                Text(
                    text = eyebrow,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp
                    ),
                    color = BlossomPink
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = BannerSubText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Lightweight atmospheric particles (subtle sakura petals in day/evening or soft lantern motes at night).
 * Automatically stops animating when Reduced Motion is enabled or lifecycle is not RESUMED.
 */
@Composable
fun AtmosphereParticlesLayer(
    atmosphere: DayAtmosphere,
    modifier: Modifier = Modifier
) {
    val reduceMotion = KokoroThemeTokens.reduceMotion
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    if (reduceMotion || lifecycleState != Lifecycle.State.RESUMED) return

    val infinite = rememberInfiniteTransition(label = "atmo_particles")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_phase"
    )

    val isNight = atmosphere == DayAtmosphere.NIGHT
    val particleColor = when (atmosphere) {
        DayAtmosphere.MORNING -> BlossomPink.copy(alpha = 0.55f)
        DayAtmosphere.DAY -> BlossomPink.copy(alpha = 0.45f)
        DayAtmosphere.EVENING -> LanternGold.copy(alpha = 0.48f)
        DayAtmosphere.NIGHT -> LanternGold.copy(alpha = 0.42f)
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val count = 7
        for (i in 0 until count) {
            val seed = (i + 1) * 0.137f
            val t = (phase + seed) % 1f
            val baseX = ((i * 0.16f + 0.08f) % 0.92f) * w
            val sway = sin((t * 2f * PI + i).toDouble()).toFloat() * (if (isNight) 14f else 22f)
            val x = (baseX + sway).coerceIn(8f, w - 8f)
            val y = if (isNight) {
                (1f - t) * h
            } else {
                t * h
            }
            val radius = (3.2f + (i % 3) * 1.4f).dp.toPx()
            val alphaFactor = sin((t * PI).toDouble()).toFloat().coerceIn(0f, 1f)
            if (isNight) {
                drawCircle(
                    color = particleColor.copy(alpha = particleColor.alpha * alphaFactor),
                    radius = radius,
                    center = Offset(x, y)
                )
            } else {
                drawOval(
                    color = particleColor.copy(alpha = particleColor.alpha * alphaFactor),
                    topLeft = Offset(x - radius, y - radius * 0.6f),
                    size = androidx.compose.ui.geometry.Size(radius * 2f, radius * 1.25f)
                )
            }
        }
    }
}

/**
 * Horizontal lesson switcher bar preserving compact titles and numbered chips.
 */
@Composable
fun LessonPickerBar(
    lessons: List<Lesson>,
    currentSlug: String,
    locale: KokoroLocale,
    completedSlugs: Set<String> = emptySet(),
    onSelect: (Lesson) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        lessons.forEach { lesson ->
            val selected = lesson.slug == currentSlug
            val done = lesson.slug in completedSlugs
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = when {
                    selected -> colors.action
                    done -> colors.tint
                    else -> colors.card
                },
                border = BorderStroke(
                    1.dp,
                    if (selected) colors.action else if (done) colors.accent.copy(alpha = 0.45f) else colors.line
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .testTag("lesson_picker_${lesson.slug}")
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(lesson)
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "%02d".format(lesson.order),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (selected) Color.White else colors.accent
                    )
                    Text(
                        text = lesson.title.forLocale(locale),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) Color.White else colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (done && !selected) {
                        Icon(
                            imageVector = KokoroIcons.Check,
                            contentDescription = null,
                            tint = colors.feedbackRight,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Floating editorial XP / achievement earned toast pill.
 */
@Composable
fun RewardToastOverlay(
    xpGained: Int?,
    achievement: KokoroAchievement?,
    t: (String) -> String,
    onDismiss: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val visible = (xpGained != null && xpGained > 0) || achievement != null
    val reduceMotion = KokoroThemeTokens.reduceMotion
    val colors = KokoroThemeTokens.colors

    AnimatedVisibility(
        visible = visible,
        enter = if (reduceMotion) fadeIn(tween(1)) else fadeIn(tween(200)) + slideInVertically { it / 2 },
        exit = if (reduceMotion) fadeOut(tween(1)) else fadeOut(tween(180)) + slideOutVertically { it / 2 },
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = colors.night,
            border = BorderStroke(1.dp, colors.xpGold.copy(alpha = 0.65f)),
            shadowElevation = 6.dp,
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .testTag("reward_toast_pill")
                .clickable(onClick = onDismiss)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (achievement != null) KokoroIcons.Trophy else KokoroIcons.Sparkle,
                    contentDescription = null,
                    tint = colors.xpGold,
                    modifier = Modifier.size(18.dp)
                )
                if (achievement != null) {
                    Text(
                        text = t(achievement.titleKey),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (xpGained != null && xpGained > 0) {
                    Text(
                        text = "+$xpGained XP",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = colors.xpGold
                    )
                }
            }
        }
    }
}
