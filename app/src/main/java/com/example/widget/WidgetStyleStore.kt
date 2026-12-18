package com.example.widget

import android.content.Context
import android.graphics.Color
import android.widget.RemoteViews
import com.example.R

data class WidgetAppearanceConfig(
    val presetId: String = "ayah_dark",
    val bgColorHex: Long = 0xFF1C1C1C,
    val bgAlphaPercent: Int = 100,
    val cornerDp: Int = 20,
    val textColorHex: Long = 0xFFFFFFFF,
    val secondaryTextColorHex: Long = 0xFFD1D5DB,
    val accentColorHex: Long = 0xFF14B8A6,
    val fontScale: Float = 1.0f,
    val showReference: Boolean = true,
    val showRefreshButton: Boolean = true,
    val showBadgeHeader: Boolean = true,
    val showSubtitle: Boolean = true,
    val showArtwork: Boolean = true,
    val showFavButton: Boolean = true,
    val showRepeatButton: Boolean = true,
    val quoteMode: String = QUOTE_MODE_BOTH,
    val customText: String = "",
    val customReference: String = "",
    val customQariId: String = ""
) {
    companion object {
        const val QUOTE_MODE_BOTH = "both"
        const val QUOTE_MODE_HADITH = "hadith"
        const val QUOTE_MODE_QUOTE = "quote"
        const val QUOTE_MODE_WISDOM = "wisdom"

        fun defaultAyah() = WidgetAppearanceConfig(
            presetId = "ayah_dark",
            bgColorHex = 0xFF1C1C1C,
            bgAlphaPercent = 100,
            cornerDp = 20,
            textColorHex = 0xFFFFFFFF,
            secondaryTextColorHex = 0xFFD1D5DB,
            accentColorHex = 0xFF14B8A6,
            fontScale = 1.0f,
            showReference = true,
            showRefreshButton = true
        )

        fun defaultPlayer() = WidgetAppearanceConfig(
            presetId = "frosted_light",
            bgColorHex = 0xFFCFD2D0,
            bgAlphaPercent = 87,
            cornerDp = 14,
            textColorHex = 0xFFFFFFFF,
            secondaryTextColorHex = 0xFFF5F5F5,
            accentColorHex = 0xFF0F766E,
            fontScale = 1.0f,
            showSubtitle = true,
            showArtwork = true,
            showFavButton = true,
            showRepeatButton = true
        )

        fun defaultQuote() = WidgetAppearanceConfig(
            presetId = "emerald_night",
            bgColorHex = 0xFF0E2924,
            bgAlphaPercent = 96,
            cornerDp = 20,
            textColorHex = 0xFFFFFFFF,
            secondaryTextColorHex = 0xFFA7F3D0,
            accentColorHex = 0xFF2DD4BF,
            fontScale = 1.0f,
            showBadgeHeader = true,
            showReference = true,
            showRefreshButton = true,
            quoteMode = QUOTE_MODE_BOTH
        )
    }
}

data class WidgetAppearancePreset(
    val id: String,
    val labelAr: String,
    val bgColorHex: Long,
    val bgAlphaPercent: Int,
    val textColorHex: Long,
    val secondaryTextColorHex: Long,
    val accentColorHex: Long
)

object WidgetAppearancePresets {
    val all: List<WidgetAppearancePreset> = listOf(
        WidgetAppearancePreset(
            id = "ayah_dark",
            labelAr = "داكن أنيق",
            bgColorHex = 0xFF1C1C1C,
            bgAlphaPercent = 100,
            textColorHex = 0xFFFFFFFF,
            secondaryTextColorHex = 0xFFD1D5DB,
            accentColorHex = 0xFF14B8A6
        ),
        WidgetAppearancePreset(
            id = "emerald_night",
            labelAr = "زمردي",
            bgColorHex = 0xFF0E2924,
            bgAlphaPercent = 96,
            textColorHex = 0xFFFFFFFF,
            secondaryTextColorHex = 0xFFA7F3D0,
            accentColorHex = 0xFF2DD4BF
        ),
        WidgetAppearancePreset(
            id = "midnight_navy",
            labelAr = "كحلي ليلي",
            bgColorHex = 0xFF0F172A,
            bgAlphaPercent = 95,
            textColorHex = 0xFFFFFFFF,
            secondaryTextColorHex = 0xFFCBD5E1,
            accentColorHex = 0xFF38BDF8
        ),
        WidgetAppearancePreset(
            id = "frosted_light",
            labelAr = "زجاجي فاتح",
            bgColorHex = 0xFFCFD2D0,
            bgAlphaPercent = 87,
            textColorHex = 0xFFFFFFFF,
            secondaryTextColorHex = 0xFFF5F5F5,
            accentColorHex = 0xFF0F766E
        ),
        WidgetAppearancePreset(
            id = "amoled_black",
            labelAr = "أسود نقي",
            bgColorHex = 0xFF000000,
            bgAlphaPercent = 100,
            textColorHex = 0xFFFFFFFF,
            secondaryTextColorHex = 0xFF9CA3AF,
            accentColorHex = 0xFFFACC15
        ),
        WidgetAppearancePreset(
            id = "warm_amber",
            labelAr = "عنبر دافئ",
            bgColorHex = 0xFF2B1D12,
            bgAlphaPercent = 96,
            textColorHex = 0xFFFFFBEB,
            secondaryTextColorHex = 0xFFFDE68A,
            accentColorHex = 0xFFF59E0B
        )
    )

