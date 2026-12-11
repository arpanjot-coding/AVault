/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later,
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package io.avault.dialer.services.recording

import io.avault.dialer.services.RecordingDecisionEngine

import android.app.Notification
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.os.SystemClock
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import io.avault.dialer.R
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.data.call.CallDirection
import io.avault.dialer.data.call.CallLogEntry
import io.avault.dialer.data.call.CallLogRepository
import io.avault.dialer.data.call.EnrichedCallData
import io.avault.dialer.data.recording.RecordingFailure
import io.avault.dialer.services.recording.backend.CaptureBackend
import io.avault.dialer.services.recording.backend.HelperCaptureBackend
import io.avault.dialer.services.recording.backend.LocalMicCaptureBackend
import io.avault.dialer.system.permissions.PermissionChecks
import io.avault.dialer.system.export.AudioExporter
import io.avault.dialer.data.recording.RecordingAudioCheck
import io.avault.dialer.services.dialer.InCallController
import io.avault.dialer.system.security.VaultEncryptionManager
import io.avault.dialer.system.storage.HierarchicalStorageManager
import io.avault.dialer.utils.AppLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.cancellation.CancellationException

/**
 * RecordingForegroundService manages the active call-recording lifecycle, audio session state,
 * foreground notification, optional overlay, and encrypted finalization.
 */
class RecordingForegroundService : Service() {
    companion object {
        /** Intent action sent to initialize the service and start a new recording session. */
        const val ACTION_START_RECORDING = "io.avault.dialer.START_RECORDING"

        /** Intent action sent when the user manually triggers recording from standby. */
        const val ACTION_MANUAL_START = "io.avault.dialer.MANUAL_START"

        /** Intent action sent to put the service into standby waiting for manual start. */
        const val ACTION_STANDBY = "io.avault.dialer.STANDBY"

        /** Intent action sent to pause the current recording session. */
        const val ACTION_PAUSE_RECORDING = "io.avault.dialer.PAUSE_RECORDING"

        /** Intent action sent to resume the current recording session. */
        const val ACTION_RESUME_RECORDING = "io.avault.dialer.RESUME_RECORDING"

        /** Intent action sent to stop the current recording session and stop the service. */
        const val ACTION_STOP_RECORDING = "io.avault.dialer.STOP_RECORDING"

        /** Intent action sent when the user dismisses the ongoing notification. */
        const val ACTION_NOTIFICATION_DISMISSED = "io.avault.dialer.NOTIFICATION_DISMISSED"

        /** Boolean extra indicating explicit user initiation (bypasses manual-start standby). */
        const val EXTRA_USER_INITIATED = "io.avault.dialer.EXTRA_USER_INITIATED"
        const val EXTRA_OWNER = "io.avault.dialer.RECORDING_OWNER"
        const val EXTRA_VISIBLE_RETRY = "io.avault.dialer.VISIBLE_RECORDING_RETRY"

        private val _liveStateFlow = MutableStateFlow<RecordingServiceState>(RecordingServiceState.Standby(null))
        // A cancelled middle start must not let the next call race the first
        // attempt's cleanup, including across service instance recreation.
        private val startupMutex = Mutex()
        val liveStateFlow: StateFlow<RecordingServiceState> = _liveStateFlow.asStateFlow()

        fun isRecordingRunning(): Boolean {
            val s = _liveStateFlow.value
            return s.isRecordingActive || s.isStarting
        }
    }

    private lateinit var helperBackend: HelperCaptureBackend
    private lateinit var localBackend: LocalMicCaptureBackend
    private lateinit var appPreferences: AppPreferences
    private lateinit var recordingPlanResolver: RecordingPlanResolver
    private lateinit var notificationHelper: RecordingNotificationHelper
    private lateinit var overlayController: RecordingOverlayController

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var recordingStartJob: Job? = null

    // Keep foreground until flush/encryption/index persistence complete.
    private val finalizationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var finalizationJob: Job? = null
    private var pendingCallStart: Intent? = null
    private var sessionOwner: String? = null
    private var routeAtStart = "Unknown"
    private var latestStartId = 0
    private var destroyed = false
    private var isForegroundActive = false

