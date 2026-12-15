package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.IslamicDataset
import com.example.data.local.QuranRiwayahsDataset
import com.example.data.models.AdhanAudioModel
import com.example.data.models.Qari
import com.example.data.models.ReaderVoicesCatalog
import com.example.data.services.DigitFormatter
import com.example.data.services.OfflineAudioCacheManager
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

val LocalOfflineAudioCacheManager = staticCompositionLocalOf<OfflineAudioCacheManager?> { null }
val LocalResolveQariSurahUrl = staticCompositionLocalOf<(suspend (Qari, Int) -> String)?> { null }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflineAudioManagerSheet(
    cacheManager: OfflineAudioCacheManager,
    qaris: List<Qari> = QuranRiwayahsDataset.getAllDefaultQaris(),
    selectedQari: Qari? = qaris.firstOrNull(),
    adhans: List<AdhanAudioModel> = emptyList(),
    digitType: String = "western",
    urlProvider: suspend (Qari, Int) -> String,
    onDismiss: () -> Unit
) {
    val state by cacheManager.state.collectAsStateWithLifecycle()
    val effectiveAdhans = remember(adhans) {
        if (adhans.isNotEmpty()) adhans else IslamicDataset.adhanList.map { (pair, url) ->
            AdhanAudioModel(
                id = pair.first,
                nameAr = pair.second,
                descriptionAr = pair.second,
                audioUrl = url
            )
        }
    }

    var activeQari by remember(selectedQari, qaris) {
        mutableStateOf(selectedQari ?: qaris.firstOrNull())
    }
    var surahSearchQuery by remember { mutableStateOf("") }

    val filteredSurahs = remember(surahSearchQuery) {
        val all = IslamicDataset.surahs
        val q = surahSearchQuery.trim()
        if (q.isEmpty()) all
        else all.filter {
            it.nameAr.contains(q) ||
                it.nameEn.contains(q, ignoreCase = true) ||
                it.number.toString() == q
        }
    }

    val activeQariDownloaded = activeQari?.let { q ->
        state.downloadedSurahsByQari[OfflineAudioCacheManager.sanitizeSegment(q.id)].orEmpty()
    }.orEmpty()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle(color = GoldAccent.copy(alpha = 0.6f)) }
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 20.dp)
                    .testTag("offline_audio_manager_sheet"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "التحميل سورة بسورة بدون نت",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "اختر القارئ ثم حمّل السور التي تريدها منفردة للاستماع بدون إنترنت",
                            fontSize = 11.5.sp,
                            color = GoldAccent
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "إغلاق")
                    }
                }

                // Storage Summary Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmeraldLight.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, EmeraldLight.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = DigitFormatter.format(
                                "المحفوظ: ${state.totalSurahFilesCount} سورة • ${state.downloadedAdhanIds.size} أذان",
                                digitType
                            ),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = OfflineAudioCacheManager.formatStorageSize(state.totalStorageBytes),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldLight
                        )
                    }
                }

                // Active Download Progress Card
                if (state.isDownloading) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GoldAccent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("offline_download_progress_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = state.activeDownloadLabel.ifBlank { "جاري تحميل السورة..." },
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = { cacheManager.cancelDownload() },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text("إيقاف", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                                }
                            }
                            LinearProgressIndicator(
                                progress = { state.overallProgress },
                                color = EmeraldLight,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                            )
                        }
                    }
                }

                // Feedback message
                val feedback = state.errorMessage ?: state.statusMessage
                if (feedback != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (state.errorMessage != null)
                            MaterialTheme.colorScheme.errorContainer
                        else
                            MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = feedback,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { cacheManager.clearMessages() },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "إغلاق التنبيه", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                // Qari Picker Chips
                if (qaris.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(qaris, key = { it.id }) { qari ->
                            val isSelected = activeQari?.id == qari.id
                            val count = state.downloadedSurahsByQari[
                                OfflineAudioCacheManager.sanitizeSegment(qari.id)
                            ]?.size ?: 0
                            FilterChip(
                                selected = isSelected,
                                onClick = { activeQari = qari },
                                label = {
                                    val suffix = if (count > 0) " (${DigitFormatter.format(count.toString(), digitType)})" else ""
                                    Text("${qari.nameAr}$suffix", fontSize = 11.5.sp)
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (isSelected) Icons.Filled.RecordVoiceOver else Icons.Filled.Person,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldAccent.copy(alpha = 0.22f),
                                    selectedLabelColor = GoldAccent,
                                    selectedLeadingIconColor = GoldAccent
                                ),
                                modifier = Modifier.testTag("offline_sheet_qari_${qari.id}")
                            )
                        }
                    }
                }

                // Search Surah Field
                OutlinedTextField(
                    value = surahSearchQuery,
                    onValueChange = { surahSearchQuery = it },
                    placeholder = { Text("ابحث عن السورة لتحميلها منفردة...", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (surahSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { surahSearchQuery = "" }) {
                                Icon(Icons.Filled.Clear, contentDescription = "مسح", modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("offline_surah_search_input")
                )

                // Surah-by-Surah List + Athkar/Adhan Audio
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val targetQari = activeQari
                    if (targetQari != null) {
                        items(filteredSurahs, key = { it.number }) { surah ->
                            val isDownloaded = surah.number in activeQariDownloaded
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isDownloaded)
                                    EmeraldLight.copy(alpha = 0.12f)
                                else
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                border = if (isDownloaded)
                                    BorderStroke(1.dp, EmeraldLight.copy(alpha = 0.45f))
                                else null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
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
                                            color = if (isDownloaded) EmeraldLight else GoldAccent.copy(alpha = 0.18f),
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = DigitFormatter.format(surah.number.toString(), digitType),
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isDownloaded) Color.Black else GoldAccent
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
                                                    fontSize = 13.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (isDownloaded) {
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = EmeraldLight.copy(alpha = 0.2f)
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
                                                text = DigitFormatter.format("${surah.revelationType} • ${surah.versesCount} آية • ${targetQari.nameAr}", digitType),
                                                fontSize = 10.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (isDownloaded) {
                                            IconButton(
                                                onClick = { cacheManager.deleteSurah(targetQari.id, surah.number) },
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("offline_sheet_delete_surah_${surah.number}_btn")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.DeleteOutline,
                                                    contentDescription = "حذف سورة ${surah.nameAr}",
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        } else {
                                            IconButton(
                                                onClick = {
                                                    cacheManager.downloadSingleSurah(
                                                        qari = targetQari,
                                                        surah = surah,
                                                        urlProvider = urlProvider
                                                    )
                                                },
                                                enabled = !state.isDownloading,
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("offline_sheet_surah_${surah.number}_btn")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.DownloadForOffline,
                                                    contentDescription = "تحميل سورة ${surah.nameAr} بدون نت",
                                                    tint = GoldAccent
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item(key = "extra_offline_audio_actions") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { cacheManager.downloadEssentialAyahsForAllVoices() },
                                enabled = !state.isDownloading,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("download_all_voices_athkar_btn")
                            ) {
                                Text(
                                    text = "أصوات الأذكار والرقية (${ReaderVoicesCatalog.voices.count { it.supportsQuran && it.everyAyahFolder != null }})",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2
                                )
                            }

                            OutlinedButton(
                                onClick = { cacheManager.downloadAllAdhans(effectiveAdhans) },
                                enabled = !state.isDownloading,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("download_all_adhans_btn")
                            ) {
                                Text(
                                    text = "تحميل أصوات الأذان (${effectiveAdhans.size})",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2
                                )
                            }
                        }
                    }

                    if (state.totalStorageBytes > 0L) {
                        item(key = "clear_all_btn") {
                            OutlinedButton(
                                onClick = { cacheManager.clearAllDownloads() },
                                enabled = !state.isDownloading,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Filled.DeleteSweep, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "مسح جميع الصوتيات المحفوظة (${OfflineAudioCacheManager.formatStorageSize(state.totalStorageBytes)})",
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
