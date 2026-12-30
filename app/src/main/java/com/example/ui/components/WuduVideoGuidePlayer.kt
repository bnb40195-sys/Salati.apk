package com.example.ui.components

import android.media.MediaPlayer
import android.net.Uri
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.WuduMethodStep
import com.example.data.services.DigitFormatter
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

private val WuduTealDeep = Color(0xFF07191A)
private val WuduTealSurface = Color(0xFF0E2627)
private val WuduAquaAccent = Color(0xFF39C5BB)
private val WuduGoldSoft = Color(0xFFECD283)

fun wuduStepIcon(visualKey: String): ImageVector = when (visualKey) {
    "intention" -> Icons.Filled.Favorite
    "hands" -> Icons.Filled.CleanHands
    "mouth" -> Icons.Filled.WaterDrop
    "nose" -> Icons.Filled.Air
    "face" -> Icons.Filled.Face
    "arms" -> Icons.Filled.PanTool
    "head" -> Icons.Filled.Psychology
    "ears" -> Icons.Filled.Hearing
    "feet" -> Icons.Filled.DirectionsWalk
    "dua" -> Icons.Filled.AutoAwesome
    else -> Icons.Filled.WaterDrop
}

/**
 * Unified Wudu method video player:
 * - Plays the user's custom MP4/video from the phone (set in Creator Studio) when configured.
 * - Defaults to a built-in animated step-by-step interactive video guide over the mosque ablution courtyard scene.
 */
@Composable
fun WuduVideoGuidePlayer(
    steps: List<WuduMethodStep>,
    activeStepIndex: Int,
    onSelectStepIndex: (Int) -> Unit,
    customVideoPath: String,
    digitType: String = "western",
    onSpeakText: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val validCustomFile = remember(customVideoPath) {
        customVideoPath.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() && it.length() > 0L }
    }
    var useCustomVideo by remember(validCustomFile?.absolutePath) {
        mutableStateOf(validCustomFile != null)
    }

    val safeIndex = activeStepIndex.coerceIn(0, (steps.size - 1).coerceAtLeast(0))
    val currentStep = steps.getOrNull(safeIndex)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = WuduTealDeep,
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("wudu_video_guide_player")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (useCustomVideo && validCustomFile != null) {
                CustomWuduVideoStage(
                    videoFile = validCustomFile,
                    digitType = digitType,
                    onSwitchToAnimatedGuide = { useCustomVideo = false }
                )
            } else if (currentStep != null) {
                BuiltInWuduAnimatedGuideStage(
                    steps = steps,
                    currentIndex = safeIndex,
                    currentStep = currentStep,
                    hasCustomVideo = validCustomFile != null,
                    digitType = digitType,
                    onSelectStepIndex = onSelectStepIndex,
                    onSpeakStep = onSpeakText,
                    onSwitchToCustomVideo = { useCustomVideo = true }
                )
            }
        }
    }
}

