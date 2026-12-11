/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.ipc

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.DeadObjectException
import android.os.IBinder
import android.os.ParcelFileDescriptor
import android.os.RemoteCallbackList
import io.avault.bridge.IHelperBridge
import io.avault.bridge.IHelperCallListener
import io.avault.bridge.IAppCallNoticeListener
import io.avault.bridge.IHelperStatusListener
import io.avault.bridge.ILogCallback
import io.avault.bridge.IRecordingCallback
import io.avault.bridge.model.HelperStatus
import io.avault.bridge.model.RecordingFailure
import io.avault.bridge.model.RecordingPlan
import io.avault.core.logging.BridgeLogger
import io.avault.helper.bootstrap.EngineProcessManager
import io.avault.helper.bootstrap.HelperPreferences
import io.avault.helper.bootstrap.HelperTrustConfig
import io.avault.helper.voip.VoipEventHub
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

/**
 * Cert-pinned AIDL endpoint bound by AVault Dialer (:app).
 * Caller certificate verification is enforced inside every Binder transaction via
 * kernel-supplied [Binder.getCallingUid], never trusting onBind() UID.
 */
class HelperBridgeService : Service() {

    private val prefs by lazy { HelperPreferences(applicationContext) }
    private val engineManager by lazy { EngineProcessManager.getInstance(applicationContext) }
    private var bound = false
    private val statusListeners = object : RemoteCallbackList<IHelperStatusListener>() {
        override fun onCallbackDied(callback: IHelperStatusListener) {
            publishDialerState()
        }
    }
    private val statusScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private fun publishDialerState() {
        statusScope.launch {
            connected.value = bound && statusListeners.registeredCallbackCount > 0
        }
    }

