package io.avault.dialer.onboarding

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultPhonePromptTest {
    private val prompt = DefaultPhonePrompt()
    private fun DefaultPhonePrompt.open() = begin(automatic = true, available = true, alreadyDefault = false)

    @Test fun decliningDoesNotLoopButReturningHomeRearmsTheRequest() {
        assertTrue(prompt.open())
        prompt.onUserLeaveHint()
        prompt.onStop(changingConfigurations = false)
        prompt.onResume()
        assertFalse(prompt.open())
        prompt.onResult()
        assertFalse(prompt.open())
        prompt.onUserLeaveHint()
        prompt.onStop(changingConfigurations = false)
        prompt.onResume()
        assertTrue(prompt.open())
    }

    @Test fun aPermissionPopupIsNotANewVisit() {
        assertTrue(prompt.open())
        prompt.onResult()
        prompt.onUserLeaveHint()
        prompt.onResume()
        assertFalse(prompt.open())
        // A subsequent interruption such as an incoming call isn't a user departure either.
        prompt.onStop(changingConfigurations = false)
        prompt.onResume()
        assertFalse(prompt.open())
    }

    @Test fun changingConfigurationWhilePausedDoesNotCountAsLeaving() {
        assertTrue(prompt.open())
        prompt.onResult()
        prompt.onUserLeaveHint()
        prompt.onStop(changingConfigurations = true)
        prompt.onResume()
        assertFalse(prompt.open())
    }

    @Test fun noPromptWhenAlreadyDefaultOrWhenPhoneRoleIsUnavailable() {
        assertFalse(prompt.begin(automatic = true, available = true, alreadyDefault = true))
        prompt.onEntry(regularOpen = true)
        assertFalse(prompt.begin(automatic = true, available = false, alreadyDefault = false))
        prompt.onEntry(regularOpen = true)
        assertTrue(prompt.open())
    }

    @Test fun externalDialRequestsBypassThePickerForThatVisit() {
        prompt.onEntry(regularOpen = false)
        assertFalse(prompt.open())
        prompt.onEntry(regularOpen = true)
        assertTrue(prompt.open())
    }

    @Test fun manualRequestInSetupConsumesTheAutomaticRequestAndCanBeRetried() {
        assertTrue(prompt.begin(automatic = false, available = true, alreadyDefault = false))
        assertFalse(prompt.begin(automatic = false, available = true, alreadyDefault = false))
        prompt.onResult()
        assertFalse(prompt.open())
        assertTrue(prompt.begin(automatic = false, available = true, alreadyDefault = false))
    }

    @Test fun recreationDoesNotReopenAnOutstandingOrDeclinedRequest() {
        assertTrue(prompt.open())
        val restored = DefaultPhonePrompt(prompt.state)
        assertFalse(restored.open())
        restored.onResult()
        assertFalse(DefaultPhonePrompt(restored.state).open())
    }
}
