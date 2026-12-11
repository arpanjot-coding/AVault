/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.ui

import io.avault.helper.bootstrap.HelperActivationMode
import io.avault.helper.bootstrap.ShellLaunchSecurity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ComputerSetupSessionTest {
    private var elapsedMs = 100L
    private var allowed = true
    private val session = ComputerSetupSession(
        build = { it },
        canLaunch = { allowed },
        clock = { elapsedMs },
    )
    private val displayed get() = requireNotNull(session.command.value).text

    @Before
    fun open() {
        ShellLaunchSecurity.revokeAll()
        session.open()
    }

    @After
    fun clear() = ShellLaunchSecurity.revokeAll()

    @Test
    fun copyAtExpiryIssuesAndCopiesOnlyAFreshCommand() {
        val old = displayed
        elapsedMs += 900_000L
        var clipboard: String? = null
        session.copy(old) { clipboard = it; true }
        assertNotEquals(old, clipboard)
        assertEquals(displayed, clipboard)
        assertEquals(CommandFeedback.COPIED, session.command.value?.feedback)
        assertFalse(ShellLaunchSecurity.isPending(old, elapsedMs))
        assertEquals(HelperActivationMode.USB_ADB, ShellLaunchSecurity.acceptLaunch(clipboard, elapsedMs))
    }

    @Test
    fun returningFromSleepRefreshesExpiredCommandAndClearsCopiedMessage() {
        val old = displayed
        session.copy(old) { true }
        elapsedMs += 899_999L
        session.ensureFresh()
        assertEquals(old, displayed)
        elapsedMs += 60_000L
        session.ensureFresh()
        assertNotEquals(old, displayed)
        assertEquals(CommandFeedback.REFRESHED, session.command.value?.feedback)
        session.copy(old) { error("stale click") }
        assertTrue(ShellLaunchSecurity.isPending(displayed, elapsedMs))
    }

    @Test
    fun closingACommandAfterFailedCopyRevokesOnlyThatCommand() {
        val wireless = ShellLaunchSecurity.issueInternalSecret(nowMs = elapsedMs)
        val old = displayed
        session.copy(old) { false }
        assertEquals(CommandFeedback.COPY_FAILED, session.command.value?.feedback)
        session.dismiss()
        assertNull(session.command.value)
        session.copy(old) { error("dismissed click") }
        session.ensureFresh()
        assertNull(session.command.value)
        assertFalse(ShellLaunchSecurity.isPending(old, elapsedMs))
        assertEquals(HelperActivationMode.WIRELESS_ADB, ShellLaunchSecurity.acceptLaunch(wireless, elapsedMs))
    }

    @Test
    fun copiedCommandCanBeTransferredAfterDismissalUntilReplaced() {
        val old = displayed
        session.copy(old) { true }
        session.dismiss()
        assertTrue(ShellLaunchSecurity.isPending(old, elapsedMs))
        session.open()
        assertFalse(ShellLaunchSecurity.isPending(old, elapsedMs))
        assertNotEquals(old, displayed)
    }

    @Test
    fun staleWindowCannotOverwriteANewerCommandAfterSleep() {
        elapsedMs += 600_000L
        val newer = ShellLaunchSecurity.issueManualAdbSecret(nowMs = elapsedMs)
        elapsedMs += 300_000L
        session.ensureFresh()
        assertNull(session.command.value)
        assertTrue(ShellLaunchSecurity.isPending(newer, elapsedMs))
    }

    @Test
    fun stoppedOrConnectedEngineCannotCopyOrReissueACommand() {
        val old = displayed
        ShellLaunchSecurity.revokeAll()
        elapsedMs += 900_000L
        session.copy(old) { error("revoked click") }
        assertNull(session.command.value)
        session.open()
        allowed = false
        elapsedMs += 900_000L
        session.copy(displayed) { error("running engine") }
        assertNull(session.command.value)
        session.open()
        assertNull(session.command.value)
    }
}
