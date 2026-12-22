package com.example.widget

import android.content.Context
import com.example.R
import com.example.data.local.AppPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class CreatorCustomWidget(
    val id: String = "cw_${UUID.randomUUID().toString().take(8)}",
    val titleAr: String = "",
    val subtitleAr: String = "",
    val kind: String = KIND_QUOTE_HADITH,
    val quoteMode: String = WidgetAppearanceConfig.QUOTE_MODE_BOTH,
    val customText: String = "",
    val customReference: String = "",
    val presetId: String = "emerald_night",
    val bgColorHex: Long = 0xFF0E2924,
    val bgAlphaPercent: Int = 96,
    val cornerDp: Int = 20,
    val textColorHex: Long = 0xFFFFFFFF,
    val secondaryTextColorHex: Long = 0xFFA7F3D0,
    val accentColorHex: Long = 0xFF2DD4BF,
    val fontScale: Float = 1.0f,
    val isEnabled: Boolean = true
) {
    companion object {
        const val KIND_AYAH = "ayah"
        const val KIND_QUOTE_HADITH = "quote_hadith"
        const val KIND_PLAYER = "player"
        const val KIND_PRAYER = "prayer"

        fun kindLabelAr(kind: String): String = when (kind) {
            KIND_AYAH -> "آية قرآنية"
            KIND_PLAYER -> "مشغل القرآن"
            KIND_PRAYER -> "مواقيت الصلاة"
            else -> "حديث أو مقولة"
        }
    }

    fun toAppearanceConfig(): WidgetAppearanceConfig = WidgetAppearanceConfig(
        presetId = presetId,
        bgColorHex = bgColorHex,
        bgAlphaPercent = bgAlphaPercent.coerceIn(20, 100),
        cornerDp = cornerDp.coerceIn(0, 32),
        textColorHex = textColorHex,
        secondaryTextColorHex = secondaryTextColorHex,
        accentColorHex = accentColorHex,
        fontScale = fontScale.coerceIn(0.8f, 1.35f),
        quoteMode = quoteMode,
        customText = customText.trim(),
        customReference = customReference.trim()
    )
}

data class ResolvedPinTarget(
    val providerClass: Class<*>,
    val labelAr: String,
    val callbackAction: String,
    val requestCode: Int
)

