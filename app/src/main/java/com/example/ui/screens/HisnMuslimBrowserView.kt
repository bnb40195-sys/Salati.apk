package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Vibrator
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.HisnMuslimBuiltInItems
import com.example.data.local.HisnMuslimCatalog
import com.example.data.local.HisnMuslimRepository
import com.example.data.models.HisnChapter
import com.example.data.models.HisnChapterGroup
import com.example.data.models.HisnDhikrEntry
import com.example.data.services.AudioPlayerManager
import com.example.data.services.DigitFormatter
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent
import kotlinx.coroutines.launch

@Composable
fun HisnMuslimBrowserView(
    repository: HisnMuslimRepository,
    searchQuery: String,
    digitType: String,
    fontFamily: FontFamily,
    fontSizeDelta: Int,
    vibrator: Vibrator?,
    countsMap: MutableMap<String, Int>,
    selectedChapter: HisnChapter?,
    onSelectChapter: (HisnChapter?) -> Unit,
    onSpeakText: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    audioPlayerManager: AudioPlayerManager? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current

    val chapters by repository.chapters.collectAsStateWithLifecycle()
    val cachedCount by repository.cachedCount.collectAsStateWithLifecycle()
    val syncState by repository.syncState.collectAsStateWithLifecycle()

    var selectedGroup by remember { mutableStateOf(HisnChapterGroup.ALL) }
    var chapterEntries by remember { mutableStateOf<List<HisnDhikrEntry>>(emptyList()) }
    var isLoadingChapter by remember { mutableStateOf(false) }
    var chapterError by remember { mutableStateOf<String?>(null) }
    var copiedId by remember { mutableStateOf<String?>(null) }
    var playingChapterAudioId by remember { mutableStateOf<Int?>(null) }
    var playingEntryId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(selectedChapter?.id) {
        val ch = selectedChapter
        if (ch == null) {
            chapterEntries = emptyList()
            chapterError = null
            isLoadingChapter = false
            return@LaunchedEffect
        }
        chapterError = null
        val offline = repository.getOfflineEntries(ch.id)
        if (offline.isNotEmpty()) {
            chapterEntries = offline
        } else {
            chapterEntries = emptyList()
        }
        if (!ch.isCached) {
            isLoadingChapter = offline.isEmpty()
            val res = repository.loadChapterEntries(ch)
            res.fold(
                onSuccess = { loaded ->
                    chapterEntries = loaded
                    chapterError = null
                },
                onFailure = {
                    if (chapterEntries.isEmpty()) {
                        chapterError = "يتطلب تحميل هذا الباب اتصالاً بالإنترنت لأول مرة، أو اضغط «تحميل الكل» لحفظ الكتاب كاملاً."
                    }
                }
            )
            isLoadingChapter = false
        }
    }

    BackHandler(enabled = selectedChapter != null) {
        onStopSpeaking()
        audioPlayerManager?.stopAudio()
        playingChapterAudioId = null
        playingEntryId = null
        onSelectChapter(null)
    }

    val filteredChapters = remember(chapters, selectedGroup, searchQuery) {
        val q = searchQuery.trim()
        chapters.filter { ch ->
            val groupMatch = selectedGroup == HisnChapterGroup.ALL || ch.group == selectedGroup
            val queryMatch = q.isBlank() ||
                ch.titleAr.contains(q) ||
                ch.id.toString() == q ||
                repository.getOfflineEntries(ch.id).any { it.textAr.contains(q) || it.referenceAr.contains(q) }
            groupMatch && queryMatch
        }
    }

    val stopAudioPlayback: () -> Unit = {
        onStopSpeaking()
        audioPlayerManager?.stopAudio()
        playingChapterAudioId = null
        playingEntryId = null
    }

    if (selectedChapter != null) {
        val activeChapter = selectedChapter
        val isChapterAudioPlaying = playingChapterAudioId == activeChapter.id

        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 14.dp)
                .testTag("hisn_chapter_reader"),
            contentPadding = PaddingValues(top = 10.dp, bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "hisn_chapter_header") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = GoldAccent.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = DigitFormatter.format(activeChapter.id.toString(), digitType),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = GoldAccent
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = activeChapter.titleAr,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.End
                                )
                                Text(
                                    text = "حصن المسلم • الباب ${DigitFormatter.format(activeChapter.id.toString(), digitType)}",
                                    fontSize = 11.sp,
                                    color = EmeraldLight,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (isChapterAudioPlaying) {
                                        stopAudioPlayback()
                                    } else {
                                        stopAudioPlayback()
                                        playingChapterAudioId = activeChapter.id
                                        val firstText = chapterEntries.firstOrNull()?.textAr ?: activeChapter.titleAr
                                        if (audioPlayerManager != null && activeChapter.audioUrl.isNotBlank()) {
                                            audioPlayerManager.playAudio(
                                                url = activeChapter.audioUrl,
                                                title = activeChapter.titleAr,
                                                subtitle = "حصن المسلم الصوتي",
                                                onFallback = { onSpeakText(firstText) }
                                            )
                                        } else {
                                            onSpeakText(firstText)
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("hisn_play_chapter_audio_btn")
                            ) {
                                Icon(
                                    imageVector = if (isChapterAudioPlaying) Icons.Filled.Stop else Icons.Filled.GraphicEq,
                                    contentDescription = if (isChapterAudioPlaying) "إيقاف صوت الباب" else "استماع للباب",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isChapterAudioPlaying) "إيقاف الصوت" else "استماع للباب",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        isLoadingChapter = true
                                        chapterError = null
                                        repository.loadChapterEntries(activeChapter, forceRefresh = true).fold(
                                            onSuccess = { loaded -> chapterEntries = loaded },
                                            onFailure = {
                                                if (chapterEntries.isEmpty()) {
                                                    chapterError = "تعذر تحديث الباب الآن، تحقق من الاتصال بالإنترنت."
                                                }
                                            }
                                        )
                                        isLoadingChapter = false
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("hisn_refresh_chapter_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "تحديث الباب",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (isLoadingChapter && chapterEntries.isEmpty()) {
                item(key = "hisn_loading") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = GoldAccent)
                        Text(
                            text = "جارٍ جلب أذكار هذا الباب من موقع حصن المسلم...",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            if (chapterError != null && chapterEntries.isEmpty()) {
                item(key = "hisn_error") {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = chapterError.orEmpty(),
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = {
                                    scope.launch {
                                        isLoadingChapter = true
                                        chapterError = null
                                        repository.loadChapterEntries(activeChapter, forceRefresh = true).fold(
                                            onSuccess = { loaded -> chapterEntries = loaded },
                                            onFailure = { chapterError = "لا يزال تعذر الاتصال، حاول لاحقاً." }
                                        )
                                        isLoadingChapter = false
                                    }
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("إعادة المحاولة")
                            }
                        }
                    }
                }
            }

            items(chapterEntries, key = { it.id }) { entry ->
                val dhikr = remember(entry, activeChapter.titleAr) { entry.toDhikrItem(activeChapter.titleAr) }
                val isPlayingThis = playingEntryId == entry.id
                AthkarDhikrCard(
                    dhikr = dhikr,
                    currentCount = countsMap[dhikr.id] ?: 0,
                    isCopied = copiedId == dhikr.id,
                    digitType = digitType,
                    vibrator = vibrator,
                    onIncrement = { next -> countsMap[dhikr.id] = next },
                    onReset = { countsMap[dhikr.id] = 0 },
                    onSpeak = {
                        if (isPlayingThis) {
                            stopAudioPlayback()
                        } else {
                            stopAudioPlayback()
                            playingEntryId = entry.id
                            if (audioPlayerManager != null && entry.audioUrl.isNotBlank()) {
                                audioPlayerManager.playAudio(
                                    url = entry.audioUrl,
                                    title = activeChapter.titleAr,
                                    subtitle = "حصن المسلم",
                                    onFallback = { onSpeakText(entry.textAr) }
                                )
                            } else {
                                onSpeakText(entry.textAr)
                            }
                        }
                    },
                    onCopy = {
                        val clipText = buildString {
                            append(entry.textAr)
                            if (entry.referenceAr.isNotBlank()) append("\n\n").append(entry.referenceAr)
                        }
                        clipboardManager.setText(AnnotatedString(DigitFormatter.format(clipText, digitType)))
                        copiedId = dhikr.id
                    },
                    fontFamily = fontFamily,
                    fontSizeDelta = fontSizeDelta,
                    isPlaying = isPlayingThis,
                    onShare = {
                        val shareText = buildString {
                            append(activeChapter.titleAr).append("\n\n")
                            append(entry.textAr)
                            if (entry.referenceAr.isNotBlank()) append("\n\n").append(entry.referenceAr)
                        }
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, DigitFormatter.format(shareText, digitType))
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "مشاركة"))
                    }
                )
            }
        }
        return
    }

    // Complete 132-Chapter Hisn Al-Muslim Directory
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("hisn_muslim_directory"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "hisn_sync_banner") {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hisn_sync_banner_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = "حصن المسلم الكامل (١٣٢ باباً)",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = DigitFormatter.format(
                                        "متاح دون إنترنت: $cachedCount / ${chapters.size} باباً محفوظاً • من الكتاب والموقع الرسمي",
                                        digitType
                                    ),
                                    fontSize = 11.5.sp,
                                    color = EmeraldLight,
                                    textAlign = TextAlign.End
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = GoldAccent.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.MenuBook,
                                        contentDescription = "حصن المسلم",
                                        tint = GoldAccent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(visible = syncState.isSyncing || syncState.statusMessageAr.isNotBlank()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (syncState.isSyncing) {
                                    val progress = if (syncState.total > 0) {
                                        (syncState.completed.toFloat() / syncState.total).coerceIn(0f, 1f)
                                    } else 0f
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = GoldAccent,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                }
                                if (syncState.statusMessageAr.isNotBlank()) {
                                    Text(
                                        text = DigitFormatter.format(syncState.statusMessageAr, digitType),
                                        fontSize = 11.5.sp,
                                        color = if (syncState.isSyncing) GoldAccent else EmeraldLight,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { scope.launch { repository.syncAllChapters() } },
                                enabled = !syncState.isSyncing,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .heightIn(min = 48.dp)
                                    .testTag("hisn_sync_all_btn")
                            ) {
                                Icon(
                                    imageVector = if (cachedCount >= chapters.size && chapters.isNotEmpty())
                                        Icons.Filled.CloudDone
                                    else
                                        Icons.Filled.CloudDownload,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (syncState.isSyncing) "جارٍ التحميل..."
                                    else if (cachedCount >= chapters.size && chapters.isNotEmpty()) "محدّث بالكامل"
                                    else "تحميل الكل بدون إنترنت",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    try {
                                        val intent = Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse(HisnMuslimCatalog.OFFICIAL_SITE_URL)
                                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        context.startActivity(intent)
                                    } catch (_: Exception) {
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(0.9f)
                                    .heightIn(min = 48.dp)
                                    .testTag("hisn_open_site_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Language,
                                    contentDescription = "فتح موقع حصن المسلم",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "الموقع",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "hisn_group_chips") {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                reverseLayout = true
            ) {
                items(HisnChapterGroup.entries, key = { it.id }) { group ->
                    val selected = selectedGroup == group
                    FilterChip(
                        selected = selected,
                        onClick = { selectedGroup = group },
                        label = {
                            Text(
                                text = "${group.icon} ${group.titleAr}",
                                fontSize = 11.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldAccent.copy(alpha = 0.22f),
                            selectedLabelColor = GoldAccent
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hisn_group_${group.id}")
                    )
                }
            }
        }

        item(key = "hisn_count_header") {
            Text(
                text = DigitFormatter.format(
                    "فهرس الأبواب (${filteredChapters.size})",
                    digitType
                ),
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }

        items(filteredChapters, key = { it.id }) { chapter ->
            HisnChapterRowCard(
                chapter = chapter,
                digitType = digitType,
                onClick = {
                    stopAudioPlayback()
                    onSelectChapter(chapter)
                }
            )
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}

@Composable
private fun HisnChapterRowCard(
    chapter: HisnChapter,
    digitType: String,
    onClick: () -> Unit
) {
    val hasBuiltIn = (HisnMuslimBuiltInItems.byChapter[chapter.id]?.size ?: 0) > 0
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (chapter.isCached) EmeraldLight.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.24f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .testTag("hisn_chapter_card_${chapter.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "فتح الباب",
                tint = if (chapter.isCached) EmeraldLight else GoldAccent,
                modifier = Modifier.size(18.dp)
            )

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = chapter.titleAr,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = when {
                            chapter.isCached -> "محفوظ دون إنترنت"
                            hasBuiltIn -> "مدمج • قابل للتحديث"
                            else -> "يُحمّل من الموقع"
                        },
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (chapter.isCached || hasBuiltIn) EmeraldLight else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (chapter.itemCount > 0) {
                        Text(
                            text = DigitFormatter.format("• ${chapter.itemCount} ذكر", digitType),
                            fontSize = 10.5.sp,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = (if (chapter.isCached) EmeraldLight else MaterialTheme.colorScheme.primary).copy(alpha = 0.16f),
                border = BorderStroke(1.dp, (if (chapter.isCached) EmeraldLight else GoldAccent).copy(alpha = 0.45f)),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = DigitFormatter.format(chapter.id.toString(), digitType),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (chapter.isCached) EmeraldLight else GoldAccent
                    )
                }
            }
        }
    }
}
