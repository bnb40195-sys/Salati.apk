package com.example.data.services

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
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
import java.io.File
import java.io.FileInputStream
import java.util.Locale
import java.util.UUID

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

    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private var isTtsInitializing = false
    private var cachedArabicVoices: List<Voice> = emptyList()
    private var activeUtteranceId: String? = null
    private var activeOriginalSegment: String = ""
    private var activeSpokenText: String = ""

    private var fallbackHighlightJob: Job? = null
    private var ttsInitWaitJob: Job? = null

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
        ensureTtsInitialized()
    }

    private fun ensureTtsInitialized() {
        if (tts != null || isTtsInitializing) return
        isTtsInitializing = true
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                isTtsInitializing = false
                if (status == TextToSpeech.SUCCESS) {
                    val engine = tts ?: return@TextToSpeech
                    val res = try {
                        engine.setLanguage(Locale("ar"))
                    } catch (_: Exception) {
                        TextToSpeech.LANG_MISSING_DATA
                    }
                    isTtsReady = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
                    if (!isTtsReady) {
                        try {
                            engine.language = Locale.forLanguageTag("ar-SA")
                            isTtsReady = true
                        } catch (_: Exception) {
                        }
                    }
                    cachedArabicVoices = try {
                        val allArabic = engine.voices
                            ?.filter {
                                it.locale.language.startsWith("ar") &&
                                    !it.isNetworkConnectionRequired &&
                                    !(it.features?.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) ?: false)
                            }
                            .orEmpty()
                        val naturalVoices = allArabic.filter { it.quality >= Voice.QUALITY_NORMAL }
                        (naturalVoices.ifEmpty { allArabic }).sortedByDescending { it.quality }
                    } catch (_: Exception) {
                        emptyList()
                    }
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            scope.launch {
                                if (utteranceId == activeUtteranceId) {
                                    _state.update { it.copy(isBuffering = false) }
                                }
                            }
                        }

                        override fun onRangeStart(utteranceId: String?, start: Int, end: Int, frame: Int) {
                            scope.launch {
                                if (utteranceId != activeUtteranceId || !_state.value.isPlaying) return@launch
                                fallbackHighlightJob?.cancel()
                                fallbackHighlightJob = null
                                applySpeechRangeHighlight(start, end)
                            }
                        }

                        override fun onDone(utteranceId: String?) {
                            scope.launch {
                                if (utteranceId == activeUtteranceId) {
                                    activeUtteranceId = null
                                    handleSegmentCompleted()
                                }
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            scope.launch {
                                if (utteranceId == activeUtteranceId) {
                                    fallbackAfterTtsError()
                                }
                            }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            scope.launch {
                                if (utteranceId == activeUtteranceId) {
                                    fallbackAfterTtsError()
                                }
                            }
                        }
                    })
                } else {
                    isTtsReady = false
                }
            }
        } catch (e: Exception) {
            isTtsInitializing = false
            isTtsReady = false
            Log.w("BackgroundReader", "TTS unavailable: ${e.message}")
        }
    }

    private fun applySpeechRangeHighlight(speechStart: Int, speechEnd: Int) {
        val original = activeOriginalSegment
        val spoken = activeSpokenText
        if (original.isBlank() || spoken.isBlank()) return
        val spans = ArabicReaderFormatter.computeWordSpans(original)
        if (spans.isEmpty()) return

        val fraction = ((speechStart + speechEnd) / 2f / spoken.length.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
        val idx = (fraction * spans.size).toInt().coerceIn(0, spans.lastIndex)
        val span = spans[idx]
        _state.update {
            it.copy(
                activeWordStart = span.start,
                activeWordEnd = span.end,
                progressFraction = computeOverallProgress(fraction)
            )
        }
    }

    private fun fallbackAfterTtsError() {
        activeUtteranceId = null
        val st = _state.value
        if (!st.isPlaying) return
        val voice = ReaderVoicesCatalog.getVoiceById(st.selectedVoiceId)
        startSilentWordHighlighter(st.currentSegmentText, voice.ttsRateMultiplier * st.playbackSpeed)
    }

    fun buildPlayableSegments(item: ReaderPlayableItem): List<String> {
        val list = mutableListOf<String>()
        list.addAll(ArabicReaderFormatter.splitIntoPlayableSegments(item.textAr))
        item.extraSections.forEach { (sectionTitle, sectionBody) ->
            val combined = when {
                sectionTitle.isNotBlank() && sectionBody.isNotBlank() -> "$sectionTitle.\n$sectionBody"
                sectionBody.isNotBlank() -> sectionBody
                else -> ""
            }
            if (combined.isNotBlank()) {
                list.addAll(ArabicReaderFormatter.splitIntoPlayableSegments(combined))
            }
        }
        return list.ifEmpty { listOf(item.titleAr.ifBlank { item.categoryTitleAr }) }
    }

    fun openQueue(
        items: List<ReaderPlayableItem>,
        startIndex: Int = 0,
        autoPlay: Boolean = false
    ) {
        if (items.isEmpty()) return
        val clamped = startIndex.coerceIn(0, items.lastIndex)
        val item = items[clamped]
        val segments = buildPlayableSegments(item)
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
        val segments = buildPlayableSegments(item)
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

        val allowQuranAyahStream = item.surahNumber != null ||
            (st.domain == ReaderContentDomain.ATHKAR || st.domain == ReaderContentDomain.DUAS)
        val mapping = if (!allowQuranAyahStream) {
            null
        } else if (item.surahNumber != null && item.ayahNumbers.isNotEmpty()) {
            item.surahNumber to item.ayahNumbers
        } else {
            ArabicReaderFormatter.detectQuranicAyahMapping("${item.titleAr} ${item.citationAr} ${item.textAr}")
        }

        val voice = if (mapping != null) {
            val selected = ReaderVoicesCatalog.getVoiceById(st.selectedVoiceId)
            if (selected.supportsQuran) selected else ReaderVoicesCatalog.getVoiceById(ReaderVoicesCatalog.DEFAULT_VOICE_ID)
        } else {
            ReaderVoicesCatalog.getVoiceById(st.selectedVoiceId)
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
            }
        }

        speakSegmentWithVoice(
            segmentText = segment,
            pitch = voice.ttsPitch,
            rate = (voice.ttsRateMultiplier * st.playbackSpeed).coerceIn(0.6f, 1.75f),
            voiceIndex = voice.preferDistinctSystemVoiceIndex
        )
    }

    private fun speakSegmentWithVoice(
        segmentText: String,
        pitch: Float,
        rate: Float,
        voiceIndex: Int = 0
    ) {
        stopPlaybackInternals()
        val spoken = ArabicReaderFormatter.cleanArabicForSpeech(segmentText).ifBlank { segmentText.trim() }
        if (spoken.isBlank()) {
            handleSegmentCompleted()
            return
        }

        ensureTtsInitialized()
        activeOriginalSegment = segmentText
        activeSpokenText = spoken
        val safeRate = rate.coerceIn(0.6f, 1.75f)
        val estimatedMs = ((spoken.split(Regex("\\s+")).size * 390L) / safeRate).toLong().coerceAtLeast(1500L)

        if (isTtsReady && tts != null) {
            val utteranceId = "reader_tts_${UUID.randomUUID()}"
            activeUtteranceId = utteranceId
            try {
                if (cachedArabicVoices.isNotEmpty()) {
                    val chosen = cachedArabicVoices[voiceIndex.coerceAtLeast(0) % cachedArabicVoices.size]
                    tts?.voice = chosen
                }
                tts?.setPitch(pitch.coerceIn(0.86f, 1.04f))
                tts?.setSpeechRate(safeRate)
                val res = tts?.speak(spoken, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
                if (res == TextToSpeech.SUCCESS) {
                    // Run proportional highlighter until TTS onRangeStart updates take over;
                    // completion is driven by UtteranceProgressListener.onDone.
                    startProportionalWordTicker(segmentText, estimatedMs, completeWhenFinished = false)
                    return
                }
            } catch (e: Exception) {
                Log.w("BackgroundReader", "TTS speak failed: ${e.message}")
            }
        } else if (isTtsInitializing) {
            ttsInitWaitJob?.cancel()
            ttsInitWaitJob = scope.launch {
                var waited = 0L
                while (isTtsInitializing && waited < 900L && isActive) {
                    delay(100L)
                    waited += 100L
                }
                if (isActive && _state.value.isPlaying) {
                    if (isTtsReady && tts != null) {
                        speakSegmentWithVoice(segmentText, pitch, rate, voiceIndex)
                    } else {
                        startSilentWordHighlighter(segmentText, safeRate)
                    }
                }
            }
            return
        }

        startSilentWordHighlighter(segmentText, safeRate)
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
                segments = buildPlayableSegments(item),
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
            val localFile = File(url).takeIf { url.startsWith("/") && it.exists() && it.isFile }
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                if (localFile != null) {
                    FileInputStream(localFile).use { fis ->
                        setDataSource(fis.fd)
                    }
                } else if (url.startsWith("android.resource://") || url.startsWith("content://") || url.startsWith("file://")) {
                    setDataSource(context, Uri.parse(url))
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
                    startProportionalWordTicker(displaySegment, (approxMs / speed).toLong(), completeWhenFinished = false)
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
                    val resolvedVoice = ReaderVoicesCatalog.resolveEffectiveVoiceForItem(st.selectedVoiceId, st.currentItem)
                    _state.update { it.copy(isBuffering = false) }
                    speakSegmentWithVoice(
                        st.currentSegmentText,
                        resolvedVoice.ttsPitch,
                        resolvedVoice.ttsRateMultiplier * st.playbackSpeed,
                        resolvedVoice.preferDistinctSystemVoiceIndex
                    )
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (_: Exception) {
            releaseMediaPlayer()
            val st = _state.value
            val resolvedVoice = ReaderVoicesCatalog.resolveEffectiveVoiceForItem(st.selectedVoiceId, st.currentItem)
            _state.update { it.copy(isBuffering = false) }
            speakSegmentWithVoice(
                st.currentSegmentText,
                resolvedVoice.ttsPitch,
                resolvedVoice.ttsRateMultiplier * st.playbackSpeed,
                resolvedVoice.preferDistinctSystemVoiceIndex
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

        // 1. Next segment in same item (for multi-paragraph stories / Islamic info / Hadith explanations)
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
        ttsInitWaitJob?.cancel()
        ttsInitWaitJob = null
        fallbackHighlightJob?.cancel()
        fallbackHighlightJob = null
        activeUtteranceId = null
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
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
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        isTtsReady = false
    }
}
