package com.example.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.local.AppPreferences
import com.example.ui.components.ConfigurableWidgetKind
import com.example.ui.components.WidgetStyleEditorContent
import com.example.ui.theme.MyApplicationTheme

class WidgetConfigureActivity : ComponentActivity() {

    private var appWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Default to canceled so backing out aborts adding the widget cleanly
        setResult(RESULT_CANCELED)

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val appWidgetManager = AppWidgetManager.getInstance(this)
        val providerClassName = appWidgetManager.getAppWidgetInfo(appWidgetId)?.provider?.className
        val (kind, prayerSlot) = resolveWidgetKind(providerClassName)

        val prefs = AppPreferences(applicationContext)
        val darkTheme = prefs.isDarkMode.value
        val palette = prefs.activeColorPalette.value

        val initialAppearance = when (kind) {
            ConfigurableWidgetKind.AYAH -> WidgetStyleStore.readAyah(applicationContext, appWidgetId)
            ConfigurableWidgetKind.PLAYER -> WidgetStyleStore.readPlayer(applicationContext, appWidgetId)
            ConfigurableWidgetKind.QUOTE_HADITH -> WidgetStyleStore.readQuote(applicationContext, appWidgetId)
            ConfigurableWidgetKind.PRAYER -> WidgetAppearanceConfig.defaultAyah()
        }
        val initialSurah = QuranWidgetStateStore.read(applicationContext).surahNumber
        val initialPrayerConfig = prefs.getWidgetConfigForSlot(prayerSlot)

        val titleAr = when (kind) {
            ConfigurableWidgetKind.AYAH -> "تخصيص ويدجت آية قرآنية"
            ConfigurableWidgetKind.PLAYER -> "تخصيص ويدجت مشغل القرآن"
            ConfigurableWidgetKind.QUOTE_HADITH -> "تخصيص ويدجت حديث أو مقولة"
            ConfigurableWidgetKind.PRAYER -> "تخصيص ويدجت مواقيت الصلاة ($prayerSlot)"
        }

        setContent {
            MyApplicationTheme(darkTheme = darkTheme, palette = palette) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    var appearance by remember { mutableStateOf(initialAppearance) }
                    var surahNum by remember { mutableIntStateOf(initialSurah) }
                    var prayerCfg by remember { mutableStateOf(initialPrayerConfig) }

                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = titleAr,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                navigationIcon = {
                                    IconButton(
                                        onClick = { cancelAndFinish() },
                                        modifier = Modifier.testTag("widget_configure_close")
                                    ) {
                                        Icon(Icons.Filled.Close, contentDescription = "إلغاء")
                                    }
                                }
                            )
                        }
                    ) { innerPadding ->
                        WidgetStyleEditorContent(
                            kind = kind,
                            appearanceConfig = appearance,
                            onAppearanceChange = { appearance = it },
                            playerSurahNumber = surahNum,
                            onPlayerSurahChange = { surahNum = it },
                            prayerConfig = prayerCfg,
                            onPrayerConfigChange = { prayerCfg = it },
                            saveLabel = "حفظ وإضافة الويدجت",
                            onSave = {
                                when (kind) {
                                    ConfigurableWidgetKind.AYAH -> {
                                        WidgetStyleStore.saveAyah(applicationContext, appWidgetId, appearance)
                                        QuranAyahWidgetProvider.updateWidget(applicationContext, appWidgetManager, appWidgetId)
                                    }
                                    ConfigurableWidgetKind.PLAYER -> {
                                        WidgetStyleStore.savePlayer(applicationContext, appWidgetId, appearance)
                                        QuranWidgetStateStore.setSurah(applicationContext, surahNum)
                                        QuranWidgetStateStore.setCustomQariId(applicationContext, appearance.customQariId)
                                        QuranPlayerWidgetProvider.updateWidget(applicationContext, appWidgetManager, appWidgetId)
                                    }
                                    ConfigurableWidgetKind.QUOTE_HADITH -> {
                                        WidgetStyleStore.saveQuote(applicationContext, appWidgetId, appearance)
                                        QuoteHadithWidgetProvider.updateWidget(applicationContext, appWidgetManager, appWidgetId)
                                    }
                                    ConfigurableWidgetKind.PRAYER -> {
                                        prefs.saveWidgetConfigForSlot(prayerSlot, prayerCfg)
                                        PrayerAppWidgetProvider.updateAppWidgetForSlot(
                                            applicationContext,
                                            appWidgetManager,
                                            appWidgetId,
                                            prayerSlot
                                        )
                                    }
                                }
                                val resultValue = Intent().putExtra(
                                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                                    appWidgetId
                                )
                                setResult(RESULT_OK, resultValue)
                                finish()
                            },
                            onCancel = { cancelAndFinish() },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .widthIn(max = 600.dp)
                        )
                    }
                }
            }
        }
    }

    private fun cancelAndFinish() {
        setResult(RESULT_CANCELED)
        finish()
    }

    companion object {
        fun resolveWidgetKind(providerClassName: String?): Pair<ConfigurableWidgetKind, Int> {
            return when (providerClassName) {
                QuranAyahWidgetProvider::class.java.name -> ConfigurableWidgetKind.AYAH to 1
                QuranPlayerWidgetProvider::class.java.name -> ConfigurableWidgetKind.PLAYER to 1
                QuoteHadithWidgetProvider::class.java.name -> ConfigurableWidgetKind.QUOTE_HADITH to 1
                PrayerWidget2Provider::class.java.name -> ConfigurableWidgetKind.PRAYER to 2
                PrayerWidget3Provider::class.java.name -> ConfigurableWidgetKind.PRAYER to 3
                PrayerWidget4Provider::class.java.name -> ConfigurableWidgetKind.PRAYER to 4
                PrayerWidget5Provider::class.java.name -> ConfigurableWidgetKind.PRAYER to 5
                PrayerWidget1Provider::class.java.name,
                PrayerAppWidgetProvider::class.java.name -> ConfigurableWidgetKind.PRAYER to 1
                else -> ConfigurableWidgetKind.PRAYER to 1
            }
        }
    }
}
