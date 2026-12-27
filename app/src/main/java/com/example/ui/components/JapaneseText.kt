package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AudioPlaybackState
import com.example.data.UserPrefs
import com.example.domain.ReadingsEngine
import com.example.ui.theme.KokoroIcons
import com.example.ui.theme.KokoroMotion
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.NotoSansJpFamily

/**
 * Renders Japanese text with optional Ruby Furigana perched cleanly above kanji words,
 * optional Romaji underneath, Kana-only mode, and optional grammar-pattern highlighting
 * without mutating the canonical text.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JapaneseReadingText(
    text: String,
    prefs: UserPrefs,
    latinOverride: String? = null,
    highlightTokens: List<String> = emptyList(),
    fontSize: TextUnit = 20.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    fontFamily: FontFamily = NotoSansJpFamily,
    textColor: Color = KokoroThemeTokens.colors.ink,
    furiganaColor: Color = KokoroThemeTokens.colors.accent,
    romajiColor: Color = KokoroThemeTokens.colors.soft,
    centered: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    val analysis = remember(text) { ReadingsEngine.analyze(text) }
    val romajiLine = latinOverride?.takeIf { it.isNotBlank() } ?: analysis.latin
    val activeHighlights = remember(highlightTokens) {
        highlightTokens.filter { it.isNotBlank() }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start
    ) {
        if (prefs.kanaOnly) {
            Text(
                text = analysis.parts.joinToString("") { it.sound },
                fontSize = fontSize,
                lineHeight = (fontSize.value * 1.42f).sp,
                fontWeight = fontWeight,
                fontFamily = fontFamily,
                color = textColor,
                textAlign = if (centered) TextAlign.Center else TextAlign.Start
            )
        } else if (prefs.showFurigana && analysis.parts.any { it.base != it.sound }) {
            FlowRow(
                horizontalArrangement = if (centered) Arrangement.Center else Arrangement.Start,
                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Bottom)
            ) {
                analysis.parts.forEach { part ->
                    val hasKanjiReading = part.base != part.sound
                    val isHighlighted = activeHighlights.any { tok ->
                        part.base.contains(tok) || part.sound.contains(tok)
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .padding(end = if (hasKanjiReading) 2.dp else 0.dp)
                            .then(
                                if (isHighlighted) {
                                    Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(colors.tint)
                                        .padding(horizontal = 3.dp)
                                } else Modifier
                            )
                    ) {
                        Text(
                            text = if (hasKanjiReading) part.sound else " ",
                            fontSize = (fontSize.value * 0.50f).coerceIn(10f, 14f).sp,
                            lineHeight = (fontSize.value * 0.68f).coerceIn(13f, 18f).sp,
                            fontFamily = NotoSansJpFamily,
                            fontWeight = FontWeight.Medium,
                            color = if (hasKanjiReading) furiganaColor else Color.Transparent,
                            maxLines = 1
                        )
                        Text(
                            text = part.base,
                            fontSize = fontSize,
                            lineHeight = (fontSize.value * 1.32f).sp,
                            fontWeight = fontWeight,
                            fontFamily = fontFamily,
                            color = if (isHighlighted) colors.accent else textColor
                        )
                    }
                }
            }
        } else {
            Text(
                text = text,
                fontSize = fontSize,
                lineHeight = (fontSize.value * 1.42f).sp,
                fontWeight = fontWeight,
                fontFamily = fontFamily,
                color = textColor,
                textAlign = if (centered) TextAlign.Center else TextAlign.Start
            )
        }

        if (prefs.showRomaji && romajiLine.isNotBlank()) {
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = romajiLine,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = (fontSize.value * 0.62f).coerceIn(12f, 15f).sp,
                    lineHeight = (fontSize.value * 0.88f).coerceIn(17f, 22f).sp,
                    fontWeight = FontWeight.Medium
                ),
                color = romajiColor,
                textAlign = if (centered) TextAlign.Center else TextAlign.Start
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReadingToggleBar(
    prefs: UserPrefs,
    t: (String) -> String,
    onToggleFurigana: () -> Unit,
    onToggleRomaji: () -> Unit,
    onToggleKanaOnly: () -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ReadingChip(
            label = t("furigana"),
            active = prefs.showFurigana && !prefs.kanaOnly,
            icon = if (prefs.showFurigana) KokoroIcons.Visibility else KokoroIcons.VisibilityOff,
            tag = "toggle_furigana",
            onClick = onToggleFurigana
        )
        ReadingChip(
            label = t("romaji"),
            active = prefs.showRomaji,
            icon = KokoroIcons.Translate,
            tag = "toggle_romaji",
            onClick = onToggleRomaji
        )
        ReadingChip(
            label = t("kanaOnly"),
            active = prefs.kanaOnly,
            icon = KokoroIcons.Book,
            tag = "toggle_kana_only",
            onClick = onToggleKanaOnly
        )
    }
}

@Composable
private fun ReadingChip(
    label: String,
    active: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tag: String,
    onClick: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val haptic = LocalHapticFeedback.current
    val bg by animateColorAsState(
        targetValue = if (active) colors.tint else colors.card,
        animationSpec = tween(KokoroMotion.QUICK_MS),
        label = "chip_bg"
    )
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = BorderStroke(1.dp, if (active) colors.accent else colors.line),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(999.dp))
            .testTag(tag)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) colors.accent else colors.soft,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (active) colors.accent else colors.ink
            )
        }
    }
}

/**
 * Compact inline Rin offline MP3 button for lesson examples & flashcards.
 */
