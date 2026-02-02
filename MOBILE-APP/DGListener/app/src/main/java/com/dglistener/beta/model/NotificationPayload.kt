package com.dglistener.beta.model

import kotlinx.serialization.Serializable

@Serializable
data class NotificationPayload(
    val id: Int? = null,
    val deviceId: String? = null,
    val packageName: String? = null,
    val appName: String? = null,
    val title: String? = null,
    val text: String? = null,
    val subText: String? = null,
    val bigText: String? = null,
    val postedAt: String? = null,
    val amountDetected: String? = null
)
