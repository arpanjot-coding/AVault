/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.bootstrap

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.avault.core.logging.BridgeLogger

/**
 * Restarts the capture engine after reboot or helper upgrade when the user opted into
 * auto-restart and either Root (`su`) or Wireless Debugging (`WRITE_SECURE_SETTINGS`) is available.
 */
class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }
        val prefs = HelperPreferences(context)
        if (!prefs.autoStartOnBoot) return

        val pendingResult = goAsync()
        val manager = EngineProcessManager.getInstance(context)
        manager.launchAsyncFromBroadcast(pendingResult = pendingResult) {
            BridgeLogger.i(TAG, "Handling $action for auto-restart")
            manager.tryAutoStartOnBootIfPermitted()
        }
    }

    companion object {
        private const val TAG = "HelperBootReceiver"
    }
}