    val textColorOptions: List<Pair<String, Long>> = listOf(
        "أبيض" to 0xFFFFFFFF,
        "كريمي" to 0xFFFFFBEB,
        "زمردي فاتح" to 0xFFA7F3D0,
        "ذهبي فاتح" to 0xFFFDE68A,
        "داكن" to 0xFF111827
    )

    val accentColorOptions: List<Pair<String, Long>> = listOf(
        "فيروزي" to 0xFF14B8A6,
        "أخضر داكن" to 0xFF0F766E,
        "ذهبي" to 0xFFFACC15,
        "سماوي" to 0xFF38BDF8,
        "عنبر" to 0xFFF59E0B
    )
}

object WidgetStyleStore {
    private const val PREFS_NAME = "deeni_widget_styles"
    const val DEFAULT_WIDGET_ID = 0

    private const val PREFIX_AYAH = "ayah"
    private const val PREFIX_PLAYER = "player"
    private const val PREFIX_QUOTE = "quote"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun keyPrefix(kind: String, widgetId: Int) = "${kind}_${widgetId}_"

    private fun hasSaved(context: Context, kind: String, widgetId: Int): Boolean {
        return prefs(context).contains("${keyPrefix(kind, widgetId)}bg_color")
    }

    private fun readInternal(
        context: Context,
        kind: String,
        widgetId: Int,
        fallback: WidgetAppearanceConfig
    ): WidgetAppearanceConfig {
        val targetId = when {
            widgetId > 0 && hasSaved(context, kind, widgetId) -> widgetId
            hasSaved(context, kind, DEFAULT_WIDGET_ID) -> DEFAULT_WIDGET_ID
            else -> return fallback
        }
        val p = prefs(context)
        val kp = keyPrefix(kind, targetId)
        return WidgetAppearanceConfig(
            presetId = p.getString("${kp}preset", fallback.presetId) ?: fallback.presetId,
            bgColorHex = p.getLong("${kp}bg_color", fallback.bgColorHex),
            bgAlphaPercent = p.getInt("${kp}bg_alpha", fallback.bgAlphaPercent).coerceIn(20, 100),
            cornerDp = p.getInt("${kp}corner_dp", fallback.cornerDp).coerceIn(0, 32),
            textColorHex = p.getLong("${kp}text_color", fallback.textColorHex),
            secondaryTextColorHex = p.getLong("${kp}sec_color", fallback.secondaryTextColorHex),
            accentColorHex = p.getLong("${kp}accent_color", fallback.accentColorHex),
            fontScale = p.getFloat("${kp}font_scale", fallback.fontScale).coerceIn(0.8f, 1.35f),
            showReference = p.getBoolean("${kp}show_ref", fallback.showReference),
            showRefreshButton = p.getBoolean("${kp}show_refresh", fallback.showRefreshButton),
            showBadgeHeader = p.getBoolean("${kp}show_badge", fallback.showBadgeHeader),
            showSubtitle = p.getBoolean("${kp}show_sub", fallback.showSubtitle),
            showArtwork = p.getBoolean("${kp}show_art", fallback.showArtwork),
            showFavButton = p.getBoolean("${kp}show_fav", fallback.showFavButton),
            showRepeatButton = p.getBoolean("${kp}show_repeat", fallback.showRepeatButton),
            quoteMode = p.getString("${kp}quote_mode", fallback.quoteMode) ?: fallback.quoteMode,
            customText = p.getString("${kp}custom_text", fallback.customText).orEmpty(),
            customReference = p.getString("${kp}custom_ref", fallback.customReference).orEmpty(),
            customQariId = p.getString("${kp}custom_qari", fallback.customQariId).orEmpty()
        )
    }

