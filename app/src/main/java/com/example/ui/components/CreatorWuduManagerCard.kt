package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppPreferences
import com.example.data.local.WuduKnowledgeItem
import com.example.data.local.WuduMethodStep
import com.example.data.local.WuduSectionType
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

private val WuduVisualKeys = listOf(
    "intention" to "نية",
    "hands" to "كفين",
    "mouth" to "مضمضة",
    "nose" to "استنشاق",
    "face" to "وجه",
    "arms" to "يدين",
    "head" to "رأس",
    "ears" to "أذنين",
    "feet" to "رجلين",
    "dua" to "دعاء"
)

/**
 * Full CRUD manager in Creator Studio for the Wudu section:
 * add, edit, delete, or reset both Method Steps and Knowledge Items (Conditions, Pillars, Sunnahs, Rulings, Nullifiers, Duas).
 */
@Composable
fun CreatorWuduContentManagerCard(
    appPreferences: AppPreferences,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val steps by appPreferences.wuduMethodSteps.collectAsStateWithLifecycle()
    val items by appPreferences.wuduKnowledgeItems.collectAsStateWithLifecycle()

    var activeTab by remember { mutableIntStateOf(0) } // 0: خطوات طريقة الوضوء, 1: الشروط والأركان والأحكام
    var expanded by remember { mutableStateOf(false) }

    var editingStep by remember { mutableStateOf<WuduMethodStep?>(null) }
    var showStepDialog by remember { mutableStateOf(false) }

    var editingItem by remember { mutableStateOf<WuduKnowledgeItem?>(null) }
    var showItemDialog by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("creator_wudu_crud_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, EmeraldLight.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.WaterDrop, contentDescription = null, tint = EmeraldLight)
                    Column {
                        Text(
                            text = "إدارة محتوى قسم الوضوء",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldLight
                        )
                        Text(
                            text = "خطوات: ${steps.size} • معلومات وأحكام: ${items.size} (إضافة / تعديل / حذف)",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("creator_wudu_crud_toggle_btn")
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (expanded) "إخفاء" else "إدارة",
                        tint = GoldAccent
                    )
                }
            }

            if (expanded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        label = { Text("خطوات الوضوء (${steps.size})", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        label = { Text("الأحكام والمعلومات (${items.size})", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (activeTab == 0) {
                                editingStep = null
                                showStepDialog = true
                            } else {
                                editingItem = null
                                showItemDialog = true
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("creator_wudu_add_btn")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (activeTab == 0) "إضافة خطوة" else "إضافة بند", fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            if (activeTab == 0) appPreferences.resetWuduMethodSteps()
                            else appPreferences.resetWuduKnowledgeItems()
                            Toast.makeText(context, "تمت استعادة البيانات الافتراضية لقسم الوضوء", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("creator_wudu_reset_btn")
                    ) {
                        Icon(Icons.Filled.Restore, contentDescription = "الافتراضي", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("الافتراضي", fontSize = 11.5.sp)
                    }
                }

                if (activeTab == 0) {
                    steps.forEach { step ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${step.stepNumber}. ${step.titleAr} (×${step.repeatCount})",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = step.instructionAr,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        editingStep = step
                                        showStepDialog = true
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = "تعديل", tint = GoldAccent, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = {
                                        appPreferences.deleteWuduMethodStep(step.id)
                                        Toast.makeText(context, "تم حذف الخطوة", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "حذف", tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                } else {
                    items.forEach { item ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${item.titleAr} • ${item.section.titleAr}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = item.summaryAr,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        editingItem = item
                                        showItemDialog = true
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = "تعديل", tint = GoldAccent, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = {
                                        appPreferences.deleteWuduKnowledgeItem(item.id)
                                        Toast.makeText(context, "تم حذف البند", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "حذف", tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showStepDialog) {
        WuduStepEditorDialog(
            initial = editingStep,
            onDismiss = { showStepDialog = false },
            onSave = { step ->
                appPreferences.upsertWuduMethodStep(step)
                showStepDialog = false
                Toast.makeText(context, "تم حفظ خطوة الوضوء", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showItemDialog) {
        WuduKnowledgeEditorDialog(
            initial = editingItem,
            onDismiss = { showItemDialog = false },
            onSave = { item ->
                appPreferences.upsertWuduKnowledgeItem(item)
                showItemDialog = false
                Toast.makeText(context, "تم حفظ بند الوضوء", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
private fun WuduStepEditorDialog(
    initial: WuduMethodStep?,
    onDismiss: () -> Unit,
    onSave: (WuduMethodStep) -> Unit
) {
    var title by remember { mutableStateOf(initial?.titleAr.orEmpty()) }
    var badge by remember { mutableStateOf(initial?.shortBadgeAr ?: "سنة") }
    var instruction by remember { mutableStateOf(initial?.instructionAr.orEmpty()) }
    var tip by remember { mutableStateOf(initial?.tipAr.orEmpty()) }
    var repeatCount by remember { mutableIntStateOf(initial?.repeatCount ?: 3) }
    var isPillar by remember { mutableStateOf(initial?.isPillar ?: false) }
    var visualKey by remember { mutableStateOf(initial?.visualKey ?: "hands") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "إضافة خطوة وضوء" else "تعديل خطوة وضوء", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان الخطوة") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = badge, onValueChange = { badge = it }, label = { Text("التصنيف (ركن / سنة)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = instruction, onValueChange = { instruction = it }, label = { Text("الشرح وطريقة التطبيق") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                OutlinedTextField(value = tip, onValueChange = { tip = it }, label = { Text("ملاحظة أو دليل") }, modifier = Modifier.fillMaxWidth(), minLines = 2)

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("التكرار: $repeatCount", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Row {
                        IconButton(onClick = { if (repeatCount > 1) repeatCount-- }, modifier = Modifier.minimumInteractiveComponentSize()) {
                            Icon(Icons.Filled.Remove, contentDescription = "إنقاص")
                        }
                        IconButton(onClick = { if (repeatCount < 10) repeatCount++ }, modifier = Modifier.minimumInteractiveComponentSize()) {
                            Icon(Icons.Filled.Add, contentDescription = "زيادة")
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("هل هي ركن أساسي؟", fontSize = 13.sp)
                    Switch(checked = isPillar, onCheckedChange = { isPillar = it })
                }

                Text("المشهد المرئي (بدون نت):", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    WuduVisualKeys.forEach { (key, label) ->
                        FilterChip(
                            selected = visualKey == key,
                            onClick = { visualKey = key },
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank() && instruction.isNotBlank(),
                onClick = {
                    onSave(
                        WuduMethodStep(
                            id = initial?.id ?: "wudu_step_${System.currentTimeMillis()}",
                            stepNumber = initial?.stepNumber ?: 1,
                            titleAr = title.trim(),
                            shortBadgeAr = badge.trim().ifBlank { if (isPillar) "ركن" else "سنة" },
                            repeatCount = repeatCount,
                            isPillar = isPillar,
                            instructionAr = instruction.trim(),
                            tipAr = tip.trim(),
                            durationMillis = initial?.durationMillis ?: 5_500L,
                            visualKey = visualKey
                        )
                    )
                }
            ) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun WuduKnowledgeEditorDialog(
    initial: WuduKnowledgeItem?,
    onDismiss: () -> Unit,
    onSave: (WuduKnowledgeItem) -> Unit
) {
    var section by remember { mutableStateOf(initial?.section ?: WuduSectionType.CONDITIONS) }
    var title by remember { mutableStateOf(initial?.titleAr.orEmpty()) }
    var badge by remember { mutableStateOf(initial?.badgeAr ?: "حكم") }
    var summary by remember { mutableStateOf(initial?.summaryAr.orEmpty()) }
    var details by remember { mutableStateOf(initial?.detailsAr.orEmpty()) }
    var evidence by remember { mutableStateOf(initial?.evidenceAr.orEmpty()) }
    var isEssential by remember { mutableStateOf(initial?.isEssential ?: false) }

    val selectableSections = remember { WuduSectionType.entries.filter { it != WuduSectionType.METHOD } }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "إضافة معلومة/حكم للوضوء" else "تعديل بند الوضوء", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("القسم:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    selectableSections.forEach { sec ->
                        FilterChip(
                            selected = section == sec,
                            onClick = { section = sec },
                            label = { Text(sec.titleAr, fontSize = 11.sp) }
                        )
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("العنوان") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = badge, onValueChange = { badge = it }, label = { Text("الوسم (شرط / ركن / سنة)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("الملخص") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text("التفصيل الفقهي") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                OutlinedTextField(value = evidence, onValueChange = { evidence = it }, label = { Text("الدليل من القرآن والسنة") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("بند أساسي مميز", fontSize = 13.sp)
                    Switch(checked = isEssential, onCheckedChange = { isEssential = it })
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank() && summary.isNotBlank(),
                onClick = {
                    onSave(
                        WuduKnowledgeItem(
                            id = initial?.id ?: "wk_${System.currentTimeMillis()}",
                            orderNumber = initial?.orderNumber ?: 1,
                            section = section,
                            titleAr = title.trim(),
                            badgeAr = badge.trim().ifBlank { section.titleAr },
                            summaryAr = summary.trim(),
                            detailsAr = details.trim().ifBlank { summary.trim() },
                            evidenceAr = evidence.trim(),
                            isEssential = isEssential
                        )
                    )
                }
            ) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}
