package io.avault.dialer.services.dialer

/** One selection shared by the activity, the notification and the action dispatcher. */
internal data class CallPanel(
    val primary: UiCallInfo,
    val other: UiCallInfo?,
    val liveCount: Int,
) {
    val heldPeer: UiCallInfo?
        get() = other?.takeIf { primary.state == UiCallState.ACTIVE && it.state == UiCallState.HOLDING }

    val merge: ConferenceMerge?
        get() {
            if (primary.state != UiCallState.ACTIVE) return null
            val peer = heldPeer
            return when {
                peer != null && peer.callId in primary.conferenceableIds ->
                    ConferenceMerge(primary.callId, peer.callId)
                peer != null && primary.callId in peer.conferenceableIds ->
                    ConferenceMerge(peer.callId, primary.callId)
                liveCount == 1 && primary.conference && primary.canMergeConference ->
                    ConferenceMerge(primary.callId, null)
                else -> null
            }
        }

    fun canSendTone(callId: String): Boolean =
        primary.callId == callId && primary.state == UiCallState.ACTIVE &&
            (liveCount == 1 || heldPeer != null)

    fun acceptsTone(callId: String, digit: Char): Boolean =
        canSendTone(callId) && digit in "0123456789*#"
}

/** A null target means Telecom's own conference merge, never a guessed peer. */
internal data class ConferenceMerge(val sourceId: String, val targetId: String?)

internal fun List<UiCallInfo>.callPanel(): CallPanel? {
    // The controller keeps insertion order. Ties must not reshuffle when a third call disappears.
    val roots = filter { it.state != UiCallState.DISCONNECTED && it.state != UiCallState.DISCONNECTING &&
        it.parentCallId == null }
    val primary = roots.minByOrNull {
        when (it.state) {
            UiCallState.RINGING -> 0
            UiCallState.SELECT_ACCOUNT -> 1
            UiCallState.DIALING, UiCallState.CONNECTING -> 2
            UiCallState.ACTIVE -> 3
            UiCallState.HOLDING -> 4
            UiCallState.DISCONNECTING, UiCallState.DISCONNECTED -> 5
        }
    } ?: return null
    val other = if (roots.size == 2) roots.first { it.callId != primary.callId } else null
    return CallPanel(primary, other, roots.size)
}
