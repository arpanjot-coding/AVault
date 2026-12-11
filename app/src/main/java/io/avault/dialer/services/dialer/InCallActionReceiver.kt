/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.services.dialer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Handles CallStyle notification action buttons (Answer / Decline / Hangup) via broadcast
 * PendingIntents so Android background service launch restrictions are never violated.
 */
class InCallActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val callId = intent?.getStringExtra(InCallController.EXTRA_CALL_ID) ?: return
        when (intent.action) {
            InCallController.ACTION_ANSWER_CALL -> InCallController.answerCall(callId)
            InCallController.ACTION_DECLINE_CALL -> InCallController.rejectCall(callId)
            InCallController.ACTION_HANGUP_CALL -> InCallController.disconnectPrimaryCall(callId)
        }
    }
}
