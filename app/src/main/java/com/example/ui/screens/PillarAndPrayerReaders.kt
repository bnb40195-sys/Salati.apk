package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppPreferences
import com.example.data.local.IslamPillarEntry
import com.example.data.local.PrayerDefinitionEntry
import com.example.data.models.ReaderFontsCatalog
import com.example.data.models.toPillarReaderItems
import com.example.data.models.toPrayerDefReaderItems
import com.example.data.services.BackgroundReaderController
import com.example.data.services.DigitFormatter
import com.example.ui.components.ArticleDetailSection
import com.example.ui.components.FullScreenArticleModalReader
import com.example.ui.components.UnifiedContentReaderScreen
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

@Composable
fun PillarIllustrationIcon(
    pillarId: String,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(56.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        when (pillarId) {
            "pillar_shahada" -> {
                // 8-pointed blue star emblem (two overlapping squares)
                val sqSize = w * 0.62f
                val sqTopLeft = Offset(cx - sqSize / 2f, cy - sqSize / 2f)
                drawRoundRect(
                    color = Color(0xFF42A5F5),
                    topLeft = sqTopLeft,
                    size = Size(sqSize, sqSize),
                    cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                )
                rotate(45f, pivot = Offset(cx, cy)) {
                    drawRoundRect(
                        color = Color(0xFF29B6F6),
                        topLeft = sqTopLeft,
                        size = Size(sqSize, sqSize),
                        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                    )
                }
                // Stylized hand with raised index finger (Tashahhud)
                drawRoundRect(
                    color = Color(0xFFFFCC80),
                    topLeft = Offset(cx - w * 0.14f, cy - h * 0.04f),
                    size = Size(w * 0.28f, h * 0.25f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                )
                // Raised index finger
                drawRoundRect(
                    color = Color(0xFFFFE0B2),
                    topLeft = Offset(cx + w * 0.02f, cy - h * 0.30f),
                    size = Size(w * 0.10f, h * 0.30f),
                    cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                )
                // Folded fingers accent
                drawRoundRect(
                    color = Color(0xFFF57C00),
                    topLeft = Offset(cx - w * 0.14f, cy + h * 0.02f),
                    size = Size(w * 0.14f, h * 0.13f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
            }

            "pillar_salah" -> {
                // Prayer mat base
                drawRoundRect(
                    color = Color(0xFFD7CCC8),
                    topLeft = Offset(w * 0.16f, h * 0.78f),
                    size = Size(w * 0.68f, h * 0.10f),
                    cornerRadius = CornerRadius(h * 0.04f, h * 0.04f)
                )
                // Kneeling body in white robe
                drawRoundRect(
                    color = Color(0xFFF5F5F5),
                    topLeft = Offset(w * 0.32f, h * 0.36f),
                    size = Size(w * 0.30f, h * 0.38f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
                )
                // Seated legs fold
                drawRoundRect(
                    color = Color(0xFFE0E0E0),
                    topLeft = Offset(w * 0.24f, h * 0.66f),
                    size = Size(w * 0.48f, h * 0.14f),
                    cornerRadius = CornerRadius(h * 0.06f, h * 0.06f)
                )
                // Raised forearm / praying posture
                drawLine(
                    color = Color(0xFFFFCC80),
                    start = Offset(w * 0.56f, h * 0.52f),
                    end = Offset(w * 0.72f, h * 0.62f),
                    strokeWidth = w * 0.09f,
                    cap = StrokeCap.Round
                )
                // Head
                drawCircle(
                    color = Color(0xFFFFCC80),
                    radius = w * 0.12f,
                    center = Offset(w * 0.50f, h * 0.24f)
                )
            }

            "pillar_zakah" -> {
                // Blue cuff sleeve on left
                drawRoundRect(
                    color = Color(0xFF42A5F5),
                    topLeft = Offset(w * 0.08f, h * 0.50f),
                    size = Size(w * 0.24f, h * 0.24f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
                drawCircle(
                    color = Color.White,
                    radius = w * 0.03f,
                    center = Offset(w * 0.24f, h * 0.62f)
                )
                // Open palm / hand reaching out
                drawRoundRect(
                    color = Color(0xFFFFCC80),
                    topLeft = Offset(w * 0.32f, h * 0.56f),
                    size = Size(w * 0.32f, h * 0.16f),
                    cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                )
                drawLine(
                    color = Color(0xFFFFCC80),
                    start = Offset(w * 0.58f, h * 0.68f),
                    end = Offset(w * 0.84f, h * 0.68f),
                    strokeWidth = h * 0.11f,
                    cap = StrokeCap.Round
                )
                // Shiny gold coin above palm
                drawCircle(
                    color = Color(0xFFFFCA28),
                    radius = w * 0.16f,
                    center = Offset(w * 0.64f, h * 0.30f)
                )
                drawCircle(
                    color = Color(0xFFFFE082),
                    radius = w * 0.10f,
                    center = Offset(w * 0.64f, h * 0.30f)
                )
                drawLine(
                    color = Color(0xFFF57F17),
                    start = Offset(w * 0.64f, h * 0.22f),
                    end = Offset(w * 0.64f, h * 0.38f),
                    strokeWidth = w * 0.035f,
                    cap = StrokeCap.Round
                )
            }

            "pillar_sawm" -> {
                // Drink cup behind
                drawRoundRect(
                    color = Color(0xFF81D4FA),
                    topLeft = Offset(w * 0.52f, h * 0.36f),
                    size = Size(w * 0.22f, h * 0.36f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
                // Straw
                drawLine(
                    color = Color.White,
                    start = Offset(w * 0.64f, h * 0.36f),
                    end = Offset(w * 0.72f, h * 0.22f),
                    strokeWidth = w * 0.04f,
                    cap = StrokeCap.Round
                )
                // Burger bun + patty in foreground
                drawRoundRect(
                    color = Color(0xFFFFB74D),
                    topLeft = Offset(w * 0.24f, h * 0.50f),
                    size = Size(w * 0.34f, h * 0.12f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                )
                drawRoundRect(
                    color = Color(0xFF6D4C41),
                    topLeft = Offset(w * 0.23f, h * 0.62f),
                    size = Size(w * 0.36f, h * 0.07f),
                    cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
                )
                drawRoundRect(
                    color = Color(0xFFFFB74D),
                    topLeft = Offset(w * 0.24f, h * 0.69f),
                    size = Size(w * 0.34f, h * 0.08f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
                // Bold red prohibition circle + diagonal slash
                val radius = w * 0.38f
                drawCircle(
                    color = Color(0xFFE53935),
                    radius = radius,
                    center = Offset(cx, cy),
                    style = Stroke(width = w * 0.09f)
                )
                val delta = radius * 0.68f
                drawLine(
                    color = Color(0xFFE53935),
                    start = Offset(cx - delta, cy - delta),
                    end = Offset(cx + delta, cy + delta),
                    strokeWidth = w * 0.09f,
                    cap = StrokeCap.Round
                )
            }

            "iman_allah" -> {
                drawCircle(color = Color(0xFF43A047).copy(alpha = 0.25f), radius = w * 0.44f, center = Offset(cx, cy))
                drawCircle(color = Color(0xFFFFD54F), radius = w * 0.36f, center = Offset(cx, cy), style = Stroke(width = w * 0.06f))
                drawCircle(color = Color(0xFFFFCA28), radius = w * 0.14f, center = Offset(cx, cy))
            }
            "iman_angels" -> {
                drawCircle(color = Color(0xFFE1F5FE), radius = w * 0.34f, center = Offset(cx, cy), style = Stroke(width = w * 0.05f))
                drawRoundRect(color = Color(0xFF81D4FA), topLeft = Offset(cx - w * 0.34f, cy - h * 0.08f), size = Size(w * 0.26f, h * 0.16f), cornerRadius = CornerRadius(w * 0.08f, w * 0.08f))
                drawRoundRect(color = Color(0xFF81D4FA), topLeft = Offset(cx + w * 0.08f, cy - h * 0.08f), size = Size(w * 0.26f, h * 0.16f), cornerRadius = CornerRadius(w * 0.08f, w * 0.08f))
                drawCircle(color = Color(0xFFFFF59D), radius = w * 0.12f, center = Offset(cx, cy))
            }
            "iman_books" -> {
                drawRoundRect(color = Color(0xFF2E7D32), topLeft = Offset(w * 0.16f, h * 0.22f), size = Size(w * 0.68f, h * 0.56f), cornerRadius = CornerRadius(w * 0.06f, w * 0.06f))
                drawRoundRect(color = Color(0xFFFFF8E1), topLeft = Offset(w * 0.22f, h * 0.28f), size = Size(w * 0.26f, h * 0.44f), cornerRadius = CornerRadius(w * 0.03f, w * 0.03f))
                drawRoundRect(color = Color(0xFFFFF8E1), topLeft = Offset(w * 0.52f, h * 0.28f), size = Size(w * 0.26f, h * 0.44f), cornerRadius = CornerRadius(w * 0.03f, w * 0.03f))
                drawRect(color = Color(0xFFFFCA28), topLeft = Offset(w * 0.48f, h * 0.24f), size = Size(w * 0.04f, h * 0.52f))
            }
            "iman_messengers" -> {
                drawCircle(color = Color(0xFF26A69A), radius = w * 0.34f, center = Offset(cx, cy))
                drawRoundRect(color = Color(0xFFFFE082), topLeft = Offset(cx - w * 0.14f, h * 0.26f), size = Size(w * 0.28f, h * 0.48f), cornerRadius = CornerRadius(w * 0.14f, w * 0.14f))
                drawCircle(color = Color.White, radius = w * 0.08f, center = Offset(cx, h * 0.40f))
            }
            "iman_last_day" -> {
                drawCircle(color = Color(0xFFFFB300), radius = w * 0.24f, center = Offset(cx, cy))
                drawCircle(color = Color(0xFF3949AB), radius = w * 0.38f, center = Offset(cx, cy), style = Stroke(width = w * 0.06f))
            }
            "iman_qadar" -> {
                drawRoundRect(color = Color(0xFF5E35B1), topLeft = Offset(w * 0.20f, h * 0.18f), size = Size(w * 0.60f, h * 0.64f), cornerRadius = CornerRadius(w * 0.08f, w * 0.08f))
                drawLine(color = Color(0xFFFFD54F), start = Offset(w * 0.30f, h * 0.36f), end = Offset(w * 0.70f, h * 0.36f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
                drawLine(color = Color(0xFFFFD54F), start = Offset(w * 0.30f, h * 0.52f), end = Offset(w * 0.70f, h * 0.52f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
                drawLine(color = Color(0xFFFFD54F), start = Offset(w * 0.30f, h * 0.68f), end = Offset(w * 0.56f, h * 0.68f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
            }
            "pillar_hajj" -> {
                // pillar_hajj — Stylized flat Kaaba
                drawRoundRect(
                    color = Color(0xFFB0BEC5),
                    topLeft = Offset(w * 0.14f, h * 0.80f),
                    size = Size(w * 0.72f, h * 0.09f),
                    cornerRadius = CornerRadius(h * 0.03f, h * 0.03f)
                )
                // Main black cube body
                drawRoundRect(
                    color = Color(0xFF212121),
                    topLeft = Offset(w * 0.18f, h * 0.18f),
                    size = Size(w * 0.64f, h * 0.64f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
                // Gold top trim
                drawRect(
                    color = Color(0xFFFFD54F),
                    topLeft = Offset(w * 0.18f, h * 0.22f),
                    size = Size(w * 0.64f, h * 0.045f)
                )
                // Gold Hizam belt
                drawRect(
                    color = Color(0xFFFFC107),
                    topLeft = Offset(w * 0.18f, h * 0.34f),
                    size = Size(w * 0.64f, h * 0.09f)
                )
                // Gold Kaaba Door
                drawRoundRect(
                    color = Color(0xFFFFB300),
                    topLeft = Offset(w * 0.29f, h * 0.50f),
                    size = Size(w * 0.16f, h * 0.28f),
                    cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
                )
                // Subtle gray facade highlight
                drawRect(
                    color = Color(0xFF37474F),
                    topLeft = Offset(w * 0.60f, h * 0.45f),
                    size = Size(w * 0.22f, h * 0.36f)
                )
            }
            else -> {
                val sqSize = w * 0.56f
                val sqTopLeft = Offset(cx - sqSize / 2f, cy - sqSize / 2f)
                drawRoundRect(
                    color = Color(0xFFFFCA28),
                    topLeft = sqTopLeft,
                    size = Size(sqSize, sqSize),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                )
                rotate(45f, pivot = Offset(cx, cy)) {
                    drawRoundRect(
                        color = Color(0xFF26A69A),
                        topLeft = sqTopLeft,
                        size = Size(sqSize, sqSize),
                        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                    )
                }
            }
        }
    }
}

@Composable
fun PillarDetailReaderView(
    pillar: IslamPillarEntry,
    index: Int,
    totalCount: Int,
    digitType: String = "western",
    sectionTitle: String = "أركان الإسلام",
    heroColor: Color = Color(0xFF0277BD),
    onSpeakText: (String) -> Unit = {},
    onStopSpeaking: () -> Unit = {},
    onPrevious: (() -> Unit)? = null,
    onNext: (() -> Unit)? = null,
    onBackToList: () -> Unit,
    allPillars: List<IslamPillarEntry> = listOf(pillar),
    appPreferences: AppPreferences? = null,
    readerController: BackgroundReaderController? = null,
    modifier: Modifier = Modifier
) {
    val queueItems = remember(allPillars, sectionTitle) {
        allPillars.toPillarReaderItems(sectionTitle)
    }
    if (appPreferences != null && readerController != null) {
        val currentIdx = index.coerceIn(0, (queueItems.size - 1).coerceAtLeast(0))
        val selectedFontId by appPreferences.readerFontFamily.collectAsStateWithLifecycle()
        val fontSizeDelta by appPreferences.readerFontSizeDelta.collectAsStateWithLifecycle()
        val playbackState by readerController.state.collectAsStateWithLifecycle()
        val fontFamily = remember(selectedFontId) { ReaderFontsCatalog.resolveFontFamily(selectedFontId) }
        val currentQueueItem = queueItems.getOrNull(currentIdx)
        val isPlayingThis = playbackState.isPlaying && playbackState.currentItem?.id == currentQueueItem?.id
        val sharePayload = currentQueueItem?.sharePayload
            ?: "${pillar.titleAr}\n${pillar.subtitleAr}\n\n${pillar.definitionAr}\n\nالأدلة:\n${pillar.evidenceAr}\n\nالأركان والشروط:\n${pillar.conditionsAndPillarsAr}\n\nالتوجيه العملي:\n${pillar.practicalGuidanceAr}"

        FullScreenArticleModalReader(
            titleAr = pillar.titleAr,
            subtitleAr = DigitFormatter.format("${pillar.subtitleAr} • الركن ${index + 1} من $totalCount", digitType),
            badgeAr = sectionTitle,
            bodyAr = pillar.definitionAr,
            sections = listOfNotNull(
                pillar.evidenceAr.takeIf { it.isNotBlank() }?.let {
                    ArticleDetailSection("الأدلة من القرآن والسنة", it, highlightAccent = true)
                },
                pillar.conditionsAndPillarsAr.takeIf { it.isNotBlank() }?.let {
                    ArticleDetailSection("الأركان والشروط والأحكام", it, highlightAccent = false)
                },
                pillar.practicalGuidanceAr.takeIf { it.isNotBlank() }?.let {
                    ArticleDetailSection("التطبيق والتوجيه العملي", it, highlightAccent = false)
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
            onPrevious = onPrevious,
            onNext = onNext,
            previousLabel = "الركن السابق",
            nextLabel = "الركن التالي",
            onLaunchAudioPlayer = null,
            onBack = {
                onStopSpeaking()
                onBackToList()
            },
            testTagPrefix = "pillar_${pillar.id}"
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

    LaunchedEffect(pillar.id) {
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

    val accentBlue = heroColor
    val bodyTextSize = (15 + fontSizeDelta).sp
    val bodyLineHeight = (25 + fontSizeDelta * 2).sp

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("pillar_detail_reader_view")
    ) {
        ReaderTopHeader(
            sectionTitle = sectionTitle,
            counterLabel = DigitFormatter.format("الركن ${index + 1} من $totalCount", digitType),
            accentColor = Color(0xFF5FA8F5),
            onDecreaseFont = { if (fontSizeDelta > -3) fontSizeDelta-- },
            onIncreaseFont = { if (fontSizeDelta < 8) fontSizeDelta++ },
            onBack = {
                onStopSpeaking()
                onBackToList()
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Card matching blue pillar styling
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = accentBlue)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PillarIllustrationIcon(pillarId = pillar.id)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = DigitFormatter.format("الركن رقم ${pillar.orderNumber}", digitType),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            text = pillar.titleAr,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            textAlign = TextAlign.End
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = DigitFormatter.format(pillar.subtitleAr, digitType),
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.92f),
                            textAlign = TextAlign.End
                        )
                    }
                }
            }

            // (Direct unified reader is active when appPreferences and readerController are present)

            ReaderActionButtonsRow(
                isSpeaking = isSpeaking,
                copiedNotice = copiedNotice,
                onToggleSpeak = {
                    if (readerController != null) {
                        val idx = index.coerceIn(0, (queueItems.size - 1).coerceAtLeast(0))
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
                        onSpeakText("${pillar.titleAr}. ${pillar.definitionAr}. ${pillar.conditionsAndPillarsAr}")
                        isSpeaking = true
                    }
                },
                onCopy = {
                    val payload = DigitFormatter.format(
                        "${pillar.titleAr}\n${pillar.subtitleAr}\n\n${pillar.definitionAr}\n\nالأدلة:\n${pillar.evidenceAr}\n\nالأركان والشروط:\n${pillar.conditionsAndPillarsAr}\n\nالتوجيه العملي:\n${pillar.practicalGuidanceAr}",
                        digitType
                    )
                    clipboardManager.setText(AnnotatedString(payload))
                    copiedNotice = true
                },
                onShare = {
                    val payload = DigitFormatter.format(
                        "${pillar.titleAr} (${pillar.subtitleAr})\n\n${pillar.definitionAr}\n\nالأدلة:\n${pillar.evidenceAr}",
                        digitType
                    )
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, pillar.titleAr)
                        putExtra(Intent.EXTRA_TEXT, payload)
                    }
                    context.startActivity(Intent.createChooser(intent, "مشاركة ${pillar.titleAr}"))
                }
            )

            DetailInfoCard("التعريف والبيان", pillar.definitionAr, Icons.Filled.MenuBook, GoldAccent, bodyTextSize, bodyLineHeight, digitType)
            DetailInfoCard("الأدلة من القرآن والسنة", pillar.evidenceAr, Icons.Filled.Verified, Color(0xFF5FA8F5), bodyTextSize, bodyLineHeight, digitType)
            DetailInfoCard("الأركان والشروط والأحكام", pillar.conditionsAndPillarsAr, Icons.Filled.Checklist, EmeraldLight, bodyTextSize, bodyLineHeight, digitType)
            DetailInfoCard("التطبيق والتوجيه العملي", pillar.practicalGuidanceAr, Icons.Filled.Lightbulb, GoldAccent, bodyTextSize, bodyLineHeight, digitType)

            Spacer(modifier = Modifier.height(6.dp))
        }

        ReaderBottomNavigationBar(
            previousLabel = "الركن السابق",
            nextLabel = "الركن التالي",
            onPrevious = onPrevious,
            onNext = onNext
        )
    }
}

@Composable
fun PrayerDetailReaderView(
    prayer: PrayerDefinitionEntry,
    index: Int,
    totalCount: Int,
    digitType: String = "western",
    onSpeakText: (String) -> Unit = {},
    onStopSpeaking: () -> Unit = {},
    onPrevious: (() -> Unit)? = null,
    onNext: (() -> Unit)? = null,
    onBackToList: () -> Unit,
    allPrayers: List<PrayerDefinitionEntry> = listOf(prayer),
    appPreferences: AppPreferences? = null,
    readerController: BackgroundReaderController? = null,
    modifier: Modifier = Modifier
) {
    val queueItems = remember(allPrayers) {
        allPrayers.toPrayerDefReaderItems()
    }
    if (appPreferences != null && readerController != null) {
        val currentIdx = index.coerceIn(0, (queueItems.size - 1).coerceAtLeast(0))
        val selectedFontId by appPreferences.readerFontFamily.collectAsStateWithLifecycle()
        val fontSizeDelta by appPreferences.readerFontSizeDelta.collectAsStateWithLifecycle()
        val playbackState by readerController.state.collectAsStateWithLifecycle()
        val fontFamily = remember(selectedFontId) { ReaderFontsCatalog.resolveFontFamily(selectedFontId) }
        val currentQueueItem = queueItems.getOrNull(currentIdx)
        val isPlayingThis = playbackState.isPlaying && playbackState.currentItem?.id == currentQueueItem?.id
        val sharePayload = currentQueueItem?.sharePayload
            ?: "${prayer.titleAr}\nالحكم: ${prayer.rulingAr}\nالركعات: ${prayer.rakaatAr}\n\n${prayer.definitionAndVirtueAr}\n\nكيفية الأداء:\n${prayer.howToPerformAr}\n\nالدعاء المأثور:\n${prayer.specialSupplicationAr}"

        FullScreenArticleModalReader(
            titleAr = prayer.titleAr,
            subtitleAr = DigitFormatter.format("${prayer.rulingAr} • ${prayer.rakaatAr} • ${prayer.timeAr}", digitType),
            badgeAr = DigitFormatter.format("صلاة ${index + 1} من $totalCount", digitType),
            bodyAr = prayer.definitionAndVirtueAr,
            sections = listOfNotNull(
                prayer.howToPerformAr.takeIf { it.isNotBlank() }?.let {
                    ArticleDetailSection("كيفية أداء الصلاة خطوة بخطوة", it, highlightAccent = true)
                },
                prayer.specialSupplicationAr.takeIf { it.isNotBlank() }?.let {
                    ArticleDetailSection("الدعاء والذكر المأثور", it, highlightAccent = false)
                },
                prayer.sourceAr.takeIf { it.isNotBlank() }?.let {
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
            onPrevious = onPrevious,
            onNext = onNext,
            previousLabel = "الصلاة السابقة",
            nextLabel = "الصلاة التالية",
            onLaunchAudioPlayer = null,
            onBack = {
                onStopSpeaking()
                onBackToList()
            },
            testTagPrefix = "prayer_${prayer.id}"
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

    LaunchedEffect(prayer.id) {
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

    val accentBlue = Color(0xFF5FA8F5)
    val bodyTextSize = (15 + fontSizeDelta).sp
    val bodyLineHeight = (25 + fontSizeDelta * 2).sp

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("prayer_detail_reader_view")
    ) {
        ReaderTopHeader(
            sectionTitle = "الصلوات",
            counterLabel = DigitFormatter.format("صلاة ${index + 1} من $totalCount", digitType),
            accentColor = accentBlue,
            onDecreaseFont = { if (fontSizeDelta > -3) fontSizeDelta-- },
            onIncreaseFont = { if (fontSizeDelta < 8) fontSizeDelta++ },
            onBack = {
                onStopSpeaking()
                onBackToList()
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1B1E)),
                border = BorderStroke(1.dp, accentBlue.copy(alpha = 0.45f))
            ) {
                Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = accentBlue.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = DigitFormatter.format(prayer.rulingAr, digitType),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentBlue,
                                textAlign = TextAlign.End,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = prayer.titleAr,
                            fontSize = (20 + fontSizeDelta.coerceAtMost(4)).sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = DigitFormatter.format("عدد الركعات: ${prayer.rakaatAr}", digitType),
                            fontSize = 13.sp,
                            color = GoldAccent,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = DigitFormatter.format("الوقت: ${prayer.timeAr}", digitType),
                            fontSize = 12.sp,
                            color = Color(0xFFBDBDBD),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(8.dp)
                            .fillMaxHeight()
                            .background(accentBlue)
                    )
                }
            }

            // (Direct unified reader is active when appPreferences and readerController are present)

            ReaderActionButtonsRow(
                isSpeaking = isSpeaking,
                copiedNotice = copiedNotice,
                onToggleSpeak = {
                    if (readerController != null) {
                        val idx = index.coerceIn(0, (queueItems.size - 1).coerceAtLeast(0))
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
                        onSpeakText("${prayer.titleAr}. ${prayer.definitionAndVirtueAr}. كيفية أدائها: ${prayer.howToPerformAr}")
                        isSpeaking = true
                    }
                },
                onCopy = {
                    val payload = DigitFormatter.format(
                        "${prayer.titleAr}\nالحكم: ${prayer.rulingAr}\nالركعات: ${prayer.rakaatAr}\nالوقت: ${prayer.timeAr}\n\nالتعريف والفضل:\n${prayer.definitionAndVirtueAr}\n\nكيفية الأداء:\n${prayer.howToPerformAr}\n\nالأذكار والأدعية:\n${prayer.specialSupplicationAr}\n\nالمصدر: ${prayer.sourceAr}",
                        digitType
                    )
                    clipboardManager.setText(AnnotatedString(payload))
                    copiedNotice = true
                },
                onShare = {
                    val payload = DigitFormatter.format(
                        "${prayer.titleAr}\nالحكم: ${prayer.rulingAr}\nالركعات: ${prayer.rakaatAr}\n\n${prayer.definitionAndVirtueAr}\n\nكيفية الأداء:\n${prayer.howToPerformAr}",
                        digitType
                    )
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, prayer.titleAr)
                        putExtra(Intent.EXTRA_TEXT, payload)
                    }
                    context.startActivity(Intent.createChooser(intent, "مشاركة ${prayer.titleAr}"))
                }
            )

            DetailInfoCard("التعريف والفضل", prayer.definitionAndVirtueAr, Icons.Filled.AutoAwesome, GoldAccent, bodyTextSize, bodyLineHeight, digitType)
            DetailInfoCard("كيفية أداء الصلاة خطوة بخطوة", prayer.howToPerformAr, Icons.Filled.FormatListNumbered, EmeraldLight, bodyTextSize, bodyLineHeight, digitType)
            DetailInfoCard("الدعاء والذكر المأثور", prayer.specialSupplicationAr, Icons.Filled.Favorite, accentBlue, bodyTextSize, bodyLineHeight, digitType)

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            ) {
                Text(
                    text = DigitFormatter.format("المصدر: ${prayer.sourceAr}", digitType),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
        }

        ReaderBottomNavigationBar(
            previousLabel = "الصلاة السابقة",
            nextLabel = "الصلاة التالية",
            onPrevious = onPrevious,
            onNext = onNext
        )
    }
}

@Composable
private fun ReaderTopHeader(
    sectionTitle: String,
    counterLabel: String,
    accentColor: Color,
    onDecreaseFont: () -> Unit,
    onIncreaseFont: () -> Unit,
    onBack: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("pillar_prayer_reader_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "العودة للقائمة",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(
                    onClick = onDecreaseFont,
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.testTag("pillar_prayer_font_decrease")
                ) {
                    Text("A-", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    onClick = onIncreaseFont,
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.testTag("pillar_prayer_font_increase")
                ) {
                    Text("A+", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(text = sectionTitle, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = accentColor)
                Text(text = counterLabel, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ReaderActionButtonsRow(
    isSpeaking: Boolean,
    copiedNotice: Boolean,
    onToggleSpeak: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(
            onClick = onToggleSpeak,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("pillar_prayer_speak_button")
        ) {
            Icon(
                imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.Filled.VolumeUp,
                contentDescription = if (isSpeaking) "إيقاف القراءة" else "استماع",
                tint = if (isSpeaking) MaterialTheme.colorScheme.error else GoldAccent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(if (isSpeaking) "إيقاف" else "استماع", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = onCopy,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("pillar_prayer_copy_button")
        ) {
            Icon(
                imageVector = if (copiedNotice) Icons.Filled.Check else Icons.Filled.ContentCopy,
                contentDescription = "نسخ",
                tint = if (copiedNotice) EmeraldLight else Color(0xFF5FA8F5),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(if (copiedNotice) "تم النسخ" else "نسخ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = onShare,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("pillar_prayer_share_button")
        ) {
            Icon(
                imageVector = Icons.Filled.Share,
                contentDescription = "مشاركة",
                tint = EmeraldLight,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("مشاركة", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun DetailInfoCard(
    heading: String,
    bodyText: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tintColor: Color,
    bodyFontSize: androidx.compose.ui.unit.TextUnit,
    bodyLineHeight: androidx.compose.ui.unit.TextUnit,
    digitType: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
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
                Text(text = heading, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = tintColor)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(imageVector = icon, contentDescription = null, tint = tintColor, modifier = Modifier.size(18.dp))
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
            Text(
                text = DigitFormatter.format(bodyText, digitType),
                fontSize = bodyFontSize,
                lineHeight = bodyLineHeight,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ReaderBottomNavigationBar(
    previousLabel: String,
    nextLabel: String,
    onPrevious: (() -> Unit)?,
    onNext: (() -> Unit)?
) {
    val accentBlue = Color(0xFF5FA8F5)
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
                onClick = { onNext?.invoke() },
                enabled = onNext != null,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("pillar_prayer_next_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(nextLabel, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = { onPrevious?.invoke() },
                enabled = onPrevious != null,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("pillar_prayer_prev_button")
            ) {
                Text(previousLabel, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
    }
}
