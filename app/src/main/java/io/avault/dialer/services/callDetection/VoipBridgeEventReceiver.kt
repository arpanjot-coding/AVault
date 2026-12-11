/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.services.callDetection

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.avault.core.AVaultContract
import io.avault.dialer.services.recording.backend.HelperCaptureBackend
import io.avault.dialer.services.recording.backend.HelperTrustConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Wakeup receiver pinged when AVault Helper observes a VoIP call state change.
 * Runs package signature verification and AIDL status refresh off the main thread via goAsync().
 */
class VoipBridgeEventReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != AVaultContract.ACTION_VOIP_CALL_EVENT) return
        val appContext = context.applicationContext
        val pendingResult = goAsync()
        receiverScope.launch {
            try {
                val trust = HelperTrustConfig.verifyHelperPackage(appContext)
                if (!trust.trusted) return@launch
                HelperCaptureBackend.getInstance(appContext).refreshStatus()
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private val receiverScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }
}
