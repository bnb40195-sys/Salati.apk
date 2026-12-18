package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.local.*
import com.example.data.models.ReaderFontsCatalog
import com.example.data.models.toMajorSignReaderItems
import com.example.data.models.toMinorSignReaderItems
import com.example.data.services.BackgroundReaderController
import com.example.data.services.BackgroundReaderUiState
import com.example.data.services.DigitFormatter
import com.example.ui.components.*
import com.example.ui.theme.GoldAccent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val CelestialIndigoGlow = Color(0xFF4338CA)
private val CelestialIndigoBright = Color(0xFF818CF8)
private val WarmAmberHighlight = Color(0xFFFBBF24)
private val DeepIndigoCardBg = Color(0xFF10132A)
private val AmethystSpaceCardBg = Color(0xFF16132E)

@Composable
fun SignsOfHourScreen(
    digitType: String = "western",
    onSpeakText: (String) -> Unit = {},
    onStopSpeaking: () -> Unit = {},
    onOpenDrawer: () -> Unit = {},
    onBack: () -> Unit = {},
    appPreferences: AppPreferences? = null,
    readerController: BackgroundReaderController? = null,
    embeddedInIslamicInfo: Boolean = false,
    externalSearchQuery: String? = null,
    yawmAlWaeed: YawmAlWaeedInfo = SignsOfHourDataset.yawmAlWaeed,
    minorSigns: List<MinorSignEntry> = SignsOfHourDataset.minorSigns,
    majorSigns: List<MajorSignEntry> = SignsOfHourDataset.majorSigns,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0=الكل, 1=يوم الوعيد, 2=العلامات الكبرى, 3=العلامات الصغرى
    var internalSearchQuery by remember { mutableStateOf("") }
    val searchQuery = externalSearchQuery ?: internalSearchQuery
    var selectedMajor by remember { mutableStateOf<MajorSignEntry?>(null) }
    var selectedMinor by remember { mutableStateOf<MinorSignEntry?>(null) }
    var showWaeedReader by remember { mutableStateOf(false) }
    var pausedMotionIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var videoModeIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var pendingPickerSignId by remember { mutableStateOf<String?>(null) }
    var copyingSignId by remember { mutableStateOf<String?>(null) }
    var localCustomMedia by remember { mutableStateOf<Map<String, CustomSignMedia>>(emptyMap()) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefCustomMedia by (appPreferences?.customSignsMedia ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow<Map<String, CustomSignMedia>>(emptyMap())
    }).collectAsStateWithLifecycle()
    val customSignsMedia = if (appPreferences != null) prefCustomMedia else localCustomMedia

    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        val signId = pendingPickerSignId
        pendingPickerSignId = null
        if (uri != null && signId != null) {
            copyingSignId = signId
            scope.launch {
                val mime = context.contentResolver.getType(uri).orEmpty().lowercase()
                val isVideo = mime.startsWith("video/")
                val savedPath = copySignMediaFromUri(context, uri, signId, isVideo)
                copyingSignId = null
                if (savedPath != null) {
                    if (appPreferences != null) {
                        appPreferences.setCustomSignMedia(signId, savedPath, isVideo)
                    } else {
                        localCustomMedia = localCustomMedia + (signId to CustomSignMedia(savedPath, isVideo))
                    }
                    pausedMotionIds = pausedMotionIds - signId
                }
            }
        }
    }

    val onPickSignMedia: (String) -> Unit = { signId ->
        pendingPickerSignId = signId
        mediaPickerLauncher.launch(arrayOf("image/*", "video/*"))
    }
    val onResetSignMedia: (String) -> Unit = { signId ->
        if (appPreferences != null) {
            appPreferences.clearCustomSignMedia(signId)
        } else {
            localCustomMedia = localCustomMedia - signId
        }
    }

    var localFontDelta by remember { mutableIntStateOf(0) }
    val selectedFontId by (appPreferences?.readerFontFamily ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(ReaderFontsCatalog.DEFAULT_FONT_ID)
    }).collectAsStateWithLifecycle()
    val prefFontSizeDelta by (appPreferences?.readerFontSizeDelta ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(0)
    }).collectAsStateWithLifecycle()
    val fontSizeDelta = if (appPreferences != null) prefFontSizeDelta else localFontDelta
    val readerFontFamily = remember(selectedFontId) { ReaderFontsCatalog.resolveFontFamily(selectedFontId) }
    val playbackState by (readerController?.state ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(BackgroundReaderUiState())
    }).collectAsStateWithLifecycle()

    val increaseFont: () -> Unit = {
        if (appPreferences != null) appPreferences.setReaderFontSizeDelta(fontSizeDelta + 2)
        else localFontDelta = (localFontDelta + 2).coerceIn(-4, 12)
    }
    val decreaseFont: () -> Unit = {
        if (appPreferences != null) appPreferences.setReaderFontSizeDelta(fontSizeDelta - 2)
        else localFontDelta = (localFontDelta - 2).coerceIn(-4, 12)
    }

    val waeed = yawmAlWaeed
    val minorList = minorSigns
    val majorList = majorSigns

    val filteredMinor = remember(minorList, searchQuery) {
        if (searchQuery.isBlank()) minorList
        else minorList.filter {
            it.titleAr.contains(searchQuery, ignoreCase = true) ||
                it.summaryAr.contains(searchQuery, ignoreCase = true) ||
                it.hadithTextAr.contains(searchQuery, ignoreCase = true)
        }
    }
    val filteredMajor = remember(majorList, searchQuery) {
        if (searchQuery.isBlank()) majorList
        else majorList.filter {
            it.titleAr.contains(searchQuery, ignoreCase = true) ||
                it.badgeAr.contains(searchQuery, ignoreCase = true) ||
                it.summaryAr.contains(searchQuery, ignoreCase = true) ||
                it.hadithTextAr.contains(searchQuery, ignoreCase = true)
        }
    }

    BackHandler(enabled = !embeddedInIslamicInfo || selectedMajor != null || selectedMinor != null || showWaeedReader) {
        when {
            selectedMajor != null -> {
                onStopSpeaking()
                selectedMajor = null
            }
            selectedMinor != null -> {
                onStopSpeaking()
                selectedMinor = null
            }
            showWaeedReader -> {
                onStopSpeaking()
                showWaeedReader = false
            }
            else -> onBack()
        }
    }

    if (showWaeedReader) {
        val waeedBody = "${waeed.primaryAyahAr} ${waeed.surahRefAr}"
        val sections = listOf(
            ArticleDetailSection("شواهد من القرآن الكريم", waeed.additionalVersesAr, highlightAccent = true),
            ArticleDetailSection("الأحاديث النبوية الصحيحة في أشراط الساعة", waeed.hadithTextAr),
            ArticleDetailSection("التفسير والاستعداد الإيماني", waeed.tafsirAndPreparationAr)
        )
        val shareText = "${waeed.titleAr}\n$waeedBody\n\n${waeed.additionalVersesAr}\n\n${waeed.hadithTextAr}"
        FullScreenArticleModalReader(
            titleAr = waeed.titleAr,
            subtitleAr = "أشراط الساعة الكبرى والصغرى في القرآن والسنة",
            badgeAr = "تذكرة ووعيد",
            bodyAr = waeedBody,
            sections = sections,
            sharePayload = shareText,
            digitType = digitType,
            fontFamily = readerFontFamily,
            fontSizeDelta = fontSizeDelta,
            isPlaying = playbackState.isPlaying && playbackState.currentItem?.id == "yawm_waeed",
            onPlayPause = {
                onSpeakText("$waeedBody. ${waeed.tafsirAndPreparationAr}")
            },
            onIncreaseFont = increaseFont,
            onDecreaseFont = decreaseFont,
            onBack = { showWaeedReader = false },
            testTagPrefix = "waeed"
        )
        return
    }

    if (selectedMajor != null) {
        val current = selectedMajor!!
        val activeList = filteredMajor.ifEmpty { majorList }
        val idx = activeList.indexOfFirst { it.id == current.id }.coerceAtLeast(0)
        val queue = remember(activeList) { activeList.toMajorSignReaderItems() }
        val isPlayingThis = playbackState.isPlaying && playbackState.currentItem?.id == "major_sign_${current.id}"

        FullScreenArticleModalReader(
            titleAr = current.titleAr,
            subtitleAr = "${current.badgeAr} • ${current.hadithSourceAr}",
            badgeAr = current.badgeAr,
            bodyAr = current.summaryAr,
            sections = listOf(
                ArticleDetailSection("الأحاديث النبوية الصحيحة", current.hadithTextAr, highlightAccent = true),
                ArticleDetailSection("التفصيل والبيان الشرعي", current.explanationAr),
                ArticleDetailSection("الشاهد من القرآن الكريم", current.quranEvidenceAr, highlightAccent = true),
                ArticleDetailSection("الوقاية والثبات والعمل الصالح", current.protectionAndLessonsAr)
            ),
            sharePayload = queue.getOrNull(idx)?.sharePayload ?: current.summaryAr,
            digitType = digitType,
            fontFamily = readerFontFamily,
            fontSizeDelta = fontSizeDelta,
            isPlaying = isPlayingThis,
            onPlayPause = {
                if (readerController != null && queue.isNotEmpty()) {
                    if (isPlayingThis) readerController.pause()
                    else readerController.openQueue(queue, idx, autoPlay = true)
                } else {
                    onSpeakText("${current.titleAr}. ${current.summaryAr}. ${current.hadithTextAr}")
                }
            },
            onIncreaseFont = increaseFont,
            onDecreaseFont = decreaseFont,
            onPrevious = if (idx > 0) ({ selectedMajor = activeList[idx - 1] }) else null,
            onNext = if (idx < activeList.lastIndex) ({ selectedMajor = activeList[idx + 1] }) else null,
            previousLabel = "العلامة السابقة",
            nextLabel = "العلامة التالية",
            onLaunchAudioPlayer = null,
            headerContent = {
                val customMedia = customSignsMedia[current.id]
                val showVideo = current.id in videoModeIds
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    MajorSignMediaStage(
                        sign = current,
                        customMedia = customMedia,
                        showBundledVideo = showVideo,
                        isPaused = current.id in pausedMotionIds,
                        isCopying = copyingSignId == current.id,
                        digitType = digitType,
                        showOrderBadge = false,
                        onToggleModeOrPause = {
                            if (customMedia?.isVideo == true) {
                                pausedMotionIds = if (current.id in pausedMotionIds) {
                                    pausedMotionIds - current.id
                                } else {
                                    pausedMotionIds + current.id
                                }
                            } else {
                                videoModeIds = if (showVideo) videoModeIds - current.id else videoModeIds + current.id
                            }
                        },
                        onPickFromDevice = { onPickSignMedia(current.id) },
                        onResetCustomMedia = { onResetSignMedia(current.id) }
                    )
                }
            },
            onBack = { selectedMajor = null },
            testTagPrefix = "major_sign"
        )
        return
    }

    if (selectedMinor != null) {
        val current = selectedMinor!!
        val activeList = filteredMinor.ifEmpty { minorList }
        val idx = activeList.indexOfFirst { it.id == current.id }.coerceAtLeast(0)
        val queue = remember(activeList) { activeList.toMinorSignReaderItems() }
        val isPlayingThis = playbackState.isPlaying && playbackState.currentItem?.id == "minor_sign_${current.id}"

        FullScreenArticleModalReader(
            titleAr = current.titleAr,
            subtitleAr = "${current.statusBadgeAr} • ${current.hadithSourceAr}",
            badgeAr = DigitFormatter.format("صغرى ${current.orderNumber}", digitType),
            bodyAr = current.summaryAr,
            sections = listOf(
                ArticleDetailSection("الأحاديث النبوية الصحيحة", current.hadithTextAr, highlightAccent = true),
                ArticleDetailSection("الشرح والبيان العلمي", current.explanationAr),
                ArticleDetailSection("الشاهد القرآني", current.quranEvidenceAr, highlightAccent = true),
                ArticleDetailSection("العبرة والاستعداد الإيماني", current.lessonsAr)
            ),
            sharePayload = queue.getOrNull(idx)?.sharePayload ?: current.summaryAr,
            digitType = digitType,
            fontFamily = readerFontFamily,
            fontSizeDelta = fontSizeDelta,
            isPlaying = isPlayingThis,
            onPlayPause = {
                if (readerController != null && queue.isNotEmpty()) {
                    if (isPlayingThis) readerController.pause()
                    else readerController.openQueue(queue, idx, autoPlay = true)
                } else {
                    onSpeakText("${current.titleAr}. ${current.summaryAr}. ${current.hadithTextAr}")
                }
            },
            onIncreaseFont = increaseFont,
            onDecreaseFont = decreaseFont,
            onPrevious = if (idx > 0) ({ selectedMinor = activeList[idx - 1] }) else null,
            onNext = if (idx < activeList.lastIndex) ({ selectedMinor = activeList[idx + 1] }) else null,
            previousLabel = "السابقة",
            nextLabel = "التالية",
            onLaunchAudioPlayer = null,
            onBack = { selectedMinor = null },
            testTagPrefix = "minor_sign"
        )
        return
    }

    CosmicSignsBackdrop(
        modifier = modifier
            .fillMaxSize()
            .testTag("signs_of_hour_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar + Navigation Pills + Search + Font Zoom (compact chips-only bar when embedded in Islamic Info)
            Surface(
                color = Color(0xFF0A0D22).copy(alpha = 0.90f),
                border = BorderStroke(0.8.dp, CelestialIndigoBright.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .let { if (embeddedInIslamicInfo) it else it.statusBarsPadding() }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    if (!embeddedInIslamicInfo) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onOpenDrawer,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(GoldAccent.copy(alpha = 0.14f))
                                    .testTag("signs_open_drawer_button")
                            ) {
                                Icon(Icons.Filled.Menu, contentDescription = "القائمة الجانبية", tint = GoldAccent)
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(CelestialIndigoBright.copy(alpha = 0.14f))
                                    .testTag("signs_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "الرجوع",
                                    tint = Color.White
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 10.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = "أشراط الساعة الكبرى والصغرى",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = WarmAmberHighlight
                                )
                                Text(
                                    text = "علامات الساعة وأحاديثها الصحيحة",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    textAlign = TextAlign.End
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SignsFilterChip(
                            title = "العرض الشامل",
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            modifier = Modifier.testTag("signs_tab_all")
                        )
                        SignsFilterChip(
                            title = "يوم الوعيد",
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            modifier = Modifier.testTag("signs_tab_waeed")
                        )
                        SignsFilterChip(
                            title = DigitFormatter.format("العلامات الكبرى (${majorList.size})", digitType),
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            modifier = Modifier.testTag("signs_tab_major")
                        )
                        SignsFilterChip(
                            title = DigitFormatter.format("العلامات الصغرى (${minorList.size})", digitType),
                            selected = selectedTab == 3,
                            onClick = { selectedTab = 3 },
                            modifier = Modifier.testTag("signs_tab_minor")
                        )
                    }

                    if (!embeddedInIslamicInfo) {
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = internalSearchQuery,
                            onValueChange = { internalSearchQuery = it },
                            placeholder = {
                                Text("ابحث في علامات الساعة والأحاديث النبوية...", fontSize = 12.sp, color = Color.White.copy(alpha = 0.55f))
                            },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = GoldAccent) },
                            trailingIcon = {
                                if (internalSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { internalSearchQuery = "" }) {
                                        Icon(Icons.Filled.Clear, contentDescription = "مسح البحث", tint = Color.White)
                                    }
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = GoldAccent.copy(alpha = 0.7f),
                                unfocusedBorderColor = CelestialIndigoBright.copy(alpha = 0.25f)
                            ),
                            shape = RoundedCornerShape(14.dp),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("signs_search_field")
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 44.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. يوم الوعيد Hero Section (matches Screenshot IMG_20261213_155632)
                if ((selectedTab == 0 || selectedTab == 1) && searchQuery.isBlank()) {
                    item(key = "yawm_al_waeed_section") {
                        YawmAlWaeedCard(
                            info = waeed,
                            fontFamily = readerFontFamily,
                            fontSizeDelta = fontSizeDelta,
                            onClick = { showWaeedReader = true }
                        )
                    }
                }

                // 2. العلامات الصغرى Section (matches Screenshot IMG_20261213_155715)
                if (selectedTab == 0 || selectedTab == 3) {
                    if (filteredMinor.isNotEmpty()) {
                        item(key = "minor_signs_header") {
                            SignsSectionTitleHeader(
                                title = "العلامات الصغرى",
                                subtitle = "اضغط على أي علامة لقراءة الحديث النبوي الصحيح والشرح الكامل"
                            )
                        }
                        itemsIndexed(filteredMinor, key = { _, m -> m.id }) { _, sign ->
                            MinorSignScreenshotCard(
                                sign = sign,
                                fontFamily = readerFontFamily,
                                fontSizeDelta = fontSizeDelta,
                                onClick = { selectedMinor = sign }
                            )
                        }
                    }
                }

                // 3. العلامات الكبرى العظام Section (matches 9 Major Sign Screenshots + custom device photo/video)
                if (selectedTab == 0 || selectedTab == 2) {
                    if (filteredMajor.isNotEmpty()) {
                        item(key = "major_signs_header") {
                            SignsSectionTitleHeader(
                                title = "العلامات الكبرى العظام",
                                subtitle = "صور توضيحية وفيديوهات مع إمكانية اختيار صورة أو فيديو من جهازك"
                            )
                        }
                        itemsIndexed(filteredMajor, key = { _, m -> m.id }) { _, sign ->
                            val customMedia = customSignsMedia[sign.id]
                            val showBundledVideo = sign.id in videoModeIds
                            MajorSignMotionCard(
                                sign = sign,
                                customMedia = customMedia,
                                showBundledVideo = showBundledVideo,
                                isPaused = sign.id in pausedMotionIds,
                                isCopying = copyingSignId == sign.id,
                                digitType = digitType,
                                fontFamily = readerFontFamily,
                                fontSizeDelta = fontSizeDelta,
                                onToggleModeOrPause = {
                                    if (customMedia?.isVideo == true) {
                                        pausedMotionIds = if (sign.id in pausedMotionIds) {
                                            pausedMotionIds - sign.id
                                        } else {
                                            pausedMotionIds + sign.id
                                        }
                                    } else {
                                        videoModeIds = if (showBundledVideo) {
                                            videoModeIds - sign.id
                                        } else {
                                            videoModeIds + sign.id
                                        }
                                    }
                                },
                                onPickFromDevice = { onPickSignMedia(sign.id) },
                                onResetCustomMedia = { onResetSignMedia(sign.id) },
                                onClick = { selectedMajor = sign }
                            )
                        }
                    }
                }

                val nothingToShow = when (selectedTab) {
                    0 -> searchQuery.isNotBlank() && filteredMinor.isEmpty() && filteredMajor.isEmpty()
                    2 -> filteredMajor.isEmpty()
                    3 -> filteredMinor.isEmpty()
                    else -> false
                }
                if (nothingToShow) {
                    item(key = "signs_empty_search") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "لا توجد نتائج مطابقة للبحث في علامات الساعة",
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.72f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SignsFilterChip(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) CelestialIndigoGlow else Color(0xFF141938).copy(alpha = 0.75f),
        border = BorderStroke(
            width = if (selected) 1.3.dp else 0.9.dp,
            color = if (selected) GoldAccent else CelestialIndigoBright.copy(alpha = 0.28f)
        ),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text(
                text = title,
                color = if (selected) Color.White else Color(0xFFE0E7FF).copy(alpha = 0.85f),
                fontSize = 12.5.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun YawmAlWaeedCard(
    info: YawmAlWaeedInfo,
    fontFamily: FontFamily,
    fontSizeDelta: Int,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        color = Color.Transparent,
        border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.75f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("yawm_al_waeed_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF1A1E46),
                            Color(0xFF13112E),
                            Color(0xFF0A0D20)
                        )
                    )
                )
                .padding(horizontal = 18.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GoldEightPointStar(modifier = Modifier.size(22.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = WarmAmberHighlight.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, WarmAmberHighlight.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "تذكرة يوم الوعيد",
                            tint = WarmAmberHighlight,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "آيات وأحاديث الساعة",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmAmberHighlight
                        )
                    }
                }
                GoldEightPointStar(modifier = Modifier.size(22.dp))
            }

            Text(
                text = info.titleAr,
                fontFamily = fontFamily,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = WarmAmberHighlight,
                textAlign = TextAlign.Center
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF0A0E22).copy(alpha = 0.85f),
                border = BorderStroke(1.dp, CelestialIndigoBright.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = info.primaryAyahAr,
                        fontFamily = fontFamily,
                        fontSize = (20 + (fontSizeDelta / 2)).coerceIn(17, 28).sp,
                        lineHeight = (33 + fontSizeDelta).coerceIn(26, 44).sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = info.surahRefAr,
                        fontFamily = fontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = GoldAccent,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "اضغط لقراءة التفسير والأحاديث الصحيحة",
                        fontSize = 11.sp,
                        color = Color(0xFFC7D2FE).copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun GoldEightPointStar(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension * 0.44f
        for (i in 0 until 8) {
            val angle = i * (PI / 4.0)
            val ex = c.x + cos(angle).toFloat() * r
            val ey = c.y + sin(angle).toFloat() * r
            drawLine(
                color = GoldAccent,
                start = c,
                end = Offset(ex, ey),
                strokeWidth = 3.2f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun SignsSectionTitleHeader(
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = title,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(0.72f)
                .height(2.5.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, GoldAccent, CelestialIndigoBright, GoldAccent, Color.Transparent)
                    )
                )
        )
        Text(
            text = subtitle,
            fontSize = 11.5.sp,
            color = Color(0xFFC7D2FE).copy(alpha = 0.78f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun MinorSignScreenshotCard(
    sign: MinorSignEntry,
    fontFamily: FontFamily,
    fontSizeDelta: Int,
    onClick: () -> Unit
) {
    val isHighlighted = sign.isHighlighted
    val cardColor = if (isHighlighted) Color(0xFF21183D).copy(alpha = 0.94f) else AmethystSpaceCardBg.copy(alpha = 0.92f)
    val borderColor = if (isHighlighted) GoldAccent.copy(alpha = 0.72f) else CelestialIndigoBright.copy(alpha = 0.28f)
    val accentBadge = if (isHighlighted) WarmAmberHighlight else CelestialIndigoBright

    val iconVector: ImageVector = when (sign.iconType) {
        MinorSignIconType.SCROLL -> Icons.Filled.Description
        MinorSignIconType.BUILDING -> Icons.Filled.Apartment
        MinorSignIconType.WARNING_HERJ -> Icons.Filled.Warning
        MinorSignIconType.VICES_MUSIC -> Icons.Filled.MusicOff
        MinorSignIconType.GREENERY -> Icons.Filled.Eco
        MinorSignIconType.CRESCENT -> Icons.Filled.NightsStay
        MinorSignIconType.EARTHQUAKE -> Icons.Filled.Public
        MinorSignIconType.MOSQUE -> Icons.Filled.Mosque
        MinorSignIconType.TREASURE -> Icons.Filled.Diamond
        MinorSignIconType.TRUST -> Icons.Filled.VerifiedUser
        MinorSignIconType.CLOCK -> Icons.Filled.Schedule
        MinorSignIconType.SUN -> Icons.Filled.WbSunny
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = cardColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("minor_sign_card_${sign.id}")
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .defaultMinSize(minHeight = 76.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "عرض الحديث والشرح",
                    tint = accentBadge,
                    modifier = Modifier
                        .padding(start = 14.dp)
                        .size(18.dp)
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = accentBadge.copy(alpha = 0.16f),
                            border = BorderStroke(0.6.dp, accentBadge.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = sign.statusBadgeAr,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentBadge,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = sign.titleAr,
                            fontFamily = fontFamily,
                            fontSize = (16 + (fontSizeDelta / 3)).coerceIn(14, 22).sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.End
                        )
                    }
                    Text(
                        text = sign.hadithSourceAr,
                        fontSize = 11.sp,
                        color = Color(0xFFC7D2FE).copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End
                    )
                }

                Box(
                    modifier = Modifier
                        .padding(end = 14.dp)
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accentBadge.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = sign.titleAr,
                        tint = accentBadge,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(Brush.verticalGradient(listOf(accentBadge, CelestialIndigoGlow)))
                )
            }
        }
    }
}

@Composable
private fun MajorSignMediaStage(
    sign: MajorSignEntry,
    customMedia: CustomSignMedia?,
    showBundledVideo: Boolean,
    isPaused: Boolean,
    isCopying: Boolean,
    digitType: String,
    showOrderBadge: Boolean,
    onToggleModeOrPause: () -> Unit,
    onPickFromDevice: () -> Unit,
    onResetCustomMedia: () -> Unit
) {
    val validCustomFile = remember(customMedia) {
        customMedia?.let { File(it.path).takeIf { f -> f.exists() && f.length() > 0L } }
    }
    val isCustomVideo = customMedia?.isVideo == true && validCustomFile != null
    val isCustomImage = customMedia != null && !customMedia.isVideo && validCustomFile != null

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
    ) {
        when {
            isCustomVideo -> {
                SignsOfHourVideoScene(
                    visualType = sign.visualType,
                    isPaused = isPaused,
                    customVideoPath = validCustomFile!!.absolutePath,
                    modifier = Modifier.fillMaxSize()
                )
            }
            isCustomImage -> {
                AsyncImage(
                    model = validCustomFile,
                    contentDescription = sign.titleAr,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            showBundledVideo -> {
                SignsOfHourVideoScene(
                    visualType = sign.visualType,
                    isPaused = isPaused,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                Image(
                    painter = painterResource(id = majorSignDrawableRes(sign.visualType)),
                    contentDescription = sign.titleAr,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Soft gradient transition into footer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, DeepIndigoCardBg.copy(alpha = 0.90f))
                    )
                )
        )

        // Top-right badge pill + order badge
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DeepIndigoCardBg.copy(alpha = 0.85f),
                border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.55f))
            ) {
                Text(
                    text = sign.badgeAr,
                    color = WarmAmberHighlight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
            if (showOrderBadge) {
                Surface(
                    shape = CircleShape,
                    color = CelestialIndigoGlow,
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.7f)),
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = DigitFormatter.format("${sign.orderNumber}", digitType),
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        // Bottom-left: video/photo mode toggle or custom video play/pause
        if (!isCustomImage) {
            Surface(
                onClick = onToggleModeOrPause,
                shape = RoundedCornerShape(14.dp),
                color = DeepIndigoCardBg.copy(alpha = 0.86f),
                border = BorderStroke(0.7.dp, CelestialIndigoBright.copy(alpha = 0.5f)),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
                    .testTag("major_sign_mode_toggle_${sign.id}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = when {
                            isCustomVideo && isPaused -> Icons.Filled.PlayArrow
                            isCustomVideo -> Icons.Filled.Pause
                            showBundledVideo -> Icons.Filled.Image
                            else -> Icons.Filled.PlayCircleFilled
                        },
                        contentDescription = "تبديل بين الصورة والفيديو",
                        tint = GoldAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = when {
                            isCustomVideo && isPaused -> "متوقف • تشغيل"
                            isCustomVideo -> "فيديو من الجهاز"
                            showBundledVideo -> "عرض الصورة"
                            else -> "تشغيل الفيديو"
                        },
                        color = Color.White.copy(alpha = 0.94f),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Bottom-right: Pick photo or video from phone file manager (+ reset if customized)
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (validCustomFile != null) {
                Surface(
                    onClick = onResetCustomMedia,
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF3F1D1D).copy(alpha = 0.88f),
                    border = BorderStroke(0.7.dp, Color(0xFFFCA5A5).copy(alpha = 0.55f)),
                    modifier = Modifier.testTag("major_sign_reset_media_${sign.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.Restore, contentDescription = "استعادة الأصلية", tint = Color(0xFFFCA5A5), modifier = Modifier.size(14.dp))
                        Text("استعادة", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Surface(
                onClick = onPickFromDevice,
                shape = RoundedCornerShape(14.dp),
                color = DeepIndigoCardBg.copy(alpha = 0.86f),
                border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.6f)),
                modifier = Modifier.testTag("major_sign_pick_media_${sign.id}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (isCopying) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(13.dp),
                            strokeWidth = 2.dp,
                            color = GoldAccent
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.PermMedia,
                            contentDescription = "اختيار صورة أو فيديو من مدير الملفات",
                            tint = GoldAccent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = if (validCustomFile != null) "تغيير الملف" else "صورة / فيديو من الجهاز",
                        color = Color.White.copy(alpha = 0.95f),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun MajorSignMotionCard(
    sign: MajorSignEntry,
    customMedia: CustomSignMedia?,
    showBundledVideo: Boolean,
    isPaused: Boolean,
    isCopying: Boolean,
    digitType: String,
    fontFamily: FontFamily,
    fontSizeDelta: Int,
    onToggleModeOrPause: () -> Unit,
    onPickFromDevice: () -> Unit,
    onResetCustomMedia: () -> Unit,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = DeepIndigoCardBg,
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("major_sign_card_${sign.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            MajorSignMediaStage(
                sign = sign,
                customMedia = customMedia,
                showBundledVideo = showBundledVideo,
                isPaused = isPaused,
                isCopying = isCopying,
                digitType = digitType,
                showOrderBadge = true,
                onToggleModeOrPause = onToggleModeOrPause,
                onPickFromDevice = onPickFromDevice,
                onResetCustomMedia = onResetCustomMedia
            )

            HorizontalDivider(color = GoldAccent.copy(alpha = 0.65f), thickness = 1.5.dp)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(DeepIndigoCardBg, Color(0xFF0A0C1D))
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = sign.titleAr,
                    fontFamily = fontFamily,
                    fontSize = (23 + (fontSizeDelta / 2)).coerceIn(19, 31).sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (sign.isCrimsonTitle) WarmAmberHighlight else Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = sign.summaryAr,
                    fontFamily = fontFamily,
                    fontSize = (15.5f + (fontSizeDelta / 3f)).coerceIn(13f, 22f).sp,
                    lineHeight = (24 + fontSizeDelta).coerceIn(20, 36).sp,
                    color = Color(0xFFE0E7FF).copy(alpha = 0.92f),
                    textAlign = TextAlign.Center
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CelestialIndigoGlow.copy(alpha = 0.25f),
                    border = BorderStroke(0.7.dp, GoldAccent.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "اضغط لقراءة الحديث النبوي الصحيح والتفصيل",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = GoldAccent,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

private suspend fun copySignMediaFromUri(
    context: Context,
    uri: Uri,
    signId: String,
    isVideo: Boolean
): String? = withContext(Dispatchers.IO) {
    return@withContext try {
        val dir = File(context.filesDir, "signs_media").apply { mkdirs() }
        val ext = if (isVideo) "mp4" else "jpg"
        val destFile = File(dir, "sign_${signId}_${System.currentTimeMillis()}.$ext")
        context.contentResolver.openInputStream(uri)?.use { input ->
            destFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        if (destFile.exists() && destFile.length() > 0L) destFile.absolutePath else null
    } catch (_: Exception) {
        null
    }
}