@Composable
fun RinInlinePlayButton(
    audioKey: String,
    audioState: AudioPlaybackState,
    playLabel: String,
    pauseLabel: String,
    onTogglePlay: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    val haptic = LocalHapticFeedback.current
    val isThisActive = audioState.activeKey == audioKey
    val isPlaying = isThisActive && audioState.isPlaying

    IconButton(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onTogglePlay(audioKey)
        },
        modifier = modifier.testTag("audio_play_$audioKey")
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (isPlaying) colors.action else colors.tint),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPlaying) KokoroIcons.Pause else KokoroIcons.VolumeUp,
                contentDescription = if (isPlaying) pauseLabel else playLabel,
                tint = if (isPlaying) Color.White else colors.accent,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

/**
 * Full offline Rin audio player bar with play/pause, replay, 0.85x / 1.0x speed toggle,
 * and live progress indicator for Listening & Mock Exam Q10–Q12.
 */
@Composable
fun RinAudioPlayerBar(
    audioKey: String,
    audioState: AudioPlaybackState,
    t: (String) -> String,
    onTogglePlay: (String) -> Unit,
    onReplay: (String) -> Unit,
    onSetSpeed: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    val haptic = LocalHapticFeedback.current
    val isThisActive = audioState.activeKey == audioKey
    val isPlaying = isThisActive && audioState.isPlaying
    val targetProgress = if (isThisActive) audioState.progress else 0f
    val smoothProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(90),
        label = "audio_progress"
    )
    val isSlow = audioState.speed < 0.92f

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.paperSubtle,
        border = BorderStroke(1.dp, if (isPlaying) colors.accent else colors.line),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.action,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("audio_bar_play_$audioKey")
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTogglePlay(audioKey)
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) KokoroIcons.Pause else KokoroIcons.Play,
                            contentDescription = if (isPlaying) t("pause") else t("play"),
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isPlaying) t("pause") else t("play"),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.ink
                        )
                        Text(
                            text = "Rin · elevenlabs.io",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.soft
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(colors.line)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(smoothProgress.coerceIn(0f, 1f))
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(colors.action)
                        )
                    }
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onReplay(audioKey)
                    },
                    modifier = Modifier.testTag("audio_bar_replay_$audioKey")
                ) {
                    Icon(
                        imageVector = KokoroIcons.Replay,
                        contentDescription = t("replay"),
                        tint = colors.ink,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSlow) colors.tint else colors.card,
                    border = BorderStroke(1.dp, if (isSlow) colors.accent else colors.line),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("audio_bar_speed_$audioKey")
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSetSpeed(if (isSlow) 1.0f else 0.85f)
                        }
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isSlow) "0.85×" else "1.0×",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSlow) colors.accent else colors.ink
                        )
                    }
                }
            }
        }
    }
}
