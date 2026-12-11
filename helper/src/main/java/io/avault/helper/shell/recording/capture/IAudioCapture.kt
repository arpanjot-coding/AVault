/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.shell.recording.capture

import io.avault.bridge.model.CapturePlan
import java.nio.ByteBuffer

interface IAudioCapture<out T : CapturePlan> {
    val plan: T
    fun start()
    fun read(buffer: ByteBuffer, size: Int): Int
    fun stop()
    fun isCaptureSilenced(): Boolean
}

fun CapturePlan.createShellCapture(): IAudioCapture<*> = when (this) {
    is CapturePlan.AudioRecord -> AudioRecordCapture(this)
    is CapturePlan.AudioPlayback -> AudioPlaybackCapture(this)
}
