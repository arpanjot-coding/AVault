/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.voip

import io.avault.bridge.model.VoipCallEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VoipCallTrackerTest {

    private fun sampleEvent(id: String, active: Boolean) = VoipCallEvent(
        eventId = id,
        packageName = "org.telegram.messenger",
        callerName = "Caller $id",
        rawHandle = "12345",
        isIncoming = true,
        isVoipAudio = true,
        isActive = active,
        timestampMs = 1_000L,
    )

    @Test
    fun endingSecondaryCallPreservesPrimaryActiveCall() {
        val tracker = VoipCallTracker()
        val callA = sampleEvent("call-a", active = true)
        val callB = sampleEvent("call-b", active = true)

        assertEquals(callA, tracker.onEvent(callA))
        assertEquals(callB, tracker.onEvent(callB))
        assertEquals(listOf(callA, callB), tracker.activeEvents())

        // Ending Call B must keep Call A active rather than clobbering state to inactive.
        val remaining = tracker.onEvent(callB.copy(isActive = false))
        assertEquals(callA, remaining)
        assertTrue(tracker.hasActiveCall())
        assertEquals(listOf(callA), tracker.activeEvents())

        val afterAllEnded = tracker.onEvent(callA.copy(isActive = false))
        assertNull(afterAllEnded)
        assertFalse(tracker.hasActiveCall())
        assertTrue(tracker.activeEvents().isEmpty())
    }
}
