package com.dglistener.beta.repository

import android.content.Context
import android.content.SharedPreferences
import com.dglistener.beta.Constants

class NotificationRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        Constants.NOTIFICATION_CACHE_PREFS,
        Context.MODE_PRIVATE
    )

    fun isNotificationSent(uniqueKey: String): Boolean {
        val sentSet = getSentNotificationKeys()
        return sentSet.contains(uniqueKey)
    }

    fun markNotificationAsSent(uniqueKey: String) {
        val sentSet = getSentNotificationKeys().toMutableSet()

        if (sentSet.size >= Constants.MAX_CACHE_SIZE) {
            sentSet.clear()
        }

        sentSet.add(uniqueKey)
        saveSentNotificationKeys(sentSet)
    }

    private fun getSentNotificationKeys(): Set<String> {
        return try {
            prefs.getStringSet(Constants.SENT_NOTIFICATIONS_KEY, emptySet()) ?: emptySet()
        } catch (e: Exception) {
            emptySet()
        }
    }

    private fun saveSentNotificationKeys(keys: Set<String>) {
        try {
            prefs.edit().putStringSet(Constants.SENT_NOTIFICATIONS_KEY, keys).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun clearCache() {
        prefs.edit().clear().apply()
    }
}
