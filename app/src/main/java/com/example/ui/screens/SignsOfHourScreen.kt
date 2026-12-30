package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

// Nocturnal Editorial / Obsidian & Burnished Gold Palette
private val ObsidianCanvas = Color(0xFF090B0C)
private val ObsidianSurface = Color(0xFF121518)
private val ObsidianElevated = Color(0xFF181C21)
private val BurnishedGold = Color(0xFFD4AF37)
private val PaleGold = Color(0xFFECD283)
private val MutedJade = Color(0xFF2FA393)
private val WarmIvory = Color(0xFFF6F2EA)
private val SandMuted = Color(0xFFB7AFA0)
private val HairlineGold = Color(0xFFD4AF37).copy(alpha = 0.24f)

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
    var selectedTab by remember { mutableIntStateOf(0) } // 0=الكل, 1=الوعيد, 2=الكبرى, 3=الصغرى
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
        contract = ActivityResultContracts.PickVisualMedia()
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
        mediaPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
        )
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

    val filteredMinor = remember(minorSigns, searchQuery) {
        if (searchQuery.isBlank()) minorSigns
        else minorSigns.filter {
            it.titleAr.contains(searchQuery, ignoreCase = true) ||
                it.summaryAr.contains(searchQuery, ignoreCase = true) ||
                it.hadithTextAr.contains(searchQuery, ignoreCase = true)
        }
    }
    val filteredMajor = remember(majorSigns, searchQuery) {
        if (searchQuery.isBlank()) majorSigns
        else majorSigns.filter {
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
        val waeedBody = "${yawmAlWaeed.primaryAyahAr} ${yawmAlWaeed.surahRefAr}"
        val sections = listOf(
            ArticleDetailSection("شواهد من القرآن الكريم", yawmAlWaeed.additionalVersesAr, highlightAccent = true),
            ArticleDetailSection("الأحاديث النبوية الصحيحة في أشراط الساعة", yawmAlWaeed.hadithTextAr),
            ArticleDetailSection("التفسير والاستعداد الإيماني", yawmAlWaeed.tafsirAndPreparationAr)
        )
        FullScreenArticleModalReader(
            titleAr = yawmAlWaeed.titleAr,
            subtitleAr = "أشراط الساعة الكبرى والصغرى في القرآن والسنة",
            badgeAr = "تذكرة ووعيد",
            bodyAr = waeedBody,
            sections = sections,
            sharePayload = "${yawmAlWaeed.titleAr}\n$waeedBody\n\n${yawmAlWaeed.additionalVersesAr}\n\n${yawmAlWaeed.hadithTextAr}",
            digitType = digitType,
            fontFamily = readerFontFamily,
            fontSizeDelta = fontSizeDelta,
            isPlaying = playbackState.isPlaying && playbackState.currentItem?.id == "yawm_waeed",
            onPlayPause = { onSpeakText("$waeedBody. ${yawmAlWaeed.tafsirAndPreparationAr}") },
            onIncreaseFont = increaseFont,
            onDecreaseFont = decreaseFont,
            onBack = { showWaeedReader = false },
            testTagPrefix = "waeed"
        )
        return
    }

    if (selectedMajor != null) {
        val current = selectedMajor!!
        val activeList = filteredMajor.ifEmpty { majorSigns }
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
                    shape = RoundedCornerShape(18.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        MajorSignVisualCanvas(
                            sign = current,
                            customMedia = customMedia,
                            showBundledVideo = showVideo,
                            isPaused = current.id in pausedMotionIds,
                            digitType = digitType,
                            showOverlayText = false,
                            stageHeight = 220.dp
                        )
                        MajorSignMediaControlsBar(
                            sign = current,
                            customMedia = customMedia,
                            showBundledVideo = showVideo,
                            isPaused = current.id in pausedMotionIds,
                            isCopying = copyingSignId == current.id,
                            onToggleModeOrPause = {
                                if (customMedia?.isVideo == true) {
                                    pausedMotionIds = if (current.id in pausedMotionIds) pausedMotionIds - current.id else pausedMotionIds + current.id
                                } else {
                                    videoModeIds = if (showVideo) videoModeIds - current.id else videoModeIds + current.id
                                }
                            },
                            onPickFromDevice = { onPickSignMedia(current.id) },
                            onResetCustomMedia = { onResetSignMedia(current.id) }
                        )
                    }
                }
            },
            onBack = { selectedMajor = null },
            testTagPrefix = "major_sign"
        )
        return
    }

    if (selectedMinor != null) {
        val current = selectedMinor!!
        val activeList = filteredMinor.ifEmpty { minorSigns }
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

    ObsidianChronicleBackdrop(
        modifier = modifier
            .fillMaxSize()
            .testTag("signs_of_hour_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Minimalist Editorial Header + Stats Ribbon + Segmented Tabs
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianCanvas.copy(alpha = 0.94f))
                    .let { if (embeddedInIslamicInfo) it else it.statusBarsPadding() }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                .clip(RoundedCornerShape(14.dp))
                                .background(ObsidianElevated)
                                .border(0.8.dp, HairlineGold, RoundedCornerShape(14.dp))
                                .testTag("signs_open_drawer_button")
                        ) {
                            Icon(Icons.Filled.Menu, contentDescription = "القائمة الجانبية", tint = PaleGold)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ObsidianElevated)
                                .testTag("signs_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "الرجوع",
                                tint = WarmIvory
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 10.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "موسوعة أشراط الساعة",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PaleGold
                            )
                            Text(
                                text = "علامات الساعة",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = WarmIvory,
                                textAlign = TextAlign.End
                            )
                        }
                    }

                    // 3-stat minimalist chronicle ribbon
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EditorialStatPill(
                            label = "الكبرى",
                            value = DigitFormatter.format("${majorSigns.size}", digitType),
                            accent = BurnishedGold,
                            modifier = Modifier.weight(1f)
                        )
                        EditorialStatPill(
                            label = "الصغرى",
                            value = DigitFormatter.format("${minorSigns.size}", digitType),
                            accent = MutedJade,
                            modifier = Modifier.weight(1f)
                        )
                        EditorialStatPill(
                            label = "يوم الوعيد",
                            value = "تذكرة",
                            accent = PaleGold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Sleek Segmented Tab Strip
                SignsSegmentedTabStrip(
                    selectedTab = selectedTab,
                    onSelectTab = { selectedTab = it }
                )

                if (!embeddedInIslamicInfo) {
                    OutlinedTextField(
                        value = internalSearchQuery,
                        onValueChange = { internalSearchQuery = it },
                        placeholder = {
                            Text(
                                text = "ابحث في العلامات أو الأحاديث...",
                                fontSize = 12.5.sp,
                                color = SandMuted.copy(alpha = 0.72f)
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null, tint = BurnishedGold)
                        },
                        trailingIcon = {
                            if (internalSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { internalSearchQuery = "" }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "مسح البحث", tint = WarmIvory)
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = ObsidianElevated,
                            unfocusedContainerColor = ObsidianSurface,
                            focusedTextColor = WarmIvory,
                            unfocusedTextColor = WarmIvory,
                            focusedBorderColor = BurnishedGold.copy(alpha = 0.75f),
                            unfocusedBorderColor = HairlineGold
                        ),
                        shape = RoundedCornerShape(999.dp),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("signs_search_field")
                    )
                }
            }

            HorizontalDivider(color = HairlineGold, thickness = 0.8.dp)

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 18.dp, bottom = 48.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Asymmetric Editorial Hero — يوم الوعيد
                if ((selectedTab == 0 || selectedTab == 1) && searchQuery.isBlank()) {
                    item(key = "yawm_al_waeed_section") {
                        YawmAlWaeedEditorialCard(
                            info = yawmAlWaeed,
                            fontFamily = readerFontFamily,
                            fontSizeDelta = fontSizeDelta,
                            onClick = { showWaeedReader = true }
                        )
                    }
                }

                // 2. Cinematic Widescreen Magazine Cards — العلامات الكبرى
                if (selectedTab == 0 || selectedTab == 2) {
                    if (filteredMajor.isNotEmpty()) {
                        item(key = "major_signs_header") {
                            EditorialSectionHeader(
                                indexLabel = "٠١",
                                title = "العلامات الكبرى العظام",
                                subtitle = "بطاقات سينمائية مع إمكانية إضافة صورة أو فيديو من الهاتف",
                                accent = BurnishedGold
                            )
                        }
                        itemsIndexed(filteredMajor, key = { _, m -> m.id }) { _, sign ->
                            val customMedia = customSignsMedia[sign.id]
                            val showBundledVideo = sign.id in videoModeIds
                            MajorSignMagazineCard(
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

                // 3. Vertical Golden Chronicle Timeline — العلامات الصغرى
                if (selectedTab == 0 || selectedTab == 3) {
                    if (filteredMinor.isNotEmpty()) {
                        item(key = "minor_signs_header") {
                            EditorialSectionHeader(
                                indexLabel = "٠٢",
                                title = "سجل العلامات الصغرى",
                                subtitle = "خط زمني مرتّب مع الأحاديث الصحيحة والشرح الكامل",
                                accent = MutedJade
                            )
                        }
                        itemsIndexed(filteredMinor, key = { _, m -> m.id }) { index, sign ->
                            MinorSignTimelineNode(
                                sign = sign,
                                isFirst = index == 0,
                                isLast = index == filteredMinor.lastIndex,
                                digitType = digitType,
                                fontFamily = readerFontFamily,
                                fontSizeDelta = fontSizeDelta,
                                onClick = { selectedMinor = sign }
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
                                color = SandMuted,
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
private fun ObsidianChronicleBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                listOf(
                    ObsidianCanvas,
                    Color(0xFF0E1011),
                    Color(0xFF14110C),
                    ObsidianCanvas
                )
            )
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle architectural gold radial wash top-right
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(BurnishedGold.copy(alpha = 0.08f), Color.Transparent),
                    center = Offset(size.width * 0.9f, size.height * 0.08f),
                    radius = size.width * 0.72f
                ),
                radius = size.width * 0.72f,
                center = Offset(size.width * 0.9f, size.height * 0.08f)
            )
            // Quiet jade wash bottom-left
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(MutedJade.copy(alpha = 0.06f), Color.Transparent),
                    center = Offset(size.width * 0.1f, size.height * 0.75f),
                    radius = size.width * 0.6f
                ),
                radius = size.width * 0.6f,
                center = Offset(size.width * 0.1f, size.height * 0.75f)
            )
            // Geometric hairline diamond watermark
            val cx = size.width * 0.12f
            val cy = size.height * 0.18f
            val r = size.width * 0.16f
            val diamond = Path().apply {
                moveTo(cx, cy - r)
                lineTo(cx + r, cy)
                lineTo(cx, cy + r)
                lineTo(cx - r, cy)
                close()
            }
            drawPath(diamond, color = BurnishedGold.copy(alpha = 0.06f), style = Stroke(width = 1.4f))
        }
        content()
    }
}

