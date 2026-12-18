package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppPreferences
import com.example.data.services.DigitFormatter
import kotlin.random.Random

data class WidgetAyahEntry(
    val textAr: String,
    val referenceAr: String,
    val surahNumber: Int
)

object QuranAyahWidgetCatalog {
    val entries: List<WidgetAyahEntry> = listOf(
        WidgetAyahEntry("يَا أَيُّهَا النَّاسُ أَنتُمُ الْفُقَرَاءُ إِلَى اللَّهِ ۖ وَاللَّهُ هُوَ الْغَنِيُّ الْحَمِيدُ", "سورة فاطر، الآية 15", 35),
        WidgetAyahEntry("الَّذِينَ آمَنُوا وَتَطْمَئِنُّ قُلُوبُهُم بِذِكْرِ اللَّهِ ۗ أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ", "سورة الرعد، الآية 28", 13),
        WidgetAyahEntry("فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا", "سورة الشرح، الآية 5-6", 94),
        WidgetAyahEntry("وَإِذَا سَأَلَكَ عِبَادِي عَنِّي فَإِنِّي قَرِيبٌ ۖ أُجِيبُ دَعْوَةَ الدَّاعِ إِذَا دَعَانِ", "سورة البقرة، الآية 186", 2),
        WidgetAyahEntry("وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ", "سورة الطلاق، الآية 3", 65),
        WidgetAyahEntry("قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَىٰ أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ", "سورة الزمر، الآية 53", 39),
        WidgetAyahEntry("فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ", "سورة البقرة، الآية 152", 2),
        WidgetAyahEntry("يَا أَيُّهَا الَّذِينَ آمَنُوا اسْتَعِينُوا بِالصَّبْرِ وَالصَّلَاةِ ۚ إِنَّ اللَّهَ مَعَ الصَّابِرِينَ", "سورة البقرة، الآية 153", 2),
        WidgetAyahEntry("وَمَن يَتَّقِ اللَّهَ يَجْعَل لَّهُ مَخْرَجًا ۝ وَيَرْزُقْهُ مِنْ حَيْثُ لَا يَحْتَسِبُ", "سورة الطلاق، الآية 2-3", 65),
        WidgetAyahEntry("وَعَسَىٰ أَن تَكْرَهُوا شَيْئًا وَهُوَ خَيْرٌ لَّكُمْ ۖ وَعَسَىٰ أَن تُحِبُّوا شَيْئًا وَهُوَ شَرٌّ لَّكُمْ", "سورة البقرة، الآية 216", 2),
        WidgetAyahEntry("لَئِن شَكَرْتُمْ لَأَزِيدَنَّكُمْ", "سورة إبراهيم، الآية 7", 14),
        WidgetAyahEntry("لَا تَحْزَنْ إِنَّ اللَّهَ مَعَنَا", "سورة التوبة، الآية 40", 9),
        WidgetAyahEntry("لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا", "سورة البقرة، الآية 286", 2),
        WidgetAyahEntry("لَّا إِلَٰهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ", "سورة الأنبياء، الآية 87", 21),
        WidgetAyahEntry("وَلَا تَهِنُوا وَلَا تَحْزَنُوا وَأَنتُمُ الْأَعْلَوْنَ إِن كُنتُم مُّؤْمِنِينَ", "سورة آل عمران، الآية 139", 3),
        WidgetAyahEntry("فَإِذَا عَزَمْتَ فَتَوَكَّلْ عَلَى اللَّهِ ۚ إِنَّ اللَّهَ يُحِبُّ الْمُتَوَكِّلِينَ", "سورة آل عمران، الآية 159", 3),
        WidgetAyahEntry("حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ", "سورة آل عمران، الآية 173", 3),
        WidgetAyahEntry("وَإِن يَمْسَسْكَ اللَّهُ بِضُرٍّ فَلَا كَاشِفَ لَهُ إِلَّا هُوَ", "سورة الأنعام، الآية 17", 6),
        WidgetAyahEntry("وَرَحْمَتِي وَسِعَتْ كُلَّ شَيْءٍ", "سورة الأعراف، الآية 156", 7),
        WidgetAyahEntry("قُل لَّن يُصِيبَنَا إِلَّا مَا كَتَبَ اللَّهُ لَنَا هُوَ مَوْلَانَا", "سورة التوبة، الآية 51", 9),
        WidgetAyahEntry("فَاللَّهُ خَيْرٌ حَافِظًا ۖ وَهُوَ أَرْحَمُ الرَّاحِمِينَ", "سورة يوسف، الآية 64", 12),
        WidgetAyahEntry("إِنَّمَا أَشْكُو بَثِّي وَحُزْنِي إِلَى اللَّهِ", "سورة يوسف، الآية 86", 12),
        WidgetAyahEntry("وَلَا تَيْأَسُوا مِن رَّوْحِ اللَّهِ", "سورة يوسف، الآية 87", 12),
        WidgetAyahEntry("رَبِّ اجْعَلْنِي مُقِيمَ الصَّلَاةِ وَمِن ذُرِّيَّتِي ۚ رَبَّنَا وَتَقَبَّلْ دُعَاءِ", "سورة إبراهيم، الآية 40", 14),
        WidgetAyahEntry("وَقَضَىٰ رَبُّكَ أَلَّا تَعْبُدُوا إِلَّا إِيَّاهُ وَبِالْوَالِدَيْنِ إِحْسَانًا", "سورة الإسراء، الآية 23", 17),
        WidgetAyahEntry("وَنُنَزِّلُ مِنَ الْقُرْآنِ مَا هُوَ شِفَاءٌ وَرَحْمَةٌ لِّلْمُؤْمِنِينَ", "سورة الإسراء، الآية 82", 17),
        WidgetAyahEntry("قَالَ رَبِّ اشْرَحْ لِي صَدْرِي ۝ وَيَسِّرْ لِي أَمْرِي", "سورة طه، الآية 25-26", 20),
        WidgetAyahEntry("وَقُل رَّبِّ زِدْنِي عِلْمًا", "سورة طه، الآية 114", 20),
        WidgetAyahEntry("رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا", "سورة الفرقان، الآية 74", 25),
        WidgetAyahEntry("قَالَ كَلَّا ۖ إِنَّ مَعِيَ رَبِّي سَيَهْدِينِ", "سورة الشعراء، الآية 62", 26),
        WidgetAyahEntry("وَالَّذِينَ جَاهَدُوا فِينَا لَنَهْدِيَنَّهُمْ سُبُلَنَا ۚ وَإِنَّ اللَّهَ لَمَعَ الْمُحْسِنِينَ", "سورة العنكبوت، الآية 69", 29),
        WidgetAyahEntry("وَقَالَ رَبُّكُمُ ادْعُونِي أَسْتَجِبْ لَكُمْ", "سورة غافر، الآية 60", 40),
        WidgetAyahEntry("ادْفَعْ بِالَّتِي هِيَ أَحْسَنُ فَإِذَا الَّذِي بَيْنَكَ وَبَيْنَهُ عَدَاوَةٌ كَأَنَّهُ وَلِيٌّ حَمِيمٌ", "سورة فصلت، الآية 34", 41),
        WidgetAyahEntry("فَقُلْتُ اسْتَغْفِرُوا رَبَّكُمْ إِنَّهُ كَانَ غَفَّارًا ۝ يُرْسِلِ السَّمَاءَ عَلَيْكُم مِّدْرَارًا", "سورة نوح، الآية 10-11", 71),
        WidgetAyahEntry("وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ", "سورة الضحى، الآية 5", 93),
        WidgetAyahEntry("قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ", "سورة الإخلاص، الآية 1-2", 112)
    )

