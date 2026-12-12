package com.example.ui.screens

import android.os.Build
import android.widget.Toast
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import com.example.widget.PrayerAppWidgetProvider
import java.util.Locale
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.*
import com.example.data.services.CalculationMethod
import com.example.data.services.DigitFormatter
import com.example.data.services.JuristicMethod
import com.example.data.services.PlaceLocationResolver
import com.example.data.services.PrayerTimeCalculator
import com.example.data.services.WeatherInfo
import com.example.ui.components.AppColorCustomizerSection
import com.example.ui.components.FontSelectorBottomSheet
import com.example.ui.components.ReaderFontAndZoomToolbar
import com.example.ui.theme.AppColorPalette
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.PresetAppPalettes
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    selectedCity: CityLocation,
    calculationMethod: CalculationMethod,
    juristicMethod: JuristicMethod,
    prayerOffsets: Map<PrayerType, Int>,
    weatherInfo: WeatherInfo,
    isDarkMode: Boolean,
    fridayFirstAdhan: Boolean = false,
    fridaySecondAdhan: Boolean = true,
    fridaySoundOnly: Boolean = false,
    salawatIntervalMinutes: Int = 5,
    salawatSoundType: String = "raw_salawat_muhammad",
    prePrayerBigMessage: Boolean = true,
    prePrayerMinutesBefore: Int = 10,
    hijriType: String = "auto",
    hijriAdjustment: Int = 0,
    monthDisplayMode: String = "both",
    utcMode: String = "auto",
    manualUtcHours: Double = 3.0,
    currentBgTheme: String = "emerald_palace",
    sections: List<AppSectionModel> = emptyList(),
    wallpapers: List<WallpaperModel> = emptyList(),
    adhanAudios: List<AdhanAudioModel> = emptyList(),
    tawbahStories: List<TawbahStory> = emptyList(),
    prophetStories: List<ProphetStory> = emptyList(),
    islamicQAs: List<IslamicQA> = emptyList(),
    timeFormat: String = "12h",
    onUpdateTimeFormat: (String) -> Unit = {},
    digitType: String = "western",
    onUpdateDigitType: (String) -> Unit = {},
    ongoingNotification: Boolean = true,
    onToggleOngoingNotification: (Boolean) -> Unit = {},
    onSendCenterNotification: () -> Unit = {},
    onDetectLocationGps: () -> Unit = {},
    isGpsDetecting: Boolean = false,
    autoGpsLocation: Boolean = true,
    onToggleAutoGpsLocation: (Boolean) -> Unit = {},
    initialTab: Int = 0,
    onOpenCitySelector: () -> Unit = {},
    onSaveCityCoords: (Double, Double, String) -> Unit = { _, _, _ -> },
    onSelectCalculationMethod: (CalculationMethod) -> Unit = {},
    onSelectJuristicMethod: (JuristicMethod) -> Unit = {},
    onSetPrayerOffset: (PrayerType, Int) -> Unit = { _, _ -> },
    onRefreshWeather: () -> Unit = {},
    onToggleDarkMode: (Boolean) -> Unit = {},
    onUpdateFridaySettings: (Boolean, Boolean, Boolean) -> Unit = { _, _, _ -> },
    onUpdateSalawatInterval: (Int) -> Unit = {},
    onUpdateSalawatSoundType: (String) -> Unit = {},
    onUpdatePrePrayerSettings: (Boolean, Int) -> Unit = { _, _ -> },
    onUpdateHijriSettings: (String, Int, String) -> Unit = { _, _, _ -> },
    onUpdateUtcSettings: (String, Double) -> Unit = { _, _ -> },
    onSelectBgTheme: (String) -> Unit = {},
    onOpenCreatorStudio: () -> Unit = {},
    onOpenWidgetsStudio: () -> Unit = {},
    onToggleSection: (String, Boolean) -> Unit = { _, _ -> },
    onDeleteSection: (String) -> Unit = {},
    onAddSection: (String, String) -> Unit = { _, _ -> },
    onResetSections: () -> Unit = {},
    onAddWallpaper: (String, String, Long, String?) -> Unit = { _, _, _, _ -> },
    onDeleteWallpaper: (String) -> Unit = {},
    onResetWallpapers: () -> Unit = {},
    onAddSound: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    onDeleteSound: (String) -> Unit = {},
    onResetSounds: () -> Unit = {},
    onAddTawbahStory: (String, String, String, String, String) -> Unit = { _, _, _, _, _ -> },
    onDeleteTawbahStory: (String) -> Unit = {},
    onResetTawbahStories: () -> Unit = {},
    onAddProphetStory: (String, String, String, String, String, String) -> Unit = { _, _, _, _, _, _ -> },
    onDeleteProphetStory: (String) -> Unit = {},
    onResetProphetStories: () -> Unit = {},
    onAddQA: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    onDeleteQA: (String) -> Unit = {},
    onResetQAs: () -> Unit = {},
    onPlayTestAudio: (String, String) -> Unit = { _, _ -> },
    onOpenPrayerAdjustments: () -> Unit = {},
    onOpenAthkarDuas: (String) -> Unit = {},
    googleAccountEmail: String = "",
    isGoogleSignedIn: Boolean = true,
    onUpdateGoogleAccount: (String, Boolean) -> Unit = { _, _ -> },
    isDeveloperUnlocked: Boolean = false,
    onUnlockDeveloper: ((String, String) -> Boolean)? = null,
    onLockDeveloper: (() -> Unit)? = null,
    autoRegionCalcMethod: Boolean = true,
    onToggleAutoRegionCalcMethod: (Boolean) -> Unit = {},
    postPrayerDelayMinutes: Int = 5,
    onUpdatePostPrayerDelayMinutes: (Int) -> Unit = {},
    quickStartEnabled: Boolean = true,
    onUpdateQuickStartEnabled: (Boolean) -> Unit = {},
    onLogoutAccount: () -> Unit = {},
    onSavePlaceLocation: (CityLocation) -> Unit = {},
    activeColorPalette: AppColorPalette = PresetAppPalettes.defaultEmerald,
    savedColorPalettes: List<AppColorPalette> = emptyList(),
    onApplyColorPalette: (AppColorPalette) -> Unit = {},
    onSaveCustomColorPalette: (AppColorPalette, Boolean) -> Unit = { _, _ -> },
    onDeleteCustomColorPalette: (String) -> Unit = {},
    onResetColorPalettes: () -> Unit = {},
    weatherOnlineEnabled: Boolean = true,
    onToggleWeatherOnline: (Boolean) -> Unit = {},
    temperatureOffsetC: Int = 0,
    onUpdateTemperatureOffset: (Int) -> Unit = {},
    adhanNotificationMode: String = "normal",
    onUpdateAdhanNotificationMode: (String) -> Unit = {},
    onTestAdhanWindowMode: () -> Unit = {},
    quranFontSize: Int = 22,
    onUpdateQuranFontSize: (Int) -> Unit = {},
    readerFontId: String = ReaderFontsCatalog.DEFAULT_FONT_ID,
    onSelectReaderFontId: (String) -> Unit = {},
    onUpdateSound: (String, String, String, String, String) -> Unit = { _, _, _, _, _ -> },
    onStopTestAudio: () -> Unit = {},
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (onBack != null) {
        androidx.activity.compose.BackHandler(onBack = onBack)
    }

    val context = LocalContext.current
    var selectedTopTab by remember(initialTab) {
        mutableStateOf(if (initialTab == 3) 0 else initialTab.coerceIn(0, 2))
    }
    var showFullColorCustomizer by remember(initialTab) { mutableStateOf(initialTab == 3) }
    val lazyListState = rememberLazyListState()

    LaunchedEffect(initialTab) {
        if (initialTab == 3) {
            showFullColorCustomizer = true
            lazyListState.animateScrollToItem(4)
        }
    }

    // Dialog states for Google Account
    var showGoogleAccountDialog by remember { mutableStateOf(false) }

    val topTabs = listOf(
        "العامة والطقس والموقع",
        "الحساب والتقويم",
        "قسم تعديل الويدجات"
    )

    // Dialog States
    var showManualLocationDialog by remember { mutableStateOf(false) }
    var showAddStoryDialog by remember { mutableStateOf(false) }
    var showAddProphetDialog by remember { mutableStateOf(false) }
    var showAddQADialog by remember { mutableStateOf(false) }
    var showFontSheet by remember { mutableStateOf(false) }
    var localFontSize by remember(quranFontSize) { mutableIntStateOf(quranFontSize) }
    var localFontId by remember(readerFontId) { mutableStateOf(readerFontId) }
    val readerFontFamily = remember(localFontId) { ReaderFontsCatalog.resolveFontFamily(localFontId) }
    var editingSalawatSound by remember { mutableStateOf<AdhanAudioModel?>(null) }
    var editSalawatName by remember { mutableStateOf("") }
    var editSalawatDesc by remember { mutableStateOf("") }

    // Search & story subtabs
    var storySearchQuery by remember { mutableStateOf("") }
    var storySubTab by remember { mutableStateOf(0) } // 0: التوبة, 1: الأنبياء, 2: الأسئلة

    LazyColumn(
        state = lazyListState,
        modifier = modifier
            .testTag("settings_screen")
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { onBack?.invoke() },
                    modifier = Modifier
                        .testTag("settings_back_button")
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "الرجوع",
                        tint = GoldAccent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "الإعدادات الشاملة • ديني",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "تم دمج كافة الإعدادات العامة والمتقدمة في واجهة موحدة واحدة وسهلة الوصول",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Top Categorized Tabs (ScrollableRow)
        item {
            ScrollableTabRow(
                selectedTabIndex = selectedTopTab,
                edgePadding = 0.dp,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
            ) {
                topTabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTopTab == index,
                        onClick = { selectedTopTab = index },
                        text = {
                            Text(
                                text = title,
                                fontSize = 12.sp,
                                fontWeight = if (selectedTopTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }
        }

        // ==========================================
        // TAB 0: العامة والطقس والموقع
        // ==========================================
        if (selectedTopTab == 0) {
            // Live Weather & Temperature Card with Online/Offline Toggle & Calibration
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("weather_settings_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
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
                                        contentDescription = null,
                                        tint = if (weatherInfo.isDay) GoldAccent else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "درجة الحرارة والطقس",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${selectedCity.nameAr}: ${String.format(java.util.Locale.US, "%.1f°م", weatherInfo.temperatureC)} (${weatherInfo.conditionAr})",
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            IconButton(
                                onClick = onRefreshWeather,
                                modifier = Modifier.testTag("weather_refresh_button")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = "تحديث الطقس", tint = GoldAccent)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "تشغيل درجة الحرارة بالإنترنت",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (weatherOnlineEnabled) "يتم جلب الطقس عبر الإنترنت مع تحديث ساعي محفوظ تلقائي" else "وضع أوفلاين متغير: حساب مناخي ديناميكي متجدد لحظة بلحظة بدون نت",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = weatherOnlineEnabled,
                                onCheckedChange = onToggleWeatherOnline,
                                modifier = Modifier.testTag("weather_online_switch")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "معايرة درجة الحرارة: ${if (temperatureOffsetC >= 0) "+$temperatureOffsetC" else "$temperatureOffsetC"}°م",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onUpdateTemperatureOffset((temperatureOffsetC - 1).coerceIn(-10, 10)) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("-1°", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { onUpdateTemperatureOffset((temperatureOffsetC + 1).coerceIn(-10, 10)) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("+1°", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "الرطوبة: ${weatherInfo.humidityPercent}% • الرياح: ${weatherInfo.windSpeedKmh} كم/س",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (weatherInfo.isOnline) "● مباشر بالإنترنت" else "● متجدد أوفلاين",
                                fontSize = 11.sp,
                                color = if (weatherInfo.isOnline) EmeraldLight else GoldAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "آخر تحديث: ${weatherInfo.lastUpdated}",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            // Offline Audio Downloads & All Reciters/Voices Manager
            item {
                val cacheManager = com.example.ui.components.LocalOfflineAudioCacheManager.current
                val urlResolver = com.example.ui.components.LocalResolveQariSurahUrl.current
                var showOfflineManager by remember { mutableStateOf(false) }
                if (cacheManager != null) {
                    val offlineState by cacheManager.state.collectAsState()
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_offline_audio_card"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, EmeraldLight.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "تلاوات القرآن والأصوات بدون نت",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "المحفوظ: ${offlineState.totalSurahFilesCount} سورة • ${offlineState.totalAyahFilesCount} مقطع آية • ${offlineState.downloadedAdhanIds.size} أذان",
                                    fontSize = 11.sp,
                                    color = EmeraldLight
                                )
                            }
                            FilledTonalButton(
                                onClick = { showOfflineManager = true },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Filled.DownloadForOffline, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("إدارة التحميل", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (showOfflineManager) {
                        com.example.ui.components.OfflineAudioManagerSheet(
                            cacheManager = cacheManager,
                            adhans = adhanAudios,
                            digitType = digitType,
                            urlProvider = urlResolver ?: { q, s ->
                                val base = q.serverUrl.trim().let { if (it.endsWith("/")) it else "$it/" }
                                "${base}${String.format(java.util.Locale.US, "%03d", s)}.mp3"
                            },
                            onDismiss = { showOfflineManager = false }
                        )
                    }
                }
            }

            // Quick App Interface Colors Card (Accessible directly from Tab 0 & Tab 3)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_app_colors_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                Icon(Icons.Filled.Palette, contentDescription = null, tint = GoldAccent)
                                Column {
                                    Text(
                                        text = "ألوان واجهة التطبيق",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "النمط النشط: ${activeColorPalette.nameAr}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            TextButton(onClick = { showFullColorCustomizer = !showFullColorCustomizer }) {
                                Text(
                                    text = if (showFullColorCustomizer) "إخفاء المتقدم" else "تخصيص متقدم",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        androidx.compose.foundation.lazy.LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(PresetAppPalettes.presets) { preset ->
                                val isSelected = activeColorPalette.id == preset.id
                                Surface(
                                    onClick = { onApplyColorPalette(preset) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(preset.surfaceHex),
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) Color(preset.accentHex) else Color(preset.primaryHex).copy(alpha = 0.45f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(Color(preset.primaryHex))
                                        )
                                        Text(
                                            text = preset.nameAr,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = Color(preset.textPrimaryHex)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (showFullColorCustomizer) {
                item {
                    AppColorCustomizerSection(
                        activePalette = activeColorPalette,
                        savedPalettes = savedColorPalettes,
                        onApplyPalette = onApplyColorPalette,
                        onSaveCustomPalette = onSaveCustomColorPalette,
                        onDeleteCustomPalette = onDeleteCustomColorPalette,
                        onResetPalettes = onResetColorPalettes
                    )
                }
            }

            // City & Location Card + Manual GPS button
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "المدينة والموقع الجغرافي", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${selectedCity.nameAr} - ${selectedCity.countryAr}",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "طريقة الحساب: ${calculationMethod.titleAr}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            OutlinedButton(
                                onClick = onOpenCitySelector,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("تغيير", fontSize = 12.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onDetectLocationGps,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.weight(1f)
                            ) {
                                if (isGpsDetecting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تحديد تلقائي (GPS)", fontSize = 12.sp)
                            }

                            Button(
                                onClick = { showManualLocationDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.EditLocation, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("كتابة مكان ودولة", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "تشغيل الموقع الجغرافي تلقائياً (GPS)",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (autoGpsLocation) "مفعّل: تحديث المواقيت والقبلة تلقائياً عبر GPS عند فتح التطبيق" else "متوقف: استخدام المدينة المحددة يدوياً",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = autoGpsLocation,
                                onCheckedChange = onToggleAutoGpsLocation
                            )
                        }
                    }
                }
            }

            // Dark Theme Switch
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "المظهر الليلي (الزمردي الداكن)", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(text = "مظهر مريح للعين بألوان إسلامية فخمة", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = isDarkMode,
                            onCheckedChange = onToggleDarkMode
                        )
                    }
                }
            }

            // Mushaf & Reading Font Customization Card (Image 1 Style Toolbar + Live Preview)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_mushaf_font_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "خط المصحف والقراءة",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "تغيير نوع الخط وتكبير أو تصغير حجم النص في المصحف والأقسام",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        ReaderFontAndZoomToolbar(
                            selectedFontId = localFontId,
                            fontSizeDelta = localFontSize - 22,
                            fontSizeBadgeText = DigitFormatter.format(localFontSize, digitType),
                            onOpenFontSheet = { showFontSheet = true },
                            onIncreaseFont = {
                                if (localFontSize < 40) {
                                    localFontSize += 2
                                    onUpdateQuranFontSize(localFontSize)
                                }
                            },
                            onDecreaseFont = {
                                if (localFontSize > 14) {
                                    localFontSize -= 2
                                    onUpdateQuranFontSize(localFontSize)
                                }
                            },
                            onOpenVoiceSheet = null
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۝ إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
                                fontFamily = readerFontFamily,
                                fontSize = localFontSize.sp,
                                lineHeight = (localFontSize * 1.7f).sp,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            // Time Format Card (12h vs 24h as requested by user)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_time_format_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Schedule, contentDescription = null, tint = GoldAccent)
                            Column {
                                Text(
                                    text = "نظام وتنسيق عرض الوقت",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "اختر التوقيت بنظام 12 ساعة أو 24 ساعة لجميع المواقيت والشاشة الرئيسية والويدجت",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val options = listOf(
                                "12h" to "12 ساعة (ص / م)",
                                "24h" to "24 ساعة (عسكري / مستمر)"
                            )
                            options.forEach { (mode, label) ->
                                val isSelected = timeFormat == mode
                                Surface(
                                    onClick = { onUpdateTimeFormat(mode) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    border = if (isSelected) BorderStroke(1.dp, GoldAccent) else null,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { onUpdateTimeFormat(mode) },
                                            colors = RadioButtonDefaults.colors(selectedColor = GoldAccent)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = label,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Digit Format Card (الأرقام العربية 1234 مقابل أرقام جوجل ١٢٣٤)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_digit_format_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Pin, contentDescription = null, tint = GoldAccent)
                            Column {
                                Text(
                                    text = "نوع وشكل الأرقام",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "اختر بين الأرقام العربية (1234) أو أرقام جوجل المشرقية (١٢٣٤) لجميع الساعات والمواقيت والويدجت",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val digitOptions = listOf(
                                "western" to "العربية (1234)",
                                "eastern" to "أرقام جوجل (١٢٣٤)"
                            )
                            digitOptions.forEach { (type, label) ->
                                val isSelected = digitType == type
                                Surface(
                                    onClick = { onUpdateDigitType(type) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    border = if (isSelected) BorderStroke(1.dp, GoldAccent) else null,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { onUpdateDigitType(type) },
                                            colors = RadioButtonDefaults.colors(selectedColor = GoldAccent)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = label,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Notification Center Ongoing Notification Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_ongoing_notification_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = GoldAccent)
                            Column {
                                Text(
                                    text = "إشعار الصلاة في مركز الإشعارات",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "إشعار مستمر في شريط الإشعارات والخلفية يعرض الصلاة القادمة والوقت المتبقي ودرجة الحرارة",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = ongoingNotification,
                            onCheckedChange = onToggleOngoingNotification
                        )
                    }

                    if (ongoingNotification) {
                        OutlinedButton(
                            onClick = onSendCenterNotification,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .padding(bottom = 12.dp)
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("إرسال وتحديث الإشعار في مركز الإشعارات 🔔", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Adhan Notification Window Mode Card (نافذة عادية أو شاشة كاملة تملأ الهاتف)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_adhan_window_mode_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.Fullscreen, contentDescription = null, tint = GoldAccent)
                            Column {
                                Text(
                                    text = "إعدادات نافذة إشعار الأذان",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "تحديد عرض تنبيه الأذان كإشعار عادي أو نافذة كاملة تملأ شاشة الهاتف",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "normal" to "نافذة عادية",
                                "fullscreen" to "شاشة كاملة تملأ الهاتف"
                            ).forEach { (modeKey, modeTitle) ->
                                val isSelected = adhanNotificationMode == modeKey
                                Surface(
                                    onClick = { onUpdateAdhanNotificationMode(modeKey) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    border = if (isSelected) BorderStroke(1.dp, GoldAccent) else null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_adhan_mode_$modeKey")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { onUpdateAdhanNotificationMode(modeKey) },
                                            colors = RadioButtonDefaults.colors(selectedColor = GoldAccent)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = modeTitle,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onTestAdhanWindowMode,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_test_adhan_window_button")
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تجربة نافذة إشعار الأذان الآن", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Salawat Reminder & Sound Editing Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_salawat_sound_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "تذكير الصلاة على النبي ﷺ وتعديل الصوت",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "اختر التكرار ونغمة التذكير أو عدّل اسم ووصف الصوت",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                IconButton(
                                    onClick = {
                                        val selectedAudio = adhanAudios.find { it.id == salawatSoundType }
                                        onPlayTestAudio(
                                            selectedAudio?.audioUrl ?: salawatSoundType,
                                            selectedAudio?.nameAr ?: "تذكير الصلاة على النبي ﷺ"
                                        )
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Filled.PlayCircle, contentDescription = "تشغيل الصوت", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(
                                    onClick = onStopTestAudio,
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Filled.StopCircle, contentDescription = "إيقاف الصوت", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                1 to "1 د",
                                5 to "5 د",
                                10 to "10 د",
                                15 to "15 د",
                                30 to "30 د",
                                60 to "ساعة"
                            ).forEach { (mins, label) ->
                                val isSelected = salawatIntervalMinutes == mins
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onUpdateSalawatInterval(mins) },
                                    label = { Text(DigitFormatter.format(label, digitType), fontSize = 11.sp) }
                                )
                            }
                        }

                        val builtInSalawat = listOf(
                            Triple("raw_salawat_muhammad", "صلِّ على محمد ﷺ", "تنبيه الصلاة على النبي محمد ﷺ بدون نت"),
                            Triple("raw_adhan_fajr_khashi", "أذان فجر خاشع", "نداء هادئ وخاشع للفجر والتنبيه بدون نت"),
                            Triple("raw_adhan_complete", "الأذان الكامل", "الأذان الكامل المسجل بدون إنترنت"),
                            Triple("vibrate_only", "اهتزاز لطيف", "تنبيه صامت باهتزاز لطيف دون صوت")
                        )
                        val builtInIds = setOf("raw_salawat_muhammad", "raw_adhan_fajr_khashi", "raw_adhan_complete")
                        val studioSalawat = remember(adhanAudios) {
                            adhanAudios.filter { (!it.isPreset || it.category == "salawat") && it.id !in builtInIds }
                                .distinctBy { it.id }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            builtInSalawat.forEach { (soundId, defaultName, defaultDesc) ->
                                val isSelected = salawatSoundType == soundId
                                val stored = adhanAudios.find { it.id == soundId }
                                val displayName = stored?.nameAr?.takeIf { it.isNotBlank() } ?: defaultName
                                Surface(
                                    onClick = {
                                        onUpdateSalawatSoundType(soundId)
                                        onPlayTestAudio(stored?.audioUrl ?: soundId, displayName)
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = if (isSelected) BorderStroke(1.dp, GoldAccent) else null,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (isSelected) {
                                                Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                            }
                                            Text(
                                                text = displayName,
                                                fontSize = 12.5.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        if (soundId != "vibrate_only") {
                                            IconButton(
                                                onClick = {
                                                    val target = stored ?: AdhanAudioModel(
                                                        id = soundId,
                                                        nameAr = displayName,
                                                        descriptionAr = defaultDesc,
                                                        audioUrl = "android.resource://com.example/raw/${soundId.removePrefix("raw_")}",
                                                        category = "salawat",
                                                        isPreset = true
                                                    )
                                                    editingSalawatSound = target
                                                    editSalawatName = target.nameAr
                                                    editSalawatDesc = target.descriptionAr
                                                },
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("settings_edit_salawat_$soundId")
                                            ) {
                                                Icon(Icons.Filled.Edit, contentDescription = "تعديل الصوت", tint = GoldAccent, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }

                            studioSalawat.forEach { customAudio ->
                                val isSelected = salawatSoundType == customAudio.id
                                Surface(
                                    onClick = {
                                        onUpdateSalawatSoundType(customAudio.id)
                                        onPlayTestAudio(customAudio.audioUrl, customAudio.nameAr)
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = if (isSelected) BorderStroke(1.dp, GoldAccent) else null,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = customAudio.nameAr,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = customAudio.descriptionAr.ifBlank { "صوت مضاف من قسم صانع التطبيق" },
                                                fontSize = 10.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                editingSalawatSound = customAudio
                                                editSalawatName = customAudio.nameAr
                                                editSalawatDesc = customAudio.descriptionAr
                                            },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("settings_edit_salawat_${customAudio.id}")
                                        ) {
                                            Icon(Icons.Filled.Edit, contentDescription = "تعديل الصوت", tint = GoldAccent, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onOpenPrayerAdjustments,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Tune, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("إعدادات التذكير والأذان المتقدمة", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Google Account Registration / Sign-In Card (Requested!)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_google_account_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(GoldAccent.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.AccountCircle, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(24.dp))
                            }
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(text = "الحساب الشخصي المسجل", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Surface(shape = RoundedCornerShape(4.dp), color = EmeraldLight.copy(alpha = 0.2f)) {
                                        Text("الحساب", fontSize = 9.sp, color = EmeraldLight, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                    }
                                }
                                Text(
                                    text = if (isGoogleSignedIn) googleAccountEmail.ifBlank { "حساب شخصي مسجل" } else "غير مرتبط",
                                    fontSize = 12.sp,
                                    color = GoldAccent,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(text = if (isGoogleSignedIn) "مسجل ومفعّل لحفظ إعداداتك الشخصية" else "غير متصل", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showGoogleAccountDialog = true },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("إدارة الحساب", fontSize = 11.sp)
                            }
                            TextButton(
                                onClick = onLogoutAccount,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.testTag("settings_logout_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Logout,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "تسجيل الخروج",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            // Creator Studio (Strictly visible ONLY when signed in with bnb40195@sat and ديني)
            if (isDeveloperUnlocked) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_creator_studio_card"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, GoldAccent)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = GoldAccent)
                                Column {
                                    Text(
                                        text = "قسم صانع التطبيق (مفعّل للمطور)",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldAccent
                                    )
                                    Text(
                                        text = "لوحة التحكم بالمحتوى والخلفيات والويدجات والأقسام",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Button(
                                    onClick = onOpenCreatorStudio,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("دخول الاستوديو", fontSize = 11.sp)
                                }
                                OutlinedButton(
                                    onClick = { onLockDeveloper?.invoke() },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Filled.Lock, contentDescription = "قفل", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }

        // ==========================================
        // TAB 1: الحساب والجمعة والتقويم
        // ==========================================
        if (selectedTopTab == 1) {
            // Calculation Method Selector (100% Offline Regional)
            item {
                val recommendedRegionalMethod = remember(selectedCity) {
                    PrayerTimeCalculator.detectMethodForLocation(selectedCity)
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_calc_method_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "طريقة حساب مواقيت الصلاة (حسب المناطق والدول)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "حساب فلكي أوفلاين 100% بدون نت حسب المنطقة الجغرافية",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "التحديد التلقائي حسب المنطقة (بدون نت)",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (autoRegionCalcMethod) {
                                            "مفعّل: ${recommendedRegionalMethod.regionAr} (${selectedCity.nameAr})"
                                        } else {
                                            "يدوي: اختر الطريقة المناسبة لمنطقتك من القائمة"
                                        },
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Switch(
                                    checked = autoRegionCalcMethod,
                                    onCheckedChange = onToggleAutoRegionCalcMethod,
                                    modifier = Modifier.testTag("auto_region_calc_switch")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        CalculationMethod.values().forEach { method ->
                            val isSelected = method == calculationMethod
                            val isRecommended = method == recommendedRegionalMethod
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectCalculationMethod(method) }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { onSelectCalculationMethod(method) },
                                    colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = method.titleAr,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (isRecommended) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = EmeraldLight.copy(alpha = 0.2f)
                                            ) {
                                                Text(
                                                    text = "موصى به لمنطقتك",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = EmeraldLight,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = method.regionAr,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Asr Juristic Method
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "المذهب الفقهي لحساب صلاة العصر", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(text = "الجمهور (ظل الشيء مثله) أو الحنفي (ظل الشيء مثليه)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))

                        JuristicMethod.values().forEach { juristic ->
                            val isSelected = juristic == juristicMethod
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectJuristicMethod(juristic) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { onSelectJuristicMethod(juristic) },
                                    colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = juristic.titleAr,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Hijri Calendar & UTC
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "التقويم الهجري وتوقيت غرينتش (UTC)", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(text = "نوع التقويم الهجري:", fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                            listOf("auto" to "حسب الدولة", "manual" to "تعديل يدوي").forEach { (type, label) ->
                                val isSelected = hijriType == type
                                Surface(
                                    onClick = { onUpdateHijriSettings(type, hijriAdjustment, monthDisplayMode) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "تعديل التاريخ الهجري (+/- 2 يوم لرؤية الهلال):", fontSize = 12.sp)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            listOf(-2, -1, 0, 1, 2).forEach { adj ->
                                val isSelected = hijriAdjustment == adj
                                Surface(
                                    onClick = { onUpdateHijriSettings(hijriType, adj, monthDisplayMode) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = if (adj > 0) "+$adj يوم" else if (adj == 0) "الرسمي" else "$adj يوم",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "عرض أسماء الأشهر:", fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                            listOf("hijri" to "هجري فقط", "gregorian" to "ميلادي فقط", "both" to "كلاهما معاً").forEach { (mode, label) ->
                                val isSelected = monthDisplayMode == mode
                                Surface(
                                    onClick = { onUpdateHijriSettings(hijriType, hijriAdjustment, mode) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "حساب فارق توقيت غرينتش (UTC) والتوقيت الصيفي:", fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                            listOf("auto" to "تلقائي من نظام الهاتف", "manual" to "تحديد يدوي").forEach { (mode, label) ->
                                val isSelected = utcMode == mode
                                Surface(
                                    onClick = { onUpdateUtcSettings(mode, manualUtcHours) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ==========================================
        // TAB 2: قسم تعديل الويدجات (Widget Customization & Unlimited Widgets)
        // ==========================================
        if (selectedTopTab == 2) {
            // Header card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("widget_editor_header_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.Widgets, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(24.dp))
                            Column {
                                Text(
                                    text = "قسم الويدجت الـ 5 المخصصة",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "اختر وثبّت من بين 5 ويدجت مستقلة للشاشة الرئيسية مع حرية الإضافة والحذف الكامل لأي عنصر",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = onOpenWidgetsStudio,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Visibility, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("فتح استوديو الويدجت الـ 5 المخصصة", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Global Widget Appearance Customization
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "تعديل مظهر وثيمات الويدجات:", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))

                        val widgetThemes = listOf(
                            "forest" to "غابة خضراء",
                            "amoled" to "أسود AMOLED",
                            "emerald" to "زمردي إسلامي"
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            widgetThemes.forEach { (tKey, tLabel) ->
                                OutlinedButton(
                                    onClick = {
                                        val p = context.getSharedPreferences("deeni_prefs", android.content.Context.MODE_PRIVATE)
                                        p.edit().putString("widget_theme", tKey).apply()
                                        PrayerAppWidgetProvider.updateAllWidgets(context)
                                        Toast.makeText(context, "تم حفظ ثيم الويدجت: $tLabel", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(tLabel, fontSize = 10.sp, maxLines = 1)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                PrayerAppWidgetProvider.updateAllWidgets(context)
                                Toast.makeText(context, "تم تحديث كافة الويدجات على الهاتف بالحرارة والمواقيت العادية", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("حفظ وتحديث كافة الويدجات على الهاتف الآن", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // ==========================================
    // ALL DIALOGS (Preserved & Integrated)
    // ==========================================

    // 4. Add Tawbah Story Dialog
    if (showAddStoryDialog) {
        var storyTitle by remember { mutableStateOf("") }
        var storyPerson by remember { mutableStateOf("") }
        var storyDetails by remember { mutableStateOf("") }
        var storyLesson by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddStoryDialog = false },
            title = { Text("إضافة قصة توبة جديدة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = storyTitle,
                        onValueChange = { storyTitle = it },
                        label = { Text("عنوان القصة") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = storyPerson,
                        onValueChange = { storyPerson = it },
                        label = { Text("اسم صاحب القصة أو التائب") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = storyDetails,
                        onValueChange = { storyDetails = it },
                        label = { Text("تفاصيل القصة والحدث") },
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = storyLesson,
                        onValueChange = { storyLesson = it },
                        label = { Text("العبرة والدرس المستفاد") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (storyTitle.isNotBlank() && storyDetails.isNotBlank()) {
                            onAddTawbahStory(storyTitle, storyPerson, storyDetails, "سير أعلام النبلاء والتوابين", storyLesson)
                            showAddStoryDialog = false
                            Toast.makeText(context, "تمت إضافة قصة التوبة بنجاح", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("إضافة")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddStoryDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // 5. Add Prophet Story Dialog
    if (showAddProphetDialog) {
        var prophetName by remember { mutableStateOf("") }
        var prophetTitle by remember { mutableStateOf("") }
        var prophetVerses by remember { mutableStateOf("") }
        var prophetMiracles by remember { mutableStateOf("") }
        var prophetLessons by remember { mutableStateOf("") }
        var prophetStoryText by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddProphetDialog = false },
            title = { Text("إضافة قصة نبي أو رسول") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = prophetName,
                        onValueChange = { prophetName = it },
                        label = { Text("اسم النبي (عليه السلام)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = prophetTitle,
                        onValueChange = { prophetTitle = it },
                        label = { Text("اللقب أو الصفة") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = prophetStoryText,
                        onValueChange = { prophetStoryText = it },
                        label = { Text("السرد الكامل والتفصيلي للقصة") },
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = prophetMiracles,
                        onValueChange = { prophetMiracles = it },
                        label = { Text("المعجزات والآيات") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (prophetName.isNotBlank() && prophetStoryText.isNotBlank()) {
                            onAddProphetStory(prophetName, prophetTitle, prophetVerses, prophetMiracles, prophetLessons, prophetStoryText)
                            showAddProphetDialog = false
                            Toast.makeText(context, "تمت إضافة قصة النبي بنجاح", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("إضافة")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddProphetDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // 6. Add QA Dialog
    if (showAddQADialog) {
        var qaQuestion by remember { mutableStateOf("") }
        var qaAnswer by remember { mutableStateOf("") }
        var qaCategory by remember { mutableStateOf("فقه وعقيدة") }
        var qaEvidence by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddQADialog = false },
            title = { Text("إضافة سؤال وجواب إسلامي") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = qaQuestion,
                        onValueChange = { qaQuestion = it },
                        label = { Text("نص السؤال") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = qaAnswer,
                        onValueChange = { qaAnswer = it },
                        label = { Text("الإجابة الشرعية الوافية") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = qaEvidence,
                        onValueChange = { qaEvidence = it },
                        label = { Text("الدليل من القرآن أو السنة") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (qaQuestion.isNotBlank() && qaAnswer.isNotBlank()) {
                            onAddQA(qaQuestion, qaAnswer, qaCategory, qaEvidence)
                            showAddQADialog = false
                            Toast.makeText(context, "تمت إضافة السؤال والجواب بنجاح", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("إضافة")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddQADialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // 7. Place & Country Manual Entry Dialog (No raw coordinates shown)
    if (showManualLocationDialog) {
        var placeText by remember { mutableStateOf(selectedCity.nameAr) }
        var countryText by remember { mutableStateOf(selectedCity.countryAr) }
        var isResolving by remember { mutableStateOf(false) }
        val coroutineScope = rememberCoroutineScope()
        val suggestions = remember(placeText, countryText) {
            PlaceLocationResolver.searchSuggestions("$placeText $countryText".trim()).take(5)
        }
        val previewResolution = remember(placeText, countryText, selectedCity) {
            PlaceLocationResolver.resolveOffline(placeText, countryText, selectedCity)
        }

        AlertDialog(
            onDismissRequest = { if (!isResolving) showManualLocationDialog = false },
            title = { Text("تحديد المكان والدولة", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "اكتب اسم مدينتك أو منطقتك والدولة، وسيقوم التطبيق بتحديد طريقة حساب المواقيت تلقائياً.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = placeText,
                        onValueChange = { placeText = it },
                        label = { Text("المدينة / المكان") },
                        placeholder = { Text("مثال: مكة، الجزائر، القاهرة، باريس...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = countryText,
                        onValueChange = { countryText = it },
                        label = { Text("الدولة") },
                        placeholder = { Text("مثال: السعودية، الجزائر، مصر...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "طريقة الحساب التلقائية: ${previewResolution.second.titleAr}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = previewResolution.second.regionAr,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (suggestions.isNotEmpty() && placeText.isNotBlank()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            suggestions.take(3).forEach { sug ->
                                Surface(
                                    onClick = {
                                        placeText = sug.nameAr
                                        countryText = sug.countryAr
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "${sug.nameAr} - ${sug.countryAr}",
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isResolving && (placeText.isNotBlank() || countryText.isNotBlank()),
                    onClick = {
                        coroutineScope.launch {
                            isResolving = true
                            val (resolvedCity, resolvedMethod) = PlaceLocationResolver.resolve(
                                context = context,
                                placeQuery = placeText,
                                countryQuery = countryText,
                                fallbackCity = selectedCity
                            )
                            isResolving = false
                            onSavePlaceLocation(resolvedCity)
                            showManualLocationDialog = false
                            Toast.makeText(
                                context,
                                "تم تطبيق ${resolvedCity.nameAr} (${resolvedMethod.titleAr})",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                ) {
                    if (isResolving) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Text("تطبيق المكان")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isResolving,
                    onClick = { showManualLocationDialog = false }
                ) {
                    Text("إلغاء")
                }
            }
        )
    }

    // 8. Account Management Dialog
    if (showGoogleAccountDialog) {
        var emailInput by remember { mutableStateOf(googleAccountEmail) }

        AlertDialog(
            onDismissRequest = { showGoogleAccountDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Filled.AccountCircle,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "تعديل الحساب المسجل",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "يمكنك تعديل البريد الإلكتروني أو اسم المستخدم المرتبط بحسابك في تطبيق ديني.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("البريد الإلكتروني أو اسم المستخدم") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null, tint = GoldAccent) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("google_account_email_field")
                    )
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (emailInput.isNotBlank()) {
                                onUpdateGoogleAccount(emailInput.trim(), true)
                                showGoogleAccountDialog = false
                                Toast.makeText(context, "تم حفظ حساب Google بنجاح", Toast.LENGTH_SHORT).show()
                            }
                        }
                    ) {
                        Text("حفظ")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoogleAccountDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    if (showFontSheet) {
        FontSelectorBottomSheet(
            selectedFontId = localFontId,
            onSelectFont = { fontId ->
                localFontId = fontId
                onSelectReaderFontId(fontId)
            },
            onDismiss = { showFontSheet = false }
        )
    }

    editingSalawatSound?.let { targetSound ->
        AlertDialog(
            onDismissRequest = { editingSalawatSound = null },
            title = { Text("تعديل صوت تذكير الصلاة على النبي ﷺ", fontWeight = FontWeight.Bold, fontSize = 15.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editSalawatName,
                        onValueChange = { editSalawatName = it },
                        label = { Text("اسم الصوت") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editSalawatDesc,
                        onValueChange = { editSalawatDesc = it },
                        label = { Text("وصف مختصر") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { onPlayTestAudio(targetSound.audioUrl, editSalawatName.ifBlank { targetSound.nameAr }) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تجربة", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = onStopTestAudio,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("إيقاف", fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (!targetSound.isPreset) {
                        TextButton(
                            onClick = {
                                if (salawatSoundType == targetSound.id) {
                                    onUpdateSalawatSoundType("raw_salawat_muhammad")
                                }
                                onDeleteSound(targetSound.id)
                                editingSalawatSound = null
                            }
                        ) {
                            Text("حذف", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = {
                            onUpdateSound(
                                targetSound.id,
                                editSalawatName.ifBlank { targetSound.nameAr },
                                editSalawatDesc.ifBlank { targetSound.descriptionAr },
                                targetSound.audioUrl,
                                targetSound.category
                            )
                            editingSalawatSound = null
                        }
                    ) {
                        Text("حفظ التعديل")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { editingSalawatSound = null }) {
                    Text("إلغاء")
                }
            }
        )
    }
}