@Composable
private fun EditorialStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ObsidianSurface,
        border = BorderStroke(0.8.dp, accent.copy(alpha = 0.28f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                color = accent
            )
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = SandMuted
            )
        }
    }
}

@Composable
private fun SignsSegmentedTabStrip(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit
) {
    val tabs = listOf(
        Triple(0, "الكل", "signs_tab_all"),
        Triple(1, "الوعيد", "signs_tab_waeed"),
        Triple(2, "الكبرى", "signs_tab_major"),
        Triple(3, "الصغرى", "signs_tab_minor")
    )
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurface,
        border = BorderStroke(0.8.dp, HairlineGold),
        modifier = Modifier.fillMaxWidth()
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tabs.forEach { (tabIdx, title, tag) ->
                    val isSelected = selectedTab == tabIdx
                    Surface(
                        onClick = { onSelectTab(tabIdx) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) BurnishedGold else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag(tag)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                            Text(
                                text = title,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.SemiBold,
                                color = if (isSelected) ObsidianCanvas else SandMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorialSectionHeader(
    indexLabel: String,
    title: String,
    subtitle: String,
    accent: Color
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = indexLabel,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = accent
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = WarmIvory,
                    textAlign = TextAlign.Start
                )
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = SandMuted,
                    textAlign = TextAlign.Start
                )
            }
        }
    }
}

