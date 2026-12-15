package com.example.data.services

import android.content.Context
import android.util.Log
import com.example.data.models.Qari
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Fetches and disk-caches studio Ayah & word-by-word timestamp metadata
 * from Quran.com v4 chapter recitations API (`segments=true`).
 */
class QuranAyahTimingService(private val context: Context) {

    private data class RemoteReciterEntry(
        val id: Int,
        val name: String,
        val arabicName: String,
        val style: String
    )

    private val cacheDir by lazy {
        File(context.cacheDir, "quran_timings").apply { mkdirs() }
    }

    private val httpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(3, TimeUnit.SECONDS)
            .readTimeout(4, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    @Volatile
    private var memoryDirectoryCache: List<RemoteReciterEntry>? = null

    fun fetchSurahTiming(qari: Qari, surahNumber: Int): SurahAudioTiming? {
        if (surahNumber !in 1..114) return null
        val reciterId = resolveRemoteReciterId(qari) ?: return null
        return fetchSurahTimingByReciterId(reciterId, surahNumber)
    }

    fun getCachedSurahTimingIfCompatible(
        qari: Qari,
        surahNumber: Int,
        actualDurationMs: Int
    ): SurahAudioTiming? {
        if (surahNumber !in 1..114 || actualDurationMs <= 0) return null
        val reciterId = resolveRemoteReciterId(qari) ?: return null
        val timingFile = File(cacheDir, "timing_${reciterId}_${surahNumber}.json")
        if (!timingFile.exists()) return null
        val parsed = runCatching {
            parseSurahTimingJson(reciterId, surahNumber, timingFile.readText(Charsets.UTF_8))
        }.getOrNull() ?: return null

        val lastEndMs = parsed.verseTimings.maxOfOrNull { it.timestampToMs } ?: parsed.totalDurationMs
        if (lastEndMs <= 0) return null
        val diff = kotlin.math.abs(actualDurationMs - lastEndMs)
        return if (diff <= 5000) parsed else null
    }

    private fun resolveRemoteReciterId(qari: Qari): Int? {
        val entries = loadReciterDirectory() ?: return null
        if (entries.isEmpty()) return null

        val isNonHafs = !qari.riwayahId.equals("hafs", ignoreCase = true)
        val targetArTokens = tokenizeArabicName(qari.nameAr)
        val targetEnTokens = tokenizeEnglishName(qari.nameEn)
        val riwayahHintTokens = when (qari.riwayahId.lowercase()) {
            "warsh" -> setOf("ورش", "warsh")
            "qalun" -> setOf("قالون", "qalun", "qaloon")
            "duri" -> setOf("دوري", "duri")
            "susi" -> setOf("سوسي", "susi")
            "shubah" -> setOf("شعبه", "شعبة", "shubah", "shoba")
            else -> emptySet()
        }

        var bestId: Int? = null
        var bestScore = 0.0

        for (entry in entries) {
            val entryArTokens = tokenizeArabicName(entry.arabicName)
            val entryEnTokens = tokenizeEnglishName(entry.name)
            val entryAllText = "${entry.arabicName} ${entry.name} ${entry.style}".lowercase()

            if (isNonHafs) {
                val matchesRiwayah = riwayahHintTokens.any { entryAllText.contains(it) }
                if (!matchesRiwayah) continue
            }

            val arMatches = countFuzzyMatches(targetArTokens, entryArTokens)
            val enMatches = countFuzzyMatches(targetEnTokens, entryEnTokens)

            if (arMatches == 0 && enMatches == 0) continue

            var score = (arMatches * 3.0) + (enMatches * 2.0)
            // Bonus when the distinctive last name / family token matches (e.g., الدوسري, العفاسي, السديس)
            val arLast = targetArTokens.lastOrNull()
            if (arLast != null && arLast.length >= 4 && entryArTokens.any { tokensClose(arLast, it) }) {
                score += 2.5
            }
            val enLast = targetEnTokens.lastOrNull()
            if (enLast != null && enLast.length >= 4 && entryEnTokens.any { tokensClose(enLast, it) }) {
                score += 2.0
            }
            // Prefer murattal when neither title nor qari specifies mujawwad/muallim
            if (qari.nameAr.contains("مرتل") && entryAllText.contains("murattal")) {
                score += 1.0
            }

            if (score > bestScore && (arMatches >= 2 || enMatches >= 2 || (arMatches >= 1 && enMatches >= 1))) {
                bestScore = score
                bestId = entry.id
            }
        }
        return bestId
    }

    private fun loadReciterDirectory(): List<RemoteReciterEntry>? {
        memoryDirectoryCache?.let { return it }

        val dirFile = File(cacheDir, "chapter_reciters_ar.json")
        val maxAgeMs = 7L * 24L * 3600L * 1000L
        if (dirFile.exists() && (System.currentTimeMillis() - dirFile.lastModified()) < maxAgeMs) {
            val cached = runCatching { parseRecitersJson(dirFile.readText(Charsets.UTF_8)) }.getOrNull()
            if (!cached.isNullOrEmpty()) {
                memoryDirectoryCache = cached
                return cached
            }
        }

        val body = httpGetString("https://api.quran.com/api/v4/resources/chapter_reciters?language=ar")
        if (!body.isNullOrBlank()) {
            val parsed = runCatching { parseRecitersJson(body) }.getOrNull()
            if (!parsed.isNullOrEmpty()) {
                runCatching { dirFile.writeText(body, Charsets.UTF_8) }
                memoryDirectoryCache = parsed
                return parsed
            }
        }

        // Fallback to stale disk cache if offline
        if (dirFile.exists()) {
            val stale = runCatching { parseRecitersJson(dirFile.readText(Charsets.UTF_8)) }.getOrNull()
            if (!stale.isNullOrEmpty()) {
                memoryDirectoryCache = stale
                return stale
            }
        }
        return null
    }

    private fun fetchSurahTimingByReciterId(reciterId: Int, surahNumber: Int): SurahAudioTiming? {
        val cacheFile = File(cacheDir, "timing_${reciterId}_${surahNumber}.json")
        if (cacheFile.exists() && cacheFile.length() > 32L) {
            val cached = runCatching {
                parseSurahTimingJson(reciterId, surahNumber, cacheFile.readText(Charsets.UTF_8))
            }.getOrNull()
            if (cached != null && cached.verseTimings.isNotEmpty()) {
                return cached
            }
        }

        val url = "https://api.quran.com/api/v4/chapter_recitations/$reciterId/$surahNumber?segments=true"
        val body = httpGetString(url) ?: return null
        val parsed = runCatching {
            parseSurahTimingJson(reciterId, surahNumber, body)
        }.getOrNull() ?: return null

        if (parsed.verseTimings.isNotEmpty()) {
            runCatching { cacheFile.writeText(body, Charsets.UTF_8) }
            return parsed
        }
        return null
    }

    private fun httpGetString(url: String): String? {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 13)")
                .get()
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                resp.body?.string()
            }
        } catch (e: Exception) {
            Log.w("QuranAyahTimingService", "HTTP fetch skipped ($url): ${e.message}")
            null
        }
    }

    private fun parseRecitersJson(jsonStr: String): List<RemoteReciterEntry> {
        val root = JSONObject(jsonStr)
        val arr = root.optJSONArray("reciters") ?: JSONArray()
        val list = ArrayList<RemoteReciterEntry>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optInt("id", -1)
            if (id <= 0) continue
            val name = obj.optString("name", "")
            val arName = obj.optString("arabic_name", "").ifBlank {
                obj.optJSONObject("translated_name")?.optString("name", "") ?: name
            }
            val style = when (val rawStyle = obj.opt("style")) {
                is JSONObject -> rawStyle.optString("name", "")
                is String -> rawStyle
                else -> ""
            }
            list.add(RemoteReciterEntry(id = id, name = name, arabicName = arName, style = style))
        }
        return list
    }

    private fun parseSurahTimingJson(reciterId: Int, surahNumber: Int, jsonStr: String): SurahAudioTiming? {
        val root = JSONObject(jsonStr)
        val audioFileObj = root.optJSONObject("audio_file") ?: return null
        val audioUrl = audioFileObj.optString("audio_url", "").trim()
        val timestampsArr = audioFileObj.optJSONArray("timestamps") ?: return null

        val verseTimings = ArrayList<VerseTiming>(timestampsArr.length())
        var maxEndMs = 0

        for (i in 0 until timestampsArr.length()) {
            val item = timestampsArr.optJSONObject(i) ?: continue
            val verseKey = item.optString("verse_key", "")
            val verseNum = verseKey.substringAfter(':', "").toIntOrNull()
                ?: item.optInt("verse_number", i + 1)
            val fromMs = item.optInt("timestamp_from", 0).coerceAtLeast(0)
            val toMs = item.optInt("timestamp_to", fromMs).coerceAtLeast(fromMs)
            if (toMs > maxEndMs) maxEndMs = toMs

            val segArr = item.optJSONArray("segments")
            val segments = if (segArr != null && segArr.length() > 0) {
                val parsedSegs = ArrayList<WordSegment>(segArr.length())
                for (j in 0 until segArr.length()) {
                    val seg = segArr.optJSONArray(j) ?: continue
                    if (seg.length() >= 3) {
                        val wordIdx = seg.optInt(0, -1)
                        val startMs = seg.optInt(seg.length() - 2, -1)
                        val endMs = seg.optInt(seg.length() - 1, -1)
                        if (wordIdx >= 1 && startMs >= 0 && endMs >= startMs) {
                            parsedSegs.add(WordSegment(wordIdx, startMs, endMs))
                        }
                    }
                }
                parsedSegs.sortedBy { it.startMs }
            } else {
                emptyList()
            }

            verseTimings.add(
                VerseTiming(
                    verseNumber = verseNum,
                    timestampFromMs = fromMs,
                    timestampToMs = toMs,
                    segments = segments
                )
            )
        }

        val sortedTimings = verseTimings.sortedBy { it.timestampFromMs }
        return SurahAudioTiming(
            reciterId = reciterId,
            surahNumber = surahNumber,
            audioUrl = audioUrl,
            totalDurationMs = maxEndMs,
            verseTimings = sortedTimings
        )
    }

    private fun tokenizeArabicName(raw: String): List<String> {
        val cleaned = raw
            .replace(Regex("[\\u064B-\\u065F\\u0670()]"), " ")
            .replace("أ", "ا")
            .replace("إ", "ا")
            .replace("آ", "ا")
            .replace("ٱ", "ا")
            .replace("ى", "ي")
            .replace("ة", "ه")
        return cleaned.split(Regex("\\s+"))
            .map { it.trim() }
            .filter { it.length >= 2 && it !in ARABIC_STOP_WORDS }
    }

    private fun tokenizeEnglishName(raw: String): List<String> {
        return raw.lowercase()
            .replace(Regex("[^a-z0-9]+"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 2 && it !in ENGLISH_STOP_WORDS }
    }

    private fun countFuzzyMatches(sourceTokens: List<String>, targetTokens: List<String>): Int {
        var count = 0
        for (src in sourceTokens) {
            if (targetTokens.any { tokensClose(src, it) }) {
                count++
            }
        }
        return count
    }

    private fun tokensClose(a: String, b: String): Boolean {
        if (a == b) return true
        val stripA = a.removePrefix("ال").removePrefix("al").removePrefix("el").removePrefix("as").removePrefix("ad")
        val stripB = b.removePrefix("ال").removePrefix("al").removePrefix("el").removePrefix("as").removePrefix("ad")
        if (stripA.isNotBlank() && stripA == stripB) return true
        if (stripA.length >= 4 && stripB.length >= 4) {
            if (stripA.contains(stripB) || stripB.contains(stripA)) return true
            if (levenshteinDistance(stripA, stripB) <= 1) return true
        }
        return false
    }

    private fun levenshteinDistance(s: String, t: String): Int {
        if (s == t) return 0
        if (s.isEmpty()) return t.length
        if (t.isEmpty()) return s.length
        val prev = IntArray(t.length + 1) { it }
        val curr = IntArray(t.length + 1)
        for (i in s.indices) {
            curr[0] = i + 1
            for (j in t.indices) {
                val cost = if (s[i] == t[j]) 0 else 1
                curr[j + 1] = minOf(curr[j] + 1, prev[j + 1] + 1, prev[j] + cost)
            }
            curr.copyInto(prev)
        }
        return prev[t.length]
    }

    companion object {
        private val ARABIC_STOP_WORDS = setOf("بن", "مرتل", "مجود", "معلم", "عن", "نافع", "عاصم", "ابي", "عمرو", "ورش", "قالون")
        private val ENGLISH_STOP_WORDS = setOf("bin", "ibn", "ibne", "murattal", "mujawwad", "warsh", "qalun", "duri", "susi")
    }
}
