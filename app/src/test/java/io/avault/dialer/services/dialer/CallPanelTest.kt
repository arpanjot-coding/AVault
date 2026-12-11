package io.avault.dialer.services.dialer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CallPanelTest {
    private val active = UiCallInfo("a", "A", "", UiCallState.ACTIVE, true, 0L, true, false)
    private val held = active.copy(callId = "b", state = UiCallState.HOLDING)
    private val ringing = active.copy(callId = "c", state = UiCallState.RINGING)

    @Test fun activityAndNotificationPreferTheActiveCallRegardlessOfOrder() {
        for (calls in listOf(listOf(active, held), listOf(held, active))) {
            val panel = calls.callPanel()!!
            assertEquals(active, panel.primary)
            assertEquals(held, panel.heldPeer)
            assertTrue(panel.acceptsTone(active.callId, '#'))
            assertFalse(panel.acceptsTone(held.callId, '3'))
        }
    }

    @Test fun ringingAndAccountChoiceTakePriorityOverCallControls() {
        val choosing = active.copy(callId = "d", state = UiCallState.SELECT_ACCOUNT)
        val dialing = choosing.copy(state = UiCallState.DIALING)
        assertEquals(ringing, listOf(choosing, active, ringing).callPanel()!!.primary)
        assertEquals(choosing, listOf(active, choosing).callPanel()!!.primary)
        assertEquals(dialing, listOf(held, dialing).callPanel()!!.primary)
        val waiting = listOf(active, ringing).callPanel()!!
        assertEquals(active, waiting.other)
        assertNull(waiting.heldPeer)
        assertFalse(waiting.acceptsTone(active.callId, '4'))
        assertFalse(waiting.acceptsTone(ringing.callId, '4'))
    }

    @Test fun staleToneCannotMoveToAReplacementCallOrHeldLine() {
        val replacement = active.copy(callId = "replacement")
        assertFalse(listOf(replacement).callPanel()!!.acceptsTone(active.callId, '1'))
        assertFalse(listOf(held).callPanel()!!.acceptsTone(held.callId, '*'))
        assertFalse(listOf(active, replacement).callPanel()!!.acceptsTone(active.callId, '1'))
        val panel = listOf(active).callPanel()!!
        for (digit in "0123456789*#") assertTrue(panel.acceptsTone(active.callId, digit))
        for (digit in "FAB,+;") assertFalse(panel.acceptsTone(active.callId, digit))
    }

    @Test fun teardownHidesTheEndingCallButStillProtectsAttribution() {
        val ending = active.copy(state = UiCallState.DISCONNECTING)
        val next = held.copy(state = UiCallState.ACTIVE)
        assertNull(listOf(ending).callPanel())
        assertEquals(next, listOf(ending, next).callPanel()!!.primary)
        assertNull(eligibleRecordingCall(listOf(ending, next), false))
        val ended = ending.copy(state = UiCallState.DISCONNECTED)
        assertEquals(next, eligibleRecordingCall(listOf(ended, next), false))
        assertNull(listOf(ended).callPanel())
        assertNull(emptyList<UiCallInfo>().callPanel())
    }

    @Test fun mergeRequiresAnExplicitTelecomRelationshipAndUnambiguousPair() {
        assertNull(listOf(active, held).callPanel()!!.merge)
        assertNull(listOf(active.copy(canMergeConference = true), held).callPanel()!!.merge)
        val first = active.copy(conferenceableIds = setOf(held.callId))
        assertEquals(ConferenceMerge("a", "b"), listOf(first, held).callPanel()!!.merge)
        val second = held.copy(conferenceableIds = setOf(active.callId))
        assertEquals(ConferenceMerge("b", "a"), listOf(second, active).callPanel()!!.merge)
        val third = held.copy(callId = "third")
        val ambiguous = listOf(first, held, third).callPanel()!!
        assertNull(ambiguous.heldPeer)
        assertNull(ambiguous.merge)
        assertNull(listOf(first, third).callPanel()!!.merge)
        assertNull(listOf(first, held, ringing).callPanel()!!.merge)
    }

    @Test fun conferenceParticipantNeverDisplacesItsParent() {
        val parent = active.copy(callId = "conference", conference = true, canMergeConference = true)
        val child = active.copy(conference = true, parentCallId = parent.callId)
        val panel = listOf(child, parent).callPanel()!!
        assertEquals(parent, panel.primary)
        assertNull(panel.other)
        assertEquals(ConferenceMerge("conference", null), panel.merge)
        assertNull(eligibleRecordingCall(listOf(parent, child), false))
    }

    @Test fun multipleRingingCallsKeepTheirOriginalOrder() {
        val second = ringing.copy(callId = "d")
        assertEquals(ringing, listOf(active, ringing, second).callPanel()!!.primary)
        assertEquals(ringing, listOf(ringing, second).callPanel()!!.primary)
        assertEquals(second, listOf(second).callPanel()!!.primary)
    }

    @Test fun screeningAllowsPrivateUnknownAndEmergencyCallersThrough() {
        val number = "+447700900124"
        assertEquals(number, screenableNumber(true, true, true, false, number))
        assertNull(screenableNumber(false, true, true, false, number))
        assertNull(screenableNumber(true, false, true, false, number))
        assertNull(screenableNumber(true, true, false, false, number))
        assertNull(screenableNumber(true, true, true, true, number))
        assertNull(screenableNumber(true, true, true, false, null))
        assertNull(screenableNumber(true, true, true, false, "  "))
    }
}
