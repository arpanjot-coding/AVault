/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.shell.recording

import android.media.AudioRecord
import android.os.IBinder
import android.os.ParcelFileDescriptor
import android.os.Process
import io.avault.bridge.IRecordingCallback
import io.avault.bridge.model.RecordingFailure
import io.avault.bridge.model.RecordingPlan
import io.avault.core.audio.AudioConfig
import io.avault.core.audio.AudioEncoder
import io.avault.core.audio.PcmProcessor
import io.avault.core.audio.RecordingClock
import io.avault.core.logging.BridgeLogger
import io.avault.helper.shell.recording.capture.IAudioCapture
import io.avault.helper.shell.recording.capture.createShellCapture
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread

class ShellRecordingEngine {
    private val sessions = CaptureSessionSlot<ShellCaptureSession>()

    fun start(outputFile: ParcelFileDescriptor, plan: RecordingPlan, callback: IRecordingCallback) {
        // Each capture owns its queues, workers and encoder. A late worker from a timed-out
        // join must never be able to write to, report a failure for or stop a later call.
        val session = ShellCaptureSession { ended -> sessions.stop(ended) { it.stop() } }
        try {
            sessions.start(session) { it.start(outputFile, plan, callback) }
        } catch (failure: Throwable) {
            runCatching { outputFile.close() }
            throw failure
        }
    }

    fun pause() = sessions.control { it.pause() }
    fun resume() = sessions.control { it.resume() }
    fun stop() = sessions.stop { it.stop() }
}

private class ShellCaptureSession(private val releaseIfCurrent: (ShellCaptureSession) -> Unit) {
    companion object {
        private const val TAG = "ShellRecordingEngine"

        private fun parseAudioRecordError(errorCode: Int): String = when (errorCode) {
            AudioRecord.ERROR_INVALID_OPERATION -> "ERROR_INVALID_OPERATION"
            AudioRecord.ERROR_BAD_VALUE -> "ERROR_BAD_VALUE"
            AudioRecord.ERROR_DEAD_OBJECT -> "ERROR_DEAD_OBJECT"
            AudioRecord.ERROR -> "ERROR (GENERIC)"
            else -> "UNKNOWN_ERROR ($errorCode)"
        } + " ($errorCode)"
    }

    private val sessionLock = Any()
    private val recordingActive = AtomicBoolean(false)
    private val recordingPaused = AtomicBoolean(false)

    private var outputFile: ParcelFileDescriptor? = null
    private var currentPlan: RecordingPlan? = null
    private var primaryCapture: IAudioCapture<*>? = null
    private var secondaryCapture: IAudioCapture<*>? = null
    private var captureThread: Thread? = null
    private var encoderThread: Thread? = null
    private var encoder: AudioEncoder? = null
    private var recordingCallback: IRecordingCallback? = null
    private val ownerDeath = IBinder.DeathRecipient {
        // Stop taking samples on the Binder callback. Flush and release off the Binder thread.
        recordingActive.set(false)
        scheduleAsyncCleanup()
    }

    private val shutdownHookThread = Thread({
        if (recordingActive.get()) {
            BridgeLogger.w(TAG, "Shell process exiting with active session; finalizing recording.")
            stop()
        }
    }, "ShellRecordingEngine-ShutdownHook")

    private val poolSize: Int = (2_000L / AudioConfig.BLOCK_DURATION_MS).toInt()
    private val emptyQueue = ArrayBlockingQueue<AudioFrame>(poolSize)
    private val readyQueue = ArrayBlockingQueue<AudioFrame>(poolSize)

    private class AudioFrame(hasSecondary: Boolean) {
        val primaryBuffer: ByteBuffer = ByteBuffer.allocateDirect(AudioConfig.BLOCK_SIZE_BYTES)
            .order(ByteOrder.nativeOrder())
        val secondaryBuffer: ByteBuffer? = if (hasSecondary) {
            ByteBuffer.allocateDirect(AudioConfig.BLOCK_SIZE_BYTES).order(ByteOrder.nativeOrder())
        } else null

        var primaryRead: Int = 0
        var secondaryRead: Int = 0
    }

