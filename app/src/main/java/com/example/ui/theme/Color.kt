package com.example.ui.theme

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

data class AppColorPalette(
    val id: String,
    val nameAr: String,
    val primaryHex: Long,
    val accentHex: Long,
    val backgroundHex: Long,
    val surfaceHex: Long,
    val cardHex: Long,
    val textPrimaryHex: Long,
    val isCustom: Boolean = false
)

object PresetAppPalettes {
    val defaultEmerald = AppColorPalette(
        id = "emerald_default",
        nameAr = "الزمرد النبوي الكلاسيكي",
        primaryHex = 0xFF10B981,
        accentHex = 0xFFE5A93C,
        backgroundHex = 0xFF061813,
        surfaceHex = 0xFF0A231C,
        cardHex = 0xFF113228,
        textPrimaryHex = 0xFFF0FDF4,
        isCustom = false
    )

    val presets: List<AppColorPalette> = listOf(
        defaultEmerald,
        AppColorPalette(
            id = "kaaba_royal_gold",
            nameAr = "الذهب الملكي والأسود",
            primaryHex = 0xFFD4AF37,
            accentHex = 0xFFFACC15,
            backgroundHex = 0xFF0B0D10,
            surfaceHex = 0xFF14171D,
            cardHex = 0xFF1E232C,
            textPrimaryHex = 0xFFFAFAFA,
            isCustom = false
        ),
        AppColorPalette(
            id = "midnight_sapphire",
            nameAr = "الأزرق السماوي الليلي",
            primaryHex = 0xFF38BDF8,
            accentHex = 0xFFFBBF24,
            backgroundHex = 0xFF07111E,
            surfaceHex = 0xFF0E1D33,
            cardHex = 0xFF162B4A,
            textPrimaryHex = 0xFFF0F9FF,
            isCustom = false
        ),
        AppColorPalette(
            id = "makkah_plum",
            nameAr = "الأرجواني المكي الهادئ",
            primaryHex = 0xFFA78BFA,
            accentHex = 0xFFF59E0B,
            backgroundHex = 0xFF110C1D,
            surfaceHex = 0xFF1B142E,
            cardHex = 0xFF281E42,
            textPrimaryHex = 0xFFF5F3FF,
            isCustom = false
        ),
        AppColorPalette(
            id = "desert_bronze",
            nameAr = "الصحراء والبرونز الدافئ",
            primaryHex = 0xFFF59E0B,
            accentHex = 0xFF34D399,
            backgroundHex = 0xFF17100A,
            surfaceHex = 0xFF23180E,
            cardHex = 0xFF312214,
            textPrimaryHex = 0xFFFFFBEB,
            isCustom = false
        ),
        AppColorPalette(
            id = "aqsa_teal",
            nameAr = "فيروز قبة الصخرة",
            primaryHex = 0xFF14B8A6,
            accentHex = 0xFFE5A93C,
            backgroundHex = 0xFF041719,
            surfaceHex = 0xFF082427,
            cardHex = 0xFF0F3539,
            textPrimaryHex = 0xFFF0FDFA,
            isCustom = false
        ),
        AppColorPalette(
            id = "widget5_dark",
            nameAr = "أخضر ويدجت 5 الداكن",
            primaryHex = 0xFF10B981,
            accentHex = 0xFF4ADE80,
            backgroundHex = 0xFF0E1112,
            surfaceHex = 0xFF15191B,
            cardHex = 0xFF1D2326,
            textPrimaryHex = 0xFFF8FAFC,
            isCustom = false
        ),
        AppColorPalette(
            id = "ruby_imperial",
            nameAr = "الأحمر القاني الفخم",
            primaryHex = 0xFFF43F5E,
            accentHex = 0xFFFBBF24,
            backgroundHex = 0xFF18080D,
            surfaceHex = 0xFF260D15,
            cardHex = 0xFF381420,
            textPrimaryHex = 0xFFFFF1F2,
            isCustom = false
        ),
        AppColorPalette(
            id = "mint_bright",
            nameAr = "النعناعي المشرق",
            primaryHex = 0xFF00D084,
            accentHex = 0xFF38BDF8,
            backgroundHex = 0xFF051815,
            surfaceHex = 0xFF0B2722,
            cardHex = 0xFF123831,
            textPrimaryHex = 0xFFECFDF5,
            isCustom = false
        ),
        AppColorPalette(
            id = "navy_coral",
            nameAr = "الكحلي والمرجاني",
            primaryHex = 0xFFFB7185,
            accentHex = 0xFF38BDF8,
            backgroundHex = 0xFF091121,
            surfaceHex = 0xFF101D36,
            cardHex = 0xFF192C50,
            textPrimaryHex = 0xFFF8FAFC,
            isCustom = false
        ),
        AppColorPalette(
            id = "pure_amoled",
            nameAr = "أسود نقي AMOLED",
            primaryHex = 0xFF10B981,
            accentHex = 0xFFD4AF37,
            backgroundHex = 0xFF000000,
            surfaceHex = 0xFF0C0E10,
            cardHex = 0xFF15191E,
            textPrimaryHex = 0xFFFFFFFF,
            isCustom = false
        ),
        AppColorPalette(
            id = "light_cream_gold",
            nameAr = "أبيض كريمي وذهبي (نهاري)",
            primaryHex = 0xFF065F46,
            accentHex = 0xFFB45309,
            backgroundHex = 0xFFFAF6EE,
            surfaceHex = 0xFFFFFFFF,
            cardHex = 0xFFF3ECE0,
            textPrimaryHex = 0xFF1C1917,
            isCustom = false
        ),
        AppColorPalette(
            id = "light_white_emerald",
            nameAr = "أبيض زمردي مشرق (نهاري)",
            primaryHex = 0xFF047857,
            accentHex = 0xFFD97706,
            backgroundHex = 0xFFF3F8F5,
            surfaceHex = 0xFFFFFFFF,
            cardHex = 0xFFE6F0EA,
            textPrimaryHex = 0xFF0F172A,
            isCustom = false
        )
    )
}

