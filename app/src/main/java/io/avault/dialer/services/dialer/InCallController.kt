/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.services.dialer

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.PhoneAccount
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.telecom.VideoProfile
import android.telephony.PhoneNumberUtils
import androidx.core.app.NotificationCompat
import androidx.core.app.Person
import io.avault.dialer.R
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.data.call.CallDirection
import io.avault.dialer.data.call.EnrichedCallData
import io.avault.dialer.data.call.RawCallData
import io.avault.dialer.services.RecordingDecisionEngine
import io.avault.dialer.services.callDetection.VoipCallMonitor
import io.avault.dialer.services.recording.RecordingForegroundService
import io.avault.dialer.services.recording.RecordingServiceState
import io.avault.dialer.services.recording.backend.HelperCaptureBackend
import io.avault.dialer.system.permissions.PermissionChecks
import io.avault.dialer.system.playback.PlaybackController
import io.avault.dialer.ui.InCallActivity
import io.avault.dialer.utils.AppLogger
import io.avault.dialer.utils.PhoneNumberManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

enum class UiCallState {
    RINGING,
    DIALING,
    CONNECTING,
    SELECT_ACCOUNT,
    ACTIVE,
    HOLDING,
    DISCONNECTING,
    DISCONNECTED,
}

enum class AudioRouteOption {
    EARPIECE,
    SPEAKER,
    BLUETOOTH,
    WIRED_HEADSET,
}

data class CallAccountChoice(val handle: PhoneAccountHandle, val label: String)

data class UiCallInfo(
    val callId: String,
    val displayName: String,
    val number: String,
    val state: UiCallState,
    val isIncoming: Boolean,
    val connectTimeMillis: Long,
    val canHold: Boolean,
    val canMergeConference: Boolean,
    val suspiciousCallerId: Boolean = false,
    val conference: Boolean = false,
    val accountChoices: List<CallAccountChoice> = emptyList(),
    val displayNumber: String = number,
    val parentCallId: String? = null,
    val conferenceableIds: Set<String> = emptySet(),
) {
    val callerTitle: String get() = if (displayName == number) displayNumber else displayName
}

data class InCallUiState(
    val calls: List<UiCallInfo> = emptyList(),
    val isMuted: Boolean = false,
    val activeRoute: AudioRouteOption = AudioRouteOption.EARPIECE,
    val supportedRoutes: Set<AudioRouteOption> = setOf(AudioRouteOption.EARPIECE, AudioRouteOption.SPEAKER),
)

/**
 * Coordinates live Android Telecom calls bound to AVault's UI [InCallService],
 * [InCallActivity], CallStyle notifications, and automatic/manual recording triggers.
 */
object InCallController {

    private const val CALL_CHANNEL_ID = "avault_dialer_ongoing_calls"
    private const val CALL_NOTIFICATION_ID = 4100
    private const val DTMF_TONE_DURATION_MS = 150L

    const val ACTION_ANSWER_CALL = "io.avault.dialer.action.ANSWER_CALL"
    const val ACTION_DECLINE_CALL = "io.avault.dialer.action.DECLINE_CALL"
    const val ACTION_HANGUP_CALL = "io.avault.dialer.action.HANGUP_CALL"
    const val EXTRA_CALL_ID = "extra_call_id"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    // Telecom callbacks and UI actions run on the main looper. Preserve order between snapshots.
    private val callsMap = linkedMapOf<String, Call>()
    private val callIdsByInstance = ConcurrentHashMap<Call, String>()
    private val callbacks = ConcurrentHashMap<Call, Call.Callback>()
    private val previouslyEligible = mutableSetOf<String>()
    private val presentedIncomingCalls = mutableSetOf<String>()
    private var recordingCallId: String? = null
    @Volatile private var managedOwner: String? = null
    private var decisionJob: Job? = null
    private var observedAudioRoute: String? = null
    private var inCallScreenVisible = false

