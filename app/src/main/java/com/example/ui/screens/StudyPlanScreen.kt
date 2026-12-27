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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.core.content.ContextCompat
import com.example.R
import com.example.domain.SrsScheduler
import com.example.domain.StudyPlanEngine
import com.example.domain.StudySessionMode
import com.example.i18n.KokoroStrings
import com.example.ui.KokoroUiState
import com.example.ui.components.KokoroBannerHeader
import com.example.ui.components.KokoroPanel
import com.example.ui.theme.KokoroIcons
import com.example.ui.theme.KokoroThemeTokens

/**
 * Adaptive Daily Study Plan & Reminder Hub (KOKORO 4.7):
 * - 5 session modes: 5m Quick, 15m Standard, 30m Intensive, Review Only, Difficult Only
 * - Builds real actionable study steps from due SRS cards, current lesson, grammar mastery, writing & difficult words
 * - Integrates Play-Policy-compliant local daily reminder scheduling
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudyPlanScreen(
    uiState: KokoroUiState,
    onNavigateRoute: (String) -> Unit,
    onUpdateReminder: (Boolean, Int, Int) -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val context = LocalContext.current
    val t = uiState::t
    val locale = uiState.prefs.locale

    var selectedMode by remember { mutableStateOf(StudySessionMode.STANDARD_15) }
    var permissionDeniedNotice by remember { mutableStateOf(false) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedNotice = false
            onUpdateReminder(true, uiState.prefs.reminderHour, uiState.prefs.reminderMinute)
        } else {
            permissionDeniedNotice = true
            onUpdateReminder(false, uiState.prefs.reminderHour, uiState.prefs.reminderMinute)
        }
    }

    fun toggleReminder() {
        val nextEnabled = !uiState.prefs.reminderEnabled
        if (!nextEnabled) {
            permissionDeniedNotice = false
            onUpdateReminder(false, uiState.prefs.reminderHour, uiState.prefs.reminderMinute)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        permissionDeniedNotice = false
        onUpdateReminder(true, uiState.prefs.reminderHour, uiState.prefs.reminderMinute)
    }

    val dueCount = remember(uiState.allWords, uiState.srsCardsByKey, uiState.reviewEvents, uiState.prefs) {
        SrsScheduler.dueQueue(
            words = uiState.allWords,
            cardsByKey = uiState.srsCardsByKey,
            events = uiState.reviewEvents,
            prefs = uiState.prefs,
            nowMs = System.currentTimeMillis()
        ).size
    }

    val steps = remember(
        selectedMode,
        uiState.currentLesson,
        uiState.creditsByQuestionId,
        uiState.reviewedWordIds,
        dueCount,
        uiState.difficultWords.size,
        uiState.grammarMasteryById,
        uiState.completedWritingKana.size,
        uiState.prefs
    ) {
        StudyPlanEngine.buildPlan(
            mode = selectedMode,
            currentLesson = uiState.currentLesson,
            currentLessonStats = uiState.statsFor(uiState.currentLesson),
            dueCount = dueCount,
            difficultCount = uiState.difficultWords.size,
            grammarMastery = uiState.grammarMasteryById,
            writingMasteredCount = uiState.completedWritingKana.size,
            prefs = uiState.prefs
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.paper),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "study_plan_banner") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                KokoroBannerHeader(
                    drawableRes = R.drawable.art_fuji,
                    eyebrow = KokoroStrings.pluralMinutes(selectedMode.minutes, locale),
                    title = t("studyPlan"),
                    subtitle = t("studyPlanSub"),
                    height = 148.dp
                )
            }
        }

        // Mode picker
        item(key = "study_plan_modes") {
            KokoroPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Text(
                    text = t("chooseSessionMode"),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudySessionMode.entries.forEach { mode ->
                        val active = selectedMode == mode
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) colors.action else colors.paperSubtle,
                            border = BorderStroke(1.dp, if (active) colors.action else colors.line),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .testTag("study_plan_mode_${mode.key}")
                                .clickable { selectedMode = mode }
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = t(mode.labelKey),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) Color.White else colors.ink
                                )
                            }
                        }
                    }
                }
            }
        }

        // Actionable plan steps
        item(key = "study_plan_steps") {
            KokoroPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Text(
                    text = t("todaySessionSteps"),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    steps.forEachIndexed { idx, step ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (step.completed) colors.feedbackRight.copy(alpha = 0.08f) else colors.paperSubtle,
                            border = BorderStroke(
                                1.dp,
                                if (step.completed) colors.feedbackRight.copy(alpha = 0.45f) else colors.line
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 60.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .testTag("study_plan_step_${step.id}")
                                .clickable { onNavigateRoute(step.targetRoute) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (step.completed) colors.feedbackRight else colors.accent.copy(alpha = 0.14f),
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (step.completed) {
                                            Icon(
                                                imageVector = KokoroIcons.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        } else {
                                            Text(
                                                text = "${idx + 1}",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                                color = colors.accent
                                            )
                                        }
                                    }
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = t(step.titleKey),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.ink
                                    )
                                    Text(
                                        text = "${step.detail} · ${step.minutes} ${t("minShort")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.soft
                                    )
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
                }
            }
        }

        // Daily Local Study Reminder card
        item(key = "study_plan_reminder") {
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clickable { toggleReminder() },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = t("studyReminderEnable"),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.ink,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = uiState.prefs.reminderEnabled,
                        onCheckedChange = { toggleReminder() },
                        modifier = Modifier.testTag("study_plan_reminder_switch")
                    )
                }
                if (uiState.prefs.reminderEnabled) {
                    HorizontalDivider(color = colors.line)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = t("reminderHourLabel"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.ink
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    val nextH = (uiState.prefs.reminderHour + 23) % 24
                                    onUpdateReminder(true, nextH, uiState.prefs.reminderMinute)
                                }
                            ) {
                                Icon(
                                    imageVector = KokoroIcons.Remove,
                                    contentDescription = "-",
                                    tint = colors.ink
                                )
                            }
                            Text(
                                text = "%02d:%02d".format(uiState.prefs.reminderHour, uiState.prefs.reminderMinute),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.accent
                            )
                            IconButton(
                                onClick = {
                                    val nextH = (uiState.prefs.reminderHour + 1) % 24
                                    onUpdateReminder(true, nextH, uiState.prefs.reminderMinute)
                                }
                            ) {
                                Icon(
                                    imageVector = KokoroIcons.Add,
                                    contentDescription = "+",
                                    tint = colors.ink
                                )
                            }
                        }
                    }
                }
                if (permissionDeniedNotice) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = t("notificationPermissionDenied"),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.feedbackWrong
                    )
                }
            }
        }
    }
}
