/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.services.recording.backend

import android.os.ParcelFileDescriptor
import io.avault.bridge.model.RecordingFailure
import io.avault.bridge.model.RecordingPlan

/**
 * Abstract recording capture backend decoupling :app from how audio is captured
 * (Local unprivileged microphone vs. cert-pinned off-Play AVault Helper engine).
 */
interface CaptureBackend {
    val backendId: String
    fun isReady(): Boolean
    suspend fun startSession(
        outputPfd: ParcelFileDescriptor,
        plan: RecordingPlan,
        onFailure: (RecordingFailure) -> Unit
    ): CaptureSession
}

interface CaptureSession {
    fun pause()
    fun resume()
    fun release()
}
