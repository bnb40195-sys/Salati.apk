package com.example.ui.components

import android.media.MediaPlayer
import android.net.Uri
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
 * Returns the bundled photorealistic offline AI-generated human Wudu demonstration frame
 * corresponding to each step visualKey. Works 100% offline with zero network required.
 */
fun wuduStepDrawableRes(visualKey: String): Int = when (visualKey) {
    "intention" -> R.drawable.img_wudu_step_niyyah
    "hands" -> R.drawable.img_wudu_step_hands
    "mouth" -> R.drawable.img_wudu_step_mouth
    "nose" -> R.drawable.img_wudu_step_nose
    "face" -> R.drawable.img_wudu_step_face
    "arms" -> R.drawable.img_wudu_step_arms
    "head" -> R.drawable.img_wudu_step_head
    "ears" -> R.drawable.img_wudu_step_ears
    "feet" -> R.drawable.img_wudu_step_feet
    "dua" -> R.drawable.img_wudu_step_dua
    else -> R.drawable.img_wudu_guide_hero
}

/**
 * Unified offline Wudu demonstration video player:
 * - Defaults to a realistic human-style AI-illustrated step-by-step animated offline video
 *   with smooth Ken Burns camera motion, crossfades, progress timeline, speed & narration controls.
 * - Seamlessly plays a creator-uploaded MP4 video from the phone when configured in Creator Studio.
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
    var showFullscreen by remember { mutableStateOf(false) }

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
                    isFullscreen = false,
                    onSelectStepIndex = onSelectStepIndex,
                    onSpeakStep = onSpeakText,
                    onToggleFullscreen = { showFullscreen = true },
                    onSwitchToCustomVideo = { useCustomVideo = true }
                )
            }
        }
    }

    if (showFullscreen && !useCustomVideo && currentStep != null) {
        Dialog(
            onDismissRequest = { showFullscreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .padding(vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                BuiltInWuduAnimatedGuideStage(
                    steps = steps,
                    currentIndex = safeIndex,
                    currentStep = currentStep,
                    hasCustomVideo = validCustomFile != null,
                    digitType = digitType,
                    isFullscreen = true,
                    onSelectStepIndex = onSelectStepIndex,
                    onSpeakStep = onSpeakText,
                    onToggleFullscreen = { showFullscreen = false },
                    onSwitchToCustomVideo = {
                        showFullscreen = false
                        useCustomVideo = true
                    }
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
    isFullscreen: Boolean,
    onSelectStepIndex: (Int) -> Unit,
    onSpeakStep: ((String) -> Unit)?,
    onToggleFullscreen: () -> Unit,
    onSwitchToCustomVideo: () -> Unit
) {
    var isPlaying by remember { mutableStateOf(false) }
    var autoNarrate by remember { mutableStateOf(true) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var elapsedMs by remember(currentIndex) { mutableLongStateOf(0L) }

    val speedOptions = remember { listOf(0.75f, 1.0f, 1.5f) }
    val effectiveDuration = (currentStep.durationMillis.coerceAtLeast(3_000L) / playbackSpeed).toLong()

    LaunchedEffect(isPlaying, currentIndex, steps.size, effectiveDuration) {
        if (!isPlaying || steps.isEmpty()) return@LaunchedEffect
        if (autoNarrate && onSpeakStep != null && elapsedMs == 0L) {
            onSpeakStep("${currentStep.titleAr}. ${currentStep.instructionAr}")
        }
        while (isPlaying && elapsedMs < effectiveDuration) {
            delay(80L)
            elapsedMs += 80L
        }
        if (isPlaying) {
            val nextIdx = if (currentIndex < steps.lastIndex) currentIndex + 1 else 0
            onSelectStepIndex(nextIdx)
            elapsedMs = 0L
        }
    }

    // Smooth cinematic Ken Burns camera motion resembling a calm instructional video
    val motionTransition = rememberInfiniteTransition(label = "wudu_human_video_motion")
    val kbScale by motionTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (isPlaying) 1.09f else 1.01f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wudu_kb_scale"
    )
    val kbPanX by motionTransition.animateFloat(
        initialValue = if (isPlaying) -14f else 0f,
        targetValue = if (isPlaying) 14f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wudu_kb_pan"
    )

    val stepProgress = (elapsedMs.toFloat() / effectiveDuration.coerceAtLeast(1L)).coerceIn(0f, 1f)
    val stageHeight = if (isFullscreen) 420.dp else 245.dp

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(stageHeight)
                .clip(if (isFullscreen) RoundedCornerShape(0.dp) else RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                .background(WuduTealDeep)
                .clickable {
                    isPlaying = !isPlaying
                    if (isPlaying && autoNarrate && onSpeakStep != null) {
                        onSpeakStep("${currentStep.titleAr}. ${currentStep.instructionAr}")
                    }
                }
        ) {
            // Photorealistic AI-generated human Wudu demonstration frame with smooth transitions
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = { fadeIn(tween(420)) togetherWith fadeOut(tween(320)) },
                label = "wudu_frame_crossfade",
                modifier = Modifier.fillMaxSize()
            ) { step ->
                Image(
                    painter = painterResource(wuduStepDrawableRes(step.visualKey)),
                    contentDescription = "عرض واقعي لخطوة ${step.titleAr}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = kbScale
                            scaleY = kbScale
                            translationX = kbPanX
                        }
                )
            }

            // Light cinematic scrim ONLY at top & bottom so the person performing Wudu stays crystal clear
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.56f),
                            0.24f to Color.Transparent,
                            0.58f to Color.Transparent,
                            1f to WuduTealDeep.copy(alpha = 0.94f)
                        )
                    )
            )

            // Top bar badges
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = WuduTealDeep.copy(alpha = 0.78f),
                        border = BorderStroke(0.9.dp, WuduAquaAccent.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Videocam else Icons.Filled.SlowMotionVideo,
                                contentDescription = null,
                                tint = WuduAquaAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isPlaying) "يعمل الآن • بدون نت" else "فيديو الوضوء الواقعي • بدون نت",
                                fontSize = 10.5.sp,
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
                                color = GoldAccent.copy(alpha = 0.25f),
                                border = BorderStroke(0.9.dp, GoldAccent),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("wudu_switch_to_custom_video_btn")
                            ) {
                                Text(
                                    text = "فيديو الهاتف",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = WuduGoldSoft,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = WuduTealDeep.copy(alpha = 0.80f),
                            border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = DigitFormatter.format("${currentIndex + 1}/${steps.size}", digitType),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = WuduGoldSoft,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Center play button overlay when paused
            if (!isPlaying) {
                Surface(
                    shape = CircleShape,
                    color = GoldAccent.copy(alpha = 0.90f),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(58.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "تشغيل فيديو الوضوء",
                            tint = WuduTealDeep,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            }

            // Bottom caption overlay
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = DigitFormatter.format("${currentStep.stepNumber}. ${currentStep.titleAr}", digitType),
                            fontSize = if (isFullscreen) 19.sp else 16.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (currentStep.isPillar) GoldAccent.copy(alpha = 0.28f) else WuduAquaAccent.copy(alpha = 0.28f)
                        ) {
                            Text(
                                text = DigitFormatter.format("×${currentStep.repeatCount}", digitType),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = if (currentStep.isPillar) WuduGoldSoft else WuduAquaAccent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color.Black.copy(alpha = 0.5f)
                        ) {
                            Text(
                                text = currentStep.shortBadgeAr,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = currentStep.instructionAr,
                        fontSize = if (isFullscreen) 13.5.sp else 11.5.sp,
                        lineHeight = if (isFullscreen) 20.sp else 17.sp,
                        color = Color.White.copy(alpha = 0.93f),
                        maxLines = if (isFullscreen) 4 else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Segmented timeline bar along bottom edge (tap step segments)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(Color.White.copy(alpha = 0.16f)),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                steps.forEachIndexed { idx, _ ->
                    val segFill = when {
                        idx < currentIndex -> 1f
                        idx == currentIndex -> stepProgress
                        else -> 0f
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(Color.White.copy(alpha = 0.2f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(segFill)
                                .background(
                                    Brush.horizontalGradient(listOf(WuduAquaAccent, GoldAccent))
                                )
                        )
                    }
                }
            }
        }

        // Video Transport Control Bar
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WuduTealSurface)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = {
                            val prev = if (currentIndex > 0) currentIndex - 1 else steps.lastIndex
                            onSelectStepIndex(prev)
                            elapsedMs = 0L
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("wudu_prev_step_btn")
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
                            if (isPlaying && autoNarrate && onSpeakStep != null) {
                                onSpeakStep("${currentStep.titleAr}. ${currentStep.instructionAr}")
                            }
                        },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = GoldAccent,
                            contentColor = WuduTealDeep
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("wudu_play_pause_btn")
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
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("wudu_next_step_btn")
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
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    // Speed pill
                    Surface(
                        onClick = {
                            val nextIdx = (speedOptions.indexOf(playbackSpeed) + 1) % speedOptions.size
                            playbackSpeed = speedOptions[nextIdx]
                        },
                        shape = RoundedCornerShape(8.dp),
                        color = WuduAquaAccent.copy(alpha = 0.16f),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                            Text(
                                text = DigitFormatter.format("${playbackSpeed}×", digitType),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = WuduAquaAccent
                            )
                        }
                    }

                    if (onSpeakStep != null) {
                        IconButton(
                            onClick = {
                                autoNarrate = !autoNarrate
                                if (autoNarrate) {
                                    onSpeakStep("${currentStep.titleAr}. ${currentStep.instructionAr}")
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("wudu_speak_step_btn")
                        ) {
                            Icon(
                                imageVector = if (autoNarrate) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                contentDescription = if (autoNarrate) "كتم الشرح الصوتي" else "تفعيل الشرح الصوتي",
                                tint = if (autoNarrate) WuduAquaAccent else Color.White.copy(alpha = 0.6f)
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleFullscreen,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("wudu_fullscreen_btn")
                    ) {
                        Icon(
                            imageVector = if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                            contentDescription = if (isFullscreen) "إنهاء ملء الشاشة" else "عرض ملء الشاشة",
                            tint = GoldAccent
                        )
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
                .height(245.dp)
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
                            text = "الفيديو الواقعي",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = WuduAquaAccent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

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
                            "يعمل الآن فيديو الوضوء الواقعي المدمج بدون نت — يمكنك استبداله بفيديو من هاتفك"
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
                            Toast.makeText(context, "تمت استعادة فيديو الوضوء الواقعي المدمج بدون نت", Toast.LENGTH_SHORT).show()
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
