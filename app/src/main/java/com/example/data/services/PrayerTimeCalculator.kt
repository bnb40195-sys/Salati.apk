package com.example.data.services

import com.example.data.models.CityLocation
import com.example.data.models.DayPrayerTimes
import com.example.data.models.HijriDate
import com.example.data.models.PrayerType
import java.util.Calendar
import java.util.Date
import java.util.TimeZone
import kotlin.math.*

enum class CalculationMethod(
    val titleAr: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaMinutesAfterMaghrib: Int? = null,
    val regionAr: String = "عام"
) {
    UMM_AL_QURA("أم القرى (السعودية وشبه الجزيرة العربية)", 18.5, 0.0, 90, "الجزيرة العربية"),
    MUSLIM_WORLD_LEAGUE("رابطة العالم الإسلامي", 18.0, 17.0, null, "عالمي"),
    MAGHREB_ARAB("دول المغرب العربي (المغرب، الجزائر، تونس)", 19.0, 17.0, null, "المغرب العربي"),
    MASHREQ_EGYPT("دول المشرق العربي (مصر، السودان - الهيئة العامة)", 19.5, 17.5, null, "المشرق العربي"),
    LEVANT_SHAM("دول الشام (الأردن، سوريا، فلسطين، لبنان)", 18.0, 17.0, null, "بلاد الشام"),
    GULF_DUBAI("دول الخليج العربي (الإمارات، دبي)", 18.2, 18.2, null, "الخليج"),
    BALKANS_TURKEY("دول البلقان وتركيا (ديانت / البوسنة)", 18.0, 17.0, null, "البلقان وتركيا"),
    CAUCASUS_CENTRAL_ASIA("دول القوقاز ووسط آسيا (أوزبكستان، أذربيجان)", 18.0, 17.0, null, "القوقاز"),
    KARACHI("جنوب آسيا (باكستان، الهند، بنغلاديش - كراتشي)", 18.0, 18.0, null, "جنوب آسيا"),
    NORTH_AMERICA("أمريكا الشمالية (ISNA)", 15.0, 15.0, null, "أمريكا الشمالية"),
    EUROPE_UOIF("دول أوروبا (اتحاد المنظمات الإسلامية)", 12.0, 12.0, null, "أوروبا")
}

enum class JuristicMethod(val titleAr: String, val shadowFactor: Double) {
    SHAFI_STANDARD("الشافعي / الحنبلي / المالكي (الأصل)", 1.0),
    HANAFI("الحنفي (المثلين)", 2.0)
}

object PrayerTimeCalculator {

    fun detectMethodForLocation(city: CityLocation): CalculationMethod {
        return detectMethodForCoordinates(
            lat = city.latitude,
            lng = city.longitude,
            countryAr = city.countryAr,
            countryEn = city.countryEn,
            cityNameAr = city.nameAr,
            cityNameEn = city.nameEn
        )
    }

