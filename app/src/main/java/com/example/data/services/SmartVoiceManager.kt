package com.example.data.services

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.example.R
import com.example.data.local.AlertSoundsCatalog
import com.example.data.models.ArabicReaderFormatter
import com.example.data.models.ReaderVoicesCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileInputStream
import java.util.Locale
import java.util.UUID

class SmartVoiceManager(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isAdhanReminderPlaying = MutableStateFlow(false)
    val isAdhanReminderPlaying: StateFlow<Boolean> = _isAdhanReminderPlaying.asStateFlow()

    private val _activeAdhanReminderSoundId = MutableStateFlow<String?>(null)
    val activeAdhanReminderSoundId: StateFlow<String?> = _activeAdhanReminderSoundId.asStateFlow()

    private val _isAthkarAlertPlaying = MutableStateFlow(false)
    val isAthkarAlertPlaying: StateFlow<Boolean> = _isAthkarAlertPlaying.asStateFlow()

    private val _activeAthkarAlertSoundId = MutableStateFlow<String?>(null)
    val activeAthkarAlertSoundId: StateFlow<String?> = _activeAthkarAlertSoundId.asStateFlow()

    private val _currentSpokenAyahNumber = MutableStateFlow<Int?>(null)
    val currentSpokenAyahNumber: StateFlow<Int?> = _currentSpokenAyahNumber.asStateFlow()

    private var activeMediaPlayer: MediaPlayer? = null
    private var isMediaPrepared: Boolean = false
    private var speechSafetyJob: Job? = null

    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private var isTtsInitializing = false
    private var cachedArabicVoices: List<Voice> = emptyList()
    private var activeUtteranceId: String? = null
    private var activeSpeechOnDone: (() -> Unit)? = null

    private var pendingSpeechText: String? = null
    private var pendingPitch: Float = 0.95f
    private var pendingRate: Float = 0.88f
    private var pendingVoiceIndex: Int = 0
    private var pendingOnDone: (() -> Unit)? = null

    init {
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
                    val arLocale = Locale("ar")
                    val res = try {
                        engine.setLanguage(arLocale)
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
                        override fun onStart(utteranceId: String?) = Unit

                        override fun onDone(utteranceId: String?) {
                            scope.launch {
                                if (utteranceId == activeUtteranceId) {
                                    completeActiveSpeech()
                                }
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            scope.launch {
                                if (utteranceId == activeUtteranceId) {
                                    completeActiveSpeech()
                                }
                            }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            scope.launch {
                                if (utteranceId == activeUtteranceId) {
                                    completeActiveSpeech()
                                }
                            }
                        }
                    })
                    pendingSpeechText?.let { queued ->
                        val p = pendingPitch
                        val r = pendingRate
                        val vIdx = pendingVoiceIndex
                        val cb = pendingOnDone
                        clearPendingSpeech()
                        scope.launch {
                            speakWithTts(queued, p, r, vIdx, cb)
                        }
                    }
                } else {
                    isTtsReady = false
                }
            }
        } catch (e: Exception) {
            isTtsInitializing = false
            isTtsReady = false
            Log.w("SmartVoiceManager", "TTS init unavailable: ${e.message}")
        }
    }

    private fun clearPendingSpeech() {
        pendingSpeechText = null
        pendingOnDone = null
    }

    private fun completeActiveSpeech() {
        speechSafetyJob?.cancel()
        speechSafetyJob = null
        activeUtteranceId = null
        val cb = activeSpeechOnDone
        activeSpeechOnDone = null
        _isSpeaking.value = false
        _currentSpokenAyahNumber.value = null
        cb?.invoke()
    }

    /**
     * Real spoken offline Arabic reading of a specific Ayah or Hadith/Islamic sentence
     */
    fun reciteAyahOffline(
        ayahNumber: Int,
        ayahText: String,
        speechRate: Float = 0.85f,
        onDone: () -> Unit = {}
    ) {
        reciteAyahOfflineWithVoice(
            ayahNumber = ayahNumber,
            ayahText = ayahText,
            qariId = null,
            speechRate = speechRate,
            onDone = onDone
        )
    }

    fun reciteAyahOfflineWithVoice(
        ayahNumber: Int,
        ayahText: String,
        qariId: String? = null,
        speechRate: Float = 0.85f,
        onDone: () -> Unit = {}
    ) {
        stop()
        _currentSpokenAyahNumber.value = ayahNumber
        _isSpeaking.value = true
        val requested = qariId?.let { ReaderVoicesCatalog.getVoiceById(it) }
        val voice = if (requested != null && !requested.supportsQuran) {
            ReaderVoicesCatalog.getVoiceById(ReaderVoicesCatalog.DEFAULT_VOICE_ID)
        } else {
            requested
        }
        val pitch = voice?.ttsPitch ?: 0.95f
        val rate = (speechRate * (voice?.ttsRateMultiplier ?: 0.92f)).coerceIn(0.65f, 1.6f)
        val voiceIndex = voice?.preferDistinctSystemVoiceIndex ?: 0
        speakWithTts(ayahText, pitch, rate, voiceIndex, onDone)
    }

    /**
     * Real spoken voice reading for Athkar, Hadith, Stories, or Islamic info;
     * uses bundled raw recording if Talbiyah is requested.
     */
    fun speakDhikr(dhikrText: String) {
        speakWithVoice(dhikrText, ReaderVoicesCatalog.DEFAULT_NON_QURAN_VOICE_ID)
    }

    fun speakWithVoice(
        rawText: String,
        voiceId: String,
        speechRate: Float = 1.0f,
        onDone: (() -> Unit)? = null
    ) {
        stop()
        if (rawText.isBlank()) return
        if (rawText.contains("لبيك اللهم لبيك")) {
            playBundledAudio(
                rawSoundId = "raw_talbiyah_hajj",
                customAudioUrl = null,
                markAdhanReminder = false,
                markAthkarAlert = false
            )
            return
        }
        val voice = ReaderVoicesCatalog.getVoiceById(voiceId)
        _isSpeaking.value = true
        speakWithTts(
            rawText = rawText,
            pitch = voice.ttsPitch,
            rate = (voice.ttsRateMultiplier * speechRate).coerceIn(0.65f, 1.6f),
            voiceIndex = voice.preferDistinctSystemVoiceIndex,
            onDone = onDone
        )
    }

    fun playPrePrayerReminder(
        soundType: String = "raw_adhan_fajr_afasy",
        customAudioUrl: String? = null
    ) {
        stop()
        vibrateGentle()
        val normalized = AlertSoundsCatalog.normalizeSoundId(soundType, "raw_adhan_fajr_afasy")
        if (normalized == "vibrate_only") return
        playBundledAudio(
            rawSoundId = normalized,
            customAudioUrl = customAudioUrl,
            markAdhanReminder = false,
            markAthkarAlert = false
        )
    }

    fun playSalawatReminder(
        soundType: String = "raw_salawat_muhammad",
        customAudioUrl: String? = null
    ) {
        stop()
        vibrateGentle()
        val normalized = AlertSoundsCatalog.normalizeSoundId(soundType, "raw_salawat_muhammad")
        if (normalized == "vibrate_only") return
        playBundledAudio(
            rawSoundId = normalized,
            customAudioUrl = customAudioUrl,
            markAdhanReminder = false,
            markAthkarAlert = false
        )
    }

    fun playAdhanReminderSound(
        soundId: String = "raw_adhan_fajr_afasy",
        customAudioUrl: String? = null,
        useAlarmUsage: Boolean = false
    ) {
        stop()
        vibrateGentle()
        val normalized = AlertSoundsCatalog.normalizeSoundId(soundId, "raw_adhan_fajr_afasy")
        if (normalized == "vibrate_only") return
        playBundledAudio(
            rawSoundId = normalized,
            customAudioUrl = customAudioUrl,
            markAdhanReminder = true,
            markAthkarAlert = false,
            useAlarmUsage = useAlarmUsage
        )
    }

    fun stopAdhanReminderSound() {
        stop()
    }

    fun playAthkarAlertSound(
        soundId: String = "raw_athkar_wakeup",
        customAudioUrl: String? = null,
        useAlarmUsage: Boolean = false
    ) {
        stop()
        vibrateGentle()
        val normalized = AlertSoundsCatalog.normalizeSoundId(soundId, "raw_athkar_wakeup")
        if (normalized == "vibrate_only") return
        playBundledAudio(
            rawSoundId = normalized,
            customAudioUrl = customAudioUrl,
            markAdhanReminder = false,
            markAthkarAlert = true,
            useAlarmUsage = useAlarmUsage
        )
    }

    fun stopAthkarAlertSound() {
        stop()
    }

    private fun speakWithTts(
        rawText: String,
        pitch: Float,
        rate: Float,
        voiceIndex: Int = 0,
        onDone: (() -> Unit)?
    ) {
        val cleaned = ArabicReaderFormatter.cleanArabicForSpeech(rawText).ifBlank { rawText.trim() }
        if (cleaned.isBlank()) {
            completeActiveSpeech()
            return
        }

        ensureTtsInitialized()
        val utteranceId = "deeni_tts_${UUID.randomUUID()}"
        activeUtteranceId = utteranceId
        activeSpeechOnDone = onDone

        val wordCount = cleaned.split(Regex("\\s+")).size.coerceAtLeast(1)
        val estimatedDurationMs = ((wordCount * 420L) / rate.coerceIn(0.6f, 1.6f)).toLong().coerceIn(1400L, 45000L)

        if (isTtsReady && tts != null) {
            try {
                if (cachedArabicVoices.isNotEmpty()) {
                    val chosen = cachedArabicVoices[voiceIndex.coerceAtLeast(0) % cachedArabicVoices.size]
                    tts?.voice = chosen
                }
                tts?.setPitch(pitch.coerceIn(0.86f, 1.04f))
                tts?.setSpeechRate(rate.coerceIn(0.65f, 1.6f))
                val res = tts?.speak(cleaned, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
                if (res == TextToSpeech.SUCCESS) {
                    scheduleSafetyTimeout(utteranceId, estimatedDurationMs + 3500L)
                    return
                }
            } catch (e: Exception) {
                Log.w("SmartVoiceManager", "TTS speak failed: ${e.message}")
            }
        } else if (isTtsInitializing) {
            pendingSpeechText = cleaned
            pendingPitch = pitch
            pendingRate = rate
            pendingVoiceIndex = voiceIndex
            pendingOnDone = onDone
            scheduleSafetyTimeout(utteranceId, estimatedDurationMs.coerceAtMost(6000L))
            return
        }

        // Graceful fallback timer when device/JVM test has no TTS engine
        scheduleSafetyTimeout(utteranceId, estimatedDurationMs.coerceAtMost(3000L))
    }

    private fun scheduleSafetyTimeout(utteranceId: String, delayMs: Long) {
        speechSafetyJob?.cancel()
        speechSafetyJob = scope.launch {
            delay(delayMs)
            if (utteranceId == activeUtteranceId) {
                completeActiveSpeech()
            }
        }
    }

    private fun playBundledAudio(
        rawSoundId: String,
        customAudioUrl: String?,
        markAdhanReminder: Boolean,
        markAthkarAlert: Boolean,
        useAlarmUsage: Boolean = false
    ) {
        releaseMediaPlayer()
        _isSpeaking.value = true
        if (markAdhanReminder) {
            _isAdhanReminderPlaying.value = true
            _activeAdhanReminderSoundId.value = rawSoundId
        }
        if (markAthkarAlert) {
            _isAthkarAlertPlaying.value = true
            _activeAthkarAlertSoundId.value = rawSoundId
        }

        val rawResId = resolveRawResId(rawSoundId)
        val sourceUrl = customAudioUrl?.trim().takeIf { !it.isNullOrBlank() }

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(
                            if (useAlarmUsage) AudioAttributes.USAGE_ALARM
                            else AudioAttributes.USAGE_MEDIA
                        )
                        .build()
                )
                setOnCompletionListener {
                    scope.launch { resetAfterMediaFinished() }
                }
                setOnErrorListener { _, _, _ ->
                    scope.launch { resetAfterMediaFinished() }
                    true
                }
            }

            activeMediaPlayer = mp

            when {
                sourceUrl != null && !sourceUrl.startsWith("android.resource://") -> {
                    val file = resolveLocalFile(sourceUrl)
                    mp.setOnPreparedListener { prepared ->
                        isMediaPrepared = true
                        try {
                            prepared.seekTo(0)
                            prepared.start()
                        } catch (_: Exception) {
                            scope.launch { resetAfterMediaFinished() }
                        }
                    }
                    if (file != null) {
                        FileInputStream(file).use { fis -> mp.setDataSource(fis.fd) }
                    } else if (sourceUrl.startsWith("content://") || sourceUrl.startsWith("file://")) {
                        mp.setDataSource(context, Uri.parse(sourceUrl))
                    } else {
                        mp.setDataSource(sourceUrl)
                    }
                    mp.prepareAsync()
                }
                else -> {
                    val uri = if (sourceUrl != null && sourceUrl.startsWith("android.resource://")) {
                        ReminderAlarmReceiver.resolveBundledResourceUri(context, sourceUrl)
                    } else {
                        Uri.parse("android.resource://${context.packageName}/$rawResId")
                    }
                    mp.setOnPreparedListener { prepared ->
                        isMediaPrepared = true
                        try {
                            prepared.seekTo(0)
                            prepared.start()
                        } catch (_: Exception) {
                            scope.launch { resetAfterMediaFinished() }
                        }
                    }
                    mp.setDataSource(context, uri)
                    mp.prepareAsync()
                }
            }
        } catch (e: Exception) {
            Log.e("SmartVoiceManager", "Failed to play offline audio for $rawSoundId", e)
            resetAfterMediaFinished()
        }
    }

    internal fun resolveRawResId(soundId: String): Int {
        val normalized = AlertSoundsCatalog.normalizeSoundId(soundId, "raw_adhan_fajr_afasy")
        return when (normalized) {
            "raw_adhan_complete" -> R.raw.adhan_complete
            "raw_adhan_fajr_afasy" -> R.raw.adhan_fajr_afasy
            "raw_adhan_fajr_mansour_zahrani" -> R.raw.adhan_fajr_mansour_zahrani
            "raw_adhan_nasser_qatami" -> R.raw.adhan_nasser_qatami
            "raw_adhan_fajr_khashi" -> R.raw.adhan_fajr_khashi
            "raw_pre_adhan_ayah_1" -> R.raw.pre_adhan_ayah_1
            "raw_pre_adhan_ayah_2" -> R.raw.pre_adhan_ayah_2
            "raw_athkar_after_prayer_alafasy" -> R.raw.athkar_after_prayer_alafasy
            "raw_athkar_morning_hisyam" -> R.raw.athkar_morning_hisyam
            "raw_athkar_morning_badr" -> R.raw.athkar_morning_badr
            "raw_athkar_evening_rawae" -> R.raw.athkar_evening_rawae
            "raw_athkar_evening_badr" -> R.raw.athkar_evening_badr
            "raw_salawat_muhammad" -> R.raw.salawat_muhammad
            "raw_talbiyah_hajj" -> R.raw.talbiyah_hajj
            "raw_athkar_wakeup" -> R.raw.athkar_wakeup
            else -> R.raw.adhan_fajr_afasy
        }
    }

    private fun resolveLocalFile(source: String): File? {
        return when {
            source.startsWith("file://") -> {
                val path = Uri.parse(source).path ?: return null
                File(path).takeIf { it.exists() && it.isFile }
            }
            source.startsWith("/") -> File(source).takeIf { it.exists() && it.isFile }
            else -> null
        }
    }

    private fun resetAfterMediaFinished() {
        releaseMediaPlayer()
        _isSpeaking.value = false
        _isAdhanReminderPlaying.value = false
        _activeAdhanReminderSoundId.value = null
        _isAthkarAlertPlaying.value = false
        _activeAthkarAlertSoundId.value = null
        _currentSpokenAyahNumber.value = null
    }

    fun stop() {
        clearPendingSpeech()
        speechSafetyJob?.cancel()
        speechSafetyJob = null
        activeUtteranceId = null
        activeSpeechOnDone = null
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        resetAfterMediaFinished()
    }

    private fun releaseMediaPlayer() {
        val mp = activeMediaPlayer
        activeMediaPlayer = null
        val prepared = isMediaPrepared
        isMediaPrepared = false
        if (mp != null) {
            try {
                if (prepared && mp.isPlaying) {
                    mp.stop()
                }
            } catch (_: Exception) {
            }
            try {
                mp.reset()
            } catch (_: Exception) {
            }
            try {
                mp.release()
            } catch (_: Exception) {
            }
        }
    }

    fun release() {
        stop()
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        isTtsReady = false
    }

    private fun vibrateGentle() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 120, 80, 120), -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(200)
            }
        } catch (_: Exception) {
        }
    }
}
