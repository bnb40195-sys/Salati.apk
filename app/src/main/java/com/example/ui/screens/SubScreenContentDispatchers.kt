package com.example.ui.screens

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.SubScreen
import com.example.data.models.AppManagers
import com.example.data.models.CityLocation
import com.example.data.models.DayPrayerTimes
import com.example.data.models.HijriDate
import com.example.data.models.PrayerType
import com.example.data.services.MonthlyPrayerCalculator
import com.example.data.services.WeatherInfo
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
internal fun DispatchUnifiedQuranSunnahScreen(
    managers: AppManagers,
    onNavigateSubScreen: (SubScreen?) -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val appPreferences = managers.appPreferences
    val repository = managers.repository
    val customContentManager = managers.customContentManager
    val audioPlayerManager = managers.audioPlayerManager
    val smartVoiceManager = managers.smartVoiceManager

    val selectedRiwayahId by appPreferences.selectedRiwayahId.collectAsStateWithLifecycle()
    val selectedQariId by appPreferences.selectedQariId.collectAsStateWithLifecycle()
    val playbackState by audioPlayerManager.playbackState.collectAsStateWithLifecycle()
    val lastReadSurah by appPreferences.lastReadSurah.collectAsStateWithLifecycle()
    val bookmarkSurah by appPreferences.bookmarkSurah.collectAsStateWithLifecycle()
    val bookmarkAyah by appPreferences.bookmarkAyah.collectAsStateWithLifecycle()
    val bookmarkSurahName by appPreferences.bookmarkSurahName.collectAsStateWithLifecycle()
    val bookmarkAyahText by appPreferences.bookmarkAyahText.collectAsStateWithLifecycle()
    val hasActiveBookmark by appPreferences.hasActiveBookmark.collectAsStateWithLifecycle()
    val selectedTranslationLang by appPreferences.selectedTranslationLang.collectAsStateWithLifecycle()
    val isTranslationVisible by appPreferences.isTranslationVisible.collectAsStateWithLifecycle()
    val quranFontSize by appPreferences.quranFontSize.collectAsStateWithLifecycle()
    val isSmartSpeaking by smartVoiceManager.isSpeaking.collectAsStateWithLifecycle()
    val digitType by appPreferences.digitType.collectAsStateWithLifecycle()
    val quranReaderMode by appPreferences.quranReaderMode.collectAsStateWithLifecycle()
    val managedQaris by customContentManager.qaris.collectAsStateWithLifecycle()
    val managedHadiths by customContentManager.sunnahHadiths.collectAsStateWithLifecycle()

    val activeRiwayahQaris = remember(selectedRiwayahId, managedQaris) {
        val filtered = managedQaris.filter { q ->
            q.riwayahId.equals(selectedRiwayahId, ignoreCase = true) ||
                q.riwayahId.equals("all", ignoreCase = true)
        }
        filtered.ifEmpty { managedQaris.ifEmpty { repository.getQaris() } }
    }
    val currentQari = remember(managedQaris, activeRiwayahQaris, selectedQariId) {
        managedQaris.find { it.id == selectedQariId }
            ?: activeRiwayahQaris.firstOrNull()
            ?: repository.getQaris().first()
    }

    UnifiedQuranSunnahScreen(
        surahs = repository.getSurahs(),
        qaris = activeRiwayahQaris,
        selectedQari = currentQari,
        playbackState = playbackState,
        lastReadSurahNumber = lastReadSurah,
        onSelectQari = { qari -> appPreferences.setSelectedQariId(qari.id) },
        onPlaySurah = { surah, qari ->
            scope.launch {
                val localFile = managers.offlineAudioCacheManager.getLocalSurahFile(qari.id, surah.number)
                if (localFile != null) {
                    audioPlayerManager.playAudio(
                        url = localFile.absolutePath,
                        title = "سورة ${surah.nameAr}",
                        subtitle = "${qari.nameAr} • بدون نت ✓",
                        surahNumber = surah.number,
                        qariId = qari.id,
                        qari = qari
                    )
                } else {
                    val audioUrl = repository.resolveQariSurahAudioUrl(qari, surah.number)
                    val fallbackUrls = com.example.data.local.QuranRiwayahsDataset.getFallbackSurahUrls(qari, surah.number)
                    val everyAyahBase = com.example.data.local.QuranRiwayahsDataset.getEveryAyahBaseUrl(qari.id)
                    audioPlayerManager.playAudio(
                        url = audioUrl,
                        title = "سورة ${surah.nameAr}",
                        subtitle = qari.nameAr,
                        surahNumber = surah.number,
                        qariId = qari.id,
                        fallbackUrls = fallbackUrls,
                        everyAyahBaseUrl = everyAyahBase,
                        totalAyahs = surah.versesCount,
                        qari = qari,
                        onFallback = {
                            audioPlayerManager.reportOfflineSurahUnavailable(surah, qari)
                        }
                    )
                }
            }
        },
        onTogglePlayPause = { audioPlayerManager.togglePlayPause() },
        onStopAudio = { audioPlayerManager.stopAudio() },
        onCycleAudioSpeed = { audioPlayerManager.cycleSpeed() },
        onToggleAudioLoop = { audioPlayerManager.toggleLoop() },
        onSeekAudioTo = { audioPlayerManager.seekTo(it) },
        onLoadAyahs = { num -> repository.getSurahAyahs(num) },
        onSaveLastRead = { surah, ayah -> appPreferences.setLastRead(surah, ayah) },
        bookmarkSurahNumber = bookmarkSurah,
        bookmarkAyahNumber = bookmarkAyah,
        bookmarkSurahName = bookmarkSurahName,
        bookmarkAyahText = bookmarkAyahText,
        hasActiveBookmark = hasActiveBookmark,
        onSaveBookmark = { sNum, sName, aNum, aText ->
            appPreferences.setBookmark(sNum, sName, aNum, aText)
        },
        onClearBookmark = { appPreferences.clearBookmark() },
        selectedRiwayahId = selectedRiwayahId,
        onSelectRiwayah = { riwayahId ->
            appPreferences.setSelectedRiwayahId(riwayahId)
            val qarisForRiwayah = managedQaris.filter {
                it.riwayahId.equals(riwayahId, ignoreCase = true) || it.riwayahId.equals("all", ignoreCase = true)
            }
            if (qarisForRiwayah.isNotEmpty()) {
                appPreferences.setSelectedQariId(qarisForRiwayah.first().id)
            }
        },
        selectedTranslationLang = selectedTranslationLang,
        isTranslationVisible = isTranslationVisible,
        onSelectTranslationLang = { appPreferences.setSelectedTranslationLang(it) },
        onToggleTranslationVisibility = { appPreferences.setTranslationVisible(it) },
        savedFontSize = quranFontSize,
        onUpdateFontSize = { appPreferences.setQuranFontSize(it) },
        digitType = digitType,
        quranReaderMode = quranReaderMode,
        onUpdateQuranReaderMode = { appPreferences.setQuranReaderMode(it) },
        hadiths = managedHadiths,
        onSpeakHadith = { smartVoiceManager.speakWithVoice(it, appPreferences.readerVoiceId.value) },
        onStopSpeaking = { smartVoiceManager.stop() },
        isSpeaking = isSmartSpeaking,
        allQaris = managedQaris,
        onOpenDrawer = onOpenDrawer,
        onBack = { onNavigateSubScreen(null) },
        onSearchAyahs = { query -> repository.searchAyahsAcrossQuran(query) },
        appPreferences = appPreferences,
        readerController = managers.backgroundReaderController,
        modifier = modifier
    )
}

