/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.voip

import android.os.Build
import android.telecom.Call
import android.telecom.InCallService
import android.telecom.TelecomManager
import io.avault.bridge.model.VoipCallEvent
import io.avault.core.recordingEventId
import java.util.concurrent.ConcurrentHashMap

/**
 * Optional non-UI InCallService inside AVault Helper for third-party self-managed VoIP calls
 * exposed by Android Telecom. The user can turn detection off in Helper.
 */
class HelperVoipInCallService : InCallService() {

    private val callIds = ConcurrentHashMap<Call, String>()
    private val callCallbacks = ConcurrentHashMap<Call, Call.Callback>()
    private val connectedCalls = ConcurrentHashMap.newKeySet<String>()

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        val details = call.details ?: return
        val isSelfManaged = (details.callProperties and Call.Details.PROPERTY_SELF_MANAGED) != 0
        if (!isSelfManaged || callIds.containsKey(call)) return

        val eventId = details.recordingEventId()
        callIds[call] = eventId

        val callback = object : Call.Callback() {
            override fun onStateChanged(call: Call, state: Int) {
                emit(call, eventId, state)
            }

            override fun onDetailsChanged(call: Call, details: Call.Details) {
                emit(call, eventId, resolveCallState(call))
            }
        }
        callCallbacks[call] = callback
        call.registerCallback(callback)
        emit(call, eventId, resolveCallState(call))
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        val callback = callCallbacks.remove(call)
        if (callback != null) {
            runCatching { call.unregisterCallback(callback) }
        }
        val eventId = callIds.remove(call) ?: return
        emit(call, eventId, Call.STATE_DISCONNECTED, forceInactive = true)
    }

    override fun onDestroy() {
        callCallbacks.forEach { (call, callback) ->
            runCatching { call.unregisterCallback(callback) }
        }
        callCallbacks.clear()
        callIds.forEach { (call, eventId) ->
            emit(call, eventId, Call.STATE_DISCONNECTED, forceInactive = true)
        }
        callIds.clear()
        super.onDestroy()
    }

    @Suppress("DEPRECATION")
    private fun resolveCallState(call: Call): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            call.details?.state ?: call.state
        } else {
            call.state
        }
    }

    private fun emit(
        call: Call,
        eventId: String,
        state: Int,
        forceInactive: Boolean = false,
    ) {
        if (!forceInactive && callIds[call] != eventId) return
        val details = call.details
        val pkg = details?.accountHandle?.componentName?.packageName ?: "unknown.voip"
        val isIncoming = details?.callDirection == Call.Details.DIRECTION_INCOMING
        val isVoipAudio = details != null &&
            (details.callProperties and Call.Details.PROPERTY_VOIP_AUDIO_MODE) != 0
        val active = !forceInactive && state == Call.STATE_ACTIVE
        if (active) {
            if (!connectedCalls.add(eventId)) return
        } else {
            if (!connectedCalls.remove(eventId)) return
        }

        val event = VoipCallEvent(
            eventId = eventId,
            packageName = pkg,
            callerName = details?.takeIf { it.callerDisplayNamePresentation == TelecomManager.PRESENTATION_ALLOWED }
                ?.callerDisplayName?.takeIf { it.isNotBlank() },
            rawHandle = details?.takeIf { it.handlePresentation == TelecomManager.PRESENTATION_ALLOWED }
                ?.handle?.schemeSpecificPart?.takeIf { it.isNotBlank() },
            isIncoming = isIncoming,
            isVoipAudio = isVoipAudio,
            isActive = active,
            timestampMs = System.currentTimeMillis(),
        )
        VoipEventHub.dispatchEvent(this, event)
    }
}
