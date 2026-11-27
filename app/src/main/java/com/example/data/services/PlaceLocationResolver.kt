package com.example.data.services

import android.content.Context
import android.location.Geocoder
import com.example.data.local.IslamicDataset
import com.example.data.local.IslamicDataset54
import com.example.data.models.CityLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

/**
 * Resolves any user-typed city/place + country name to accurate coordinates & timezone
 * offline (via comprehensive curated gazetteer + Islamic capitals + regional defaults)
 * and optionally online via Android Geocoder — without ever showing raw coordinates to the user.
 */
object PlaceLocationResolver {

    val extendedPlaces: List<CityLocation> by lazy {
        val list = mutableListOf<CityLocation>()
        list.addAll(IslamicDataset.cities)

        // Add all 54 Islamic capitals with timezone estimates
        IslamicDataset54.capitals54.forEach { cap ->
            if (list.none { it.nameAr == cap.nameAr }) {
                val tz = parseUtcOffset(cap.utcOffset)
                list.add(
                    CityLocation(
                        nameAr = cap.nameAr,
                        nameEn = cap.nameEn,
                        countryAr = cap.countryAr,
                        countryEn = cap.countryEn,
                        latitude = cap.latitude,
                        longitude = cap.longitude,
                        timezoneOffsetHours = tz
                    )
                )
            }
        }

        // Extra major cities across the Arab & Islamic world + Europe/Americas/Asia
        val extra = listOf(
            CityLocation("الدمام", "Dammam", "المملكة العربية السعودية", "Saudi Arabia", 26.4207, 50.0888, 3.0),
            CityLocation("الخبر", "Khobar", "المملكة العربية السعودية", "Saudi Arabia", 26.2172, 50.1971, 3.0),
            CityLocation("الطائف", "Taif", "المملكة العربية السعودية", "Saudi Arabia", 21.2703, 40.4158, 3.0),
            CityLocation("أبها", "Abha", "المملكة العربية السعودية", "Saudi Arabia", 18.2164, 42.5053, 3.0),
            CityLocation("تبوك", "Tabuk", "المملكة العربية السعودية", "Saudi Arabia", 28.3835, 36.5662, 3.0),
            CityLocation("بريدة", "Buraidah", "المملكة العربية السعودية", "Saudi Arabia", 26.3260, 43.9750, 3.0),
            CityLocation("حائل", "Hail", "المملكة العربية السعودية", "Saudi Arabia", 27.5114, 41.7208, 3.0),
            CityLocation("نجران", "Najran", "المملكة العربية السعودية", "Saudi Arabia", 17.5656, 44.2289, 3.0),
            CityLocation("جازان", "Jazan", "المملكة العربية السعودية", "Saudi Arabia", 16.8894, 42.5706, 3.0),
            CityLocation("الإسكندرية", "Alexandria", "مصر", "Egypt", 31.2001, 29.9187, 2.0),
            CityLocation("الجيزة", "Giza", "مصر", "Egypt", 30.0131, 31.2089, 2.0),
            CityLocation("المنصورة", "Mansoura", "مصر", "Egypt", 31.0409, 31.3785, 2.0),
            CityLocation("طنطا", "Tanta", "مصر", "Egypt", 30.7865, 31.0004, 2.0),
            CityLocation("أسيوط", "Asyut", "مصر", "Egypt", 27.1809, 31.1837, 2.0),
            CityLocation("أسوان", "Aswan", "مصر", "Egypt", 24.0889, 32.8998, 2.0),
            CityLocation("وهران", "Oran", "الجزائر", "Algeria", 35.6971, -0.6308, 1.0),
            CityLocation("قسنطينة", "Constantine", "الجزائر", "Algeria", 36.3650, 6.6147, 1.0),
            CityLocation("عنابة", "Annaba", "الجزائر", "Algeria", 36.9000, 7.7667, 1.0),
            CityLocation("سطيف", "Setif", "الجزائر", "Algeria", 36.1911, 5.4137, 1.0),
            CityLocation("تلمسان", "Tlemcen", "الجزائر", "Algeria", 34.8783, -1.3150, 1.0),
            CityLocation("فاس", "Fez", "المغرب", "Morocco", 34.0181, -5.0078, 1.0),
            CityLocation("مراكش", "Marrakech", "المغرب", "Morocco", 31.6295, -7.9811, 1.0),
            CityLocation("طنجة", "Tangier", "المغرب", "Morocco", 35.7595, -5.8340, 1.0),
            CityLocation("أكادير", "Agadir", "المغرب", "Morocco", 30.4278, -9.5981, 1.0),
            CityLocation("مكناس", "Meknes", "المغرب", "Morocco", 33.8935, -5.5473, 1.0),
            CityLocation("صفاقس", "Sfax", "تونس", "Tunisia", 34.7406, 10.7603, 1.0),
            CityLocation("سوسة", "Sousse", "تونس", "Tunisia", 35.8256, 10.6084, 1.0),
            CityLocation("القيروان", "Kairouan", "تونس", "Tunisia", 35.6781, 10.0963, 1.0),
            CityLocation("بنغازي", "Benghazi", "ليبيا", "Libya", 32.1194, 20.0868, 2.0),
            CityLocation("الشارقة", "Sharjah", "الإمارات العربية المتحدة", "UAE", 25.3463, 55.4209, 4.0),
            CityLocation("العين", "Al Ain", "الإمارات العربية المتحدة", "UAE", 24.1302, 55.8023, 4.0),
            CityLocation("عجمان", "Ajman", "الإمارات العربية المتحدة", "UAE", 25.4052, 55.5136, 4.0),
            CityLocation("إربد", "Irbid", "الأردن", "Jordan", 32.5568, 35.8469, 3.0),
            CityLocation("الزرقاء", "Zarqa", "الأردن", "Jordan", 32.0728, 36.0880, 3.0),
            CityLocation("غزة", "Gaza", "فلسطين", "Palestine", 31.5017, 34.4668, 2.0),
            CityLocation("الخليل", "Hebron", "فلسطين", "Palestine", 31.5326, 35.0998, 2.0),
            CityLocation("نابلس", "Nablus", "فلسطين", "Palestine", 32.2211, 35.2544, 2.0),
            CityLocation("البصرة", "Basra", "العراق", "Iraq", 30.5085, 47.7804, 3.0),
            CityLocation("أربيل", "Erbil", "العراق", "Iraq", 36.1901, 43.9930, 3.0),
            CityLocation("الموصل", "Mosul", "العراق", "Iraq", 36.3350, 43.1189, 3.0),
            CityLocation("حلب", "Aleppo", "سوريا", "Syria", 36.2021, 37.1343, 3.0),
            CityLocation("حمص", "Homs", "سوريا", "Syria", 34.7324, 36.7137, 3.0),
            CityLocation("طرابلس الشام", "Tripoli Lebanon", "لبنان", "Lebanon", 34.4333, 35.8333, 2.0),
            CityLocation("عدن", "Aden", "اليمن", "Yemen", 12.7855, 45.0187, 3.0),
            CityLocation("صلالة", "Salalah", "سلطنة عمان", "Oman", 17.0151, 54.0924, 4.0),
            CityLocation("أنقرة", "Ankara", "تركيا", "Turkey", 39.9334, 32.8597, 3.0),
            CityLocation("إزمير", "Izmir", "تركيا", "Turkey", 38.4237, 27.1428, 3.0),
            CityLocation("بورصة", "Bursa", "تركيا", "Turkey", 40.1885, 29.0610, 3.0),
            CityLocation("برلين", "Berlin", "ألمانيا", "Germany", 52.5200, 13.4050, 1.0),
            CityLocation("ميونخ", "Munich", "ألمانيا", "Germany", 48.1351, 11.5820, 1.0),
            CityLocation("مدريد", "Madrid", "إسبانيا", "Spain", 40.4168, -3.7038, 1.0),
            CityLocation("برشلونة", "Barcelona", "إسبانيا", "Spain", 41.3874, 2.1686, 1.0),
            CityLocation("روما", "Rome", "إيطاليا", "Italy", 41.9028, 12.4964, 1.0),
            CityLocation("أمستردام", "Amsterdam", "هولندا", "Netherlands", 52.3676, 4.9041, 1.0),
            CityLocation("بروكسل", "Brussels", "بلجيكا", "Belgium", 50.8503, 4.3517, 1.0),
            CityLocation("ستوكهولم", "Stockholm", "السويد", "Sweden", 59.3293, 18.0686, 1.0),
            CityLocation("فيينا", "Vienna", "النمسا", "Austria", 48.2082, 16.3738, 1.0),
            CityLocation("مانشستر", "Manchester", "المملكة المتحدة", "UK", 53.4808, -2.2426, 0.0),
            CityLocation("برمنغهام", "Birmingham", "المملكة المتحدة", "UK", 52.4862, -1.8904, 0.0),
            CityLocation("مارسيليا", "Marseille", "فرنسا", "France", 43.2965, 5.3698, 1.0),
            CityLocation("ليون", "Lyon", "فرنسا", "France", 45.7640, 4.8357, 1.0),
            CityLocation("نيويورك", "New York", "الولايات المتحدة", "USA", 40.7128, -74.0060, -5.0),
            CityLocation("شيكاغو", "Chicago", "الولايات المتحدة", "USA", 41.8781, -87.6298, -6.0),
            CityLocation("لوس أنجلوس", "Los Angeles", "الولايات المتحدة", "USA", 34.0522, -118.2437, -8.0),
            CityLocation("تورنتو", "Toronto", "كندا", "Canada", 43.6532, -79.3832, -5.0),
            CityLocation("مونتريال", "Montreal", "كندا", "Canada", 45.5017, -73.5673, -5.0),
            CityLocation("كراتشي", "Karachi", "باكستان", "Pakistan", 24.8607, 67.0011, 5.0),
            CityLocation("لاهور", "Lahore", "باكستان", "Pakistan", 31.5204, 74.3587, 5.0),
            CityLocation("مومباي", "Mumbai", "الهند", "India", 19.0760, 72.8777, 5.5),
            CityLocation("نيودلهي", "New Delhi", "الهند", "India", 28.6139, 77.2090, 5.5),
            CityLocation("سنغافورة", "Singapore", "سنغافورة", "Singapore", 1.3521, 103.8198, 8.0),
            CityLocation("سيدني", "Sydney", "أستراليا", "Australia", -33.8688, 151.2093, 10.0)
        )
        extra.forEach { city ->
            if (list.none { it.nameAr == city.nameAr }) {
                list.add(city)
            }
        }
        list
    }

