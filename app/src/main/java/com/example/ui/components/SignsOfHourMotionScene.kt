package com.example.ui.components

import android.net.Uri
import android.widget.VideoView
import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.local.MajorSignVisualType
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Celestial Indigo-Amethyst & Burnished Gold backdrop for Signs of the Hour.
 */
@Composable
fun CosmicSignsBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "cosmic_bg")
    val starPulse by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_pulse"
    )
    val cometShift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(8200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "comet_shift"
    )

    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF060917),
                        Color(0xFF0E1330),
                        Color(0xFF160E2A),
                        Color(0xFF070A16)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Top-left luminous golden-amber nebula orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFF59E0B).copy(alpha = 0.48f),
                        Color(0xFF7C3AED).copy(alpha = 0.25f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.16f, h * 0.10f),
                    radius = w * 0.36f
                ),
                radius = w * 0.36f,
                center = Offset(w * 0.16f, h * 0.10f)
            )
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFDE68A), Color(0xFFD97706))
                ),
                radius = w * 0.085f,
                center = Offset(w * 0.15f, h * 0.085f),
                alpha = 0.65f
            )

            // Bottom-right serene teal-sapphire nebula
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF2DD4BF).copy(alpha = 0.28f),
                        Color(0xFF312E81).copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.86f, h * 0.88f),
                    radius = w * 0.30f
                ),
                radius = w * 0.30f,
                center = Offset(w * 0.86f, h * 0.88f)
            )
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.42f), Color(0xFF1E1B4B))
                ),
                radius = w * 0.07f,
                center = Offset(w * 0.87f, h * 0.89f)
            )

            // Twinkling cosmic star points
            val starCoords = listOf(
                0.12f to 0.19f, 0.26f to 0.13f, 0.42f to 0.22f, 0.65f to 0.14f, 0.84f to 0.19f,
                0.08f to 0.34f, 0.33f to 0.41f, 0.56f to 0.36f, 0.78f to 0.44f, 0.93f to 0.32f,
                0.18f to 0.57f, 0.47f to 0.63f, 0.71f to 0.55f, 0.89f to 0.68f, 0.14f to 0.78f,
                0.38f to 0.84f, 0.63f to 0.81f, 0.82f to 0.94f, 0.27f to 0.92f, 0.52f to 0.08f
            )
            starCoords.forEachIndexed { idx, (sx, sy) ->
                val alpha = if (idx % 2 == 0) starPulse else (1.35f - starPulse).coerceIn(0.25f, 1f)
                val sz = if (idx % 3 == 0) 4.5f else 3f
                val tint = if (idx % 4 == 0) Color(0xFFFDE68A) else Color(0xFFE0E7FF)
                drawCircle(
                    color = tint.copy(alpha = alpha * 0.82f),
                    radius = sz * 0.6f,
                    center = Offset(w * sx, h * sy)
                )
            }

            // Diagonal golden-indigo celestial streaks
            val streaks = listOf(
                Triple(0.05f to 0.26f, 0.36f to 0.19f, 0f),
                Triple(0.38f to 0.45f, 0.96f to 0.31f, 0.33f),
                Triple(0.68f to 0.88f, 0.98f to 0.80f, 0.66f)
            )
            streaks.forEach { (start, end, offsetPhase) ->
                val p = (cometShift + offsetPhase) % 1f
                val sx = w * start.first
                val sy = h * start.second
                val ex = w * end.first
                val ey = h * end.second
                drawLine(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFFFDE68A).copy(alpha = 0.6f), Color(0xFF818CF8).copy(alpha = 0.35f), Color.Transparent),
                        start = Offset(sx, sy),
                        end = Offset(ex, ey)
                    ),
                    start = Offset(sx, sy),
                    end = Offset(ex, ey),
                    strokeWidth = 2.4f,
                    cap = StrokeCap.Round
                )
                val cx = sx + (ex - sx) * p
                val cy = sy + (ey - sy) * p
                drawCircle(
                    color = Color(0xFFFFFBEB).copy(alpha = 0.85f),
                    radius = 3.2f,
                    center = Offset(cx, cy)
                )
            }
        }
        content()
    }
}

