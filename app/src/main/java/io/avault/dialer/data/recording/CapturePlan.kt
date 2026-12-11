/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.data.recording

import android.os.Build
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Pure audio capture descriptor mapped to either LocalMicCaptureBackend or HelperCaptureBackend.
 */
sealed class CapturePlan : Parcelable {

    abstract fun isSupportedForAndroidVersion(): Boolean

    @Parcelize
    data class AudioRecord(val audioSource: Int) : CapturePlan() {
        override fun isSupportedForAndroidVersion(): Boolean = true
    }

    @Parcelize
    object AudioPlayback : CapturePlan() {
        override fun isSupportedForAndroidVersion(): Boolean {
            return Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE
        }
    }
}
