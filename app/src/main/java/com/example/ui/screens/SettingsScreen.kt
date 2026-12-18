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
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.models.*
import com.example.data.services.CalculationMethod
import com.example.data.services.DigitFormatter
import com.example.data.services.JuristicMethod
import com.example.data.services.PlaceLocationResolver
import com.example.data.services.PrayerTimeCalculator
import com.example.data.services.WeatherInfo
import com.example.ui.components.AppColorCustomizerSection
import com.example.ui.components.FontSelectorBottomSheet
import com.example.ui.theme.AppColorPalette
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.PresetAppPalettes
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
    homeHeroBannerType: String = "kaaba",
    homeHeroCustomPath: String = "",
    onSelectHomeHeroBannerType: (String) -> Unit = {},
    onSetHomeHeroCustomPath: (String) -> Unit = {},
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
    var showAddStoryDialog by remember { mutableStateOf(false) }
    var showAddProphetDialog by remember { mutableStateOf(false) }
    var showAddQADialog by remember { mutableStateOf(false) }
    var showFontSheet by remember { mutableStateOf(false) }
    val settingsScope = rememberCoroutineScope()
    var isCopyingHeroPhoto by remember { mutableStateOf(false) }
    val heroFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            isCopyingHeroPhoto = true
            settingsScope.launch {
                val savedPath = withContext(Dispatchers.IO) {
                    try {
                        context.filesDir.listFiles { f -> f.name.startsWith("home_hero_custom_") }?.forEach { old ->
                            runCatching { old.delete() }
                        }
                        val dest = File(context.filesDir, "home_hero_custom_${System.currentTimeMillis()}.jpg")
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            dest.outputStream().use { output -> input.copyTo(output) }
                        }
                        if (dest.exists() && dest.length() > 0L) dest.absolutePath else null
                    } catch (_: Exception) {
                        null
                    }
                }
                isCopyingHeroPhoto = false
                if (savedPath != null) {
                    onSetHomeHeroCustomPath(savedPath)
                    Toast.makeText(context, "تم تعيين الصورة من مدير الملفات بنجاح", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "تعذر قراءة الصورة المختارة", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    var localFontId by remember(readerFontId) { mutableStateOf(readerFontId) }
    val readerFontFamily = remember(localFontId) { ReaderFontsCatalog.resolveFontFamily(localFontId) }
    var selectedWidgetPinSlot by remember { mutableIntStateOf(1) }
    var showPinInstructionsDialog by remember { mutableStateOf(false) }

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

            // Font-Family-ONLY Card (نوع الخط فقط — applies globally across ALL sections; NO A+/A- here)
            item {
                val activeFontOption = remember(localFontId) {
                    ReaderFontsCatalog.getFontOptionOrDefault(localFontId)
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_font_family_only_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.3f))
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
                            OutlinedButton(
                                onClick = { showFontSheet = true },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_open_font_sheet_btn")
                            ) {
                                Icon(Icons.Filled.TextFields, contentDescription = "تغيير نوع الخط", tint = GoldAccent, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("اختيار الخط", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                            }
                            Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f).padding(start = 10.dp)) {
                                Text(
                                    text = "نوع الخط في التطبيق",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "الخط النشط: ${activeFontOption.titleAr} (يُطبّق على جميع الأقسام)",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        androidx.compose.foundation.lazy.LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(ReaderFontsCatalog.presets, key = { it.id }) { option ->
                                val isSelected = localFontId == option.id
                                val optionFamily = remember(option.id) { ReaderFontsCatalog.resolveFontFamily(option.id) }
                                Surface(
                                    onClick = {
                                        localFontId = option.id
                                        onSelectReaderFontId(option.id)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                    else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) GoldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("settings_font_chip_${option.id}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = option.titleAr,
                                            fontFamily = optionFamily,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) GoldAccent else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۝ قُلْ هُوَ اللَّهُ أَحَدٌ",
                                fontFamily = readerFontFamily,
                                fontSize = 17.sp,
                                lineHeight = 28.sp,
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

            // Home Hero Banner Customization Card (الكعبة / المسجد النبوي / المسجد الأقصى / مدير الملفات)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_home_hero_banner_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "صورة واجهة الشاشة الرئيسية",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "اختر بين الحرم المكي أو المسجد النبوي الشريف أو المسجد الأقصى الشريف أو صورة من جهازك",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.End
                            )
                        }

                        val presets = listOf(
                            Triple("kaaba", "المسجد الحرام", R.drawable.img_kaaba_banner),
                            Triple("nabawi", "المسجد النبوي", R.drawable.img_nabawi_banner),
                            Triple("aqsa", "المسجد الأقصى", R.drawable.img_aqsa_banner)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            presets.forEach { (id, titleAr, drawableRes) ->
                                val isSelected = homeHeroBannerType == id
                                Card(
                                    onClick = { onSelectHomeHeroBannerType(id) },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) GoldAccent else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(104.dp)
                                        .testTag("settings_hero_preset_$id")
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        androidx.compose.foundation.Image(
                                            painter = painterResource(id = drawableRes),
                                            contentDescription = titleAr,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    androidx.compose.ui.graphics.Brush.verticalGradient(
                                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                                                    )
                                                )
                                        )
                                        if (isSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(6.dp)
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(GoldAccent),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Check,
                                                    contentDescription = "محدد",
                                                    tint = Color.Black,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = titleAr,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) GoldAccent else Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .fillMaxWidth()
                                                .padding(horizontal = 4.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        val customFile = remember(homeHeroCustomPath) {
                            homeHeroCustomPath.takeIf { it.isNotBlank() }?.let { File(it) }
                        }
                        if (customFile != null && customFile.exists()) {
                            val isCustomActive = homeHeroBannerType == "custom_file"
                            Card(
                                onClick = { onSelectHomeHeroBannerType("custom_file") },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    width = if (isCustomActive) 2.dp else 1.dp,
                                    color = if (isCustomActive) GoldAccent else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(74.dp)
                                    .testTag("settings_hero_custom_preview")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context).data(customFile).crossfade(true).build(),
                                        contentDescription = "صورتك المختارة من مدير الملفات",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .width(104.dp)
                                            .fillMaxHeight()
                                    )
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (isCustomActive) {
                                            Icon(Icons.Filled.CheckCircle, contentDescription = "نشط", tint = GoldAccent)
                                        } else {
                                            Spacer(modifier = Modifier.size(18.dp))
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "صورة مخصصة من الهاتف",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = if (isCustomActive) "مفعّلة الآن في الشاشة الرئيسية" else "اضغط للتفعيل",
                                                fontSize = 11.sp,
                                                color = if (isCustomActive) EmeraldLight else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        FilledTonalButton(
                            onClick = { heroFilePickerLauncher.launch(arrayOf("image/*")) },
                            enabled = !isCopyingHeroPhoto,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("settings_pick_hero_from_files_btn")
                        ) {
                            if (isCopyingHeroPhoto) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "اختيار صورة من مدير الملفات الهاتف",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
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

                        Text(
                            text = "اختر الويدجت لتشغيله وتثبيته مباشرة على شاشة الهاتف:",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            (1..5).forEach { slot ->
                                val isSlotSelected = selectedWidgetPinSlot == slot
                                FilterChip(
                                    selected = isSlotSelected,
                                    onClick = { selectedWidgetPinSlot = slot },
                                    label = {
                                        Text(
                                            text = DigitFormatter.format("$slot", digitType),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                PrayerAppWidgetProvider.updateAllWidgets(context)
                                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                    val appWidgetManager = context.getSystemService(android.appwidget.AppWidgetManager::class.java)
                                    val providerCls = PrayerAppWidgetProvider.providerClassForSlot(selectedWidgetPinSlot)
                                    val provider = android.content.ComponentName(context, providerCls)
                                    if (appWidgetManager != null && appWidgetManager.isRequestPinAppWidgetSupported) {
                                        val successIntent = android.content.Intent(context, providerCls).apply {
                                            action = PrayerAppWidgetProvider.ACTION_UPDATE_WIDGET
                                        }
                                        val successPending = android.app.PendingIntent.getBroadcast(
                                            context,
                                            1000 + selectedWidgetPinSlot,
                                            successIntent,
                                            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
                                        )
                                        val requested = appWidgetManager.requestPinAppWidget(provider, null, successPending)
                                        if (requested) {
                                            Toast.makeText(
                                                context,
                                                "أكد إضافة (ويدجت ديني $selectedWidgetPinSlot) في نافذة الشاشة الرئيسية",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        } else {
                                            showPinInstructionsDialog = true
                                        }
                                    } else {
                                        showPinInstructionsDialog = true
                                    }
                                } else {
                                    showPinInstructionsDialog = true
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("settings_pin_widget_button")
                        ) {
                            Icon(Icons.Filled.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تشغيل وتثبيت الويدجت على الواجهة الرئيسية", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = onOpenWidgetsStudio,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Filled.Visibility, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("فتح استوديو الويدجت ومعاينة الكل", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    com.example.widget.QuranAyahWidgetProvider.updateAllWidgets(context)
                                    com.example.ui.components.requestPinWidgetCompat(
                                        context = context,
                                        providerClass = com.example.widget.QuranAyahWidgetProvider::class.java,
                                        widgetLabelAr = "ويدجت آية قرآنية",
                                        callbackAction = com.example.widget.QuranAyahWidgetProvider.ACTION_UPDATE_AYAH_WIDGET,
                                        requestCode = 3201,
                                        onManualInstructions = { showPinInstructionsDialog = true }
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_pin_ayah_widget_button")
                            ) {
                                Text("تثبيت آية قرآنية", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    com.example.widget.QuranPlayerWidgetProvider.updateAllWidgets(context)
                                    com.example.ui.components.requestPinWidgetCompat(
                                        context = context,
                                        providerClass = com.example.widget.QuranPlayerWidgetProvider::class.java,
                                        widgetLabelAr = "ويدجت مشغل القرآن",
                                        callbackAction = com.example.widget.QuranPlayerWidgetProvider.ACTION_UPDATE_PLAYER_WIDGET,
                                        requestCode = 3202,
                                        onManualInstructions = { showPinInstructionsDialog = true }
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_pin_player_widget_button")
                            ) {
                                Text("تثبيت مشغل القرآن", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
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

    if (showPinInstructionsDialog) {
        AlertDialog(
            onDismissRequest = { showPinInstructionsDialog = false },
            title = { Text("تشغيل الويدجت على الشاشة الرئيسية", fontWeight = FontWeight.Bold, fontSize = 15.sp) },
            text = {
                Text(
                    text = "اضغط مطولاً على أي مساحة فارغة في الشاشة الرئيسية لهاتفك، ثم اختر (الأدوات المصغرة / Widgets)، وابحث عن «ديني» واختر (ويدجت ديني $selectedWidgetPinSlot) واسحبه للشاشة الرئيسية.",
                    fontSize = 12.5.sp,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                Button(onClick = { showPinInstructionsDialog = false }) {
                    Text("حسناً")
                }
            }
        )
    }
}
