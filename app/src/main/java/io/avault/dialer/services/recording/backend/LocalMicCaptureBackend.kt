/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.services.recording.backend

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.AudioRecord
import android.media.AudioRecordingConfiguration
import android.media.MediaRecorder
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.os.Process
import androidx.core.content.ContextCompat
import io.avault.bridge.model.CapturePlan
import io.avault.bridge.model.RecordingCodec
import io.avault.bridge.model.RecordingFailure
import io.avault.bridge.model.RecordingPlan
import io.avault.core.audio.AudioConfig
import io.avault.core.audio.AudioEncoder
import io.avault.core.audio.RecordingClock
import io.avault.dialer.utils.AppLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread

/**
 * Play-Store-safe fallback backend capturing via standard public AudioRecord APIs
 * (MIC / VOICE_COMMUNICATION) using shared :core-common AudioEncoder.
 * Requires zero privileged permissions or hidden SDK APIs.
 */
class LocalMicCaptureBackend(
    context: Context
) : CaptureBackend {

    private val appContext = context.applicationContext

    override val backendId: String = "local_mic"

    override fun isReady(): Boolean {
        return ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    override suspend fun startSession(
        outputPfd: ParcelFileDescriptor,
        plan: RecordingPlan,
        onFailure: (RecordingFailure) -> Unit
    ): CaptureSession = withContext(Dispatchers.IO) {
        if (!isReady()) {
            runCatching { outputPfd.close() }
            onFailure(RecordingFailure.PERMISSION_DENIED)
            throw SecurityException("RECORD_AUDIO permission not granted for local fallback recording.")
        }

        val audioSource = when (val primary = plan.primary) {
            is CapturePlan.AudioRecord -> when (primary.audioSource) {
                MediaRecorder.AudioSource.VOICE_COMMUNICATION,
                MediaRecorder.AudioSource.VOICE_RECOGNITION,
                MediaRecorder.AudioSource.CAMCORDER,
                MediaRecorder.AudioSource.MIC -> primary.audioSource
                else -> MediaRecorder.AudioSource.VOICE_COMMUNICATION
            }
            is CapturePlan.AudioPlayback -> MediaRecorder.AudioSource.VOICE_COMMUNICATION
        }

        val session = LocalMicCaptureSession(appContext, outputPfd, plan, audioSource, onFailure)
        session.start()
        session
    }
}

private class LocalMicCaptureSession(
    private val appContext: Context,
    private val outputPfd: ParcelFileDescriptor,
    private val plan: RecordingPlan,
    private val audioSource: Int,
    private val onFailure: (RecordingFailure) -> Unit
) : CaptureSession {

    private val active = AtomicBoolean(false)
    private val paused = AtomicBoolean(false)
    private val failureDelivered = AtomicBoolean(false)
    private val audioManager = appContext.getSystemService(AudioManager::class.java)
    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    private var recorder: AudioRecord? = null

    @Volatile
    private var encoder: AudioEncoder? = null

    @Volatile
    private var workerThread: Thread? = null

    @Volatile
    private var wasSilenced = false

    private val recordingCallback = object : AudioManager.AudioRecordingCallback() {
        override fun onRecordingConfigChanged(configs: List<AudioRecordingConfiguration>) {
            val activeRecorder = recorder ?: return
            val sessionId = activeRecorder.audioSessionId
            val match = configs.firstOrNull { it.clientAudioSessionId == sessionId } ?: return
            val silenced = match.isClientSilenced
            if (silenced && !wasSilenced) {
                wasSilenced = true
                AppLogger.w("LocalMicCaptureBackend: AudioRecord session silenced by audio policy")
            } else if (!silenced && wasSilenced) {
                wasSilenced = false
                AppLogger.i("LocalMicCaptureBackend: AudioRecord session resumed receiving audio")
            }
        }
    }

    private fun reportFailureOnce(failure: RecordingFailure) {
        if (failureDelivered.compareAndSet(false, true)) {
            onFailure(failure)
        }
    }

    @SuppressLint("MissingPermission")
    fun start() {
        check(active.compareAndSet(false, true)) { "LocalMicCaptureSession already started." }
        try {
            val minBuf = AudioRecord.getMinBufferSize(
                AudioConfig.SAMPLE_RATE,
                AudioConfig.CAPTURE_CHANNEL_CONFIG,
                AudioConfig.PCM_ENCODING
            ).coerceAtLeast(AudioConfig.BLOCK_SIZE_BYTES * 4)

            val rec = AudioRecord(
                audioSource,
                AudioConfig.SAMPLE_RATE,
                AudioConfig.CAPTURE_CHANNEL_CONFIG,
                AudioConfig.PCM_ENCODING,
                minBuf * 2
            )
            if (rec.state != AudioRecord.STATE_INITIALIZED) {
                rec.release()
                throw IllegalStateException("AudioRecord failed to initialize for source=$audioSource")
            }
            // release() must also own the recorder if constructing the codec fails.
            recorder = rec

            // Local microphone capture is mono (1 channel); stereo-only codecs such as HE-AAC v2 must fall back to AAC.
            val effectiveCodec = if (plan.codec.isStereoOnly) {
                AppLogger.w("Codec ${plan.codec.key} requires stereo; falling back to AAC for mono microphone capture.")
                RecordingCodec.AAC
            } else {
                plan.codec
            }
            val effectiveBitrate = if (effectiveCodec !== plan.codec) {
                maxOf(plan.bitrate, effectiveCodec.defaultBitRate)
            } else {
                plan.bitrate
            }

            val enc = AudioEncoder(
                outputFileDescriptor = outputPfd.fileDescriptor,
                codec = effectiveCodec,
                channelCount = 1,
                bitrate = effectiveBitrate
            )

            encoder = enc
            runCatching { audioManager?.registerAudioRecordingCallback(recordingCallback, mainHandler) }
            rec.startRecording()

            workerThread = thread(name = "AVault-LocalMicLoop", isDaemon = true) {
                Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
                runLoop(rec, enc)
            }
        } catch (t: Throwable) {
            AppLogger.e("LocalMicCaptureSession failed to start", t)
            active.set(false)
            reportFailureOnce(RecordingFailure.CAPTURE_START_FAILED)
            release()
            throw t
        }
    }

    private fun runLoop(rec: AudioRecord, enc: AudioEncoder) {
        val buffer = ByteBuffer.allocateDirect(AudioConfig.BLOCK_SIZE_BYTES).order(ByteOrder.nativeOrder())
        val clock = RecordingClock()
        try {
            while (active.get()) {
                buffer.clear()
                val read = rec.read(buffer, AudioConfig.BLOCK_SIZE_BYTES, AudioRecord.READ_BLOCKING)
                if (read < 0) {
                    throw IllegalStateException("AudioRecord.read error code=$read")
                }
                if (read == 0 || paused.get()) continue
                val usable = read and -AudioConfig.PCM_BYTES_PER_SAMPLE
                if (usable <= 0) continue
                buffer.limit(usable)
                buffer.position(0)
                val pts = clock.currentPresentationTimeUs()
                enc.encode(buffer, pts)
                clock.advance((usable / AudioConfig.PCM_BYTES_PER_SAMPLE).toLong())
            }
        } catch (t: Throwable) {
            if (active.get()) {
                AppLogger.e("LocalMicCaptureSession loop failed", t)
                reportFailureOnce(RecordingFailure.CAPTURE_READ_FAILED)
            }
        } finally {
            // Worker thread owns AudioEncoder teardown exclusively so MediaCodec/MediaMuxer never race release().
            encoder = null
            runCatching { enc.finish() }
                .onFailure { AppLogger.w("AudioEncoder.finish failed", it) }
            runCatching { enc.release() }
                .onFailure { AppLogger.w("AudioEncoder.release failed", it) }
            runCatching { outputPfd.close() }
        }
    }

    override fun pause() {
        paused.set(true)
    }

    override fun resume() {
        paused.set(false)
    }

    override fun release() {
        active.set(false)
        paused.set(false)
        runCatching { audioManager?.unregisterAudioRecordingCallback(recordingCallback) }

        val rec = recorder
        recorder = null
        runCatching {
            if (rec != null && rec.state == AudioRecord.STATE_INITIALIZED &&
                rec.recordingState == AudioRecord.RECORDSTATE_RECORDING
            ) {
                rec.stop()
            }
        }

        val threadRef = workerThread
        workerThread = null
        if (threadRef != null && threadRef !== Thread.currentThread()) {
            runCatching { threadRef.join(3_000L) }
        } else if (threadRef == null) {
            // Startup failed before workerThread launched; clean up encoder & FD directly.
            val enc = encoder
            encoder = null
            runCatching { enc?.finish() }
            runCatching { enc?.release() }
            runCatching { outputPfd.close() }
        }

        runCatching { rec?.release() }
    }
}
