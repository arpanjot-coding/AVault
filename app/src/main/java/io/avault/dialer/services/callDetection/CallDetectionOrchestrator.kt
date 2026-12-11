/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.services.callDetection

import android.content.Context
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.services.recording.backend.HelperCaptureBackend
import io.avault.dialer.utils.AppLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Coordinates active call detection state and synchronizes with the optional AVault Helper bridge.
 */
class CallDetectionOrchestrator(context: Context) {

    private val appContext = context.applicationContext

    fun syncComponents() {
        Companion.syncComponents(appContext)
    }

    companion object {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        fun syncComponents(context: Context) {
            val appCtx = context.applicationContext
            val prefs = AppPreferences.getInstance(appCtx)
            AppLogger.d("CallDetectionOrchestrator sync mode=${prefs.getCallDetectionMode().key}")
            scope.launch {
                HelperCaptureBackend.getInstance(appCtx).refreshStatus()
            }
        }
    }
}