@DrawableRes
fun majorSignDrawableRes(visualType: MajorSignVisualType): Int = when (visualType) {
    MajorSignVisualType.MAHDI -> R.drawable.img_sign_mahdi
    MajorSignVisualType.DAJJAL -> R.drawable.img_sign_dajjal
    MajorSignVisualType.ISA_DESCENT -> R.drawable.img_sign_isa
    MajorSignVisualType.YAJUJ_MAJUJ -> R.drawable.img_sign_yajuj
    MajorSignVisualType.THREE_KHUSUF -> R.drawable.img_sign_khusuf
    MajorSignVisualType.SMOKE -> R.drawable.img_sign_smoke
    MajorSignVisualType.SUN_FROM_WEST -> R.drawable.img_sign_sun_west
    MajorSignVisualType.DABBAH -> R.drawable.img_sign_dabbah
    MajorSignVisualType.GATHERING_FIRE -> R.drawable.img_sign_fire
}

@RawRes
fun majorSignVideoRawRes(visualType: MajorSignVisualType): Int = when (visualType) {
    MajorSignVisualType.MAHDI -> R.raw.vid_sign_mahdi
    MajorSignVisualType.DAJJAL -> R.raw.vid_sign_dajjal
    MajorSignVisualType.ISA_DESCENT -> R.raw.vid_sign_isa
    MajorSignVisualType.YAJUJ_MAJUJ -> R.raw.vid_sign_yajuj
    MajorSignVisualType.THREE_KHUSUF -> R.raw.vid_sign_khusuf
    MajorSignVisualType.SMOKE -> R.raw.vid_sign_smoke
    MajorSignVisualType.SUN_FROM_WEST -> R.raw.vid_sign_sun_west
    MajorSignVisualType.DABBAH -> R.raw.vid_sign_dabbah
    MajorSignVisualType.GATHERING_FIRE -> R.raw.vid_sign_fire
}

/**
 * Plays either a user-selected custom video file or the pre-bundled offline MP4 illustration video for a Major Sign,
 * with seamless Canvas fallback when previewing, buffering, or on devices without H.264 codecs.
 */
@Composable
fun SignsOfHourVideoScene(
    visualType: MajorSignVisualType,
    isPaused: Boolean = false,
    customVideoPath: String? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isInspection = LocalInspectionMode.current
    val rawResId = remember(visualType) { majorSignVideoRawRes(visualType) }
    val validCustomPath = remember(customVideoPath) {
        customVideoPath?.takeIf { it.isNotBlank() && File(it).exists() }
    }
    val sourceKey = remember(rawResId, validCustomPath) { validCustomPath ?: "raw:$rawResId" }
    var isVideoReady by remember(sourceKey) { mutableStateOf(false) }
    var hasError by remember(sourceKey) { mutableStateOf(false) }
    var videoViewRef by remember(sourceKey) { mutableStateOf<VideoView?>(null) }

    LaunchedEffect(isPaused, isVideoReady, videoViewRef) {
        val vv = videoViewRef ?: return@LaunchedEffect
        try {
            if (isPaused) {
                if (vv.isPlaying) vv.pause()
            } else if (isVideoReady && !vv.isPlaying) {
                vv.start()
            }
        } catch (_: Exception) {
        }
    }

    DisposableEffect(sourceKey) {
        onDispose {
            try {
                videoViewRef?.stopPlayback()
            } catch (_: Exception) {
            }
            videoViewRef = null
        }
    }

    Box(modifier = modifier) {
        SignsOfHourAnimatedScene(
            visualType = visualType,
            isPaused = isPaused,
            modifier = Modifier.fillMaxSize()
        )

        if (!isInspection && !hasError) {
            key(sourceKey) {
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            videoViewRef = this
                            setOnPreparedListener { mp ->
                                try {
                                    mp.isLooping = true
                                    mp.setVolume(0f, 0f)
                                    isVideoReady = true
                                    if (!isPaused) start()
                                } catch (_: Exception) {
                                    hasError = true
                                }
                            }
                            setOnErrorListener { _, _, _ ->
                                hasError = true
                                true
                            }
                            try {
                                if (validCustomPath != null) {
                                    setVideoPath(validCustomPath)
                                } else {
                                    val uri = Uri.parse("android.resource://${context.packageName}/$rawResId")
                                    setVideoURI(uri)
                                }
                            } catch (_: Exception) {
                                hasError = true
                            }
                        }
                    },
                    update = { vv ->
                        videoViewRef = vv
                        try {
                            if (isPaused && vv.isPlaying) {
                                vv.pause()
                            } else if (!isPaused && isVideoReady && !vv.isPlaying) {
                                vv.start()
                            }
                        } catch (_: Exception) {
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(if (isVideoReady && !hasError) 1f else 0f)
                )
            }
        }
    }
}

