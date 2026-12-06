package com.example.data.services

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import com.example.data.local.AppPreferences
import com.example.data.models.ArabicReaderFormatter
import com.example.data.models.ReaderContentDomain
import com.example.data.models.ReaderPlayableItem
import com.example.data.models.ReaderVoicesCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale

data class BackgroundReaderUiState(
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val isBuffering: Boolean = false,
    val domain: ReaderContentDomain = ReaderContentDomain.ATHKAR,
    val queue: List<ReaderPlayableItem> = emptyList(),
    val currentIndex: Int = 0,
    val segments: List<String> = emptyList(),
    val currentSegmentIndex: Int = 0,
    val currentRepeatIteration: Int = 1,
    val repeatTarget: Int = 1,
    val playbackSpeed: Float = 1.0f,
    val selectedVoiceId: String = ReaderVoicesCatalog.DEFAULT_VOICE_ID,
    val backgroundPlayEnabled: Boolean = true,
    val activeWordStart: Int = -1,
    val activeWordEnd: Int = -1,
    val progressFraction: Float = 0f
) {
    val currentItem: ReaderPlayableItem?
        get() = queue.getOrNull(currentIndex)

    val currentSegmentText: String
        get() = segments.getOrNull(currentSegmentIndex) ?: currentItem?.textAr.orEmpty()
}

