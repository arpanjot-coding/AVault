/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.services.callDetection.incall

import android.content.Intent
import android.os.Build
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.InCallService as AndroidInCallService
import io.avault.dialer.services.callDetection.VoipCallMonitor
import io.avault.dialer.services.dialer.InCallController
import io.avault.dialer.utils.AppLogger

/**
 * Primary Default Phone Handler (ROLE_DIALER) InCallService displaying InCallActivity UI,
 * CallStyle notifications, and orchestrating automatic or manual call recording.
 */
class InCallService : AndroidInCallService() {
    private val appCalls = TelecomVoipCallObserver { event ->
        VoipCallMonitor.onVerifiedVoipEvent(this, event, fromTelecom = true)
    }

    override fun onCreate() {
        super.onCreate()
        InCallController.attachService(this)
    }

    override fun onDestroy() {
        appCalls.clear()
        InCallController.detachService(this)
        super.onDestroy()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val callId = intent?.getStringExtra(InCallController.EXTRA_CALL_ID) ?: return START_NOT_STICKY
        when (intent.action) {
            InCallController.ACTION_ANSWER_CALL -> InCallController.answerCall(callId)
            InCallController.ACTION_DECLINE_CALL -> InCallController.rejectCall(callId)
            InCallController.ACTION_HANGUP_CALL -> InCallController.disconnectPrimaryCall(callId)
        }
        return START_NOT_STICKY
    }

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        if (appCalls.addIfSelfManaged(call)) return
        val initialState = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            call.details?.state ?: Call.STATE_NEW
        } else {
            @Suppress("DEPRECATION")
            call.state
        }
        AppLogger.d("InCallService.onCallAdded state=$initialState")
        InCallController.onCallAdded(this, call)
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        if (appCalls.remove(call)) return
        AppLogger.d("InCallService.onCallRemoved")
        InCallController.onCallRemoved(this, call)
    }

    @Deprecated("Deprecated in Java")
    override fun onCallAudioStateChanged(audioState: CallAudioState?) {
        @Suppress("DEPRECATION")
        super.onCallAudioStateChanged(audioState)
        InCallController.onAudioStateChanged(this, audioState)
    }
}
