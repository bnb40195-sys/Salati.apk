package com.example.data.services

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import com.example.data.models.Qari
import com.example.data.models.Surah
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.lang.ref.WeakReference
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

data class PlaybackState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentTitle: String = "",
    val currentSubtitle: String = "",
    val currentUrl: String = "",
    val currentPositionMs: Int = 0,
    val durationMs: Int = 0,
    val errorMessage: String? = null,
    val isOfflinePlayback: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val isLooping: Boolean = false,
    val surahNumber: Int = 0,
    val qariId: String = "",
    val activeAyahNumber: Int = 0,
    val ayahPositionMs: Int = 0,
    val ayahDurationMs: Int = 0,
    val verseTimings: List<VerseTiming> = emptyList()
)

class AudioPlayerManager(
    private val context: Context,
    private val registerAsActive: Boolean = true
) {

    private var mediaPlayer: MediaPlayer? = null
    private var isPrepared: Boolean = false
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var progressJob: Job? = null
    private var prepareJob: Job? = null
    @Volatile
    private var playRequestCounter: Long = 0L
    private var desiredSpeed: Float = 1.0f
    private var desiredLooping: Boolean = false

    private var offlineCacheManager: OfflineAudioCacheManager? = null
    private var smartVoiceManager: SmartVoiceManager? = null
    private val timingService by lazy { QuranAyahTimingService(context) }

    private val streamCacheDir by lazy {
        File(context.cacheDir, "audio_stream_cache").apply { mkdirs() }
    }

    private val httpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    var onStateChangedListener: ((PlaybackState) -> Unit)? = null

    private data class WidgetSyncSnapshot(
        val isPlaying: Boolean,
        val isBuffering: Boolean,
        val surahNumber: Int,
        val qariId: String,
        val isLooping: Boolean,
        val subtitle: String,
        val errorMessage: String?
    )

    init {
        if (registerAsActive) {
            activePlayerRef = WeakReference(this)
        }
        scope.launch {
            var lastHadSurah = false
            _playbackState
                .map {
                    WidgetSyncSnapshot(
                        isPlaying = it.isPlaying,
                        isBuffering = it.isBuffering,
                        surahNumber = it.surahNumber,
                        qariId = it.qariId,
                        isLooping = it.isLooping,
                        subtitle = it.currentSubtitle,
                        errorMessage = it.errorMessage
                    )
                }
                .distinctUntilChanged()
                .drop(1)
                .collect { snap ->
                    val full = _playbackState.value
                    onStateChangedListener?.invoke(full)
                    val hasSurahNow = snap.surahNumber in 1..114
                    if (registerAsActive && (hasSurahNow || lastHadSurah)) {
                        runCatching {
                            com.example.widget.QuranWidgetStateStore.syncFromPlaybackState(context, full)
                            com.example.widget.QuranPlayerWidgetProvider.updateAllWidgets(context)
                        }
                    }
                    lastHadSurah = hasSurahNow && (snap.isPlaying || snap.isBuffering || full.currentTitle.isNotEmpty())
                }
        }
    }

    fun hasPreparedAudio(): Boolean = isPrepared && mediaPlayer != null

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
        surahNumber: Int = 0,
        qariId: String = "",
        fallbackUrls: List<String> = emptyList(),
        everyAyahBaseUrl: String? = null,
        totalAyahs: Int = 0,
        qari: Qari? = null,
        onFallback: (() -> Unit)? = null
    ) {
        if (registerAsActive) {
            com.example.widget.QuranWidgetPlaybackService.stopIfRunning(context)
        }
        val requestId = ++playRequestCounter
        prepareJob?.cancel()
        safeResetAndRelease()

        val resolvedSource = offlineCacheManager?.resolveAnyUrl(url) ?: url
        val localFile = resolveLocalFile(resolvedSource)
        val isBundledResource = resolvedSource.startsWith("android.resource://")
        val isOfflineLocal = localFile != null || isBundledResource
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
            isOfflinePlayback = isOfflineLocal,
            playbackSpeed = desiredSpeed,
            isLooping = desiredLooping,
            surahNumber = surahNumber,
            qariId = qariId
        )

        if (isOfflineLocal || resolvedSource.startsWith("content://") || resolvedSource.startsWith("file://")) {
            prepareJob = scope.launch {
                val ok = prepareLocalOrUri(resolvedSource, localFile, requestId)
                if (ok && requestId == playRequestCounter && qari != null && surahNumber in 1..114) {
                    val actualDur = _playbackState.value.durationMs
                    val cachedTiming = withContext(Dispatchers.IO) {
                        timingService.getCachedSurahTimingIfCompatible(qari, surahNumber, actualDur)
                    }
                    if (cachedTiming != null && requestId == playRequestCounter) {
                        _playbackState.value = _playbackState.value.copy(
                            verseTimings = cachedTiming.verseTimings
                        )
                    }
                }
                if (!ok && requestId == playRequestCounter) {
                    _playbackState.value = _playbackState.value.copy(
                        isPlaying = false,
                        isBuffering = false,
                        errorMessage = "تعذّر تشغيل الملف الصوتي"
                    )
                    onFallback?.invoke()
                }
            }
            return
        }

        val candidates = (listOf(resolvedSource) + fallbackUrls)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()

        prepareJob = scope.launch {
            try {
                // Fetch exact millisecond verse + word segment timing from Quran.com v4 when playing a Quran Surah
                val timing = if (qari != null && surahNumber in 1..114) {
                    withContext(Dispatchers.IO) { timingService.fetchSurahTiming(qari, surahNumber) }
                } else null
                val timedAudioUrl = timing?.audioUrl?.takeIf { it.isNotBlank() }.orEmpty()
                val orderedCandidates = buildList {
                    if (timedAudioUrl.isNotBlank()) add(timedAudioUrl)
                    addAll(candidates)
                }.distinct()

                // 1) Try streaming each candidate after resolving HTTP redirects with User-Agent header
                for (candidate in orderedCandidates) {
                    if (requestId != playRequestCounter) return@launch
                    val probe = withContext(Dispatchers.IO) { probeStreamUrl(candidate) }
                    val streamUrl = probe?.finalUrl ?: candidate
                    if (probe != null && probe.isPlayable) {
                        val started = prepareRemoteUrl(streamUrl, requestId)
                        if (started) {
                            attachMatchedTimingsIfCompatible(
                                timing = timing,
                                candidateUrl = candidate,
                                timedAudioUrl = timedAudioUrl,
                                requestId = requestId
                            )
                            return@launch
                        }
                    }
                }

                // 2) If direct MediaPlayer HTTP streaming failed (e.g. Stagefright TLS/codec quirk),
                // download MP3 via OkHttp into app cache and play locally
                for (candidate in orderedCandidates) {
                    if (requestId != playRequestCounter) return@launch
                    val downloaded = withContext(Dispatchers.IO) {
                        downloadToTempCache(candidate, "surah_${qariId}_$surahNumber.mp3")
                    }
                    if (downloaded != null && requestId == playRequestCounter) {
                        val ok = prepareLocalOrUri(downloaded.absolutePath, downloaded, requestId)
                        if (ok) {
                            attachMatchedTimingsIfCompatible(
                                timing = timing,
                                candidateUrl = candidate,
                                timedAudioUrl = timedAudioUrl,
                                requestId = requestId
                            )
                            return@launch
                        }
                    }
                }

                // 3) Seamless Ayah-by-Ayah EveryAyah fallback (100% exact Ayah sync)
                if (!everyAyahBaseUrl.isNullOrBlank() && surahNumber in 1..114 && totalAyahs > 0) {
                    val ayahStarted = playAyahSequenceFallback(
                        everyAyahBaseUrl = everyAyahBaseUrl,
                        surahNumber = surahNumber,
                        totalAyahs = totalAyahs,
                        requestId = requestId
                    )
                    if (ayahStarted) return@launch
                }

                if (requestId == playRequestCounter) {
                    _playbackState.value = _playbackState.value.copy(
                        isPlaying = false,
                        isBuffering = false,
                        errorMessage = "تعذّر تشغيل الصوت؛ تحقق من الاتصال أو التحميل بدون نت"
                    )
                    safeResetAndRelease()
                    onFallback?.invoke()
                }
            } catch (_: CancellationException) {
                // Superseded by newer playback request or stopAudio()
            } catch (e: Exception) {
                Log.e("AudioPlayerManager", "Exception playing audio", e)
                if (requestId == playRequestCounter) {
                    _playbackState.value = _playbackState.value.copy(
                        isPlaying = false,
                        isBuffering = false,
                        errorMessage = "تعذّر تشغيل الصوت؛ تحقق من الاتصال أو التحميل بدون نت"
                    )
                    safeResetAndRelease()
                    onFallback?.invoke()
                }
            }
        }
    }

    private fun attachMatchedTimingsIfCompatible(
        timing: SurahAudioTiming?,
        candidateUrl: String,
        timedAudioUrl: String,
        requestId: Long
    ) {
        if (timing == null || timing.verseTimings.isEmpty() || requestId != playRequestCounter) return
        val actualDur = _playbackState.value.durationMs
        val isExactTimedSource = timedAudioUrl.isNotBlank() && candidateUrl == timedAudioUrl
        val matchesDuration = actualDur > 0 && timing.totalDurationMs > 0 &&
            kotlin.math.abs(actualDur - timing.totalDurationMs) <= 4500
        if (isExactTimedSource || matchesDuration) {
            _playbackState.value = _playbackState.value.copy(verseTimings = timing.verseTimings)
        }
    }

    private suspend fun prepareLocalOrUri(
        resolvedSource: String,
        localFile: File?,
        requestId: Long
    ): Boolean = suspendCancellableCoroutine { cont ->
        if (requestId != playRequestCounter) {
            if (cont.isActive) cont.resume(false)
            return@suspendCancellableCoroutine
        }
        try {
            safeResetAndRelease()
            val mp = MediaPlayer().apply {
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
                } else {
                    val uri = if (resolvedSource.startsWith("android.resource://")) {
                        ReminderAlarmReceiver.resolveBundledResourceUri(context, resolvedSource)
                    } else {
                        Uri.parse(resolvedSource)
                    }
                    setDataSource(context, uri)
                }
                setOnPreparedListener { preparedMp ->
                    if (requestId != playRequestCounter) {
                        runCatching { preparedMp.release() }
                        if (cont.isActive) cont.resume(false)
                        return@setOnPreparedListener
                    }
                    onPlayerPrepared(preparedMp)
                    if (cont.isActive) cont.resume(true)
                }
                setOnCompletionListener {
                    if (requestId == playRequestCounter && !desiredLooping) {
                        _playbackState.value = _playbackState.value.copy(
                            isPlaying = false,
                            currentPositionMs = 0
                        )
                        stopProgressTracker()
                        isPrepared = false
                    }
                }
                setOnErrorListener { failedMp, what, extra ->
                    Log.e("AudioPlayerManager", "Local MediaPlayer error: what=$what, extra=$extra")
                    isPrepared = false
                    runCatching { failedMp.reset() }
                    if (cont.isActive) cont.resume(false)
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
            cont.invokeOnCancellation {
                if (mediaPlayer === mp) {
                    safeResetAndRelease()
                } else {
                    runCatching { mp.release() }
                }
            }
        } catch (e: Exception) {
            Log.e("AudioPlayerManager", "Error preparing local/uri source", e)
            safeResetAndRelease()
            if (cont.isActive) cont.resume(false)
        }
    }

    private suspend fun prepareRemoteUrl(
        streamUrl: String,
        requestId: Long
    ): Boolean = suspendCancellableCoroutine { cont ->
        if (requestId != playRequestCounter) {
            if (cont.isActive) cont.resume(false)
            return@suspendCancellableCoroutine
        }
        try {
            safeResetAndRelease()
            val headers = mapOf("User-Agent" to STREAM_USER_AGENT)
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(context, Uri.parse(streamUrl), headers)
                setOnPreparedListener { preparedMp ->
                    if (requestId != playRequestCounter) {
                        runCatching { preparedMp.release() }
                        if (cont.isActive) cont.resume(false)
                        return@setOnPreparedListener
                    }
                    onPlayerPrepared(preparedMp)
                    if (cont.isActive) cont.resume(true)
                }
                setOnCompletionListener {
                    if (requestId == playRequestCounter && !desiredLooping) {
                        _playbackState.value = _playbackState.value.copy(
                            isPlaying = false,
                            currentPositionMs = 0
                        )
                        stopProgressTracker()
                        isPrepared = false
                    }
                }
                setOnErrorListener { failedMp, what, extra ->
                    Log.w("AudioPlayerManager", "Remote MediaPlayer error ($streamUrl): what=$what, extra=$extra")
                    isPrepared = false
                    runCatching { failedMp.reset() }
                    if (cont.isActive) cont.resume(false)
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
            cont.invokeOnCancellation {
                if (mediaPlayer === mp) {
                    safeResetAndRelease()
                } else {
                    runCatching { mp.release() }
                }
            }
        } catch (e: Exception) {
            Log.w("AudioPlayerManager", "Error setting remote data source ($streamUrl): ${e.message}")
            safeResetAndRelease()
            if (cont.isActive) cont.resume(false)
        }
    }

    private fun onPlayerPrepared(mp: MediaPlayer) {
        isPrepared = true
        try {
            mp.isLooping = desiredLooping
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M && desiredSpeed != 1.0f) {
                runCatching {
                    mp.playbackParams = mp.playbackParams.setSpeed(desiredSpeed)
                }
            }
            mp.start()
            _playbackState.value = _playbackState.value.copy(
                isPlaying = true,
                isBuffering = false,
                errorMessage = null,
                durationMs = mp.duration.coerceAtLeast(0),
                playbackSpeed = desiredSpeed,
                isLooping = desiredLooping
            )
            startProgressTracker()
        } catch (e: Exception) {
            Log.e("AudioPlayerManager", "Error starting playback after prepare", e)
        }
    }

    private suspend fun playAyahSequenceFallback(
        everyAyahBaseUrl: String,
        surahNumber: Int,
        totalAyahs: Int,
        requestId: Long
    ): Boolean = coroutineScope {
        val base = if (everyAyahBaseUrl.endsWith("/")) everyAyahBaseUrl else "$everyAyahBaseUrl/"
        val folder = base.substringAfter("everyayah.com/data/", "").trimEnd('/')
        var currentAyah = 1
        var anyPlayed = false
        var prefetchedAyahNum = -1
        var prefetchedFile: File? = null

        while (currentAyah <= totalAyahs && requestId == playRequestCounter) {
            val ayahFile = if (prefetchedAyahNum == currentAyah && prefetchedFile != null) {
                prefetchedFile
            } else {
                loadOrFetchAyahFile(base, folder, surahNumber, currentAyah)
            }
            prefetchedAyahNum = -1
            prefetchedFile = null

            if (ayahFile == null || requestId != playRequestCounter) {
                return@coroutineScope anyPlayed
            }

            // Prefetch next ayah asynchronously so transitions remain gapless
            val nextAyah = if (currentAyah < totalAyahs) currentAyah + 1 else if (desiredLooping) 1 else -1
            val prefetchDeferred = if (nextAyah > 0) {
                async(Dispatchers.IO) {
                    loadOrFetchAyahFile(base, folder, surahNumber, nextAyah)
                }
            } else null

            anyPlayed = true
            val completed = playSingleFileAndWait(ayahFile, currentAyah, requestId)
            if (prefetchDeferred != null) {
                prefetchedFile = runCatching { prefetchDeferred.await() }.getOrNull()
                prefetchedAyahNum = nextAyah
            }
            if (!completed) return@coroutineScope anyPlayed

            if (currentAyah == totalAyahs && desiredLooping && requestId == playRequestCounter) {
                currentAyah = 1
            } else {
                currentAyah++
            }
        }

        if (requestId == playRequestCounter && anyPlayed) {
            _playbackState.value = _playbackState.value.copy(
                isPlaying = false,
                isBuffering = false,
                currentPositionMs = 0,
                activeAyahNumber = 0,
                ayahPositionMs = 0,
                ayahDurationMs = 0
            )
            stopProgressTracker()
        }
        anyPlayed
    }

    private suspend fun loadOrFetchAyahFile(
        base: String,
        folder: String,
        surahNumber: Int,
        ayahNumber: Int
    ): File? {
        val cachedAyah = if (folder.isNotBlank()) {
            offlineCacheManager?.getLocalAyahFile(folder, surahNumber, ayahNumber)
        } else null
        return cachedAyah ?: withContext(Dispatchers.IO) {
            val url = String.format(Locale.US, "%s%03d%03d.mp3", base, surahNumber, ayahNumber)
            downloadToTempCache(url, "ayah_${surahNumber}_${ayahNumber}.mp3", maxBytes = 8L * 1024L * 1024L)
        }
    }

    private suspend fun playSingleFileAndWait(
        file: File,
        ayahNumber: Int,
        requestId: Long
    ): Boolean = suspendCancellableCoroutine { cont ->
        if (requestId != playRequestCounter) {
            if (cont.isActive) cont.resume(false)
            return@suspendCancellableCoroutine
        }
        try {
            safeResetAndRelease()
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                FileInputStream(file).use { fis -> setDataSource(fis.fd) }
                setOnPreparedListener { preparedMp ->
                    if (requestId != playRequestCounter) {
                        runCatching { preparedMp.release() }
                        if (cont.isActive) cont.resume(false)
                        return@setOnPreparedListener
                    }
                    isPrepared = true
                    runCatching {
                        preparedMp.isLooping = false
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M && desiredSpeed != 1.0f) {
                            preparedMp.playbackParams = preparedMp.playbackParams.setSpeed(desiredSpeed)
                        }
                        preparedMp.start()
                    }
                    val ayahDurMs = preparedMp.duration.coerceAtLeast(1)
                    _playbackState.value = _playbackState.value.copy(
                        isPlaying = true,
                        isBuffering = false,
                        errorMessage = null,
                        currentPositionMs = 0,
                        durationMs = ayahDurMs,
                        activeAyahNumber = ayahNumber,
                        ayahPositionMs = 0,
                        ayahDurationMs = ayahDurMs,
                        verseTimings = emptyList()
                    )
                    startProgressTracker()
                }
                setOnCompletionListener {
                    isPrepared = false
                    stopProgressTracker()
                    if (cont.isActive) cont.resume(requestId == playRequestCounter)
                }
                setOnErrorListener { failedMp, _, _ ->
                    isPrepared = false
                    stopProgressTracker()
                    runCatching { failedMp.reset() }
                    if (cont.isActive) cont.resume(false)
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
            cont.invokeOnCancellation {
                if (mediaPlayer === mp) safeResetAndRelease()
                else runCatching { mp.release() }
            }
        } catch (_: Exception) {
            safeResetAndRelease()
            if (cont.isActive) cont.resume(false)
        }
    }

    private data class ProbeResult(val finalUrl: String, val isPlayable: Boolean)

    private fun probeStreamUrl(url: String): ProbeResult? {
        return try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", STREAM_USER_AGENT)
                .header("Range", "bytes=0-1023")
                .get()
                .build()
            httpClient.newCall(request).execute().use { response ->
                val finalUrl = response.request.url.toString()
                val contentType = response.header("Content-Type")?.lowercase().orEmpty()
                val ok = response.isSuccessful && !contentType.contains("text/html")
                ProbeResult(finalUrl, ok)
            }
        } catch (e: Exception) {
            Log.w("AudioPlayerManager", "Probe failed for $url: ${e.message}")
            null
        }
    }

    private fun downloadToTempCache(
        url: String,
        cacheFileName: String,
        maxBytes: Long = 30L * 1024L * 1024L
    ): File? {
        val outFile = File(streamCacheDir, OfflineAudioCacheManager.sanitizeSegment(cacheFileName) + ".mp3")
        val partFile = File(streamCacheDir, "${outFile.name}.part")
        return try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", STREAM_USER_AGENT)
                .get()
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val contentType = response.header("Content-Type")?.lowercase().orEmpty()
                if (contentType.contains("text/html")) return null
                val body = response.body ?: return null
                val len = body.contentLength()
                if (len > maxBytes) return null

                body.byteStream().use { input ->
                    FileOutputStream(partFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var total = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            total += read
                            if (total > maxBytes) {
                                partFile.delete()
                                return null
                            }
                            output.write(buffer, 0, read)
                        }
                        output.flush()
                    }
                }
                if (partFile.exists() && partFile.length() > 512L) {
                    if (outFile.exists()) outFile.delete()
                    if (!partFile.renameTo(outFile)) {
                        partFile.copyTo(outFile, overwrite = true)
                        partFile.delete()
                    }
                    outFile
                } else {
                    partFile.delete()
                    null
                }
            }
        } catch (e: Exception) {
            partFile.delete()
            Log.w("AudioPlayerManager", "Temp cache download failed ($url): ${e.message}")
            null
        }
    }

    fun reportOfflineSurahUnavailable(surah: Surah, qari: Qari) {
        prepareJob?.cancel()
        playRequestCounter++
        safeResetAndRelease()
        _playbackState.value = PlaybackState(
            isPlaying = false,
            isBuffering = false,
            currentTitle = "سورة ${surah.nameAr}",
            currentSubtitle = qari.nameAr,
            playbackSpeed = desiredSpeed,
            isLooping = desiredLooping,
            surahNumber = surah.number,
            qariId = qari.id,
            errorMessage = "حمّل السورة بدون نت أو اتصل بالإنترنت للاستماع بصوت القارئ"
        )
    }

    fun togglePlayPause() {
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
        if (isPrepared) {
            try {
                val maxDur = _playbackState.value.durationMs.coerceAtLeast(0)
                val target = if (maxDur > 0) positionMs.coerceIn(0, maxDur) else positionMs.coerceAtLeast(0)
                mediaPlayer?.seekTo(target)
                _playbackState.value = _playbackState.value.copy(currentPositionMs = target)
            } catch (e: Exception) {
                Log.e("AudioPlayerManager", "Error seeking", e)
            }
        }
    }

    fun seekBy(deltaMs: Int) {
        seekTo(_playbackState.value.currentPositionMs + deltaMs)
    }

    fun toggleLoop(): Boolean {
        setLooping(!desiredLooping)
        return desiredLooping
    }

    fun setLooping(enabled: Boolean) {
        desiredLooping = enabled
        if (isPrepared) {
            runCatching { mediaPlayer?.isLooping = desiredLooping }
        }
        _playbackState.value = _playbackState.value.copy(isLooping = desiredLooping)
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.5f, 2.0f)
        desiredSpeed = clamped
        if (isPrepared && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            runCatching {
                mediaPlayer?.let { mp ->
                    val wasPlaying = mp.isPlaying
                    mp.playbackParams = mp.playbackParams.setSpeed(clamped)
                    if (!wasPlaying && mp.isPlaying) {
                        mp.pause()
                    }
                }
            }
        }
        _playbackState.value = _playbackState.value.copy(playbackSpeed = clamped)
    }

    fun cycleSpeed(): Float {
        val steps = listOf(1.0f, 1.25f, 1.5f, 0.75f)
        val idx = steps.indexOfFirst { kotlin.math.abs(it - desiredSpeed) < 0.05f }
        val next = steps[(idx + 1) % steps.size]
        setPlaybackSpeed(next)
        return next
    }

    fun stopAudio() {
        playRequestCounter++
        prepareJob?.cancel()
        prepareJob = null
        safeResetAndRelease()
        _playbackState.value = PlaybackState(
            playbackSpeed = desiredSpeed,
            isLooping = desiredLooping
        )
    }

    private fun resolveLocalFile(source: String): File? {
        return when {
            source.startsWith("file://") -> {
                val path = Uri.parse(source).path ?: return null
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
                            val pos = mp.currentPosition.coerceAtLeast(0)
                            val dur = mp.duration.coerceAtLeast(0)
                            val current = _playbackState.value
                            _playbackState.value = if (current.activeAyahNumber > 0) {
                                current.copy(
                                    currentPositionMs = pos,
                                    durationMs = dur,
                                    ayahPositionMs = pos,
                                    ayahDurationMs = dur
                                )
                            } else {
                                current.copy(
                                    currentPositionMs = pos,
                                    durationMs = dur
                                )
                            }
                        }
                    }
                } catch (_: Exception) {
                    // MediaPlayer may be reset or released concurrently
                }
                delay(120)
            }
        }
    }

    private fun stopProgressTracker() {
        progressJob?.cancel()
        progressJob = null
    }

    fun release() {
        stopAudio()
        if (registerAsActive && activePlayerRef?.get() === this) {
            activePlayerRef = null
        }
    }

    companion object {
        private const val STREAM_USER_AGENT = "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36"

        @Volatile
        private var activePlayerRef: WeakReference<AudioPlayerManager>? = null

        val activePlayer: AudioPlayerManager?
            get() = activePlayerRef?.get()
    }
}
