package com.example.data

import android.content.Context
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import androidx.annotation.RawRes
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class AudioPlaybackState(
    val activeKey: String? = null,
    val isPlaying: Boolean = false,
    val progress: Float = 0f,
    val speed: Float = 1.0f,
    val error: Boolean = false
)

/**
 * Offline MediaPlayer wrapper for the 20 bundled Rin MP3 speech clips (Rin · elevenlabs.io,
 * noncommercial free-plan demo license). Supports play/pause/replay and 0.85x / 1.0x speeds.
 */
class RinAudioPlayer(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    @RawRes
    fun rawResForKey(key: String): Int? = RAW_BY_KEY[key]

    fun hasClip(key: String): Boolean = RAW_BY_KEY.containsKey(key)

    fun setSpeed(newSpeed: Float) {
        val clamped = if (newSpeed < 0.92f) 0.85f else 1.0f
        _state.value = _state.value.copy(speed = clamped)
        val mp = mediaPlayer ?: return
        applySpeed(mp, clamped)
    }

    fun togglePlay(key: String) {
        val current = _state.value
        val mp = mediaPlayer
        if (current.activeKey == key && mp != null) {
            if (current.isPlaying) {
                runCatching { mp.pause() }
                progressJob?.cancel()
                _state.value = current.copy(isPlaying = false)
            } else {
                applySpeed(mp, current.speed)
                runCatching { mp.start() }
                _state.value = current.copy(isPlaying = true)
                startProgressLoop()
            }
            return
        }
        playFromStart(key)
    }

    fun replay(key: String) {
        playFromStart(key)
    }

    private fun playFromStart(key: String) {
        val resId = RAW_BY_KEY[key] ?: return
        stopInternal(resetKey = false)
        val speed = _state.value.speed
        try {
            val mp = MediaPlayer.create(context.applicationContext, resId)
            if (mp == null) {
                _state.value = _state.value.copy(activeKey = key, isPlaying = false, error = true)
                return
            }
            mediaPlayer = mp
            mp.setOnCompletionListener {
                progressJob?.cancel()
                _state.value = _state.value.copy(isPlaying = false, progress = 1f)
            }
            applySpeed(mp, speed)
            mp.start()
            _state.value = AudioPlaybackState(
                activeKey = key,
                isPlaying = true,
                progress = 0f,
                speed = speed,
                error = false
            )
            startProgressLoop()
        } catch (_: Throwable) {
            stopInternal(resetKey = false)
            _state.value = _state.value.copy(activeKey = key, isPlaying = false, error = true)
        }
    }

    private fun applySpeed(mp: MediaPlayer, speed: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                val params = PlaybackParams().setSpeed(speed)
                mp.playbackParams = params
            }
        }
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val mp = mediaPlayer ?: break
                val playing = runCatching { mp.isPlaying }.getOrDefault(false)
                if (!playing) break
                val dur = runCatching { mp.duration }.getOrDefault(0).coerceAtLeast(1)
                val pos = runCatching { mp.currentPosition }.getOrDefault(0)
                _state.value = _state.value.copy(
                    isPlaying = true,
                    progress = (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                )
                delay(60L)
            }
        }
    }

    fun stop() {
        stopInternal(resetKey = true)
    }

    private fun stopInternal(resetKey: Boolean) {
        progressJob?.cancel()
        progressJob = null
        mediaPlayer?.let { mp ->
            runCatching {
                if (mp.isPlaying) mp.stop()
            }
            runCatching { mp.release() }
        }
        mediaPlayer = null
        _state.value = _state.value.copy(
            activeKey = if (resetKey) null else _state.value.activeKey,
            isPlaying = false,
            progress = 0f
        )
    }

    fun release() {
        stopInternal(resetKey = true)
    }

    companion object {
        val RAW_BY_KEY: Map<String, Int> = mapOf(
            "introductions-0" to R.raw.voice_introductions_0,
            "introductions-1" to R.raw.voice_introductions_1,
            "things-0" to R.raw.voice_things_0,
            "things-1" to R.raw.voice_things_1,
            "cafe-0" to R.raw.voice_cafe_0,
            "cafe-1" to R.raw.voice_cafe_1,
            "hours-0" to R.raw.voice_hours_0,
            "hours-1" to R.raw.voice_hours_1,
            "travel-0" to R.raw.voice_travel_0,
            "travel-1" to R.raw.voice_travel_1,
            "meals-0" to R.raw.voice_meals_0,
            "meals-1" to R.raw.voice_meals_1,
            "gifts-0" to R.raw.voice_gifts_0,
            "gifts-1" to R.raw.voice_gifts_1,
            "town-0" to R.raw.voice_town_0,
            "town-1" to R.raw.voice_town_1,
            "hobbies-0" to R.raw.voice_hobbies_0,
            "hobbies-1" to R.raw.voice_hobbies_1,
            "location-0" to R.raw.voice_location_0,
            "location-1" to R.raw.voice_location_1
        )
    }
}