    fun detectMethodForCoordinates(
        lat: Double,
        lng: Double,
        countryAr: String = "",
        countryEn: String = "",
        cityNameAr: String = "",
        cityNameEn: String = ""
    ): CalculationMethod {
        val text = "$countryAr $countryEn $cityNameAr $cityNameEn".lowercase()

        // 1. Offline country / city name matching
        when {
            listOf("إمارات", "الامارات", "دبي", "أبوظبي", "ابوظبي", "الشارقة", "عجمان", "uae", "emirates", "dubai", "abu dhabi")
                .any { it in text } -> return CalculationMethod.GULF_DUBAI

            listOf("سعودي", "السعودية", "مكة", "المدينة", "الرياض", "جدة", "الدمام", "اليمن", "صنعاء", "قطر", "الدوحة", "البحرين", "المنامة", "الكويت", "عمان", "مسقط", "saudi", "mecca", "makkah", "medina", "riyadh", "jeddah", "yemen", "qatar", "bahrain", "kuwait", "oman")
                .any { it in text } -> return CalculationMethod.UMM_AL_QURA

            listOf("المغرب", "الجزائر", "تونس", "ليبيا", "موريتانيا", "الرباط", "الدار البيضاء", "وهران", "morocco", "algeria", "tunisia", "libya", "mauritania", "casablanca", "rabat", "algiers", "tunis")
                .any { it in text } -> return CalculationMethod.MAGHREB_ARAB

            listOf("مصر", "القاهرة", "الإسكندرية", "السودان", "الخرطوم", "egypt", "cairo", "alexandria", "sudan", "khartoum")
                .any { it in text } -> return CalculationMethod.MASHREQ_EGYPT

            listOf("الأردن", "الاردن", "عمان", "عَمّان", "سوريا", "دمشق", "فلسطين", "القدس", "غزة", "لبنان", "بيروت", "العراق", "بغداد", "jordan", "amman", "syria", "damascus", "palestine", "jerusalem", "lebanon", "beirut", "iraq", "baghdad")
                .any { it in text } -> return CalculationMethod.LEVANT_SHAM

            listOf("تركيا", "إسطنبول", "اسطنبول", "أنقرة", "البوسنة", "ألبانيا", "كوسوفو", "البلقان", "turkey", "türkiye", "istanbul", "ankara", "bosnia", "albania", "kosovo")
                .any { it in text } -> return CalculationMethod.BALKANS_TURKEY

            listOf("أوزبكستان", "أذربيجان", "كازاخستان", "طاجيكستان", "قيرغيزستان", "تركمانستان", "القوقاز", "جورجيا", "uzbekistan", "azerbaijan", "kazakhstan", "tajikistan", "kyrgyzstan", "turkmenistan")
                .any { it in text } -> return CalculationMethod.CAUCASUS_CENTRAL_ASIA

            listOf("باكستان", "كراتشي", "الهند", "بنغلاديش", "أفغانستان", "سريلانكا", "pakistan", "karachi", "india", "bangladesh", "afghanistan")
                .any { it in text } -> return CalculationMethod.KARACHI

            listOf("أمريكا", "الولايات المتحدة", "كندا", "المكسيك", "نيويورك", "تورنتو", "usa", "united states", "canada", "mexico", "america")
                .any { it in text } -> return CalculationMethod.NORTH_AMERICA

            listOf("فرنسا", "باريس", "بريطانيا", "المملكة المتحدة", "لندن", "ألمانيا", "برلين", "إسبانيا", "مدريد", "إيطاليا", "روما", "هولندا", "بلجيكا", "السويد", "أوروبا", "france", "paris", "uk", "united kingdom", "london", "germany", "spain", "italy", "europe", "netherlands", "belgium", "sweden")
                .any { it in text } -> return CalculationMethod.EUROPE_UOIF
        }

        // 2. Purely offline coordinate bounding-box fallback (for GPS without internet)
        return when {
            // UAE / Dubai Gulf region
            lat in 22.5..26.5 && lng in 51.5..56.5 -> CalculationMethod.GULF_DUBAI
            // Levant & Iraq (Jordan, Palestine, Lebanon, Syria, Iraq)
            lat in 29.3..37.5 && lng in 34.2..48.6 -> CalculationMethod.LEVANT_SHAM
            // Egypt & Sudan (excluding Arabian Peninsula Red Sea coast)
            lat in 8.5..31.8 && lng in 24.5..34.8 -> CalculationMethod.MASHREQ_EGYPT
            // Arabian Peninsula (Saudi Arabia, Yemen, Oman, Qatar, Bahrain, Kuwait)
            lat in 12.0..32.5 && lng in 34.5..60.0 -> CalculationMethod.UMM_AL_QURA
            // Maghreb (Morocco, Algeria, Tunisia, Libya, Mauritania)
            lat in 18.0..38.0 && lng in -18.0..24.5 -> CalculationMethod.MAGHREB_ARAB
            // Balkans & Turkey
            lat in 35.8..46.0 && lng in 13.5..44.8 -> CalculationMethod.BALKANS_TURKEY
            // Caucasus & Central Asia
            lat in 38.0..55.5 && lng in 43.0..88.0 -> CalculationMethod.CAUCASUS_CENTRAL_ASIA
            // South Asia (Pakistan, India, Bangladesh, Afghanistan)
            lat in 5.0..38.0 && lng in 60.5..98.0 -> CalculationMethod.KARACHI
            // Europe
            lat in 35.0..71.5 && lng in -25.0..40.0 -> CalculationMethod.EUROPE_UOIF
            // North America
            lat in 15.0..75.0 && lng in -170.0..-50.0 -> CalculationMethod.NORTH_AMERICA
            // Rest of the world (Southeast Asia, Sub-Saharan Africa, South America, Oceania)
            else -> CalculationMethod.MUSLIM_WORLD_LEAGUE
        }
    }

    private data class SolarPosition(
        val declination: Double,
        val equationOfTime: Double
    )

