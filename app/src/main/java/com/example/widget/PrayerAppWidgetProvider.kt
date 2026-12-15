package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppPreferences
import com.example.data.models.PrayerType
import com.example.data.services.CalculationMethod
import com.example.data.services.DigitFormatter
import com.example.data.services.JuristicMethod
import com.example.data.services.PrayerTimeCalculator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

open class PrayerAppWidgetProvider(private val slot: Int = 1) : AppWidgetProvider() {

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        updateAllWidgets(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle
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
        if (intent.action == ACTION_UPDATE_WIDGET ||
            intent.action == AppWidgetManager.ACTION_APPWIDGET_UPDATE ||
            intent.action == AppWidgetManager.ACTION_APPWIDGET_OPTIONS_CHANGED
        ) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val thisWidget = ComponentName(context, this::class.java)
            val allWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget)
            for (widgetId in allWidgetIds) {
                updateAppWidgetForSlot(context, appWidgetManager, widgetId, slot)
            }
        }
    }

    companion object {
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

        fun updateAllWidgets(context: Context) {
            val allProviders = listOf(
                PrayerAppWidgetProvider::class.java,
                PrayerWidget1Provider::class.java,
                PrayerWidget2Provider::class.java,
                PrayerWidget3Provider::class.java,
                PrayerWidget4Provider::class.java,
                PrayerWidget5Provider::class.java
            )
            allProviders.forEach { cls ->
                val intent = Intent(context, cls).apply {
                    action = ACTION_UPDATE_WIDGET
                }
                context.sendBroadcast(intent)
            }
        }

        private fun createRoundedGradientBitmap(
            baseColorInt: Int,
            alphaPercent: Int,
            cornerDp: Int,
            density: Float
        ): Bitmap {
            val width = 720
            val height = 360
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val alpha = ((alphaPercent.coerceIn(20, 100) / 100f) * 255f).toInt().coerceIn(0, 255)
            val topColor = Color.argb(alpha, Color.red(baseColorInt), Color.green(baseColorInt), Color.blue(baseColorInt))
            val bottomColor = Color.argb(
                alpha,
                (Color.red(baseColorInt) * 0.78f).toInt(),
                (Color.green(baseColorInt) * 0.78f).toInt(),
                (Color.blue(baseColorInt) * 0.78f).toInt()
            )

            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, 0f, height.toFloat(),
                    topColor, bottomColor, Shader.TileMode.CLAMP
                )
            }
            val radiusPx = (cornerDp.coerceIn(0, 32) * density * 1.4f).coerceAtLeast(0f)
            val rect = RectF(0f, 0f, width.toFloat(), height.toFloat())
            canvas.drawRoundRect(rect, radiusPx, radiusPx, paint)

            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2.5f
                color = Color.argb(70, 255, 255, 255)
            }
            canvas.drawRoundRect(rect, radiusPx, radiusPx, borderPaint)

            return bitmap
        }

        fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            updateAppWidgetForSlot(context, appWidgetManager, appWidgetId, 1)
        }

        fun updateAppWidgetForSlot(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, slot: Int) {
            val appPrefs = AppPreferences(context)
            val prefs = context.getSharedPreferences("deeni_prefs", Context.MODE_PRIVATE)
            val fallbackPrefs = context.getSharedPreferences("deeni_app_prefs", Context.MODE_PRIVATE)

            val config = appPrefs.getWidgetConfigForSlot(slot)

            val cityName = prefs.getString("city_name_ar", null)
                ?: fallbackPrefs.getString("city_name_ar", "مكة المكرمة") ?: "مكة المكرمة"
            val countryName = prefs.getString("country_ar", null)
                ?: fallbackPrefs.getString("country_ar", "المملكة العربية السعودية") ?: "المملكة العربية السعودية"
            val lat = prefs.getFloat("lat", fallbackPrefs.getFloat("city_lat", 21.4225f)).toDouble()
            val lng = prefs.getFloat("lng", fallbackPrefs.getFloat("city_lng", 39.8262f)).toDouble()
            val calcMethod = prefs.getString("calc_method", null)
                ?: fallbackPrefs.getString("calc_method", "UMM_AL_QURA") ?: "UMM_AL_QURA"
            val juristic = prefs.getString("juristic_method", null)
                ?: fallbackPrefs.getString("juristic_method", "SHAFI_STANDARD") ?: "SHAFI_STANDARD"

            val appTimeFormat = prefs.getString("time_format", "12h") ?: "12h"
            val effectiveTimeFormat = when (config.clockFormatOverride) {
                "12h" -> "12h"
                "24h" -> "24h"
                else -> appTimeFormat
            }
            val customTemp = prefs.getString("widget_temp", null)
                ?: fallbackPrefs.getString("widget_temp", "24°C") ?: "24°C"

            val accentColorInt = config.accentHex.toInt()
            val primaryTextColorInt = config.textPrimaryHex.toInt()
            val secondaryTextColorInt = config.textSecondaryHex.toInt()
            val greenHighlightInt = Color.parseColor("#4ADE80")

            val methodEnum = try {
                CalculationMethod.valueOf(calcMethod)
            } catch (_: Exception) {
                PrayerTimeCalculator.detectMethodForCoordinates(lat, lng, countryName)
            }
            val juristicEnum = try {
                JuristicMethod.valueOf(juristic)
            } catch (_: Exception) {
                JuristicMethod.SHAFI_STANDARD
            }

            val offsets = mutableMapOf<PrayerType, Int>()
            for (type in PrayerType.values()) {
                val off = prefs.getInt("offset_${type.name}", 0)
                if (off != 0) offsets[type] = off
            }

            val prayerTimes = PrayerTimeCalculator.calculatePrayerTimes(
                latitude = lat,
                longitude = lng,
                method = methodEnum,
                juristic = juristicEnum,
                offsets = offsets,
                cityName = cityName,
                countryName = countryName
            )

            val now = System.currentTimeMillis()
            val timeFormatter = if (effectiveTimeFormat == "24h") {
                SimpleDateFormat("HH:mm", Locale.getDefault())
            } else {
                SimpleDateFormat("hh:mm a", Locale("ar"))
            }
            val gregorianFormatter = SimpleDateFormat("d MMMM yyyy", Locale("ar"))

            val hijriDate = PrayerTimeCalculator.getHijriDateForCity(
                date = Date(),
                city = appPrefs.selectedCity.value,
                method = methodEnum,
                hijriCalendarType = appPrefs.hijriCalendarType.value,
                adjustmentDays = appPrefs.hijriAdjustmentDays.value
            )
            val gregorianDateStr = gregorianFormatter.format(Date(now))

            val views = RemoteViews(context.packageName, R.layout.widget_prayer_times)

            // Dynamic rounded gradient background bitmap
            val bgBitmap = createRoundedGradientBitmap(
                baseColorInt = config.bgColorHex.toInt(),
                alphaPercent = config.bgAlphaPercent,
                cornerDp = config.cardCornerDp,
                density = context.resources.displayMetrics.density
            )
            views.setImageViewBitmap(R.id.widget_bg_image, bgBitmap)

            // Clock configuration
            if (effectiveTimeFormat == "24h") {
                views.setString(R.id.widget_tv_clock, "setFormat24Hour", "HH:mm")
                views.setString(R.id.widget_tv_clock, "setFormat12Hour", "HH:mm")
            } else {
                views.setString(R.id.widget_tv_clock, "setFormat12Hour", "hh:mm")
                views.setString(R.id.widget_tv_clock, "setFormat24Hour", "hh:mm")
            }
            views.setViewVisibility(R.id.widget_tv_clock, if (config.showClock) View.VISIBLE else View.GONE)
            views.setTextColor(R.id.widget_tv_clock, primaryTextColorInt)
            views.setTextViewTextSize(R.id.widget_tv_clock, TypedValue.COMPLEX_UNIT_SP, 32f * config.fontScale)

            // Next prayer & countdown
            val prayers = listOf(
                PrayerType.FAJR to prayerTimes.fajr,
                PrayerType.SUNRISE to prayerTimes.sunrise,
                PrayerType.DHUHR to prayerTimes.dhuhr,
                PrayerType.ASR to prayerTimes.asr,
                PrayerType.MAGHRIB to prayerTimes.maghrib,
                PrayerType.ISHA to prayerTimes.isha
            )
            val nextPrayerPair = prayers.firstOrNull { it.second > now }
                ?: (PrayerType.FAJR to (prayerTimes.fajr + 86400000L))
            val nextPrayer = nextPrayerPair.first
            val nextPrayerMillis = nextPrayerPair.second

            val diffMillis = (nextPrayerMillis - now).coerceAtLeast(0)
            val diffMinutes = (diffMillis / (1000 * 60)).toInt()
            val digitType = prefs.getString("digit_type", "western") ?: "western"

            val countdownText = if (diffMinutes < 60) {
                DigitFormatter.format("$diffMinutes دقيقة", digitType)
            } else {
                val h = diffMinutes / 60
                val m = diffMinutes % 60
                val raw = if (m == 0) "$h ساعة" else "$h س و $m د"
                DigitFormatter.format(raw, digitType)
            }

            val nextTimeFormatted = DigitFormatter.format(timeFormatter.format(Date(nextPrayerMillis)), digitType)
            val nextPrayerText = "حتى ${nextPrayer.arName} @ $nextTimeFormatted"

            val displayCity = config.customCityLabel.trim().ifEmpty { cityName }
            val formattedTemp = DigitFormatter.format(customTemp, digitType)
            val locationTempText = when {
                config.showLocation && config.showTemperature -> "$displayCity • $formattedTemp ☀️"
                config.showLocation -> displayCity
                config.showTemperature -> "$formattedTemp ☀️"
                else -> ""
            }

            views.setViewVisibility(R.id.widget_tv_countdown, if (config.showCountdown) View.VISIBLE else View.GONE)
            views.setTextViewText(R.id.widget_tv_countdown, countdownText)
            views.setTextColor(R.id.widget_tv_countdown, accentColorInt)
            views.setTextViewTextSize(R.id.widget_tv_countdown, TypedValue.COMPLEX_UNIT_SP, 24f * config.fontScale)

            views.setViewVisibility(R.id.widget_tv_next_prayer, if (config.showNextPrayer) View.VISIBLE else View.GONE)
            views.setTextViewText(R.id.widget_tv_next_prayer, nextPrayerText)
            views.setTextColor(R.id.widget_tv_next_prayer, primaryTextColorInt)
            views.setTextViewTextSize(R.id.widget_tv_next_prayer, TypedValue.COMPLEX_UNIT_SP, 13f * config.fontScale)

            views.setViewVisibility(
                R.id.widget_tv_location_temp,
                if (config.showLocation || config.showTemperature) View.VISIBLE else View.GONE
            )
            views.setTextViewText(R.id.widget_tv_location_temp, locationTempText)
            views.setTextColor(R.id.widget_tv_location_temp, secondaryTextColorInt)
            views.setTextViewTextSize(R.id.widget_tv_location_temp, TypedValue.COMPLEX_UNIT_SP, 11f * config.fontScale)

            views.setViewVisibility(R.id.widget_tv_hijri_date, if (config.showHijriDate) View.VISIBLE else View.GONE)
            views.setTextViewText(R.id.widget_tv_hijri_date, DigitFormatter.format(hijriDate.formattedAr, digitType))
            views.setTextColor(R.id.widget_tv_hijri_date, secondaryTextColorInt)
            views.setTextViewTextSize(R.id.widget_tv_hijri_date, TypedValue.COMPLEX_UNIT_SP, 11f * config.fontScale)

            views.setViewVisibility(R.id.widget_tv_gregorian_date, if (config.showGregorianDate) View.VISIBLE else View.GONE)
            views.setTextViewText(R.id.widget_tv_gregorian_date, DigitFormatter.format(gregorianDateStr, digitType))
            views.setTextColor(R.id.widget_tv_gregorian_date, secondaryTextColorInt)
            views.setTextViewTextSize(R.id.widget_tv_gregorian_date, TypedValue.COMPLEX_UNIT_SP, 11f * config.fontScale)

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

            val fajrStr = DigitFormatter.format(timeFormatter.format(Date(prayerTimes.fajr)), digitType)
            val sunriseStr = DigitFormatter.format(timeFormatter.format(Date(prayerTimes.sunrise)), digitType)
            val dhuhrStr = DigitFormatter.format(timeFormatter.format(Date(prayerTimes.dhuhr)), digitType)
            val asrStr = DigitFormatter.format(timeFormatter.format(Date(prayerTimes.asr)), digitType)
            val maghribStr = DigitFormatter.format(timeFormatter.format(Date(prayerTimes.maghrib)), digitType)
            val ishaStr = DigitFormatter.format(timeFormatter.format(Date(prayerTimes.isha)), digitType)

            views.setTextViewText(R.id.widget_tv_fajr_time, fajrStr)
            views.setTextViewText(R.id.widget_tv_sunrise_time, sunriseStr)
            views.setTextViewText(R.id.widget_tv_dhuhr_time, dhuhrStr)
            views.setTextViewText(R.id.widget_tv_asr_time, asrStr)
            views.setTextViewText(R.id.widget_tv_maghrib_time, maghribStr)
            views.setTextViewText(R.id.widget_tv_isha_time, ishaStr)

            val labelIds = listOf(
                R.id.widget_tv_fajr_name,
                R.id.widget_tv_sunrise_name,
                R.id.widget_tv_dhuhr_name,
                R.id.widget_tv_asr_name,
                R.id.widget_tv_maghrib_name,
                R.id.widget_tv_isha_name
            )
            labelIds.forEach { id ->
                views.setTextColor(id, secondaryTextColorInt)
                views.setTextViewTextSize(id, TypedValue.COMPLEX_UNIT_SP, 11.5f * config.fontScale)
            }
            if (nextPrayer == PrayerType.FAJR) views.setTextColor(R.id.widget_tv_fajr_name, accentColorInt)
            if (nextPrayer == PrayerType.DHUHR) views.setTextColor(R.id.widget_tv_dhuhr_name, accentColorInt)
            if (nextPrayer == PrayerType.ASR) views.setTextColor(R.id.widget_tv_asr_name, accentColorInt)
            if (nextPrayer == PrayerType.MAGHRIB) views.setTextColor(R.id.widget_tv_maghrib_name, accentColorInt)
            if (nextPrayer == PrayerType.ISHA) views.setTextColor(R.id.widget_tv_isha_name, accentColorInt)

            val timeIds = listOf(
                R.id.widget_tv_fajr_time,
                R.id.widget_tv_sunrise_time,
                R.id.widget_tv_dhuhr_time,
                R.id.widget_tv_asr_time,
                R.id.widget_tv_maghrib_time,
                R.id.widget_tv_isha_time
            )
            timeIds.forEach { id ->
                views.setTextViewTextSize(id, TypedValue.COMPLEX_UNIT_SP, 12.5f * config.fontScale)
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
            views.setTextViewTextSize(R.id.widget_tv_custom_items, TypedValue.COMPLEX_UNIT_SP, 11f * config.fontScale)

            // Bottom Dhikr
            views.setViewVisibility(R.id.widget_tv_dhikr, if (config.showDhikr) View.VISIBLE else View.GONE)
            views.setTextViewText(R.id.widget_tv_dhikr, config.dhikrText)
            views.setTextColor(R.id.widget_tv_dhikr, primaryTextColorInt)
            views.setTextViewTextSize(R.id.widget_tv_dhikr, TypedValue.COMPLEX_UNIT_SP, 13f * config.fontScale)

            val appIntent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                slot,
                appIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}

class PrayerWidget1Provider : PrayerAppWidgetProvider(1)
class PrayerWidget2Provider : PrayerAppWidgetProvider(2)
class PrayerWidget3Provider : PrayerAppWidgetProvider(3)
class PrayerWidget4Provider : PrayerAppWidgetProvider(4)
class PrayerWidget5Provider : PrayerAppWidgetProvider(5)
