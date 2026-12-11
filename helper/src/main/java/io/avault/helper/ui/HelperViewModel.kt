/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.ui

import android.app.Activity
import android.app.Application
import android.app.NotificationManager
import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PersistableBundle
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.avault.helper.HelperApplication
import io.avault.helper.R
import io.avault.helper.bootstrap.DialerAvailability
import io.avault.helper.bootstrap.EngineOperationState
import io.avault.helper.bootstrap.EngineProcessManager
import io.avault.helper.bootstrap.HelperPreferences
import io.avault.helper.bootstrap.HelperTrustConfig
import io.avault.helper.bootstrap.LocalNetworkPermission
import io.avault.helper.ipc.HelperBinderRegistry
import io.avault.helper.ipc.ShellBinderSnapshot
import io.avault.helper.voip.AppCallNotificationService
import io.avault.helper.voip.VoipEventHub
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class HelperUiState(
    val binder: ShellBinderSnapshot = ShellBinderSnapshot(),
    val operation: EngineOperationState = EngineOperationState(),
    val setupChecks: DeviceSetupChecks = DeviceSetupChecks(),
    val setupChecksLoaded: Boolean = false,
    val autoStartOnBoot: Boolean = false,
    val voipDetectionEnabled: Boolean = HelperPreferences.DEFAULT_VOIP_DETECTION_ENABLED,
    val automaticAppCalls: Boolean = false,
    val dialerAvailability: DialerAvailability = DialerAvailability.Checking,
    val snackbarMessage: String? = null,
) {
    val isReady: Boolean get() = binder.running
    val stage: HelperSetupStage get() = HelperSetupStageResolver.resolve(setupChecks, isReady)
}

class HelperViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val prefs = HelperPreferences(appContext)
    private val engineManager = EngineProcessManager.getInstance(appContext)

    private data class LocalSettings(val autoStart: Boolean, val voip: Boolean, val automaticAppCalls: Boolean)
    private fun readSettings() = LocalSettings(prefs.autoStartOnBoot, prefs.voipDetectionEnabled, prefs.automaticAppCalls)
    private val settingsFlow = MutableStateFlow(readSettings())
    private val deviceChecksFlow = MutableStateFlow<DeviceSetupChecks?>(null)
    private val dialerAvailabilityFlow = MutableStateFlow<DialerAvailability>(DialerAvailability.Checking)
    private val feedbackFlow = MutableStateFlow<String?>(null)
    private var setupChecksJob: Job? = null
    private var dialerCheckJob: Job? = null
    private var stopEngineJob: Job? = null
    private var automaticCallsJob: Job? = null

    private data class LocalSnapshot(
        val autoStart: Boolean,
        val voip: Boolean,
        val automaticAppCalls: Boolean,
        val checks: DeviceSetupChecks?,
        val dialerAvailability: DialerAvailability,
        val feedback: String?,
    )

    private val localFlow = combine(
        settingsFlow,
        deviceChecksFlow,
        dialerAvailabilityFlow,
        feedbackFlow,
    ) { settings, checks, dialerAvailability, feedback ->
        LocalSnapshot(
            autoStart = settings.autoStart,
            voip = settings.voip,
            automaticAppCalls = settings.automaticAppCalls,
            checks = checks,
            dialerAvailability = dialerAvailability,
            feedback = feedback,
        )
    }

    val uiState: StateFlow<HelperUiState> = combine(
        HelperBinderRegistry.snapshot,
        engineManager.state,
        localFlow,
    ) { binder, operation, local ->
        val checks = local.checks ?: DeviceSetupChecks()
        val updatedChecks = checks.copy(
            pairedOnce = checks.pairedOnce || binder.running || prefs.adbWirelessPairedOnce,
        )
        HelperUiState(
            binder = binder,
            operation = operation,
            setupChecks = updatedChecks,
            setupChecksLoaded = local.checks != null,
            autoStartOnBoot = local.autoStart,
            voipDetectionEnabled = local.voip,
            automaticAppCalls = local.automaticAppCalls,
            dialerAvailability = local.dialerAvailability,
            snackbarMessage = local.feedback,
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HelperUiState(
                autoStartOnBoot = prefs.autoStartOnBoot,
                voipDetectionEnabled = prefs.voipDetectionEnabled,
                automaticAppCalls = prefs.automaticAppCalls,
            ),
        )

    init {
        refreshSetupChecks()
        refreshTrustedDialerPackage()
    }

    fun startDiscovery() {
        refreshSetupChecks()
        engineManager.startMdnsDiscovery()
    }

    fun stopDiscovery() {
        engineManager.stopMdnsDiscovery()
    }

    fun refreshSetupChecks() {
        setupChecksJob?.cancel()
        setupChecksJob = viewModelScope.launch {
            deviceChecksFlow.value = withContext(Dispatchers.IO) { readDeviceChecks() }
        }
    }

    fun refreshTrustedDialerPackage() {
        dialerCheckJob?.cancel()
        dialerCheckJob = viewModelScope.launch {
            dialerAvailabilityFlow.value = withContext(Dispatchers.IO) {
                HelperTrustConfig.checkDialerAvailability(appContext)
            }
        }
    }

    fun pairAndStartSimple(code: String) {
        refreshSetupChecks()
        viewModelScope.launch {
            engineManager.pairAndStartViaWirelessAdb(code) ?: return@launch
            refreshSetupChecks()
        }
    }

    fun connectSimple() {
        refreshSetupChecks()
        viewModelScope.launch {
            engineManager.startViaWirelessAdb()
            refreshSetupChecks()
        }
    }

    fun startPairingStepWithNotification(activity: Activity) {
        if (!engineManager.showPairingNotification()) {
            refreshSetupChecks()
            feedbackFlow.value = appContext.getString(R.string.helper_pair_notifications_unavailable)
            return
        }
        openDeveloperOptions(activity)
    }

    internal val computerSetup = ComputerSetupSession(
        build = engineManager::buildUsbAdbCommand,
        canLaunch = {
            !HelperBinderRegistry.snapshot.value.running && !engineManager.state.value.isBusy &&
                stopEngineJob?.isActive != true
        },
    )

    fun copyComputerSetupCommand(cmd: String) {
        computerSetup.copy(cmd) { fresh ->
            runCatching {
                val clipboard = appContext.getSystemService(ClipboardManager::class.java) ?: return@copy false
                val clip = ClipData.newPlainText(appContext.getString(R.string.helper_app_name), fresh)
                clip.description.extras = PersistableBundle().apply {
                    putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
                }
                clipboard.setPrimaryClip(clip)
            }.isSuccess
        }
    }

    override fun onCleared() {
        computerSetup.dismiss()
    }

    fun stopEngine() {
        if (stopEngineJob?.isActive == true) return
        computerSetup.dismiss()
        stopEngineJob = viewModelScope.launch {
            withContext(Dispatchers.IO) { engineManager.stopEngine() }
            refreshSetupChecks()
            feedbackFlow.value = appContext.getString(R.string.helper_msg_engine_stopped)
        }
    }

    fun setAutoStartOnBoot(enabled: Boolean) {
        prefs.autoStartOnBoot = enabled
        if (enabled) {
            // Avoid running pm grant Binder IPC on the main thread when toggling the switch.
            viewModelScope.launch(Dispatchers.IO) {
                engineManager.grantWriteSecureSettingsToSelf()
            }
        }
        settingsFlow.value = readSettings()
    }

    fun setVoipDetectionEnabled(enabled: Boolean) {
        prefs.voipDetectionEnabled = enabled
        VoipEventHub.setVoipServiceEnabled(appContext, enabled)
        if (!enabled) {
            automaticCallsJob?.cancel()
            prefs.automaticAppCalls = false
        }
        settingsFlow.value = readSettings()
    }

    fun setAutomaticAppCalls(enabled: Boolean) {
        automaticCallsJob?.cancel()
        if (!enabled) {
            // Revoking access must not trap the user in a previously saved opt-in.
            prefs.automaticAppCalls = false
            settingsFlow.value = readSettings()
            return
        }
        automaticCallsJob = viewModelScope.launch {
            // A settings round trip or a second window can invalidate the displayed grant.
            val allowed = withContext(Dispatchers.IO) { hasAppCallAccess() }
            if (!canChangeAutomaticCalls(false, prefs.voipDetectionEnabled, allowed)) {
                refreshSetupChecks()
                if (!allowed) feedbackFlow.value = appContext.getString(R.string.helper_call_notice_access_missing)
                return@launch
            }
            prefs.automaticAppCalls = true
            settingsFlow.value = readSettings()
        }
    }

    fun openAboutDeviceSettings(activity: Activity) {
        runCatching { activity.startActivity(Intent(Settings.ACTION_DEVICE_INFO_SETTINGS)) }
            .onFailure {
                runCatching { activity.startActivity(Intent(Settings.ACTION_SETTINGS)) }
            }
    }

    fun openWifiSettings(activity: Activity) {
        runCatching { activity.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS)) }
            .onFailure {
                runCatching { activity.startActivity(Intent(Settings.ACTION_SETTINGS)) }
            }
    }

    fun openDeveloperOptions(activity: Activity) {
        runCatching { activity.startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)) }
            .onFailure {
                openAboutDeviceSettings(activity)
                feedbackFlow.value = appContext.getString(R.string.helper_step1_title)
            }
    }

    fun openNotificationSettings(activity: Activity) {
        val action = if (NotificationManagerCompat.from(appContext).areNotificationsEnabled()) {
            Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS
        } else {
            Settings.ACTION_APP_NOTIFICATION_SETTINGS
        }
        val settings = Intent(action).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, appContext.packageName)
            if (action == Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS) {
                putExtra(Settings.EXTRA_CHANNEL_ID, HelperApplication.CHANNEL_PAIRING)
            }
        }
        runCatching { activity.startActivity(settings) }
            .onFailure { openAppSettings(activity) }
    }

    fun openAppCallNotificationAccess(activity: Activity) {
        val service = ComponentName(appContext, AppCallNotificationService::class.java)
        val detail = Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS)
            .putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME, service.flattenToString())
        runCatching { activity.startActivity(detail) }.recoverCatching {
            activity.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }.onFailure {
            feedbackFlow.value = appContext.getString(R.string.helper_call_notice_settings_unavailable)
        }
    }

    fun openAppSettings(activity: Activity) {
        val packageUri = Uri.fromParts("package", appContext.packageName, null)
        runCatching {
            activity.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri))
        }
    }

    fun openAVaultDialer() {
        val target = (uiState.value.dialerAvailability as? DialerAvailability.Compatible)
            ?.packageName ?: return
        val launch = appContext.packageManager.getLaunchIntentForPackage(target)
        if (launch != null) {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { appContext.startActivity(launch) }.onFailure {
                feedbackFlow.value = appContext.getString(R.string.helper_msg_open_dialer_failed)
                refreshTrustedDialerPackage()
            }
        } else {
            feedbackFlow.value = appContext.getString(R.string.helper_msg_install_dialer)
        }
    }

    fun openWebsite(activity: Activity, url: String) {
        runCatching {
            activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }.onFailure {
            feedbackFlow.value = appContext.getString(R.string.helper_web_link_unavailable)
        }
    }

    fun consumeSnackbar() {
        feedbackFlow.value = null
    }

    fun consumeSnackbar(message: String) {
        feedbackFlow.compareAndSet(message, null)
    }

    fun clearSetupFailure() {
        engineManager.clearFailure()
        consumeSnackbar()
    }

    private fun readDeviceChecks(): DeviceSetupChecks {
        val devEnabled = runCatching {
            Settings.Global.getInt(
                appContext.contentResolver,
                Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
                0
            ) == 1
        }.getOrDefault(false)

        val wifiConnected = EngineProcessManager.isWifiTransportConnected(appContext)

        val wifiAdbEnabled = runCatching {
            Settings.Global.getInt(appContext.contentResolver, "adb_wifi_enabled", 0) == 1
        }.getOrDefault(false)

        return DeviceSetupChecks(
            developerOptionsEnabled = devEnabled,
            wifiConnected = wifiConnected,
            wirelessDebuggingEnabled = wifiAdbEnabled,
            pairedOnce = prefs.adbWirelessPairedOnce || HelperBinderRegistry.getActiveService() != null,
            notificationsGranted = engineManager.canPostPairingNotifications(),
            localNetworkGranted = LocalNetworkPermission.isGranted(appContext),
            appCallNotificationAccess = hasAppCallAccess(),
        )
    }

    private fun hasAppCallAccess(): Boolean = Build.VERSION.SDK_INT >= 34 && runCatching {
        val service = ComponentName(appContext, AppCallNotificationService::class.java)
        appContext.getSystemService(NotificationManager::class.java)
            ?.isNotificationListenerAccessGranted(service) == true
    }.getOrDefault(false)
}

internal fun canChangeAutomaticCalls(optedIn: Boolean, detection: Boolean, access: Boolean?): Boolean =
    optedIn || (detection && access == true)
