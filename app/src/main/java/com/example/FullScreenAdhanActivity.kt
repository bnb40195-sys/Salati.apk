package com.example

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppPreferences
import com.example.data.local.CustomContentManager
import com.example.data.models.PrayerType
import com.example.data.services.AudioPlayerManager
import com.example.data.services.DigitFormatter
import com.example.data.services.OfflineAudioCacheManager
import com.example.data.services.SmartVoiceManager
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.MyApplicationTheme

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

        val prayerName = intent.getStringExtra("prayer_name") ?: "صلاة الظهر"
        val prayerTime = intent.getStringExtra("prayer_time") ?: "12:15"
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

        setContent {
            MyApplicationTheme(darkTheme = true, palette = activePalette) {
                var isPlaying by remember { mutableStateOf(false) }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.background,
                                        MaterialTheme.colorScheme.surface,
                                        MaterialTheme.colorScheme.background
                                    )
                                )
                            )
                            .systemBarsPadding()
                            .padding(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(top = 32.dp)
                            ) {
                                Surface(
                                    color = GoldAccent.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(50.dp),
                                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.NotificationsActive,
                                            contentDescription = "تنبيه الأذان",
                                            tint = GoldAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "حان الآن موعد الأذان",
                                            color = GoldAccent,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(28.dp))

                                Box(
                                    modifier = Modifier
                                        .size(110.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Mosque,
                                        contentDescription = "المسجد",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(56.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                Text(
                                    text = prayerName,
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = DigitFormatter.format(prayerTime, digitType),
                                    fontSize = 44.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldAccent
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "حسب التوقيت المحلي لمدينة $cityName",
                                    fontSize = 16.sp,
                                    color = Color.White.copy(alpha = 0.8f),
                                    textAlign = TextAlign.Center
                                )
                            }

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.25f))
                            ) {
                                Text(
                                    text = "«حَيَّ عَلَى الصَّلَاةِ • حَيَّ عَلَى الْفَلَاحِ»\nاللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ وَالصَّلَاةِ الْقَائِمَةِ آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    lineHeight = 24.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (isPlaying) {
                                            player.stopAudio()
                                            smartVoiceManager?.stop()
                                            isPlaying = false
                                        } else if (adhanAudio != null) {
                                            player.playAudio(
                                                url = adhanAudio.audioUrl,
                                                title = prayerName,
                                                subtitle = adhanAudio.nameAr,
                                                onFallback = {
                                                    smartVoiceManager?.playAdhanReminderSound()
                                                }
                                            )
                                            isPlaying = true
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .testTag("fullscreen_adhan_play_btn"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    ),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Icon(Icons.Filled.VolumeUp, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isPlaying) "إيقاف صوت الأذان" else "تشغيل صوت الأذان",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        player.stopAudio()
                                        smartVoiceManager?.stop()
                                        finish()
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("fullscreen_adhan_dismiss_btn"),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f))
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "إغلاق التنبيه",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                }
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
