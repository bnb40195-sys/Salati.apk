package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppPreferences
import com.example.data.local.DailyInspirationDataset
import com.example.data.local.DailyInspirationItem
import com.example.data.services.DigitFormatter
import com.example.data.services.ReminderDeepLink
import com.example.data.services.ReminderDestination
import kotlin.random.Random

object QuoteHadithWidgetCatalog {
    fun itemsForMode(mode: String): List<DailyInspirationItem> {
        return when (mode) {
            WidgetAppearanceConfig.QUOTE_MODE_HADITH -> DailyInspirationDataset.hadiths
            WidgetAppearanceConfig.QUOTE_MODE_QUOTE -> DailyInspirationDataset.quotes
            WidgetAppearanceConfig.QUOTE_MODE_WISDOM -> DailyInspirationDataset.wisdoms
            else -> buildList {
                val maxSize = maxOf(
                    DailyInspirationDataset.hadiths.size,
                    DailyInspirationDataset.quotes.size,
                    DailyInspirationDataset.wisdoms.size
                )
                for (i in 0 until maxSize) {
                    DailyInspirationDataset.hadiths.getOrNull(i)?.let { add(it) }
                    DailyInspirationDataset.quotes.getOrNull(i)?.let { add(it) }
                    DailyInspirationDataset.wisdoms.getOrNull(i)?.let { add(it) }
                }
            }
        }
    }

    fun getAt(mode: String, index: Int): DailyInspirationItem {
        val list = itemsForMode(mode)
        if (list.isEmpty()) return DailyInspirationDataset.hadiths.first()
        val safe = ((index % list.size) + list.size) % list.size
        return list[safe]
    }
}

class QuoteHadithWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        appWidgetIds.forEach { id ->
            editor.remove(keyForWidget(id))
            WidgetStyleStore.deleteQuote(context, id)
        }
        editor.apply()
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_REFRESH_QUOTE -> {
                val widgetId = intent.getIntExtra(
                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID
                )
                val appWidgetManager = AppWidgetManager.getInstance(context)
                if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    val mode = WidgetStyleStore.readQuote(context, widgetId).quoteMode
                    advanceQuoteIndex(context, widgetId, mode)
                    updateWidget(context, appWidgetManager, widgetId)
                } else {
                    val defaultMode = WidgetStyleStore.readQuote(context, DEFAULT_WIDGET_KEY_ID).quoteMode
                    advanceQuoteIndex(context, DEFAULT_WIDGET_KEY_ID, defaultMode)
                    val ids = appWidgetManager.getAppWidgetIds(
                        ComponentName(context, QuoteHadithWidgetProvider::class.java)
                    )
                    ids.forEach { id ->
                        val mode = WidgetStyleStore.readQuote(context, id).quoteMode
                        advanceQuoteIndex(context, id, mode)
                        updateWidget(context, appWidgetManager, id)
                    }
                }
            }
            ACTION_UPDATE_QUOTE_WIDGET -> updateAllWidgets(context)
        }
    }

    companion object {
        private const val TAG = "QuoteHadithWidget"
        const val PREFS_NAME = "deeni_widget_quote"
        const val ACTION_REFRESH_QUOTE = "com.example.widget.ACTION_REFRESH_QUOTE"
        const val ACTION_UPDATE_QUOTE_WIDGET = "com.example.widget.ACTION_UPDATE_QUOTE_WIDGET"
        private const val DEFAULT_WIDGET_KEY_ID = 0

        private fun keyForWidget(appWidgetId: Int): String = "quote_idx_$appWidgetId"

        fun getSavedIndex(
            context: Context,
            appWidgetId: Int = DEFAULT_WIDGET_KEY_ID,
            mode: String = WidgetStyleStore.readQuote(context, appWidgetId).quoteMode
        ): Int {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val raw = prefs.getInt(keyForWidget(appWidgetId), 0)
            val size = QuoteHadithWidgetCatalog.itemsForMode(mode).size.coerceAtLeast(1)
            return ((raw % size) + size) % size
        }

        fun advanceQuoteIndex(
            context: Context,
            appWidgetId: Int = DEFAULT_WIDGET_KEY_ID,
            mode: String = WidgetStyleStore.readQuote(context, appWidgetId).quoteMode
        ): Int {
            val size = QuoteHadithWidgetCatalog.itemsForMode(mode).size
            if (size <= 1) return 0
            val current = getSavedIndex(context, appWidgetId, mode)
            val step = Random.nextInt(1, size)
            val next = (current + step) % size
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(keyForWidget(appWidgetId), next)
                .apply()
            return next
        }

        fun updateAllWidgets(context: Context) {
            runCatching {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val ids = appWidgetManager.getAppWidgetIds(
                    ComponentName(context, QuoteHadithWidgetProvider::class.java)
                )
                ids.forEach { id -> updateWidget(context, appWidgetManager, id) }
            }.onFailure { e ->
                Log.w(TAG, "Failed updating Quote/Hadith widgets", e)
            }
        }

        fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val views = try {
                buildRemoteViews(context, appWidgetId)
            } catch (e: Exception) {
                Log.e(TAG, "Error building Quote/Hadith widget views", e)
                RemoteViews(context.packageName, R.layout.widget_quote_hadith)
            }
            runCatching { appWidgetManager.updateAppWidget(appWidgetId, views) }
        }

        fun buildRemoteViews(context: Context, appWidgetId: Int = DEFAULT_WIDGET_KEY_ID): RemoteViews {
            val config = WidgetStyleStore.readQuote(context, appWidgetId)
            val index = getSavedIndex(context, appWidgetId, config.quoteMode)
            val item = QuoteHadithWidgetCatalog.getAt(config.quoteMode, index)
            val digitType = runCatching { AppPreferences(context).digitType.value }.getOrDefault("western")

            val displayText = if (config.customText.isNotBlank()) config.customText.trim() else item.textAr
            val displayRef = if (config.customReference.isNotBlank()) {
                config.customReference.trim()
            } else {
                item.referenceAr
            }

            val baseTextSp = when {
                displayText.length > 130 -> 13.5f
                displayText.length > 90 -> 15f
                displayText.length > 60 -> 16.5f
                else -> 18.5f
            }
            val scaledTextSp = (baseTextSp * config.fontScale).coerceIn(11f, 26f)
            val scaledBadgeSp = (11.5f * config.fontScale).coerceIn(9.5f, 16f)
            val scaledRefSp = (12f * config.fontScale).coerceIn(9.5f, 17f)

            val views = RemoteViews(context.packageName, R.layout.widget_quote_hadith)
            WidgetStyleStore.applyBackgroundTint(
                views = views,
                bgImageId = R.id.widget_quote_bg_image,
                overlayImageId = R.id.widget_quote_bg_overlay,
                config = config
            )

            views.setViewVisibility(
                R.id.widget_quote_badge,
                if (config.showBadgeHeader) View.VISIBLE else View.GONE
            )
            views.setTextViewText(R.id.widget_quote_badge, item.type.titleAr)
            views.setTextColor(R.id.widget_quote_badge, WidgetStyleStore.toOpaqueColorInt(config.accentColorHex))
            views.setTextViewTextSize(R.id.widget_quote_badge, TypedValue.COMPLEX_UNIT_SP, scaledBadgeSp)

            views.setTextViewText(R.id.widget_quote_text, DigitFormatter.format(displayText, digitType))
            views.setTextColor(R.id.widget_quote_text, WidgetStyleStore.toOpaqueColorInt(config.textColorHex))
            views.setTextViewTextSize(R.id.widget_quote_text, TypedValue.COMPLEX_UNIT_SP, scaledTextSp)

            val showRef = config.showReference && displayRef.isNotBlank()
            views.setViewVisibility(R.id.widget_quote_ref, if (showRef) View.VISIBLE else View.GONE)
            views.setTextViewText(R.id.widget_quote_ref, DigitFormatter.format(displayRef, digitType))
            views.setTextColor(R.id.widget_quote_ref, WidgetStyleStore.toOpaqueColorInt(config.secondaryTextColorHex))
            views.setTextViewTextSize(R.id.widget_quote_ref, TypedValue.COMPLEX_UNIT_SP, scaledRefSp)

            views.setViewVisibility(
                R.id.widget_quote_refresh,
                if (config.showRefreshButton) View.VISIBLE else View.GONE
            )
            views.setInt(
                R.id.widget_quote_refresh,
                "setColorFilter",
                WidgetStyleStore.toOpaqueColorInt(config.textColorHex)
            )

            val openIntent = Intent(context, MainActivity::class.java).apply {
                action = "com.example.widget.ACTION_OPEN_QUOTE_$appWidgetId"
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                ReminderDeepLink.applyToIntent(
                    this,
                    ReminderDestination.DailyInspiration(type = item.type, itemId = item.id)
                )
            }
            val openPending = PendingIntent.getActivity(
                context,
                7000 + appWidgetId,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_quote_root, openPending)
            views.setOnClickPendingIntent(R.id.widget_quote_content, openPending)

            val refreshIntent = Intent(context, QuoteHadithWidgetProvider::class.java).apply {
                action = ACTION_REFRESH_QUOTE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
            val refreshPending = PendingIntent.getBroadcast(
                context,
                8000 + appWidgetId,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_quote_refresh, refreshPending)
            return views
        }
    }
}