    private var sessionStartTime: Long = 0L
    private var sessionStartElapsedMs: Long = 0L
    private var accumulatedPausedMs: Long = 0L
    private var pauseStartedAtMs: Long = 0L

    private val _serviceState = MutableStateFlow<RecordingServiceState>(RecordingServiceState.Standby(null))
    private var notificationState: RecordingServiceState? = null
    val serviceState = _serviceState.asStateFlow()

    override fun onCreate() {
        super.onCreate()
        notificationHelper = RecordingNotificationHelper(this)
        notificationHelper.createNotificationChannels()
        overlayController = RecordingOverlayController(this)

        appPreferences = AppPreferences.getInstance(this)
        recordingPlanResolver = RecordingPlanResolver(this)

        serviceScope.launch(Dispatchers.Main.immediate) {
            var oldState: RecordingServiceState = _serviceState.value
            _serviceState.collect { newState ->
                _liveStateFlow.value = newState
                if (oldState != newState) {
                    if (newState.metadata != null) updateNotification()
                    notificationHelper.handleStateChangeToasts(oldState, newState)
                    overlayController.showOverlay(newState)
                    oldState = newState
                }
            }
        }

        helperBackend = HelperCaptureBackend.getInstance(this)
        localBackend = LocalMicCaptureBackend(this)

        AppLogger.d("RecordingForegroundService initialized")
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        latestStartId = startId
        val action = intent?.action
        val state = _serviceState.value
        val owner = intent?.getStringExtra(EXTRA_OWNER)
        val isStart = action == ACTION_START_RECORDING || action == ACTION_STANDBY
        // A delayed stop can itself launch the service after a previous
        // instance was destroyed. Finish the empty start before owner checks.
        if (!isStart && state.metadata == null) {
            stopImmediatelySafely(startId)
            return START_NOT_STICKY
        }
        // A notification or queued start can outlive the permission it was created with.
        // Never gate STOP or PAUSE, and let an in-flight save finish normally.
        val needsMicrophone = isStart || action == ACTION_MANUAL_START || action == ACTION_RESUME_RECORDING
        if (needsMicrophone && !PermissionChecks.hasRecordAudioPermission(this)) {
            if (state is RecordingServiceState.Standby || state.isStarting) stopRecordingSessionAndService()
            return START_NOT_STICKY
        }
        if (isStart && !InCallController.allowsRecording(owner)) {
            if (state.metadata == null) stopImmediatelySafely(startId)
            return START_NOT_STICKY
        }
        if (action == ACTION_STOP_RECORDING) {
            val target = recordingStopTarget(
                owner, sessionOwner, pendingCallStart?.getStringExtra(EXTRA_OWNER),
                (state as? RecordingServiceState.Active)?.actionId,
                intent.identifier, intent.getBooleanExtra(EXTRA_USER_INITIATED, false)
            )
            if (target == RecordingStopTarget.QUEUED) pendingCallStart = null
            if (target != RecordingStopTarget.CURRENT || state is RecordingServiceState.Finalizing) return START_NOT_STICKY
        }
        if ((action == ACTION_MANUAL_START || action == ACTION_RESUME_RECORDING) &&
            !InCallController.allowsRecording(sessionOwner)
        ) {
            if (state.metadata == null) stopImmediatelySafely(startId)
            return START_NOT_STICKY
        }

        if (state is RecordingServiceState.Finalizing) {
            when (action) {
                ACTION_START_RECORDING, ACTION_STANDBY -> pendingCallStart = intent.let(::Intent)
                ACTION_NOTIFICATION_DISMISSED -> updateNotification(force = true)
            }
            return START_NOT_STICKY
        }

        when (action) {
            ACTION_START_RECORDING, ACTION_STANDBY -> {
                if ((state.isRecordingActive || state.isStarting) && sessionOwner == owner) {
                    AppLogger.w("Call start ignored. A recording is already starting or active.")
                    return START_NOT_STICKY
                }
                if (state.isRecordingActive) {
                    stopRecordingSessionAndService()
                    pendingCallStart = Intent(intent)
                    return START_NOT_STICKY
                }
                if (state.isStarting) recordingStartJob?.cancel()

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

                val userInitiated = intent.getBooleanExtra(EXTRA_USER_INITIATED, false)
                val shouldStart = action == ACTION_START_RECORDING &&
                    (userInitiated || !appPreferences.isManualRecordingStartEnabled())
                val initialState = if (shouldStart) RecordingServiceState.Starting(metadata) else RecordingServiceState.Standby(metadata)
                if (!isForegroundActive) {
                    if (!startForegroundWithType(notificationHelper.getServiceNotification(initialState))) {
                        if (shouldStart && !userInitiated && owner != null && PermissionChecks.hasRecordAudioPermission(this)) {
                            RecordingDecisionEngine.getInstance(this).onAutomaticStartBlocked(owner, intent)
                        } else if (userInitiated) {
                            notificationHelper.showErrorNotification(localizedString(R.string.recording_start_denied))
                        }
                        stopSelfResult(startId)
                        return START_NOT_STICKY
                    }
                    notificationState = initialState
                }
                sessionOwner = owner
                if (owner != null) RecordingDecisionEngine.getInstance(this).onRecordingServiceStarted(owner)
                if (shouldStart) {
                    beginRecording(metadata)
                } else {
                    _serviceState.value = initialState
                    updateNotification()
                    if (appPreferences.isPreferHelperBridgeEnabled()) {
                        serviceScope.launch(Dispatchers.IO) { helperBackend.preWarmEngine(timeoutMs = 3_000L) }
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
                } else if (!isForegroundActive) {
                    stopImmediatelySafely(startId)
                }
            }

            ACTION_PAUSE_RECORDING, ACTION_RESUME_RECORDING -> {
                val active = state as? RecordingServiceState.Active
                if (active != null && active.actionId == intent.identifier &&
                    (owner == null || owner == sessionOwner)) {
                    try {
                        val shouldPause = action == ACTION_PAUSE_RECORDING
                        if (shouldPause && !active.isPaused) {
                            active.session.pause()
                            pauseStartedAtMs = SystemClock.elapsedRealtime()
                            _serviceState.value = active.copy(isPaused = true)
                        } else if (!shouldPause && active.isPaused) {
                            active.session.resume()
                            if (pauseStartedAtMs > 0L) {
                                accumulatedPausedMs += (SystemClock.elapsedRealtime() - pauseStartedAtMs).coerceAtLeast(0L)
                                pauseStartedAtMs = 0L
                            }
                            _serviceState.value = active.copy(isPaused = false)
                        }
                    } catch (e: Exception) {
                        AppLogger.e("Could not change recording pause state", e)
                        notificationHelper.showErrorNotification(localizedString(R.string.recording_error_cannot_reach_binder))
                        stopRecordingSessionAndService()
                    }
                }
            }

            ACTION_STOP_RECORDING -> stopRecordingSessionAndService()

            ACTION_NOTIFICATION_DISMISSED -> {
                AppLogger.d("Ongoing foreground service notification dismissed by user, reposting.")
                updateNotification(force = true)
            }

            else -> {
                if (!isForegroundActive && state.metadata == null) {
                    stopImmediatelySafely(startId)
                }
            }
        }
        return START_NOT_STICKY
    }

    private fun stopImmediatelySafely(startId: Int) {
        if (!isForegroundActive) {
            startForegroundWithType(notificationHelper.getServiceNotification(_serviceState.value))
        }
        if (!destroyed) {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            isForegroundActive = false
            stopSelfResult(startId)
        }
    }

    private fun beginRecording(metadata: EnrichedCallData) {
        val owner = sessionOwner
        val starting = RecordingServiceState.Starting(metadata)
        _serviceState.value = starting
        updateNotification()
        if (_serviceState.value !== starting) return

        recordingStartJob = serviceScope.launch {
            val pending = java.util.concurrent.atomic.AtomicReference<RecordingSession?>()
            startupMutex.lock()
            try {
                ensureActive()
                val createdSession = withContext(Dispatchers.IO) {
                    val chosenBackend: CaptureBackend = resolveActiveBackend(metadata.isThirdPartyCall)
                    ensureActive()
                    val plan = recordingPlanResolver.resolve(metadata)
                    if (!InCallController.allowsRecording(owner)) throw CancellationException("Call changed")
                    if (!PermissionChecks.hasRecordAudioPermission(this@RecordingForegroundService)) {
                        throw SecurityException("Microphone access revoked")
                    }
                    AppLogger.i("Resolved final recording plan: $plan via ${chosenBackend.backendId}")
                    val session = RecordingSession.createAndStart(
                        context = this@RecordingForegroundService,
                        backend = chosenBackend,
                        initializationMetadata = metadata,
                        plan = plan,
                        listener = object : RecordingSession.SessionListener {
                            override fun onSessionFailed(
                                session: RecordingSession,
                                failure: RecordingFailure,
                                reasonResId: Int
                            ) {
                                val currentActive = (_serviceState.value as? RecordingServiceState.Active)?.session
                                if (currentActive !== session && (pending.get() !== session || _serviceState.value !== starting)) return
                                val userFriendlyMessage = localizedString(reasonResId)
                                AppLogger.w("Recording session failure: $failure. Message: $userFriendlyMessage")
                                if (chosenBackend === helperBackend && reasonResId == R.string.recording_helper_unavailable) {
                                    serviceScope.launch { helperBackend.refreshStatus() }
                                } else {
                                    notificationHelper.showErrorNotification(userFriendlyMessage)
                                }
                                stopRecordingSessionAndService()
                            }
                        }
                    )
                    pending.set(session)
                    session
                }

                if (_serviceState.value !== starting || destroyed || !InCallController.allowsRecording(owner)) {
                    if (_serviceState.value === starting) stopRecordingSessionAndService()
                    return@launch
                }

                if (createdSession.hasFailed) {
                    val failureRes = createdSession.failureReasonResId ?: R.string.recording_helper_unavailable
                    notificationHelper.showErrorNotification(localizedString(failureRes))
                    stopRecordingSessionAndService()
                    return@launch
                }

                sessionStartTime = System.currentTimeMillis()
                sessionStartElapsedMs = SystemClock.elapsedRealtime()
                routeAtStart = InCallController.recordingStartRoute(sessionOwner)
                accumulatedPausedMs = 0L
                pauseStartedAtMs = 0L
                _serviceState.value = RecordingServiceState.Active(
                    session = createdSession,
                    isPaused = false,
                    metadata = metadata
                )
                pending.set(null)
                AppLogger.i("Recording session started successfully. Service state updated to Active.")
            } catch (e: RecordingSession.InitializationException) {
                if (_serviceState.value !== starting) return@launch
                AppLogger.e("Capture backend reported initialization failure", e)
                notificationHelper.showErrorNotification(e.userFriendlyMessage)
                stopRecordingSessionAndService()
            } catch (e: SecurityException) {
                if (_serviceState.value !== starting) return@launch
                AppLogger.e("Recording permission denied", e)
                val message = if (PermissionChecks.hasRecordAudioPermission(this@RecordingForegroundService)) {
                    R.string.recording_helper_permission_denied
                } else R.string.setup_mic_needed
                notificationHelper.showErrorNotification(localizedString(message))
                stopRecordingSessionAndService()
            } catch (e: CancellationException) {
                if (isActive && _serviceState.value === starting && !destroyed) {
                    stopRecordingSessionAndService()
                }
                throw e
            } catch (e: Exception) {
                if (_serviceState.value !== starting) return@launch
                AppLogger.e("Failed to start capture backend.", e)
                notificationHelper.showErrorNotification(localizedString(R.string.recording_helper_unavailable))
                stopRecordingSessionAndService()
            } finally {
                try {
                    pending.getAndSet(null)?.let { orphan ->
                        withContext(NonCancellable + Dispatchers.IO) { orphan.cancel(this@RecordingForegroundService) }
                    }
                } finally {
                    startupMutex.unlock()
                }
            }
        }
    }

    private suspend fun resolveActiveBackend(appCall: Boolean): CaptureBackend {
        if (appPreferences.isPreferHelperBridgeEnabled()) {
            val helperReady = runCatching { helperBackend.preWarmEngine(timeoutMs = 4_000L) }.getOrDefault(false)
            if (helperReady && helperBackend.isReady()) {
                AppLogger.i("Selected AVault Helper capture backend")
                return helperBackend
            }
        }
        if (appCall) {
            // A disconnected Helper must not silently turn an app call into a room-mic recording.
            throw RecordingSession.InitializationException(
                localizedString(R.string.recording_helper_unavailable), "App call requires a connected Helper",
            )
        }
        AppLogger.i("Using Play-safe LocalMicCaptureBackend")
        return localBackend
    }

    override fun onDestroy() {
        AppLogger.v("RecordingForegroundService is destroying; finalizing any detached session.")
        destroyed = true
        pendingCallStart = null
        serviceScope.cancel()
        _liveStateFlow.value = RecordingServiceState.Standby(null)
        overlayController.hideOverlay()
        if (_serviceState.value !is RecordingServiceState.Finalizing) {
            stopRecordingSessionAndService()
        }
        if (finalizationJob == null) releaseDependencies()
        super.onDestroy()
    }

    private fun releaseDependencies() {
        finalizationScope.cancel()
    }

    private data class FinalizationResult(
        val file: File?,
        val warningResId: Int? = null
    )

    private fun stopRecordingSessionAndService() {
        pendingCallStart = null
        recordingStartJob?.cancel()

        if (_serviceState.value is RecordingServiceState.Finalizing) return
        val activeSession = (_serviceState.value as? RecordingServiceState.Active)?.session

        if (activeSession == null) {
            _serviceState.value = RecordingServiceState.Standby()
            if (!destroyed) {
                stopImmediatelySafely(latestStartId)
            }
            return
        }

        // Detach before IPC or disk I/O so duplicate STOP/failure callbacks cannot finalize twice.
        val startedAt = sessionStartTime
        val endedElapsed = SystemClock.elapsedRealtime()
        val finalPausedMs = if (pauseStartedAtMs > 0L) {
            accumulatedPausedMs + (endedElapsed - pauseStartedAtMs).coerceAtLeast(0L)
        } else {
            accumulatedPausedMs
        }
        val activeDurationMs = (endedElapsed - sessionStartElapsedMs - finalPausedMs).coerceAtLeast(0L)
        sessionStartTime = 0L
        sessionStartElapsedMs = 0L
        accumulatedPausedMs = 0L
        pauseStartedAtMs = 0L

        val encryptionEnabled = appPreferences.isEncryptionEnabled()
        val initialRoute = routeAtStart
        _serviceState.value = RecordingServiceState.Finalizing(activeSession.initializationMetadata)
        if (!destroyed) updateNotification()
        overlayController.hideOverlay()
        finalizationJob = finalizationScope.launch {
            val result = withContext(Dispatchers.IO + NonCancellable) {
                try {
                    finalizeRecording(activeSession, startedAt, activeDurationMs, encryptionEnabled, initialRoute)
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
            val savedFile = result.file?.takeIf {
                appPreferences.isPostRecordingFileActionsNotificationEnabled() && it.exists() && it.length() > 0
            }
            _serviceState.value = RecordingServiceState.Standby()
            val nextCall = pendingCallStart
            pendingCallStart = null
            if (nextCall != null) {
                onStartCommand(nextCall, 0, latestStartId)
            } else {
                val showStopped = savedFile == null && PermissionChecks.hasNotificationPermission(this@RecordingForegroundService)
                val notificationBehavior = if (showStopped) ServiceCompat.STOP_FOREGROUND_DETACH
                    else ServiceCompat.STOP_FOREGROUND_REMOVE
                ServiceCompat.stopForeground(this@RecordingForegroundService, notificationBehavior)
                isForegroundActive = false
                if (showStopped) notificationHelper.showStoppedNotification()
                stopSelfResult(latestStartId)
            }
            if (savedFile != null) {
                notificationHelper.showPostCallNotification(
                    HierarchicalStorageManager.getShareableUri(applicationContext, savedFile),
                    activeSession.initializationMetadata,
                )
            }
        }
    }

    private suspend fun finalizeRecording(
        session: RecordingSession,
        startedAt: Long,
        activeDurationMs: Long,
        encryptionEnabled: Boolean,
        initialRoute: String,
    ): FinalizationResult {
        session.release()
        val rawFile = session.currentRecordingFile ?: return FinalizationResult(null, R.string.audio_check_empty)
        val empty = !rawFile.exists() || rawFile.length() == 0L
        val audioCheck = if (empty) RecordingAudioCheck.EMPTY else AudioExporter.checkRecording(rawFile)
        var warning: Int? = audioCheck.warning
        var finalFile = rawFile
        if (empty) {
            rawFile.delete()
            if (session.initializationMetadata.isThirdPartyCall) {
                return FinalizationResult(null, R.string.audio_check_empty)
            }
        } else if (encryptionEnabled) {
            val vaultFile = File(rawFile.parentFile, "${rawFile.name}.${VaultEncryptionManager.VAULT_EXTENSION}")
            if (VaultEncryptionManager.encryptFile(rawFile, vaultFile)) {
                if (!rawFile.delete()) AppLogger.w("Could not remove finalized private plaintext recording")
                finalFile = vaultFile
            } else {
                warning = R.string.recording_encryption_failed
            }
        }

        try {
            val meta = session.initializationMetadata
            val durationSeconds = activeDurationMs / 1000L
            val contactName = meta.callerName?.takeIf { it.isNotBlank() }
                ?: meta.getBestNumber().takeIf { it.isNotBlank() }
                ?: if (meta.isThirdPartyCall) HierarchicalStorageManager.resolveAppType(meta)
                else localizedString(R.string.post_recording_notification_unknown_caller)
            val entry = CallLogEntry(
                contactName = contactName,
                phoneNumberOrSource = meta.getBestNumber(),
                appType = HierarchicalStorageManager.resolveAppType(meta),
                timestamp = startedAt,
                durationSeconds = durationSeconds,
                filePath = finalFile.absolutePath,
                fileSize = finalFile.length(),
                callDirection = meta.direction.name,
                audioCheck = audioCheck,
                audioRoute = initialRoute,
            )
            val repository = CallLogRepository.getInstance(applicationContext)
            repository.addCompleted(entry)
            AppLogger.i("Recorded call finalized in private vault (${durationSeconds}s)")
            if (appPreferences.isAutoDeleteEnabled()) {
                runCatching { repository.purgeExpiredRecordings(appPreferences.getAutoDeleteDays()) }
                    .onFailure { AppLogger.w("Could not finish automatic retention cleanup", it) }
            }
        } catch (e: Exception) {
            AppLogger.e("Failed to persist completed recording; audio retained in private vault", e)
            return FinalizationResult(null, R.string.recording_save_failed)
        }
        return FinalizationResult(finalFile.takeUnless { empty }, warning)
    }

    private fun localizedString(resId: Int): String =
        ContextCompat.getContextForLanguage(this).getString(resId)

    private fun updateNotification(force: Boolean = false) {
        val state = _serviceState.value
        if (!force && isForegroundActive && notificationState == state) return
        if (startForegroundWithType(notificationHelper.getServiceNotification(state))) {
            notificationState = state
        }
    }

    private fun startForegroundWithType(notification: Notification): Boolean {
        return try {
            ServiceCompat.startForeground(
                this,
                RecordingNotificationHelper.SERVICE_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE,
            )
            isForegroundActive = true
            true
        } catch (e: SecurityException) {
            AppLogger.w("Android denied microphone access for the recording service", e)
            false
        } catch (e: IllegalStateException) {
            AppLogger.w("Android denied starting the recording service in the background", e)
            false
        }
    }
}
