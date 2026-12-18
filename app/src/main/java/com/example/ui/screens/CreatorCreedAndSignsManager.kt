package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.*
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

@Composable
internal fun CreatorCreedAndSignsManager(
    section: Int, // 9 = التوحيد والعقيدة, 10 = علامات الساعة
    searchText: String,
    contentManager: CustomContentManager,
    modifier: Modifier = Modifier
) {
    if (section == 9) {
        CreatorTawheedManager(searchText, contentManager, modifier)
    } else {
        CreatorSignsOfHourManager(searchText, contentManager, modifier)
    }
}

@Composable
private fun CreatorSingletonHeaderCard(
    badge: String,
    title: String,
    subtitle: String,
    editTestTag: String,
    resetTestTag: String,
    onEdit: () -> Unit,
    onReset: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(badge, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                Text(
                    text = title,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onEdit, modifier = Modifier.testTag(editTestTag)) {
                    Icon(Icons.Filled.Edit, contentDescription = "تعديل $badge", tint = EmeraldLight, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onReset, modifier = Modifier.testTag(resetTestTag)) {
                    Icon(Icons.Filled.RestartAlt, contentDescription = "استعادة $badge", tint = GoldAccent, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun CreatorTawheedManager(
    searchText: String,
    contentManager: CustomContentManager,
    modifier: Modifier
) {
    val store = contentManager.creedAndSignsStore
    val intro by contentManager.tawheedIntro.collectAsStateWithLifecycle()
    val divisions by contentManager.tawheedDivisions.collectAsStateWithLifecycle()
    val conditions by contentManager.tawheedConditions.collectAsStateWithLifecycle()
    val nullifiers by contentManager.islamNullifiers.collectAsStateWithLifecycle()

    var subTab by remember { mutableIntStateOf(0) } // 0=الأقسام, 1=الشروط, 2=النواقض
    var editIntro by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }
    var editingDiv by remember { mutableStateOf<TawheedDivisionEntry?>(null) }
    var deletingDiv by remember { mutableStateOf<TawheedDivisionEntry?>(null) }
    var editingCond by remember { mutableStateOf<TawheedConditionEntry?>(null) }
    var deletingCond by remember { mutableStateOf<TawheedConditionEntry?>(null) }
    var editingNull by remember { mutableStateOf<IslamNullifierEntry?>(null) }
    var deletingNull by remember { mutableStateOf<IslamNullifierEntry?>(null) }
    var resetTarget by remember { mutableStateOf<String?>(null) }

    val chips = listOf(
        "الأقسام (${divisions.size})",
        "الشروط (${conditions.size})",
        "النواقض (${nullifiers.size})"
    )

    LazyColumn(
        modifier = modifier.testTag("creator_tawheed_list"),
        contentPadding = PaddingValues(bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            CreatorSingletonHeaderCard(
                badge = "بطاقة مقدمة التوحيد",
                title = intro.titleAr,
                subtitle = intro.summaryAr,
                editTestTag = "creator_tawheed_intro_edit",
                resetTestTag = "creator_tawheed_intro_reset",
                onEdit = { editIntro = true },
                onReset = { resetTarget = "intro" }
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(chips) { idx, label ->
                    FilterChip(
                        selected = subTab == idx,
                        onClick = { subTab = idx },
                        label = { Text(label, fontSize = 12.sp) },
                        modifier = Modifier.testTag("creator_tawheed_chip_$idx")
                    )
                }
            }
        }
        item {
            CreatorActionBar(
                addLabel = when (subTab) {
                    0 -> "إضافة قسم توحيد"
                    1 -> "إضافة شرط للشهادة"
                    else -> "إضافة ناقض للإسلام"
                },
                addTestTag = "creator_tawheed_add_btn",
                resetTestTag = "creator_tawheed_reset_btn",
                onAdd = { showAdd = true },
                onReset = { resetTarget = "sub_$subTab" }
            )
        }
        when (subTab) {
            0 -> {
                val list = divisions.filter {
                    searchText.isBlank() || it.titleAr.contains(searchText, true) || it.summaryAr.contains(searchText, true)
                }
                if (list.isEmpty()) item { CreatorEmptyStateCard("لا توجد أقسام مطابقة") }
                else itemsIndexed(list, key = { i, e -> "td_${e.id}_$i" }) { i, e ->
                    CreatorCrudCard(
                        title = "${e.orderNumber}. ${e.titleAr}",
                        badge = "أقسام التوحيد",
                        subtitle = e.summaryAr,
                        onEdit = { editingDiv = e },
                        onDelete = { deletingDiv = e },
                        editTestTag = "creator_tdiv_edit_$i",
                        deleteTestTag = "creator_tdiv_delete_$i"
                    )
                }
            }
            1 -> {
                val list = conditions.filter {
                    searchText.isBlank() || it.titleAr.contains(searchText, true) || it.oppositeAr.contains(searchText, true)
                }
                if (list.isEmpty()) item { CreatorEmptyStateCard("لا توجد شروط مطابقة") }
                else itemsIndexed(list, key = { i, e -> "tc_${e.id}_$i" }) { i, e ->
                    CreatorCrudCard(
                        title = "${e.orderNumber}. ${e.titleAr}",
                        badge = "ضده: ${e.oppositeAr.ifBlank { "-" }}",
                        subtitle = e.detailedExplanationAr,
                        onEdit = { editingCond = e },
                        onDelete = { deletingCond = e },
                        editTestTag = "creator_tcond_edit_$i",
                        deleteTestTag = "creator_tcond_delete_$i"
                    )
                }
            }
            else -> {
                val list = nullifiers.filter {
                    searchText.isBlank() || it.titleAr.contains(searchText, true) || it.summaryAr.contains(searchText, true)
                }
                if (list.isEmpty()) item { CreatorEmptyStateCard("لا توجد نواقض مطابقة") }
                else itemsIndexed(list, key = { i, e -> "tn_${e.id}_$i" }) { i, e ->
                    CreatorCrudCard(
                        title = "${e.orderNumber}. ${e.titleAr}",
                        badge = "نواقض الإسلام",
                        subtitle = e.summaryAr,
                        onEdit = { editingNull = e },
                        onDelete = { deletingNull = e },
                        editTestTag = "creator_tnull_edit_$i",
                        deleteTestTag = "creator_tnull_delete_$i"
                    )
                }
            }
        }
    }

    if (editIntro) {
        CreatorFieldsDialog(
            dialogKey = "tawheed_intro",
            title = "تعديل مقدمة التوحيد",
            confirmLabel = "حفظ التعديل",
            fields = listOf(
                CreatorFieldSpec("title", "العنوان", intro.titleAr, required = true),
                CreatorFieldSpec("badge", "الشارة", intro.badgeAr, singleLine = true),
                CreatorFieldSpec("summary", "الملخص", intro.summaryAr, minLines = 2),
                CreatorFieldSpec("pillars", "ركنا الشهادة", intro.pillarsOfShahadahAr, minLines = 2),
                CreatorFieldSpec("evidence", "الأدلة من القرآن والسنة", intro.quranAndHadithAr, minLines = 2),
                CreatorFieldSpec("virtues", "الفضائل والثمرات", intro.virtuesAndFruitsAr, minLines = 2)
            ),
            onDismiss = { editIntro = false },
            onConfirm = { v, _ ->
                store.updateTawheedIntro(
                    TawheedIntroInfo(
                        titleAr = v["title"].orEmpty(),
                        badgeAr = v["badge"].orEmpty(),
                        summaryAr = v["summary"].orEmpty(),
                        pillarsOfShahadahAr = v["pillars"].orEmpty(),
                        quranAndHadithAr = v["evidence"].orEmpty(),
                        virtuesAndFruitsAr = v["virtues"].orEmpty()
                    )
                )
                editIntro = false
            }
        )
    }

    if ((showAdd && subTab == 0) || editingDiv != null) {
        val e = editingDiv
        CreatorFieldsDialog(
            dialogKey = e?.id ?: "add_tdiv",
            title = if (e != null) "تعديل قسم التوحيد" else "إضافة قسم توحيد",
            confirmLabel = if (e != null) "حفظ التعديل" else "إضافة",
            fields = listOf(
                CreatorFieldSpec("title", "عنوان القسم", e?.titleAr.orEmpty(), required = true),
                CreatorFieldSpec("summary", "الملخص", e?.summaryAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("evidence", "الأدلة", e?.quranAndHadithEvidenceAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("explanation", "الشرح المفصل", e?.detailedExplanationAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("practical", "التطبيق العملي", e?.practicalApplicationAr.orEmpty(), minLines = 2)
            ),
            onDismiss = { showAdd = false; editingDiv = null },
            onConfirm = { v, _ ->
                if (e != null) store.updateTawheedDivision(e.id, v["title"].orEmpty(), v["summary"].orEmpty(), v["evidence"].orEmpty(), v["explanation"].orEmpty(), v["practical"].orEmpty())
                else store.addTawheedDivision(v["title"].orEmpty(), v["summary"].orEmpty(), v["evidence"].orEmpty(), v["explanation"].orEmpty(), v["practical"].orEmpty())
                showAdd = false; editingDiv = null
            }
        )
    }

    if ((showAdd && subTab == 1) || editingCond != null) {
        val e = editingCond
        CreatorFieldsDialog(
            dialogKey = e?.id ?: "add_tcond",
            title = if (e != null) "تعديل الشرط" else "إضافة شرط للشهادة",
            confirmLabel = if (e != null) "حفظ التعديل" else "إضافة",
            fields = listOf(
                CreatorFieldSpec("title", "اسم الشرط", e?.titleAr.orEmpty(), required = true),
                CreatorFieldSpec("opposite", "الضد المنافي", e?.oppositeAr.orEmpty(), singleLine = true),
                CreatorFieldSpec("evidence", "الأدلة", e?.quranAndHadithEvidenceAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("explanation", "الشرح المفصل", e?.detailedExplanationAr.orEmpty(), minLines = 2)
            ),
            onDismiss = { showAdd = false; editingCond = null },
            onConfirm = { v, _ ->
                if (e != null) store.updateTawheedCondition(e.id, v["title"].orEmpty(), v["opposite"].orEmpty(), v["evidence"].orEmpty(), v["explanation"].orEmpty())
                else store.addTawheedCondition(v["title"].orEmpty(), v["opposite"].orEmpty(), v["evidence"].orEmpty(), v["explanation"].orEmpty())
                showAdd = false; editingCond = null
            }
        )
    }

    if ((showAdd && subTab == 2) || editingNull != null) {
        val e = editingNull
        CreatorFieldsDialog(
            dialogKey = e?.id ?: "add_tnull",
            title = if (e != null) "تعديل الناقض" else "إضافة ناقض للإسلام",
            confirmLabel = if (e != null) "حفظ التعديل" else "إضافة",
            fields = listOf(
                CreatorFieldSpec("title", "عنوان الناقض", e?.titleAr.orEmpty(), required = true),
                CreatorFieldSpec("summary", "الملخص", e?.summaryAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("evidence", "الأدلة", e?.quranAndHadithEvidenceAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("explanation", "الشرح المفصل", e?.detailedExplanationAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("prevention", "سبل الوقاية", e?.preventionAr.orEmpty(), minLines = 2)
            ),
            onDismiss = { showAdd = false; editingNull = null },
            onConfirm = { v, _ ->
                if (e != null) store.updateIslamNullifier(e.id, v["title"].orEmpty(), v["summary"].orEmpty(), v["evidence"].orEmpty(), v["explanation"].orEmpty(), v["prevention"].orEmpty())
                else store.addIslamNullifier(v["title"].orEmpty(), v["summary"].orEmpty(), v["evidence"].orEmpty(), v["explanation"].orEmpty(), v["prevention"].orEmpty())
                showAdd = false; editingNull = null
            }
        )
    }

    deletingDiv?.let { e ->
        CreatorConfirmDialog("حذف قسم التوحيد", "هل تريد حذف \"${e.titleAr}\" نهائياً؟", onDismiss = { deletingDiv = null }) {
            store.deleteTawheedDivision(e.id); deletingDiv = null
        }
    }
    deletingCond?.let { e ->
        CreatorConfirmDialog("حذف الشرط", "هل تريد حذف \"${e.titleAr}\" نهائياً؟", onDismiss = { deletingCond = null }) {
            store.deleteTawheedCondition(e.id); deletingCond = null
        }
    }
    deletingNull?.let { e ->
        CreatorConfirmDialog("حذف الناقض", "هل تريد حذف \"${e.titleAr}\" نهائياً؟", onDismiss = { deletingNull = null }) {
            store.deleteIslamNullifier(e.id); deletingNull = null
        }
    }
    resetTarget?.let { target ->
        CreatorConfirmDialog(
            title = "استعادة البيانات الافتراضية",
            message = "هل تريد استعادة المحتوى الأصلي لهذا القسم؟",
            confirmLabel = "استعادة",
            isDestructive = false,
            onDismiss = { resetTarget = null },
            onConfirm = {
                when (target) {
                    "intro" -> store.resetTawheedIntro()
                    "sub_0" -> store.resetTawheedDivisions()
                    "sub_1" -> store.resetTawheedConditions()
                    "sub_2" -> store.resetIslamNullifiers()
                }
                resetTarget = null
            }
        )
    }
}

@Composable
private fun CreatorSignsOfHourManager(
    searchText: String,
    contentManager: CustomContentManager,
    modifier: Modifier
) {
    val store = contentManager.creedAndSignsStore
    val waeed by contentManager.yawmAlWaeed.collectAsStateWithLifecycle()
    val minorSigns by contentManager.minorSigns.collectAsStateWithLifecycle()
    val majorSigns by contentManager.majorSigns.collectAsStateWithLifecycle()

    var subTab by remember { mutableIntStateOf(0) } // 0=الصغرى, 1=الكبرى
    var editWaeed by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }
    var editingMinor by remember { mutableStateOf<MinorSignEntry?>(null) }
    var deletingMinor by remember { mutableStateOf<MinorSignEntry?>(null) }
    var editingMajor by remember { mutableStateOf<MajorSignEntry?>(null) }
    var deletingMajor by remember { mutableStateOf<MajorSignEntry?>(null) }
    var resetTarget by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier.testTag("creator_signs_list"),
        contentPadding = PaddingValues(bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            CreatorSingletonHeaderCard(
                badge = "بطاقة يوم الوعيد",
                title = waeed.titleAr,
                subtitle = waeed.primaryAyahAr,
                editTestTag = "creator_waeed_edit",
                resetTestTag = "creator_waeed_reset",
                onEdit = { editWaeed = true },
                onReset = { resetTarget = "waeed" }
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    label = { Text("العلامات الصغرى (${minorSigns.size})", fontSize = 12.sp) },
                    modifier = Modifier.testTag("creator_signs_chip_minor")
                )
                FilterChip(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    label = { Text("العلامات الكبرى (${majorSigns.size})", fontSize = 12.sp) },
                    modifier = Modifier.testTag("creator_signs_chip_major")
                )
            }
        }
        item {
            CreatorActionBar(
                addLabel = if (subTab == 0) "إضافة علامة صغرى" else "إضافة علامة كبرى",
                addTestTag = "creator_signs_add_btn",
                resetTestTag = "creator_signs_reset_btn",
                onAdd = { showAdd = true },
                onReset = { resetTarget = if (subTab == 0) "minor" else "major" }
            )
        }
        if (subTab == 0) {
            val list = minorSigns.filter {
                searchText.isBlank() || it.titleAr.contains(searchText, true) || it.summaryAr.contains(searchText, true)
            }
            if (list.isEmpty()) item { CreatorEmptyStateCard("لا توجد علامات صغرى مطابقة") }
            else itemsIndexed(list, key = { i, e -> "ms_${e.id}_$i" }) { i, e ->
                CreatorCrudCard(
                    title = "${e.orderNumber}. ${e.titleAr}",
                    badge = e.statusBadgeAr.ifBlank { "علامة صغرى" },
                    subtitle = e.summaryAr,
                    onEdit = { editingMinor = e },
                    onDelete = { deletingMinor = e },
                    editTestTag = "creator_minor_edit_$i",
                    deleteTestTag = "creator_minor_delete_$i"
                )
            }
        } else {
            val list = majorSigns.filter {
                searchText.isBlank() || it.titleAr.contains(searchText, true) || it.summaryAr.contains(searchText, true)
            }
            if (list.isEmpty()) item { CreatorEmptyStateCard("لا توجد علامات كبرى مطابقة") }
            else itemsIndexed(list, key = { i, e -> "js_${e.id}_$i" }) { i, e ->
                CreatorCrudCard(
                    title = "${e.orderNumber}. ${e.titleAr}",
                    badge = e.badgeAr.ifBlank { "علامة كبرى" },
                    subtitle = e.summaryAr,
                    onEdit = { editingMajor = e },
                    onDelete = { deletingMajor = e },
                    editTestTag = "creator_major_edit_$i",
                    deleteTestTag = "creator_major_delete_$i"
                )
            }
        }
    }

    if (editWaeed) {
        CreatorFieldsDialog(
            dialogKey = "yawm_waeed",
            title = "تعديل بطاقة يوم الوعيد",
            confirmLabel = "حفظ التعديل",
            fields = listOf(
                CreatorFieldSpec("title", "العنوان", waeed.titleAr, required = true),
                CreatorFieldSpec("ayah", "الآية الرئيسية", waeed.primaryAyahAr, minLines = 2),
                CreatorFieldSpec("ref", "اسم السورة والآية", waeed.surahRefAr, singleLine = true),
                CreatorFieldSpec("extra", "آيات إضافية", waeed.additionalVersesAr, minLines = 2),
                CreatorFieldSpec("hadith", "الحديث الشريف", waeed.hadithTextAr, minLines = 2),
                CreatorFieldSpec("tafsir", "التفسير والاستعداد", waeed.tafsirAndPreparationAr, minLines = 2)
            ),
            onDismiss = { editWaeed = false },
            onConfirm = { v, _ ->
                store.updateYawmAlWaeed(
                    YawmAlWaeedInfo(
                        titleAr = v["title"].orEmpty(),
                        primaryAyahAr = v["ayah"].orEmpty(),
                        surahRefAr = v["ref"].orEmpty(),
                        additionalVersesAr = v["extra"].orEmpty(),
                        hadithTextAr = v["hadith"].orEmpty(),
                        tafsirAndPreparationAr = v["tafsir"].orEmpty()
                    )
                )
                editWaeed = false
            }
        )
    }

    if ((showAdd && subTab == 0) || editingMinor != null) {
        val e = editingMinor
        CreatorFieldsDialog(
            dialogKey = e?.id ?: "add_minor_sign",
            title = if (e != null) "تعديل العلامة الصغرى" else "إضافة علامة صغرى",
            confirmLabel = if (e != null) "حفظ التعديل" else "إضافة",
            fields = listOf(
                CreatorFieldSpec("title", "عنوان العلامة", e?.titleAr.orEmpty(), required = true),
                CreatorFieldSpec("badge", "حالة العلامة / الشارة", e?.statusBadgeAr ?: "علامة صغرى", singleLine = true),
                CreatorFieldSpec("summary", "الملخص", e?.summaryAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("hadith", "الحديث الشريف", e?.hadithTextAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("source", "تخريج الحديث", e?.hadithSourceAr.orEmpty(), singleLine = true),
                CreatorFieldSpec("explanation", "الشرح والبيان", e?.explanationAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("quran", "الدليل القرآني", e?.quranEvidenceAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("lessons", "العبر والدروس", e?.lessonsAr.orEmpty(), minLines = 2)
            ),
            toggleLabel = "تمييز البطاقة",
            initialToggle = e?.isHighlighted ?: false,
            onDismiss = { showAdd = false; editingMinor = null },
            onConfirm = { v, highlighted ->
                val base = e ?: MinorSignEntry("", 0, "", "", MinorSignIconType.SCROLL, false, "", "", "", "", "", "")
                val entry = base.copy(
                    titleAr = v["title"].orEmpty().trim(),
                    statusBadgeAr = v["badge"].orEmpty().trim().ifEmpty { "علامة صغرى" },
                    isHighlighted = highlighted,
                    summaryAr = v["summary"].orEmpty().trim(),
                    hadithTextAr = v["hadith"].orEmpty().trim(),
                    hadithSourceAr = v["source"].orEmpty().trim(),
                    explanationAr = v["explanation"].orEmpty().trim(),
                    quranEvidenceAr = v["quran"].orEmpty().trim(),
                    lessonsAr = v["lessons"].orEmpty().trim()
                )
                if (e != null) store.updateMinorSign(entry) else store.addMinorSign(entry)
                showAdd = false; editingMinor = null
            }
        )
    }

    if ((showAdd && subTab == 1) || editingMajor != null) {
        val e = editingMajor
        CreatorFieldsDialog(
            dialogKey = e?.id ?: "add_major_sign",
            title = if (e != null) "تعديل العلامة الكبرى" else "إضافة علامة كبرى",
            confirmLabel = if (e != null) "حفظ التعديل" else "إضافة",
            fields = listOf(
                CreatorFieldSpec("title", "عنوان العلامة", e?.titleAr.orEmpty(), required = true),
                CreatorFieldSpec("badge", "الشارة", e?.badgeAr ?: "علامة كبرى", singleLine = true),
                CreatorFieldSpec("summary", "الملخص", e?.summaryAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("hadith", "الحديث الشريف", e?.hadithTextAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("source", "تخريج الحديث", e?.hadithSourceAr.orEmpty(), singleLine = true),
                CreatorFieldSpec("explanation", "الشرح والبيان", e?.explanationAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("quran", "الدليل القرآني", e?.quranEvidenceAr.orEmpty(), minLines = 2),
                CreatorFieldSpec("lessons", "الوقاية والدروس", e?.protectionAndLessonsAr.orEmpty(), minLines = 2)
            ),
            toggleLabel = "إبراز العنوان باللون القرمزي",
            initialToggle = e?.isCrimsonTitle ?: false,
            onDismiss = { showAdd = false; editingMajor = null },
            onConfirm = { v, crimson ->
                val base = e ?: MajorSignEntry("", 0, "", "", "", false, MajorSignVisualType.SMOKE, "", "", "", "", "")
                val entry = base.copy(
                    titleAr = v["title"].orEmpty().trim(),
                    badgeAr = v["badge"].orEmpty().trim().ifEmpty { "علامة كبرى" },
                    summaryAr = v["summary"].orEmpty().trim(),
                    isCrimsonTitle = crimson,
                    hadithTextAr = v["hadith"].orEmpty().trim(),
                    hadithSourceAr = v["source"].orEmpty().trim(),
                    explanationAr = v["explanation"].orEmpty().trim(),
                    quranEvidenceAr = v["quran"].orEmpty().trim(),
                    protectionAndLessonsAr = v["lessons"].orEmpty().trim()
                )
                if (e != null) store.updateMajorSign(entry) else store.addMajorSign(entry)
                showAdd = false; editingMajor = null
            }
        )
    }

    deletingMinor?.let { e ->
        CreatorConfirmDialog("حذف العلامة الصغرى", "هل تريد حذف \"${e.titleAr}\" نهائياً؟", onDismiss = { deletingMinor = null }) {
            store.deleteMinorSign(e.id); deletingMinor = null
        }
    }
    deletingMajor?.let { e ->
        CreatorConfirmDialog("حذف العلامة الكبرى", "هل تريد حذف \"${e.titleAr}\" نهائياً؟", onDismiss = { deletingMajor = null }) {
            store.deleteMajorSign(e.id); deletingMajor = null
        }
    }
    resetTarget?.let { target ->
        CreatorConfirmDialog(
            title = "استعادة البيانات الافتراضية",
            message = "هل تريد استعادة المحتوى الأصلي؟",
            confirmLabel = "استعادة",
            isDestructive = false,
            onDismiss = { resetTarget = null },
            onConfirm = {
                when (target) {
                    "waeed" -> store.resetYawmAlWaeed()
                    "minor" -> store.resetMinorSigns()
                    "major" -> store.resetMajorSigns()
                }
                resetTarget = null
            }
        )
    }
}
