package com.example.data.local

import android.content.Context
import com.example.data.models.HisnChapter
import com.example.data.models.HisnDhikrEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

data class HisnSyncState(
    val isSyncing: Boolean = false,
    val completed: Int = 0,
    val total: Int = HisnMuslimCatalog.allChapters.size,
    val statusMessageAr: String = ""
)

/**
 * Repository for the complete Hisn Al-Muslim book (132 official chapters)
 * sourced from https://www.hisnmuslim.com/api/ar/husn_ar.json with persistent
 * offline JSON caching and immediate built-in authentic fallback entries.
 */
class HisnMuslimRepository(
    context: Context,
    private val httpClient: OkHttpClient = defaultHttpClient()
) {
    private val cacheDir = File(context.applicationContext.filesDir, "hisn_muslim_cache").apply {
        if (!exists()) mkdirs()
    }
    private val indexCacheFile = File(cacheDir, "husn_ar_index.json")

    private val _chapters = MutableStateFlow<List<HisnChapter>>(emptyList())
    val chapters: StateFlow<List<HisnChapter>> = _chapters.asStateFlow()

    private val _cachedCount = MutableStateFlow(0)
    val cachedCount: StateFlow<Int> = _cachedCount.asStateFlow()

    private val _syncState = MutableStateFlow(HisnSyncState())
    val syncState: StateFlow<HisnSyncState> = _syncState.asStateFlow()

    private val memoryEntriesCache = mutableMapOf<Int, List<HisnDhikrEntry>>()

    init {
        refreshChapterStates()
    }

    private fun chapterCacheFile(chapterId: Int): File = File(cacheDir, "chapter_$chapterId.json")

    private fun refreshChapterStates() {
        val indexChapters = if (indexCacheFile.exists()) {
            try {
                parseIndexJson(indexCacheFile.readText(Charsets.UTF_8))
            } catch (_: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }

        val mergedBase = if (indexChapters.isNotEmpty()) {
            val byId = indexChapters.associateBy { it.id }
            val ordered = HisnMuslimCatalog.allChapters.map { fallback ->
                byId[fallback.id] ?: fallback
            }
            val extras = indexChapters.filter { c -> HisnMuslimCatalog.allChapters.none { it.id == c.id } }
            ordered + extras
        } else {
            HisnMuslimCatalog.allChapters
        }

        var cached = 0
        val enriched = mergedBase.map { ch ->
            val file = chapterCacheFile(ch.id)
            val isFileCached = file.exists() && file.length() > 10L
            if (isFileCached) cached++
            val builtInCount = HisnMuslimBuiltInItems.byChapter[ch.id]?.size ?: 0
            val count = when {
                memoryEntriesCache[ch.id] != null -> memoryEntriesCache[ch.id]!!.size
                isFileCached -> runCatching {
                    parseChapterJson(ch.id, file.readText(Charsets.UTF_8)).size
                }.getOrDefault(builtInCount)
                else -> builtInCount
            }
            ch.copy(
                isCached = isFileCached,
                itemCount = count
            )
        }
        _chapters.value = enriched
        _cachedCount.value = cached
    }

    /**
     * Returns immediately available offline entries (cached API JSON first, else built-in authentic items).
     */
    fun getOfflineEntries(chapterId: Int): List<HisnDhikrEntry> {
        memoryEntriesCache[chapterId]?.let { return it }
        val file = chapterCacheFile(chapterId)
        if (file.exists() && file.length() > 10L) {
            val parsed = runCatching {
                parseChapterJson(chapterId, file.readText(Charsets.UTF_8))
            }.getOrDefault(emptyList())
            if (parsed.isNotEmpty()) {
                memoryEntriesCache[chapterId] = parsed
                return parsed
            }
        }
        return HisnMuslimBuiltInItems.byChapter[chapterId].orEmpty()
    }

    /**
     * Loads a chapter's full adhkar list: checks memory/disk cache first, otherwise fetches
     * from the official Hisn Al-Muslim API and persists it locally for offline use.
     */
    suspend fun loadChapterEntries(
        chapter: HisnChapter,
        forceRefresh: Boolean = false
    ): Result<List<HisnDhikrEntry>> = withContext(Dispatchers.IO) {
        if (!forceRefresh) {
            val file = chapterCacheFile(chapter.id)
            if (file.exists() && file.length() > 10L) {
                val parsed = runCatching {
                    parseChapterJson(chapter.id, file.readText(Charsets.UTF_8))
                }.getOrDefault(emptyList())
                if (parsed.isNotEmpty()) {
                    memoryEntriesCache[chapter.id] = parsed
                    return@withContext Result.success(parsed)
                }
            }
        }

        val url = chapter.apiUrl.ifBlank { "https://www.hisnmuslim.com/api/ar/${chapter.id}.json" }
        val fetchResult = fetchUrlString(url)
        fetchResult.fold(
            onSuccess = { body ->
                val parsed = parseChapterJson(chapter.id, body)
                if (parsed.isNotEmpty()) {
                    runCatching { chapterCacheFile(chapter.id).writeText(body, Charsets.UTF_8) }
                    memoryEntriesCache[chapter.id] = parsed
                    refreshChapterStates()
                    Result.success(parsed)
                } else {
                    val fallback = HisnMuslimBuiltInItems.byChapter[chapter.id].orEmpty()
                    if (fallback.isNotEmpty()) Result.success(fallback)
                    else Result.failure(IllegalStateException("تعذر قراءة محتوى هذا الباب"))
                }
            },
            onFailure = { err ->
                val fallback = HisnMuslimBuiltInItems.byChapter[chapter.id].orEmpty()
                if (fallback.isNotEmpty()) Result.success(fallback)
                else Result.failure(err)
            }
        )
    }

    /**
     * Downloads the official index and all 132 chapters from hisnmuslim.com into offline cache.
     */
    suspend fun syncAllChapters(): Result<Int> = withContext(Dispatchers.IO) {
        if (_syncState.value.isSyncing) return@withContext Result.success(_cachedCount.value)
        _syncState.value = HisnSyncState(
            isSyncing = true,
            completed = 0,
            total = _chapters.value.size.coerceAtLeast(HisnMuslimCatalog.allChapters.size),
            statusMessageAr = "جارٍ تحديث فهرس حصن المسلم..."
        )

        val indexBody = fetchUrlString(HisnMuslimCatalog.OFFICIAL_INDEX_API_URL).getOrNull()
        if (!indexBody.isNullOrBlank()) {
            val parsedIndex = parseIndexJson(indexBody)
            if (parsedIndex.isNotEmpty()) {
                runCatching { indexCacheFile.writeText(indexBody, Charsets.UTF_8) }
                refreshChapterStates()
            }
        }

        val targetChapters = _chapters.value.ifEmpty { HisnMuslimCatalog.allChapters }
        val total = targetChapters.size
        val doneCounter = AtomicInteger(0)
        val successCounter = AtomicInteger(0)
        val semaphore = Semaphore(4)

        _syncState.value = HisnSyncState(
            isSyncing = true,
            completed = 0,
            total = total,
            statusMessageAr = "جارٍ تحميل أبواب حصن المسلم (0 / $total)..."
        )

        coroutineScope {
            targetChapters.map { ch ->
                async {
                    semaphore.withPermit {
                        val file = chapterCacheFile(ch.id)
                        val ok = if (file.exists() && file.length() > 10L) {
                            true
                        } else {
                            val res = fetchUrlString(ch.apiUrl)
                            res.fold(
                                onSuccess = { body ->
                                    val entries = parseChapterJson(ch.id, body)
                                    if (entries.isNotEmpty()) {
                                        runCatching { file.writeText(body, Charsets.UTF_8) }
                                        memoryEntriesCache[ch.id] = entries
                                        true
                                    } else false
                                },
                                onFailure = { false }
                            )
                        }
                        if (ok) successCounter.incrementAndGet()
                        val done = doneCounter.incrementAndGet()
                        if (done % 3 == 0 || done == total) {
                            _syncState.value = HisnSyncState(
                                isSyncing = true,
                                completed = done,
                                total = total,
                                statusMessageAr = "جارٍ تحميل حصن المسلم ($done / $total)..."
                            )
                        }
                    }
                }
            }.awaitAll()
        }

        refreshChapterStates()
        val finalCached = _cachedCount.value
        val message = if (finalCached >= total) {
            "تم تحميل جميع أبواب حصن المسلم ($finalCached / $total) للعمل بدون إنترنت"
        } else if (finalCached > 0) {
            "تم حفظ $finalCached من أصل $total باباً (يمكنك إعادة المحاولة لباقي الأبواب)"
        } else {
            "تعذر الاتصال بموقع حصن المسلم — تتوفر الأبواب المدمجة حالياً دون إنترنت"
        }
        _syncState.value = HisnSyncState(
            isSyncing = false,
            completed = finalCached,
            total = total,
            statusMessageAr = message
        )
        if (successCounter.get() > 0 || finalCached > 0) Result.success(finalCached)
        else Result.failure(IllegalStateException(message))
    }

    /**
     * Searches across all offline-available entries (cached chapters + built-in authentic entries).
     */
    fun searchEntries(query: String): List<Pair<HisnChapter, HisnDhikrEntry>> {
        val q = query.trim()
        if (q.isBlank()) return emptyList()
        val results = mutableListOf<Pair<HisnChapter, HisnDhikrEntry>>()
        _chapters.value.forEach { chapter ->
            val entries = getOfflineEntries(chapter.id)
            entries.forEach { entry ->
                if (entry.textAr.contains(q) ||
                    entry.referenceAr.contains(q) ||
                    entry.benefitAr.contains(q) ||
                    chapter.titleAr.contains(q)
                ) {
                    results.add(chapter to entry)
                }
            }
        }
        return results
    }

    private fun fetchUrlString(url: String): Result<String> = try {
        val safeUrl = url.replace("http://", "https://")
        val request = Request.Builder()
            .url(safeUrl)
            .header("Accept", "application/json")
            .build()
        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                Result.failure(IllegalStateException("HTTP ${response.code}"))
            } else {
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) Result.failure(IllegalStateException("Empty body"))
                else Result.success(body)
            }
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    companion object {
        private fun defaultHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        internal fun stripBom(raw: String): String = raw.trim().trimStart('\uFEFF')

        internal fun normalizeHttps(url: String): String =
            url.trim().replace("http://www.hisnmuslim.com", "https://www.hisnmuslim.com")
                .replace("http://hisnmuslim.com", "https://www.hisnmuslim.com")

        /**
         * Parses official Hisn Al-Muslim index JSON:
         * `{"العربية": [{"ID": 1, "TITLE": "...", "AUDIO_URL": "...", "TEXT": "..."}]}`
         * or a root JSON array with equivalent keys.
         */
        fun parseIndexJson(rawJson: String): List<HisnChapter> {
            val cleaned = stripBom(rawJson)
            if (cleaned.isBlank()) return emptyList()
            val array: JSONArray = when {
                cleaned.startsWith("[") -> JSONArray(cleaned)
                cleaned.startsWith("{") -> {
                    val obj = JSONObject(cleaned)
                    val firstArrayKey = obj.keys().asSequence().firstOrNull { key ->
                        obj.optJSONArray(key) != null
                    }
                    firstArrayKey?.let { obj.optJSONArray(it) } ?: JSONArray()
                }
                else -> return emptyList()
            }

            val result = mutableListOf<HisnChapter>()
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val id = item.optInt("ID", item.optInt("id", i + 1))
                val title = item.optString("TITLE", item.optString("title", "")).trim()
                if (title.isBlank()) continue
                val textApi = item.optString("TEXT", item.optString("text", "https://www.hisnmuslim.com/api/ar/$id.json"))
                val audioUrl = item.optString("AUDIO_URL", item.optString("audio_url", "https://www.hisnmuslim.com/audio/ar/$id.mp3"))
                result.add(
                    HisnChapter(
                        id = id,
                        titleAr = title,
                        group = HisnMuslimCatalog.groupForChapterId(id),
                        apiUrl = normalizeHttps(textApi),
                        audioUrl = normalizeHttps(audioUrl)
                    )
                )
            }
            return result
        }

        /**
         * Parses chapter JSON from official Hisn Al-Muslim API or common mirror formats.
         */
        fun parseChapterJson(chapterId: Int, rawJson: String): List<HisnDhikrEntry> {
            val cleaned = stripBom(rawJson)
            if (cleaned.isBlank()) return emptyList()
            var chapterTitle = ""
            val array: JSONArray = when {
                cleaned.startsWith("[") -> JSONArray(cleaned)
                cleaned.startsWith("{") -> {
                    val obj = JSONObject(cleaned)
                    chapterTitle = obj.optString("title", "").trim()
                    val preferred = obj.optJSONArray("array") ?: obj.optJSONArray("content")
                    if (preferred != null) {
                        preferred
                    } else {
                        val firstArrayKey = obj.keys().asSequence().firstOrNull { key ->
                            obj.optJSONArray(key) != null
                        }
                        if (firstArrayKey != null && chapterTitle.isBlank()) {
                            chapterTitle = firstArrayKey.trim()
                        }
                        firstArrayKey?.let { obj.optJSONArray(it) } ?: JSONArray()
                    }
                }
                else -> return emptyList()
            }

            val entries = mutableListOf<HisnDhikrEntry>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val itemId = obj.optInt("ID", obj.optInt("id", i + 1))
                val text = obj.optString(
                    "ARABIC_TEXT",
                    obj.optString(
                        "zekr",
                        obj.optString("text", obj.optString("LANGUAGE_ARABIC_TRANSLATED_TEXT", ""))
                    )
                ).trim()
                if (text.isBlank()) continue
                val repeat = obj.optInt("REPEAT", obj.optInt("repeat", obj.optInt("count", 1))).coerceAtLeast(1)
                val reference = obj.optString(
                    "REFERENCE",
                    obj.optString("footnote", obj.optString("bless", obj.optString("reference", "")))
                ).trim()
                val audio = obj.optString("AUDIO", obj.optString("audio", "")).trim()
                val benefit = if (reference.isNotBlank()) reference else chapterTitle
                entries.add(
                    HisnDhikrEntry(
                        id = "hisn_api_${chapterId}_$itemId",
                        chapterId = chapterId,
                        textAr = text,
                        repeatCount = repeat,
                        referenceAr = reference.ifBlank { "حصن المسلم" },
                        benefitAr = benefit,
                        audioUrl = if (audio.startsWith("http")) normalizeHttps(audio) else ""
                    )
                )
            }
            return entries
        }
    }
}
