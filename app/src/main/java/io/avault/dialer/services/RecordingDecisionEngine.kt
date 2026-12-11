/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later,
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package io.avault.dialer.services

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.ContactsContract
import io.avault.bridge.model.VoipCallEvent
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.data.call.CallDirection
import io.avault.dialer.data.call.EnrichedCallData
import io.avault.dialer.data.call.RawCallData
import io.avault.dialer.services.recording.RecordingForegroundService
import io.avault.dialer.services.recording.RecordingNotificationHelper
import io.avault.dialer.services.recording.RecordingServiceState
import io.avault.dialer.services.dialer.InCallController
import io.avault.dialer.services.callDetection.VoipCallMonitor
import io.avault.dialer.system.permissions.PermissionChecks
import io.avault.dialer.system.storage.HierarchicalStorageManager
import io.avault.dialer.utils.AppLogger
import io.avault.dialer.utils.SponsorNotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/**
 * RecordingDecisionEngine makes autonomous decisions about call recording, transforms raw call data
 * into enriched metadata, evaluates user preferences and ignore lists, and dispatches intents to
 * [RecordingForegroundService].
 */
class RecordingDecisionEngine private constructor(context: Context) {

    companion object {

        @Volatile
        private var INSTANCE: RecordingDecisionEngine? = null

        fun getInstance(context: Context): RecordingDecisionEngine {
            return INSTANCE ?: synchronized(this) {
                val safeContext = context.applicationContext
                INSTANCE ?: RecordingDecisionEngine(safeContext).also { INSTANCE = it }
            }
        }
    }

    private val appContext = context.applicationContext
    private val appPreferences = AppPreferences.getInstance(appContext)
    private val notificationHelper = RecordingNotificationHelper(appContext)
    private val mainHandler = Handler(Looper.getMainLooper())
    private var inCallWindowFocused = false
    private var pendingManagedRetry: Pair<String, Intent>? = null

    init {
        AppLogger.d("RecordingDecisionEngine initialised")
    }

    suspend fun executeDecisionPipeline(rawData: RawCallData, owner: String, manualOnly: Boolean = false): Boolean {
        if (!PermissionChecks.hasRecordAudioPermission(appContext)) return false
        AppLogger.i("Starting recording decision pipeline for ${rawData.direction} call")

        val enrichedData = EnrichedCallData.enrichMetadata(appContext, rawData)
        AppLogger.d(
            "Enriched call data: hasNumber=${enrichedData.getBestNumber().isNotBlank()}, " +
                "crossCountry=${enrichedData.isCrossCountry}, isVoip=${enrichedData.isCallAudioVoIpBased}"
        )

        val shouldAutoRecord = withContext(Dispatchers.IO) {
            !manualOnly && !appPreferences.isManualRecordingStartEnabled() && shouldAutoRecord(enrichedData)
        }
        AppLogger.i("Recording decision for ${enrichedData.direction} call: shouldAutoRecord=$shouldAutoRecord")

        // A hangup cancels the decision job. Do not dispatch a late recording
        // after contact lookup or number enrichment has completed.
        currentCoroutineContext().ensureActive()
        return fireRecordingServiceIntent(enrichedData, shouldAutoRecord, owner)
    }

    /**
     * Ends the current recording or standby session, ignoring idle missed calls.
     */
    fun endRecordingSession(owner: String) {
        if (pendingManagedRetry?.first == owner) pendingManagedRetry = null
        notificationHelper.dismissRecordingStartPrompt(owner)
        val currentState = RecordingForegroundService.liveStateFlow.value
        if (currentState is RecordingServiceState.Standby && currentState.metadata == null) {
            AppLogger.d("Recording service is idle; ignoring STOP intent for missed/unrecorded call.")
            return
        }

        AppLogger.d("Ending recording session. Sending STOP INTENT to RecordingForegroundService.")
        val intent = Intent(appContext, RecordingForegroundService::class.java).apply {
            action = RecordingForegroundService.ACTION_STOP_RECORDING
            putExtra(RecordingForegroundService.EXTRA_OWNER, owner)
        }
        runCatching { appContext.startService(intent) }
            .onFailure { AppLogger.w("Could not deliver recording stop intent", it) }

        if (currentState.isRecordingActive || currentState is RecordingServiceState.Finalizing) {
            checkAndTriggerSupportNotification()
        }
    }

    private fun shouldAutoRecord(metadata: EnrichedCallData): Boolean {
        if (metadata.isThirdPartyCall && !appPreferences.isRecordThirdPartyCallsEnabled()) return false
        val isAnonymous = metadata.normalisedPhoneNumber.isBlank()

        return when (metadata.direction) {
            CallDirection.INCOMING -> evaluateIncomingCall(metadata, metadata.normalisedPhoneNumber, isAnonymous)
            CallDirection.OUTGOING -> evaluateOutgoingCall(metadata, metadata.normalisedPhoneNumber)
            CallDirection.UNKNOWN -> false
        }
    }

