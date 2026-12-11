/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.services.callDetection

import android.content.Context
import io.avault.bridge.model.VoipCallEvent
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.data.call.CallDirection
import io.avault.dialer.data.call.RawCallData
import io.avault.dialer.services.RecordingDecisionEngine
import io.avault.dialer.services.dialer.InCallController
import io.avault.dialer.services.dialer.UiCallState
import io.avault.dialer.services.recording.RecordingForegroundService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

/** Both observers can report the same call with independent event IDs. */
internal fun sameAppCall(a: VoipCallEvent, b: VoipCallEvent): Boolean {
    if (a.packageName != b.packageName || a.isIncoming != b.isIncoming) return false
    if (a.eventId == b.eventId) return true
    if (a.eventId.startsWith("telecom:") && b.eventId.startsWith("telecom:")) return false
    if (a.eventId.startsWith("created:") && b.eventId.startsWith("created:")) {
        return a.eventId.substringBeforeLast(':') == b.eventId.substringBeforeLast(':') &&
            (a.rawHandle.isNullOrBlank() || b.rawHandle.isNullOrBlank() || a.rawHandle == b.rawHandle)
    }
    return !a.rawHandle.isNullOrBlank() && a.rawHandle == b.rawHandle
}

/** A Helper start authorisation is for the first eligible observation only. */
internal class NoticeStartPermits {
    private val ids = mutableSetOf<String>()

    fun update(event: VoipCallEvent, automatic: Boolean, firstObservation: Boolean) {
        if (!event.isActive || !automatic) ids.remove(event.eventId)
        else if (firstObservation) ids.add(event.eventId)
    }

    fun clear() = ids.clear()

    // Recheck the same freshness window used by the Helper after queuing on the main thread.
    fun consume(event: VoipCallEvent, nowMs: Long): Boolean =
        ids.remove(event.eventId) && nowMs - event.timestampMs in 0L..15_000L
}

object VoipCallMonitor {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val telecom = linkedMapOf<String, VoipCallEvent>()
    private val helper = linkedMapOf<String, VoipCallEvent>()
    private val notices = linkedMapOf<String, VoipCallEvent>()
    private val automaticNotices = NoticeStartPermits()
    private val confirmedNotices = mutableSetOf<String>()
    private val seen = LinkedHashSet<String>()
    private var ownerIds = emptySet<String>()
    private var ownerFromNotice = false
    private var noticeStartDispatched = false
    private var decision: Job? = null
    @Volatile private var token: String? = null
    private val _activeVoipCall = MutableStateFlow<VoipCallEvent?>(null)
    val activeVoipCall = _activeVoipCall.asStateFlow()
    private val _hasAppCall = MutableStateFlow(false)
    /** Includes pending, manual and ambiguous app-call notices, even without an active capture. */
    val hasAppCall = _hasAppCall.asStateFlow()

    fun owns(candidate: String): Boolean = token == candidate

    fun onRecordingServiceStarted(owner: String) {
        // A prompt started manually can also be stopped before Telecom reports the call.
        // Preserve that choice when the verified report arrives.
        if (token == owner && ownerFromNotice) noticeStartDispatched = true
    }

    fun onVerifiedVoipEvent(context: Context, event: VoipCallEvent, fromTelecom: Boolean = false) {
        scope.launch {
            val reports = if (fromTelecom) telecom else helper
            if (event.isActive) {
                reports[event.eventId] = event
            } else {
                reports.remove(event.eventId)
            }
            updateActiveCall(context)
        }
    }

    fun onHelperDisconnected(context: Context) {
        scope.launch {
            if (helper.isEmpty() && notices.isEmpty()) return@launch
            helper.clear()
            notices.clear()
            automaticNotices.clear()
            confirmedNotices.clear()
            updateActiveCall(context)
        }
    }

    fun onAppCallNotice(context: Context, event: VoipCallEvent, automatic: Boolean = false) {
        scope.launch {
            automaticNotices.update(event, automatic, event.eventId !in notices)
            if (event.isActive) {
                notices[event.eventId] = event
            } else {
                notices.remove(event.eventId)
                confirmedNotices.remove(event.eventId)
            }
            reconcile(context)
        }
    }

    private fun updateActiveCall(context: Context) {
        _activeVoipCall.value = telecom.values.firstOrNull() ?: helper.values.firstOrNull()
        InCallController.refreshRecordingEligibility(context)
        reconcile(context)
    }

