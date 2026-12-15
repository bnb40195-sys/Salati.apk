package com.example.data.services

import android.content.Context
import android.util.Log
import com.example.data.local.QuranRiwayahsDataset
import com.example.data.models.AdhanAudioModel
import com.example.data.models.Qari
import com.example.data.models.ReaderVoicesCatalog
import com.example.data.models.Surah
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.concurrent.TimeUnit

data class OfflineAudioState(
    val downloadedSurahsByQari: Map<String, Set<Int>> = emptyMap(),
    val downloadedAyahsByFolder: Map<String, Int> = emptyMap(),
    val downloadedAdhanIds: Set<String> = emptySet(),
    val totalStorageBytes: Long = 0L,
    val isDownloading: Boolean = false,
    val activeDownloadLabel: String = "",
    val completedItemsCount: Int = 0,
    val totalItemsCount: Int = 0,
    val currentItemProgress: Float = 0f,
    val statusMessage: String? = null,
    val errorMessage: String? = null
) {
    val totalSurahFilesCount: Int
        get() = downloadedSurahsByQari.values.sumOf { it.size }

    val totalAyahFilesCount: Int
        get() = downloadedAyahsByFolder.values.sum()

    val overallProgress: Float
        get() = if (totalItemsCount <= 0) 0f else ((completedItemsCount + currentItemProgress) / totalItemsCount.toFloat()).coerceIn(0f, 1f)
}

/**
 * Manages downloading and playing offline Quran Surahs, EveryAyah reader clips, and Adhan audio
 * inside app-private storage (no broad storage permissions required).
 */
