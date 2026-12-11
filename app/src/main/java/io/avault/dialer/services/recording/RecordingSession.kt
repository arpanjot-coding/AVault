/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.services.recording

import android.app.Service
import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import io.avault.bridge.model.RecordingFailure as BridgeFailure
import io.avault.dialer.R
import io.avault.dialer.data.call.EnrichedCallData
import io.avault.dialer.data.recording.RecordingFailure
import io.avault.dialer.data.recording.RecordingPlan
import io.avault.dialer.services.recording.backend.CaptureBackend
import io.avault.dialer.services.recording.backend.CaptureSession
import io.avault.dialer.services.recording.backend.toBridgePlan
import io.avault.dialer.services.recording.backend.toDescriptionResId
import io.avault.dialer.services.recording.backend.toLegacyFailure
import io.avault.dialer.system.storage.HierarchicalStorageManager
import io.avault.dialer.utils.AppLogger
import kotlinx.coroutines.CancellationException
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Owns a single active recording file inside the private vault and delegates capture
 * execution to the selected [CaptureBackend] (AVault Helper or Play-safe LocalMic fallback).
 */
class RecordingSession private constructor(
    val initializationMetadata: EnrichedCallData,
    val plan: RecordingPlan,
    val backendId: String,
    currentRecordingUri: Uri?,
    currentRecordingFile: File?,
) {

    interface SessionListener {
        fun onSessionFailed(session: RecordingSession, failure: RecordingFailure, reasonResId: Int)
    }

    class InitializationException(
        val userFriendlyMessage: String,
        technicalLogMessage: String,
        cause: Throwable? = null,
    ) : Exception(technicalLogMessage, cause)

    var currentRecordingUri: Uri? = currentRecordingUri
        private set

    var currentRecordingFile: File? = currentRecordingFile
        private set

    @Volatile
    private var captureSession: CaptureSession? = null

    @Volatile
    var failureReasonResId: Int? = null
        private set

    private val failureReported = AtomicBoolean(false)
    private val mainHandler = Handler(Looper.getMainLooper())

    val hasFailed: Boolean
        get() = failureReported.get()

    fun pause() {
        captureSession?.pause()
    }

    fun resume() {
        captureSession?.resume()
    }

    fun release() {
        val active = synchronized(this) {
            val current = captureSession
            captureSession = null
            current
        }
        runCatching { active?.release() }
            .onFailure { AppLogger.w("Could not release capture session cleanly", it) }
    }

    fun cancel(context: Context) {
        release()
        currentRecordingFile?.let { file ->
            runCatching { if (file.exists()) file.delete() }
                .onFailure { AppLogger.e("Failed deleting canceled recording file: ${file.name}", it) }
        }
    }

    companion object {
        // ForegroundService owns the IO dispatcher and stores the pending session
        // before crossing it. A second dispatcher hop here can drop a live capture
        // on cancellation before the caller obtains its cleanup handle.
        @androidx.annotation.WorkerThread
        suspend fun createAndStart(
            context: Service,
            backend: CaptureBackend,
            initializationMetadata: EnrichedCallData,
            plan: RecordingPlan,
            listener: SessionListener,
        ): RecordingSession {
            val appContext = context.applicationContext
            val storageResult = HierarchicalStorageManager.createRecordingFile(
                context = appContext,
                metadata = initializationMetadata,
                codec = plan.codec,
            ) ?: throw InitializationException(
                userFriendlyMessage = ContextCompat.getContextForLanguage(appContext)
                    .getString(R.string.recording_error_file_creation),
                technicalLogMessage = "Failed to create audio file in private vault storage."
            )

            val session = RecordingSession(
                initializationMetadata = initializationMetadata,
                plan = plan,
                backendId = backend.backendId,
                currentRecordingUri = storageResult.uri,
                currentRecordingFile = storageResult.file,
            )

            try {
                val bridgePlan = plan.toBridgePlan()
                val activeCapture = backend.startSession(
                    outputPfd = storageResult.descriptor,
                    plan = bridgePlan,
                ) { bridgeFailure: BridgeFailure ->
                    AppLogger.e("Capture backend (${backend.backendId}) reported failure: $bridgeFailure")
                    if (session.failureReported.compareAndSet(false, true)) {
                        val reasonResId = bridgeFailure.toDescriptionResId()
                        session.failureReasonResId = reasonResId
                        session.mainHandler.post {
                            listener.onSessionFailed(
                                session = session,
                                failure = bridgeFailure.toLegacyFailure(),
                                reasonResId = reasonResId,
                            )
                        }
                    }
                }
                session.captureSession = activeCapture
                AppLogger.i("RecordingSession active via backend=${backend.backendId}")
                return session
            } catch (e: Exception) {
                runCatching { storageResult.descriptor.close() }
                session.cancel(appContext)
                if (e is CancellationException || e is SecurityException) throw e
                throw InitializationException(
                    userFriendlyMessage = e.localizedMessage ?: ContextCompat.getContextForLanguage(appContext)
                        .getString(R.string.recording_error_cannot_reach_binder),
                    technicalLogMessage = "Capture backend ${backend.backendId} failed to start",
                    cause = e,
                )
            }
        }
    }
}
