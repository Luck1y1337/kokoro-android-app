package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AudioPlaybackState
import com.example.data.RinAudioCatalog
import com.example.ui.KokoroUiState
import com.example.ui.components.JapaneseReadingText
import com.example.ui.components.KokoroBannerHeader
import com.example.ui.components.KokoroPanel
import com.example.ui.components.RinAudioPlayerBar
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.NotoSerifJpFamily

/**
 * Listening 2.0:
 * Real offline playback of all 20 bundled Rin MP3 clips (Rin · elevenlabs.io, noncommercial)
 * with play/pause/replay, 0.85x/1.0x speed toggle, live progress bar, and collapsible transcripts.
 */
@Composable
fun ListeningScreen(
    uiState: KokoroUiState,
    audioState: AudioPlaybackState,
    onToggleAudio: (String) -> Unit,
    onReplayAudio: (String) -> Unit,
    onSetAudioSpeed: (Float) -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val t = uiState::t
    val locale = uiState.prefs.locale
    val revealedTranscripts = remember { mutableStateMapOf<String, Boolean>() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.paper),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "listen_banner") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KokoroBannerHeader(
                    drawableRes = R.drawable.art_gate,
                    eyebrow = "Rin · elevenlabs.io · 20 MP3",
                    title = t("listen"),
                    subtitle = t("audioNotice"),
                    height = 152.dp
                )
            }
        }

        items(
            items = RinAudioCatalog.clips,
            key = { it.key }
        ) { clip ->
            val lesson = uiState.lessons.firstOrNull { it.slug == clip.lessonSlug }
            val example = lesson?.examples?.getOrNull(clip.exampleIndex)
            val showTranscript = revealedTranscripts[clip.key] == true

            KokoroPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (lesson != null) "${t("lesson")} ${lesson.order} · ${lesson.title.forLocale(locale)}"
                        else clip.key,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.accent
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = colors.paperSubtle,
                        border = BorderStroke(1.dp, colors.line),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .testTag("listen_transcript_${clip.key}")
                            .clickable {
                                revealedTranscripts[clip.key] = !showTranscript
                            }
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (showTranscript) t("hideTranscript") else t("showTranscript"),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.ink
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                RinAudioPlayerBar(
                    audioKey = clip.key,
                    audioState = audioState,
                    t = t,
                    onTogglePlay = onToggleAudio,
                    onReplay = onReplayAudio,
                    onSetSpeed = onSetAudioSpeed
                )

                AnimatedVisibility(visible = showTranscript) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        JapaneseReadingText(
                            text = example?.kanji ?: clip.text,
                            prefs = uiState.prefs,
                            latinOverride = example?.romaji,
                            fontSize = 19.sp,
                            fontFamily = NotoSerifJpFamily
                        )
                        if (example != null) {
                            Text(
                                text = example.meaning.forLocale(locale),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.soft
                            )
                        }
                    }
                }
            }
        }
    }
}
