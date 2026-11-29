/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later, 
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package com.kitsumed.shizucallrecorder.services.recording

import android.app.Notification
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import java.io.File
import com.kitsumed.shizucallrecorder.IShellService
import com.kitsumed.shizucallrecorder.R
import com.kitsumed.shizucallrecorder.data.AppPreferences
import com.kitsumed.shizucallrecorder.data.call.CallDirection
import com.kitsumed.shizucallrecorder.data.call.CallLogEntry
import com.kitsumed.shizucallrecorder.data.call.CallLogRepository
import com.kitsumed.shizucallrecorder.data.call.EnrichedCallData
import com.kitsumed.shizucallrecorder.data.recording.RecordingFailure
import com.kitsumed.shizucallrecorder.integrations.shizuku.ShizukuConnectionManager
import com.kitsumed.shizucallrecorder.system.storage.HierarchicalStorageManager
import com.kitsumed.shizucallrecorder.utils.AppLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.NonCancellable
import kotlin.coroutines.cancellation.CancellationException

/**
 * RecordingForegroundService is the long-running service that manage the audio-recording logic.
 */
class RecordingForegroundService : Service() {
    companion object {
        // -- Intent action for controlling and initializing the service lifecycle. --

        /** Intent action sent to this service to initialize the service and immediately start a new recording session. */
        const val ACTION_START_RECORDING = "com.kitsumed.shizucallrecorder.START_RECORDING"

        /** Intent action sent to this service to start a new recording session, triggered manually by the user (via notification action or quick settings tile). */
        const val ACTION_MANUAL_START = "com.kitsumed.shizucallrecorder.MANUAL_START"

        /** Intent action sent to this service to put the service in a standby state, waiting for the call to be answered before starting the recording session. */
        const val ACTION_STANDBY = "com.kitsumed.shizucallrecorder.STANDBY"

        /** Intent action sent to this service to pause the current recording session. */
        const val ACTION_PAUSE_RECORDING = "com.kitsumed.shizucallrecorder.PAUSE_RECORDING"

        /** Intent action sent to this service to resume the current recording session. */
        const val ACTION_RESUME_RECORDING = "com.kitsumed.shizucallrecorder.RESUME_RECORDING"

        /** Intent action sent to this service to stop the current recording session and stop the foreground service. */
        const val ACTION_STOP_RECORDING = "com.kitsumed.shizucallrecorder.STOP_RECORDING"

        /** Intent action sent to this service when the user dismisses the ongoing notification. */
        const val ACTION_NOTIFICATION_DISMISSED = "com.kitsumed.shizucallrecorder.NOTIFICATION_DISMISSED"
    }

    // ── Dependencies ──────────────────────────────────────────────────────────
    private lateinit var shizukuManager: ShizukuConnectionManager

    private lateinit var appPreferences: AppPreferences

    private lateinit var recordingPlanResolver: RecordingPlanResolver
    private lateinit var notificationHelper: RecordingNotificationHelper

    private lateinit var overlayController: RecordingOverlayController

    /** Scope for service lifecycle operations (binding, etc.) */
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var recordingStartJob: Job? = null
    // Keep foreground until flush/encryption/index persistence complete. A following
    // call waits rather than racing the previous call's remote encoder shutdown.
    private val finalizationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var finalizationJob: Job? = null
    private var pendingCallStart: Intent? = null
    private var latestStartId = 0
    private var destroyed = false

    private var sessionStartTime: Long = 0L

    // ── Recording session state ────────────────────────────────────────────────────────

    /* The current state of the service. */
    private val _serviceState = MutableStateFlow<RecordingServiceState>(RecordingServiceState.Standby(null))

    /* Exposes the current state of the recording service (read-only) for external observation. */
    val serviceState = _serviceState.asStateFlow()

    // ── Service lifecycle ──────────────────────────────────────────────────────────────

