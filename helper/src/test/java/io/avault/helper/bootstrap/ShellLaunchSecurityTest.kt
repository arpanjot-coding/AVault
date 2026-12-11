/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.bootstrap

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ShellLaunchSecurityTest {

    private fun consume(candidate: String?, nowMs: Long) =
        ShellLaunchSecurity.acceptLaunch(candidate, nowMs) != null

    @Before
    fun setUp() {
        ShellLaunchSecurity.revokeAll()
    }

    @Test
    fun deadlineIncludesDeepSleepAndRejectsTheExactLastMillisecond() {
        val issued = 50_000L
        val manual = ShellLaunchSecurity.issueManualAdbSecret(nowMs = issued)
        val internal = ShellLaunchSecurity.issueInternalSecret(nowMs = issued)
        assertTrue(ShellLaunchSecurity.isPending(internal, issued + 59_999L))
        assertFalse(consume(internal, issued + 60_000L))
        // No calls to Helper run during sleep. Elapsed time still advances.
        assertTrue(ShellLaunchSecurity.isPending(manual, issued + 899_999L))
        assertFalse(consume(manual, issued + 900_000L))
        assertFalse(ShellLaunchSecurity.isPending(manual, issued + 900_001L))
    }

    @Test
    fun internalLaunchCannotMasqueradeAsAComputerCommand() {
        val manual = ShellLaunchSecurity.issueManualAdbSecret(nowMs = 100L)
        for (mode in listOf(HelperActivationMode.USB_ADB, HelperActivationMode.NONE)) {
            assertTrue(runCatching { ShellLaunchSecurity.issueInternalSecret(mode, nowMs = 101L) }.isFailure)
        }
        assertEquals(HelperActivationMode.USB_ADB, ShellLaunchSecurity.acceptLaunch(manual, 102L))
    }

    @Test
    fun consumeSecret_acceptsValidOnceAndRejectsReplay() {
        val token = ShellLaunchSecurity.issueInternalSecret(ttlMs = 30_000L, nowMs = 1_000L)
        assertEquals(64, token.length)
        assertTrue(consume(token, nowMs = 5_000L))
        assertFalse(consume(token, nowMs = 5_001L))
    }

    @Test
    fun consumeSecret_rejectsExpiredAndWrongTokens() {
        val token = ShellLaunchSecurity.issueInternalSecret(ttlMs = 5_000L, nowMs = 10_000L)
        assertFalse(consume("wrong-token", nowMs = 11_000L))
        assertFalse(consume(token, nowMs = 20_000L))
    }

    @Test
    fun issueTokens_areDistinctAcrossLaunches() {
        val first = ShellLaunchSecurity.issueInternalSecret(nowMs = 1_000L)
        val second = ShellLaunchSecurity.issueManualAdbSecret(nowMs = 1_000L)
        assertNotEquals(first, second)
        assertTrue(consume(first, nowMs = 2_000L))
        assertFalse(consume(second, nowMs = 2_000L))
    }

    @Test
    fun issueTokens_evictsOldestExpiringWhenExceedingMaxPendingTokens() {
        val earliest = ShellLaunchSecurity.issueInternalSecret(ttlMs = 5_000L, nowMs = 1_000L)
        val remaining = (1..5).map { idx ->
            ShellLaunchSecurity.issueInternalSecret(ttlMs = 10_000L + idx * 1_000L, nowMs = 1_000L)
        }
        val seventh = ShellLaunchSecurity.issueManualAdbSecret(ttlMs = 30_000L, nowMs = 2_000L)

        assertFalse(consume(earliest, nowMs = 2_000L))
        for (token in remaining) {
            assertTrue(ShellLaunchSecurity.isPending(token, nowMs = 2_000L))
        }
        assertTrue(consume(seventh, nowMs = 2_000L))
    }

    @Test
    fun issueTokens_prunesExpiredBeforeAddingAndRejectsNullOrBlank() {
        val expiredTokens = (1..6).map {
            ShellLaunchSecurity.issueInternalSecret(ttlMs = 5_000L, nowMs = 1_000L)
        }
        val fresh = ShellLaunchSecurity.issueInternalSecret(ttlMs = 10L, nowMs = 10_000L)

        assertFalse(consume(null, nowMs = 10_500L))
        assertFalse(consume("   ", nowMs = 10_500L))
        for (expired in expiredTokens) {
            assertFalse(consume(expired, nowMs = 10_500L))
        }
        // TTL is clamped to at least 1_000ms so fresh token remains valid at +900ms.
        assertTrue(consume(fresh, nowMs = 10_900L))
    }

    @Test
    fun regeneratingManualCommandInvalidatesThePreviousOneEvenBeforeExpiry() {
        val previous = ShellLaunchSecurity.issueManualAdbSecret(nowMs = 200L)
        val replacement = ShellLaunchSecurity.issueManualAdbSecret(nowMs = 201L)
        assertFalse(consume(previous, nowMs = 202L))
        assertEquals(HelperActivationMode.USB_ADB, ShellLaunchSecurity.acceptLaunch(replacement, 202L))
    }

    @Test
    fun cancelledInternalLaunchCannotAttachAfterTimeout() {
        val token = ShellLaunchSecurity.issueInternalSecret(nowMs = 200L)
        val manual = ShellLaunchSecurity.issueManualAdbSecret(nowMs = 201L)
        assertTrue(ShellLaunchSecurity.isPending(token, 202L))
        ShellLaunchSecurity.revoke(token)
        assertFalse(consume(token, nowMs = 203L))
        assertTrue(consume(manual, nowMs = 203L))
    }

    @Test
    fun successfulLaunchInvalidatesCompetingCommandsAndPreservesItsOwnMode() {
        val root = ShellLaunchSecurity.issueInternalSecret(HelperActivationMode.ROOT, nowMs = 100L)
        val wireless = ShellLaunchSecurity.issueInternalSecret(nowMs = 101L)
        assertEquals(HelperActivationMode.ROOT, ShellLaunchSecurity.acceptLaunch(root, 102L))
        assertFalse(consume(wireless, nowMs = 103L))
    }
}