    private fun parseUtcOffset(raw: String): Double {
        return try {
            val cleaned = raw.replace("UTC", "").replace("+", "").trim()
            if (cleaned.contains(":")) {
                val parts = cleaned.split(":")
                val h = parts[0].toDouble()
                val m = parts[1].toDouble() / 60.0
                if (h < 0) h - m else h + m
            } else {
                cleaned.toDoubleOrNull() ?: 3.0
            }
        } catch (_: Exception) {
            3.0
        }
    }

    fun searchSuggestions(query: String): List<CityLocation> {
        val q = query.trim()
        if (q.isEmpty()) return extendedPlaces.take(20)
        return extendedPlaces.filter {
            it.nameAr.contains(q) ||
                it.nameEn.contains(q, ignoreCase = true) ||
                it.countryAr.contains(q) ||
                it.countryEn.contains(q, ignoreCase = true)
        }.take(25)
    }

    /**
     * Synchronous offline resolver used both directly by UI and tests.
     */
    fun resolveOffline(
        placeQuery: String,
        countryQuery: String = "",
        fallbackCity: CityLocation? = null
    ): Pair<CityLocation, CalculationMethod> {
        val cleanPlace = placeQuery.trim()
        val cleanCountry = countryQuery.trim()
        val combined = "$cleanPlace $cleanCountry".trim()

        // 1. Exact or strong match by place name
        val exactPlace = extendedPlaces.firstOrNull { city ->
            cleanPlace.isNotBlank() && (
                city.nameAr.equals(cleanPlace, ignoreCase = true) ||
                    city.nameEn.equals(cleanPlace, ignoreCase = true) ||
                    city.nameAr.contains(cleanPlace) ||
                    cleanPlace.contains(city.nameAr)
                )
        }
        if (exactPlace != null) {
            val chosen = if (cleanPlace.isNotBlank() && cleanPlace != exactPlace.nameAr) {
                exactPlace.copy(
                    nameAr = cleanPlace,
                    countryAr = cleanCountry.ifBlank { exactPlace.countryAr }
                )
            } else exactPlace
            return chosen to PrayerTimeCalculator.detectMethodForLocation(chosen)
        }

        // 2. Match by country (so if the user writes a smaller town + country, we use that country's center & regional calc method)
        val countryMatch = extendedPlaces.firstOrNull { city ->
            val target = cleanCountry.ifBlank { combined }
            target.isNotBlank() && (
                city.countryAr.contains(target) ||
                    target.contains(city.countryAr) ||
                    city.countryEn.equals(target, ignoreCase = true) ||
                    city.countryEn.contains(target, ignoreCase = true)
                )
        }
        if (countryMatch != null) {
            val resolved = countryMatch.copy(
                nameAr = cleanPlace.ifBlank { countryMatch.nameAr },
                nameEn = cleanPlace.ifBlank { countryMatch.nameEn },
                countryAr = cleanCountry.ifBlank { countryMatch.countryAr }
            )
            return resolved to PrayerTimeCalculator.detectMethodForLocation(resolved)
        }

        // 3. Method-by-text + device timezone fallback
        val base = fallbackCity ?: extendedPlaces.first()
        val tzHours = TimeZone.getDefault().rawOffset / 3600000.0
        val approxLng = (tzHours * 15.0).coerceIn(-180.0, 180.0)
        val constructed = CityLocation(
            nameAr = cleanPlace.ifBlank { base.nameAr },
            nameEn = cleanPlace.ifBlank { base.nameEn },
            countryAr = cleanCountry.ifBlank { base.countryAr },
            countryEn = cleanCountry.ifBlank { base.countryEn },
            latitude = base.latitude,
            longitude = if (cleanCountry.isBlank() && cleanPlace.isBlank()) base.longitude else approxLng,
            timezoneOffsetHours = tzHours
        )
        val method = PrayerTimeCalculator.detectMethodForCoordinates(
            lat = constructed.latitude,
            lng = constructed.longitude,
            countryAr = constructed.countryAr,
            countryEn = constructed.countryEn,
            cityNameAr = constructed.nameAr,
            cityNameEn = constructed.nameEn
        )
        return constructed to method
    }

