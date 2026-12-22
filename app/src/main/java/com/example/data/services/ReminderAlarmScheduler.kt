package com.example.data.services

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.MainActivity
import com.example.data.local.AlertSoundsCatalog
import com.example.data.local.AppPreferences
import com.example.data.local.CustomContentManager
import com.example.data.local.DailyInspirationDataset
import com.example.data.local.DailyInspirationType
import com.example.data.local.PrayerIqamaConfig
import com.example.data.local.PrayerPreAdhanDuaConfig
import com.example.data.local.SurahReminder
import com.example.data.models.CityLocation
import com.example.data.models.DayPrayerTimes
import com.example.data.models.PrayerType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object ReminderAlarmScheduler {

    data class ScheduledReminderSpec(
        val requestCode: Int,
        val triggerAtMillis: Long,
        val guardKey: String,
        val channelKind: String,
        val notificationId: Int,
        val title: String,
        val body: String,
        val prayerName: String = "",
        val prayerTime: String = "",
        val cityName: String = "",
        val prayerTypeName: String = "",
        val muadhinName: String = "",
        val isFullScreen: Boolean = false,
        val soundId: String = "",
        val soundUrl: String? = null,
        val withStopAction: Boolean = false,
        val athkarCategoryId: String? = null,
        val dailyTypeId: String? = null,
        val dailyItemId: String? = null,
        val surahNumber: Int? = null
    )

    fun parseTimeMinutes(hhmm: String): Int? {
        val western = DigitFormatter.format(hhmm, "western")
        val parts = western.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: return null
        val m = parts.getOrNull(1)?.toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return h * 60 + m
    }

    fun nextTriggerMillisForDailyTime(hhmm: String, nowMillis: Long = System.currentTimeMillis()): Long? {
        val mins = parseTimeMinutes(hhmm) ?: return null
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, mins / 60)
            set(Calendar.MINUTE, mins % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= nowMillis + 5_000L) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    fun scheduleAllUpcomingAlarms(
        context: Context,
        city: CityLocation,
        prayerTimes: DayPrayerTimes?,
        digitType: String,
        timeFormat: String,
        preAdhanEnabled: Boolean,
        preAdhanMins: Int,
        prePrayerDuaCustomText: String,
        atAdhanEnabled: Boolean,
        adhanFullScreenMode: Boolean,
        iqamaEnabled: Boolean,
        iqamaMinsAfter: Int,
        postPrayerAthkarEnabled: Boolean,
        postPrayerDelayMins: Int,
        postPrayerCustomText: String,
        morningAthkarEnabled: Boolean,
        morningAthkarTime: String,
        morningAthkarText: String,
        eveningAthkarEnabled: Boolean,
        eveningAthkarTime: String,
        eveningAthkarText: String,
        wakeupAthkarEnabled: Boolean,
        wakeupAthkarTime: String,
        wakeupAthkarText: String,
        sleepAthkarEnabled: Boolean,
        sleepAthkarTime: String,
        sleepAthkarText: String,
        dailyAyahEnabled: Boolean,
        dailyAyahTime: String,
        dailyHadithEnabled: Boolean,
        dailyHadithTime: String,
        dailyQuoteEnabled: Boolean,
        dailyQuoteTime: String,
        dailyWisdomEnabled: Boolean,
        dailyWisdomTime: String,
        perPrayerIqamaConfigs: Map<PrayerType, PrayerIqamaConfig> = emptyMap(),
        perPrayerPreAdhanDuas: Map<PrayerType, PrayerPreAdhanDuaConfig> = emptyMap(),
        defaultPreAdhanSoundId: String = "raw_athkar_wakeup",
        defaultIqamaSoundId: String = "raw_adhan_fajr_khashi",
        soundUrlsById: Map<String, String> = emptyMap(),
        postPrayerAudioEnabled: Boolean = false,
        postPrayerAthkarSoundId: String = "raw_athkar_after_prayer_alafasy",
        morningAthkarSoundEnabled: Boolean = false,
        morningAthkarSoundId: String = "raw_athkar_wakeup",
        eveningAthkarSoundEnabled: Boolean = false,
        eveningAthkarSoundId: String = "raw_adhan_fajr_khashi",
        wakeupAthkarSoundEnabled: Boolean = false,
        wakeupAthkarSoundId: String = "raw_athkar_wakeup",
        sleepAthkarSoundEnabled: Boolean = false,
        sleepAthkarSoundId: String = "raw_adhan_fajr_khashi",
        surahReminders: List<SurahReminder> = emptyList(),
        perPrayerAdhanSounds: Map<PrayerType, String> = emptyMap(),
        defaultAdhanSoundId: String = "raw_adhan_complete",
        salawatEnabled: Boolean = false,
        salawatIntervalMinutes: Int = 60,
        salawatSoundId: String = "raw_salawat_muhammad"
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val nowMillis = System.currentTimeMillis()
        val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val timeFmt = if (timeFormat == "24h") SimpleDateFormat("HH:mm", Locale.getDefault())
        else SimpleDateFormat("hh:mm a", Locale("ar"))

        val specs = mutableListOf<ScheduledReminderSpec>()

        if (prayerTimes != null) {
            val prayers = listOf(
                PrayerType.FAJR to prayerTimes.fajr,
                PrayerType.DHUHR to prayerTimes.dhuhr,
                PrayerType.ASR to prayerTimes.asr,
                PrayerType.MAGHRIB to prayerTimes.maghrib,
                PrayerType.ISHA to prayerTimes.isha
            )
            prayers.forEachIndexed { idx, (pType, rawMillis) ->
                val pMillis = if (rawMillis > nowMillis) rawMillis else rawMillis + 86_400_000L
                val dateKey = dayFmt.format(Date(pMillis))
                val formattedTime = DigitFormatter.format(timeFmt.format(Date(pMillis)), digitType)

                val preCfg = perPrayerPreAdhanDuas[pType]
                val effectivePreEnabled = preCfg?.enabled ?: preAdhanEnabled
                val effectivePreMins = (preCfg?.minutesBefore ?: preAdhanMins).coerceIn(1, 60)
                val effectivePreText = (preCfg?.duaTextAr ?: prePrayerDuaCustomText).trim()
                val effectivePreSound = AlertSoundsCatalog.normalizeSoundId(
                    preCfg?.soundId ?: defaultPreAdhanSoundId,
                    "raw_athkar_wakeup"
                )
                if (effectivePreEnabled) {
                    val basePreAdhanMillis = if (rawMillis - effectivePreMins * 60_000L > nowMillis) {
                        rawMillis
                    } else {
                        rawMillis + 86_400_000L
                    }
                    val preMillis = basePreAdhanMillis - effectivePreMins * 60_000L
                    val preDateKey = dayFmt.format(Date(basePreAdhanMillis))
                    val prePrayerTimeFormatted = DigitFormatter.format(timeFmt.format(Date(basePreAdhanMillis)), digitType)
                    val duaSuffix = effectivePreText.takeIf { it.isNotEmpty() }?.let { "\n$it" }.orEmpty()
                    val minsStr = DigitFormatter.format(effectivePreMins.toString(), digitType)
                    specs.add(
                        ScheduledReminderSpec(
                            requestCode = 5100 + idx,
                            triggerAtMillis = preMillis,
                            guardKey = "sched_adhan_rem_${pType.name}_${effectivePreMins}_$preDateKey",
                            channelKind = ReminderAlarmReceiver.KIND_PRE_ADHAN,
                            notificationId = PrayerNotificationManager.NOTIFICATION_ID_ADHAN_REMINDER,
                            title = "🔔 تذكير قبل الأذان • ${pType.arName}",
                            body = "اقترب موعد أذان ${pType.arName} بعد $minsStr دقائق ($prePrayerTimeFormatted) في ${city.nameAr}$duaSuffix",
                            soundId = effectivePreSound,
                            soundUrl = soundUrlsById[effectivePreSound],
                            withStopAction = effectivePreSound != "vibrate_only"
                        )
                    )
                } else {
                    cancelAlarm(context, alarmManager, 5100 + idx)
                }

                if (atAdhanEnabled && pMillis > nowMillis) {
                    val rawPrayerSound = perPrayerAdhanSounds[pType]?.takeIf { it.isNotBlank() && it != "default" }
                        ?: defaultAdhanSoundId
                    val effectiveAdhanSound = AlertSoundsCatalog.normalizeSoundId(rawPrayerSound, "raw_adhan_complete")
                    val resolvedMuadhinName = AlertSoundsCatalog.resolveSoundName(effectiveAdhanSound)
                    specs.add(
                        ScheduledReminderSpec(
                            requestCode = 5200 + idx,
                            triggerAtMillis = pMillis,
                            guardKey = "sched_at_adhan_${pType.name}_$dateKey",
                            channelKind = ReminderAlarmReceiver.KIND_AT_ADHAN,
                            notificationId = PrayerNotificationManager.NOTIFICATION_ID_ADHAN_FULLSCREEN,
                            title = "🕌 الله أكبر • حان الآن أذان ${pType.arName}",
                            body = "دخل وقت ${pType.arName} الآن في ${city.nameAr} • بصوت $resolvedMuadhinName",
                            prayerName = pType.arName,
                            prayerTime = formattedTime,
                            cityName = city.nameAr,
                            prayerTypeName = pType.name,
                            muadhinName = resolvedMuadhinName,
                            isFullScreen = adhanFullScreenMode,
                            soundId = effectiveAdhanSound,
                            soundUrl = soundUrlsById[effectiveAdhanSound],
                            withStopAction = effectiveAdhanSound != "vibrate_only"
                        )
                    )
                } else {
                    cancelAlarm(context, alarmManager, 5200 + idx)
                }

                val iqamaCfg = perPrayerIqamaConfigs[pType]
                val effectiveIqamaEnabled = iqamaCfg?.enabled ?: iqamaEnabled
                val effectiveIqamaMins = (iqamaCfg?.minutesAfter ?: iqamaMinsAfter).coerceIn(1, 45)
                val effectiveIqamaSound = AlertSoundsCatalog.normalizeSoundId(
                    iqamaCfg?.soundId ?: defaultIqamaSoundId,
                    "raw_adhan_fajr_khashi"
                )
                val effectiveIqamaCustomText = iqamaCfg?.customTextAr.orEmpty().trim()
                if (effectiveIqamaEnabled) {
                    val baseIqamaAdhanMillis = if (rawMillis + effectiveIqamaMins * 60_000L > nowMillis) {
                        rawMillis
                    } else {
                        rawMillis + 86_400_000L
                    }
                    val iqamaMillis = baseIqamaAdhanMillis + effectiveIqamaMins * 60_000L
                    val iqamaDateKey = dayFmt.format(Date(baseIqamaAdhanMillis))
                    val minsStr = DigitFormatter.format(effectiveIqamaMins.toString(), digitType)
                    val customSuffix = effectiveIqamaCustomText.takeIf { it.isNotEmpty() }?.let { "\n$it" }.orEmpty()
                    specs.add(
                        ScheduledReminderSpec(
                            requestCode = 5300 + idx,
                            triggerAtMillis = iqamaMillis,
                            guardKey = "sched_iqama_${pType.name}_${effectiveIqamaMins}_$iqamaDateKey",
                            channelKind = ReminderAlarmReceiver.KIND_POST_ADHAN,
                            notificationId = 2300 + pType.ordinal,
                            title = "🕌 تذكير بعد الأذان • إقامة ${pType.arName}",
                            body = "مضى $minsStr دقائق على أذان ${pType.arName} — حان وقت الإقامة والصلاة$customSuffix",
                            soundId = effectiveIqamaSound,
                            soundUrl = soundUrlsById[effectiveIqamaSound],
                            withStopAction = effectiveIqamaSound != "vibrate_only"
                        )
                    )
                } else {
                    cancelAlarm(context, alarmManager, 5300 + idx)
                }

                if (postPrayerAthkarEnabled) {
                    val delayMins = postPrayerDelayMins.coerceIn(1, 60)
                    val basePostMillis = if (rawMillis + delayMins * 60_000L > nowMillis) {
                        rawMillis
                    } else {
                        rawMillis + 86_400_000L
                    }
                    val postMillis = basePostMillis + delayMins * 60_000L
                    val postDateKey = dayFmt.format(Date(basePostMillis))
                    val effectivePostSound = if (postPrayerAudioEnabled) {
                        AlertSoundsCatalog.normalizeSoundId(postPrayerAthkarSoundId, "raw_athkar_after_prayer_alafasy")
                    } else {
                        ""
                    }
                    specs.add(
                        ScheduledReminderSpec(
                            requestCode = 5400 + idx,
                            triggerAtMillis = postMillis,
                            guardKey = "sched_post_prayer_athkar_${pType.name}_${delayMins}_$postDateKey",
                            channelKind = ReminderAlarmReceiver.KIND_POST_ADHAN,
                            notificationId = 2200 + pType.ordinal,
                            title = "📿 أذكار ما بعد صلاة ${pType.arName}",
                            body = DigitFormatter.format(postPrayerCustomText, digitType),
                            soundId = effectivePostSound,
                            soundUrl = if (effectivePostSound.isNotBlank()) soundUrlsById[effectivePostSound] else null,
                            withStopAction = effectivePostSound.isNotBlank() && effectivePostSound != "vibrate_only",
                            athkarCategoryId = ReminderDeepLink.CATEGORY_POST_PRAYER
                        )
                    )
                } else {
                    cancelAlarm(context, alarmManager, 5400 + idx)
                }
            }
        }

        data class AthkarSpecEntry(
            val id: String,
            val enabled: Boolean,
            val time: String,
            val title: String,
            val body: String,
            val reqCode: Int,
            val notifId: Int,
            val soundEnabled: Boolean,
            val soundId: String
        )

        val athkarEntries = listOf(
            AthkarSpecEntry("morning", morningAthkarEnabled, morningAthkarTime, "تذكير أذكار الصباح ☀️", morningAthkarText, 5501, 2101, morningAthkarSoundEnabled, morningAthkarSoundId),
            AthkarSpecEntry("evening", eveningAthkarEnabled, eveningAthkarTime, "تذكير أذكار المساء 🌙", eveningAthkarText, 5502, 2102, eveningAthkarSoundEnabled, eveningAthkarSoundId),
            AthkarSpecEntry("wakeup", wakeupAthkarEnabled, wakeupAthkarTime, "تذكير أذكار الاستيقاظ 🌅", wakeupAthkarText, 5503, PrayerNotificationManager.NOTIFICATION_ID_WAKEUP_ATHKAR, wakeupAthkarSoundEnabled, wakeupAthkarSoundId),
            AthkarSpecEntry("sleep", sleepAthkarEnabled, sleepAthkarTime, "تذكير أذكار النوم 🌌", sleepAthkarText, 5504, PrayerNotificationManager.NOTIFICATION_ID_SLEEP_ATHKAR, sleepAthkarSoundEnabled, sleepAthkarSoundId)
        )
        athkarEntries.forEach { entry ->
            if (entry.enabled) {
                nextTriggerMillisForDailyTime(entry.time, nowMillis)?.let { trig ->
                    val dKey = dayFmt.format(Date(trig))
                    val effectiveSound = if (entry.soundEnabled) {
                        AlertSoundsCatalog.normalizeSoundId(entry.soundId, "raw_athkar_wakeup")
                    } else {
                        ""
                    }
                    specs.add(
                        ScheduledReminderSpec(
                            requestCode = entry.reqCode,
                            triggerAtMillis = trig,
                            guardKey = "sched_athkar_${entry.id}_${entry.time}_$dKey",
                            channelKind = ReminderAlarmReceiver.KIND_ATHKAR,
                            notificationId = entry.notifId,
                            title = entry.title,
                            body = DigitFormatter.format(entry.body, digitType),
                            soundId = effectiveSound,
                            soundUrl = if (effectiveSound.isNotBlank()) soundUrlsById[effectiveSound] else null,
                            withStopAction = effectiveSound.isNotBlank() && effectiveSound != "vibrate_only",
                            athkarCategoryId = ReminderDeepLink.athkarCategoryForNotificationId(entry.notifId)
                        )
                    )
                }
            } else {
                cancelAlarm(context, alarmManager, entry.reqCode)
            }
        }

        val dailyList = listOf(
            Triple(DailyInspirationType.AYAH, dailyAyahEnabled, dailyAyahTime),
            Triple(DailyInspirationType.HADITH, dailyHadithEnabled, dailyHadithTime),
            Triple(DailyInspirationType.QUOTE, dailyQuoteEnabled, dailyQuoteTime),
            Triple(DailyInspirationType.WISDOM, dailyWisdomEnabled, dailyWisdomTime)
        )
        dailyList.forEach { (type, enabled, targetTime) ->
            val reqCode = 5600 + type.ordinal
            if (enabled) {
                nextTriggerMillisForDailyTime(targetTime, nowMillis)?.let { trig ->
                    val dKey = dayFmt.format(Date(trig))
                    val todayKey = dayFmt.format(Date(nowMillis))
                    val dayOffset = if (dKey != todayKey) 1 else 0
                    val item = DailyInspirationDataset.getTodayItem(type, dayOffset = dayOffset)
                    specs.add(
                        ScheduledReminderSpec(
                            requestCode = reqCode,
                            triggerAtMillis = trig,
                            guardKey = "sched_daily_auto_${type.id}_${targetTime}_$dKey",
                            channelKind = ReminderAlarmReceiver.KIND_DAILY_INSPIRATION,
                            notificationId = ReminderDeepLink.NOTIFICATION_ID_DAILY_BASE + type.ordinal,
                            title = "${type.titleAr}: ${item.titleAr}",
                            body = ReminderDeepLink.formatFullDailyBody(item, digitType),
                            dailyTypeId = type.id,
                            dailyItemId = item.id
                        )
                    )
                }
            } else {
                cancelAlarm(context, alarmManager, reqCode)
            }
        }

        // Surah Reminders (e.g. Al-Kahf every Friday, Al-Mulk nightly, etc.)
        val maxSurahSlots = 20
        surahReminders.take(maxSurahSlots).forEachIndexed { idx, surahRem ->
            val reqCode = 5700 + idx
            if (surahRem.isEnabled) {
                val trig = surahRem.nextTriggerMillis(nowMillis)
                if (trig != null) {
                    val dKey = dayFmt.format(Date(trig))
                    val effectiveSound = AlertSoundsCatalog.normalizeSoundId(surahRem.soundId, "raw_salawat_muhammad")
                    val bodyText = buildString {
                        append("حان موعد ${surahRem.titleAr} (سورة ${surahRem.surahNameAr})")
                        if (surahRem.noteAr.isNotBlank()) {
                            append("\n").append(surahRem.noteAr)
                        }
                    }
                    specs.add(
                        ScheduledReminderSpec(
                            requestCode = reqCode,
                            triggerAtMillis = trig,
                            guardKey = "sched_surah_${surahRem.id}_${surahRem.time}_$dKey",
                            channelKind = ReminderAlarmReceiver.KIND_SURAH_REMINDER,
                            notificationId = PrayerNotificationManager.NOTIFICATION_ID_SURAH_BASE + idx,
                            title = "📖 تنبيه السورة • سورة ${surahRem.surahNameAr}",
                            body = DigitFormatter.format(bodyText, digitType),
                            soundId = effectiveSound,
                            soundUrl = soundUrlsById[effectiveSound],
                            withStopAction = effectiveSound != "vibrate_only",
                            surahNumber = surahRem.surahNumber
                        )
                    )
                }
            } else {
                cancelAlarm(context, alarmManager, reqCode)
            }
        }
        for (idx in surahReminders.size.coerceAtMost(maxSurahSlots) until maxSurahSlots) {
            cancelAlarm(context, alarmManager, 5700 + idx)
        }

        // Background Salawat reminder alarm (fires even when app is closed)
        val salawatReqCode = 5800
        if (salawatEnabled && salawatIntervalMinutes > 0) {
            val intervalMs = salawatIntervalMinutes.coerceIn(5, 720) * 60_000L
            val trig = nowMillis + intervalMs
            val slotKey = trig / intervalMs
            val effectiveSalawatSound = AlertSoundsCatalog.normalizeSoundId(salawatSoundId, "raw_salawat_muhammad")
            specs.add(
                ScheduledReminderSpec(
                    requestCode = salawatReqCode,
                    triggerAtMillis = trig,
                    guardKey = "sched_salawat_${salawatIntervalMinutes}_$slotKey",
                    channelKind = ReminderAlarmReceiver.KIND_SALAWAT,
                    notificationId = PrayerNotificationManager.NOTIFICATION_ID_SALAWAT,
                    title = "🕌 تذكير بالصلاة على النبي ﷺ",
                    body = "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى سَيِّدِنَا وَنَبِيِّنَا مُحَمَّدٍ ﷺ",
                    soundId = effectiveSalawatSound,
                    soundUrl = soundUrlsById[effectiveSalawatSound],
                    withStopAction = effectiveSalawatSound != "vibrate_only"
                )
            )
        } else {
            cancelAlarm(context, alarmManager, salawatReqCode)
        }

        specs.forEach { spec ->
            scheduleSingleAlarm(context, alarmManager, spec)
        }
    }

    fun rescheduleFromPreferences(context: Context) {
        val appContext = context.applicationContext
        val prefs = AppPreferences(appContext)
        val customContent = CustomContentManager(appContext)
        val city = prefs.selectedCity.value
        val prayerTimes = PrayerTimeCalculator.calculatePrayerTimes(
            latitude = city.latitude,
            longitude = city.longitude,
            method = prefs.calculationMethod.value,
            juristic = prefs.juristicMethod.value,
            offsets = prefs.prayerOffsets.value,
            cityName = city.nameAr,
            countryName = city.countryAr
        )
        val perPrayerAdhanSounds = mapOf(
            PrayerType.FAJR to prefs.fajrAdhanSound.value,
            PrayerType.DHUHR to prefs.dhuhrAdhanSound.value,
            PrayerType.ASR to prefs.asrAdhanSound.value,
            PrayerType.MAGHRIB to prefs.maghribAdhanSound.value,
            PrayerType.ISHA to prefs.ishaAdhanSound.value
        )
        scheduleAllUpcomingAlarms(
            context = appContext,
            city = city,
            prayerTimes = prayerTimes,
            digitType = prefs.digitType.value,
            timeFormat = prefs.timeFormat.value,
            preAdhanEnabled = prefs.adhanReminderSoundEnabled.value || prefs.preAdhanSoundEnabled.value || prefs.prePrayerBigMessage.value,
            preAdhanMins = prefs.prePrayerMinutesBefore.value,
            prePrayerDuaCustomText = prefs.prePrayerDuaCustomText.value,
            atAdhanEnabled = prefs.atAdhanSoundEnabled.value,
            adhanFullScreenMode = prefs.adhanNotificationMode.value == "fullscreen",
            iqamaEnabled = prefs.iqamaReminderEnabled.value,
            iqamaMinsAfter = prefs.iqamaMinutesAfter.value,
            postPrayerAthkarEnabled = prefs.postPrayerAthkarEnabled.value,
            postPrayerDelayMins = prefs.postPrayerDelayMinutes.value,
            postPrayerCustomText = prefs.postPrayerCustomText.value,
            morningAthkarEnabled = prefs.morningAthkarReminder.value,
            morningAthkarTime = prefs.morningAthkarTime.value,
            morningAthkarText = prefs.morningAthkarCustomText.value,
            eveningAthkarEnabled = prefs.eveningAthkarReminder.value,
            eveningAthkarTime = prefs.eveningAthkarTime.value,
            eveningAthkarText = prefs.eveningAthkarCustomText.value,
            wakeupAthkarEnabled = prefs.wakeupAthkarReminder.value,
            wakeupAthkarTime = prefs.wakeupAthkarTime.value,
            wakeupAthkarText = prefs.wakeupAthkarCustomText.value,
            sleepAthkarEnabled = prefs.sleepAthkarReminder.value,
            sleepAthkarTime = prefs.sleepAthkarTime.value,
            sleepAthkarText = prefs.sleepAthkarCustomText.value,
            dailyAyahEnabled = prefs.dailyAyahReminderEnabled.value,
            dailyAyahTime = prefs.dailyAyahTime.value,
            dailyHadithEnabled = prefs.dailyHadithReminderEnabled.value,
            dailyHadithTime = prefs.dailyHadithTime.value,
            dailyQuoteEnabled = prefs.dailyQuoteReminderEnabled.value,
            dailyQuoteTime = prefs.dailyQuoteTime.value,
            dailyWisdomEnabled = prefs.dailyWisdomReminderEnabled.value,
            dailyWisdomTime = prefs.dailyWisdomTime.value,
            perPrayerIqamaConfigs = prefs.perPrayerIqamaConfigs.value,
            perPrayerPreAdhanDuas = prefs.perPrayerPreAdhanDuas.value,
            defaultPreAdhanSoundId = if (prefs.adhanReminderSoundEnabled.value) prefs.adhanReminderSoundId.value else prefs.prePrayerSoundType.value,
            defaultIqamaSoundId = prefs.iqamaSoundType.value,
            soundUrlsById = customContent.adhanAudios.value.associate { it.id to it.audioUrl },
            postPrayerAudioEnabled = prefs.postPrayerAudioEnabled.value,
            postPrayerAthkarSoundId = prefs.postPrayerAthkarSound.value,
            morningAthkarSoundEnabled = prefs.morningAthkarSoundEnabled.value,
            morningAthkarSoundId = prefs.morningAthkarSound.value,
            eveningAthkarSoundEnabled = prefs.eveningAthkarSoundEnabled.value,
            eveningAthkarSoundId = prefs.eveningAthkarSound.value,
            wakeupAthkarSoundEnabled = prefs.wakeupAthkarSoundEnabled.value,
            wakeupAthkarSoundId = prefs.wakeupAthkarSound.value,
            sleepAthkarSoundEnabled = prefs.sleepAthkarSoundEnabled.value,
            sleepAthkarSoundId = prefs.sleepAthkarSound.value,
            surahReminders = prefs.surahReminders.value,
            perPrayerAdhanSounds = perPrayerAdhanSounds,
            defaultAdhanSoundId = prefs.selectedMuadhin.value,
            salawatEnabled = prefs.salawatReminderEnabled.value,
            salawatIntervalMinutes = prefs.salawatIntervalMinutes.value,
            salawatSoundId = prefs.salawatSoundType.value
        )
    }

    private fun scheduleSingleAlarm(
        context: Context,
        alarmManager: AlarmManager,
        spec: ScheduledReminderSpec
    ) {
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            putExtra(ReminderAlarmReceiver.EXTRA_GUARD_KEY, spec.guardKey)
            putExtra(ReminderAlarmReceiver.EXTRA_CHANNEL_KIND, spec.channelKind)
            putExtra(ReminderAlarmReceiver.EXTRA_NOTIFICATION_ID, spec.notificationId)
            putExtra(ReminderAlarmReceiver.EXTRA_TITLE, spec.title)
            putExtra(ReminderAlarmReceiver.EXTRA_BODY, spec.body)
            putExtra(ReminderAlarmReceiver.EXTRA_PRAYER_NAME, spec.prayerName)
            putExtra(ReminderAlarmReceiver.EXTRA_PRAYER_TIME, spec.prayerTime)
            putExtra(ReminderAlarmReceiver.EXTRA_CITY_NAME, spec.cityName)
            if (spec.prayerTypeName.isNotBlank()) {
                putExtra(ReminderAlarmReceiver.EXTRA_PRAYER_TYPE, spec.prayerTypeName)
            }
            if (spec.muadhinName.isNotBlank()) {
                putExtra(ReminderAlarmReceiver.EXTRA_MUADHIN_NAME, spec.muadhinName)
            }
            putExtra(ReminderAlarmReceiver.EXTRA_FULLSCREEN, spec.isFullScreen)
            if (spec.soundId.isNotBlank()) {
                putExtra(ReminderAlarmReceiver.EXTRA_SOUND_ID, spec.soundId)
            }
            if (!spec.soundUrl.isNullOrBlank()) {
                putExtra(ReminderAlarmReceiver.EXTRA_SOUND_URL, spec.soundUrl)
            }
            putExtra(ReminderAlarmReceiver.EXTRA_WITH_STOP_ACTION, spec.withStopAction)
            if (!spec.athkarCategoryId.isNullOrBlank()) {
                putExtra(ReminderAlarmReceiver.EXTRA_ATHKAR_CATEGORY, spec.athkarCategoryId)
            }
            if (!spec.dailyTypeId.isNullOrBlank()) {
                putExtra(ReminderAlarmReceiver.EXTRA_DAILY_TYPE_ID, spec.dailyTypeId)
            }
            if (!spec.dailyItemId.isNullOrBlank()) {
                putExtra(ReminderAlarmReceiver.EXTRA_DAILY_ITEM_ID, spec.dailyItemId)
            }
            if (spec.surahNumber != null && spec.surahNumber in 1..114) {
                putExtra(ReminderAlarmReceiver.EXTRA_SURAH_NUMBER, spec.surahNumber)
            }
        }
        val pi = PendingIntent.getBroadcast(
            context,
            spec.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                alarmManager.canScheduleExactAlarms()
            } else {
                true
            }
            if (spec.channelKind == ReminderAlarmReceiver.KIND_AT_ADHAN && canExact) {
                val showIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val showPi = PendingIntent.getActivity(
                    context,
                    spec.requestCode + 1000,
                    showIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                alarmManager.setAlarmClock(AlarmManager.AlarmClockInfo(spec.triggerAtMillis, showPi), pi)
            } else if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, spec.triggerAtMillis, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, spec.triggerAtMillis, pi)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, spec.triggerAtMillis, pi)
        } catch (_: Exception) {
            // ignore
        }
    }

    private fun cancelAlarm(context: Context, alarmManager: AlarmManager, requestCode: Int) {
        val intent = Intent(context, ReminderAlarmReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }
}
