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
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppPreferences
import com.example.data.local.CustomContentManager
import com.example.data.models.PrayerType
import com.example.data.services.AdhanAlertForegroundService
import com.example.data.services.AdhanTextCatalog
import com.example.data.services.AudioPlayerManager
import com.example.data.services.DigitFormatter
import com.example.data.services.OfflineAudioCacheManager
import com.example.data.services.PrayerNotificationManager
import com.example.data.services.SmartVoiceManager
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

class FullScreenAdhanActivity : ComponentActivity() {

    private var audioPlayerManager: AudioPlayerManager? = null
    private var smartVoiceManager: SmartVoiceManager? = null
    private val activeIntentState = mutableStateOf<Intent?>(null)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        activeIntentState.value = intent
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        activeIntentState.value = intent

        // Always keep screen awake on ALL API levels while the full Adhan & big message play
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val km = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            km?.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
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

        val digitType = appPreferences.digitType.value
        val activePalette = appPreferences.activeColorPalette.value
        val calligraphyFont = FontFamily(Font(R.font.amiri, FontWeight.Bold))

        setContent {
            val currentIntent = activeIntentState.value ?: intent
            val prayerName = currentIntent.getStringExtra("prayer_name") ?: "صلاة الفجر"
            val prayerTime = currentIntent.getStringExtra("prayer_time") ?: "05:00"
            val cityName = currentIntent.getStringExtra("city_name") ?: appPreferences.selectedCity.value.nameAr
            val audioStartedByService = currentIntent.getBooleanExtra(
                AdhanAlertForegroundService.EXTRA_AUDIO_STARTED_BY_SERVICE,
                false
            )
            val launchToken = currentIntent.getLongExtra(
                AdhanAlertForegroundService.EXTRA_LAUNCH_TOKEN,
                0L
            )
            val prayerTypeExtra = currentIntent.getStringExtra("prayer_type")
            val resolvedPrayerType = PrayerType.values().firstOrNull { it.name == prayerTypeExtra }
                ?: PrayerType.values().firstOrNull { prayerName.contains(it.arName) }
            val isFajrAdhan = AdhanTextCatalog.isFajrPrayer(resolvedPrayerType, prayerName)
            val fridayStage = when {
                AdhanTextCatalog.isFridayFirstAdhan(prayerTypeExtra.orEmpty(), prayerName) -> AdhanTextCatalog.TYPE_FRIDAY_FIRST
                AdhanTextCatalog.isFridaySecondAdhan(prayerTypeExtra.orEmpty(), prayerName) -> AdhanTextCatalog.TYPE_FRIDAY_SECOND
                else -> ""
            }
            val isFridayFirst = fridayStage == AdhanTextCatalog.TYPE_FRIDAY_FIRST
            val isFridaySecond = fridayStage == AdhanTextCatalog.TYPE_FRIDAY_SECOND
            val selectedMuadhinId = appPreferences.selectedMuadhin.value
            val perPrayerSoundId = when {
                isFridayFirst -> appPreferences.fridayFirstAdhanSound.value
                isFridaySecond -> appPreferences.fridaySecondAdhanSound.value
                else -> resolvedPrayerType?.let { appPreferences.getPrayerAdhanSound(it) }
            }
            val intentSoundId = currentIntent.getStringExtra("sound_id")?.takeIf { it.isNotBlank() }
            val intentSoundUrl = currentIntent.getStringExtra("sound_url")?.takeIf { it.isNotBlank() }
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
            val muadhinLabel = currentIntent.getStringExtra("muadhin_name")?.takeIf { it.isNotBlank() }
                ?: adhanAudio?.nameAr
                ?: "المؤذن"
            val cleanPrayerName = when {
                isFridayFirst -> "الجمعة الأول"
                isFridaySecond -> "الجمعة الثاني"
                else -> prayerName.removePrefix("صلاة ").trim().ifBlank { prayerName }
            }
            val phraseSteps = remember(isFajrAdhan, fridayStage) {
                AdhanTextCatalog.getAdhanPhraseSteps(isFajrAdhan, fridayStage)
            }

            MyApplicationTheme(darkTheme = true, palette = activePalette) {
                val density = LocalDensity.current
                val visualMode by appPreferences.adhanWindowVisualMode.collectAsStateWithLifecycle()
                val configuredScene by appPreferences.adhanWindowScene.collectAsStateWithLifecycle()
                val savedTextScale by appPreferences.adhanTextScale.collectAsStateWithLifecycle()
                val savedTextColorHex by appPreferences.adhanTextColorHex.collectAsStateWithLifecycle()
                val savedOffsetX by appPreferences.adhanTextOffsetX.collectAsStateWithLifecycle()
                val savedOffsetY by appPreferences.adhanTextOffsetY.collectAsStateWithLifecycle()
                val customMediaPath by appPreferences.adhanCustomMediaPath.collectAsStateWithLifecycle()
                val customMediaType by appPreferences.adhanCustomMediaType.collectAsStateWithLifecycle()
                val hasCustomPhoneMedia = remember(customMediaPath) {
                    customMediaPath.isNotBlank() && java.io.File(customMediaPath).let { it.exists() && it.length() > 0L }
                }
                val serviceIsPlaying by AdhanAlertForegroundService.isPlaying.collectAsStateWithLifecycle()
                val playbackPositionMs by AdhanAlertForegroundService.playbackPositionMs.collectAsStateWithLifecycle()
                val playbackDurationMs by AdhanAlertForegroundService.playbackDurationMs.collectAsStateWithLifecycle()
                val playbackCompleted by AdhanAlertForegroundService.playbackCompleted.collectAsStateWithLifecycle()
                var localIsPlaying by remember { mutableStateOf(false) }
                val isPlaying = serviceIsPlaying || localIsPlaying
                var currentStepIndex by remember(isFajrAdhan, fridayStage, launchToken) { mutableIntStateOf(0) }
                var hasTriggeredFallbackStart by remember(effectiveSoundId, launchToken) { mutableStateOf(false) }

                // Keep screen on only while Adhan is actively playing
                LaunchedEffect(isPlaying, playbackCompleted) {
                    if (isPlaying && !playbackCompleted) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    } else if (playbackCompleted) {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    }
                }

                val effectiveSceneDrawable = remember(configuredScene, resolvedPrayerType, isFajrAdhan, fridayStage) {
                    when (configuredScene) {
                        "twilight_mosque" -> R.drawable.img_bg_twilight_mosque
                        "kaaba_night" -> R.drawable.img_kaaba_banner
                        "emerald_lantern" -> R.drawable.img_bg_emerald_lantern
                        "minarets_sunset" -> R.drawable.mosque_banner
                        else -> when {
                            isFajrAdhan -> R.drawable.img_bg_emerald_lantern
                            isFridayFirst -> R.drawable.img_nabawi_banner
                            isFridaySecond -> R.drawable.img_aqsa_banner
                            resolvedPrayerType == PrayerType.DHUHR -> R.drawable.mosque_banner
                            resolvedPrayerType == PrayerType.ASR -> R.drawable.img_bg_twilight_mosque
                            resolvedPrayerType == PrayerType.MAGHRIB -> R.drawable.img_bg_twilight_mosque
                            resolvedPrayerType == PrayerType.ISHA -> R.drawable.img_kaaba_banner
                            else -> R.drawable.img_bg_emerald_lantern
                        }
                    }
                }

                val dismissAndStop: () -> Unit = {
                    AdhanAlertForegroundService.stop(applicationContext)
                    player.stopAudio()
                    smartVoiceManager?.stop()
                    localIsPlaying = false
                    try {
                        NotificationManagerCompat.from(applicationContext)
                            .cancel(PrayerNotificationManager.NOTIFICATION_ID_ADHAN_FULLSCREEN)
                    } catch (_: Exception) {
                    }
                    finish()
                }

                val startFullAdhanNow: () -> Unit = {
                    val startedSvc = AdhanAlertForegroundService.startAdhan(
                        context = applicationContext,
                        prayerName = prayerName,
                        prayerTime = prayerTime,
                        cityName = cityName,
                        muadhinName = muadhinLabel,
                        prayerTypeName = fridayStage.ifBlank { resolvedPrayerType?.name.orEmpty() },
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

                LaunchedEffect(effectiveSoundId, audioStartedByService, launchToken) {
                    if (!audioStartedByService && !AdhanAlertForegroundService.isPlaying.value && !localIsPlaying) {
                        hasTriggeredFallbackStart = true
                        startFullAdhanNow()
                    } else if (audioStartedByService && !hasTriggeredFallbackStart) {
                        // Guard against opening a stale notification intent after the service stopped
                        delay(1_500L)
                        if (!AdhanAlertForegroundService.isPlaying.value &&
                            !AdhanAlertForegroundService.playbackCompleted.value &&
                            !localIsPlaying
                        ) {
                            hasTriggeredFallbackStart = true
                            startFullAdhanNow()
                        }
                    }
                }

                // Synchronize calligraphic Adhan phrases with actual full Adhan playback position
                LaunchedEffect(playbackPositionMs, playbackDurationMs, playbackCompleted, phraseSteps) {
                    if (playbackCompleted) {
                        currentStepIndex = phraseSteps.lastIndex
                    } else if (playbackDurationMs > 0L) {
                        val synced = resolveSyncedStepIndex(
                            positionMs = playbackPositionMs,
                            durationMs = playbackDurationMs,
                            steps = phraseSteps
                        )
                        if (synced != currentStepIndex) {
                            currentStepIndex = synced
                        }
                    }
                }

                // Fallback timer progression only when real MediaPlayer duration isn't available yet
                LaunchedEffect(currentStepIndex, isPlaying, playbackDurationMs, playbackCompleted) {
                    if (!playbackCompleted && playbackDurationMs <= 0L && currentStepIndex < phraseSteps.lastIndex) {
                        val waitMs = phraseSteps[currentStepIndex].durationMillis
                        delay(if (isPlaying) waitMs else waitMs + 2_000L)
                        currentStepIndex = (currentStepIndex + 1).coerceAtMost(phraseSteps.lastIndex)
                    }
                }

                BackHandler { dismissAndStop() }

                val infiniteTransition = rememberInfiniteTransition(label = "adhan_window_motion")
                val kenBurnsScale by infiniteTransition.animateFloat(
                    initialValue = 1.02f,
                    targetValue = if (visualMode == "static") 1.02f else 1.12f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 14000, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "kb_scale"
                )
                val kenBurnsOffsetX by infiniteTransition.animateFloat(
                    initialValue = -14f,
                    targetValue = 14f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 16000, easing = FastOutSlowInEasing),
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

                val currentStep = phraseSteps[currentStepIndex.coerceIn(0, phraseSteps.lastIndex)]
                val accentGlowColor = when {
                    currentStep.isTathweeb -> GoldAccent
                    isFajrAdhan -> EmeraldLight
                    resolvedPrayerType == PrayerType.MAGHRIB || resolvedPrayerType == PrayerType.ASR -> GoldAccent
                    else -> EmeraldLight
                }
                val userFillColor = Color(savedTextColorHex)

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF0A0C0E))
                            .testTag("fullscreen_adhan_root")
                    ) {
                        // Ultra-clean Top Header Bar: prayer title on right (RTL start), close X on left (RTL end)
                        Surface(
                            color = Color(0xFF1A1C1F),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .statusBarsPadding()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "أذان $cleanPrayerName",
                                    color = Color.White,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .padding(horizontal = 8.dp)
                                        .testTag("fullscreen_adhan_headline")
                                )

                                IconButton(
                                    onClick = dismissAndStop,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("fullscreen_adhan_dismiss_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "إغلاق شاشة الأذان",
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }

                        // Full-bleed atmospheric image + Giant Outlined Calligraphic Adhan Phrase (NO overlay buttons/pills/dots!)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .background(Color.Black)
                        ) {
                            if (hasCustomPhoneMedia) {
                                com.example.ui.components.CustomMediaBackgroundView(
                                    mediaPath = customMediaPath,
                                    mediaType = customMediaType,
                                    isStaticMode = visualMode == "static",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            if (visualMode != "static" && customMediaType == "image") {
                                                scaleX = kenBurnsScale
                                                scaleY = kenBurnsScale
                                                translationX = kenBurnsOffsetX
                                            }
                                        }
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = effectiveSceneDrawable),
                                    contentDescription = "خلفية أذان $cleanPrayerName",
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
                            }

                            // Moody black upper fade + glowing center mood inspired by the screenshot
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colorStops = arrayOf(
                                                0.0f to Color.Black.copy(alpha = 0.88f),
                                                0.28f to Color.Black.copy(alpha = 0.72f),
                                                0.55f to Color.Black.copy(alpha = 0.36f),
                                                0.82f to Color.Black.copy(alpha = 0.48f),
                                                1.0f to Color.Black.copy(alpha = 0.84f)
                                            )
                                        )
                                    )
                            )

                            // Subtle ambient glow
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height
                                val glowPulse = 0.14f + 0.08f * sin(videoClock)
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            accentGlowColor.copy(alpha = glowPulse),
                                            Color.Transparent
                                        ),
                                        center = Offset(w * 0.5f, h * 0.48f),
                                        radius = w * 0.68f
                                    ),
                                    center = Offset(w * 0.5f, h * 0.48f),
                                    radius = w * 0.68f
                                )
                            }

                            // Centerpiece: Monumental Calligraphy styled with Settings (scale, color, position)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.Center)
                                    .offset {
                                        IntOffset(
                                            x = with(density) { savedOffsetX.dp.roundToPx() },
                                            y = with(density) { savedOffsetY.dp.roundToPx() }
                                        )
                                    }
                                    .padding(horizontal = 20.dp)
                                    .testTag("fullscreen_adhan_big_message_card"),
                                contentAlignment = Alignment.Center
                            ) {
                                AnimatedContent(
                                    targetState = currentStepIndex,
                                    transitionSpec = {
                                        (fadeIn(tween(420)) + scaleIn(tween(420), initialScale = 0.92f))
                                            .togetherWith(fadeOut(tween(260)) + scaleOut(tween(260), targetScale = 1.04f))
                                    },
                                    label = "adhan_calligraphy_step"
                                ) { stepIdx ->
                                    val step = phraseSteps[stepIdx.coerceIn(0, phraseSteps.lastIndex)]
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(if (step.isDua) 14.dp else 6.dp)
                                    ) {
                                        if (step.badgeAr.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = if (step.isTathweeb) GoldAccent.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.45f),
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (step.isTathweeb) GoldAccent else Color.White.copy(alpha = 0.35f)
                                                )
                                            ) {
                                                Text(
                                                    text = step.badgeAr,
                                                    color = if (step.isTathweeb) GoldAccent else Color.White,
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                        }

                                        if (step.isDua) {
                                            Text(
                                                text = step.primaryLine,
                                                fontFamily = calligraphyFont,
                                                fontSize = (26f * savedTextScale).coerceIn(18f, 38f).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = GoldAccent,
                                                textAlign = TextAlign.Center
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(20.dp),
                                                color = Color(0x99101418),
                                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = step.secondaryLine,
                                                    fontFamily = calligraphyFont,
                                                    fontSize = (22f * savedTextScale).coerceIn(15f, 32f).sp,
                                                    lineHeight = (34f * savedTextScale).coerceIn(24f, 48f).sp,
                                                    color = userFillColor,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp)
                                                )
                                            }
                                        } else {
                                            val outlineColor = if (step.isTathweeb) Color(0xFF3E2B00) else Color(0xFF101815)
                                            val basePrimary = if (step.primaryLine.length > 14) 44f else 58f
                                            val baseSecondary = if (step.secondaryLine.length > 14) 44f else 58f
                                            OutlinedCalligraphyText(
                                                text = step.primaryLine,
                                                fontFamily = calligraphyFont,
                                                fontSize = (basePrimary * savedTextScale).coerceIn(26f, 88f).sp,
                                                fillColor = userFillColor,
                                                strokeColor = outlineColor
                                            )
                                            OutlinedCalligraphyText(
                                                text = step.secondaryLine,
                                                fontFamily = calligraphyFont,
                                                fontSize = (baseSecondary * savedTextScale).coerceIn(26f, 88f).sp,
                                                fillColor = userFillColor,
                                                strokeColor = outlineColor
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Clean Bottom Status Strip with subtle full-Adhan progress bar & live timer
                        val progressFraction = when {
                            playbackCompleted -> 1f
                            playbackDurationMs > 0L -> (playbackPositionMs.toFloat() / playbackDurationMs.toFloat()).coerceIn(0f, 1f)
                            else -> 0f
                        }
                        val statusSuffix = when {
                            playbackCompleted -> "اكتمل الأذان"
                            playbackDurationMs > 0L -> "${formatAdhanClock(playbackPositionMs)} / ${formatAdhanClock(playbackDurationMs)}"
                            else -> ""
                        }
                        Surface(
                            color = Color(0xFF1A1C1F),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                if (progressFraction > 0f || isPlaying) {
                                    LinearProgressIndicator(
                                        progress = { progressFraction },
                                        color = accentGlowColor,
                                        trackColor = Color.White.copy(alpha = 0.14f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(2.5.dp)
                                            .testTag("fullscreen_adhan_progress_bar")
                                    )
                                }
                                Text(
                                    text = DigitFormatter.format(
                                        buildString {
                                            append("حان الآن موعد أذان $cleanPrayerName بصوت المؤذن $muadhinLabel • $prayerTime")
                                            if (statusSuffix.isNotBlank()) {
                                                append(" • $statusSuffix")
                                            }
                                        },
                                        digitType
                                    ),
                                    color = Color.White.copy(alpha = 0.94f),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .navigationBarsPadding()
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                        .testTag("fullscreen_adhan_status_text")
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

@Composable
private fun OutlinedCalligraphyText(
    text: String,
    fontFamily: FontFamily,
    fontSize: TextUnit,
    fillColor: Color,
    strokeColor: Color
) {
    Box(contentAlignment = Alignment.Center) {
        Text(
            text = text,
            fontFamily = fontFamily,
            fontSize = fontSize,
            lineHeight = fontSize * 1.25f,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            style = TextStyle(
                color = strokeColor,
                drawStyle = Stroke(
                    width = 14f,
                    join = StrokeJoin.Round
                ),
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.9f),
                    offset = Offset(0f, 6f),
                    blurRadius = 24f
                )
            )
        )
        Text(
            text = text,
            fontFamily = fontFamily,
            fontSize = fontSize,
            lineHeight = fontSize * 1.25f,
            fontWeight = FontWeight.Bold,
            color = fillColor,
            textAlign = TextAlign.Center,
            style = TextStyle(
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.55f),
                    offset = Offset(0f, 3f),
                    blurRadius = 10f
                )
            )
        )
    }
}

internal fun resolveSyncedStepIndex(
    positionMs: Long,
    durationMs: Long,
    steps: List<com.example.data.services.AdhanPhraseStep>
): Int {
    if (steps.isEmpty()) return 0
    if (durationMs <= 0L || positionMs <= 0L) return 0
    if (positionMs >= durationMs) return steps.lastIndex
    val totalWeight = steps.sumOf { it.durationMillis.coerceAtLeast(1L) }.toDouble()
    val progress = (positionMs.toDouble() / durationMs.toDouble()).coerceIn(0.0, 1.0)
    var accumulated = 0.0
    steps.forEachIndexed { index, step ->
        accumulated += step.durationMillis.coerceAtLeast(1L).toDouble() / totalWeight
        if (progress < accumulated) return index
    }
    return steps.lastIndex
}

private fun formatAdhanClock(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return String.format(java.util.Locale.US, "%02d:%02d", mins, secs)
}