    fun calculatePrayerTimes(
        latitude: Double,
        longitude: Double,
        date: Date = Date(),
        method: CalculationMethod = CalculationMethod.UMM_AL_QURA,
        juristic: JuristicMethod = JuristicMethod.SHAFI_STANDARD,
        offsets: Map<PrayerType, Int> = emptyMap(),
        cityName: String = "مكة المكرمة",
        countryName: String = "المملكة العربية السعودية",
        timeZoneId: String? = null
    ): DayPrayerTimes {
        val tz = if (!timeZoneId.isNullOrBlank()) {
            TimeZone.getTimeZone(timeZoneId)
        } else {
            TimeZone.getDefault()
        }
        val cal = Calendar.getInstance(tz).apply { time = date }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)

        // Base UTC midnight of the city's local calendar date
        val baseUtcMillis = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(year, month - 1, day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        // DST-accurate timezone offset (in hours) for local noon of the target date
        val localNoonApproxMillis = Calendar.getInstance(tz).apply {
            clear()
            set(year, month - 1, day, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val tzOffsetHours = tz.getOffset(localNoonApproxMillis) / 3_600_000.0

        // Julian Date at local 00:00 expressed in UT
        val jdLocalMidnight = getJulianDate(year, month, day) - (tzOffsetHours / 24.0)

        fun noonLocalHours(approxLocalHours: Double): Double {
            val sp = computeSolarPosition(jdLocalMidnight + approxLocalHours / 24.0)
            return 12.0 + tzOffsetHours - (longitude / 15.0) - sp.equationOfTime
        }

        fun declinationAt(approxLocalHours: Double): Double {
            return computeSolarPosition(jdLocalMidnight + approxLocalHours / 24.0).declination
        }

        // Umm al-Qura official Ramadan rule: Isha is 120 minutes after Maghrib (90 otherwise)
        val effectiveIshaMinutes = if (method == CalculationMethod.UMM_AL_QURA) {
            val hijriMonth = getHijriDate(date = date, adjustmentDays = 0, timeZoneId = tz.id).month
            if (hijriMonth == 9) 120 else 90
        } else {
            method.ishaMinutesAfterMaghrib
        }

        // Two-pass iterative refinement for each prayer at its own solar instant (Meeus / PrayTimes)
        var fajrLocal = 5.0
        var sunriseLocal = 6.0
        var dhuhrLocal = 12.0
        var asrLocal = 13.0
        var maghribLocal = 18.0
        var ishaLocal = 19.5

        repeat(2) {
            val noonDhuhr = noonLocalHours(dhuhrLocal)
            dhuhrLocal = noonDhuhr

            val decSunrise = declinationAt(sunriseLocal)
            val sunriseHa = getHourAngleOrNull(-0.8333, latitude, decSunrise) ?: 6.0
            sunriseLocal = noonLocalHours(sunriseLocal) - sunriseHa

            val decMaghrib = declinationAt(maghribLocal)
            val maghribHa = getHourAngleOrNull(-0.8333, latitude, decMaghrib) ?: 6.0
            maghribLocal = noonLocalHours(maghribLocal) + maghribHa

            val decAsr = declinationAt(asrLocal)
            val asrAlt = toDegrees(
                atan(1.0 / (juristic.shadowFactor + tan(toRadians(abs(latitude - decAsr)))))
            )
            val asrHa = getHourAngleOrNull(asrAlt, latitude, decAsr) ?: 3.0
            asrLocal = noonLocalHours(asrLocal) + asrHa

            val nightDuration = ((sunriseLocal + 24.0) - maghribLocal).coerceIn(1.0, 23.0)

            val decFajr = declinationAt(fajrLocal)
            val fajrNoon = noonLocalHours(fajrLocal)
            val fajrRawHa = getHourAngleOrNull(-method.fajrAngle, latitude, decFajr)
            val fajrAngleNightPortion = (method.fajrAngle / 60.0) * nightDuration
            fajrLocal = if (fajrRawHa != null) {
                val candidate = fajrNoon - fajrRawHa
                if (candidate < sunriseLocal - fajrAngleNightPortion && abs(latitude) > 48.0) {
                    sunriseLocal - fajrAngleNightPortion
                } else {
                    candidate
                }
            } else {
                // High-latitude Angle-Based Night Fraction fallback
                sunriseLocal - fajrAngleNightPortion
            }

            ishaLocal = if (effectiveIshaMinutes != null) {
                maghribLocal + (effectiveIshaMinutes / 60.0)
            } else {
                val decIsha = declinationAt(ishaLocal)
                val ishaNoon = noonLocalHours(ishaLocal)
                val ishaRawHa = getHourAngleOrNull(-method.ishaAngle, latitude, decIsha)
                val ishaAngleNightPortion = (method.ishaAngle / 60.0) * nightDuration
                if (ishaRawHa != null) {
                    val candidate = ishaNoon + ishaRawHa
                    if (candidate > maghribLocal + ishaAngleNightPortion && abs(latitude) > 48.0) {
                        maghribLocal + ishaAngleNightPortion
                    } else {
                        candidate
                    }
                } else {
                    maghribLocal + ishaAngleNightPortion
                }
            }
        }

        // Guard strict chronological order even at extreme polar latitudes
        if (sunriseLocal <= fajrLocal) fajrLocal = sunriseLocal - 1.0
        if (dhuhrLocal <= sunriseLocal) dhuhrLocal = (sunriseLocal + maghribLocal) / 2.0
        if (asrLocal <= dhuhrLocal) asrLocal = dhuhrLocal + 0.5
        if (maghribLocal <= asrLocal) maghribLocal = asrLocal + 0.5
        if (ishaLocal <= maghribLocal) ishaLocal = maghribLocal + 1.0

        fun toEpoch(localHours: Double, offsetMinutes: Int = 0): Long {
            val utcHours = localHours - tzOffsetHours
            val roundedMinutes = (utcHours * 60.0).roundToLong()
            return baseUtcMillis + (roundedMinutes * 60_000L) + (offsetMinutes * 60_000L)
        }

        return DayPrayerTimes(
            fajr = toEpoch(fajrLocal, offsets[PrayerType.FAJR] ?: 0),
            sunrise = toEpoch(sunriseLocal, offsets[PrayerType.SUNRISE] ?: 0),
            dhuhr = toEpoch(dhuhrLocal, offsets[PrayerType.DHUHR] ?: 0),
            asr = toEpoch(asrLocal, offsets[PrayerType.ASR] ?: 0),
            maghrib = toEpoch(maghribLocal, offsets[PrayerType.MAGHRIB] ?: 0),
            isha = toEpoch(ishaLocal, offsets[PrayerType.ISHA] ?: 0),
            date = date,
            cityName = cityName,
            countryName = countryName
        )
    }

    private fun computeSolarPosition(jd: Double): SolarPosition {
        val d = jd - 2451545.0
        val g = fixAngle(357.5291 + 0.98560028 * d)
        val q = fixAngle(280.46646 + 0.98564736 * d)
        val l = fixAngle(
            q + 1.9146 * sin(toRadians(g)) +
                0.019993 * sin(toRadians(2.0 * g))
        )
        val e = 23.4393 - 0.0000004 * d
        val ra = fixAngle(toDegrees(atan2(cos(toRadians(e)) * sin(toRadians(l)), cos(toRadians(l))))) / 15.0
        val eot = fixHourSigned(q / 15.0 - ra)
        val declination = toDegrees(asin(sin(toRadians(e)) * sin(toRadians(l))))
        return SolarPosition(declination = declination, equationOfTime = eot)
    }

    private fun getHourAngleOrNull(altitude: Double, lat: Double, dec: Double): Double? {
        val latRad = toRadians(lat)
        val decRad = toRadians(dec)
        val altRad = toRadians(altitude)
        val denom = cos(latRad) * cos(decRad)
        if (abs(denom) < 1e-9) return null
        val cosH = (sin(altRad) - sin(latRad) * sin(decRad)) / denom
        if (cosH < -1.0 || cosH > 1.0 || cosH.isNaN()) return null
        return toDegrees(acos(cosH)) / 15.0
    }

    private fun getJulianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun fixAngle(a: Double): Double {
        var res = a - 360.0 * floor(a / 360.0)
        if (res < 0) res += 360.0
        return res
    }

    private fun fixHourSigned(hours: Double): Double {
        var h = hours - 24.0 * floor(hours / 24.0)
        if (h > 12.0) h -= 24.0
        if (h < -12.0) h += 24.0
        return h
    }

    private fun toRadians(deg: Double) = deg * (PI / 180.0)
    private fun toDegrees(rad: Double) = rad * (180.0 / PI)

    // Accurate Hijri conversion (Umm al-Qura calendar on API 26+/JVM with rounded Kuwaiti fallback)
    fun getHijriDate(date: Date = Date(), adjustmentDays: Int = 0, timeZoneId: String? = null): HijriDate {
        val cal = (if (!timeZoneId.isNullOrBlank()) {
            Calendar.getInstance(TimeZone.getTimeZone(timeZoneId))
        } else {
            Calendar.getInstance()
        }).apply {
            time = date
            add(Calendar.DAY_OF_YEAR, adjustmentDays)
        }
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)

        var month: Int
        var day: Int
        var year: Int

        val ummAlQuraTriple = runCatching {
            val hijrah = java.time.chrono.HijrahChronology.INSTANCE.date(java.time.LocalDate.of(y, m, d))
            Triple(
                hijrah.get(java.time.temporal.ChronoField.YEAR),
                hijrah.get(java.time.temporal.ChronoField.MONTH_OF_YEAR),
                hijrah.get(java.time.temporal.ChronoField.DAY_OF_MONTH)
            )
        }.getOrNull()

        if (ummAlQuraTriple != null) {
            year = ummAlQuraTriple.first
            month = ummAlQuraTriple.second
            day = ummAlQuraTriple.third
        } else {
            val jd = floor(getJulianDate(y, m, d) + 0.5).toInt()
            val l = jd - 1948440 + 10632
            val n = floor((l - 1) / 10631.0).toInt()
            val l2 = l - 10631 * n + 354
            val j = (floor((10985 - l2) / 5316.0) * floor((50 * l2) / 17719.0) +
                    floor(l2 / 5670.0) * floor((43 * l2) / 15238.0)).toInt()
            val l3 = l2 - floor((30 - j) / 15.0).toInt() * floor((17719 * j) / 50.0).toInt() -
                    floor(j / 16.0).toInt() * floor((15238 * j) / 43.0).toInt() + 29
            month = floor((24 * l3) / 709.0).toInt()
            day = l3 - floor((709 * month) / 24.0).toInt()
            year = 30 * n + j - 30
        }

        val hijriMonthsAr = listOf(
            "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
            "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
            "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
        )
        val hijriMonthsEn = listOf(
            "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
            "Jumada al-Awwal", "Jumada al-Thani", "Rajab", "Sha'ban",
            "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
        )

        val validMonth = (month.coerceIn(1, 12)) - 1
        val monthAr = hijriMonthsAr[validMonth]
        val monthEn = hijriMonthsEn[validMonth]
        val formattedAr = "$day $monthAr $year هـ"

        return HijriDate(
            day = day,
            month = validMonth + 1,
            monthNameAr = monthAr,
            monthNameEn = monthEn,
            year = year,
            formattedAr = formattedAr
        )
    }

    /**
     * Aligns Hijri crescent-sighting conventions with the regional prayer calculation method
     * and country when `hijriCalendarType == "auto"`.
     */
    fun regionalHijriOffsetDays(
        method: CalculationMethod,
        countryName: String = ""
    ): Int {
        val lower = countryName.lowercase()
        val isWestCrescentRegion = method == CalculationMethod.MAGHREB_ARAB ||
            method == CalculationMethod.MASHREQ_EGYPT ||
            method == CalculationMethod.KARACHI ||
            lower.contains("morocco") || lower.contains("المغرب") ||
            lower.contains("algeria") || lower.contains("الجزائر") ||
            lower.contains("tunisia") || lower.contains("تونس") ||
            lower.contains("egypt") || lower.contains("مصر") ||
            lower.contains("oman") || lower.contains("عمان") ||
            lower.contains("pakistan") || lower.contains("باكستان") ||
            lower.contains("india") || lower.contains("الهند") ||
            lower.contains("bangladesh") || lower.contains("بنغلاديش")
        return if (isWestCrescentRegion) -1 else 0
    }

    fun formatGmtZoneId(timezoneOffsetHours: Double): String {
        val totalMinutes = (timezoneOffsetHours * 60.0).roundToInt()
        val sign = if (totalMinutes >= 0) "+" else "-"
        val absMinutes = abs(totalMinutes)
        val hours = absMinutes / 60
        val mins = absMinutes % 60
        return String.format(java.util.Locale.US, "GMT%s%02d:%02d", sign, hours, mins)
    }

    fun getHijriDateForCity(
        date: Date = Date(),
        city: CityLocation,
        method: CalculationMethod,
        hijriCalendarType: String = "auto",
        adjustmentDays: Int = 0
    ): HijriDate {
        val effectiveOffset = adjustmentDays + if (hijriCalendarType == "auto") {
            regionalHijriOffsetDays(method, "${city.countryEn} ${city.countryAr}")
        } else {
            0
        }
        val zoneId = formatGmtZoneId(city.timezoneOffsetHours)
        return getHijriDate(
            date = date,
            adjustmentDays = effectiveOffset,
            timeZoneId = zoneId
        )
    }
}

