package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.CustomContentManager
import com.example.data.models.GeneralQA
import com.example.data.models.IslamicQA
import com.example.ui.theme.GoldAccent

internal data class CreatorFieldSpec(
    val key: String,
    val label: String,
    val initial: String = "",
    val singleLine: Boolean = false,
    val minLines: Int = 1,
    val required: Boolean = false
)

@Composable
internal fun CreatorFieldsDialog(
    dialogKey: Any,
    title: String,
    confirmLabel: String,
    fields: List<CreatorFieldSpec>,
    toggleLabel: String? = null,
    initialToggle: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (values: Map<String, String>, toggleValue: Boolean) -> Unit
) {
    val values = remember(dialogKey) {
        mutableStateMapOf<String, String>().apply {
            fields.forEach { put(it.key, it.initial) }
        }
    }
    var toggleValue by remember(dialogKey) { mutableStateOf(initialToggle) }
    val canSubmit = fields.none { it.required && values[it.key].orEmpty().isBlank() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                fields.forEach { spec ->
                    val current = values[spec.key].orEmpty()
                    OutlinedTextField(
                        value = current,
                        onValueChange = { values[spec.key] = it },
                        label = {
                            Text(
                                text = if (spec.required) "${spec.label} *" else spec.label,
                                fontSize = 12.sp
                            )
                        },
                        singleLine = spec.singleLine,
                        minLines = if (spec.singleLine) 1 else spec.minLines,
                        isError = spec.required && current.isBlank(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("creator_field_${spec.key}")
                    )
                }
                if (toggleLabel != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = toggleLabel,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = toggleValue,
                            onCheckedChange = { toggleValue = it },
                            modifier = Modifier.testTag("creator_dialog_toggle")
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(values.toMap(), toggleValue) },
                enabled = canSubmit,
                modifier = Modifier.testTag("creator_dialog_confirm_btn")
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("creator_dialog_cancel_btn")
            ) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
internal fun CreatorConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String = "حذف",
    isDestructive: Boolean = true,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = { Text(message, fontSize = 13.5.sp) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = if (isDestructive) {
                    ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                } else {
                    ButtonDefaults.buttonColors()
                },
                modifier = Modifier.testTag("creator_confirm_dialog_ok")
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("creator_confirm_dialog_cancel")
            ) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
internal fun CreatorActionBar(
    addLabel: String,
    addTestTag: String,
    resetTestTag: String,
    onAdd: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = onAdd,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 48.dp)
                .testTag(addTestTag)
        ) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(addLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
            onClick = onReset,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag(resetTestTag)
        ) {
            Icon(
                Icons.Filled.RestartAlt,
                contentDescription = "استعادة الافتراضي",
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("استعادة", fontSize = 11.5.sp)
        }
    }
}

@Composable
internal fun CreatorEmptyStateCard(message: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ),
        border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.2f))
    ) {
        Text(
            text = message,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp, horizontal = 16.dp)
        )
    }
}

