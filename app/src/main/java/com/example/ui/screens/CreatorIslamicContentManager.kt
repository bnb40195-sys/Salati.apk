package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.CustomContentManager
import com.example.data.local.IslamPillarEntry
import com.example.data.local.PrayerDefinitionEntry
import com.example.data.local.RuqyahData
import com.example.data.local.RuqyahEntry
import com.example.data.models.DhikrItem
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

private val creatorAthkarCategoryOptions = listOf(
    "post_prayer" to "بعد الصلاة",
    "morning" to "أذكار الصباح",
    "evening" to "أذكار المساء",
    "sleep_adhkar" to "أذكار النوم",
    "wakeup_adhkar" to "أذكار الاستيقاظ",
    "adhan_adhkar" to "أذكار الآذان",
    "wudu_toilet" to "الخلاء والوضوء",
    "home_mosque" to "المنزل والمسجد",
    "prayer_pillars" to "الصلاة والاستخارة والوتر",
    "food_travel_daily" to "الطعام والسفر والمطر",
    "salawat" to "الصلاة على النبي ﷺ",
    "tasbih_istighfar" to "تسبيح واستغفار",
    "duas" to "أدعية قرآنية",
    "prophetic" to "أدعية نبوية",
    "distress_relief" to "تفريج الهم والكرب",
    "healing_ruqyah" to "الشفاء والرقية",
    "parents_family" to "الوالدين والذرية",
    "forgiveness_repentance" to "التوبة والاستغفار",
    "friday_night" to "يوم الجمعة وقيام الليل"
)

