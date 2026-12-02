package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.HajjUmrahDataset
import com.example.data.local.HajjUmrahStep
import com.example.data.local.RitualGuideType
import com.example.data.services.DigitFormatter
import com.example.ui.theme.GoldAccent

private enum class HajjHubView {
    HUB,
    HAJJ_LIST,
    UMRAH_LIST,
    STEP_DETAIL,
    TAWAF_COUNTER,
    SAI_COUNTER,
    PACKING_LIST,
    RITUAL_DUAS
}

@Composable
fun HajjUmrahScreen(
    digitType: String = "western",
    hajjReadSteps: Set<Int>,
    umrahReadSteps: Set<Int>,
    lastHajjStep: Int,
    lastUmrahStep: Int,
    lastGuideType: String,
    packingCheckedIds: Set<String>,
    tawafLapCount: Int,
    saiLapCount: Int,
    onMarkHajjStepRead: (Int) -> Unit,
    onMarkUmrahStepRead: (Int) -> Unit,
    onTogglePackingItem: (String) -> Unit,
    onUpdateTawafLapCount: (Int) -> Unit,
    onUpdateSaiLapCount: (Int) -> Unit,
    onSpeakText: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentView by remember { mutableStateOf(HajjHubView.HUB) }
    var activeStep by remember { mutableStateOf<HajjUmrahStep?>(null) }

    BackHandler {
        when (currentView) {
            HajjHubView.STEP_DETAIL -> {
                currentView = if (activeStep?.guideType == RitualGuideType.UMRAH) HajjHubView.UMRAH_LIST else HajjHubView.HAJJ_LIST
            }
            HajjHubView.HUB -> {
                onStopSpeaking()
                onBack()
            }
            else -> currentView = HajjHubView.HUB
        }
    }

    val greenAccent = Color(0xFF22C55E)
    val blueAccent = Color(0xFF38BDF8)

    fun openStep(step: HajjUmrahStep) {
        activeStep = step
        if (step.guideType == RitualGuideType.HAJJ) {
            onMarkHajjStepRead(step.id)
        } else {
            onMarkUmrahStepRead(step.id)
        }
        currentView = HajjHubView.STEP_DETAIL
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("hajj_umrah_screen")
        ) {
            when (currentView) {
                HajjHubView.HUB -> {
                    val resumeGuideIsUmrah = lastGuideType == "umrah"
                    val resumeSteps = if (resumeGuideIsUmrah) HajjUmrahDataset.umrahSteps else HajjUmrahDataset.hajjSteps
                    val resumeReadSet = if (resumeGuideIsUmrah) umrahReadSteps else hajjReadSteps
                    val resumeStepObj = resumeSteps.find {
                        it.id == (if (resumeGuideIsUmrah) lastUmrahStep else lastHajjStep)
                    } ?: resumeSteps.first()

                    // Redesigned Emerald-Gold Header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                        MaterialTheme.colorScheme.background
                                    )
                                )
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = {
                                    onStopSpeaking()
                                    onBack()
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                                    .testTag("hajj_hub_back_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "رجوع", tint = GoldAccent)
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "دليل الحج والعمرة",
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "مناسك البيت الحرام خطوة بخطوة",
                                    color = GoldAccent,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Surface(
                                shape = CircleShape,
                                color = GoldAccent.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.Mosque, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(22.dp))
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Sacred Hero Verse + Overall Progress Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                Color(0xFF0A2E24),
                                                Color(0xFF10493B),
                                                Color(0xFF0B1F2A)
                                            )
                                        )
                                    )
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = GoldAccent.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = "رحلة العمر المباركة",
                                            color = GoldAccent,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(
                                        text = "﴿وَأَتِمُّوا الْحَجَّ وَالْعُمْرَةَ لِلَّهِ﴾",
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                // Dual Progress Bars (Umrah + Hajj)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("العمرة", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                            Text(
                                                DigitFormatter.format("${umrahReadSteps.size}/${HajjUmrahDataset.umrahSteps.size}", digitType),
                                                color = blueAccent,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { (umrahReadSteps.size.toFloat() / HajjUmrahDataset.umrahSteps.size.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                                            color = blueAccent,
                                            trackColor = Color.White.copy(alpha = 0.14f)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("الحج", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                            Text(
                                                DigitFormatter.format("${hajjReadSteps.size}/${HajjUmrahDataset.hajjSteps.size}", digitType),
                                                color = GoldAccent,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { (hajjReadSteps.size.toFloat() / HajjUmrahDataset.hajjSteps.size.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                                            color = GoldAccent,
                                            trackColor = Color.White.copy(alpha = 0.14f)
                                        )
                                    }
                                }

                                // Integrated Resume Reading CTA
                                Surface(
                                    onClick = { openStep(resumeStepObj) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White.copy(alpha = 0.1f),
                                    border = BorderStroke(1.dp, greenAccent.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("hajj_resume_card")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(greenAccent.copy(alpha = 0.22f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = greenAccent)
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = "متابعة: ${resumeStepObj.guideType.titleAr} - ${resumeStepObj.titleAr}",
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.5.sp
                                                )
                                                Text(
                                                    text = DigitFormatter.format(
                                                        "أتممت ${resumeReadSet.size} من ${resumeSteps.size} خطوة",
                                                        digitType
                                                    ),
                                                    color = Color.White.copy(alpha = 0.72f),
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = GoldAccent)
                                    }
                                }
                            }
                        }

                        // Section Header: الأدلة المباركة
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "الأدلة المباركة",
                                color = GoldAccent,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "اختر المنسك لبدء الشرح الكامل",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Umrah Guide Card
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(212.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { currentView = HajjHubView.UMRAH_LIST }
                                    .testTag("open_umrah_guide_btn"),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.2.dp, blueAccent.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(108.dp)
                                    ) {
                                        KaabaIllustration(
                                            isNight = true,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color.Black.copy(alpha = 0.55f),
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(8.dp)
                                        ) {
                                            Text(
                                                text = DigitFormatter.format("${umrahReadSteps.size}/${HajjUmrahDataset.umrahSteps.size}", digitType),
                                                color = blueAccent,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(
                                                text = "دليل العمرة",
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 16.sp
                                            )
                                            Text(
                                                text = DigitFormatter.format("11 خطوة مع الأدعية", digitType),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 11.5.sp
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = blueAccent.copy(alpha = 0.16f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text("فتح الدليل", color = blueAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = blueAccent, modifier = Modifier.size(13.dp))
                                            }
                                        }
                                    }
                                }
                            }

                            // Hajj Guide Card
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(212.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { currentView = HajjHubView.HAJJ_LIST }
                                    .testTag("open_hajj_guide_btn"),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.55f))
                            ) {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(108.dp)
                                    ) {
                                        KaabaIllustration(
                                            isNight = false,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color.Black.copy(alpha = 0.55f),
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(8.dp)
                                        ) {
                                            Text(
                                                text = DigitFormatter.format("${hajjReadSteps.size}/${HajjUmrahDataset.hajjSteps.size}", digitType),
                                                color = GoldAccent,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(
                                                text = "دليل الحج",
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 16.sp
                                            )
                                            Text(
                                                text = DigitFormatter.format("16 خطوة بالأيام والمشاعر", digitType),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 11.5.sp
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = GoldAccent.copy(alpha = 0.16f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text("فتح الدليل", color = GoldAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(13.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // أدوات المناسك (2x2 tools grid)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "أدوات المناسك",
                                color = GoldAccent,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "عدادات وتجهيزات السفر",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RitualToolCard(
                                title = "عداد السعي",
                                subtitle = DigitFormatter.format("الصفا ↔ المروة ($saiLapCount/7)", digitType),
                                icon = Icons.Filled.SwapHoriz,
                                iconColor = Color(0xFFFBBF24),
                                onClick = { currentView = HajjHubView.SAI_COUNTER },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("hajj_tool_sai")
                            )
                            RitualToolCard(
                                title = "عداد الطواف",
                                subtitle = DigitFormatter.format("حول الكعبة ($tawafLapCount/7)", digitType),
                                icon = Icons.Filled.Autorenew,
                                iconColor = blueAccent,
                                onClick = { currentView = HajjHubView.TAWAF_COUNTER },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("hajj_tool_tawaf")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RitualToolCard(
                                title = "أدعية المناسك",
                                subtitle = "مأثورات الطواف وعرفة",
                                icon = Icons.Filled.PanTool,
                                iconColor = greenAccent,
                                onClick = { currentView = HajjHubView.RITUAL_DUAS },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("hajj_tool_duas")
                            )
                            RitualToolCard(
                                title = "قائمة الأمتعة",
                                subtitle = DigitFormatter.format(
                                    "جاهز ${packingCheckedIds.size} من ${HajjUmrahDataset.packingChecklist.size}",
                                    digitType
                                ),
                                icon = Icons.Filled.Checklist,
                                iconColor = Color(0xFFFB923C),
                                onClick = { currentView = HajjHubView.PACKING_LIST },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("hajj_tool_packing")
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                HajjHubView.HAJJ_LIST, HajjHubView.UMRAH_LIST -> {
                    val isUmrah = currentView == HajjHubView.UMRAH_LIST
                    val steps = if (isUmrah) HajjUmrahDataset.umrahSteps else HajjUmrahDataset.hajjSteps
                    val readSet = if (isUmrah) umrahReadSteps else hajjReadSteps
                    val nextUnread = steps.firstOrNull { it.id !in readSet } ?: steps.first()

                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = { currentView = HajjHubView.HUB },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "رجوع", tint = greenAccent)
                        }
                        Text(
                            text = if (isUmrah) "دليل العمرة" else "دليل الحج",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = { openStep(nextUnread) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = "متابعة", tint = greenAccent)
                        }
                    }

                    // Progress Banner ("قرأت X من Y | تابع: Z")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = DigitFormatter.format("قرأت ${readSet.size} من ${steps.size}", digitType),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                        Text(
                            text = DigitFormatter.format("تابع: ${nextUnread.id}. ${nextUnread.titleAr}", digitType),
                            color = greenAccent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { openStep(nextUnread) }
                        )
                    }

                    LinearProgressIndicator(
                        progress = { readSet.size.toFloat() / steps.size.coerceAtLeast(1) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .height(4.dp)
                            .clip(CircleShape),
                        color = greenAccent,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        val grouped = steps.withIndex().toList()
                        items(grouped, key = { it.value.id }) { (idx, step) ->
                            val prevHeader = if (idx > 0) steps[idx - 1].sectionHeader else null
                            if (step.sectionHeader != null && step.sectionHeader != prevHeader) {
                                Text(
                                    text = step.sectionHeader,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                            val isRead = step.id in readSet
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { openStep(step) }
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                                    .testTag("step_row_${step.guideType.id}_${step.id}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(if (isRead) greenAccent.copy(alpha = 0.2f) else Color.Transparent)
                                            .border(1.5.dp, greenAccent, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = DigitFormatter.format(step.id, digitType),
                                            color = greenAccent,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = DigitFormatter.format(step.titleAr, digitType),
                                            color = MaterialTheme.colorScheme.onBackground,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (!step.subtitleHint.isNullOrBlank()) {
                                            Text(
                                                text = step.subtitleHint,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "فتح الخطوة",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }

                HajjHubView.STEP_DETAIL -> {
                    val step = activeStep ?: HajjUmrahDataset.hajjSteps.first()
                    val allSteps = if (step.guideType == RitualGuideType.UMRAH) HajjUmrahDataset.umrahSteps else HajjUmrahDataset.hajjSteps
                    val idx = allSteps.indexOfFirst { it.id == step.id }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = {
                                currentView = if (step.guideType == RitualGuideType.UMRAH) HajjHubView.UMRAH_LIST else HajjHubView.HAJJ_LIST
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "رجوع", tint = greenAccent)
                        }
                        Text(
                            text = DigitFormatter.format("الخطوة ${step.id} من ${allSteps.size}", digitType),
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.size(48.dp))
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = DigitFormatter.format(step.titleAr, digitType),
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (!step.sectionHeader.isNullOrBlank()) {
                            Surface(color = greenAccent.copy(alpha = 0.14f), shape = RoundedCornerShape(10.dp)) {
                                Text(
                                    text = "القسم: ${step.sectionHeader}",
                                    color = greenAccent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                        Text(
                            text = DigitFormatter.format(step.descriptionAr, digitType),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 16.sp,
                            lineHeight = 27.sp
                        )

                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("الدعاء المأثور", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(
                                    text = step.duaAr,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 17.sp,
                                    lineHeight = 28.sp
                                )
                                Button(
                                    onClick = { onSpeakText(step.duaAr) },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Icon(Icons.Filled.VolumeUp, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (step.hasTalbiyahAudio) "استماع للتلبية بصوت واضح" else "استماع للدعاء",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        if (step.hasTawafTool) {
                            OutlinedButton(
                                onClick = { currentView = HajjHubView.TAWAF_COUNTER },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Text("فتح عداد الطواف والأدعية")
                            }
                        }
                        if (step.hasSaiTool) {
                            OutlinedButton(
                                onClick = { currentView = HajjHubView.SAI_COUNTER },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Text("فتح عداد السعي والأدعية")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (idx > 0) {
                                OutlinedButton(
                                    onClick = { openStep(allSteps[idx - 1]) },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) { Text("الخطوة السابقة") }
                            }
                            if (idx < allSteps.lastIndex) {
                                Button(
                                    onClick = { openStep(allSteps[idx + 1]) },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = greenAccent)
                                ) { Text("الخطوة التالية", color = Color.Black, fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }

                HajjHubView.TAWAF_COUNTER -> {
                    LapCounterView(
                        title = "عداد الطواف حول الكعبة",
                        subtitle = DigitFormatter.format("الشوط $tawafLapCount من 7 أشواط", digitType),
                        currentCount = tawafLapCount,
                        digitType = digitType,
                        hintText = "يبدأ كل شوط من الحجر الأسود وينتهي إليه، مع الإكثار من الذكر والدعاء.",
                        onIncrement = { onUpdateTawafLapCount((tawafLapCount + 1).coerceAtMost(7)) },
                        onReset = { onUpdateTawafLapCount(0) },
                        onBack = { currentView = HajjHubView.HUB }
                    )
                }

                HajjHubView.SAI_COUNTER -> {
                    val directionText = if (saiLapCount % 2 == 0) "الاتجاه القادم: من الصفا إلى المروة" else "الاتجاه القادم: من المروة إلى الصفا"
                    LapCounterView(
                        title = "عداد السعي بين الصفا والمروة",
                        subtitle = DigitFormatter.format("الشوط $saiLapCount من 7 أشواط", digitType),
                        currentCount = saiLapCount,
                        digitType = digitType,
                        hintText = directionText,
                        onIncrement = { onUpdateSaiLapCount((saiLapCount + 1).coerceAtMost(7)) },
                        onReset = { onUpdateSaiLapCount(0) },
                        onBack = { currentView = HajjHubView.HUB }
                    )
                }

                HajjHubView.PACKING_LIST -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = { currentView = HajjHubView.HUB }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "رجوع", tint = greenAccent)
                        }
                        Text(
                            text = DigitFormatter.format("قائمة الأمتعة (${packingCheckedIds.size} من ${HajjUmrahDataset.packingChecklist.size})", digitType),
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.size(48.dp))
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(HajjUmrahDataset.packingChecklist, key = { it.id }) { item ->
                            val checked = item.id in packingCheckedIds
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onTogglePackingItem(item.id) },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(checked = checked, onCheckedChange = { onTogglePackingItem(item.id) })
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(item.titleAr, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                        Text(item.noteAr, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }

                HajjHubView.RITUAL_DUAS -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = { currentView = HajjHubView.HUB }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "رجوع", tint = greenAccent)
                        }
                        Text("أدعية الحج والعمرة", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground)
                        Spacer(modifier = Modifier.size(48.dp))
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(HajjUmrahDataset.ritualDuas, key = { it.id }) { dua ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.25f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(dua.titleAr, color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text(dua.categoryAr, color = greenAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Text(dua.duaAr, color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, lineHeight = 27.sp)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(dua.sourceAr, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                                        TextButton(onClick = { onSpeakText(dua.duaAr) }) {
                                            Icon(Icons.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("استماع")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RitualToolCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .heightIn(min = 126.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, iconColor.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(iconColor.copy(alpha = 0.16f))
                        .border(1.dp, iconColor.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = title, tint = iconColor, modifier = Modifier.size(22.dp))
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = iconColor.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.5.sp)
            }
        }
    }
}

@Composable
private fun KaabaIllustration(isNight: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val skyColors = if (isNight) {
            listOf(Color(0xFF061626), Color(0xFF0E3040))
        } else {
            listOf(Color(0xFF0B4F3E), Color(0xFF177059))
        }
        drawRect(brush = Brush.verticalGradient(skyColors))
        // Subtle horizon floor
        drawRect(
            color = if (isNight) Color(0xFF0E1D2B) else Color(0xFF08382C),
            topLeft = Offset(0f, size.height * 0.78f),
            size = Size(size.width, size.height * 0.22f)
        )
        // Crescent or Sun halo
        drawCircle(
            color = if (isNight) Color(0xFFD4AF37).copy(alpha = 0.25f) else Color(0xFFFDE68A).copy(alpha = 0.2f),
            radius = size.height * 0.22f,
            center = Offset(size.width * 0.82f, size.height * 0.28f)
        )
        drawCircle(
            color = if (isNight) Color(0xFFFBBF24) else Color(0xFFFDE68A),
            radius = size.height * 0.09f,
            center = Offset(size.width * 0.82f, size.height * 0.28f)
        )
        val kaabaW = size.width * 0.42f
        val kaabaH = size.height * 0.62f
        val left = (size.width - kaabaW) / 2f
        val top = size.height * 0.26f
        drawRect(color = Color(0xFF111315), topLeft = Offset(left, top), size = Size(kaabaW, kaabaH))
        // Kiswah gold belt
        drawRect(
            color = Color(0xFFD4AF37),
            topLeft = Offset(left, top + kaabaH * 0.2f),
            size = Size(kaabaW, kaabaH * 0.13f)
        )
        // Kaaba gold door
        drawRect(
            color = Color(0xFFB48811),
            topLeft = Offset(left + kaabaW * 0.56f, top + kaabaH * 0.48f),
            size = Size(kaabaW * 0.18f, kaabaH * 0.36f)
        )
    }
}

@Composable
private fun LapCounterView(
    title: String,
    subtitle: String,
    currentCount: Int,
    digitType: String,
    hintText: String,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onBack: () -> Unit
) {
    val greenAccent = Color(0xFF22C55E)
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "رجوع", tint = greenAccent)
            }
            Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground)
            IconButton(onClick = onReset, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Filled.Refresh, contentDescription = "تصفير", tint = GoldAccent)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(subtitle, color = GoldAccent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            Text(hintText, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(28.dp))

            Surface(
                modifier = Modifier
                    .size(190.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onIncrement),
                shape = CircleShape,
                color = greenAccent.copy(alpha = 0.15f),
                border = BorderStroke(3.dp, greenAccent)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = DigitFormatter.format(currentCount, digitType),
                        fontSize = 54.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = greenAccent
                    )
                    Text(
                        text = if (currentCount >= 7) "اكتمل 7 أشواط" else "اضغط لاحتساب شوط",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
