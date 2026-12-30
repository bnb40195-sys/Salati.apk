package com.example.data.services

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build

/**
 * Lightweight ayah-by-ayah online audio streamer for Smart Recitation (التلاوة الذكية).
 * Supports playback speed, pause/resume, clean request cancellation, and fallback URL retry.
 */
class SmartRecitationPlayer {
    private var mediaPlayer: MediaPlayer? = null
    private var isPrepared: Boolean = false
    private var requestToken: Long = 0L

    fun playUrl(
        urls: List<String>,
        speed: Float = 1.0f,
        onBuffering: () -> Unit = {},
        onStarted: () -> Unit = {},
        onCompleted: () -> Unit = {},
        onError: () -> Unit = {}
    ) {
        val cleanUrls = urls.filter { it.isNotBlank() }.distinct()
        if (cleanUrls.isEmpty()) {
            onError()
            return
        }
        val token = ++requestToken
        onBuffering()
        tryPlayAtIndex(
            urls = cleanUrls,
            index = 0,
            token = token,
            speed = speed,
            onStarted = onStarted,
            onCompleted = onCompleted,
            onError = onError
        )
    }

    private fun tryPlayAtIndex(
        urls: List<String>,
        index: Int,
        token: Long,
        speed: Float,
        onStarted: () -> Unit,
        onCompleted: () -> Unit,
        onError: () -> Unit
    ) {
        if (token != requestToken) return
        releasePlayerOnly()
        val url = urls.getOrNull(index) ?: run {
            onError()
            return
        }
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { prepared ->
                    if (token != requestToken) {
                        runCatching { prepared.release() }
                        return@setOnPreparedListener
                    }
                    isPrepared = true
                    applySpeed(prepared, speed)
                    runCatching {
                        prepared.start()
                        onStarted()
                    }.onFailure {
                        tryPlayAtIndex(urls, index + 1, token, speed, onStarted, onCompleted, onError)
                    }
                }
                setOnCompletionListener {
                    if (token == requestToken) {
                        onCompleted()
                    }
                }
                setOnErrorListener { _, _, _ ->
                    if (token == requestToken) {
                        tryPlayAtIndex(urls, index + 1, token, speed, onStarted, onCompleted, onError)
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (_: Exception) {
            tryPlayAtIndex(urls, index + 1, token, speed, onStarted, onCompleted, onError)
        }
    }

    fun pause() {
        runCatching {
            if (isPrepared && mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        }
    }

    fun resume(speed: Float = 1.0f): Boolean {
        val mp = mediaPlayer ?: return false
        if (!isPrepared) return false
        return runCatching {
            applySpeed(mp, speed)
            mp.start()
            true
        }.getOrDefault(false)
    }

    fun setSpeed(speed: Float) {
        val mp = mediaPlayer ?: return
        if (isPrepared) {
            applySpeed(mp, speed)
        }
    }

    private fun applySpeed(mp: MediaPlayer, speed: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                val safeSpeed = speed.coerceIn(0.5f, 2.0f)
                val params = mp.playbackParams
                params.speed = safeSpeed
                mp.playbackParams = params
            }
        }
    }

    fun stop() {
        requestToken++
        releasePlayerOnly()
    }

    fun release() {
        stop()
    }

    private fun releasePlayerOnly() {
        isPrepared = false
        val old = mediaPlayer
        mediaPlayer = null
        if (old != null) {
            runCatching {
                old.setOnPreparedListener(null)
                old.setOnCompletionListener(null)
                old.setOnErrorListener(null)
                old.reset()
                old.release()
            }
        }
    }
}
