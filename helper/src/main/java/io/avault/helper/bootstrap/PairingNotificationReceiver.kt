/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.bootstrap

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.RemoteInput
import io.avault.helper.R

/**
 * Handles direct-reply 6-digit Wireless Debugging pairing code submission from the notification shade.
 */
class PairingNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_SUBMIT_PAIRING_CODE) return
        val results = RemoteInput.getResultsFromIntent(intent) ?: return
        val code = results.getCharSequence(KEY_PAIRING_CODE)?.toString()?.trim().orEmpty()
        val manager = EngineProcessManager.getInstance(context)

        val pendingResult = goAsync()
        manager.launchAsyncFromBroadcast(pendingResult = pendingResult) {
            manager.pairAndStartViaWirelessAdb(
                pairingCode = code,
                onStarted = {
                    manager.postPairingNotification(
                        title = context.getString(R.string.pairing_in_progress_title),
                        body = context.getString(R.string.pairing_in_progress_body),
                        includeReplyAction = false,
                    )
                },
                onFinished = { result -> postResult(context, manager, result) },
            )
        }
    }

    private fun postResult(context: Context, manager: EngineProcessManager, result: Result<Unit>) {
        if (result.isSuccess) {
            manager.postPairingNotification(
                title = context.getString(R.string.pairing_success_title),
                body = context.getString(R.string.helper_ready_body),
                includeReplyAction = false,
                autoCancel = true,
            )
            return
        }

        val reason = (result.exceptionOrNull() as? EngineLaunchException)?.reason
            ?: EngineFailureReason.PAIRING_FAILED
        val invalidCode = reason == EngineFailureReason.INVALID_PAIRING_CODE
        manager.postPairingNotification(
            title = context.getString(if (invalidCode) R.string.pairing_invalid_title else R.string.pairing_failed_title),
            body = context.getString(if (invalidCode) R.string.pairing_invalid_body else reason.toMessageRes()),
            includeReplyAction = true,
        )
    }

    companion object {
        const val ACTION_SUBMIT_PAIRING_CODE = "io.avault.helper.ACTION_SUBMIT_PAIRING_CODE"
        const val KEY_PAIRING_CODE = "key_pairing_code"
    }
}