    private fun saveInternal(
        context: Context,
        kind: String,
        widgetId: Int,
        config: WidgetAppearanceConfig
    ) {
        val kp = keyPrefix(kind, widgetId.coerceAtLeast(0))
        prefs(context).edit().apply {
            putString("${kp}preset", config.presetId)
            putLong("${kp}bg_color", config.bgColorHex)
            putInt("${kp}bg_alpha", config.bgAlphaPercent.coerceIn(20, 100))
            putInt("${kp}corner_dp", config.cornerDp.coerceIn(0, 32))
            putLong("${kp}text_color", config.textColorHex)
            putLong("${kp}sec_color", config.secondaryTextColorHex)
            putLong("${kp}accent_color", config.accentColorHex)
            putFloat("${kp}font_scale", config.fontScale.coerceIn(0.8f, 1.35f))
            putBoolean("${kp}show_ref", config.showReference)
            putBoolean("${kp}show_refresh", config.showRefreshButton)
            putBoolean("${kp}show_badge", config.showBadgeHeader)
            putBoolean("${kp}show_sub", config.showSubtitle)
            putBoolean("${kp}show_art", config.showArtwork)
            putBoolean("${kp}show_fav", config.showFavButton)
            putBoolean("${kp}show_repeat", config.showRepeatButton)
            putString("${kp}quote_mode", config.quoteMode)
            putString("${kp}custom_text", config.customText.trim())
            putString("${kp}custom_ref", config.customReference.trim())
            putString("${kp}custom_qari", config.customQariId.trim())
        }.apply()
    }

    private fun deleteInternal(context: Context, kind: String, widgetId: Int) {
        if (widgetId <= 0) return
        val kp = keyPrefix(kind, widgetId)
        val p = prefs(context)
        val keysToRemove = p.all.keys.filter { it.startsWith(kp) }
        if (keysToRemove.isNotEmpty()) {
            p.edit().apply { keysToRemove.forEach { remove(it) } }.apply()
        }
    }

    fun readAyah(context: Context, widgetId: Int = DEFAULT_WIDGET_ID): WidgetAppearanceConfig =
        readInternal(context, PREFIX_AYAH, widgetId, WidgetAppearanceConfig.defaultAyah())

    fun saveAyah(context: Context, widgetId: Int, config: WidgetAppearanceConfig) =
        saveInternal(context, PREFIX_AYAH, widgetId, config)

    fun deleteAyah(context: Context, widgetId: Int) =
        deleteInternal(context, PREFIX_AYAH, widgetId)

    fun readPlayer(context: Context, widgetId: Int = DEFAULT_WIDGET_ID): WidgetAppearanceConfig =
        readInternal(context, PREFIX_PLAYER, widgetId, WidgetAppearanceConfig.defaultPlayer())

    fun savePlayer(context: Context, widgetId: Int, config: WidgetAppearanceConfig) =
        saveInternal(context, PREFIX_PLAYER, widgetId, config)

    fun deletePlayer(context: Context, widgetId: Int) =
        deleteInternal(context, PREFIX_PLAYER, widgetId)

    fun readQuote(context: Context, widgetId: Int = DEFAULT_WIDGET_ID): WidgetAppearanceConfig =
        readInternal(context, PREFIX_QUOTE, widgetId, WidgetAppearanceConfig.defaultQuote())

    fun saveQuote(context: Context, widgetId: Int, config: WidgetAppearanceConfig) =
        saveInternal(context, PREFIX_QUOTE, widgetId, config)

    fun deleteQuote(context: Context, widgetId: Int) =
        deleteInternal(context, PREFIX_QUOTE, widgetId)

    fun resolveBackgroundDrawables(cornerDp: Int): Pair<Int, Int> {
        return when {
            cornerDp <= 4 -> R.drawable.widget_bg_fill_r0 to R.drawable.widget_bg_overlay_r0
            cornerDp <= 14 -> R.drawable.widget_bg_fill_r10 to R.drawable.widget_bg_overlay_r10
            cornerDp <= 22 -> R.drawable.widget_bg_fill_r18 to R.drawable.widget_bg_overlay_r18
            else -> R.drawable.widget_bg_fill_r26 to R.drawable.widget_bg_overlay_r26
        }
    }

    fun toOpaqueColorInt(argbHex: Long): Int {
        val raw = argbHex.toInt()
        return Color.rgb(Color.red(raw), Color.green(raw), Color.blue(raw))
    }

    fun applyBackgroundTint(
        views: RemoteViews,
        bgImageId: Int,
        overlayImageId: Int,
        config: WidgetAppearanceConfig
    ) {
        val (bgRes, overlayRes) = resolveBackgroundDrawables(config.cornerDp)
        val opaqueBg = toOpaqueColorInt(config.bgColorHex)
        val alpha = (config.bgAlphaPercent.coerceIn(20, 100) * 255) / 100
        views.setImageViewResource(bgImageId, bgRes)
        views.setInt(bgImageId, "setColorFilter", opaqueBg)
        views.setInt(bgImageId, "setImageAlpha", alpha)
        views.setImageViewResource(overlayImageId, overlayRes)
    }

    fun quoteModeLabelAr(mode: String): String = when (mode) {
        WidgetAppearanceConfig.QUOTE_MODE_HADITH -> "حديث اليوم"
        WidgetAppearanceConfig.QUOTE_MODE_QUOTE -> "مقولة اليوم"
        WidgetAppearanceConfig.QUOTE_MODE_WISDOM -> "حكمة اليوم"
        else -> "الكل"
    }
}
