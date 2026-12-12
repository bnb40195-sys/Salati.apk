package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppPreferences
import com.example.data.local.SunnahDataset
import com.example.data.models.Hadith
import com.example.data.models.ReaderContentDomain
import com.example.data.models.ReaderFontsCatalog
import com.example.data.models.ReaderVoicesCatalog
import com.example.data.models.toHadithReaderItems
import com.example.data.services.BackgroundReaderController
import com.example.data.services.BackgroundReaderUiState
import com.example.ui.components.FontSelectorBottomSheet
import com.example.ui.components.Image1CardActionHeader
import com.example.ui.components.Image1CardSurface
import com.example.ui.components.ReaderFontAndZoomToolbar
import com.example.ui.components.UnifiedContentReaderScreen
import com.example.ui.components.VoiceSelectorBottomSheet
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SunnahScreen(
    hadiths: List<Hadith>,
    onSpeakHadith: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    isSpeaking: Boolean,
    onBack: () -> Unit,
    appPreferences: AppPreferences? = null,
    readerController: BackgroundReaderController? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedBook by remember { mutableStateOf("الكل") }
    var selectedChapter by remember { mutableStateOf("الكل") }
    var currentlyPlayingHadithId by remember { mutableStateOf<Int?>(null) }
    var copiedHadithId by remember { mutableStateOf<Int?>(null) }
    var randomHadith by remember { mutableStateOf<Hadith?>(null) }
    var showRandomDialog by remember { mutableStateOf(false) }
    var directReaderStartIndex by remember { mutableStateOf<Int?>(null) }
    var showVoiceSheet by remember { mutableStateOf(false) }
    var showFontSheet by remember { mutableStateOf(false) }

    var localFontId by remember { mutableStateOf(ReaderFontsCatalog.DEFAULT_FONT_ID) }
    var localFontDelta by remember { mutableIntStateOf(0) }

    val selectedFontId by (appPreferences?.readerFontFamily ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(ReaderFontsCatalog.DEFAULT_FONT_ID)
    }).collectAsStateWithLifecycle()
    val prefFontSizeDelta by (appPreferences?.readerFontSizeDelta ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(0)
    }).collectAsStateWithLifecycle()
    val selectedVoiceId by (appPreferences?.readerVoiceId ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(ReaderVoicesCatalog.DEFAULT_VOICE_ID)
    }).collectAsStateWithLifecycle()
    val playbackState by (readerController?.state ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(BackgroundReaderUiState())
    }).collectAsStateWithLifecycle()

    val effectiveFontId = if (appPreferences != null) selectedFontId else localFontId
    val effectiveFontDelta = if (appPreferences != null) prefFontSizeDelta else localFontDelta
    val readerFontFamily = remember(effectiveFontId) { ReaderFontsCatalog.resolveFontFamily(effectiveFontId) }
    val activeVoice = remember(selectedVoiceId) {
        ReaderVoicesCatalog.resolveEffectiveVoiceForItem(
            voiceId = selectedVoiceId,
            item = com.example.data.models.ReaderPlayableItem(
                id = "sunnah_probe",
                domain = ReaderContentDomain.ISLAMIC_INFO,
                categoryTitleAr = "السنة النبوية",
                textAr = ""
            )
        )
    }

    LaunchedEffect(isSpeaking) {
        if (!isSpeaking) {
            currentlyPlayingHadithId = null
        }
    }

    // Hadith of the Day (day-based deterministic selection)
    val hadithOfTheDay = remember(hadiths) {
        if (hadiths.isEmpty()) null
        else {
            val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
            hadiths[dayOfYear % hadiths.size]
        }
    }

    // Filtered list
    val filteredHadiths = remember(hadiths, searchQuery, selectedBook, selectedChapter) {
        hadiths.filter { h ->
            val matchesBook = selectedBook == "الكل" || h.bookAr == selectedBook
            val matchesChapter = selectedChapter == "الكل" || h.chapterAr == selectedChapter
            val matchesQuery = searchQuery.isBlank() ||
                h.textAr.contains(searchQuery, ignoreCase = true) ||
                h.narratorAr.contains(searchQuery, ignoreCase = true) ||
                h.explanationAr.contains(searchQuery, ignoreCase = true) ||
                h.chapterAr.contains(searchQuery, ignoreCase = true) ||
                h.bookAr.contains(searchQuery, ignoreCase = true)
            matchesBook && matchesChapter && matchesQuery
        }
    }

    val hadithReaderQueue = remember(filteredHadiths) {
        filteredHadiths.toHadithReaderItems()
    }

    if (directReaderStartIndex != null && appPreferences != null && readerController != null && hadithReaderQueue.isNotEmpty()) {
        UnifiedContentReaderScreen(
            items = hadithReaderQueue,
            initialIndex = directReaderStartIndex!!.coerceIn(0, hadithReaderQueue.lastIndex),
            appPreferences = appPreferences,
            readerController = readerController,
            onBack = { directReaderStartIndex = null },
            modifier = modifier
        )
        return
    }

    val launchFullscreenAt: (Int) -> Unit = { idx ->
        if (appPreferences != null && readerController != null && hadithReaderQueue.isNotEmpty()) {
            onStopSpeaking()
            currentlyPlayingHadithId = null
            val safeIdx = idx.coerceIn(0, hadithReaderQueue.lastIndex)
            appPreferences.setReaderImmersiveMode(true)
            readerController.openQueue(hadithReaderQueue, safeIdx, autoPlay = true)
            directReaderStartIndex = safeIdx
        }
    }

    val increaseFont: () -> Unit = {
        if (appPreferences != null) {
            appPreferences.setReaderFontSizeDelta(effectiveFontDelta + 2)
        } else {
            localFontDelta = (localFontDelta + 2).coerceIn(-4, 12)
        }
    }

    val decreaseFont: () -> Unit = {
        if (appPreferences != null) {
            appPreferences.setReaderFontSizeDelta(effectiveFontDelta - 2)
        } else {
            localFontDelta = (localFontDelta - 2).coerceIn(-4, 12)
        }
    }

    Column(
        modifier = modifier
            .testTag("sunnah_screen")
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_back_sunnah")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "الرجوع")
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "السنة النبوية الشريفة",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent
                        )
                        Text(
                            text = "الأربعون النووية وصحيح البخاري ومسلم ورياض الصالحين",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Random Hadith Button
                    IconButton(
                        onClick = {
                            if (hadiths.isNotEmpty()) {
                                randomHadith = hadiths.random()
                                showRandomDialog = true
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .background(GoldAccent.copy(alpha = 0.15f), CircleShape)
                            .testTag("btn_random_hadith")
                    ) {
                        Icon(
                            Icons.Filled.Casino,
                            contentDescription = "حديث عشوائي",
                            tint = GoldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("search_hadith_input"),
                    placeholder = { Text("ابحث في المتن، الراوي، الشرح، الموضوع...", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = GoldAccent) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Clear, contentDescription = "مسح")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Book Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SunnahDataset.collections.forEach { book ->
                        val isSelected = selectedBook == book
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedBook = book },
                            label = {
                                Text(
                                    text = book,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldAccent.copy(alpha = 0.22f),
                                selectedLabelColor = MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Topic / Chapter Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SunnahDataset.chapters.forEach { chapter ->
                        val isSelected = selectedChapter == chapter
                        Surface(
                            onClick = { selectedChapter = chapter },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = chapter,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                ReaderFontAndZoomToolbar(
                    selectedFontId = effectiveFontId,
                    fontSizeDelta = effectiveFontDelta,
                    activeVoiceNameAr = activeVoice.shortChipNameAr,
                    onOpenFontSheet = { showFontSheet = true },
                    onIncreaseFont = increaseFont,
                    onDecreaseFont = decreaseFont,
                    onOpenVoiceSheet = if (appPreferences != null) ({ showVoiceSheet = true }) else null
                )
            }
        }

        // Main List Content
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            // Hadith of the Day Banner (if no search or specific filter is active)
            if (searchQuery.isBlank() && selectedBook == "الكل" && selectedChapter == "الكل" && hadithOfTheDay != null) {
                item(key = "hadith_of_the_day") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.36f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFF231F18),
                                            Image1CardSurface
                                        )
                                    )
                                )
                                .padding(14.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = GoldAccent.copy(alpha = 0.18f)
                                    ) {
                                        Text(
                                            text = hadithOfTheDay.bookAr,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GoldAccent,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "حديث اليوم المبارك",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GoldAccent
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            Icons.Filled.Star,
                                            contentDescription = null,
                                            tint = GoldAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "عن ${hadithOfTheDay.narratorAr} قال: قال رسول الله ﷺ:",
                                    fontFamily = readerFontFamily,
                                    fontSize = 11.5.sp,
                                    color = Color.White.copy(alpha = 0.72f),
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = hadithOfTheDay.textAr,
                                    fontFamily = readerFontFamily,
                                    fontSize = (15 + effectiveFontDelta).coerceIn(13, 25).sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White,
                                    lineHeight = (24 + effectiveFontDelta).coerceIn(20, 38).sp,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                if (hadithOfTheDay.explanationAr.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "الفوائد: ${hadithOfTheDay.explanationAr}",
                                        fontFamily = readerFontFamily,
                                        fontSize = (11.5f + (effectiveFontDelta / 2f)).coerceIn(10f, 18f).sp,
                                        color = EmeraldLight,
                                        lineHeight = 18.sp,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Results count
            item(key = "sunnah_results_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isSpeaking) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    onStopSpeaking()
                                    currentlyPlayingHadithId = null
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Stop,
                                    contentDescription = "إيقاف الصوت",
                                    tint = EmeraldLight,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "جارٍ القراءة الصوتية...",
                                fontSize = 11.sp,
                                color = EmeraldLight,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    Text(
                        text = "الأحاديث النبوية (${filteredHadiths.size})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Image-1 Dark Actionable Hadith List Items
            itemsIndexed(filteredHadiths, key = { _, h -> h.id }) { idx, hadith ->
                val isPlayingInController = playbackState.isPlaying &&
                    playbackState.currentItem?.id == "hadith_${hadith.id}"
                val isThisPlaying = isPlayingInController || (isSpeaking && currentlyPlayingHadithId == hadith.id)

                val copyAndSharePayload = buildString {
                    append("عن ${hadith.narratorAr} قال: قال رسول الله ﷺ:\n\n«${hadith.textAr}»\n\n[المصدر: ${hadith.bookAr} - حكم الحديث: ${hadith.gradeAr}]")
                    if (hadith.explanationAr.isNotBlank()) {
                        append("\n\nالشرح والفوائد: ${hadith.explanationAr}")
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Image1CardSurface,
                    border = BorderStroke(
                        1.dp,
                        if (isThisPlaying) EmeraldLight.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.12f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hadith_card_${hadith.id}")
                ) {
                    Column(
                        modifier = Modifier
                            .padding(14.dp)
                            .animateContentSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Image 1 Top Action Header: Terracotta Play/Pause + Share + Copy + Book Badge
                        Image1CardActionHeader(
                            isPlaying = isThisPlaying,
                            isCopied = copiedHadithId == hadith.id,
                            onPlayPause = {
                                if (readerController != null && hadithReaderQueue.isNotEmpty()) {
                                    onStopSpeaking()
                                    currentlyPlayingHadithId = null
                                    if (isPlayingInController) {
                                        readerController.pause()
                                    } else {
                                        readerController.openQueue(hadithReaderQueue, idx, autoPlay = true)
                                    }
                                } else if (isThisPlaying) {
                                    onStopSpeaking()
                                    currentlyPlayingHadithId = null
                                } else {
                                    currentlyPlayingHadithId = hadith.id
                                    val fullSpeech = buildString {
                                        append("عن ${hadith.narratorAr} قال: قال رسول الله صلى الله عليه وسلم: ${hadith.textAr}")
                                        if (hadith.explanationAr.isNotBlank()) {
                                            append(". الشرح والفوائد: ${hadith.explanationAr}")
                                        }
                                    }
                                    onSpeakHadith(fullSpeech)
                                }
                            },
                            onShare = {
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, copyAndSharePayload)
                                    type = "text/plain"
                                }
                                try {
                                    context.startActivity(Intent.createChooser(sendIntent, "مشاركة الحديث الشريف"))
                                } catch (_: Exception) {
                                    Toast.makeText(context, "لا يوجد تطبيق متاح للمشاركة", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onCopy = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                val clip = ClipData.newPlainText("حديث نبوي", copyAndSharePayload)
                                cm?.setPrimaryClip(clip)
                                copiedHadithId = hadith.id
                            },
                            trailingBadgeText = hadith.bookAr
                        )

                        // Chapter & Grade Tags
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
                                    text = hadith.gradeAr,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldAccent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White.copy(alpha = 0.08f)
                            ) {
                                Text(
                                    text = "${hadith.chapterAr} • #${hadith.id}",
                                    fontSize = 10.5.sp,
                                    color = Color.White.copy(alpha = 0.8f),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        // Narrator attribution
                        Text(
                            text = "عن ${hadith.narratorAr} قال: قال رسول الله ﷺ:",
                            fontFamily = readerFontFamily,
                            fontSize = (12.5f + (effectiveFontDelta / 3f)).coerceIn(11f, 18f).sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GoldAccent,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Hadith Matn (Text)
                        Text(
                            text = hadith.textAr,
                            fontFamily = readerFontFamily,
                            fontSize = (17 + effectiveFontDelta).coerceIn(13, 29).sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            lineHeight = (28 + effectiveFontDelta).coerceIn(22, 46).sp,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Explanation (Sharh) section
                        if (hadith.explanationAr.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.06f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "الشرح والفوائد التربوية",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldLight
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            Icons.Filled.Lightbulb,
                                            contentDescription = null,
                                            tint = GoldAccent,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Text(
                                        text = hadith.explanationAr,
                                        fontFamily = readerFontFamily,
                                        fontSize = (13f + (effectiveFontDelta * 0.7f)).coerceIn(11f, 22f).sp,
                                        color = Color.White.copy(alpha = 0.85f),
                                        lineHeight = (20f + effectiveFontDelta).coerceIn(17f, 32f).sp,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }

                        if (appPreferences != null && readerController != null) {
                            OutlinedButton(
                                onClick = { launchFullscreenAt(idx) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.White.copy(alpha = 0.05f),
                                    contentColor = Color.White
                                ),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 44.dp)
                                    .testTag("hadith_reader_btn_${hadith.id}")
                            ) {
                                Icon(Icons.Filled.OpenInFull, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("عرض الحديث في المشغل بالخلفيات", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showVoiceSheet && appPreferences != null) {
        VoiceSelectorBottomSheet(
            selectedVoiceId = activeVoice.id,
            playbackSpeed = playbackState.playbackSpeed,
            backgroundPlayEnabled = playbackState.backgroundPlayEnabled,
            digitType = "western",
            domain = ReaderContentDomain.ISLAMIC_INFO,
            isQuranContent = false,
            onSelectVoice = { id ->
                if (readerController != null) readerController.setVoice(id)
                else appPreferences.setReaderVoiceId(id)
            },
            onSelectSpeed = { s ->
                readerController?.setSpeed(s)
            },
            onToggleBackgroundPlay = { enabled ->
                readerController?.setBackgroundPlayEnabled(enabled)
            },
            onDismiss = { showVoiceSheet = false }
        )
    }

    if (showFontSheet) {
        FontSelectorBottomSheet(
            selectedFontId = effectiveFontId,
            onSelectFont = { fontId ->
                if (appPreferences != null) {
                    appPreferences.setReaderFontFamily(fontId)
                } else {
                    localFontId = fontId
                }
            },
            onDismiss = { showFontSheet = false }
        )
    }

    // Random Hadith Dialog
    if (showRandomDialog && randomHadith != null) {
        val h = randomHadith!!
        AlertDialog(
            onDismissRequest = { showRandomDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Casino, contentDescription = null, tint = GoldAccent)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("حديث نبوي كريم", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                ) {
                    Text(
                        text = "عن ${h.narratorAr} قال: قال رسول الله ﷺ:",
                        fontFamily = readerFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = h.textAr,
                        fontFamily = readerFontFamily,
                        fontSize = (15 + effectiveFontDelta.coerceIn(-2, 4)).sp,
                        lineHeight = 24.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (h.explanationAr.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = h.explanationAr,
                            fontFamily = readerFontFamily,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "[المصدر: ${h.bookAr} - ${h.gradeAr}]",
                        fontSize = 10.sp,
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val fullSpeech = buildString {
                            append("عن ${h.narratorAr} قال: قال رسول الله صلى الله عليه وسلم: ${h.textAr}")
                            if (h.explanationAr.isNotBlank()) {
                                append(". الشرح والفوائد: ${h.explanationAr}")
                            }
                        }
                        onSpeakHadith(fullSpeech)
                    }
                ) {
                    Icon(Icons.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("استماع")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRandomDialog = false }) {
                    Text("إغلاق")
                }
            }
        )
    }
}
