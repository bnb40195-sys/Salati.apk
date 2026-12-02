package com.example.data.services

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.data.local.AppPreferences
import com.example.widget.PrayerAppWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs

data class WeatherInfo(
    val temperatureC: Double = 26.0,
    val conditionAr: String = "معتدل ولطيف",
    val windSpeedKmh: Double = 12.0,
    val isDay: Boolean = true,
    val lastUpdated: String = "محدث",
    val isOnline: Boolean = false,
    val humidityPercent: Int = 50
)

/**
 * Temperature & Climate Engine
 * Supports real-time online weather fetching via Open-Meteo REST API when internet is available,
 * and seamless fallback to astronomical diurnal/seasonal calculations when offline.
 */
class WeatherService(
    private val context: Context,
    private val appPreferences: AppPreferences
) {
    private val _weatherState = MutableStateFlow(computeOfflineWeather(24.4672, 39.6111))
    val weatherState: StateFlow<WeatherInfo> = _weatherState.asStateFlow()

    private val countryWeatherCache = ConcurrentHashMap<String, WeatherInfo>()

    suspend fun getCountryWeather(
        countryId: String,
        latitude: Double,
        longitude: Double,
        timeZoneId: String
    ): WeatherInfo {
        countryWeatherCache[countryId]?.let { cached ->
            if (cached.isOnline || !appPreferences.weatherOnlineEnabled.value || !isNetworkAvailable()) {
                return cached
            }
        }
        if (appPreferences.weatherOnlineEnabled.value && isNetworkAvailable()) {
            val online = fetchOnlineWeather(latitude, longitude)
            if (online != null) {
                countryWeatherCache[countryId] = online
                return online
            }
        }
        val offline = computeOfflineWeather(latitude, longitude, timeZoneId)
        countryWeatherCache[countryId] = offline
        return offline
    }

    fun isNetworkAvailable(): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (e: Exception) {
            false
        }
    }

    suspend fun refreshWeather(latitude: Double, longitude: Double) {
        if (appPreferences.weatherOnlineEnabled.value && isNetworkAvailable()) {
            val onlineWeather = fetchOnlineWeather(latitude, longitude)
            if (onlineWeather != null) {
                val userOffset = appPreferences.temperatureOffsetC.value
                val adjustedWeather = onlineWeather.copy(
                    temperatureC = (onlineWeather.temperatureC + userOffset).coerceIn(-25.0, 58.0)
                )
                _weatherState.value = adjustedWeather
                val tempStr = "${adjustedWeather.temperatureC.toInt()}°C"
                context.getSharedPreferences("deeni_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .putString("widget_temp", tempStr)
                    .putBoolean("weather_is_online", true)
                    .apply()
                PrayerAppWidgetProvider.updateAllWidgets(context)
                return
            }
        }

        // Fallback to offline astronomical calculation (when internet is off or unavailable)
        val offlineWeather = computeOfflineWeather(latitude, longitude)
        _weatherState.value = offlineWeather
        val tempStr = "${offlineWeather.temperatureC.toInt()}°C"
        context.getSharedPreferences("deeni_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("widget_temp", tempStr)
            .putBoolean("weather_is_online", false)
            .apply()
        PrayerAppWidgetProvider.updateAllWidgets(context)
    }

    private suspend fun fetchOnlineWeather(latitude: Double, longitude: Double): WeatherInfo? = withContext(Dispatchers.IO) {
        try {
            val urlStr = String.format(
                Locale.US,
                "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m&timezone=auto",
                latitude, longitude
            )
            val url = URL(urlStr)
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.requestMethod = "GET"

            if (conn.responseCode == 200) {
                val reader = BufferedReader(InputStreamReader(conn.inputStream))
                val response = reader.readText()
                reader.close()

                val json = JSONObject(response)
                if (json.has("current")) {
                    val current = json.getJSONObject("current")
                    val temp = current.getDouble("temperature_2m")
                    val humidity = current.optInt("relative_humidity_2m", 50)
                    val wind = current.optDouble("wind_speed_10m", 12.0)
                    val weatherCode = current.optInt("weather_code", 0)

                    val calendar = Calendar.getInstance()
                    val hour = calendar.get(Calendar.HOUR_OF_DAY)
                    val isDay = hour in 6..18

                    val condition = mapWeatherCodeToAr(weatherCode, isDay)

                    return@withContext WeatherInfo(
                        temperatureC = temp,
                        conditionAr = condition,
                        windSpeedKmh = wind,
                        isDay = isDay,
                        lastUpdated = "مباشر عبر الإنترنت",
                        isOnline = true,
                        humidityPercent = humidity
                    )
                }
            }
            null
        } catch (e: Exception) {
            null
        }
    }

    private fun mapWeatherCodeToAr(code: Int, isDay: Boolean): String {
        return when (code) {
            0 -> if (isDay) "صحو ومشمس" else "صافٍ ولطيف"
            1, 2, 3 -> "صحو إلى غائم جزئياً"
            45, 48 -> "ضباب خفيف"
            51, 53, 55 -> "رذاذ مطري خفيف"
            61, 63, 65 -> "أمطار خير وبركة"
            71, 73, 75, 77 -> "تساقط ثلوج"
            80, 81, 82 -> "زخات مطرية"
            95, 96, 99 -> "عواصف رعدية وأمطار"
            else -> "معتدل ولطيف"
        }
    }

    fun computeOfflineWeather(
        latitude: Double,
        longitude: Double,
        timeZoneId: String? = null
    ): WeatherInfo = computeOfflineWeatherEstimate(
        latitude = latitude,
        longitude = longitude,
        timeZoneId = timeZoneId,
        userOffset = appPreferences.temperatureOffsetC.value.toDouble()
    )

    companion object {
        fun computeOfflineWeatherEstimate(
            latitude: Double,
            longitude: Double,
            timeZoneId: String? = null,
            userOffset: Double = 0.0
        ): WeatherInfo {
            val calendar = if (!timeZoneId.isNullOrBlank()) {
                Calendar.getInstance(TimeZone.getTimeZone(timeZoneId))
            } else {
                Calendar.getInstance()
            }
            val month = calendar.get(Calendar.MONTH) // 0..11
            val hour = calendar.get(Calendar.HOUR_OF_DAY) // 0..23

            val isDay = hour in 6..18
            val absLat = abs(latitude)

            // Base temperature estimation based on latitude and climate zone
            val baseForLat = when {
                absLat < 15.0 -> 29.0 // Equatorial / tropical belt
                absLat in 15.0..26.0 -> 28.0 // Arabian Gulf, Red Sea, Tropics
                absLat in 26.0..32.0 -> 24.0 // Egypt, North Africa, Kuwait
                absLat in 32.0..38.0 -> 19.5 // Levant, Iraq, Mediterranean
                absLat in 38.0..48.0 -> 14.5 // Turkey, Southern/Central Europe, East Asia
                absLat in 48.0..58.0 -> 10.0 // Northern Europe, Canada
                else -> 5.0 // Subarctic / far north
            }

            // Seasonal variation (Northern hemisphere: hottest Jun/Jul/Aug; Southern hemisphere inverted)
            val rawMonthOffset = when (month) {
                0, 1 -> -8.0 // Jan, Feb
                2 -> -4.0 // Mar
                3 -> 0.0 // Apr
                4 -> 4.0 // May
                5, 6, 7 -> 8.0 // Jun, Jul, Aug
                8 -> 5.0 // Sep
                9 -> 1.0 // Oct
                10 -> -4.0 // Nov
                else -> -7.0 // Dec
            }
            val monthOffset = if (latitude < 0.0) -rawMonthOffset else rawMonthOffset

            // Diurnal variation (coldest around Fajr, peak around Asr)
            val hourOffset = when (hour) {
                in 0..4 -> -4.0
                5, 6 -> -5.0 // dawn minimum
                in 7..9 -> -1.0
                in 10..12 -> 3.0
                in 13..16 -> 5.0 // peak daytime
                in 17..19 -> 1.0
                else -> -2.0
            }

            val finalTemp = (baseForLat + monthOffset + hourOffset + userOffset).coerceIn(-10.0, 52.0)

            val condition = when {
                finalTemp >= 36.0 -> "حار وصحو"
                finalTemp >= 28.0 -> "دافئ ومشمس"
                finalTemp >= 21.0 -> "معتدل ولطيف"
                finalTemp >= 14.0 -> "مائل للبرودة"
                else -> "بارد وصافٍ"
            }

            val wind = when (month) {
                2, 3 -> 18.0
                else -> 12.0
            }

            return WeatherInfo(
                temperatureC = finalTemp,
                conditionAr = condition,
                windSpeedKmh = wind,
                isDay = isDay,
                lastUpdated = "محلي فلكي",
                isOnline = false
            )
        }
    }
}