    fun getAt(index: Int): WidgetAyahEntry {
        val safe = ((index % entries.size) + entries.size) % entries.size
        return entries[safe]
    }
}

class QuranAyahWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        appWidgetIds.forEach { id ->
            editor.remove(keyForWidget(id))
            WidgetStyleStore.deleteAyah(context, id)
        }
        editor.apply()
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_REFRESH_AYAH -> {
                val widgetId = intent.getIntExtra(
                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID
                )
                val appWidgetManager = AppWidgetManager.getInstance(context)
                if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    advanceAyahIndex(context, widgetId)
                    updateWidget(context, appWidgetManager, widgetId)
                } else {
                    advanceAyahIndex(context, DEFAULT_WIDGET_KEY_ID)
                    val ids = appWidgetManager.getAppWidgetIds(ComponentName(context, QuranAyahWidgetProvider::class.java))
                    ids.forEach { id ->
                        advanceAyahIndex(context, id)
                        updateWidget(context, appWidgetManager, id)
                    }
                }
            }
            ACTION_UPDATE_AYAH_WIDGET -> updateAllWidgets(context)
        }
    }

    companion object {
        private const val TAG = "QuranAyahWidget"
        const val PREFS_NAME = "deeni_widget_ayah"
        const val ACTION_REFRESH_AYAH = "com.example.widget.ACTION_REFRESH_AYAH"
        const val ACTION_UPDATE_AYAH_WIDGET = "com.example.widget.ACTION_UPDATE_AYAH_WIDGET"
        private const val DEFAULT_WIDGET_KEY_ID = 0

        private fun keyForWidget(appWidgetId: Int): String = "ayah_idx_$appWidgetId"

        fun getSavedIndex(context: Context, appWidgetId: Int = DEFAULT_WIDGET_KEY_ID): Int {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val raw = prefs.getInt(keyForWidget(appWidgetId), 0)
            val size = QuranAyahWidgetCatalog.entries.size
            return ((raw % size) + size) % size
        }

        fun advanceAyahIndex(context: Context, appWidgetId: Int = DEFAULT_WIDGET_KEY_ID): Int {
            val size = QuranAyahWidgetCatalog.entries.size
            if (size <= 1) return 0
            val current = getSavedIndex(context, appWidgetId)
            val step = Random.nextInt(1, size)
            val next = (current + step) % size
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(keyForWidget(appWidgetId), next)
                .apply()
            return next
        }

        fun updateAllWidgets(context: Context) {
            runCatching {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val ids = appWidgetManager.getAppWidgetIds(ComponentName(context, QuranAyahWidgetProvider::class.java))
                ids.forEach { id -> updateWidget(context, appWidgetManager, id) }
            }.onFailure { e ->
                Log.w(TAG, "Failed updating Ayah widgets", e)
            }
        }

        fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val views = try {
                buildRemoteViews(context, appWidgetId)
            } catch (e: Exception) {
                Log.e(TAG, "Error building Ayah widget views", e)
                RemoteViews(context.packageName, R.layout.widget_quran_ayah)
            }
            runCatching { appWidgetManager.updateAppWidget(appWidgetId, views) }
        }

        fun buildRemoteViews(context: Context, appWidgetId: Int = DEFAULT_WIDGET_KEY_ID): RemoteViews {
            val config = WidgetStyleStore.readAyah(context, appWidgetId)
            val index = getSavedIndex(context, appWidgetId)
            val entry = QuranAyahWidgetCatalog.getAt(index)
            val digitType = runCatching { AppPreferences(context).digitType.value }.getOrDefault("western")

            val displayText = if (config.customText.isNotBlank()) config.customText.trim() else entry.textAr
            val displayRef = if (config.customReference.isNotBlank()) config.customReference.trim() else entry.referenceAr

            val baseTextSizeSp = when {
                displayText.length > 90 -> 16.5f
                displayText.length > 65 -> 18f
                displayText.length > 40 -> 19.5f
                else -> 21.5f
            }
            val textSizeSp = (baseTextSizeSp * config.fontScale).coerceIn(12f, 28f)
            val refSizeSp = (12.5f * config.fontScale).coerceIn(10f, 18f)

            val views = RemoteViews(context.packageName, R.layout.widget_quran_ayah)
            WidgetStyleStore.applyBackgroundTint(
                views = views,
                bgImageId = R.id.widget_ayah_bg_image,
                overlayImageId = R.id.widget_ayah_bg_overlay,
                config = config
            )

            views.setTextViewText(R.id.widget_ayah_text, DigitFormatter.format(displayText, digitType))
            views.setTextViewTextSize(R.id.widget_ayah_text, TypedValue.COMPLEX_UNIT_SP, textSizeSp)
            views.setTextColor(R.id.widget_ayah_text, WidgetStyleStore.toOpaqueColorInt(config.textColorHex))

            val showRef = config.showReference && displayRef.isNotBlank()
            views.setViewVisibility(R.id.widget_ayah_ref, if (showRef) View.VISIBLE else View.GONE)
            views.setTextViewText(R.id.widget_ayah_ref, DigitFormatter.format(displayRef, digitType))
            views.setTextViewTextSize(R.id.widget_ayah_ref, TypedValue.COMPLEX_UNIT_SP, refSizeSp)
            views.setTextColor(R.id.widget_ayah_ref, WidgetStyleStore.toOpaqueColorInt(config.secondaryTextColorHex))

            views.setViewVisibility(
                R.id.widget_ayah_refresh,
                if (config.showRefreshButton) View.VISIBLE else View.GONE
            )
            views.setInt(
                R.id.widget_ayah_refresh,
                "setColorFilter",
                WidgetStyleStore.toOpaqueColorInt(config.textColorHex)
            )

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(MainActivity.EXTRA_OPEN_TAB, "QURAN")
            }
            val openPending = PendingIntent.getActivity(
                context,
                4000 + appWidgetId,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_ayah_root, openPending)
            views.setOnClickPendingIntent(R.id.widget_ayah_content, openPending)

            val refreshIntent = Intent(context, QuranAyahWidgetProvider::class.java).apply {
                action = ACTION_REFRESH_AYAH
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
            val refreshPending = PendingIntent.getBroadcast(
                context,
                5000 + appWidgetId,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_ayah_refresh, refreshPending)
            return views
        }
    }
}
