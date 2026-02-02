package com.dglistener.beta.model

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse(
    val status: String,
    val message: String,
    val data: List<NotificationPayload>
)
