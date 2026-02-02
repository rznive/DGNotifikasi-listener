package com.dglistener.beta

object Constants {
    const val BACKEND_URL = "https://be-dana-listener.vercel.app/api/notifications"
    const val NOTIFICATION_CACHE_PREFS = "notification_sent_cache"
    const val SENT_NOTIFICATIONS_KEY = "sent_notifications"
    const val MAX_CACHE_SIZE = 5000
    const val PERMISSION_REFRESH_INTERVAL = 2000L

    val NOTIFICATION_WHITELIST = setOf(
        "id.dana",
        "com.gojek.gopay",
    )
}
