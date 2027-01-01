package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppPreferences
import com.example.data.models.PrayerType
import com.example.data.services.DigitFormatter
import com.example.data.services.PrayerTimeCalculator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

open class PrayerAppWidgetProvider : AppWidgetProvider() {

    open val slot: Int = 1

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        updateProviderWidgets(context, this::class.java, slot)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateAppWidgetForSlot(context, appWidgetManager, appWidgetId, slot)
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidgetForSlot(context, appWidgetManager, appWidgetId, slot)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_UPDATE_WIDGET) {
            updateProviderWidgets(context, this::class.java, slot)
        }
    }

    companion object {
        private const val TAG = "PrayerAppWidget"
        const val ACTION_UPDATE_WIDGET = "com.example.widget.ACTION_UPDATE_WIDGET"

        fun providerClassForSlot(slot: Int): Class<out PrayerAppWidgetProvider> {
            return when (slot.coerceIn(1, 5)) {
                1 -> PrayerWidget1Provider::class.java
                2 -> PrayerWidget2Provider::class.java
                3 -> PrayerWidget3Provider::class.java
                4 -> PrayerWidget4Provider::class.java
                5 -> PrayerWidget5Provider::class.java
                else -> PrayerWidget1Provider::class.java
            }
        }

        private fun updateProviderWidgets(
            context: Context,
            providerClass: Class<out PrayerAppWidgetProvider>,
            slot: Int
        ) {
            runCatching {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val ids = appWidgetManager.getAppWidgetIds(ComponentName(context, providerClass))
                for (widgetId in ids) {
                    updateAppWidgetForSlot(context, appWidgetManager, widgetId, slot)
                }
            }.onFailure { e ->
                Log.w(TAG, "Failed updating widgets for ${providerClass.simpleName}", e)
            }
        }

        fun updateAllWidgets(context: Context) {
            val providers = listOf(
                PrayerAppWidgetProvider::class.java to 1,
                PrayerWidget1Provider::class.java to 1,
                PrayerWidget2Provider::class.java to 2,
                PrayerWidget3Provider::class.java to 3,
                PrayerWidget4Provider::class.java to 4,
                PrayerWidget5Provider::class.java to 5
            )
            providers.forEach { (cls, slotNum) ->
                updateProviderWidgets(context, cls, slotNum)
            }
            QuranAyahWidgetProvider.updateAllWidgets(context)
            QuranPlayerWidgetProvider.updateAllWidgets(context)
            QuoteHadithWidgetProvider.updateAllWidgets(context)
        }

        private fun resolveBackgroundDrawables(cornerDp: Int): Pair<Int, Int> {
            return when {
                cornerDp <= 4 -> R.drawable.widget_bg_fill_r0 to R.drawable.widget_bg_overlay_r0
                cornerDp <= 14 -> R.drawable.widget_bg_fill_r10 to R.drawable.widget_bg_overlay_r10
                cornerDp <= 22 -> R.drawable.widget_bg_fill_r18 to R.drawable.widget_bg_overlay_r18
                else -> R.drawable.widget_bg_fill_r26 to R.drawable.widget_bg_overlay_r26
            }
        }

        fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            updateAppWidgetForSlot(context, appWidgetManager, appWidgetId, 1)
        }

        fun updateAppWidgetForSlot(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            slot: Int
        ) {
            val views = try {
                buildRemoteViews(context, slot)
            } catch (e: Exception) {
                Log.e(TAG, "Error building prayer widget views for slot=$slot", e)
                buildFallbackRemoteViews(context, slot)
            }
            runCatching {
                appWidgetManager.updateAppWidget(appWidgetId, views)
            }.onFailure { e ->
                Log.e(TAG, "Error applying prayer widget update id=$appWidgetId", e)
                runCatching {
                    appWidgetManager.updateAppWidget(appWidgetId, buildFallbackRemoteViews(context, slot))
                }
            }
        }

        private fun buildFallbackRemoteViews(context: Context, slot: Int): RemoteViews {
            return RemoteViews(context.packageName, R.layout.widget_prayer_times).apply {
                setOnClickPendingIntent(R.id.widget_root, createLaunchAppPendingIntent(context, slot))
            }
        }

        private fun createLaunchAppPendingIntent(context: Context, slot: Int): PendingIntent {
            val appIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            return PendingIntent.getActivity(
                context,
                slot,
                appIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        fun buildRemoteViews(context: Context, slot: Int): RemoteViews {
            val appPrefs = AppPreferences(context)
            val prefs = context.getSharedPreferences("deeni_prefs", Context.MODE_PRIVATE)
            val fallbackPrefs = context.getSharedPreferences("deeni_app_prefs", Context.MODE_PRIVATE)

            val config = appPrefs.getWidgetConfigForSlot(slot)
            val city = appPrefs.selectedCity.value
            val cityName = city.nameAr.ifBlank { "مكة المكرمة" }
            val countryName = city.countryAr.ifBlank { "المملكة العربية السعودية" }
            val methodEnum = appPrefs.calculationMethod.value
            val juristicEnum = appPrefs.juristicMethod.value
            val offsets = appPrefs.prayerOffsets.value
            val appTimeFormat = appPrefs.timeFormat.value
            val digitType = appPrefs.digitType.value

            val effectiveTimeFormat = when (config.clockFormatOverride) {
                "12h" -> "12h"
                "24h" -> "24h"
                else -> appTimeFormat
            }
            val customTemp = prefs.getString("widget_temp", null)
                ?: fallbackPrefs.getString("widget_temp", "24°C")
                ?: "24°C"

            val accentColorInt = config.accentHex.toInt()
            val primaryTextColorInt = config.textPrimaryHex.toInt()
            val secondaryTextColorInt = config.textSecondaryHex.toInt()
            val greenHighlightInt = Color.parseColor("#4ADE80")
            val fontScale = config.fontScale.coerceIn(0.8f, 1.3f)

            val cityZoneId = PrayerTimeCalculator.formatGmtZoneId(city.timezoneOffsetHours)
            val cityTimeZone = java.util.TimeZone.getTimeZone(cityZoneId)
            val prayerTimes = PrayerTimeCalculator.calculatePrayerTimes(
                latitude = city.latitude,
                longitude = city.longitude,
                method = methodEnum,
                juristic = juristicEnum,
                offsets = offsets,
                cityName = cityName,
                countryName = countryName,
                timeZoneId = cityZoneId
            )

            val now = System.currentTimeMillis()
            val timeFormatter = (if (effectiveTimeFormat == "24h") {
                SimpleDateFormat("HH:mm", Locale.US)
            } else {
                SimpleDateFormat("hh:mm a", Locale("ar"))
            }).apply {
                timeZone = cityTimeZone
            }
            val gregorianFormatter = SimpleDateFormat("d MMMM yyyy", Locale("ar")).apply {
                timeZone = cityTimeZone
            }

            val hijriDate = PrayerTimeCalculator.getHijriDateForCity(
                date = Date(now),
                city = city,
                method = methodEnum,
                hijriCalendarType = appPrefs.hijriCalendarType.value,
                adjustmentDays = appPrefs.hijriAdjustmentDays.value
            )
            val gregorianDateStr = gregorianFormatter.format(Date(now))

            val views = RemoteViews(context.packageName, R.layout.widget_prayer_times)

            // Lightweight vector/shape background (avoids >1 MB Binder bitmap TransactionTooLargeException)
            val (fillRes, overlayRes) = resolveBackgroundDrawables(config.cardCornerDp)
            val rawBg = config.bgColorHex.toInt()
            val opaqueBg = Color.rgb(Color.red(rawBg), Color.green(rawBg), Color.blue(rawBg))
            val alpha = ((config.bgAlphaPercent.coerceIn(20, 100) / 100f) * 255f).toInt().coerceIn(0, 255)
            views.setImageViewResource(R.id.widget_bg_image, fillRes)
            views.setInt(R.id.widget_bg_image, "setColorFilter", opaqueBg)
            views.setInt(R.id.widget_bg_image, "setImageAlpha", alpha)
            views.setImageViewResource(R.id.widget_bg_overlay, overlayRes)
            views.setInt(R.id.widget_bg_overlay, "setImageAlpha", alpha)

            // Clock configuration: TextClock.setFormat12Hour/24Hour take CharSequence (not String)
            val clockPattern = if (effectiveTimeFormat == "24h") "HH:mm" else "hh:mm"
            views.setCharSequence(R.id.widget_tv_clock, "setFormat24Hour", clockPattern)
            views.setCharSequence(R.id.widget_tv_clock, "setFormat12Hour", clockPattern)
            views.setViewVisibility(R.id.widget_tv_clock, if (config.showClock) View.VISIBLE else View.GONE)
            views.setTextColor(R.id.widget_tv_clock, primaryTextColorInt)
            views.setTextViewTextSize(R.id.widget_tv_clock, TypedValue.COMPLEX_UNIT_SP, 32f * fontScale)

            val (isFridaySlot, displayDhuhrMillis) = com.example.data.services.ReminderAlarmScheduler.resolveDisplayDhuhrOrFriday(
                dhuhrMillis = prayerTimes.dhuhr,
                cityZone = cityTimeZone,
                fridayFirstEnabled = appPrefs.fridayFirstAdhan.value,
                fridayFirstTimeMode = appPrefs.fridayFirstTimeMode.value,
                fridayFirstMinutesAfterDhuhr = appPrefs.fridayFirstAdhanMinutesAfterDhuhr.value,
                fridayFirstExactTime = appPrefs.fridayFirstAdhanTime.value
            )

            // Next prayer & countdown
            val prayers = listOf(
                PrayerType.FAJR to prayerTimes.fajr,
                PrayerType.SUNRISE to prayerTimes.sunrise,
                PrayerType.DHUHR to displayDhuhrMillis,
                PrayerType.ASR to prayerTimes.asr,
                PrayerType.MAGHRIB to prayerTimes.maghrib,
                PrayerType.ISHA to prayerTimes.isha
            )
            val nextPrayerPair = prayers.firstOrNull { it.second > now }
                ?: (PrayerType.FAJR to (prayerTimes.fajr + 86_400_000L))
            val nextPrayer = nextPrayerPair.first
            val nextPrayerMillis = nextPrayerPair.second

            val diffMillis = (nextPrayerMillis - now).coerceAtLeast(0L)
            val diffMinutes = (diffMillis / 60_000L).toInt()

            val countdownText = if (diffMinutes < 60) {
                DigitFormatter.format("$diffMinutes دقيقة", digitType)
            } else {
                val h = diffMinutes / 60
                val m = diffMinutes % 60
                val raw = if (m == 0) "$h ساعة" else "$h س و $m د"
                DigitFormatter.format(raw, digitType)
            }

            val nextTimeFormatted = DigitFormatter.format(timeFormatter.format(Date(nextPrayerMillis)), digitType)
            val nextPrayerLabel = if (isFridaySlot && nextPrayer == PrayerType.DHUHR) "الجمعة" else nextPrayer.arName
            val nextPrayerText = "حتى $nextPrayerLabel @ $nextTimeFormatted"

            val displayCity = config.customCityLabel.trim().ifEmpty { cityName }
            val formattedTemp = DigitFormatter.format(customTemp, digitType)
            val locationTempText = when {
                config.showLocation && config.showTemperature -> "$displayCity • $formattedTemp"
                config.showLocation -> displayCity
                config.showTemperature -> formattedTemp
                else -> ""
            }

            views.setViewVisibility(R.id.widget_tv_countdown, if (config.showCountdown) View.VISIBLE else View.GONE)
            views.setTextViewText(R.id.widget_tv_countdown, countdownText)
            views.setTextColor(R.id.widget_tv_countdown, accentColorInt)
            views.setTextViewTextSize(R.id.widget_tv_countdown, TypedValue.COMPLEX_UNIT_SP, 24f * fontScale)

            views.setViewVisibility(R.id.widget_tv_next_prayer, if (config.showNextPrayer) View.VISIBLE else View.GONE)
            views.setTextViewText(R.id.widget_tv_next_prayer, nextPrayerText)
            views.setTextColor(R.id.widget_tv_next_prayer, primaryTextColorInt)
            views.setTextViewTextSize(R.id.widget_tv_next_prayer, TypedValue.COMPLEX_UNIT_SP, 13f * fontScale)

            views.setViewVisibility(
                R.id.widget_tv_location_temp,
                if (config.showLocation || config.showTemperature) View.VISIBLE else View.GONE
            )
            views.setTextViewText(R.id.widget_tv_location_temp, locationTempText)
            views.setTextColor(R.id.widget_tv_location_temp, secondaryTextColorInt)
            views.setTextViewTextSize(R.id.widget_tv_location_temp, TypedValue.COMPLEX_UNIT_SP, 11f * fontScale)

            views.setViewVisibility(R.id.widget_tv_hijri_date, if (config.showHijriDate) View.VISIBLE else View.GONE)
            views.setTextViewText(R.id.widget_tv_hijri_date, DigitFormatter.format(hijriDate.formattedAr, digitType))
            views.setTextColor(R.id.widget_tv_hijri_date, secondaryTextColorInt)
            views.setTextViewTextSize(R.id.widget_tv_hijri_date, TypedValue.COMPLEX_UNIT_SP, 11f * fontScale)

            views.setViewVisibility(R.id.widget_tv_gregorian_date, if (config.showGregorianDate) View.VISIBLE else View.GONE)
            views.setTextViewText(R.id.widget_tv_gregorian_date, DigitFormatter.format(gregorianDateStr, digitType))
            views.setTextColor(R.id.widget_tv_gregorian_date, secondaryTextColorInt)
            views.setTextViewTextSize(R.id.widget_tv_gregorian_date, TypedValue.COMPLEX_UNIT_SP, 11f * fontScale)

            // 6 Prayers Row + Per-Prayer Visibility
            val anyPrayerVisible = config.showPrayersRow && (
                config.showFajr || config.showSunrise || config.showDhuhr ||
                    config.showAsr || config.showMaghrib || config.showIsha
                )
            views.setViewVisibility(R.id.widget_prayers_row, if (anyPrayerVisible) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.widget_col_fajr, if (config.showFajr) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.widget_col_sunrise, if (config.showSunrise) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.widget_col_dhuhr, if (config.showDhuhr) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.widget_col_asr, if (config.showAsr) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.widget_col_maghrib, if (config.showMaghrib) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.widget_col_isha, if (config.showIsha) View.VISIBLE else View.GONE)

            val formattedTimes = listOf(
                R.id.widget_tv_fajr_time to prayerTimes.fajr,
                R.id.widget_tv_sunrise_time to prayerTimes.sunrise,
                R.id.widget_tv_dhuhr_time to displayDhuhrMillis,
                R.id.widget_tv_asr_time to prayerTimes.asr,
                R.id.widget_tv_maghrib_time to prayerTimes.maghrib,
                R.id.widget_tv_isha_time to prayerTimes.isha
            )
            formattedTimes.forEach { (id, millis) ->
                views.setTextViewText(id, DigitFormatter.format(timeFormatter.format(Date(millis)), digitType))
                views.setTextViewTextSize(id, TypedValue.COMPLEX_UNIT_SP, 12.5f * fontScale)
            }

            views.setTextViewText(R.id.widget_tv_dhuhr_name, if (isFridaySlot) "الجمعة" else PrayerType.DHUHR.arName)

            val labelEntries = listOf(
                R.id.widget_tv_fajr_name to PrayerType.FAJR,
                R.id.widget_tv_sunrise_name to PrayerType.SUNRISE,
                R.id.widget_tv_dhuhr_name to PrayerType.DHUHR,
                R.id.widget_tv_asr_name to PrayerType.ASR,
                R.id.widget_tv_maghrib_name to PrayerType.MAGHRIB,
                R.id.widget_tv_isha_name to PrayerType.ISHA
            )
            labelEntries.forEach { (id, type) ->
                val color = if (nextPrayer == type && type != PrayerType.SUNRISE) accentColorInt else secondaryTextColorInt
                views.setTextColor(id, color)
                views.setTextViewTextSize(id, TypedValue.COMPLEX_UNIT_SP, 11.5f * fontScale)
            }

            views.setTextColor(R.id.widget_tv_sunrise_time, greenHighlightInt)
            views.setTextColor(R.id.widget_tv_fajr_time, if (nextPrayer == PrayerType.FAJR) accentColorInt else primaryTextColorInt)
            views.setTextColor(R.id.widget_tv_dhuhr_time, if (nextPrayer == PrayerType.DHUHR) accentColorInt else primaryTextColorInt)
            views.setTextColor(R.id.widget_tv_asr_time, if (nextPrayer == PrayerType.ASR) accentColorInt else primaryTextColorInt)
            views.setTextColor(R.id.widget_tv_maghrib_time, if (nextPrayer == PrayerType.MAGHRIB) accentColorInt else primaryTextColorInt)
            views.setTextColor(R.id.widget_tv_isha_time, if (nextPrayer == PrayerType.ISHA) accentColorInt else primaryTextColorInt)

            // Custom Extra Items added by user
            val customJoined = config.customExtraItems.filter { it.isNotBlank() }.joinToString(" • ")
            views.setViewVisibility(R.id.widget_tv_custom_items, if (customJoined.isNotEmpty()) View.VISIBLE else View.GONE)
            views.setTextViewText(R.id.widget_tv_custom_items, customJoined)
            views.setTextColor(R.id.widget_tv_custom_items, accentColorInt)
            views.setTextViewTextSize(R.id.widget_tv_custom_items, TypedValue.COMPLEX_UNIT_SP, 11f * fontScale)

            // Bottom Dhikr
            views.setViewVisibility(R.id.widget_tv_dhikr, if (config.showDhikr) View.VISIBLE else View.GONE)
            views.setTextViewText(R.id.widget_tv_dhikr, config.dhikrText)
            views.setTextColor(R.id.widget_tv_dhikr, primaryTextColorInt)
            views.setTextViewTextSize(R.id.widget_tv_dhikr, TypedValue.COMPLEX_UNIT_SP, 13f * fontScale)

            views.setOnClickPendingIntent(R.id.widget_root, createLaunchAppPendingIntent(context, slot))
            return views
        }
    }
}

class PrayerWidget1Provider : PrayerAppWidgetProvider() {
    override val slot: Int = 1
}

class PrayerWidget2Provider : PrayerAppWidgetProvider() {
    override val slot: Int = 2
}

class PrayerWidget3Provider : PrayerAppWidgetProvider() {
    override val slot: Int = 3
}

class PrayerWidget4Provider : PrayerAppWidgetProvider() {
    override val slot: Int = 4
}

class PrayerWidget5Provider : PrayerAppWidgetProvider() {
    override val slot: Int = 5
}