    /**
     * Tries Geocoder (when network/play-services are available) and falls back cleanly to offline gazetteer.
     */
    suspend fun resolve(
        context: Context?,
        placeQuery: String,
        countryQuery: String = "",
        fallbackCity: CityLocation? = null
    ): Pair<CityLocation, CalculationMethod> = withContext(Dispatchers.IO) {
        val cleanPlace = placeQuery.trim()
        val cleanCountry = countryQuery.trim()
        val fullQuery = listOf(cleanPlace, cleanCountry).filter { it.isNotBlank() }.joinToString(", ")

        // First check exact offline hit so known places resolve instantly without network wait
        val offlineCandidate = extendedPlaces.firstOrNull { city ->
            cleanPlace.isNotBlank() && (
                city.nameAr.equals(cleanPlace, ignoreCase = true) ||
                    city.nameEn.equals(cleanPlace, ignoreCase = true)
                )
        }
        if (offlineCandidate != null) {
            return@withContext offlineCandidate to PrayerTimeCalculator.detectMethodForLocation(offlineCandidate)
        }

        // Try Android Geocoder if available
        if (context != null && fullQuery.isNotBlank() && Geocoder.isPresent()) {
            try {
                val geocoder = Geocoder(context, Locale("ar"))
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocationName(fullQuery, 1)
                if (!addresses.isNullOrEmpty()) {
                    val addr = addresses.first()
                    val lat = addr.latitude
                    val lng = addr.longitude
                    val tzHours = ((lng / 15.0).roundToInt()).toDouble().coerceIn(-12.0, 14.0)
                    val resolvedCountry = cleanCountry.ifBlank { addr.countryName ?: (fallbackCity?.countryAr ?: "") }
                    val resolvedCity = cleanPlace.ifBlank { addr.locality ?: addr.adminArea ?: resolvedCountry }
                    val city = CityLocation(
                        nameAr = resolvedCity,
                        nameEn = addr.locality ?: resolvedCity,
                        countryAr = resolvedCountry,
                        countryEn = addr.countryName ?: resolvedCountry,
                        latitude = lat,
                        longitude = lng,
                        timezoneOffsetHours = tzHours
                    )
                    val method = PrayerTimeCalculator.detectMethodForLocation(city)
                    return@withContext city to method
                }
            } catch (_: Exception) {
                // Offline fallback below
            }
        }

        resolveOffline(cleanPlace, cleanCountry, fallbackCity)
    }
}
