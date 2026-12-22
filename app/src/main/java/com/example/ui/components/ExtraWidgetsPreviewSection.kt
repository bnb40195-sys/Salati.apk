package com.example.ui.components

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddToHomeScreen
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.drawable.toBitmap
import com.example.R
import com.example.widget.CreatorCustomWidget
import com.example.widget.CreatorCustomWidgetStore
import com.example.widget.QuranAyahWidgetCatalog
import com.example.widget.QuranAyahWidgetProvider
import com.example.widget.QuranPlayerWidgetProvider
import com.example.widget.QuranWidgetStateStore
import com.example.widget.QuoteHadithWidgetCatalog
import com.example.widget.QuoteHadithWidgetProvider
import com.example.widget.WidgetAppearanceConfig
import com.example.widget.WidgetStyleStore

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
    val appIconBitmap = remember(context) {
        runCatching {
            context.packageManager.getApplicationIcon(context.applicationInfo)
                .toBitmap(width = 120, height = 120)
                .asImageBitmap()
        }.getOrNull()
    }

    var ayahConfig by remember { mutableStateOf(WidgetStyleStore.readAyah(context)) }
    var ayahIndex by remember { mutableIntStateOf(QuranAyahWidgetProvider.getSavedIndex(context)) }
    val currentAyah = remember(ayahIndex) { QuranAyahWidgetCatalog.getAt(ayahIndex) }

    var playerConfig by remember { mutableStateOf(WidgetStyleStore.readPlayer(context)) }
    var playerState by remember { mutableStateOf(QuranWidgetStateStore.read(context)) }

    var quoteConfig by remember { mutableStateOf(WidgetStyleStore.readQuote(context)) }
    var quoteIndex by remember(quoteConfig.quoteMode) {
        mutableIntStateOf(QuoteHadithWidgetProvider.getSavedIndex(context, mode = quoteConfig.quoteMode))
    }
    val currentQuote = remember(quoteConfig.quoteMode, quoteIndex) {
        QuoteHadithWidgetCatalog.getAt(quoteConfig.quoteMode, quoteIndex)
    }

    var editingKind by remember { mutableStateOf<ConfigurableWidgetKind?>(null) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("extra_widgets_preview_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "ويدجت آية قرآنية، مشغل القرآن، وحديث أو مقولة:",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        // 1. Ayah Widget
        AyahWidgetPreviewCard(
            entry = currentAyah,
            config = ayahConfig,
            onRefresh = {
                ayahIndex = QuranAyahWidgetProvider.advanceAyahIndex(context)
                QuranAyahWidgetProvider.updateAllWidgets(context)
            }
        )
        val ayahLabel = stringResource(R.string.widget_ayah_label)
        WidgetActionButtonsRow(
            editTag = "edit_ayah_widget_button",
            pinTag = "pin_ayah_widget_button",
            pinLabel = "إضافة $ayahLabel",
            onEdit = { editingKind = ConfigurableWidgetKind.AYAH },
            onPin = {
                QuranAyahWidgetProvider.updateAllWidgets(context)
                requestPinWidgetCompat(
                    context = context,
                    providerClass = QuranAyahWidgetProvider::class.java,
                    widgetLabelAr = ayahLabel,
                    callbackAction = QuranAyahWidgetProvider.ACTION_UPDATE_AYAH_WIDGET,
                    requestCode = 3101,
                    onManualInstructions = onManualPinInstructions
                )
            }
        )

        Spacer(modifier = Modifier.height(2.dp))

        // 2. Quran Player Widget
        PlayerWidgetPreviewCard(
            playerState = playerState,
            config = playerConfig,
            appIconBitmap = appIconBitmap,
            onToggleFav = {
                QuranWidgetStateStore.toggleFavorite(context, playerState.surahNumber)
                playerState = QuranWidgetStateStore.read(context)
                QuranPlayerWidgetProvider.updateAllWidgets(context)
            },
            onPrev = {
                val prev = if (playerState.surahNumber <= 1) 114 else playerState.surahNumber - 1
                QuranWidgetStateStore.setSurah(context, prev)
                playerState = QuranWidgetStateStore.read(context)
                QuranPlayerWidgetProvider.updateAllWidgets(context)
            },
            onPlayPause = {
                context.sendBroadcast(
                    Intent(context, QuranPlayerWidgetProvider::class.java).apply {
                        action = QuranPlayerWidgetProvider.ACTION_PLAY_PAUSE
                    }
                )
                playerState = QuranWidgetStateStore.read(context)
            },
            onNext = {
                val next = if (playerState.surahNumber >= 114) 1 else playerState.surahNumber + 1
                QuranWidgetStateStore.setSurah(context, next)
                playerState = QuranWidgetStateStore.read(context)
                QuranPlayerWidgetProvider.updateAllWidgets(context)
            },
            onToggleRepeat = {
                QuranWidgetStateStore.toggleLooping(context)
                playerState = QuranWidgetStateStore.read(context)
                QuranPlayerWidgetProvider.updateAllWidgets(context)
            }
        )
        val playerLabel = stringResource(R.string.widget_player_label)
        WidgetActionButtonsRow(
            editTag = "edit_player_widget_button",
            pinTag = "pin_player_widget_button",
            pinLabel = "إضافة $playerLabel",
            onEdit = { editingKind = ConfigurableWidgetKind.PLAYER },
            onPin = {
                QuranPlayerWidgetProvider.updateAllWidgets(context)
                requestPinWidgetCompat(
                    context = context,
                    providerClass = QuranPlayerWidgetProvider::class.java,
                    widgetLabelAr = playerLabel,
                    callbackAction = QuranPlayerWidgetProvider.ACTION_UPDATE_PLAYER_WIDGET,
                    requestCode = 3102,
                    onManualInstructions = onManualPinInstructions
                )
            }
        )

        Spacer(modifier = Modifier.height(2.dp))

        // 3. Quote / Hadith Widget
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
                    selected = quoteConfig.quoteMode == mode,
                    onClick = {
                        val updated = quoteConfig.copy(quoteMode = mode)
                        quoteConfig = updated
                        WidgetStyleStore.saveQuote(context, WidgetStyleStore.DEFAULT_WIDGET_ID, updated)
                        quoteIndex = QuoteHadithWidgetProvider.getSavedIndex(context, mode = mode)
                        QuoteHadithWidgetProvider.updateAllWidgets(context)
                    },
                    label = { Text(WidgetStyleStore.quoteModeLabelAr(mode), fontSize = 12.sp) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("preview_quote_mode_$mode")
                )
            }
        }
        QuoteHadithWidgetPreviewCard(
            item = currentQuote,
            config = quoteConfig,
            onRefresh = {
                quoteIndex = QuoteHadithWidgetProvider.advanceQuoteIndex(context, mode = quoteConfig.quoteMode)
                QuoteHadithWidgetProvider.updateAllWidgets(context)
            }
        )
        val quoteLabel = stringResource(R.string.widget_quote_label)
        WidgetActionButtonsRow(
            editTag = "edit_quote_widget_button",
            pinTag = "pin_quote_widget_button",
            pinLabel = "إضافة $quoteLabel",
            onEdit = { editingKind = ConfigurableWidgetKind.QUOTE_HADITH },
            onPin = {
                QuoteHadithWidgetProvider.updateAllWidgets(context)
                requestPinWidgetCompat(
                    context = context,
                    providerClass = QuoteHadithWidgetProvider::class.java,
                    widgetLabelAr = quoteLabel,
                    callbackAction = QuoteHadithWidgetProvider.ACTION_UPDATE_QUOTE_WIDGET,
                    requestCode = 3103,
                    onManualInstructions = onManualPinInstructions
                )
            }
        )

        val creatorWidgets = remember(context) {
            CreatorCustomWidgetStore.readAll(context).filter { it.isEnabled }
        }
        if (creatorWidgets.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "ويدجات مضافة من صانع التطبيق (${creatorWidgets.size}):",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            creatorWidgets.forEach { cw ->
                Surface(
                    shape = RoundedCornerShape(cw.cornerDp.coerceIn(0, 28).dp),
                    color = Color(cw.bgColorHex).withWidgetAlpha(cw.bgAlphaPercent),
                    border = BorderStroke(1.dp, Color(cw.accentColorHex).copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("studio_creator_widget_${cw.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = cw.titleAr,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(cw.accentColorHex)
                        )
                        Text(
                            text = cw.customText.ifBlank {
                                when (cw.kind) {
                                    CreatorCustomWidget.KIND_AYAH -> QuranAyahWidgetCatalog.getAt(0).textAr
                                    CreatorCustomWidget.KIND_PLAYER -> QuranWidgetStateStore.surahTitleFor(36)
                                    CreatorCustomWidget.KIND_PRAYER -> "الصلاة القادمة: العصر • سبحان الله العظيم"
                                    else -> QuoteHadithWidgetCatalog.getAt(cw.quoteMode, 0).textAr
                                }
                            },
                            fontSize = (14f * cw.fontScale).coerceIn(11f, 20f).sp,
                            color = Color(cw.textColorHex),
                            textAlign = TextAlign.Center,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (cw.customReference.isNotBlank()) {
                            Text(
                                text = cw.customReference,
                                fontSize = 11.sp,
                                color = Color(cw.secondaryTextColorHex)
                            )
                        }
                    }
                }
                FilledTonalButton(
                    onClick = {
                        val target = CreatorCustomWidgetStore.applyToRealWidget(context, cw)
                        requestPinWidgetCompat(
                            context = context,
                            providerClass = target.providerClass,
                            widgetLabelAr = target.labelAr,
                            callbackAction = target.callbackAction,
                            requestCode = target.requestCode,
                            onManualInstructions = onManualPinInstructions
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("studio_pin_creator_widget_${cw.id}")
                ) {
                    Icon(Icons.Filled.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("إضافة «${cw.titleAr}» للشاشة الرئيسية", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }

    val activeKind = editingKind
    if (activeKind != null) {
        var draftAppearance by remember(activeKind) {
            mutableStateOf(
                when (activeKind) {
                    ConfigurableWidgetKind.AYAH -> ayahConfig
                    ConfigurableWidgetKind.PLAYER -> playerConfig
                    ConfigurableWidgetKind.QUOTE_HADITH -> quoteConfig
                    ConfigurableWidgetKind.PRAYER -> WidgetAppearanceConfig.defaultAyah()
                }
            )
        }
        var draftSurah by remember(activeKind) {
            mutableIntStateOf(playerState.surahNumber)
        }
        val dialogTitle = when (activeKind) {
            ConfigurableWidgetKind.AYAH -> "تخصيص ويدجت آية قرآنية"
            ConfigurableWidgetKind.PLAYER -> "تخصيص ويدجت مشغل القرآن"
            ConfigurableWidgetKind.QUOTE_HADITH -> "تخصيص ويدجت حديث أو مقولة"
            ConfigurableWidgetKind.PRAYER -> "تخصيص ويدجت مواقيت الصلاة"
        }
        Dialog(
            onDismissRequest = { editingKind = null },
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
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = dialogTitle,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    WidgetStyleEditorContent(
                        kind = activeKind,
                        appearanceConfig = draftAppearance,
                        onAppearanceChange = { draftAppearance = it },
                        playerSurahNumber = draftSurah,
                        onPlayerSurahChange = { draftSurah = it },
                        saveLabel = "حفظ وتطبيق",
                        onSave = {
                            when (activeKind) {
                                ConfigurableWidgetKind.AYAH -> {
                                    ayahConfig = draftAppearance
                                    WidgetStyleStore.saveAyah(context, WidgetStyleStore.DEFAULT_WIDGET_ID, draftAppearance)
                                    QuranAyahWidgetProvider.updateAllWidgets(context)
                                }
                                ConfigurableWidgetKind.PLAYER -> {
                                    playerConfig = draftAppearance
                                    WidgetStyleStore.savePlayer(context, WidgetStyleStore.DEFAULT_WIDGET_ID, draftAppearance)
                                    QuranWidgetStateStore.setSurah(context, draftSurah)
                                    QuranWidgetStateStore.setCustomQariId(context, draftAppearance.customQariId)
                                    playerState = QuranWidgetStateStore.read(context)
                                    QuranPlayerWidgetProvider.updateAllWidgets(context)
                                }
                                ConfigurableWidgetKind.QUOTE_HADITH -> {
                                    quoteConfig = draftAppearance
                                    WidgetStyleStore.saveQuote(context, WidgetStyleStore.DEFAULT_WIDGET_ID, draftAppearance)
                                    quoteIndex = QuoteHadithWidgetProvider.getSavedIndex(context, mode = draftAppearance.quoteMode)
                                    QuoteHadithWidgetProvider.updateAllWidgets(context)
                                }
                                ConfigurableWidgetKind.PRAYER -> Unit
                            }
                            Toast.makeText(context, "تم حفظ تصميم الويدجت وتحديثه", Toast.LENGTH_SHORT).show()
                            editingKind = null
                        },
                        onCancel = { editingKind = null }
                    )
                }
            }
        }
    }
}

@Composable
private fun WidgetActionButtonsRow(
    editTag: String,
    pinTag: String,
    pinLabel: String,
    onEdit: () -> Unit,
    onPin: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(
            onClick = onEdit,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .weight(0.95f)
                .heightIn(min = 48.dp)
                .testTag(editTag)
        ) {
            Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("تعديل التصميم", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        FilledTonalButton(
            onClick = onPin,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .weight(1.25f)
                .heightIn(min = 48.dp)
                .testTag(pinTag)
        ) {
            Icon(Icons.Filled.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(pinLabel, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
        }
    }
}
