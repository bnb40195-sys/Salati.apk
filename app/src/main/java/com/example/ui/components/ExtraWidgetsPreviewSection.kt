package com.example.ui.components

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.R
import com.example.widget.QuranAyahWidgetCatalog
import com.example.widget.QuranAyahWidgetProvider
import com.example.widget.QuranPlayerWidgetProvider
import com.example.widget.QuranWidgetStateStore

fun requestPinWidgetCompat(
    context: Context,
    providerClass: Class<*>,
    widgetLabelAr: String,
    callbackAction: String,
    requestCode: Int,
    onManualInstructions: (String) -> Unit
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val manager = context.getSystemService(AppWidgetManager::class.java)
        val provider = ComponentName(context, providerClass)
        if (manager != null && manager.isRequestPinAppWidgetSupported) {
            val callbackIntent = Intent(context, providerClass).apply {
                action = callbackAction
            }
            val callbackPending = PendingIntent.getBroadcast(
                context,
                requestCode,
                callbackIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val requested = runCatching {
                manager.requestPinAppWidget(provider, null, callbackPending)
            }.getOrDefault(false)
            if (requested) {
                Toast.makeText(
                    context,
                    "أكد إضافة ($widgetLabelAr) في نافذة الشاشة الرئيسية",
                    Toast.LENGTH_LONG
                ).show()
                return
            }
        }
    }
    onManualInstructions(widgetLabelAr)
}