    /** Main-thread only. Keep capture closed while the active caller is ambiguous. */
    fun reconcile(context: Context) {
        val primary = _activeVoipCall.value
        _hasAppCall.value = primary != null || notices.isNotEmpty()
        val reports = telecom.values + helper.values
        val same = primary != null && telecom.size <= 1 && helper.size <= 1 &&
            reports.all { sameAppCall(primary, it) }
        val confirmedPackages = reports.mapTo(mutableSetOf()) { it.packageName }
        confirmedNotices.addAll(notices.values.filter { it.packageName in confirmedPackages }.map { it.eventId })
        val fallback = if (reports.isEmpty()) {
            notices.values.singleOrNull()?.takeUnless { it.eventId in confirmedNotices }
        } else null
        val fromNotice = fallback != null
        val target = if (same) primary else fallback
        val ids = if (fallback != null) setOf(fallback.eventId) else telecom.keys + helper.keys
        val managedPresent = InCallController.uiState.value.calls.any { it.state != UiCallState.DISCONNECTED }
        val eligible = target != null && !managedPresent && noticesMatchTarget(notices.values, target) &&
            AppPreferences.getInstance(context).isRecordThirdPartyCallsEnabled()
        if (!eligible || !fromNotice) automaticNotices.clear()
        // Telecom can report the same conversation after capture has started. Give the
        // existing session to its verified IDs so hangup ends it exactly once.
        if (eligible && token != null && ownerFromNotice && same &&
            (noticeStartDispatched || RecordingForegroundService.isRecordingRunning()) &&
            canHandOffNotice(ownerIds, notices.values, target)
        ) {
            ownerFromNotice = false
            noticeStartDispatched = false
            ownerIds = ids
            rememberHandledCalls(ids)
            return
        }
        if (eligible && token != null && ownerIds.any { it in ids }) {
            rememberHandledCalls(ids)
            ownerIds = ids
            return
        }
        val engine = RecordingDecisionEngine.getInstance(context)
        val previous = token
        val finishingNoticeRecording = ownerFromNotice && RecordingForegroundService.isRecordingRunning()
        token = null
        ownerIds = emptySet()
        ownerFromNotice = false
        noticeStartDispatched = false
        decision?.cancel()
        decision = null
        if (previous != null) engine.endRecordingSession(previous)
        if (!eligible) return

        val owner = UUID.randomUUID().toString()
        val manualOnly = finishingNoticeRecording || ids.any { it in seen }
        rememberHandledCalls(ids)
        ownerIds = ids
        ownerFromNotice = fromNotice
        token = owner
        if (fromNotice) {
            decision = scope.launch {
                // Let a simultaneous Telecom report provide its richer caller and direction first.
                delay(350L)
                if (token != owner || !ownerFromNotice) return@launch
                val permitted = automaticNotices.consume(target, System.currentTimeMillis())
                noticeStartDispatched = engine.handleDetectedAppCall(owner, target, !manualOnly && permitted)
            }
            return
        }
        val raw = RawCallData(
            rawPhoneNumber = target.rawHandle.orEmpty(),
            direction = if (target.isIncoming) CallDirection.INCOMING else CallDirection.OUTGOING,
            osProvidedCallerName = target.callerName,
            packageName = target.packageName,
            isCallAudioVoIpBased = true,
        )
        decision = scope.launch { engine.executeDecisionPipeline(raw, owner, manualOnly) }
    }

    private fun rememberHandledCalls(ids: Set<String>) {
        // Keep recent IDs through hold or Helper reconnect so the same call doesn't start again automatically.
        seen.removeAll(ids)
        seen.addAll(ids)
        while (seen.size > 128) seen.remove(seen.first())
    }
}

internal fun canHandOffNotice(
    owners: Set<String>, notices: Collection<VoipCallEvent>, verified: VoipCallEvent,
): Boolean {
    val notice = notices.singleOrNull() ?: return false
    return notice.eventId in owners && noticesMatchTarget(notices, verified)
}

/** Check before both owner reuse and fresh starts, irrespective of event arrival order. */
internal fun noticesMatchTarget(notices: Collection<VoipCallEvent>, verified: VoipCallEvent): Boolean {
    if (notices.isEmpty()) return true
    val notice = notices.singleOrNull() ?: return false
    return notice.packageName == verified.packageName &&
        (notice.callerName.isNullOrBlank() || verified.callerName.isNullOrBlank() ||
            notice.callerName?.trim().equals(verified.callerName?.trim(), ignoreCase = true))
}