@Composable
fun CreatorQuestionsManager(
    contentManager: CustomContentManager,
    modifier: Modifier = Modifier
) {
    val religiousQAs by contentManager.islamicQAs.collectAsStateWithLifecycle()
    val generalQAs by contentManager.generalQAs.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = دينية, 1 = عامة
    var searchText by remember { mutableStateOf("") }

    var showAddDialog by remember { mutableStateOf(false) }
    var editingReligious by remember { mutableStateOf<IslamicQA?>(null) }
    var deletingReligious by remember { mutableStateOf<IslamicQA?>(null) }
    var editingGeneral by remember { mutableStateOf<GeneralQA?>(null) }
    var deletingGeneral by remember { mutableStateOf<GeneralQA?>(null) }
    var showResetDialog by remember { mutableStateOf(false) }

    val filteredReligious = remember(religiousQAs, searchText) {
        if (searchText.isBlank()) religiousQAs
        else religiousQAs.filter {
            it.questionAr.contains(searchText, ignoreCase = true) ||
                it.answerAr.contains(searchText, ignoreCase = true) ||
                it.categoryAr.contains(searchText, ignoreCase = true)
        }
    }
    val filteredGeneral = remember(generalQAs, searchText) {
        if (searchText.isBlank()) generalQAs
        else generalQAs.filter {
            it.questionAr.contains(searchText, ignoreCase = true) ||
                it.answerAr.contains(searchText, ignoreCase = true) ||
                it.categoryAr.contains(searchText, ignoreCase = true) ||
                it.hintAr.contains(searchText, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("creator_questions_manager"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "إدارة الأسئلة والمسابقات",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = GoldAccent
        )
        Text(
            text = "إضافة أو تعديل أو حذف أو استعادة الأسئلة الدينية والفقهية والأسئلة العامة والثقافية",
            fontSize = 11.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            contentColor = GoldAccent,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0; searchText = "" },
                modifier = Modifier.testTag("creator_qa_tab_religious"),
                text = {
                    Text(
                        text = "الأسئلة الدينية (${religiousQAs.size})",
                        fontSize = 12.sp,
                        fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal
                    )
                }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1; searchText = "" },
                modifier = Modifier.testTag("creator_qa_tab_general"),
                text = {
                    Text(
                        text = "الأسئلة العامة (${generalQAs.size})",
                        fontSize = 12.sp,
                        fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal
                    )
                }
            )
        }

        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            placeholder = { Text("بحث في الأسئلة والأجوبة...", fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = GoldAccent) },
            trailingIcon = {
                if (searchText.isNotEmpty()) {
                    IconButton(onClick = { searchText = "" }) {
                        Icon(Icons.Filled.Clear, contentDescription = "مسح البحث")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("creator_qa_search_input")
        )

        CreatorActionBar(
            addLabel = if (selectedTab == 0) "إضافة سؤال ديني" else "إضافة سؤال عام",
            addTestTag = "creator_qa_add_btn",
            resetTestTag = "creator_qa_reset_btn",
            onAdd = { showAddDialog = true },
            onReset = { showResetDialog = true }
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (selectedTab == 0) {
                if (filteredReligious.isEmpty()) {
                    item { CreatorEmptyStateCard("لا توجد أسئلة دينية مطابقة حالياً") }
                } else {
                    itemsIndexed(filteredReligious, key = { idx, qa -> "r_${qa.id}_$idx" }) { idx, qa ->
                        CreatorCrudCard(
                            title = qa.questionAr,
                            badge = qa.categoryAr.ifBlank { "ديني" },
                            subtitle = qa.answerAr,
                            onEdit = { editingReligious = qa },
                            onDelete = { deletingReligious = qa },
                            editTestTag = "creator_qa_rel_edit_$idx",
                            deleteTestTag = "creator_qa_rel_delete_$idx"
                        )
                    }
                }
            } else {
                if (filteredGeneral.isEmpty()) {
                    item { CreatorEmptyStateCard("لا توجد أسئلة عامة مطابقة حالياً") }
                } else {
                    itemsIndexed(filteredGeneral, key = { idx, qa -> "g_${qa.id}_$idx" }) { idx, qa ->
                        CreatorCrudCard(
                            title = qa.questionAr,
                            badge = "${qa.categoryAr.ifBlank { "عام" }} • ${qa.difficultyAr.ifBlank { "متوسط" }}",
                            subtitle = qa.answerAr,
                            onEdit = { editingGeneral = qa },
                            onDelete = { deletingGeneral = qa },
                            editTestTag = "creator_qa_gen_edit_$idx",
                            deleteTestTag = "creator_qa_gen_delete_$idx"
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog && selectedTab == 0 || editingReligious != null) {
        val editing = editingReligious
        CreatorFieldsDialog(
            dialogKey = editing?.id ?: "add_rel_qa",
            title = if (editing != null) "تعديل السؤال الديني" else "إضافة سؤال ديني جديد",
            confirmLabel = if (editing != null) "حفظ التعديل" else "إضافة",
            fields = listOf(
                CreatorFieldSpec("question", "نص السؤال", editing?.questionAr.orEmpty(), minLines = 2, required = true),
                CreatorFieldSpec("answer", "الإجابة", editing?.answerAr.orEmpty(), minLines = 2, required = true),
                CreatorFieldSpec("category", "التصنيف", editing?.categoryAr ?: "عقيدة", singleLine = true),
                CreatorFieldSpec("evidence", "الدليل الشرعي (اختياري)", editing?.evidenceAr.orEmpty(), minLines = 2)
            ),
            onDismiss = { showAddDialog = false; editingReligious = null },
            onConfirm = { vals, _ ->
                val q = vals["question"].orEmpty()
                val a = vals["answer"].orEmpty()
                val c = vals["category"].orEmpty().ifBlank { "عام" }
                val e = vals["evidence"].orEmpty()
                if (editing != null) {
                    contentManager.updateQA(editing.id, q, a, c, e)
                } else {
                    contentManager.addCustomQA(q, a, c, e)
                }
                showAddDialog = false
                editingReligious = null
            }
        )
    }

    if (showAddDialog && selectedTab == 1 || editingGeneral != null) {
        val editing = editingGeneral
        CreatorFieldsDialog(
            dialogKey = editing?.id ?: "add_gen_qa",
            title = if (editing != null) "تعديل السؤال العام" else "إضافة سؤال عام جديد",
            confirmLabel = if (editing != null) "حفظ التعديل" else "إضافة",
            fields = listOf(
                CreatorFieldSpec("question", "نص السؤال", editing?.questionAr.orEmpty(), minLines = 2, required = true),
                CreatorFieldSpec("answer", "الإجابة", editing?.answerAr.orEmpty(), minLines = 2, required = true),
                CreatorFieldSpec("category", "التصنيف", editing?.categoryAr ?: "ثقافة عامة", singleLine = true),
                CreatorFieldSpec("hint", "تلميح (اختياري)", editing?.hintAr.orEmpty(), singleLine = true),
                CreatorFieldSpec("difficulty", "المستوى (سهل / متوسط / صعب)", editing?.difficultyAr ?: "متوسط", singleLine = true)
            ),
            onDismiss = { showAddDialog = false; editingGeneral = null },
            onConfirm = { vals, _ ->
                val q = vals["question"].orEmpty()
                val a = vals["answer"].orEmpty()
                val c = vals["category"].orEmpty()
                val h = vals["hint"].orEmpty()
                val d = vals["difficulty"].orEmpty()
                if (editing != null) {
                    contentManager.extendedIslamicStore.updateGeneralQA(editing.id, q, a, c, h, d)
                } else {
                    contentManager.extendedIslamicStore.addGeneralQA(q, a, c, h, d)
                }
                showAddDialog = false
                editingGeneral = null
            }
        )
    }

    deletingReligious?.let { qa ->
        CreatorConfirmDialog(
            title = "حذف السؤال الديني",
            message = "هل تريد حذف هذا السؤال نهائياً؟\n${qa.questionAr.take(100)}",
            onDismiss = { deletingReligious = null },
            onConfirm = {
                contentManager.deleteQA(qa.id)
                deletingReligious = null
            }
        )
    }

    deletingGeneral?.let { qa ->
        CreatorConfirmDialog(
            title = "حذف السؤال العام",
            message = "هل تريد حذف هذا السؤال نهائياً؟\n${qa.questionAr.take(100)}",
            onDismiss = { deletingGeneral = null },
            onConfirm = {
                contentManager.extendedIslamicStore.deleteGeneralQA(qa.id)
                deletingGeneral = null
            }
        )
    }

    if (showResetDialog) {
        val label = if (selectedTab == 0) "الأسئلة الدينية" else "الأسئلة العامة"
        CreatorConfirmDialog(
            title = "استعادة $label",
            message = "سيتم استعادة قائمة $label الافتراضية واستبدال التعديلات الحالية. هل تريد المتابعة؟",
            confirmLabel = "استعادة",
            isDestructive = false,
            onDismiss = { showResetDialog = false },
            onConfirm = {
                if (selectedTab == 0) contentManager.resetQAs()
                else contentManager.extendedIslamicStore.resetGeneralQAs()
                showResetDialog = false
            }
        )
    }
}
