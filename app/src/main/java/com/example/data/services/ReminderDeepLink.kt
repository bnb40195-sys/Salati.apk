package com.example.data.services

import android.content.Intent
import com.example.data.local.DailyInspirationItem
import com.example.data.local.DailyInspirationType

sealed interface ReminderDestination {
    val nonce: Long

    data class Athkar(
        val categoryId: String,
        override val nonce: Long = System.nanoTime()
    ) : ReminderDestination

    data class DailyInspiration(
        val type: DailyInspirationType,
        val itemId: String? = null,
        override val nonce: Long = System.nanoTime()
    ) : ReminderDestination
}

object ReminderDeepLink {
    const val EXTRA_REMINDER_KIND = "extra_reminder_kind"
    const val EXTRA_ATHKAR_CATEGORY = "extra_athkar_category"
    const val EXTRA_DAILY_TYPE_ID = "extra_daily_type_id"
    const val EXTRA_DAILY_ITEM_ID = "extra_daily_item_id"

    const val KIND_ATHKAR = "athkar"
    const val KIND_DAILY_INSPIRATION = "daily_inspiration"

    const val CATEGORY_MORNING = "morning"
    const val CATEGORY_EVENING = "evening"
    const val CATEGORY_WAKEUP = "wakeup_adhkar"
    const val CATEGORY_SLEEP = "sleep_adhkar"
    const val CATEGORY_POST_PRAYER = "post_prayer"

    const val NOTIFICATION_ID_MORNING_ATHKAR = 2101
    const val NOTIFICATION_ID_EVENING_ATHKAR = 2102
    const val NOTIFICATION_ID_DAILY_BASE = 2000
    const val NOTIFICATION_ID_POST_PRAYER_START = 2200
    const val NOTIFICATION_ID_POST_PRAYER_END = 2205

    fun applyToIntent(intent: Intent, destination: ReminderDestination) {
        when (destination) {
            is ReminderDestination.Athkar -> {
                intent.putExtra(EXTRA_REMINDER_KIND, KIND_ATHKAR)
                intent.putExtra(EXTRA_ATHKAR_CATEGORY, destination.categoryId)
                intent.removeExtra(EXTRA_DAILY_TYPE_ID)
                intent.removeExtra(EXTRA_DAILY_ITEM_ID)
            }
            is ReminderDestination.DailyInspiration -> {
                intent.putExtra(EXTRA_REMINDER_KIND, KIND_DAILY_INSPIRATION)
                intent.putExtra(EXTRA_DAILY_TYPE_ID, destination.type.id)
                if (!destination.itemId.isNullOrBlank()) {
                    intent.putExtra(EXTRA_DAILY_ITEM_ID, destination.itemId)
                } else {
                    intent.removeExtra(EXTRA_DAILY_ITEM_ID)
                }
                intent.removeExtra(EXTRA_ATHKAR_CATEGORY)
            }
        }
    }

    fun fromIntent(intent: Intent?): ReminderDestination? {
        if (intent == null) return null
        return when (intent.getStringExtra(EXTRA_REMINDER_KIND)) {
            KIND_ATHKAR -> {
                val category = intent.getStringExtra(EXTRA_ATHKAR_CATEGORY)?.trim()
                if (!category.isNullOrEmpty()) {
                    ReminderDestination.Athkar(categoryId = category)
                } else {
                    null
                }
            }
            KIND_DAILY_INSPIRATION -> {
                val typeId = intent.getStringExtra(EXTRA_DAILY_TYPE_ID)?.trim()
                val type = DailyInspirationType.entries.find { it.id == typeId } ?: return null
                val itemId = intent.getStringExtra(EXTRA_DAILY_ITEM_ID)?.trim()?.takeIf { it.isNotEmpty() }
                ReminderDestination.DailyInspiration(type = type, itemId = itemId)
            }
            else -> null
        }
    }

    fun clearFromIntent(intent: Intent?) {
        if (intent == null) return
        intent.removeExtra(EXTRA_REMINDER_KIND)
        intent.removeExtra(EXTRA_ATHKAR_CATEGORY)
        intent.removeExtra(EXTRA_DAILY_TYPE_ID)
        intent.removeExtra(EXTRA_DAILY_ITEM_ID)
    }

    fun athkarCategoryForNotificationId(notificationId: Int): String? = when (notificationId) {
        NOTIFICATION_ID_MORNING_ATHKAR -> CATEGORY_MORNING
        NOTIFICATION_ID_EVENING_ATHKAR -> CATEGORY_EVENING
        PrayerNotificationManager.NOTIFICATION_ID_WAKEUP_ATHKAR -> CATEGORY_WAKEUP
        PrayerNotificationManager.NOTIFICATION_ID_SLEEP_ATHKAR -> CATEGORY_SLEEP
        in NOTIFICATION_ID_POST_PRAYER_START..NOTIFICATION_ID_POST_PRAYER_END -> CATEGORY_POST_PRAYER
        else -> null
    }

    fun dailyTypeForNotificationId(notificationId: Int): DailyInspirationType? {
        val index = notificationId - NOTIFICATION_ID_DAILY_BASE
        return DailyInspirationType.entries.getOrNull(index)
    }

    fun formatFullDailyBody(item: DailyInspirationItem, digitType: String): String {
        val parts = buildList {
            add(item.textAr.trim())
            if (item.referenceAr.isNotBlank()) {
                add("— ${item.referenceAr.trim()}")
            }
            if (item.reflectionAr.isNotBlank()) {
                add("\n${item.reflectionAr.trim()}")
            }
        }
        return DigitFormatter.format(parts.joinToString("\n"), digitType)
    }
}