class BackgroundReaderController(
    private val context: Context,
    private val appPreferences: AppPreferences,
    private val smartVoiceManager: SmartVoiceManager,
    private val audioPlayerManager: AudioPlayerManager,
    private val offlineAudioCacheManager: OfflineAudioCacheManager? = null
) {
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private var mediaPlayer: MediaPlayer? = null
    private var isMediaPrepared = false
    private var quranAyahStreamIndex = 0
    private var activeQuranAyahUrls: List<String> = emptyList()

    private var fallbackHighlightJob: Job? = null

    private val _state = MutableStateFlow(
        BackgroundReaderUiState(
            selectedVoiceId = appPreferences.readerVoiceId.value,
            playbackSpeed = appPreferences.readerSpeechSpeed.value,
            backgroundPlayEnabled = appPreferences.readerBackgroundPlayEnabled.value
        )
    )
    val state: StateFlow<BackgroundReaderUiState> = _state.asStateFlow()

    init {
        BackgroundReaderActionReceiver.onActionReceived = { action ->
            scope.launch {
                when (action) {
                    BackgroundReaderActionReceiver.ACTION_PREVIOUS -> previousItem()
                    BackgroundReaderActionReceiver.ACTION_PLAY_PAUSE -> togglePlayPause()
                    BackgroundReaderActionReceiver.ACTION_NEXT -> nextItem()
                    BackgroundReaderActionReceiver.ACTION_STOP -> stopAndDismiss()
                }
            }
        }
    }

    fun openQueue(
        items: List<ReaderPlayableItem>,
        startIndex: Int = 0,
        autoPlay: Boolean = false
    ) {
        if (items.isEmpty()) return
        val clamped = startIndex.coerceIn(0, items.lastIndex)
        val item = items[clamped]
        val segments = ArabicReaderFormatter.splitIntoPlayableSegments(item.textAr)
        stopPlaybackInternals()
        _state.update {
            it.copy(
                isPlaying = false,
                isPaused = false,
                isBuffering = false,
                domain = item.domain,
                queue = items,
                currentIndex = clamped,
                segments = segments,
                currentSegmentIndex = 0,
                currentRepeatIteration = 1,
                repeatTarget = item.targetRepeat.coerceAtLeast(1),
                activeWordStart = -1,
                activeWordEnd = -1,
                progressFraction = 0f
            )
        }
        if (autoPlay) {
            playCurrent()
        }
    }

    fun selectItemAtIndex(index: Int, autoPlay: Boolean = _state.value.isPlaying) {
        val q = _state.value.queue
        if (q.isEmpty()) return
        val clamped = index.coerceIn(0, q.lastIndex)
        val item = q[clamped]
        val segments = ArabicReaderFormatter.splitIntoPlayableSegments(item.textAr)
        stopPlaybackInternals()
        _state.update {
            it.copy(
                isPlaying = false,
                isPaused = false,
                isBuffering = false,
                domain = item.domain,
                currentIndex = clamped,
                segments = segments,
                currentSegmentIndex = 0,
                currentRepeatIteration = 1,
                repeatTarget = item.targetRepeat.coerceAtLeast(1),
                activeWordStart = -1,
                activeWordEnd = -1,
                progressFraction = 0f
            )
        }
        if (autoPlay) {
            playCurrent()
        } else {
            syncNotificationIfActive()
        }
    }

    fun togglePlayPause() {
        val st = _state.value
        if (st.queue.isEmpty()) return
        if (st.isPlaying) {
            pause()
        } else {
            playCurrent()
        }
    }

    fun playCurrent() {
        val st = _state.value
        val item = st.currentItem ?: return
        smartVoiceManager.stop()
        audioPlayerManager.stopAudio()

        val segment = st.currentSegmentText
        if (segment.isBlank()) return

        _state.update { it.copy(isPlaying = true, isPaused = false) }
        syncNotification()

        val voice = ReaderVoicesCatalog.getVoiceById(st.selectedVoiceId)
        val mapping = if (item.surahNumber != null && item.ayahNumbers.isNotEmpty()) {
            item.surahNumber to item.ayahNumbers
        } else {
            ArabicReaderFormatter.detectQuranicAyahMapping("${item.titleAr} ${item.citationAr} ${item.textAr}")
        }

        if (st.currentSegmentIndex == 0 && mapping != null) {
            if (voice.everyAyahFolder != null) {
                val surah3 = String.format(Locale.US, "%03d", mapping.first)
                val urls = mapping.second.map { ayahNum ->
                    val ayah3 = String.format(Locale.US, "%03d", ayahNum)
                    val remote = "https://everyayah.com/data/${voice.everyAyahFolder}/$surah3$ayah3.mp3"
                    offlineAudioCacheManager?.resolveAyahSource(
                        folder = voice.everyAyahFolder,
                        surahNumber = mapping.first,
                        ayahNumber = ayahNum,
                        remoteUrl = remote
                    ) ?: remote
                }
                if (urls.isNotEmpty()) {
                    playQuranAyahStreamSequence(urls, segment, st.playbackSpeed)
                    return
                }
            } else if (voice.id == "abdelaziz_suhaim") {
                val surah3 = String.format(Locale.US, "%03d", mapping.first)
                val remote = "https://server16.mp3quran.net/a_sihim/Rewayat-Warsh-A-n-Nafi/$surah3.mp3"
                playQuranAyahStreamSequence(listOf(remote), segment, st.playbackSpeed)
                return
            }
        }

        startSilentWordHighlighter(segment, voice.ttsRateMultiplier * st.playbackSpeed)
    }

    fun pause() {
        stopPlaybackInternals()
        _state.update {
            it.copy(
                isPlaying = false,
                isPaused = true,
                isBuffering = false
            )
        }
        syncNotificationIfActive()
    }

    fun restartCurrentItem() {
        val st = _state.value
        val item = st.currentItem ?: return
        val wasPlaying = st.isPlaying
        stopPlaybackInternals()
        _state.update {
            it.copy(
                segments = ArabicReaderFormatter.splitIntoPlayableSegments(item.textAr),
                currentSegmentIndex = 0,
                currentRepeatIteration = 1,
                activeWordStart = -1,
                activeWordEnd = -1,
                progressFraction = 0f,
                isPlaying = false,
                isPaused = false
            )
        }
        if (wasPlaying || st.isPaused) {
            playCurrent()
        }
    }

    fun nextItem() {
        val st = _state.value
        if (st.queue.isEmpty()) return
        val nextIdx = if (st.currentIndex < st.queue.lastIndex) st.currentIndex + 1 else 0
        selectItemAtIndex(nextIdx, autoPlay = true)
    }

    fun previousItem() {
        val st = _state.value
        if (st.queue.isEmpty()) return
        val prevIdx = if (st.currentIndex > 0) st.currentIndex - 1 else st.queue.lastIndex
        selectItemAtIndex(prevIdx, autoPlay = true)
    }

    fun setVoice(voiceId: String) {
        appPreferences.setReaderVoiceId(voiceId)
        val wasPlaying = _state.value.isPlaying
        _state.update { it.copy(selectedVoiceId = voiceId) }
        if (wasPlaying) {
            playCurrent()
        } else {
            syncNotificationIfActive()
        }
    }

    fun cycleSpeed(): Float {
        val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f)
        val current = _state.value.playbackSpeed
        val idx = speeds.indexOfFirst { kotlin.math.abs(it - current) < 0.05f }
        val next = speeds[(idx + 1) % speeds.size]
        setSpeed(next)
        return next
    }

    fun setSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.75f, 1.5f)
        appPreferences.setReaderSpeechSpeed(clamped)
        val wasPlaying = _state.value.isPlaying
        _state.update { it.copy(playbackSpeed = clamped) }
        if (wasPlaying) {
            playCurrent()
        }
    }

    fun cycleRepeatTarget(): Int {
        val options = listOf(1, 3, 7, 33)
        val current = _state.value.repeatTarget
        val idx = options.indexOf(current)
        val next = if (idx >= 0) options[(idx + 1) % options.size] else 1
        _state.update { it.copy(repeatTarget = next, currentRepeatIteration = 1) }
        return next
    }

    fun setBackgroundPlayEnabled(enabled: Boolean) {
        appPreferences.setReaderBackgroundPlayEnabled(enabled)
        _state.update { it.copy(backgroundPlayEnabled = enabled) }
        if (!enabled) {
            BackgroundReaderService.stop(context)
        } else if (_state.value.isPlaying || _state.value.isPaused) {
            syncNotification()
        }
    }

    fun stopAndDismiss() {
        stopPlaybackInternals()
        _state.update {
            it.copy(
                isPlaying = false,
                isPaused = false,
                isBuffering = false,
                activeWordStart = -1,
                activeWordEnd = -1,
                progressFraction = 0f
            )
        }
        BackgroundReaderService.stop(context)
    }

    fun onUiScreenDisposed() {
        if (!_state.value.backgroundPlayEnabled) {
            stopAndDismiss()
        }
    }

    private fun playQuranAyahStreamSequence(urls: List<String>, displaySegment: String, speed: Float) {
        stopPlaybackInternals()
        activeQuranAyahUrls = urls
        quranAyahStreamIndex = 0
        _state.update { it.copy(isBuffering = true) }
        playSingleAyahStream(urls[0], displaySegment, speed)
    }

    private fun playSingleAyahStream(url: String, displaySegment: String, speed: Float) {
        try {
            releaseMediaPlayer()
            val localFile = java.io.File(url).takeIf { url.startsWith("/") && it.exists() && it.isFile }
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                if (localFile != null) {
                    java.io.FileInputStream(localFile).use { fis ->
                        setDataSource(fis.fd)
                    }
                } else {
                    setDataSource(url)
                }
                setOnPreparedListener { prepared ->
                    isMediaPrepared = true
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        try {
                            prepared.playbackParams = prepared.playbackParams.setSpeed(speed.coerceIn(0.75f, 1.75f))
                        } catch (_: Exception) {
                        }
                    }
                    prepared.start()
                    _state.update { it.copy(isBuffering = false, isPlaying = true) }
                    val approxMs = prepared.duration.takeIf { it > 400 } ?: (displaySegment.length * 65)
                    startProportionalWordTicker(displaySegment, (approxMs / speed).toLong(), useRangeGuard = false)
                }
                setOnCompletionListener {
                    isMediaPrepared = false
                    quranAyahStreamIndex++
                    if (quranAyahStreamIndex < activeQuranAyahUrls.size) {
                        playSingleAyahStream(activeQuranAyahUrls[quranAyahStreamIndex], displaySegment, _state.value.playbackSpeed)
                    } else {
                        scope.launch { handleSegmentCompleted() }
                    }
                }
                setOnErrorListener { _, _, _ ->
                    isMediaPrepared = false
                    releaseMediaPlayer()
                    val st = _state.value
                    val voice = ReaderVoicesCatalog.getVoiceById(st.selectedVoiceId)
                    _state.update { it.copy(isBuffering = false) }
                    startSilentWordHighlighter(
                        st.currentSegmentText,
                        voice.ttsRateMultiplier * st.playbackSpeed
                    )
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (_: Exception) {
            releaseMediaPlayer()
            val st = _state.value
            val voice = ReaderVoicesCatalog.getVoiceById(st.selectedVoiceId)
            _state.update { it.copy(isBuffering = false) }
            startSilentWordHighlighter(
                st.currentSegmentText,
                voice.ttsRateMultiplier * st.playbackSpeed
            )
        }
    }

    private fun startSilentWordHighlighter(
        segmentText: String,
        rate: Float
    ) {
        stopPlaybackInternals()
        val spokenText = ArabicReaderFormatter.cleanArabicForSpeech(segmentText).ifBlank { segmentText }
        val safeRate = rate.coerceIn(0.65f, 1.8f)
        val estimatedMs = ((spokenText.split(Regex("\\s+")).size * 380L) / safeRate).toLong().coerceAtLeast(1600L)
        startProportionalWordTicker(segmentText, estimatedMs, completeWhenFinished = true)
    }

    private fun startProportionalWordTicker(
        segmentText: String,
        totalDurationMs: Long,
        useRangeGuard: Boolean = false,
        completeWhenFinished: Boolean = false
    ) {
        fallbackHighlightJob?.cancel()
        val spans = ArabicReaderFormatter.computeWordSpans(segmentText)
        if (spans.isEmpty()) return

        fallbackHighlightJob = scope.launch {
            val stepMs = (totalDurationMs / spans.size.coerceAtLeast(1)).coerceIn(130L, 650L)
            for (idx in spans.indices) {
                if (!isActive || !_state.value.isPlaying) return@launch
                val span = spans[idx]
                val overallProgress = computeOverallProgress(idx.toFloat() / spans.size.coerceAtLeast(1))
                _state.update {
                    it.copy(
                        activeWordStart = span.start,
                        activeWordEnd = span.end,
                        progressFraction = overallProgress
                    )
                }
                delay(stepMs)
            }
            if (completeWhenFinished && isActive && _state.value.isPlaying) {
                handleSegmentCompleted()
            }
        }
    }

    private fun computeOverallProgress(segmentFraction: Float): Float {
        val st = _state.value
        val segCount = st.segments.size.coerceAtLeast(1)
        return ((st.currentSegmentIndex + segmentFraction.coerceIn(0f, 1f)) / segCount.toFloat()).coerceIn(0f, 1f)
    }

    private fun handleSegmentCompleted() {
        val st = _state.value
        if (!st.isPlaying) return
        fallbackHighlightJob?.cancel()

        // 1. Next segment in same item (for multi-paragraph stories / Islamic info)
        if (st.currentSegmentIndex < st.segments.lastIndex) {
            _state.update {
                it.copy(
                    currentSegmentIndex = st.currentSegmentIndex + 1,
                    activeWordStart = -1,
                    activeWordEnd = -1
                )
            }
            playCurrent()
            return
        }

        // 2. Repeat current item if repeat iteration < repeatTarget
        if (st.currentRepeatIteration < st.repeatTarget) {
            _state.update {
                it.copy(
                    currentSegmentIndex = 0,
                    currentRepeatIteration = st.currentRepeatIteration + 1,
                    activeWordStart = -1,
                    activeWordEnd = -1
                )
            }
            playCurrent()
            return
        }

        // 3. Advance to next item in queue automatically
        if (st.currentIndex < st.queue.lastIndex) {
            selectItemAtIndex(st.currentIndex + 1, autoPlay = true)
        } else {
            // Finished entire queue cleanly
            stopPlaybackInternals()
            _state.update {
                it.copy(
                    isPlaying = false,
                    isPaused = false,
                    activeWordStart = -1,
                    activeWordEnd = -1,
                    progressFraction = 1f
                )
            }
            syncNotificationIfActive()
        }
    }

    private fun syncNotificationIfActive() {
        val st = _state.value
        if (st.backgroundPlayEnabled && (st.isPlaying || st.isPaused)) {
            syncNotification()
        }
    }

    private fun syncNotification() {
        val st = _state.value
        val item = st.currentItem ?: return
        if (!st.backgroundPlayEnabled) return
        val voice = ReaderVoicesCatalog.getVoiceById(st.selectedVoiceId)
        val counter = "${st.currentIndex + 1} / ${st.queue.size}"
        val snippet = st.currentSegmentText.take(120)
        val progressPct = (st.progressFraction * 100).toInt().coerceIn(0, 100)
        BackgroundReaderService.startOrUpdate(
            context = context,
            category = item.categoryTitleAr.ifBlank { item.titleAr },
            voice = voice.nameAr,
            snippet = snippet,
            counter = counter,
            isPlaying = st.isPlaying,
            progress = progressPct
        )
    }

    private fun stopPlaybackInternals() {
        fallbackHighlightJob?.cancel()
        fallbackHighlightJob = null
        releaseMediaPlayer()
    }

    private fun releaseMediaPlayer() {
        try {
            mediaPlayer?.let { mp ->
                if (isMediaPrepared && mp.isPlaying) {
                    mp.stop()
                }
                mp.reset()
                mp.release()
            }
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
            isMediaPrepared = false
        }
    }

    fun release() {
        stopAndDismiss()
    }
}
