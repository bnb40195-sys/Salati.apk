package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent
import com.example.widget.CreatorCustomWidget
import com.example.widget.CreatorCustomWidgetStore
import com.example.widget.PrayerAppWidgetProvider
import com.example.widget.QuranAyahWidgetCatalog
import com.example.widget.QuranWidgetStateStore
import com.example.widget.QuoteHadithWidgetCatalog
import com.example.widget.WidgetAppearanceConfig
import com.example.widget.WidgetAppearancePresets
import com.example.widget.WidgetStyleStore
import kotlin.math.roundToInt

@Composable
fun CreatorWidgetsManagerSection(
    onOpenWidgetsStudio: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var customWidgets by remember { mutableStateOf(CreatorCustomWidgetStore.readAll(context)) }
    var templateStates by remember {
        mutableStateOf(
            (1..5).associateWith { CreatorCustomWidgetStore.isTemplateActive(context, it) }
        )
    }

    var editingWidget by remember { mutableStateOf<CreatorCustomWidget?>(null) }
    var deletingWidget by remember { mutableStateOf<CreatorCustomWidget?>(null) }
    var manualPinWidgetLabel by remember { mutableStateOf<String?>(null) }

    val templateDefs = remember {
        listOf(
            Triple(1, "ويدجت 1: شريط المواقيت الخمسة الكامل", "يعرض الفجر والشروق والظهر والعصر والمغرب والعشاء مع الوقت المتبقي"),
            Triple(2, "ويدجت 2: الصلاة القادمة بالعد التنازلي", "عرض صلاة قادمة بشكل بطاقة بارزة وساعة رقمية ودرجة الحرارة"),
            Triple(3, "ويدجت 3: آية اليوم والحديث الشريف المتجدد", "آية قرآنية مختارة وحديث نبوي شريف مع التفسير والتدبر اليومي"),
            Triple(4, "ويدجت 4: التقويم الهجري وطور القمر والتاريخ", "التاريخ الهجري الكامل، التقويم الميلادي، وشكل طور القمر الحالي"),
            Triple(5, "ويدجت 5: المسبحة الإلكترونية والأذكار السريعة", "عداد تسبيح فوري مع زر الاستغفار وأذكار الصباح والمساء السريعة")
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("creator_widgets_manager_section"),
        contentPadding = PaddingValues(bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onOpenWidgetsStudio?.invoke() },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("creator_open_widgets_studio_button")
                ) {
                    Icon(Icons.Filled.Widgets, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "فتح محرر الويدجت الكامل (الألوان، الشفافية، الخط، العناصر)",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                Button(
                    onClick = {
                        editingWidget = CreatorCustomWidget(
                            titleAr = "",
                            subtitleAr = "",
                            kind = CreatorCustomWidget.KIND_QUOTE_HADITH
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldLight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("creator_add_new_widget_btn")
                ) {
                    Icon(Icons.Filled.AddBox, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "إضافة ويدجت جديد مخصص",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Creator-added custom widgets section
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "الويدجات الجديدة المضافة (${customWidgets.size})",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "أنشئ ويدجت مخصص (آية، حديث/مقولة، مشغل قرآن، أو مواقيت) وعدّل تصميمه وأضفه مباشرة للشاشة الرئيسية",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (customWidgets.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    border = BorderStroke(1.dp, EmeraldLight.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Widgets, contentDescription = null, tint = EmeraldLight, modifier = Modifier.size(30.dp))
                        Text(
                            text = "لا توجد ويدجات مضافة بعد",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "اضغط على «إضافة ويدجت جديد مخصص» لإنشاء ويدجت وتثبيته على الشاشة الرئيسية",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(customWidgets, key = { "cw_${it.id}" }) { cw ->
                CreatorCustomWidgetCard(
                    widget = cw,
                    onToggle = { enabled ->
                        customWidgets = CreatorCustomWidgetStore.toggleEnabled(context, cw.id, enabled)
                    },
                    onEdit = { editingWidget = cw },
                    onDelete = { deletingWidget = cw },
                    onApplyAndPin = {
                        val target = CreatorCustomWidgetStore.applyToRealWidget(context, cw)
                        requestPinWidgetCompat(
                            context = context,
                            providerClass = target.providerClass,
                            widgetLabelAr = target.labelAr,
                            callbackAction = target.callbackAction,
                            requestCode = target.requestCode,
                            onManualInstructions = { label -> manualPinWidgetLabel = label }
                        )
                    }
                )
            }
        }

        // Core 5 templates section
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "إدارة وتخصيص قوالب الويدجات الـ 5 الأساسية",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "ويدجات تعمل خارج التطبيق على شاشة الهاتف الرئيسية مع إمكانية التعديل والتفعيل",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(templateDefs, key = { "tpl_${it.first}" }) { (slot, title, desc) ->
            val isActive = templateStates[slot] ?: true
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                            Text(text = desc, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = isActive,
                            onCheckedChange = { checked ->
                                CreatorCustomWidgetStore.setTemplateActive(context, slot, checked)
                                templateStates = templateStates + (slot to checked)
                            },
                            modifier = Modifier.testTag("creator_template_switch_$slot")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Widgets, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                                Text("معاينة الويدجت للشاشة الخارجية", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isActive) EmeraldLight.copy(alpha = 0.2f) else MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = if (isActive) "جاهز للعمل" else "معطّل",
                                    fontSize = 10.sp,
                                    color = if (isActive) EmeraldLight else MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            val provider = PrayerAppWidgetProvider.providerClassForSlot(slot)
                            requestPinWidgetCompat(
                                context = context,
                                providerClass = provider,
                                widgetLabelAr = title,
                                callbackAction = PrayerAppWidgetProvider.ACTION_UPDATE_WIDGET,
                                requestCode = 3500 + slot,
                                onManualInstructions = { label -> manualPinWidgetLabel = label }
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("creator_pin_template_$slot")
                    ) {
                        Icon(Icons.Filled.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("إضافة هذا القالب إلى الشاشة الرئيسية", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    val activeEdit = editingWidget
    if (activeEdit != null) {
        CreatorCustomWidgetEditorDialog(
            initial = activeEdit,
            isNew = customWidgets.none { it.id == activeEdit.id },
            onDismiss = { editingWidget = null },
            onSave = { saved ->
                customWidgets = CreatorCustomWidgetStore.upsert(context, saved)
                CreatorCustomWidgetStore.applyToRealWidget(context, saved)
                Toast.makeText(context, "تم حفظ الويدجت الجديد وتطبيقه بنجاح", Toast.LENGTH_SHORT).show()
                editingWidget = null
            }
        )
    }

    val pendingDelete = deletingWidget
    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = { deletingWidget = null },
            title = { Text("تأكيد حذف الويدجت", fontWeight = FontWeight.Bold) },
            text = { Text("هل تريد حذف ويدجت «${pendingDelete.titleAr}»؟") },
            confirmButton = {
                Button(
                    onClick = {
                        customWidgets = CreatorCustomWidgetStore.delete(context, pendingDelete.id)
                        deletingWidget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("حذف")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingWidget = null }) { Text("إلغاء") }
            }
        )
    }

    if (manualPinWidgetLabel != null) {
        AlertDialog(
            onDismissRequest = { manualPinWidgetLabel = null },
            title = { Text("إضافة الويدجت يدوياً", fontWeight = FontWeight.Bold, color = GoldAccent) },
            text = {
                Text("اضغط مطولاً على مساحة فارغة في الشاشة الرئيسية، ثم اختر «الويدجات» وابحث عن تطبيق ديني لإضافة «$manualPinWidgetLabel».")
            },
            confirmButton = {
                TextButton(onClick = { manualPinWidgetLabel = null }) { Text("حسناً") }
            }
        )
    }
}

@Composable
private fun CreatorCustomWidgetCard(
    widget: CreatorCustomWidget,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onApplyAndPin: () -> Unit
) {
    val bgColor = Color(widget.bgColorHex).withWidgetAlpha(widget.bgAlphaPercent)
    val textColor = Color(widget.textColorHex)
    val accentColor = Color(widget.accentColorHex)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("creator_custom_widget_card_${widget.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (widget.isEnabled) accentColor.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = accentColor.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = CreatorCustomWidget.kindLabelAr(widget.kind),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        if (widget.isEnabled) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = EmeraldLight.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = "مفعّل",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldLight,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = widget.titleAr,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (widget.subtitleAr.isNotBlank()) {
                        Text(
                            text = widget.subtitleAr,
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Switch(
                    checked = widget.isEnabled,
                    onCheckedChange = onToggle,
                    modifier = Modifier.testTag("creator_custom_widget_switch_${widget.id}")
                )
            }

            // Styled live mini preview
            Surface(
                shape = RoundedCornerShape(widget.cornerDp.coerceIn(0, 28).dp),
                color = bgColor,
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = widget.customText.ifBlank {
                            when (widget.kind) {
                                CreatorCustomWidget.KIND_AYAH -> QuranAyahWidgetCatalog.getAt(0).textAr
                                CreatorCustomWidget.KIND_PLAYER -> QuranWidgetStateStore.surahTitleFor(36)
                                CreatorCustomWidget.KIND_PRAYER -> "الصلاة القادمة: العصر • سبحان الله العظيم"
                                else -> QuoteHadithWidgetCatalog.getAt(widget.quoteMode, 0).textAr
                            }
                        },
                        fontSize = (13f * widget.fontScale).coerceIn(11f, 18f).sp,
                        color = textColor,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    val refPreview = widget.customReference.ifBlank { widget.titleAr }
                    if (refPreview.isNotBlank()) {
                        Text(
                            text = refPreview,
                            fontSize = 10.5.sp,
                            color = Color(widget.secondaryTextColorHex),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = onApplyAndPin,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .heightIn(min = 48.dp)
                        .testTag("creator_custom_widget_pin_${widget.id}")
                ) {
                    Icon(Icons.Filled.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("إضافة للشاشة", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .heightIn(min = 48.dp)
                        .testTag("creator_custom_widget_edit_${widget.id}")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("تعديل", fontSize = 11.5.sp)
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("creator_custom_widget_delete_${widget.id}")
                ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف الويدجت", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun CreatorCustomWidgetEditorDialog(
    initial: CreatorCustomWidget,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (CreatorCustomWidget) -> Unit
) {
    var draft by remember(initial) { mutableStateOf(initial) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 720.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isNew) "إضافة ويدجت جديد" else "تعديل الويدجت المخصص",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldAccent
                )

                // Live mini preview
                val previewBg = Color(draft.bgColorHex).withWidgetAlpha(draft.bgAlphaPercent)
                Surface(
                    shape = RoundedCornerShape(draft.cornerDp.coerceIn(0, 32).dp),
                    color = previewBg,
                    border = BorderStroke(1.dp, Color(draft.accentColorHex).copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = draft.titleAr.ifBlank { CreatorCustomWidget.kindLabelAr(draft.kind) },
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(draft.accentColorHex)
                        )
                        Text(
                            text = draft.customText.ifBlank {
                                when (draft.kind) {
                                    CreatorCustomWidget.KIND_AYAH -> QuranAyahWidgetCatalog.getAt(0).textAr
                                    CreatorCustomWidget.KIND_PLAYER -> QuranWidgetStateStore.surahTitleFor(36)
                                    CreatorCustomWidget.KIND_PRAYER -> "الصلاة القادمة: العصر • سبحان الله العظيم"
                                    else -> QuoteHadithWidgetCatalog.getAt(draft.quoteMode, 0).textAr
                                }
                            },
                            fontSize = (15f * draft.fontScale).coerceIn(11f, 22f).sp,
                            color = Color(draft.textColorHex),
                            textAlign = TextAlign.Center,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (draft.customReference.isNotBlank()) {
                            Text(
                                text = draft.customReference,
                                fontSize = 11.sp,
                                color = Color(draft.secondaryTextColorHex)
                            )
                        }
                    }
                }

                // Widget type selector
                Text("نوع الويدجت:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        CreatorCustomWidget.KIND_QUOTE_HADITH,
                        CreatorCustomWidget.KIND_AYAH,
                        CreatorCustomWidget.KIND_PLAYER,
                        CreatorCustomWidget.KIND_PRAYER
                    ).forEach { kind ->
                        FilterChip(
                            selected = draft.kind == kind,
                            onClick = { draft = draft.copy(kind = kind) },
                            label = { Text(CreatorCustomWidget.kindLabelAr(kind), fontSize = 12.sp) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("creator_widget_kind_$kind")
                        )
                    }
                }

                if (draft.kind == CreatorCustomWidget.KIND_QUOTE_HADITH) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            WidgetAppearanceConfig.QUOTE_MODE_BOTH,
                            WidgetAppearanceConfig.QUOTE_MODE_HADITH,
                            WidgetAppearanceConfig.QUOTE_MODE_QUOTE,
                            WidgetAppearanceConfig.QUOTE_MODE_WISDOM
                        ).forEach { mode ->
                            FilterChip(
                                selected = draft.quoteMode == mode,
                                onClick = { draft = draft.copy(quoteMode = mode) },
                                label = { Text(WidgetStyleStore.quoteModeLabelAr(mode), fontSize = 12.sp) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = draft.titleAr,
                    onValueChange = { draft = draft.copy(titleAr = it) },
                    label = { Text("اسم الويدجت") },
                    placeholder = { Text("مثال: ويدجت أذكار الصباح") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("creator_widget_title_input")
                )
                OutlinedTextField(
                    value = draft.subtitleAr,
                    onValueChange = { draft = draft.copy(subtitleAr = it) },
                    label = { Text("وصف مختصر (اختياري)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("creator_widget_subtitle_input")
                )
                OutlinedTextField(
                    value = draft.customText,
                    onValueChange = { draft = draft.copy(customText = it) },
                    label = {
                        Text(
                            if (draft.kind == CreatorCustomWidget.KIND_PRAYER) "نص الذكر داخل الويدجت (اختياري)"
                            else "نص مخصص (اختياري)"
                        )
                    },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("creator_widget_custom_text_input")
                )
                if (draft.kind != CreatorCustomWidget.KIND_PLAYER && draft.kind != CreatorCustomWidget.KIND_PRAYER) {
                    OutlinedTextField(
                        value = draft.customReference,
                        onValueChange = { draft = draft.copy(customReference = it) },
                        label = { Text("المصدر أو السورة (اختياري)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("creator_widget_custom_ref_input")
                    )
                }

                Text("السمة والألوان:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WidgetAppearancePresets.all.forEach { preset ->
                        FilterChip(
                            selected = draft.presetId == preset.id,
                            onClick = {
                                draft = draft.copy(
                                    presetId = preset.id,
                                    bgColorHex = preset.bgColorHex,
                                    bgAlphaPercent = preset.bgAlphaPercent,
                                    textColorHex = preset.textColorHex,
                                    secondaryTextColorHex = preset.secondaryTextColorHex,
                                    accentColorHex = preset.accentColorHex
                                )
                            },
                            label = { Text(preset.labelAr, fontSize = 12.sp) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(Color(preset.bgColorHex))
                                        .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                                )
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                Text("الشفافية: ${draft.bgAlphaPercent}%", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Slider(
                    value = draft.bgAlphaPercent.toFloat(),
                    onValueChange = { draft = draft.copy(bgAlphaPercent = it.roundToInt()) },
                    valueRange = 20f..100f
                )

                Text("استدارة الحواف: ${draft.cornerDp}dp", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Slider(
                    value = draft.cornerDp.toFloat(),
                    onValueChange = { draft = draft.copy(cornerDp = it.roundToInt()) },
                    valueRange = 0f..32f
                )

                Text("حجم الخط: ${(draft.fontScale * 100).roundToInt()}%", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Slider(
                    value = draft.fontScale,
                    onValueChange = { draft = draft.copy(fontScale = it) },
                    valueRange = 0.8f..1.35f
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("creator_widget_cancel_btn")
                    ) {
                        Text("إلغاء")
                    }
                    Button(
                        onClick = { onSave(draft) },
                        modifier = Modifier
                            .weight(1.4f)
                            .heightIn(min = 48.dp)
                            .testTag("creator_widget_save_btn")
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isNew) "إضافة الويدجت" else "حفظ التعديلات", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
