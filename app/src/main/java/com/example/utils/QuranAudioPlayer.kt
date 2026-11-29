package com.example.utils

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import com.example.data.model.AyahItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val surahNumber: Int = 0,
    val surahTitle: String = "",
    val ayahInSurah: Int = 0,
    val globalAyah: Int = 0,
    val reciterId: String = "ar.alafasy",
    val speed: Float = 1.0f,
    val repeatPerAyah: Int = 1,
    val continueNextSurah: Boolean = true,
    val sleepTimerEndMs: Long? = null,
    val error: String? = null
)

object QuranAudioPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var sleepJob: Job? = null

    private var playlist: List<AyahItem> = emptyList()
    private var currentIndex: Int = 0
    private var currentRepeatLeft: Int = 1
    private var onRequestNextSurah: ((Int) -> Unit)? = null

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    val reciters = listOf(
        "ar.alafasy" to "Mishary Rashid Alafasy",
        "ar.abdulbasitmurattal" to "Abdul Basit (Murattal)",
        "ar.abdurrahmaansudais" to "Abdur-Rahman As-Sudais",
        "ar.husary" to "Mahmoud Khalil Al-Husary"
    )

    fun playSurahAyahs(
        surahNumber: Int,
        surahTitle: String,
        ayahs: List<AyahItem>,
        startAyahNumber: Int = 1,
        reciterId: String = _state.value.reciterId,
        onNextSurah: ((Int) -> Unit)? = null
    ) {
        if (ayahs.isEmpty()) return
        playlist = ayahs
        onRequestNextSurah = onNextSurah
        val idx = ayahs.indexOfFirst { it.numberInSurah == startAyahNumber }.coerceAtLeast(0)
        currentIndex = idx
        currentRepeatLeft = _state.value.repeatPerAyah
        _state.value = _state.value.copy(
            surahNumber = surahNumber,
            surahTitle = surahTitle,
            reciterId = reciterId,
            error = null
        )
        playCurrent()
    }

    private fun playCurrent() {
        val item = playlist.getOrNull(currentIndex) ?: return
        val reciter = _state.value.reciterId
        val url = "https://cdn.islamic.network/quran/audio/128/$reciter/${item.globalNumber}.mp3"

        releasePlayerOnly()
        _state.value = _state.value.copy(
            isBuffering = true,
            isPlaying = false,
            ayahInSurah = item.numberInSurah,
            globalAyah = item.globalNumber,
            error = null
        )

        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { player ->
                    runCatching {
                        player.playbackParams = PlaybackParams().setSpeed(_state.value.speed)
                    }
                    player.start()
                    _state.value = _state.value.copy(isBuffering = false, isPlaying = true)
                }
                setOnCompletionListener {
                    handleAyahCompleted()
                }
                setOnErrorListener { _, _, _ ->
                    _state.value = _state.value.copy(
                        isBuffering = false,
                        isPlaying = false,
                        error = "Audio unavailable offline or connection failed."
                    )
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        }.onFailure {
            _state.value = _state.value.copy(
                isBuffering = false,
                isPlaying = false,
                error = "Could not start Quran audio stream."
            )
        }
    }

    private fun handleAyahCompleted() {
        if (currentRepeatLeft > 1) {
            currentRepeatLeft--
            playCurrent()
            return
        }
        currentRepeatLeft = _state.value.repeatPerAyah
        if (currentIndex + 1 < playlist.size) {
            currentIndex++
            playCurrent()
        } else if (_state.value.continueNextSurah && _state.value.surahNumber in 1..113) {
            onRequestNextSurah?.invoke(_state.value.surahNumber + 1)
        } else {
            _state.value = _state.value.copy(isPlaying = false, isBuffering = false)
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer
        if (mp != null) {
            if (mp.isPlaying) {
                mp.pause()
                _state.value = _state.value.copy(isPlaying = false)
            } else {
                mp.start()
                _state.value = _state.value.copy(isPlaying = true)
            }
        } else if (playlist.isNotEmpty()) {
            playCurrent()
        }
    }

    fun skipNext() {
        if (currentIndex + 1 < playlist.size) {
            currentIndex++
            currentRepeatLeft = _state.value.repeatPerAyah
            playCurrent()
        }
    }

    fun skipPrev() {
        if (currentIndex > 0) {
            currentIndex--
            currentRepeatLeft = _state.value.repeatPerAyah
            playCurrent()
        }
    }

    fun setSpeed(speed: Float) {
        _state.value = _state.value.copy(speed = speed)
        runCatching {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.playbackParams = PlaybackParams().setSpeed(speed)
                }
            }
        }
    }

    fun setRepeatPerAyah(repeat: Int) {
        _state.value = _state.value.copy(repeatPerAyah = repeat.coerceIn(1, 20))
        currentRepeatLeft = _state.value.repeatPerAyah
    }

    fun setReciter(reciterId: String) {
        val wasPlaying = _state.value.isPlaying || _state.value.isBuffering
        _state.value = _state.value.copy(reciterId = reciterId)
        if (wasPlaying && playlist.isNotEmpty()) {
            playCurrent()
        }
    }

    fun setContinueNextSurah(enabled: Boolean) {
        _state.value = _state.value.copy(continueNextSurah = enabled)
    }

    fun setSleepTimerMinutes(minutes: Int?) {
        sleepJob?.cancel()
        if (minutes == null || minutes <= 0) {
            _state.value = _state.value.copy(sleepTimerEndMs = null)
            return
        }
        val endMs = System.currentTimeMillis() + minutes * 60_000L
        _state.value = _state.value.copy(sleepTimerEndMs = endMs)
        sleepJob = scope.launch {
            delay(minutes * 60_000L)
            stop()
        }
    }

    fun stop() {
        sleepJob?.cancel()
        releasePlayerOnly()
        _state.value = _state.value.copy(
            isPlaying = false,
            isBuffering = false,
            surahNumber = 0,
            ayahInSurah = 0,
            sleepTimerEndMs = null
        )
    }

    private fun releasePlayerOnly() {
        runCatching {
            mediaPlayer?.reset()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }
}
