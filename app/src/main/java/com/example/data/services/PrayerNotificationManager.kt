package com.example.data.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.DailyInspirationType

class PrayerNotificationManager(private val context: Context) {

    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    companion object {
        const val CHANNEL_SALAWAT = "deeni_salawat_channel"
        const val CHANNEL_ONGOING = "deeni_ongoing_prayer_channel"
        const val CHANNEL_ADHAN = "deeni_adhan_channel"
        const val CHANNEL_ADHAN_FULLSCREEN = "deeni_adhan_fullscreen_v2"
        const val CHANNEL_SILENT_REMINDERS = "deeni_silent_reminders_v1"
        const val CHANNEL_CENTER = "deeni_center_alerts"
        const val CHANNEL_DAILY_INSPIRATION = "deeni_daily_inspiration"

        const val NOTIFICATION_ID_SALAWAT = 1001
        const val NOTIFICATION_ID_ONGOING = 1002
        const val NOTIFICATION_ID_CENTER = 1003
        const val NOTIFICATION_ID_ADHAN_REMINDER = 1004
        const val NOTIFICATION_ID_ADHAN_FULLSCREEN = 1005
        const val NOTIFICATION_ID_WAKEUP_ATHKAR = 2103
        const val NOTIFICATION_ID_SLEEP_ATHKAR = 2104
        const val ACTION_STOP_ADHAN_REMINDER = "com.example.ACTION_STOP_ADHAN_REMINDER"
        const val ACTION_STOP_ADHAN_ALERT = "com.example.ACTION_STOP_ADHAN_ALERT"
        const val ACTION_STOP_ATHKAR_ALERT = "com.example.ACTION_STOP_ATHKAR_ALERT"
        const val ACTION_REPLAY_REMINDER_SOUND = "com.example.ACTION_REPLAY_REMINDER_SOUND"
        const val EXTRA_NOTIFICATION_ID = "notification_id"
        const val EXTRA_REPLAY_SOUND_ID = "extra_replay_sound_id"
        const val EXTRA_REPLAY_SOUND_URL = "extra_replay_sound_url"
        const val NOTIFICATION_ID_SURAH_BASE = 2700
    }

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Salawat Channel (High Importance with heads-up display)
            val salawatChannel = NotificationChannel(
                CHANNEL_SALAWAT,
                "تذكير الصلاة على النبي ﷺ",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعارات التذكير بالصلاة على رسول الله ﷺ بكلام وكتابة"
                enableVibration(true)
            }

            // Ongoing Prayer Channel (Low Importance so it doesn't chime repeatedly, displays in Notification Center)
            val ongoingChannel = NotificationChannel(
                CHANNEL_ONGOING,
                "مركز إشعارات الصلاة المستمر",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "إشعار مستمر في شريط الإشعارات يعرض الصلاة القادمة والوقت المتبقي ودرجة الحرارة"
                setShowBadge(false)
            }

            // Adhan Channel
            val adhanChannel = NotificationChannel(
                CHANNEL_ADHAN,
                "تنبيهات وأذان الصلاة",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تنبيهات دخول وقت الصلاة والإقامة"
                enableVibration(true)
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }

            // Dedicated Full-Screen Adhan Channel (no system chime so MediaPlayer Adhan plays cleanly)
            val adhanFullScreenChannel = NotificationChannel(
                CHANNEL_ADHAN_FULLSCREEN,
                "رسالة الأذان الكبيرة وشاشة القفل",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعار الأذان الكبير على شاشة القفل مع صوت الأذان المخصص"
                enableVibration(true)
                setSound(null, null)
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
                setBypassDnd(true)
                setShowBadge(true)
            }

            // Dedicated Silent Reminders Channel (for silent Surah reminders, occasions, and gradual Athkar steps)
            val silentRemindersChannel = NotificationChannel(
                CHANNEL_SILENT_REMINDERS,
                "التذكيرات الصامتة (السور والمناسبات والأذكار)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعارات نصية هادئة بدون صوت أو اهتزاز"
                setSound(null, null)
                enableVibration(false)
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }

