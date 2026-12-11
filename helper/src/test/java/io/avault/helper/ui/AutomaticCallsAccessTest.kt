package io.avault.helper.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AutomaticCallsAccessTest {
    @Test fun enablingRequiresDetectionAndAnExplicitGrant() {
        assertFalse(canChangeAutomaticCalls(false, true, null))
        assertFalse(canChangeAutomaticCalls(false, true, false))
        assertFalse(canChangeAutomaticCalls(false, false, true))
        assertTrue(canChangeAutomaticCalls(false, true, true))
    }

    @Test fun losingAccessDoesNotBlockOptOut() {
        for (access in listOf(null, false, true)) {
            assertTrue(canChangeAutomaticCalls(true, true, access))
        }
    }
}
