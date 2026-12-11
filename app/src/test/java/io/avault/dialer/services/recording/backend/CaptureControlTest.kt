package io.avault.dialer.services.recording.backend

import io.avault.bridge.model.RecordingFailure
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CaptureControlTest {
    @Test
    fun lateFailureControlsAndRepeatedReleaseCannotAffectAnotherRecording() {
        var failures = 0
        var stops = 0
        val control = CaptureControl { failures++ }
        control.release { stops++ }
        control.release { stops++ }
        control.fail(RecordingFailure.ENGINE_UNAVAILABLE)
        assertTrue(runCatching { control.control { error("Command reached the next session") } }
            .exceptionOrNull()?.message == "Helper recording already ended")
        assertEquals(1, stops)
        assertEquals(0, failures)
    }

    @Test
    fun disconnectAndReportedFailureNotifyOnceAndStillPermitCleanup() {
        val failures = mutableListOf<RecordingFailure>()
        val control = CaptureControl { failures.add(it) }
        control.fail(RecordingFailure.ENGINE_UNAVAILABLE)
        control.fail(RecordingFailure.CAPTURE_START_FAILED)
        var stops = 0
        control.release { stops++ }
        assertEquals(listOf(RecordingFailure.ENGINE_UNAVAILABLE), failures)
        assertEquals(1, stops)
    }

    @Test
    fun throwingStopCannotBeRepeatedAgainstANewerOwner() {
        val control = CaptureControl {}
        assertTrue(runCatching { control.release { error("offline") } }.isFailure)
        control.release { error("duplicate stop") }
    }
}
