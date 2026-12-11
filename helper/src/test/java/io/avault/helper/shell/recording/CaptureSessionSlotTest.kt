package io.avault.helper.shell.recording

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class CaptureSessionSlotTest {
    private val slot = CaptureSessionSlot<Any>()

    @Test fun lateDeathAndWorkerCleanupCannotReleaseTheNextCall() {
        val first = Any()
        val second = Any()
        val released = mutableListOf<Any>()
        slot.start(first) {}
        slot.stop(first) { released.add(it) }
        slot.start(second) {}
        slot.stop(first) { released.add(it) }
        slot.control { assertSame(second, it) }
        slot.stop { released.add(it) }
        slot.stop(second) { released.add(it) }
        assertEquals(listOf(first, second), released)
    }

    @Test fun admissionRemainsClosedUntilReleaseFinishes() {
        val owner = Any()
        slot.start(owner) {}
        assertTrue(runCatching { slot.start(Any()) {} }.exceptionOrNull() is IllegalStateException)
        slot.stop(owner) {
            assertTrue(runCatching { slot.start(Any()) {} }.exceptionOrNull() is IllegalStateException)
        }
        slot.start(Any()) {}
    }

    @Test fun failedInitialisationAndControlErrorsAreReportedToTheCaller() {
        val deadOwner = Any()
        assertTrue(runCatching { slot.start(deadOwner) { error("Owner died") } }.isFailure)
        assertTrue(runCatching { slot.control {} }.exceptionOrNull() is IllegalStateException)
        slot.start(Any()) {}
        assertTrue(runCatching { slot.control { error("Pause failed") } }.isFailure)
    }
}
