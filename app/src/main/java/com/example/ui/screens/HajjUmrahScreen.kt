package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.HajjUmrahDataset
import com.example.data.local.HajjUmrahStep
import com.example.data.local.RitualGuideType
import com.example.data.services.DigitFormatter
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

private enum class HajjHubView {
    HUB,
    HAJJ_LIST,
    UMRAH_LIST,
    STEP_DETAIL,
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
    packingCheckedIds: Set<String> = emptySet(),
    tawafLapCount: Int = 0,
    saiLapCount: Int = 0,
    onMarkHajjStepRead: (Int) -> Unit,
    onMarkUmrahStepRead: (Int) -> Unit,
    onTogglePackingItem: (String) -> Unit = {},
    onUpdateTawafLapCount: (Int) -> Unit = {},
    onUpdateSaiLapCount: (Int) -> Unit = {},
    onSpeakText: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    onBack: () -> Unit,
    showHeader: Boolean = true,
    fontFamily: FontFamily = FontFamily.Default,
    fontSizeDelta: Int = 0,
    modifier: Modifier = Modifier
) {
    fun scaledSp(base: Int) = (base + fontSizeDelta).coerceIn(10, 34).sp
    var currentView by remember { mutableStateOf(HajjHubView.HUB) }
    var activeStep by remember { mutableStateOf<HajjUmrahStep?>(null) }

    BackHandler(enabled = currentView != HajjHubView.HUB || showHeader) {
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
        val rootModifier = if (showHeader) {
            modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("hajj_umrah_screen")
        } else {
            modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .testTag("hajj_umrah_screen")
        }

        Column(modifier = rootModifier) {
            when (currentView) {
                HajjHubView.HUB -> {
                    val resumeGuideIsUmrah = lastGuideType == "umrah"
                    val resumeSteps = if (resumeGuideIsUmrah) HajjUmrahDataset.umrahSteps else HajjUmrahDataset.hajjSteps
                    val resumeReadSet = if (resumeGuideIsUmrah) umrahReadSteps else hajjReadSteps
                    val resumeStepObj = resumeSteps.find {
                        it.id == (if (resumeGuideIsUmrah) lastUmrahStep else lastHajjStep)
                    } ?: resumeSteps.first()
                    val umrahProgress = (umrahReadSteps.size.toFloat() / HajjUmrahDataset.umrahSteps.size.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val hajjProgress = (hajjReadSteps.size.toFloat() / HajjUmrahDataset.hajjSteps.size.coerceAtLeast(1)).coerceIn(0f, 1f)

                    if (showHeader) {
                        Row(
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
                                .padding(horizontal = 16.dp, vertical = 12.dp),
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
                                    text = "رحلة الإيمان والمشاعر المقدسة",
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
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // 1. Sanctuary Atmospheric Hero Banner with Live Talbiyah Audio CTA
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.5f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                Color(0xFF07231C),
                                                Color(0xFF0D3D30),
                                                Color(0xFF102A3A)
                                            )
                                        )
                                    )
                                    .drawBehind {
                                        drawCircle(
                                            color = GoldAccent.copy(alpha = 0.08f),
                                            radius = 110.dp.toPx(),
                                            center = Offset(size.width * 0.12f, size.height * 0.25f),
                                            style = Stroke(width = 1.5.dp.toPx())
                                        )
                                        drawCircle(
                                            color = EmeraldLight.copy(alpha = 0.12f),
                                            radius = 70.dp.toPx(),
                                            center = Offset(size.width * 0.90f, size.height * 0.85f),
                                            style = Stroke(width = 1.dp.toPx())
                                        )
                                    }
                                    .padding(16.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = GoldAccent.copy(alpha = 0.18f)
                                            ) {
                                                Text(
                                                    text = "نسك البيت الحرام",
                                                    color = GoldAccent,
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "﴿وَأَتِمُّوا الْحَجَّ وَالْعُمْرَةَ لِلَّهِ﴾",
                                                color = Color.White,
                                                fontSize = scaledSp(16),
                                                fontFamily = fontFamily,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }

                                        // Mini Talbiyah Live Listen Button
                                        Surface(
                                            onClick = {
                                                onSpeakText("لَبَّيْكَ اللَّهُمَّ لَبَّيْكَ، لَبَّيْكَ لَا شَرِيكَ لَكَ لَبَّيْكَ، إِنَّ الْحَمْدَ وَالنِّعْمَةَ لَكَ وَالْمُلْكَ، لَا شَرِيكَ لَكَ.")
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            color = GoldAccent,
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("hajj_play_talbiyah_btn")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.VolumeUp,
                                                    contentDescription = "استماع للتلبية",
                                                    tint = Color.Black,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = "التلبية",
                                                    color = Color.Black,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                        }
                                    }

                                    // Dual Compact Progress Pills
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color.White.copy(alpha = 0.08f),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text("إنجاز العمرة", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
                                                Text(
                                                    text = DigitFormatter.format("${umrahReadSteps.size}/${HajjUmrahDataset.umrahSteps.size}", digitType),
                                                    color = blueAccent,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color.White.copy(alpha = 0.08f),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text("إنجاز الحج", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
                                                Text(
                                                    text = DigitFormatter.format("${hajjReadSteps.size}/${HajjUmrahDataset.hajjSteps.size}", digitType),
                                                    color = GoldAccent,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 2. Resume Quick-Action Strip
                        Surface(
                            onClick = { openStep(resumeStepObj) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, EmeraldLight.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .testTag("hajj_resume_card")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(EmeraldLight.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = "متابعة", tint = EmeraldLight)
                                    }
                                    Column {
                                        Text(
                                            text = "متابعة القراءة: ${resumeStepObj.titleAr}",
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = DigitFormatter.format(
                                                "${resumeStepObj.guideType.titleAr} • الخطوة ${resumeStepObj.id} (${resumeReadSet.size}/${resumeSteps.size})",
                                                digitType
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = GoldAccent)
                            }
                        }

                        // 3. Quick-Jump Key Ritual Stations Carousel
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "محطات المناسك السريعة",
                                color = GoldAccent,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            val quickStations = remember {
                                listOfNotNull(
                                    HajjUmrahDataset.umrahSteps.find { it.id == 6 }?.let { Triple("الإحرام والتلبية", "🕋", it) },
                                    HajjUmrahDataset.umrahSteps.find { it.id == 8 }?.let { Triple("الطواف بالكعبة", "🕊️", it) },
                                    HajjUmrahDataset.umrahSteps.find { it.id == 9 }?.let { Triple("الصفا والمروة", "🌿", it) },
                                    HajjUmrahDataset.hajjSteps.find { it.titleAr.contains("عرفة") }?.let { Triple("الوقوف بعرفة", "⛰️", it) },
                                    HajjUmrahDataset.hajjSteps.find { it.titleAr.contains("جمرة") || it.titleAr.contains("منى") }?.let { Triple("الرمي والمشاعر", "✨", it) }
                                )
                            }
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(quickStations) { (label, emoji, targetStep) ->
                                    Surface(
                                        onClick = { openStep(targetStep) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(emoji, fontSize = 14.sp)
                                            Text(
                                                text = label,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 4. Stacked Wide Showcase Cards (دليل العمرة الكامل + دليل الحج الكامل)
                        Text(
                            text = "الأدلة التفصيلية للمناسك",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        // Umrah Wide Showcase Card
                        Card(
                            onClick = { currentView = HajjHubView.UMRAH_LIST },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_umrah_guide_btn"),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.3.dp, blueAccent.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .border(1.dp, blueAccent.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                ) {
                                    KaabaIllustration(isNight = true, modifier = Modifier.fillMaxSize())
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "دليل العمرة الكامل",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = blueAccent.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = DigitFormatter.format("11 خطوة", digitType),
                                                color = blueAccent,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = "الإحرام • الطواف • السعي • الحلق أو التقصير",
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    LinearProgressIndicator(
                                        progress = { umrahProgress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = blueAccent,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = DigitFormatter.format("تمت قراءة ${umrahReadSteps.size} من 11", digitType),
                                            fontSize = 10.5.sp,
                                            color = blueAccent,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Icon(
                                            Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "فتح دليل العمرة",
                                            tint = blueAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Hajj Wide Showcase Card
                        Card(
                            onClick = { currentView = HajjHubView.HAJJ_LIST },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_hajj_guide_btn"),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.3.dp, GoldAccent.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .border(1.dp, GoldAccent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                ) {
                                    KaabaIllustration(isNight = false, modifier = Modifier.fillMaxSize())
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "دليل الحج الكامل",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = GoldAccent.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = DigitFormatter.format("16 خطوة", digitType),
                                                color = GoldAccent,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = "التروية • عرفة • مزدلفة • النحر • أيام التشريق",
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    LinearProgressIndicator(
                                        progress = { hajjProgress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = GoldAccent,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = DigitFormatter.format("تمت قراءة ${hajjReadSteps.size} من 16", digitType),
                                            fontSize = 10.5.sp,
                                            color = GoldAccent,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Icon(
                                            Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "فتح دليل الحج",
                                            tint = GoldAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // 5. Ritual Duas Spotlight Card
                        Card(
                            onClick = { currentView = HajjHubView.RITUAL_DUAS },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("hajj_tool_duas"),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.2.dp, greenAccent.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(greenAccent.copy(alpha = 0.16f))
                                                .border(1.dp, greenAccent.copy(alpha = 0.4f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Filled.PanTool, contentDescription = "أدعية المناسك", tint = greenAccent, modifier = Modifier.size(20.dp))
                                        }
                                        Column {
                                            Text(
                                                text = "أدعية المناسك المأثورة",
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 15.5.sp
                                            )
                                            Text(
                                                text = DigitFormatter.format("${HajjUmrahDataset.ritualDuas.size} أدعية شاملة للتلبية والطواف والسعي وعرفة", digitType),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 11.5.sp
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "فتح أدعية المناسك",
                                        tint = GoldAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                                ) {
                                    Text(
                                        text = "«لَبَّيْكَ اللَّهُمَّ لَبَّيْكَ، لَبَّيْكَ لَا شَرِيكَ لَكَ لَبَّيْكَ...»",
                                        color = GoldAccent,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }

                HajjHubView.HAJJ_LIST, HajjHubView.UMRAH_LIST -> {
                    val isUmrah = currentView == HajjHubView.UMRAH_LIST
                    val steps = if (isUmrah) HajjUmrahDataset.umrahSteps else HajjUmrahDataset.hajjSteps
                    val readSet = if (isUmrah) umrahReadSteps else hajjReadSteps
                    val nextUnread = steps.firstOrNull { it.id !in readSet } ?: steps.first()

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
                            fontSize = scaledSp(22),
                            fontFamily = fontFamily,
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
                            fontSize = scaledSp(16),
                            fontFamily = fontFamily,
                            lineHeight = ((16 + fontSizeDelta).coerceIn(10, 34) + 11).sp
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
                                    fontSize = scaledSp(17),
                                    fontFamily = fontFamily,
                                    lineHeight = ((17 + fontSizeDelta).coerceIn(10, 34) + 11).sp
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

                        OutlinedButton(
                            onClick = { currentView = HajjHubView.RITUAL_DUAS },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Filled.PanTool, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("فتح أدعية المناسك المأثورة")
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
                                        Text(dua.titleAr, color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = scaledSp(15), fontFamily = fontFamily)
                                        Text(dua.categoryAr, color = greenAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Text(
                                        text = dua.duaAr,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = scaledSp(16),
                                        fontFamily = fontFamily,
                                        lineHeight = ((16 + fontSizeDelta).coerceIn(10, 34) + 11).sp
                                    )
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
private fun KaabaIllustration(isNight: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val skyColors = if (isNight) {
            listOf(Color(0xFF061626), Color(0xFF0E3040))
        } else {
            listOf(Color(0xFF0B4F3E), Color(0xFF177059))
        }
        drawRect(brush = Brush.verticalGradient(skyColors))
        drawRect(
            color = if (isNight) Color(0xFF0E1D2B) else Color(0xFF08382C),
            topLeft = Offset(0f, size.height * 0.78f),
            size = Size(size.width, size.height * 0.22f)
        )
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
        drawRect(
            color = Color(0xFFD4AF37),
            topLeft = Offset(left, top + kaabaH * 0.2f),
            size = Size(kaabaW, kaabaH * 0.13f)
        )
        drawRect(
            color = Color(0xFFB48811),
            topLeft = Offset(left + kaabaW * 0.56f, top + kaabaH * 0.48f),
            size = Size(kaabaW * 0.18f, kaabaH * 0.36f)
        )
    }
}
