package io.avault.dialer.services.recording.backend

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HelperConnectionNotificationTest {
    @Test
    fun checkingAndReconnectingKeepTheLastNotice() {
        listOf(HelperAvailability.UNKNOWN, HelperAvailability.CONNECTING).forEach { status ->
            assertNull(showHelperConnectionWarning(status, preferred = true, hasConnectedBefore = true))
        }
    }

    @Test
    fun lostEngineAndUntrustedHelperShowTheNotice() {
        listOf(HelperAvailability.INSTALLED_IDLE, HelperAvailability.UNTRUSTED_SIGNATURE).forEach { status ->
            assertEquals(true, showHelperConnectionWarning(status, preferred = true, hasConnectedBefore = false))
        }
    }

    @Test
    fun removingPreviouslyConnectedHelperShowsTheNotice() {
        listOf(false, true).forEach { previousConnection ->
            assertEquals(previousConnection, showHelperConnectionWarning(
                HelperAvailability.NOT_INSTALLED, preferred = true, hasConnectedBefore = previousConnection,
            ))
        }
    }

    @Test
    fun reconnectingAndSwitchingOffTheHelperClearTheNotice() {
        assertEquals(false, showHelperConnectionWarning(
            HelperAvailability.ENGINE_READY, preferred = true, hasConnectedBefore = true,
        ))
        HelperAvailability.entries.forEach { status ->
            assertEquals(false, showHelperConnectionWarning(status, preferred = false, hasConnectedBefore = true))
        }
    }
}
