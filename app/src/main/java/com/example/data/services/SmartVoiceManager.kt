package com.example.data.services

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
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
import kotlin.math.sin

class SmartVoiceManager(private val context: Context) {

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

    private var toneJob: Job? = null
    private val audioTrackLock = Any()
    private var activeAudioTrack: AudioTrack? = null

    private fun playChimeSequence(
        freqs: List<Double>,
        repeatCount: Int = 1,
        isAdhanReminder: Boolean = false,
        utteranceId: String = "chime"
    ) {
        _isSpeaking.value = true
        if (isAdhanReminder) {
            _isAdhanReminderPlaying.value = true
            _activeAdhanReminderSoundId.value = utteranceId
        }
        playArpeggioTone(
            frequencies = freqs,
            repeatCount = repeatCount,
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
        _currentSpokenAyahNumber.value = ayahNumber
        _isSpeaking.value = true
        playHarmonicTone(523.25, 450, markCompleted = true) {
            _currentSpokenAyahNumber.value = null
            onDone()
        }
    }

    /**
     * Play Pre-Prayer reminder chime (without robotic TTS)
     */
    fun playPrePrayerReminder(soundType: String = "chime_makkah") {
        stop()
        vibrateGentle()

        when (soundType) {
            "chime_soft" -> {
                _isSpeaking.value = true
                playHarmonicTone(528.0, 1200, markCompleted = true)
            }
            "chime_madinah" -> {
                playChimeSequence(listOf(523.25, 659.25, 783.99, 1046.50))
            }
            else -> {
                playChimeSequence(listOf(440.0, 554.37, 659.25, 880.0))
            }
        }
    }

    /**
     * Play Salawat reminder chime with chosen sound type (without robotic TTS)
     */
    fun playSalawatReminder(soundType: String = "chime_madinah") {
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
            "adhan_reminder_makkah", "chime_makkah" -> {
                playChimeSequence(listOf(440.0, 554.37, 659.25, 880.0))
            }
            "chime_soft", "chime_fajr" -> {
                playChimeSequence(listOf(528.0, 660.0, 784.0))
            }
            else -> {
                playChimeSequence(listOf(523.25, 659.25, 783.99, 1046.50))
            }
        }
    }

    /**
     * Play dedicated chime for Adhan Reminder (صوت تذكير الأذان) without robotic TTS
     */
    fun playAdhanReminderSound(soundId: String = "adhan_reminder_takbeer") {
        stop()
        vibrateGentle()
        _isSpeaking.value = true
        _isAdhanReminderPlaying.value = true
        _activeAdhanReminderSoundId.value = soundId

        when (soundId) {
            "adhan_reminder_soft", "chime_soft" -> {
                playArpeggioTone(
                    frequencies = listOf(440.0, 523.25, 659.25),
                    repeatCount = 2,
                    markCompleted = true
                )
            }
            "adhan_reminder_makkah", "chime_makkah" -> {
                playArpeggioTone(
                    frequencies = listOf(523.25, 659.25, 783.99, 1046.50),
                    repeatCount = 2,
                    markCompleted = true
                )
            }
            "adhan_reminder_voice" -> {
                playArpeggioTone(
                    frequencies = listOf(440.0, 554.37, 659.25, 880.0),
                    repeatCount = 2,
                    markCompleted = true
                )
            }
            "adhan_reminder_ayah" -> {
                playArpeggioTone(
                    frequencies = listOf(528.0, 660.0, 792.0),
                    repeatCount = 2,
                    markCompleted = true
                )
            }
            else -> {
                playArpeggioTone(
                    frequencies = listOf(587.33, 739.99, 880.0),
                    repeatCount = 2,
                    markCompleted = true
                )
            }
        }
    }

    fun stopAdhanReminderSound() {
        stop()
    }

    /**
     * Trigger subtle non-robot audio cue when user requests Dhikr chime
     */
    fun speakDhikr(dhikrText: String) {
        stop()
        vibrateGentle()
        _isSpeaking.value = true
        playHarmonicTone(528.0, 450, markCompleted = true)
    }

    fun stop() {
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

