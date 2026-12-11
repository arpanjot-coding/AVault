/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.ipc

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HelperBinderSecurityTest {

    @Test
    fun isPrivilegedShellUid_acceptsOnlyRootAndShell() {
        assertTrue(HelperBinderProvider.isPrivilegedShellUid(0))
        assertTrue(HelperBinderProvider.isPrivilegedShellUid(2000))
        assertFalse(HelperBinderProvider.isPrivilegedShellUid(10001))
        assertFalse(HelperBinderProvider.isPrivilegedShellUid(1000))
        assertFalse(HelperBinderProvider.isPrivilegedShellUid(-1))
    }
}