@Composable
fun CreatorIslamicContentManager(
    adhkarItems: List<DhikrItem>,
    prayerDefinitions: List<PrayerDefinitionEntry>,
    islamPillars: List<IslamPillarEntry>,
    imanPillars: List<IslamPillarEntry>,
    ruqyahItems: List<RuqyahEntry>,
    contentManager: CustomContentManager
) {
    var selectedSection by remember { mutableStateOf(0) }
    var searchText by remember { mutableStateOf("") }

    // Athkar Dialog States
    var editingDhikr by remember { mutableStateOf<DhikrItem?>(null) }
    var showAddDhikr by remember { mutableStateOf(false) }
    var deletingDhikr by remember { mutableStateOf<DhikrItem?>(null) }
    var dhikrCategory by remember { mutableStateOf("duas") }
    var dhikrText by remember { mutableStateOf("") }
    var dhikrBenefit by remember { mutableStateOf("") }
    var dhikrSource by remember { mutableStateOf("") }
    var dhikrCount by remember { mutableStateOf("1") }

    // Prayer Definition Dialog States
    var editingPrayer by remember { mutableStateOf<PrayerDefinitionEntry?>(null) }
    var showAddPrayer by remember { mutableStateOf(false) }
    var deletingPrayer by remember { mutableStateOf<PrayerDefinitionEntry?>(null) }
    var prayerTitle by remember { mutableStateOf("") }
    var prayerRuling by remember { mutableStateOf("") }
    var prayerRakaat by remember { mutableStateOf("") }
    var prayerTime by remember { mutableStateOf("") }
    var prayerDef by remember { mutableStateOf("") }
    var prayerHow by remember { mutableStateOf("") }
    var prayerDua by remember { mutableStateOf("") }
    var prayerSource by remember { mutableStateOf("") }

    // Pillar (Islam or Iman) Dialog States
    var pillarModeIsIman by remember { mutableStateOf(false) }
    var editingPillar by remember { mutableStateOf<IslamPillarEntry?>(null) }
    var showAddPillar by remember { mutableStateOf(false) }
    var deletingPillar by remember { mutableStateOf<IslamPillarEntry?>(null) }
    var pillarTitle by remember { mutableStateOf("") }
    var pillarSubtitle by remember { mutableStateOf("") }
    var pillarDef by remember { mutableStateOf("") }
    var pillarEvidence by remember { mutableStateOf("") }
    var pillarConditions by remember { mutableStateOf("") }
    var pillarGuidance by remember { mutableStateOf("") }

    // Ruqyah Dialog States
    var editingRuqyah by remember { mutableStateOf<RuqyahEntry?>(null) }
    var showAddRuqyah by remember { mutableStateOf(false) }
    var deletingRuqyah by remember { mutableStateOf<RuqyahEntry?>(null) }
    var ruqyahTitle by remember { mutableStateOf("") }
    var ruqyahCategory by remember { mutableStateOf("آيات الشفاء") }
    var ruqyahText by remember { mutableStateOf("") }
    var ruqyahRepeat by remember { mutableStateOf("3") }
    var ruqyahBenefit by remember { mutableStateOf("") }
    var ruqyahSource by remember { mutableStateOf("") }

    var pendingResetSection by remember { mutableStateOf<Int?>(null) }

    val asmaulHusna by contentManager.asmaulHusna.collectAsStateWithLifecycle()
    val battles by contentManager.battles.collectAsStateWithLifecycle()
    val majorConquests by contentManager.majorConquests.collectAsStateWithLifecycle()
    val majorSaraya by contentManager.majorSaraya.collectAsStateWithLifecycle()
    val inventions by contentManager.inventions.collectAsStateWithLifecycle()
    val hijriMonths by contentManager.hijriMonths.collectAsStateWithLifecycle()
    val hijriGuides by contentManager.hijriGuides.collectAsStateWithLifecycle()
    val tawheedDivisions by contentManager.tawheedDivisions.collectAsStateWithLifecycle()
    val tawheedConditions by contentManager.tawheedConditions.collectAsStateWithLifecycle()
    val islamNullifiers by contentManager.islamNullifiers.collectAsStateWithLifecycle()
    val minorSigns by contentManager.minorSigns.collectAsStateWithLifecycle()
    val majorSigns by contentManager.majorSigns.collectAsStateWithLifecycle()
    val sunnahHadiths by contentManager.sunnahHadiths.collectAsStateWithLifecycle()

    val subTabs = listOf(
        "الأذكار والأدعية (${adhkarItems.size})",
        "الصلوات (${prayerDefinitions.size})",
        "أركان الإسلام (${islamPillars.size})",
        "أركان الإيمان (${imanPillars.size})",
        "الرقية الشرعية (${ruqyahItems.size})",
        "أسماء الله الحسنى (${asmaulHusna.size})",
        "الغزوات والفتوحات (${battles.size + majorConquests.size + majorSaraya.size})",
        "اختراعات المسلمين (${inventions.size})",
        "الأشهر الهجرية (${hijriMonths.size + hijriGuides.size})",
        "التوحيد والعقيدة (${tawheedDivisions.size + tawheedConditions.size + islamNullifiers.size})",
        "علامات الساعة (${minorSigns.size + majorSigns.size})",
        "الأحاديث النبوية (${sunnahHadiths.size})"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("creator_islamic_content_manager"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "إدارة الأذكار والمعلومات الإسلامية",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = GoldAccent
        )
        Text(
            text = "إضافة أو تعديل أو حذف أو استعادة جميع أقسام الأذكار والمعلومات الإسلامية والأحاديث",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        ScrollableTabRow(
            selectedTabIndex = selectedSection,
            edgePadding = 4.dp,
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            contentColor = GoldAccent,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
        ) {
            subTabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedSection == idx,
                    onClick = { selectedSection = idx; searchText = "" },
                    modifier = Modifier.testTag("creator_islamic_tab_$idx"),
                    text = {
                        Text(
                            text = label,
                            fontSize = 11.5.sp,
                            fontWeight = if (selectedSection == idx) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            placeholder = { Text("بحث سريع داخل القسم...", fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = GoldAccent) },
            trailingIcon = {
                if (searchText.isNotEmpty()) {
                    IconButton(onClick = { searchText = "" }) {
                        Icon(Icons.Filled.Clear, contentDescription = "مسح")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("creator_islamic_search_input")
        )

        if (selectedSection >= 5) {
            CreatorExtendedIslamicManager(
                section = selectedSection,
                searchText = searchText,
                contentManager = contentManager,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                    Button(
                        onClick = {
                            when (selectedSection) {
                                0 -> {
                                    dhikrCategory = "duas"
                                    dhikrText = ""
                                    dhikrBenefit = ""
                                    dhikrSource = ""
                                    dhikrCount = "1"
                                    showAddDhikr = true
                                }
                                1 -> {
                                    prayerTitle = ""
                                    prayerRuling = "سنة مستحبة"
                                    prayerRakaat = "ركعتان"
                                    prayerTime = ""
                                    prayerDef = ""
                                    prayerHow = ""
                                    prayerDua = ""
                                    prayerSource = ""
                                    showAddPrayer = true
                                }
                                2 -> {
                                    pillarModeIsIman = false
                                    pillarTitle = ""; pillarSubtitle = ""; pillarDef = ""
                                    pillarEvidence = ""; pillarConditions = ""; pillarGuidance = ""
                                    showAddPillar = true
                                }
                                3 -> {
                                    pillarModeIsIman = true
                                    pillarTitle = ""; pillarSubtitle = ""; pillarDef = ""
                                    pillarEvidence = ""; pillarConditions = ""; pillarGuidance = ""
                                    showAddPillar = true
                                }
                                else -> {
                                    ruqyahTitle = ""
                                    ruqyahCategory = "آيات الشفاء"
                                    ruqyahText = ""
                                    ruqyahRepeat = "3"
                                    ruqyahBenefit = ""
                                    ruqyahSource = ""
                                    showAddRuqyah = true
                                }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("creator_islamic_add_btn")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            when (selectedSection) {
                                0 -> "إضافة ذكر أو دعاء"
                                1 -> "إضافة تعريف صلاة"
                                2 -> "إضافة ركن إسلام"
                                3 -> "إضافة ركن إيمان"
                                else -> "إضافة رقية شرعية"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = { pendingResetSection = selectedSection },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Filled.RestartAlt, contentDescription = "استعادة الافتراضي", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("استعادة", fontSize = 11.sp)
                    }
                }
            }

        when (selectedSection) {
            0 -> {
                val filtered = adhkarItems.filter {
                    searchText.isBlank() ||
                        it.textAr.contains(searchText, ignoreCase = true) ||
                        it.benefitAr.contains(searchText, ignoreCase = true) ||
                        it.category.contains(searchText, ignoreCase = true)
                }
                items(filtered, key = { it.id }) { dhikr ->
                    val catLabel = creatorAthkarCategoryOptions.find { it.first == dhikr.category }?.second ?: dhikr.category
                    CreatorCrudCard(
                        title = dhikr.textAr,
                        badge = "$catLabel • ×${dhikr.targetCount}",
                        subtitle = dhikr.benefitAr.ifBlank { dhikr.sourceAr },
                        onEdit = {
                            editingDhikr = dhikr
                            dhikrCategory = dhikr.category
                            dhikrText = dhikr.textAr
                            dhikrBenefit = dhikr.benefitAr
                            dhikrSource = dhikr.sourceAr
                            dhikrCount = dhikr.targetCount.toString()
                        },
                        onDelete = { deletingDhikr = dhikr }
                    )
                }
            }

            1 -> {
                val filtered = prayerDefinitions.filter {
                    searchText.isBlank() ||
                        it.titleAr.contains(searchText, ignoreCase = true) ||
                        it.rulingAr.contains(searchText, ignoreCase = true)
                }
                items(filtered, key = { it.id }) { prayer ->
                    CreatorCrudCard(
                        title = prayer.titleAr,
                        badge = prayer.rulingAr,
                        subtitle = "${prayer.rakaatAr} — ${prayer.timeAr}",
                        onEdit = {
                            editingPrayer = prayer
                            prayerTitle = prayer.titleAr
                            prayerRuling = prayer.rulingAr
                            prayerRakaat = prayer.rakaatAr
                            prayerTime = prayer.timeAr
                            prayerDef = prayer.definitionAndVirtueAr
                            prayerHow = prayer.howToPerformAr
                            prayerDua = prayer.specialSupplicationAr
                            prayerSource = prayer.sourceAr
                        },
                        onDelete = { deletingPrayer = prayer }
                    )
                }
            }

            2, 3 -> {
                val isIman = selectedSection == 3
                val list = (if (isIman) imanPillars else islamPillars).filter {
                    searchText.isBlank() ||
                        it.titleAr.contains(searchText, ignoreCase = true) ||
                        it.subtitleAr.contains(searchText, ignoreCase = true)
                }
                items(list, key = { it.id }) { pillar ->
                    CreatorCrudCard(
                        title = "${pillar.orderNumber}. ${pillar.titleAr}",
                        badge = if (isIman) "أركان الإيمان" else "أركان الإسلام",
                        subtitle = pillar.subtitleAr.ifBlank { pillar.definitionAr },
                        onEdit = {
                            pillarModeIsIman = isIman
                            editingPillar = pillar
                            pillarTitle = pillar.titleAr
                            pillarSubtitle = pillar.subtitleAr
                            pillarDef = pillar.definitionAr
                            pillarEvidence = pillar.evidenceAr
                            pillarConditions = pillar.conditionsAndPillarsAr
                            pillarGuidance = pillar.practicalGuidanceAr
                        },
                        onDelete = {
                            pillarModeIsIman = isIman
                            deletingPillar = pillar
                        }
                    )
                }
            }

            else -> {
                val filtered = ruqyahItems.filter {
                    searchText.isBlank() ||
                        it.titleAr.contains(searchText, ignoreCase = true) ||
                        it.textAr.contains(searchText, ignoreCase = true)
                }
                items(filtered, key = { it.id }) { item ->
                    CreatorCrudCard(
                        title = item.titleAr,
                        badge = "${item.categoryAr} • ×${item.repeatCount}",
                        subtitle = item.textAr,
                        onEdit = {
                            editingRuqyah = item
                            ruqyahTitle = item.titleAr
                            ruqyahCategory = item.categoryAr
                            ruqyahText = item.textAr
                            ruqyahRepeat = item.repeatCount.toString()
                            ruqyahBenefit = item.explanationAndBenefitAr
                            ruqyahSource = item.sourceAr
                        },
                        onDelete = { deletingRuqyah = item }
                    )
                }
            }
        }
    }
    }
    }

    // Add / Edit Dhikr Dialog
    if (showAddDhikr || editingDhikr != null) {
        val isEdit = editingDhikr != null
        AlertDialog(
            onDismissRequest = { showAddDhikr = false; editingDhikr = null },
            title = { Text(if (isEdit) "تعديل الذكر أو الدعاء" else "إضافة ذكر أو دعاء جديد", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("التصنيف:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(creatorAthkarCategoryOptions) { (catId, catName) ->
                            FilterChip(
                                selected = dhikrCategory == catId,
                                onClick = { dhikrCategory = catId },
                                label = { Text(catName, fontSize = 11.sp) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = dhikrText,
                        onValueChange = { dhikrText = it },
                        label = { Text("نص الذكر أو الدعاء") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = dhikrBenefit,
                        onValueChange = { dhikrBenefit = it },
                        label = { Text("الفضل والفائدة") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = dhikrCount,
                            onValueChange = { dhikrCount = it.filter { ch -> ch.isDigit() }.take(3) },
                            label = { Text("التكرار") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = dhikrSource,
                            onValueChange = { dhikrSource = it },
                            label = { Text("المصدر") },
                            modifier = Modifier.weight(2f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (dhikrText.isNotBlank()) {
                        val cnt = dhikrCount.toIntOrNull()?.coerceAtLeast(1) ?: 1
                        if (isEdit) {
                            contentManager.updateDhikr(editingDhikr!!.id, dhikrCategory, dhikrText, dhikrBenefit, cnt, dhikrSource)
                        } else {
                            contentManager.addDhikr(dhikrCategory, dhikrText, dhikrBenefit, cnt, dhikrSource)
                        }
                        showAddDhikr = false
                        editingDhikr = null
                    }
                }) { Text(if (isEdit) "حفظ التعديل" else "إضافة") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDhikr = false; editingDhikr = null }) { Text("إلغاء") }
            }
        )
    }

    if (deletingDhikr != null) {
        val d = deletingDhikr!!
        AlertDialog(
            onDismissRequest = { deletingDhikr = null },
            title = { Text("حذف الذكر / الدعاء", fontWeight = FontWeight.Bold) },
            text = { Text("هل تريد حذف هذا الذكر نهائياً؟\n${d.textAr.take(80)}") },
            confirmButton = {
                Button(
                    onClick = { contentManager.deleteDhikr(d.id); deletingDhikr = null },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("حذف") }
            },
            dismissButton = { TextButton(onClick = { deletingDhikr = null }) { Text("إلغاء") } }
        )
    }

    // Add / Edit Prayer Definition Dialog
    if (showAddPrayer || editingPrayer != null) {
        val isEdit = editingPrayer != null
        AlertDialog(
            onDismissRequest = { showAddPrayer = false; editingPrayer = null },
            title = { Text(if (isEdit) "تعديل تعريف الصلاة" else "إضافة تعريف صلاة جديد", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = prayerTitle, onValueChange = { prayerTitle = it }, label = { Text("اسم الصلاة") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = prayerRuling, onValueChange = { prayerRuling = it }, label = { Text("الحكم الشرعي") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = prayerRakaat, onValueChange = { prayerRakaat = it }, label = { Text("عدد الركعات") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = prayerTime, onValueChange = { prayerTime = it }, label = { Text("الوقت") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = prayerDef, onValueChange = { prayerDef = it }, label = { Text("التعريف والفضل") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = prayerHow, onValueChange = { prayerHow = it }, label = { Text("صفة الأداء") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = prayerDua, onValueChange = { prayerDua = it }, label = { Text("الدعاء المأثور") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = prayerSource, onValueChange = { prayerSource = it }, label = { Text("المصدر") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (prayerTitle.isNotBlank()) {
                        if (isEdit) {
                            contentManager.updatePrayerDefinition(editingPrayer!!.id, prayerTitle, prayerRuling, prayerRakaat, prayerTime, prayerDef, prayerHow, prayerDua, prayerSource)
                        } else {
                            contentManager.addPrayerDefinition(prayerTitle, prayerRuling, prayerRakaat, prayerTime, prayerDef, prayerHow, prayerDua, prayerSource)
                        }
                        showAddPrayer = false
                        editingPrayer = null
                    }
                }) { Text(if (isEdit) "حفظ التعديل" else "إضافة") }
            },
            dismissButton = { TextButton(onClick = { showAddPrayer = false; editingPrayer = null }) { Text("إلغاء") } }
        )
    }

    if (deletingPrayer != null) {
        val pr = deletingPrayer!!
        AlertDialog(
            onDismissRequest = { deletingPrayer = null },
            title = { Text("حذف الصلاة", fontWeight = FontWeight.Bold) },
            text = { Text("هل تريد حذف \"${pr.titleAr}\" من قائمة تعريف الصلوات؟") },
            confirmButton = {
                Button(
                    onClick = { contentManager.deletePrayerDefinition(pr.id); deletingPrayer = null },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("حذف") }
            },
            dismissButton = { TextButton(onClick = { deletingPrayer = null }) { Text("إلغاء") } }
        )
    }

    // Add / Edit Pillar (Islam / Iman) Dialog
    if (showAddPillar || editingPillar != null) {
        val isEdit = editingPillar != null
        val kindTitle = if (pillarModeIsIman) "ركن الإيمان" else "ركن الإسلام"
        AlertDialog(
            onDismissRequest = { showAddPillar = false; editingPillar = null },
            title = { Text(if (isEdit) "تعديل $kindTitle" else "إضافة $kindTitle", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = pillarTitle, onValueChange = { pillarTitle = it }, label = { Text("اسم الركن") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = pillarSubtitle, onValueChange = { pillarSubtitle = it }, label = { Text("العنوان الفرعي") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = pillarDef, onValueChange = { pillarDef = it }, label = { Text("التعريف والبيان") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = pillarEvidence, onValueChange = { pillarEvidence = it }, label = { Text("الأدلة من القرآن والسنة") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = pillarConditions, onValueChange = { pillarConditions = it }, label = { Text("الشروط والأحكام") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = pillarGuidance, onValueChange = { pillarGuidance = it }, label = { Text("التطبيق العملي") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (pillarTitle.isNotBlank()) {
                        if (isEdit) {
                            if (pillarModeIsIman) {
                                contentManager.updateImanPillar(editingPillar!!.id, pillarTitle, pillarSubtitle, pillarDef, pillarEvidence, pillarConditions, pillarGuidance)
                            } else {
                                contentManager.updateIslamPillar(editingPillar!!.id, pillarTitle, pillarSubtitle, pillarDef, pillarEvidence, pillarConditions, pillarGuidance)
                            }
                        } else {
                            if (pillarModeIsIman) {
                                contentManager.addImanPillar(pillarTitle, pillarSubtitle, pillarDef, pillarEvidence, pillarConditions, pillarGuidance)
                            } else {
                                contentManager.addIslamPillar(pillarTitle, pillarSubtitle, pillarDef, pillarEvidence, pillarConditions, pillarGuidance)
                            }
                        }
                        showAddPillar = false
                        editingPillar = null
                    }
                }) { Text(if (isEdit) "حفظ التعديل" else "إضافة") }
            },
            dismissButton = { TextButton(onClick = { showAddPillar = false; editingPillar = null }) { Text("إلغاء") } }
        )
    }

    if (deletingPillar != null) {
        val pl = deletingPillar!!
        AlertDialog(
            onDismissRequest = { deletingPillar = null },
            title = { Text("حذف الركن", fontWeight = FontWeight.Bold) },
            text = { Text("هل تريد حذف \"${pl.titleAr}\" نهائياً؟") },
            confirmButton = {
                Button(
                    onClick = {
                        if (pillarModeIsIman) contentManager.deleteImanPillar(pl.id)
                        else contentManager.deleteIslamPillar(pl.id)
                        deletingPillar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("حذف") }
            },
            dismissButton = { TextButton(onClick = { deletingPillar = null }) { Text("إلغاء") } }
        )
    }

    // Add / Edit Ruqyah Dialog
    if (showAddRuqyah || editingRuqyah != null) {
        val isEdit = editingRuqyah != null
        AlertDialog(
            onDismissRequest = { showAddRuqyah = false; editingRuqyah = null },
            title = { Text(if (isEdit) "تعديل الرقية الشرعية" else "إضافة رقية شرعية جديدة", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = ruqyahTitle, onValueChange = { ruqyahTitle = it }, label = { Text("عنوان الرقية") }, modifier = Modifier.fillMaxWidth())
                    androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(RuqyahData.categories.filter { it != "الكل" }) { cat ->
                            FilterChip(selected = ruqyahCategory == cat, onClick = { ruqyahCategory = cat }, label = { Text(cat, fontSize = 11.sp) })
                        }
                    }
                    OutlinedTextField(value = ruqyahText, onValueChange = { ruqyahText = it }, label = { Text("نص الآية أو الدعاء") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ruqyahRepeat,
                            onValueChange = { ruqyahRepeat = it.filter { ch -> ch.isDigit() }.take(3) },
                            label = { Text("التكرار") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(value = ruqyahSource, onValueChange = { ruqyahSource = it }, label = { Text("المصدر") }, modifier = Modifier.weight(2f))
                    }
                    OutlinedTextField(value = ruqyahBenefit, onValueChange = { ruqyahBenefit = it }, label = { Text("الفضل والتوضيح") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (ruqyahTitle.isNotBlank() && ruqyahText.isNotBlank()) {
                        val rep = ruqyahRepeat.toIntOrNull()?.coerceAtLeast(1) ?: 1
                        if (isEdit) {
                            contentManager.updateRuqyah(editingRuqyah!!.id, ruqyahTitle, ruqyahCategory, ruqyahText, rep, ruqyahBenefit, ruqyahSource)
                        } else {
                            contentManager.addRuqyah(ruqyahTitle, ruqyahCategory, ruqyahText, rep, ruqyahBenefit, ruqyahSource)
                        }
                        showAddRuqyah = false
                        editingRuqyah = null
                    }
                }) { Text(if (isEdit) "حفظ التعديل" else "إضافة") }
            },
            dismissButton = { TextButton(onClick = { showAddRuqyah = false; editingRuqyah = null }) { Text("إلغاء") } }
        )
    }

    if (deletingRuqyah != null) {
        val rq = deletingRuqyah!!
        AlertDialog(
            onDismissRequest = { deletingRuqyah = null },
            title = { Text("حذف الرقية", fontWeight = FontWeight.Bold) },
            text = { Text("هل تريد حذف \"${rq.titleAr}\"؟") },
            confirmButton = {
                Button(
                    onClick = { contentManager.deleteRuqyah(rq.id); deletingRuqyah = null },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("حذف") }
            },
            dismissButton = { TextButton(onClick = { deletingRuqyah = null }) { Text("إلغاء") } }
        )
    }
    pendingResetSection?.let { sec ->
        CreatorConfirmDialog(
            title = "استعادة البيانات الافتراضية",
            message = "هل تريد استعادة المحتوى الأصلي لهذا القسم واستبدال التعديلات الحالية؟",
            confirmLabel = "استعادة",
            isDestructive = false,
            onDismiss = { pendingResetSection = null },
            onConfirm = {
                when (sec) {
                    0 -> contentManager.resetAdhkar()
                    1 -> contentManager.resetPrayerDefinitions()
                    2 -> contentManager.resetIslamPillars()
                    3 -> contentManager.resetImanPillars()
                    else -> contentManager.resetRuqyah()
                }
                pendingResetSection = null
            }
        )
    }
}

@Composable
internal fun CreatorCrudCard(
    title: String,
    badge: String,
    subtitle: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    editTestTag: String? = null,
    deleteTestTag: String? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = GoldAccent.copy(alpha = 0.14f),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Text(
                        text = badge,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEdit,
                        modifier = if (editTestTag != null) Modifier.testTag(editTestTag) else Modifier
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = "تعديل", tint = EmeraldLight, modifier = Modifier.size(19.dp))
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = if (deleteTestTag != null) Modifier.testTag(deleteTestTag) else Modifier
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(19.dp))
                    }
                }
            }
            Text(
                text = title,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
