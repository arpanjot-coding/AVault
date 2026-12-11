package io.avault.dialer.system.permissions

import org.junit.Assert.assertEquals
import org.junit.Test

class PermissionPlanTest {
    private val group = listOf("read", "write")

    private fun plan(
        denied: Set<String> = emptySet(),
        granted: Set<String> = emptySet(),
        retry: Set<String> = emptySet(),
    ) = permissionPlan(group, denied, granted::contains, retry::contains)

    @Test fun firstAskAndRetryableDenialRequestAndroidDialog() {
        assertEquals(PermissionPlan(group, false), plan())
        assertEquals(PermissionPlan(group, false), plan(denied = group.toSet(), retry = group.toSet()))
    }

    @Test fun aBlockedGrantUsesSettingsOnlyAfterOtherMissingGrantsAreOffered() {
        assertEquals(PermissionPlan(listOf("write"), false), plan(denied = setOf("read")))
        assertEquals(PermissionPlan(emptyList(), true), plan(denied = setOf("read"), granted = setOf("write")))
        assertEquals(PermissionPlan(emptyList(), true), plan(denied = group.toSet()))
    }

    @Test fun liveGrantsOverrideStoredDenialsAfterReturningFromSettings() {
        assertEquals(PermissionPlan(emptyList(), false), plan(denied = group.toSet(), granted = group.toSet()))
        assertEquals(PermissionPlan(listOf("write"), false), plan(granted = setOf("read")))
    }
}