@Composable
private fun YawmAlWaeedEditorialCard(
    info: YawmAlWaeedInfo,
    fontFamily: FontFamily,
    fontSizeDelta: Int,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.50f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("yawm_al_waeed_card")
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF1E1910), ObsidianSurface, Color(0xFF101417))
                        )
                    )
            ) {
                // Vertical antique gold bookmark ribbon on right edge (RTL start)
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .fillMaxHeight()
                        .background(Brush.verticalGradient(listOf(PaleGold, BurnishedGold, Color(0xFF7A5F1A))))
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 18.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = info.titleAr,
                            fontFamily = fontFamily,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            color = PaleGold
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = BurnishedGold.copy(alpha = 0.14f),
                            border = BorderStroke(0.8.dp, BurnishedGold.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "آية قرآنية جامعة",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = PaleGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = HairlineGold, thickness = 0.8.dp)

                    Text(
                        text = info.primaryAyahAr,
                        fontFamily = fontFamily,
                        fontSize = (20 + (fontSizeDelta / 2)).coerceIn(17, 28).sp,
                        lineHeight = (34 + fontSizeDelta).coerceIn(27, 46).sp,
                        fontWeight = FontWeight.Bold,
                        color = WarmIvory,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = info.surahRefAr,
                            fontFamily = fontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BurnishedGold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "اقرأ التفسير والأحاديث",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = WarmIvory.copy(alpha = 0.88f)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "فتح القراءة",
                                tint = PaleGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MajorSignVisualCanvas(
    sign: MajorSignEntry,
    customMedia: CustomSignMedia?,
    showBundledVideo: Boolean,
    isPaused: Boolean,
    digitType: String,
    showOverlayText: Boolean,
    stageHeight: androidx.compose.ui.unit.Dp
) {
    val validCustomFile = remember(customMedia) {
        customMedia?.let { File(it.path).takeIf { f -> f.exists() && f.length() > 0L } }
    }
    val isCustomVideo = customMedia?.isVideo == true && validCustomFile != null
    val isCustomImage = customMedia != null && !customMedia.isVideo && validCustomFile != null

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(stageHeight)
    ) {
        when {
            isCustomVideo -> SignsOfHourVideoScene(
                visualType = sign.visualType,
                isPaused = isPaused,
                customVideoPath = validCustomFile!!.absolutePath,
                modifier = Modifier.fillMaxSize()
            )
            isCustomImage -> AsyncImage(
                model = validCustomFile,
                contentDescription = sign.titleAr,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            showBundledVideo -> SignsOfHourVideoScene(
                visualType = sign.visualType,
                isPaused = isPaused,
                modifier = Modifier.fillMaxSize()
            )
            else -> Image(
                painter = painterResource(id = majorSignDrawableRes(sign.visualType)),
                contentDescription = sign.titleAr,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Cinematic dark gradient vignette
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.25f),
                        0.45f to Color.Transparent,
                        1f to ObsidianSurface.copy(alpha = 0.96f)
                    )
                )
        )

        // Top metadata row (order pill + category badge)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = ObsidianCanvas.copy(alpha = 0.78f),
                    border = BorderStroke(0.9.dp, BurnishedGold.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = DigitFormatter.format("#${sign.orderNumber.toString().padStart(2, '0')}", digitType),
                        color = PaleGold,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = ObsidianCanvas.copy(alpha = 0.76f),
                    border = BorderStroke(0.8.dp, WarmIvory.copy(alpha = 0.22f))
                ) {
                    Text(
                        text = sign.badgeAr,
                        color = WarmIvory,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Overlaid editorial title & summary directly on the lower cinema stage
        if (showOverlayText) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = sign.titleAr,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Black,
                        color = if (sign.isCrimsonTitle) PaleGold else WarmIvory,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = sign.summaryAr,
                        fontSize = 12.5.sp,
                        lineHeight = 19.sp,
                        color = WarmIvory.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun MajorSignMediaControlsBar(
    sign: MajorSignEntry,
    customMedia: CustomSignMedia?,
    showBundledVideo: Boolean,
    isPaused: Boolean,
    isCopying: Boolean,
    onToggleModeOrPause: () -> Unit,
    onPickFromDevice: () -> Unit,
    onResetCustomMedia: () -> Unit
) {
    val validCustomFile = remember(customMedia) {
        customMedia?.let { File(it.path).takeIf { f -> f.exists() && f.length() > 0L } }
    }
    val isCustomVideo = customMedia?.isVideo == true && validCustomFile != null
    val isCustomImage = customMedia != null && !customMedia.isVideo && validCustomFile != null

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianElevated)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onPickFromDevice,
                    shape = RoundedCornerShape(10.dp),
                    color = BurnishedGold.copy(alpha = 0.14f),
                    border = BorderStroke(0.8.dp, BurnishedGold.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("major_sign_pick_media_${sign.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (isCopying) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = PaleGold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.PermMedia,
                                contentDescription = "اختيار صورة أو فيديو من الهاتف",
                                tint = PaleGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = if (validCustomFile != null) "تغيير الملف" else "من الهاتف",
                            color = WarmIvory,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (validCustomFile != null) {
                    IconButton(
                        onClick = onResetCustomMedia,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF3A1D1D).copy(alpha = 0.8f))
                            .testTag("major_sign_reset_media_${sign.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Restore,
                            contentDescription = "استعادة الأصلية",
                            tint = Color(0xFFFCA5A5),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (!isCustomImage) {
                Surface(
                    onClick = onToggleModeOrPause,
                    shape = RoundedCornerShape(10.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(0.8.dp, HairlineGold),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("major_sign_mode_toggle_${sign.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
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
                            contentDescription = "تبديل العرض",
                            tint = PaleGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = when {
                                isCustomVideo && isPaused -> "تشغيل"
                                isCustomVideo -> "إيقاف"
                                showBundledVideo -> "صورة"
                                else -> "فيديو"
                            },
                            color = WarmIvory,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MajorSignMagazineCard(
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
        shape = RoundedCornerShape(22.dp),
        color = ObsidianSurface,
        border = BorderStroke(0.9.dp, BurnishedGold.copy(alpha = 0.36f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("major_sign_card_${sign.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            MajorSignVisualCanvas(
                sign = sign,
                customMedia = customMedia,
                showBundledVideo = showBundledVideo,
                isPaused = isPaused,
                digitType = digitType,
                showOverlayText = true,
                stageHeight = 250.dp
            )
            HorizontalDivider(color = HairlineGold, thickness = 0.8.dp)
            MajorSignMediaControlsBar(
                sign = sign,
                customMedia = customMedia,
                showBundledVideo = showBundledVideo,
                isPaused = isPaused,
                isCopying = isCopying,
                onToggleModeOrPause = onToggleModeOrPause,
                onPickFromDevice = onPickFromDevice,
                onResetCustomMedia = onResetCustomMedia
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianSurface)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = sign.hadithSourceAr,
                        fontFamily = fontFamily,
                        fontSize = (11.5f + (fontSizeDelta / 4f)).coerceIn(10.5f, 15f).sp,
                        color = SandMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "التفاصيل",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = PaleGold
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "عرض التفاصيل",
                            tint = PaleGold,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MinorSignTimelineNode(
    sign: MinorSignEntry,
    isFirst: Boolean,
    isLast: Boolean,
    digitType: String,
    fontFamily: FontFamily,
    fontSizeDelta: Int,
    onClick: () -> Unit
) {
    val nodeAccent = if (sign.isHighlighted) BurnishedGold else MutedJade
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

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Vertical Golden Chronicle Timeline Axis
            Column(
                modifier = Modifier
                    .width(34.dp)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(1.5.dp)
                        .weight(1f)
                        .background(if (isFirst) Color.Transparent else BurnishedGold.copy(alpha = 0.35f))
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(ObsidianElevated)
                        .border(1.4.dp, nodeAccent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = DigitFormatter.format(sign.orderNumber.toString().padStart(2, '0'), digitType),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black,
                        color = nodeAccent
                    )
                }
                Box(
                    modifier = Modifier
                        .width(1.5.dp)
                        .weight(1f)
                        .background(if (isLast) Color.Transparent else BurnishedGold.copy(alpha = 0.35f))
                )
            }

            // Matte Obsidian Chronicle Card
            Surface(
                onClick = onClick,
                shape = RoundedCornerShape(16.dp),
                color = if (sign.isHighlighted) Color(0xFF191610) else ObsidianSurface,
                border = BorderStroke(0.9.dp, nodeAccent.copy(alpha = if (sign.isHighlighted) 0.50f else 0.25f)),
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 2.dp)
                    .testTag("minor_sign_card_${sign.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(nodeAccent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = iconVector,
                            contentDescription = sign.titleAr,
                            tint = nodeAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = sign.titleAr,
                            fontFamily = fontFamily,
                            fontSize = (15.5f + (fontSizeDelta / 3f)).coerceIn(13.5f, 21f).sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmIvory
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = nodeAccent.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = sign.statusBadgeAr,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = nodeAccent,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = sign.hadithSourceAr,
                                fontSize = 10.5.sp,
                                color = SandMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "عرض الحديث والشرح",
                        tint = nodeAccent.copy(alpha = 0.85f),
                        modifier = Modifier.size(16.dp)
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
