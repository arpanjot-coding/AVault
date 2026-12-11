package io.avault.dialer.onboarding

import io.avault.dialer.services.recording.backend.HelperAvailability
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingStatusTest {
    private val diallerOnly = OnboardingStatus(
        disclaimerAccepted = true,
        isDefaultDialer = false,
        recordAudioGranted = false,
        contactsGranted = false,
        callLogGranted = false,
        callPhoneGranted = false,
        notificationsGranted = false,
        batteryExempted = false,
        helperAvailability = HelperAvailability.NOT_INSTALLED,
        helperInstalled = false,
    )

    @Test fun privacyAlwaysComesFirst() {
        val fresh = diallerOnly.copy(disclaimerAccepted = false, recordAudioGranted = true)
        assertFalse(fresh.minimumSetupMet)
        assertFalse(fresh.shouldBypassSetup)
        assertFalse(fresh.canConfigureRecording)
        assertEquals(0, fresh.initialStep(reopenGuide = true))
    }

    @Test fun skippingMicrophoneDoesNotTrapTheUserInSetup() {
        val pending = diallerOnly.copy(setupPending = true)
        assertTrue(pending.minimumSetupMet)
        assertFalse(pending.shouldBypassSetup)
        assertEquals(1, pending.initialStep(reopenGuide = false))
        assertTrue(diallerOnly.shouldBypassSetup)
        assertFalse(diallerOnly.canConfigureRecording)
        assertEquals(1, diallerOnly.initialStep(reopenGuide = true))
    }

    @Test fun helperRequiresMicrophoneAndNeverClaimsAnUninstalledHelperIsConnected() {
        val granted = diallerOnly.copy(recordAudioGranted = true, helperAvailability = HelperAvailability.ENGINE_READY)
        assertTrue(granted.canConfigureRecording)
        assertEquals(2, granted.initialStep(reopenGuide = true))
        assertEquals(2, granted.copy(setupPending = true).initialStep(reopenGuide = false))
        assertFalse(granted.isHelperConnected)
        assertTrue(granted.copy(helperInstalled = true).isHelperConnected)
    }
}