    private val binder = object : IHelperBridge.Stub() {

        override fun getStatus(): HelperStatus {
            enforceTrustedCaller()
            val snap = HelperBinderRegistry.snapshot.value
            val active = snap.running && HelperBinderRegistry.getActiveService() != null
            return HelperStatus(
                engineRunning = active,
                activationMode = snap.activationMode.name,
                shellUid = if (active) snap.uid else -1,
                hasCaptureAudioOutput = active && snap.hasCaptureAudioOutput,
                hasCaptureVoiceCommOutput = active && snap.hasCaptureVoiceCommOutput,
                voipDetectionEnabled = prefs.voipDetectionEnabled,
            )
        }

        override fun ensureEngineReady(timeoutMs: Int): Boolean {
            enforceTrustedCaller()
            if (HelperBinderRegistry.getActiveService() != null) return true
            val safeTimeout = timeoutMs.toLong().coerceIn(500L, 15_000L)
            return runBlocking {
                engineManager.ensureEngineReady(safeTimeout)
            }
        }

        override fun setLogCallback(appLoggerCallback: ILogCallback?, isRedactionEnabled: Boolean) {
            enforceTrustedCaller()
            HelperBinderRegistry.setLogCallback(appLoggerCallback, isRedactionEnabled)
        }

        override fun startRecording(
            outputFile: ParcelFileDescriptor?,
            plan: RecordingPlan?,
            callback: IRecordingCallback?
        ) {
            try {
                try {
                    enforceTrustedCaller()
                } catch (sec: SecurityException) {
                    runCatching { callback?.onRecordingFailure(RecordingFailure.CALLER_UNTRUSTED) }
                    throw sec
                }

                if (outputFile == null || plan == null || callback == null) {
                    runCatching { callback?.onRecordingFailure(RecordingFailure.CAPTURE_START_FAILED) }
                    throw IllegalArgumentException("Missing output file, recording plan or owner callback")
                }

                var shell = HelperBinderRegistry.getActiveService()
                if (shell == null) {
                    val booted = runBlocking { engineManager.ensureEngineReady(5_000L) }
                    if (booted) {
                        shell = HelperBinderRegistry.getActiveService()
                    }
                }

                if (shell == null) {
                    BridgeLogger.w(TAG, "startRecording called while shell engine unavailable")
                    runCatching { callback.onRecordingFailure(RecordingFailure.ENGINE_UNAVAILABLE) }
                    throw IllegalStateException("AVault Helper shell engine unavailable")
                }

                HelperBinderRegistry.reserveCapture(shell, callback)
                try {
                    shell.startRecording(outputFile, plan, callback.asBinder())
                } catch (err: Throwable) {
                    HelperBinderRegistry.forgetCapture(shell, callback)
                    BridgeLogger.e(TAG, "Forwarding startRecording to ShellService failed", err)
                    val failure = if (err is DeadObjectException || !shell.asBinder().isBinderAlive) {
                        RecordingFailure.ENGINE_UNAVAILABLE
                    } else {
                        RecordingFailure.CAPTURE_START_FAILED
                    }
                    runCatching { callback.onRecordingFailure(failure) }
                    throw (err as? IllegalStateException)
                        ?: IllegalStateException(err.message ?: "Shell recording start failed", err)
                }
            } finally {
                runCatching { outputFile?.close() }
            }
        }

        override fun stopRecording() {
            enforceTrustedCaller()
            val (shell, owner) = HelperBinderRegistry.currentCapture() ?: return
            try {
                shell.stopRecording()
            } finally {
                HelperBinderRegistry.forgetCapture(shell, owner)
            }
        }

        override fun pauseRecording() {
            enforceTrustedCaller()
            checkNotNull(HelperBinderRegistry.currentCapture()) { "Recording engine unavailable" }.first.pauseRecording()
        }

        override fun resumeRecording() {
            enforceTrustedCaller()
            checkNotNull(HelperBinderRegistry.currentCapture()) { "Recording engine unavailable" }.first.resumeRecording()
        }

        override fun registerVoipListener(listener: IHelperCallListener?) {
            enforceTrustedCaller()
            if (listener != null) {
                VoipEventHub.registerListener(listener)
            }
        }

        override fun unregisterVoipListener(listener: IHelperCallListener?) {
            enforceTrustedCaller()
            if (listener != null) {
                VoipEventHub.unregisterListener(listener)
            }
        }

        override fun registerAppCallNoticeListener(listener: IHelperCallListener?) {
            enforceTrustedCaller()
            if (listener != null) VoipEventHub.registerAppCallNoticeListener(listener)
        }

        override fun registerAppCallDetectionListener(listener: IAppCallNoticeListener?) {
            enforceTrustedCaller()
            if (listener != null) VoipEventHub.registerAppCallDetectionListener(listener)
        }

        override fun getProtocolVersion(): Int {
            enforceTrustedCaller()
            return PROTOCOL_VERSION
        }

        override fun registerStatusListener(listener: IHelperStatusListener?) {
            enforceTrustedCaller()
            if (listener != null && statusListeners.register(listener)) {
                publishDialerState()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        statusScope.launch {
            HelperBinderRegistry.snapshot.map { it.running }.distinctUntilChanged().collect {
                val count = statusListeners.beginBroadcast()
                try {
                    repeat(count) { index ->
                        runCatching { statusListeners.getBroadcastItem(index).onEngineStatusChanged() }
                    }
                } finally {
                    statusListeners.finishBroadcast()
                }
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder {
        bound = true
        return binder
    }

    override fun onUnbind(intent: Intent?): Boolean {
        bound = false
        connected.value = false
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        statusScope.cancel()
        statusListeners.kill()
        connected.value = false
        super.onDestroy()
    }

    private fun enforceTrustedCaller() {
        val callingUid = Binder.getCallingUid()
        val result = HelperTrustConfig.verifyCallerUid(applicationContext, callingUid)
        if (!result.trusted) {
            BridgeLogger.w(
                TAG,
                "Blocked untrusted AIDL caller uid=$callingUid pkg=${result.packageName}: ${result.reason}"
            )
            throw SecurityException("Untrusted AVault Bridge caller: ${result.reason}")
        }
    }

    companion object {
        // Only a trusted dialler registering its live callback confirms the link.
        private val connected = MutableStateFlow(false)
        internal val dialerConnected = connected.asStateFlow()
        private const val TAG = "HelperBridgeService"
        private const val PROTOCOL_VERSION = 4
    }
}