/**
 * Bespoke 100% offline looping motion visual for each of the 9 Major Signs.
 * Serves as fallback / preview layer underneath SignsOfHourVideoScene.
 */
@Composable
fun SignsOfHourAnimatedScene(
    visualType: MajorSignVisualType,
    isPaused: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "sign_motion_${visualType.name}")
    val rawPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "motion_phase"
    )
    val rawPulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "motion_pulse"
    )
    val phase = if (isPaused) 0.35f else rawPhase
    val pulse = if (isPaused) 0.55f else rawPulse

    Canvas(modifier = modifier) {
        when (visualType) {
            MajorSignVisualType.MAHDI -> drawMahdiMarchScene(phase, pulse)
            MajorSignVisualType.DAJJAL -> drawDajjalFitnahScene(phase, pulse)
            MajorSignVisualType.ISA_DESCENT -> drawIsaDescentScene(phase, pulse)
            MajorSignVisualType.YAJUJ_MAJUJ -> drawYajujMajujScene(phase, pulse)
            MajorSignVisualType.THREE_KHUSUF -> drawThreeKhusufScene(phase, pulse)
            MajorSignVisualType.SMOKE -> drawDukhanSmokeScene(phase, pulse)
            MajorSignVisualType.SUN_FROM_WEST -> drawSunFromWestScene(phase, pulse)
            MajorSignVisualType.DABBAH -> drawDabbahScene(phase, pulse)
            MajorSignVisualType.GATHERING_FIRE -> drawGatheringFireScene(phase, pulse)
        }
    }
}

