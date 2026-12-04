package com.example.ui.components

import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppPreferences
import com.example.data.models.*
import com.example.data.services.BackgroundReaderController
import com.example.data.services.BackgroundReaderUiState
import com.example.data.services.DigitFormatter
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

@Composable
fun UnifiedContentReaderScreen(
    items: List<ReaderPlayableItem>,
    initialIndex: Int = 0,
    digitType: String = "western",
    appPreferences: AppPreferences,
    readerController: BackgroundReaderController,
    onBack: () -> Unit,
    onOpenListView: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val vibrator = remember { context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as? Vibrator }

    val playbackState by readerController.state.collectAsStateWithLifecycle()
    val isImmersiveMode by appPreferences.readerImmersiveMode.collectAsStateWithLifecycle()
    val selectedBackgroundId by appPreferences.readerBackgroundId.collectAsStateWithLifecycle()
    val customBgPath by appPreferences.readerCustomBgPath.collectAsStateWithLifecycle()

    var showVoiceSheet by remember { mutableStateOf(false) }
    var showBackgroundSheet by remember { mutableStateOf(false) }
    var copiedNotice by remember { mutableStateOf(false) }
    val manualRepeatCounts = remember { mutableStateMapOf<String, Int>() }

    // Synchronize queue when caller opens this list
    val queueKey = remember(items) { items.joinToString("|") { it.id } }
    LaunchedEffect(queueKey, initialIndex) {
        val currentQueueKey = playbackState.queue.joinToString("|") { it.id }
        if (currentQueueKey != queueKey || playbackState.currentIndex != initialIndex) {
            readerController.openQueue(items, startIndex = initialIndex, autoPlay = false)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            readerController.onUiScreenDisposed()
        }
    }

    BackHandler {
        if (isImmersiveMode) {
            appPreferences.setReaderImmersiveMode(false)
        } else {
            readerController.onUiScreenDisposed()
            onBack()
        }
    }

    val activeItem = playbackState.currentItem ?: items.getOrNull(initialIndex) ?: return
    val voice = remember(playbackState.selectedVoiceId) {
        ReaderVoicesCatalog.getVoiceById(playbackState.selectedVoiceId)
    }

    val onShareItem: () -> Unit = {
        val payload = DigitFormatter.format(
            buildString {
                if (activeItem.titleAr.isNotBlank()) append(activeItem.titleAr).append("\n\n")
                append(activeItem.sharePayload)
                if (activeItem.citationAr.isNotBlank()) append("\n\n").append(activeItem.citationAr)
            },
            digitType
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, activeItem.categoryTitleAr)
            putExtra(Intent.EXTRA_TEXT, payload)
        }
        context.startActivity(Intent.createChooser(shareIntent, "مشاركة"))
    }

    val onCopyItem: () -> Unit = {
        clipboardManager.setText(AnnotatedString(DigitFormatter.format(activeItem.textAr, digitType)))
        copiedNotice = true
    }

    LaunchedEffect(activeItem.id) {
        copiedNotice = false
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("unified_content_reader_screen")
    ) {
        AnimatedContent(targetState = isImmersiveMode, label = "reader_mode_transition") { immersive ->
            if (immersive) {
                ImmersiveFullscreenPlayerView(
                    item = activeItem,
                    state = playbackState,
                    voice = voice,
                    backgroundId = selectedBackgroundId,
                    customBgPath = customBgPath,
                    digitType = digitType,
                    onTogglePlayPause = { readerController.togglePlayPause() },
                    onNextItem = { readerController.nextItem() },
                    onPrevItem = { readerController.previousItem() },
                    onCycleRepeat = { readerController.cycleRepeatTarget() },
                    onCycleSpeed = { readerController.cycleSpeed() },
                    onOpenVoiceSheet = { showVoiceSheet = true },
                    onOpenBackgroundSheet = { showBackgroundSheet = true },
                    onToggleBackgroundPlay = {
                        readerController.setBackgroundPlayEnabled(!playbackState.backgroundPlayEnabled)
                    },
                    onCollapseToSheet = { appPreferences.setReaderImmersiveMode(false) },
                    onBack = {
                        appPreferences.setReaderImmersiveMode(false)
                        readerController.onUiScreenDisposed()
                        onBack()
                    }
                )
            } else {
                SheetCardReaderView(
                    item = activeItem,
                    state = playbackState,
                    voice = voice,
                    backgroundId = selectedBackgroundId,
                    customBgPath = customBgPath,
                    digitType = digitType,
                    copiedNotice = copiedNotice,
                    manualCount = manualRepeatCounts[activeItem.id] ?: 0,
                    onIncrementManualCount = {
                        val next = (manualRepeatCounts[activeItem.id] ?: 0) + 1
                        manualRepeatCounts[activeItem.id] = next
                        vibrateGentle(vibrator, done = next >= activeItem.targetRepeat)
                    },
                    onResetManualCount = { manualRepeatCounts[activeItem.id] = 0 },
                    onTogglePlayPause = { readerController.togglePlayPause() },
                    onRestart = { readerController.restartCurrentItem() },
                    onNextItem = { readerController.nextItem() },
                    onPrevItem = { readerController.previousItem() },
                    onSelectIndex = { idx -> readerController.selectItemAtIndex(idx) },
                    onOpenVoiceSheet = { showVoiceSheet = true },
                    onOpenBackgroundSheet = { showBackgroundSheet = true },
                    onToggleBackgroundPlay = {
                        readerController.setBackgroundPlayEnabled(!playbackState.backgroundPlayEnabled)
                    },
                    onExpandImmersive = { appPreferences.setReaderImmersiveMode(true) },
                    onShare = onShareItem,
                    onCopy = onCopyItem,
                    onOpenListView = onOpenListView,
                    onBack = {
                        readerController.onUiScreenDisposed()
                        onBack()
                    }
                )
            }
        }

        if (showVoiceSheet) {
            VoiceSelectorBottomSheet(
                selectedVoiceId = playbackState.selectedVoiceId,
                playbackSpeed = playbackState.playbackSpeed,
                backgroundPlayEnabled = playbackState.backgroundPlayEnabled,
                digitType = digitType,
                onSelectVoice = { readerController.setVoice(it) },
                onSelectSpeed = { readerController.setSpeed(it) },
                onToggleBackgroundPlay = { readerController.setBackgroundPlayEnabled(it) },
                onDismiss = { showVoiceSheet = false }
            )
        }

        if (showBackgroundSheet) {
            BackgroundSelectorBottomSheet(
                selectedBackgroundId = selectedBackgroundId,
                customBgPath = customBgPath,
                onSelectBackground = { appPreferences.setReaderBackgroundId(it) },
                onCustomPhotoPicked = { appPreferences.setReaderCustomBgPath(it) },
                onDismiss = { showBackgroundSheet = false }
            )
        }
    }
}

