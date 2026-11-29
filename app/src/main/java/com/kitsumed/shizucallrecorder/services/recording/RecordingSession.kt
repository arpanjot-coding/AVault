/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later, 
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package com.kitsumed.shizucallrecorder.services.recording

import android.app.Service
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import androidx.documentfile.provider.DocumentFile
import com.kitsumed.shizucallrecorder.IRecordingCallback
import com.kitsumed.shizucallrecorder.IShellService
import com.kitsumed.shizucallrecorder.R
import com.kitsumed.shizucallrecorder.data.call.EnrichedCallData
import com.kitsumed.shizucallrecorder.data.recording.RecordingFailure
import com.kitsumed.shizucallrecorder.data.recording.RecordingPlan
import com.kitsumed.shizucallrecorder.system.storage.HierarchicalStorageManager
import com.kitsumed.shizucallrecorder.utils.AppLogger
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Application-side owner of a single recording session.
 *
 * **Creating an instance of this class will immediately start a recording session (capturing audio) with the remote recording engine.**
 *
 * This class owns:
 *
 * - Hierarchical output destination creation
 * - The output ParcelFileDescriptor for the remote recording engine
 * - The resolved recording plan and metadata
 * - The communication with the remote recording engine through IShellService
 *
 * @throws InitializationException when failure happens during the initialization **on the application side**.
 */
class RecordingSession(
    val context: Service,
    remoteService: IShellService,
    val initializationMetadata: EnrichedCallData,
    val plan: RecordingPlan,
    private val listener: SessionListener
) {

    /**
     * Callback interface for receiving recording session events from the recording engine, such as failures.
     */
    interface SessionListener {
        /**
         * Called when the recording session receives a failure from the remote recording engine.
         *
         * **The session should be considered terminated after this callback.**
         */
        fun onSessionFailed(session: RecordingSession, failure: RecordingFailure)
    }

    /**
     * Exception thrown when the recording session cannot be initialized.
     *
     * @property userFriendlyMessage A message suitable for displaying to the user.
     * @property technicalLogMessage A detailed technical message for logging purposes.
     * @property cause The underlying cause of the exception, if any.
     */
    class InitializationException(
        val userFriendlyMessage: String,
        technicalLogMessage: String,
        cause: Throwable? = null
    ) : Exception(technicalLogMessage, cause)


    /**
     * The URI of the current recording file, or null if no recording is active.
     */
    var currentRecordingUri: Uri? = null
        private set

    /**
     * Direct file handle when recorded using automatic hierarchical storage.
     */
    var currentRecordingFile: File? = null
        private set

    /**
     * The ParcelFileDescriptor for the current recording file, or null if no recording is active.
     *
     * This is the file descriptor passed to the remote recording engine.
     */
    private var outputPfd: ParcelFileDescriptor? = null

    /**
     * The remote shell service, or null if the recording session of this specific instance has been released or canceled.
     */
    private var shellService: IShellService? = remoteService

    /**
     * The callback implementation for receiving recording events from the remote recording engine.
     */
    private val failureReported = AtomicBoolean(false)
    private val mainHandler = Handler(Looper.getMainLooper())

    private val recordingCallback = object : IRecordingCallback.Stub() {
        override fun onRecordingFailure(error: RecordingFailure) {
            AppLogger.e("Remote recording engine reported failure with error: $error")
            // Never call back into the engine from its Binder callback: the engine may
            // still hold its startup/shutdown lock while it waits for this call to return.
            if (failureReported.compareAndSet(false, true)) {
                mainHandler.post {
                    listener.onSessionFailed(this@RecordingSession, error)
                }
            }
        }
    }

    init {
        // Audio is always staged in the private vault. SAF content URIs cannot be
        // treated as filesystem paths and arbitrary .vault files may be blocked in
        // shared media folders. Users explicitly export a decrypted copy when needed.
        val storageResult = HierarchicalStorageManager.createRecordingFile(
            context = context,
            metadata = initializationMetadata,
            codec = plan.codec
        ) ?: throw InitializationException(
            userFriendlyMessage = ContextCompat.getContextForLanguage(context).getString(R.string.recording_error_file_creation),
            technicalLogMessage = "Failed to create audio file in private vault storage."
        )
        currentRecordingUri = storageResult.uri
        currentRecordingFile = storageResult.file
        outputPfd = storageResult.descriptor

        try {
            remoteService.startRecording(outputPfd!!, plan, recordingCallback)
            AppLogger.i("Recording session initialized the remote recording engine successfully.")
        } catch (e: Exception) {
            cancel(context)
            throw InitializationException(
                userFriendlyMessage = e.localizedMessage ?: ContextCompat.getContextForLanguage(context).getString(R.string.recording_error_cannot_reach_binder),
                technicalLogMessage = "Failed to communicate with remote recording engine via Binder.",
                cause = e
            )
        }
    }

    /**
     * Pauses the recording session.
     */
    fun pause() {
        shellService?.pauseRecording()
    }

    /**
     * Resumes the recording session.
     */
    fun resume() {
        shellService?.resumeRecording()
    }

    /**
     * Releases the recording session, stopping the recording and closing resources.
     */
    fun release() {
        // Detach exactly once before remote IPC; reentrant failure callbacks cannot
        // double-close the descriptor or stop a later session on the same engine.
        val resources = synchronized(this) {
            val detached = shellService to outputPfd
            shellService = null
            outputPfd = null
            detached
        }
        try {
            resources.first?.stopRecording()
        } catch (e: Exception) {
            AppLogger.w("Could not stop the remote recording engine", e)
        } finally {
            runCatching { resources.second?.close() }
        }
    }

    /**
     * Releases the recording session, stopping the recording and DELETING the output file.
     */
    fun cancel(context: Service) {
        release()
        currentRecordingFile?.let { f ->
            try {
                if (f.exists()) f.delete()
            } catch (e: Exception) {
                AppLogger.w("Failed to delete incomplete file.", e)
            }
        }
        currentRecordingUri?.let { uri ->
            try {
                DocumentFile.fromSingleUri(context, uri)?.delete()
            } catch (e: Exception) {
                AppLogger.w("Failed to delete incomplete recording file.", e)
            }
        }
    }
}
