/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.shell.recording.capture

import android.annotation.SuppressLint
import android.content.ComponentName
import android.content.Intent
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import android.os.SystemClock
import io.avault.bridge.model.CapturePlan
import io.avault.core.audio.AudioConfig
import io.avault.core.logging.BridgeLogger
import io.avault.helper.shell.utils.FakeContext
import io.avault.helper.shell.utils.ShellWorkarounds
import io.avault.helper.shell.utils.wrappers.ActivityManager
import java.nio.ByteBuffer

class AudioRecordCapture(override val plan: CapturePlan.AudioRecord) : IAudioCapture<CapturePlan.AudioRecord> {
    companion object {
        private const val TAG = "AudioRecordCapture"
    }

    private var recorder: AudioRecord? = null

    override fun start() {
        if (Build.VERSION.SDK_INT == Build.VERSION_CODES.R) {
            startWorkaroundAndroid11()
            try {
                tryStartRecording(attempts = 5, delayMs = 100L)
            } finally {
                stopWorkaroundAndroid11()
            }
        } else {
            startRecording()
        }
    }

    override fun read(buffer: ByteBuffer, size: Int): Int {
        val currentRecorder = recorder ?: return -1
        return currentRecorder.read(buffer, size, AudioRecord.READ_BLOCKING)
    }

    override fun stop() {
        val rec = recorder
        recorder = null
        try {
            rec?.let {
                if (it.state == AudioRecord.STATE_INITIALIZED && it.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                    it.stop()
                }
            }
        } catch (e: Exception) {
            BridgeLogger.e(TAG, "Error stopping AudioRecord", e)
            throw e
        } finally {
            rec?.release()
        }
    }

    override fun isCaptureSilenced(): Boolean =
        recorder?.activeRecordingConfiguration?.isClientSilenced == true

    private fun tryStartRecording(attempts: Int, delayMs: Long) {
        var remaining = attempts
        while (remaining-- > 0) {
            SystemClock.sleep(delayMs)
            try {
                startRecording()
                return
            } catch (e: UnsupportedOperationException) {
                if (remaining == 0) {
                    BridgeLogger.e(TAG, "Failed to start audio capture on Android 11.", e)
                    throw IllegalStateException("Audio capture start failed", e)
                }
            }
        }
    }

    private fun startRecording() {
        try {
            recorder = createAudioRecord(plan.audioSource)
        } catch (e: NullPointerException) {
            BridgeLogger.w(TAG, "AudioRecord.Builder NPE, falling back to reflection.", e)
            recorder = ShellWorkarounds.createAudioRecordViaReflection(
                plan.audioSource,
                AudioConfig.SAMPLE_RATE,
                AudioConfig.CAPTURE_CHANNEL_CONFIG,
                AudioConfig.CAPTURE_CHANNEL_COUNT,
                AudioConfig.CAPTURE_CHANNEL_CONFIG,
                AudioConfig.PCM_ENCODING
            )
        }
        recorder?.startRecording() ?: throw IllegalStateException("AudioRecord is null after initialization")
    }

    @SuppressLint("MissingPermission")
    private fun createAudioRecord(audioSource: Int): AudioRecord {
        val builder = AudioRecord.Builder()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            builder.setContext(FakeContext.get())
        }
        builder.setAudioSource(audioSource)
        when (audioSource) {
            MediaRecorder.AudioSource.MIC,
            MediaRecorder.AudioSource.CAMCORDER,
            MediaRecorder.AudioSource.VOICE_RECOGNITION,
            MediaRecorder.AudioSource.VOICE_COMMUNICATION,
            MediaRecorder.AudioSource.UNPROCESSED,
            MediaRecorder.AudioSource.VOICE_PERFORMANCE -> builder.setPrivacySensitive(false)
        }
        require(AudioConfig.PCM_ENCODING == AudioFormat.ENCODING_PCM_16BIT) {
            "Unsupported PCM encoding: ${AudioConfig.PCM_ENCODING}"
        }
        builder.setAudioFormat(
            AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(AudioConfig.SAMPLE_RATE)
                .setChannelMask(AudioConfig.CAPTURE_CHANNEL_CONFIG)
                .build()
        )
        val minBufferSize = AudioRecord.getMinBufferSize(
            AudioConfig.SAMPLE_RATE,
            AudioConfig.CAPTURE_CHANNEL_CONFIG,
            AudioConfig.PCM_ENCODING
        )
        if (minBufferSize > 0) {
            builder.setBufferSizeInBytes(8 * minBufferSize)
        }
        return builder.build()
    }

    private fun startWorkaroundAndroid11() {
        runCatching {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(FakeContext.PACKAGE_NAME, "com.android.shell.HeapDumpActivity")
            }
            ActivityManager.startActivity(intent)
            SystemClock.sleep(150)
        }.onFailure { BridgeLogger.e(TAG, "Failed Android 11 foreground workaround", it) }
    }

    private fun stopWorkaroundAndroid11() {
        runCatching { ActivityManager.forceStopPackage(FakeContext.PACKAGE_NAME) }
            .onFailure { BridgeLogger.e(TAG, "Failed stopping Android 11 foreground workaround", it) }
    }
}
