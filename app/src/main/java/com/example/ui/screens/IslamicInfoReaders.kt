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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppPreferences
import com.example.data.local.AsmaulHusnaEntry
import com.example.data.local.RuqyahEntry
import com.example.data.models.ReaderFontsCatalog
import com.example.data.models.toAsmaReaderItems
import com.example.data.models.toRuqyahReaderItems
import com.example.data.services.BackgroundReaderController
import com.example.data.services.DigitFormatter
import com.example.ui.components.ArticleDetailSection
import com.example.ui.components.FullScreenArticleModalReader
import com.example.ui.components.UnifiedContentReaderScreen
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

@Composable
fun AsmaulHusnaDetailReaderView(
    entry: AsmaulHusnaEntry,
    index: Int,
    totalCount: Int,
    digitType: String = "western",
    onSpeakText: (String) -> Unit = {},
    onStopSpeaking: () -> Unit = {},
    onPrevious: (() -> Unit)? = null,
    onNext: (() -> Unit)? = null,
    onBackToList: () -> Unit,
    allEntries: List<AsmaulHusnaEntry> = listOf(entry),
    appPreferences: AppPreferences? = null,
    readerController: BackgroundReaderController? = null,
    modifier: Modifier = Modifier
) {
    val queueItems = remember(allEntries) { allEntries.toAsmaReaderItems() }
    if (appPreferences != null && readerController != null) {
        val currentIdx = index.coerceIn(0, (queueItems.size - 1).coerceAtLeast(0))
        val selectedFontId by appPreferences.readerFontFamily.collectAsStateWithLifecycle()
        val fontSizeDelta by appPreferences.readerFontSizeDelta.collectAsStateWithLifecycle()
        val playbackState by readerController.state.collectAsStateWithLifecycle()
        val fontFamily = remember(selectedFontId) { ReaderFontsCatalog.resolveFontFamily(selectedFontId) }
        val currentQueueItem = queueItems.getOrNull(currentIdx)
        val isPlayingThis = playbackState.isPlaying && playbackState.currentItem?.id == currentQueueItem?.id
        val sharePayload = currentQueueItem?.sharePayload
            ?: "${entry.orderNumber}. ${entry.nameAr}\nالمعنى: ${entry.meaningAr}\n\n${entry.explanationAr}\n\nالدليل: ${entry.evidenceAr}\n\nثمرة الدعاء به:\n${entry.invocationBenefitAr}"

        FullScreenArticleModalReader(
            titleAr = entry.nameAr,
            subtitleAr = DigitFormatter.format("${entry.meaningAr} • الاسم ${entry.orderNumber} من $totalCount", digitType),
            badgeAr = "أسماء الله الحسنى",
            bodyAr = entry.explanationAr,
            sections = listOfNotNull(
                entry.evidenceAr.takeIf { it.isNotBlank() }?.let {
                    ArticleDetailSection("الدليل من القرآن والسنة", it, highlightAccent = true)
                },
                entry.invocationBenefitAr.takeIf { it.isNotBlank() }?.let {
                    ArticleDetailSection("ثمرة الإيمان والدعاء بهذا الاسم", it, highlightAccent = false)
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
            previousLabel = "الاسم السابق",
            nextLabel = "الاسم التالي",
            onLaunchAudioPlayer = null,
            onBack = {
                onStopSpeaking()
                onBackToList()
            },
            testTagPrefix = "asma_${entry.id}"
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

    LaunchedEffect(entry.id) {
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
    val bodyLineHeight = (25 + fontSizeDelta * 2).sp

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("asmaul_husna_reader_view")
    ) {
        IslamicReaderHeader(
            sectionTitle = "أسماء الله الحسنى",
            counterLabel = DigitFormatter.format("الاسم ${entry.orderNumber} من $totalCount", digitType),
            accentColor = GoldAccent,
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
            // Emerald-Gold Hero Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0A332A), Color(0xFF104F3E), Color(0xFF166953))
                            )
                        )
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = GoldAccent,
                        contentColor = Color(0xFF0A261E)
                    ) {
                        Text(
                            text = DigitFormatter.format("الاسم رقم ${entry.orderNumber}", digitType),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }

                    Text(
                        text = entry.nameAr,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = entry.meaningAr,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = GoldAccent,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // (Direct unified reader is active when appPreferences and readerController are present)

            IslamicReaderActionsRow(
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
                        onSpeakText("${entry.nameAr}. ${entry.meaningAr}. ${entry.explanationAr}")
                        isSpeaking = true
                    }
                },
                onCopy = {
                    val payload = DigitFormatter.format(
                        "${entry.orderNumber}. ${entry.nameAr}\nالمعنى: ${entry.meaningAr}\n\nالشرح:\n${entry.explanationAr}\n\nالدليل: ${entry.evidenceAr}\n\nأثر الدعاء به:\n${entry.invocationBenefitAr}",
                        digitType
                    )
                    clipboardManager.setText(AnnotatedString(payload))
                    copiedNotice = true
                },
                onShare = {
                    val payload = DigitFormatter.format(
                        "من أسماء الله الحسنى: ${entry.nameAr}\n${entry.meaningAr}\n\n${entry.explanationAr}\n\n${entry.evidenceAr}",
                        digitType
                    )
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, entry.nameAr)
                        putExtra(Intent.EXTRA_TEXT, payload)
                    }
                    context.startActivity(Intent.createChooser(intent, "مشاركة ${entry.nameAr}"))
                }
            )

            IslamicDetailSectionCard(
                heading = "الشرح والبيان",
                bodyText = entry.explanationAr,
                icon = Icons.Filled.MenuBook,
                tintColor = GoldAccent,
                bodyFontSize = bodyTextSize,
                bodyLineHeight = bodyLineHeight,
                digitType = digitType
            )

            IslamicDetailSectionCard(
                heading = "الدليل من القرآن والسنة",
                bodyText = entry.evidenceAr,
                icon = Icons.Filled.Verified,
                tintColor = Color(0xFF5FA8F5),
                bodyFontSize = bodyTextSize,
                bodyLineHeight = bodyLineHeight,
                digitType = digitType
            )

            IslamicDetailSectionCard(
                heading = "ثمرة الإيمان والدعاء بهذا الاسم",
                bodyText = entry.invocationBenefitAr,
                icon = Icons.Filled.Favorite,
                tintColor = EmeraldLight,
                bodyFontSize = bodyTextSize,
                bodyLineHeight = bodyLineHeight,
                digitType = digitType
            )

            Spacer(modifier = Modifier.height(6.dp))
        }

        IslamicReaderBottomBar(
            previousLabel = "الاسم السابق",
            nextLabel = "الاسم التالي",
            onPrevious = onPrevious,
            onNext = onNext
        )
    }
}

