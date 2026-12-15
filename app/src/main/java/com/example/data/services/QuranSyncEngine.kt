package com.example.data.services

import com.example.data.models.ArabicReaderFormatter
import com.example.data.models.Ayah
import kotlin.math.max

data class WordSegment(
    val wordIndex1Based: Int,
    val startMs: Int,
    val endMs: Int
)

data class VerseTiming(
    val verseNumber: Int,
    val timestampFromMs: Int,
    val timestampToMs: Int,
    val segments: List<WordSegment> = emptyList()
)

data class SurahAudioTiming(
    val reciterId: Int,
    val surahNumber: Int,
    val audioUrl: String,
    val totalDurationMs: Int,
    val verseTimings: List<VerseTiming>
)

data class AyahSyncSnapshot(
    val ayahIndex: Int,
    val displayText: String,
    val isBasmalah: Boolean,
    val activeWordStart: Int,
    val activeWordEnd: Int
)

/**
 * Pure, deterministic Quran Ayah + Word synchronization engine.
 * Combines 3 accuracy tiers:
 * 1) Direct per-ayah mode (EveryAyah activeAyahNumber > 0) with phonetic word-level progress.
 * 2) Exact studio millisecond verse timestamps + word segments from recitation timing metadata.
 * 3) Basmalah-aware Arabic phonetic-weighted timeline estimation for offline / untimed recitations.
 */
object QuranSyncEngine {

    const val BASMALAH_TEXT = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"

    private const val VERSE_PAUSE_WEIGHT = 4.5f
    private const val MIN_AYAH_PHONETIC_WEIGHT = 6.5f

    private val NON_SPOKEN_MARKS = setOf(
        '\u06D6', '\u06D7', '\u06D8', '\u06D9', '\u06DA', '\u06DB', '\u06DC',
        '\u06DD', '\u06DE', '\u06DF', '\u06E9', '\u06ED', '۝', '۞', '۩'
    )

    private val LONG_MADD_LETTERS = setOf('ا', 'أ', 'إ', 'آ', 'و', 'ي', 'ى', '\u0670', '\u0671')

    private val WAQF_PAUSE_MARKS = setOf('\u06D6', '\u06D7', '\u06D8', '\u06D9', '\u06DA', '\u06DB', '\u06DC')

    fun isSpokenWordToken(token: String): Boolean {
        if (token.isBlank()) return false
        for (ch in token) {
            if (ch in NON_SPOKEN_MARKS) continue
            val code = ch.code
            val isArabicLetter = (code in 0x0621..0x064A) ||
                (code in 0x066E..0x066F) ||
                (code in 0x0671..0x06D3) ||
                code == 0x06D5
            if (isArabicLetter || ch.isLetterOrDigit()) {
                return true
            }
        }
        return false
    }

    /**
     * Estimates spoken phonetic duration weight of an Arabic Quran phrase/word
     * factoring consonants, madd (elongation), maddah (~), shaddah, tanwin, and waqf pauses.
     */
    fun computePhoneticWeight(text: String): Float {
        if (text.isBlank()) return 0f
        var weight = 0f
        for (ch in text) {
            val code = ch.code
            when {
                ch == '\u0653' -> weight += 3.5f // Maddah above (Al-Madd al-Lazim / al-Muttasil)
                ch == '\u0651' -> weight += 0.75f // Shaddah (gemination)
                ch in '\u064B'..'\u064D' -> weight += 0.65f // Tanwin
                ch == '\u064E' || ch == '\u064F' || ch == '\u0650' || ch == '\u0652' -> weight += 0.22f
                ch in WAQF_PAUSE_MARKS -> weight += 1.8f // Brief breath / waqf pause
                ch in LONG_MADD_LETTERS -> weight += 1.85f
                (code in 0x0621..0x064A) || (code in 0x0671..0x06D3) || code == 0x06D5 -> weight += 1.0f
                ch.isLetterOrDigit() -> weight += 0.8f
            }
        }
        return weight
    }