private fun DrawScope.drawMahdiMarchScene(phase: Float, pulse: Float) {
    val w = size.width
    val h = size.height
    drawRect(
        Brush.verticalGradient(
            listOf(Color(0xFF423A30), Color(0xFF8D7B61), Color(0xFFD6B98D), Color(0xFF282018))
        )
    )
    // Sun glow behind clouds
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFFFF3C4).copy(alpha = 0.65f + pulse * 0.2f), Color.Transparent),
            center = Offset(w * 0.68f, h * 0.35f),
            radius = w * 0.42f
        ),
        radius = w * 0.42f,
        center = Offset(w * 0.68f, h * 0.35f)
    )
    // Drifting clouds
    val cloudOffset = (phase * w * 0.25f)
    drawOval(
        color = Color(0xFFF3E5CF).copy(alpha = 0.48f),
        topLeft = Offset((w * 0.15f + cloudOffset) % (w * 1.1f) - w * 0.1f, h * 0.18f),
        size = Size(w * 0.42f, h * 0.17f)
    )
    // Marching silhouettes horizon + spear banners
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF2A2118), Color(0xFF0E0B09))),
        topLeft = Offset(0f, h * 0.64f),
        size = Size(w, h * 0.36f)
    )
    val bob = sin(phase * 2f * PI.toFloat() * 2f) * 3.5f
    val ranks = listOf(0.08f, 0.18f, 0.29f, 0.40f, 0.50f, 0.61f, 0.72f, 0.83f, 0.92f)
    ranks.forEachIndexed { idx, rx ->
        val isCenterLeader = idx == 4
        val sw = if (isCenterLeader) w * 0.085f else w * 0.055f
        val sh = if (isCenterLeader) h * 0.39f else h * 0.31f
        val sway = sin((phase + idx * 0.13f) * 2f * PI.toFloat()) * 2.5f
        val cx = w * rx + sway
        val topY = h - sh + (if (idx % 2 == 0) bob else -bob)
        // Cloak silhouette
        val path = Path().apply {
            moveTo(cx, topY)
            lineTo(cx + sw * 0.65f, h)
            lineTo(cx - sw * 0.65f, h)
            close()
        }
        drawPath(path, Color(0xFF14100C))
        drawCircle(Color(0xFF14100C), radius = sw * 0.28f, center = Offset(cx, topY - sw * 0.12f))
        if (!isCenterLeader) {
            // Spear / Banner line
            drawLine(
                color = Color(0xFF1C1712),
                start = Offset(cx + sw * 0.3f, h * 0.96f),
                end = Offset(cx + sw * 0.35f, topY - h * 0.16f),
                strokeWidth = 3f
            )
            // Fluttering dark banner
            if (idx % 2 == 1) {
                val flagW = w * 0.06f
                val flutter = sin((phase * 4f + idx) * PI.toFloat()) * 4f
                val flag = Path().apply {
                    moveTo(cx + sw * 0.35f, topY - h * 0.15f)
                    lineTo(cx + sw * 0.35f + flagW, topY - h * 0.12f + flutter)
                    lineTo(cx + sw * 0.35f, topY - h * 0.07f)
                    close()
                }
                drawPath(flag, Color(0xFF1B1917))
            }
        }
    }
    // Atmospheric dust mist at bottom
    drawRect(
        brush = Brush.verticalGradient(listOf(Color.Transparent, Color(0xFFD6B98D).copy(alpha = 0.22f))),
        topLeft = Offset(0f, h * 0.75f),
        size = Size(w, h * 0.25f)
    )
}

private fun DrawScope.drawDajjalFitnahScene(phase: Float, pulse: Float) {
    val w = size.width
    val h = size.height
    drawRect(
        Brush.verticalGradient(
            listOf(Color(0xFF283436), Color(0xFF1B2426), Color(0xFF0E1314))
        )
    )
    // Eerie lightning flash occasionally in sky
    val flashAlpha = ((sin(phase * 2f * PI.toFloat() * 3f) + 1f) * 0.5f).let { if (it > 0.85f) 0.45f else 0.04f }
    drawRect(Color(0xFF94A3B8).copy(alpha = flashAlpha))
    // Dead gnarled branches on left and right
    drawLine(Color(0xFF0D1112), Offset(0f, h * 0.5f), Offset(w * 0.26f, h * 0.28f), strokeWidth = 5f)
    drawLine(Color(0xFF0D1112), Offset(w * 0.16f, h * 0.38f), Offset(w * 0.28f, h * 0.18f), strokeWidth = 3f)
    drawLine(Color(0xFF0D1112), Offset(w, h * 0.52f), Offset(w * 0.72f, h * 0.26f), strokeWidth = 5f)
    drawLine(Color(0xFF0D1112), Offset(w * 0.84f, h * 0.36f), Offset(w * 0.70f, h * 0.15f), strokeWidth = 3f)

    // Rocky ground
    drawRect(Color(0xFF121818), topLeft = Offset(0f, h * 0.72f), size = Size(w, h * 0.28f))

    // Hooded dark cloaked figure swaying gently in wind
    val capeSway = sin(phase * 2f * PI.toFloat()) * w * 0.05f
    val cape = Path().apply {
        moveTo(w * 0.50f, h * 0.14f)
        lineTo(w * 0.68f, h * 0.98f)
        lineTo(w * 0.33f, h * 0.98f)
        quadraticTo(w * 0.16f + capeSway, h * 0.62f, w * 0.35f, h * 0.30f)
        close()
    }
    drawPath(cape, Color(0xFF070909))
    // Hood + shadowed face + glowing crimson eye aura
    drawCircle(Color(0xFF0A0C0C), radius = w * 0.075f, center = Offset(w * 0.53f, h * 0.16f))
    drawCircle(Color(0xFFEF4444).copy(alpha = 0.45f + pulse * 0.45f), radius = w * 0.016f, center = Offset(w * 0.55f, h * 0.16f))
    // Floating red fitnah embers
    for (i in 0..8) {
        val px = ((i * 0.13f + phase * 0.4f) % 1f) * w
        val py = ((1f - ((phase + i * 0.17f) % 1f)) * h * 0.85f) + h * 0.1f
        drawCircle(Color(0xFFDC2626).copy(alpha = 0.55f), radius = 2.5f, center = Offset(px, py))
    }
}