object CreatorCustomWidgetStore {
    private const val PREFS_NAME = "deeni_creator_widgets"
    private const val KEY_CUSTOM_WIDGETS = "custom_widgets_json_v1"
    private const val KEY_TEMPLATE_ACTIVE_PREFIX = "template_active_"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun readAll(context: Context): List<CreatorCustomWidget> {
        val raw = prefs(context).getString(KEY_CUSTOM_WIDGETS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        CreatorCustomWidget(
                            id = o.optString("id").ifBlank { "cw_$i" },
                            titleAr = o.optString("titleAr", ""),
                            subtitleAr = o.optString("subtitleAr", ""),
                            kind = o.optString("kind", CreatorCustomWidget.KIND_QUOTE_HADITH),
                            quoteMode = o.optString("quoteMode", WidgetAppearanceConfig.QUOTE_MODE_BOTH),
                            customText = o.optString("customText", ""),
                            customReference = o.optString("customReference", ""),
                            presetId = o.optString("presetId", "emerald_night"),
                            bgColorHex = o.optLong("bgColorHex", 0xFF0E2924),
                            bgAlphaPercent = o.optInt("bgAlphaPercent", 96).coerceIn(20, 100),
                            cornerDp = o.optInt("cornerDp", 20).coerceIn(0, 32),
                            textColorHex = o.optLong("textColorHex", 0xFFFFFFFF),
                            secondaryTextColorHex = o.optLong("secondaryTextColorHex", 0xFFA7F3D0),
                            accentColorHex = o.optLong("accentColorHex", 0xFF2DD4BF),
                            fontScale = o.optDouble("fontScale", 1.0).toFloat().coerceIn(0.8f, 1.35f),
                            isEnabled = o.optBoolean("isEnabled", true)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun writeAll(context: Context, list: List<CreatorCustomWidget>) {
        val arr = JSONArray()
        list.forEach { w ->
            arr.put(
                JSONObject().apply {
                    put("id", w.id)
                    put("titleAr", w.titleAr)
                    put("subtitleAr", w.subtitleAr)
                    put("kind", w.kind)
                    put("quoteMode", w.quoteMode)
                    put("customText", w.customText)
                    put("customReference", w.customReference)
                    put("presetId", w.presetId)
                    put("bgColorHex", w.bgColorHex)
                    put("bgAlphaPercent", w.bgAlphaPercent.coerceIn(20, 100))
                    put("cornerDp", w.cornerDp.coerceIn(0, 32))
                    put("textColorHex", w.textColorHex)
                    put("secondaryTextColorHex", w.secondaryTextColorHex)
                    put("accentColorHex", w.accentColorHex)
                    put("fontScale", w.fontScale.coerceIn(0.8f, 1.35f).toDouble())
                    put("isEnabled", w.isEnabled)
                }
            )
        }
        prefs(context).edit().putString(KEY_CUSTOM_WIDGETS, arr.toString()).apply()
    }

    fun upsert(context: Context, widget: CreatorCustomWidget): List<CreatorCustomWidget> {
        val normalized = widget.copy(
            id = widget.id.ifBlank { "cw_${UUID.randomUUID().toString().take(8)}" },
            titleAr = widget.titleAr.trim().ifBlank { "ويدجت ${CreatorCustomWidget.kindLabelAr(widget.kind)}" },
            subtitleAr = widget.subtitleAr.trim(),
            customText = widget.customText.trim(),
            customReference = widget.customReference.trim()
        )
        val current = readAll(context).toMutableList()
        val idx = current.indexOfFirst { it.id == normalized.id }
        if (idx >= 0) current[idx] = normalized else current.add(0, normalized)
        writeAll(context, current)
        return current
    }

    fun toggleEnabled(context: Context, id: String, enabled: Boolean): List<CreatorCustomWidget> {
        val updated = readAll(context).map { if (it.id == id) it.copy(isEnabled = enabled) else it }
        writeAll(context, updated)
        return updated
    }

    fun delete(context: Context, id: String): List<CreatorCustomWidget> {
        val updated = readAll(context).filterNot { it.id == id }
        writeAll(context, updated)
        return updated
    }

    fun isTemplateActive(context: Context, slot: Int): Boolean =
        prefs(context).getBoolean("$KEY_TEMPLATE_ACTIVE_PREFIX${slot.coerceIn(1, 5)}", true)

    fun setTemplateActive(context: Context, slot: Int, active: Boolean) {
        prefs(context).edit()
            .putBoolean("$KEY_TEMPLATE_ACTIVE_PREFIX${slot.coerceIn(1, 5)}", active)
            .apply()
    }

    fun applyToRealWidget(context: Context, widget: CreatorCustomWidget): ResolvedPinTarget {
        val appearance = widget.toAppearanceConfig()
        val label = widget.titleAr.ifBlank { CreatorCustomWidget.kindLabelAr(widget.kind) }
        return when (widget.kind) {
            CreatorCustomWidget.KIND_AYAH -> {
                WidgetStyleStore.saveAyah(context, WidgetStyleStore.DEFAULT_WIDGET_ID, appearance)
                QuranAyahWidgetProvider.updateAllWidgets(context)
                ResolvedPinTarget(
                    providerClass = QuranAyahWidgetProvider::class.java,
                    labelAr = label,
                    callbackAction = QuranAyahWidgetProvider.ACTION_UPDATE_AYAH_WIDGET,
                    requestCode = 3401
                )
            }
            CreatorCustomWidget.KIND_PLAYER -> {
                WidgetStyleStore.savePlayer(context, WidgetStyleStore.DEFAULT_WIDGET_ID, appearance)
                QuranPlayerWidgetProvider.updateAllWidgets(context)
                ResolvedPinTarget(
                    providerClass = QuranPlayerWidgetProvider::class.java,
                    labelAr = label,
                    callbackAction = QuranPlayerWidgetProvider.ACTION_UPDATE_PLAYER_WIDGET,
                    requestCode = 3402
                )
            }
            CreatorCustomWidget.KIND_PRAYER -> {
                val appPrefs = AppPreferences(context)
                val base = appPrefs.getWidgetConfigForSlot(1)
                val updated = base.copy(
                    theme = widget.presetId,
                    bgColorHex = widget.bgColorHex,
                    bgAlphaPercent = widget.bgAlphaPercent,
                    cardCornerDp = widget.cornerDp,
                    textPrimaryHex = widget.textColorHex,
                    textSecondaryHex = widget.secondaryTextColorHex,
                    accentHex = widget.accentColorHex,
                    fontScale = widget.fontScale,
                    dhikrText = widget.customText.ifBlank { base.dhikrText }
                )
                appPrefs.saveWidgetConfigForSlot(1, updated)
                PrayerAppWidgetProvider.updateAllWidgets(context)
                ResolvedPinTarget(
                    providerClass = PrayerWidget1Provider::class.java,
                    labelAr = label,
                    callbackAction = PrayerAppWidgetProvider.ACTION_UPDATE_WIDGET,
                    requestCode = 3403
                )
            }
            else -> {
                WidgetStyleStore.saveQuote(context, WidgetStyleStore.DEFAULT_WIDGET_ID, appearance)
                QuoteHadithWidgetProvider.updateAllWidgets(context)
                ResolvedPinTarget(
                    providerClass = QuoteHadithWidgetProvider::class.java,
                    labelAr = label.ifBlank { context.getString(R.string.widget_quote_label) },
                    callbackAction = QuoteHadithWidgetProvider.ACTION_UPDATE_QUOTE_WIDGET,
                    requestCode = 3404
                )
            }
        }
    }
}