@Composable
private fun SheetCardReaderView(
    item: ReaderPlayableItem,
    state: BackgroundReaderUiState,
    voice: ReaderVoiceProfile,
    backgroundId: String,
    customBgPath: String,
    digitType: String,
    copiedNotice: Boolean,
    manualCount: Int,
    onIncrementManualCount: () -> Unit,
    onResetManualCount: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onRestart: () -> Unit,
    onNextItem: () -> Unit,
    onPrevItem: () -> Unit,
    onSelectIndex: (Int) -> Unit,
    onOpenVoiceSheet: () -> Unit,
    onOpenBackgroundSheet: () -> Unit,
    onToggleBackgroundPlay: () -> Unit,
    onExpandImmersive: () -> Unit,
    onShare: () -> Unit,
    onCopy: () -> Unit,
    onOpenListView: (() -> Unit)? = null,
    onBack: () -> Unit
) {
    val terracotta = Color(0xFFA05944)
    val terracottaDeep = Color(0xFF6B3E3A)
    val scrollState = rememberScrollState()

    LaunchedEffect(item.id) {
        scrollState.scrollTo(0)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Subtle customized backdrop behind the sheet (visible around margins / header)
        ReaderBackdropLayer(
            backgroundId = backgroundId,
            customBgPath = customBgPath,
            scrimAlpha = 0.55f,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            terracotta.copy(alpha = 0.88f),
                            terracottaDeep.copy(alpha = 0.78f),
                            Color(0xFF0E0E10).copy(alpha = 0.85f)
                        )
                    )
                )
        ) {
            // Top Sheet Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Drag Handle Pill matching Screenshot 1
                Box(
                    modifier = Modifier
                        .width(68.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = 0.35f))
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.28f))
                                .testTag("sheet_reader_back")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                        }
                        IconButton(
                            onClick = onOpenBackgroundSheet,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.28f))
                                .testTag("sheet_reader_bg_button")
                        ) {
                            Icon(Icons.Filled.Wallpaper, contentDescription = "تغيير الخلفية", tint = Color.White)
                        }
                        IconButton(
                            onClick = onToggleBackgroundPlay,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    if (state.backgroundPlayEnabled) EmeraldLight.copy(alpha = 0.28f)
                                    else Color.Black.copy(alpha = 0.28f)
                                )
                                .testTag("sheet_reader_bg_play_toggle")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Headset,
                                contentDescription = "تشغيل في الخلفية",
                                tint = if (state.backgroundPlayEnabled) EmeraldLight else Color.White.copy(alpha = 0.65f)
                            )
                        }
                        IconButton(
                            onClick = onExpandImmersive,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.28f))
                                .testTag("sheet_reader_expand_immersive")
                        ) {
                            Icon(Icons.Filled.OpenInFull, contentDescription = "عرض ملء الشاشة", tint = GoldAccent)
                        }
                        if (onOpenListView != null) {
                            IconButton(
                                onClick = onOpenListView,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.28f))
                                    .testTag("sheet_reader_open_list_view")
                            ) {
                                Icon(Icons.Filled.FormatListBulleted, contentDescription = "عرض القائمة", tint = Color.White)
                            }
                        }
                    }

                    Text(
                        text = item.categoryTitleAr,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 10.dp)
                    )
                }
            }

            // Item index strip when list has >1 item
            if (state.queue.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onNextItem) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("التالي", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Black.copy(alpha = 0.35f)
                    ) {
                        Text(
                            text = DigitFormatter.format("${state.currentIndex + 1} / ${state.queue.size}", digitType),
                            color = GoldAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    TextButton(onClick = onPrevItem) {
                        Text("السابق", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Dark Obsidian Reading Card (Screenshot 1)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF121213).copy(alpha = 0.94f),
                    border = BorderStroke(1.3.dp, terracotta.copy(alpha = 0.85f))
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(scrollState)
                                .padding(horizontal = 18.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Top Opening Line / Title in Gold (matching "أَعُوذُ بِاللَّهِ مِنَ الشَّيْطَانِ الرَّجِيمِ")
                            val bannerText = item.openingBannerAr.ifBlank { item.titleAr }
                            if (bannerText.isNotBlank()) {
                                Text(
                                    text = DigitFormatter.format(bannerText, digitType),
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFC8A035),
                                    textAlign = TextAlign.Center,
                                    lineHeight = 28.sp
                                )
                            }

                            // Main Arabic Content with Crimson Divine Highlights & Active Spoken Word Glow
                            val fullText = DigitFormatter.format(item.textAr, digitType)
                            val activeSegOffset = if (state.isPlaying && state.segments.isNotEmpty() && state.activeWordStart >= 0) {
                                val seg = state.currentSegmentText
                                val baseIdx = item.textAr.indexOf(seg).coerceAtLeast(0)
                                (baseIdx + state.activeWordStart) to (baseIdx + state.activeWordEnd)
                            } else {
                                -1 to -1
                            }

                            HighlightedArabicText(
                                text = fullText,
                                activeStart = activeSegOffset.first,
                                activeEnd = activeSegOffset.second,
                                fontSize = if (fullText.length > 500) 18.sp else 22.sp,
                                lineHeight = if (fullText.length > 500) 34.sp else 40.sp,
                                textAlign = if (fullText.length > 500) TextAlign.End else TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )

                            HorizontalDivider(
                                color = Color(0xFFC8A035).copy(alpha = 0.35f),
                                thickness = 0.8.dp,
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                            )

                            // Citation & Virtue Footer (Right-aligned like Screenshot 1)
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (item.citationAr.isNotBlank()) {
                                    Text(
                                        text = DigitFormatter.format(item.citationAr, digitType),
                                        fontSize = 13.5.sp,
                                        color = Color(0xFFCACACA),
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                if (item.virtueOrNoteAr.isNotBlank()) {
                                    Text(
                                        text = DigitFormatter.format(item.virtueOrNoteAr, digitType),
                                        fontSize = 13.5.sp,
                                        lineHeight = 22.sp,
                                        color = Color(0xFFC8A035),
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }

                        // Card Terracotta Action Footer ("مشاركة" | Floating Play | "التكرار") matching Screenshot 1
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 18.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(58.dp)
                                    .background(terracotta)
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Left: Share & Copy
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable(onClick = onShare)
                                            .padding(horizontal = 6.dp, vertical = 6.dp)
                                            .testTag("sheet_reader_share"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .background(Color.Black.copy(alpha = 0.25f))
                                                .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Filled.Share, contentDescription = "مشاركة", tint = Color.White, modifier = Modifier.size(16.dp))
                                        }
                                        Text("مشاركة", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }

                                    IconButton(onClick = onCopy, modifier = Modifier.size(38.dp)) {
                                        Icon(
                                            imageVector = if (copiedNotice) Icons.Filled.Check else Icons.Filled.ContentCopy,
                                            contentDescription = "نسخ",
                                            tint = if (copiedNotice) EmeraldLight else Color.White.copy(alpha = 0.85f),
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }

                                // Right: Repeat Counter ("التكرار") matching Screenshot 1
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(onClick = onIncrementManualCount)
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                        .testTag("sheet_reader_repeat_tap"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (manualCount > 0) {
                                        IconButton(onClick = onResetManualCount, modifier = Modifier.size(28.dp)) {
                                            Icon(Icons.Filled.RotateLeft, contentDescription = "تصفير", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.16f))
                                            .border(2.dp, Color.White.copy(alpha = 0.55f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val remaining = (item.targetRepeat - manualCount).coerceAtLeast(0)
                                        Text(
                                            text = if (remaining == 0 && item.targetRepeat > 0 && manualCount >= item.targetRepeat) "✓"
                                            else DigitFormatter.format("$remaining", digitType),
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    Text("التكرار", color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Center Floating Play/Pause Button overlapping notch
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .offset(y = (-24).dp)
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1A1A1C))
                                    .border(2.5.dp, Color(0xFF121213), CircleShape)
                                    .clickable(onClick = onTogglePlayPause)
                                    .testTag("sheet_reader_card_play"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (state.isBuffering) {
                                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = terracotta)
                                } else {
                                    Icon(
                                        imageVector = if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = if (state.isPlaying) "إيقاف مؤقت" else "تشغيل",
                                        tint = terracotta,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Docked Bottom Transport Bar matching Screenshot 1
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(top = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .background(terracotta)
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IconButton(onClick = onTogglePlayPause, modifier = Modifier.size(44.dp)) {
                                Icon(
                                    imageVector = if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = "تشغيل أو إيقاف",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            IconButton(onClick = onRestart, modifier = Modifier.size(44.dp)) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "إعادة",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        // Voice Picker Chip: "حمد الدريهم ▲"
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onOpenVoiceSheet)
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("sheet_reader_voice_chip"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = voice.shortChipNameAr,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.Filled.ArrowDropUp,
                                contentDescription = "تغيير القارئ",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // Center Floating Dark Circle -> Expand to Immersive Mode (Screenshots 2 & 4)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-22).dp)
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1A1A1C))
                            .border(2.dp, terracotta, CircleShape)
                            .clickable(onClick = onExpandImmersive)
                            .testTag("sheet_reader_center_immersive_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "الانتقال للعرض السينمائي",
                            tint = terracotta,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ImmersiveFullscreenPlayerView(
    item: ReaderPlayableItem,
    state: BackgroundReaderUiState,
    voice: ReaderVoiceProfile,
    backgroundId: String,
    customBgPath: String,
    digitType: String,
    onTogglePlayPause: () -> Unit,
    onNextItem: () -> Unit,
    onPrevItem: () -> Unit,
    onCycleRepeat: () -> Unit,
    onCycleSpeed: () -> Unit,
    onOpenVoiceSheet: () -> Unit,
    onOpenBackgroundSheet: () -> Unit,
    onToggleBackgroundPlay: () -> Unit,
    onCollapseToSheet: () -> Unit,
    onBack: () -> Unit
) {
    val preset = remember(backgroundId) { ReaderBackgroundsCatalog.getPresetOrDefault(backgroundId) }
    val glowColor = Color(preset.headerGlowColorHex)
    val segmentScroll = rememberScrollState()

    LaunchedEffect(item.id, state.currentSegmentIndex) {
        segmentScroll.scrollTo(0)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("immersive_fullscreen_player")
    ) {
        ReaderBackdropLayer(
            backgroundId = backgroundId,
            customBgPath = customBgPath,
            scrimAlpha = if (preset.type == ReaderBackgroundType.SOLID_DARK) 0f else 0.34f,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar: Subtle controls left + Glowing Title right (Screenshots 2 & 4)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.35f))
                            .testTag("immersive_back")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                    }
                    IconButton(
                        onClick = onOpenBackgroundSheet,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.35f))
                            .testTag("immersive_bg_picker")
                    ) {
                        Icon(Icons.Filled.Wallpaper, contentDescription = "تغيير الخلفية", tint = glowColor)
                    }
                    IconButton(
                        onClick = onToggleBackgroundPlay,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (state.backgroundPlayEnabled) EmeraldLight.copy(alpha = 0.25f)
                                else Color.Black.copy(alpha = 0.35f)
                            )
                            .testTag("immersive_bg_play_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Headset,
                            contentDescription = "تشغيل في الخلفية",
                            tint = if (state.backgroundPlayEnabled) EmeraldLight else Color.White.copy(alpha = 0.7f)
                        )
                    }
                    IconButton(
                        onClick = onCollapseToSheet,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.35f))
                            .testTag("immersive_collapse_sheet")
                    ) {
                        Icon(Icons.Filled.CloseFullscreen, contentDescription = "عرض البطاقة", tint = Color.White)
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 10.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = item.categoryTitleAr,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = glowColor,
                        textAlign = TextAlign.End,
                        lineHeight = 32.sp,
                        style = TextStyle(
                            shadow = Shadow(
                                color = glowColor.copy(alpha = 0.7f),
                                offset = Offset(0f, 0f),
                                blurRadius = 18f
                            )
                        )
                    )
                    if (item.titleAr.isNotBlank() && item.titleAr != item.categoryTitleAr) {
                        Text(
                            text = DigitFormatter.format(item.titleAr, digitType),
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.9f),
                            textAlign = TextAlign.End
                        )
                    }
                }
            }

            // Center Stage: Large Centered Glowing Arabic Text with Active Green Word Sync
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(segmentScroll),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val segmentText = DigitFormatter.format(state.currentSegmentText, digitType)
                    HighlightedArabicText(
                        text = segmentText,
                        activeStart = state.activeWordStart,
                        activeEnd = state.activeWordEnd,
                        fontSize = if (segmentText.length > 160) 22.sp else 27.sp,
                        lineHeight = if (segmentText.length > 160) 38.sp else 46.sp,
                        textAlign = TextAlign.Center,
                        glowEffect = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (state.segments.size > 1) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.Black.copy(alpha = 0.4f)
                        ) {
                            Text(
                                text = DigitFormatter.format(
                                    "جزء ${state.currentSegmentIndex + 1} من ${state.segments.size}",
                                    digitType
                                ),
                                fontSize = 11.5.sp,
                                color = GoldAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Bottom Overlay: Citation + Virtue + Unified Transport Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.65f),
                                Color.Black.copy(alpha = 0.88f)
                            )
                        )
                    )
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (item.citationAr.isNotBlank() || item.virtueOrNoteAr.isNotBlank()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (item.citationAr.isNotBlank()) {
                            Text(
                                text = DigitFormatter.format(item.citationAr, digitType),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.End
                            )
                        }
                        if (item.virtueOrNoteAr.isNotBlank()) {
                            Text(
                                text = DigitFormatter.format(item.virtueOrNoteAr, digitType),
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                color = Color.White.copy(alpha = 0.88f),
                                textAlign = TextAlign.End,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Transport Bar: Repeat | Prev | Play/Pause | Next | Speed
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Repeat Count Button
                        Surface(
                            onClick = onCycleRepeat,
                            color = Color.Transparent,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Icon(Icons.Filled.Repeat, contentDescription = "التكرار", tint = Color.White, modifier = Modifier.size(22.dp))
                                Text(
                                    text = DigitFormatter.format("${state.repeatTarget}", digitType),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        IconButton(onClick = onPrevItem, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Filled.SkipPrevious, contentDescription = "السابق", tint = Color.White, modifier = Modifier.size(34.dp))
                        }

                        IconButton(
                            onClick = onTogglePlayPause,
                            modifier = Modifier
                                .size(56.dp)
                                .testTag("immersive_play_pause")
                        ) {
                            if (state.isBuffering) {
                                CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.5.dp, color = Color.White)
                            } else {
                                Icon(
                                    imageVector = if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (state.isPlaying) "إيقاف" else "تشغيل",
                                    tint = Color.White,
                                    modifier = Modifier.size(42.dp)
                                )
                            }
                        }

                        IconButton(onClick = onNextItem, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Filled.SkipNext, contentDescription = "التالي", tint = Color.White, modifier = Modifier.size(34.dp))
                        }

                        // Speed Button
                        Surface(
                            onClick = onCycleSpeed,
                            color = Color.Transparent,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("immersive_speed_btn")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Text(
                                    text = DigitFormatter.format("${state.playbackSpeed}x", digitType),
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Bottom Voice Selector Row ("حمد الدريهم ▲") + Background chip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onOpenBackgroundSheet,
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.10f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.Wallpaper, contentDescription = null, tint = glowColor, modifier = Modifier.size(15.dp))
                                Text("الخلفية", color = Color.White.copy(alpha = 0.88f), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onOpenVoiceSheet)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("immersive_voice_chip"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = voice.shortChipNameAr,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.Filled.ArrowDropUp,
                                contentDescription = "اختيار الصوت",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HighlightedArabicText(
    text: String,
    activeStart: Int,
    activeEnd: Int,
    fontSize: TextUnit,
    lineHeight: TextUnit,
    textAlign: TextAlign,
    modifier: Modifier = Modifier,
    glowEffect: Boolean = false
) {
    val spans = remember(text) { ArabicReaderFormatter.computeWordSpans(text) }

    val annotated = remember(text, spans, activeStart, activeEnd) {
        buildAnnotatedString {
            append(text)
            spans.forEach { span ->
                val isActiveWord =
                    activeStart >= 0 && activeEnd > activeStart &&
                        span.start < activeEnd && span.end > activeStart

                when {
                    isActiveWord -> {
                        addStyle(
                            style = SpanStyle(
                                color = Color(0xFF4ADE80),
                                fontWeight = FontWeight.ExtraBold,
                                shadow = Shadow(
                                    color = Color(0xFF4ADE80).copy(alpha = 0.85f),
                                    offset = Offset(0f, 0f),
                                    blurRadius = 16f
                                )
                            ),
                            start = span.start.coerceIn(0, text.length),
                            end = span.end.coerceIn(0, text.length)
                        )
                    }
                    span.isDivineKeyword -> {
                        addStyle(
                            style = SpanStyle(
                                color = Color(0xFFFF3B30),
                                fontWeight = FontWeight.ExtraBold,
                                shadow = if (glowEffect) {
                                    Shadow(
                                        color = Color.Black.copy(alpha = 0.85f),
                                        offset = Offset(0f, 2f),
                                        blurRadius = 10f
                                    )
                                } else null
                            ),
                            start = span.start.coerceIn(0, text.length),
                            end = span.end.coerceIn(0, text.length)
                        )
                    }
                }
            }
        }
    }

    Text(
        text = annotated,
        fontSize = fontSize,
        fontWeight = FontWeight.Bold,
        lineHeight = lineHeight,
        color = Color.White,
        textAlign = textAlign,
        style = if (glowEffect) {
            TextStyle(
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.85f),
                    offset = Offset(0f, 2f),
                    blurRadius = 14f
                )
            )
        } else {
            LocalTextStyle.current
        },
        modifier = modifier
    )
}

private fun vibrateGentle(vibrator: Vibrator?, done: Boolean) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(
                VibrationEffect.createOneShot(if (done) 140L else 35L, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(35)
        }
    } catch (_: Exception) {
    }
}
