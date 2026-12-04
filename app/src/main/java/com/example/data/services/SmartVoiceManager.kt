package com.example.data.services

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import kotlinx.coroutines.CancellationException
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
import java.util.Locale
import kotlin.math.sin

class SmartVoiceManager(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private var availableArabicVoices: List<Voice> = emptyList()
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isAdhanReminderPlaying = MutableStateFlow(false)
    val isAdhanReminderPlaying: StateFlow<Boolean> = _isAdhanReminderPlaying.asStateFlow()

    private val _activeAdhanReminderSoundId = MutableStateFlow<String?>(null)
    val activeAdhanReminderSoundId: StateFlow<String?> = _activeAdhanReminderSoundId.asStateFlow()

    private val _currentSpokenAyahNumber = MutableStateFlow<Int?>(null)
    val currentSpokenAyahNumber: StateFlow<Int?> = _currentSpokenAyahNumber.asStateFlow()

    private var onCompletionCallback: (() -> Unit)? = null
    private var toneJob: Job? = null
    private val audioTrackLock = Any()
    private var activeAudioTrack: AudioTrack? = null

    init {
        initializeTts()
    }

    private fun initializeTts() {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val arabicLocale = Locale("ar")
                val result = tts?.setLanguage(arabicLocale)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.language = Locale.getDefault()
                }
                try {
                    availableArabicVoices = tts?.voices
                        ?.filter { it.locale.language.equals("ar", ignoreCase = true) }
                        ?.sortedBy { it.name }
                        ?: emptyList()
                } catch (_: Exception) {
                    availableArabicVoices = emptyList()
                }
                tts?.setPitch(0.95f)
                tts?.setSpeechRate(0.85f)

                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                        if (utteranceId?.startsWith("adhan_reminder_") == true) {
                            _isAdhanReminderPlaying.value = true
                            _activeAdhanReminderSoundId.value = utteranceId
                        }
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                        _isAdhanReminderPlaying.value = false
                        _activeAdhanReminderSoundId.value = null
                        _currentSpokenAyahNumber.value = null
                        scope.launch {
                            onCompletionCallback?.invoke()
                        }
                    }

                    override fun onStop(utteranceId: String?, interrupted: Boolean) {
                        _isSpeaking.value = false
                        _isAdhanReminderPlaying.value = false
                        _activeAdhanReminderSoundId.value = null
                        _currentSpokenAyahNumber.value = null
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                        _isAdhanReminderPlaying.value = false
                        _activeAdhanReminderSoundId.value = null
                        _currentSpokenAyahNumber.value = null
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        _isSpeaking.value = false
                        _isAdhanReminderPlaying.value = false
                        _activeAdhanReminderSoundId.value = null
                        _currentSpokenAyahNumber.value = null
                    }
                })
                isTtsReady = true
            }
        }
    }

    private fun speakWithFallback(
        text: String,
        utteranceId: String,
        pitch: Float,
        speechRate: Float,
        fallbackFreqs: List<Double>,
        isAdhanReminder: Boolean = false
    ) {
        _isSpeaking.value = true
        if (isAdhanReminder) {
            _isAdhanReminderPlaying.value = true
            _activeAdhanReminderSoundId.value = utteranceId
        }
        val engine = tts
        if (isTtsReady && engine != null) {
            engine.setPitch(pitch)
            engine.setSpeechRate(speechRate)
            val params = Bundle().apply {
                putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, utteranceId)
            }
            val res = engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
            if (res == TextToSpeech.SUCCESS) {
                return
            }
        }
        playArpeggioTone(
            frequencies = fallbackFreqs,
            repeatCount = if (isAdhanReminder) 2 else 1,
            markCompleted = true
        )
    }

    /**
     * Smart offline Quranic recitation of a specific Ayah text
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
        onCompletionCallback = onDone
        _currentSpokenAyahNumber.value = ayahNumber
        _isSpeaking.value = true

        val (pitch, rateMult, voiceIdx) = qariVoiceParams(qariId)
        val cleaned = cleanArabicForTts(ayahText).ifBlank { ayahText }
        val engine = tts
        if (isTtsReady && engine != null) {
            if (availableArabicVoices.isNotEmpty()) {
                try {
                    engine.voice = availableArabicVoices[voiceIdx % availableArabicVoices.size]
                } catch (_: Exception) {
                }
            }
            engine.setPitch(pitch.coerceIn(0.7f, 1.3f))
            engine.setSpeechRate((speechRate * rateMult).coerceIn(0.6f, 1.8f))
            val utteranceId = "ayah_${qariId ?: "def"}_${ayahNumber}_${System.currentTimeMillis()}"
            val params = Bundle().apply {
                putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, utteranceId)
            }
            val res = engine.speak(cleaned, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
            if (res == TextToSpeech.SUCCESS) return
        }

        val estimatedDurationMs = (cleaned.split(Regex("\\s+")).size * 340L)
            .coerceIn(900L, 4500L)
        playHarmonicTone(440.0, estimatedDurationMs.toInt(), markCompleted = true) {
            _currentSpokenAyahNumber.value = null
            onDone()
        }
    }

    private fun qariVoiceParams(qariId: String?): Triple<Float, Float, Int> {
        return when (qariId) {
            "alafasy", "mishary_alafasy" -> Triple(0.96f, 1.00f, 0)
            "abdelaziz_suhaim" -> Triple(0.94f, 0.94f, 1)
            "yasser_dossari", "yasser_dosari" -> Triple(0.85f, 0.95f, 2)
            "maher", "maher_muaiqly" -> Triple(0.93f, 0.98f, 3)
            "sudais" -> Triple(0.89f, 1.02f, 4)
            "minshawi" -> Triple(0.88f, 0.90f, 0)
            "husary", "husary_warsh", "husary_qalun" -> Triple(0.87f, 0.88f, 1)
            "basit", "basit_warsh" -> Triple(0.91f, 0.92f, 2)
            "ajamy" -> Triple(0.95f, 0.97f, 3)
            "koshi_warsh", "jaza_warsh", "qzb_warsh" -> Triple(0.90f, 0.93f, 4)
            else -> Triple(0.92f, 0.96f, kotlin.math.abs((qariId ?: "").hashCode()) % 5)
        }
    }

    /**
     * Recite the Pre-Prayer reminder verse:
     * "إن الصلاة كانت على المؤمنين كتاباً موقوتا - صدق الله العظيم"
     */
    fun playPrePrayerReminder(soundType: String = "tts_verse") {
        stop()
        vibrateGentle()

        when (soundType) {
            "chime_soft" -> {
                _isSpeaking.value = true
                playHarmonicTone(528.0, 1200, markCompleted = true)
            }
            "chime_makkah" -> {
                _isSpeaking.value = true
                playArpeggioTone(listOf(440.0, 554.37, 659.25, 880.0), markCompleted = true)
            }
            else -> {
                val reminderText = "إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَوْقُوتًا. صَدَقَ اللهُ الْعَظِيمُ. اقْتَرَبَ وَقْتُ الصَّلَاةِ، تَهَيَّأْ لِلْوُقُوفِ بَيْنَ يَدَيْ اللهِ."
                speakWithFallback(
                    text = reminderText,
                    utteranceId = "pre_prayer",
                    pitch = 0.92f,
                    speechRate = 0.82f,
                    fallbackFreqs = listOf(528.0, 660.0, 792.0)
                )
            }
        }
    }

    /**
     * Recite Salawat on the Prophet ﷺ with chosen sound type
     */
    fun playSalawatReminder(soundType: String = "tts_calm") {
        stop()
        vibrateGentle()

        when (soundType) {
            "vibrate_only" -> {
                // Vibration already triggered
            }
            "chime_gentle" -> {
                _isSpeaking.value = true
                playHarmonicTone(660.0, 900, markCompleted = true)
            }
            "chime_madinah" -> {
                _isSpeaking.value = true
                playArpeggioTone(listOf(523.25, 659.25, 783.99, 1046.50), markCompleted = true)
            }
            "tts_ibrahimi" -> {
                speakWithFallback(
                    text = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ، كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ، إِنَّكَ حَمِيدٌ مَجِيدٌ.",
                    utteranceId = "salawat_ibrahimi",
                    pitch = 0.90f,
                    speechRate = 0.82f,
                    fallbackFreqs = listOf(440.0, 528.0, 660.0, 880.0)
                )
            }
            "voice_haram_makkah" -> {
                speakWithFallback(
                    text = "الصَّلَاةُ وَالسَّلَامُ عَلَيْكَ يَا رَسُولَ اللهِ. اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ.",
                    utteranceId = "salawat_haram",
                    pitch = 0.92f,
                    speechRate = 0.78f,
                    fallbackFreqs = listOf(523.25, 659.25, 783.99)
                )
            }
            "voice_madinah_nabawi" -> {
                speakWithFallback(
                    text = "يَا طَيِّبَةَ الْخَيْرِ، اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى نَبِيِّ الرَّحْمَةِ سَيِّدِنَا مُحَمَّدٍ.",
                    utteranceId = "salawat_madinah",
                    pitch = 0.98f,
                    speechRate = 0.82f,
                    fallbackFreqs = listOf(587.33, 739.99, 880.0)
                )
            }
            "tts_reverent" -> {
                speakWithFallback(
                    text = "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى سَيِّدِنَا وَنَبِيِّنَا مُحَمَّدٍ، وَعَلَى آلِهِ وَصَحْبِهِ أَجْمَعِينَ.",
                    utteranceId = "salawat_reverent",
                    pitch = 0.88f,
                    speechRate = 0.80f,
                    fallbackFreqs = listOf(440.0, 528.0, 660.0)
                )
            }
            else -> {
                speakWithFallback(
                    text = "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى نَبِيِّنَا مُحَمَّدٍ ﷺ.",
                    utteranceId = "salawat_calm",
                    pitch = 0.95f,
                    speechRate = 0.85f,
                    fallbackFreqs = listOf(528.0, 660.0, 784.0)
                )
            }
        }
    }

    /**
     * Play dedicated sound for Adhan Reminder (صوت تذكير الأذان)
     */
    fun playAdhanReminderSound(soundId: String = "adhan_reminder_takbeer") {
        stop()
        vibrateGentle()
        _isSpeaking.value = true
        _isAdhanReminderPlaying.value = true
        _activeAdhanReminderSoundId.value = soundId

        when (soundId) {
            "adhan_reminder_soft" -> {
                playArpeggioTone(
                    frequencies = listOf(440.0, 523.25, 659.25),
                    repeatCount = 3,
                    markCompleted = true
                )
            }
            "adhan_reminder_makkah" -> {
                playArpeggioTone(
                    frequencies = listOf(523.25, 659.25, 783.99, 1046.50),
                    repeatCount = 3,
                    markCompleted = true
                )
            }
            "adhan_reminder_voice" -> {
                speakWithFallback(
                    text = "تَذْكِيرُ الأَذَانِ: حَيَّ عَلَى الصَّلَاةِ، حَيَّ عَلَى الْفَلَاحِ، اقْتَرَبَ مَوْعِدُ الصَّلَاةِ.",
                    utteranceId = "adhan_reminder_voice",
                    pitch = 0.92f,
                    speechRate = 0.84f,
                    fallbackFreqs = listOf(440.0, 554.37, 659.25, 880.0),
                    isAdhanReminder = true
                )
            }
            "adhan_reminder_ayah" -> {
                speakWithFallback(
                    text = "إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَوْقُوتًا، تَهَيَّأْ لِصَلَاتِكَ يَرْحَمُكَ اللَّهُ.",
                    utteranceId = "adhan_reminder_ayah",
                    pitch = 0.90f,
                    speechRate = 0.82f,
                    fallbackFreqs = listOf(528.0, 660.0, 792.0),
                    isAdhanReminder = true
                )
            }
            else -> {
                speakWithFallback(
                    text = "اللَّهُ أَكْبَرُ اللَّهُ أَكْبَرُ، حَانَ تَذْكِيرُ الأَذَانِ، أَقِمِ الصَّلَاةَ.",
                    utteranceId = soundId.ifBlank { "adhan_reminder_takbeer" },
                    pitch = 0.90f,
                    speechRate = 0.82f,
                    fallbackFreqs = listOf(587.33, 739.99, 880.0),
                    isAdhanReminder = true
                )
            }
        }
    }

    fun stopAdhanReminderSound() {
        stop()
    }

    /**
     * Read any Dhikr out loud
     */
    fun speakDhikr(dhikrText: String) {
        stop()
        _isSpeaking.value = true
        val engine = tts
        if (isTtsReady && engine != null) {
            engine.setSpeechRate(0.85f)
            val params = Bundle().apply {
                putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "dhikr")
            }
            val res = engine.speak(cleanArabicForTts(dhikrText), TextToSpeech.QUEUE_FLUSH, params, "dhikr")
            if (res == TextToSpeech.SUCCESS) return
        }
        playHarmonicTone(440.0, 400, markCompleted = true)
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        toneJob?.cancel()
        toneJob = null
        releaseActiveAudioTrack()
        _isSpeaking.value = false
        _isAdhanReminderPlaying.value = false
        _activeAdhanReminderSoundId.value = null
        _currentSpokenAyahNumber.value = null
    }

    private fun releaseActiveAudioTrack() {
        synchronized(audioTrackLock) {
            val track = activeAudioTrack
            activeAudioTrack = null
            if (track != null) {
                try {
                    if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                        track.stop()
                    }
                } catch (_: Exception) {
                }
                try {
                    track.release()
                } catch (_: Exception) {
                }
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

    /**
     * Cleans verse text for smooth TTS pronunciation (removes ornate brackets and verse markers)
     */
    private fun cleanArabicForTts(text: String): String {
        return text
            .replace(Regex("[﴿﴾۝۞]"), "")
            .replace(Regex("[0-9٠-٩]+"), "")
            .trim()
    }

    private suspend fun playSingleToneSuspend(freqHz: Double, durationMs: Int) {
        val sampleRate = 44100
        val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
        val buffer = ShortArray(numSamples)

        for (i in 0 until numSamples) {
            val time = i.toDouble() / sampleRate
            val envelope = (1.0 - (i.toDouble() / numSamples)).coerceIn(0.0, 1.0)
            val wave = (sin(2.0 * Math.PI * freqHz * time) * 0.75 +
                    sin(2.0 * Math.PI * (freqHz * 2) * time) * 0.25) * envelope
            buffer[i] = (wave * Short.MAX_VALUE).toInt().toShort()
        }

        val audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(buffer.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        synchronized(audioTrackLock) {
            activeAudioTrack = audioTrack
        }

        try {
            audioTrack.write(buffer, 0, buffer.size)
            audioTrack.play()
            delay(durationMs.toLong() + 80L)
        } finally {
            synchronized(audioTrackLock) {
                if (activeAudioTrack === audioTrack) {
                    activeAudioTrack = null
                }
            }
            try {
                if (audioTrack.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    audioTrack.stop()
                }
            } catch (_: Exception) {
            }
            try {
                audioTrack.release()
            } catch (_: Exception) {
            }
        }
    }

    /**
     * Generates a pure harmonic sine wave chime (100% offline via AudioTrack)
     */
    private fun playHarmonicTone(
        freqHz: Double,
        durationMs: Int,
        markCompleted: Boolean = false,
        onFinished: (() -> Unit)? = null
    ) {
        toneJob?.cancel()
        toneJob = scope.launch(Dispatchers.Default) {
            try {
                playSingleToneSuspend(freqHz, durationMs)
                if (markCompleted && isActive) {
                    _isSpeaking.value = false
                    _isAdhanReminderPlaying.value = false
                    _activeAdhanReminderSoundId.value = null
                    scope.launch { onFinished?.invoke() }
                }
            } catch (_: CancellationException) {
                // Stopped by user
            } catch (e: Exception) {
                Log.e("SmartVoiceManager", "Error playing tone", e)
                if (markCompleted) {
                    _isSpeaking.value = false
                    _isAdhanReminderPlaying.value = false
                    _activeAdhanReminderSoundId.value = null
                }
            }
        }
    }

    /**
     * Generates an arpeggio chord of tones
     */
    private fun playArpeggioTone(
        frequencies: List<Double>,
        repeatCount: Int = 1,
        markCompleted: Boolean = false
    ) {
        toneJob?.cancel()
        toneJob = scope.launch(Dispatchers.Default) {
            try {
                repeat(repeatCount.coerceAtLeast(1)) { cycle ->
                    for (freq in frequencies) {
                        if (!isActive) break
                        playSingleToneSuspend(freq, 360)
                        delay(120)
                    }
                    if (cycle < repeatCount - 1 && isActive) {
                        delay(450)
                    }
                }
                if (markCompleted && isActive) {
                    _isSpeaking.value = false
                    _isAdhanReminderPlaying.value = false
                    _activeAdhanReminderSoundId.value = null
                }
            } catch (_: CancellationException) {
                // Stopped by user
            } catch (e: Exception) {
                Log.e("SmartVoiceManager", "Error playing arpeggio tone", e)
                if (markCompleted) {
                    _isSpeaking.value = false
                    _isAdhanReminderPlaying.value = false
                    _activeAdhanReminderSoundId.value = null
                }
            }
        }
    }
}