@Composable
fun RuqyahDetailReaderView(
    entry: RuqyahEntry,
    index: Int,
    totalCount: Int,
    digitType: String = "western",
    onSpeakText: (String) -> Unit = {},
    onStopSpeaking: () -> Unit = {},
    onPrevious: (() -> Unit)? = null,
    onNext: (() -> Unit)? = null,
    onBackToList: () -> Unit,
    allEntries: List<RuqyahEntry> = listOf(entry),
    appPreferences: AppPreferences? = null,
    readerController: BackgroundReaderController? = null,
    modifier: Modifier = Modifier
) {
    val queueItems = remember(allEntries) { allEntries.toRuqyahReaderItems() }
    if (appPreferences != null && readerController != null) {
        val currentIdx = index.coerceIn(0, (queueItems.size - 1).coerceAtLeast(0))
        val selectedFontId by appPreferences.readerFontFamily.collectAsStateWithLifecycle()
        val fontSizeDelta by appPreferences.readerFontSizeDelta.collectAsStateWithLifecycle()
        val playbackState by readerController.state.collectAsStateWithLifecycle()
        val fontFamily = remember(selectedFontId) { ReaderFontsCatalog.resolveFontFamily(selectedFontId) }
        val currentQueueItem = queueItems.getOrNull(currentIdx)
        val isPlayingThis = playbackState.isPlaying && playbackState.currentItem?.id == currentQueueItem?.id
        val sharePayload = currentQueueItem?.sharePayload
            ?: "${entry.titleAr}\n\n${entry.textAr}\n\nالفائدة والمصدر:\n${entry.explanationAndBenefitAr} (${entry.sourceAr})"

        FullScreenArticleModalReader(
            titleAr = entry.titleAr,
            subtitleAr = DigitFormatter.format("${entry.categoryAr} • التكرار: ×${entry.repeatCount}", digitType),
            badgeAr = entry.sourceAr,
            bodyAr = entry.textAr,
            sections = listOfNotNull(
                entry.explanationAndBenefitAr.takeIf { it.isNotBlank() }?.let {
                    ArticleDetailSection("الفضل والفائدة والتوجيه", it, highlightAccent = true)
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
            previousLabel = "السابق",
            nextLabel = "التالي",
            onLaunchAudioPlayer = null,
            onBack = {
                onStopSpeaking()
                onBackToList()
            },
            testTagPrefix = "ruqyah_${entry.id}"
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
    var currentRepeat by remember(entry.id) { mutableStateOf(0) }
    val scrollState = rememberScrollState()

    LaunchedEffect(entry.id) {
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
            .testTag("ruqyah_detail_reader_view")
    ) {
        IslamicReaderHeader(
            sectionTitle = "الرقية الشرعية",
            counterLabel = DigitFormatter.format("${index + 1} من $totalCount", digitType),
            accentColor = EmeraldLight,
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
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, EmeraldLight.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = GoldAccent.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = DigitFormatter.format("التكرار: ${entry.repeatCount}", digitType),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EmeraldLight.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = entry.categoryAr,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldLight,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = entry.titleAr,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = DigitFormatter.format("المصدر: ${entry.sourceAr}", digitType),
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End
                    )
                }
            }

            // (Direct unified reader is active when appPreferences and readerController are present)

            IslamicReaderActionsRow(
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
                        onSpeakText(entry.textAr)
                        isSpeaking = true
                    }
                },
                onCopy = {
                    val payload = DigitFormatter.format(
                        "${entry.titleAr}\n\n${entry.textAr}\n\nالفائدة والمصدر:\n${entry.explanationAndBenefitAr} (${entry.sourceAr})",
                        digitType
                    )
                    clipboardManager.setText(AnnotatedString(payload))
                    copiedNotice = true
                },
                onShare = {
                    val payload = DigitFormatter.format(
                        "${entry.titleAr}\n\n${entry.textAr}\n\n${entry.sourceAr}",
                        digitType
                    )
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, entry.titleAr)
                        putExtra(Intent.EXTRA_TEXT, payload)
                    }
                    context.startActivity(Intent.createChooser(intent, "مشاركة ${entry.titleAr}"))
                }
            )

            IslamicDetailSectionCard(
                heading = "نص الرقية المبارك",
                bodyText = entry.textAr,
                icon = Icons.Filled.AutoAwesome,
                tintColor = GoldAccent,
                bodyFontSize = (bodyTextSize.value + 2).sp,
                bodyLineHeight = (bodyLineHeight.value + 3).sp,
                digitType = digitType
            )

            if (entry.repeatCount > 1) {
                val isCompleted = currentRepeat >= entry.repeatCount
                Surface(
                    onClick = { if (currentRepeat < entry.repeatCount) currentRepeat++ },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isCompleted) EmeraldLight.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, if (isCompleted) EmeraldLight else GoldAccent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isCompleted) "تم إكمال القراءة ✓" else "اضغط لاحتساب القراءة",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (isCompleted) EmeraldLight else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = DigitFormatter.format("$currentRepeat / ${entry.repeatCount}", digitType),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = GoldAccent
                        )
                    }
                }
            }

            IslamicDetailSectionCard(
                heading = "الفضل والفائدة والتوجيه",
                bodyText = entry.explanationAndBenefitAr,
                icon = Icons.Filled.Info,
                tintColor = EmeraldLight,
                bodyFontSize = bodyTextSize,
                bodyLineHeight = bodyLineHeight,
                digitType = digitType
            )

            Spacer(modifier = Modifier.height(6.dp))
        }

        IslamicReaderBottomBar(
            previousLabel = "السابق",
            nextLabel = "التالي",
            onPrevious = onPrevious,
            onNext = onNext
        )
    }
}

@Composable
private fun IslamicReaderHeader(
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
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "العودة",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(
                    onClick = onDecreaseFont,
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text("A-", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    onClick = onIncreaseFont,
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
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
                Text(text = sectionTitle, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = accentColor)
                Text(text = counterLabel, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun IslamicReaderActionsRow(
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
            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
        ) {
            Icon(
                imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.Filled.VolumeUp,
                contentDescription = if (isSpeaking) "إيقاف" else "استماع",
                tint = if (isSpeaking) MaterialTheme.colorScheme.error else GoldAccent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(if (isSpeaking) "إيقاف" else "استماع", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = onCopy,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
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
            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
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
private fun IslamicDetailSectionCard(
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
private fun IslamicReaderBottomBar(
    previousLabel: String,
    nextLabel: String,
    onPrevious: (() -> Unit)?,
    onNext: (() -> Unit)?
) {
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
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(nextLabel, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = { onPrevious?.invoke() },
                enabled = onPrevious != null,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
            ) {
                Text(previousLabel, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
    }
}
