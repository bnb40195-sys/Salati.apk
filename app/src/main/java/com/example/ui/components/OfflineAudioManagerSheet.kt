package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "التحميل والاستماع بدون نت",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "حفظ تلاوات القرآن وجميع القراء وأصوات الأذكار والأذان محلياً",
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

                // Storage & Auto Offline Note
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmeraldLight.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, EmeraldLight.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = DigitFormatter.format(
                                    "المحفوظ: ${state.totalSurahFilesCount} سورة • ${state.totalAyahFilesCount} مقطع آية • ${state.downloadedAdhanIds.size} أذان",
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
                        Text(
                            text = "جميع القراء والأصوات تعمل تلقائياً بدون نت عبر القراءة الصوتية الذكية أو بالملفات المحفوظة بجودة الاستوديو.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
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
                                    text = state.activeDownloadLabel.ifBlank { "جاري التحميل..." },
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
                            Text(
                                text = DigitFormatter.format(
                                    "${state.completedItemsCount} / ${state.totalItemsCount}",
                                    digitType
                                ),
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "إخلاق التنبيه", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                // Scrollable Actions & Qari List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Quick Batches Section
                    item(key = "quick_batches") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "حزم التحميل السريع بدون نت",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = GoldAccent
                            )

                            if (selectedQari != null) {
                                val count = state.downloadedSurahsByQari[
                                    OfflineAudioCacheManager.sanitizeSegment(selectedQari.id)
                                ]?.size ?: 0
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            cacheManager.downloadSurahListForQari(
                                                qari = selectedQari,
                                                surahNumbers = OfflineAudioCacheManager.SHORT_SURAH_NUMBERS,
                                                label = "جزء عمّ والفاتحة - ${selectedQari.nameAr}",
                                                urlProvider = urlProvider
                                            )
                                        },
                                        enabled = !state.isDownloading,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldLight, contentColor = Color.Black),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("download_juz_amma_qari_btn")
                                    ) {
                                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(17.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "جزء عمّ (${selectedQari.nameAr})",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    FilledTonalButton(
                                        onClick = {
                                            cacheManager.downloadSurahListForQari(
                                                qari = selectedQari,
                                                surahNumbers = OfflineAudioCacheManager.FULL_QURAN_NUMBERS,
                                                label = "المصحف كاملاً - ${selectedQari.nameAr}",
                                                urlProvider = urlProvider
                                            )
                                        },
                                        enabled = !state.isDownloading,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("download_full_mushaf_qari_btn")
                                    ) {
                                        Text(
                                            text = DigitFormatter.format("كامل المصحف ($count/114)", digitType),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    val coreShort = listOf(1, 108, 109, 110, 111, 112, 113, 114)
                                    cacheManager.downloadSelectedSurahsForAllQaris(
                                        qaris = qaris,
                                        surahNumbers = coreShort,
                                        label = "قصار السور لجميع القراء",
                                        urlProvider = urlProvider
                                    )
                                },
                                enabled = !state.isDownloading,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color.Black),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("download_all_qaris_short_btn")
                            ) {
                                Icon(Icons.Filled.LibraryMusic, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "تحميل الفاتحة وقصار السور لجميع القراء (${qaris.size})",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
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
                    }

                    // Per-Qari List
                    item(key = "qaris_header") {
                        Text(
                            text = "حالة القراء المحفوظة",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    items(qaris, key = { it.id }) { qari ->
                        val count = state.downloadedSurahsByQari[
                            OfflineAudioCacheManager.sanitizeSegment(qari.id)
                        ]?.size ?: 0
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = qari.nameAr,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = DigitFormatter.format("محفوظ: $count / 114 سورة • أوفلاين متاح دائماً", digitType),
                                        fontSize = 10.5.sp,
                                        color = if (count > 0) EmeraldLight else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (count > 0) {
                                        IconButton(
                                            onClick = { cacheManager.deleteQariDownloads(qari.id) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.DeleteOutline,
                                                contentDescription = "حذف تحميلات ${qari.nameAr}",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            cacheManager.downloadSurahListForQari(
                                                qari = qari,
                                                surahNumbers = OfflineAudioCacheManager.SHORT_SURAH_NUMBERS,
                                                label = "جزء عمّ - ${qari.nameAr}",
                                                urlProvider = urlProvider
                                            )
                                        },
                                        enabled = !state.isDownloading,
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = if (count >= 37) Icons.Filled.CheckCircle else Icons.Filled.DownloadForOffline,
                                            contentDescription = "تحميل جزء عمّ بصوت ${qari.nameAr}",
                                            tint = if (count >= 37) EmeraldLight else GoldAccent
                                        )
                                    }
                                }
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
                                Text("مسح جميع الصوتيات المحفوظة (${OfflineAudioCacheManager.formatStorageSize(state.totalStorageBytes)})", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