private fun DrawScope.drawIsaDescentScene(phase: Float, pulse: Float) {
    val w = size.width
    val h = size.height
    drawRect(
        Brush.verticalGradient(
            listOf(Color(0xFF3E352D), Color(0xFF8C735B), Color(0xFFE7C596), Color(0xFF2B2118))
        )
    )
    // Heavenly golden descending beam
    val beamWidth = w * (0.28f + pulse * 0.08f)
    val beam = Path().apply {
        moveTo(w * 0.5f - beamWidth * 0.35f, 0f)
        lineTo(w * 0.5f + beamWidth * 0.35f, 0f)
        lineTo(w * 0.5f + beamWidth, h * 0.88f)
        lineTo(w * 0.5f - beamWidth, h * 0.88f)
        close()
    }
    drawPath(
        beam,
        Brush.verticalGradient(
            listOf(
                Color(0xFFFFF8E1).copy(alpha = 0.78f),
                Color(0xFFFDE68A).copy(alpha = 0.32f),
                Color.Transparent
            )
        )
    )
    // White Minaret silhouette in Damascus east
    drawRect(Color(0xFFE2E8F0).copy(alpha = 0.85f), topLeft = Offset(w * 0.78f, h * 0.42f), size = Size(w * 0.032f, h * 0.35f))
    drawCircle(Color(0xFFFFFBEB), radius = w * 0.022f, center = Offset(w * 0.796f, h * 0.41f))

    // Radiant figure descending gently (light orb + flowing wings/beam aura)
    val hoverY = h * 0.30f + sin(phase * 2f * PI.toFloat()) * h * 0.045f
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color.White, Color(0xFFFDE047).copy(alpha = 0.55f), Color.Transparent),
            center = Offset(w * 0.50f, hoverY),
            radius = w * 0.22f
        ),
        radius = w * 0.22f,
        center = Offset(w * 0.50f, hoverY)
    )
    // Angel wings hints
    val wingSpread = sin(phase * 2f * PI.toFloat()) * 6f
    drawLine(Color.White.copy(alpha = 0.65f), Offset(w * 0.5f, hoverY), Offset(w * 0.32f, hoverY - 18f + wingSpread), strokeWidth = 5f)
    drawLine(Color.White.copy(alpha = 0.65f), Offset(w * 0.5f, hoverY), Offset(w * 0.68f, hoverY - 18f + wingSpread), strokeWidth = 5f)

    // Looking-up believers silhouettes along bottom horizon
    val heads = listOf(0.14f, 0.28f, 0.41f, 0.58f, 0.71f, 0.86f)
    heads.forEach { hx ->
        drawOval(Color(0xFF1E1712), topLeft = Offset(w * hx - w * 0.07f, h * 0.74f), size = Size(w * 0.14f, h * 0.30f))
        drawCircle(Color(0xFF1E1712), radius = w * 0.048f, center = Offset(w * hx, h * 0.71f))
    }
}