    override fun onCreate() {
        super.onCreate()
        notificationHelper = RecordingNotificationHelper(this)
        notificationHelper.createNotificationChannels()
        overlayController = RecordingOverlayController(this)

        appPreferences = AppPreferences(this)
        recordingPlanResolver = RecordingPlanResolver(this)

        serviceScope.launch(Dispatchers.Main.immediate) {
            var oldState: RecordingServiceState = _serviceState.value
            _serviceState.collect { newState ->
                if (oldState != newState) {
                    if (newState.metadata != null) updateNotification()
                    notificationHelper.handleStateChangeToasts(oldState, newState)
                    overlayController.showOverlay(newState)
                    oldState = newState
                }
            }
        }

        shizukuManager = ShizukuConnectionManager(this) {
            AppLogger.w("Received callback from ShizukuConnectionManager: Shizuku disconnected unexpectedly. Stopping recording service...")
            serviceScope.launch {
                if (_serviceState.value.isRecordingActive || _serviceState.value.isStarting) {
                    notificationHelper.showErrorNotification(localizedString(R.string.recording_error_shizuku_disconnected_unexpectedly))
                    stopRecordingSessionAndService()
                }
            }
        }

        AppLogger.d("RecordingForegroundService initialized")
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        latestStartId = startId
        val action = intent?.action
        val state = _serviceState.value

        if (state is RecordingServiceState.Finalizing) {
            when (action) {
                ACTION_START_RECORDING, ACTION_STANDBY -> pendingCallStart = intent?.let(::Intent)
                ACTION_STOP_RECORDING -> pendingCallStart = null
                ACTION_NOTIFICATION_DISMISSED -> updateNotification()
            }
            return START_NOT_STICKY
        }

        if (state.metadata == null && action != ACTION_START_RECORDING && action != ACTION_STANDBY) {
            stopSelf(startId)
            return START_NOT_STICKY
        }

        when (action) {
            ACTION_START_RECORDING, ACTION_STANDBY -> {
                if (state.isRecordingActive || state.isStarting) {
                    AppLogger.w("Call start ignored. A recording is already starting or active.")
                    return START_NOT_STICKY
                }

                val metadata = IntentCompat.getParcelableExtra(
                    intent,
                    EnrichedCallData.EXTRA_METADATA,
                    EnrichedCallData::class.java
                )
                if (metadata == null) {
                    AppLogger.e("Call start received without metadata.")
                    notificationHelper.showErrorNotification(localizedString(R.string.recording_unexpected_error))
                    stopRecordingSessionAndService()
                    return START_NOT_STICKY
                }

                if (action == ACTION_START_RECORDING && !appPreferences.isManualRecordingStartEnabled()) {
                    beginRecording(metadata)
                } else {
                    _serviceState.value = RecordingServiceState.Standby(metadata)
                    updateNotification()
                    if (!appPreferences.isShizukuStartOnRecordEnabled()) {
                        tryStartShizukuServer()
                    }
                    AppLogger.i("Entered standby for ${metadata.direction} call")
                }
            }

            ACTION_MANUAL_START -> {
                if (state is RecordingServiceState.Standby &&
                    state.metadata != null && state.startActionId != null &&
                    state.startActionId == intent.identifier
                ) {
                    beginRecording(state.metadata)
                }
            }

            ACTION_PAUSE_RECORDING, ACTION_RESUME_RECORDING -> {
                val active = state as? RecordingServiceState.Active
                if (active != null) {
                    try {
                        val shouldPause = action == ACTION_PAUSE_RECORDING
                        if (shouldPause) active.session.pause() else active.session.resume()
                        _serviceState.value = active.copy(isPaused = shouldPause)
                    } catch (e: Exception) {
                        AppLogger.e("Could not change recording pause state", e)
                        notificationHelper.showErrorNotification(localizedString(R.string.recording_error_cannot_reach_binder))
                        stopRecordingSessionAndService()
                    }
                }
            }

            ACTION_STOP_RECORDING -> stopRecordingSessionAndService()
            ACTION_NOTIFICATION_DISMISSED -> {
                AppLogger.d("Ongoing foreground service notification dismissed by user (Android 14+), reposting.")
                updateNotification()
            }
        }
        return START_NOT_STICKY
    }

    private fun beginRecording(metadata: EnrichedCallData) {
        val starting = RecordingServiceState.Starting(metadata)
        _serviceState.value = starting
        updateNotification()
        tryStartShizukuServer()
        if (_serviceState.value !== starting) return

        recordingStartJob = serviceScope.launch {
            try {
                ShizukuConnectionManager.waitForServer()
                val service = shizukuManager.getShellService()
                ensureActive()
                startNewRecordingSession(service, metadata)
            } catch (e: SecurityException) {
                AppLogger.e("Shizuku permission was denied / not granted", e)
                notificationHelper.showErrorNotification(localizedString(R.string.recording_shizuku_permission_denied))
                stopRecordingSessionAndService()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLogger.e("Failed to perform ShellService binding with Shizuku.", e)
                notificationHelper.showErrorNotification(localizedString(R.string.recording_shizuku_not_started))
                stopRecordingSessionAndService()
            }
        }
    }

