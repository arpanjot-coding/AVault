/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.services.recording

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Receives notification swipe-dismissal broadcasts (Android 14+) and asks the running
 * [RecordingForegroundService] to repost its ongoing status notification.
 */
class RecordingNotificationDismissReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != RecordingForegroundService.ACTION_NOTIFICATION_DISMISSED) return
        val liveState = RecordingForegroundService.liveStateFlow.value
        if (liveState.metadata == null) return

        val appContext = context.applicationContext
        val serviceIntent = Intent(appContext, RecordingForegroundService::class.java).apply {
            action = RecordingForegroundService.ACTION_NOTIFICATION_DISMISSED
        }
        runCatching { appContext.startService(serviceIntent) }
    }
}
