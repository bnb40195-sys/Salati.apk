package com.example.ui.components

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.models.ReaderBackgroundPreset
import com.example.data.models.ReaderBackgroundType
import com.example.data.models.ReaderBackgroundsCatalog
import com.example.data.models.ReaderContentDomain
import com.example.data.models.ReaderVoicesCatalog
import com.example.data.services.DigitFormatter
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun ReaderBackdropLayer(
    backgroundId: String,
    customBgPath: String,
    modifier: Modifier = Modifier,
    scrimAlpha: Float = 0.38f
) {
    val preset = remember(backgroundId) { ReaderBackgroundsCatalog.getPresetOrDefault(backgroundId) }

    Box(modifier = modifier.fillMaxSize()) {
        when (preset.type) {
            ReaderBackgroundType.SOLID_DARK -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(preset.primaryColorHex))
                )
            }
            ReaderBackgroundType.GRADIENT -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(preset.primaryColorHex),
                                    Color(preset.secondaryColorHex),
                                    Color(0xFF0A0A0A)
                                )
                            )
                        )
                )
            }
            ReaderBackgroundType.DRAWABLE_IMAGE -> {
                val resId = remember(preset.id) {
                    when (preset.id) {
                        "sunset_lavender" -> R.drawable.img_bg_sunset_lavender
                        "emerald_lantern" -> R.drawable.img_bg_emerald_lantern
                        "twilight_mosque" -> R.drawable.img_bg_twilight_mosque
                        "starry_desert" -> R.drawable.img_bg_starry_desert
                        "kaaba_night" -> R.drawable.img_kaaba_banner
                        else -> R.drawable.img_bg_sunset_lavender
                    }
                }
                Image(
                    painter = painterResource(id = resId),
                    contentDescription = preset.titleAr,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = scrimAlpha * 0.7f),
                                    Color.Black.copy(alpha = scrimAlpha),
                                    Color.Black.copy(alpha = (scrimAlpha + 0.34f).coerceAtMost(0.88f))
                                )
                            )
                        )
                )
            }
            ReaderBackgroundType.CUSTOM_GALLERY_PHOTO -> {
                val customFile = remember(customBgPath) {
                    if (customBgPath.isNotBlank()) File(customBgPath).takeIf { it.exists() } else null
                }
                if (customFile != null) {
                    AsyncImage(
                        model = customFile,
                        contentDescription = "خلفية القراءة المختارة",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = scrimAlpha * 0.75f),
                                        Color.Black.copy(alpha = scrimAlpha),
                                        Color.Black.copy(alpha = (scrimAlpha + 0.38f).coerceAtMost(0.90f))
                                    )
                                )
                            )
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_bg_sunset_lavender),
                        contentDescription = "خلفية افتراضية",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = scrimAlpha))
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceSelectorBottomSheet(
    selectedVoiceId: String,
    playbackSpeed: Float,
    backgroundPlayEnabled: Boolean,
    digitType: String,
    domain: ReaderContentDomain? = null,
    isQuranContent: Boolean = false,
    onSelectVoice: (String) -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onToggleBackgroundPlay: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val grouped = remember(domain, isQuranContent) {
        ReaderVoicesCatalog.voicesForContext(domain = domain, isQuranContent = isQuranContent)
            .groupBy { it.categoryAr }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF17181C),
        contentColor = Color.White,
        dragHandle = { BottomSheetDefaults.DragHandle(color = GoldAccent.copy(alpha = 0.6f)) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val cacheManager = LocalOfflineAudioCacheManager.current
            val offlineState by (cacheManager?.state ?: remember {
                kotlinx.coroutines.flow.MutableStateFlow(com.example.data.services.OfflineAudioState())
            }).collectAsState()

            // Sheet Title + Background Play Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = Color.White.copy(alpha = 0.7f))
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "اختيار القارئ والصوت",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "اختر القارئ أو الصوت المناسب (يعمل بدون نت)",
                        fontSize = 11.5.sp,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }
            }

            if (isQuranContent && cacheManager != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF23252C),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (offlineState.isDownloading) {
                                TextButton(onClick = { cacheManager.cancelDownload() }) {
                                    Text("إيقاف", color = Color(0xFFFF6B6B), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { cacheManager.downloadEssentialAyahsForAllVoices() },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = Color.White.copy(alpha = 0.08f),
                                        contentColor = Color.White
                                    ),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("download_reader_voices_offline_btn")
                                ) {
                                    Icon(Icons.Filled.DownloadForOffline, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("تحميل جميع القراء بدون نت", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }

                            Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                                Text(
                                    text = if (offlineState.isDownloading) {
                                        offlineState.activeDownloadLabel.ifBlank { "جاري التحميل..." }
                                    } else {
                                        "مقاطع أوفلاين محفوظة: ${offlineState.totalAyahFilesCount}"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "تلاوات القرآن تعمل بدون نت عند تنزيل السور أو الآيات",
                                    fontSize = 10.sp,
                                    color = Color.White.copy(alpha = 0.7f),
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                        if (offlineState.isDownloading) {
                            LinearProgressIndicator(
                                progress = { offlineState.overallProgress },
                                color = EmeraldLight,
                                trackColor = Color.White.copy(alpha = 0.14f),
                                modifier = Modifier.fillMaxWidth().height(5.dp)
                            )
                        }
                    }
                }
            } else if (!isQuranContent) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmeraldLight.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, EmeraldLight.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "القراءة في المعلومات الإسلامية والسنة والقصص والأذكار تعتمد على صوت الروبوت الآلي بدون نت 100%",
                        fontSize = 11.5.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.End,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }

            // Background playback toggle card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (backgroundPlayEnabled) EmeraldLight.copy(alpha = 0.14f) else Color(0xFF23252C),
                border = BorderStroke(
                    1.dp,
                    if (backgroundPlayEnabled) EmeraldLight.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.12f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Switch(
                        checked = backgroundPlayEnabled,
                        onCheckedChange = onToggleBackgroundPlay,
                        modifier = Modifier.testTag("reader_bg_play_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = EmeraldLight
                        )
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "تشغيل في الخلفية",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "يستمر الصوت مع مشغل الإشعارات عند إغلاق الشاشة",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.72f),
                            textAlign = TextAlign.End
                        )
                    }
                }
            }

            // Speed Picker Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(0.75f, 1.0f, 1.25f, 1.5f).forEach { speed ->
                    val selected = kotlin.math.abs(playbackSpeed - speed) < 0.05f
                    Surface(
                        onClick = { onSelectSpeed(speed) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) Color.White.copy(alpha = 0.22f) else Color(0xFF23252C),
                        border = BorderStroke(
                            1.dp,
                            if (selected) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.1f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = DigitFormatter.format("${speed}x", digitType),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
                Text(
                    text = "السرعة:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldAccent,
                    modifier = Modifier.padding(start = 6.dp)
                )
            }

            // Scrollable Voice List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                grouped.forEach { (category, voices) ->
                    item(key = "cat_$category") {
                        Text(
                            text = category,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent,
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp, bottom = 2.dp)
                        )
                    }
                    items(voices, key = { it.id }) { voice ->
                        val isSelected = voice.id == selectedVoiceId
                        val downloadedClips = cacheManager?.getVoiceDownloadedClipsCount(voice.everyAyahFolder) ?: 0
                        val hasOfflineAudio = downloadedClips > 0
                        Surface(
                            onClick = {
                                onSelectVoice(voice.id)
                                onDismiss()
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) Color.White.copy(alpha = 0.12f) else Color(0xFF22242A),
                            border = BorderStroke(
                                1.1.dp,
                                if (isSelected) Color.White.copy(alpha = 0.50f) else Color.White.copy(alpha = 0.08f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("voice_option_${voice.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (cacheManager != null && voice.everyAyahFolder != null) {
                                        IconButton(
                                            onClick = { cacheManager.downloadEssentialAyahsForVoice(voice.id) },
                                            enabled = !offlineState.isDownloading,
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (downloadedClips > 0) Icons.Filled.CloudDone else Icons.Filled.DownloadForOffline,
                                                contentDescription = "تحميل صوت ${voice.shortChipNameAr} بدون نت",
                                                tint = if (downloadedClips > 0) EmeraldLight else Color.White.copy(alpha = 0.8f),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "محدد",
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.GraphicEq,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.45f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 10.dp),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (hasOfflineAudio || !voice.supportsQuran) EmeraldLight.copy(alpha = 0.2f) else GoldAccent.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = when {
                                                    downloadedClips > 0 -> "محمل بدون نت ✓"
                                                    !voice.supportsQuran -> "صوت قراءة بدون نت ✓"
                                                    voice.everyAyahFolder != null -> "عبر الإنترنت + تحميل"
                                                    else -> "تلاوة عبر الإنترنت"
                                                },
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (hasOfflineAudio || !voice.supportsQuran) EmeraldLight else GoldAccent,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = voice.nameAr,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            textAlign = TextAlign.End,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = voice.subtitleAr,
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.72f),
                                        textAlign = TextAlign.End,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) Color.White.copy(alpha = 0.18f)
                                            else Color.White.copy(alpha = 0.08f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.RecordVoiceOver,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackgroundSelectorBottomSheet(
    selectedBackgroundId: String,
    customBgPath: String,
    onSelectBackground: (String) -> Unit,
    onCustomPhotoPicked: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isCopyingPhoto by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            isCopyingPhoto = true
            scope.launch {
                val savedPath = copyPickerImageToAppFiles(context, uri)
                isCopyingPhoto = false
                if (savedPath != null) {
                    onCustomPhotoPicked(savedPath)
                    onDismiss()
                }
            }
        }
    }

    val fileManagerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            isCopyingPhoto = true
            scope.launch {
                val savedPath = copyPickerImageToAppFiles(context, uri)
                isCopyingPhoto = false
                if (savedPath != null) {
                    onCustomPhotoPicked(savedPath)
                    onDismiss()
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF17181C),
        contentColor = Color.White,
        dragHandle = { BottomSheetDefaults.DragHandle(color = GoldAccent.copy(alpha = 0.6f)) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = Color.White.copy(alpha = 0.7f))
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "تغيير خلفية القراءة",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "اختر من الخلفيات الجاهزة أو من صور جهازك",
                        fontSize = 11.5.sp,
                        color = GoldAccent
                    )
                }
            }

            // Pick from Gallery & Phone File Manager buttons (Zero-permission)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !isCopyingPhoto,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White.copy(alpha = 0.10f),
                        contentColor = Color.White
                    ),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("pick_custom_bg_button")
                ) {
                    if (isCopyingPhoto) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "من المعرض",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                OutlinedButton(
                    onClick = { fileManagerLauncher.launch(arrayOf("image/*")) },
                    enabled = !isCopyingPhoto,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = GoldAccent.copy(alpha = 0.12f),
                        contentColor = GoldAccent
                    ),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("pick_custom_bg_file_manager_button")
                ) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "مدير الملفات",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            val allOptions = remember(customBgPath) {
                val list = ReaderBackgroundsCatalog.presets.toMutableList()
                if (customBgPath.isNotBlank() && File(customBgPath).exists()) {
                    list.add(0, ReaderBackgroundsCatalog.getPresetOrDefault(ReaderBackgroundsCatalog.CUSTOM_PHOTO_ID))
                }
                list
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(allOptions, key = { it.id }) { preset ->
                    BackgroundPresetCard(
                        preset = preset,
                        customBgPath = customBgPath,
                        isSelected = preset.id == selectedBackgroundId,
                        onClick = {
                            onSelectBackground(preset.id)
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun BackgroundPresetCard(
    preset: ReaderBackgroundPreset,
    customBgPath: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (isSelected) 2.2.dp else 1.dp,
            color = if (isSelected) Color(0xFF38F2DF) else Color.White.copy(alpha = 0.16f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(126.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("bg_preset_${preset.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ReaderBackdropLayer(
                backgroundId = preset.id,
                customBgPath = customBgPath,
                scrimAlpha = 0.28f,
                modifier = Modifier.fillMaxSize()
            )

            if (isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF38F2DF)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Check, contentDescription = "محدد", tint = Color.Black, modifier = Modifier.size(16.dp))
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.62f))
                    .padding(horizontal = 10.dp, vertical = 7.dp)
            ) {
                Text(
                    text = preset.titleAr,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private suspend fun copyPickerImageToAppFiles(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
    return@withContext try {
        val destFile = File(context.filesDir, "custom_reader_bg_${System.currentTimeMillis()}.jpg")
        // Clean up older custom reader images to avoid storage bloat
        context.filesDir.listFiles { f -> f.name.startsWith("custom_reader_bg_") }?.forEach { old ->
            runCatching { old.delete() }
        }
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