    private fun tryStartShizukuServer() {
        if (appPreferences.isShizukuAutoManageEnabled()) {
            val authKey = appPreferences.getShizukuAuthKey()
            if (authKey.isNotBlank()) {
                ShizukuConnectionManager.startServer(this, authKey)
            } else {
                notificationHelper.showErrorNotification(localizedString(R.string.recording_shizuku_auth_key_missing))
                notificationHelper.showToast(localizedString(R.string.recording_shizuku_auth_key_missing))
                stopRecordingSessionAndService()
            }
        }
    }

    override fun onDestroy() {
        AppLogger.v("RecordingForegroundService is destroying; finalizing any detached session.")
        destroyed = true
        pendingCallStart = null
        serviceScope.cancel()
        overlayController.hideOverlay()
        if (_serviceState.value !is RecordingServiceState.Finalizing) {
            stopRecordingSessionAndService()
        }
        if (finalizationJob == null) releaseDependencies()
        super.onDestroy()
    }

    private fun releaseDependencies() {
        shizukuManager.unbind()
        if (appPreferences.isShizukuAutoManageEnabled() && !appPreferences.isShizukuKeepAliveEnabled()) {
            ShizukuConnectionManager.stopServer(this, appPreferences.getShizukuAuthKey())
        }
        finalizationScope.cancel()
    }

    private fun startNewRecordingSession(service: IShellService, metadata: EnrichedCallData) {
        if (_serviceState.value.isRecordingActive) {
            AppLogger.w("startNewRecordingSession() called while a session is already active – ignoring")
            return
        }

        val plan = recordingPlanResolver.resolve(metadata)
        AppLogger.i("Resolved final recording plan: $plan")

        sessionStartTime = System.currentTimeMillis()

        val activeSession = try {
            RecordingSession(
                context = this,
                remoteService = service,
                initializationMetadata = metadata,
                plan = plan,
                listener = object : RecordingSession.SessionListener {
                    override fun onSessionFailed(session: RecordingSession, failure: RecordingFailure) {
                        // Ignore a late failure from a previous call's session.
                        if ((_serviceState.value as? RecordingServiceState.Active)?.session !== session) return
                        val userFriendlyMessage = localizedString(failure.descriptionResId)
                        AppLogger.w("Recording session failure: $failure. Message: $userFriendlyMessage")
                        notificationHelper.showErrorNotification(userFriendlyMessage)
                        stopRecordingSessionAndService()
                    }
                }
            )
        } catch (e: RecordingSession.InitializationException) {
            AppLogger.e(e.message ?: "Empty Message.", "Remote recording engine reported: $e")
            notificationHelper.showErrorNotification(e.userFriendlyMessage)
            stopRecordingSessionAndService()
            return
        }

        _serviceState.value = RecordingServiceState.Active(
            session = activeSession,
            isPaused = false,
            metadata = metadata
        )

        AppLogger.i("The recording session has been started successfully. Service state updated to Active.")
    }

    private data class FinalizationResult(
        val file: File?,
        val warningResId: Int? = null
    )

    private fun stopRecordingSessionAndService() {
        pendingCallStart = null
        recordingStartJob?.cancel()
        recordingStartJob = null
        if (_serviceState.value is RecordingServiceState.Finalizing) return
        val activeSession = (_serviceState.value as? RecordingServiceState.Active)?.session

        if (activeSession == null) {
            _serviceState.value = RecordingServiceState.Standby()
            if (!destroyed) {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelfResult(latestStartId)
            }
            return
        }

        // Detach before IPC or disk I/O. Duplicate STOP/failure callbacks cannot
        // finalize twice or accidentally stop a later call's recording session.
        val startedAt = sessionStartTime
        val endedAt = System.currentTimeMillis()
        val encryptionEnabled = appPreferences.isEncryptionEnabled()
        _serviceState.value = RecordingServiceState.Finalizing(activeSession.initializationMetadata)
        if (!destroyed) updateNotification()
        overlayController.hideOverlay()
        finalizationJob = finalizationScope.launch {
            val result = withContext(Dispatchers.IO + NonCancellable) {
                try {
                    finalizeRecording(activeSession, startedAt, endedAt, encryptionEnabled)
                } catch (e: Exception) {
                    AppLogger.e("Unexpected error finalizing private recording", e)
                    FinalizationResult(null, R.string.recording_save_failed)
                }
            }
            finalizationJob = null
            if (destroyed) {
                releaseDependencies()
                return@launch
            }

            result.warningResId?.let { notificationHelper.showErrorNotification(localizedString(it)) }
            if (appPreferences.isPostRecordingFileActionsNotificationEnabled()) {
                result.file?.takeIf { it.exists() && it.length() > 0 }?.let { savedFile ->
                    notificationHelper.showPostCallNotification(
                        HierarchicalStorageManager.getShareableUri(applicationContext, savedFile),
                        activeSession.initializationMetadata
                    )
                }
            }
            _serviceState.value = RecordingServiceState.Standby()
            val nextCall = pendingCallStart
            pendingCallStart = null
            if (nextCall != null) {
                // onStartCommand already advanced latestStartId. Only reuse the
                // accepted intent if no later STOP cleared it while saving.
                onStartCommand(nextCall, 0, latestStartId)
            } else {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelfResult(latestStartId)
            }
        }
    }