    fun allowsRecording(owner: String?): Boolean {
        if (owner == null) return false
        if (managedOwner == owner) return true
        return uiState.value.calls.none { it.state != UiCallState.DISCONNECTED } &&
            VoipCallMonitor.owns(owner)
    }

    fun ownsManagedRecording(owner: String): Boolean = managedOwner == owner

    fun setInCallScreenVisible(context: Context, visible: Boolean) {
        if (inCallScreenVisible == visible) return
        inCallScreenVisible = visible
        updateCallNotification(context)
    }

    fun recordingStartRoute(owner: String?): String =
        if (owner != null && owner == managedOwner) observedAudioRoute ?: "Unknown" else "Unknown"

    private var dtmfJob: Job? = null
    private var dtmfCallId: String? = null

    @Volatile
    private var inCallServiceRef: WeakReference<android.telecom.InCallService>? = null

    private val _uiState = MutableStateFlow(InCallUiState())
    val uiState: StateFlow<InCallUiState> = _uiState.asStateFlow()

    fun attachService(service: android.telecom.InCallService) {
        inCallServiceRef?.get()?.takeUnless { it === service }?.let(::detachService)
        inCallServiceRef = WeakReference(service)
        ensureCallChannel(service.applicationContext)
    }

    fun detachService(service: android.telecom.InCallService) {
        if (inCallServiceRef?.get() === service) {
            callbacks.forEach { (call, callback) -> runCatching { call.unregisterCallback(callback) } }
            callsMap.clear()
            callIdsByInstance.clear()
            callbacks.clear()
            previouslyEligible.clear()
            presentedIncomingCalls.clear()
            observedAudioRoute = null
            publishSnapshot(service)
            updateCallNotification(service)
            inCallServiceRef = null
        }
    }

