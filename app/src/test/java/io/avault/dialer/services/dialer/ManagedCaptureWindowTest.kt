package io.avault.dialer.services.dialer

import io.avault.dialer.ui.directAudioTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ManagedCaptureWindowTest {
    private val first = UiCallInfo("first", "First", "", UiCallState.ACTIVE, true, 0L, true, false)
    private val second = first.copy(callId = "second")

    @Test fun callerTitleUsesFormattedNumberOnlyForANumberIdentity() {
        val call = first.copy(displayName = "07700900148", number = "07700900148", displayNumber = "07700 900148")
        assertEquals("07700 900148", call.callerTitle)
        assertEquals("07700900148", call.number)
        assertEquals("Alice", call.copy(displayName = "Alice").callerTitle)
        assertEquals("Private number", first.copy(displayName = "Private number").callerTitle)
    }

    @Test fun audioOutputOnlyTogglesForTheSimplePhoneAndSpeakerPair() {
        val speaker = AudioRouteOption.SPEAKER
        val phone = AudioRouteOption.EARPIECE
        val bluetooth = AudioRouteOption.BLUETOOTH
        val pair = setOf(phone, speaker)
        assertEquals(speaker, directAudioTarget(phone, pair))
        assertEquals(phone, directAudioTarget(speaker, pair))
        assertNull(directAudioTarget(speaker, setOf(speaker)))
        assertNull(directAudioTarget(speaker, pair + bluetooth))
        assertNull(directAudioTarget(bluetooth, pair))
        assertNull(directAudioTarget(bluetooth, setOf(bluetooth, speaker)))
    }

    @Test fun waitingHoldingAndConferencePreventCapture() {
        assertEquals(first, eligibleRecordingCall(listOf(first), false))
        for (state in listOf(UiCallState.RINGING, UiCallState.ACTIVE, UiCallState.CONNECTING, UiCallState.HOLDING)) {
            assertNull(eligibleRecordingCall(listOf(first, second.copy(state = state)), false))
        }
        assertNull(eligibleRecordingCall(listOf(first.copy(conference = true)), false))
        assertNull(eligibleRecordingCall(listOf(first.copy(state = UiCallState.HOLDING)), false))
    }

    @Test fun callerMustBeAloneAndActiveAfterSwap() {
        assertNull(eligibleRecordingCall(listOf(first.copy(state = UiCallState.HOLDING), second), false))
        assertEquals(second, eligibleRecordingCall(listOf(first.copy(state = UiCallState.DISCONNECTED), second), false))
        assertNull(eligibleRecordingCall(listOf(second), true))
        assertNull(eligibleRecordingCall(emptyList(), false))
    }
}
