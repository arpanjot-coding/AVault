package io.avault.dialer.services.dialer

/** A held, ringing, or conference participant prevents attribution to one active call. */
internal fun eligibleRecordingCall(calls: List<UiCallInfo>, appCallPresent: Boolean): UiCallInfo? {
    if (appCallPresent) return null
    return calls.filter { it.state != UiCallState.DISCONNECTED }.singleOrNull()
        ?.takeIf { it.state == UiCallState.ACTIVE && !it.conference }
}
