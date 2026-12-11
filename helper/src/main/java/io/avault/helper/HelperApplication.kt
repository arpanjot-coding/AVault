/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.util.Log
import io.avault.core.logging.BridgeLogger
import io.avault.helper.bootstrap.HelperPreferences
import io.avault.helper.voip.VoipEventHub

class HelperApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        BridgeLogger.sink = object : BridgeLogger.Sink {
            override fun log(level: String, tag: String, message: String, throwable: Throwable?) {
                when (level) {
                    "V" -> Log.v(tag, message, throwable)
                    "D" -> Log.d(tag, message, throwable)
                    "I" -> Log.i(tag, message, throwable)
                    "W" -> Log.w(tag, message, throwable)
                    "E" -> Log.e(tag, message, throwable)
                    else -> Log.i(tag, message, throwable)
                }
            }
        }

        createNotificationChannels()

        val prefs = HelperPreferences(this)
        VoipEventHub.setVoipServiceEnabled(this, prefs.voipDetectionEnabled)
    }

    private fun createNotificationChannels() {
        val nm = getSystemService(NotificationManager::class.java) ?: return
        val pairingChannel = NotificationChannel(
            CHANNEL_PAIRING,
            getString(R.string.channel_pairing_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = getString(R.string.channel_pairing_desc)
        }
        nm.createNotificationChannel(pairingChannel)
        // Clean up retired engine status channel from earlier builds.
        runCatching { nm.deleteNotificationChannel(LEGACY_CHANNEL_ENGINE) }
    }

    companion object {
        const val CHANNEL_PAIRING = "avault_helper_pairing"
        private const val LEGACY_CHANNEL_ENGINE = "avault_helper_engine"
    }
}