    private fun evaluateIncomingCall(
        metadata: EnrichedCallData,
        normalisedNumber: String,
        isAnonymous: Boolean
    ): Boolean {
        if (!appPreferences.isAutoRecordIncomingEnabled()) {
            AppLogger.i("Auto-record for incoming call is disabled")
            return false
        }

        if (isAnonymous && appPreferences.isIgnoreAnonymousIncomingEnabled()) {
            AppLogger.i("Ignoring incoming call: call is anonymous")
            return false
        }

        if (metadata.isCrossCountry && appPreferences.isIgnoreCrossCountryIncomingEnabled()) {
            AppLogger.i("Ignoring incoming call: call was detected as cross-country")
            return false
        }

        if (shouldIgnoreContact(
                normalisedNumber,
                appPreferences.getIgnoreContactsModeIncoming(),
                appPreferences.getIgnoredContactsIncoming()
            )
        ) {
            AppLogger.i("Incoming automatic recording skipped by contact exclusion rule")
            return false
        }

        return true
    }

    private fun evaluateOutgoingCall(
        metadata: EnrichedCallData,
        normalisedNumber: String
    ): Boolean {
        if (!appPreferences.isAutoRecordOutgoingEnabled()) {
            AppLogger.i("Auto-record for outgoing call is disabled")
            return false
        }

        if (metadata.isCrossCountry && appPreferences.isIgnoreCrossCountryOutgoingEnabled()) {
            AppLogger.i("Ignoring outgoing call: call was detected as cross-country")
            return false
        }

        if (shouldIgnoreContact(
                normalisedNumber,
                appPreferences.getIgnoreContactsModeOutgoing(),
                appPreferences.getIgnoredContactsOutgoing()
            )
        ) {
            AppLogger.i("Outgoing automatic recording skipped by contact exclusion rule")
            return false
        }

        return true
    }

    private fun shouldIgnoreContact(
        normalisedNumber: String,
        mode: AppPreferences.IgnoreContactsMode,
        ignoredContactsLookupId: Set<String>
    ): Boolean = shouldSkipForContactRule(normalisedNumber, mode, ignoredContactsLookupId, ::lookupContactKeys)

    private fun lookupContactKeys(normalisedNumber: String): List<String?>? {
        if (!PermissionChecks.hasContactsPermission(appContext)) return null
        val lookupUri = Uri.withAppendedPath(
            ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
            Uri.encode(normalisedNumber)
        )

        return try {
            val key = ContactsContract.PhoneLookup.LOOKUP_KEY
            appContext.contentResolver.query(lookupUri, arrayOf(key), null, null, null)?.use { cursor ->
                val column = cursor.getColumnIndexOrThrow(key)
                buildList {
                    while (cursor.moveToNext()) add(cursor.getString(column))
                }
            }
        } catch (_: Exception) {
            AppLogger.w("Could not evaluate contact exclusion rule")
            null
        }
    }

    private fun fireRecordingServiceIntent(enrichedData: EnrichedCallData, shouldAutoRecord: Boolean, owner: String): Boolean {
        val action = if (shouldAutoRecord) {
            AppLogger.i("Firing Intent: ACTION_START_RECORDING for ${enrichedData.direction} call")
            RecordingForegroundService.ACTION_START_RECORDING
        } else {
            AppLogger.i("Firing Intent: ACTION_STANDBY for ${enrichedData.direction} call")
            RecordingForegroundService.ACTION_STANDBY
        }

        val intent = Intent(appContext, RecordingForegroundService::class.java).apply {
            this.action = action
            putExtra(RecordingForegroundService.EXTRA_OWNER, owner)
            putExtra(EnrichedCallData.EXTRA_METADATA, enrichedData)
        }

        if (startForegroundRecording(intent)) return true
        if (shouldAutoRecord) onAutomaticStartBlocked(owner, intent)
        return false
    }

    private fun startForegroundRecording(intent: Intent): Boolean {
        if (!PermissionChecks.hasRecordAudioPermission(appContext)) return false
        try {
            appContext.startForegroundService(intent)
            return true
        } catch (e: IllegalStateException) {
            AppLogger.e("Failed to fire intent to RecordingForegroundService", e)
        } catch (e: SecurityException) {
            AppLogger.e("Android denied the call recording service start", e)
        }
        return false
    }

    fun onInCallWindowFocusChanged(focused: Boolean) {
        inCallWindowFocused = focused
        if (focused) retryFromVisibleInCallWindow()
    }

    fun onAutomaticStartBlocked(owner: String, intent: Intent) {
        if (!InCallController.allowsRecording(owner) || !PermissionChecks.hasRecordAudioPermission(appContext)) return
        if (InCallController.ownsManagedRecording(owner) &&
            !intent.getBooleanExtra(RecordingForegroundService.EXTRA_VISIBLE_RETRY, false)
        ) {
            pendingManagedRetry = owner to Intent(intent).putExtra(RecordingForegroundService.EXTRA_VISIBLE_RETRY, true)
            // The failed service may still be returning from onStartCommand.
            mainHandler.post(::retryFromVisibleInCallWindow)
        }
        notificationHelper.showRecordingStartPrompt(owner, intent)
    }

