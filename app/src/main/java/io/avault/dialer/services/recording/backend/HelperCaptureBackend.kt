/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.services.recording.backend

import android.content.ComponentName
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection
import android.os.IBinder
import android.os.ParcelFileDescriptor
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import io.avault.bridge.IHelperBridge
import io.avault.bridge.IHelperCallListener
import io.avault.bridge.IAppCallNoticeListener
import io.avault.bridge.IHelperStatusListener
import io.avault.bridge.ILogCallback
import io.avault.bridge.IRecordingCallback
import io.avault.bridge.model.HelperStatus
import io.avault.bridge.model.RecordingFailure
import io.avault.bridge.model.RecordingPlan
import io.avault.bridge.model.VoipCallEvent
import io.avault.core.AVaultContract
import io.avault.dialer.R
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.services.callDetection.VoipCallMonitor
import io.avault.dialer.utils.AppLogger
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asExecutor
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.coroutineContext
import java.util.concurrent.atomic.AtomicBoolean

enum class HelperAvailability {
    UNKNOWN,
    NOT_INSTALLED,
    UNTRUSTED_SIGNATURE,
    INSTALLED_IDLE,
    CONNECTING,
    ENGINE_READY,
}

data class HelperBridgeUiState(
    val availability: HelperAvailability = HelperAvailability.UNKNOWN,
    val status: HelperStatus? = null,
    @param:StringRes val diagnosticResId: Int? = null,
    val diagnosticMessage: String = "",
) {
    val installed: Boolean
        get() = availability != HelperAvailability.UNKNOWN && availability != HelperAvailability.NOT_INSTALLED
}

/**
 * Cert-pinned AIDL client connecting AVault Dialer (:app) to standalone AVault Helper (:helper).
 * Zero hidden APIs or third-party privilege SDKs are embedded in this module.
 */
class HelperCaptureBackend private constructor(context: Context) : CaptureBackend {

    override val backendId: String = "avault_helper"

    private val appContext = context.applicationContext
    private val prefs = AppPreferences.getInstance(appContext)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val bindMutex = Mutex()
    private val subscriptionMutex = Mutex()
    private val statusMutex = Mutex()
    private val pendingLock = Any()
    private val connectionExecutor = Dispatchers.IO.limitedParallelism(1).asExecutor()
    private val statusChanges = Channel<Unit>(Channel.CONFLATED)
    private val connectionNotification = HelperConnectionNotification(appContext)
    private val canNotify = MutableStateFlow<Boolean?>(null)

    @Volatile
    private var bridge: IHelperBridge? = null

    // Connection identity and capture ownership change only under pendingLock.
    private var connection: HelperConnection? = null
    private var capture: BridgeCapture? = null

    private val _state = MutableStateFlow(HelperBridgeUiState())
    val state: StateFlow<HelperBridgeUiState> = _state.asStateFlow()

    private val statusListener = object : IHelperStatusListener.Stub() {
        override fun onEngineStatusChanged() {
            statusChanges.trySend(Unit)
        }
    }

