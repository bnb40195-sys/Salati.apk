package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.util.Log
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppPreferences
import com.example.data.local.IslamicDataset
import com.example.data.services.AudioPlayerManager
import com.example.data.services.PlaybackState

data class QuranWidgetPlayerState(
    val surahNumber: Int = 36,
    val surahTitleAr: String = "سورة يس",
    val qariNameAr: String = "",
    val customQariId: String = "",
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isLooping: Boolean = false,
    val isFavorite: Boolean = false
)

object QuranWidgetStateStore {
    private const val PREFS_NAME = "deeni_widget_player"
    private const val KEY_SURAH_NUMBER = "surah_number"
    private const val KEY_QARI_NAME = "qari_name"
    private const val KEY_CUSTOM_QARI_ID = "custom_qari_id"
    private const val KEY_IS_PLAYING = "is_playing"
    private const val KEY_IS_BUFFERING = "is_buffering"
    private const val KEY_IS_LOOPING = "is_looping"
    private const val KEY_FAVORITES = "favorite_surahs"
    const val DEFAULT_SURAH_NUMBER = 36 // سورة يس

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun surahTitleFor(surahNumber: Int): String {
        val safe = surahNumber.coerceIn(1, 114)
        val surah = IslamicDataset.surahs.firstOrNull { it.number == safe }
        return if (surah != null) "سورة ${surah.nameAr}" else "سورة يس"
    }

    fun read(context: Context): QuranWidgetPlayerState {
        val p = prefs(context)
        val surahNum = p.getInt(KEY_SURAH_NUMBER, DEFAULT_SURAH_NUMBER).coerceIn(1, 114)
        val favs = p.getStringSet(KEY_FAVORITES, emptySet()).orEmpty()
        return QuranWidgetPlayerState(
            surahNumber = surahNum,
            surahTitleAr = surahTitleFor(surahNum),
            qariNameAr = p.getString(KEY_QARI_NAME, "").orEmpty(),
            customQariId = p.getString(KEY_CUSTOM_QARI_ID, "").orEmpty(),
            isPlaying = p.getBoolean(KEY_IS_PLAYING, false),
            isBuffering = p.getBoolean(KEY_IS_BUFFERING, false),
            isLooping = p.getBoolean(KEY_IS_LOOPING, false),
            isFavorite = favs.contains(surahNum.toString())
        )
    }

    fun setCustomQariId(context: Context, qariId: String) {
        val clean = qariId.trim()
        val resolvedName = if (clean.isNotEmpty()) {
            IslamicDataset.qaris.firstOrNull { it.id == clean }?.nameAr.orEmpty()
        } else {
            ""
        }
        prefs(context).edit().apply {
            putString(KEY_CUSTOM_QARI_ID, clean)
            if (resolvedName.isNotEmpty()) {
                putString(KEY_QARI_NAME, resolvedName)
            }
        }.apply()
    }

    fun setSurah(context: Context, surahNumber: Int, qariNameAr: String? = null) {
        val safe = surahNumber.coerceIn(1, 114)
        prefs(context).edit().apply {
            putInt(KEY_SURAH_NUMBER, safe)
            if (qariNameAr != null) putString(KEY_QARI_NAME, qariNameAr)
        }.apply()
    }

    fun setPlaybackFlags(
        context: Context,
        isPlaying: Boolean,
        isBuffering: Boolean = false,
        isLooping: Boolean? = null
    ) {
        prefs(context).edit().apply {
            putBoolean(KEY_IS_PLAYING, isPlaying)
            putBoolean(KEY_IS_BUFFERING, isBuffering)
            if (isLooping != null) putBoolean(KEY_IS_LOOPING, isLooping)
        }.apply()
    }

    fun toggleFavorite(context: Context, surahNumber: Int): Boolean {
        val p = prefs(context)
        val key = surahNumber.coerceIn(1, 114).toString()
        val updated = p.getStringSet(KEY_FAVORITES, emptySet()).orEmpty().toMutableSet()
        val added = if (updated.contains(key)) {
            updated.remove(key)
            false
        } else {
            updated.add(key)
            true
        }
        p.edit().putStringSet(KEY_FAVORITES, updated).apply()
        return added
    }