@Composable
internal fun DispatchContentAndToolsSubScreen(
    currentSubScreen: SubScreen,
    managers: AppManagers,
    selectedCity: CityLocation,
    prayerTimes: DayPrayerTimes?,
    hijriDate: HijriDate,
    weatherInfo: WeatherInfo,
    initialAthkarCat: String,
    athkarOpenNonce: Long = 0L,
    onUpdateInitialAthkarCat: (String) -> Unit,
    onOpenAthkarCategoryDirectly: (String) -> Unit = { cat ->
        onUpdateInitialAthkarCat(cat)
    },
    initialStoriesTab: Int,
    initialPillarsTab: Int,
    onNavigateSubScreen: (SubScreen?) -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appPreferences = managers.appPreferences
    val repository = managers.repository
    val customContentManager = managers.customContentManager
    val smartVoiceManager = managers.smartVoiceManager

    when (currentSubScreen) {
        SubScreen.SUNNAH_HADITH -> {
            val isSmartSpeaking by smartVoiceManager.isSpeaking.collectAsStateWithLifecycle()
            val managedHadiths by customContentManager.sunnahHadiths.collectAsStateWithLifecycle()
            SunnahScreen(
                hadiths = managedHadiths,
                onSpeakHadith = { smartVoiceManager.speakWithVoice(it, appPreferences.readerVoiceId.value) },
                onStopSpeaking = { smartVoiceManager.stop() },
                isSpeaking = isSmartSpeaking,
                onBack = { onNavigateSubScreen(null) },
                appPreferences = appPreferences,
                readerController = managers.backgroundReaderController,
                modifier = modifier
            )
        }

        SubScreen.MONTHLY_CALENDAR -> {
            val calcMethod by appPreferences.calculationMethod.collectAsStateWithLifecycle()
            val juristicMethod by appPreferences.juristicMethod.collectAsStateWithLifecycle()
            val prayerOffsets by appPreferences.prayerOffsets.collectAsStateWithLifecycle()
            val digitType by appPreferences.digitType.collectAsStateWithLifecycle()
            val hijriCalendarType by appPreferences.hijriCalendarType.collectAsStateWithLifecycle()
            val hijriAdjustmentDays by appPreferences.hijriAdjustmentDays.collectAsStateWithLifecycle()
            val fridayFirstAdhan by appPreferences.fridayFirstAdhan.collectAsStateWithLifecycle()
            val fridayFirstTimeMode by appPreferences.fridayFirstTimeMode.collectAsStateWithLifecycle()
            val fridayFirstMinutesAfterDhuhr by appPreferences.fridayFirstAdhanMinutesAfterDhuhr.collectAsStateWithLifecycle()
            val fridayFirstAdhanTime by appPreferences.fridayFirstAdhanTime.collectAsStateWithLifecycle()
            val cal = Calendar.getInstance()
            val monthTimes = remember(selectedCity, calcMethod, juristicMethod, prayerOffsets) {
                MonthlyPrayerCalculator.generateMonthPrayerTimes(
                    city = selectedCity,
                    year = cal.get(Calendar.YEAR),
                    month = cal.get(Calendar.MONTH) + 1,
                    method = calcMethod,
                    juristic = juristicMethod,
                    offsets = prayerOffsets
                )
            }
            MonthlyCalendarScreen(
                selectedCity = selectedCity,
                monthPrayerTimes = monthTimes,
                hijriEvents = repository.getHijriEvents(),
                digitType = digitType,
                calcMethod = calcMethod,
                hijriCalendarType = hijriCalendarType,
                hijriAdjustmentDays = hijriAdjustmentDays,
                fridayFirstAdhanEnabled = fridayFirstAdhan,
                fridayFirstTimeMode = fridayFirstTimeMode,
                fridayFirstMinutesAfterDhuhr = fridayFirstMinutesAfterDhuhr,
                fridayFirstAdhanTime = fridayFirstAdhanTime,
                onBack = { onNavigateSubScreen(null) },
                onOpenDrawer = onOpenDrawer,
                modifier = modifier
            )
        }

        SubScreen.WIDGETS_STUDIO -> {
            val widgetConfig by appPreferences.widgetConfig.collectAsStateWithLifecycle()
            val widgetConfigsMap by appPreferences.widgetConfigsMap.collectAsStateWithLifecycle()
            WidgetsPreviewScreen(
                selectedCity = selectedCity,
                prayerTimes = prayerTimes,
                hijriDate = hijriDate,
                initialConfig = widgetConfig,
                configsMap = widgetConfigsMap,
                temperatureDisplay = "${weatherInfo.temperatureC.toInt()}°C",
                onSaveFullConfig = { appPreferences.saveFullWidgetConfig(it) },
                onResetConfig = { appPreferences.resetWidgetConfig() },
                onSaveConfigForSlot = { slot, cfg -> appPreferences.saveWidgetConfigForSlot(slot, cfg) },
                onResetConfigForSlot = { slot -> appPreferences.resetWidgetConfigForSlot(slot) },
                onBack = { onNavigateSubScreen(null) },
                modifier = modifier
            )
        }

        SubScreen.PRAYER_ADJUSTMENT -> {
            val prayerOffsets by appPreferences.prayerOffsets.collectAsStateWithLifecycle()
            val salawatInterval by appPreferences.salawatIntervalMinutes.collectAsStateWithLifecycle()
            val salawatSoundType by appPreferences.salawatSoundType.collectAsStateWithLifecycle()
            val prePrayerMinsBefore by appPreferences.prePrayerMinutesBefore.collectAsStateWithLifecycle()
            val prePrayerSoundType by appPreferences.prePrayerSoundType.collectAsStateWithLifecycle()
            val prePrayerBigMsg by appPreferences.prePrayerBigMessage.collectAsStateWithLifecycle()
            val adhanAudiosList by customContentManager.adhanAudios.collectAsStateWithLifecycle()

            PrayerAdjustmentScreen(
                selectedCity = selectedCity,
                prayerTimes = prayerTimes,
                prayerOffsets = prayerOffsets,
                salawatIntervalMinutes = salawatInterval,
                salawatSoundType = salawatSoundType,
                prePrayerMinutesBefore = prePrayerMinsBefore,
                prePrayerSoundType = prePrayerSoundType,
                prePrayerBigMessage = prePrayerBigMsg,
                adhanAudiosList = adhanAudiosList,
                onSetOffset = { type, off -> appPreferences.setPrayerOffset(type, off) },
                onResetOffsets = { PrayerType.values().forEach { appPreferences.setPrayerOffset(it, 0) } },
                onUpdateSalawatInterval = { appPreferences.setSalawatInterval(it) },
                onUpdateSalawatSoundType = { appPreferences.setSalawatSoundType(it) },
                onAddCustomSalawatSound = { name, desc, url ->
                    customContentManager.addCustomSoundAndReturn(name, desc, url, "salawat").id
                },
                onUpdateCustomSound = { id, name, desc, url, cat ->
                    customContentManager.updateSound(id, name, desc, url, cat)
                },
                onDeleteCustomSound = { id ->
                    customContentManager.deleteSound(id)
                },
                onUpdatePrePrayerSettings = { en, mins, sound ->
                    appPreferences.setPrePrayerSettings(en, mins, "إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا ۝ صدق الله العظيم")
                    appPreferences.setPrePrayerSoundType(sound)
                },
                onPlayPrePrayerTest = { smartVoiceManager.playPrePrayerReminder(it) },
                onPlaySalawatTest = { soundId ->
                    val customUrl = adhanAudiosList.find { it.id == soundId }?.audioUrl?.takeIf {
                        soundId.startsWith("custom_snd_") || !it.startsWith("android.resource://")
                    }
                    smartVoiceManager.playSalawatReminder(soundId, customUrl)
                },
                onStopSalawatTest = { smartVoiceManager.stop() },
                onOpenPostPrayerAthkar = {
                    onOpenAthkarCategoryDirectly("post_prayer")
                },
                onBack = { onNavigateSubScreen(null) },
                modifier = modifier
            )
        }

        SubScreen.ATHKAR_DUAS, SubScreen.HAJJ_UMRAH -> {
            val digitType by appPreferences.digitType.collectAsStateWithLifecycle()
            val hajjReadSteps by appPreferences.hajjReadSteps.collectAsStateWithLifecycle()
            val umrahReadSteps by appPreferences.umrahReadSteps.collectAsStateWithLifecycle()
            val lastHajjStep by appPreferences.lastHajjStep.collectAsStateWithLifecycle()
            val lastUmrahStep by appPreferences.lastUmrahStep.collectAsStateWithLifecycle()
            val lastGuideType by appPreferences.lastGuideType.collectAsStateWithLifecycle()
            val adhkarList by customContentManager.adhkarItems.collectAsStateWithLifecycle()
            AthkarDuasScreen(
                adhkarList = adhkarList,
                initialCategory = if (currentSubScreen == SubScreen.HAJJ_UMRAH) "hajj_umrah" else initialAthkarCat,
                openCategoryDirectly = athkarOpenNonce > 0L && currentSubScreen != SubScreen.HAJJ_UMRAH,
                categoryOpenNonce = if (currentSubScreen == SubScreen.HAJJ_UMRAH) 0L else athkarOpenNonce,
                digitType = digitType,
                hajjReadSteps = hajjReadSteps,
                umrahReadSteps = umrahReadSteps,
                lastHajjStep = lastHajjStep,
                lastUmrahStep = lastUmrahStep,
                lastGuideType = lastGuideType,
                onMarkHajjStepRead = { appPreferences.markHajjStepRead(it) },
                onMarkUmrahStepRead = { appPreferences.markUmrahStepRead(it) },
                onSpeakDhikr = { smartVoiceManager.speakWithVoice(it, appPreferences.readerVoiceId.value) },
                onStopSpeaking = { smartVoiceManager.stop() },
                onBack = { onNavigateSubScreen(null) },
                appPreferences = appPreferences,
                readerController = managers.backgroundReaderController,
                smartVoiceManager = smartVoiceManager,
                audioPlayerManager = managers.audioPlayerManager,
                modifier = modifier
            )
        }

        SubScreen.UNIFIED_INVENTIONS_BATTLES -> {
            val digitType by appPreferences.digitType.collectAsStateWithLifecycle()
            val battlesList by customContentManager.battles.collectAsStateWithLifecycle()
            val conquestsList by customContentManager.majorConquests.collectAsStateWithLifecycle()
            val sarayaList by customContentManager.majorSaraya.collectAsStateWithLifecycle()
            val inventionsList by customContentManager.inventions.collectAsStateWithLifecycle()
            UnifiedInventionsBattlesScreen(
                battles = battlesList,
                majorConquests = conquestsList,
                majorSaraya = sarayaList,
                inventions = inventionsList,
                digitType = digitType,
                appPreferences = appPreferences,
                readerController = managers.backgroundReaderController,
                onBack = { onNavigateSubScreen(null) },
                modifier = modifier
            )
        }

        SubScreen.UNIFIED_PROPHETS_TAWBAH -> {
            val prophetStoriesList by customContentManager.prophetStories.collectAsStateWithLifecycle()
            val tawbahStoriesList by customContentManager.tawbahStories.collectAsStateWithLifecycle()
            val sahabaStoriesList by customContentManager.sahabaStories.collectAsStateWithLifecycle()
            val quranStoriesList by customContentManager.quranStories.collectAsStateWithLifecycle()
            val digitType by appPreferences.digitType.collectAsStateWithLifecycle()

            UnifiedProphetsTawbahScreen(
                prophets = prophetStoriesList,
                tawbahStories = tawbahStoriesList,
                sahabaStories = sahabaStoriesList,
                quranStories = quranStoriesList,
                initialTab = initialStoriesTab,
                digitType = digitType,
                onBack = { onNavigateSubScreen(null) },
                onOpenDrawer = onOpenDrawer,
                onOpenCreatorStudio = { if (appPreferences.isDeveloperUnlocked.value) onNavigateSubScreen(SubScreen.CREATOR_STUDIO) },
                onSpeakText = { smartVoiceManager.speakWithVoice(it, appPreferences.readerVoiceId.value) },
                onStopSpeaking = { smartVoiceManager.stop() },
                onAddProphetStory = { name, title, verses, miracles, lessons, story ->
                    customContentManager.addCustomProphetStory(name, title, verses, miracles, lessons, story)
                },
                onDeleteProphetStory = { id -> customContentManager.deleteProphetStory(id) },
                onAddTawbahStory = { title, person, details, source, moral ->
                    customContentManager.addCustomTawbahStory(title, person, details, source, moral)
                },
                onDeleteTawbahStory = { id -> customContentManager.deleteTawbahStory(id) },
                appPreferences = appPreferences,
                readerController = managers.backgroundReaderController,
                modifier = modifier
            )
        }

        SubScreen.UNIFIED_QUESTIONS -> {
            val religiousQAsList by customContentManager.islamicQAs.collectAsStateWithLifecycle()
            val generalQAsList by customContentManager.generalQAs.collectAsStateWithLifecycle()
            UnifiedQuestionsScreen(
                religiousQAs = religiousQAsList,
                generalQAs = generalQAsList,
                appPreferences = appPreferences,
                onBack = { onNavigateSubScreen(null) },
                modifier = modifier
            )
        }

        SubScreen.WORLD_PRAYER_TIMES,
        SubScreen.PILLARS_AND_PRAYERS -> {
            val timeFormat by appPreferences.timeFormat.collectAsStateWithLifecycle()
            val digitType by appPreferences.digitType.collectAsStateWithLifecycle()
            val islamPillarsList by customContentManager.islamPillars.collectAsStateWithLifecycle()
            val imanPillarsList by customContentManager.imanPillars.collectAsStateWithLifecycle()
            val prayerDefinitionsList by customContentManager.prayerDefinitions.collectAsStateWithLifecycle()
            val ruqyahItemsList by customContentManager.ruqyahItems.collectAsStateWithLifecycle()
            val asmaulHusnaList by customContentManager.asmaulHusna.collectAsStateWithLifecycle()
            val battlesList by customContentManager.battles.collectAsStateWithLifecycle()
            val conquestsList by customContentManager.majorConquests.collectAsStateWithLifecycle()
            val sarayaList by customContentManager.majorSaraya.collectAsStateWithLifecycle()
            val inventionsList by customContentManager.inventions.collectAsStateWithLifecycle()
            val hijriMonthsList by customContentManager.hijriMonths.collectAsStateWithLifecycle()
            val hijriGuidesList by customContentManager.hijriGuides.collectAsStateWithLifecycle()
            val tawheedIntro by customContentManager.tawheedIntro.collectAsStateWithLifecycle()
            val tawheedDivisions by customContentManager.tawheedDivisions.collectAsStateWithLifecycle()
            val tawheedConditions by customContentManager.tawheedConditions.collectAsStateWithLifecycle()
            val islamNullifiers by customContentManager.islamNullifiers.collectAsStateWithLifecycle()
            val yawmAlWaeed by customContentManager.yawmAlWaeed.collectAsStateWithLifecycle()
            val minorSigns by customContentManager.minorSigns.collectAsStateWithLifecycle()
            val majorSigns by customContentManager.majorSigns.collectAsStateWithLifecycle()

            PillarsAndPrayersScreen(
                initialTab = if (currentSubScreen == SubScreen.WORLD_PRAYER_TIMES) 10 else initialPillarsTab,
                digitType = digitType,
                islamPillars = islamPillarsList,
                imanPillars = imanPillarsList,
                prayerDefinitions = prayerDefinitionsList,
                ruqyahItems = ruqyahItemsList,
                battles = battlesList,
                majorConquests = conquestsList,
                majorSaraya = sarayaList,
                inventions = inventionsList,
                asmaulHusna = asmaulHusnaList,
                hijriMonths = hijriMonthsList,
                hijriGuides = hijriGuidesList,
                tawheedIntro = tawheedIntro,
                tawheedDivisions = tawheedDivisions,
                tawheedConditions = tawheedConditions,
                islamNullifiers = islamNullifiers,
                yawmAlWaeed = yawmAlWaeed,
                minorSigns = minorSigns,
                majorSigns = majorSigns,
                selectedCity = selectedCity,
                timeFormat = timeFormat,
                weatherService = managers.weatherService,
                onSpeakText = { smartVoiceManager.speakWithVoice(it, appPreferences.readerVoiceId.value) },
                onStopSpeaking = { smartVoiceManager.stop() },
                onOpenDrawer = onOpenDrawer,
                onBack = { onNavigateSubScreen(null) },
                appPreferences = appPreferences,
                readerController = managers.backgroundReaderController,
                modifier = modifier
            )
        }

        else -> Unit
    }
}