private fun DrawScope.drawYajujMajujScene(phase: Float, pulse: Float) {
    val w = size.width
    val h = size.height
    drawRect(
        Brush.verticalGradient(
            listOf(Color(0xFF1F120D), Color(0xFF5C2612), Color(0xFFC2410C), Color(0xFF1C130F))
        )
    )
    // Glowing breach between massive rocky canyon cliffs
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFFB923C).copy(alpha = 0.88f), Color(0xFFEA580C).copy(alpha = 0.42f), Color.Transparent),
            center = Offset(w * 0.5f, h * 0.58f),
            radius = w * (0.45f + pulse * 0.06f)
        ),
        radius = w * (0.45f + pulse * 0.06f),
        center = Offset(w * 0.5f, h * 0.58f)
    )
    // Left and right canyon cliff walls
    val leftCliff = Path().apply {
        moveTo(0f, 0f); lineTo(w * 0.34f, 0f); lineTo(w * 0.25f, h); lineTo(0f, h); close()
    }
    val rightCliff = Path().apply {
        moveTo(w, 0f); lineTo(w * 0.66f, 0f); lineTo(w * 0.75f, h); lineTo(w, h); close()
    }
    drawPath(leftCliff, Color(0xFF19120E))
    drawPath(rightCliff, Color(0xFF19120E))

    // Surging silhouettes pouring down from every slope
    for (i in 0..9) {
        val t = (phase + i * 0.11f) % 1f
        val xSpread = (i - 4.5f) * w * 0.095f
        val cx = w * 0.5f + xSpread * (0.35f + t * 0.9f)
        val cy = h * (0.34f + t * 0.66f)
        val r = w * (0.025f + t * 0.045f)
        drawCircle(Color(0xFF120B08), radius = r, center = Offset(cx, cy))
        drawOval(Color(0xFF120B08), topLeft = Offset(cx - r * 1.1f, cy + r * 0.4f), size = Size(r * 2.2f, r * 2.8f))
    }
}

private fun DrawScope.drawThreeKhusufScene(phase: Float, pulse: Float) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF7B634A), Color(0xFFAA8C6B), Color(0xFF5E4A36))))
    // Sea shoreline on top-right
    val sea = Path().apply {
        moveTo(w * 0.70f, 0f); lineTo(w, 0f); lineTo(w, h * 0.78f)
        quadraticTo(w * 0.78f, h * 0.42f, w * 0.70f, 0f)
        close()
    }
    drawPath(sea, Color(0xFF183642))
    val foamWave = sin(phase * 2f * PI.toFloat()) * 6f
    drawLine(Color.White.copy(alpha = 0.65f), Offset(w * 0.70f + foamWave, 0f), Offset(w + foamWave, h * 0.76f), strokeWidth = 5f)

    // Epicenter sinkhole pulsing
    val center = Offset(w * 0.30f, h * 0.56f)
    val shakeX = sin(phase * 2f * PI.toFloat() * 4f) * 2.2f
    val epi = Offset(center.x + shakeX, center.y)
    // Radial tectonic fault cracks
    val crackCount = 16
    for (i in 0 until crackCount) {
        val angle = (i.toDouble() / crackCount) * 2.0 * PI
        val length = w * (0.55f + (i % 3) * 0.14f)
        val ex = epi.x + cos(angle).toFloat() * length
        val ey = epi.y + sin(angle).toFloat() * length
        val midX = epi.x + cos(angle + 0.08).toFloat() * (length * 0.48f)
        val midY = epi.y + sin(angle + 0.08).toFloat() * (length * 0.48f)
        val crackPath = Path().apply {
            moveTo(epi.x, epi.y)
            lineTo(midX, midY)
            lineTo(ex, ey)
        }
        drawPath(crackPath, Color(0xFF140D08), style = Stroke(width = 3.5f + pulse * 2.2f, cap = StrokeCap.Round))
    }
    // Deep chasm center + expanding shockwave ring
    drawCircle(Color(0xFF0A0604), radius = w * (0.06f + pulse * 0.015f), center = epi)
    drawCircle(
        color = Color(0xFFF59E0B).copy(alpha = (1f - phase) * 0.42f),
        radius = w * (0.08f + phase * 0.45f),
        center = epi,
        style = Stroke(width = 3f)
    )
}

