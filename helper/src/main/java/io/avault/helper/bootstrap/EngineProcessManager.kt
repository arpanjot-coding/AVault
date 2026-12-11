/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.bootstrap

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import com.flyfishxu.kadb.Kadb
import com.flyfishxu.kadb.cert.KadbCert
import com.flyfishxu.kadb.cert.KadbCertPolicy
import com.flyfishxu.kadb.cert.OkioFilePrivateKeyStore
import com.flyfishxu.kadb.mdns.KadbMdnsAndroid
import io.avault.core.AVaultContract
import io.avault.core.logging.BridgeLogger
import io.avault.helper.HelperApplication
import io.avault.helper.R
import io.avault.helper.ipc.HelperBinderRegistry
import io.avault.helper.ui.HelperMainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okio.Path.Companion.toOkioPath
import java.io.File
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

data class DiscoveredEndpoint(
    val host: String,
    val port: Int,
) {
    val label: String get() = "$host:$port"
}

enum class EngineFailureReason {
    LOCAL_NETWORK_PERMISSION_REQUIRED,
    INVALID_PAIRING_CODE,
    PAIRING_POPUP_NOT_FOUND,
    PAIRING_FAILED,
    WIRELESS_DEBUG_NOT_FOUND,
    ENGINE_CONNECT_TIMEOUT,
    ROOT_FAILED,
    GENERIC,
}

@StringRes
fun EngineFailureReason.toMessageRes(): Int = when (this) {
    EngineFailureReason.LOCAL_NETWORK_PERMISSION_REQUIRED -> R.string.helper_network_desc
    EngineFailureReason.INVALID_PAIRING_CODE -> R.string.helper_msg_enter_6_digits
    EngineFailureReason.PAIRING_POPUP_NOT_FOUND -> R.string.helper_err_pairing_popup_closed
    EngineFailureReason.PAIRING_FAILED -> R.string.helper_err_pairing
    EngineFailureReason.WIRELESS_DEBUG_NOT_FOUND -> R.string.helper_err_no_wifi_debug
    EngineFailureReason.ENGINE_CONNECT_TIMEOUT -> R.string.helper_err_connect_timeout
    EngineFailureReason.ROOT_FAILED,
    EngineFailureReason.GENERIC -> R.string.helper_err_generic
}

class EngineLaunchException(
    val reason: EngineFailureReason,
    message: String,
    cause: Throwable? = null,
) : IllegalStateException(message, cause)

data class EngineOperationState(
    val isBusy: Boolean = false,
    val failureReason: EngineFailureReason? = null,
)

/**
 * Coordinates UI discovery lifetime vs active pairing/connect operations so UI stage
 * changes cannot tear down mDNS while a pairing or connect flow is mid-flight.
 */
internal class MdnsLeaseController {
    private var activeOperations = 0
    private var uiRequested = false

    @Synchronized
    fun onUiStart(): Boolean {
        uiRequested = true
        return shouldBeRunning()
    }

    @Synchronized
    fun onUiStop(): Boolean {
        uiRequested = false
        return !shouldBeRunning()
    }

    @Synchronized
    fun acquireOperation(): Boolean {
        activeOperations++
        return shouldBeRunning()
    }

    @Synchronized
    fun releaseOperation(): Boolean {
        if (activeOperations > 0) activeOperations--
        return !shouldBeRunning()
    }

    @Synchronized
    fun hasActiveOperation(): Boolean = activeOperations > 0

    private fun shouldBeRunning(): Boolean = activeOperations > 0 || uiRequested
}

/**
 * Manages launching and supervising AVault Helper's privileged UID 2000/0 `app_process`
 * engine via Root (`su`), embedded Wireless Debugging (`Kadb` + `KadbMdnsAndroid`),
 * or manual USB ADB with single-use ephemeral tokens.
 */
