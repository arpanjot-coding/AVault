package io.avault.dialer.data.dialer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactEditTest {
    private val revision = ContactRevision(3, 7, 11)
    private val draft = DeviceContactDetails(
        contactId = 3, displayName = "Sample", phoneNumbers = emptyList(), email = null,
        note = null, isStarred = false, rawContactId = 7, rawContactVersion = 11,
    )

    @Test
    fun requiresSingleUnchangedRawContact() {
        assertEquals(revision, draft.requireCurrentRevision(3, editableRevision(listOf(revision))))
        assertNull(editableRevision(emptyList()))
        assertNull(editableRevision(listOf(revision, revision.copy(rawId = 9))))
        for (candidate in listOf(null, revision.copy(contactId = 4), revision.copy(rawId = 9), revision.copy(version = 12))) {
            assertTrue(runCatching { draft.requireCurrentRevision(3, candidate) }.exceptionOrNull() is StaleContactEdit)
        }
        assertTrue(runCatching { draft.copy(rawContactVersion = null).requireCurrentRevision(3, revision) }
            .exceptionOrNull() is StaleContactEdit)
        assertTrue(runCatching { draft.requireCurrentRevision(4, revision) }.exceptionOrNull() is StaleContactEdit)
    }

    @Test
    fun absentOrUneditedRowsCannotBeDeletedByASave() {
        assertNull(contactFieldEdit(null, null, null))
        assertNull(contactFieldEdit(null, "other account", ""))
        assertNull(contactFieldEdit(5, "untouched", " untouched "))
        assertEquals(ContactFieldEdit(5, null), contactFieldEdit(5, "remove", ""))
        assertEquals(ContactFieldEdit(5, "changed"), contactFieldEdit(5, "old", "changed"))
        assertEquals(ContactFieldEdit(null, "new"), contactFieldEdit(null, null, "new"))
    }
}
