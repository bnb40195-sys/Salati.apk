package com.example.ui.components

import android.content.Context
import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.net.Uri
import android.os.Build
import android.widget.ImageView
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GifBox
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PermMedia
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class SavedCustomMedia(
    val path: String,
    val type: String // "image", "gif", or "video"
)

fun detectPickedMediaType(context: Context, uri: Uri, forceImageOnly: Boolean = false): String {
    if (forceImageOnly) return "image"
    val mime = context.contentResolver.getType(uri).orEmpty().lowercase()
    return when {
        mime.startsWith("video/") -> "video"
        mime == "image/gif" -> "gif"
        mime.startsWith("image/") -> {
            val pathStr = uri.toString().lowercase()
            if (pathStr.endsWith(".gif")) "gif" else "image"
        }
        else -> "image"
    }
}

suspend fun copyMediaUriToInternalStorage(
    context: Context,
    uri: Uri,
    prefix: String,
    forceImageOnly: Boolean = false
): SavedCustomMedia? = withContext(Dispatchers.IO) {
    try {
        val type = detectPickedMediaType(context, uri, forceImageOnly)
        val ext = when (type) {
            "video" -> "mp4"
            "gif" -> "gif"
            else -> "jpg"
        }
        val dir = File(context.filesDir, "custom_media").apply { mkdirs() }
        // Remove previous files for this slot to keep storage tidy
        dir.listFiles { f -> f.name.startsWith("${prefix}_") }?.forEach { old ->
            runCatching { old.delete() }
        }
        val dest = File(dir, "${prefix}_${System.currentTimeMillis()}.$ext")
        context.contentResolver.openInputStream(uri)?.use { input ->
            dest.outputStream().use { output -> input.copyTo(output) }
        }
        if (dest.exists() && dest.length() > 0L) {
            SavedCustomMedia(dest.absolutePath, type)
        } else {
            null
        }
    } catch (_: Exception) {
        null
    }
}

/**
 * Renders a user-picked custom phone background:
 * - "video": muted looping VideoView (does not clash with Adhan audio playback)
 * - "gif": native AnimatedImageDrawable on API 28+ (Coil fallback on API 24-27)
 * - "image": Coil AsyncImage cropped full-bleed
 */
@Composable
fun CustomMediaBackgroundView(
    mediaPath: String,
    mediaType: String,
    isStaticMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val file = remember(mediaPath) {
        mediaPath.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() && it.length() > 0L }
    }
    if (file == null) return

    val inPreview = LocalInspectionMode.current
    if (inPreview) {
        Box(modifier = modifier.background(Color(0xFF0E2921)))
        return
    }

    when {
        mediaType == "video" && !isStaticMode -> {
            key(file.absolutePath) {
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            setVideoURI(Uri.fromFile(file))
                            setOnPreparedListener { mp ->
                                mp.isLooping = true
                                mp.setVolume(0f, 0f)
                                start()
                            }
                            setOnErrorListener { _, _, _ -> true }
                        }
                    },
                    update = { vv ->
                        if (!vv.isPlaying) {
                            runCatching { vv.start() }
                        }
                    },
                    onRelease = { vv ->
                        runCatching { vv.stopPlayback() }
                    },
                    modifier = modifier
                )
            }
        }
        mediaType == "gif" && !isStaticMode && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P -> {
            key(file.absolutePath) {
                AndroidView(
                    factory = { ctx ->
                        ImageView(ctx).apply {
                            scaleType = ImageView.ScaleType.CENTER_CROP
                            runCatching {
                                val source = ImageDecoder.createSource(file)
                                val drawable = ImageDecoder.decodeDrawable(source)
                                setImageDrawable(drawable)
                                (drawable as? AnimatedImageDrawable)?.start()
                            }
                        }
                    },
                    update = { iv ->
                        val anim = iv.drawable as? AnimatedImageDrawable
                        if (anim != null && !anim.isRunning) {
                            runCatching { anim.start() }
                        }
                    },
                    onRelease = { iv ->
                        runCatching {
                            (iv.drawable as? AnimatedImageDrawable)?.stop()
                        }
                    },
                    modifier = modifier
                )
            }
        }
        else -> {
            AsyncImage(
                model = file,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }
    }
}

/**
 * Creator Studio card for picking a custom animated GIF, video, or static image
 * from the phone as the background of the Big Adhan Message, plus a custom phone
 * wallpaper for the main app background. Uses the zero-permission Android Photo Picker.
 */
