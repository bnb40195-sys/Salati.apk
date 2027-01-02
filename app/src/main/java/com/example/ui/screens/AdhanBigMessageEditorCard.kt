package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.FullScreenAdhanActivity
import com.example.R
import com.example.data.local.AppPreferences
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent
import kotlin.math.roundToInt

private val AdhanTextColors: List<Pair<String, Long>> = listOf(
    "أبيض" to 0xFFFFFFFFL,
    "ذهبي" to 0xFFF5C84CL,
    "زمردي" to 0xFF6EE7B7L,
    "سماوي" to 0xFF7DD3FCL,
    "عاجي" to 0xFFFFF8DCL,
    "وردي" to 0xFFF9A8D4L
)

@Composable
fun AdhanBigMessageEditorCard(
    appPreferences: AppPreferences,
    adhanNotificationMode: String,
    onUpdateAdhanNotificationMode: (String) -> Unit,
    onTestAdhanWindowMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val visualMode by appPreferences.adhanWindowVisualMode.collectAsStateWithLifecycle()
    val selectedScene by appPreferences.adhanWindowScene.collectAsStateWithLifecycle()
    val textScale by appPreferences.adhanTextScale.collectAsStateWithLifecycle()
    val textColorHex by appPreferences.adhanTextColorHex.collectAsStateWithLifecycle()
    val offsetX by appPreferences.adhanTextOffsetX.collectAsStateWithLifecycle()
    val offsetY by appPreferences.adhanTextOffsetY.collectAsStateWithLifecycle()
    val customMediaPath by appPreferences.adhanCustomMediaPath.collectAsStateWithLifecycle()
    val customMediaType by appPreferences.adhanCustomMediaType.collectAsStateWithLifecycle()
    val hasCustomPhoneMedia = remember(customMediaPath) {
        customMediaPath.isNotBlank() && java.io.File(customMediaPath).let { it.exists() && it.length() > 0L }
    }

    var previewKey by remember { mutableStateOf("FAJR") }
    var dragOffsetX by remember(offsetX) { mutableFloatStateOf(offsetX) }
    var dragOffsetY by remember(offsetY) { mutableFloatStateOf(offsetY) }
    val calligraphyFont = remember { FontFamily(Font(R.font.amiri, FontWeight.Bold)) }

    val previewDrawable = remember(selectedScene, previewKey) {
        when (selectedScene) {
            "twilight_mosque" -> R.drawable.img_bg_twilight_mosque
            "kaaba_night" -> R.drawable.img_kaaba_banner
            "emerald_lantern" -> R.drawable.img_bg_emerald_lantern
            "minarets_sunset" -> R.drawable.mosque_banner
            else -> when (previewKey) {
                "FAJR" -> R.drawable.img_bg_emerald_lantern
                "FRIDAY_FIRST" -> R.drawable.img_nabawi_banner
                "FRIDAY_SECOND" -> R.drawable.img_aqsa_banner
                else -> R.drawable.img_bg_twilight_mosque
            }
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("adhan_window_mode_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Fullscreen, contentDescription = null, tint = GoldAccent)
                    Column {
                        Text(
                            text = "تعديل الرسالة الكبيرة للأذان",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent
                        )
                        Text(
                            text = "خصّص حجم ولون ومكان الخط والخلفية (تظهر عند التنبيه بدون أزرار تحرير)",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = {
                        appPreferences.resetAdhanTextStyle()
                        dragOffsetX = 0f
                        dragOffsetY = 0f
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("adhan_text_reset_btn")
                ) {
                    Icon(
                        Icons.Filled.RestartAlt,
                        contentDescription = "إعادة ضبط الخط",
                        tint = EmeraldLight
                    )
                }
            }

            // Notification mode (normal vs full screen)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "normal" to "نافذة إشعار عادية",
                    "fullscreen" to "شاشة كاملة تملأ الهاتف"
                ).forEach { (modeKey, modeTitle) ->
                    val selected = adhanNotificationMode == modeKey
                    Surface(
                        onClick = { onUpdateAdhanNotificationMode(modeKey) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(
                            1.5.dp,
                            if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("adhan_mode_$modeKey")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { onUpdateAdhanNotificationMode(modeKey) }
                            )
                            Text(
                                text = modeTitle,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Live draggable preview canvas (drag to move text in the screen)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(Icons.Filled.OpenWith, contentDescription = null, tint = EmeraldLight, modifier = Modifier.size(16.dp))
                Text(
                    text = "اسحب النص لتحريكه في الشاشة",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(
                    listOf(
                        "FAJR" to "الفجر",
                        "FRIDAY_FIRST" to "الجمعة الأول",
                        "FRIDAY_SECOND" to "الجمعة الثاني",
                        "MAGHRIB" to "المغرب"
                    )
                ) { (k, label) ->
                    FilterChip(
                        selected = previewKey == k,
                        onClick = { previewKey = k },
                        label = { Text(label, fontSize = 11.sp) },
                        modifier = Modifier.testTag("adhan_preview_mode_$k")
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = {
                                appPreferences.setAdhanTextOffset(dragOffsetX, dragOffsetY)
                            },
                            onDragCancel = {
                                appPreferences.setAdhanTextOffset(dragOffsetX, dragOffsetY)
                            }
                        ) { change, dragAmount ->
                            change.consume()
                            val deltaXdp = with(density) { dragAmount.x.toDp().value }
                            val deltaYdp = with(density) { dragAmount.y.toDp().value }
                            // Preview height ~210dp represents ~65% of full phone screen; scale motion naturally
                            dragOffsetX = (dragOffsetX + deltaXdp * 1.4f).coerceIn(-160f, 160f)
                            dragOffsetY = (dragOffsetY + deltaYdp * 1.6f).coerceIn(-220f, 220f)
                        }
                    }
                    .testTag("adhan_preview_drag_canvas")
            ) {
                if (hasCustomPhoneMedia) {
                    com.example.ui.components.CustomMediaBackgroundView(
                        mediaPath = customMediaPath,
                        mediaType = customMediaType,
                        isStaticMode = visualMode == "static",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = previewDrawable),
                        contentDescription = "معاينة خلفية الأذان",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.82f),
                                    Color.Black.copy(alpha = 0.36f),
                                    Color.Black.copy(alpha = 0.72f)
                                )
                            )
                        )
                )
                val fillCol = Color(textColorHex)
                val (line1, line2) = when (previewKey) {
                    "FAJR" -> "الصَّلَاةُ خَيْرٌ" to "مِنَ النَّوْمِ"
                    "FRIDAY_FIRST" -> "الأذان الأول" to "ليوم الجمعة"
                    "FRIDAY_SECOND" -> "الأذان الثاني" to "لصلاة الجمعة"
                    else -> "اللهُ أَكْبَرُ" to "اللهُ أَكْبَرُ"
                }
                val previewSize = (32f * textScale).coerceIn(18f, 52f).sp
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset {
                            IntOffset(
                                x = with(density) { (dragOffsetX * 0.45f).dp.roundToPx() },
                                y = with(density) { (dragOffsetY * 0.35f).dp.roundToPx() }
                            )
                        }
                ) {
                    listOf(line1, line2).forEach { phrase ->
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = phrase,
                                fontFamily = calligraphyFont,
                                fontSize = previewSize,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                style = TextStyle(
                                    color = Color.Black,
                                    drawStyle = Stroke(width = 8f, join = StrokeJoin.Round),
                                    shadow = Shadow(Color.Black, Offset(0f, 3f), 12f)
                                )
                            )
                            Text(
                                text = phrase,
                                fontFamily = calligraphyFont,
                                fontSize = previewSize,
                                fontWeight = FontWeight.Bold,
                                color = fillCol,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Font size zoom in / out
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "تصغير وتكبير الخط (${(textScale * 100).roundToInt()}%)",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = { appPreferences.setAdhanTextScale(textScale - 0.1f) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("adhan_text_zoom_out_btn")
                    ) {
                        Icon(Icons.Filled.Remove, contentDescription = "تصغير الخط", tint = GoldAccent)
                    }
                    Slider(
                        value = textScale,
                        onValueChange = { appPreferences.setAdhanTextScale(it) },
                        valueRange = 0.6f..1.6f,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("adhan_text_scale_slider"),
                        colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = GoldAccent)
                    )
                    IconButton(
                        onClick = { appPreferences.setAdhanTextScale(textScale + 0.1f) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("adhan_text_zoom_in_btn")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "تكبير الخط", tint = GoldAccent)
                    }
                }
            }

            // Font color swatches
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "لون خط الأذان",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(AdhanTextColors) { (label, hex) ->
                        val selected = textColorHex == hex
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { appPreferences.setAdhanTextColorHex(hex) }
                                .testTag("adhan_text_color_$label"),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(hex),
                                border = BorderStroke(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) GoldAccent else Color.Gray.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier.size(34.dp)
                            ) {
                                if (selected) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Filled.Check,
                                            contentDescription = label,
                                            tint = Color.Black,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            Text(
                text = "خلفية ونمط شاشة الأذان",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "animated" to "صورة متحركة",
                    "video" to "فيديو",
                    "static" to "صورة ثابتة"
                ).forEach { (vMode, vTitle) ->
                    val selected = visualMode == vMode
                    FilterChip(
                        selected = selected,
                        onClick = {
                            appPreferences.setAdhanWindowVisualMode(vMode)
                            onUpdateAdhanNotificationMode("fullscreen")
                        },
                        label = { Text(text = vTitle, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("adhan_visual_mode_$vMode"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldAccent.copy(alpha = 0.2f),
                            selectedLabelColor = GoldAccent
                        )
                    )
                }
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(
                    listOf(
                        "auto" to "تلقائي حسب الصلاة",
                        "emerald_lantern" to "فانوس الزمرد",
                        "minarets_sunset" to "مآذن الحرم",
                        "twilight_mosque" to "مسجد الغسق",
                        "kaaba_night" to "الكعبة المشرفة"
                    )
                ) { (sceneKey, sceneTitle) ->
                    val selected = selectedScene == sceneKey
                    FilterChip(
                        selected = selected,
                        onClick = { appPreferences.setAdhanWindowScene(sceneKey) },
                        label = { Text(sceneTitle, fontSize = 11.sp) },
                        modifier = Modifier.testTag("adhan_scene_$sceneKey"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onTestAdhanWindowMode,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("test_adhan_window_mode_button")
                ) {
                    Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("تشغيل الأذان والرسالة معاً", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }

                OutlinedButton(
                    onClick = {
                        val city = appPreferences.selectedCity.value.nameAr
                        val (pName, pTime) = when (previewKey) {
                            "FAJR" -> "صلاة الفجر" to "05:00"
                            "FRIDAY_FIRST" -> "الجمعة الأول" to "12:15"
                            "FRIDAY_SECOND" -> "الجمعة الثاني" to "12:35"
                            else -> "صلاة المغرب" to "18:15"
                        }
                        val resolvedSoundId = when (previewKey) {
                            "FAJR" -> appPreferences.fajrAdhanSound.value
                            "FRIDAY_FIRST" -> appPreferences.fridayFirstAdhanSound.value
                            "FRIDAY_SECOND" -> appPreferences.fridaySecondAdhanSound.value
                            else -> appPreferences.maghribAdhanSound.value
                        }.let { if (it.isBlank() || it == "default") appPreferences.selectedMuadhin.value else it }
                            .ifBlank { "raw_adhan_complete" }
                        val customContentManager = com.example.data.local.CustomContentManager(context.applicationContext)
                        val audioEntry = customContentManager.adhanAudios.value.find { it.id == resolvedSoundId }
                        val resolvedUrl: String? = audioEntry?.audioUrl?.takeIf {
                            resolvedSoundId.startsWith("custom_snd_") || !it.startsWith("android.resource://")
                        }
                        val muadhinName = audioEntry?.nameAr.orEmpty()
                        val startedByService = com.example.data.services.AdhanAlertForegroundService.startAdhan(
                            context = context.applicationContext,
                            prayerName = pName,
                            prayerTime = pTime,
                            cityName = city,
                            muadhinName = muadhinName,
                            prayerTypeName = previewKey,
                            isFullScreenMode = true,
                            soundId = resolvedSoundId,
                            soundUrl = resolvedUrl
                        )
                        if (!startedByService) {
                            com.example.data.services.PrayerNotificationManager(context.applicationContext)
                                .showAdhanAlertNotification(
                                    prayerName = pName,
                                    prayerTime = pTime,
                                    cityName = city,
                                    isFullScreenMode = true,
                                    muadhinName = muadhinName,
                                    soundId = resolvedSoundId,
                                    soundUrl = resolvedUrl,
                                    prayerTypeName = previewKey,
                                    audioStartedByService = false
                                )
                        }
                        com.example.data.services.AdhanAlertForegroundService.launchFullScreenActivity(
                            context = context,
                            prayerName = pName,
                            prayerTime = pTime,
                            cityName = city,
                            muadhinName = muadhinName,
                            prayerTypeName = previewKey,
                            soundId = resolvedSoundId,
                            soundUrl = resolvedUrl,
                            audioStartedByService = startedByService
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("open_adhan_visual_preview_btn")
                ) {
                    Icon(Icons.Filled.PlayCircleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("معاينة مع الأذان", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}
