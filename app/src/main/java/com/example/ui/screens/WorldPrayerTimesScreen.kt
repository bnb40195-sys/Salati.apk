package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.WorldContinent
import com.example.data.local.WorldCountriesDataset
import com.example.data.local.WorldCountryInfo
import com.example.data.models.CityLocation
import com.example.data.models.PrayerType
import com.example.data.services.DigitFormatter
import com.example.data.services.PrayerTimeCalculator
import com.example.data.services.WeatherInfo
import com.example.data.services.WeatherService
import com.example.ui.theme.GoldAccent
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun WorldPrayerTimesScreen(
    selectedCity: CityLocation,
    timeFormat: String = "24h",
    digitType: String = "western",
    weatherService: WeatherService? = null,
    onSelectCountryAsCity: (WorldCountryInfo) -> Unit,
    onBack: () -> Unit,
    embeddedInIslamicInfo: Boolean = false,
    externalSearchQuery: String? = null,
    modifier: Modifier = Modifier
) {
    if (!embeddedInIslamicInfo) {
        BackHandler(onBack = onBack)
    }

    var selectedContinent by remember { mutableStateOf(WorldContinent.ALL) }
    var internalSearchQuery by remember { mutableStateOf("") }
    val searchQuery = externalSearchQuery ?: internalSearchQuery

    val filteredCountries = remember(selectedContinent, searchQuery) {
        val base = WorldCountriesDataset.getCountriesForContinent(selectedContinent)
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) base
        else base.filter {
            it.nameAr.contains(q) ||
                it.capitalAr.contains(q) ||
                it.nameEn.lowercase().contains(q) ||
                it.capitalEn.lowercase().contains(q)
        }
    }

    val continentCounts = remember {
        WorldContinent.entries.associateWith { continent ->
            WorldCountriesDataset.getCountriesForContinent(continent).size
        }
    }

    val nowDate = remember { Date() }
    val greenAccent = Color(0xFF22C55E)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .then(
                    if (embeddedInIslamicInfo) Modifier
                    else Modifier.statusBarsPadding().navigationBarsPadding()
                )
                .testTag("world_prayer_times_screen")
        ) {
            if (!embeddedInIslamicInfo) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(48.dp).testTag("world_prayers_back_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "رجوع", tint = greenAccent)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "أوقات الصلاة لدول العالم",
                            color = GoldAccent,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "مرتبة حسب القارات الست بتوقيتها المحلي",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.size(48.dp))
                }
            }

            if (externalSearchQuery == null) {
                // Search bar
                OutlinedTextField(
                    value = internalSearchQuery,
                    onValueChange = { internalSearchQuery = it },
                    placeholder = { Text("ابحث عن دولة أو عاصمة...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "بحث") },
                    trailingIcon = {
                        if (internalSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { internalSearchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "مسح")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("world_countries_search_input")
                )

                Spacer(modifier = Modifier.height(10.dp))
            } else {
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Continent filter tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WorldContinent.entries.forEach { continent ->
                    val isSelected = selectedContinent == continent
                    val count = continentCounts[continent] ?: 0
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedContinent = continent }
                            .testTag("continent_chip_${continent.id}"),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) GoldAccent else GoldAccent.copy(alpha = 0.25f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val chipLabel = if (continent == WorldContinent.ALL) {
                                continent.nameAr
                            } else {
                                DigitFormatter.format("${continent.nameAr} ($count)", digitType)
                            }
                            Text(
                                text = chipLabel,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            var previewNotice by remember { mutableStateOf<String?>(null) }

            if (previewNotice != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = previewNotice ?: "",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredCountries, key = { it.id }) { country ->
                    WorldCountryPrayerCard(
                        country = country,
                        nowDate = nowDate,
                        timeFormat = timeFormat,
                        digitType = digitType,
                        weatherService = weatherService,
                        isActiveAppCity = selectedCity.countryAr == country.nameAr || selectedCity.nameAr == country.capitalAr,
                        onSelect = {
                            previewNotice = "مواقيت ${country.nameAr} (${country.capitalAr}) للعرض فقط ولن تُطبَّق على الواجهة الرئيسية"
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun WorldCountryPrayerCard(
    country: WorldCountryInfo,
    nowDate: Date,
    timeFormat: String,
    digitType: String,
    weatherService: WeatherService?,
    isActiveAppCity: Boolean,
    onSelect: () -> Unit
) {
    val tz = remember(country.timeZoneId) { TimeZone.getTimeZone(country.timeZoneId) }
    val fmt = remember(timeFormat, country.timeZoneId) {
        SimpleDateFormat(if (timeFormat == "12h") "hh:mm a" else "HH:mm", Locale.US).apply {
            timeZone = tz
        }
    }
    val times = remember(country.id, nowDate.time / 60000L) {
        PrayerTimeCalculator.calculatePrayerTimes(
            latitude = country.latitude,
            longitude = country.longitude,
            date = nowDate,
            method = country.calcMethod,
            cityName = country.capitalAr,
            countryName = country.nameAr,
            timeZoneId = country.timeZoneId
        )
    }

    var countryWeather by remember(country.id) {
        mutableStateOf(
            weatherService?.computeOfflineWeather(country.latitude, country.longitude, country.timeZoneId)
                ?: WeatherInfo(temperatureC = 22.0, conditionAr = "معتدل")
        )
    }
    LaunchedEffect(country.id, weatherService) {
        if (weatherService != null) {
            countryWeather = weatherService.getCountryWeather(
                countryId = country.id,
                latitude = country.latitude,
                longitude = country.longitude,
                timeZoneId = country.timeZoneId
            )
        }
    }

    val localClock = DigitFormatter.format(fmt.format(nowDate), digitType)
    val prayers = listOf(
        PrayerType.FAJR to times.fajr,
        PrayerType.SUNRISE to times.sunrise,
        PrayerType.DHUHR to times.dhuhr,
        PrayerType.ASR to times.asr,
        PrayerType.MAGHRIB to times.maghrib,
        PrayerType.ISHA to times.isha
    )
    val nowMs = nowDate.time
    val nextPrayer = prayers.firstOrNull { it.second > nowMs }?.first ?: PrayerType.FAJR

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .testTag("world_country_card_${country.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(
            1.dp,
            if (isActiveAppCity) Color(0xFF22C55E) else GoldAccent.copy(alpha = 0.2f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = country.nameAr,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        if (isActiveAppCity) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = Color(0xFF22C55E).copy(alpha = 0.18f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "المحددة",
                                    color = Color(0xFF22C55E),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "${country.capitalAr} • ${country.continent.nameAr}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        color = GoldAccent.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(0.6.dp, GoldAccent.copy(alpha = 0.35f)),
                        modifier = Modifier.testTag("world_country_temp_${country.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (countryWeather.isDay) Icons.Filled.WbSunny else Icons.Filled.NightsStay,
                                contentDescription = "درجة الحرارة",
                                tint = GoldAccent,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = DigitFormatter.format("${countryWeather.temperatureC.toInt()}°م • ${countryWeather.conditionAr}", digitType),
                                color = GoldAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = localClock,
                        color = GoldAccent,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "التالية: ${nextPrayer.arName}",
                        color = Color(0xFF22C55E),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                prayers.forEach { (type, millis) ->
                    val isNext = type == nextPrayer
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        color = if (isNext) Color(0xFF22C55E).copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = type.arName,
                                fontSize = 10.sp,
                                color = if (isNext) Color(0xFF22C55E) else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = DigitFormatter.format(fmt.format(Date(millis)).replace(" AM", "").replace(" PM", ""), digitType),
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