private fun DrawScope.drawDukhanSmokeScene(phase: Float, pulse: Float) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF0E161A), Color(0xFF28343B), Color(0xFF474E4D))))

    // Glowing fire crack behind dark smoke
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFFF6D00).copy(alpha = 0.72f + pulse * 0.2f), Color(0xFFEA580C).copy(alpha = 0.25f), Color.Transparent),
            center = Offset(w * 0.38f, h * 0.44f),
            radius = w * 0.22f
        ),
        radius = w * 0.22f,
        center = Offset(w * 0.38f, h * 0.44f)
    )

    // Drifting billowing smoke clouds across frame
    for (i in 0..7) {
        val drift = ((phase + i * 0.14f) % 1f)
        val cx = (drift * 1.4f - 0.2f) * w
        val cy = h * (0.35f + (i % 4) * 0.16f)
        val r = w * (0.16f + (i % 3) * 0.08f)
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFE2E8F0).copy(alpha = 0.35f), Color(0xFF64748B).copy(alpha = 0.18f), Color.Transparent),
                center = Offset(cx, cy),
                radius = r
            ),
            radius = r,
            center = Offset(cx, cy)
        )
    }

    // Rising embers
    for (i in 0..10) {
        val ex = w * (0.28f + (i % 5) * 0.045f) + sin((phase + i) * 6f) * 8f
        val ey = h * (0.75f - ((phase + i * 0.13f) % 0.65f))
        drawCircle(Color(0xFFF97316).copy(alpha = 0.8f), radius = 2.6f, center = Offset(ex, ey))
    }
}

private fun DrawScope.drawSunFromWestScene(phase: Float, pulse: Float) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF3E2D1A), Color(0xFF7D623F), Color(0xFFAE8D5E))))

    // Reverse-rising sun hovering near horizon with intense radiance
    val sunY = h * (0.66f - phase * 0.16f)
    val sunCenter = Offset(w * 0.30f, sunY)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color.White, Color(0xFFFDE047).copy(alpha = 0.85f), Color(0xFFF59E0B).copy(alpha = 0.30f), Color.Transparent),
            center = sunCenter,
            radius = w * (0.28f + pulse * 0.04f)
        ),
        radius = w * (0.28f + pulse * 0.04f),
        center = sunCenter
    )
    drawCircle(Color(0xFFFFFDE7), radius = w * 0.065f, center = sunCenter)

    // Drifting dark backlit clouds with golden rims
    val cloudShift = sin(phase * 2f * PI.toFloat()) * w * 0.04f
    drawOval(Color(0xFF281E14).copy(alpha = 0.85f), topLeft = Offset(w * 0.42f + cloudShift, h * 0.25f), size = Size(w * 0.62f, h * 0.24f))
    drawOval(Color(0xFF1F1710).copy(alpha = 0.90f), topLeft = Offset(w * 0.08f - cloudShift, h * 0.42f), size = Size(w * 0.45f, h * 0.18f))

    // Optical lens flare orbs diagonal like screenshot
    listOf(0.45f to 0.42f, 0.56f to 0.30f, 0.68f to 0.18f).forEachIndexed { idx, (fx, fy) ->
        val c = if (idx % 2 == 0) Color(0xFFF59E0B) else Color(0xFF38BDF8)
        drawCircle(c.copy(alpha = 0.28f + pulse * 0.15f), radius = w * (0.032f + idx * 0.008f), center = Offset(w * fx, h * fy))
    }
}