    fun start(outputFile: ParcelFileDescriptor, plan: RecordingPlan, callback: IRecordingCallback) {
        synchronized(sessionLock) {
            if (!recordingActive.compareAndSet(false, true)) {
                throw IllegalStateException("A recording session is already active.")
            }
            try {
                this.recordingCallback = callback
                this.outputFile = outputFile
                // The shell already observes Helper's process. The dialler is a separate
                // process and may die without delivering STOP or unbinding cleanly.
                callback.asBinder().linkToDeath(ownerDeath, 0)
                this.currentPlan = plan
                this.recordingPaused.set(false)

                BridgeLogger.i(
                    TAG,
                    "Starting shell recording: primary=${plan.primary}, secondary=${plan.secondary}, split=${plan.isAudioChannelSplitEnabled}, codec=${plan.codec.key}, bitrate=${plan.bitrate}"
                )

                emptyQueue.clear()
                readyQueue.clear()
                repeat(poolSize) {
                    emptyQueue.add(AudioFrame(hasSecondary = plan.secondary != null))
                }

                primaryCapture = plan.primary.createShellCapture()
                secondaryCapture = plan.secondary?.createShellCapture()

                val outputChannelCount = if (plan.isAudioChannelSplitEnabled) 2 else 1
                encoder = AudioEncoder(
                    outputFileDescriptor = outputFile.fileDescriptor,
                    codec = plan.codec,
                    channelCount = outputChannelCount,
                    bitrate = plan.bitrate
                )

                check(callback.asBinder().isBinderAlive) { "Recording owner exited during startup" }
                primaryCapture!!.start()
                secondaryCapture?.start()

                encoderThread = thread(name = "ShellEngine-Encoder", isDaemon = true) {
                    Process.setThreadPriority(Process.THREAD_PRIORITY_FOREGROUND)
                    encoderLoop()
                }
                captureThread = thread(name = "ShellEngine-Capture", isDaemon = true) {
                    Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
                    captureLoop()
                }
                attachShutdownHook()
            } catch (e: Throwable) {
                BridgeLogger.e(TAG, "Failed to start shell recording session.", e)
                reportFailure(RecordingFailure.CAPTURE_START_FAILED)
                recordingActive.set(false)
                cleanupSessionLocked()
                throw (e as? IllegalStateException)
                    ?: IllegalStateException(e.message ?: "Failed to start shell recording", e)
            }
        }
    }

    private fun captureLoop() {
        val primary = primaryCapture ?: return
        val secondary = secondaryCapture
        val trashPrimary = ByteBuffer.allocateDirect(AudioConfig.BLOCK_SIZE_BYTES).order(ByteOrder.nativeOrder())
        val trashSecondary = secondary?.let { ByteBuffer.allocateDirect(AudioConfig.BLOCK_SIZE_BYTES).order(ByteOrder.nativeOrder()) }

        var consecutivePrimaryZero = 0L
        var consecutiveSecondaryZero = 0L
        var droppedFrames = 0L

        try {
            while (recordingActive.get()) {
                val frame = emptyQueue.poll(5, TimeUnit.MILLISECONDS)
                val pBuf = frame?.primaryBuffer ?: trashPrimary
                val sBuf = frame?.secondaryBuffer ?: trashSecondary

                pBuf.clear()
                val primaryRead = primary.read(pBuf, AudioConfig.BLOCK_SIZE_BYTES)
                if (primaryRead < 0) throw IllegalStateException("Primary read failed: ${parseAudioRecordError(primaryRead)}")
                if (primaryRead == 0) {
                    consecutivePrimaryZero++
                    if (consecutivePrimaryZero % AudioConfig.ZERO_READ_WARNING_INTERVAL == 0L) {
                        BridgeLogger.w(TAG, "Primary 0-byte reads=$consecutivePrimaryZero, silenced=${primary.isCaptureSilenced()}")
                    }
                } else consecutivePrimaryZero = 0

                if (primaryRead > 0) {
                    pBuf.limit(primaryRead)
                    pBuf.position(0)
                }

                var secondaryRead = 0
                if (secondary != null && sBuf != null) {
                    sBuf.clear()
                    secondaryRead = secondary.read(sBuf, AudioConfig.BLOCK_SIZE_BYTES)
                    if (secondaryRead < 0) throw IllegalStateException("Secondary read failed: ${parseAudioRecordError(secondaryRead)}")
                    if (secondaryRead == 0) {
                        consecutiveSecondaryZero++
                        if (consecutiveSecondaryZero % AudioConfig.ZERO_READ_WARNING_INTERVAL == 0L) {
                            BridgeLogger.w(TAG, "Secondary 0-byte reads=$consecutiveSecondaryZero, silenced=${secondary.isCaptureSilenced()}")
                        }
                    } else consecutiveSecondaryZero = 0

                    if (secondaryRead > 0) {
                        sBuf.limit(secondaryRead)
                        sBuf.position(0)
                    }
                }

                if (frame == null) {
                    droppedFrames++
                    if (droppedFrames % 10 == 0L) BridgeLogger.w(TAG, "Encoder lagging; dropped $droppedFrames frames.")
                    continue
                }
                if (recordingPaused.get()) {
                    emptyQueue.offer(frame)
                    continue
                }
                frame.primaryRead = primaryRead
                frame.secondaryRead = secondaryRead
                while (recordingActive.get()) {
                    if (readyQueue.offer(frame, 10, TimeUnit.MILLISECONDS)) break
                }
            }
        } catch (t: Throwable) {
            // Only treat as unexpected failure if stop() did not already transition recordingActive -> false.
            if (recordingActive.compareAndSet(true, false)) {
                BridgeLogger.e(TAG, "Capture loop failed.", t)
                reportFailure(RecordingFailure.CAPTURE_READ_FAILED)
                scheduleAsyncCleanup()
            }
        }
    }

