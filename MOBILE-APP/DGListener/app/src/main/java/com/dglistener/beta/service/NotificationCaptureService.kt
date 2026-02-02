package com.dglistener.beta.service

import android.app.Notification
import android.content.pm.PackageManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.dglistener.beta.Constants
import com.dglistener.beta.model.NotificationPayload
import com.dglistener.beta.repository.NotificationRepository
import com.dglistener.beta.utils.NotificationUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class NotificationCaptureService : NotificationListenerService() {

    companion object {
        private const val TAG = "NotificationCaptureService"
    }

    private lateinit var notificationRepository: NotificationRepository

    override fun onCreate() {
        super.onCreate()
        notificationRepository = NotificationRepository(this)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        try {
            val packageName = sbn.packageName
            if (packageName == this.packageName) return
            if (!Constants.NOTIFICATION_WHITELIST.contains(packageName)) return

            val notification = sbn.notification
            val extras = notification.extras

            val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: ""
            val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
            val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()
            val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
            val postedAt = DateTimeFormatter.ISO_OFFSET_DATE_TIME
                .withZone(ZoneId.systemDefault())
                .format(Instant.ofEpochMilli(sbn.postTime))
            val amountDetected = NotificationUtils.detectRupiahAmount(title, text, bigText)

            val uniqueKey = "${packageName}_${postedAt}_$title"

            if (notificationRepository.isNotificationSent(uniqueKey)) {
                Log.d(TAG, "Notification already sent, skipping: $uniqueKey")
                return
            }

            val appName = getAppName(packageName)

            val payload = NotificationPayload(
                id = null,
                packageName = packageName,
                appName = appName,
                title = title,
                text = text,
                subText = subText,
                bigText = bigText,
                postedAt = postedAt,
                amountDetected = amountDetected
            )

            Log.d(TAG, "Captured Notification: $payload")

            NotificationCaptureServiceHolder.notify(payload)
            sendNotificationToBackend(payload, uniqueKey)

        } catch (e: Exception) {
            Log.e(TAG, "Error processing notification", e)
        }
    }

    private fun getAppName(packageName: String): String {
        return try {
            val applicationInfo = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(applicationInfo).toString()
        } catch (e: PackageManager.NameNotFoundException) {
            packageName
        }
    }

    private fun sendNotificationToBackend(payload: NotificationPayload, uniqueKey: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val client = OkHttpClient()
                val json = Json.encodeToString(payload)
                val requestBody = json.toRequestBody("application/json; charset=utf-8".toMediaType())
                val request = Request.Builder()
                    .url(Constants.BACKEND_URL)
                    .post(requestBody)
                    .build()

                val response = client.newCall(request).execute()

                if (response.isSuccessful) {
                    notificationRepository.markNotificationAsSent(uniqueKey)
                    Log.d(TAG, "Notification sent successfully and marked: $uniqueKey")
                } else {
                    Log.w(TAG, "Failed to send notification, response code: ${response.code}")
                }
                response.close()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to send notification to backend", e)
            }
        }
    }
}
