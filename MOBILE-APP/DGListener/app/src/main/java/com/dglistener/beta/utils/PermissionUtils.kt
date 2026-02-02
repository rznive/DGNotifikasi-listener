package com.dglistener.beta.utils

import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.NotificationManagerCompat

object PermissionUtils {
    fun isNotificationListenerEnabled(context: Context): Boolean {
        val enabledListeners = NotificationManagerCompat.getEnabledListenerPackages(context)
        return enabledListeners.contains(context.packageName)
    }

    fun hasPermission(context: Context, permission: String): Boolean {
        return context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
    }

    fun getRequiredPermissionsStatus(context: Context): Map<String, PermissionStatus> {
        return mapOf(
            "INTERNET" to (if (hasPermission(context, android.Manifest.permission.INTERNET)) PermissionStatus.GRANTED else PermissionStatus.DENIED),
            "BIND_NOTIFICATION_LISTENER_SERVICE" to (if (isNotificationListenerEnabled(context)) PermissionStatus.GRANTED else PermissionStatus.DENIED)
        )
    }
}

enum class PermissionStatus {
    GRANTED, DENIED
}
