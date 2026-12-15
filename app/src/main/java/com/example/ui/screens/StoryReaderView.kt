package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppPreferences
import com.example.data.local.IslamicStoryEntry
import com.example.data.models.ReaderFontsCatalog
import com.example.data.models.toStoryReaderItems
import com.example.data.services.BackgroundReaderController
import com.example.data.services.DigitFormatter
import com.example.ui.components.ArticleDetailSection
import com.example.ui.components.FullScreenArticleModalReader
import com.example.ui.components.UnifiedContentReaderScreen
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

@Composable
fun StoryReaderView(
    story: IslamicStoryEntry,
    sectionTitle: String,
    storyIndex: Int,
    totalCount: Int,
    digitType: String = "western",
    onSpeakText: (String) -> Unit = {},
    onStopSpeaking: () -> Unit = {},
    onPreviousStory: (() -> Unit)? = null,
    onNextStory: (() -> Unit)? = null,
    onBackToList: () -> Unit,
    allStories: List<IslamicStoryEntry> = listOf(story),
    appPreferences: AppPreferences? = null,
    readerController: BackgroundReaderController? = null,
    modifier: Modifier = Modifier
) {
    val queueItems = remember(allStories, sectionTitle) {
        allStories.toStoryReaderItems(sectionTitle)
    }
    if (appPreferences != null && readerController != null) {
        val currentIdx = storyIndex.coerceIn(0, (queueItems.size - 1).coerceAtLeast(0))
        val selectedFontId by appPreferences.readerFontFamily.collectAsStateWithLifecycle()
        val fontSizeDelta by appPreferences.readerFontSizeDelta.collectAsStateWithLifecycle()
        val playbackState by readerController.state.collectAsStateWithLifecycle()
        val fontFamily = remember(selectedFontId) { ReaderFontsCatalog.resolveFontFamily(selectedFontId) }
        val currentQueueItem = queueItems.getOrNull(currentIdx)
        val isPlayingThis = playbackState.isPlaying && playbackState.currentItem?.id == currentQueueItem?.id
        val sharePayload = currentQueueItem?.sharePayload
            ?: "${story.titleAr}\n\n${story.fullStoryAr}\n\nالدروس المستفادة: ${story.lessonsAr}\nالمصدر: ${story.sourceAr}"

        FullScreenArticleModalReader(
            titleAr = story.titleAr,
            subtitleAr = DigitFormatter.format("$sectionTitle • قصة ${storyIndex + 1} من $totalCount", digitType),
            badgeAr = story.categoryTagAr.ifBlank { story.summaryAr.take(36) },
            bodyAr = story.fullStoryAr,
            sections = listOfNotNull(
                story.summaryAr.takeIf { it.isNotBlank() }?.let {
                    ArticleDetailSection("ملخص القصة", it, highlightAccent = false)
                },
                story.lessonsAr.takeIf { it.isNotBlank() }?.let {
                    ArticleDetailSection("الدروس والعبر المستفادة", it, highlightAccent = true)
                },
                story.sourceAr.takeIf { it.isNotBlank() }?.let {
                    ArticleDetailSection("المصدر", it, highlightAccent = false)
                }
            ),
            sharePayload = sharePayload,
            digitType = digitType,
            fontFamily = fontFamily,
            fontSizeDelta = fontSizeDelta,
            isPlaying = isPlayingThis,
            onPlayPause = {
                if (isPlayingThis) readerController.pause()
                else readerController.openQueue(queueItems, currentIdx, autoPlay = true)
            },
            onIncreaseFont = { appPreferences.setReaderFontSizeDelta(fontSizeDelta + 2) },
            onDecreaseFont = { appPreferences.setReaderFontSizeDelta(fontSizeDelta - 2) },
            onPrevious = onPreviousStory,
            onNext = onNextStory,
            previousLabel = "القصة السابقة",
            nextLabel = "القصة التالية",
            onLaunchAudioPlayer = null,
            onBack = {
                onStopSpeaking()
                onBackToList()
            },
            testTagPrefix = "story_${story.id}"
        )
        return
    }

    BackHandler {
        onStopSpeaking()
        onBackToList()
    }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var fontSizeDelta by remember { mutableStateOf(0) }
    var copiedNotice by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    LaunchedEffect(story.id) {
        scrollState.scrollTo(0)
        copiedNotice = false
        if (isSpeaking) {
            onStopSpeaking()
            isSpeaking = false
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            onStopSpeaking()
        }
    }

    val accentColor = GoldAccent
    val bodyTextSize = (15 + fontSizeDelta).sp
    val bodyLineHeight = (26 + fontSizeDelta * 2).sp

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("story_reader_view")
    ) {
        // Header Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                onStopSpeaking()
                                onBackToList()
                            },
                            modifier = Modifier.testTag("story_reader_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "العودة للقائمة",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Surface(
                            onClick = { if (fontSizeDelta > -3) fontSizeDelta-- },
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.testTag("story_reader_font_decrease")
                        ) {
                            Text(
                                text = "A-",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            onClick = { if (fontSizeDelta < 8) fontSizeDelta++ },
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.testTag("story_reader_font_increase")
                        ) {
                            Text(
                                text = "A+",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = sectionTitle,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = DigitFormatter.format(
                                "قصة ${storyIndex + 1} من $totalCount",
                                digitType
                            ),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Scrollable Body
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Story Hero Title Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0A2E24), Color(0xFF10493B), Color(0xFF0E2926))
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = accentColor.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = DigitFormatter.format(story.categoryTagAr, digitType),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Text(
                            text = DigitFormatter.format(story.titleAr, digitType),
                            fontSize = (18 + fontSizeDelta.coerceAtMost(4)).sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = DigitFormatter.format(story.summaryAr, digitType),
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.85f),
                            textAlign = TextAlign.End,
                            lineHeight = 20.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(7.dp)
                            .fillMaxHeight()
                            .background(accentColor)
                    )
                }
            }

            // (Direct unified reader is active when appPreferences and readerController are present)

            // Action Buttons Row (Listen, Copy, Share)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (readerController != null) {
                            val idx = storyIndex.coerceIn(0, (queueItems.size - 1).coerceAtLeast(0))
                            val target = queueItems.getOrNull(idx)
                            val active = readerController.state.value
                            if (active.isPlaying && active.currentItem?.id == target?.id) {
                                readerController.pause()
                                isSpeaking = false
                            } else {
                                readerController.openQueue(queueItems, idx, autoPlay = true)
                                isSpeaking = true
                            }
                        } else if (isSpeaking) {
                            onStopSpeaking()
                            isSpeaking = false
                        } else {
                            onSpeakText("${story.titleAr}. ${story.fullStoryAr}")
                            isSpeaking = true
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("story_reader_speak_button")
                ) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.Filled.VolumeUp,
                        contentDescription = if (isSpeaking) "إيقاف القراءة الصوتية" else "استماع للقصة",
                        tint = if (isSpeaking) MaterialTheme.colorScheme.error else GoldAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isSpeaking) "إيقاف" else "استماع",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = {
                        val copyPayload = buildString {
                            append(story.titleAr)
                            append("\n\n")
                            append(story.fullStoryAr)
                            append("\n\nالدروس المستفادة: ")
                            append(story.lessonsAr)
                            append("\nالمصدر: ")
                            append(story.sourceAr)
                        }
                        clipboardManager.setText(AnnotatedString(DigitFormatter.format(copyPayload, digitType)))
                        copiedNotice = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("story_reader_copy_button")
                ) {
                    Icon(
                        imageVector = if (copiedNotice) Icons.Filled.Check else Icons.Filled.ContentCopy,
                        contentDescription = "نسخ القصة",
                        tint = if (copiedNotice) EmeraldLight else accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (copiedNotice) "تم النسخ" else "نسخ",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = {
                        val sharePayload = DigitFormatter.format(
                            "${story.titleAr}\n\n${story.fullStoryAr}\n\nالدروس والعبر: ${story.lessonsAr}\nالمصدر: ${story.sourceAr}",
                            digitType
                        )
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, story.titleAr)
                            putExtra(Intent.EXTRA_TEXT, sharePayload)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "مشاركة القصة"))
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("story_reader_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "مشاركة القصة",
                        tint = EmeraldLight,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "مشاركة",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Full Story Paragraphs Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "تفاصيل القصة كاملة",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                    story.fullStoryAr.split("\n\n").filter { it.isNotBlank() }.forEach { paragraph ->
                        Text(
                            text = DigitFormatter.format(paragraph.trim(), digitType),
                            fontSize = bodyTextSize,
                            lineHeight = bodyLineHeight,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Lessons Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldLight.copy(alpha = 0.12f)),
                border = BorderStroke(1.dp, EmeraldLight.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "الدروس والعبر المستفادة",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldLight
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = null,
                            tint = EmeraldLight,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Text(
                        text = DigitFormatter.format(story.lessonsAr, digitType),
                        fontSize = (13 + fontSizeDelta.coerceIn(-2, 4)).sp,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Source Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            ) {
                Text(
                    text = DigitFormatter.format("المصدر: ${story.sourceAr}", digitType),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Bottom Prev / Next Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onNextStory?.invoke() },
                    enabled = onNextStory != null,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("story_reader_next_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("القصة التالية", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { onPreviousStory?.invoke() },
                    enabled = onPreviousStory != null,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("story_reader_prev_button")
                ) {
                    Text("القصة السابقة", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
