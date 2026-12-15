package com.example

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppPreferences
import com.example.data.local.CustomContentManager
import com.example.data.models.PrayerType
import com.example.data.services.AudioPlayerManager
import com.example.data.services.DigitFormatter
import com.example.data.services.OfflineAudioCacheManager
import com.example.data.services.SmartVoiceManager
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.MyApplicationTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class FullScreenAdhanActivity : ComponentActivity() {

    private var audioPlayerManager: AudioPlayerManager? = null
    private var smartVoiceManager: SmartVoiceManager? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val km = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            km?.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }

        val appPreferences = AppPreferences(applicationContext)
        val customContentManager = CustomContentManager(applicationContext)
        val offlineCache = OfflineAudioCacheManager(applicationContext)
        val voiceManager = SmartVoiceManager(applicationContext)
        val player = AudioPlayerManager(applicationContext).apply {
            attachOfflineDependencies(offlineCache, voiceManager)
        }
        smartVoiceManager = voiceManager
        audioPlayerManager = player

        val prayerName = intent.getStringExtra("prayer_name") ?: "صلاة المغرب"
        val prayerTime = intent.getStringExtra("prayer_time") ?: "18:15"
        val cityName = intent.getStringExtra("city_name") ?: appPreferences.selectedCity.value.nameAr
        val digitType = appPreferences.digitType.value
        val activePalette = appPreferences.activeColorPalette.value

        val prayerTypeExtra = intent.getStringExtra("prayer_type")
        val resolvedPrayerType = PrayerType.values().firstOrNull { it.name == prayerTypeExtra }
            ?: PrayerType.values().firstOrNull { prayerName.contains(it.arName) }
        val selectedMuadhinId = appPreferences.selectedMuadhin.value
        val perPrayerSoundId = resolvedPrayerType?.let { appPreferences.getPrayerAdhanSound(it) }
        val effectiveSoundId = if (perPrayerSoundId.isNullOrBlank() || perPrayerSoundId == "default") {
            selectedMuadhinId
        } else {
            perPrayerSoundId
        }
        val adhanAudio = customContentManager.adhanAudios.value.find { it.id == effectiveSoundId }
            ?: customContentManager.adhanAudios.value.find { it.id == selectedMuadhinId }
            ?: customContentManager.adhanAudios.value.firstOrNull()
        val muadhinLabel = adhanAudio?.nameAr ?: "المؤذن"

        setContent {
            MyApplicationTheme(darkTheme = true, palette = activePalette) {
                val context = LocalContext.current
                val visualMode by appPreferences.adhanWindowVisualMode.collectAsStateWithLifecycle()
                val sceneId by appPreferences.adhanWindowScene.collectAsStateWithLifecycle()
                var isPlaying by remember { mutableStateOf(false) }

                val toggleAdhanPlayback: () -> Unit = {
                    if (isPlaying) {
                        player.stopAudio()
                        smartVoiceManager?.stop()
                        isPlaying = false
                    } else if (adhanAudio != null) {
                        player.playAudio(
                            url = adhanAudio.audioUrl,
                            title = prayerName,
                            subtitle = muadhinLabel,
                            onFallback = {
                                smartVoiceManager?.playAdhanReminderSound()
                            }
                        )
                        isPlaying = true
                    } else {
                        smartVoiceManager?.playAdhanReminderSound()
                        isPlaying = true
                    }
                }

                // Auto-start Adhan playback when the notification window opens
                LaunchedEffect(adhanAudio?.id) {
                    if (!isPlaying) {
                        toggleAdhanPlayback()
                    }
                }

                BackHandler {
                    player.stopAudio()
                    smartVoiceManager?.stop()
                    finish()
                }

                val sceneDrawable = remember(sceneId) {
                    when (sceneId) {
                        "twilight_mosque" -> R.drawable.img_bg_twilight_mosque
                        "kaaba_night" -> R.drawable.img_kaaba_banner
                        "emerald_lantern" -> R.drawable.img_bg_emerald_lantern
                        else -> R.drawable.mosque_banner
                    }
                }

                val infiniteTransition = rememberInfiniteTransition(label = "adhan_window_motion")
                val kenBurnsScale by infiniteTransition.animateFloat(
                    initialValue = 1.0f,
                    targetValue = if (visualMode == "static") 1.0f else 1.13f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 12000, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "kb_scale"
                )
                val kenBurnsOffsetX by infiniteTransition.animateFloat(
                    initialValue = -18f,
                    targetValue = 18f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 14000, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "kb_pan_x"
                )
                val videoClock by infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = (2f * PI).toFloat(),
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 9000, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "video_phase"
                )

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF0A0D10))
                            .testTag("fullscreen_adhan_root")
                    ) {
                        // Full-bleed Mosque Scene Layer (Static / Animated Ken Burns / Video Motion)
                        Image(
                            painter = painterResource(id = sceneDrawable),
                            contentDescription = "مشهد الأذان",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    if (visualMode != "static") {
                                        scaleX = kenBurnsScale
                                        scaleY = kenBurnsScale
                                        translationX = kenBurnsOffsetX
                                    }
                                }
                        )

                        // Video Mode 60fps Animated Atmospheric Layer (drifting clouds, stars, golden rays)
                        if (visualMode == "video") {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height

                                // Soft sweeping sunset/golden celestial light ray
                                val beamX = w * (0.5f + 0.25f * sin(videoClock))
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            GoldAccent.copy(alpha = 0.24f),
                                            Color(0xFFFF8F66).copy(alpha = 0.09f),
                                            Color.Transparent
                                        ),
                                        center = Offset(beamX, h * 0.26f),
                                        radius = w * 0.72f
                                    ),
                                    center = Offset(beamX, h * 0.26f),
                                    radius = w * 0.72f
                                )

                                // Drifting luminous twilight clouds & particles
                                for (i in 0 until 14) {
                                    val phase = videoClock + i * 0.55f
                                    val px = ((w * (i / 14f) + (phase / (2f * PI.toFloat())) * w * 0.25f) % w)
                                    val py = h * (0.12f + (i % 5) * 0.13f + 0.02f * cos(phase))
                                    val alpha = (0.28f + 0.35f * (0.5f + 0.5f * sin(phase * 2f))).coerceIn(0.1f, 0.75f)
                                    drawCircle(
                                        color = if (i % 3 == 0) GoldAccent.copy(alpha = alpha) else Color.White.copy(alpha = alpha * 0.8f),
                                        radius = (2.5f + (i % 3) * 1.8f).dp.toPx(),
                                        center = Offset(px, py)
                                    )
                                }
                            }
                        } else if (visualMode == "animated") {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val glowAlpha = 0.12f + 0.08f * sin(videoClock)
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            GoldAccent.copy(alpha = glowAlpha),
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.45f)
                                        )
                                    )
                                )
                            }
                        }

                        // Subtle legibility top/bottom vignettes
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.48f),
                                            Color.Transparent,
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.65f)
                                        )
                                    )
                                )
                        )

                        // Top Compact Info & Visual Mode Switcher Pill
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .align(Alignment.TopCenter),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0x99121418),
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Mosque,
                                        contentDescription = "المسجد",
                                        tint = GoldAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = DigitFormatter.format("$prayerName • $prayerTime • $cityName", digitType),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }

                            // Quick Switcher: Animated Photo / Video / Static
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                listOf(
                                    "animated" to "صورة متحركة",
                                    "video" to "فيديو",
                                    "static" to "صورة ثابتة"
                                ).forEach { (modeKey, modeLabel) ->
                                    val selected = visualMode == modeKey
                                    Surface(
                                        onClick = { appPreferences.setAdhanWindowVisualMode(modeKey) },
                                        shape = RoundedCornerShape(50),
                                        color = if (selected) GoldAccent else Color(0x8814161B),
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) GoldAccent else Color.White.copy(alpha = 0.25f)
                                        ),
                                        modifier = Modifier.testTag("fullscreen_adhan_mode_$modeKey")
                                    ) {
                                        Text(
                                            text = modeLabel,
                                            color = if (selected) Color.Black else Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Bottom Image-5 Control Overlay + Caption Strip
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Floating Translucent Pill Control Bar (Image 5 Style, NO Ads/AD badge)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xB8181A1F),
                                border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.30f)),
                                shadowElevation = 10.dp,
                                modifier = Modifier
                                    .padding(horizontal = 24.dp)
                                    .testTag("fullscreen_adhan_control_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // Play / Pause Adhan Button
                                    Surface(
                                        onClick = toggleAdhanPlayback,
                                        shape = CircleShape,
                                        color = Color(0xAA263038),
                                        border = BorderStroke(1.dp, EmeraldLight.copy(alpha = 0.65f)),
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("fullscreen_adhan_play_btn")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                                contentDescription = if (isPlaying) "إيقاف الأذان" else "تشغيل الأذان",
                                                tint = EmeraldLight,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(26.dp)
                                            .background(Color.White.copy(alpha = 0.28f))
                                    )

                                    // Share Adhan Action
                                    Row(
                                        modifier = Modifier
                                            .clickable {
                                                val shareMsg = DigitFormatter.format(
                                                    "حان الآن موعد أذان $prayerName ($prayerTime) في مدينة $cityName بصوت $muadhinLabel • عبر تطبيق ديني",
                                                    digitType
                                                )
                                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, shareMsg)
                                                }
                                                context.startActivity(Intent.createChooser(sendIntent, "شارك الأذان"))
                                            }
                                            .padding(horizontal = 8.dp, vertical = 10.dp)
                                            .testTag("fullscreen_adhan_share_btn"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Share,
                                            contentDescription = "مشاركة الأذان",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "شارك أذان ${prayerName.removePrefix("صلاة ")}",
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(26.dp)
                                            .background(Color.White.copy(alpha = 0.28f))
                                    )

                                    // Dismiss / Close Button
                                    IconButton(
                                        onClick = {
                                            player.stopAudio()
                                            smartVoiceManager?.stop()
                                            finish()
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("fullscreen_adhan_dismiss_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "إغلاق نافذة الأذان",
                                            tint = Color.White
                                        )
                                    }
                                }
                            }

                            // Bottom Full-Width Dark Caption Strip (Image 5 Bottom Bar)
                            Surface(
                                color = Color(0xE814161A),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "حان الآن موعد أذان ${prayerName.removePrefix("صلاة ")} بصوت $muadhinLabel",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        audioPlayerManager?.release()
        smartVoiceManager?.release()
    }
}
