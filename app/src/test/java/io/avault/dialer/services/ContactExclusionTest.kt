package io.avault.dialer.services

import io.avault.dialer.data.AppPreferences.IgnoreContactsMode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactExclusionTest {
    private val number = "07700900148"
    private val selected = setOf("excluded")

    @Test fun inactiveRulesDoNotReadContacts() {
        assertFalse(shouldSkipForContactRule(number, IgnoreContactsMode.NONE, selected) { error("Unexpected lookup") })
        assertFalse(shouldSkipForContactRule(number, IgnoreContactsMode.SELECTED, emptySet()) { error("Unexpected lookup") })
    }

    @Test fun unavailableContactsOrWithheldIdentityLeaveAutomaticRecordingOff() {
        for (mode in listOf(IgnoreContactsMode.ALL, IgnoreContactsMode.SELECTED)) {
            assertTrue(shouldSkipForContactRule(number, mode, selected) { null })
            assertTrue(shouldSkipForContactRule("", mode, selected) { error("Unexpected lookup") })
        }
    }

    @Test fun aCompletedLookupWithNoMatchAllowsAnUnsavedNumber() {
        for (mode in listOf(IgnoreContactsMode.ALL, IgnoreContactsMode.SELECTED)) {
            assertFalse(shouldSkipForContactRule(number, mode, selected) { emptyList() })
        }
    }

    @Test fun aSharedNumberIsExcludedIfAnyContactMatchesOrLacksAKey() {
        assertTrue(shouldSkipForContactRule(number, IgnoreContactsMode.SELECTED, selected) { listOf("friend", "excluded") })
        assertTrue(shouldSkipForContactRule(number, IgnoreContactsMode.SELECTED, selected) { listOf("friend", null) })
        assertFalse(shouldSkipForContactRule(number, IgnoreContactsMode.SELECTED, selected) { listOf("friend") })
        assertTrue(shouldSkipForContactRule(number, IgnoreContactsMode.ALL, emptySet()) { listOf("friend") })
    }
}
