package io.avault.dialer.onboarding

/** A declined role request belongs to this visit, never to the next app launch. */
internal class DefaultPhonePrompt(initial: State = State.PENDING) {
    enum class State { PENDING, HANDLED, REQUESTING }

    var state = initial
        private set
    private var leaving = false

    fun onEntry(regularOpen: Boolean) {
        leaving = false
        if (state != State.REQUESTING) {
            state = if (regularOpen) State.PENDING else State.HANDLED
        }
    }

    // Permission pop-ups can send a leave hint and pause the activity without hiding it.
    // A real trip to Home or another task also stops it before the next resume.
    fun onUserLeaveHint() {
        leaving = state != State.REQUESTING
    }

    fun onStop(changingConfigurations: Boolean) {
        if (leaving && !changingConfigurations) onEntry(regularOpen = true)
        leaving = false
    }

    fun onResume() {
        leaving = false
    }

    fun begin(automatic: Boolean, available: Boolean, alreadyDefault: Boolean): Boolean {
        if (state == State.REQUESTING || (automatic && state != State.PENDING)) return false
        state = if (available && !alreadyDefault) State.REQUESTING else State.HANDLED
        return state == State.REQUESTING
    }

    fun onResult() {
        state = State.HANDLED
    }
}
