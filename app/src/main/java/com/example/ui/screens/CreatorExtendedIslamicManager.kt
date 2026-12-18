package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AsmaulHusnaEntry
import com.example.data.local.CustomContentManager
import com.example.data.local.HijriGuideTopic
import com.example.data.local.HijriMonthEntry
import com.example.data.models.BattleInfo
import com.example.data.models.Hadith
import com.example.data.models.InventionInfo

@Composable
internal fun CreatorExtendedIslamicManager(
    section: Int,
    searchText: String,
    contentManager: CustomContentManager,
    modifier: Modifier = Modifier
) {
    when (section) {
        5 -> CreatorAsmaulHusnaManager(searchText, contentManager, modifier)
        6 -> CreatorBattlesManager(searchText, contentManager, modifier)
        7 -> CreatorInventionsManager(searchText, contentManager, modifier)
        8 -> CreatorHijriMonthsManager(searchText, contentManager, modifier)
        9, 10 -> CreatorCreedAndSignsManager(section, searchText, contentManager, modifier)
        11 -> CreatorHadithsManager(searchText, contentManager, modifier)
    }
}

@Composable
private fun CreatorAsmaulHusnaManager(
    searchText: String,
    contentManager: CustomContentManager,
    modifier: Modifier
) {
    val store = contentManager.extendedIslamicStore
    val items by contentManager.asmaulHusna.collectAsStateWithLifecycle()
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<AsmaulHusnaEntry?>(null) }
    var deleting by remember { mutableStateOf<AsmaulHusnaEntry?>(null) }
    var showReset by remember { mutableStateOf(false) }

    val filtered = remember(items, searchText) {
        if (searchText.isBlank()) items
        else items.filter {
            it.nameAr.contains(searchText, true) || it.meaningAr.contains(searchText, true)
        }
    }

    LazyColumn(
        modifier = modifier.testTag("creator_asma_list"),
        contentPadding = PaddingValues(bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            CreatorActionBar("إضافة اسم من الأسماء الحسنى", "creator_asma_add_btn", "creator_asma_reset_btn", { showAdd = true }, { showReset = true })
        }
        if (filtered.isEmpty()) item { CreatorEmptyStateCard("لا توجد أسماء مطابقة") }
        else itemsIndexed(filtered, key = { i, e -> "asma_${e.id}_$i" }) { i, e ->
            CreatorCrudCard(
                title = "${e.orderNumber}. ${e.nameAr}",
                badge = "أسماء الله الحسنى",
                subtitle = e.meaningAr.ifBlank { e.explanationAr },
                onEdit = { editing = e },
                onDelete = { deleting = e },
                editTestTag = "creator_asma_edit_$i",
                deleteTestTag = "creator_asma_delete_$i"
            )
        }
    }

    if (showAdd || editing != null) {
        val e = editing
        CreatorFieldsDialog(
            dialogKey = e?.id ?: "add_asma",
            title = if (e != null) "تعديل الاسم الشريف" else "إضافة اسم جديد",
            confirmLabel = if (e != null) "حفظ التعديل" else "إضافة",
            fields = listOf(
                CreatorFieldSpec("name", "الاسم", e?.nameAr.orEmpty(), singleLine = true, required = true),
                CreatorFieldSpec("meaning", "المعنى المختصر", e?.meaningAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("explanation", "الشرح والتفصيل", e?.explanationAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("evidence", "الدليل من القرآن والسنة", e?.evidenceAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("benefit", "أثر الإيمان والدعاء به", e?.invocationBenefitAr.orEmpty(), minLines = 2)
            ),
            onDismiss = { showAdd = false; editing = null },
            onConfirm = { v, _ ->
                if (e != null) store.updateAsmaulHusna(e.id, v["name"].orEmpty(), v["meaning"].orEmpty(), v["explanation"].orEmpty(), v["evidence"].orEmpty(), v["benefit"].orEmpty())
                else store.addAsmaulHusna(v["name"].orEmpty(), v["meaning"].orEmpty(), v["explanation"].orEmpty(), v["evidence"].orEmpty(), v["benefit"].orEmpty())
                showAdd = false; editing = null
            }
        )
    }
    deleting?.let { e ->
        CreatorConfirmDialog("حذف الاسم", "هل تريد حذف \"${e.nameAr}\"؟", onDismiss = { deleting = null }) {
            store.deleteAsmaulHusna(e.id); deleting = null
        }
    }
    if (showReset) {
        CreatorConfirmDialog("استعادة أسماء الله الحسنى", "هل تريد استعادة القائمة الأصلية كاملة؟", "استعادة", false, { showReset = false }) {
            store.resetAsmaulHusna(); showReset = false
        }
    }
}

@Composable
private fun CreatorBattlesManager(
    searchText: String,
    contentManager: CustomContentManager,
    modifier: Modifier
) {
    val store = contentManager.extendedIslamicStore
    val battles by contentManager.battles.collectAsStateWithLifecycle()
    val conquests by contentManager.majorConquests.collectAsStateWithLifecycle()
    val saraya by contentManager.majorSaraya.collectAsStateWithLifecycle()

    var subTab by remember { mutableIntStateOf(0) } // 0=battle, 1=conquest, 2=saraya
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<BattleInfo?>(null) }
    var deleting by remember { mutableStateOf<BattleInfo?>(null) }
    var showReset by remember { mutableStateOf(false) }

    val groupKey = when (subTab) {
        1 -> "conquest"
        2 -> "saraya"
        else -> "battle"
    }
    val currentList = when (subTab) {
        1 -> conquests
        2 -> saraya
        else -> battles
    }
    val filtered = remember(currentList, searchText) {
        if (searchText.isBlank()) currentList
        else currentList.filter {
            it.nameAr.contains(searchText, true) ||
                it.leaderMuslims.contains(searchText, true) ||
                it.detailsAr.contains(searchText, true)
        }
    }
    val chips = listOf("الغزوات (${battles.size})", "الفتوحات (${conquests.size})", "السرايا (${saraya.size})")

    LazyColumn(
        modifier = modifier.testTag("creator_battles_list"),
        contentPadding = PaddingValues(bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(chips) { idx, label ->
                    FilterChip(
                        selected = subTab == idx,
                        onClick = { subTab = idx },
                        label = { Text(label, fontSize = 12.sp) },
                        modifier = Modifier.testTag("creator_battles_chip_$idx")
                    )
                }
            }
        }
        item {
            val addLabel = when (subTab) {
                1 -> "إضافة فتح إسلامي"
                2 -> "إضافة سرية"
                else -> "إضافة غزوة"
            }
            CreatorActionBar(addLabel, "creator_battles_add_btn", "creator_battles_reset_btn", { showAdd = true }, { showReset = true })
        }
        if (filtered.isEmpty()) item { CreatorEmptyStateCard("لا توجد عناصر مطابقة") }
        else itemsIndexed(filtered, key = { i, e -> "${groupKey}_${e.id}_$i" }) { i, e ->
            CreatorCrudCard(
                title = e.nameAr,
                badge = e.yearH.ifBlank { e.yearG.ifBlank { "تاريخ إسلامي" } },
                subtitle = e.resultAr.ifBlank { e.detailsAr },
                onEdit = { editing = e },
                onDelete = { deleting = e },
                editTestTag = "creator_battle_edit_$i",
                deleteTestTag = "creator_battle_delete_$i"
            )
        }
    }

    if (showAdd || editing != null) {
        val e = editing
        CreatorFieldsDialog(
            dialogKey = e?.id ?: "add_$groupKey",
            title = if (e != null) "تعديل السجل" else "إضافة سجل جديد",
            confirmLabel = if (e != null) "حفظ التعديل" else "إضافة",
            fields = listOf(
                CreatorFieldSpec("name", "الاسم", e?.nameAr.orEmpty(), required = true),
                CreatorFieldSpec("yearH", "السنة الهجرية", e?.yearH.orEmpty(), singleLine = true),
                CreatorFieldSpec("yearG", "السنة الميلادية", e?.yearG.orEmpty(), singleLine = true),
                CreatorFieldSpec("leader", "قائد المسلمين", e?.leaderMuslims.orEmpty(), singleLine = true),
                CreatorFieldSpec("sides", "الأطراف", e?.sidesAr.orEmpty(), singleLine = true),
                CreatorFieldSpec("details", "التفاصيل", e?.detailsAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("result", "النتيجة", e?.resultAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("causes", "الأسباب", e?.causesAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("events", "الأحداث", e?.eventsAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("lessons", "الدروس والعبر", e?.lessonsAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("verses", "الآيات القرآنية", e?.quranVerses.orEmpty(), minLines = 2)
            ),
            toggleLabel = "معركة كبرى / رئيسية",
            initialToggle = e?.isMajor ?: (subTab != 2),
            onDismiss = { showAdd = false; editing = null },
            onConfirm = { v, isMajor ->
                val info = (e ?: BattleInfo("", "", "", "", "", "", "", "")).copy(
                    nameAr = v["name"].orEmpty(),
                    yearH = v["yearH"].orEmpty(),
                    yearG = v["yearG"].orEmpty(),
                    leaderMuslims = v["leader"].orEmpty(),
                    sidesAr = v["sides"].orEmpty(),
                    detailsAr = v["details"].orEmpty(),
                    resultAr = v["result"].orEmpty(),
                    causesAr = v["causes"].orEmpty(),
                    eventsAr = v["events"].orEmpty(),
                    lessonsAr = v["lessons"].orEmpty(),
                    quranVerses = v["verses"].orEmpty(),
                    isMajor = isMajor
                )
                if (e != null) store.updateBattle(groupKey, info) else store.addBattle(groupKey, info)
                showAdd = false; editing = null
            }
        )
    }
    deleting?.let { e ->
        CreatorConfirmDialog("حذف السجل", "هل تريد حذف \"${e.nameAr}\"؟", onDismiss = { deleting = null }) {
            store.deleteBattle(groupKey, e.id); deleting = null
        }
    }
    if (showReset) {
        CreatorConfirmDialog("استعادة القائمة", "هل تريد استعادة القائمة الأصلية لهذا القسم؟", "استعادة", false, { showReset = false }) {
            store.resetBattles(groupKey); showReset = false
        }
    }
}

@Composable
private fun CreatorInventionsManager(
    searchText: String,
    contentManager: CustomContentManager,
    modifier: Modifier
) {
    val store = contentManager.extendedIslamicStore
    val items by contentManager.inventions.collectAsStateWithLifecycle()
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<InventionInfo?>(null) }
    var deleting by remember { mutableStateOf<InventionInfo?>(null) }
    var showReset by remember { mutableStateOf(false) }

    val filtered = remember(items, searchText) {
        if (searchText.isBlank()) items
        else items.filter {
            it.nameAr.contains(searchText, true) ||
                it.inventorAr.contains(searchText, true) ||
                it.fieldAr.contains(searchText, true)
        }
    }

    LazyColumn(
        modifier = modifier.testTag("creator_inventions_list"),
        contentPadding = PaddingValues(bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            CreatorActionBar("إضافة اختراع إسلامي", "creator_inv_add_btn", "creator_inv_reset_btn", { showAdd = true }, { showReset = true })
        }
        if (filtered.isEmpty()) item { CreatorEmptyStateCard("لا توجد اختراعات مطابقة") }
        else itemsIndexed(filtered, key = { i, e -> "inv_${e.id}_$i" }) { i, e ->
            CreatorCrudCard(
                title = e.nameAr,
                badge = e.fieldAr.ifBlank { "علوم" },
                subtitle = "${e.inventorAr} — ${e.placeAndEraAr}",
                onEdit = { editing = e },
                onDelete = { deleting = e },
                editTestTag = "creator_inv_edit_$i",
                deleteTestTag = "creator_inv_delete_$i"
            )
        }
    }

    if (showAdd || editing != null) {
        val e = editing
        CreatorFieldsDialog(
            dialogKey = e?.id ?: "add_inv",
            title = if (e != null) "تعديل الاختراع" else "إضافة اختراع جديد",
            confirmLabel = if (e != null) "حفظ التعديل" else "إضافة",
            fields = listOf(
                CreatorFieldSpec("name", "اسم الاختراع", e?.nameAr.orEmpty(), required = true),
                CreatorFieldSpec("field", "المجال العلمي", e?.fieldAr ?: "علوم", singleLine = true),
                CreatorFieldSpec("inventor", "العالم / المخترع", e?.inventorAr.orEmpty(), singleLine = true),
                CreatorFieldSpec("era", "المكان والعصر", e?.placeAndEraAr.orEmpty(), singleLine = true),
                CreatorFieldSpec("how", "آلية العمل والتفاصيل", e?.howItWorksAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("impact", "الأثر في الحضارة", e?.impactAr.orEmpty(), minLines = 2)
            ),
            onDismiss = { showAdd = false; editing = null },
            onConfirm = { v, _ ->
                if (e != null) store.updateInvention(e.id, v["name"].orEmpty(), v["inventor"].orEmpty(), v["era"].orEmpty(), v["how"].orEmpty(), v["impact"].orEmpty(), v["field"].orEmpty())
                else store.addInvention(v["name"].orEmpty(), v["inventor"].orEmpty(), v["era"].orEmpty(), v["how"].orEmpty(), v["impact"].orEmpty(), v["field"].orEmpty())
                showAdd = false; editing = null
            }
        )
    }
    deleting?.let { e ->
        CreatorConfirmDialog("حذف الاختراع", "هل تريد حذف \"${e.nameAr}\"؟", onDismiss = { deleting = null }) {
            store.deleteInvention(e.id); deleting = null
        }
    }
    if (showReset) {
        CreatorConfirmDialog("استعادة الاختراعات", "هل تريد استعادة قائمة اختراعات المسلمين الأصلية؟", "استعادة", false, { showReset = false }) {
            store.resetInventions(); showReset = false
        }
    }
}

@Composable
private fun CreatorHijriMonthsManager(
    searchText: String,
    contentManager: CustomContentManager,
    modifier: Modifier
) {
    val store = contentManager.extendedIslamicStore
    val months by contentManager.hijriMonths.collectAsStateWithLifecycle()
    val guides by contentManager.hijriGuides.collectAsStateWithLifecycle()

    var subTab by remember { mutableIntStateOf(0) } // 0=الأشهر, 1=القواعد
    var showAdd by remember { mutableStateOf(false) }
    var editingMonth by remember { mutableStateOf<HijriMonthEntry?>(null) }
    var deletingMonth by remember { mutableStateOf<HijriMonthEntry?>(null) }
    var editingGuide by remember { mutableStateOf<HijriGuideTopic?>(null) }
    var deletingGuide by remember { mutableStateOf<HijriGuideTopic?>(null) }
    var showReset by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.testTag("creator_hijri_list"),
        contentPadding = PaddingValues(bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    label = { Text("الأشهر (${months.size})", fontSize = 12.sp) },
                    modifier = Modifier.testTag("creator_hijri_chip_months")
                )
                FilterChip(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    label = { Text("القواعد والأحكام (${guides.size})", fontSize = 12.sp) },
                    modifier = Modifier.testTag("creator_hijri_chip_guides")
                )
            }
        }
        item {
            CreatorActionBar(
                addLabel = if (subTab == 0) "إضافة شهر هجري" else "إضافة قاعدة / فائدة",
                addTestTag = "creator_hijri_add_btn",
                resetTestTag = "creator_hijri_reset_btn",
                onAdd = { showAdd = true },
                onReset = { showReset = true }
            )
        }
        if (subTab == 0) {
            val list = months.filter {
                searchText.isBlank() || it.nameAr.contains(searchText, true) || it.subtitleAr.contains(searchText, true)
            }
            if (list.isEmpty()) item { CreatorEmptyStateCard("لا توجد أشهر مطابقة") }
            else itemsIndexed(list, key = { i, e -> "hm_${e.id}_$i" }) { i, e ->
                CreatorCrudCard(
                    title = "${e.orderNumber}. ${e.nameAr}",
                    badge = if (e.isSacredMonth) "من الأشهر الحرم" else "شهر هجري",
                    subtitle = e.subtitleAr.ifBlank { e.definitionAndEtymologyAr },
                    onEdit = { editingMonth = e },
                    onDelete = { deletingMonth = e },
                    editTestTag = "creator_hmonth_edit_$i",
                    deleteTestTag = "creator_hmonth_delete_$i"
                )
            }
        } else {
            val list = guides.filter {
                searchText.isBlank() || it.titleAr.contains(searchText, true) || it.bodyAr.contains(searchText, true)
            }
            if (list.isEmpty()) item { CreatorEmptyStateCard("لا توجد مواضيع مطابقة") }
            else itemsIndexed(list, key = { i, e -> "hg_${e.id}_$i" }) { i, e ->
                CreatorCrudCard(
                    title = e.titleAr,
                    badge = e.badgeAr.ifBlank { "فائدة" },
                    subtitle = e.bodyAr,
                    onEdit = { editingGuide = e },
                    onDelete = { deletingGuide = e },
                    editTestTag = "creator_hguide_edit_$i",
                    deleteTestTag = "creator_hguide_delete_$i"
                )
            }
        }
    }

    if ((showAdd && subTab == 0) || editingMonth != null) {
        val e = editingMonth
        CreatorFieldsDialog(
            dialogKey = e?.id ?: "add_hmonth",
            title = if (e != null) "تعديل الشهر الهجري" else "إضافة شهر هجري",
            confirmLabel = if (e != null) "حفظ التعديل" else "إضافة",
            fields = listOf(
                CreatorFieldSpec("name", "اسم الشهر", e?.nameAr.orEmpty(), singleLine = true, required = true),
                CreatorFieldSpec("subtitle", "الوصف المختصر", e?.subtitleAr.orEmpty(), singleLine = true),
                CreatorFieldSpec("def", "التعريف وسبب التسمية", e?.definitionAndEtymologyAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("rulings", "الشروط والأحكام", e?.conditionsAndRulingsAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("virtues", "الفضائل والفوائد", e?.virtuesAndBenefitsAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("evidence", "الأدلة من القرآن والسنة", e?.quranAndHadithEvidenceAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("events", "أبرز الأحداث التاريخية", e?.historicalEventsAr.orEmpty(), minLines = 2)
            ),
            toggleLabel = "من الأشهر الحرم",
            initialToggle = e?.isSacredMonth ?: false,
            onDismiss = { showAdd = false; editingMonth = null },
            onConfirm = { v, sacred ->
                val base = e ?: HijriMonthEntry("", 0, "", false, "", "", "", "", "", "")
                val entry = base.copy(
                    nameAr = v["name"].orEmpty().trim(),
                    isSacredMonth = sacred,
                    subtitleAr = v["subtitle"].orEmpty().trim(),
                    definitionAndEtymologyAr = v["def"].orEmpty().trim(),
                    conditionsAndRulingsAr = v["rulings"].orEmpty().trim(),
                    virtuesAndBenefitsAr = v["virtues"].orEmpty().trim(),
                    quranAndHadithEvidenceAr = v["evidence"].orEmpty().trim(),
                    historicalEventsAr = v["events"].orEmpty().trim()
                )
                if (e != null) store.updateHijriMonth(entry) else store.addHijriMonth(entry)
                showAdd = false; editingMonth = null
            }
        )
    }
    if ((showAdd && subTab == 1) || editingGuide != null) {
        val e = editingGuide
        CreatorFieldsDialog(
            dialogKey = e?.id ?: "add_hguide",
            title = if (e != null) "تعديل القاعدة / الفائدة" else "إضافة قاعدة / فائدة",
            confirmLabel = if (e != null) "حفظ التعديل" else "إضافة",
            fields = listOf(
                CreatorFieldSpec("title", "العنوان", e?.titleAr.orEmpty(), required = true),
                CreatorFieldSpec("badge", "الشارة", e?.badgeAr ?: "فائدة", singleLine = true),
                CreatorFieldSpec("body", "المحتوى", e?.bodyAr.orEmpty(), minLines = 3, required = true)
            ),
            onDismiss = { showAdd = false; editingGuide = null },
            onConfirm = { v, _ ->
                if (e != null) store.updateHijriGuide(e.id, v["title"].orEmpty(), v["badge"].orEmpty(), v["body"].orEmpty())
                else store.addHijriGuide(v["title"].orEmpty(), v["badge"].orEmpty(), v["body"].orEmpty())
                showAdd = false; editingGuide = null
            }
        )
    }
    deletingMonth?.let { e ->
        CreatorConfirmDialog("حذف الشهر", "هل تريد حذف \"${e.nameAr}\"؟", onDismiss = { deletingMonth = null }) {
            store.deleteHijriMonth(e.id); deletingMonth = null
        }
    }
    deletingGuide?.let { e ->
        CreatorConfirmDialog("حذف الموضوع", "هل تريد حذف \"${e.titleAr}\"؟", onDismiss = { deletingGuide = null }) {
            store.deleteHijriGuide(e.id); deletingGuide = null
        }
    }
    if (showReset) {
        CreatorConfirmDialog("استعادة البيانات", "هل تريد استعادة القائمة الأصلية؟", "استعادة", false, { showReset = false }) {
            if (subTab == 0) store.resetHijriMonths() else store.resetHijriGuides()
            showReset = false
        }
    }
}

@Composable
private fun CreatorHadithsManager(
    searchText: String,
    contentManager: CustomContentManager,
    modifier: Modifier
) {
    val store = contentManager.extendedIslamicStore
    val items by contentManager.sunnahHadiths.collectAsStateWithLifecycle()
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Hadith?>(null) }
    var deleting by remember { mutableStateOf<Hadith?>(null) }
    var showReset by remember { mutableStateOf(false) }

    val filtered = remember(items, searchText) {
        if (searchText.isBlank()) items
        else items.filter {
            it.textAr.contains(searchText, true) ||
                it.bookAr.contains(searchText, true) ||
                it.narratorAr.contains(searchText, true) ||
                it.chapterAr.contains(searchText, true)
        }
    }

    LazyColumn(
        modifier = modifier.testTag("creator_hadiths_list"),
        contentPadding = PaddingValues(bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            CreatorActionBar("إضافة حديث نبوي", "creator_hadith_add_btn", "creator_hadith_reset_btn", { showAdd = true }, { showReset = true })
        }
        if (filtered.isEmpty()) item { CreatorEmptyStateCard("لا توجد أحاديث مطابقة") }
        else itemsIndexed(filtered, key = { i, e -> "hd_${e.id}_$i" }) { i, e ->
            CreatorCrudCard(
                title = e.textAr,
                badge = "${e.bookAr.ifBlank { "الحديث" }} • ${e.gradeAr.ifBlank { "صحيح" }}",
                subtitle = e.narratorAr.ifBlank { e.chapterAr },
                onEdit = { editing = e },
                onDelete = { deleting = e },
                editTestTag = "creator_hadith_edit_$i",
                deleteTestTag = "creator_hadith_delete_$i"
            )
        }
    }

    if (showAdd || editing != null) {
        val e = editing
        CreatorFieldsDialog(
            dialogKey = e?.id ?: "add_hadith",
            title = if (e != null) "تعديل الحديث النبوي" else "إضافة حديث نبوي",
            confirmLabel = if (e != null) "حفظ التعديل" else "إضافة",
            fields = listOf(
                CreatorFieldSpec("text", "نص الحديث", e?.textAr.orEmpty(), minLines = 3, required = true),
                CreatorFieldSpec("book", "الكتاب / المصدر", e?.bookAr ?: "صحيح البخاري", singleLine = true),
                CreatorFieldSpec("chapter", "الباب", e?.chapterAr.orEmpty(), singleLine = true),
                CreatorFieldSpec("narrator", "الراوي", e?.narratorAr.orEmpty(), singleLine = true),
                CreatorFieldSpec("grade", "درجة الحديث", e?.gradeAr ?: "صحيح", singleLine = true),
                CreatorFieldSpec("explanation", "الشرح والفوائد", e?.explanationAr.orEmpty(), minLines = 2)
            ),
            onDismiss = { showAdd = false; editing = null },
            onConfirm = { v, _ ->
                if (e != null) store.updateHadith(e.id, v["book"].orEmpty(), v["chapter"].orEmpty(), v["narrator"].orEmpty(), v["text"].orEmpty(), v["explanation"].orEmpty(), v["grade"].orEmpty())
                else store.addHadith(v["book"].orEmpty(), v["chapter"].orEmpty(), v["narrator"].orEmpty(), v["text"].orEmpty(), v["explanation"].orEmpty(), v["grade"].orEmpty())
                showAdd = false; editing = null
            }
        )
    }
    deleting?.let { e ->
        CreatorConfirmDialog("حذف الحديث", "هل تريد حذف هذا الحديث نهائياً؟\n${e.textAr.take(100)}", onDismiss = { deleting = null }) {
            store.deleteHadith(e.id); deleting = null
        }
    }
    if (showReset) {
        CreatorConfirmDialog("استعادة الأحاديث", "هل تريد استعادة قائمة الأحاديث الأصلية؟", "استعادة", false, { showReset = false }) {
            store.resetHadiths(); showReset = false
        }
    }
}