class EngineProcessManager private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = HelperPreferences(appContext)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val launchMutex = Mutex()
    private val certMutex = Mutex()
    private val mdnsLock = Any()
    private val leaseController = MdnsLeaseController()

    @Volatile
    private var certConfigured = false

    private var mdns: KadbMdnsAndroid? = null

    private val _state = MutableStateFlow(EngineOperationState())
    val state: StateFlow<EngineOperationState> = _state.asStateFlow()

    fun startMdnsDiscovery() {
        synchronized(mdnsLock) {
            if (leaseController.onUiStart()) {
                ensureMdnsRunningLocked()
            }
        }
    }

    fun stopMdnsDiscovery() {
        synchronized(mdnsLock) {
            if (leaseController.onUiStop()) {
                teardownMdnsLocked()
            }
        }
    }

    private fun acquireOperationMdnsLease() {
        synchronized(mdnsLock) {
            if (leaseController.acquireOperation()) {
                ensureMdnsRunningLocked()
            }
        }
    }

    private fun releaseOperationMdnsLease() {
        synchronized(mdnsLock) {
            if (leaseController.releaseOperation()) {
                teardownMdnsLocked()
            }
        }
    }

    private fun ensureMdnsRunningLocked() {
        if (mdns != null || !LocalNetworkPermission.isGranted(appContext)) return
        val discovery = runCatching {
            KadbMdnsAndroid(appContext).also { it.start() }
        }.onFailure {
            BridgeLogger.w(TAG, "Failed starting KadbMdnsAndroid", it)
        }.getOrNull() ?: return

        mdns = discovery
    }

    private fun teardownMdnsLocked() {
        runCatching { mdns?.stop() }
        mdns = null
    }

    internal fun buildUsbAdbCommand(secret: String): String {
        val apkPath = appContext.applicationInfo.sourceDir
        val inner = buildAppProcessCommand(
            apkPath = apkPath,
            authority = AVaultContract.HELPER_BINDER_AUTHORITY,
            launchSecret = secret,
        )
        return "adb shell \"$inner\""
    }

    fun canPostPairingNotifications(): Boolean {
        val manager = appContext.getSystemService(NotificationManager::class.java) ?: return false
        val channel = manager.getNotificationChannel(HelperApplication.CHANNEL_PAIRING)
        return NotificationManagerCompat.from(appContext).areNotificationsEnabled() &&
            channel != null && channel.importance != NotificationManager.IMPORTANCE_NONE
    }

    fun showPairingNotification(): Boolean =
        postPairingNotification(
            title = appContext.getString(R.string.pairing_notification_title),
            body = appContext.getString(R.string.pairing_notification_body),
            includeReplyAction = true,
            autoCancel = false,
        )

    fun postPairingNotification(
        title: String,
        body: String,
        includeReplyAction: Boolean,
        autoCancel: Boolean = false,
    ): Boolean {
        if (!canPostPairingNotifications()) return false
        val nm = appContext.getSystemService(NotificationManager::class.java) ?: return false
        val contentIntent = PendingIntent.getActivity(
            appContext,
            1002,
            Intent(appContext, HelperMainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val builder = NotificationCompat.Builder(appContext, HelperApplication.CHANNEL_PAIRING)
            .setSmallIcon(R.drawable.ic_helper_stat)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(contentIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(autoCancel)

        if (includeReplyAction) {
            builder.addAction(buildPairingReplyAction())
        }

        return try {
            nm.notify(NOTIFICATION_ID_PAIRING, builder.build())
            true
        } catch (sec: SecurityException) {
            BridgeLogger.w(TAG, "Missing notification permission when posting pairing notification", sec)
            false
        }
    }

    private fun buildPairingReplyAction(): NotificationCompat.Action {
        val remoteInput = RemoteInput.Builder(PairingNotificationReceiver.KEY_PAIRING_CODE)
            .setLabel(appContext.getString(R.string.pairing_action_reply))
            .build()

        val replyIntent = Intent(appContext, PairingNotificationReceiver::class.java).apply {
            action = PairingNotificationReceiver.ACTION_SUBMIT_PAIRING_CODE
        }
        val replyPendingIntent = PendingIntent.getBroadcast(
            appContext,
            1001,
            replyIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
        return NotificationCompat.Action.Builder(
            R.drawable.ic_helper_stat,
            appContext.getString(R.string.pairing_action_reply),
            replyPendingIntent
        ).addRemoteInput(remoteInput).build()
    }

    fun dismissPairingNotification() {
        val nm = appContext.getSystemService(NotificationManager::class.java) ?: return
        nm.cancel(NOTIFICATION_ID_PAIRING)
    }

    /**
     * Launches long-running broadcast work on [EngineProcessManager]'s IO scope while guaranteeing
     * [BroadcastReceiver.PendingResult.finish] is called well below Android's 10s ANR limit.
     */
    fun launchAsyncFromBroadcast(
        pendingResult: BroadcastReceiver.PendingResult? = null,
        maxPendingWaitMs: Long = 4_000L,
        block: suspend CoroutineScope.() -> Unit,
    ): Job {
        val workJob = scope.launch {
            runCatching { block() }.onFailure { err ->
                BridgeLogger.w(TAG, "Broadcast async operation failed", err)
            }
        }
        if (pendingResult != null) {
            scope.launch {
                try {
                    withTimeoutOrNull(maxPendingWaitMs) {
                        workJob.join()
                    }
                } finally {
                    runCatching { pendingResult.finish() }
                }
            }
        }
        return workJob
    }

    suspend fun startViaRoot(onBoot: Boolean = false): Result<Unit> = launchMutex.withLock {
        if (HelperBinderRegistry.getActiveService() != null) return Result.success(Unit)
        withContext(Dispatchers.IO) {
            if (onBoot && !prefs.autoStartOnBoot) return@withContext Result.failure(IllegalStateException("Restart disabled"))
            setBusy()
            var process: Process? = null
            var readerThread: Thread? = null
            val secret = ShellLaunchSecurity.issueInternalSecret(HelperActivationMode.ROOT)
            try {
                val apkPath = appContext.applicationInfo.sourceDir
                val shellCmd = buildAppProcessCommand(
                    apkPath = apkPath,
                    authority = AVaultContract.HELPER_BINDER_AUTHORITY,
                    launchSecret = secret,
                )
                process = ProcessBuilder("su", "-c", shellCmd)
                    .redirectErrorStream(true)
                    .start()

                val startedProc = process
                readerThread = thread(name = "Helper-SuReader", isDaemon = true) {
                    runCatching {
                        startedProc.inputStream.bufferedReader().use { reader ->
                            val buf = CharArray(256)
                            while (reader.read(buf) >= 0) {
                                // Discard shell output because it may include the launch command.
                            }
                        }
                    }
                }

                val attached = awaitShellBinderAttached(timeoutMs = 8_000L)
                if (!attached) {
                    runCatching { startedProc.waitFor(500L, TimeUnit.MILLISECONDS) }
                    runCatching { startedProc.destroyForcibly() }
                    throw EngineLaunchException(
                        reason = EngineFailureReason.ROOT_FAILED,
                        message = "Root su did not publish engine binder.",
                    )
                }

                runCatching { startedProc.waitFor(500L, TimeUnit.MILLISECONDS) }
                setIdle()
                Result.success(Unit)
            } catch (err: Throwable) {
                if (err is CancellationException) {
                    setIdle()
                    throw err
                }
                val launchErr = (err as? EngineLaunchException) ?: EngineLaunchException(
                    reason = EngineFailureReason.ROOT_FAILED,
                    message = err.message ?: "Root launch failed",
                    cause = err,
                )
                BridgeLogger.w(TAG, "Root launch failed", launchErr)
                setError(launchErr.reason)
                Result.failure(launchErr)
            } finally {
                ShellLaunchSecurity.revoke(secret)
                runCatching { process?.inputStream?.close() }
                runCatching { process?.errorStream?.close() }
                runCatching { process?.outputStream?.close() }
                runCatching { readerThread?.join(300L) }
                if (HelperBinderRegistry.getActiveService() == null) {
                    runCatching { process?.destroy() }
                }
            }
        }
    }

    suspend fun pairAndStartViaWirelessAdb(
        pairingCode: String,
        onStarted: () -> Unit = {},
        onFinished: (Result<Unit>) -> Unit = {},
    ): Result<Unit>? {
        // A second submission can carry a code that expired during the first operation.
        if (!launchMutex.tryLock()) return null
        return try {
            if (HelperBinderRegistry.getActiveService() != null) return null
            withContext(Dispatchers.IO) {
                pairAndStart(pairingCode, onStarted).also(onFinished)
            }
        } finally {
            launchMutex.unlock()
        }
    }

    private suspend fun pairAndStart(pairingCode: String, onStarted: () -> Unit): Result<Unit> {
        setBusy()
        acquireOperationMdnsLease()
        return try {
            val cleanCode = pairingCode.trim()
            if (cleanCode.length != 6 || !cleanCode.all { it in '0'..'9' }) {
                throw EngineLaunchException(
                    reason = EngineFailureReason.INVALID_PAIRING_CODE,
                    message = "Invalid 6-digit pairing code",
                )
            }

            onStarted()
            requireLocalNetworkPermission()
            ensureKadbCertReady()
            val endpoint = awaitLocalEndpoint(pairing = true, timeoutMs = 4_000L)
                ?: throw EngineLaunchException(
                    reason = EngineFailureReason.PAIRING_POPUP_NOT_FOUND,
                    message = "No pairing endpoint on this phone",
                )

            BridgeLogger.i(TAG, "Pairing with Wireless Debugging at ${endpoint.host}:${endpoint.port}")
            try {
                Kadb.pair(endpoint.host, endpoint.port, cleanCode)
            } catch (pairErr: Exception) {
                if (pairErr is CancellationException) throw pairErr
                throw EngineLaunchException(
                    reason = EngineFailureReason.PAIRING_FAILED,
                    message = pairErr.message ?: "Kadb.pair failed",
                    cause = pairErr,
                )
            }
            prefs.adbWirelessPairedOnce = true

            // After pairing succeeds, connect over the TLS ADB connect port (mDNS discovered).
            launchViaWirelessConnectInternal()
            dismissPairingNotification()
            setIdle()
            Result.success(Unit)
        } catch (cancelled: CancellationException) {
            setIdle()
            throw cancelled
        } catch (err: Exception) {
            val launchErr = toLaunchException(err, defaultReason = EngineFailureReason.PAIRING_FAILED)
            BridgeLogger.w(TAG, "Wireless pairing failed (${launchErr.reason})", launchErr)
            setError(launchErr.reason)
            Result.failure(launchErr)
        } finally {
            releaseOperationMdnsLease()
        }
    }

    suspend fun startViaWirelessAdb(onBoot: Boolean = false): Result<Unit> = launchMutex.withLock {
        if (HelperBinderRegistry.getActiveService() != null) return Result.success(Unit)
        withContext(Dispatchers.IO) {
            setBusy()
            acquireOperationMdnsLease()
            try {
                requireLocalNetworkPermission()
                if (onBoot) {
                    if (!prefs.autoStartOnBoot) {
                        setIdle()
                        return@withContext Result.failure(IllegalStateException("Restart disabled"))
                    }
                    enableWirelessForBoot()
                }
                ensureKadbCertReady()
                launchViaWirelessConnectInternal(onBoot)
                setIdle()
                Result.success(Unit)
            } catch (cancelled: CancellationException) {
                setIdle()
                throw cancelled
            } catch (err: Throwable) {
                val launchErr = toLaunchException(err, defaultReason = EngineFailureReason.WIRELESS_DEBUG_NOT_FOUND)
                BridgeLogger.w(TAG, "Wireless ADB connect failed (${launchErr.reason})", launchErr)
                setError(launchErr.reason)
                Result.failure(launchErr)
            } finally {
                releaseOperationMdnsLease()
            }
        }
    }

    private fun requireLocalNetworkPermission() {
        if (!LocalNetworkPermission.isGranted(appContext)) {
            throw EngineLaunchException(
                reason = EngineFailureReason.LOCAL_NETWORK_PERMISSION_REQUIRED,
                message = "Wireless debugging requires Android local network permission",
            )
        }
    }

    private suspend fun launchViaWirelessConnectInternal(onBoot: Boolean = false) {
        // Pairing and connect may be advertised on different interfaces. Never take the
        // host from one advertisement and the port from another.
        val (host, connectPort) = awaitLocalEndpoint(pairing = false, timeoutMs = 5_000L)
            ?: throw EngineLaunchException(
                reason = EngineFailureReason.WIRELESS_DEBUG_NOT_FOUND,
                message = "No wireless debugging endpoint on this phone",
            )

        if (onBoot && !prefs.autoStartOnBoot) throw CancellationException("Restart disabled")
        if (HelperBinderRegistry.getActiveService() != null) return
        val apkPath = appContext.applicationInfo.sourceDir
        val secret = ShellLaunchSecurity.issueInternalSecret(HelperActivationMode.WIRELESS_ADB)
        try {
            launchWirelessShell(host, connectPort, apkPath, secret, onBoot)
        } finally {
            ShellLaunchSecurity.revoke(secret)
        }
    }

    private suspend fun launchWirelessShell(
        host: String, connectPort: Int, apkPath: String, secret: String, onBoot: Boolean,
    ) {
        val cmd = buildAppProcessCommand(
            apkPath = apkPath,
            authority = AVaultContract.HELPER_BINDER_AUTHORITY,
            launchSecret = secret,
        )

        BridgeLogger.i(TAG, "Launching ShellServiceMain via Kadb on $host:$connectPort")
        try {
            Kadb.create(host, connectPort, connectTimeout = 5_000, socketTimeout = 8_000).use { kadb ->
                if (onBoot && !prefs.autoStartOnBoot) throw CancellationException("Restart disabled")
                val response = kadb.shell(cmd)
                if (response.exitCode != 0) {
                    throw IllegalStateException("Wireless shell launch failed (exit=${response.exitCode})")
                }
            }
        } catch (err: Throwable) {
            if (err is CancellationException) throw err
            val reason = if (err is SocketTimeoutException) {
                EngineFailureReason.ENGINE_CONNECT_TIMEOUT
            } else {
                EngineFailureReason.WIRELESS_DEBUG_NOT_FOUND
            }
            throw EngineLaunchException(reason = reason, message = err.message ?: "Kadb connect failed", cause = err)
        }

        val attached = awaitShellBinderAttached(timeoutMs = 8_000L)
        if (!attached) {
            throw EngineLaunchException(
                reason = EngineFailureReason.ENGINE_CONNECT_TIMEOUT,
                message = "Connected to $host:$connectPort, but ShellServiceMain did not attach binder.",
            )
        }

        if (prefs.autoStartOnBoot) {
            grantWriteSecureSettingsToSelf()
        }
    }

    suspend fun ensureEngineReady(timeoutMs: Long = 5_000L): Boolean {
        if (HelperBinderRegistry.getActiveService() != null) return true
        return when (prefs.lastActivationMode) {
            HelperActivationMode.ROOT -> startViaRoot().isSuccess
            HelperActivationMode.WIRELESS_ADB -> {
                val res = startViaWirelessAdb()
                res.isSuccess || awaitShellBinderAttached(timeoutMs)
            }
            else -> awaitShellBinderAttached(timeoutMs.coerceAtMost(1_500L))
        }
    }

    suspend fun tryAutoStartOnBootIfPermitted(): Boolean {
        if (HelperBinderRegistry.getActiveService() != null) return true
        if (!prefs.autoStartOnBoot) return false
        val mode = prefs.lastActivationMode
        if (mode == HelperActivationMode.ROOT) {
            return startViaRoot(onBoot = true).isSuccess
        }
        if (mode != HelperActivationMode.WIRELESS_ADB && !prefs.adbWirelessPairedOnce) {
            return false
        }

        // Recheck opt-in after waiting, since the user may have switched it off during startup.
        if (!awaitWifiConnected(timeoutMs = 15_000L) || !prefs.autoStartOnBoot ||
            !LocalNetworkPermission.isGranted(appContext)
        ) return false
        return startViaWirelessAdb(onBoot = true).isSuccess
    }

    private fun enableWirelessForBoot() {
        val hasWriteSecure = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.WRITE_SECURE_SETTINGS
        ) == PackageManager.PERMISSION_GRANTED
        if (hasWriteSecure && prefs.autoStartOnBoot) {
            runCatching {
                Settings.Global.putInt(appContext.contentResolver, "adb_wifi_enabled", 1)
            }.onFailure {
                BridgeLogger.w(TAG, "Could not flip adb_wifi_enabled on boot", it)
            }
        }
    }

    suspend fun stopEngine() = launchMutex.withLock {
        val activeService = HelperBinderRegistry.revokeLaunchesAndGetService()
        if (activeService != null) {
            runCatching { activeService.destroy() }
            HelperBinderRegistry.clearActiveService(activeService)
        }
        setIdle()
    }

    fun grantWriteSecureSettingsToSelf(): Boolean {
        if (!prefs.autoStartOnBoot) return false
        val service = HelperBinderRegistry.getActiveService() ?: return false
        return runCatching {
            val userId = android.os.Process.myUid() / 100_000
            service.grantPermission(
                appContext.packageName,
                Manifest.permission.WRITE_SECURE_SETTINGS,
                userId
            )
        }.getOrDefault(false)
    }

    fun isRootBinaryPresent(): Boolean {
        return listOf("/system/bin/su", "/system/xbin/su", "/sbin/su", "/su/bin/su")
            .any { File(it).exists() }
    }

    private suspend fun awaitWifiConnected(timeoutMs: Long): Boolean {
        if (isWifiTransportConnected(appContext)) return true
        val connected = withTimeoutOrNull(timeoutMs) {
            while (!isWifiTransportConnected(appContext)) {
                delay(1_000L)
            }
            true
        }
        return connected == true
    }

    private suspend fun ensureKadbCertReady() {
        if (certConfigured) return
        certMutex.withLock {
            if (certConfigured) return@withLock
            val keyFile = File(appContext.filesDir, "avault_helper_adb_key.pem")
            KadbCert.configure(
                OkioFilePrivateKeyStore(keyFile.toOkioPath()),
                KadbCertPolicy(),
            )
            KadbCert.ensureReady()
            certConfigured = true
        }
    }

    // Only use the active discovery stream, never a cached address from the previous network.
    private suspend fun awaitLocalEndpoint(pairing: Boolean, timeoutMs: Long): DiscoveredEndpoint? {
        val discovery = synchronized(mdnsLock) { mdns } ?: return null
        return withTimeoutOrNull(timeoutMs) {
            discovery.state.mapNotNull { state ->
                val endpoints = if (pairing) {
                    state.pairDevices.map { DiscoveredEndpoint(it.host, it.port) }
                } else {
                    state.connectDevices.map { DiscoveredEndpoint(it.host, it.port) }
                }
                selectLocalEndpoint(endpoints)
            }.first()
        }?.let { endpoint ->
            // Recheck against the current interfaces after suspension, before any credentials leave.
            if (synchronized(mdnsLock) { mdns === discovery }) selectLocalEndpoint(listOf(endpoint)) else null
        }
    }

    private suspend fun awaitShellBinderAttached(timeoutMs: Long): Boolean {
        if (HelperBinderRegistry.getActiveService() != null) return true
        val attached = withTimeoutOrNull(timeoutMs) {
            HelperBinderRegistry.snapshot.first {
                it.running && HelperBinderRegistry.getActiveService() != null
            }
        }
        return attached != null
    }

    private fun toLaunchException(
        err: Throwable,
        defaultReason: EngineFailureReason,
    ): EngineLaunchException {
        if (err is EngineLaunchException) return err
        val reason = if (err is SocketTimeoutException) {
            EngineFailureReason.ENGINE_CONNECT_TIMEOUT
        } else {
            defaultReason
        }
        return EngineLaunchException(
            reason = reason,
            message = err.message ?: defaultReason.name,
            cause = err,
        )
    }

    fun clearFailure() {
        _state.update { state ->
            if (state.isBusy) state else state.copy(failureReason = null)
        }
    }

    private fun setBusy() {
        _state.update { it.copy(isBusy = true, failureReason = null) }
    }

    private fun setIdle() {
        _state.update { it.copy(isBusy = false, failureReason = null) }
    }

    private fun setError(reason: EngineFailureReason) {
        _state.update { it.copy(isBusy = false, failureReason = reason) }
    }

    companion object {
        private const val TAG = "EngineProcessManager"
        const val NOTIFICATION_ID_PAIRING = 2201

        @Volatile
        private var instance: EngineProcessManager? = null

        fun getInstance(context: Context): EngineProcessManager {
            return instance ?: synchronized(this) {
                instance ?: EngineProcessManager(context.applicationContext).also { instance = it }
            }
        }

        internal fun isWifiTransportConnected(context: Context): Boolean {
            val cm = context.getSystemService(ConnectivityManager::class.java) ?: return false
            val active = cm.activeNetwork
            if (active != null && hasActiveWifiTransport(cm.getNetworkCapabilities(active))) {
                return true
            }
            @Suppress("DEPRECATION")
            return cm.allNetworks.any { network ->
                hasActiveWifiTransport(cm.getNetworkCapabilities(network))
            }
        }

        private fun hasActiveWifiTransport(caps: NetworkCapabilities?): Boolean {
            if (caps == null) return false
            return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_SUSPENDED)
        }

        internal fun buildAppProcessCommand(
            apkPath: String,
            authority: String,
            launchSecret: String,
        ): String {
            return "setsid sh -c 'CLASSPATH=$apkPath /system/bin/app_process /system/bin io.avault.helper.shell.ShellServiceMain --authority=$authority --secret=$launchSecret </dev/null >/dev/null 2>&1 &'"
        }
    }
}