    private fun encoderLoop() {
        val plan = currentPlan ?: return
        val processor = PcmProcessor(plan)
        val clock = RecordingClock()
        val outputBuffer = ByteBuffer.allocateDirect(
            if (plan.isAudioChannelSplitEnabled) AudioConfig.STEREO_BLOCK_SIZE_BYTES else AudioConfig.BLOCK_SIZE_BYTES
        ).order(ByteOrder.nativeOrder())

        var blocksRead = 0L
        try {
            while (recordingActive.get() || !readyQueue.isEmpty()) {
                val frame = readyQueue.poll(100, TimeUnit.MILLISECONDS) ?: continue
                blocksRead++
                outputBuffer.clear()
                val processedBytes = processor.process(
                    frame.primaryBuffer,
                    frame.primaryRead,
                    frame.secondaryBuffer,
                    frame.secondaryRead,
                    outputBuffer
                )
                if (processedBytes <= 0) {
                    emptyQueue.offer(frame)
                    continue
                }
                val ptsUs = clock.currentPresentationTimeUs()
                val outputChannelCount = if (plan.isAudioChannelSplitEnabled) 2 else 1
                val frameCount = processedBytes / (outputChannelCount * AudioConfig.PCM_BYTES_PER_SAMPLE)
                outputBuffer.flip()
                encoder?.encode(outputBuffer, ptsUs)
                clock.advance(frameCount.toLong())
                if (blocksRead % AudioConfig.LOG_INTERVAL_BLOCKS == 0L) {
                    BridgeLogger.d(TAG, "Encoding blocks=$blocksRead, ptsUs=$ptsUs")
                }
                emptyQueue.offer(frame)
            }
        } catch (t: Throwable) {
            if (recordingActive.compareAndSet(true, false)) {
                BridgeLogger.e(TAG, "Encoding loop failed.", t)
                reportFailure(RecordingFailure.CAPTURE_READ_FAILED)
                scheduleAsyncCleanup()
            }
        }
    }

    fun pause() {
        synchronized(sessionLock) {
            check(recordingActive.get()) { "Cannot pause an inactive recording" }
            recordingPaused.set(true)
        }
    }

    fun resume() {
        synchronized(sessionLock) {
            check(recordingActive.get()) { "Cannot resume an inactive recording" }
            recordingPaused.set(false)
        }
    }

    fun stop() {
        synchronized(sessionLock) {
            val isActive = recordingActive.compareAndSet(true, false)
            val hasResources = primaryCapture != null ||
                secondaryCapture != null ||
                encoder != null ||
                outputFile != null ||
                captureThread != null ||
                encoderThread != null
            if (!isActive && !hasResources) return
            cleanupSessionLocked()
        }
    }

    private fun scheduleAsyncCleanup() {
        thread(name = "ShellEngine-Cleanup", isDaemon = true) {
            releaseIfCurrent(this@ShellCaptureSession)
        }
    }

    private fun cleanupSessionLocked() {
        BridgeLogger.i(TAG, "Stopping shell recording session...")
        runCatching { primaryCapture?.stop() }.onFailure { BridgeLogger.w(TAG, "Primary stop failed", it) }
        primaryCapture = null
        runCatching { secondaryCapture?.stop() }.onFailure { BridgeLogger.w(TAG, "Secondary stop failed", it) }
        secondaryCapture = null

        val cThread = captureThread
        if (cThread != null && cThread !== Thread.currentThread()) {
            runCatching { cThread.join(2_000L) }
        }
        captureThread = null

        val eThread = encoderThread
        if (eThread != null && eThread !== Thread.currentThread()) {
            runCatching { eThread.join(4_000L) }
        }
        encoderThread = null

        runCatching { encoder?.finish() }.onFailure { BridgeLogger.e(TAG, "Encoder finish failed", it) }
        runCatching { encoder?.release() }.onFailure { BridgeLogger.w(TAG, "Encoder release failed", it) }
        encoder = null
        currentPlan = null

        runCatching { outputFile?.close() }
        outputFile = null
        runCatching { recordingCallback?.asBinder()?.unlinkToDeath(ownerDeath, 0) }
        recordingCallback = null
        recordingPaused.set(false)
        runCatching { Runtime.getRuntime().removeShutdownHook(shutdownHookThread) }
        BridgeLogger.i(TAG, "Shell recording stopped.")
    }

    private fun attachShutdownHook() {
        runCatching { Runtime.getRuntime().addShutdownHook(shutdownHookThread) }
    }

    private fun reportFailure(error: RecordingFailure) {
        runCatching { recordingCallback?.onRecordingFailure(error) }
    }
}
