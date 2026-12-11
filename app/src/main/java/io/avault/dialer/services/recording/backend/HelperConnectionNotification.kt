/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.services.recording.backend

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import io.avault.dialer.MainActivity
import io.avault.dialer.R
import io.avault.dialer.system.permissions.PermissionChecks

internal fun showHelperConnectionWarning(
    availability: HelperAvailability,
    preferred: Boolean,
    hasConnectedBefore: Boolean,
): Boolean? {
    if (!preferred) return false
    return when (availability) {
        HelperAvailability.UNKNOWN, HelperAvailability.CONNECTING -> null
        HelperAvailability.ENGINE_READY -> false
        HelperAvailability.NOT_INSTALLED -> hasConnectedBefore
        HelperAvailability.INSTALLED_IDLE, HelperAvailability.UNTRUSTED_SIGNATURE -> true
    }
}

internal class HelperConnectionNotification(private val context: Context) {
    private val manager = context.getSystemService(NotificationManager::class.java)
    private var visible: Boolean? = null

    fun canShow() = manager?.areNotificationsEnabled() == true && PermissionChecks.hasNotificationPermission(context)

    fun setVisible(show: Boolean) {
        if (show == visible) return
        val notifications = manager ?: return
        if (!show) {
            notifications.cancel(NOTIFICATION_ID)
            visible = false
            return
        }
        if (!canShow()) return

        val localized = ContextCompat.getContextForLanguage(context)
        notifications.createNotificationChannel(NotificationChannel(
            CHANNEL_ID, localized.getString(R.string.helper_connection_channel), NotificationManager.IMPORTANCE_LOW,
        ).apply { setShowBadge(false) })
        val openApp = PendingIntent.getActivity(
            context, NOTIFICATION_ID, Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val message = localized.getString(R.string.helper_connection_disconnected)
        val notification = NotificationCompat.Builder(localized, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_vault_stat)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setOngoing(true)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setContentIntent(openApp)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .build()
        try {
            notifications.notify(NOTIFICATION_ID, notification)
            visible = true
        } catch (_: SecurityException) {
            // Notification permission may have changed since canShow().
        }
    }

    private companion object {
        const val CHANNEL_ID = "helper_connection"
        const val NOTIFICATION_ID = 10
    }
}