@Composable
private fun BuiltInWuduAnimatedGuideStage(
    steps: List<WuduMethodStep>,
    currentIndex: Int,
    currentStep: WuduMethodStep,
    hasCustomVideo: Boolean,
    digitType: String,
    onSelectStepIndex: (Int) -> Unit,
    onSpeakStep: ((String) -> Unit)?,
    onSwitchToCustomVideo: () -> Unit
) {
    var isPlaying by remember { mutableStateOf(false) }
    var elapsedMs by remember(currentIndex) { mutableLongStateOf(0L) }
    val inPreview = LocalInspectionMode.current
    val previewPainter = if (inPreview) painterResource(R.drawable.img_wudu_guide_hero) else null

    LaunchedEffect(isPlaying, currentIndex, steps.size) {
        if (!isPlaying || steps.isEmpty()) return@LaunchedEffect
        val duration = currentStep.durationMillis.coerceAtLeast(3_000L)
        while (isPlaying && elapsedMs < duration) {
            delay(100L)
            elapsedMs += 100L
        }
        if (isPlaying) {
            val nextIdx = if (currentIndex < steps.lastIndex) currentIndex + 1 else 0
            onSelectStepIndex(nextIdx)
            elapsedMs = 0L
        }
    }

    val rippleTransition = rememberInfiniteTransition(label = "wudu_water_ripple")
    val ripplePhase by rippleTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ripple_phase"
    )
    val progress = (elapsedMs.toFloat() / currentStep.durationMillis.coerceAtLeast(1L)).coerceIn(0f, 1f)

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(225.dp)
                .background(WuduTealDeep)
        ) {
            AsyncImage(
                model = R.drawable.img_wudu_guide_hero,
                contentDescription = "مشهد الوضوء الهادئ",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Deep atmospheric teal-obsidian scrim for crisp Arabic contrast
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color(0xFF041011).copy(alpha = 0.58f),
                            0.5f to Color(0xFF061617).copy(alpha = 0.62f),
                            1f to WuduTealDeep.copy(alpha = 0.96f)
                        )
                    )
            )

            // Rippling water aura behind the active step icon
            if (isPlaying) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height * 0.43f)
                    val maxRadius = size.minDimension * 0.42f
                    val r1 = maxRadius * (0.28f + ripplePhase * 0.72f)
                    val r2 = maxRadius * (0.28f + ((ripplePhase + 0.5f) % 1f) * 0.72f)
                    drawCircle(
                        color = WuduAquaAccent.copy(alpha = (1f - ripplePhase) * 0.42f),
                        radius = r1,
                        center = center,
                        style = Stroke(width = 3f)
                    )
                    drawCircle(
                        color = WuduGoldSoft.copy(alpha = (1f - ((ripplePhase + 0.5f) % 1f)) * 0.30f),
                        radius = r2,
                        center = center,
                        style = Stroke(width = 2.2f)
                    )
                }
            }

            // Top bar badges
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = WuduTealDeep.copy(alpha = 0.80f),
                        border = BorderStroke(0.9.dp, WuduAquaAccent.copy(alpha = 0.60f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SlowMotionVideo,
                                contentDescription = null,
                                tint = WuduAquaAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isPlaying) "يعمل الآن • عرض مرئي" else "فيديو طريقة الوضوء",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (hasCustomVideo) {
                            Surface(
                                onClick = onSwitchToCustomVideo,
                                shape = RoundedCornerShape(999.dp),
                                color = GoldAccent.copy(alpha = 0.22f),
                                border = BorderStroke(0.9.dp, GoldAccent),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("wudu_switch_to_custom_video_btn")
                            ) {
                                Text(
                                    text = "فيديو الهاتف",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = WuduGoldSoft,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = WuduTealDeep.copy(alpha = 0.82f),
                            border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = DigitFormatter.format("${currentIndex + 1}/${steps.size}", digitType),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = WuduGoldSoft,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Center animated step showcase
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
                label = "wudu_step_content",
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 18.dp)
                    .padding(top = 18.dp)
            ) { step ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(WuduAquaAccent.copy(alpha = 0.18f))
                            .border(1.6.dp, if (step.isPillar) GoldAccent else WuduAquaAccent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = wuduStepIcon(step.visualKey),
                            contentDescription = step.titleAr,
                            tint = if (step.isPillar) WuduGoldSoft else WuduAquaAccent,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = DigitFormatter.format("${step.stepNumber}. ${step.titleAr}", digitType),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (step.isPillar) GoldAccent.copy(alpha = 0.24f) else WuduAquaAccent.copy(alpha = 0.22f)
                        ) {
                            Text(
                                text = DigitFormatter.format("×${step.repeatCount}", digitType),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Black,
                                color = if (step.isPillar) WuduGoldSoft else WuduAquaAccent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = step.instructionAr,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = Color.White.copy(alpha = 0.90f),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Linear progress timeline along bottom of stage
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(Color.White.copy(alpha = 0.16f))
            ) {
                val totalProgress = ((currentIndex.toFloat() + progress) / steps.size.coerceAtLeast(1)).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(totalProgress)
                        .background(
                            Brush.horizontalGradient(listOf(WuduAquaAccent, GoldAccent))
                        )
                )
            }
        }

        // Control Bar (Previous, Play/Pause, Next, Listen)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WuduTealSurface)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = {
                            val prev = if (currentIndex > 0) currentIndex - 1 else steps.lastIndex
                            onSelectStepIndex(prev)
                            elapsedMs = 0L
                        },
                        modifier = Modifier.testTag("wudu_prev_step_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipNext,
                            contentDescription = "الخطوة السابقة",
                            tint = Color.White
                        )
                    }

                    FilledIconButton(
                        onClick = {
                            isPlaying = !isPlaying
                            if (isPlaying && onSpeakStep != null) {
                                onSpeakStep("${currentStep.titleAr}. ${currentStep.instructionAr}")
                            }
                        },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = GoldAccent,
                            contentColor = WuduTealDeep
                        ),
                        modifier = Modifier.testTag("wudu_play_pause_btn")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "إيقاف العرض" else "تشغيل العرض"
                        )
                    }

                    IconButton(
                        onClick = {
                            val next = if (currentIndex < steps.lastIndex) currentIndex + 1 else 0
                            onSelectStepIndex(next)
                            elapsedMs = 0L
                        },
                        modifier = Modifier.testTag("wudu_next_step_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipPrevious,
                            contentDescription = "الخطوة التالية",
                            tint = Color.White
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = currentStep.shortBadgeAr,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = WuduGoldSoft,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (onSpeakStep != null) {
                        IconButton(
                            onClick = { onSpeakStep("${currentStep.titleAr}. ${currentStep.instructionAr}. ${currentStep.tipAr}") },
                            modifier = Modifier.testTag("wudu_speak_step_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "الاستماع للشرح",
                                tint = WuduAquaAccent
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomWuduVideoStage(
    videoFile: File,
    digitType: String,
    onSwitchToAnimatedGuide: () -> Unit
) {
    val inPreview = LocalInspectionMode.current
    var isPlaying by remember(videoFile.absolutePath) { mutableStateOf(true) }
    var isMuted by remember { mutableStateOf(false) }
    var positionMs by remember(videoFile.absolutePath) { mutableIntStateOf(0) }
    var durationMs by remember(videoFile.absolutePath) { mutableIntStateOf(1) }
    var videoViewRef by remember(videoFile.absolutePath) { mutableStateOf<VideoView?>(null) }
    var mediaPlayerRef by remember(videoFile.absolutePath) { mutableStateOf<MediaPlayer?>(null) }

    LaunchedEffect(isPlaying, videoViewRef) {
        while (true) {
            val vv = videoViewRef
            if (vv != null && isPlaying) {
                runCatching {
                    positionMs = vv.currentPosition.coerceAtLeast(0)
                    if (vv.duration > 0) durationMs = vv.duration
                }
            }
            delay(400L)
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(225.dp)
                .background(Color.Black)
        ) {
            if (!inPreview) {
                key(videoFile.absolutePath) {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                videoViewRef = this
                                setVideoURI(Uri.fromFile(videoFile))
                                setOnPreparedListener { mp ->
                                    mediaPlayerRef = mp
                                    mp.isLooping = true
                                    val vol = if (isMuted) 0f else 1f
                                    mp.setVolume(vol, vol)
                                    if (mp.duration > 0) durationMs = mp.duration
                                    start()
                                    isPlaying = true
                                }
                                setOnErrorListener { _, _, _ -> true }
                            }
                        },
                        update = { vv ->
                            videoViewRef = vv
                            mediaPlayerRef?.let { mp ->
                                val vol = if (isMuted) 0f else 1f
                                runCatching { mp.setVolume(vol, vol) }
                            }
                        },
                        onRelease = { vv ->
                            runCatching { vv.stopPlayback() }
                            if (videoViewRef === vv) videoViewRef = null
                            mediaPlayerRef = null
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Top overlay badge + switch back to animated guide
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.Black.copy(alpha = 0.72f),
                        border = BorderStroke(0.9.dp, GoldAccent.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Videocam,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "فيديو مخصص من الهاتف",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Surface(
                        onClick = onSwitchToAnimatedGuide,
                        shape = RoundedCornerShape(999.dp),
                        color = Color.Black.copy(alpha = 0.72f),
                        border = BorderStroke(0.8.dp, WuduAquaAccent.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("wudu_switch_to_animated_guide_btn")
                    ) {
                        Text(
                            text = "العرض التفاعلي",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = WuduAquaAccent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        // Custom video transport controls + seek bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(WuduTealSurface)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Slider(
                value = (positionMs.toFloat() / durationMs.coerceAtLeast(1)).coerceIn(0f, 1f),
                onValueChange = { frac ->
                    val target = (frac * durationMs).toInt()
                    positionMs = target
                    runCatching { videoViewRef?.seekTo(target) }
                },
                colors = SliderDefaults.colors(
                    thumbColor = GoldAccent,
                    activeTrackColor = GoldAccent,
                    inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilledIconButton(
                            onClick = {
                                val vv = videoViewRef
                                if (vv != null) {
                                    if (isPlaying) {
                                        runCatching { vv.pause() }
                                        isPlaying = false
                                    } else {
                                        runCatching { vv.start() }
                                        isPlaying = true
                                    }
                                }
                            },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = GoldAccent,
                                contentColor = WuduTealDeep
                            ),
                            modifier = Modifier.testTag("wudu_custom_video_play_pause_btn")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (isPlaying) "إيقاف مؤقت" else "تشغيل"
                            )
                        }
                        IconButton(
                            onClick = { isMuted = !isMuted },
                            modifier = Modifier.testTag("wudu_custom_video_mute_btn")
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = if (isMuted) "إلغاء كتم الصوت" else "كتم الصوت",
                                tint = Color.White
                            )
                        }
                    }

                    Text(
                        text = DigitFormatter.format("${formatVideoClock(positionMs)} / ${formatVideoClock(durationMs)}", digitType),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = WuduGoldSoft
                    )
                }
            }
        }
    }
}

private fun formatVideoClock(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val mins = totalSec / 60
    val secs = totalSec % 60
    return "%d:%02d".format(mins, secs)
}

/**
 * Creator Studio card for changing or resetting the Wudu method video using the zero-permission Android Photo Picker.
 */
@Composable
fun CreatorWuduVideoSettingsCard(
    wuduVideoPath: String,
    onSaveWuduVideo: (String) -> Unit,
    onClearWuduVideo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isCopying by remember { mutableStateOf(false) }

    val videoExists = remember(wuduVideoPath) {
        wuduVideoPath.isNotBlank() && File(wuduVideoPath).let { it.exists() && it.length() > 0L }
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isCopying = true
            scope.launch {
                val saved = copyMediaUriToInternalStorage(context, uri, prefix = "wudu_video")
                isCopying = false
                if (saved != null && saved.type == "video") {
                    onSaveWuduVideo(saved.path)
                    Toast.makeText(context, "تم تحديث فيديو طريقة الوضوء بنجاح", Toast.LENGTH_SHORT).show()
                } else if (saved != null) {
                    runCatching { File(saved.path).delete() }
                    Toast.makeText(context, "الرجاء اختيار ملف فيديو فقط", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "تعذر قراءة ملف الفيديو من الهاتف", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("creator_wudu_video_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, WuduAquaAccent.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.VideoLibrary, contentDescription = null, tint = WuduAquaAccent)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "فيديو طريقة الوضوء (المعلومات الإسلامية)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldLight
                    )
                    Text(
                        text = if (videoExists) {
                            "يتم عرض الفيديو المخصص الذي اخترته من الهاتف في قسم الوضوء"
                        } else {
                            "يتم عرض الدليل المرئي التفاعلي الافتراضي — يمكنك تغييره بفيديو من هاتفك"
                        },
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (videoExists) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black)
                ) {
                    CustomMediaBackgroundView(
                        mediaPath = wuduVideoPath,
                        mediaType = "video",
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, WuduAquaAccent.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "فيديو الوضوء النشط",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        videoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                        )
                    },
                    enabled = !isCopying,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("creator_pick_wudu_video_btn")
                ) {
                    if (isCopying) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (videoExists) "تغيير فيديو الوضوء" else "اختيار فيديو من الهاتف",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (videoExists) {
                    OutlinedButton(
                        onClick = {
                            onClearWuduVideo()
                            Toast.makeText(context, "تمت استعادة العرض التفاعلي الافتراضي للوضوء", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("creator_clear_wudu_video_btn")
                    ) {
                        Icon(Icons.Filled.Restore, contentDescription = "استعادة الافتراضي", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("الافتراضي", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
