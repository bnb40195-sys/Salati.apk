package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.services.SmartVoiceManager
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent
import kotlinx.coroutines.flow.MutableStateFlow

internal data class AthkarAudioTrack(
    val soundId: String,
    val reciterLabelAr: String,
    val titleAr: String
)

internal fun athkarAudioTracksForCategory(categoryId: String): List<AthkarAudioTrack> = when (categoryId) {
    "morning" -> listOf(
        AthkarAudioTrack(
            soundId = "raw_athkar_morning_hisyam",
            reciterLabelAr = "هشام الهراز",
            titleAr = "أذكار الصباح - هشام الهراز"
        ),
        AthkarAudioTrack(
            soundId = "raw_athkar_morning_badr",
            reciterLabelAr = "بدر النفيس",
            titleAr = "أذكار الصباح - بدر النفيس"
        )
    )
    "evening" -> listOf(
        AthkarAudioTrack(
            soundId = "raw_athkar_evening_rawae",
            reciterLabelAr = "تلاوة روائع",
            titleAr = "أذكار المساء - تلاوة روائع"
        ),
        AthkarAudioTrack(
            soundId = "raw_athkar_evening_badr",
            reciterLabelAr = "بدر النفيس",
            titleAr = "أذكار المساء - بدر النفيس"
        )
    )
    else -> emptyList()
}

@Composable
internal fun AthkarAudioRecitationCard(
    categoryId: String,
    smartVoiceManager: SmartVoiceManager?,
    onStopOtherAudio: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val tracks = remember(categoryId) { athkarAudioTracksForCategory(categoryId) }
    if (tracks.isEmpty()) return

    val fallbackPlaying = remember { MutableStateFlow(false) }
    val fallbackActiveId = remember { MutableStateFlow<String?>(null) }
    val isPlaying by (smartVoiceManager?.isAthkarAlertPlaying ?: fallbackPlaying).collectAsStateWithLifecycle()
    val activeSoundId by (smartVoiceManager?.activeAthkarAlertSoundId ?: fallbackActiveId).collectAsStateWithLifecycle()

    var selectedTrackId by remember(categoryId) {
        mutableStateOf(
            tracks.firstOrNull { it.soundId == activeSoundId }?.soundId ?: tracks.first().soundId
        )
    }

    LaunchedEffect(activeSoundId, tracks) {
        val matched = tracks.firstOrNull { it.soundId == activeSoundId }
        if (matched != null) {
            selectedTrackId = matched.soundId
        }
    }

    val selectedTrack = tracks.firstOrNull { it.soundId == selectedTrackId } ?: tracks.first()
    val isThisTrackPlaying = isPlaying && activeSoundId == selectedTrack.soundId
    val isCategoryPlaying = isPlaying && tracks.any { it.soundId == activeSoundId }
    val headingAr = if (categoryId == "morning") {
        "الاستماع لأذكار الصباح كاملة"
    } else {
        "الاستماع لأذكار المساء كاملة"
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("athkar_audio_recitation_card_$categoryId"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCategoryPlaying) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
            }
        ),
        border = BorderStroke(
            width = if (isCategoryPlaying) 1.5.dp else 1.dp,
            color = if (isCategoryPlaying) EmeraldLight.copy(alpha = 0.78f) else GoldAccent.copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (isCategoryPlaying) EmeraldLight.copy(alpha = 0.18f) else GoldAccent.copy(alpha = 0.16f),
                    border = BorderStroke(
                        1.dp,
                        if (isCategoryPlaying) EmeraldLight.copy(alpha = 0.55f) else GoldAccent.copy(alpha = 0.45f)
                    )
                ) {
                    Text(
                        text = if (isCategoryPlaying) "يعمل الآن" else "جاهز للتشغيل",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isCategoryPlaying) EmeraldLight else GoldAccent,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = headingAr,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.End
                        )
                        Text(
                            text = selectedTrack.titleAr,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isCategoryPlaying) Icons.Filled.GraphicEq else Icons.Filled.Headphones,
                            contentDescription = headingAr,
                            tint = if (isCategoryPlaying) EmeraldLight else GoldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tracks.forEach { track ->
                    val isSelected = selectedTrack.soundId == track.soundId
                    Surface(
                        onClick = {
                            selectedTrackId = track.soundId
                            if (isCategoryPlaying && smartVoiceManager != null) {
                                onStopOtherAudio()
                                smartVoiceManager.playAthkarAlertSound(track.soundId)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) GoldAccent.copy(alpha = 0.75f)
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("athkar_audio_option_${track.soundId}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = track.reciterLabelAr,
                                fontSize = 12.5.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isCategoryPlaying) {
                    OutlinedIconButton(
                        onClick = { smartVoiceManager?.stopAthkarAlertSound() },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("athkar_audio_stop_btn"),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Stop,
                            contentDescription = "إيقاف التلاوة",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                OutlinedIconButton(
                    onClick = {
                        onStopOtherAudio()
                        smartVoiceManager?.playAthkarAlertSound(selectedTrack.soundId)
                    },
                    enabled = smartVoiceManager != null,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("athkar_audio_replay_btn"),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f))
                ) {
                    Icon(
                        imageVector = Icons.Filled.Replay,
                        contentDescription = "إعادة تشغيل الأذكار",
                        tint = GoldAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Button(
                    onClick = {
                        if (isThisTrackPlaying) {
                            smartVoiceManager?.stopAthkarAlertSound()
                        } else {
                            onStopOtherAudio()
                            smartVoiceManager?.playAthkarAlertSound(selectedTrack.soundId)
                        }
                    },
                    enabled = smartVoiceManager != null,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isThisTrackPlaying) MaterialTheme.colorScheme.error else GoldAccent,
                        contentColor = if (isThisTrackPlaying) Color.White else Color.Black
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("athkar_audio_play_toggle_btn")
                ) {
                    Icon(
                        imageVector = if (isThisTrackPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isThisTrackPlaying) "إيقاف التشغيل" else "تشغيل التلاوة",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
