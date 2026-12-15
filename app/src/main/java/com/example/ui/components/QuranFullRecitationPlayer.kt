package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppPreferences
import com.example.data.models.Ayah
import com.example.data.models.Qari
import com.example.data.models.ReaderFontsCatalog
import com.example.data.models.Surah
import com.example.data.services.DigitFormatter
import com.example.data.services.PlaybackState
import com.example.data.services.QuranSyncEngine
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranFullRecitationPlayerDialog(
    initialSurah: Surah,
    allSurahs: List<Surah>,
    availableQaris: List<Qari>,
    selectedQari: Qari,
    currentRiwayahName: String,
    playbackState: PlaybackState,
    digitType: String = "western",
    appPreferences: AppPreferences? = null,
    onLoadAyahs: suspend (Int) -> List<Ayah>,
    onSelectQari: (Qari) -> Unit,
    onPlaySurah: (Surah, Qari) -> Unit,
    onTogglePlayPause: () -> Unit,
    onCycleSpeed: () -> Unit = {},
    onToggleLoop: () -> Unit = {},
    onSeekTo: (Int) -> Unit = {},
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        QuranFullRecitationPlayerScreen(
            initialSurah = initialSurah,
            allSurahs = allSurahs,
            availableQaris = availableQaris,
            selectedQari = selectedQari,
            currentRiwayahName = currentRiwayahName,
            playbackState = playbackState,
            digitType = digitType,
            appPreferences = appPreferences,
            onLoadAyahs = onLoadAyahs,
            onSelectQari = onSelectQari,
            onPlaySurah = onPlaySurah,
            onTogglePlayPause = onTogglePlayPause,
            onCycleSpeed = onCycleSpeed,
            onToggleLoop = onToggleLoop,
            onSeekTo = onSeekTo,
            onDismiss = onDismiss
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranFullRecitationPlayerScreen(
    initialSurah: Surah,
    allSurahs: List<Surah>,
    availableQaris: List<Qari>,
    selectedQari: Qari,
    currentRiwayahName: String,
    playbackState: PlaybackState,
    digitType: String = "western",
    appPreferences: AppPreferences? = null,
    onLoadAyahs: suspend (Int) -> List<Ayah>,
    onSelectQari: (Qari) -> Unit,
    onPlaySurah: (Surah, Qari) -> Unit,
    onTogglePlayPause: () -> Unit,
    onCycleSpeed: () -> Unit = {},
    onToggleLoop: () -> Unit = {},
    onSeekTo: (Int) -> Unit = {},
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onDismiss)

    var localBgId by remember { mutableStateOf("emerald_lantern") }
    var localCustomBgPath by remember { mutableStateOf("") }
    var localFontDelta by remember { mutableIntStateOf(0) }

    val prefBgId by (appPreferences?.quranPlayerBackgroundId ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow("emerald_lantern")
    }).collectAsStateWithLifecycle()
    val prefCustomBgPath by (appPreferences?.quranPlayerCustomBgPath ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow("")
    }).collectAsStateWithLifecycle()
    val prefFontId by (appPreferences?.readerFontFamily ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(ReaderFontsCatalog.DEFAULT_FONT_ID)
    }).collectAsStateWithLifecycle()
    val prefFontDelta by (appPreferences?.readerFontSizeDelta ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(0)
    }).collectAsStateWithLifecycle()

    val backgroundId = if (appPreferences != null) prefBgId else localBgId
    val customBgPath = if (appPreferences != null) prefCustomBgPath else localCustomBgPath
    val fontSizeDelta = if (appPreferences != null) prefFontDelta else localFontDelta
    val readerFontFamily = remember(prefFontId) { ReaderFontsCatalog.resolveFontFamily(prefFontId) }

    // Active surah follows PlaybackState.surahNumber or falls back to initialSurah
    var activeSurah by remember(initialSurah.number) { mutableStateOf(initialSurah) }
    LaunchedEffect(playbackState.surahNumber) {
        if (playbackState.surahNumber in 1..114) {
            allSurahs.find { it.number == playbackState.surahNumber }?.let { activeSurah = it }
        }
    }

    var ayahs by remember(activeSurah.number) { mutableStateOf<List<Ayah>>(emptyList()) }
    var isLoadingAyahs by remember(activeSurah.number) { mutableStateOf(true) }
    var showBackgroundSheet by remember { mutableStateOf(false) }
    var showQariSheet by remember { mutableStateOf(false) }

    LaunchedEffect(activeSurah.number) {
        isLoadingAyahs = true
        ayahs = onLoadAyahs(activeSurah.number)
        isLoadingAyahs = false
    }

    val isSameSurahPlayback = playbackState.surahNumber == 0 || playbackState.surahNumber == activeSurah.number
    val syncSnapshot by remember(
        activeSurah.number,
        ayahs,
        isSameSurahPlayback,
        playbackState.currentPositionMs,
        playbackState.durationMs,
        playbackState.activeAyahNumber,
        playbackState.ayahPositionMs,
        playbackState.ayahDurationMs,
        playbackState.verseTimings
    ) {
        derivedStateOf {
            QuranSyncEngine.resolveSyncSnapshot(
                surahNumber = activeSurah.number,
                ayahs = ayahs,
                positionMs = if (isSameSurahPlayback) playbackState.currentPositionMs else 0,
                durationMs = if (isSameSurahPlayback) playbackState.durationMs else 0,
                activeAyahNumber = if (isSameSurahPlayback) playbackState.activeAyahNumber else 0,
                ayahPositionMs = if (isSameSurahPlayback) playbackState.ayahPositionMs else 0,
                ayahDurationMs = if (isSameSurahPlayback) playbackState.ayahDurationMs else 0,
                verseTimings = if (isSameSurahPlayback) playbackState.verseTimings else emptyList()
            )
        }
    }

    val surahIdx = remember(activeSurah.number, allSurahs) {
        allSurahs.indexOfFirst { it.number == activeSurah.number }.coerceAtLeast(0)
    }
    val hasPrevSurah = surahIdx > 0
    val hasNextSurah = surahIdx < allSurahs.lastIndex

    val playTargetSurah: (Surah, Qari) -> Unit = { targetSurah, targetQari ->
        activeSurah = targetSurah
        onPlaySurah(targetSurah, targetQari)
    }

    val increaseFont: () -> Unit = {
        if (appPreferences != null) appPreferences.setReaderFontSizeDelta(fontSizeDelta + 2)
        else localFontDelta = (localFontDelta + 2).coerceIn(-4, 12)
    }
    val decreaseFont: () -> Unit = {
        if (appPreferences != null) appPreferences.setReaderFontSizeDelta(fontSizeDelta - 2)
        else localFontDelta = (localFontDelta - 2).coerceIn(-4, 12)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("quran_full_recitation_player")
    ) {
        // Atmospheric Starry Lantern / Custom Wallpaper Backdrop
        ReaderBackdropLayer(
            backgroundId = backgroundId,
            customBgPath = customBgPath,
            scrimAlpha = 0.24f,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Controls + Glowing Golden Surah Header (Top-Right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Left Action Controls: Close, Background Switcher, Zoom
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.40f))
                            .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                            .testTag("quran_player_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "إغلاق المشغل",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = { showBackgroundSheet = true },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.40f))
                            .border(1.dp, GoldAccent.copy(alpha = 0.50f), CircleShape)
                            .testTag("quran_player_bg_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Wallpaper,
                            contentDescription = "تغيير خلفية المشغل",
                            tint = GoldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Surface(
                        onClick = decreaseFont,
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Black.copy(alpha = 0.40f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                        modifier = Modifier.heightIn(min = 38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                            Text("A-", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Surface(
                        onClick = increaseFont,
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Black.copy(alpha = 0.40f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                        modifier = Modifier.heightIn(min = 38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                            Text("A+", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Top-Right Glowing Golden Title (matches reference screenshot)
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 10.dp)
                ) {
                    Text(
                        text = "تلاوة سورة ${activeSurah.nameAr}",
                        style = TextStyle(
                            fontFamily = readerFontFamily,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFDE047),
                            textAlign = TextAlign.End,
                            shadow = Shadow(
                                color = Color(0xFFF59E0B).copy(alpha = 0.85f),
                                offset = Offset(0f, 1f),
                                blurRadius = 18f
                            )
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (playbackState.isOfflinePlayback) "$currentRiwayahName • بدون نت ✓" else currentRiwayahName,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (playbackState.isOfflinePlayback) EmeraldLight else Color.White.copy(alpha = 0.84f),
                        textAlign = TextAlign.End
                    )
                }
            }

            // Center Stage: Synchronized Luminous Quran Ayah Text + Word-by-Word Recitation Highlight
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isLoadingAyahs) {
                    CircularProgressIndicator(color = GoldAccent)
                } else {
                    val ayahDisplayText = DigitFormatter.format(syncSnapshot.displayText, digitType)
                    val baseFont = if (ayahDisplayText.length > 140) 22 else 29
                    val finalFont = (baseFont + fontSizeDelta).coerceIn(16, 42)
                    val scrollState = rememberScrollState()

                    LaunchedEffect(syncSnapshot.ayahIndex, syncSnapshot.isBasmalah, activeSurah.number) {
                        scrollState.scrollTo(0)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(scrollState),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        HighlightedArabicText(
                            text = ayahDisplayText,
                            activeStart = syncSnapshot.activeWordStart,
                            activeEnd = syncSnapshot.activeWordEnd,
                            fontSize = finalFont.sp,
                            lineHeight = (finalFont + 20).sp,
                            textAlign = TextAlign.Center,
                            glowEffect = true,
                            fontFamily = readerFontFamily,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quran_player_synced_ayah_text")
                        )

                        Text(
                            text = DigitFormatter.format(
                                "سورة ${activeSurah.nameAr} • ${activeSurah.revelationType}",
                                digitType
                            ),
                            fontSize = 13.5.sp,
                            color = Color.White.copy(alpha = 0.86f),
                            fontWeight = FontWeight.Medium
                        )

                        if (!playbackState.errorMessage.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF3F1D1D).copy(alpha = 0.88f),
                                border = BorderStroke(1.dp, Color(0xFFFCA5A5).copy(alpha = 0.55f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = playbackState.errorMessage!!,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center
                                    )
                                    TextButton(onClick = { playTargetSurah(activeSurah, selectedQari) }) {
                                        Text("إعادة المحاولة", color = GoldAccent, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Dark Translucent Transport Bar (matches reference screenshot)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.72f),
                                Color.Black.copy(alpha = 0.94f)
                            )
                        )
                    )
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Smooth Audio Seek Progress Bar when duration is available
                if (playbackState.durationMs > 0) {
                    val progress = (playbackState.currentPositionMs.toFloat() / playbackState.durationMs.toFloat())
                        .coerceIn(0f, 1f)
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Slider(
                            value = progress,
                            onValueChange = { fraction ->
                                onSeekTo((fraction * playbackState.durationMs).toInt())
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = GoldAccent,
                                activeTrackColor = GoldAccent,
                                inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(26.dp)
                        )
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = DigitFormatter.format(formatDurationMs(playbackState.currentPositionMs), digitType),
                                    color = Color.White.copy(alpha = 0.78f),
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = DigitFormatter.format(formatDurationMs(playbackState.durationMs), digitType),
                                    color = Color.White.copy(alpha = 0.78f),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                // Transport Bar Row (LTR matching screenshot: Repeat+count | Prev | Play/Pause | Next | Speed)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Repeat / Loop Toggle + Surah Ayah Count badge
                        Surface(
                            onClick = onToggleLoop,
                            color = Color.Transparent,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("quran_player_loop_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Icon(
                                    imageVector = if (playbackState.isLooping) Icons.Filled.RepeatOne else Icons.Filled.Repeat,
                                    contentDescription = if (playbackState.isLooping) "تكرار السورة مفعل" else "تفعيل تكرار السورة",
                                    tint = if (playbackState.isLooping) GoldAccent else Color.White,
                                    modifier = Modifier.size(23.dp)
                                )
                                Text(
                                    text = DigitFormatter.format("${activeSurah.versesCount}", digitType),
                                    color = if (playbackState.isLooping) GoldAccent else Color.White.copy(alpha = 0.86f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Previous Surah
                        IconButton(
                            onClick = {
                                if (hasPrevSurah) {
                                    playTargetSurah(allSurahs[surahIdx - 1], selectedQari)
                                } else {
                                    onSeekTo(0)
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("quran_player_prev_surah_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SkipPrevious,
                                contentDescription = "السورة السابقة",
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        // Main Play / Pause Button
                        IconButton(
                            onClick = {
                                val sameSurahLoaded = playbackState.surahNumber == activeSurah.number &&
                                    (playbackState.isPlaying || playbackState.isBuffering || playbackState.currentUrl.isNotBlank())
                                if (sameSurahLoaded) {
                                    onTogglePlayPause()
                                } else {
                                    playTargetSurah(activeSurah, selectedQari)
                                }
                            },
                            modifier = Modifier
                                .size(58.dp)
                                .testTag("quran_player_play_pause_btn")
                        ) {
                            if (playbackState.isBuffering) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(30.dp),
                                    strokeWidth = 2.5.dp,
                                    color = Color.White
                                )
                            } else {
                                val isActivePlaying = playbackState.isPlaying &&
                                    (playbackState.surahNumber == 0 || playbackState.surahNumber == activeSurah.number)
                                Icon(
                                    imageVector = if (isActivePlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (isActivePlaying) "إيقاف مؤقت" else "تشغيل التلاوة",
                                    tint = Color.White,
                                    modifier = Modifier.size(44.dp)
                                )
                            }
                        }

                        // Next Surah
                        IconButton(
                            onClick = {
                                if (hasNextSurah) {
                                    playTargetSurah(allSurahs[surahIdx + 1], selectedQari)
                                }
                            },
                            enabled = hasNextSurah,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("quran_player_next_surah_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SkipNext,
                                contentDescription = "السورة التالية",
                                tint = Color.White.copy(alpha = if (hasNextSurah) 1f else 0.35f),
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        // Playback Speed Button (1.0x)
                        Surface(
                            onClick = onCycleSpeed,
                            color = Color.Transparent,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("quran_player_speed_btn")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Text(
                                    text = DigitFormatter.format("${playbackState.playbackSpeed}x", digitType),
                                    color = if (playbackState.playbackSpeed != 1.0f) GoldAccent else Color.White,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Bottom Row: Qari Selector Chip (like "حمد الدريهم ▲")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showQariSheet = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("quran_player_qari_chip"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = selectedQari.nameAr,
                                color = Color.White,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Filled.ArrowDropUp,
                                contentDescription = "اختيار القارئ",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }

        if (showBackgroundSheet) {
            BackgroundSelectorBottomSheet(
                selectedBackgroundId = backgroundId,
                customBgPath = customBgPath,
                onSelectBackground = { id ->
                    if (appPreferences != null) appPreferences.setQuranPlayerBackgroundId(id)
                    else localBgId = id
                },
                onCustomPhotoPicked = { path ->
                    if (appPreferences != null) appPreferences.setQuranPlayerCustomBgPath(path)
                    else {
                        localCustomBgPath = path
                        localBgId = com.example.data.models.ReaderBackgroundsCatalog.CUSTOM_PHOTO_ID
                    }
                },
                onDismiss = { showBackgroundSheet = false }
            )
        }

        if (showQariSheet) {
            ModalBottomSheet(
                onDismissRequest = { showQariSheet = false },
                containerColor = Color(0xFF14181C),
                contentColor = Color.White
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "اختر قارئ التلاوة",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GoldAccent,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(availableQaris, key = { it.id }) { qari ->
                            val isSelected = qari.id == selectedQari.id
                            Surface(
                                onClick = {
                                    onSelectQari(qari)
                                    playTargetSurah(activeSurah, qari)
                                    showQariSheet = false
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) GoldAccent.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.06f),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) GoldAccent else Color.White.copy(alpha = 0.14f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isSelected) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = "محدد", tint = GoldAccent)
                                    } else {
                                        Spacer(modifier = Modifier.size(20.dp))
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = qari.nameAr,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) GoldAccent else Color.White
                                        )
                                        Text(
                                            text = com.example.data.local.QuranRiwayahsDataset.getRiwayah(qari.riwayahId).nameAr,
                                            fontSize = 11.sp,
                                            color = Color.White.copy(alpha = 0.65f),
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
        }
    }
}

private fun formatDurationMs(ms: Int): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}
