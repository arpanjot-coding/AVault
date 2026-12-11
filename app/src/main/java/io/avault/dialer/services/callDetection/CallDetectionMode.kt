/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.services.callDetection

import android.Manifest
import androidx.annotation.StringRes
import io.avault.dialer.R
import io.avault.dialer.system.permissions.AppPermission

/**
 * Call detection strategies available in the Play-Store-safe AVault Dialer app.
 */
enum class CallDetectionMode(
    val key: String,
    @param:StringRes val titleResId: Int,
    @param:StringRes val descriptionResId: Int,
    val requiredPermissions: List<AppPermission>,
) {
    InCallService(
        key = "incall_service",
        titleResId = R.string.call_detection_mode_incallservice_title,
        descriptionResId = R.string.call_detection_mode_incallservice_description,
        requiredPermissions = listOf(
            AppPermission.DefaultDialerRole,
            AppPermission.Runtime(Manifest.permission.RECORD_AUDIO),
        ),
    );

    fun isSupportedOnCurrentApi(): Boolean = true

    companion object {
        fun fromKey(key: String?): CallDetectionMode {
            return entries.firstOrNull { it.key == key } ?: getDefaultModeForDevice()
        }

        fun getDefaultModeForDevice(): CallDetectionMode = InCallService
    }
}
