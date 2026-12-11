/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.bootstrap

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

enum class HelperActivationMode {
    NONE,
    WIRELESS_ADB,
    ROOT,
    USB_ADB,
}

class HelperPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var lastActivationMode: HelperActivationMode
        get() = prefs.getString(KEY_LAST_MODE, HelperActivationMode.NONE.name)
            ?.let { runCatching { HelperActivationMode.valueOf(it) }.getOrNull() }
            ?: HelperActivationMode.NONE
        set(value) = prefs.edit { putString(KEY_LAST_MODE, value.name) }

    var autoStartOnBoot: Boolean
        get() = prefs.getBoolean(KEY_AUTO_START_ON_BOOT, false)
        set(value) = prefs.edit { putBoolean(KEY_AUTO_START_ON_BOOT, value) }

    var voipDetectionEnabled: Boolean
        get() = prefs.getBoolean(KEY_VOIP_DETECTION, DEFAULT_VOIP_DETECTION_ENABLED)
        set(value) = prefs.edit { putBoolean(KEY_VOIP_DETECTION, value) }

    // Notification access previously enabled prompts only. Never upgrade that consent implicitly.
    var automaticAppCalls: Boolean
        get() = prefs.getBoolean(KEY_AUTO_APP_CALLS, false)
        set(value) = prefs.edit { putBoolean(KEY_AUTO_APP_CALLS, value) }

    internal fun observeVoipDetection(onChanged: () -> Unit): () -> Unit {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == KEY_VOIP_DETECTION || key == KEY_AUTO_APP_CALLS) onChanged()
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        return { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    var adbWirelessPairedOnce: Boolean
        get() = prefs.getBoolean(KEY_ADB_PAIRED, false)
        set(value) = prefs.edit { putBoolean(KEY_ADB_PAIRED, value) }

    companion object {
        const val DEFAULT_VOIP_DETECTION_ENABLED = true
        private const val PREFS_NAME = "avault_helper_prefs"
        private const val KEY_LAST_MODE = "last_activation_mode"
        private const val KEY_AUTO_START_ON_BOOT = "auto_start_on_boot"
        private const val KEY_AUTO_APP_CALLS = "automatic_app_calls"
        private const val KEY_VOIP_DETECTION = "voip_detection_enabled"
        private const val KEY_ADB_PAIRED = "adb_wireless_paired_once"
    }
}
