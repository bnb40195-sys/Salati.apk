package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.models.CityLocation
import com.example.data.models.DayPrayerTimes
import com.example.data.models.HijriDate
import com.example.data.models.PrayerType
import com.example.data.services.PrayerTimeCalculator
import com.example.ui.components.AppTab
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.lazy.items
import com.example.data.models.AppSectionModel

import com.example.data.local.EditableAppTexts
import com.example.ui.components.IslamicPatternBackground
import com.example.data.models.WallpaperModel
import com.example.data.services.WeatherInfo

@Composable
fun HomeScreen(
    prayerTimes: DayPrayerTimes?,
    hijriDate: HijriDate,
    selectedCity: CityLocation,
    weatherInfo: WeatherInfo = WeatherInfo(),
    showWeatherOnHome: Boolean = true,
    weatherOnlineEnabled: Boolean = true,
    onToggleWeatherOnline: (Boolean) -> Unit = {},
    salawatAlertVisible: Boolean = false,
    prePrayerMessageVisible: Boolean = false,
    postPrayerReminderVisible: Boolean = false,
    postPrayerAthkarTime: String = "05:00",
    onDismissPostPrayerReminder: () -> Unit = {},
    onNavigateTab: (AppTab) -> Unit,
    onOpenCitySelector: () -> Unit,
    onPlayAdhan: () -> Unit,
    onOpenMonthlyCalendar: () -> Unit,
    onOpenOnThisDay: () -> Unit,
    onOpenSunnah: () -> Unit = {},
    onOpenAdvancedSettings: () -> Unit,
    onOpenWidgetsStudio: () -> Unit = {},
    onRefreshWeather: () -> Unit = {},
    onOpenPrayerAdjustments: () -> Unit = {},
    onOpenAthkarDuas: (String) -> Unit = {},
    onPlayPrePrayerVoice: () -> Unit = {},
    onPlaySalawatVoice: () -> Unit = {},
    onDismissSalawatAlert: () -> Unit = {},
    onOpenDrawer: () -> Unit = {},
    onOpenUnifiedProphetsTawbah: (Int) -> Unit = {},
    onOpenUnifiedInventionsBattles: (Int) -> Unit = {},
    onOpenUnifiedQuestions: (Int) -> Unit = {},
    onOpenCapitals: () -> Unit = {},
    onOpenUnifiedAdhanReminder: () -> Unit = {},
    onOpenUnifiedQuranSunnah: () -> Unit = {},
    onOpenCreatorStudio: () -> Unit = {},
    onOpenAlertsAndReminders: () -> Unit = {},
    onOpenDailyInspiration: () -> Unit = {},
    onOpenHajjUmrah: () -> Unit = {},
    onOpenWorldPrayerTimes: () -> Unit = {},
    onOpenPillarsAndPrayers: (Int) -> Unit = {},
    timeFormat: String = "12h",
    digitType: String = "western",
    onDetectLocationGps: () -> Unit = {},
    isGpsDetecting: Boolean = false,
    sections: List<AppSectionModel> = emptyList(),
    currentWallpaper: WallpaperModel? = null,
    editableAppTexts: EditableAppTexts = EditableAppTexts(),
    salawatCustomText: String = "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى نَبِيِّنَا مُحَمَّدٍ",
    isAdhanReminderPlaying: Boolean = false,
    isAthkarAlertPlaying: Boolean = false,
    onStopAdhanReminder: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedCustomSection by remember { mutableStateOf<AppSectionModel?>(null) }

    // Current time ticking state
    var currentTimeMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentTimeMillis = System.currentTimeMillis()
            delay(1000)
        }
    }

    // Determine next prayer and time remaining
    val prayerList = remember(prayerTimes) {
        if (prayerTimes == null) emptyList()
        else listOf(
            PrayerType.FAJR to prayerTimes.fajr,
            PrayerType.SUNRISE to prayerTimes.sunrise,
            PrayerType.DHUHR to prayerTimes.dhuhr,
            PrayerType.ASR to prayerTimes.asr,
            PrayerType.MAGHRIB to prayerTimes.maghrib,
            PrayerType.ISHA to prayerTimes.isha
        )
    }

    val (nextPrayer, nextPrayerMillis) = remember(prayerList, currentTimeMillis) {
        val next = prayerList.firstOrNull { it.second > currentTimeMillis }
        if (next != null) {
            next
        } else {
            // Next is tomorrow's Fajr (add 24h approximation)
            val tomorrowFajr = (prayerList.firstOrNull()?.second ?: currentTimeMillis) + 86400000L
            PrayerType.FAJR to tomorrowFajr
        }
    }

    val remainingSeconds = ((nextPrayerMillis - currentTimeMillis) / 1000).coerceAtLeast(0)
    val remHours = remainingSeconds / 3600
    val remMinutes = (remainingSeconds % 3600) / 60
    val remSecs = remainingSeconds % 60
    val rawCountdown = String.format(Locale.US, "%02d:%02d:%02d", remHours, remMinutes, remSecs)
    val formattedCountdown = com.example.data.services.DigitFormatter.format(rawCountdown, digitType)

    val timeFormatter = remember(timeFormat) {
        if (timeFormat == "24h") SimpleDateFormat("HH:mm", Locale.getDefault())
        else SimpleDateFormat("hh:mm a", Locale("ar"))
    }
    val dateFormatter = remember { SimpleDateFormat("EEEE, d MMMM yyyy", Locale("ar")) }
    val gregorianDateStr = remember(currentTimeMillis, digitType) {
        com.example.data.services.DigitFormatter.format(dateFormatter.format(Date(currentTimeMillis)), digitType)
    }
    val formattedHijriDate = remember(hijriDate, digitType) {
        com.example.data.services.DigitFormatter.format(hijriDate.formattedAr, digitType)
    }

    IslamicPatternBackground(
        modifier = modifier.fillMaxSize(),
        wallpaper = currentWallpaper
    ) {
        LazyColumn(
            modifier = Modifier
                .testTag("home_screen")
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
        // Hero Holy Kaaba Banner Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
            ) {
                // Background Holy Kaaba Artwork
                Image(
                    painter = painterResource(id = R.drawable.img_kaaba_banner),
                    contentDescription = "الكعبة المشرفة",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Dark gradient overlay for perfect readability
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.background.copy(alpha = 0.6f),
                                    MaterialTheme.colorScheme.background
                                )
                            )
                        )
                )

                // Header Top Details
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top row: City picker button & GPS button & Drawer
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Surface(
                                onClick = onOpenCitySelector,
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                tonalElevation = 4.dp,
                                modifier = Modifier
                                    .widthIn(max = 200.dp)
                                    .testTag("city_selector_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = "الموقع",
                                        tint = GoldAccent,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (isGpsDetecting && selectedCity.nameEn != "Current Location") {
                                            "جاري تحديد الموقع..."
                                        } else {
                                            selectedCity.nameAr
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.KeyboardArrowDown,
                                        contentDescription = "تحديد المدينة",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }

                            // GPS Auto Detect Button
                            Surface(
                                onClick = onDetectLocationGps,
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                                tonalElevation = 4.dp,
                                modifier = Modifier.testTag("gps_header_detect_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (isGpsDetecting) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(14.dp),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.MyLocation,
                                            contentDescription = "GPS",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = "GPS",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }

                        // App Title Badge & Drawer Menu Button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                onClick = onOpenDrawer,
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
                                modifier = Modifier.testTag("app_title_drawer_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = GoldAccent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = editableAppTexts.appNameTitle,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            IconButton(
                                onClick = onOpenDrawer,
                                modifier = Modifier
                                    .testTag("open_navigation_drawer_button")
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Menu,
                                    contentDescription = "فتح قائمة الأقسام",
                                    tint = GoldAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Bottom of hero: Dates & greeting
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = formattedHijriDate,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccentLight
                        )
                        Text(
                            text = gregorianDateStr,
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        if (editableAppTexts.homeGreetingText.isNotBlank()) {
                            Text(
                                text = editableAppTexts.homeGreetingText,
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Next Prayer Countdown Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("next_prayer_countdown_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AccessTime,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = editableAppTexts.homeNextPrayerLabel,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = nextPrayer.arName,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // Play Azan audio button
                        Button(
                            onClick = onPlayAdhan,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("quick_play_adhan_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VolumeUp,
                                contentDescription = "Play Adhan",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "الأذان",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Countdown numbers display
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.7f))
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "متبقي:",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = formattedCountdown,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = GoldAccent,
                            letterSpacing = 2.sp
                        )
                    }
                }
            }
        }

        if (isAdhanReminderPlaying || isAthkarAlertPlaying) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("home_adhan_reminder_playing_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                    ),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsActive,
                                contentDescription = "تنبيه صوتي نشط",
                                tint = MaterialTheme.colorScheme.error
                            )
                            Column {
                                Text(
                                    text = if (isAthkarAlertPlaying && !isAdhanReminderPlaying) "إشعار الأذكار الصوتي يعمل الآن"
                                    else "تذكير الأذان يعمل الآن",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "اضغط إيقاف لإنهاء الصوت فوراً",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Button(
                            onClick = onStopAdhanReminder,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("home_stop_adhan_reminder_button")
                        ) {
                            Icon(Icons.Filled.Stop, contentDescription = "إيقاف", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("إيقاف", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Temperature & Weather Card (Online/Offline support)
        val showWeatherSection = sections.find { it.id == "weather" }?.isEnabled ?: true
        if (showWeatherSection && showWeatherOnHome) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("home_weather_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(if (weatherInfo.isDay) GoldAccent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (weatherInfo.isDay) Icons.Filled.WbSunny else Icons.Filled.NightsStay,
                                        contentDescription = "Weather",
                                        tint = if (weatherInfo.isDay) GoldAccent else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }

                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                             text = com.example.data.services.DigitFormatter.format(
                                                 String.format(java.util.Locale.US, "%.1f°م", weatherInfo.temperatureC),
                                                 digitType
                                             ),
                                             fontSize = 24.sp,
                                             fontWeight = FontWeight.ExtraBold,
                                             color = MaterialTheme.colorScheme.onSurface
                                         )
                                         Surface(
                                             shape = RoundedCornerShape(6.dp),
                                             color = MaterialTheme.colorScheme.surfaceVariant
                                         ) {
                                             Text(
                                                 text = weatherInfo.conditionAr,
                                                 fontSize = 11.sp,
                                                 fontWeight = FontWeight.Bold,
                                                 color = MaterialTheme.colorScheme.primary,
                                                 modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                             )
                                         }
                                     }
                                     Row(
                                         verticalAlignment = Alignment.CenterVertically,
                                         horizontalArrangement = Arrangement.spacedBy(4.dp)
                                     ) {
                                         Text(
                                             text = com.example.data.services.DigitFormatter.format(
                                                 "${selectedCity.nameAr} • رطوبة ${weatherInfo.humidityPercent}% • رياح ${weatherInfo.windSpeedKmh} كم/س",
                                                 digitType
                                             ),
                                             fontSize = 10.5.sp,
                                             color = MaterialTheme.colorScheme.onSurfaceVariant
                                         )
                                     }
                                 }
                             }

                             Row(
                                 verticalAlignment = Alignment.CenterVertically,
                                 horizontalArrangement = Arrangement.spacedBy(4.dp)
                             ) {
                                 IconButton(
                                     onClick = onRefreshWeather,
                                     modifier = Modifier.size(34.dp)
                                 ) {
                                     Icon(
                                         imageVector = Icons.Filled.Refresh,
                                         contentDescription = "تحديث درجة الحرارة",
                                         tint = GoldAccent,
                                         modifier = Modifier.size(18.dp)
                                     )
                                 }

                                 Surface(
                                     shape = RoundedCornerShape(10.dp),
                                     color = GoldAccent.copy(alpha = 0.15f),
                                     border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f))
                                 ) {
                                     Row(
                                         modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                         verticalAlignment = Alignment.CenterVertically,
                                         horizontalArrangement = Arrangement.spacedBy(4.dp)
                                     ) {
                                         Icon(Icons.Filled.Thermostat, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(14.dp))
                                         Text(
                                             text = "درجة الحرارة",
                                             fontSize = 10.sp,
                                             fontWeight = FontWeight.Bold,
                                             color = GoldAccent
                                         )
                                     }
                                 }
                             }
                         }

                         Row(
                             modifier = Modifier.fillMaxWidth(),
                             horizontalArrangement = Arrangement.SpaceBetween,
                             verticalAlignment = Alignment.CenterVertically
                         ) {
                             Text(
                                 text = com.example.data.services.DigitFormatter.format(
                                     if (weatherInfo.isOnline) "🌐 مباشر عبر الإنترنت (${weatherInfo.lastUpdated})" else "📡 ${weatherInfo.lastUpdated}",
                                     digitType
                                 ),
                                 fontSize = 10.5.sp,
                                 fontWeight = FontWeight.SemiBold,
                                 color = if (weatherInfo.isOnline) Color(0xFF10B981) else GoldAccent
                             )

                             Surface(
                                 onClick = { onToggleWeatherOnline(!weatherOnlineEnabled) },
                                 shape = RoundedCornerShape(10.dp),
                                 color = if (weatherOnlineEnabled) Color(0xFF10B981).copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                                 border = BorderStroke(1.dp, if (weatherOnlineEnabled) Color(0xFF10B981).copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                                 modifier = Modifier.testTag("home_weather_online_toggle")
                             ) {
                                 Text(
                                     text = if (weatherOnlineEnabled) "بالإنترنت: مفعّل" else "بدون نت",
                                     fontSize = 10.sp,
                                     fontWeight = FontWeight.Bold,
                                     color = if (weatherOnlineEnabled) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant,
                                     modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                 )
                             }
                         }
                    }
                }
            }
        }

        // Prayer Times List Cards
        val showMainPrayer = sections.find { it.id == "main_prayer" }?.isEnabled ?: true
        if (showMainPrayer) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = editableAppTexts.homePrayersTitle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = selectedCity.nameAr,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                prayerList.forEach { (type, timeMillis) ->
                    val isNext = type == nextPrayer
                    val rawFormatted = timeFormatter.format(Date(timeMillis))
                    val formatted = com.example.data.services.DigitFormatter.format(rawFormatted, digitType)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .testTag("prayer_card_${type.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isNext)
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            else MaterialTheme.colorScheme.surface
                        ),
                        border = if (isNext)
                            androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                        else null,
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isNext) 4.dp else 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isNext) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val icon = when (type) {
                                        PrayerType.FAJR -> Icons.Filled.WbTwilight
                                        PrayerType.SUNRISE -> Icons.Filled.WbSunny
                                        PrayerType.DHUHR -> Icons.Filled.LightMode
                                        PrayerType.ASR -> Icons.Filled.WbCloudy
                                        PrayerType.MAGHRIB -> Icons.Filled.NightsStay
                                        PrayerType.ISHA -> Icons.Filled.Bedtime
                                    }
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (isNext) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Text(
                                    text = type.arName,
                                    fontSize = 15.sp,
                                    fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (isNext) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primary
                                    ) {
                                        Text(
                                            text = "القادمة",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = formatted,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isNext) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }




        // Periodic Salawat on Prophet Alert Banner
        if (salawatAlertVisible) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(onClick = onPlaySalawatVoice) {
                                Icon(Icons.Filled.VolumeUp, contentDescription = "Play Salawat Voice", tint = GoldAccent)
                            }
                            Column {
                                Text(
                                    text = "تذكير: الصلاة على النبي ﷺ",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = salawatCustomText,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        IconButton(onClick = onDismissSalawatAlert) {
                            Icon(Icons.Filled.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        }
    }

    if (selectedCustomSection != null) {
        val customSec = selectedCustomSection!!
        AlertDialog(
            onDismissRequest = { selectedCustomSection = null },
            title = { Text(customSec.titleAr, fontWeight = FontWeight.Bold) },
            text = { Text(customSec.subtitleAr.ifBlank { "قسم مخصص من صانع التطبيق" }) },
            confirmButton = {
                TextButton(onClick = { selectedCustomSection = null }) {
                    Text("إغلاق")
                }
            }
        )
    }
}

@Composable
private fun HomeFeatureShortcutTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 9.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
