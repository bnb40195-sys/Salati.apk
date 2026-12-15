package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import com.example.data.local.ProphetMiraclesData
import com.example.data.models.ProphetStory
import com.example.data.models.ReaderFontsCatalog
import com.example.data.models.toProphetReaderItems
import com.example.data.services.BackgroundReaderController
import com.example.data.services.DigitFormatter
import com.example.ui.components.ArticleDetailSection
import com.example.ui.components.FullScreenArticleModalReader
import com.example.ui.components.UnifiedContentReaderScreen
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

@Composable
fun ProphetStoryReaderView(
    prophet: ProphetStory,
    prophetIndex: Int,
    totalCount: Int,
    digitType: String = "western",
    onSpeakText: (String) -> Unit = {},
    onStopSpeaking: () -> Unit = {},
    onPreviousProphet: (() -> Unit)? = null,
    onNextProphet: (() -> Unit)? = null,
    onBackToList: () -> Unit,
    allProphets: List<ProphetStory> = listOf(prophet),
    appPreferences: AppPreferences? = null,
    readerController: BackgroundReaderController? = null,
    modifier: Modifier = Modifier
) {
    val queueItems = remember(allProphets) { allProphets.toProphetReaderItems() }
    if (appPreferences != null && readerController != null) {
        val currentIdx = prophetIndex.coerceIn(0, (queueItems.size - 1).coerceAtLeast(0))
        val selectedFontId by appPreferences.readerFontFamily.collectAsStateWithLifecycle()
        val fontSizeDelta by appPreferences.readerFontSizeDelta.collectAsStateWithLifecycle()
        val playbackState by readerController.state.collectAsStateWithLifecycle()
        val fontFamily = remember(selectedFontId) { ReaderFontsCatalog.resolveFontFamily(selectedFontId) }
        val richMiracleEntry = remember(prophet.id) {
            ProphetMiraclesData.getMiraclesForProphet(prophet.id)
        }
        val miracleLines = remember(prophet.id, prophet.miraclesAr, richMiracleEntry) {
            richMiracleEntry?.miraclesList
                ?: prophet.miraclesAr.split("،", "\n").map { it.trim() }.filter { it.isNotBlank() }
        }
        val miraclesFormatted = remember(miracleLines, richMiracleEntry) {
            buildString {
                miracleLines.forEachIndexed { i, line ->
                    append("${i + 1}. $line")
                    if (i < miracleLines.lastIndex) append("\n")
                }
                if (richMiracleEntry != null && richMiracleEntry.quranEvidenceAr.isNotBlank()) {
                    if (isNotEmpty()) append("\n\n")
                    append("الشاهد القرآني: ${richMiracleEntry.quranEvidenceAr}")
                }
            }
        }
        val currentQueueItem = queueItems.getOrNull(currentIdx)
        val isPlayingThis = playbackState.isPlaying && playbackState.currentItem?.id == currentQueueItem?.id
        val sharePayload = currentQueueItem?.sharePayload
            ?: "${prophet.nameAr} (${prophet.titleAr})\n\n${prophet.fullStoryAr}\n\nالمعجزات:\n$miraclesFormatted\n\nالدروس: ${prophet.keyLessons}"

        FullScreenArticleModalReader(
            titleAr = prophet.nameAr,
            subtitleAr = DigitFormatter.format("${prophet.titleAr} • نبي ${prophetIndex + 1} من $totalCount", digitType),
            badgeAr = if (miracleLines.isNotEmpty()) "${miracleLines.size} معجزات" else "قصص الأنبياء",
            bodyAr = prophet.fullStoryAr,
            sections = listOfNotNull(
                miraclesFormatted.takeIf { it.isNotBlank() }?.let {
                    ArticleDetailSection("المعجزات المؤيدة من الله", it, highlightAccent = true)
                },
                prophet.keyLessons.takeIf { it.isNotBlank() }?.let {
                    ArticleDetailSection("الدروس والعبر المستفادة", it, highlightAccent = false)
                },
                prophet.versesMentioned.takeIf { it.isNotBlank() }?.let {
                    ArticleDetailSection("الآيات والسور", it, highlightAccent = false)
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
            onPrevious = onPreviousProphet,
            onNext = onNextProphet,
            previousLabel = "النبي السابق",
            nextLabel = "النبي التالي",
            onLaunchAudioPlayer = null,
            onBack = {
                onStopSpeaking()
                onBackToList()
            },
            testTagPrefix = "prophet_${prophet.id}"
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

    val richMiracleEntry = remember(prophet.id) {
        ProphetMiraclesData.getMiraclesForProphet(prophet.id)
    }
    val miracleLines = remember(prophet.id, prophet.miraclesAr, richMiracleEntry) {
        richMiracleEntry?.miraclesList
            ?: prophet.miraclesAr.split("،", "\n").map { it.trim() }.filter { it.isNotBlank() }
    }

    LaunchedEffect(prophet.id) {
        scrollState.scrollTo(0)
        copiedNotice = false
        if (isSpeaking) {
            onStopSpeaking()
            isSpeaking = false
        }
    }

    DisposableEffect(Unit) {
        onDispose { onStopSpeaking() }
    }

    val bodyTextSize = (15 + fontSizeDelta).sp
    val bodyLineHeight = (26 + fontSizeDelta * 2).sp

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("prophet_reader_view")
    ) {
        // Header Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            onStopSpeaking()
                            onBackToList()
                        },
                        modifier = Modifier.testTag("prophet_reader_back_button")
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
                        modifier = Modifier.testTag("prophet_reader_font_decrease")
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
                        modifier = Modifier.testTag("prophet_reader_font_increase")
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
                        text = "قصص الأنبياء",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = DigitFormatter.format("نبي ${prophetIndex + 1} من $totalCount", digitType),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
            // Hero Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.5f))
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
                            color = GoldAccent.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = DigitFormatter.format(prophet.titleAr, digitType),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Text(
                            text = DigitFormatter.format(prophet.nameAr, digitType),
                            fontSize = (20 + fontSizeDelta.coerceAtMost(4)).sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = DigitFormatter.format(prophet.summaryAr, digitType),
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
                            .background(GoldAccent)
                    )
                }
            }

            // (Direct unified reader is active when appPreferences and readerController are present)

            // Action Buttons (Listen, Copy, Share)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (readerController != null) {
                            val idx = prophetIndex.coerceIn(0, (queueItems.size - 1).coerceAtLeast(0))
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
                            val speech = buildString {
                                append(prophet.nameAr).append(". ")
                                append(prophet.fullStoryAr).append(". ")
                                if (miracleLines.isNotEmpty()) {
                                    append("المعجزات: ").append(miracleLines.joinToString("، "))
                                }
                            }
                            onSpeakText(speech)
                            isSpeaking = true
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("prophet_reader_speak_button")
                ) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.Filled.VolumeUp,
                        contentDescription = if (isSpeaking) "إيقاف القراءة الصوتية" else "استماع للقصة",
                        tint = if (isSpeaking) MaterialTheme.colorScheme.error else GoldAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isSpeaking) "إيقاف" else "استماع", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        val payload = buildString {
                            append(prophet.nameAr).append(" — ").append(prophet.titleAr)
                            append("\n\n").append(prophet.fullStoryAr)
                            if (miracleLines.isNotEmpty()) {
                                append("\n\nالمعجزات:\n")
                                miracleLines.forEachIndexed { i, m -> append("${i + 1}. $m\n") }
                            }
                            if (prophet.keyLessons.isNotBlank()) {
                                append("\nالدروس المستفادة: ").append(prophet.keyLessons)
                            }
                        }
                        clipboardManager.setText(AnnotatedString(DigitFormatter.format(payload, digitType)))
                        copiedNotice = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("prophet_reader_copy_button")
                ) {
                    Icon(
                        imageVector = if (copiedNotice) Icons.Filled.Check else Icons.Filled.ContentCopy,
                        contentDescription = "نسخ القصة",
                        tint = if (copiedNotice) EmeraldLight else GoldAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (copiedNotice) "تم النسخ" else "نسخ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        val payload = DigitFormatter.format(
                            "${prophet.nameAr} (${prophet.titleAr})\n\n${prophet.fullStoryAr}\n\nالدروس والعبر: ${prophet.keyLessons}",
                            digitType
                        )
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, prophet.nameAr)
                            putExtra(Intent.EXTRA_TEXT, payload)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "مشاركة قصة ${prophet.nameAr}"))
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("prophet_reader_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "مشاركة القصة",
                        tint = EmeraldLight,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("مشاركة", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Full Story Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.22f))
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
                            text = "القصة كاملة والسيرة المباركة",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldLight
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Filled.MenuBook, contentDescription = null, tint = EmeraldLight, modifier = Modifier.size(18.dp))
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                    prophet.fullStoryAr.split("\n\n").filter { it.isNotBlank() }.forEach { paragraph ->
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

            // Miracles Card
            if (miracleLines.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = GoldAccent.copy(alpha = 0.1f)),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = DigitFormatter.format("المعجزات المؤيدة من الله (${miracleLines.size})", digitType),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                        }

                        miracleLines.forEachIndexed { idx, mLine ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = DigitFormatter.format("${idx + 1}. $mLine", digitType),
                                    fontSize = (13.5f + fontSizeDelta.coerceIn(-2, 4)).sp,
                                    lineHeight = 22.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }

                        if (richMiracleEntry != null && richMiracleEntry.quranEvidenceAr.isNotBlank()) {
                            Text(
                                text = DigitFormatter.format("الشاهد القرآني: ${richMiracleEntry.quranEvidenceAr}", digitType),
                                fontSize = 12.sp,
                                color = EmeraldLight,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Key Lessons Card
            if (prophet.keyLessons.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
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
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldLight
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = EmeraldLight, modifier = Modifier.size(17.dp))
                        }
                        Text(
                            text = DigitFormatter.format(prophet.keyLessons, digitType),
                            fontSize = (13 + fontSizeDelta.coerceIn(-2, 4)).sp,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (prophet.versesMentioned.isNotBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                ) {
                    Text(
                        text = DigitFormatter.format("الآيات والسور: ${prophet.versesMentioned}", digitType),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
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
                    onClick = { onNextProphet?.invoke() },
                    enabled = onNextProphet != null,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("prophet_reader_next_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("النبي التالي", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { onPreviousProphet?.invoke() },
                    enabled = onPreviousProphet != null,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("prophet_reader_prev_button")
                ) {
                    Text("النبي السابق", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
