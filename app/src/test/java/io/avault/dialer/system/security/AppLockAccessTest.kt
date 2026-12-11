package io.avault.dialer.system.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLockAccessTest {
    @Test
    fun pauseDiscardsPinButAllowsTheSystemCredentialReturn() {
        val window = AuthenticationWindow()
        val pin = window.pinGeneration
        val device = window.beginDevicePrompt()
        window.pause()
        assertFalse(pin == window.pinGeneration)
        assertEquals(device, window.deviceGeneration)
    }

    @Test
    fun onlyMostRecentPromptSurvivesAndRelockInvalidatesBothPaths() {
        val window = AuthenticationWindow()
        val old = window.beginDevicePrompt()
        val latest = window.beginDevicePrompt()
        assertFalse(old == window.deviceGeneration)
        val pin = window.pinGeneration
        window.invalidate()
        assertFalse(latest == window.deviceGeneration)
        assertFalse(pin == window.pinGeneration)
    }

    @Test
    fun failedAttemptBudgetHasTwoBoundedSteps() {
        assertEquals(0L, pinLockoutMillis(4))
        assertEquals(30_000L, pinLockoutMillis(5))
        assertEquals(30_000L, pinLockoutMillis(7))
        assertEquals(60_000L, pinLockoutMillis(8))
        assertEquals(60_000L, pinLockoutMillis(Int.MAX_VALUE))
    }

    @Test
    fun coldLaunchAndRecreatedPickerRequireActualAuthentication() {
        assertFalse(vaultAccessAllowed(lockEnabled = true, authenticated = false))
        assertFalse(foregroundAccessAllowed(true, false, null, 60))
        assertFalse(foregroundAccessAllowed(true, false, 1, 60))
        assertTrue(vaultAccessAllowed(true, true))
        assertTrue(vaultAccessAllowed(false, false))
    }

    @Test
    fun foregroundTimeoutExpiresAtTheBoundary() {
        assertTrue(foregroundAccessAllowed(true, true, null, 0))
        assertFalse(foregroundAccessAllowed(true, true, 0, 0))
        assertTrue(foregroundAccessAllowed(true, true, 59_999, 60))
        assertFalse(foregroundAccessAllowed(true, true, 60_000, 60))
        assertTrue(foregroundAccessAllowed(false, false, 60_000, 0))
    }
}
