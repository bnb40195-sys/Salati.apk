package com.example

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AlertSoundsCatalog
import com.example.data.local.AppPreferences
import com.example.data.local.CustomContentManager
import com.example.data.local.IslamicDataset
import com.example.data.local.SurahReminder
import com.example.data.local.SurahRemindersDefaults
import com.example.data.local.SurahRemindersStore
import com.example.data.services.AdhanReminderStopReceiver
import com.example.data.services.PrayerNotificationManager
import com.example.data.services.ReminderAlarmReceiver
import com.example.data.services.SmartVoiceManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SurahRemindersAndSoundsRobolectricTest {

    @Test
    fun newBundledSounds_areRegisteredNormalizedAndMappedToValidRawResources() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val voiceManager = SmartVoiceManager(context)
        val expectedIds = listOf(
            "raw_pre_adhan_ayah_1" to R.raw.pre_adhan_ayah_1,
            "raw_pre_adhan_ayah_2" to R.raw.pre_adhan_ayah_2,
            "raw_athkar_after_prayer_alafasy" to R.raw.athkar_after_prayer_alafasy
        )
        try {
            expectedIds.forEach { (id, expectedRes) ->
                assertTrue(
                    "Sound $id should exist in builtInAlertSounds",
                    AlertSoundsCatalog.builtInAlertSounds.any { it.id == id }
                )
                assertEquals(id, AlertSoundsCatalog.normalizeSoundId(id))
                assertEquals(expectedRes, voiceManager.resolveRawResId(id))
                assertEquals(expectedRes, ReminderAlarmReceiver.resolveRawResId(id))
                assertTrue(
                    "Sound $id should exist in IslamicDataset.adhanList",
                    IslamicDataset.adhanList.any { it.first.first == id }
                )
            }
        } finally {
            voiceManager.release()
        }
    }

    @Test
    fun customContentManager_mergesMissingNewPresetSoundsForExistingUsers() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("test_custom_content_merge", Context.MODE_PRIVATE)
        prefs.edit().putString(
            "custom_adhans_v3",
            """[{"id":"raw_adhan_complete","nameAr":"الأذان الكامل","descriptionAr":"وصف","audioUrl":"android.resource://com.example/raw/adhan_complete","category":"adhan","isPreset":true}]"""
        ).commit()

        val manager = CustomContentManager(context)
        val defaultIds = manager.adhanAudios.value.map { it.id }.toSet()
        assertTrue(defaultIds.contains("raw_pre_adhan_ayah_1"))
        assertTrue(defaultIds.contains("raw_pre_adhan_ayah_2"))
        assertTrue(defaultIds.contains("raw_athkar_after_prayer_alafasy"))
    }

    @Test
    fun appPreferences_handlesPostPrayerSoundStringAndAudioEnabledBooleanWithoutKeyCollision() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appPrefs = AppPreferences(context)

        appPrefs.setReminderToggles(
            postPrayerAthkar = true,
            postPrayerSound = false,
            postPrayerFull = true,
            iqama = true,
            suhoor = false,
            iftar = false,
            morning = true,
            evening = true
        )
        assertFalse(appPrefs.postPrayerAudioEnabled.value)

        appPrefs.setPostPrayerAudioEnabled(true)
        assertTrue(appPrefs.postPrayerAudioEnabled.value)

        appPrefs.setPostPrayerAthkarSound("raw_athkar_after_prayer_alafasy")
        assertEquals("raw_athkar_after_prayer_alafasy", appPrefs.postPrayerAthkarSound.value)

        // Re-instantiate to verify persistence and no ClassCastException
        val reloaded = AppPreferences(context)
        assertTrue(reloaded.postPrayerAudioEnabled.value)
        assertEquals("raw_athkar_after_prayer_alafasy", reloaded.postPrayerAthkarSound.value)
    }

    @Test
    fun surahRemindersStore_defaultsIncludeKahfOnFridayAndCrudPersists() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("test_surah_reminders", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()

        val store = SurahRemindersStore(prefs)
        val defaults = store.surahReminders.value
        assertTrue(defaults.isNotEmpty())

        val kahf = defaults.find { it.surahNumber == 18 }
        assertNotNull(kahf)
        assertEquals(AlertSoundsCatalog.SILENT_SOUND_ID, kahf!!.soundId)
        assertEquals(AlertSoundsCatalog.SILENT_SOUND_NAME, kahf.soundName)
        assertTrue(kahf.isDueOn(Calendar.FRIDAY))
        assertFalse(kahf.isDueOn(Calendar.MONDAY))
        assertEquals("كل يوم جمعة", kahf.formatRepeatDaysAr())

        val mulk = defaults.find { it.surahNumber == 67 }
        assertNotNull(mulk)
        assertEquals(AlertSoundsCatalog.SILENT_SOUND_ID, mulk!!.soundId)
        assertTrue(mulk.isDaily())
        assertTrue(mulk.isDueOn(Calendar.TUESDAY))

        assertEquals(AlertSoundsCatalog.SILENT_SOUND_ID, AlertSoundsCatalog.normalizeSoundId("silent"))
        assertEquals(AlertSoundsCatalog.SILENT_SOUND_NAME, AlertSoundsCatalog.resolveSoundName("silent"))

        val futureCal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 5)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val custom = SurahReminder(
            id = "custom_baqarah",
            surahNumber = 2,
            surahNameAr = "البقرة",
            titleAr = "ورد سورة البقرة",
            noteAr = "أخذها بركة",
            repeatDays = setOf(Calendar.MONDAY, Calendar.THURSDAY),
            time = "05:30",
            soundId = AlertSoundsCatalog.SILENT_SOUND_ID,
            soundName = AlertSoundsCatalog.SILENT_SOUND_NAME,
            isEnabled = true,
            dateMillis = futureCal.timeInMillis,
            dateLabelAr = "تاريخ محدد من التقويم"
        )
        store.upsertReminder(custom)

        val reloaded = SurahRemindersStore(prefs).surahReminders.value
        val savedCustom = reloaded.find { it.id == "custom_baqarah" }
        assertNotNull(savedCustom)
        assertEquals("05:30", savedCustom!!.time)
        assertEquals(AlertSoundsCatalog.SILENT_SOUND_ID, savedCustom.soundId)
        assertEquals(futureCal.timeInMillis, savedCustom.dateMillis)
        assertEquals("تاريخ محدد من التقويم", savedCustom.formatScheduleLabelAr())
        assertTrue(
            savedCustom.isDueOnDate(
                futureCal.get(Calendar.YEAR),
                futureCal.get(Calendar.MONTH),
                futureCal.get(Calendar.DAY_OF_MONTH),
                futureCal.get(Calendar.DAY_OF_WEEK)
            )
        )

        val nextTrigger = savedCustom.nextTriggerMillis(System.currentTimeMillis())
        assertNotNull(nextTrigger)
        assertTrue(nextTrigger!! > System.currentTimeMillis())

        store.toggleReminder("custom_baqarah", false)
        assertFalse(store.surahReminders.value.first { it.id == "custom_baqarah" }.isEnabled)

        store.deleteReminder("custom_baqarah")
        assertTrue(store.surahReminders.value.none { it.id == "custom_baqarah" })

        store.resetToDefaults()
        assertEquals(SurahRemindersDefaults.getDefaults().size, store.surahReminders.value.size)
        assertTrue(store.surahReminders.value.all { it.soundId == AlertSoundsCatalog.SILENT_SOUND_ID })
    }

    @Test
    fun replayReceiver_invokesReplayCallbackWithSoundExtras() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        var replayedId: String? = null
        var replayedUrl: String? = null
        AdhanReminderStopReceiver.onReplayRequested = { id, url ->
            replayedId = id
            replayedUrl = url
        }
        try {
            val intent = Intent(context, AdhanReminderStopReceiver::class.java).apply {
                action = PrayerNotificationManager.ACTION_REPLAY_REMINDER_SOUND
                putExtra(PrayerNotificationManager.EXTRA_REPLAY_SOUND_ID, "raw_pre_adhan_ayah_1")
                putExtra(PrayerNotificationManager.EXTRA_REPLAY_SOUND_URL, "android.resource://com.example/raw/pre_adhan_ayah_1")
            }
            AdhanReminderStopReceiver().onReceive(context, intent)
            assertEquals("raw_pre_adhan_ayah_1", replayedId)
            assertEquals("android.resource://com.example/raw/pre_adhan_ayah_1", replayedUrl)
        } finally {
            AdhanReminderStopReceiver.onReplayRequested = null
        }
    }

    @Test
    fun resolveBundledResourceUri_rewritesLegacyComExampleAuthorityToPackageName() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pkg = context.packageName
        listOf(
            "android.resource://com.example/raw/pre_adhan_ayah_1" to "android.resource://$pkg/raw/pre_adhan_ayah_1",
            "android.resource://com.example/raw/pre_adhan_ayah_2" to "android.resource://$pkg/raw/pre_adhan_ayah_2",
            "android.resource://com.example/raw/athkar_after_prayer_alafasy" to "android.resource://$pkg/raw/athkar_after_prayer_alafasy"
        ).forEach { (legacyUri, expectedUri) ->
            assertEquals(expectedUri, ReminderAlarmReceiver.resolveBundledResourceUri(context, legacyUri).toString())
        }
    }
}
