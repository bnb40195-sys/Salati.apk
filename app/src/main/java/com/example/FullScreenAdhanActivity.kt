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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppPreferences
import com.example.data.local.CustomContentManager
import com.example.data.models.PrayerType
import com.example.data.services.AdhanAlertForegroundService
import com.example.data.services.AudioPlayerManager
import com.example.data.services.DigitFormatter
import com.example.data.services.OfflineAudioCacheManager
import com.example.data.services.PrayerNotificationManager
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
        val audioStartedByService = intent.getBooleanExtra(
            AdhanAlertForegroundService.EXTRA_AUDIO_STARTED_BY_SERVICE,
            false
        )

        val prayerTypeExtra = intent.getStringExtra("prayer_type")
        val resolvedPrayerType = PrayerType.values().firstOrNull { it.name == prayerTypeExtra }
            ?: PrayerType.values().firstOrNull { prayerName.contains(it.arName) }
        val selectedMuadhinId = appPreferences.selectedMuadhin.value
        val perPrayerSoundId = resolvedPrayerType?.let { appPreferences.getPrayerAdhanSound(it) }
        val intentSoundId = intent.getStringExtra("sound_id")?.takeIf { it.isNotBlank() }
        val intentSoundUrl = intent.getStringExtra("sound_url")?.takeIf { it.isNotBlank() }
        val effectiveSoundId = when {
            intentSoundId != null -> intentSoundId
            !perPrayerSoundId.isNullOrBlank() && perPrayerSoundId != "default" -> perPrayerSoundId
            else -> selectedMuadhinId
        }
        val adhanAudio = customContentManager.adhanAudios.value.find { it.id == effectiveSoundId }
            ?: customContentManager.adhanAudios.value.find { it.id == selectedMuadhinId }
            ?: customContentManager.adhanAudios.value.firstOrNull()
        val effectiveSoundUrl = intentSoundUrl ?: adhanAudio?.audioUrl?.takeIf {
            effectiveSoundId.startsWith("custom_snd_") || !it.startsWith("android.resource://")
        }
        val muadhinLabel = intent.getStringExtra("muadhin_name")?.takeIf { it.isNotBlank() }
            ?: adhanAudio?.nameAr
            ?: "المؤذن"
        val cleanPrayerName = prayerName.removePrefix("صلاة ").trim().ifBlank { prayerName }

        setContent {
            MyApplicationTheme(darkTheme = true, palette = activePalette) {
                val context = LocalContext.current
                val visualMode by appPreferences.adhanWindowVisualMode.collectAsStateWithLifecycle()
                val sceneId by appPreferences.adhanWindowScene.collectAsStateWithLifecycle()
                val serviceIsPlaying by AdhanAlertForegroundService.isPlaying.collectAsStateWithLifecycle()
                var localIsPlaying by remember { mutableStateOf(false) }
                val isPlaying = serviceIsPlaying || localIsPlaying

                val stopAllPlayback: () -> Unit = {
                    AdhanAlertForegroundService.stop(applicationContext)
                    player.stopAudio()
                    smartVoiceManager?.stop()
                    localIsPlaying = false
                }

                val dismissAndStop: () -> Unit = {
                    stopAllPlayback()
                    try {
                        NotificationManagerCompat.from(applicationContext)
                            .cancel(PrayerNotificationManager.NOTIFICATION_ID_ADHAN_FULLSCREEN)
                    } catch (_: Exception) {
                    }
                    finish()
                }

                val startAdhanPlayback: () -> Unit = {
                    player.stopAudio()
                    smartVoiceManager?.stop()
                    localIsPlaying = false
                    val startedSvc = AdhanAlertForegroundService.startAdhan(
                        context = applicationContext,
                        prayerName = prayerName,
                        prayerTime = prayerTime,
                        cityName = cityName,
                        muadhinName = muadhinLabel,
                        prayerTypeName = resolvedPrayerType?.name.orEmpty(),
                        isFullScreenMode = true,
                        soundId = effectiveSoundId,
                        soundUrl = effectiveSoundUrl
                    )
                    if (!startedSvc) {
                        if (adhanAudio != null) {
                            player.playAudio(
                                url = effectiveSoundUrl ?: adhanAudio.audioUrl,
                                title = prayerName,
                                subtitle = muadhinLabel,
                                onFallback = { smartVoiceManager?.playAdhanReminderSound() }
                            )
                        } else {
                            smartVoiceManager?.playAdhanReminderSound()
                        }
                        localIsPlaying = true
                    }
                }

                val toggleAdhanPlayback: () -> Unit = {
                    if (isPlaying) stopAllPlayback() else startAdhanPlayback()
                }

                // Avoid double playback when AdhanAlertForegroundService is already playing
                LaunchedEffect(effectiveSoundId, audioStartedByService) {
                    if (!audioStartedByService && !AdhanAlertForegroundService.isPlaying.value && !localIsPlaying) {
                        startAdhanPlayback()
                    }
                }

                BackHandler { dismissAndStop() }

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
                    targetValue = if (visualMode == "static") 1.0f else 1.12f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 12000, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "kb_scale"
                )
                val kenBurnsOffsetX by infiniteTransition.animateFloat(
                    initialValue = -16f,
                    targetValue = 16f,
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

                        if (visualMode == "video") {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height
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

                        // Deep contrast scrim for large Adhan message readability
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.58f),
                                            Color.Black.copy(alpha = 0.38f),
                                            Color.Black.copy(alpha = 0.48f),
                                            Color.Black.copy(alpha = 0.78f)
                                        )
                                    )
                                )
                        )

                        // Top Visual Mode Switcher
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .align(Alignment.TopCenter),
                            horizontalArrangement = Arrangement.Center,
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
                                    modifier = Modifier
                                        .padding(horizontal = 3.dp)
                                        .minimumInteractiveComponentSize()
                                        .testTag("fullscreen_adhan_mode_$modeKey")
                                ) {
                                    Text(
                                        text = modeLabel,
                                        color = if (selected) Color.Black else Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }

                        // Center Prominent Large Adhan Message Card
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 560.dp)
                                .align(Alignment.Center)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp, vertical = 92.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = RoundedCornerShape(28.dp),
                                color = Color(0xC210161C),
                                border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.55f)),
                                shadowElevation = 12.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("fullscreen_adhan_big_message_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 26.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = GoldAccent.copy(alpha = 0.18f),
                                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.7f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Mosque,
                                                contentDescription = "أذان",
                                                tint = GoldAccent,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "الله أكبر • الله أكبر",
                                                color = GoldAccent,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 15.sp
                                            )
                                        }
                                    }

                                    Text(
                                        text = "حان الآن موعد أذان\n$cleanPrayerName",
                                        color = Color.White,
                                        fontSize = 30.sp,
                                        lineHeight = 40.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.testTag("fullscreen_adhan_headline")
                                    )

                                    Text(
                                        text = DigitFormatter.format("$prayerTime • $cityName • $muadhinLabel", digitType),
                                        color = EmeraldLight,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center
                                    )

                                    HorizontalDivider(
                                        color = Color.White.copy(alpha = 0.16f),
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = Color.White.copy(alpha = 0.06f),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "الدعاء بعد الأذان",
                                                color = GoldAccent,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "«اللهم رب هذه الدعوة التامة، والصلاة القائمة، آت محمداً الوسيلة والفضيلة، وابعثه مقاماً محموداً الذي وعدته»",
                                                color = Color.White.copy(alpha = 0.94f),
                                                fontSize = 14.sp,
                                                lineHeight = 23.sp,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Bottom Control Pill + Status Strip
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xCC181A1F),
                                border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.30f)),
                                shadowElevation = 10.dp,
                                modifier = Modifier
                                    .padding(horizontal = 20.dp)
                                    .testTag("fullscreen_adhan_control_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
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

                                    IconButton(
                                        onClick = startAdhanPlayback,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("fullscreen_adhan_replay_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Replay,
                                            contentDescription = "إعادة تشغيل الأذان",
                                            tint = GoldAccent,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(26.dp)
                                            .background(Color.White.copy(alpha = 0.25f))
                                    )

                                    Row(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clickable {
                                                val shareMsg = DigitFormatter.format(
                                                    "حان الآن موعد أذان $cleanPrayerName ($prayerTime) في مدينة $cityName بصوت $muadhinLabel • عبر تطبيق ديني",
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
                                            text = "مشاركة",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(26.dp)
                                            .background(Color.White.copy(alpha = 0.25f))
                                    )

                                    IconButton(
                                        onClick = dismissAndStop,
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

                            Surface(
                                color = Color(0xEB14161A),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (isPlaying) {
                                        "جارٍ رفع أذان $cleanPrayerName بصوت $muadhinLabel"
                                    } else {
                                        "حان الآن موعد أذان $cleanPrayerName • $cityName"
                                    },
                                    color = Color.White,
                                    fontSize = 13.5.sp,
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
