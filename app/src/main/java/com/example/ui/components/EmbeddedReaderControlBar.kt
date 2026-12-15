package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppPreferences
import com.example.data.models.ReaderPlayableItem
import com.example.data.models.ReaderVoicesCatalog
import com.example.data.services.BackgroundReaderController
import com.example.ui.theme.EmeraldLight

/**
 * Compact docked audio bar for reader screens with neutral dark styling,
 * multi-voice selection, background playback, custom backgrounds, and full player launcher.
 */
@Composable
fun EmbeddedReaderControlBar(
    queueItems: List<ReaderPlayableItem>,
    currentIndex: Int,
    digitType: String,
    appPreferences: AppPreferences,
    readerController: BackgroundReaderController,
    onOpenFullPlayer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by readerController.state.collectAsStateWithLifecycle()
    val selectedBgId by appPreferences.readerBackgroundId.collectAsStateWithLifecycle()
    val customBgPath by appPreferences.readerCustomBgPath.collectAsStateWithLifecycle()

    var showVoiceSheet by remember { mutableStateOf(false) }
    var showBgSheet by remember { mutableStateOf(false) }

    val targetItem = queueItems.getOrNull(currentIndex)
    val voice = remember(state.selectedVoiceId, targetItem?.id, targetItem?.surahNumber) {
        ReaderVoicesCatalog.resolveEffectiveVoiceForItem(state.selectedVoiceId, targetItem)
    }
    val isThisItemActive = targetItem != null && state.currentItem?.id == targetItem.id && state.isPlaying

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF17191D),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = {
                                if (isThisItemActive) {
                                    readerController.pause()
                                } else {
                                    readerController.openQueue(queueItems, currentIndex, autoPlay = true)
                                }
                            },
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("embedded_reader_play_pause")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isThisItemActive) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (isThisItemActive) "إيقاف مؤقت" else "استماع",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                readerController.setBackgroundPlayEnabled(!state.backgroundPlayEnabled)
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                                .testTag("embedded_reader_bg_play_toggle")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Headset,
                                contentDescription = "تشغيل في الخلفية",
                                tint = if (state.backgroundPlayEnabled) EmeraldLight else Color.White.copy(alpha = 0.72f),
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        IconButton(
                            onClick = { showBgSheet = true },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                                .testTag("embedded_reader_bg_picker")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Wallpaper,
                                contentDescription = "تغيير الخلفية",
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    // Voice Chip
                    Surface(
                        onClick = { showVoiceSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                        modifier = Modifier.testTag("embedded_reader_voice_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = voice.shortChipNameAr,
                                color = Color.White,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Filled.ArrowDropUp,
                                contentDescription = "اختيار القارئ",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    val currentQueueMatch = state.currentItem?.id == targetItem?.id
                    if (!currentQueueMatch) {
                        readerController.openQueue(queueItems, currentIndex, autoPlay = false)
                    }
                    onOpenFullPlayer()
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White.copy(alpha = 0.08f),
                    contentColor = Color.White
                ),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("embedded_reader_open_full_player")
            ) {
                Icon(Icons.Filled.OpenInFull, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "فتح وضع القارئ والمشغل بالخلفيات (${voice.shortChipNameAr})",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showVoiceSheet) {
        VoiceSelectorBottomSheet(
            selectedVoiceId = voice.id,
            playbackSpeed = state.playbackSpeed,
            backgroundPlayEnabled = state.backgroundPlayEnabled,
            digitType = digitType,
            domain = targetItem?.domain,
            isQuranContent = targetItem?.surahNumber != null,
            onSelectVoice = { readerController.setVoice(it) },
            onSelectSpeed = { readerController.setSpeed(it) },
            onToggleBackgroundPlay = { readerController.setBackgroundPlayEnabled(it) },
            onDismiss = { showVoiceSheet = false }
        )
    }

    if (showBgSheet) {
        BackgroundSelectorBottomSheet(
            selectedBackgroundId = selectedBgId,
            customBgPath = customBgPath,
            onSelectBackground = { appPreferences.setReaderBackgroundId(it) },
            onCustomPhotoPicked = { appPreferences.setReaderCustomBgPath(it) },
            onDismiss = { showBgSheet = false }
        )
    }
}
