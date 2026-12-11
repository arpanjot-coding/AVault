/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.ipc

import android.Manifest
import android.os.Binder
import android.os.IBinder
import io.avault.bridge.ILogCallback
import io.avault.bridge.IRecordingCallback
import io.avault.bridge.model.RecordingFailure
import io.avault.bridge.IShellService
import io.avault.core.logging.BridgeLogger
import io.avault.helper.bootstrap.HelperActivationMode
import io.avault.helper.bootstrap.ShellLaunchSecurity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ShellBinderSnapshot(
    val running: Boolean = false,
    val pid: Int = -1,
    val uid: Int = -1,
    val activationMode: HelperActivationMode = HelperActivationMode.NONE,
    val hasCaptureAudioOutput: Boolean = false,
    val hasCaptureVoiceCommOutput: Boolean = false,
)

/**
 * Thread-safe singleton registry holding the live UID 2000/0 [IShellService] binder
 * and monitoring its Binder death notification.
 */
object HelperBinderRegistry {

    private const val TAG = "HelperBinderRegistry"
    private const val CAPTURE_VOICE_COMMUNICATION_OUTPUT =
        "android.permission.CAPTURE_VOICE_COMMUNICATION_OUTPUT"

    // Lazy so JVM unit tests can exercise the registry without constructing an Android Binder.
    val processDeathToken: IBinder by lazy { Binder() }

    private val lock = Any()
    private val capture = ShellCaptureOwnership<IShellService, IRecordingCallback>()


    @Volatile
    private var shellService: IShellService? = null

    @Volatile
    private var deathRecipient: IBinder.DeathRecipient? = null

    @Volatile
    private var lastLogCallback: ILogCallback? = null

    @Volatile
    private var lastLogRedaction: Boolean = true

    private val _snapshot = MutableStateFlow(ShellBinderSnapshot())
    val snapshot: StateFlow<ShellBinderSnapshot> = _snapshot.asStateFlow()

    fun revokeLaunchesAndGetService(): IShellService? = synchronized(lock) {
        ShellLaunchSecurity.revokeAll()
        shellService
    }

    fun getActiveService(): IShellService? {
        val service = shellService ?: return null
        return if (service.asBinder().isBinderAlive) {
            service
        } else {
            clearActiveService(service)
            null
        }
    }

    fun setLogCallback(callback: ILogCallback?, redactionEnabled: Boolean) {
        lastLogCallback = callback
        lastLogRedaction = redactionEnabled
        runCatching {
            getActiveService()?.setLogCallback(callback?.asBinder(), redactionEnabled)
        }
    }

    fun registerShellService(service: IShellService, pid: Int, uid: Int, secret: String?): ShellBinderSnapshot {
        val resolvedUid = uid // The provider supplies Binder.getCallingUid(), never data from the peer.
        val hasAudioOut = runCatching {
            service.hasPermission(Manifest.permission.CAPTURE_AUDIO_OUTPUT)
        }.getOrDefault(false)
        val hasVoiceCommOut = runCatching {
            service.hasPermission(CAPTURE_VOICE_COMMUNICATION_OUTPUT)
        }.getOrDefault(false)

        val snapshotToPublish: ShellBinderSnapshot
        synchronized(lock) {
            // A competing launch must leave a live recording and its death recipient intact.
            check(getActiveService() == null) { "A Helper engine is already running" }
            val binder = service.asBinder()
            val recipient = IBinder.DeathRecipient {
                BridgeLogger.w(TAG, "ShellService process died (pid=$pid uid=$resolvedUid)")
                clearActiveService(service)
            }
            binder.linkToDeath(recipient, 0)
            val activeMode = try {
                check(binder.isBinderAlive) { "Helper engine exited during registration" }
                ShellLaunchSecurity.acceptLaunch(secret)
                    ?: throw SecurityException("Helper launch expired or was cancelled")
            } catch (failure: Throwable) {
                runCatching { binder.unlinkToDeath(recipient, 0) }
                throw failure
            }
            shellService = service
            deathRecipient = recipient

            snapshotToPublish = ShellBinderSnapshot(
                running = true,
                pid = pid,
                uid = resolvedUid,
                activationMode = activeMode,
                hasCaptureAudioOutput = hasAudioOut,
                hasCaptureVoiceCommOutput = hasVoiceCommOut,
            )
            _snapshot.value = snapshotToPublish
        }

        lastLogCallback?.let { cb ->
            runCatching { service.setLogCallback(cb.asBinder(), lastLogRedaction) }
        }
        BridgeLogger.i(
            TAG,
            "Registered ShellService uid=$resolvedUid pid=$pid mode=${snapshotToPublish.activationMode} captureOut=$hasAudioOut voiceComm=$hasVoiceCommOut"
        )
        return snapshotToPublish
    }

    // Shell death can occur independently of the Helper service. Remember the callback
    // before starting capture, so death during startup also reaches the recording owner.
    fun reserveCapture(service: IShellService, owner: IRecordingCallback) = synchronized(lock) {
        check(shellService === service && service.asBinder().isBinderAlive) { "Recording engine changed" }
        capture.reserve(service, owner) { it.asBinder().isBinderAlive }
    }

    fun forgetCapture(service: IShellService, owner: IRecordingCallback) = synchronized(lock) {
        capture.remove(service, owner)
    }

    fun currentCapture(): Pair<IShellService, IRecordingCallback>? = synchronized(lock) {
        capture.current
    }

    fun clearActiveService(expectedService: IShellService) {
        val interrupted = synchronized(lock) {
            if (shellService !== expectedService) return
            unlinkPreviousLocked()
            shellService = null
            _snapshot.value = ShellBinderSnapshot()
            capture.remove(expectedService)
        }
        runCatching { interrupted?.onRecordingFailure(RecordingFailure.ENGINE_UNAVAILABLE) }
    }

    private fun unlinkPreviousLocked() {
        val prev = shellService
        val prevRecipient = deathRecipient
        if (prev != null && prevRecipient != null) {
            runCatching { prev.asBinder().unlinkToDeath(prevRecipient, 0) }
        }
        deathRecipient = null
    }
}

/** Access is serialised by the binder registry alongside engine changes. */
internal class ShellCaptureOwnership<S : Any, C : Any> {
    var current: Pair<S, C>? = null
        private set

    fun reserve(service: S, owner: C, alive: (C) -> Boolean) {
        val previous = current
        check(previous == null || !alive(previous.second)) { "A recording session is active" }
        current = service to owner
    }

    fun remove(service: S, owner: C? = null): C? {
        val active = current ?: return null
        if (active.first !== service || (owner != null && active.second !== owner)) return null
        current = null
        return active.second
    }
}