    fun resolveWordSpanByProgress(text: String, fraction: Float): Pair<Int, Int> {
        if (text.isBlank()) return -1 to -1
        val allSpans = ArabicReaderFormatter.computeWordSpans(text)
        if (allSpans.isEmpty()) return -1 to -1

        val spokenSpans = allSpans.filter { isSpokenWordToken(it.text) }.ifEmpty { allSpans }
        val weights = spokenSpans.map { span ->
            max(1.4f, computePhoneticWeight(span.text))
        }
        val total = weights.sum()
        if (total <= 0f) {
            val idx = (fraction.coerceIn(0f, 0.9999f) * spokenSpans.size).toInt()
                .coerceIn(0, spokenSpans.lastIndex)
            return spokenSpans[idx].start to spokenSpans[idx].end
        }

        val target = fraction.coerceIn(0f, 0.9999f) * total
        var acc = 0f
        for (i in spokenSpans.indices) {
            acc += weights[i]
            if (target < acc || i == spokenSpans.lastIndex) {
                return spokenSpans[i].start to spokenSpans[i].end
            }
        }
        return spokenSpans.last().start to spokenSpans.last().end
    }

    fun resolveSyncSnapshot(
        surahNumber: Int,
        ayahs: List<Ayah>,
        positionMs: Int,
        durationMs: Int,
        activeAyahNumber: Int = 0,
        ayahPositionMs: Int = 0,
        ayahDurationMs: Int = 0,
        verseTimings: List<VerseTiming> = emptyList()
    ): AyahSyncSnapshot {
        if (ayahs.isEmpty()) {
            val (wStart, wEnd) = if (durationMs > 0) {
                resolveWordSpanByProgress(BASMALAH_TEXT, (positionMs.toFloat() / durationMs).coerceIn(0f, 0.999f))
            } else {
                -1 to -1
            }
            return AyahSyncSnapshot(
                ayahIndex = 0,
                displayText = BASMALAH_TEXT,
                isBasmalah = true,
                activeWordStart = wStart,
                activeWordEnd = wEnd
            )
        }

        // Tier 1: Explicit Ayah-by-Ayah mode (e.g. EveryAyah per-ayah stream)
        if (activeAyahNumber > 0) {
            val idx = ayahs.indexOfFirst { it.numberInSurah == activeAyahNumber }
                .takeIf { it >= 0 }
                ?: (activeAyahNumber - 1).coerceIn(0, ayahs.lastIndex)
            val ayah = ayahs[idx]
            val effPos = if (ayahDurationMs > 0) ayahPositionMs else positionMs
            val effDur = if (ayahDurationMs > 0) ayahDurationMs else durationMs
            val (wStart, wEnd) = if (effDur > 0) {
                resolveWordSpanByProgress(ayah.textAr, (effPos.toFloat() / effDur.toFloat()).coerceIn(0f, 0.999f))
            } else {
                -1 to -1
            }
            return AyahSyncSnapshot(
                ayahIndex = idx,
                displayText = ayah.textAr,
                isBasmalah = false,
                activeWordStart = wStart,
                activeWordEnd = wEnd
            )
        }

        val safePosMs = positionMs.coerceAtLeast(0)

        // Tier 2: Studio millisecond verse & word segment timings
        if (verseTimings.isNotEmpty()) {
            val firstTiming = verseTimings.first()
            val hasSeparateOpeningBasmalah = surahNumber != 1 && surahNumber != 9 && firstTiming.timestampFromMs > 1200
            if (hasSeparateOpeningBasmalah && safePosMs < firstTiming.timestampFromMs) {
                val frac = (safePosMs.toFloat() / firstTiming.timestampFromMs.toFloat()).coerceIn(0f, 0.999f)
                val (wStart, wEnd) = resolveWordSpanByProgress(BASMALAH_TEXT, frac)
                return AyahSyncSnapshot(
                    ayahIndex = 0,
                    displayText = BASMALAH_TEXT,
                    isBasmalah = true,
                    activeWordStart = wStart,
                    activeWordEnd = wEnd
                )
            }

            val matchedTiming = verseTimings.firstOrNull {
                safePosMs >= it.timestampFromMs && safePosMs < it.timestampToMs
            } ?: verseTimings.lastOrNull {
                safePosMs >= it.timestampFromMs
            } ?: firstTiming

            val ayahIdx = ayahs.indexOfFirst { it.numberInSurah == matchedTiming.verseNumber }
                .takeIf { it >= 0 }
                ?: (matchedTiming.verseNumber - 1).coerceIn(0, ayahs.lastIndex)
            val ayah = ayahs[ayahIdx]
            val (wStart, wEnd) = resolveTimedWordSpan(ayah.textAr, safePosMs, matchedTiming)
            return AyahSyncSnapshot(
                ayahIndex = ayahIdx,
                displayText = ayah.textAr,
                isBasmalah = false,
                activeWordStart = wStart,
                activeWordEnd = wEnd
            )
        }

        // Tier 3: Basmalah-aware Phonetic-Weighted timeline fallback
        if (durationMs <= 0) {
            return AyahSyncSnapshot(
                ayahIndex = 0,
                displayText = ayahs.first().textAr,
                isBasmalah = false,
                activeWordStart = -1,
                activeWordEnd = -1
            )
        }

        val clampedPosMs = safePosMs.coerceIn(0, durationMs)
        val hasOpeningBasmalahSlot = surahNumber != 1 && surahNumber != 9
        val slots = ArrayList<TimelineSlot>(ayahs.size + if (hasOpeningBasmalahSlot) 1 else 0)

        if (hasOpeningBasmalahSlot) {
            val basmalahWeight = max(MIN_AYAH_PHONETIC_WEIGHT, computePhoneticWeight(BASMALAH_TEXT)) + VERSE_PAUSE_WEIGHT
            slots.add(TimelineSlot(ayahIndex = 0, text = BASMALAH_TEXT, isBasmalah = true, weight = basmalahWeight))
        }

        ayahs.forEachIndexed { idx, ayah ->
            val w = max(MIN_AYAH_PHONETIC_WEIGHT, computePhoneticWeight(ayah.textAr)) + VERSE_PAUSE_WEIGHT
            slots.add(TimelineSlot(ayahIndex = idx, text = ayah.textAr, isBasmalah = false, weight = w))
        }

        val totalWeight = slots.sumOf { it.weight.toDouble() }.toFloat().coerceAtLeast(1f)
        val targetWeight = (clampedPosMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 0.9999f) * totalWeight

        var cumulative = 0f
        for (i in slots.indices) {
            val slot = slots[i]
            val endCumulative = cumulative + slot.weight
            if (targetWeight < endCumulative || i == slots.lastIndex) {
                val slotFraction = ((targetWeight - cumulative) / slot.weight.coerceAtLeast(1f)).coerceIn(0f, 0.999f)
                val (wStart, wEnd) = resolveWordSpanByProgress(slot.text, slotFraction)
                return AyahSyncSnapshot(
                    ayahIndex = slot.ayahIndex,
                    displayText = slot.text,
                    isBasmalah = slot.isBasmalah,
                    activeWordStart = wStart,
                    activeWordEnd = wEnd
                )
            }
            cumulative = endCumulative
        }

        val lastSlot = slots.last()
        val (wStart, wEnd) = resolveWordSpanByProgress(lastSlot.text, 0.99f)
        return AyahSyncSnapshot(
            ayahIndex = lastSlot.ayahIndex,
            displayText = lastSlot.text,
            isBasmalah = lastSlot.isBasmalah,
            activeWordStart = wStart,
            activeWordEnd = wEnd
        )
    }