    init {
        scope.launch {
            val helperPackageChanges = object : BroadcastReceiver() {
                override fun onReceive(context: Context, intent: Intent) {
                    if (intent.data?.schemeSpecificPart == AVaultContract.HELPER_PACKAGE) statusChanges.trySend(Unit)
                }
            }
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_PACKAGE_ADDED)
                addAction(Intent.ACTION_PACKAGE_REMOVED)
                addAction(Intent.ACTION_PACKAGE_REPLACED)
                addDataScheme("package")
                addDataSchemeSpecificPart(AVaultContract.HELPER_PACKAGE, android.os.PatternMatcher.PATTERN_LITERAL)
            }
            ContextCompat.registerReceiver(appContext, helperPackageChanges, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
            for (event in statusChanges) refreshStatus()
        }
        scope.launch {
            combine(state, prefs.preferHelperBridgeFlow, canNotify) { state, preferred, allowed ->
                when {
                    !preferred || allowed == false -> false
                    allowed == true -> showHelperConnectionWarning(state.availability, true, prefs.hasConnectedHelper())
                    else -> null
                }
            }.distinctUntilChanged().collectLatest { warning ->
                if (warning == false) {
                    connectionNotification.setVisible(false)
                } else if (warning == true) {
                    // A brief reconnect should leave the notification shade steady.
                    delay(500)
                    connectionNotification.setVisible(true)
                }
            }
        }
    }

    private fun voipListenerFor(proxy: IHelperBridge, isNotice: Boolean = false) = object : IHelperCallListener.Stub() {
        override fun onVoipCallStateChanged(event: VoipCallEvent?) {
            if (event == null) return
            synchronized(pendingLock) {
                if (bridge === proxy) {
                    if (isNotice) VoipCallMonitor.onAppCallNotice(appContext, event)
                    else VoipCallMonitor.onVerifiedVoipEvent(appContext, event)
                }
            }
        }
    }

    private fun noticeListenerFor(proxy: IHelperBridge) = object : IAppCallNoticeListener.Stub() {
        override fun onAppCallNotice(event: VoipCallEvent?, automatic: Boolean) {
            if (event == null) return
            synchronized(pendingLock) {
                if (bridge === proxy) VoipCallMonitor.onAppCallNotice(appContext, event, automatic)
            }
        }
    }

    private val logCallback = object : ILogCallback.Stub() {
        override fun onLogEvent(
            level: String?,
            tag: String?,
            message: String?,
            throwableStackTrace: String?,
        ) {
            AppLogger.receiveRemoteLog(
                level = level ?: "I",
                tag = tag ?: "Helper",
                message = message.orEmpty(),
                throwableStackTrace = throwableStackTrace
            )
        }
    }

    private inner class HelperConnection : ServiceConnection {
        val ready = CompletableDeferred<IHelperBridge?>()

        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            if (synchronized(pendingLock) { connection !== this }) return
            val trust = HelperTrustConfig.verifyHelperPackage(appContext)
            if (!trust.trusted || service == null || !service.isBinderAlive) {
                detach(this, untrusted = !trust.trusted)
                return
            }

            val proxy = IHelperBridge.Stub.asInterface(service)
            synchronized(pendingLock) {
                if (connection !== this || ready.isCompleted) return
                bridge = proxy
                ready.complete(proxy)
            }
            scope.launch { subscribeIfCurrent(proxy) }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            // Retire this exact binding. A later disconnect or binding-death callback for
            // the same ServiceConnection must never clear a new proxy or session.
            if (detach(this)) statusChanges.trySend(Unit)
        }

        override fun onBindingDied(name: ComponentName?) {
            if (detach(this)) statusChanges.trySend(Unit)
        }

        override fun onNullBinding(name: ComponentName?) {
            detach(this)
        }
    }

    private fun detach(
        retired: HelperConnection,
        untrusted: Boolean = false,
        pendingOnly: Boolean = false,
    ): Boolean {
        val affected = synchronized(pendingLock) {
            if (connection !== retired || (pendingOnly && retired.ready.isCompleted)) return false
            val old = bridge
            connection = null
            bridge = null
            if (old != null) VoipCallMonitor.onHelperDisconnected(appContext)
            _state.value = if (untrusted) {
                HelperBridgeUiState(
                    availability = HelperAvailability.UNTRUSTED_SIGNATURE,
                    diagnosticResId = R.string.helper_status_untrusted_detail,
                    diagnosticMessage = localizedString(R.string.helper_status_untrusted_detail),
                )
            } else idleState()
            retired.ready.complete(null)
            capture?.takeIf { it.proxy === old }
        }
        runCatching { appContext.unbindService(retired) }
        affected?.fail(RecordingFailure.ENGINE_UNAVAILABLE)
        return true
    }

    // A protocol 4 registration replaces the previous listener. Slow IPC from an old
    // connection must never replace the new connection's subscription.
    private suspend fun subscribeIfCurrent(proxy: IHelperBridge) = subscriptionMutex.withLock {
        if (bridge !== proxy) return@withLock
        runCatching { proxy.registerStatusListener(statusListener) }
        updateLogCallback(proxy)
        if (bridge !== proxy) return@withLock
        runCatching { proxy.registerVoipListener(voipListenerFor(proxy)) }
            .onFailure { AppLogger.w("Could not subscribe to Helper app-call events", it) }
        runCatching {
            val version = proxy.protocolVersion
            if (bridge === proxy) {
                when (version) {
                    3 -> proxy.registerAppCallNoticeListener(voipListenerFor(proxy, isNotice = true))
                    in 4..Int.MAX_VALUE -> proxy.registerAppCallDetectionListener(noticeListenerFor(proxy))
                    else -> Unit
                }
            }
        }.onFailure { AppLogger.w("Could not subscribe to Helper ongoing call notifications", it) }
        statusChanges.trySend(Unit)
        Unit
    }

    private fun idleState() = HelperBridgeUiState(
        availability = HelperAvailability.INSTALLED_IDLE,
        diagnosticResId = R.string.helper_status_installed_not_active_detail,
        diagnosticMessage = localizedString(R.string.helper_status_installed_not_active_detail),
    )

    override fun isReady(): Boolean {
        val status = _state.value.status
        return bridge?.asBinder()?.isBinderAlive == true && status?.engineRunning == true
    }

    suspend fun refreshStatus(): HelperBridgeUiState = withContext(Dispatchers.IO) {
        canNotify.value = connectionNotification.canShow()
        statusMutex.withLock { readStatus() }
    }

    private suspend fun readStatus(): HelperBridgeUiState {
        val trust = HelperTrustConfig.verifyHelperPackage(appContext)
        if (!trust.trusted) {
            synchronized(pendingLock) { connection }?.let { detach(it, untrusted = true) }
            val isMissing = trust.reason.contains("NameNotFound", ignoreCase = true) ||
                !isHelperPackageInstalled()
            val updated = if (isMissing) {
                HelperBridgeUiState(
                    availability = HelperAvailability.NOT_INSTALLED,
                    diagnosticResId = R.string.helper_status_not_installed_detail,
                    diagnosticMessage = localizedString(R.string.helper_status_not_installed_detail),
                )
            } else {
                HelperBridgeUiState(
                    availability = HelperAvailability.UNTRUSTED_SIGNATURE,
                    diagnosticResId = R.string.helper_status_untrusted_detail,
                    diagnosticMessage = localizedString(R.string.helper_status_untrusted_detail),
                )
            }
            _state.value = updated
            return updated
        }

        val proxy = getOrBindBridge(timeoutMs = 2_500L)
        if (proxy == null) {
            val idle = idleState()
            _state.value = idle
            return idle
        }

        val remoteStatus = runCatching { proxy.status }.getOrNull()
        val next = if (remoteStatus?.engineRunning == true) {
            HelperBridgeUiState(
                availability = HelperAvailability.ENGINE_READY,
                status = remoteStatus,
                diagnosticResId = R.string.helper_status_active_detail,
                diagnosticMessage = localizedString(R.string.helper_status_active_detail),
            )
        } else {
            idleState().copy(status = remoteStatus)
        }
        return synchronized(pendingLock) {
            if (bridge === proxy && proxy.asBinder().isBinderAlive) {
                if (remoteStatus?.engineRunning == true && !prefs.hasConnectedHelper()) prefs.markHelperConnected()
                _state.value = next
            }
            _state.value
        }
    }

    suspend fun preWarmEngine(timeoutMs: Long = 5_000L): Boolean = withContext(Dispatchers.IO) {
        val trust = HelperTrustConfig.verifyHelperPackage(appContext)
        if (!trust.trusted) return@withContext false

        val proxy = getOrBindBridge(timeoutMs = 3_000L) ?: return@withContext false
        val ready = runCatching { proxy.ensureEngineReady(timeoutMs.toInt()) }.getOrDefault(false)
        refreshStatus()
        ready
    }

    override suspend fun startSession(
        outputPfd: ParcelFileDescriptor,
        plan: RecordingPlan,
        onFailure: (RecordingFailure) -> Unit,
    ): CaptureSession {
        // Cancellation can discard a successful withContext result during dispatcher handoff.
        var acquired: BridgeCapture? = null
        try {
            return withContext(Dispatchers.IO) {
                val trust = HelperTrustConfig.verifyHelperPackage(appContext)
                if (!trust.trusted) {
                    onFailure(RecordingFailure.CALLER_UNTRUSTED)
                    throw SecurityException("AVault Helper certificate pinning failed")
                }
                val proxy = getOrBindBridge(timeoutMs = 4_000L)
                if (proxy == null || !runCatching { proxy.ensureEngineReady(5_000) }.getOrDefault(false)) {
                    onFailure(RecordingFailure.ENGINE_UNAVAILABLE)
                    throw IllegalStateException("AVault Helper capture engine is unavailable")
                }

                updateLogCallback(proxy)
                coroutineContext.ensureActive()
                val owner = BridgeCapture(proxy, onFailure)
                synchronized(pendingLock) {
                    check(bridge === proxy && proxy.asBinder().isBinderAlive) { "Helper reconnected during startup" }
                    check(capture == null) { "Previous Helper recording is still active or finalizing" }
                    capture = owner
                }
                try {
                    proxy.startRecording(outputPfd, plan, owner.callback)
                    acquired = owner
                    owner
                } catch (error: Throwable) {
                    owner.fail(RecordingFailure.ENGINE_UNAVAILABLE)
                    owner.detach()
                    throw error
                }
            }
        } catch (error: Throwable) {
            acquired?.release()
            throw error
        } finally {
            runCatching { outputPfd.close() }
        }
    }

    private inner class BridgeCapture(
        val proxy: IHelperBridge,
        onFailure: (RecordingFailure) -> Unit,
    ) : CaptureSession {
        private val lifecycle = CaptureControl(onFailure)
        val callback = object : IRecordingCallback.Stub() {
            override fun onRecordingFailure(error: RecordingFailure?) {
                if (error != null) fail(error)
            }
        }

        fun fail(error: RecordingFailure) = lifecycle.fail(error)
        fun detach() = synchronized(pendingLock) {
            if (capture === this) capture = null
        }

        override fun pause() = lifecycle.control { proxy.pauseRecording() }
        override fun resume() = lifecycle.control { proxy.resumeRecording() }

        override fun release() = lifecycle.release {
            try {
                proxy.stopRecording()
            } finally {
                // Keep admission closed until the remote stop has completed.
                detach()
            }
        }
    }

    private suspend fun getOrBindBridge(timeoutMs: Long): IHelperBridge? {
        bridge?.takeIf { it.asBinder().isBinderAlive }?.let { return it }
        val attempt = bindMutex.withLock {
            val existing = synchronized(pendingLock) { connection }
            if (existing != null) {
                if (!existing.ready.isCompleted || bridge?.asBinder()?.isBinderAlive == true) return@withLock existing
                detach(existing)
            }
            if (!HelperTrustConfig.verifyHelperPackage(appContext).trusted) return null

            val next = HelperConnection()
            synchronized(pendingLock) {
                connection = next
                _state.value = _state.value.copy(availability = HelperAvailability.CONNECTING, status = null)
            }
            val intent = Intent(AVaultContract.ACTION_BIND_HELPER_BRIDGE).apply {
                setPackage(AVaultContract.HELPER_PACKAGE)
            }
            val bound = runCatching {
                appContext.bindService(intent, Context.BIND_AUTO_CREATE, connectionExecutor, next)
            }.getOrDefault(false)

            if (!bound) {
                detach(next)
            } else {
                // The binding owns its deadline. A short-lived status request must never
                // cancel a longer recording request waiting for the same connection.
                scope.launch {
                    if (withTimeoutOrNull(5_000L) { next.ready.await() } == null) {
                        detach(next, pendingOnly = true)
                    }
                }
            }
            next
        }
        val proxy = withTimeoutOrNull(timeoutMs) { attempt.ready.await() } ?: return null
        return proxy.takeIf { it === bridge && it.asBinder().isBinderAlive }
    }

    private fun updateLogCallback(proxy: IHelperBridge) {
        runCatching { proxy.setLogCallback(logCallback, !prefs.isLoggingEnabled()) }
    }

    fun isHelperPackageInstalled(): Boolean {
        return runCatching {
            appContext.packageManager.getPackageInfo(AVaultContract.HELPER_PACKAGE, 0)
            true
        }.getOrDefault(false)
    }

    private fun localizedString(@StringRes resId: Int): String =
        ContextCompat.getContextForLanguage(appContext).getString(resId)

    companion object {
        @Volatile
        private var instance: HelperCaptureBackend? = null

        fun getInstance(context: Context): HelperCaptureBackend {
            return instance ?: synchronized(this) {
                instance ?: HelperCaptureBackend(context.applicationContext).also { instance = it }
            }
        }
    }
}

/** The first failure wins. Close serialises with controls, never with an incoming Binder callback. */
internal class CaptureControl(private val onFailure: (RecordingFailure) -> Unit) {
    private val terminal = AtomicBoolean(false)
    private var released = false

    fun fail(error: RecordingFailure) {
        if (terminal.compareAndSet(false, true)) onFailure(error)
    }

    @Synchronized
    fun control(command: () -> Unit) {
        check(!terminal.get()) { "Helper recording already ended" }
        command()
    }

    @Synchronized
    fun release(stop: () -> Unit) {
        if (released) return
        released = true
        terminal.set(true)
        stop()
    }
}