    private fun finalizeRecording(
        session: RecordingSession,
        startedAt: Long,
        endedAt: Long,
        encryptionEnabled: Boolean
    ): FinalizationResult {
        session.release()
        val rawFile = session.currentRecordingFile
        // A failed/aborted engine start must not create an empty library entry.
        if (rawFile == null || !rawFile.exists() || rawFile.length() == 0L) {
            rawFile?.delete()
            return FinalizationResult(null)
        }

        var warning: Int? = null
        var finalFile = rawFile
        if (encryptionEnabled) {
            val vaultFile = File(rawFile.parentFile, "${rawFile.name}.${com.kitsumed.shizucallrecorder.system.security.VaultEncryptionManager.VAULT_EXTENSION}")
            if (com.kitsumed.shizucallrecorder.system.security.VaultEncryptionManager.encryptFile(rawFile, vaultFile)) {
                if (!rawFile.delete()) AppLogger.w("Could not remove finalized private plaintext recording")
                finalFile = vaultFile
            } else {
                // Preserve recoverable audio privately and show an explicit warning.
                warning = R.string.recording_encryption_failed
            }
        }

        try {
            val meta = session.initializationMetadata
            val durationSeconds = ((endedAt - startedAt) / 1000L).coerceAtLeast(0L)
            val contactName = meta.callerName?.takeIf { it.isNotBlank() }
                ?: meta.getBestNumber().takeIf { it.isNotBlank() }
                ?: localizedString(R.string.post_recording_notification_unknown_caller)
            val entry = CallLogEntry(
                contactName = contactName,
                phoneNumberOrSource = meta.getBestNumber(),
                appType = HierarchicalStorageManager.resolveAppType(meta),
                timestamp = startedAt.takeIf { it > 0L } ?: endedAt,
                durationSeconds = durationSeconds,
                filePath = finalFile.absolutePath,
                fileSize = finalFile.length(),
                callDirection = if (meta.direction == CallDirection.OUTGOING) "OUTGOING" else "INCOMING",
                audioRoute = "Speaker"
            )
            val repository = CallLogRepository.getInstance(applicationContext)
            repository.add(entry)
            AppLogger.i("Recorded call finalized in private vault (${durationSeconds}s)")
            if (appPreferences.isAutoDeleteEnabled()) {
                // Cleanup is separate from saving this call. A cleanup/index failure
                // must not report that the newly persisted recording was lost.
                runCatching { repository.purgeExpiredRecordings(appPreferences.getAutoDeleteDays()) }
                    .onFailure { AppLogger.w("Could not finish automatic retention cleanup", it) }
            }
        } catch (e: Exception) {
            AppLogger.e("Failed to persist completed recording; audio retained in private vault", e)
            return FinalizationResult(null, R.string.recording_save_failed)
        }
        return FinalizationResult(finalFile, warning)
    }

    private fun localizedString(resId: Int): String =
        ContextCompat.getContextForLanguage(this).getString(resId)

    private fun updateNotification() {
        val notification = notificationHelper.getServiceNotification(_serviceState.value)
        startForegroundWithType(notification)
    }

    private fun startForegroundWithType(notification: Notification) {
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(
                RecordingNotificationHelper.SERVICE_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(
                RecordingNotificationHelper.SERVICE_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        }
    }
}
