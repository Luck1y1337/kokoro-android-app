package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.example.R
import com.example.data.CompanionCharm
import com.example.data.CompanionChoice
import com.example.ui.theme.AoiAura
import com.example.ui.theme.AoiBackdrop
import com.example.ui.theme.KokoroMotion
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.PinGoldBg
import com.example.ui.theme.PinGoldInk
import com.example.ui.theme.SakuraAura
import com.example.ui.theme.SakuraBackdrop
import com.example.ui.theme.YuzuAura
import com.example.ui.theme.YuzuBackdrop
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

enum class ChibiMood(val column: Int) {
    HAPPY(0),
    THINK(1),
    SUPPORT(2),
    WIN(3)
}

@DrawableRes
fun companionDrawableRes(friend: CompanionChoice): Int = when (friend) {
    CompanionChoice.SAKURA -> R.drawable.art_sakura
    CompanionChoice.AOI -> R.drawable.art_aoi
    CompanionChoice.YUZU -> R.drawable.art_yuzu
    CompanionChoice.HIDE -> R.drawable.art_sakura
}

fun companionBackdropColor(friend: CompanionChoice): Color = when (friend) {
    CompanionChoice.SAKURA -> SakuraBackdrop
    CompanionChoice.AOI -> AoiBackdrop
    CompanionChoice.YUZU -> YuzuBackdrop
    CompanionChoice.HIDE -> SakuraBackdrop
}

fun companionAuraColor(friend: CompanionChoice): Color = when (friend) {
    CompanionChoice.SAKURA -> SakuraAura
    CompanionChoice.AOI -> AoiAura
    CompanionChoice.YUZU -> YuzuAura
    CompanionChoice.HIDE -> SakuraAura
}

fun companionNameKey(friend: CompanionChoice): String = when (friend) {
    CompanionChoice.SAKURA -> "sakura"
    CompanionChoice.AOI -> "aoi"
    CompanionChoice.YUZU -> "yuzu"
    CompanionChoice.HIDE -> "hide"
}

fun companionRoleKey(friend: CompanionChoice): String = when (friend) {
    CompanionChoice.SAKURA -> "sakuraRole"
    CompanionChoice.AOI -> "aoiRole"
    CompanionChoice.YUZU -> "yuzuRole"
    CompanionChoice.HIDE -> "hide"
}

/**
 * Interactive hero companion portrait preserving original Sakura / Aoi / Yuzu artwork proportions
 * and alpha, with gentle breathing/float motion (paused when app is backgrounded or Reduce Motion is on)
 * and tactile tap-to-chat response.
 */
@Composable
fun LivingCompanionPortrait(
    friend: CompanionChoice,
    charm: CompanionCharm,
    contentDescription: String,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (friend == CompanionChoice.HIDE) return
    val reduceMotion = KokoroThemeTokens.reduceMotion
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val animateActive = !reduceMotion && lifecycleState == Lifecycle.State.RESUMED
    val haptic = LocalHapticFeedback.current

    var tapPulse by remember { mutableStateOf(false) }
    LaunchedEffect(tapPulse) {
        if (tapPulse) {
            delay(180)
            tapPulse = false
        }
    }

    val breatheY: Float
    val swayDeg: Float
    if (animateActive) {
        val infinite = rememberInfiniteTransition(label = "companion_breathe")
        val offset by infinite.animateFloat(
            initialValue = 0f,
            targetValue = -5.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "breathe_y"
        )
        val sway by infinite.animateFloat(
            initialValue = -0.8f,
            targetValue = 0.8f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "sway_z"
        )
        breatheY = offset
        swayDeg = sway
    } else {
        breatheY = 0f
        swayDeg = 0f
    }

    val tapScale by animateFloatAsState(
        targetValue = if (tapPulse && !reduceMotion) 1.045f else 1f,
        animationSpec = KokoroMotion.playfulSpring(),
        label = "companion_tap_scale"
    )

    val aura = companionAuraColor(friend)

    Box(
        modifier = modifier
            .testTag("companion_hero_tap")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                tapPulse = true
                onTap()
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        // Soft character ambient glow behind figure
        Box(
            modifier = Modifier
                .fillMaxSize(0.88f)
                .align(Alignment.Center)
                .background(
                    Brush.radialGradient(
                        0.0f to aura.copy(alpha = 0.30f),
                        0.65f to aura.copy(alpha = 0.08f),
                        1.0f to Color.Transparent
                    )
                )
        )

        Crossfade(
            targetState = friend,
            animationSpec = tween(if (reduceMotion) 0 else KokoroMotion.STANDARD_MS),
            label = "companion_portrait_swap"
        ) { activeFriend ->
            Image(
                painter = painterResource(id = companionDrawableRes(activeFriend)),
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                alignment = Alignment.BottomCenter,
                modifier = Modifier
                    .fillMaxSize()
                    .offset(y = breatheY.dp)
                    .graphicsLayer {
                        rotationZ = swayDeg
                        scaleX = tapScale
                        scaleY = tapScale
                    }
            )
        }

        if (charm != CompanionCharm.PLAIN) {
            CharmPinBadge(
                symbol = charm.symbol,
                badgeSize = 28.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 10.dp, bottom = 30.dp)
            )
        }
    }
}

