package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CustomContentManager
import com.example.data.models.Qari
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

private val creatorRiwayahOptions = listOf(
    "all" to "الكل (تلاوة وذكية)",
    "warsh" to "ورش عن نافع",
    "hafs" to "حفص عن عاصم",
    "qalun" to "قالون عن نافع",
    "duri" to "الدوري",
    "susi" to "السوسي",
    "shubah" to "شعبة"
)

private fun riwayahDisplayLabel(riwayahId: String): String =
    creatorRiwayahOptions.find { it.first.equals(riwayahId, ignoreCase = true) }?.second ?: riwayahId

@Composable
fun CreatorQarisManager(
    qarisList: List<Qari>,
    contentManager: CustomContentManager,
    onPlayQariSample: ((Qari) -> Unit)? = null
) {
    var searchText by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var qariToEdit by remember { mutableStateOf<Qari?>(null) }
    var qariToDelete by remember { mutableStateOf<Qari?>(null) }

    var nameArInput by remember { mutableStateOf("") }
    var nameEnInput by remember { mutableStateOf("") }
    var serverUrlInput by remember { mutableStateOf("") }
    var riwayahIdInput by remember { mutableStateOf("all") }

    val filteredQaris = remember(qarisList, searchText) {
        if (searchText.isBlank()) qarisList
        else qarisList.filter {
            it.nameAr.contains(searchText, ignoreCase = true) ||
                it.nameEn.contains(searchText, ignoreCase = true) ||
                it.riwayahId.contains(searchText, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("creator_qaris_manager"),
        contentPadding = PaddingValues(bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "إدارة قراء تلاوة القرآن والتلاوة الذكية (${qarisList.size})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent
                        )
                        Text(
                            text = "إضافة قراء جدد أو تعديل أسماء وروابط الصوت أو حذف أي قارئ مباشرة",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { contentManager.resetQaris() },
                        modifier = Modifier.testTag("creator_reset_qaris_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RestartAlt,
                            contentDescription = "استعادة القراء الافتراضيين",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    placeholder = { Text("ابحث عن قارئ بالاسم أو الرواية...", fontSize = 12.sp) },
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
                        .testTag("creator_qaris_search")
                )

                Button(
                    onClick = {
                        nameArInput = ""
                        nameEnInput = ""
                        serverUrlInput = ""
                        riwayahIdInput = "all"
                        showAddDialog = true
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("creator_add_qari_button")
                ) {
                    Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("إضافة قارئ جديد (القرآن والتلاوة الذكية)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        items(filteredQaris, key = { it.id }) { qari ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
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
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(GoldAccent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.RecordVoiceOver,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = qari.nameAr,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = EmeraldLight.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = riwayahDisplayLabel(qari.riwayahId),
                                    fontSize = 10.sp,
                                    color = EmeraldLight,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = qari.serverUrl,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (onPlayQariSample != null) {
                            IconButton(
                                onClick = { onPlayQariSample(qari) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("play_qari_${qari.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "تجربة صوت القارئ",
                                    tint = GoldAccent
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                qariToEdit = qari
                                nameArInput = qari.nameAr
                                nameEnInput = qari.nameEn
                                serverUrlInput = qari.serverUrl
                                riwayahIdInput = qari.riwayahId
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("edit_qari_${qari.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "تعديل القارئ",
                                tint = EmeraldLight
                            )
                        }

                        IconButton(
                            onClick = { qariToDelete = qari },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("delete_qari_${qari.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "حذف القارئ",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        QariFormDialog(
            title = "إضافة قارئ جديد",
            confirmLabel = "إضافة القارئ",
            nameAr = nameArInput,
            onNameArChange = { nameArInput = it },
            nameEn = nameEnInput,
            onNameEnChange = { nameEnInput = it },
            serverUrl = serverUrlInput,
            onServerUrlChange = { serverUrlInput = it },
            riwayahId = riwayahIdInput,
            onRiwayahIdChange = { riwayahIdInput = it },
            onDismiss = { showAddDialog = false },
            onConfirm = {
                if (nameArInput.isNotBlank()) {
                    contentManager.addCustomQari(
                        nameAr = nameArInput,
                        nameEn = nameEnInput,
                        serverUrl = serverUrlInput,
                        riwayahId = riwayahIdInput
                    )
                    showAddDialog = false
                }
            }
        )
    }

    if (qariToEdit != null) {
        val target = qariToEdit!!
        QariFormDialog(
            title = "تعديل بيانات القارئ",
            confirmLabel = "حفظ التعديلات",
            nameAr = nameArInput,
            onNameArChange = { nameArInput = it },
            nameEn = nameEnInput,
            onNameEnChange = { nameEnInput = it },
            serverUrl = serverUrlInput,
            onServerUrlChange = { serverUrlInput = it },
            riwayahId = riwayahIdInput,
            onRiwayahIdChange = { riwayahIdInput = it },
            onDismiss = { qariToEdit = null },
            onConfirm = {
                if (nameArInput.isNotBlank()) {
                    contentManager.updateQari(
                        id = target.id,
                        nameAr = nameArInput,
                        nameEn = nameEnInput,
                        serverUrl = serverUrlInput,
                        riwayahId = riwayahIdInput
                    )
                    qariToEdit = null
                }
            }
        )
    }

    if (qariToDelete != null) {
        val target = qariToDelete!!
        AlertDialog(
            onDismissRequest = { qariToDelete = null },
            title = { Text("تأكيد حذف القارئ", fontWeight = FontWeight.Bold) },
            text = { Text("هل تريد حذف القارئ \"${target.nameAr}\" من قوائم تلاوة القرآن والتلاوة الذكية؟") },
            confirmButton = {
                Button(
                    onClick = {
                        contentManager.deleteQari(target.id)
                        qariToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("حذف الآن")
                }
            },
            dismissButton = {
                TextButton(onClick = { qariToDelete = null }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
private fun QariFormDialog(
    title: String,
    confirmLabel: String,
    nameAr: String,
    onNameArChange: (String) -> Unit,
    nameEn: String,
    onNameEnChange: (String) -> Unit,
    serverUrl: String,
    onServerUrlChange: (String) -> Unit,
    riwayahId: String,
    onRiwayahIdChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold, color = GoldAccent) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = nameAr,
                    onValueChange = onNameArChange,
                    label = { Text("اسم القارئ بالعربية *") },
                    placeholder = { Text("مثال: عبد العزيز سحيم") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nameEn,
                    onValueChange = onNameEnChange,
                    label = { Text("الاسم بالإنجليزية (اختياري)") },
                    placeholder = { Text("Abdulaziz Suhaim") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = serverUrl,
                    onValueChange = onServerUrlChange,
                    label = { Text("رابط خادم السور أو ملف MP3") },
                    placeholder = { Text("https://server16.mp3quran.net/...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("الرواية / الظهور:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(creatorRiwayahOptions) { (id, label) ->
                        val isSel = riwayahId.equals(id, ignoreCase = true)
                        FilterChip(
                            selected = isSel,
                            onClick = { onRiwayahIdChange(id) },
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = nameAr.isNotBlank()
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
