package io.avault.helper.shell.recording

/** A failed worker can request cleanup after its owner has already released the session. */
internal class CaptureSessionSlot<T : Any> {
    private var current: T? = null

    @Synchronized
    fun start(session: T, initialise: (T) -> Unit) {
        check(current == null) { "A recording session is already active or finishing" }
        current = session
        try {
            initialise(session)
        } catch (failure: Throwable) {
            current = null
            throw failure
        }
    }

    @Synchronized
    fun control(action: (T) -> Unit) {
        action(checkNotNull(current) { "No active recording session" })
    }

    @Synchronized
    fun stop(expected: T? = null, release: (T) -> Unit) {
        val session = current ?: return
        if (expected != null && session !== expected) return
        try {
            release(session)
        } finally {
            current = null
        }
    }
}