@Composable
fun ExtraWidgetsPreviewSection(
    onManualPinInstructions: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val amiriFont = remember { FontFamily(Font(R.font.amiri)) }
    val appIconBitmap = remember(context) {
        runCatching {
            context.packageManager.getApplicationIcon(context.applicationInfo)
                .toBitmap(width = 120, height = 120)
                .asImageBitmap()
        }.getOrNull()
    }

    var ayahIndex by remember { mutableIntStateOf(QuranAyahWidgetProvider.getSavedIndex(context)) }
    val currentAyah = remember(ayahIndex) { QuranAyahWidgetCatalog.getAt(ayahIndex) }

    var playerState by remember { mutableStateOf(QuranWidgetStateStore.read(context)) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("extra_widgets_preview_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "ويدجت آية قرآنية ومشغل القرآن:",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        // 1. Dark Ayah Widget Preview (matches reference image 1)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ayah_widget_preview_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1C)),
            border = BorderStroke(1.dp, Color(0xFF2E2E2E)),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 148.dp)
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center)
                        .padding(bottom = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = currentAyah.textAr,
                        fontFamily = amiriFont,
                        fontSize = 19.sp,
                        lineHeight = 32.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = currentAyah.referenceAr,
                        fontSize = 12.5.sp,
                        color = Color(0xFFD1D5DB),
                        textAlign = TextAlign.Center
                    )
                }

                Box(modifier = Modifier.matchParentSize()) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            IconButton(
                                onClick = {
                                    ayahIndex = QuranAyahWidgetProvider.advanceAyahIndex(context)
                                    QuranAyahWidgetProvider.updateAllWidgets(context)
                                },
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .testTag("ayah_widget_preview_refresh")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Autorenew,
                                    contentDescription = stringResource(R.string.widget_ayah_refresh_cd),
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        val ayahLabel = stringResource(R.string.widget_ayah_label)
        FilledTonalButton(
            onClick = {
                QuranAyahWidgetProvider.updateAllWidgets(context)
                requestPinWidgetCompat(
                    context = context,
                    providerClass = QuranAyahWidgetProvider::class.java,
                    widgetLabelAr = ayahLabel,
                    callbackAction = QuranAyahWidgetProvider.ACTION_UPDATE_AYAH_WIDGET,
                    requestCode = 3101,
                    onManualInstructions = onManualPinInstructions
                )
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("pin_ayah_widget_button")
        ) {
            Icon(Icons.Filled.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("إضافة ($ayahLabel) إلى الشاشة الرئيسية", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
        }

        Spacer(modifier = Modifier.height(2.dp))

        // 2. Frosted Quran Player Widget Preview (matches reference image 2 with Deeni icon)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("player_widget_preview_card"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xDFCFD2D0)),
                border = BorderStroke(1.dp, Color(0x59FFFFFF)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 6.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = playerState.surahTitleAr,
                            style = TextStyle(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                shadow = Shadow(
                                    color = Color(0x40000000),
                                    offset = Offset(0f, 1f),
                                    blurRadius = 3f
                                )
                            ),
                            textAlign = TextAlign.Right,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 6.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    QuranWidgetStateStore.toggleFavorite(context, playerState.surahNumber)
                                    playerState = QuranWidgetStateStore.read(context)
                                    QuranPlayerWidgetProvider.updateAllWidgets(context)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("player_widget_preview_fav")
                            ) {
                                Icon(
                                    imageVector = if (playerState.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                    contentDescription = stringResource(R.string.widget_player_favorite_cd),
                                    tint = if (playerState.isFavorite) Color(0xFFFACC15) else Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    val prev = if (playerState.surahNumber <= 1) 114 else playerState.surahNumber - 1
                                    QuranWidgetStateStore.setSurah(context, prev)
                                    playerState = QuranWidgetStateStore.read(context)
                                    QuranPlayerWidgetProvider.updateAllWidgets(context)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("player_widget_preview_prev")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SkipPrevious,
                                    contentDescription = stringResource(R.string.widget_player_prev_cd),
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    context.sendBroadcast(
                                        Intent(context, QuranPlayerWidgetProvider::class.java).apply {
                                            action = QuranPlayerWidgetProvider.ACTION_PLAY_PAUSE
                                        }
                                    )
                                    playerState = QuranWidgetStateStore.read(context)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("player_widget_preview_play")
                            ) {
                                Icon(
                                    imageVector = if (playerState.isPlaying || playerState.isBuffering) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = stringResource(R.string.widget_player_play_cd),
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    val next = if (playerState.surahNumber >= 114) 1 else playerState.surahNumber + 1
                                    QuranWidgetStateStore.setSurah(context, next)
                                    playerState = QuranWidgetStateStore.read(context)
                                    QuranPlayerWidgetProvider.updateAllWidgets(context)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("player_widget_preview_next")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SkipNext,
                                    contentDescription = stringResource(R.string.widget_player_next_cd),
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    QuranWidgetStateStore.toggleLooping(context)
                                    playerState = QuranWidgetStateStore.read(context)
                                    QuranPlayerWidgetProvider.updateAllWidgets(context)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("player_widget_preview_repeat")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Repeat,
                                    contentDescription = stringResource(R.string.widget_player_repeat_cd),
                                    tint = if (playerState.isLooping) Color(0xFF0F766E) else Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xF7FFFFFF),
                        border = BorderStroke(1.dp, Color(0x26000000)),
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (appIconBitmap != null) {
                                Image(
                                    bitmap = appIconBitmap,
                                    contentDescription = stringResource(R.string.app_name),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.MenuBook,
                                    contentDescription = stringResource(R.string.app_name),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        val playerLabel = stringResource(R.string.widget_player_label)
        FilledTonalButton(
            onClick = {
                QuranPlayerWidgetProvider.updateAllWidgets(context)
                requestPinWidgetCompat(
                    context = context,
                    providerClass = QuranPlayerWidgetProvider::class.java,
                    widgetLabelAr = playerLabel,
                    callbackAction = QuranPlayerWidgetProvider.ACTION_UPDATE_PLAYER_WIDGET,
                    requestCode = 3102,
                    onManualInstructions = onManualPinInstructions
                )
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("pin_player_widget_button")
        ) {
            Icon(Icons.Filled.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("إضافة ($playerLabel) إلى الشاشة الرئيسية", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
        }
    }
}
