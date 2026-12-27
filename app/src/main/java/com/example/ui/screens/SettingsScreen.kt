package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.CompanionChoice
import com.example.i18n.KokoroLocale
import com.example.ui.KokoroUiState
import com.example.ui.components.CompanionSwitcherCard
import com.example.ui.components.JapaneseReadingText
import com.example.ui.components.KokoroPanel
import com.example.ui.theme.GoldAction
import com.example.ui.theme.KokoroAccent
import com.example.ui.theme.KokoroIcons
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.NotoSerifJpFamily
import com.example.ui.theme.TealAction
import com.example.ui.theme.VermilionAction
import com.example.ui.theme.VioletAction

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
    onSetStudyBatchSize: (Int) -> Unit,
    onUpdateReminder: (Boolean, Int, Int) -> Unit,
    onOpenCollections: () -> Unit,
    onResetProgress: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val context = LocalContext.current
    val t = uiState::t
    var confirmReset by remember { mutableStateOf(false) }
    var notificationDeniedNotice by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            notificationDeniedNotice = false
            onUpdateReminder(true, uiState.prefs.reminderHour, uiState.prefs.reminderMinute)
        } else {
            notificationDeniedNotice = true
            onUpdateReminder(false, uiState.prefs.reminderHour, uiState.prefs.reminderMinute)
        }
    }

    fun toggleReminder() {
        val nextEnabled = !uiState.prefs.reminderEnabled
        if (!nextEnabled) {
            notificationDeniedNotice = false
            onUpdateReminder(false, uiState.prefs.reminderHour, uiState.prefs.reminderMinute)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        notificationDeniedNotice = false
        onUpdateReminder(true, uiState.prefs.reminderHour, uiState.prefs.reminderMinute)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.paper),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "settings_title") {
            Text(
                text = t("settings"),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.ink,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            )
        }

        // Language
        item(key = "settings_lang") {
            KokoroPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Text(
                    text = t("language"),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        KokoroLocale.RU to "Русский",
                        KokoroLocale.UZ to "O‘zbekcha",
                        KokoroLocale.EN to "English"
                    ).forEach { (loc, label) ->
                        val active = uiState.prefs.locale == loc
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) colors.action else colors.paperSubtle,
                            border = BorderStroke(1.dp, if (active) colors.action else colors.line),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .testTag("lang_${loc.code}")
                                .clickable { onSetLocale(loc) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) Color.White else colors.ink
                                )
                            }
                        }
                    }
                }
            }
        }

        // Theme & 4 Visual Accents
        item(key = "settings_theme") {
            KokoroPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Text(
                    text = t("theme"),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingToggleRow(
                    label = if (uiState.prefs.dark) t("dark") else t("light"),
                    checked = uiState.prefs.dark,
                    tag = "settings_dark_switch",
                    onToggle = onToggleDark
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = t("accent"),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.soft
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        KokoroAccent.RED to VermilionAction,
                        KokoroAccent.TEAL to TealAction,
                        KokoroAccent.GOLD to GoldAction,
                        KokoroAccent.VIOLET to VioletAction
                    ).forEach { (accent, swatch) ->
                        val active = uiState.prefs.accent == accent
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) colors.tint else colors.paperSubtle,
                            border = BorderStroke(
                                if (active) 2.dp else 1.dp,
                                if (active) swatch else colors.line
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .testTag("accent_${accent.key}")
                                .clickable { onSetAccent(accent) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Reading display & live preview
        item(key = "settings_reading") {
            KokoroPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Text(
                    text = t("reading"),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.paperSubtle,
                    border = BorderStroke(1.dp, colors.line),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(14.dp)) {
                        JapaneseReadingText(
                            text = "私は学生です。",
                            prefs = uiState.prefs,
                            fontSize = 22.sp,
                            fontFamily = NotoSerifJpFamily
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                SettingToggleRow(
                    label = t("furigana"),
                    checked = uiState.prefs.showFurigana,
                    tag = "settings_furigana_switch",
                    onToggle = onToggleFurigana
                )
                HorizontalDivider(color = colors.line)
                SettingToggleRow(
                    label = t("romaji"),
                    checked = uiState.prefs.showRomaji,
                    tag = "settings_romaji_switch",
                    onToggle = onToggleRomaji
                )
                HorizontalDivider(color = colors.line)
                SettingToggleRow(
                    label = t("kanaOnly"),
                    checked = uiState.prefs.kanaOnly,
                    tag = "settings_kana_only_switch",
                    onToggle = onToggleKanaOnly
                )
                HorizontalDivider(color = colors.line)
                SettingToggleRow(
                    label = t("reduceMotion"),
                    checked = uiState.prefs.reduceMotion,
                    tag = "settings_reduce_motion",
                    onToggle = onToggleReduceMotion
                )
            }
        }

        // Companion switcher
        item(key = "settings_companion") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                CompanionSwitcherCard(
                    selected = uiState.prefs.friend,
                    t = t,
                    onSelect = onSelectFriend
                )
            }
        }

        // Daily study limits & Study Batch size
        item(key = "settings_limits") {
            KokoroPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Text(
                    text = t("dailyGoals"),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink
                )
                Spacer(modifier = Modifier.height(6.dp))
                StepperRow(
                    label = t("dailyTarget"),
                    value = "${uiState.prefs.dailyTarget}",
                    onDecrement = { onSetDailyTarget(uiState.prefs.dailyTarget - 1) },
                    onIncrement = { onSetDailyTarget(uiState.prefs.dailyTarget + 1) }
                )
                HorizontalDivider(color = colors.line)
                StepperRow(
                    label = t("dailyNewLimit"),
                    value = "${uiState.prefs.dailyNewLimit}",
                    onDecrement = { onSetDailyNewLimit(uiState.prefs.dailyNewLimit - 1) },
                    onIncrement = { onSetDailyNewLimit(uiState.prefs.dailyNewLimit + 1) }
                )
                HorizontalDivider(color = colors.line)
                StepperRow(
                    label = t("dailyReviewLimit"),
                    value = "${uiState.prefs.dailyReviewLimit}",
                    onDecrement = { onSetDailyReviewLimit(uiState.prefs.dailyReviewLimit - 5) },
                    onIncrement = { onSetDailyReviewLimit(uiState.prefs.dailyReviewLimit + 5) }
                )
                HorizontalDivider(color = colors.line)
                StepperRow(
                    label = t("studyBatchSizeLabel"),
                    value = "${uiState.prefs.studyBatchSize}",
                    onDecrement = { onSetStudyBatchSize(uiState.prefs.studyBatchSize - 1) },
                    onIncrement = { onSetStudyBatchSize(uiState.prefs.studyBatchSize + 1) }
                )
            }
        }

        // Local Daily Study Reminder (Play-Policy compliant, AlarmManager inexact repeating)
        item(key = "settings_reminder") {
            KokoroPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = KokoroIcons.Notifications,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = t("studyReminderTitle"),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.ink
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                SettingToggleRow(
                    label = t("studyReminderEnable"),
                    checked = uiState.prefs.reminderEnabled,
                    tag = "settings_reminder_switch",
                    onToggle = { toggleReminder() }
                )
                if (uiState.prefs.reminderEnabled) {
                    HorizontalDivider(color = colors.line)
                    StepperRow(
                        label = t("reminderHourLabel"),
                        value = "%02d:%02d".format(uiState.prefs.reminderHour, uiState.prefs.reminderMinute),
                        onDecrement = {
                            val nextH = (uiState.prefs.reminderHour + 23) % 24
                            onUpdateReminder(true, nextH, uiState.prefs.reminderMinute)
                        },
                        onIncrement = {
                            val nextH = (uiState.prefs.reminderHour + 1) % 24
                            onUpdateReminder(true, nextH, uiState.prefs.reminderMinute)
                        }
                    )
                }
                if (notificationDeniedNotice) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = t("notificationPermissionDenied"),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.feedbackWrong
                    )
                }
            }
        }

        // Collections & Local Backup shortcut
        item(key = "settings_backup") {
            KokoroPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .testTag("settings_open_collections")
                        .clickable(onClick = onOpenCollections),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = KokoroIcons.Folder,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = t("collectionsAndBackup"),
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.ink
                            )
                            Text(
                                text = t("collectionsBackupSub"),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.soft
                            )
                        }
                    }
                    Icon(
                        imageVector = KokoroIcons.ChevronRight,
                        contentDescription = null,
                        tint = colors.soft,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // About, Honest Local Mode Disclosure, SM-2 Scheduler Info, Audio Attribution & Reset
        item(key = "settings_about_reset") {
            KokoroPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Text(
                    text = "KOKORO 4.7 · AWAKENING",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.ink
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = t("demoNotice"),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.soft
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = t("srsExperimentalNote"),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.soft
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = t("audioNotice"),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.soft
                )
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = colors.feedbackWrong.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, colors.feedbackWrong.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .testTag("settings_reset_progress")
                        .clickable { confirmReset = true }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = t("resetProgress"),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = colors.feedbackWrong
                        )
                    }
                }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = colors.card,
            titleContentColor = colors.ink,
            textContentColor = colors.soft,
            title = { Text(t("resetProgress")) },
            text = { Text(t("resetConfirm")) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmReset = false
                        onResetProgress()
                    }
                ) {
                    Text(t("resetProgress"), color = colors.feedbackWrong)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) {
                    Text(t("cancel"), color = colors.ink)
                }
            }
        )
    }
}

@Composable
private fun SettingToggleRow(
    label: String,
    checked: Boolean,
    tag: String,
    onToggle: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable(onClick = onToggle)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.ink,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            modifier = Modifier.testTag(tag)
        )
    }
}

@Composable
private fun StepperRow(
    label: String,
    value: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.ink,
            modifier = Modifier.weight(1f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(onClick = onDecrement) {
                Icon(
                    imageVector = KokoroIcons.Remove,
                    contentDescription = "-",
                    tint = colors.ink
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = colors.accent
            )
            IconButton(onClick = onIncrement) {
                Icon(
                    imageVector = KokoroIcons.Add,
                    contentDescription = "+",
                    tint = colors.ink
                )
            }
        }
    }
}