    fun onRecordingServiceStarted(owner: String) {
        VoipCallMonitor.onRecordingServiceStarted(owner)
        if (pendingManagedRetry?.first == owner) pendingManagedRetry = null
        notificationHelper.dismissRecordingStartPrompt(owner)
    }

    fun handleDetectedAppCall(owner: String, event: VoipCallEvent, automatic: Boolean): Boolean {
        if (!InCallController.allowsRecording(owner) || !PermissionChecks.hasRecordAudioPermission(appContext) ||
            !appPreferences.isRecordThirdPartyCallsEnabled()
        ) return false
        val metadata = noticeMetadata(event)
        // CallStyle has no reliable number or direction. Both sets of recording rules must allow it.
        val allowed = with(appPreferences) {
            shouldStartAppNotice(
                optedIn = automatic && isPreferHelperBridgeEnabled() && PermissionChecks.hasNotificationPermission(appContext),
                manual = isManualRecordingStartEnabled(),
                incoming = isAutoRecordIncomingEnabled(),
                outgoing = isAutoRecordOutgoingEnabled(),
                excludeAnonymous = isIgnoreAnonymousIncomingEnabled(),
                excludeInternational = isIgnoreCrossCountryIncomingEnabled() || isIgnoreCrossCountryOutgoingEnabled(),
                excludeContacts = shouldIgnoreContact("", getIgnoreContactsModeIncoming(), getIgnoredContactsIncoming()) ||
                    shouldIgnoreContact("", getIgnoreContactsModeOutgoing(), getIgnoredContactsOutgoing()),
            )
        }
        if (allowed) return fireRecordingServiceIntent(metadata, true, owner)

        val intent = Intent(appContext, RecordingForegroundService::class.java).apply {
            putExtra(RecordingForegroundService.EXTRA_OWNER, owner)
            putExtra(EnrichedCallData.EXTRA_METADATA, metadata)
        }
        notificationHelper.showRecordingStartPrompt(owner, intent, appName = HierarchicalStorageManager.resolveAppType(metadata))
        return false
    }

    private fun retryFromVisibleInCallWindow() {
        if (!inCallWindowFocused) return
        val (owner, intent) = pendingManagedRetry ?: return
        pendingManagedRetry = null
        if (!InCallController.ownsManagedRecording(owner) || appPreferences.isManualRecordingStartEnabled()) return
        if (!startForegroundRecording(intent)) onAutomaticStartBlocked(owner, intent)
    }

    private fun checkAndTriggerSupportNotification() {
        val lastNotificationTime = appPreferences.getLastForcedReminderSupportProjectTimeNotification()
        val currentTime = System.currentTimeMillis()
        if (appPreferences.isSupportReminderDue(lastNotificationTime, currentTime)) {
            AppLogger.i("Time threshold exceeded. Displaying project support notification.")
            SponsorNotificationHelper.showSupportReminderNotification(appContext)
            appPreferences.setLastForcedReminderSupportProjectTimeNotification(currentTime)
        }
    }
}

/** A completed lookup with no rows means an unsaved number. An unavailable lookup cannot rule out an exclusion. */
internal fun shouldSkipForContactRule(
    number: String,
    mode: AppPreferences.IgnoreContactsMode,
    excludedKeys: Set<String>,
    lookup: (String) -> List<String?>?,
): Boolean {
    if (mode == AppPreferences.IgnoreContactsMode.NONE) return false
    if (mode == AppPreferences.IgnoreContactsMode.SELECTED && excludedKeys.isEmpty()) return false
    if (number.isBlank()) return true
    val contactKeys = lookup(number) ?: return true
    if (mode == AppPreferences.IgnoreContactsMode.ALL) return contactKeys.isNotEmpty()
    return contactKeys.any { it.isNullOrBlank() || it in excludedKeys }
}

internal fun noticeMetadata(event: VoipCallEvent) = EnrichedCallData(
    normalisedPhoneNumber = "",
    direction = CallDirection.UNKNOWN,
    callerName = event.callerName?.trim()?.takeIf { it.isNotEmpty() },
    packageName = event.packageName,
    isCallAudioVoIpBased = true,
    isThirdPartyCall = true,
)

internal fun shouldStartAppNotice(
    optedIn: Boolean, manual: Boolean, incoming: Boolean, outgoing: Boolean,
    excludeAnonymous: Boolean, excludeInternational: Boolean, excludeContacts: Boolean,
): Boolean = optedIn && !manual && incoming && outgoing &&
    !excludeAnonymous && !excludeInternational && !excludeContacts
