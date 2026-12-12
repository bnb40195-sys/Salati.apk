package com.example.data.models

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.example.R

data class ReaderFontOption(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val fontResId: Int?
)

object ReaderFontsCatalog {
    const val DEFAULT_FONT_ID = "amiri"

    val presets: List<ReaderFontOption> = listOf(
        ReaderFontOption(
            id = "amiri",
            titleAr = "الخط الأميري الكلاسيكي",
            subtitleAr = "خط نسخي عربي رصين ومريح لقراءة الأذكار والقصص",
            fontResId = R.font.amiri
        ),
        ReaderFontOption(
            id = "noto_naskh",
            titleAr = "خط النسخ العربي",
            subtitleAr = "وضوح فائق للتشكيل والحروف في السطور الطويلة",
            fontResId = R.font.noto_naskh_arabic
        ),
        ReaderFontOption(
            id = "cairo",
            titleAr = "خط القاهرة الحديث",
            subtitleAr = "مظهر هندسي عصري متناسق للعناوين والبطاقات",
            fontResId = R.font.cairo
        ),
        ReaderFontOption(
            id = "tajawal",
            titleAr = "خط تجوّل الناعم",
            subtitleAr = "حروف متوازنة وخفيفة للقراءة السريعة",
            fontResId = R.font.tajawal
        ),
        ReaderFontOption(
            id = "default",
            titleAr = "خط النظام الافتراضي",
            subtitleAr = "خط الجهاز القياسي بدون تخصيص إضافي",
            fontResId = null
        )
    )

    fun getFontOptionOrDefault(id: String): ReaderFontOption {
        return presets.find { it.id == id } ?: presets.first()
    }

    fun resolveFontFamily(id: String): FontFamily {
        val option = getFontOptionOrDefault(id)
        val resId = option.fontResId ?: return FontFamily.Default
        return try {
            FontFamily(Font(resId))
        } catch (_: Exception) {
            FontFamily.Default
        }
    }
}