    fun toggleLooping(context: Context): Boolean {
        val p = prefs(context)
        val next = !p.getBoolean(KEY_IS_LOOPING, false)
        p.edit().putBoolean(KEY_IS_LOOPING, next).apply()
        return next
    }

    fun syncFromPlaybackState(context: Context, state: PlaybackState) {
        val p = prefs(context)
        val editor = p.edit()
        if (state.surahNumber in 1..114) {
            editor.putInt(KEY_SURAH_NUMBER, state.surahNumber)
            val cleanSubtitle = state.currentSubtitle
                .replace("• بدون نت ✓", "")
                .replace("تشغيل محلي بدون نت ✓", "")
                .trim()
            if (cleanSubtitle.isNotEmpty()) {
                editor.putString(KEY_QARI_NAME, cleanSubtitle)
            }
            editor.putBoolean(KEY_IS_PLAYING, state.isPlaying)
            editor.putBoolean(KEY_IS_BUFFERING, state.isBuffering)
            editor.putBoolean(KEY_IS_LOOPING, state.isLooping)
        } else if (!state.isPlaying && !state.isBuffering && state.currentTitle.isEmpty()) {
            editor.putBoolean(KEY_IS_PLAYING, false)
            editor.putBoolean(KEY_IS_BUFFERING, false)
        }
        editor.apply()
    }
}

class QuranPlayerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        appWidgetIds.forEach { id -> WidgetStyleStore.deletePlayer(context, id) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_UPDATE_PLAYER_WIDGET -> updateAllWidgets(context)
            ACTION_TOGGLE_FAVORITE -> {
                val state = QuranWidgetStateStore.read(context)
                QuranWidgetStateStore.toggleFavorite(context, state.surahNumber)
                updateAllWidgets(context)
            }
            ACTION_TOGGLE_REPEAT -> {
                val nextLoop = QuranWidgetStateStore.toggleLooping(context)
                AudioPlayerManager.activePlayer?.setLooping(nextLoop)
                QuranWidgetPlaybackService.updateLoopingIfRunning(nextLoop)
                updateAllWidgets(context)
            }
            ACTION_PREV_SURAH -> stepSurah(context, delta = -1)
            ACTION_NEXT_SURAH -> stepSurah(context, delta = +1)
            ACTION_PLAY_PAUSE -> handlePlayPause(context)
        }
    }

    private fun stepSurah(context: Context, delta: Int) {
        val current = QuranWidgetStateStore.read(context)
        val nextNum = when {
            current.surahNumber + delta > 114 -> 1
            current.surahNumber + delta < 1 -> 114
            else -> current.surahNumber + delta
        }
        val wasActive = current.isPlaying || current.isBuffering
        QuranWidgetStateStore.setSurah(context, nextNum)
        if (!wasActive) {
            QuranWidgetStateStore.setPlaybackFlags(context, isPlaying = false, isBuffering = false)
            updateAllWidgets(context)
            return
        }
        QuranWidgetStateStore.setPlaybackFlags(context, isPlaying = false, isBuffering = true)
        updateAllWidgets(context)
        QuranWidgetPlaybackService.sendCommand(context, QuranWidgetPlaybackService.ACTION_PLAY_SURAH, nextNum)
    }

    private fun handlePlayPause(context: Context) {
        val inAppPlayer = AudioPlayerManager.activePlayer
        if (inAppPlayer != null && !QuranWidgetPlaybackService.isRunning) {
            val st = inAppPlayer.playbackState.value
            if (st.surahNumber in 1..114 && (st.isPlaying || st.isBuffering || inAppPlayer.hasPreparedAudio())) {
                if (st.isBuffering && !st.isPlaying) {
                    inAppPlayer.stopAudio()
                } else {
                    inAppPlayer.togglePlayPause()
                }
                QuranWidgetStateStore.syncFromPlaybackState(context, inAppPlayer.playbackState.value)
                updateAllWidgets(context)
                return
            }
        }
        val state = QuranWidgetStateStore.read(context)
        QuranWidgetPlaybackService.sendCommand(
            context,
            QuranWidgetPlaybackService.ACTION_PLAY_PAUSE,
            state.surahNumber
        )
    }

    companion object {
        private const val TAG = "QuranPlayerWidget"
        const val ACTION_UPDATE_PLAYER_WIDGET = "com.example.widget.ACTION_UPDATE_PLAYER_WIDGET"
        const val ACTION_PLAY_PAUSE = "com.example.widget.ACTION_PLAYER_PLAY_PAUSE"
        const val ACTION_PREV_SURAH = "com.example.widget.ACTION_PLAYER_PREV"
        const val ACTION_NEXT_SURAH = "com.example.widget.ACTION_PLAYER_NEXT"
        const val ACTION_TOGGLE_FAVORITE = "com.example.widget.ACTION_PLAYER_FAVORITE"
        const val ACTION_TOGGLE_REPEAT = "com.example.widget.ACTION_PLAYER_REPEAT"

        fun updateAllWidgets(context: Context) {
            runCatching {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val ids = appWidgetManager.getAppWidgetIds(ComponentName(context, QuranPlayerWidgetProvider::class.java))
                ids.forEach { id -> updateWidget(context, appWidgetManager, id) }
            }.onFailure { e ->
                Log.w(TAG, "Failed updating Quran player widgets", e)
            }
        }

        fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val views = try {
                buildRemoteViews(context, appWidgetId)
            } catch (e: Exception) {
                Log.e(TAG, "Error building Quran player widget views", e)
                RemoteViews(context.packageName, R.layout.widget_quran_player)
            }
            runCatching { appWidgetManager.updateAppWidget(appWidgetId, views) }
        }

        fun buildRemoteViews(context: Context, appWidgetId: Int = WidgetStyleStore.DEFAULT_WIDGET_ID): RemoteViews {
            val state = QuranWidgetStateStore.read(context)
            val config = WidgetStyleStore.readPlayer(context, appWidgetId)
            val primaryColor = WidgetStyleStore.toOpaqueColorInt(config.textColorHex)
            val secondaryColor = WidgetStyleStore.toOpaqueColorInt(config.secondaryTextColorHex)
            val accentColor = WidgetStyleStore.toOpaqueColorInt(config.accentColorHex)
            val titleSizeSp = (17f * config.fontScale).coerceIn(13f, 22f)
            val subtitleSizeSp = (10.5f * config.fontScale).coerceIn(9f, 15f)

            val views = RemoteViews(context.packageName, R.layout.widget_quran_player)
            WidgetStyleStore.applyBackgroundTint(
                views = views,
                bgImageId = R.id.widget_player_bg_image,
                overlayImageId = R.id.widget_player_bg_overlay,
                config = config
            )

            views.setTextViewText(R.id.widget_player_surah_title, state.surahTitleAr)
            views.setTextColor(R.id.widget_player_surah_title, primaryColor)
            views.setTextViewTextSize(R.id.widget_player_surah_title, TypedValue.COMPLEX_UNIT_SP, titleSizeSp)

            val effectiveQariId = config.customQariId.ifBlank { state.customQariId }
            val resolvedCustomQariName = if (effectiveQariId.isNotBlank()) {
                IslamicDataset.qaris.firstOrNull { it.id == effectiveQariId }?.nameAr.orEmpty()
            } else {
                ""
            }
            val subtitleText = when {
                state.isBuffering -> "جارٍ التحميل..."
                resolvedCustomQariName.isNotBlank() -> resolvedCustomQariName
                state.qariNameAr.isNotBlank() -> state.qariNameAr
                else -> runCatching {
                    val qariId = AppPreferences(context).selectedQariId.value
                    IslamicDataset.qaris.firstOrNull { it.id == qariId }?.nameAr.orEmpty()
                }.getOrDefault("")
            }
            val showSub = config.showSubtitle &&
                subtitleText.isNotBlank() &&
                (state.isBuffering || state.isPlaying || effectiveQariId.isNotBlank())
            if (showSub) {
                views.setViewVisibility(R.id.widget_player_subtitle, View.VISIBLE)
                views.setTextViewText(R.id.widget_player_subtitle, subtitleText)
                views.setTextColor(R.id.widget_player_subtitle, secondaryColor)
                views.setTextViewTextSize(R.id.widget_player_subtitle, TypedValue.COMPLEX_UNIT_SP, subtitleSizeSp)
            } else {
                views.setViewVisibility(R.id.widget_player_subtitle, View.GONE)
            }

            // Artwork visibility
            views.setViewVisibility(
                R.id.widget_player_artwork_container,
                if (config.showArtwork) View.VISIBLE else View.GONE
            )

            // Favorite star
            views.setViewVisibility(
                R.id.widget_player_btn_fav,
                if (config.showFavButton) View.VISIBLE else View.GONE
            )
            views.setImageViewResource(
                R.id.widget_player_btn_fav,
                if (state.isFavorite) R.drawable.ic_widget_star_filled else R.drawable.ic_widget_star_outline
            )
            views.setInt(
                R.id.widget_player_btn_fav,
                "setColorFilter",
                if (state.isFavorite) Color.parseColor("#FACC15") else primaryColor
            )

            // Prev / Next tint
            views.setInt(R.id.widget_player_btn_prev, "setColorFilter", primaryColor)
            views.setInt(R.id.widget_player_btn_next, "setColorFilter", primaryColor)

            // Play / Pause
            val isActive = state.isPlaying || state.isBuffering
            views.setImageViewResource(
                R.id.widget_player_btn_play_pause,
                if (isActive) R.drawable.ic_widget_pause else R.drawable.ic_widget_play
            )
            views.setInt(R.id.widget_player_btn_play_pause, "setColorFilter", primaryColor)
            views.setContentDescription(
                R.id.widget_player_btn_play_pause,
                context.getString(if (isActive) R.string.widget_player_pause_cd else R.string.widget_player_play_cd)
            )

            // Repeat toggle tint
            views.setViewVisibility(
                R.id.widget_player_btn_repeat,
                if (config.showRepeatButton) View.VISIBLE else View.GONE
            )
            views.setInt(
                R.id.widget_player_btn_repeat,
                "setColorFilter",
                if (state.isLooping) accentColor else primaryColor
            )

            // Click bindings
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(MainActivity.EXTRA_OPEN_TAB, "QURAN")
            }
            val openPending = PendingIntent.getActivity(
                context,
                6001,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_player_header, openPending)
            views.setOnClickPendingIntent(R.id.widget_player_artwork_container, openPending)

            fun broadcastPending(action: String, reqCode: Int): PendingIntent {
                val i = Intent(context, QuranPlayerWidgetProvider::class.java).apply {
                    this.action = action
                }
                return PendingIntent.getBroadcast(
                    context,
                    reqCode,
                    i,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            }

            views.setOnClickPendingIntent(R.id.widget_player_btn_fav, broadcastPending(ACTION_TOGGLE_FAVORITE, 6011))
            views.setOnClickPendingIntent(R.id.widget_player_btn_prev, broadcastPending(ACTION_PREV_SURAH, 6012))
            views.setOnClickPendingIntent(R.id.widget_player_btn_play_pause, broadcastPending(ACTION_PLAY_PAUSE, 6013))
            views.setOnClickPendingIntent(R.id.widget_player_btn_next, broadcastPending(ACTION_NEXT_SURAH, 6014))
            views.setOnClickPendingIntent(R.id.widget_player_btn_repeat, broadcastPending(ACTION_TOGGLE_REPEAT, 6015))

            return views
        }
    }
}
