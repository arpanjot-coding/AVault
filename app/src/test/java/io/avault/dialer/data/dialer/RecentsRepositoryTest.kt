/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.data.dialer

import io.avault.dialer.data.call.CallLogEntry
import io.avault.dialer.utils.PhoneNumberManager
import com.google.i18n.phonenumbers.PhoneNumberUtil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecentsRepositoryTest {
    private val numbers = PhoneNumberUtil.getInstance()

    private fun join(calls: List<SystemRecentCall>, recordings: List<CallLogEntry>) =
        RecentsRepository.joinCallsWithRecordings(calls, recordings, "US") { raw, region ->
            PhoneNumberManager.screeningNumber(raw, region, numbers)
        }

    @Test
    fun newestRowDoesNotTakeAnEarlierCallsRecording() {
        val time = 1_750_000_000_000L
        val earlier = SystemRecentCall("earlier", "+12025550142", null, time, 20, RecentCallType.INCOMING, null)
        val later = earlier.copy(id = "later", timestampMs = time + 45_000)
        val recording = CallLogEntry(
            contactName = "Test caller", phoneNumberOrSource = earlier.number, appType = "Cellular",
            timestamp = time + 5_000, durationSeconds = 15, filePath = "/tmp/test.vault", fileSize = 100,
        )
        val result = join(listOf(later, earlier), listOf(recording))
        assertNull(result.first().linkedRecording)
        assertEquals(recording.id, result.last().linkedRecording?.id)
    }

    @Test
    fun joinCallsWithRecordings_matchesByNumberDirectionAndMidCallWindowWithoutDoubleLinking() {
        val baseTime = 1_750_000_000_000L
        val sysCalls = listOf(
            SystemRecentCall(
                id = "c1",
                number = "+1 (202) 555-0142",
                cachedName = "Alice",
                timestampMs = baseTime,
                durationSeconds = 90L,
                type = RecentCallType.OUTGOING,
                photoUri = null,
            ),
            SystemRecentCall(
                id = "c2",
                number = "2025550142",
                cachedName = "Alice",
                timestampMs = baseTime + 30_000L,
                durationSeconds = 40L,
                type = RecentCallType.INCOMING,
                photoUri = null,
            ),
            SystemRecentCall(
                id = "c3",
                number = "+12025550142",
                cachedName = "Alice",
                timestampMs = baseTime + 5_000L,
                durationSeconds = 0L,
                type = RecentCallType.MISSED,
                photoUri = null,
            ),
            SystemRecentCall(
                id = "c4_long_call",
                number = "+13125550199",
                cachedName = "Bob",
                timestampMs = baseTime - 2_000_000L,
                durationSeconds = 1_200L, // 20 minute call
                type = RecentCallType.INCOMING,
                photoUri = null,
            ),
        )
        val recordings = listOf(
            CallLogEntry(
                id = "r1",
                contactName = "Alice",
                phoneNumberOrSource = "+12025550142",
                appType = "Cellular",
                timestamp = baseTime + 3_000L,
                durationSeconds = 88L,
                filePath = "/tmp/r1.vault",
                fileSize = 1024L,
                callDirection = "OUTGOING",
                audioRoute = "Earpiece",
            ),
            CallLogEntry(
                id = "r_mid_call",
                contactName = "Bob",
                phoneNumberOrSource = "3125550199",
                appType = "Cellular",
                // Started 10 minutes into the 20 minute call
                timestamp = baseTime - 2_000_000L + 600_000L,
                durationSeconds = 300L,
                filePath = "/tmp/mid.vault",
                fileSize = 1024L,
                callDirection = "INCOMING",
                audioRoute = "Earpiece",
            ),
            CallLogEntry(
                id = "r_voip",
                contactName = "WhatsApp Call",
                phoneNumberOrSource = "+12025550142",
                appType = "WhatsApp",
                timestamp = baseTime + 30_000L,
                durationSeconds = 120L,
                filePath = "/tmp/voip.vault",
                fileSize = 2048L,
                callDirection = "INCOMING",
                audioRoute = "Speaker",
            ),
        )

        val joined = join(sysCalls, recordings)
        val byId = joined.associateBy { it.call.id }

        assertEquals(4, joined.size)
        assertEquals("r1", byId["c1"]?.linkedRecording?.id)
        // WhatsApp and cellular calls can share a number and timestamp.
        assertNull(byId["c2"]?.linkedRecording)
        assertNull(byId["c3"]?.linkedRecording)
        assertEquals("r_mid_call", byId["c4_long_call"]?.linkedRecording?.id)
        assertEquals(sysCalls.map { it.id }.toSet(), byId.keys)
        assertTrue(join(emptyList(), recordings).isEmpty())
        assertTrue(recordings.any { it.id == "r_voip" })
    }

    @Test
    fun appRecordingsNeverCreateRowsOrLinkToMatchingPhoneCalls() {
        val call = SystemRecentCall("phone", "07700900001", "Ada", 5000, 20, RecentCallType.INCOMING, null)
        val recordings = listOf("WhatsApp", "Viber", "Signal", "Telegram", "Teams", "Skype", "VoIP", "Other").map {
            CallLogEntry(contactName = "Ada", phoneNumberOrSource = call.number, appType = it,
                timestamp = call.timestampMs, durationSeconds = 20, filePath = "/tmp/$it", fileSize = 100,
                callDirection = "INCOMING")
        }
        val rows = join(listOf(call, call.copy(id = "other", isVoip = true)), recordings)
        assertEquals(listOf(call), rows.map { it.call })
        assertNull(rows.single().linkedRecording)
        assertTrue(join(emptyList(), recordings).isEmpty())
    }

    @Test
    fun joinCallsWithRecordings_rejectsBlankNumbersAndMismatchedDirections() {
        val baseTime = 1_750_000_000_000L
        val sysCalls = listOf(
            SystemRecentCall(
                id = "anon",
                number = "",
                cachedName = null,
                timestampMs = baseTime,
                durationSeconds = 60L,
                type = RecentCallType.INCOMING,
                photoUri = null,
            ),
            SystemRecentCall(
                id = "dir_mismatch",
                number = "+12025550142",
                cachedName = "Alice",
                timestampMs = baseTime,
                durationSeconds = 60L,
                type = RecentCallType.INCOMING,
                photoUri = null,
            ),
        )
        val recordings = listOf(
            CallLogEntry(
                id = "r_anon",
                contactName = "Anonymous",
                phoneNumberOrSource = "",
                appType = "Cellular",
                timestamp = baseTime + 1_000L,
                durationSeconds = 55L,
                filePath = "/tmp/anon.vault",
                fileSize = 512L,
                callDirection = "INCOMING",
            ),
            CallLogEntry(
                id = "r_out",
                contactName = "Alice",
                phoneNumberOrSource = "+12025550142",
                appType = "Cellular",
                timestamp = baseTime + 1_000L,
                durationSeconds = 55L,
                filePath = "/tmp/out.vault",
                fileSize = 512L,
                callDirection = "OUTGOING",
            ),
        )

        val byId = join(sysCalls, recordings).associateBy { it.call.id }
        assertNull(byId["anon"]?.linkedRecording)
        assertNull(byId["dir_mismatch"]?.linkedRecording)
    }

    @Test
    fun recordingsFromDifferentCountriesWithTheSameLastTenDigitsStaySeparate() {
        val call = SystemRecentCall("call", "+44 20 7946 0123", null, 1_000_000, 20, RecentCallType.INCOMING, null)
        val other = CallLogEntry("other", "Test", "+1 207 946 0123", "Cellular", 1_001_000, 15, "unused", 400)
        assertNull(join(listOf(call), listOf(other)).single().linkedRecording)
        val local = call.copy(number = "020 7946 0123", countryIso = "GB")
        val correct = other.copy(id = "correct", phoneNumberOrSource = "+442079460123", timestamp = 1_003_000)
        assertEquals("correct", join(listOf(local), listOf(other, correct)).single().linkedRecording?.id)
    }

    @Test fun withheldAndNonTelephoneHandlesCannotClaimAnOtherwiseMatchingRecording() {
        val call = SystemRecentCall("call", "1234", null, 1_000_000, 20, RecentCallType.INCOMING, null)
        val entry = CallLogEntry("saved", "Test", "1234", "Cellular", 1_000_000, 15, "unused", 400)
        assertEquals(entry.id, join(listOf(call), listOf(entry)).single().linkedRecording?.id)
        for (handle in listOf("private", "-1", "caller1234@example.org")) {
            assertNull(join(listOf(call.copy(number = handle)), listOf(entry.copy(phoneNumberOrSource = handle))).single().linkedRecording)
        }
    }
}
