package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppPreferences
import com.example.data.local.QuranRiwayahsDataset
import com.example.data.models.Ayah
import com.example.data.models.Qari
import com.example.data.models.Surah
import com.example.data.services.DigitFormatter
import com.example.data.services.OfflineAudioCacheManager
import com.example.data.services.PlaybackState
import com.example.ui.components.LocalOfflineAudioCacheManager
import com.example.ui.components.LocalResolveQariSurahUrl
import com.example.ui.components.OfflineAudioManagerSheet
import com.example.ui.components.QuranFullRecitationPlayerDialog
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent
import kotlinx.coroutines.launch

@Composable
fun QuranRecitationView(
    surahs: List<Surah>,
    qaris: List<Qari>,
    selectedQari: Qari,
    selectedRiwayahId: String,
    playbackState: PlaybackState,
    onSelectQari: (Qari) -> Unit,
    onSelectRiwayah: (String) -> Unit,
    onPlaySurah: (Surah, Qari) -> Unit,
    onTogglePlayPause: () -> Unit,
    onStopAudio: () -> Unit,
    onBack: () -> Unit,
    digitType: String = "western",
    appPreferences: AppPreferences? = null,
    onLoadAyahs: suspend (Int) -> List<Ayah> = { emptyList() },
    onCycleAudioSpeed: () -> Unit = {},
    onToggleAudioLoop: () -> Unit = {},
    onSeekAudioTo: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var showRiwayahMenu by remember { mutableStateOf(false) }
    var showOfflineManagerSheet by remember { mutableStateOf(false) }
    var playerSurah by remember { mutableStateOf<Surah?>(null) }

    val cacheManager = LocalOfflineAudioCacheManager.current
    val urlResolver = LocalResolveQariSurahUrl.current
    val offlineState by (cacheManager?.state ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(com.example.data.services.OfflineAudioState())
    }).collectAsState()
    val scope = rememberCoroutineScope()
    val effectiveUrlProvider: suspend (Qari, Int) -> String = remember(urlResolver) {
        urlResolver ?: { q, s ->
            val base = q.serverUrl.trim().let { if (it.endsWith("/")) it else "$it/" }
            "${base}${String.format(java.util.Locale.US, "%03d", s)}.mp3"
        }
    }

    val currentRiwayah = remember(selectedRiwayahId) {
        QuranRiwayahsDataset.getRiwayah(selectedRiwayahId)
    }
    val allRiwayahs = remember { QuranRiwayahsDataset.riwayahs }
    val availableQaris = remember(selectedRiwayahId, qaris) {
        val filtered = qaris.filter { q ->
            q.riwayahId.equals(selectedRiwayahId, ignoreCase = true) ||
                q.riwayahId.equals("all", ignoreCase = true)
        }
        filtered.ifEmpty { qaris }
    }

    val filteredSurahs = remember(surahs, searchQuery) {
        if (searchQuery.isBlank()) surahs
        else surahs.filter {
            it.nameAr.contains(searchQuery) ||
                it.nameEn.contains(searchQuery, ignoreCase = true) ||
                it.number.toString() == searchQuery.trim()
        }
    }

    val qariCachedSurahs = offlineState.downloadedSurahsByQari[
        OfflineAudioCacheManager.sanitizeSegment(selectedQari.id)
    ].orEmpty()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("quran_recitation_view")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (playbackState.isPlaying || playbackState.isBuffering || !playbackState.errorMessage.isNullOrBlank()) 84.dp else 0.dp)
        ) {
            // Top Header
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("recitation_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "الرجوع للفهرس",
                                    tint = GoldAccent
                                )
                            }

                            if (cacheManager != null) {
                                IconButton(
                                    onClick = { showOfflineManagerSheet = true },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("recitation_offline_manager_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DownloadForOffline,
                                        contentDescription = "إدارة التحميل بدون نت",
                                        tint = GoldAccent
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    playerSurah = surahs.find { it.number == playbackState.surahNumber }
                                        ?: filteredSurahs.firstOrNull()
                                        ?: surahs.firstOrNull()
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("recitation_open_full_player_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.OpenInFull,
                                    contentDescription = "فتح مشغل التلاوة الكامل",
                                    tint = EmeraldLight
                                )
                            }

                            Box {
                                IconButton(
                                    onClick = { showRiwayahMenu = true },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoStories,
                                        contentDescription = "اختيار الرواية (${currentRiwayah.nameAr})",
                                        tint = GoldAccent
                                    )
                                }

                                DropdownMenu(
                                    expanded = showRiwayahMenu,
                                    onDismissRequest = { showRiwayahMenu = false }
                                ) {
                                    allRiwayahs.forEach { riwayah ->
                                        DropdownMenuItem(
                                            text = { Text(riwayah.nameAr, fontSize = 12.sp) },
                                            onClick = {
                                                onSelectRiwayah(riwayah.id)
                                                showRiwayahMenu = false
                                            },
                                            leadingIcon = {
                                                if (riwayah.id == selectedRiwayahId) {
                                                    Icon(Icons.Filled.Check, contentDescription = null, tint = GoldAccent)
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VolumeUp,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "تلاوة القرآن الكريم",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = currentRiwayah.nameAr,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Qari Horizontal Carousel
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(availableQaris, key = { it.id }) { qari ->
                            val isSelected = qari.id == selectedQari.id
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectQari(qari) },
                                modifier = Modifier.testTag("recitation_qari_${qari.id}"),
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (isSelected) Icons.Filled.RecordVoiceOver else Icons.Filled.Person,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                },
                                label = {
                                    Text(qari.nameAr, fontSize = 12.sp)
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldAccent.copy(alpha = 0.22f),
                                    selectedLabelColor = GoldAccent,
                                    selectedLeadingIconColor = GoldAccent
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Surah Search
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("ابحث عن السورة للاستماع إليها...", fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "مسح البحث", modifier = Modifier.size(16.dp))
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Surahs List
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(top = 10.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredSurahs, key = { it.number }) { surah ->
                    val isCurrentPlaying = playbackState.currentTitle.contains(surah.nameAr) &&
                        (playbackState.isPlaying || playbackState.isBuffering)
                    val isSurahCached = surah.number in qariCachedSurahs

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (!isCurrentPlaying) {
                                    onPlaySurah(surah, selectedQari)
                                }
                                playerSurah = surah
                            }
                            .testTag("recitation_surah_card_${surah.number}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCurrentPlaying)
                                EmeraldLight.copy(alpha = 0.14f)
                            else
                                MaterialTheme.colorScheme.surface
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isCurrentPlaying) EmeraldLight else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isCurrentPlaying) EmeraldLight else GoldAccent.copy(alpha = 0.18f),
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${surah.number}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isCurrentPlaying) Color.Black else GoldAccent
                                        )
                                    }
                                }

                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "سورة ${surah.nameAr}",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (isSurahCached) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = EmeraldLight.copy(alpha = 0.18f)
                                            ) {
                                                Text(
                                                    text = "بدون نت ✓",
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = EmeraldLight,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = "${surah.revelationType} • ${surah.versesCount} آية • ${selectedQari.nameAr}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (cacheManager != null) {
                                    IconButton(
                                        onClick = {
                                            if (isSurahCached) {
                                                cacheManager.deleteSurah(selectedQari.id, surah.number)
                                            } else {
                                                cacheManager.downloadSingleSurah(
                                                    qari = selectedQari,
                                                    surah = surah,
                                                    urlProvider = effectiveUrlProvider
                                                )
                                            }
                                        },
                                        enabled = !offlineState.isDownloading || isSurahCached,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("download_surah_${surah.number}_btn")
                                    ) {
                                        Icon(
                                            imageVector = if (isSurahCached) Icons.Filled.CloudDone else Icons.Filled.DownloadForOffline,
                                            contentDescription = if (isSurahCached) "محفوظة بدون نت - اضغط للحذف" else "تحميل السورة بدون نت",
                                            tint = if (isSurahCached) EmeraldLight else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        if (isCurrentPlaying) onTogglePlayPause()
                                        else onPlaySurah(surah, selectedQari)
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = if (isCurrentPlaying && playbackState.isPlaying)
                                            Icons.Filled.PauseCircle
                                        else
                                            Icons.Filled.PlayCircle,
                                        contentDescription = if (isCurrentPlaying && playbackState.isPlaying) "إيقاف مؤقت" else "تشغيل السورة",
                                        tint = if (isCurrentPlaying) EmeraldLight else GoldAccent,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Audio Player Bar or Playback Error Banner
        if (playbackState.isPlaying || playbackState.isBuffering) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .clickable {
                        playerSurah = surahs.find {
                            it.number == playbackState.surahNumber ||
                                playbackState.currentTitle.contains(it.nameAr)
                        } ?: surahs.firstOrNull()
                    }
                    .testTag("recitation_mini_player_bar"),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 8.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = GoldAccent,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Headphones, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                            }
                        }
                        Column {
                            Text(
                                text = playbackState.currentTitle.ifBlank { "تلاوة القرآن الكريم" },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${playbackState.currentSubtitle.ifBlank { selectedQari.nameAr }} • اضغط للمشغل",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            playerSurah = surahs.find {
                                it.number == playbackState.surahNumber ||
                                    playbackState.currentTitle.contains(it.nameAr)
                            } ?: surahs.firstOrNull()
                        }) {
                            Icon(
                                imageVector = Icons.Filled.OpenInFull,
                                contentDescription = "فتح المشغل الكامل",
                                tint = EmeraldLight,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(onClick = onTogglePlayPause) {
                            if (playbackState.isBuffering) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp,
                                    color = GoldAccent
                                )
                            } else {
                                Icon(
                                    imageVector = if (playbackState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = "تشغيل أو إيقاف مؤقت",
                                    tint = GoldAccent,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        IconButton(onClick = onStopAudio) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "إيقاف التلاوة",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        } else if (!playbackState.errorMessage.isNullOrBlank()) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("recitation_error_banner"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                tonalElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = playbackState.errorMessage,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val retrySurah = surahs.find { it.number == playbackState.surahNumber }
                        if (retrySurah != null) {
                            TextButton(onClick = { onPlaySurah(retrySurah, selectedQari) }) {
                                Text("إعادة المحاولة", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        IconButton(
                            onClick = onStopAudio,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "إغلاق التنبيه")
                        }
                    }
                }
            }
        }

        if (showOfflineManagerSheet && cacheManager != null) {
            OfflineAudioManagerSheet(
                cacheManager = cacheManager,
                qaris = qaris,
                selectedQari = selectedQari,
                urlProvider = effectiveUrlProvider,
                onDismiss = { showOfflineManagerSheet = false }
            )
        }

        val targetPlayerSurah = playerSurah
        if (targetPlayerSurah != null) {
            QuranFullRecitationPlayerDialog(
                initialSurah = targetPlayerSurah,
                allSurahs = surahs,
                availableQaris = availableQaris,
                selectedQari = selectedQari,
                currentRiwayahName = currentRiwayah.nameAr,
                playbackState = playbackState,
                digitType = digitType,
                appPreferences = appPreferences,
                onLoadAyahs = onLoadAyahs,
                onSelectQari = onSelectQari,
                onPlaySurah = onPlaySurah,
                onTogglePlayPause = onTogglePlayPause,
                onCycleSpeed = onCycleAudioSpeed,
                onToggleLoop = onToggleAudioLoop,
                onSeekTo = onSeekAudioTo,
                onDismiss = { playerSurah = null }
            )
        }
    }
}
