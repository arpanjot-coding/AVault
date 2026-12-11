/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.ipc

import io.avault.helper.bootstrap.HelperActivationMode
import io.avault.helper.bootstrap.ShellLaunchSecurity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class HelperBinderRegistryTest {

    @Test
    fun stopRevokesOutstandingCommandsIncludingAPreviouslyCheckedCandidate() {
        val command = ShellLaunchSecurity.issueManualAdbSecret(nowMs = 100L)
        val internal = ShellLaunchSecurity.issueInternalSecret(nowMs = 100L)
        assertEquals(true, ShellLaunchSecurity.isPending(command, nowMs = 101L))
        HelperBinderRegistry.revokeLaunchesAndGetService()
        assertFalse(ShellLaunchSecurity.isPending(command, nowMs = 101L))
        assertFalse(ShellLaunchSecurity.isPending(internal, nowMs = 101L))
        val snapshot = HelperBinderRegistry.snapshot.value
        assertFalse(snapshot.running)
        assertEquals(HelperActivationMode.NONE, snapshot.activationMode)
    }

    @Test
    fun failedSecondStartDoesNotStealTheFirstOwnersDeathNotification() {
        val slot = ShellCaptureOwnership<Any, Any>()
        val shell = Any()
        val owner = Any()
        slot.reserve(shell, owner) { true }
        assertEquals(true, runCatching { slot.reserve(shell, Any()) { true } }.isFailure)
        assertEquals(owner, slot.remove(shell))
        assertEquals(null, slot.remove(shell))
    }

    @Test
    fun lateCleanupCannotForgetTheReplacementOwnerOrEngine() {
        val slot = ShellCaptureOwnership<Any, Any>()
        val shell = Any()
        val old = Any()
        val replacement = Any()
        slot.reserve(shell, old) { true }
        slot.reserve(shell, replacement) { false }
        assertEquals(null, slot.remove(shell, old))
        assertEquals(null, slot.remove(Any()))
        assertEquals(replacement, slot.remove(shell))
    }
}
