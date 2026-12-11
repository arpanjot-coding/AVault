/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.data.dialer

import com.google.i18n.phonenumbers.PhoneNumberUtil
import io.avault.dialer.data.call.CallLogEntry
import io.avault.dialer.utils.PhoneNumberManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ContactsAndHistoryTest {
    private val util = PhoneNumberUtil.getInstance()
    private val us: (String) -> String? = { PhoneNumberManager.screeningNumber(it, "US", util) }
    private val gb: (String) -> String? = { PhoneNumberManager.screeningNumber(it, "GB", util) }

    @Test
    fun sameNationalDigitsInDifferentCountriesRemainDistinct() {
        val uk = "+44 7700 900148"
        val other = "+1 770 090 0148"
        val saved = SystemContactsRepository.sanitizePhoneInputs(
            listOf(uk, other, "07700 900148", "07700 900148,12", "07700 900148,13"), gb,
        )
        assertEquals(listOf(uk, other, "07700 900148,12", "07700 900148,13"), saved)
        val first = DeviceContact(1L, "1", "UK", uk, listOf(uk), null, false)
        val second = DeviceContact(2L, "2", "Other", other, listOf(other), null, false)
        val index = ContactNumberIndex(listOf(first, second), gb)
        assertEquals(second, index.find(other, null))
        assertEquals(first, index.find("07700900148", null))
        val call = SystemRecentCall("11", other, "UK", 0L, 10L, RecentCallType.INCOMING, null)
        val recents = listOf(JoinedRecentCall(call, null))
        assertEquals(emptyList<JoinedRecentCall>(), SystemContactsRepository.filterCallHistoryForContact(first, recents, gb))
        assertEquals(recents, SystemContactsRepository.filterCallHistoryForContact(second, recents, gb))
    }

    @Test
    fun liveNamesAndFormattedNumbersAreSearchableWithoutGuessingDuplicateIdentities() {
        val number = "+44 (20) 7946-0123"
        val first = DeviceContact(1L, "1", "New name", number, listOf(number), null, false)
        val contacts = listOf(first)
        val index = ContactNumberIndex(contacts, gb)
        val call = SystemRecentCall("11", "020 7946 0123", "Old name", 0L, 10L, RecentCallType.INCOMING, null)
        val recents = listOf(JoinedRecentCall(call, null))
        assertEquals(contacts, index.filterContacts(contacts, "02079460123"))
        assertEquals(contacts, index.filterContacts(contacts, "794601"))
        assertEquals(recents, index.filterRecents(recents, "new name"))
        assertEquals(recents, index.filterRecents(recents, "7946-01"))
        assertEquals(emptyList<DeviceContact>(), index.filterContacts(contacts, "unknown123"))
        val ambiguous = ContactNumberIndex(contacts + first.copy(id = 2L), gb)
        assertNull(ambiguous.find(number, first.displayName))
        assertNull(ambiguous.find("", first.displayName))
    }

    @Test
    fun sanitizePhoneInputs_deduplicatesFormattedVariants() {
        val cleaned = SystemContactsRepository.sanitizePhoneInputs(
            listOf("  +1 (202) 555-0142 ", "", "2025550142", "+44 20 7946 0958"), us,
        )
        assertEquals(listOf("+1 (202) 555-0142", "+44 20 7946 0958"), cleaned)
    }

    @Test
    fun findMatchingContact_matchesByCountryAwareNumberOrCachedName() {
        val contacts = listOf(
            DeviceContact(
                id = 1L,
                lookupKey = "k1",
                displayName = "Alice Mercer",
                primaryPhone = "+1 202-555-0142",
                phoneNumbers = listOf("+1 202-555-0142", "555-9999"),
                photoUri = null,
                isStarred = true,
            ),
            DeviceContact(
                id = 2L,
                lookupKey = "k2",
                displayName = "Bob Chen",
                primaryPhone = null,
                phoneNumbers = emptyList(),
                photoUri = null,
                isStarred = false,
            ),
        )

        val index = ContactNumberIndex(contacts, us)
        val matchedByPhone = index.find(
            number = "2025550142",
            cachedName = null,
        )
        assertNotNull(matchedByPhone)
        assertEquals(1L, matchedByPhone?.id)

        val matchedByName = index.find(
            number = "",
            cachedName = "bob chen",
        )
        assertNotNull(matchedByName)
        assertEquals(2L, matchedByName?.id)

        val noMatch = index.find(
            number = "3125550000",
            cachedName = "Alice Mercer",
        )
        assertNull(noMatch)

        val appCallMatch = index.find(
            number = "3125550000",
            cachedName = "Alice Mercer",
            isAppCall = true,
        )
        assertEquals(1L, appCallMatch?.id)

        val namedHandleMatch = index.find(
            number = "bob123@example.test",
            cachedName = "Bob Chen",
        )
        assertEquals(2L, namedHandleMatch?.id)
    }

    @Test
    fun filterCallHistoryForContact_excludesAppRecordingsEvenWhenNamesMatch() {
        val alice = DeviceContact(
            id = 1L,
            lookupKey = "k1",
            displayName = "Alice Mercer",
            primaryPhone = "+12025550142",
            phoneNumbers = listOf("+12025550142"),
            photoUri = null,
            isStarred = false,
        )
        val recents = listOf(
            JoinedRecentCall(
                call = SystemRecentCall(
                    id = "10",
                    number = "(202) 555-0142",
                    cachedName = "Alice Mercer",
                    timestampMs = 2000L,
                    durationSeconds = 45L,
                    type = RecentCallType.INCOMING,
                    photoUri = null,
                ),
                linkedRecording = null,
            ),
            JoinedRecentCall(
                call = SystemRecentCall(
                    id = "voip_digits",
                    number = "alice_1992@sip.example",
                    cachedName = "Alice Mercer",
                    timestampMs = 3000L,
                    durationSeconds = 90L,
                    type = RecentCallType.OUTGOING,
                    photoUri = null,
                    isVoip = true,
                ),
                linkedRecording = CallLogEntry(
                    id = "voip_1",
                    contactName = "Alice Mercer",
                    phoneNumberOrSource = "alice_1992@sip.example",
                    appType = "WhatsApp",
                    timestamp = 3000L,
                    durationSeconds = 90L,
                    filePath = "/tmp/a.vault",
                    fileSize = 512L,
                    callDirection = "OUTGOING",
                    audioRoute = "Speaker",
                ),
            ),
            JoinedRecentCall(
                call = SystemRecentCall(
                    id = "11",
                    number = "+13125550199",
                    cachedName = "Alice Mercer",
                    timestampMs = 4000L,
                    durationSeconds = 12L,
                    type = RecentCallType.MISSED,
                    photoUri = null,
                    isVoip = false,
                ),
                linkedRecording = null,
            ),
        )

        val history = SystemContactsRepository.filterCallHistoryForContact(alice, recents, us)
        assertEquals(listOf("10"), history.map { it.call.id })
    }

    @Test
    fun deviceContactDetails_preservesBackwardsCompatibleDefaultsForRowIds() {
        val details = DeviceContactDetails(
            contactId = 7L,
            displayName = "Alice",
            phoneNumbers = listOf("5550100"),
            email = "alice@example.com",
            note = "Notes",
            isStarred = true,
        )
        assertNull(details.rawContactId)
        assertNull(details.structuredNameRowId)
        assertNull(details.emailRowId)
        assertNull(details.noteRowId)
        assertEquals(emptyList<ContactDataRow>(), details.phoneEntries)
    }
}
