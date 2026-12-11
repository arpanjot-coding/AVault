/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.services.callDetection.incall

import android.os.Build
import android.telecom.Call
import android.telecom.TelecomManager
import io.avault.bridge.model.VoipCallEvent
import io.avault.core.recordingEventId
import io.avault.dialer.utils.AppLogger

/** Tracks app calls that Android Telecom exposes to AVault as the default dialler. */
internal class TelecomVoipCallObserver(private val emit: (VoipCallEvent) -> Unit) {
    private val calls = mutableMapOf<Call, ObservedCall>()

    fun addIfSelfManaged(call: Call): Boolean {
        val details = call.details ?: return false
        if (!details.hasProperty(Call.Details.PROPERTY_SELF_MANAGED)) return false
        if (call in calls) return true
        val observed = ObservedCall(details.recordingEventId())
        calls[call] = observed
        call.registerCallback(observed)
        observed.update(call, stateOf(call))
        return true
    }

    fun remove(call: Call): Boolean {
        val observed = calls.remove(call) ?: return false
        call.unregisterCallback(observed)
        observed.end()
        return true
    }

    fun clear() {
        calls.keys.toList().forEach(::remove)
    }

    private inner class ObservedCall(private val eventId: String) : Call.Callback() {
        private var active: VoipCallEvent? = null

        override fun onStateChanged(call: Call, state: Int) = update(call, state)

        override fun onDetailsChanged(call: Call, details: Call.Details) = update(call, stateOf(call))

        fun update(call: Call, state: Int) {
            if (calls[call] !== this) return
            if (state != Call.STATE_ACTIVE) {
                end()
                return
            }
            if (active != null) return

            val details = call.details ?: return
            val packageName = details.accountHandle?.componentName?.packageName ?: return
            val allowed = details.handlePresentation == TelecomManager.PRESENTATION_ALLOWED
            val event = VoipCallEvent(
                eventId = eventId,
                packageName = packageName,
                callerName = (if (allowed) details.contactDisplayName else null)
                    ?: details.callerDisplayName.takeIf {
                        details.callerDisplayNamePresentation == TelecomManager.PRESENTATION_ALLOWED
                    },
                rawHandle = if (allowed) details.handle?.schemeSpecificPart else null,
                isIncoming = details.callDirection == Call.Details.DIRECTION_INCOMING,
                isVoipAudio = details.hasProperty(Call.Details.PROPERTY_VOIP_AUDIO_MODE),
                isActive = true,
                timestampMs = System.currentTimeMillis(),
            )
            active = event
            AppLogger.d("Telecom exposed an active app call from $packageName")
            emit(event)
        }

        fun end() {
            val event = active ?: return
            active = null
            emit(event.copy(isActive = false, timestampMs = System.currentTimeMillis()))
        }
    }

    @Suppress("DEPRECATION")
    private fun stateOf(call: Call): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) call.details?.state ?: call.state else call.state
}
