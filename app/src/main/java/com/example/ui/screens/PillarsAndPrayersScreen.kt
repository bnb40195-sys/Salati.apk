package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.IslamPillarEntry
import com.example.data.local.PillarsAndPrayersData
import com.example.data.local.PrayerDefinitionEntry
import com.example.data.services.DigitFormatter
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

@Composable
fun PillarsAndPrayersScreen(
    initialTab: Int = 0,
    digitType: String = "western",
    onSpeakText: (String) -> Unit = {},
    onStopSpeaking: () -> Unit = {},
    onOpenDrawer: () -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab.coerceIn(0, 1)) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedPillar by remember { mutableStateOf<IslamPillarEntry?>(null) }
    var selectedPrayer by remember { mutableStateOf<PrayerDefinitionEntry?>(null) }

    val pillars = PillarsAndPrayersData.islamPillars
    val prayers = PillarsAndPrayersData.prayerDefinitions

    val filteredPrayers = remember(prayers, searchQuery) {
        if (searchQuery.isBlank()) prayers
        else prayers.filter {
            it.titleAr.contains(searchQuery, ignoreCase = true) ||
                it.rulingAr.contains(searchQuery, ignoreCase = true) ||
                it.rakaatAr.contains(searchQuery, ignoreCase = true) ||
                it.definitionAndVirtueAr.contains(searchQuery, ignoreCase = true)
        }
    }

    BackHandler {
        when {
            selectedPillar != null -> {
                onStopSpeaking()
                selectedPillar = null
            }
            selectedPrayer != null -> {
                onStopSpeaking()
                selectedPrayer = null
            }
            else -> onBack()
        }
    }

    if (selectedPillar != null) {
        val current = selectedPillar!!
        val idx = pillars.indexOfFirst { it.id == current.id }.coerceAtLeast(0)
        PillarDetailReaderView(
            pillar = current,
            index = idx,
            totalCount = pillars.size,
            digitType = digitType,
            onSpeakText = onSpeakText,
            onStopSpeaking = onStopSpeaking,
            onPrevious = if (idx > 0) ({ selectedPillar = pillars[idx - 1] }) else null,
            onNext = if (idx < pillars.lastIndex) ({ selectedPillar = pillars[idx + 1] }) else null,
            onBackToList = { selectedPillar = null },
            modifier = modifier
        )
        return
    }

    if (selectedPrayer != null) {
        val current = selectedPrayer!!
        val activeList = filteredPrayers.ifEmpty { prayers }
        val idx = activeList.indexOfFirst { it.id == current.id }.coerceAtLeast(0)
        PrayerDetailReaderView(
            prayer = current,
            index = idx,
            totalCount = activeList.size,
            digitType = digitType,
            onSpeakText = onSpeakText,
            onStopSpeaking = onStopSpeaking,
            onPrevious = if (idx > 0) ({ selectedPrayer = activeList[idx - 1] }) else null,
            onNext = if (idx < activeList.lastIndex) ({ selectedPrayer = activeList[idx + 1] }) else null,
            onBackToList = { selectedPrayer = null },
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("pillars_and_prayers_screen")
    ) {
        // Redesigned Emerald-Gold Islamic Hero Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.24f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.12f))
                            .testTag("pillars_open_drawer_button")
                    ) {
                        Icon(Icons.Filled.Menu, contentDescription = "القائمة الجانبية", tint = GoldAccent)
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                            .testTag("pillars_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "الرجوع",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 10.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = GoldAccent.copy(alpha = 0.16f),
                            border = BorderStroke(0.6.dp, GoldAccent.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = if (selectedTab == 0) "أساسيات الدين الحنيف" else "فقه العبادات والصلوات",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (selectedTab == 0) "أركان الإسلام الخمسة" else "تعريف الصلوات وأحكامها",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.End
                        )
                        Text(
                            text = DigitFormatter.format(
                                if (selectedTab == 0) "${pillars.size} أركان مع الأدلة والشروط"
                                else "${prayers.size} صلاة مفروضة ومسنونة بالتفصيل",
                                digitType
                            ),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Segmented Pill Tab Switcher
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(5.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PillSegmentTab(
                            title = DigitFormatter.format("أركان الإسلام (${pillars.size})", digitType),
                            icon = Icons.Filled.Mosque,
                            isSelected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_pillars_of_islam")
                        )
                        PillSegmentTab(
                            title = DigitFormatter.format("الصلوات (${prayers.size})", digitType),
                            icon = Icons.Filled.MenuBook,
                            isSelected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_prayer_definitions")
                        )
                    }
                }

                if (selectedTab == 1) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("ابحث عن صلاة، حكمها، أو عدد ركعاتها...", fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = GoldAccent) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "مسح البحث")
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("prayers_def_search_field"),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )
                }
            }
        }

        HorizontalDivider(color = GoldAccent.copy(alpha = 0.2f), thickness = 1.dp)

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(top = 14.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "حديث جبريل وبنيان الإسلام",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent
                            )
                            Text(
                                text = "«بُنِيَ الإِسْلَامُ عَلَى خَمْسٍ: شَهَادَةِ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَأَنَّ مُحَمَّدًا رَسُولُ اللَّهِ، وَإِقَامِ الصَّلَاةِ، وَإِيتَاءِ الزَّكَاةِ، وَالحَجِّ، وَصَوْمِ رَمَضَانَ»",
                                fontSize = 13.sp,
                                lineHeight = 21.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }

                itemsIndexed(pillars, key = { _, p -> p.id }) { _, pillar ->
                    PillarJewelCard(
                        pillar = pillar,
                        digitType = digitType,
                        onClick = { selectedPillar = pillar }
                    )
                }
            }
        } else {
            if (filteredPrayers.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "لا توجد صلوات مطابقة للبحث",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(filteredPrayers, key = { _, pr -> pr.id }) { index, prayer ->
                        PrayerArchCard(
                            orderIndex = index + 1,
                            prayer = prayer,
                            digitType = digitType,
                            testTag = "prayer_def_card_${prayer.id}",
                            onClick = { selectedPrayer = prayer }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PillSegmentTab(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
        border = if (isSelected) BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)) else null,
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PillarJewelCard(
    pillar: IslamPillarEntry,
    digitType: String,
    onClick: () -> Unit
) {
    val gradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF0A332A),
            Color(0xFF0E4D3E),
            Color(0xFF13644F)
        )
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 102.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("pillar_card_${pillar.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.48f))
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(gradient)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left Action Medallion
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GoldAccent.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "فتح ${pillar.titleAr}",
                            tint = GoldAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "التفاصيل",
                            color = GoldAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Title & Subtitle
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = pillar.titleAr,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = GoldAccent,
                            contentColor = Color(0xFF0A261E)
                        ) {
                            Text(
                                text = DigitFormatter.format("الركن ${pillar.orderNumber}", digitType),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = DigitFormatter.format(pillar.subtitleAr, digitType),
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        textAlign = TextAlign.End,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Right Emblem Medallion
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f))
                        .border(1.5.dp, GoldAccent.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    PillarIllustrationIcon(
                        pillarId = pillar.id,
                        modifier = Modifier.size(46.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PrayerArchCard(
    orderIndex: Int,
    prayer: PrayerDefinitionEntry,
    digitType: String,
    testTag: String,
    onClick: () -> Unit
) {
    val shortRuling = remember(prayer.rulingAr) { prayer.rulingAr.substringBefore(" (").trim() }
    val shortRakaat = remember(prayer.rakaatAr) { prayer.rakaatAr.substringBefore(" (").trim() }
    val isFard = shortRuling.contains("فرض")

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (isFard) GoldAccent.copy(alpha = 0.42f) else EmeraldLight.copy(alpha = 0.3f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .defaultMinSize(minHeight = 82.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Open-Reader Circular Button
                Box(
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            if (isFard) GoldAccent.copy(alpha = 0.15f)
                            else EmeraldLight.copy(alpha = 0.15f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "فتح ${prayer.titleAr}",
                        tint = if (isFard) GoldAccent else EmeraldLight,
                        modifier = Modifier.size(19.dp)
                    )
                }

                // Main Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = DigitFormatter.format(prayer.titleAr, digitType),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = DigitFormatter.format(shortRakaat, digitType),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isFard) GoldAccent.copy(alpha = 0.16f) else EmeraldLight.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = shortRuling,
                                color = if (isFard) GoldAccent else EmeraldLight,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = DigitFormatter.format(prayer.timeAr, digitType),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End
                    )
                }

                // Right Numbered Badge
                Box(
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (isFard) GoldAccent.copy(alpha = 0.14f)
                            else EmeraldLight.copy(alpha = 0.14f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = DigitFormatter.format(orderIndex.toString().padStart(2, '0'), digitType),
                        color = if (isFard) GoldAccent else EmeraldLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                // Right Accent Bar
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .fillMaxHeight()
                        .background(
                            Brush.verticalGradient(
                                if (isFard) listOf(GoldAccent, EmeraldLight)
                                else listOf(EmeraldLight, MaterialTheme.colorScheme.primary)
                            )
                        )
                )
            }
        }
    }
}
