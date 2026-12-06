package com.example.ui.screens

import android.os.Vibrator
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppPreferences
import com.example.data.models.DhikrItem
import com.example.data.models.ReaderContentDomain
import com.example.data.models.toReaderPlayableItems
import com.example.data.services.BackgroundReaderController
import com.example.data.services.DigitFormatter
import com.example.ui.components.UnifiedContentReaderScreen
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

enum class AthkarMainSide(val titleAr: String, val icon: String) {
    ATHKAR("الأذكار", "📿"),
    DUAS("الأدعية", "🤲"),
    HAJJ_UMRAH("الحج والعمرة", "🕋")
}

data class AthkarSubCategory(
    val id: String,
    val titleAr: String,
    val icon: String,
    val side: AthkarMainSide
)

@Composable
fun AthkarDuasScreen(
    adhkarList: List<DhikrItem>,
    initialCategory: String = "post_prayer",
    digitType: String = "western",
    hajjReadSteps: Set<Int> = emptySet(),
    umrahReadSteps: Set<Int> = emptySet(),
    lastHajjStep: Int = 1,
    lastUmrahStep: Int = 1,
    lastGuideType: String = "umrah",
    onMarkHajjStepRead: (Int) -> Unit = {},
    onMarkUmrahStepRead: (Int) -> Unit = {},
    onSpeakDhikr: (String) -> Unit = {},
    onStopSpeaking: () -> Unit = {},
    onBack: () -> Unit,
    appPreferences: AppPreferences? = null,
    readerController: BackgroundReaderController? = null,
    modifier: Modifier = Modifier
) {
    val allSubCategories = remember {
        listOf(
            // الأذكار
            AthkarSubCategory("post_prayer", "بعد الصلاة والأذان", "🕌", AthkarMainSide.ATHKAR),
            AthkarSubCategory("morning", "أذكار الصباح", "☀️", AthkarMainSide.ATHKAR),
            AthkarSubCategory("evening", "أذكار المساء", "🌙", AthkarMainSide.ATHKAR),
            AthkarSubCategory("sleep_adhkar", "أذكار النوم", "🛌", AthkarMainSide.ATHKAR),
            AthkarSubCategory("wakeup_adhkar", "أذكار الاستيقاظ", "🌅", AthkarMainSide.ATHKAR),
            AthkarSubCategory("adhan_adhkar", "أذكار الآذان", "📢", AthkarMainSide.ATHKAR),
            AthkarSubCategory("wudu_toilet", "الخلاء والوضوء", "🚿", AthkarMainSide.ATHKAR),
            AthkarSubCategory("home_mosque", "المنزل والمسجد", "🏠", AthkarMainSide.ATHKAR),
            AthkarSubCategory("prayer_pillars", "الصلاة والاستخارة والوتر", "🧎", AthkarMainSide.ATHKAR),
            AthkarSubCategory("food_travel_daily", "الطعام والسفر والمطر", "🍽️", AthkarMainSide.ATHKAR),
            AthkarSubCategory("sleep", "النوم والاستيقاظ (مجمعة)", "🛏️", AthkarMainSide.ATHKAR),
            AthkarSubCategory("mosque_wudu", "المسجد والوضوء (مجمعة)", "🕌", AthkarMainSide.ATHKAR),
            AthkarSubCategory("travel_home", "السفر والمنزل (مجمعة)", "🚗", AthkarMainSide.ATHKAR),
            AthkarSubCategory("salawat", "الصلاة على النبي ﷺ", "💚", AthkarMainSide.ATHKAR),
            AthkarSubCategory("tasbih_istighfar", "تسبيح واستغفار جامع", "📿", AthkarMainSide.ATHKAR),

            // الأدعية
            AthkarSubCategory("duas", "أدعية قرآنية جامعة", "📖", AthkarMainSide.DUAS),
            AthkarSubCategory("prophetic", "أدعية نبوية شريفة", "🕊️", AthkarMainSide.DUAS),
            AthkarSubCategory("distress_relief", "تفريج الهم والكرب", "🤲", AthkarMainSide.DUAS),
            AthkarSubCategory("healing_ruqyah", "الشفاء والرقية الشرعية", "🌿", AthkarMainSide.DUAS),
            AthkarSubCategory("parents_family", "الوالدين والذرية والبركة", "👨‍👩‍👧‍👦", AthkarMainSide.DUAS),
            AthkarSubCategory("forgiveness_repentance", "التوبة والاستغفار", "💫", AthkarMainSide.DUAS),
            AthkarSubCategory("friday_night", "يوم الجمعة وقيام الليل", "🌙", AthkarMainSide.DUAS)
        )
    }

    val initialFound = allSubCategories.find { it.id == initialCategory }
    var selectedSide by remember(initialCategory) {
        mutableStateOf(
            when (initialCategory) {
                "hajj_umrah" -> AthkarMainSide.HAJJ_UMRAH
                else -> initialFound?.side ?: AthkarMainSide.ATHKAR
            }
        )
    }
    var selectedCategoryId by remember(initialCategory) {
        mutableStateOf(initialFound?.id ?: "post_prayer")
    }
    var isReaderView by remember(initialCategory) {
        mutableStateOf(
            initialCategory != "post_prayer" &&
                initialCategory != "hajj_umrah" &&
                initialFound != null
        )
    }
    var showCardsListView by remember { mutableStateOf(false) }
    var selectedReaderIndex by remember { mutableStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    val countsMap = remember { mutableStateMapOf<String, Int>() }
    val context = LocalContext.current
    val vibrator = remember { context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as? Vibrator }
    val clipboardManager = LocalClipboardManager.current
    var copiedDhikrId by remember { mutableStateOf<String?>(null) }

    val athkarCategories = remember(allSubCategories) {
        allSubCategories.filter { it.side == AthkarMainSide.ATHKAR }
    }
    val duasCategories = remember(allSubCategories) {
        allSubCategories.filter { it.side == AthkarMainSide.DUAS }
    }
    val currentSideCategories = remember(selectedSide, athkarCategories, duasCategories) {
        when (selectedSide) {
            AthkarMainSide.ATHKAR -> athkarCategories
            AthkarMainSide.DUAS -> duasCategories
            AthkarMainSide.HAJJ_UMRAH -> emptyList()
        }
    }

    LaunchedEffect(selectedSide) {
        if (selectedSide != AthkarMainSide.HAJJ_UMRAH &&
            currentSideCategories.none { it.id == selectedCategoryId }
        ) {
            selectedCategoryId = currentSideCategories.firstOrNull()?.id ?: "post_prayer"
        }
    }

    val filteredList = remember(
        adhkarList,
        selectedCategoryId,
        searchQuery,
        selectedSide
    ) {
        when {
            selectedSide == AthkarMainSide.HAJJ_UMRAH -> emptyList()
            searchQuery.isNotBlank() -> {
                val q = searchQuery.trim()
                adhkarList.filter { it.textAr.contains(q) || it.benefitAr.contains(q) || it.sourceAr.contains(q) }
            }
            else -> {
                adhkarList.filter { it.category == selectedCategoryId }
            }
        }
    }

    val totalInCat = filteredList.size
    val completedInCat = filteredList.count { (countsMap[it.id] ?: 0) >= it.targetCount }
    val progressFraction = if (totalInCat > 0) completedInCat.toFloat() / totalInCat else 0f

    val activeDomain = if (selectedSide == AthkarMainSide.DUAS) {
        ReaderContentDomain.DUAS
    } else {
        ReaderContentDomain.ATHKAR
    }
    val activeCategoryTitle = currentSideCategories.find { it.id == selectedCategoryId }?.titleAr
        ?: selectedSide.titleAr

    val useUnifiedSheetPlayer =
        isReaderView &&
            searchQuery.isBlank() &&
            selectedSide != AthkarMainSide.HAJJ_UMRAH &&
            !showCardsListView &&
            appPreferences != null &&
            readerController != null &&
            filteredList.isNotEmpty()

    if (useUnifiedSheetPlayer && appPreferences != null && readerController != null) {
        val playableItems = remember(filteredList, activeCategoryTitle, activeDomain) {
            filteredList.toReaderPlayableItems(
                categoryTitleAr = activeCategoryTitle,
                domain = activeDomain
            )
        }
        UnifiedContentReaderScreen(
            items = playableItems,
            initialIndex = selectedReaderIndex.coerceIn(0, (playableItems.size - 1).coerceAtLeast(0)),
            digitType = digitType,
            appPreferences = appPreferences,
            readerController = readerController,
            onOpenListView = { showCardsListView = true },
            onBack = {
                onStopSpeaking()
                showCardsListView = false
                isReaderView = false
            },
            modifier = modifier
        )
        return
    }

    BackHandler(enabled = isReaderView && searchQuery.isBlank() && selectedSide != AthkarMainSide.HAJJ_UMRAH) {
        onStopSpeaking()
        showCardsListView = false
        isReaderView = false
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("athkar_duas_screen")
    ) {
        AthkarSanctuaryHeader(
            selectedSide = selectedSide,
            isReaderView = isReaderView,
            searchQuery = searchQuery,
            digitType = digitType,
            completedCount = completedInCat,
            totalCount = totalInCat,
            onSelectSide = { side ->
                onStopSpeaking()
                selectedSide = side
                isReaderView = false
            },
            onSearchChange = { searchQuery = it },
            onResetVisibleCounts = { filteredList.forEach { countsMap[it.id] = 0 } },
            onBackClick = {
                onStopSpeaking()
                onBack()
            }
        )

        HorizontalDivider(color = GoldAccent.copy(alpha = 0.22f), thickness = 1.dp)

        if (selectedSide == AthkarMainSide.HAJJ_UMRAH) {
            HajjUmrahScreen(
                digitType = digitType,
                hajjReadSteps = hajjReadSteps,
                umrahReadSteps = umrahReadSteps,
                lastHajjStep = lastHajjStep,
                lastUmrahStep = lastUmrahStep,
                lastGuideType = lastGuideType,
                onMarkHajjStepRead = onMarkHajjStepRead,
                onMarkUmrahStepRead = onMarkUmrahStepRead,
                onSpeakText = onSpeakDhikr,
                onStopSpeaking = onStopSpeaking,
                onBack = { selectedSide = AthkarMainSide.ATHKAR },
                showHeader = false,
                modifier = Modifier.weight(1f)
            )
            return@Column
        }

        // Global Search View (immediate results across all adhkar & duas)
        if (searchQuery.isNotBlank()) {
            if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "لا توجد نتائج مطابقة لبحثك في ${selectedSide.titleAr}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    contentPadding = PaddingValues(top = 10.dp, bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredList, key = { it.id }) { dhikr ->
                        AthkarDhikrCard(
                            dhikr = dhikr,
                            currentCount = countsMap[dhikr.id] ?: 0,
                            isCopied = copiedDhikrId == dhikr.id,
                            digitType = digitType,
                            vibrator = vibrator,
                            onIncrement = { next -> countsMap[dhikr.id] = next },
                            onReset = { countsMap[dhikr.id] = 0 },
                            onSpeak = {
                                if (appPreferences != null && readerController != null) {
                                    val searchItems = filteredList.toReaderPlayableItems(
                                        categoryTitleAr = "نتائج البحث",
                                        domain = activeDomain
                                    )
                                    val idx = filteredList.indexOfFirst { it.id == dhikr.id }.coerceAtLeast(0)
                                    readerController.openQueue(searchItems, idx, autoPlay = true)
                                } else {
                                    onSpeakDhikr(dhikr.textAr)
                                }
                            },
                            onCopy = {
                                clipboardManager.setText(AnnotatedString(dhikr.textAr))
                                copiedDhikrId = dhikr.id
                            }
                        )
                    }
                }
            }
            return@Column
        }

        // Redesigned Main Hub Interface (Category Directory Showcase)
        if (!isReaderView) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val columns = if (maxWidth >= 600.dp) 3 else 2

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        val sectionHeaderTitle = if (selectedSide == AthkarMainSide.DUAS) {
                            "أقسام الأدعية المأثورة (${duasCategories.size})"
                        } else {
                            "أقسام الأذكار اليومية (${athkarCategories.size})"
                        }
                        Text(
                            text = DigitFormatter.format(sectionHeaderTitle, digitType),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    val catRows = currentSideCategories.chunked(columns)
                    items(catRows) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { cat ->
                                val matching = adhkarList.filter { it.category == cat.id }
                                val completedInSub = matching.count { (countsMap[it.id] ?: 0) >= it.targetCount }
                                AthkarCategoryHubCard(
                                    category = cat,
                                    itemCount = matching.size,
                                    completedCount = completedInSub,
                                    isSelected = selectedCategoryId == cat.id,
                                    digitType = digitType,
                                    onClick = {
                                        onStopSpeaking()
                                        selectedCategoryId = cat.id
                                        selectedReaderIndex = 0
                                        showCardsListView = false
                                        isReaderView = true
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(72.dp)) }
                }
            }
            return@Column
        }

        // Focused Reader & Tasbeeh View
        Column(modifier = Modifier.fillMaxSize()) {
            // Reader Navigation Bar: "كل الفئات" back to Hub + Active Title
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            onStopSpeaking()
                            isReaderView = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
                        modifier = Modifier.heightIn(min = 42.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GridView,
                                contentDescription = "كل الفئات",
                                tint = GoldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "كل الفئات",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    if (appPreferences != null && readerController != null) {
                        Surface(
                            onClick = { showCardsListView = false },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .heightIn(min = 42.dp)
                                .testTag("athkar_open_sheet_player_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MenuBook,
                                    contentDescription = "عرض المشغل",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "المشغل",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                val activeTitle = currentSideCategories.find { it.id == selectedCategoryId }?.titleAr ?: selectedSide.titleAr
                Text(
                    text = activeTitle,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 10.dp)
                )
            }

            // Quick Sibling Category Switcher Strip
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(currentSideCategories) { cat ->
                    val isSelected = selectedCategoryId == cat.id
                    Surface(
                        onClick = {
                            onStopSpeaking()
                            selectedCategoryId = cat.id
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.2.dp,
                            if (isSelected) GoldAccent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier
                            .heightIn(min = 42.dp)
                            .testTag("athkar_cat_${cat.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = cat.icon, fontSize = 13.sp)
                            Text(
                                text = cat.titleAr,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Progress Bar Card
            if (totalInCat > 0) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.25f))
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = DigitFormatter.format("الإنجاز: ${(progressFraction * 100).toInt()}%", digitType),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent
                            )
                            if (completedInCat == totalInCat) {
                                Text(
                                    text = "أتممت الفئة بنجاح ✨",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldLight
                                )
                            } else {
                                Text(
                                    text = DigitFormatter.format("$completedInCat من $totalInCat", digitType),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { progressFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (completedInCat == totalInCat) EmeraldLight else GoldAccent,
                            trackColor = MaterialTheme.colorScheme.surface
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredList, key = { it.id }) { dhikr ->
                    AthkarDhikrCard(
                        dhikr = dhikr,
                        currentCount = countsMap[dhikr.id] ?: 0,
                        isCopied = copiedDhikrId == dhikr.id,
                        digitType = digitType,
                        vibrator = vibrator,
                        onIncrement = { next -> countsMap[dhikr.id] = next },
                        onReset = { countsMap[dhikr.id] = 0 },
                        onSpeak = {
                            if (appPreferences != null && readerController != null) {
                                val idx = filteredList.indexOfFirst { it.id == dhikr.id }.coerceAtLeast(0)
                                selectedReaderIndex = idx
                                showCardsListView = false
                                val playableItems = filteredList.toReaderPlayableItems(
                                    categoryTitleAr = activeCategoryTitle,
                                    domain = activeDomain
                                )
                                readerController.openQueue(playableItems, idx, autoPlay = true)
                            } else {
                                onSpeakDhikr(dhikr.textAr)
                            }
                        },
                        onCopy = {
                            clipboardManager.setText(AnnotatedString(dhikr.textAr))
                            copiedDhikrId = dhikr.id
                        }
                    )
                }
            }
        }
    }
}