/**
 * Editorial visual-novel dialogue bubble for the active companion.
 */
@Composable
fun CompanionSpeechBubble(
    friend: CompanionChoice,
    name: String,
    text: String,
    onTap: (() -> Unit)? = null,
    darkSurface: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (friend == CompanionChoice.HIDE || text.isBlank()) return
    val colors = KokoroThemeTokens.colors
    val reduceMotion = KokoroThemeTokens.reduceMotion
    val aura = companionAuraColor(friend)
    val bg = if (darkSurface) Color(0xCC182238) else colors.card
    val stroke = if (darkSurface) aura.copy(alpha = 0.45f) else colors.line
    val bodyColor = if (darkSurface) Color(0xFFFFF5E8) else colors.ink

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bg,
        border = BorderStroke(1.dp, stroke),
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onTap != null) {
                    Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .testTag("companion_bubble_tap")
                        .clickable(onClick = onTap)
                } else Modifier
            )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(aura)
                )
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (darkSurface) aura else colors.accent
                )
            }
            if (reduceMotion) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                    color = bodyColor
                )
            } else {
                AnimatedContent(
                    targetState = text,
                    transitionSpec = {
                        fadeIn(tween(KokoroMotion.STANDARD_MS)) togetherWith fadeOut(tween(KokoroMotion.QUICK_MS))
                    },
                    label = "companion_line"
                ) { line ->
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                        color = bodyColor
                    )
                }
            }
        }
    }
}

/**
 * Renders original KOKORO-ART-Chibi (1024x768 -> 4x3 grid of 256x256 sprites)
 * with exact aspect ratio, alpha preserved, and subtle spring pop on mood shifts.
 */
@Composable
fun ChibiSprite(
    friend: CompanionChoice,
    mood: ChibiMood,
    charm: CompanionCharm = CompanionCharm.PLAIN,
    size: Dp = 84.dp,
    modifier: Modifier = Modifier
) {
    if (friend == CompanionChoice.HIDE) return
    val reduceMotion = KokoroThemeTokens.reduceMotion
    val spriteSheet = ImageBitmap.imageResource(id = R.drawable.art_chibi)
    val row = when (friend) {
        CompanionChoice.SAKURA -> 0
        CompanionChoice.AOI -> 1
        CompanionChoice.YUZU -> 2
        CompanionChoice.HIDE -> 0
    }
    val col = mood.column

    var pop by remember { mutableStateOf(false) }
    LaunchedEffect(mood) {
        if (!reduceMotion) {
            pop = true
            delay(170)
            pop = false
        }
    }
    val scale by animateFloatAsState(
        targetValue = if (pop && !reduceMotion) 1.09f else 1f,
        animationSpec = KokoroMotion.playfulSpring(),
        label = "chibi_pop"
    )

    Box(modifier = modifier.size(size).scale(scale)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cellW = spriteSheet.width / 4
            val cellH = spriteSheet.height / 3
            drawImage(
                image = spriteSheet,
                srcOffset = IntOffset(col * cellW, row * cellH),
                srcSize = IntSize(cellW, cellH),
                dstSize = IntSize(this.size.width.roundToInt(), this.size.height.roundToInt())
            )
        }
        if (charm != CompanionCharm.PLAIN) {
            CharmPinBadge(
                symbol = charm.symbol,
                badgeSize = 22.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(2.dp)
            )
        }
    }
}

