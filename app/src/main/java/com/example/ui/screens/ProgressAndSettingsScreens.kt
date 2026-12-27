package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CompanionCharm
import com.example.data.CompanionChoice
import com.example.data.Lesson
import com.example.i18n.KokoroLocale
import com.example.ui.KokoroUiState
import com.example.ui.components.CompanionRewardsCard
import com.example.ui.components.CompanionSwitcherCard
import com.example.ui.components.JapaneseReadingText
import com.example.ui.components.KokoroBannerHeader
import com.example.ui.components.KokoroPanel
import com.example.ui.components.ProgressSummaryCard
import com.example.ui.theme.KokoroAccent
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.TealAction
import com.example.ui.theme.VermilionAction
import com.example.ui.theme.VioletAction

@Composable
fun ProgressScreen(
    uiState: KokoroUiState,
    onOpenLesson: (Lesson) -> Unit,
    onSelectCharm: (CompanionCharm) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 820.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            KokoroBannerHeader(
                title = uiState.t("progress"),
                subtitle = "${uiState.t("course")} · N5"
            )
            ProgressSummaryCard(uiState = uiState, onOpenLesson = onOpenLesson)
            CompanionRewardsCard(uiState = uiState, onSelectCharm = onSelectCharm)
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun SettingsScreen(
    uiState: KokoroUiState,
    onSetLocale: (KokoroLocale) -> Unit,
    onToggleDark: () -> Unit,
    onSetAccent: (KokoroAccent) -> Unit,
    onSelectFriend: (CompanionChoice) -> Unit,
    onToggleFurigana: () -> Unit,
    onToggleRomaji: () -> Unit,
    onToggleKanaOnly: () -> Unit,
    onToggleReduceMotion: () -> Unit,
    onSetDailyTarget: (Int) -> Unit,
    onSetDailyNewLimit: (Int) -> Unit,
    onSetDailyReviewLimit: (Int) -> Unit,
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    val prefs = uiState.prefs
    var confirmReset by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 820.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            KokoroBannerHeader(
                title = uiState.t("settings"),
                subtitle = uiState.t("local")
            )

            // Language + Theme + Accent
            KokoroPanel {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = uiState.t("lang"),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.ink
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KokoroLocale.entries.forEach { locale ->
                            val selected = prefs.locale == locale
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) colors.action else colors.paper,
                                border = BorderStroke(1.dp, if (selected) colors.action else colors.line),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("lang_${locale.code}")
                                    .clickable { onSetLocale(locale) }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = locale.nativeName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) Color.White else colors.ink
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = colors.line)

                    // Dark / Light Theme row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (prefs.dark) Icons.Default.DarkMode else Icons.Default.LightMode,
                                contentDescription = null,
                                tint = colors.accent
                            )
                            Text(
                                text = uiState.t(if (prefs.dark) "dark" else "light"),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.ink
                            )
                        }
                        Switch(
                            checked = prefs.dark,
                            onCheckedChange = { onToggleDark() },
                            colors = SwitchDefaults.colors(checkedTrackColor = colors.action),
                            modifier = Modifier.testTag("settings_dark_switch")
                        )
                    }

                    HorizontalDivider(color = colors.line)

                    // Accent color picker
                    Text(
                        text = uiState.t("accent"),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.ink
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            KokoroAccent.RED to VermilionAction,
                            KokoroAccent.TEAL to TealAction,
                            KokoroAccent.VIOLET to VioletAction
                        ).forEach { (accent, swatch) ->
                            val selected = prefs.accent == accent
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) colors.tint else colors.paper,
                                border = BorderStroke(
                                    if (selected) 2.dp else 1.dp,
                                    if (selected) colors.accent else colors.line
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("accent_${accent.key}")
                                    .clickable { onSetAccent(accent) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(swatch)
                                            .border(1.dp, Color.White, CircleShape)
                                    )
                                    Text(
                                        text = uiState.t(accent.key),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) colors.accent else colors.ink,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Reading & Motion Options with Live Preview
            KokoroPanel {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = uiState.t("reading"),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.ink
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.tint,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            JapaneseReadingText(
                                text = "私は学生です。",
                                prefs = prefs,
                                fontSize = 24.sp,
                                centered = true
                            )
                        }
                    }

                    SettingsToggleRow(
                        label = uiState.t("showFurigana"),
                        checked = prefs.showFurigana && !prefs.kanaOnly,
                        enabled = !prefs.kanaOnly,
                        onCheckedChange = { onToggleFurigana() }
                    )
                    HorizontalDivider(color = colors.line)
                    SettingsToggleRow(
                        label = uiState.t("showRomaji"),
                        checked = prefs.showRomaji,
                        onCheckedChange = { onToggleRomaji() }
                    )
                    HorizontalDivider(color = colors.line)
                    SettingsToggleRow(
                        label = uiState.t("kana"),
                        checked = prefs.kanaOnly,
                        onCheckedChange = { onToggleKanaOnly() }
                    )
                    HorizontalDivider(color = colors.line)
                    SettingsToggleRow(
                        label = uiState.t("motion"),
                        checked = prefs.reduceMotion,
                        onCheckedChange = { onToggleReduceMotion() }
                    )
                }
            }

            // Daily Goals & Experimental SRS Limits
            KokoroPanel {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = uiState.t("review"),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.ink
                    )
                    Text(
                        text = uiState.t("srsNote"),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.soft
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    StepperRow(
                        label = uiState.t("target"),
                        value = prefs.dailyTarget,
                        onDecrement = { onSetDailyTarget(prefs.dailyTarget - 1) },
                        onIncrement = { onSetDailyTarget(prefs.dailyTarget + 1) }
                    )
                    HorizontalDivider(color = colors.line)
                    StepperRow(
                        label = uiState.t("limit"),
                        value = prefs.dailyNewLimit,
                        onDecrement = { onSetDailyNewLimit(prefs.dailyNewLimit - 1) },
                        onIncrement = { onSetDailyNewLimit(prefs.dailyNewLimit + 1) }
                    )
                    HorizontalDivider(color = colors.line)
                    StepperRow(
                        label = uiState.t("reviewLimit"),
                        value = prefs.dailyReviewLimit,
                        onDecrement = { onSetDailyReviewLimit(prefs.dailyReviewLimit - 5) },
                        onIncrement = { onSetDailyReviewLimit(prefs.dailyReviewLimit + 5) }
                    )
                }
            }

            // Companion Switcher
            CompanionSwitcherCard(
                prefs = prefs,
                t = uiState::t,
                onSelectFriend = onSelectFriend
            )

            // Attribution, Deferred Info & Reset Progress
            KokoroPanel {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "KOKORO 4.5 · Android",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.ink
                    )
                    Text(
                        text = uiState.t("deferredCloudInfo"),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.soft
                    )
                    Text(
                        text = "Audio catalog: Rin · elevenlabs.io (noncommercial free-plan demo; MP3 files not embedded). Fonts: Manrope, Noto Sans JP, Noto Serif JP (SIL OFL 1.1).",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.soft
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.paper,
                        border = BorderStroke(1.dp, colors.feedbackWrong.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { confirmReset = true }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = uiState.t("resetProgress"),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.feedbackWrong
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = colors.card,
            title = { Text(uiState.t("resetProgress"), color = colors.ink) },
            text = { Text(uiState.t("resetConfirm"), color = colors.soft) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmReset = false
                        onResetProgress()
                    }
                ) {
                    Text(uiState.t("resetProgress"), color = colors.feedbackWrong)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) {
                    Text(uiState.t("cancel"), color = colors.ink)
                }
            }
        )
    }
}

@Composable
private fun SettingsToggleRow(
    label: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = KokoroThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) colors.ink else colors.soft
        )
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = colors.action)
        )
    }
}

@Composable
private fun StepperRow(
    label: String,
    value: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.ink,
            modifier = Modifier.weight(1f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(onClick = onDecrement) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "-",
                    tint = colors.accent
                )
            }
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = colors.ink,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
            IconButton(onClick = onIncrement) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "+",
                    tint = colors.accent
                )
            }
        }
    }
}