private fun DrawScope.drawDabbahScene(phase: Float, pulse: Float) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF5D4B3B), Color(0xFF8C7258), Color(0xFF2D221A))))

    // Swirling desert dust streaks
    for (i in 0..7) {
        val sx = ((phase + i * 0.15f) % 1f) * w
        val sy = h * (0.2f + (i % 5) * 0.15f)
        drawLine(
            Color(0xFFFDE68A).copy(alpha = 0.24f),
            start = Offset(sx - w * 0.2f, sy),
            end = Offset(sx + w * 0.12f, sy + 12f),
            strokeWidth = 3f
        )
    }

    // Fleeing silhouettes on left
    val runShake = sin(phase * 2f * PI.toFloat() * 3f) * 3f
    drawCircle(Color(0xFF231A14), radius = w * 0.045f, center = Offset(w * 0.26f + runShake, h * 0.22f))
    drawOval(Color(0xFF3A2D22), topLeft = Offset(w * 0.18f + runShake, h * 0.28f), size = Size(w * 0.16f, h * 0.65f))

    // Massive dark furred Beast silhouette rising on right
    val rise = sin(phase * 2f * PI.toFloat()) * 4f
    val beast = Path().apply {
        moveTo(w * 0.34f, h)
        quadraticTo(w * 0.42f, h * 0.30f + rise, w * 0.72f, h * 0.05f + rise)
        lineTo(w, h * 0.02f)
        lineTo(w, h)
        close()
    }
    drawPath(beast, Brush.verticalGradient(listOf(Color(0xFF1F1814), Color(0xFF0A0706))))
    // Glowing golden mark/seal emblem hovering subtly
    drawCircle(
        color = Color(0xFFFACC15).copy(alpha = 0.35f + pulse * 0.35f),
        radius = w * 0.045f,
        center = Offset(w * 0.56f, h * 0.48f),
        style = Stroke(width = 2.5f)
    )
}

private fun DrawScope.drawGatheringFireScene(phase: Float, pulse: Float) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF1C0503), Color(0xFF6B1406), Color(0xFFDC2626), Color(0xFFF97316))))

    // Roaring dark volcanic smoke plume at top
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFF180705), Color(0xFF450A0A).copy(alpha = 0.85f), Color.Transparent),
            center = Offset(w * (0.48f + sin(phase * 2f * PI.toFloat()) * 0.04f), h * 0.18f),
            radius = w * 0.46f
        ),
        radius = w * 0.46f,
        center = Offset(w * 0.48f, h * 0.18f)
    )

    // Animated rising fire tongues across bottom horizon
    val flameCols = 8
    for (i in 0 until flameCols) {
        val fx = (i + 0.5f) * (w / flameCols)
        val sway = sin((phase * 2f + i * 0.35f) * PI.toFloat()) * w * 0.04f
        val fh = h * (0.28f + (i % 3) * 0.10f + pulse * 0.08f)
        val flame = Path().apply {
            moveTo(fx - w * 0.08f, h)
            quadraticTo(fx + sway, h - fh * 0.65f, fx + sway * 1.4f, h - fh)
            quadraticTo(fx + w * 0.05f, h - fh * 0.5f, fx + w * 0.08f, h)
            close()
        }
        drawPath(
            flame,
            Brush.verticalGradient(
                listOf(Color(0xFFFEF08A), Color(0xFFF97316), Color(0xFFDC2626)),
                startY = h - fh,
                endY = h
            )
        )
    }

    // Rising glowing sparks
    for (i in 0..14) {
        val sx = w * ((i * 0.073f + sin((phase + i) * 4f) * 0.02f).coerceIn(0.02f, 0.98f))
        val sy = h * (1f - ((phase + i * 0.09f) % 1f))
        drawCircle(Color(0xFFFDE047).copy(alpha = 0.85f), radius = if (i % 3 == 0) 3.5f else 2.2f, center = Offset(sx, sy))
    }
}
