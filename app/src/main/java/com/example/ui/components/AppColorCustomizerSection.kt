package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppColorPalette
import com.example.ui.theme.PresetAppPalettes
import java.util.UUID

@Composable
fun AppColorCustomizerSection(
    activePalette: AppColorPalette,
    savedPalettes: List<AppColorPalette>,
    onApplyPalette: (AppColorPalette) -> Unit,
    onSaveCustomPalette: (AppColorPalette, Boolean) -> Unit,
    onDeleteCustomPalette: (String) -> Unit,
    onResetPalettes: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingId by remember { mutableStateOf<String?>(null) }
    var paletteName by remember(activePalette.id) { mutableStateOf("${activePalette.nameAr} (مخصص)") }
    var primaryHex by remember(activePalette) { mutableStateOf(activePalette.primaryHex) }
    var accentHex by remember(activePalette) { mutableStateOf(activePalette.accentHex) }
    var bgHex by remember(activePalette) { mutableStateOf(activePalette.backgroundHex) }
    var surfaceHex by remember(activePalette) { mutableStateOf(activePalette.surfaceHex) }
    var cardHex by remember(activePalette) { mutableStateOf(activePalette.cardHex) }
    var textHex by remember(activePalette) { mutableStateOf(activePalette.textPrimaryHex) }
    var expandedRole by remember { mutableStateOf("primary") }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("app_color_customizer_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Active Palette Header Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Column {
                            Text(
                                text = "تخصيص وتطبيق ألوان التطبيق بالكامل",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "النشط الآن: ${activePalette.nameAr}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            editingId = null
                            onResetPalettes()
                            statusBanner = "تمت استعادة الألوان الافتراضية على كامل التطبيق"
                        },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("افتراضي", fontSize = 11.sp)
                    }
                }

                // Active color strip
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf(
                        "أساسي" to Color(activePalette.primaryHex),
                        "تمييز" to Color(activePalette.accentHex),
                        "خلفية" to Color(activePalette.backgroundHex),
                        "سطح" to Color(activePalette.surfaceHex),
                        "بطاقة" to Color(activePalette.cardHex),
                        "نص" to Color(activePalette.textPrimaryHex)
                    ).forEach { (label, color) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), CircleShape)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(label, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Preset Palettes
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "قوالب الألوان الجاهزة (اضغط للتطبيق الفوري):",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                PresetAppPalettes.presets.forEach { preset ->
                    val isSelected = activePalette.id == preset.id
                    PaletteRowCard(
                        palette = preset,
                        isSelected = isSelected,
                        showEditDelete = false,
                        onApply = {
                            editingId = null
                            onApplyPalette(preset)
                            statusBanner = "تم تطبيق قالب \"${preset.nameAr}\" على كامل التطبيق"
                        },
                        onEdit = {},
                        onDelete = {}
                    )
                }

                if (savedPalettes.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "قوالبك المخصصة المحفوظة (${savedPalettes.size}):",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    savedPalettes.forEach { custom ->
                        val isSelected = activePalette.id == custom.id
                        PaletteRowCard(
                            palette = custom,
                            isSelected = isSelected,
                            showEditDelete = true,
                            onApply = {
                                onApplyPalette(custom)
                                statusBanner = "تم تطبيق القالب المخصص \"${custom.nameAr}\""
                            },
                            onEdit = {
                                editingId = custom.id
                                paletteName = custom.nameAr
                                primaryHex = custom.primaryHex
                                accentHex = custom.accentHex
                                bgHex = custom.backgroundHex
                                surfaceHex = custom.surfaceHex
                                cardHex = custom.cardHex
                                textHex = custom.textPrimaryHex
                                statusBanner = "تم تحميل \"${custom.nameAr}\" للتعديل بالأسفل"
                            },
                            onDelete = {
                                if (editingId == custom.id) editingId = null
                                onDeleteCustomPalette(custom.id)
                                statusBanner = "تم حذف القالب \"${custom.nameAr}\""
                            }
                        )
                    }
                }
            }
        }

        // Custom Palette Creator / Editor
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (editingId == null) "إضافة وتصميم قالب ألوان خاص" else "تعديل القالب المخصص",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )

                OutlinedTextField(
                    value = paletteName,
                    onValueChange = { paletteName = it },
                    label = { Text("اسم القالب") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Live Preview Box
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(bgHex),
                    border = BorderStroke(1.dp, Color(primaryHex).copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "معاينة حية على واجهة ديني",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(accentHex)
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(cardHex),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "الصلاة القادمة: الظهر",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(textHex)
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(primaryHex)
                                ) {
                                    Text(
                                        text = "تطبيق",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Role Editors
                val roleSwatchesPrimary = listOf(
                    0xFF10B981L, 0xFF059669L, 0xFFD4AF37L, 0xFF38BDF8L,
                    0xFF6366F1L, 0xFFA78BFAL, 0xFFF59E0BL, 0xFF14B8A6L, 0xFFEC4899L, 0xFFEF4444L
                )
                val roleSwatchesBg = listOf(
                    0xFF061813L, 0xFF0A231CL, 0xFF113228L, 0xFF0B0D10L, 0xFF000000L,
                    0xFF14171DL, 0xFF07111EL, 0xFF110C1DL, 0xFF17100AL, 0xFF041719L,
                    0xFF1E293BL, 0xFFFAF6EEL, 0xFFF3F8F5L, 0xFFFFFFFFL
                )
                val roleSwatchesText = listOf(
                    0xFFF0FDF4L, 0xFFFFFFFFL, 0xFFFEF3C7L, 0xFFE0F2FEL, 0xFFE2E8F0L,
                    0xFF0F172AL, 0xFF1C1917L, 0xFF1E293BL
                )

                ColorRoleSelector(
                    title = "اللون الأساسي (الأزرار والعناوين)",
                    roleKey = "primary",
                    currentHex = primaryHex,
                    swatches = roleSwatchesPrimary,
                    isExpanded = expandedRole == "primary",
                    onToggleExpand = { expandedRole = if (expandedRole == "primary") "" else "primary" },
                    onChangeHex = { primaryHex = it }
                )

                ColorRoleSelector(
                    title = "لون التمييز والزخارف الذهبية",
                    roleKey = "accent",
                    currentHex = accentHex,
                    swatches = roleSwatchesPrimary,
                    isExpanded = expandedRole == "accent",
                    onToggleExpand = { expandedRole = if (expandedRole == "accent") "" else "accent" },
                    onChangeHex = { accentHex = it }
                )

                ColorRoleSelector(
                    title = "خلفية الشاشات الرئيسية",
                    roleKey = "background",
                    currentHex = bgHex,
                    swatches = roleSwatchesBg,
                    isExpanded = expandedRole == "background",
                    onToggleExpand = { expandedRole = if (expandedRole == "background") "" else "background" },
                    onChangeHex = { bgHex = it }
                )

                ColorRoleSelector(
                    title = "لون الأسطح والقوائم",
                    roleKey = "surface",
                    currentHex = surfaceHex,
                    swatches = roleSwatchesBg,
                    isExpanded = expandedRole == "surface",
                    onToggleExpand = { expandedRole = if (expandedRole == "surface") "" else "surface" },
                    onChangeHex = { surfaceHex = it }
                )

                ColorRoleSelector(
                    title = "لون البطاقات الداخلية",
                    roleKey = "card",
                    currentHex = cardHex,
                    swatches = roleSwatchesBg,
                    isExpanded = expandedRole == "card",
                    onToggleExpand = { expandedRole = if (expandedRole == "card") "" else "card" },
                    onChangeHex = { cardHex = it }
                )

                ColorRoleSelector(
                    title = "لون النصوص الرئيسية",
                    roleKey = "text",
                    currentHex = textHex,
                    swatches = roleSwatchesText,
                    isExpanded = expandedRole == "text",
                    onToggleExpand = { expandedRole = if (expandedRole == "text") "" else "text" },
                    onChangeHex = { textHex = it }
                )

                if (statusBanner != null) {
                    Text(
                        text = statusBanner!!,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val newId = editingId ?: ("custom_pal_" + UUID.randomUUID().toString().take(8))
                            val newPalette = AppColorPalette(
                                id = newId,
                                nameAr = paletteName.trim().ifEmpty { "ألوان مخصصة" },
                                primaryHex = primaryHex,
                                accentHex = accentHex,
                                backgroundHex = bgHex,
                                surfaceHex = surfaceHex,
                                cardHex = cardHex,
                                textPrimaryHex = textHex,
                                isCustom = true
                            )
                            onSaveCustomPalette(newPalette, true)
                            editingId = newPalette.id
                            statusBanner = "تم حفظ وتطبيق \"${newPalette.nameAr}\" على التطبيق بالكامل!"
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_apply_palette_button")
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (editingId == null) "حفظ وتطبيق على التطبيق" else "تحديث وتطبيق التعديل",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (editingId != null) {
                        OutlinedButton(
                            onClick = { editingId = null },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("قالب جديد", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaletteRowCard(
    palette: AppColorPalette,
    isSelected: Boolean,
    showEditDelete: Boolean,
    onApply: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        onClick = onApply,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                    listOf(palette.primaryHex, palette.accentHex, palette.backgroundHex).forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                        )
                    }
                }
                Text(
                    text = palette.nameAr,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isSelected) {
                    Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primary) {
                        Text(
                            text = "مفعّل",
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                if (showEditDelete) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Filled.Edit, contentDescription = "تعديل", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(17.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Filled.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(17.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorRoleSelector(
    title: String,
    roleKey: String,
    currentHex: Long,
    swatches: List<Long>,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onChangeHex: (Long) -> Unit
) {
    val currentColor = Color(currentHex)
    val argb = currentColor.toArgb()
    var red by remember(currentHex) { mutableStateOf(((argb shr 16) and 0xFF).toFloat()) }
    var green by remember(currentHex) { mutableStateOf(((argb shr 8) and 0xFF).toFloat()) }
    var blue by remember(currentHex) { mutableStateOf((argb and 0xFF).toFloat()) }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(currentColor)
                            .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                    )
                    Text(title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                swatches.forEach { swatchHex ->
                    val selected = swatchHex == currentHex
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color(swatchHex))
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) Color.White else Color.White.copy(alpha = 0.3f),
                                shape = CircleShape
                            )
                            .clickable { onChangeHex(swatchHex) }
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    fun updateRgb(r: Float, g: Float, b: Float) {
                        val hexVal = (0xFFL shl 24) or
                            ((r.toInt().coerceIn(0, 255).toLong()) shl 16) or
                            ((g.toInt().coerceIn(0, 255).toLong()) shl 8) or
                            (b.toInt().coerceIn(0, 255).toLong())
                        onChangeHex(hexVal)
                    }

                    Text("أحمر (${red.toInt()}) • أخضر (${green.toInt()}) • أزرق (${blue.toInt()})", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Slider(
                        value = red,
                        onValueChange = { red = it; updateRgb(red, green, blue) },
                        valueRange = 0f..255f,
                        modifier = Modifier.testTag("slider_${roleKey}_r")
                    )
                    Slider(
                        value = green,
                        onValueChange = { green = it; updateRgb(red, green, blue) },
                        valueRange = 0f..255f,
                        modifier = Modifier.testTag("slider_${roleKey}_g")
                    )
                    Slider(
                        value = blue,
                        onValueChange = { blue = it; updateRgb(red, green, blue) },
                        valueRange = 0f..255f,
                        modifier = Modifier.testTag("slider_${roleKey}_b")
                    )
                }
            }
        }
    }
}