            // Center Alerts Channel
            val centerChannel = NotificationChannel(
                CHANNEL_CENTER,
                "مركز إشعارات ديني",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعارات مركز الإشعارات الفورية والتنبيهات المباشرة"
                enableVibration(true)
                setShowBadge(true)
            }

            val dailyInspirationChannel = NotificationChannel(
                CHANNEL_DAILY_INSPIRATION,
                "تذكير آية ومقولة وحكمة وحديث اليوم",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعارات التذكير اليومي بالآية القرآنية والمقولة والحكمة والحديث الشريف"
                enableVibration(true)
            }

            notificationManager.createNotificationChannel(salawatChannel)
            notificationManager.createNotificationChannel(ongoingChannel)
            notificationManager.createNotificationChannel(adhanChannel)
            notificationManager.createNotificationChannel(adhanFullScreenChannel)
            notificationManager.createNotificationChannel(silentRemindersChannel)
            notificationManager.createNotificationChannel(centerChannel)
            notificationManager.createNotificationChannel(dailyInspirationChannel)
        }
    }

    fun showSalawatNotification(
        title: String = "🕌 تذكير بالصلاة على النبي ﷺ",
        message: String = "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى سَيِّدِنَا وَنَبِيِّنَا مُحَمَّدٍ ﷺ",
        replaySoundId: String? = null,
        replaySoundUrl: String? = null
    ) {
        try {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val builder = NotificationCompat.Builder(context, CHANNEL_SALAWAT)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)

            if (!replaySoundId.isNullOrBlank() && replaySoundId != "vibrate_only" && replaySoundId != "silent") {
                val replayIntent = Intent(context, AdhanReminderStopReceiver::class.java).apply {
                    action = ACTION_REPLAY_REMINDER_SOUND
                    putExtra(EXTRA_NOTIFICATION_ID, NOTIFICATION_ID_SALAWAT)
                    putExtra(EXTRA_REPLAY_SOUND_ID, replaySoundId)
                    if (!replaySoundUrl.isNullOrBlank()) {
                        putExtra(EXTRA_REPLAY_SOUND_URL, replaySoundUrl)
                    }
                }
                val replayPendingIntent = PendingIntent.getBroadcast(
                    context,
                    NOTIFICATION_ID_SALAWAT + 900,
                    replayIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder.addAction(android.R.drawable.ic_media_play, "إعادة تشغيل", replayPendingIntent)

                val stopIntent = Intent(context, AdhanReminderStopReceiver::class.java).apply {
                    action = ACTION_STOP_ATHKAR_ALERT
                    putExtra(EXTRA_NOTIFICATION_ID, NOTIFICATION_ID_SALAWAT)
                }
                val stopPendingIntent = PendingIntent.getBroadcast(
                    context,
                    NOTIFICATION_ID_SALAWAT + 500,
                    stopIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder.addAction(android.R.drawable.ic_media_pause, "إيقاف الصوت", stopPendingIntent)
            }

            notificationManager.notify(NOTIFICATION_ID_SALAWAT, builder.build())
        } catch (e: Exception) {
            // Notifications may be disabled by system
        }
    }

    fun updateOngoingPrayerNotification(
        cityName: String,
        nextPrayerName: String,
        nextPrayerTimeFormatted: String,
        countdownText: String,
        prePrayerCountdownText: String = "",
        temperatureText: String,
        enabled: Boolean = true
    ) {
        if (!enabled) {
            cancelOngoingNotification()
            return
        }
        try {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                1,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val title = "ديني • $cityName ($temperatureText)"
            val shortContent = "الصلاة القادمة: $nextPrayerName @ $nextPrayerTimeFormatted (متبقي $countdownText)"

            val bigTextBuilder = StringBuilder()
            bigTextBuilder.append("🕌 متبقي على صلاة $nextPrayerName: $countdownText (عند $nextPrayerTimeFormatted)\n")
            if (prePrayerCountdownText.isNotEmpty()) {
                bigTextBuilder.append("🔔 تنبيه الدعاء قبل الصلاة: $prePrayerCountdownText\n")
            }
            bigTextBuilder.append("☀️ درجة الحرارة الحالية: $temperatureText\n")
            bigTextBuilder.append("«اللهم أعنا على ذكرك وشكرك وحسن عبادتك»")

            val builder = NotificationCompat.Builder(context, CHANNEL_ONGOING)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(shortContent)
                .setStyle(NotificationCompat.BigTextStyle().bigText(bigTextBuilder.toString()))
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setOngoing(true)
                .setContentIntent(pendingIntent)

            notificationManager.notify(NOTIFICATION_ID_ONGOING, builder.build())
        } catch (e: Exception) {
            // Notifications may be restricted
        }
    }

    fun cancelOngoingNotification() {
        try {
            notificationManager.cancel(NOTIFICATION_ID_ONGOING)
        } catch (e: Exception) {
            // ignore
        }
    }

    fun postCenterNotification(
        title: String = "مركز إشعارات ديني 🕌",
        message: String = "اللهم اجعلنا مقيمي الصلاة ومن ذريتنا ربنا وتقبل دعاء",
        subText: String = "مركز الإشعارات والتنبيهات",
        prayerCountdown: String = "",
        prePrayerCountdown: String = "",
        temperatureText: String = ""
    ) {
        try {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                2,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val bigTextBuilder = StringBuilder()
            bigTextBuilder.append(message).append("\n\n")
            if (prayerCountdown.isNotEmpty()) {
                bigTextBuilder.append("🕌 الوقت المتبقي للصلاة: ").append(prayerCountdown).append("\n")
            }
            if (prePrayerCountdown.isNotEmpty()) {
                bigTextBuilder.append("🔔 التذكير قبل الصلاة: ").append(prePrayerCountdown).append("\n")
            }
            if (temperatureText.isNotEmpty()) {
                bigTextBuilder.append("☀️ درجة الحرارة: ").append(temperatureText).append("\n")
            }
            bigTextBuilder.append("«الصلاة عماد الدين، فحافظ عليها في وقتها»")

            val builder = NotificationCompat.Builder(context, CHANNEL_CENTER)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(if (prayerCountdown.isNotEmpty()) "متبقي $prayerCountdown | $temperatureText" else message)
                .setSubText(subText)
                .setStyle(NotificationCompat.BigTextStyle().bigText(bigTextBuilder.toString()))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)

            notificationManager.notify(NOTIFICATION_ID_CENTER, builder.build())
        } catch (e: Exception) {
            // Notifications may be restricted
        }
    }

    fun showAdhanReminderNotification(
        title: String = "🔔 تذكير الأذان",
        message: String = "اقترب موعد الأذان، استعد للصلاة والوضوء",
        replaySoundId: String? = null,
        replaySoundUrl: String? = null
    ) {
        try {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                3,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val stopIntent = Intent(context, AdhanReminderStopReceiver::class.java).apply {
                action = ACTION_STOP_ADHAN_REMINDER
            }
            val stopPendingIntent = PendingIntent.getBroadcast(
                context,
                NOTIFICATION_ID_ADHAN_REMINDER,
                stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val builder = NotificationCompat.Builder(context, CHANNEL_ADHAN)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)

            if (!replaySoundId.isNullOrBlank() && replaySoundId != "vibrate_only" && replaySoundId != "silent") {
                val replayIntent = Intent(context, AdhanReminderStopReceiver::class.java).apply {
                    action = ACTION_REPLAY_REMINDER_SOUND
                    putExtra(EXTRA_NOTIFICATION_ID, NOTIFICATION_ID_ADHAN_REMINDER)
                    putExtra(EXTRA_REPLAY_SOUND_ID, replaySoundId)
                    if (!replaySoundUrl.isNullOrBlank()) {
                        putExtra(EXTRA_REPLAY_SOUND_URL, replaySoundUrl)
                    }
                }
                val replayPendingIntent = PendingIntent.getBroadcast(
                    context,
                    NOTIFICATION_ID_ADHAN_REMINDER + 900,
                    replayIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder.addAction(android.R.drawable.ic_media_play, "إعادة تشغيل", replayPendingIntent)
            }
            builder.addAction(android.R.drawable.ic_media_pause, "إيقاف تذكير الأذان", stopPendingIntent)

            notificationManager.notify(NOTIFICATION_ID_ADHAN_REMINDER, builder.build())
        } catch (_: Exception) {
        }
    }

    fun cancelAdhanReminderNotification() {
        try {
            notificationManager.cancel(NOTIFICATION_ID_ADHAN_REMINDER)
        } catch (_: Exception) {
        }
    }

    fun buildAdhanAlertNotification(
        prayerName: String,
        prayerTime: String,
        cityName: String,
        isFullScreenMode: Boolean,
        muadhinName: String = "",
        soundId: String = "raw_adhan_complete",
        soundUrl: String? = null,
        prayerTypeName: String = "",
        audioStartedByService: Boolean = false,
        allowFullScreenIntent: Boolean = isFullScreenMode
    ): android.app.Notification {
        val mainIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val mainPendingIntent = PendingIntent.getActivity(
            context,
            40,
            mainIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val fullScreenIntent = Intent(context, com.example.FullScreenAdhanActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("prayer_name", prayerName)
            putExtra("prayer_time", prayerTime)
            putExtra("city_name", cityName)
            if (prayerTypeName.isNotBlank()) putExtra("prayer_type", prayerTypeName)
            if (muadhinName.isNotBlank()) putExtra("muadhin_name", muadhinName)
            if (soundId.isNotBlank()) putExtra("sound_id", soundId)
            if (!soundUrl.isNullOrBlank()) putExtra("sound_url", soundUrl)
            putExtra(AdhanAlertForegroundService.EXTRA_AUDIO_STARTED_BY_SERVICE, audioStartedByService)
            putExtra(AdhanAlertForegroundService.EXTRA_LAUNCH_TOKEN, System.currentTimeMillis())
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            41,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(context, AdhanReminderStopReceiver::class.java).apply {
            action = ACTION_STOP_ADHAN_ALERT
        }
        val stopPendingIntent = PendingIntent.getBroadcast(
            context,
            NOTIFICATION_ID_ADHAN_FULLSCREEN + 500,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val isFajr = prayerTypeName == com.example.data.models.PrayerType.FAJR.name || prayerName.contains("الفجر")
        val adhanLines = AdhanTextCatalog.getWrittenAdhanLines(isFajr)
        val displayMuadhin = muadhinName.takeIf { it.isNotBlank() }?.let { " • بصوت $it" }.orEmpty()
        val displayTime = prayerTime.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
        val title = "🕌 الله أكبر • حان الآن أذان $prayerName$displayTime"
        val shortMessage = "الله أكبر، الله أكبر • دخل وقت $prayerName في $cityName$displayMuadhin"
        val bigMessage = buildString {
            append("حان الآن موعد أذان ").append(prayerName)
            if (prayerTime.isNotBlank()) append(" الساعة ").append(prayerTime)
            if (cityName.isNotBlank()) append(" في ").append(cityName)
            if (muadhinName.isNotBlank()) append("\nبصوت: ").append(muadhinName)
            append("\n\n【 نص الأذان مكتوباً 】\n")
            append(adhanLines.joinToString("\n"))
            append("\n\n【 الدعاء بعد الأذان 】\n")
            append(AdhanTextCatalog.POST_ADHAN_DUA_AR)
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ADHAN_FULLSCREEN)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(shortMessage)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .setBigContentTitle(title)
                    .bigText(bigMessage)
                    .setSummaryText("رسالة الأذان الكبيرة • ديني")
            )
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(if (isFullScreenMode) fullScreenPendingIntent else mainPendingIntent)
            .addAction(android.R.drawable.ic_menu_view, "شاشة الأذان", fullScreenPendingIntent)

        if (soundId.isNotBlank() && soundId != "vibrate_only" && soundId != "silent") {
            val replayIntent = Intent(context, AdhanReminderStopReceiver::class.java).apply {
                action = ACTION_REPLAY_REMINDER_SOUND
                putExtra(EXTRA_NOTIFICATION_ID, NOTIFICATION_ID_ADHAN_FULLSCREEN)
                putExtra(EXTRA_REPLAY_SOUND_ID, soundId)
                if (!soundUrl.isNullOrBlank()) {
                    putExtra(EXTRA_REPLAY_SOUND_URL, soundUrl)
                }
            }
            val replayPendingIntent = PendingIntent.getBroadcast(
                context,
                NOTIFICATION_ID_ADHAN_FULLSCREEN + 900,
                replayIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(android.R.drawable.ic_media_play, "إعادة الأذان", replayPendingIntent)
        }
        builder.addAction(android.R.drawable.ic_media_pause, "إيقاف الأذان", stopPendingIntent)

        if (isFullScreenMode && allowFullScreenIntent) {
            builder.setFullScreenIntent(fullScreenPendingIntent, true)
        }
        return builder.build()
    }

    fun buildForegroundAlertAudioNotification(
        title: String,
        body: String,
        soundId: String,
        soundUrl: String?,
        targetNotificationId: Int
    ): android.app.Notification {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            targetNotificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = Intent(context, AdhanReminderStopReceiver::class.java).apply {
            action = ACTION_STOP_ATHKAR_ALERT
            putExtra(EXTRA_NOTIFICATION_ID, targetNotificationId)
        }
        val stopPendingIntent = PendingIntent.getBroadcast(
            context,
            AdhanAlertForegroundService.FOREGROUND_ALERT_NOTIFICATION_ID + 500,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val replayIntent = Intent(context, AdhanReminderStopReceiver::class.java).apply {
            action = ACTION_REPLAY_REMINDER_SOUND
            putExtra(EXTRA_NOTIFICATION_ID, targetNotificationId)
            putExtra(EXTRA_REPLAY_SOUND_ID, soundId)
            if (!soundUrl.isNullOrBlank()) putExtra(EXTRA_REPLAY_SOUND_URL, soundUrl)
        }
        val replayPendingIntent = PendingIntent.getBroadcast(
            context,
            AdhanAlertForegroundService.FOREGROUND_ALERT_NOTIFICATION_ID + 900,
            replayIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(context, CHANNEL_ADHAN_FULLSCREEN)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body.ifBlank { "تشغيل صوت التذكير في الخلفية" })
            .setStyle(NotificationCompat.BigTextStyle().bigText(body.ifBlank { title }))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .addAction(android.R.drawable.ic_media_play, "إعادة تشغيل", replayPendingIntent)
            .addAction(android.R.drawable.ic_media_pause, "إيقاف الصوت", stopPendingIntent)
            .build()
    }

    fun showAdhanAlertNotification(
        prayerName: String,
        prayerTime: String,
        cityName: String,
        isFullScreenMode: Boolean,
        muadhinName: String = "",
        soundId: String = "raw_adhan_complete",
        soundUrl: String? = null,
        prayerTypeName: String = "",
        audioStartedByService: Boolean = false,
        allowFullScreenIntent: Boolean = isFullScreenMode
    ) {
        try {
            val notification = buildAdhanAlertNotification(
                prayerName = prayerName,
                prayerTime = prayerTime,
                cityName = cityName,
                isFullScreenMode = isFullScreenMode,
                muadhinName = muadhinName,
                soundId = soundId,
                soundUrl = soundUrl,
                prayerTypeName = prayerTypeName,
                audioStartedByService = audioStartedByService,
                allowFullScreenIntent = allowFullScreenIntent
            )
            notificationManager.notify(NOTIFICATION_ID_ADHAN_FULLSCREEN, notification)
        } catch (_: Exception) {
        }
    }

    fun showDailyInspirationNotification(
        notificationId: Int,
        title: String,
        body: String,
        type: DailyInspirationType? = null,
        itemId: String? = null
    ) {
        try {
            val resolvedType = type ?: ReminderDeepLink.dailyTypeForNotificationId(notificationId)
            val intent = Intent(context, MainActivity::class.java).apply {
                action = "com.example.OPEN_DAILY_$notificationId"
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                if (resolvedType != null) {
                    ReminderDeepLink.applyToIntent(
                        this,
                        ReminderDestination.DailyInspiration(type = resolvedType, itemId = itemId)
                    )
                }
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val builder = NotificationCompat.Builder(context, CHANNEL_DAILY_INSPIRATION)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)

            notificationManager.notify(notificationId, builder.build())
        } catch (_: Exception) {
        }
    }

    fun showAthkarReminderNotification(
        notificationId: Int,
        title: String,
        body: String,
        withAudioStopAction: Boolean = false,
        athkarCategoryId: String? = null,
        replaySoundId: String? = null,
        replaySoundUrl: String? = null
    ) {
        try {
            val resolvedCategory = athkarCategoryId?.takeIf { it.isNotBlank() }
                ?: ReminderDeepLink.athkarCategoryForNotificationId(notificationId)
            val intent = Intent(context, MainActivity::class.java).apply {
                action = "com.example.OPEN_ATHKAR_$notificationId"
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                if (resolvedCategory != null) {
                    ReminderDeepLink.applyToIntent(
                        this,
                        ReminderDestination.Athkar(categoryId = resolvedCategory)
                    )
                }
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val isSilent = replaySoundId.isNullOrBlank() || replaySoundId == "silent"
            val hasAudibleSound = !isSilent && replaySoundId != "vibrate_only"
            val channelId = if (isSilent) CHANNEL_SILENT_REMINDERS else CHANNEL_ADHAN

            val builder = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setAutoCancel(true)
                .setSilent(isSilent)
                .setContentIntent(pendingIntent)

            if (hasAudibleSound) {
                val replayIntent = Intent(context, AdhanReminderStopReceiver::class.java).apply {
                    action = ACTION_REPLAY_REMINDER_SOUND
                    putExtra(EXTRA_NOTIFICATION_ID, notificationId)
                    putExtra(EXTRA_REPLAY_SOUND_ID, replaySoundId)
                    if (!replaySoundUrl.isNullOrBlank()) {
                        putExtra(EXTRA_REPLAY_SOUND_URL, replaySoundUrl)
                    }
                }
                val replayPendingIntent = PendingIntent.getBroadcast(
                    context,
                    notificationId + 900,
                    replayIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder.addAction(android.R.drawable.ic_media_play, "إعادة تشغيل", replayPendingIntent)
            }

            if (withAudioStopAction && hasAudibleSound) {
                val stopIntent = Intent(context, AdhanReminderStopReceiver::class.java).apply {
                    action = ACTION_STOP_ATHKAR_ALERT
                    putExtra(EXTRA_NOTIFICATION_ID, notificationId)
                }
                val stopPendingIntent = PendingIntent.getBroadcast(
                    context,
                    notificationId + 500,
                    stopIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder.addAction(android.R.drawable.ic_media_pause, "إيقاف الصوت", stopPendingIntent)
            }

            notificationManager.notify(notificationId, builder.build())
        } catch (_: Exception) {
        }
    }

    fun showSurahReminderNotification(
        notificationId: Int,
        title: String,
        body: String,
        surahNumber: Int? = null,
        replaySoundId: String? = null,
        replaySoundUrl: String? = null
    ) {
        try {
            val intent = Intent(context, MainActivity::class.java).apply {
                action = "com.example.OPEN_SURAH_REMINDER_$notificationId"
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(MainActivity.EXTRA_OPEN_TAB, "QURAN")
                if (surahNumber != null && surahNumber in 1..114) {
                    putExtra("extra_open_surah_number", surahNumber)
                }
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val isSilent = replaySoundId.isNullOrBlank() || replaySoundId == "silent"
            val hasAudibleSound = !isSilent && replaySoundId != "vibrate_only"
            val channelId = if (isSilent) CHANNEL_SILENT_REMINDERS else CHANNEL_ADHAN

            val builder = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setAutoCancel(true)
                .setSilent(isSilent)
                .setContentIntent(pendingIntent)

            if (hasAudibleSound) {
                val replayIntent = Intent(context, AdhanReminderStopReceiver::class.java).apply {
                    action = ACTION_REPLAY_REMINDER_SOUND
                    putExtra(EXTRA_NOTIFICATION_ID, notificationId)
                    putExtra(EXTRA_REPLAY_SOUND_ID, replaySoundId)
                    if (!replaySoundUrl.isNullOrBlank()) {
                        putExtra(EXTRA_REPLAY_SOUND_URL, replaySoundUrl)
                    }
                }
                val replayPendingIntent = PendingIntent.getBroadcast(
                    context,
                    notificationId + 900,
                    replayIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder.addAction(android.R.drawable.ic_media_play, "إعادة تشغيل", replayPendingIntent)

                val stopIntent = Intent(context, AdhanReminderStopReceiver::class.java).apply {
                    action = ACTION_STOP_ATHKAR_ALERT
                    putExtra(EXTRA_NOTIFICATION_ID, notificationId)
                }
                val stopPendingIntent = PendingIntent.getBroadcast(
                    context,
                    notificationId + 500,
                    stopIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder.addAction(android.R.drawable.ic_media_pause, "إيقاف الصوت", stopPendingIntent)
            }

            notificationManager.notify(notificationId, builder.build())
        } catch (_: Exception) {
        }
    }

    fun showSpecialOccasionNotification(
        notificationId: Int,
        title: String,
        body: String,
        replaySoundId: String? = null,
        replaySoundUrl: String? = null
    ) {
        try {
            val intent = Intent(context, MainActivity::class.java).apply {
                action = "com.example.OPEN_OCCASION_$notificationId"
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val isSilent = replaySoundId.isNullOrBlank() || replaySoundId == "silent"
            val hasAudibleSound = !isSilent && replaySoundId != "vibrate_only"
            val channelId = if (isSilent) CHANNEL_SILENT_REMINDERS else CHANNEL_ADHAN

            val builder = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setAutoCancel(true)
                .setSilent(isSilent)
                .setContentIntent(pendingIntent)

            if (hasAudibleSound) {
                val replayIntent = Intent(context, AdhanReminderStopReceiver::class.java).apply {
                    action = ACTION_REPLAY_REMINDER_SOUND
                    putExtra(EXTRA_NOTIFICATION_ID, notificationId)
                    putExtra(EXTRA_REPLAY_SOUND_ID, replaySoundId)
                    if (!replaySoundUrl.isNullOrBlank()) {
                        putExtra(EXTRA_REPLAY_SOUND_URL, replaySoundUrl)
                    }
                }
                val replayPendingIntent = PendingIntent.getBroadcast(
                    context,
                    notificationId + 900,
                    replayIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder.addAction(android.R.drawable.ic_media_play, "إعادة تشغيل", replayPendingIntent)

                val stopIntent = Intent(context, AdhanReminderStopReceiver::class.java).apply {
                    action = ACTION_STOP_ATHKAR_ALERT
                    putExtra(EXTRA_NOTIFICATION_ID, notificationId)
                }
                val stopPendingIntent = PendingIntent.getBroadcast(
                    context,
                    notificationId + 500,
                    stopIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder.addAction(android.R.drawable.ic_media_pause, "إيقاف الصوت", stopPendingIntent)
            }

            notificationManager.notify(notificationId, builder.build())
        } catch (_: Exception) {
        }
    }

    fun cancelAthkarNotification(notificationId: Int) {
        try {
            notificationManager.cancel(notificationId)
        } catch (_: Exception) {
        }
    }
}
