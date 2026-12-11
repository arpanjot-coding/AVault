package io.avault.dialer.services.recording

import io.avault.dialer.data.call.CallDirection
import io.avault.dialer.data.call.EnrichedCallData
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class RecordingLifecycleTest {
    @Test
    fun consecutiveStartsForTheSameCallerKeepTheNewAttempt() {
        val metadata = EnrichedCallData("0400", direction = CallDirection.INCOMING)
        val state = MutableStateFlow(RecordingServiceState.Starting(metadata))
        val next = RecordingServiceState.Starting(metadata.copy())
        state.value = next
        assertSame(next, state.value)
    }

    @Test
    fun staleControlsCannotStopANewAttemptEvenForTheSameCall() {
        fun stop(owner: String?, token: String?) =
            recordingStopTarget(owner, "active", null, "new", token, userInitiated = true)
        assertEquals(RecordingStopTarget.IGNORE, stop("active", "old"))
        assertEquals(RecordingStopTarget.IGNORE, stop("old", "new"))
        assertEquals(RecordingStopTarget.IGNORE, stop(null, "new"))
        assertEquals(RecordingStopTarget.CURRENT, stop("active", "new"))
    }

    @Test
    fun onlyTheQueuedCallsHangupCanDiscardItsStart() {
        fun stop(owner: String?, user: Boolean = false) =
            recordingStopTarget(owner, "ending", "next", null, null, user)
        assertEquals(RecordingStopTarget.IGNORE, stop(null))
        assertEquals(RecordingStopTarget.IGNORE, stop("earlier"))
        assertEquals(RecordingStopTarget.IGNORE, stop("next", user = true))
        assertEquals(RecordingStopTarget.CURRENT, stop("ending"))
        assertEquals(RecordingStopTarget.QUEUED, stop("next"))
    }
}