@Composable
fun CreatorCustomMediaSettingsCard(
    adhanMediaPath: String,
    adhanMediaType: String,
    appCustomBgPath: String,
    onSaveAdhanMedia: (String, String) -> Unit,
    onClearAdhanMedia: () -> Unit,
    onSaveAppCustomBg: (String) -> Unit,
    onClearAppCustomBg: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isCopyingAdhan by remember { mutableStateOf(false) }
    var isCopyingBg by remember { mutableStateOf(false) }

    val adhanFileExists = remember(adhanMediaPath) {
        adhanMediaPath.isNotBlank() && File(adhanMediaPath).let { it.exists() && it.length() > 0L }
    }
    val appBgFileExists = remember(appCustomBgPath) {
        appCustomBgPath.isNotBlank() && File(appCustomBgPath).let { it.exists() && it.length() > 0L }
    }

    val adhanMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isCopyingAdhan = true
            scope.launch {
                val saved = copyMediaUriToInternalStorage(context, uri, prefix = "adhan_bg")
                isCopyingAdhan = false
                if (saved != null) {
                    onSaveAdhanMedia(saved.path, saved.type)
                    val label = when (saved.type) {
                        "video" -> "الفيديو"
                        "gif" -> "الصورة المتحركة"
                        else -> "الصورة الثابتة"
                    }
                    Toast.makeText(context, "تم تعيين $label لرسالة الأذان الكبيرة", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "تعذر قراءة الملف المختار من الهاتف", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val appBgPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isCopyingBg = true
            scope.launch {
                val saved = copyMediaUriToInternalStorage(context, uri, prefix = "app_bg", forceImageOnly = true)
                isCopyingBg = false
                if (saved != null) {
                    onSaveAppCustomBg(saved.path)
                    Toast.makeText(context, "تم تعيين خلفية التطبيق من الهاتف", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "تعذر قراءة الصورة المختارة", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Card 1: Big Adhan Message Custom Phone Media (Image / GIF / Video)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("creator_adhan_custom_media_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.PermMedia, contentDescription = null, tint = GoldAccent)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "وسائط رسالة الأذان الكبيرة من الهاتف",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent
                        )
                        Text(
                            text = "اختر صورة ثابتة أو صورة متحركة (GIF) أو فيديو (بدون صوت) لتظهر خلف نص الأذان",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (adhanFileExists) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black)
                    ) {
                        CustomMediaBackgroundView(
                            mediaPath = adhanMediaPath,
                            mediaType = adhanMediaType,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Black.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = when (adhanMediaType) {
                                        "video" -> Icons.Filled.Videocam
                                        "gif" -> Icons.Filled.GifBox
                                        else -> Icons.Filled.Image
                                    },
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = when (adhanMediaType) {
                                        "video" -> "فيديو من الهاتف"
                                        "gif" -> "صورة متحركة GIF"
                                        else -> "صورة ثابتة"
                                    },
                                    fontSize = 10.5.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            adhanMediaPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                            )
                        },
                        enabled = !isCopyingAdhan,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("creator_pick_adhan_media_btn")
                    ) {
                        if (isCopyingAdhan) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(Icons.Filled.PermMedia, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (adhanFileExists) "تغيير (صورة/GIF/فيديو)" else "إضافة من الهاتف",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (adhanFileExists) {
                        OutlinedButton(
                            onClick = {
                                onClearAdhanMedia()
                                Toast.makeText(context, "تمت استعادة خلفية الأذان الافتراضية", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("creator_clear_adhan_media_btn")
                        ) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف الوسائط المخصصة", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("إزالة", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Card 2: App Background Wallpaper from Phone
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("creator_app_bg_custom_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, EmeraldLight.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Wallpaper, contentDescription = null, tint = EmeraldLight)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "خلفية التطبيق من الهاتف",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "اختر صورة من معرض هاتفك كخلفية رئيسية للتطبيق",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (appBgFileExists) {
                    AsyncImage(
                        model = File(appCustomBgPath),
                        contentDescription = "خلفية التطبيق المختارة من الهاتف",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(96.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            appBgPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isCopyingBg,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("creator_pick_app_bg_btn")
                    ) {
                        if (isCopyingBg) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(Icons.Filled.Wallpaper, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (appBgFileExists) "تغيير الخلفية" else "اختيار صورة من الهاتف",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (appBgFileExists) {
                        OutlinedButton(
                            onClick = {
                                onClearAppCustomBg()
                                Toast.makeText(context, "تمت إزالة الخلفية المخصصة", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("creator_clear_app_bg_btn")
                        ) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "إزالة خلفية الهاتف", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("إزالة", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
