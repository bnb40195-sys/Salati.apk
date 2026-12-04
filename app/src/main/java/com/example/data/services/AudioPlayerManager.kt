package com.example.data.services

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.example.data.models.Ayah
import com.example.data.models.Qari
import com.example.data.models.Surah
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
import java.io.File
import java.io.FileInputStream

data class PlaybackState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentTitle: String = "",
    val currentSubtitle: String = "",
    val currentUrl: String = "",
    val currentPositionMs: Int = 0,
    val durationMs: Int = 0,
    val errorMessage: String? = null,
    val isOfflinePlayback: Boolean = false
)

class AudioPlayerManager(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private var isPrepared: Boolean = false
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var progressJob: Job? = null

    private var offlineCacheManager: OfflineAudioCacheManager? = null
    private var smartVoiceManager: SmartVoiceManager? = null

    // Offline sequential Ayah-by-Ayah TTS recitation session
    private var isOfflineRecitationMode = false
    private var offlineSurah: Surah? = null
    private var offlineQari: Qari? = null
    private var offlineAyahs: List<Ayah> = emptyList()
    private var offlineAyahIndex: Int = 0

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    fun attachOfflineDependencies(
        cacheManager: OfflineAudioCacheManager,
        voiceManager: SmartVoiceManager
    ) {
        this.offlineCacheManager = cacheManager
        this.smartVoiceManager = voiceManager
    }

    fun playAudio(
        url: String,
        title: String,
        subtitle: String = "",
        onFallback: (() -> Unit)? = null
    ) {
        try {
            safeResetAndRelease()
            clearOfflineRecitationSession()

            val resolvedSource = offlineCacheManager?.resolveAnyUrl(url) ?: url
            val localFile = resolveLocalFile(resolvedSource)
            val isOfflineLocal = localFile != null
            val displaySubtitle = if (isOfflineLocal && !subtitle.contains("بدون نت")) {
                if (subtitle.isBlank()) "تشغيل محلي بدون نت ✓" else "$subtitle • بدون نت ✓"
            } else {
                subtitle
            }

            _playbackState.value = PlaybackState(
                isBuffering = !isOfflineLocal,
                currentTitle = title,
                currentSubtitle = displaySubtitle,
                currentUrl = resolvedSource,
                isOfflinePlayback = isOfflineLocal
            )

            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                if (localFile != null) {
                    FileInputStream(localFile).use { fis ->
                        setDataSource(fis.fd)
                    }
                } else if (resolvedSource.startsWith("content://") || resolvedSource.startsWith("file://")) {
                    setDataSource(context, android.net.Uri.parse(resolvedSource))
                } else {
                    setDataSource(resolvedSource)
                }

                setOnPreparedListener { mp ->
                    isPrepared = true
                    try {
                        mp.start()
                        _playbackState.value = _playbackState.value.copy(
                            isPlaying = true,
                            isBuffering = false,
                            durationMs = mp.duration.coerceAtLeast(0)
                        )
                        startProgressTracker()
                    } catch (e: Exception) {
                        Log.e("AudioPlayerManager", "Error starting playback after prepare", e)
                    }
                }
                setOnCompletionListener {
                    _playbackState.value = _playbackState.value.copy(
                        isPlaying = false,
                        currentPositionMs = 0
                    )
                    stopProgressTracker()
                    isPrepared = false
                }
                setOnErrorListener { mp, what, extra ->
                    Log.e("AudioPlayerManager", "MediaPlayer error: what=$what, extra=$extra")
                    isPrepared = false
                    try {
                        mp.reset()
                    } catch (_: Exception) {
                    }
                    _playbackState.value = _playbackState.value.copy(
                        isPlaying = false,
                        isBuffering = false,
                        errorMessage = "تم التحويل للتلاوة الصوتية بدون نت"
                    )
                    onFallback?.invoke()
                    true
                }
                prepareAsync()
            }
        } catch (e: Exception) {
            Log.e("AudioPlayerManager", "Exception playing audio", e)
            _playbackState.value = _playbackState.value.copy(
                isPlaying = false,
                isBuffering = false,
                errorMessage = "تم التحويل للتلاوة الصوتية بدون نت"
            )
            safeResetAndRelease()
            onFallback?.invoke()
        }
    }

    /**
     * Plays a full Surah offline Ayah-by-Ayah using the device's voice engine tuned to the selected Qari,
     * while exposing unified Play / Pause / Stop / Progress through playbackState.
     */
    fun playOfflineSurahRecitation(
        surah: Surah,
        qari: Qari,
        ayahs: List<Ayah>,
        startIndex: Int = 0
    ) {
        val voiceMgr = smartVoiceManager
        if (voiceMgr == null || ayahs.isEmpty()) return

        safeResetAndRelease()
        isOfflineRecitationMode = true
        offlineSurah = surah
        offlineQari = qari
        offlineAyahs = ayahs
        offlineAyahIndex = startIndex.coerceIn(0, ayahs.lastIndex)

        speakCurrentOfflineAyah()
    }

    private fun speakCurrentOfflineAyah() {
        val voiceMgr = smartVoiceManager ?: return
        val surah = offlineSurah ?: return
        val qari = offlineQari ?: return
        if (!isOfflineRecitationMode || offlineAyahIndex !in offlineAyahs.indices) {
            clearOfflineRecitationSession()
            _playbackState.value = PlaybackState()
            return
        }

        val ayah = offlineAyahs[offlineAyahIndex]
        val total = offlineAyahs.size
        val stepIndex = offlineAyahIndex

        _playbackState.value = PlaybackState(
            isPlaying = true,
            isBuffering = false,
            currentTitle = "سورة ${surah.nameAr} (الآية ${ayah.numberInSurah}/$total)",
            currentSubtitle = "${qari.nameAr} • تلاوة محلية بدون نت",
            currentUrl = "offline_tts://${qari.id}/${surah.number}/${ayah.numberInSurah}",
            currentPositionMs = stepIndex * 1000,
            durationMs = total * 1000,
            isOfflinePlayback = true
        )

        voiceMgr.reciteAyahOfflineWithVoice(
            ayahNumber = ayah.numberInSurah,
            ayahText = ayah.textAr,
            qariId = qari.id,
            speechRate = 0.85f
        ) {
            scope.launch {
                if (isOfflineRecitationMode && _playbackState.value.isPlaying) {
                    offlineAyahIndex++
                    if (offlineAyahIndex < offlineAyahs.size) {
                        speakCurrentOfflineAyah()
                    } else {
                        clearOfflineRecitationSession()
                        _playbackState.value = PlaybackState()
                    }
                }
            }
        }
    }

    fun togglePlayPause() {
        if (isOfflineRecitationMode) {
            val st = _playbackState.value
            if (st.isPlaying) {
                smartVoiceManager?.stop()
                _playbackState.value = st.copy(isPlaying = false)
            } else if (offlineSurah != null && offlineQari != null && offlineAyahs.isNotEmpty()) {
                speakCurrentOfflineAyah()
            }
            return
        }

        mediaPlayer?.let { mp ->
            if (isPrepared) {
                try {
                    if (mp.isPlaying) {
                        mp.pause()
                        _playbackState.value = _playbackState.value.copy(isPlaying = false)
                    } else {
                        mp.start()
                        _playbackState.value = _playbackState.value.copy(isPlaying = true)
                        startProgressTracker()
                    }
                } catch (e: Exception) {
                    Log.e("AudioPlayerManager", "Error toggling play/pause", e)
                }
            }
        }
    }

    fun seekTo(positionMs: Int) {
        if (isOfflineRecitationMode && offlineAyahs.isNotEmpty()) {
            val idx = (positionMs / 1000).coerceIn(0, offlineAyahs.lastIndex)
            offlineAyahIndex = idx
            if (_playbackState.value.isPlaying) {
                speakCurrentOfflineAyah()
            }
            return
        }

        if (isPrepared) {
            try {
                mediaPlayer?.seekTo(positionMs)
                _playbackState.value = _playbackState.value.copy(currentPositionMs = positionMs)
            } catch (e: Exception) {
                Log.e("AudioPlayerManager", "Error seeking", e)
            }
        }
    }

    fun stopAudio() {
        clearOfflineRecitationSession()
        safeResetAndRelease()
        _playbackState.value = PlaybackState()
    }

    private fun clearOfflineRecitationSession() {
        if (isOfflineRecitationMode) {
            isOfflineRecitationMode = false
            smartVoiceManager?.stop()
        }
        offlineSurah = null
        offlineQari = null
        offlineAyahs = emptyList()
        offlineAyahIndex = 0
    }

    private fun resolveLocalFile(source: String): File? {
        return when {
            source.startsWith("file://") -> {
                val path = android.net.Uri.parse(source).path ?: return null
                File(path).takeIf { it.exists() && it.isFile }
            }
            source.startsWith("/") -> {
                File(source).takeIf { it.exists() && it.isFile }
            }
            else -> null
        }
    }

    private fun safeResetAndRelease() {
        stopProgressTracker()
        try {
            mediaPlayer?.let { mp ->
                if (isPrepared && mp.isPlaying) {
                    try {
                        mp.stop()
                    } catch (e: Exception) {
                        Log.w("AudioPlayerManager", "Error stopping mp", e)
                    }
                }
                try {
                    mp.reset()
                } catch (e: Exception) {
                    Log.w("AudioPlayerManager", "Error resetting mp", e)
                }
                try {
                    mp.release()
                } catch (e: Exception) {
                    Log.w("AudioPlayerManager", "Error releasing mp", e)
                }
            }
        } catch (e: Exception) {
            Log.w("AudioPlayerManager", "General exception in safeResetAndRelease", e)
        } finally {
            mediaPlayer = null
            isPrepared = false
        }
    }

    private fun startProgressTracker() {
        stopProgressTracker()
        progressJob = scope.launch {
            while (isActive) {
                try {
                    mediaPlayer?.let { mp ->
                        if (isPrepared && mp.isPlaying) {
                            _playbackState.value = _playbackState.value.copy(
                                currentPositionMs = mp.currentPosition,
                                durationMs = mp.duration
                            )
                        }
                    }
                } catch (_: Exception) {
                    // MediaPlayer may be reset or released concurrently
                }
                delay(500)
            }
        }
    }

    private fun stopProgressTracker() {
        progressJob?.cancel()
        progressJob = null
    }

    fun release() {
        stopAudio()
    }
}
