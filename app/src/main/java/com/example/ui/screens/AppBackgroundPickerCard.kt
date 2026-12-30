package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.copyMediaUriToInternalStorage
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent
import kotlinx.coroutines.launch
import java.io.File

data class AppBackgroundOption(
    val id: String,
    val titleAr: String,
    @DrawableRes val drawableRes: Int? = null
)

object AppBackgroundCatalog {
    const val CUSTOM_PHONE_ID = "custom_phone"

    val options: List<AppBackgroundOption> = listOf(
        AppBackgroundOption("emerald", "الافتراضي", null),
        AppBackgroundOption("emerald_lantern", "فانوس الفجر", R.drawable.img_bg_emerald_lantern),
        AppBackgroundOption("twilight_mosque", "مسجد الغسق", R.drawable.img_bg_twilight_mosque),
        AppBackgroundOption("kaaba_night", "الكعبة ليلاً", R.drawable.img_kaaba_banner),
        AppBackgroundOption("starry_desert", "سماء النجوم", R.drawable.img_bg_starry_desert),
        AppBackgroundOption("sunset_lavender", "غروب هادئ", R.drawable.img_bg_sunset_lavender),
        AppBackgroundOption("aqsa", "المسجد الأقصى", R.drawable.img_aqsa_banner),
        AppBackgroundOption("nabawi", "المسجد النبوي", R.drawable.img_nabawi_banner),
        AppBackgroundOption("mosque", "المسجد الكبير", R.drawable.mosque_banner)
    )

    @DrawableRes
    fun resolveDrawable(themeId: String): Int? {
        return options.firstOrNull { it.id == themeId }?.drawableRes
    }

    fun resolveTitle(themeId: String): String {
        if (themeId == CUSTOM_PHONE_ID) return "صورة من الهاتف"
        return options.firstOrNull { it.id == themeId }?.titleAr ?: "الافتراضي"
    }
}

@Composable
fun AppBackgroundPickerCard(
    currentBgTheme: String,
    onSelectBgTheme: (String) -> Unit,
    customBgPath: String = "",
    onSetCustomBgPath: (String) -> Unit = {},
    onClearCustomBgPath: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isCopying by remember { mutableStateOf(false) }
    val hasCustomFile = remember(customBgPath) {
        customBgPath.isNotBlank() && File(customBgPath).let { it.exists() && it.length() > 0L }
    }

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isCopying = true
            scope.launch {
                val saved = copyMediaUriToInternalStorage(context, uri, prefix = "app_bg", forceImageOnly = true)
                isCopying = false
                if (saved != null) {
                    onSetCustomBgPath(saved.path)
                    Toast.makeText(context, "تم تعيين خلفية التطبيق من الهاتف", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "تعذر قراءة الصورة المختارة", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_app_background_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, EmeraldLight.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Wallpaper, contentDescription = null, tint = GoldAccent)
                    Column {
                        Text(
                            text = "خلفية التطبيق",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "الخلفية النشطة: ${AppBackgroundCatalog.resolveTitle(currentBgTheme)}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                if (hasCustomFile) {
                    IconButton(
                        onClick = { onClearCustomBgPath() },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("app_bg_clear_custom_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "إزالة خلفية الهاتف",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // First tile: pick custom wallpaper from phone
                item(key = "custom_phone_picker") {
                    val isCustomSelected = currentBgTheme == AppBackgroundCatalog.CUSTOM_PHONE_ID && hasCustomFile
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .width(74.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                if (hasCustomFile && !isCustomSelected) {
                                    onSelectBgTheme(AppBackgroundCatalog.CUSTOM_PHONE_ID)
                                } else {
                                    pickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            }
                            .testTag("app_bg_option_custom_phone")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 74.dp, height = 86.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (hasCustomFile) {
                                AsyncImage(
                                    model = File(customBgPath),
                                    contentDescription = "خلفية من الهاتف",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else if (isCopying) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = GoldAccent)
                            } else {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AddPhotoAlternate,
                                        contentDescription = "إضافة خلفية من الهاتف",
                                        tint = GoldAccent,
                                        modifier = Modifier.size(26.dp)
                                    )
                                    Text("إضافة", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                                }
                            }
                            Surface(
                                color = Color.Transparent,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    width = if (isCustomSelected) 2.5.dp else 1.dp,
                                    color = if (isCustomSelected) GoldAccent else GoldAccent.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier.fillMaxSize()
                            ) {}
                            if (isCustomSelected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(5.dp)
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(GoldAccent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Check, contentDescription = "محدد", tint = Color.Black, modifier = Modifier.size(13.dp))
                                }
                            }
                        }
                        Text(
                            text = "من الهاتف",
                            fontSize = 10.5.sp,
                            fontWeight = if (isCustomSelected) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (isCustomSelected) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                items(AppBackgroundCatalog.options, key = { it.id }) { option ->
                    val isSelected = currentBgTheme == option.id ||
                        (option.id == "emerald" && currentBgTheme != AppBackgroundCatalog.CUSTOM_PHONE_ID &&
                            AppBackgroundCatalog.resolveDrawable(currentBgTheme) == null)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .width(74.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectBgTheme(option.id) }
                            .testTag("app_bg_option_${option.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 74.dp, height = 86.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (option.drawableRes == null) {
                                        Brush.verticalGradient(
                                            listOf(
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                                                MaterialTheme.colorScheme.background
                                            )
                                        )
                                    } else {
                                        Brush.verticalGradient(listOf(Color.Black, Color.Black))
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (option.drawableRes != null) {
                                Image(
                                    painter = painterResource(id = option.drawableRes),
                                    contentDescription = option.titleAr,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    text = "ثيم",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Surface(
                                color = Color.Transparent,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) GoldAccent else Color.White.copy(alpha = 0.22f)
                                ),
                                modifier = Modifier.fillMaxSize()
                            ) {}

                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(5.dp)
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(GoldAccent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "محدد",
                                        tint = Color.Black,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = option.titleAr,
                            fontSize = 10.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    pickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                enabled = !isCopying,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("app_bg_pick_from_phone_btn")
            ) {
                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (hasCustomFile) "تغيير صورة خلفية التطبيق من الهاتف" else "إضافة خلفية للتطبيق من الهاتف",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
