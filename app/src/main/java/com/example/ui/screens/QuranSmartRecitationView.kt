package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppPreferences
import com.example.data.local.QuranRiwayahsDataset
import com.example.data.models.Ayah
import com.example.data.models.Qari
import com.example.data.models.ReaderFontsCatalog
import com.example.data.models.Surah
import com.example.data.services.DigitFormatter
import com.example.data.services.SmartRecitationPlayer
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Restored Smart Recitation (التلاوة الذكية) screen with:
 * - Online ayah-by-ayah streaming using all real Qari voices from تلاوة القرآن الكريم (EveryAyah).
 * - Optional smart offline TTS fallback mode.
 * - Memorization (Hifz) controls: repeat per ayah, range (from/to ayah), speed, pause gap, loop range.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranSmartRecitationView(
    surahs: List<Surah>,
    qaris: List<Qari>,
    selectedQari: Qari,
    selectedRiwayahId: String = "hafs",
    lastReadSurahNumber: Int = 1,
    savedFontSize: Int = 22,
    digitType: String = "western",
    appPreferences: AppPreferences? = null,
    onSelectQari: (Qari) -> Unit,
    onLoadAyahs: suspend (Int) -> List<Ayah>,
    onStopSurahAudio: () -> Unit,
    onSpeakSmartFallback: (String, () -> Unit) -> Unit = { _, done -> done() },
    onStopSpeaking: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val player = remember { SmartRecitationPlayer() }
    val listState = rememberLazyListState()

    val orderedQaris = remember(qaris) {
        val onlineFirst = qaris.filter { QuranRiwayahsDataset.getEveryAyahBaseUrl(it.id) != null }
        val others = qaris.filter { QuranRiwayahsDataset.getEveryAyahBaseUrl(it.id) == null }
        (onlineFirst + others).ifEmpty { QuranRiwayahsDataset.getAllDefaultQaris() }
    }

    var activeQari by remember(selectedQari.id, orderedQaris) {
        mutableStateOf(orderedQaris.find { it.id == selectedQari.id } ?: orderedQaris.first())
    }
    var activeSurah by remember(surahs, lastReadSurahNumber) {
        mutableStateOf(surahs.find { it.number == lastReadSurahNumber } ?: surahs.first())
    }
    var loadedAyahs by remember { mutableStateOf<List<Ayah>>(emptyList()) }
    var isLoadingAyahs by remember { mutableStateOf(false) }

    // Smart Mode: true = online real Qari voices from EveryAyah; false = offline smart TTS voice
    var onlineMode by remember { mutableStateOf(true) }
    var showSmartControls by remember { mutableStateOf(false) }
    var showQariSheet by remember { mutableStateOf(false) }
    var showSurahSheet by remember { mutableStateOf(false) }
    var surahSearchQuery by remember { mutableStateOf("") }
    var qariSearchQuery by remember { mutableStateOf("") }

    // Memorization & recitation parameters
    var repeatPerAyah by remember { mutableIntStateOf(1) }
    var currentRepeatDone by remember { mutableIntStateOf(0) }
    var pauseSeconds by remember { mutableIntStateOf(0) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var loopRange by remember { mutableStateOf(false) }
    var rangeStartAyah by remember { mutableIntStateOf(1) }
    var rangeEndAyah by remember { mutableIntStateOf(7) }
    var fontSizeSp by remember(savedFontSize) { mutableIntStateOf(savedFontSize.coerceIn(16, 36)) }

    // Runtime playback state
    var activeAyahNumber by remember { mutableIntStateOf(1) }
    var isPlaying by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isWaitingPause by remember { mutableStateOf(false) }
    var sessionCounter by remember { mutableIntStateOf(0) }

    val fontId = appPreferences?.readerFontFamily?.collectAsState()?.value ?: ReaderFontsCatalog.DEFAULT_FONT_ID
    val readerFontFamily = remember(fontId) { ReaderFontsCatalog.resolveFontFamily(fontId) }

    val stopAll: () -> Unit = {
        sessionCounter++
        isPlaying = false
        isBuffering = false
        isWaitingPause = false
        player.stop()
        onStopSpeaking()
    }

    DisposableEffect(Unit) {
        onDispose {
            player.release()
            onStopSpeaking()
        }
    }

    // Load ayahs whenever surah or riwayah changes
    LaunchedEffect(activeSurah.number, selectedRiwayahId) {
        stopAll()
        isLoadingAyahs = true
        errorMessage = null
        val raw = onLoadAyahs(activeSurah.number)
        loadedAyahs = raw.map { ayah ->
            val adapted = QuranRiwayahsDataset.getAyahTextForRiwayah(
                surahNumber = activeSurah.number,
                ayahNumber = ayah.numberInSurah,
                defaultHafsText = ayah.textAr,
                riwayahId = selectedRiwayahId
            )
            ayah.copy(textAr = adapted)
        }
        rangeStartAyah = 1
        rangeEndAyah = loadedAyahs.size.coerceAtLeast(1)
        activeAyahNumber = 1
        currentRepeatDone = 0
        isLoadingAyahs = false
    }

    // Forward declaration lambda holder for recursive ayah-by-ayah auto-advance
    val playAyahRef = remember { mutableStateOf<(Int, Int) -> Unit>({ _, _ -> }) }

    val advanceAfterAyah: (Int, Int) -> Unit = { finishedAyah, token ->
        if (token == sessionCounter && isPlaying) {
            val nextRepeat = currentRepeatDone + 1
            if (nextRepeat < repeatPerAyah) {
                currentRepeatDone = nextRepeat
                scope.launch {
                    if (pauseSeconds > 0) {
                        isWaitingPause = true
                        delay(pauseSeconds * 1000L)
                        isWaitingPause = false
                    }
                    if (token == sessionCounter && isPlaying) {
                        playAyahRef.value(finishedAyah, token)
                    }
                }
            } else {
                currentRepeatDone = 0
                val clampedEnd = rangeEndAyah.coerceIn(rangeStartAyah, loadedAyahs.size.coerceAtLeast(1))
                val nextAyah = when {
                    finishedAyah < clampedEnd -> finishedAyah + 1
                    loopRange -> rangeStartAyah.coerceIn(1, clampedEnd)
                    else -> -1
                }
                if (nextAyah > 0) {
                    scope.launch {
                        if (pauseSeconds > 0) {
                            isWaitingPause = true
                            delay(pauseSeconds * 1000L)
                            isWaitingPause = false
                        }
                        if (token == sessionCounter && isPlaying) {
                            playAyahRef.value(nextAyah, token)
                        }
                    }
                } else {
                    stopAll()
                }
            }
        }
    }

    val startAyahPlayback: (Int, Int) -> Unit = { targetAyahNum, token ->
        val ayahObj = loadedAyahs.find { it.numberInSurah == targetAyahNum }
        if (ayahObj != null && token == sessionCounter) {
            activeAyahNumber = targetAyahNum
            errorMessage = null
            val listIdx = loadedAyahs.indexOfFirst { it.numberInSurah == targetAyahNum }
            if (listIdx >= 0) {
                scope.launch {
                    runCatching { listState.animateScrollToItem(listIdx) }
                }
            }

            if (onlineMode) {
                val primaryUrl = QuranRiwayahsDataset.getEveryAyahUrl(
                    qariId = activeQari.id,
                    surahNumber = activeSurah.number,
                    ayahNumber = targetAyahNum
                )
                if (primaryUrl == null) {
                    // Fallback gracefully to smart offline TTS for custom Qaris lacking per-ayah files
                    isBuffering = false
                    onSpeakSmartFallback(ayahObj.textAr) {
                        advanceAfterAyah(targetAyahNum, token)
                    }
                } else {
                    player.playUrl(
                        urls = listOf(primaryUrl),
                        speed = playbackSpeed,
                        onBuffering = {
                            if (token == sessionCounter) isBuffering = true
                        },
                        onStarted = {
                            if (token == sessionCounter) {
                                isBuffering = false
                                isPlaying = true
                            }
                        },
                        onCompleted = {
                            advanceAfterAyah(targetAyahNum, token)
                        },
                        onError = {
                            if (token == sessionCounter) {
                                isBuffering = false
                                isPlaying = false
                                errorMessage = "تعذر تشغيل الآية عبر الإنترنت. تحقق من الاتصال أو استخدم الوضع الذكي بدون نت."
                            }
                        }
                    )
                }
            } else {
                isBuffering = false
                isPlaying = true
                onSpeakSmartFallback(ayahObj.textAr) {
                    advanceAfterAyah(targetAyahNum, token)
                }
            }
        }
    }
    playAyahRef.value = startAyahPlayback

    val triggerPlayFrom: (Int) -> Unit = { ayahNum ->
        onStopSurahAudio()
        onStopSpeaking()
        player.stop()
        currentRepeatDone = 0
        val newToken = ++sessionCounter
        isPlaying = true
        startAyahPlayback(ayahNum.coerceIn(1, loadedAyahs.size.coerceAtLeast(1)), newToken)
    }

    val filteredSurahs = remember(surahs, surahSearchQuery) {
        if (surahSearchQuery.isBlank()) surahs
        else surahs.filter {
            it.nameAr.contains(surahSearchQuery, ignoreCase = true) ||
                it.nameEn.contains(surahSearchQuery, ignoreCase = true) ||
                it.number.toString() == surahSearchQuery.trim()
        }
    }

    val filteredQaris = remember(orderedQaris, qariSearchQuery) {
        if (qariSearchQuery.isBlank()) orderedQaris
        else orderedQaris.filter {
            it.nameAr.contains(qariSearchQuery, ignoreCase = true) ||
                it.nameEn.contains(qariSearchQuery, ignoreCase = true)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("smart_recitation_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Header & Controls
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    stopAll()
                                    onBack()
                                },
                                modifier = Modifier.testTag("smart_recitation_back_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "الرجوع",
                                    tint = GoldAccent
                                )
                            }
                            IconButton(
                                onClick = { showSmartControls = !showSmartControls },
                                modifier = Modifier.testTag("smart_recitation_settings_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = "إعدادات التكرار والحفظ",
                                    tint = if (showSmartControls) EmeraldLight else GoldAccent
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.GraphicEq,
                                    contentDescription = null,
                                    tint = EmeraldLight,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "التلاوة الذكية",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "آية بآية بالإنترنت • أصوات قراء القرآن",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Mode Toggle: Online Real Qari Voices vs Smart Offline TTS
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = onlineMode,
                                onClick = {
                                    if (!onlineMode) {
                                        stopAll()
                                        onlineMode = true
                                        errorMessage = null
                                    }
                                },
                                leadingIcon = {
                                    Icon(Icons.Filled.Wifi, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = {
                                    Text("بالإنترنت (أصوات القراء)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldLight.copy(alpha = 0.2f),
                                    selectedLabelColor = EmeraldLight,
                                    selectedLeadingIconColor = EmeraldLight
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("smart_mode_online_chip")
                            )
                            FilterChip(
                                selected = !onlineMode,
                                onClick = {
                                    if (onlineMode) {
                                        stopAll()
                                        onlineMode = false
                                        errorMessage = null
                                    }
                                },
                                leadingIcon = {
                                    Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = {
                                    Text("القارئ الذكي بدون نت", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldAccent.copy(alpha = 0.2f),
                                    selectedLabelColor = GoldAccent,
                                    selectedLeadingIconColor = GoldAccent
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("smart_mode_offline_chip")
                            )
                        }
                    }

                    // Surah & Qari Quick Pickers
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                onClick = { showSurahSheet = true },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("smart_pick_surah_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("السورة", fontSize = 9.5.sp, color = GoldAccent)
                                        Text(
                                            text = DigitFormatter.format("${activeSurah.number}. ${activeSurah.nameAr}", digitType),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = GoldAccent)
                                }
                            }

                            Surface(
                                onClick = { showQariSheet = true },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, EmeraldLight.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .weight(1.25f)
                                    .heightIn(min = 48.dp)
                                    .testTag("smart_pick_qari_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("القارئ (${orderedQaris.size})", fontSize = 9.5.sp, color = EmeraldLight)
                                        Text(
                                            text = activeQari.nameAr,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = EmeraldLight)
                                }
                            }
                        }
                    }

                    // Horizontal Qari Carousel from تلاوة القرآن الكريم
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(orderedQaris.take(12), key = { it.id }) { qari ->
                            val isSelected = qari.id == activeQari.id
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    activeQari = qari
                                    onSelectQari(qari)
                                    if (isPlaying) triggerPlayFrom(activeAyahNumber)
                                },
                                label = { Text(qari.nameAr, fontSize = 11.sp, maxLines = 1) },
                                leadingIcon = if (isSelected) {
                                    { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                                } else null,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("smart_qari_chip_${qari.id}")
                            )
                        }
                    }

                    // Collapsible Smart Memorization Panel
                    AnimatedVisibility(visible = showSmartControls) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            border = BorderStroke(0.9.dp, GoldAccent.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Repeat per ayah
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("تكرار الآية:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            listOf(1, 2, 3, 5, 7).forEach { rep ->
                                                FilterChip(
                                                    selected = repeatPerAyah == rep,
                                                    onClick = { repeatPerAyah = rep },
                                                    label = { Text(DigitFormatter.format("×$rep", digitType), fontSize = 11.sp) }
                                                )
                                            }
                                        }
                                    }

                                    // Speed & Pause Gap
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("السرعة:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            listOf(0.75f, 1.0f, 1.25f, 1.5f).forEach { spd ->
                                                FilterChip(
                                                    selected = playbackSpeed == spd,
                                                    onClick = {
                                                        playbackSpeed = spd
                                                        player.setSpeed(spd)
                                                    },
                                                    label = { Text("${spd}x", fontSize = 11.sp) }
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("سكتة بين الآيات:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            listOf(0, 2, 4).forEach { sec ->
                                                FilterChip(
                                                    selected = pauseSeconds == sec,
                                                    onClick = { pauseSeconds = sec },
                                                    label = { Text(DigitFormatter.format("$sec ث", digitType), fontSize = 11.sp) }
                                                )
                                            }
                                        }
                                    }

                                    // Range pickers (From -> To) + Loop Range
                                    val maxAyah = loadedAyahs.size.coerceAtLeast(1)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("من:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            IconButton(onClick = { rangeStartAyah = (rangeStartAyah - 1).coerceAtLeast(1) }) {
                                                Icon(Icons.Filled.Remove, contentDescription = "إنقاص البداية", modifier = Modifier.size(18.dp))
                                            }
                                            Text(DigitFormatter.format("$rangeStartAyah", digitType), fontSize = 13.sp, fontWeight = FontWeight.Black)
                                            IconButton(onClick = { rangeStartAyah = (rangeStartAyah + 1).coerceAtMost(rangeEndAyah) }) {
                                                Icon(Icons.Filled.Add, contentDescription = "زيادة البداية", modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("إلى:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            IconButton(onClick = { rangeEndAyah = (rangeEndAyah - 1).coerceAtLeast(rangeStartAyah) }) {
                                                Icon(Icons.Filled.Remove, contentDescription = "إنقاص النهاية", modifier = Modifier.size(18.dp))
                                            }
                                            Text(DigitFormatter.format("$rangeEndAyah", digitType), fontSize = 13.sp, fontWeight = FontWeight.Black)
                                            IconButton(onClick = { rangeEndAyah = (rangeEndAyah + 1).coerceAtMost(maxAyah) }) {
                                                Icon(Icons.Filled.Add, contentDescription = "زيادة النهاية", modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text("تكرار النطاق للحفظ", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                            Switch(checked = loopRange, onCheckedChange = { loopRange = it })
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(onClick = { fontSizeSp = (fontSizeSp - 2).coerceAtLeast(16) }) {
                                                Icon(Icons.Filled.TextDecrease, contentDescription = "تصغير الخط", modifier = Modifier.size(18.dp))
                                            }
                                            IconButton(onClick = { fontSizeSp = (fontSizeSp + 2).coerceAtMost(36) }) {
                                                Icon(Icons.Filled.TextIncrease, contentDescription = "تكبير الخط", modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = GoldAccent.copy(alpha = 0.25f), thickness = 1.dp)

            // Error / Retry Banner if online streaming failed
            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    color = Color(0xFF3E1C1C),
                    border = BorderStroke(1.dp, Color(0xFFFCA5A5).copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(errorMessage!!, fontSize = 12.sp, color = Color.White, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { triggerPlayFrom(activeAyahNumber) },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Text("إعادة المحاولة", fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    onlineMode = false
                                    errorMessage = null
                                    triggerPlayFrom(activeAyahNumber)
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Text("تشغيل بدون نت", fontSize = 12.sp, color = GoldAccent)
                            }
                        }
                    }
                }
            }

            // Ayahs List
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (isLoadingAyahs) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = GoldAccent)
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(loadedAyahs, key = { _, a -> a.numberInSurah }) { _, ayah ->
                            val isActive = ayah.numberInSurah == activeAyahNumber
                            val inRange = ayah.numberInSurah in rangeStartAyah..rangeEndAyah
                            Surface(
                                onClick = { triggerPlayFrom(ayah.numberInSurah) },
                                shape = RoundedCornerShape(16.dp),
                                color = if (isActive) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(
                                    width = if (isActive) 1.6.dp else 0.8.dp,
                                    color = when {
                                        isActive -> GoldAccent
                                        inRange -> EmeraldLight.copy(alpha = 0.3f)
                                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("smart_ayah_card_${ayah.numberInSurah}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (isActive && isBuffering) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(16.dp),
                                                    strokeWidth = 2.dp,
                                                    color = GoldAccent
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = if (isActive && isPlaying) Icons.Filled.GraphicEq else Icons.Filled.PlayCircleOutline,
                                                    contentDescription = "تشغيل الآية",
                                                    tint = if (isActive) GoldAccent else EmeraldLight,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            if (isActive && isPlaying && repeatPerAyah > 1) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = GoldAccent.copy(alpha = 0.2f)
                                                ) {
                                                    Text(
                                                        text = DigitFormatter.format("تكرار ${currentRepeatDone + 1}/$repeatPerAyah", digitType),
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = GoldAccent,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            if (isActive && isWaitingPause) {
                                                Text("وقفة للترديد...", fontSize = 10.5.sp, color = EmeraldLight)
                                            }
                                        }

                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .background(if (isActive) GoldAccent else MaterialTheme.colorScheme.surfaceVariant)
                                                .border(1.dp, GoldAccent.copy(alpha = 0.6f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = DigitFormatter.format("${ayah.numberInSurah}", digitType),
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Black,
                                                color = if (isActive) Color.Black else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }

                                    Text(
                                        text = ayah.textAr,
                                        fontFamily = readerFontFamily,
                                        fontSize = fontSizeSp.sp,
                                        lineHeight = (fontSizeSp * 1.75f).sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Sticky Bottom Smart Transport Controls
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.surface,
                                    EmeraldLight.copy(alpha = 0.08f),
                                    MaterialTheme.colorScheme.surface
                                )
                            )
                        )
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    val prev = (activeAyahNumber - 1).coerceAtLeast(1)
                                    triggerPlayFrom(prev)
                                },
                                modifier = Modifier.testTag("smart_prev_ayah_btn")
                            ) {
                                Icon(Icons.Filled.SkipNext, contentDescription = "الآية السابقة")
                            }

                            FilledIconButton(
                                onClick = {
                                    if (isPlaying) {
                                        stopAll()
                                    } else {
                                        triggerPlayFrom(activeAyahNumber)
                                    }
                                },
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = GoldAccent,
                                    contentColor = Color.Black
                                ),
                                modifier = Modifier.testTag("smart_play_pause_btn")
                            ) {
                                if (isBuffering) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.Black
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                        contentDescription = if (isPlaying) "إيقاف" else "تشغيل"
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    val next = (activeAyahNumber + 1).coerceAtMost(loadedAyahs.size.coerceAtLeast(1))
                                    triggerPlayFrom(next)
                                },
                                modifier = Modifier.testTag("smart_next_ayah_btn")
                            ) {
                                Icon(Icons.Filled.SkipPrevious, contentDescription = "الآية التالية")
                            }
                        }

                        Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                            Text(
                                text = DigitFormatter.format("سورة ${activeSurah.nameAr} • آية $activeAyahNumber", digitType),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (onlineMode) "${activeQari.nameAr} • بالإنترنت" else "القارئ الذكي بدون نت",
                                fontSize = 11.sp,
                                color = if (onlineMode) EmeraldLight else GoldAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal Bottom Sheet: All Qaris from تلاوة القرآن الكريم
    if (showQariSheet) {
        ModalBottomSheet(onDismissRequest = { showQariSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = DigitFormatter.format("اختر صوت القارئ (${orderedQaris.size})", digitType),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = qariSearchQuery,
                    onValueChange = { qariSearchQuery = it },
                    placeholder = { Text("ابحث عن قارئ...", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredQaris, key = { it.id }) { qari ->
                        val isSelected = qari.id == activeQari.id
                        val hasPerAyah = QuranRiwayahsDataset.getEveryAyahBaseUrl(qari.id) != null
                        Surface(
                            onClick = {
                                activeQari = qari
                                onSelectQari(qari)
                                showQariSheet = false
                                if (isPlaying) triggerPlayFrom(activeAyahNumber)
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) EmeraldLight.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, if (isSelected) EmeraldLight else Color.Transparent),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (hasPerAyah) EmeraldLight.copy(alpha = 0.18f) else GoldAccent.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = if (hasPerAyah) "إنترنت آية بآية" else "ذكي",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (hasPerAyah) EmeraldLight else GoldAccent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                                    Text(qari.nameAr, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = QuranRiwayahsDataset.getRiwayah(qari.riwayahId).nameAr,
                                        fontSize = 10.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Bottom Sheet: Surah Picker
    if (showSurahSheet) {
        ModalBottomSheet(onDismissRequest = { showSurahSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "اختر السورة للتلاوة الذكية",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = surahSearchQuery,
                    onValueChange = { surahSearchQuery = it },
                    placeholder = { Text("ابحث باسم السورة أو رقمها...", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredSurahs, key = { it.number }) { surah ->
                        val isSelected = surah.number == activeSurah.number
                        Surface(
                            onClick = {
                                activeSurah = surah
                                showSurahSheet = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) GoldAccent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, if (isSelected) GoldAccent else Color.Transparent),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = DigitFormatter.format("${surah.versesCount} آية • ${surah.revelationType}", digitType),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = DigitFormatter.format("${surah.number}. سورة ${surah.nameAr}", digitType),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