    fun onCallAdded(context: Context, call: Call) {
        if (inCallServiceRef?.get() !== context || callIdsByInstance.containsKey(call)) return
        val appContext = context.applicationContext
        // Stop any active Vault playback so call ringtone/voice audio never collides with MediaPlayer.
        PlaybackController.getInstance(appContext).stopAndClose()

        val callId = UUID.randomUUID().toString()
        callsMap[callId] = call
        callIdsByInstance[call] = callId

        val callback = object : Call.Callback() {
            private fun refresh(call: Call) {
                if (callbacks[call] !== this) return
                publishSnapshot(appContext)
                updateCallNotification(appContext)
            }

            override fun onStateChanged(call: Call, state: Int) = refresh(call)
            override fun onDetailsChanged(call: Call, details: Call.Details) = refresh(call)
            override fun onChildrenChanged(call: Call, children: MutableList<Call>) = refresh(call)
            override fun onParentChanged(call: Call, parent: Call?) = refresh(call)
            override fun onConferenceableCallsChanged(call: Call, conferenceableCalls: MutableList<Call>) = refresh(call)
        }
        callbacks[call] = callback
        call.registerCallback(callback)

        publishSnapshot(appContext)
        updateCallNotification(appContext)

        // Pre-warm AVault Helper UID 2000 daemon during RINGING/DIALING so capture starts with zero clipping.
        if (PermissionChecks.hasRecordAudioPermission(appContext) &&
            AppPreferences.getInstance(appContext).isPreferHelperBridgeEnabled()
        ) {
            scope.launch(Dispatchers.IO) {
                HelperCaptureBackend.getInstance(appContext).preWarmEngine(timeoutMs = 5_000L)
            }
        }

        val launchIntent = Intent(appContext, InCallActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        runCatching { appContext.startActivity(launchIntent) }
    }

    fun onCallRemoved(context: Context, call: Call) {
        val appContext = context.applicationContext
        if (inCallServiceRef?.get() !== context) return
        val cb = callbacks.remove(call)
        if (cb != null) {
            runCatching { call.unregisterCallback(cb) }
        }
        val callId = callIdsByInstance.remove(call)
        if (callId != null) {
            callsMap.remove(callId)
            previouslyEligible.remove(callId)
            presentedIncomingCalls.remove(callId)
        }

        publishSnapshot(appContext)
        updateCallNotification(appContext)
    }

    @Suppress("DEPRECATION")
    fun onAudioStateChanged(service: android.telecom.InCallService, audioState: CallAudioState?) {
        if (inCallServiceRef?.get() !== service || audioState == null) return
        val activeRoute = mapRoute(audioState.route)
        observedAudioRoute = when (audioState.route) {
            CallAudioState.ROUTE_SPEAKER -> "Speaker"
            CallAudioState.ROUTE_EARPIECE -> "Earpiece"
            CallAudioState.ROUTE_BLUETOOTH -> "Bluetooth"
            CallAudioState.ROUTE_WIRED_HEADSET -> "Wired headset"
            else -> null
        }
        val mask = audioState.supportedRouteMask
        val routes = buildSet {
            if ((mask and CallAudioState.ROUTE_EARPIECE) != 0) add(AudioRouteOption.EARPIECE)
            if ((mask and CallAudioState.ROUTE_SPEAKER) != 0) add(AudioRouteOption.SPEAKER)
            if ((mask and CallAudioState.ROUTE_BLUETOOTH) != 0) add(AudioRouteOption.BLUETOOTH)
            if ((mask and CallAudioState.ROUTE_WIRED_HEADSET) != 0) add(AudioRouteOption.WIRED_HEADSET)
        }
        _uiState.value = _uiState.value.copy(
            isMuted = audioState.isMuted,
            activeRoute = activeRoute,
            supportedRoutes = routes.ifEmpty { setOf(AudioRouteOption.EARPIECE, AudioRouteOption.SPEAKER) }
        )
    }

    fun answerCall(callId: String) {
        val call = resolveCall(callId) { it.state == UiCallState.RINGING } ?: return
        runCatching { call.answer(VideoProfile.STATE_AUDIO_ONLY) }
    }

    fun rejectCall(callId: String) {
        val call = resolveCall(callId) { it.state == UiCallState.RINGING } ?: return
        runCatching {
            call.reject(Call.REJECT_REASON_DECLINED)
        }
    }

    fun disconnectPrimaryCall(callId: String) {
        val call = resolveCall(callId) { it.state != UiCallState.RINGING }
            ?: return
        runCatching { call.disconnect() }
    }

    fun selectAccount(callId: String, handle: PhoneAccountHandle) {
        val call = resolveCall(callId) {
            it.state == UiCallState.SELECT_ACCOUNT && it.accountChoices.any { choice -> choice.handle == handle }
        } ?: return
        runCatching { call.phoneAccountSelected(handle, false) }
    }

    @Suppress("DEPRECATION", "MissingPermission")
    private fun availableAccounts(context: Context, details: Call.Details?): List<CallAccountChoice> {
        val manager = context.getSystemService(TelecomManager::class.java) ?: return emptyList()
        val accounts = details?.intentExtras?.getParcelableArrayList<PhoneAccountHandle>(Call.AVAILABLE_PHONE_ACCOUNTS)
            ?: details?.extras?.getParcelableArrayList<PhoneAccountHandle>(Call.AVAILABLE_PHONE_ACCOUNTS)
            ?: runCatching { manager.callCapablePhoneAccounts }.getOrDefault(emptyList())
        return accounts.distinct().mapIndexed { index, handle ->
            val name = runCatching { manager.getPhoneAccount(handle)?.label?.toString() }.getOrNull()
            CallAccountChoice(handle, name?.takeIf { it.isNotBlank() } ?: context.getString(R.string.call_account_number, index + 1))
        }
    }

    fun toggleHold(callId: String, shownState: UiCallState) {
        val call = resolveCall(callId) { it.canHold && it.state == shownState } ?: return
        if (call.details?.can(Call.Details.CAPABILITY_HOLD) != true) return
        when (shownState) {
            UiCallState.ACTIVE -> runCatching { call.hold() }
            UiCallState.HOLDING -> runCatching { call.unhold() }
            else -> return
        }
    }

    fun swapCalls(activeId: String, heldId: String) {
        val panel = _uiState.value.calls.callPanel() ?: return
        if (panel.primary.callId != activeId || panel.heldPeer?.callId != heldId) return
        val held = callsMap[heldId] ?: return
        if (!matchesState(activeId, UiCallState.ACTIVE) || !matchesState(heldId, UiCallState.HOLDING)) return
        runCatching { held.unhold() }
    }

    internal fun mergeConference(expected: ConferenceMerge) {
        val panel = _uiState.value.calls.callPanel() ?: return
        if (panel.merge != expected || !matchesState(panel.primary.callId, UiCallState.ACTIVE)) return
        val source = callsMap[expected.sourceId] ?: return
        val peerId = expected.targetId
        if (peerId != null) {
            val held = panel.heldPeer ?: return
            if (!matchesState(held.callId, UiCallState.HOLDING)) return
            val target = callsMap[peerId] ?: return
            if (target in source.conferenceableCalls) runCatching { source.conference(target) }
        } else if (source.details?.can(Call.Details.CAPABILITY_MERGE_CONFERENCE) == true) {
            runCatching { source.mergeConference() }
        }
    }

    fun setMuted(callId: String, muted: Boolean) {
        if (resolveCall(callId) { it.state == UiCallState.ACTIVE } == null) return
        val service = inCallServiceRef?.get() ?: return
        runCatching { service.setMuted(muted) }
    }

    @Suppress("DEPRECATION")
    fun setAudioRoute(callId: String, option: AudioRouteOption) {
        if (option !in _uiState.value.supportedRoutes ||
            resolveCall(callId) { it.state == UiCallState.ACTIVE } == null
        ) return
        val service = inCallServiceRef?.get() ?: return
        val route = when (option) {
            AudioRouteOption.EARPIECE -> CallAudioState.ROUTE_EARPIECE
            AudioRouteOption.SPEAKER -> CallAudioState.ROUTE_SPEAKER
            AudioRouteOption.BLUETOOTH -> CallAudioState.ROUTE_BLUETOOTH
            AudioRouteOption.WIRED_HEADSET -> CallAudioState.ROUTE_WIRED_HEADSET
        }
        runCatching { service.setAudioRoute(route) }
    }

    fun playDtmf(callId: String, digit: Char) {
        if (_uiState.value.calls.callPanel()?.acceptsTone(callId, digit) != true) return
        val call = resolveCall(callId) { it.state == UiCallState.ACTIVE } ?: return
        dtmfJob?.cancel()
        dtmfCallId = callId
        dtmfJob = scope.launch {
            runCatching { call.playDtmfTone(digit) }
            try {
                delay(DTMF_TONE_DURATION_MS)
            } finally {
                runCatching { call.stopDtmfTone() }
            }
        }
    }

    fun toggleRecordingForActiveCall(context: Context, callId: String, shownState: RecordingServiceState) {
        if (callId != recordingCallId || RecordingForegroundService.liveStateFlow.value !== shownState) return
        val activeCall = resolveCall(callId) { it.state == UiCallState.ACTIVE } ?: return
        val appContext = context.applicationContext
        val owner = managedOwner ?: return
        val recState = RecordingForegroundService.liveStateFlow.value
        if (recState.isStarting || recState is RecordingServiceState.Finalizing) {
            return
        }
        // A revoked microphone must never block pause or stop.
        if ((!recState.isRecordingActive || recState.isRecordingPaused) &&
            !PermissionChecks.hasRecordAudioPermission(appContext)
        ) return
        if (recState.isRecordingActive) {
            val action = if (recState.isRecordingPaused) {
                RecordingForegroundService.ACTION_RESUME_RECORDING
            } else {
                RecordingForegroundService.ACTION_PAUSE_RECORDING
            }
            val intent = Intent(appContext, RecordingForegroundService::class.java).apply {
                this.action = action
                identifier = recState.actionId
                putExtra(RecordingForegroundService.EXTRA_OWNER, owner)
            }
            runCatching { appContext.startService(intent) }
            return
        }

        if (recState is RecordingServiceState.Standby &&
            recState.metadata != null &&
            recState.startActionId != null
        ) {
            val intent = Intent(appContext, RecordingForegroundService::class.java).apply {
                action = RecordingForegroundService.ACTION_MANUAL_START
                identifier = recState.startActionId
                putExtra(RecordingForegroundService.EXTRA_USER_INITIATED, true)
            }
            runCatching { appContext.startForegroundService(intent) }
            return
        }

        val activeUi = _uiState.value.calls.firstOrNull { it.callId == callId } ?: return
        val details = activeCall.details
        val isVoip = details != null &&
            (details.callProperties and Call.Details.PROPERTY_VOIP_AUDIO_MODE) != 0

        val rawCall = RawCallData(
            rawPhoneNumber = activeUi.number,
            direction = if (activeUi.isIncoming) CallDirection.INCOMING else CallDirection.OUTGOING,
            osProvidedCallerName = details?.preferredCallerName(),
            packageName = details?.accountHandle?.componentName?.packageName,
            isCallAudioVoIpBased = isVoip,
            isThirdPartyCall = details?.isManagedAppCall(appContext) == true,
        )
        scope.launch {
            val enriched = EnrichedCallData.enrichMetadata(appContext, rawCall)
            if (owner != managedOwner || !PermissionChecks.hasRecordAudioPermission(appContext)) return@launch
            val currentState = RecordingForegroundService.liveStateFlow.value
            if (currentState.isRecordingActive || currentState.isStarting ||
                currentState is RecordingServiceState.Finalizing
            ) return@launch

            val intent = if (currentState is RecordingServiceState.Standby &&
                currentState.metadata != null &&
                currentState.startActionId != null
            ) {
                Intent(appContext, RecordingForegroundService::class.java).apply {
                    action = RecordingForegroundService.ACTION_MANUAL_START
                    identifier = currentState.startActionId
                    putExtra(RecordingForegroundService.EXTRA_USER_INITIATED, true)
                }
            } else {
                Intent(appContext, RecordingForegroundService::class.java).apply {
                    action = RecordingForegroundService.ACTION_START_RECORDING
                    putExtra(RecordingForegroundService.EXTRA_OWNER, owner)
                    putExtra(EnrichedCallData.EXTRA_METADATA, enriched)
                    putExtra(RecordingForegroundService.EXTRA_USER_INITIATED, true)
                }
            }
            runCatching { appContext.startForegroundService(intent) }
                .onFailure { AppLogger.e("Could not trigger manual call recording", it) }
        }
    }

    fun stopActiveRecording(context: Context, callId: String, shownActionId: String?) {
        if (callId != recordingCallId) return
        val owner = managedOwner ?: return
        val active = RecordingForegroundService.liveStateFlow.value as? RecordingServiceState.Active ?: return
        if (active.actionId != shownActionId) return
        val appContext = context.applicationContext
        val intent = Intent(appContext, RecordingForegroundService::class.java).apply {
            action = RecordingForegroundService.ACTION_STOP_RECORDING
            identifier = active.actionId
            putExtra(RecordingForegroundService.EXTRA_OWNER, owner)
            putExtra(RecordingForegroundService.EXTRA_USER_INITIATED, true)
        }
        runCatching { appContext.startService(intent) }
    }

    @SuppressLint("MissingPermission")
    fun placeOutgoingCall(context: Context, rawNumber: String): Boolean {
        val appContext = context.applicationContext
        val trimmed = rawNumber.trim()
        if (trimmed.isEmpty()) return false
        val uri = Uri.fromParts("tel", trimmed, null)
        val tm = appContext.getSystemService(TelecomManager::class.java)
        val hasCallPhone = appContext.checkSelfPermission(android.Manifest.permission.CALL_PHONE) ==
            PackageManager.PERMISSION_GRANTED
        if (tm != null && hasCallPhone) {
            val placed = runCatching {
                tm.placeCall(uri, Bundle())
                true
            }.getOrDefault(false)
            if (placed) return true
        }
        val fallback = Intent(Intent.ACTION_DIAL, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            appContext.startActivity(fallback)
            true
        }.getOrDefault(false)
    }

    /** Called on the main thread for both Telecom changes and app-call transitions. */
    fun refreshRecordingEligibility(context: Context) {
        val calls = uiState.value.calls
        val appEvent = VoipCallMonitor.activeVoipCall.value
        val next = eligibleRecordingCall(calls, appEvent != null)
        val engine = RecordingDecisionEngine.getInstance(context)
        if (next?.callId == recordingCallId) return

        val previous = managedOwner
        managedOwner = null
        recordingCallId = null
        decisionJob?.cancel()
        if (previous != null) engine.endRecordingSession(previous)
        if (next == null) return

        val details = callsMap[next.callId]?.details ?: return
        recordingCallId = next.callId
        val owner = UUID.randomUUID().toString()
        managedOwner = owner
        // After a hold or interruption the user can explicitly start a new segment.
        // A previously paused or stopped recording must never silently restart.
        val manualOnly = !previouslyEligible.add(next.callId)
        val raw = RawCallData(
            rawPhoneNumber = next.number,
            direction = if (next.isIncoming) CallDirection.INCOMING else CallDirection.OUTGOING,
            osProvidedCallerName = details.preferredCallerName(),
            packageName = details.accountHandle?.componentName?.packageName,
            isCallAudioVoIpBased = details.hasProperty(Call.Details.PROPERTY_VOIP_AUDIO_MODE),
            isThirdPartyCall = details.isManagedAppCall(context),
        )
        decisionJob = scope.launch { engine.executeDecisionPipeline(raw, owner, manualOnly) }
    }

    private fun publishSnapshot(context: Context) {
        val appContext = context.applicationContext
        val list = callsMap.entries.map { (id, call) ->
            val details = call.details
            val rawState = resolveRawState(call)
            val number = details?.presentedNumber().orEmpty()
            val conferenceSummary = if ((details?.callProperties ?: 0) and Call.Details.PROPERTY_CONFERENCE != 0) {
                call.children.mapNotNull { child ->
                    child.details?.preferredCallerName()
                        ?: child.details?.presentedNumber()
                }.takeIf { it.isNotEmpty() }?.joinToString(", ")
            } else {
                null
            }
            val display = details?.preferredCallerName()
                ?: conferenceSummary
                ?: number.ifBlank { appContext.getString(R.string.dialer_unknown_caller) }
            val incoming = details?.callDirection == Call.Details.DIRECTION_INCOMING
            val caps = details?.callCapabilities ?: 0
            UiCallInfo(
                callId = id,
                displayName = display,
                number = number,
                displayNumber = details?.formattedCallerNumber(appContext, number) ?: number,
                state = mapCallState(rawState),
                isIncoming = incoming,
                connectTimeMillis = details?.connectTimeMillis ?: 0L,
                canHold = (caps and Call.Details.CAPABILITY_HOLD) != 0,
                canMergeConference = (caps and Call.Details.CAPABILITY_MERGE_CONFERENCE) != 0,
                parentCallId = call.parent?.let { callIdsByInstance[it] },
                conferenceableIds = call.conferenceableCalls.mapNotNullTo(mutableSetOf()) { callIdsByInstance[it] },
                accountChoices = if (rawState == Call.STATE_SELECT_PHONE_ACCOUNT) availableAccounts(appContext, details) else emptyList(),
                conference = details?.hasProperty(Call.Details.PROPERTY_CONFERENCE) == true || call.parent != null || call.children.isNotEmpty(),
                suspiciousCallerId = details?.hasFailedNumberVerification() == true &&
                    AppPreferences.getInstance(appContext).isSpamProtectionEnabled() && appContext.hasSpamScreeningRole(),
            )
        }
        dtmfCallId?.let { id ->
            if (list.callPanel()?.canSendTone(id) != true) {
                dtmfJob?.cancel()
                dtmfJob = null
                dtmfCallId = null
            }
        }
        if (list.isEmpty()) observedAudioRoute = null
        _uiState.value = if (list.isEmpty()) InCallUiState() else _uiState.value.copy(calls = list)
        VoipCallMonitor.reconcile(context)
        refreshRecordingEligibility(context)
    }

    @Suppress("DEPRECATION")
    private fun Call.Details.formattedCallerNumber(context: Context, number: String): String {
        if (handle?.scheme != "tel" || hasProperty(Call.Details.PROPERTY_VOIP_AUDIO_MODE) ||
            number.isBlank() || !number.removePrefix("+").all(Char::isDigit)
        ) return number

        val region = PhoneNumberManager.getInstance(context).getDeviceCountryIso().uppercase(Locale.ROOT)
        val formatted = PhoneNumberUtils.formatNumber(number, region) ?: return number
        // Regional formatting may add a country code or drop a trunk prefix. Only accept spacing changes.
        return formatted.takeIf { PhoneNumberManager.normalisePhoneNumber(it) == number } ?: number
    }

    private fun Call.Details.preferredCallerName(): String? {
        if (handlePresentation == TelecomManager.PRESENTATION_ALLOWED) {
            contactDisplayName?.takeIf { it.isNotBlank() }?.let { return it }
        }
        return callerDisplayName?.takeIf { callerDisplayNamePresentation == TelecomManager.PRESENTATION_ALLOWED && it.isNotBlank() }
    }

    private fun Call.Details.presentedNumber(): String? =
        handle?.schemeSpecificPart?.takeIf { handlePresentation == TelecomManager.PRESENTATION_ALLOWED && it.isNotBlank() }

    @SuppressLint("MissingPermission")
    private fun Call.Details.isManagedAppCall(context: Context): Boolean {
        if (!hasProperty(Call.Details.PROPERTY_VOIP_AUDIO_MODE)) return false
        val account = accountHandle ?: return false
        val telecom = context.getSystemService(TelecomManager::class.java) ?: return false
        val capabilities = runCatching { telecom.getPhoneAccount(account)?.capabilities }.getOrNull()
        return isManagedAppPhoneAccount(capabilities)
    }

    private fun updateCallNotification(context: Context) {
        val appContext = context.applicationContext
        val nm = appContext.getSystemService(NotificationManager::class.java) ?: return
        val primary = _uiState.value.calls.callPanel()?.primary
        if (primary == null || inCallScreenVisible) {
            if (inCallScreenVisible && primary?.state == UiCallState.RINGING) presentedIncomingCalls.add(primary.callId)
            nm.cancel(CALL_NOTIFICATION_ID)
            return
        }
        if (!PermissionChecks.hasNotificationPermission(appContext)) return

        ensureCallChannel(appContext)

        val contentIntent = PendingIntent.getActivity(
            appContext,
            4101,
            Intent(appContext, InCallActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val isRinging = primary.state == UiCallState.RINGING
        val alreadyPresented = primary.callId in presentedIncomingCalls
        val builder = NotificationCompat.Builder(appContext, CALL_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_vault_stat)
            .setContentTitle(primary.callerTitle)
            .setContentText(appContext.getString(
                when (primary.state) {
                    UiCallState.RINGING -> if (primary.suspiciousCallerId) R.string.spam_suspicious_caller
                        else R.string.dialer_status_ringing
                    UiCallState.DIALING -> R.string.dialer_status_dialing
                    UiCallState.ACTIVE -> R.string.dialer_status_active
                    UiCallState.HOLDING -> R.string.dialer_status_holding
                    else -> R.string.dialer_channel_calls
                }
            ))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(!isRinging || alreadyPresented)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(contentIntent)

        val canUseFullScreen = Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE ||
            nm.canUseFullScreenIntent()
        if (isRinging) {
            val answerPi = createBroadcastActionIntent(appContext, ACTION_ANSWER_CALL, primary.callId, 4102)
            val declinePi = createBroadcastActionIntent(appContext, ACTION_DECLINE_CALL, primary.callId, 4103)
            if (canUseFullScreen) {
                val caller = Person.Builder().setName(primary.callerTitle).build()
                if (!alreadyPresented) builder.setFullScreenIntent(contentIntent, true)
                builder.setStyle(NotificationCompat.CallStyle.forIncomingCall(caller, declinePi, answerPi))
            } else {
                builder.addAction(0, appContext.getString(R.string.dialer_decline), declinePi)
                builder.addAction(0, appContext.getString(R.string.dialer_answer), answerPi)
            }
        } else {
            // Telecom binds the dialer service. That does not qualify this as a foreground-service notification.
            val hangupPi = createBroadcastActionIntent(appContext, ACTION_HANGUP_CALL, primary.callId, 4104)
            builder.addAction(0, appContext.getString(R.string.dialer_end_call), hangupPi)
        }

        nm.notify(CALL_NOTIFICATION_ID, builder.build())
    }

    private fun createBroadcastActionIntent(
        context: Context,
        action: String,
        callId: String,
        reqCode: Int,
    ): PendingIntent {
        val intent = Intent(context, InCallActionReceiver::class.java).apply {
            this.action = action
            putExtra(EXTRA_CALL_ID, callId)
            identifier = "$action:$callId"
        }
        return PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun ensureCallChannel(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CALL_CHANNEL_ID,
            context.getString(R.string.dialer_channel_calls),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            setSound(null, null)
            enableVibration(false)
            lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
        }
        nm.createNotificationChannel(channel)
    }

    private fun matchesState(callId: String, expected: UiCallState): Boolean {
        val call = callsMap[callId] ?: return false
        return call.parent == null && mapCallState(resolveRawState(call)) == expected
    }

    private fun resolveCall(callId: String, predicate: (UiCallInfo) -> Boolean): Call? {
        val shown = _uiState.value.calls.callPanel()?.primary ?: return null
        if (shown.callId != callId || !predicate(shown) || !matchesState(callId, shown.state)) return null
        return callsMap[callId]
    }

    private fun resolveRawState(call: Call): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            call.details?.state ?: Call.STATE_NEW
        } else {
            @Suppress("DEPRECATION")
            call.state
        }
    }

    private fun mapCallState(raw: Int): UiCallState {
        return when (raw) {
            Call.STATE_RINGING, Call.STATE_SIMULATED_RINGING -> UiCallState.RINGING
            Call.STATE_DIALING, Call.STATE_PULLING_CALL -> UiCallState.DIALING
            Call.STATE_SELECT_PHONE_ACCOUNT -> UiCallState.SELECT_ACCOUNT
            Call.STATE_CONNECTING -> UiCallState.CONNECTING
            Call.STATE_ACTIVE -> UiCallState.ACTIVE
            Call.STATE_HOLDING -> UiCallState.HOLDING
            Call.STATE_DISCONNECTING -> UiCallState.DISCONNECTING
            Call.STATE_DISCONNECTED -> UiCallState.DISCONNECTED
            else -> UiCallState.CONNECTING
        }
    }

    @Suppress("DEPRECATION")
    private fun mapRoute(route: Int): AudioRouteOption {
        return when (route) {
            CallAudioState.ROUTE_SPEAKER -> AudioRouteOption.SPEAKER
            CallAudioState.ROUTE_BLUETOOTH -> AudioRouteOption.BLUETOOTH
            CallAudioState.ROUTE_WIRED_HEADSET -> AudioRouteOption.WIRED_HEADSET
            else -> AudioRouteOption.EARPIECE
        }
    }
}