class OfflineAudioCacheManager(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val rootDir = File(context.filesDir, "offline_audio")
    private val surahsDir = File(rootDir, "surahs")
    private val ayahsDir = File(rootDir, "ayahs")
    private val adhanDir = File(rootDir, "adhan")

    private var downloadJob: Job? = null

    private val _state = MutableStateFlow(OfflineAudioState())
    val state: StateFlow<OfflineAudioState> = _state.asStateFlow()

    init {
        ensureDirectories()
        refreshIndex()
    }

    private fun ensureDirectories() {
        surahsDir.mkdirs()
        ayahsDir.mkdirs()
        adhanDir.mkdirs()
    }

    fun refreshIndex() {
        ensureDirectories()
        val surahsMap = mutableMapOf<String, MutableSet<Int>>()
        var totalBytes = 0L

        surahsDir.listFiles()?.filter { it.isDirectory }?.forEach { qariFolder ->
            val set = mutableSetOf<Int>()
            qariFolder.listFiles()?.filter { it.isFile && it.extension.equals("mp3", true) && it.length() > 1024L }?.forEach { file ->
                val num = file.nameWithoutExtension.toIntOrNull()
                if (num != null) {
                    set.add(num)
                    totalBytes += file.length()
                }
            }
            if (set.isNotEmpty()) {
                surahsMap[qariFolder.name] = set
            }
        }

        val ayahsMap = mutableMapOf<String, Int>()
        ayahsDir.listFiles()?.filter { it.isDirectory }?.forEach { voiceFolder ->
            val files = voiceFolder.listFiles()?.filter { it.isFile && it.extension.equals("mp3", true) && it.length() > 512L }.orEmpty()
            if (files.isNotEmpty()) {
                ayahsMap[voiceFolder.name] = files.size
                totalBytes += files.sumOf { it.length() }
            }
        }

        val adhanSet = mutableSetOf<String>()
        adhanDir.listFiles()?.filter { it.isFile && it.extension.equals("mp3", true) && it.length() > 1024L }?.forEach { file ->
            adhanSet.add(file.nameWithoutExtension)
            totalBytes += file.length()
        }

        _state.update {
            it.copy(
                downloadedSurahsByQari = surahsMap,
                downloadedAyahsByFolder = ayahsMap,
                downloadedAdhanIds = adhanSet,
                totalStorageBytes = totalBytes
            )
        }
    }

    fun getLocalSurahFile(qariId: String, surahNumber: Int): File? {
        val file = File(File(surahsDir, sanitizeSegment(qariId)), surahFileName(surahNumber))
        return file.takeIf { it.exists() && it.length() > 1024L }
    }

    fun isSurahDownloaded(qariId: String, surahNumber: Int): Boolean {
        return _state.value.downloadedSurahsByQari[sanitizeSegment(qariId)]?.contains(surahNumber) == true ||
            getLocalSurahFile(qariId, surahNumber) != null
    }

    fun getLocalAyahFile(folder: String, surahNumber: Int, ayahNumber: Int): File? {
        val file = File(File(ayahsDir, sanitizeFolderKey(folder)), ayahFileName(surahNumber, ayahNumber))
        return file.takeIf { it.exists() && it.length() > 512L }
    }

    fun getLocalAdhanFile(adhanId: String): File? {
        val file = File(adhanDir, "${sanitizeSegment(adhanId)}.mp3")
        return file.takeIf { it.exists() && it.length() > 1024L }
    }

    fun isAdhanDownloaded(adhanId: String): Boolean {
        return sanitizeSegment(adhanId) in _state.value.downloadedAdhanIds || getLocalAdhanFile(adhanId) != null
    }

    fun getVoiceDownloadedClipsCount(everyAyahFolder: String?): Int {
        if (everyAyahFolder.isNullOrBlank()) return 0
        return _state.value.downloadedAyahsByFolder[sanitizeFolderKey(everyAyahFolder)] ?: 0
    }

    fun resolveSurahSource(qariId: String, surahNumber: Int, remoteUrl: String): String {
        return getLocalSurahFile(qariId, surahNumber)?.absolutePath ?: remoteUrl
    }

    fun resolveAyahSource(folder: String, surahNumber: Int, ayahNumber: Int, remoteUrl: String): String {
        return getLocalAyahFile(folder, surahNumber, ayahNumber)?.absolutePath ?: remoteUrl
    }

    fun resolveAnyUrl(
        url: String,
        knownQaris: List<Qari> = QuranRiwayahsDataset.getAllDefaultQaris(),
        knownAdhans: List<AdhanAudioModel> = emptyList()
    ): String {
        val trimmed = url.trim()
        if (trimmed.startsWith("/") || trimmed.startsWith("file://") || trimmed.startsWith("content://") || trimmed.startsWith("android.resource://")) {
            return trimmed
        }

        // 1. Check EveryAyah pattern
        parseEveryAyahUrl(trimmed)?.let { (folder, surah, ayah) ->
            getLocalAyahFile(folder, surah, ayah)?.let { return it.absolutePath }
        }

        // 2. Check Adhan URL match
        knownAdhans.find { it.audioUrl.equals(trimmed, ignoreCase = true) }?.let { matched ->
            getLocalAdhanFile(matched.id)?.let { return it.absolutePath }
        }
        val adhanSlug = trimmed.substringAfterLast("/adhan/", "").substringBefore(".mp3")
        if (adhanSlug.isNotBlank()) {
            getLocalAdhanFile(adhanSlug)?.let { return it.absolutePath }
        }

        // 3. Check Qari Surah pattern (.../<001..114>.mp3)
        val surahMatch = SURAH_MP3_REGEX.find(trimmed)
        if (surahMatch != null) {
            val surahNum = surahMatch.groupValues[1].toIntOrNull()
            if (surahNum != null) {
                val base = trimmed.substringBeforeLast("/") + "/"
                knownQaris.filter { q ->
                    val qBase = q.serverUrl.trim().let { if (it.endsWith("/")) it else "$it/" }
                    base.equals(qBase, ignoreCase = true)
                }.forEach { matchedQari ->
                    getLocalSurahFile(matchedQari.id, surahNum)?.let { return it.absolutePath }
                }
                // Also scan cached qari folders by id prefix in URL
                knownQaris.forEach { q ->
                    if (isSurahDownloaded(q.id, surahNum) && trimmed.contains(q.serverUrl.trimEnd('/'), ignoreCase = true)) {
                        getLocalSurahFile(q.id, surahNum)?.let { return it.absolutePath }
                    }
                }
            }
        }

        return trimmed
    }

    fun downloadSingleSurah(
        qari: Qari,
        surah: Surah,
        urlProvider: suspend (Qari, Int) -> String
    ) {
        downloadSurahListForQari(
            qari = qari,
            surahNumbers = listOf(surah.number),
            label = "سورة ${surah.nameAr} - ${qari.nameAr}",
            urlProvider = urlProvider
        )
    }

    fun downloadSurahListForQari(
        qari: Qari,
        surahNumbers: List<Int>,
        label: String,
        urlProvider: suspend (Qari, Int) -> String
    ) {
        val distinctNumbers = surahNumbers.filter { it in 1..114 }.distinct()
        if (distinctNumbers.isEmpty()) return

        downloadJob?.cancel()
        downloadJob = scope.launch {
            _state.update {
                it.copy(
                    isDownloading = true,
                    activeDownloadLabel = label,
                    completedItemsCount = 0,
                    totalItemsCount = distinctNumbers.size,
                    currentItemProgress = 0f,
                    statusMessage = null,
                    errorMessage = null
                )
            }
            var successCount = 0
            var failCount = 0
            val targetDir = File(surahsDir, sanitizeSegment(qari.id)).apply { mkdirs() }

            try {
                distinctNumbers.forEachIndexed { idx, surahNum ->
                    if (!isActive) return@launch
                    val destFile = File(targetDir, surahFileName(surahNum))
                    if (destFile.exists() && destFile.length() > 1024L) {
                        successCount++
                    } else {
                        val remoteUrl = urlProvider(qari, surahNum)
                        val downloaded = downloadFileWithProgress(remoteUrl, destFile) { p ->
                            _state.update { st ->
                                st.copy(
                                    completedItemsCount = idx,
                                    currentItemProgress = p
                                )
                            }
                        }
                        if (downloaded) successCount++ else failCount++
                    }
                    _state.update {
                        it.copy(
                            completedItemsCount = idx + 1,
                            currentItemProgress = 0f
                        )
                    }
                    refreshIndex()
                }
                _state.update {
                    it.copy(
                        isDownloading = false,
                        activeDownloadLabel = "",
                        statusMessage = if (failCount == 0) {
                            "تم حفظ $successCount سورة للاستماع بدون نت (${qari.nameAr})"
                        } else {
                            "تم تحميل $successCount سورة وتعذر $failCount سورة (تحقق من الاتصال)"
                        },
                        errorMessage = if (successCount == 0 && failCount > 0) "تعذر التحميل، يرجى التأكد من توفر الإنترنت" else null
                    )
                }
            } catch (_: CancellationException) {
                _state.update {
                    it.copy(
                        isDownloading = false,
                        activeDownloadLabel = "",
                        statusMessage = "تم إيقاف التحميل"
                    )
                }
            } catch (e: Exception) {
                Log.e("OfflineAudioCache", "Error downloading surahs", e)
                _state.update {
                    it.copy(
                        isDownloading = false,
                        activeDownloadLabel = "",
                        errorMessage = "حدث خطأ أثناء التحميل: ${e.localizedMessage ?: "تعذر الاتصال"}"
                    )
                }
            }
        }
    }

    fun downloadSelectedSurahsForAllQaris(
        qaris: List<Qari>,
        surahNumbers: List<Int>,
        label: String,
        urlProvider: suspend (Qari, Int) -> String
    ) {
        val pairs = qaris.flatMap { q -> surahNumbers.filter { it in 1..114 }.map { s -> q to s } }
        if (pairs.isEmpty()) return

        downloadJob?.cancel()
        downloadJob = scope.launch {
            _state.update {
                it.copy(
                    isDownloading = true,
                    activeDownloadLabel = label,
                    completedItemsCount = 0,
                    totalItemsCount = pairs.size,
                    currentItemProgress = 0f,
                    statusMessage = null,
                    errorMessage = null
                )
            }
            var successCount = 0
            var failCount = 0

            try {
                pairs.forEachIndexed { idx, (qari, surahNum) ->
                    if (!isActive) return@launch
                    val targetDir = File(surahsDir, sanitizeSegment(qari.id)).apply { mkdirs() }
                    val destFile = File(targetDir, surahFileName(surahNum))
                    _state.update {
                        it.copy(activeDownloadLabel = "$label • ${qari.nameAr} (سورة $surahNum)")
                    }
                    if (destFile.exists() && destFile.length() > 1024L) {
                        successCount++
                    } else {
                        val remoteUrl = urlProvider(qari, surahNum)
                        val ok = downloadFileWithProgress(remoteUrl, destFile) { p ->
                            _state.update { st -> st.copy(completedItemsCount = idx, currentItemProgress = p) }
                        }
                        if (ok) successCount++ else failCount++
                    }
                    _state.update { it.copy(completedItemsCount = idx + 1, currentItemProgress = 0f) }
                    if (idx % 3 == 2 || idx == pairs.lastIndex) {
                        refreshIndex()
                    }
                }
                refreshIndex()
                _state.update {
                    it.copy(
                        isDownloading = false,
                        activeDownloadLabel = "",
                        statusMessage = "اكتمل حفظ $successCount ملف تلاوة بدون نت لجميع القراء",
                        errorMessage = if (successCount == 0 && failCount > 0) "تعذر التحميل، تحقق من توفر الإنترنت" else null
                    )
                }
            } catch (_: CancellationException) {
                refreshIndex()
                _state.update {
                    it.copy(isDownloading = false, activeDownloadLabel = "", statusMessage = "تم إيقاف التحميل")
                }
            }
        }
    }

    fun downloadEssentialAyahsForVoice(voiceId: String) {
        val voice = ReaderVoicesCatalog.getVoiceById(voiceId)
        val folder = voice.everyAyahFolder ?: return
        downloadAyahFoldersBatch(listOf(voice.nameAr to folder), label = "مقاطع الآيات - ${voice.shortChipNameAr}")
    }

    fun downloadEssentialAyahsForAllVoices() {
        val targets = ReaderVoicesCatalog.voices
            .filter { it.supportsQuran }
            .mapNotNull { v -> v.everyAyahFolder?.let { folder -> v.shortChipNameAr to folder } }
            .distinctBy { it.second }
        downloadAyahFoldersBatch(targets, label = "آيات الأذكار والرقية لجميع القراء")
    }

    private fun downloadAyahFoldersBatch(folderTargets: List<Pair<String, String>>, label: String) {
        if (folderTargets.isEmpty()) return
        val coreAyahs = ESSENTIAL_ATHKAR_AYAHS
        val tasks = folderTargets.flatMap { (name, folder) ->
            coreAyahs.map { (s, a) -> Triple(name, folder, s to a) }
        }

        downloadJob?.cancel()
        downloadJob = scope.launch {
            _state.update {
                it.copy(
                    isDownloading = true,
                    activeDownloadLabel = label,
                    completedItemsCount = 0,
                    totalItemsCount = tasks.size,
                    currentItemProgress = 0f,
                    statusMessage = null,
                    errorMessage = null
                )
            }
            var successCount = 0
            var failCount = 0

            try {
                tasks.forEachIndexed { idx, (voiceName, folder, ayahPair) ->
                    if (!isActive) return@launch
                    val (surahNum, ayahNum) = ayahPair
                    val targetDir = File(ayahsDir, sanitizeFolderKey(folder)).apply { mkdirs() }
                    val destFile = File(targetDir, ayahFileName(surahNum, ayahNum))
                    _state.update {
                        it.copy(activeDownloadLabel = "$voiceName ($surahNum:$ayahNum)")
                    }
                    if (destFile.exists() && destFile.length() > 512L) {
                        successCount++
                    } else {
                        val surah3 = String.format(Locale.US, "%03d", surahNum)
                        val ayah3 = String.format(Locale.US, "%03d", ayahNum)
                        val url = "https://everyayah.com/data/$folder/$surah3$ayah3.mp3"
                        val ok = downloadFileWithProgress(url, destFile) { p ->
                            _state.update { st -> st.copy(completedItemsCount = idx, currentItemProgress = p) }
                        }
                        if (ok) successCount++ else failCount++
                    }
                    _state.update { it.copy(completedItemsCount = idx + 1, currentItemProgress = 0f) }
                    if (idx % 5 == 4 || idx == tasks.lastIndex) {
                        refreshIndex()
                    }
                }
                refreshIndex()
                _state.update {
                    it.copy(
                        isDownloading = false,
                        activeDownloadLabel = "",
                        statusMessage = if (failCount == 0) {
                            "تم تحميل جميع آيات الأذكار والرقية ($successCount مقطع) للعمل بدون نت"
                        } else {
                            "تم حفظ $successCount مقطعاً بدون نت وتعذر $failCount"
                        },
                        errorMessage = if (successCount == 0 && failCount > 0) "تعذر التحميل، تحقق من اتصال الإنترنت" else null
                    )
                }
            } catch (_: CancellationException) {
                refreshIndex()
                _state.update { it.copy(isDownloading = false, activeDownloadLabel = "", statusMessage = "تم إيقاف التحميل") }
            }
        }
    }

    fun downloadSingleAdhan(adhan: AdhanAudioModel) {
        downloadAllAdhans(listOf(adhan))
    }

    fun downloadAllAdhans(adhans: List<AdhanAudioModel>) {
        val downloadable = adhans.filter { it.audioUrl.startsWith("http", ignoreCase = true) }
        if (downloadable.isEmpty()) return

        downloadJob?.cancel()
        downloadJob = scope.launch {
            _state.update {
                it.copy(
                    isDownloading = true,
                    activeDownloadLabel = "تحميل أصوات الأذان بدون نت",
                    completedItemsCount = 0,
                    totalItemsCount = downloadable.size,
                    currentItemProgress = 0f,
                    statusMessage = null,
                    errorMessage = null
                )
            }
            var successCount = 0
            var failCount = 0

            try {
                downloadable.forEachIndexed { idx, adhan ->
                    if (!isActive) return@launch
                    val destFile = File(adhanDir, "${sanitizeSegment(adhan.id)}.mp3")
                    _state.update { it.copy(activeDownloadLabel = adhan.nameAr) }
                    if (destFile.exists() && destFile.length() > 1024L) {
                        successCount++
                    } else {
                        val ok = downloadFileWithProgress(adhan.audioUrl, destFile) { p ->
                            _state.update { st -> st.copy(completedItemsCount = idx, currentItemProgress = p) }
                        }
                        if (ok) successCount++ else failCount++
                    }
                    _state.update { it.copy(completedItemsCount = idx + 1, currentItemProgress = 0f) }
                    refreshIndex()
                }
                _state.update {
                    it.copy(
                        isDownloading = false,
                        activeDownloadLabel = "",
                        statusMessage = if (failCount == 0) {
                            "تم حفظ $successCount أذاناً للعمل بدون نت"
                        } else {
                            "تم حفظ $successCount أذاناً وتعذر $failCount"
                        },
                        errorMessage = if (successCount == 0 && failCount > 0) "تعذر تحميل الأذان، تحقق من الإنترنت" else null
                    )
                }
            } catch (_: CancellationException) {
                refreshIndex()
                _state.update { it.copy(isDownloading = false, activeDownloadLabel = "", statusMessage = "تم إيقاف التحميل") }
            }
        }
    }

    fun cancelDownload() {
        downloadJob?.cancel()
        downloadJob = null
        _state.update { it.copy(isDownloading = false, activeDownloadLabel = "", currentItemProgress = 0f) }
    }

    fun deleteSurah(qariId: String, surahNumber: Int) {
        getLocalSurahFile(qariId, surahNumber)?.delete()
        refreshIndex()
    }

    fun deleteQariDownloads(qariId: String) {
        File(surahsDir, sanitizeSegment(qariId)).deleteRecursively()
        refreshIndex()
        _state.update { it.copy(statusMessage = "تم حذف تحميلات القارئ") }
    }

    fun deleteAdhanDownload(adhanId: String) {
        getLocalAdhanFile(adhanId)?.delete()
        refreshIndex()
    }

    fun clearAllDownloads() {
        cancelDownload()
        rootDir.deleteRecursively()
        ensureDirectories()
        refreshIndex()
        _state.update { it.copy(statusMessage = "تم مسح جميع الملفات الصوتية المحفوظة") }
    }

    fun clearMessages() {
        _state.update { it.copy(statusMessage = null, errorMessage = null) }
    }

    private fun downloadFileWithProgress(
        url: String,
        destFile: File,
        onProgress: (Float) -> Unit
    ): Boolean {
        val partFile = File(destFile.parentFile, "${destFile.name}.part")
        return try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36")
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return false
                val body = response.body ?: return false
                val totalLength = body.contentLength()
                destFile.parentFile?.mkdirs()

                body.byteStream().use { input ->
                    FileOutputStream(partFile).use { output ->
                        val buffer = ByteArray(8 * 1024)
                        var bytesReadTotal = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            bytesReadTotal += read
                            if (totalLength > 0L) {
                                onProgress((bytesReadTotal.toFloat() / totalLength.toFloat()).coerceIn(0f, 1f))
                            }
                        }
                        output.flush()
                    }
                }
                if (partFile.exists() && partFile.length() > 512L) {
                    if (destFile.exists()) destFile.delete()
                    val renamed = partFile.renameTo(destFile)
                    if (!renamed) {
                        partFile.copyTo(destFile, overwrite = true)
                        partFile.delete()
                    }
                    true
                } else {
                    partFile.delete()
                    false
                }
            }
        } catch (e: Exception) {
            partFile.delete()
            Log.w("OfflineAudioCache", "Failed download: $url (${e.message})")
            false
        }
    }

    companion object {
        private val SURAH_MP3_REGEX = Regex("/(\\d{3})\\.mp3(?:\\?.*)?$", RegexOption.IGNORE_CASE)
        private val EVERY_AYAH_REGEX = Regex("everyayah\\.com/data/(.+)/(\\d{3})(\\d{3})\\.mp3", RegexOption.IGNORE_CASE)

        val SHORT_SURAH_NUMBERS: List<Int> = listOf(1) + (78..114).toList()
        val FULL_QURAN_NUMBERS: List<Int> = (1..114).toList()

        // Core Athkar & Ruqyah ayahs: Al-Fatihah (1:1..7), Ayat Al-Kursi (2:255), Al-Baqarah end (2:285..286), Al-Ikhlas, Al-Falaq, An-Nas
        val ESSENTIAL_ATHKAR_AYAHS: List<Pair<Int, Int>> = buildList {
            (1..7).forEach { add(1 to it) }
            add(2 to 255)
            add(2 to 285)
            add(2 to 286)
            (1..4).forEach { add(112 to it) }
            (1..5).forEach { add(113 to it) }
            (1..6).forEach { add(114 to it) }
        }

        fun surahFileName(surahNumber: Int): String = String.format(Locale.US, "%03d.mp3", surahNumber)

        fun ayahFileName(surahNumber: Int, ayahNumber: Int): String =
            String.format(Locale.US, "%03d%03d.mp3", surahNumber, ayahNumber)

        fun sanitizeSegment(raw: String): String =
            raw.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_")

        fun sanitizeFolderKey(folder: String): String =
            folder.trim().replace("/", "_").replace(Regex("[^a-zA-Z0-9_-]"), "_")

        fun parseEveryAyahUrl(url: String): Triple<String, Int, Int>? {
            val match = EVERY_AYAH_REGEX.find(url) ?: return null
            val folder = match.groupValues[1].trimEnd('/')
            val surah = match.groupValues[2].toIntOrNull() ?: return null
            val ayah = match.groupValues[3].toIntOrNull() ?: return null
            return Triple(folder, surah, ayah)
        }

        fun formatStorageSize(bytes: Long): String {
            return when {
                bytes <= 0L -> "0 م.ب"
                bytes < 1024L * 1024L -> String.format(Locale.US, "%.0f ك.ب", bytes / 1024.0)
                else -> String.format(Locale.US, "%.1f م.ب", bytes / (1024.0 * 1024.0))
            }
        }
    }
}