// Reactive theme palette states so every screen reading Color.kt constants recomposes live
internal val mutableEmeraldDeepDark = mutableStateOf(Color(0xFF061813))
internal val mutableEmeraldSurfaceDark = mutableStateOf(Color(0xFF0A231C))
internal val mutableEmeraldCardDark = mutableStateOf(Color(0xFF113228))
internal val mutableEmeraldBorderDark = mutableStateOf(Color(0xFF1E4B3D))
internal val mutableGoldAccent = mutableStateOf(Color(0xFFE5A93C))
internal val mutableGoldAccentLight = mutableStateOf(Color(0xFFF7D179))
internal val mutableEmeraldPrimary = mutableStateOf(Color(0xFF10B981))
internal val mutableEmeraldLight = mutableStateOf(Color(0xFF34D399))
internal val mutableTextPrimaryDark = mutableStateOf(Color(0xFFF0FDF4))
internal val mutableTextSecondaryDark = mutableStateOf(Color(0xFF94A3B8))
internal val mutableIslamicGold = mutableStateOf(Color(0xFFD4AF37))
internal val mutablePrayerActiveGlow = mutableStateOf(Color(0xFF10B981))

val EmeraldDeepDark: Color get() = mutableEmeraldDeepDark.value
val EmeraldSurfaceDark: Color get() = mutableEmeraldSurfaceDark.value
val EmeraldCardDark: Color get() = mutableEmeraldCardDark.value
val EmeraldBorderDark: Color get() = mutableEmeraldBorderDark.value

val GoldAccent: Color get() = mutableGoldAccent.value
val GoldAccentLight: Color get() = mutableGoldAccentLight.value
val EmeraldPrimary: Color get() = mutableEmeraldPrimary.value
val EmeraldLight: Color get() = mutableEmeraldLight.value

val EmeraldPrimaryLight = Color(0xFF065F46)
val EmeraldSurfaceLight = Color(0xFFFFFFFF)
val EmeraldBackgroundLight = Color(0xFFF2F7F4)
val EmeraldCardLight = Color(0xFFFFFFFF)
val EmeraldBorderLight = Color(0xFFD1E5DC)

val TextPrimaryDark: Color get() = mutableTextPrimaryDark.value
val TextSecondaryDark: Color get() = mutableTextSecondaryDark.value
val TextMutedDark = Color(0xFF64748B)

val TextPrimaryLight = Color(0xFF0F172A)
val TextSecondaryLight = Color(0xFF475569)
val TextMutedLight = Color(0xFF94A3B8)

val IslamicGold: Color get() = mutableIslamicGold.value
val PrayerActiveGlow: Color get() = mutablePrayerActiveGlow.value
val AccentRed = Color(0xFFEF4444)
val AccentAmber = Color(0xFFF59E0B)

fun applyPaletteToReactiveTheme(palette: AppColorPalette) {
    val primaryCol = Color(palette.primaryHex)
    val accentCol = Color(palette.accentHex)
    val bgCol = Color(palette.backgroundHex)
    val surfCol = Color(palette.surfaceHex)
    val cardCol = Color(palette.cardHex)
    val textCol = Color(palette.textPrimaryHex)

    mutableEmeraldPrimary.value = primaryCol
    mutableEmeraldLight.value = primaryCol.copy(
        red = (primaryCol.red + 0.12f).coerceAtMost(1f),
        green = (primaryCol.green + 0.10f).coerceAtMost(1f),
        blue = (primaryCol.blue + 0.08f).coerceAtMost(1f)
    )
    mutablePrayerActiveGlow.value = primaryCol
    mutableGoldAccent.value = accentCol
    mutableIslamicGold.value = accentCol
    mutableGoldAccentLight.value = accentCol.copy(
        red = (accentCol.red + 0.14f).coerceAtMost(1f),
        green = (accentCol.green + 0.14f).coerceAtMost(1f),
        blue = (accentCol.blue + 0.14f).coerceAtMost(1f)
    )
    mutableEmeraldDeepDark.value = bgCol
    mutableEmeraldSurfaceDark.value = surfCol
    mutableEmeraldCardDark.value = cardCol
    mutableEmeraldBorderDark.value = primaryCol.copy(alpha = 0.35f)
    mutableTextPrimaryDark.value = textCol
    mutableTextSecondaryDark.value = if (bgCol.luminance() > 0.5f) Color(0xFF475569) else Color(0xFF94A3B8)
}
