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
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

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
 * Dynamic Temperature & Climate Engine:
 * - Online: Fetches live current weather + 7-day hourly forecast from Open-Meteo and persists it locally.
 * - Offline: Interpolates the saved hourly forecast minute-by-minute when cached, or falls back to
 *   a continuous solar, diurnal, seasonal, and multi-day synoptic climate model so temperature,
 *   humidity, wind, and sky state evolve naturally throughout the day/week without internet.
 */
class WeatherService(
    private val context: Context,
    private val appPreferences: AppPreferences
) {
    private val forecastPrefs by lazy {
        context.getSharedPreferences(PREFS_FORECAST_CACHE, Context.MODE_PRIVATE)
    }

    private val _weatherState = MutableStateFlow(computeOfflineWeather(24.4672, 39.6111))
    val weatherState: StateFlow<WeatherInfo> = _weatherState.asStateFlow()

    private val countryWeatherCache = ConcurrentHashMap<String, Pair<Long, WeatherInfo>>()

    suspend fun getCountryWeather(
        countryId: String,
        latitude: Double,
        longitude: Double,
        timeZoneId: String
    ): WeatherInfo {
        val now = System.currentTimeMillis()
        countryWeatherCache[countryId]?.let { (cachedAt, cached) ->
            val fresh = (now - cachedAt) < 10 * 60_000L
            if (fresh && (cached.isOnline || !appPreferences.weatherOnlineEnabled.value || !isNetworkAvailable())) {
                return cached
            }
        }
        if (appPreferences.weatherOnlineEnabled.value && isNetworkAvailable()) {
            val online = fetchOnlineWeather(latitude, longitude)
            if (online != null) {
                countryWeatherCache[countryId] = now to online
                return online
            }
        }
        val offline = computeOfflineWeather(latitude, longitude, timeZoneId)
        countryWeatherCache[countryId] = now to offline
        return offline
    }

    fun isNetworkAvailable(): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: Exception) {
            false
        }
    }

    suspend fun refreshWeather(latitude: Double, longitude: Double, timeZoneId: String? = null) {
        val userOffset = appPreferences.temperatureOffsetC.value.toDouble()
        if (appPreferences.weatherOnlineEnabled.value && isNetworkAvailable()) {
            val onlineWeather = fetchOnlineWeather(latitude, longitude)
            if (onlineWeather != null) {
                val adjustedWeather = onlineWeather.copy(
                    temperatureC = roundOneDecimal((onlineWeather.temperatureC + userOffset).coerceIn(-25.0, 58.0))
                )
                _weatherState.value = adjustedWeather
                val tempStr = formatWidgetTemp(adjustedWeather.temperatureC)
                context.getSharedPreferences("deeni_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .putString("widget_temp", tempStr)
                    .putBoolean("weather_is_online", true)
                    .apply()
                PrayerAppWidgetProvider.updateAllWidgets(context)
                return
            }
        }

        // Offline dynamic mode: saved hourly forecast interpolation first, else continuous climate engine
        val offlineWeather = computeOfflineWeather(latitude, longitude, timeZoneId)
        _weatherState.value = offlineWeather
        val tempStr = formatWidgetTemp(offlineWeather.temperatureC)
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
                "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m&hourly=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m&forecast_days=7&timezone=auto",
                latitude, longitude
            )
            val url = URL(urlStr)
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 5000
            conn.readTimeout = 6000
            conn.requestMethod = "GET"

            if (conn.responseCode == 200) {
                val reader = BufferedReader(InputStreamReader(conn.inputStream))
                val response = reader.readText()
                reader.close()

                val json = JSONObject(response)
                saveForecastSnapshot(latitude, longitude, json)

                if (json.has("current")) {
                    val current = json.getJSONObject("current")
                    val temp = roundOneDecimal(current.getDouble("temperature_2m"))
                    val humidity = current.optInt("relative_humidity_2m", 50)
                    val wind = roundOneDecimal(current.optDouble("wind_speed_10m", 12.0))
                    val weatherCode = current.optInt("weather_code", 0)
                    val tzId = json.optString("timezone", "")
                    val isDay = computeAstronomicalIsDay(
                        latitude = latitude,
                        longitude = longitude,
                        timeZoneId = tzId.takeIf { it.isNotBlank() },
                        nowMillis = System.currentTimeMillis()
                    )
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
        } catch (_: Exception) {
            null
        }
    }

    private fun saveForecastSnapshot(latitude: Double, longitude: Double, json: JSONObject) {
        try {
            val hourly = json.optJSONObject("hourly") ?: return
            val payload = JSONObject().apply {
                put("timezone", json.optString("timezone", TimeZone.getDefault().id))
                put("savedAt", System.currentTimeMillis())
                put("time", hourly.optJSONArray("time") ?: JSONArray())
                put("temperature_2m", hourly.optJSONArray("temperature_2m") ?: JSONArray())
                put("relative_humidity_2m", hourly.optJSONArray("relative_humidity_2m") ?: JSONArray())
                put("weather_code", hourly.optJSONArray("weather_code") ?: JSONArray())
                put("wind_speed_10m", hourly.optJSONArray("wind_speed_10m") ?: JSONArray())
            }
            forecastPrefs.edit()
                .putString(forecastCacheKey(latitude, longitude), payload.toString())
                .apply()
        } catch (_: Exception) {
        }
    }

    private fun resolveFromSavedHourlyForecast(
        latitude: Double,
        longitude: Double,
        userOffset: Double,
        nowMillis: Long
    ): WeatherInfo? {
        return try {
            val raw = forecastPrefs.getString(forecastCacheKey(latitude, longitude), null) ?: return null
            interpolateSavedForecastJson(
                jsonString = raw,
                latitude = latitude,
                longitude = longitude,
                userOffset = userOffset,
                nowMillis = nowMillis
            )
        } catch (_: Exception) {
            null
        }
    }

    fun computeOfflineWeather(
        latitude: Double,
        longitude: Double,
        timeZoneId: String? = null
    ): WeatherInfo {
        val userOffset = appPreferences.temperatureOffsetC.value.toDouble()
        val nowMillis = System.currentTimeMillis()
        resolveFromSavedHourlyForecast(latitude, longitude, userOffset, nowMillis)?.let { return it }
        return computeOfflineWeatherEstimate(
            latitude = latitude,
            longitude = longitude,
            timeZoneId = timeZoneId,
            userOffset = userOffset,
            nowMillis = nowMillis
        )
    }

    companion object {
        private const val PREFS_FORECAST_CACHE = "deeni_weather_forecast_cache"

        private fun forecastCacheKey(latitude: Double, longitude: Double): String {
            return String.format(Locale.US, "forecast_%.1f_%.1f", latitude, longitude)
        }

        private fun roundOneDecimal(value: Double): Double = (value * 10.0).roundToInt() / 10.0

        private fun formatWidgetTemp(tempC: Double): String =
            String.format(Locale.US, "%.1f°C", tempC).replace(".0°C", "°C")

        fun mapWeatherCodeToAr(code: Int, isDay: Boolean): String {
            return when (code) {
                0 -> if (isDay) "صحو ومشمس" else "صافٍ ولطيف"
                1, 2 -> if (isDay) "صحو إلى غائم جزئياً" else "غائم جزئياً ولطيف"
                3 -> "غائم كلياً"
                45, 48 -> "ضباب خفيف"
                51, 53, 55 -> "رذاذ مطري خفيف"
                61, 63, 65 -> "أمطار خير وبركة"
                71, 73, 75, 77 -> "تساقط ثلوج"
                80, 81, 82 -> "زخات مطرية"
                95, 96, 99 -> "عواصف رعدية وأمطار"
                else -> "معتدل ولطيف"
            }
        }

        fun interpolateSavedForecastJson(
            jsonString: String,
            latitude: Double,
            longitude: Double,
            userOffset: Double = 0.0,
            nowMillis: Long = System.currentTimeMillis()
        ): WeatherInfo? {
            return try {
                val root = JSONObject(jsonString)
                val tzId = root.optString("timezone", TimeZone.getDefault().id)
                val timesArr = root.optJSONArray("time") ?: return null
                val tempsArr = root.optJSONArray("temperature_2m") ?: return null
                val humsArr = root.optJSONArray("relative_humidity_2m")
                val codesArr = root.optJSONArray("weather_code")
                val windsArr = root.optJSONArray("wind_speed_10m")

                val len = minOf(timesArr.length(), tempsArr.length())
                if (len < 2) return null

                val times = List(len) { i -> timesArr.getString(i) }
                val temps = List(len) { i -> tempsArr.getDouble(i) }
                val hums = List(len) { i -> humsArr?.optInt(i, 50) ?: 50 }
                val codes = List(len) { i -> codesArr?.optInt(i, 0) ?: 0 }
                val winds = List(len) { i -> windsArr?.optDouble(i, 12.0) ?: 12.0 }

                interpolateHourlyArrays(
                    times = times,
                    temps = temps,
                    hums = hums,
                    codes = codes,
                    winds = winds,
                    tzId = tzId,
                    latitude = latitude,
                    longitude = longitude,
                    userOffset = userOffset,
                    nowMillis = nowMillis
                )
            } catch (_: Exception) {
                null
            }
        }

        fun interpolateHourlyArrays(
            times: List<String>,
            temps: List<Double>,
            hums: List<Int> = emptyList(),
            codes: List<Int> = emptyList(),
            winds: List<Double> = emptyList(),
            tzId: String = TimeZone.getDefault().id,
            latitude: Double,
            longitude: Double,
            userOffset: Double = 0.0,
            nowMillis: Long = System.currentTimeMillis()
        ): WeatherInfo? {
            return try {
                val len = minOf(times.size, temps.size)
                if (len < 2) return null

                val tz = TimeZone.getTimeZone(tzId)
                val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US).apply { timeZone = tz }

                var lowIdx = -1
                var lowMillis = 0L
                var highMillis = 0L

                for (i in 0 until len - 1) {
                    val t0 = parser.parse(times[i])?.time ?: continue
                    val t1 = parser.parse(times[i + 1])?.time ?: continue
                    if (nowMillis in t0..t1) {
                        lowIdx = i
                        lowMillis = t0
                        highMillis = t1
                        break
                    }
                }
                if (lowIdx < 0) return null

                val span = (highMillis - lowMillis).coerceAtLeast(1L).toDouble()
                val frac = ((nowMillis - lowMillis) / span).coerceIn(0.0, 1.0)

                val temp0 = temps[lowIdx]
                val temp1 = temps[lowIdx + 1]
                val interpTemp = roundOneDecimal((temp0 + (temp1 - temp0) * frac + userOffset).coerceIn(-10.0, 52.0))

                val hum0 = hums.getOrElse(lowIdx) { 50 }.toDouble()
                val hum1 = hums.getOrElse(lowIdx + 1) { hum0.toInt() }.toDouble()
                val interpHum = (hum0 + (hum1 - hum0) * frac).roundToInt().coerceIn(10, 99)

                val wind0 = winds.getOrElse(lowIdx) { 12.0 }
                val wind1 = winds.getOrElse(lowIdx + 1) { wind0 }
                val interpWind = roundOneDecimal((wind0 + (wind1 - wind0) * frac).coerceAtLeast(0.0))

                val codeIdx = if (frac >= 0.5) lowIdx + 1 else lowIdx
                val code = codes.getOrElse(codeIdx) { 0 }
                val isDay = computeAstronomicalIsDay(latitude, longitude, tzId, nowMillis)
                val clockFmt = SimpleDateFormat("HH:mm", Locale.US).apply { timeZone = tz }

                WeatherInfo(
                    temperatureC = interpTemp,
                    conditionAr = mapWeatherCodeToAr(code, isDay),
                    windSpeedKmh = interpWind,
                    isDay = isDay,
                    lastUpdated = "توقع محلي دقيق بدون نت • ${clockFmt.format(Date(nowMillis))}",
                    isOnline = false,
                    humidityPercent = interpHum
                )
            } catch (_: Exception) {
                null
            }
        }

        fun computeAstronomicalIsDay(
            latitude: Double,
            longitude: Double,
            timeZoneId: String? = null,
            nowMillis: Long = System.currentTimeMillis()
        ): Boolean {
            val cal = if (!timeZoneId.isNullOrBlank()) {
                Calendar.getInstance(TimeZone.getTimeZone(timeZoneId))
            } else {
                Calendar.getInstance()
            }
            cal.timeInMillis = nowMillis
            val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
            val localHour = cal.get(Calendar.HOUR_OF_DAY) +
                cal.get(Calendar.MINUTE) / 60.0 +
                cal.get(Calendar.SECOND) / 3600.0
            val tzOffsetHours = cal.timeZone.getOffset(nowMillis) / 3_600_000.0
            val solarHour = ((localHour + (longitude / 15.0 - tzOffsetHours)) % 24.0 + 24.0) % 24.0

            val declinationRad = (23.44 * PI / 180.0) * sin(2.0 * PI * (dayOfYear - 81) / 365.25)
            val latRad = latitude.coerceIn(-65.0, 65.0) * PI / 180.0
            val cosHourAngle = (-tan(latRad) * tan(declinationRad)).coerceIn(-0.98, 0.98)
            val halfDayHours = acos(cosHourAngle) * 12.0 / PI
            val sunrise = 12.0 - halfDayHours
            val sunset = 12.0 + halfDayHours
            return solarHour in sunrise..sunset
        }

        fun computeOfflineWeatherEstimate(
            latitude: Double,
            longitude: Double,
            timeZoneId: String? = null,
            userOffset: Double = 0.0,
            nowMillis: Long = System.currentTimeMillis()
        ): WeatherInfo {
            val calendar = if (!timeZoneId.isNullOrBlank()) {
                Calendar.getInstance(TimeZone.getTimeZone(timeZoneId))
            } else {
                Calendar.getInstance()
            }
            calendar.timeInMillis = nowMillis

            val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR) // 1..366
            val hour = calendar.get(Calendar.HOUR_OF_DAY) // 0..23
            val minute = calendar.get(Calendar.MINUTE) // 0..59
            val second = calendar.get(Calendar.SECOND) // 0..59

            val localHour = hour + minute / 60.0 + second / 3600.0
            val tzOffsetHours = calendar.timeZone.getOffset(nowMillis) / 3_600_000.0
            val solarHour = ((localHour + (longitude / 15.0 - tzOffsetHours)) % 24.0 + 24.0) % 24.0

            val isDay = computeAstronomicalIsDay(latitude, longitude, timeZoneId, nowMillis)
            val absLat = abs(latitude)

            // Continuous latitudinal annual baseline (no harsh step jumps)
            val baseForLat = (28.4 - 0.28 * (absLat - 18.0).coerceAtLeast(0.0) - 0.002 * absLat * absLat)
                .coerceIn(3.5, 30.0)

            // Continuous astronomical seasonal curve with thermal lag (~July 25 peak / ~Jan 22 trough)
            val fractionalDay = dayOfYear + localHour / 24.0
            val seasonAngle = 2.0 * PI * (fractionalDay - 206.0) / 365.25
            val hemisphereFactor = if (latitude < 0.0) -1.0 else 1.0
            val seasonalAmplitude = when {
                absLat < 8.0 -> 1.5
                absLat < 24.0 -> 4.5 + (absLat - 8.0) * 0.25
                absLat < 45.0 -> 8.5 + (absLat - 24.0) * 0.14
                else -> 11.4
            }
            val seasonalOffset = hemisphereFactor * seasonalAmplitude * cos(seasonAngle)

            // Smooth asymmetric diurnal solar heating curve (minimum ~05:45, peak ~14:30)
            val diurnalAngle = 2.0 * PI * (solarHour - 5.75) / 24.0
            val diurnalWave = (-0.5 * cos(diurnalAngle) - 0.11 * sin(2.0 * diurnalAngle)).coerceIn(-0.62, 0.62)
            val diurnalRange = (8.5 + 3.2 * cos(PI * ((absLat - 25.0) / 40.0).coerceIn(-1.0, 1.0))).coerceIn(5.0, 11.8)
            val diurnalOffset = diurnalWave * diurnalRange

            // Deterministic multi-day synoptic weather-front wave so day-to-day weather fluctuates naturally
            val epochDays = nowMillis / 86_400_000.0
            val regionPhase = latitude * 0.19 + longitude * 0.13
            val synopticWave =
                0.55 * sin(2.0 * PI * epochDays / 5.3 + regionPhase) +
                    0.30 * cos(2.0 * PI * epochDays / 9.7 - regionPhase * 0.7) +
                    0.15 * sin(2.0 * PI * epochDays / 2.6 + regionPhase * 1.4)
            val synopticOffset = synopticWave * 2.8

            val rawTemp = baseForLat + seasonalOffset + diurnalOffset + synopticOffset + userOffset
            val finalTemp = roundOneDecimal(rawTemp.coerceIn(-10.0, 52.0))

            // Dynamic humidity inversely coupled with afternoon warmth + synoptic cloudiness
            val moistureIndex = (-synopticWave * 0.5 + 0.5).coerceIn(0.0, 1.0)
            val humidity = (54.0 - diurnalWave * 28.0 + moistureIndex * 18.0 - (absLat in 18.0..30.0).let { if (it) 6.0 else 0.0 })
                .roundToInt()
                .coerceIn(20, 92)

            val windSpeed = roundOneDecimal(
                (10.0 + (diurnalWave + 0.62) * 5.2 + moistureIndex * 5.8).coerceIn(4.0, 32.0)
            )

            val condition = when {
                finalTemp >= 36.0 -> if (isDay) "حار وصحو" else "دافئ وصافٍ"
                finalTemp >= 28.0 -> if (isDay) "دافئ ومشمس" else "معتدل ولطيف"
                finalTemp >= 21.0 -> when {
                    moistureIndex > 0.68 -> "غائم جزئياً ومعتدل"
                    isDay -> "معتدل ومشمس"
                    else -> "صافٍ ولطيف"
                }
                finalTemp >= 14.0 -> when {
                    moistureIndex > 0.65 -> "مائل للبرودة وغائم جزئياً"
                    else -> "مائل للبرودة"
                }
                else -> when {
                    moistureIndex > 0.72 -> "بارد وغائم جزئياً"
                    isDay -> "بارد ومشمس"
                    else -> "بارد وصافٍ"
                }
            }

            val clockFmt = SimpleDateFormat("HH:mm", Locale.US).apply {
                timeZone = calendar.timeZone
            }

            return WeatherInfo(
                temperatureC = finalTemp,
                conditionAr = condition,
                windSpeedKmh = windSpeed,
                isDay = isDay,
                lastUpdated = "رصد مناخي متجدد • ${clockFmt.format(Date(nowMillis))}",
                isOnline = false,
                humidityPercent = humidity
            )
        }
    }
}
