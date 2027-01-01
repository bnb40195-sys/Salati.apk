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
import com.example.data.local.SpecialOccasionAlarm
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
        specialOccasions: List<SpecialOccasionAlarm> = emptyList(),
        perPrayerAdhanSounds: Map<PrayerType, String> = emptyMap(),
        defaultAdhanSoundId: String = "raw_adhan_complete",
        salawatEnabled: Boolean = false,
        salawatMode: String = "interval",
        salawatIntervalMinutes: Int = 60,
        salawatTime: String = "12:00",
        salawatSoundId: String = "raw_salawat_muhammad",
        fridayFirstAdhanEnabled: Boolean = true,
        fridayFirstTimeMode: String = "after_dhuhr",
        fridayFirstAdhanMinutesBefore: Int = 20,
        fridayFirstAdhanMinutesAfterDhuhr: Int = 0,
        fridayFirstAdhanTime: String = "12:00",
        fridayFirstAdhanSoundId: String = "raw_adhan_nasser_qatami",
        fridaySecondAdhanEnabled: Boolean = true,
        fridaySecondAdhanMinutes: Int = 0,
        fridaySecondAdhanSoundId: String = "raw_adhan_complete",
        fridaySalawatEnabled: Boolean = false,
        fridaySalawatMode: String = "after_first",
        fridaySalawatMinutesAfterFirst: Int = 5,
        fridaySalawatTime: String = "12:10",
        fridayPreDuaEnabled: Boolean = true,
        fridayPreDuaMinutesBefore: Int = 10,
        fridayPreDuaText: String = com.example.data.local.DEFAULT_PRE_ADHAN_DUA_TEXT,
        fridayPreDuaSoundId: String = "raw_adhan_fajr_afasy",
        fridayIqamaEnabled: Boolean = true,
        fridayIqamaMinutesAfter: Int = 10,
        fridayIqamaText: String = "",
        fridayIqamaSoundId: String = "raw_adhan_fajr_khashi",
        fridayPostAthkarEnabled: Boolean = true,
        fridayPostAthkarDelayMinutes: Int = 10,
        fridayPostAthkarText: String = "أَسْتَغْفِرُ اللهَ (ثلاثاً) • اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
        fridayPostAthkarSoundEnabled: Boolean = false,
        fridayPostAthkarSoundId: String = "raw_athkar_after_prayer_alafasy"
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val nowMillis = System.currentTimeMillis()
        val cityZone = java.util.TimeZone.getTimeZone(PrayerTimeCalculator.formatGmtZoneId(city.timezoneOffsetHours))
        val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = cityZone }
        val timeFmt = (if (timeFormat == "24h") SimpleDateFormat("HH:mm", Locale.US)
        else SimpleDateFormat("hh:mm a", Locale("ar"))).apply { timeZone = cityZone }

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
                    .ifBlank { com.example.data.local.DEFAULT_PRE_ADHAN_DUA_TEXT }
                val effectivePreSound = AlertSoundsCatalog.normalizeSoundId(
                    preCfg?.soundId ?: defaultPreAdhanSoundId,
                    "raw_athkar_wakeup"
                )
                val fridayReminderActive = fridayFirstAdhanEnabled || fridaySecondAdhanEnabled
                if (effectivePreEnabled) {
                    val basePreAdhanMillis = if (rawMillis - effectivePreMins * 60_000L > nowMillis) {
                        rawMillis
                    } else {
                        rawMillis + 86_400_000L
                    }
                    val preCalCheck = Calendar.getInstance(cityZone).apply { timeInMillis = basePreAdhanMillis }
                    val suppressPreOnFriday = pType == PrayerType.DHUHR &&
                        preCalCheck.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
                    if (!suppressPreOnFriday) {
                        val preMillis = basePreAdhanMillis - effectivePreMins * 60_000L
                        val preDateKey = dayFmt.format(Date(basePreAdhanMillis))
                        val prePrayerTimeFormatted = DigitFormatter.format(timeFmt.format(Date(basePreAdhanMillis)), digitType)
                        val minsStr = DigitFormatter.format(effectivePreMins.toString(), digitType)
                        specs.add(
                            ScheduledReminderSpec(
                                requestCode = 5100 + idx,
                                triggerAtMillis = preMillis,
                                guardKey = "sched_adhan_rem_${pType.name}_${effectivePreMins}_$preDateKey",
                                channelKind = ReminderAlarmReceiver.KIND_PRE_ADHAN,
                                notificationId = PrayerNotificationManager.NOTIFICATION_ID_ADHAN_REMINDER,
                                title = "🔔 تذكير دعاء قبل الأذان • ${pType.arName}",
                                body = "اللهُ أَكْبَرُ • اقترب موعد أذان ${pType.arName} بعد $minsStr دقائق ($prePrayerTimeFormatted) في ${city.nameAr}\n$effectivePreText",
                                soundId = effectivePreSound,
                                soundUrl = soundUrlsById[effectivePreSound],
                                withStopAction = effectivePreSound != "vibrate_only"
                            )
                        )
                    } else {
                        cancelAlarm(context, alarmManager, 5100 + idx)
                    }
                } else {
                    cancelAlarm(context, alarmManager, 5100 + idx)
                }

                val pCalCheck = Calendar.getInstance(cityZone).apply { timeInMillis = pMillis }
                val isFridayDhuhr = pType == PrayerType.DHUHR && pCalCheck.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
                if (atAdhanEnabled && pMillis > nowMillis && !(isFridayDhuhr && fridayReminderActive)) {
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
                    val iqamaCalCheck = Calendar.getInstance(cityZone).apply { timeInMillis = baseIqamaAdhanMillis }
                    val suppressIqamaOnFriday = pType == PrayerType.DHUHR &&
                        iqamaCalCheck.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
                    if (!suppressIqamaOnFriday) {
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
                    val postCalCheck = Calendar.getInstance(cityZone).apply { timeInMillis = basePostMillis }
                    val suppressPostOnFriday = pType == PrayerType.DHUHR &&
                        fridayReminderActive &&
                        postCalCheck.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
                    if (!suppressPostOnFriday) {
                        val postDateKey = dayFmt.format(Date(basePostMillis))
                        val effectivePostSound = if (postPrayerAudioEnabled) {
                            AlertSoundsCatalog.normalizeSoundId(postPrayerAthkarSoundId, "raw_athkar_after_prayer_alafasy")
                        } else {
                            AlertSoundsCatalog.SILENT_SOUND_ID
                        }
                        val postTrigger = basePostMillis + delayMins * 60_000L
                        val reqCode = 5400 + idx
                        val notifId = 2200 + pType.ordinal
                        val singleBody = postPrayerCustomText.ifBlank {
                            "أَسْتَغْفِرُ اللهَ (ثلاثاً) • اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ • آية الكرسي والمعوذات • سُبْحَانَ اللهِ (33) الْحَمْدُ لِلَّهِ (33) اللهُ أَكْبَرُ (33) • اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ"
                        }
                        specs.add(
                            ScheduledReminderSpec(
                                requestCode = reqCode,
                                triggerAtMillis = postTrigger,
                                guardKey = "sched_post_prayer_athkar_${pType.name}_${delayMins}_$postDateKey",
                                channelKind = ReminderAlarmReceiver.KIND_POST_ADHAN,
                                notificationId = notifId,
                                title = "📿 أذكار ما بعد صلاة ${pType.arName}",
                                body = DigitFormatter.format(singleBody, digitType),
                                soundId = effectivePostSound,
                                soundUrl = if (effectivePostSound.isNotBlank() && effectivePostSound != AlertSoundsCatalog.SILENT_SOUND_ID) soundUrlsById[effectivePostSound] else null,
                                withStopAction = effectivePostSound.isNotBlank() && effectivePostSound != "vibrate_only" && effectivePostSound != AlertSoundsCatalog.SILENT_SOUND_ID,
                                athkarCategoryId = ReminderDeepLink.CATEGORY_POST_PRAYER
                            )
                        )
                        // Cancel any legacy gradual step alarms (steps 2..4)
                        for (stepIdx in 1..3) {
                            cancelAlarm(context, alarmManager, 5400 + (stepIdx * 20) + idx)
                        }
                    } else {
                        for (stepIdx in 0..3) {
                            cancelAlarm(context, alarmManager, 5400 + (stepIdx * 20) + idx)
                        }
                    }
                } else {
                    for (stepIdx in 0..3) {
                        cancelAlarm(context, alarmManager, 5400 + (stepIdx * 20) + idx)
                    }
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

        // Surah Reminders (e.g. Al-Kahf every Friday, Al-Mulk nightly, etc.) — default silent
        val maxSurahSlots = 20
        surahReminders.take(maxSurahSlots).forEachIndexed { idx, surahRem ->
            val reqCode = 5700 + idx
            if (surahRem.isEnabled) {
                val trig = surahRem.nextTriggerMillis(nowMillis)
                if (trig != null) {
                    val dKey = dayFmt.format(Date(trig))
                    val effectiveSound = AlertSoundsCatalog.normalizeSoundId(
                        surahRem.soundId,
                        AlertSoundsCatalog.SILENT_SOUND_ID
                    )
                    val bodyText = buildString {
                        append("حان موعد ${surahRem.titleAr} (سورة ${surahRem.surahNameAr})")
                        if (surahRem.noteAr.isNotBlank()) {
                            append("\n").append(surahRem.noteAr)
                        }
                    }
                    val hasAudio = effectiveSound != "vibrate_only" && effectiveSound != AlertSoundsCatalog.SILENT_SOUND_ID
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
                            soundUrl = if (hasAudio) soundUrlsById[effectiveSound] else null,
                            withStopAction = hasAudio,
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

        // Special Occasions Alarms (honors optional calendar dateMillis)
        val maxOccasionSlots = 20
        specialOccasions.take(maxOccasionSlots).forEachIndexed { idx, occ ->
            val reqCode = 5900 + idx
            if (occ.isEnabled) {
                val trig = nextTriggerMillisForOccasion(occ, nowMillis)
                if (trig != null) {
                    val dKey = dayFmt.format(Date(trig))
                    val effectiveSound = AlertSoundsCatalog.normalizeSoundId(
                        occ.soundId,
                        AlertSoundsCatalog.SILENT_SOUND_ID
                    )
                    val hasAudio = effectiveSound != "vibrate_only" && effectiveSound != AlertSoundsCatalog.SILENT_SOUND_ID
                    val bodyText = buildString {
                        if (occ.subtitleAr.isNotBlank()) append(occ.subtitleAr)
                        if (occ.dateDescAr.isNotBlank()) {
                            if (isNotEmpty()) append(" • ")
                            append(occ.dateDescAr)
                        }
                    }.ifBlank { occ.titleAr }
                    specs.add(
                        ScheduledReminderSpec(
                            requestCode = reqCode,
                            triggerAtMillis = trig,
                            guardKey = "sched_occ_${occ.id}_${occ.time}_$dKey",
                            channelKind = ReminderAlarmReceiver.KIND_SPECIAL_OCCASION,
                            notificationId = 2400 + idx,
                            title = occ.titleAr,
                            body = DigitFormatter.format(bodyText, digitType),
                            soundId = effectiveSound,
                            soundUrl = if (hasAudio) soundUrlsById[effectiveSound] else null,
                            withStopAction = hasAudio
                        )
                    )
                }
            } else {
                cancelAlarm(context, alarmManager, reqCode)
            }
        }
        for (idx in specialOccasions.size.coerceAtMost(maxOccasionSlots) until maxOccasionSlots) {
            cancelAlarm(context, alarmManager, 5900 + idx)
        }

        // Background Salawat reminder alarm (fires strictly by chosen mode: exact time or interval)
        val salawatReqCode = 5800
        if (salawatEnabled) {
            val effectiveSalawatSound = AlertSoundsCatalog.normalizeSoundId(salawatSoundId, "raw_salawat_muhammad")
            val trigAndKey: Pair<Long, String>? = if (salawatIntervalMinutes > 0) {
                val safeInterval = salawatIntervalMinutes.coerceIn(SalawatReminderManager.MIN_INTERVAL_MINUTES, 720)
                val intervalMs = safeInterval * 60_000L
                val lastMs = SalawatReminderManager.getLastSalawatTriggerMs(context)
                val trig = if (lastMs > 0L && lastMs + intervalMs > nowMillis + 5_000L) {
                    lastMs + intervalMs
                } else {
                    nowMillis + intervalMs
                }
                val slotKey = trig / intervalMs
                trig to "sched_salawat_${safeInterval}_$slotKey"
            } else null

            if (trigAndKey != null) {
                specs.add(
                    ScheduledReminderSpec(
                        requestCode = salawatReqCode,
                        triggerAtMillis = trigAndKey.first,
                        guardKey = trigAndKey.second,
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
        } else {
            cancelAlarm(context, alarmManager, salawatReqCode)
        }

        // Background Friday Reminders: Pre-Adhan Dua (5213), First Adhan (5210), optional Salawat (5211), Second Adhan (5212), Iqama (5214)
        if (prayerTimes != null) {
            val friDhuhrCal = Calendar.getInstance(cityZone).apply { timeInMillis = prayerTimes.dhuhr }
            val friDhuhrHour = friDhuhrCal.get(Calendar.HOUR_OF_DAY)
            val friDhuhrMin = friDhuhrCal.get(Calendar.MINUTE)
            val baseFridayDhuhr: (Int) -> Long = { weeksAhead ->
                val cal = Calendar.getInstance(cityZone).apply {
                    timeInMillis = nowMillis
                    set(Calendar.HOUR_OF_DAY, friDhuhrHour)
                    set(Calendar.MINUTE, friDhuhrMin)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val daysUntilFriday = (Calendar.FRIDAY - cal.get(Calendar.DAY_OF_WEEK) + 7) % 7
                if (daysUntilFriday > 0) cal.add(Calendar.DAY_OF_YEAR, daysUntilFriday)
                if (weeksAhead > 0) cal.add(Calendar.DAY_OF_YEAR, 7 * weeksAhead)
                cal.timeInMillis
            }

            val friPreEnabled = fridayPreDuaEnabled
            val friPreMins = fridayPreDuaMinutesBefore.coerceIn(1, 60)
            val friPreText = fridayPreDuaText.trim().ifBlank { com.example.data.local.DEFAULT_PRE_ADHAN_DUA_TEXT }
            val friPreSound = AlertSoundsCatalog.normalizeSoundId(fridayPreDuaSoundId, "raw_adhan_fajr_afasy")

            val friIqamaEnabled = fridayIqamaEnabled
            val friIqamaMins = fridayIqamaMinutesAfter.coerceIn(1, 60)
            val friIqamaSound = AlertSoundsCatalog.normalizeSoundId(fridayIqamaSoundId, "raw_adhan_fajr_khashi")
            val friIqamaCustomText = fridayIqamaText.trim()

            val friPostEnabled = fridayPostAthkarEnabled
            val friPostMins = fridayPostAthkarDelayMinutes.coerceIn(1, 60)
            val friPostText = fridayPostAthkarText.trim().ifBlank {
                "أَسْتَغْفِرُ اللهَ (ثلاثاً) • اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ"
            }
            val friPostSound = if (fridayPostAthkarSoundEnabled) {
                AlertSoundsCatalog.normalizeSoundId(fridayPostAthkarSoundId, "raw_athkar_after_prayer_alafasy")
            } else {
                AlertSoundsCatalog.SILENT_SOUND_ID
            }

            fun resolveNextFriday(selector: (FridayScheduleTimes) -> Long?): Long? {
                val thisFri = computeFridayScheduleTimes(
                    dhuhrMillisOnFriday = baseFridayDhuhr(0),
                    cityZone = cityZone,
                    fridayFirstEnabled = fridayFirstAdhanEnabled,
                    fridayFirstTimeMode = fridayFirstTimeMode,
                    fridayFirstMinutesBefore = fridayFirstAdhanMinutesBefore,
                    fridayFirstMinutesAfterDhuhr = fridayFirstAdhanMinutesAfterDhuhr,
                    fridayFirstExactTime = fridayFirstAdhanTime,
                    fridaySecondEnabled = fridaySecondAdhanEnabled,
                    fridaySecondMinutesAfterFirst = fridaySecondAdhanMinutes,
                    preAdhanDuaEnabled = friPreEnabled,
                    preAdhanDuaMinutesBefore = friPreMins,
                    iqamaEnabled = friIqamaEnabled,
                    iqamaMinutesAfter = friIqamaMins,
                    postAthkarEnabled = friPostEnabled,
                    postAthkarDelayMinutes = friPostMins,
                    fridaySalawatEnabled = fridaySalawatEnabled,
                    fridaySalawatMode = fridaySalawatMode,
                    fridaySalawatMinutesAfterFirst = fridaySalawatMinutesAfterFirst,
                    fridaySalawatExactTime = fridaySalawatTime
                )
                val firstCandidate = selector(thisFri) ?: return null
                if (firstCandidate > nowMillis + 5_000L) return firstCandidate
                val nextFri = computeFridayScheduleTimes(
                    dhuhrMillisOnFriday = baseFridayDhuhr(1),
                    cityZone = cityZone,
                    fridayFirstEnabled = fridayFirstAdhanEnabled,
                    fridayFirstTimeMode = fridayFirstTimeMode,
                    fridayFirstMinutesBefore = fridayFirstAdhanMinutesBefore,
                    fridayFirstMinutesAfterDhuhr = fridayFirstAdhanMinutesAfterDhuhr,
                    fridayFirstExactTime = fridayFirstAdhanTime,
                    fridaySecondEnabled = fridaySecondAdhanEnabled,
                    fridaySecondMinutesAfterFirst = fridaySecondAdhanMinutes,
                    preAdhanDuaEnabled = friPreEnabled,
                    preAdhanDuaMinutesBefore = friPreMins,
                    iqamaEnabled = friIqamaEnabled,
                    iqamaMinutesAfter = friIqamaMins,
                    postAthkarEnabled = friPostEnabled,
                    postAthkarDelayMinutes = friPostMins,
                    fridaySalawatEnabled = fridaySalawatEnabled,
                    fridaySalawatMode = fridaySalawatMode,
                    fridaySalawatMinutesAfterFirst = fridaySalawatMinutesAfterFirst,
                    fridaySalawatExactTime = fridaySalawatTime
                )
                return selector(nextFri)
            }

            // 5213: Pre-Adhan Dua before Friday First Adhan (e.g., 10 mins before, matching Dhuhr & other prayers)
            val friPreDuaMillis = resolveNextFriday { it.preAdhanDuaMillis }
            if (friPreDuaMillis != null) {
                val preDateKey = dayFmt.format(Date(friPreDuaMillis))
                val firstTimeAtSameFriday = resolveNextFriday { it.firstAdhanMillis } ?: (friPreDuaMillis + friPreMins * 60_000L)
                val firstTimeFmt = DigitFormatter.format(timeFmt.format(Date(firstTimeAtSameFriday)), digitType)
                val minsStr = DigitFormatter.format(friPreMins.toString(), digitType)
                specs.add(
                    ScheduledReminderSpec(
                        requestCode = 5213,
                        triggerAtMillis = friPreDuaMillis,
                        guardKey = "sched_friday_pre_dua_$preDateKey",
                        channelKind = ReminderAlarmReceiver.KIND_PRE_ADHAN,
                        notificationId = PrayerNotificationManager.NOTIFICATION_ID_ADHAN_REMINDER,
                        title = "🔔 تذكير دعاء قبل الأذان • الجمعة",
                        body = "اللهُ أَكْبَرُ • اقترب موعد أذان الجمعة بعد $minsStr دقائق ($firstTimeFmt) في ${city.nameAr}\n$friPreText",
                        soundId = friPreSound,
                        soundUrl = soundUrlsById[friPreSound],
                        withStopAction = friPreSound != "vibrate_only"
                    )
                )
            } else {
                cancelAlarm(context, alarmManager, 5213)
            }

            // 5210: Friday First Adhan (strictly at user's chosen time or offset before Dhuhr)
            val firstMillis = resolveNextFriday { it.firstAdhanMillis }
            if (firstMillis != null) {
                val firstDateKey = dayFmt.format(Date(firstMillis))
                val firstTimeFormatted = DigitFormatter.format(timeFmt.format(Date(firstMillis)), digitType)
                val firstSound = AlertSoundsCatalog.normalizeSoundId(fridayFirstAdhanSoundId, "raw_adhan_nasser_qatami")
                val firstMuadhin = AlertSoundsCatalog.resolveSoundName(firstSound)
                specs.add(
                    ScheduledReminderSpec(
                        requestCode = 5210,
                        triggerAtMillis = firstMillis,
                        guardKey = "sched_friday_first_$firstDateKey",
                        channelKind = ReminderAlarmReceiver.KIND_AT_ADHAN,
                        notificationId = PrayerNotificationManager.NOTIFICATION_ID_ADHAN_FULLSCREEN,
                        title = "🕌 الأذان الأول ليوم الجمعة",
                        body = "حان وقت الأذان الأول ليوم الجمعة ($firstTimeFormatted) في ${city.nameAr} • بصوت $firstMuadhin",
                        prayerName = "الجمعة الأول",
                        prayerTime = firstTimeFormatted,
                        cityName = city.nameAr,
                        prayerTypeName = AdhanTextCatalog.TYPE_FRIDAY_FIRST,
                        muadhinName = firstMuadhin,
                        isFullScreen = adhanFullScreenMode,
                        soundId = firstSound,
                        soundUrl = soundUrlsById[firstSound],
                        withStopAction = firstSound != "vibrate_only"
                    )
                )
            } else {
                cancelAlarm(context, alarmManager, 5210)
            }

            // 5211: Friday Salawat reminder removed from Friday section
            cancelAlarm(context, alarmManager, 5211)

            // 5212: Friday Second Adhan (relative to First Adhan when First is enabled and delay > 0)
            val secondMillis = resolveNextFriday { it.secondAdhanMillis }
            if (secondMillis != null) {
                val secondDateKey = dayFmt.format(Date(secondMillis))
                val secondTimeFormatted = DigitFormatter.format(timeFmt.format(Date(secondMillis)), digitType)
                val secondSound = AlertSoundsCatalog.normalizeSoundId(fridaySecondAdhanSoundId, "raw_adhan_complete")
                val secondMuadhin = AlertSoundsCatalog.resolveSoundName(secondSound)
                specs.add(
                    ScheduledReminderSpec(
                        requestCode = 5212,
                        triggerAtMillis = secondMillis,
                        guardKey = "sched_friday_second_$secondDateKey",
                        channelKind = ReminderAlarmReceiver.KIND_AT_ADHAN,
                        notificationId = PrayerNotificationManager.NOTIFICATION_ID_ADHAN_FULLSCREEN,
                        title = "🕌 الله أكبر • الأذان الثاني لصلاة الجمعة",
                        body = "حان وقت الأذان الثاني لصلاة الجمعة ($secondTimeFormatted) في ${city.nameAr} • بصوت $secondMuadhin",
                        prayerName = "الجمعة الثاني",
                        prayerTime = secondTimeFormatted,
                        cityName = city.nameAr,
                        prayerTypeName = AdhanTextCatalog.TYPE_FRIDAY_SECOND,
                        muadhinName = secondMuadhin,
                        isFullScreen = adhanFullScreenMode,
                        soundId = secondSound,
                        soundUrl = soundUrlsById[secondSound],
                        withStopAction = secondSound != "vibrate_only"
                    )
                )
            } else {
                cancelAlarm(context, alarmManager, 5212)
            }

            // 5214: Friday Iqama (after Friday Second Adhan)
            val friIqamaMillis = resolveNextFriday { it.iqamaMillis }
            if (friIqamaMillis != null) {
                val iqamaDateKey = dayFmt.format(Date(friIqamaMillis))
                val minsStr = DigitFormatter.format(friIqamaMins.toString(), digitType)
                val customSuffix = friIqamaCustomText.takeIf { it.isNotEmpty() }?.let { "\n$it" }.orEmpty()
                specs.add(
                    ScheduledReminderSpec(
                        requestCode = 5214,
                        triggerAtMillis = friIqamaMillis,
                        guardKey = "sched_friday_iqama_$iqamaDateKey",
                        channelKind = ReminderAlarmReceiver.KIND_POST_ADHAN,
                        notificationId = 2300 + PrayerType.DHUHR.ordinal,
                        title = "🕌 تذكير بعد الأذان • إقامة الجمعة",
                        body = "مضى $minsStr دقائق على الأذان — حان وقت إقامة صلاة الجمعة$customSuffix",
                        soundId = friIqamaSound,
                        soundUrl = soundUrlsById[friIqamaSound],
                        withStopAction = friIqamaSound != "vibrate_only"
                    )
                )
            } else {
                cancelAlarm(context, alarmManager, 5214)
            }

            // 5215: Friday Post-Prayer Athkar (ONCE after Friday Second Adhan)
            val friPostAthkarMillis = resolveNextFriday { it.postAthkarMillis }
            if (friPostAthkarMillis != null) {
                val postDateKey = dayFmt.format(Date(friPostAthkarMillis))
                specs.add(
                    ScheduledReminderSpec(
                        requestCode = 5215,
                        triggerAtMillis = friPostAthkarMillis,
                        guardKey = "sched_friday_post_athkar_$postDateKey",
                        channelKind = ReminderAlarmReceiver.KIND_POST_ADHAN,
                        notificationId = 2200 + PrayerType.DHUHR.ordinal,
                        title = "📿 أذكار ما بعد صلاة الجمعة",
                        body = DigitFormatter.format(friPostText, digitType),
                        soundId = friPostSound,
                        soundUrl = if (friPostSound.isNotBlank() && friPostSound != AlertSoundsCatalog.SILENT_SOUND_ID) soundUrlsById[friPostSound] else null,
                        withStopAction = friPostSound.isNotBlank() && friPostSound != "vibrate_only" && friPostSound != AlertSoundsCatalog.SILENT_SOUND_ID,
                        athkarCategoryId = ReminderDeepLink.CATEGORY_POST_PRAYER
                    )
                )
            } else {
                cancelAlarm(context, alarmManager, 5215)
            }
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
            countryName = city.countryAr,
            timeZoneId = PrayerTimeCalculator.formatGmtZoneId(city.timezoneOffsetHours)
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
            postPrayerAthkarEnabled = prefs.postPrayerAthkarEnabled.value && prefs.postPrayerAthkarReminder.value,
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
            specialOccasions = prefs.specialOccasions.value,
            perPrayerAdhanSounds = perPrayerAdhanSounds,
            defaultAdhanSoundId = prefs.selectedMuadhin.value,
            salawatEnabled = prefs.salawatReminderEnabled.value,
            salawatMode = prefs.salawatMode.value,
            salawatIntervalMinutes = prefs.salawatIntervalMinutes.value,
            salawatTime = prefs.salawatTime.value,
            salawatSoundId = prefs.salawatSoundType.value,
            fridayFirstAdhanEnabled = prefs.fridayFirstAdhan.value,
            fridayFirstTimeMode = prefs.fridayFirstTimeMode.value,
            fridayFirstAdhanMinutesBefore = prefs.fridayFirstAdhanMinutesBefore.value,
            fridayFirstAdhanMinutesAfterDhuhr = prefs.fridayFirstAdhanMinutesAfterDhuhr.value,
            fridayFirstAdhanTime = prefs.fridayFirstAdhanTime.value,
            fridayFirstAdhanSoundId = prefs.fridayFirstAdhanSound.value,
            fridaySecondAdhanEnabled = prefs.fridaySecondAdhan.value,
            fridaySecondAdhanMinutes = prefs.fridaySecondAdhanMinutes.value,
            fridaySecondAdhanSoundId = prefs.fridaySecondAdhanSound.value,
            fridaySalawatEnabled = prefs.fridaySalawatEnabled.value,
            fridaySalawatMode = prefs.fridaySalawatMode.value,
            fridaySalawatMinutesAfterFirst = prefs.fridaySalawatMinutesAfterFirst.value,
            fridaySalawatTime = prefs.fridaySalawatTime.value,
            fridayPreDuaEnabled = prefs.fridayPreDuaEnabled.value,
            fridayPreDuaMinutesBefore = prefs.fridayPreDuaMinutesBefore.value,
            fridayPreDuaText = prefs.fridayPreDuaText.value,
            fridayPreDuaSoundId = prefs.fridayPreDuaSoundId.value,
            fridayIqamaEnabled = prefs.fridayIqamaEnabled.value,
            fridayIqamaMinutesAfter = prefs.fridayIqamaMinutesAfter.value,
            fridayIqamaText = prefs.fridayIqamaText.value,
            fridayIqamaSoundId = prefs.fridayIqamaSoundId.value,
            fridayPostAthkarEnabled = prefs.fridayPostAthkarEnabled.value,
            fridayPostAthkarDelayMinutes = prefs.fridayPostAthkarDelayMinutes.value,
            fridayPostAthkarText = prefs.fridayPostAthkarText.value,
            fridayPostAthkarSoundEnabled = prefs.fridayPostAthkarSoundEnabled.value,
            fridayPostAthkarSoundId = prefs.fridayPostAthkarSoundId.value
        )
    }

    data class FridayScheduleTimes(
        val preAdhanDuaMillis: Long?,
        val firstAdhanMillis: Long?,
        val salawatMillis: Long?,
        val secondAdhanMillis: Long?,
        val iqamaMillis: Long?,
        val postAthkarMillis: Long? = null
    )

    fun isFridayInZone(millis: Long, cityZone: java.util.TimeZone): Boolean {
        return Calendar.getInstance(cityZone).apply { timeInMillis = millis }
            .get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
    }

    fun resolveFridayFirstAdhanMillis(
        dhuhrMillis: Long,
        cityZone: java.util.TimeZone,
        fridayFirstTimeMode: String,
        fridayFirstMinutesAfterDhuhr: Int,
        fridayFirstExactTime: String
    ): Long {
        val exactFirstMins = if (fridayFirstTimeMode == "exact_time") parseTimeMinutes(fridayFirstExactTime) else null
        return if (exactFirstMins != null) {
            Calendar.getInstance(cityZone).apply {
                timeInMillis = dhuhrMillis
                set(Calendar.HOUR_OF_DAY, exactFirstMins / 60)
                set(Calendar.MINUTE, exactFirstMins % 60)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        } else {
            // "after_dhuhr" (legacy "before_dhuhr" also falls back to after_dhuhr)
            dhuhrMillis + fridayFirstMinutesAfterDhuhr.coerceIn(0, 120) * 60_000L
        }
    }

    fun resolveDisplayDhuhrOrFriday(
        dhuhrMillis: Long,
        cityZone: java.util.TimeZone,
        fridayFirstEnabled: Boolean,
        fridayFirstTimeMode: String,
        fridayFirstMinutesAfterDhuhr: Int,
        fridayFirstExactTime: String
    ): Pair<Boolean, Long> {
        return if (fridayFirstEnabled && isFridayInZone(dhuhrMillis, cityZone)) {
            true to resolveFridayFirstAdhanMillis(
                dhuhrMillis = dhuhrMillis,
                cityZone = cityZone,
                fridayFirstTimeMode = fridayFirstTimeMode,
                fridayFirstMinutesAfterDhuhr = fridayFirstMinutesAfterDhuhr,
                fridayFirstExactTime = fridayFirstExactTime
            )
        } else {
            false to dhuhrMillis
        }
    }

    fun computeFridayScheduleTimes(
        dhuhrMillisOnFriday: Long,
        cityZone: java.util.TimeZone,
        fridayFirstEnabled: Boolean,
        fridayFirstTimeMode: String,
        fridayFirstMinutesBefore: Int,
        fridayFirstMinutesAfterDhuhr: Int = 0,
        fridayFirstExactTime: String,
        fridaySecondEnabled: Boolean,
        fridaySecondMinutesAfterFirst: Int,
        preAdhanDuaEnabled: Boolean,
        preAdhanDuaMinutesBefore: Int,
        iqamaEnabled: Boolean,
        iqamaMinutesAfter: Int,
        postAthkarEnabled: Boolean = false,
        postAthkarDelayMinutes: Int = 10,
        fridaySalawatEnabled: Boolean = false,
        fridaySalawatMode: String = "after_first",
        fridaySalawatMinutesAfterFirst: Int = 5,
        fridaySalawatExactTime: String = "12:10"
    ): FridayScheduleTimes {
        val firstMillis: Long? = if (!fridayFirstEnabled) {
            null
        } else {
            resolveFridayFirstAdhanMillis(
                dhuhrMillis = dhuhrMillisOnFriday,
                cityZone = cityZone,
                fridayFirstTimeMode = fridayFirstTimeMode,
                fridayFirstMinutesAfterDhuhr = fridayFirstMinutesAfterDhuhr,
                fridayFirstExactTime = fridayFirstExactTime
            )
        }

        val preDuaMillis: Long? = if (firstMillis != null && preAdhanDuaEnabled) {
            firstMillis - preAdhanDuaMinutesBefore.coerceIn(1, 60) * 60_000L
        } else null

        val secondMillis: Long? = if (!fridaySecondEnabled) {
            null
        } else if (firstMillis != null && fridaySecondMinutesAfterFirst > 0) {
            firstMillis + fridaySecondMinutesAfterFirst.coerceIn(1, 120) * 60_000L
        } else {
            dhuhrMillisOnFriday
        }

        val iqamaBaseMillis = secondMillis ?: if (fridayFirstEnabled && !fridaySecondEnabled) firstMillis else null
        val iqamaMillis: Long? = if (iqamaBaseMillis != null && iqamaEnabled) {
            iqamaBaseMillis + iqamaMinutesAfter.coerceIn(1, 60) * 60_000L
        } else null

        val postAthkarMillis: Long? = if (iqamaBaseMillis != null && postAthkarEnabled) {
            iqamaBaseMillis + postAthkarDelayMinutes.coerceIn(1, 60) * 60_000L
        } else null

        return FridayScheduleTimes(
            preAdhanDuaMillis = preDuaMillis,
            firstAdhanMillis = firstMillis,
            salawatMillis = null,
            secondAdhanMillis = secondMillis,
            iqamaMillis = iqamaMillis,
            postAthkarMillis = postAthkarMillis
        )
    }

    fun nextTriggerMillisForOccasion(
        occasion: SpecialOccasionAlarm,
        nowMillis: Long = System.currentTimeMillis()
    ): Long? {
        val mins = parseTimeMinutes(occasion.time) ?: return null
        val pickedDate = occasion.dateMillis
        if (pickedDate != null && pickedDate > 0L) {
            val cal = Calendar.getInstance().apply {
                timeInMillis = pickedDate
                set(Calendar.HOUR_OF_DAY, mins / 60)
                set(Calendar.MINUTE, mins % 60)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            return if (cal.timeInMillis > nowMillis + 5_000L) cal.timeInMillis else null
        }
        return nextTriggerMillisForDailyTime(occasion.time, nowMillis)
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