@Composable
fun CharmPinBadge(
    symbol: String,
    badgeSize: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(badgeSize)
            .clip(CircleShape)
            .background(PinGoldBg)
            .border(1.5.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            color = PinGoldInk,
            fontSize = (badgeSize.value * 0.52f).sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun CompanionSwitcherCard(
    selected: CompanionChoice,
    t: (String) -> String,
    onSelect: (CompanionChoice) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    val haptic = LocalHapticFeedback.current
    val companions = listOf(CompanionChoice.SAKURA, CompanionChoice.AOI, CompanionChoice.YUZU)

    KokoroPanel(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = t("friend"),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink
                )
                Text(
                    text = t("friendSub"),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.soft
                )
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (selected == CompanionChoice.HIDE) colors.tint else colors.paperSubtle,
                border = BorderStroke(
                    1.dp,
                    if (selected == CompanionChoice.HIDE) colors.accent else colors.line
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .testTag("mascot_hide")
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(CompanionChoice.HIDE)
                    }
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = t("hide"),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected == CompanionChoice.HIDE) colors.accent else colors.soft
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            companions.forEach { choice ->
                val isSelected = selected == choice
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) colors.tint else colors.paperSubtle,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) colors.accent else colors.line
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .testTag("mascot_${choice.key}")
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(choice)
                        }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.95f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(companionBackdropColor(choice)),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Image(
                                painter = painterResource(id = companionDrawableRes(choice)),
                                contentDescription = t(companionNameKey(choice)),
                                contentScale = ContentScale.Fit,
                                alignment = Alignment.BottomCenter,
                                modifier = Modifier.fillMaxSize().padding(top = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = t(companionNameKey(choice)),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) colors.accent else colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = t(companionRoleKey(choice)),
                            style = MaterialTheme.typography.labelSmall,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompanionRewardsCard(
    selectedCharm: CompanionCharm,
    completedLessons: Int,
    bestStreak: Int,
    t: (String) -> String,
    onSelectCharm: (CompanionCharm) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    val haptic = LocalHapticFeedback.current

    KokoroPanel(modifier = modifier) {
        Text(
            text = t("rewards"),
            style = MaterialTheme.typography.titleMedium,
            color = colors.ink
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = t("rewardNote"),
            style = MaterialTheme.typography.bodySmall,
            color = colors.soft
        )
        Spacer(modifier = Modifier.height(10.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CompanionCharm.entries.forEach { charm ->
                val unlocked = charm.isUnlocked(completedLessons, bestStreak)
                val active = selectedCharm == charm
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = when {
                        active -> colors.tint
                        unlocked -> colors.paperSubtle
                        else -> colors.paper
                    },
                    border = BorderStroke(
                        1.dp,
                        if (active) colors.accent else colors.line
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .testTag("charm_${charm.key}")
                        .clickable(enabled = unlocked) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectCharm(charm)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (charm.symbol.isNotEmpty()) {
                            Text(
                                text = charm.symbol,
                                fontSize = 14.sp,
                                color = if (unlocked) colors.accent else colors.soft.copy(alpha = 0.5f)
                            )
                        }
                        Text(
                            text = t(charm.key),
                            style = MaterialTheme.typography.labelMedium,
                            color = when {
                                active -> colors.accent
                                unlocked -> colors.ink
                                else -> colors.soft.copy(alpha = 0.6f)
                            }
                        )
                        if (!unlocked) {
                            val reqLabel = if (charm.requiredStreak > 0) {
                                "${charm.requiredStreak}${t("daysShort")}"
                            } else {
                                "${charm.requiredLessons}"
                            }
                            Text(
                                text = "· $reqLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.soft.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }
    }
}