    private fun resolveTimedWordSpan(
        text: String,
        positionMs: Int,
        timing: VerseTiming
    ): Pair<Int, Int> {
        val allSpans = ArabicReaderFormatter.computeWordSpans(text)
        if (allSpans.isEmpty()) return -1 to -1
        val spokenSpans = allSpans.filter { isSpokenWordToken(it.text) }.ifEmpty { allSpans }

        val segments = timing.segments
        if (segments.isNotEmpty()) {
            val activeSeg = segments.firstOrNull { positionMs >= it.startMs && positionMs < it.endMs }
                ?: segments.lastOrNull { positionMs >= it.startMs }
                ?: segments.first()

            val maxSegWordIdx = segments.maxOf { it.wordIndex1Based }.coerceAtLeast(1)
            val spanIdx = if (maxSegWordIdx > spokenSpans.size + 2) {
                // Rescale gently when corpus orthographic tokenization differs from API segments
                (((activeSeg.wordIndex1Based - 1).toFloat() / maxSegWordIdx.toFloat()) * spokenSpans.size.toFloat())
                    .toInt()
                    .coerceIn(0, spokenSpans.lastIndex)
            } else {
                (activeSeg.wordIndex1Based - 1).coerceIn(0, spokenSpans.lastIndex)
            }
            val span = spokenSpans[spanIdx]
            return span.start to span.end
        }

        val verseDuration = (timing.timestampToMs - timing.timestampFromMs).coerceAtLeast(1)
        val frac = ((positionMs - timing.timestampFromMs).toFloat() / verseDuration.toFloat()).coerceIn(0f, 0.999f)
        return resolveWordSpanByProgress(text, frac)
    }

    private data class TimelineSlot(
        val ayahIndex: Int,
        val text: String,
        val isBasmalah: Boolean,
        val weight: Float
    )
}
