/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.data.dialer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DialerT9MatcherTest {

    @Test
    fun suggestions_matchTheDestinationAndPreserveNumberLabels() {
        val primary = "07700 900148"
        val work = "+44 7700 900157"
        val person = DeviceContact(
            42L, "contact", "Alice", primary, listOf(primary, work), null, false,
            phoneLabels = mapOf(primary to "Mobile", work to "Studio"),
        )
        val matches = DialerT9Matcher.suggestions("900157", listOf(person))
        assertEquals(work, matches.single().number)
        assertEquals("Studio", matches.single().contact.phoneLabels[work])
        assertEquals(listOf(primary, work), DialerT9Matcher.suggestions("25423", listOf(person)).map { it.number })
        assertEquals(work, DialerT9Matcher.suggestions("+4477", listOf(person)).single().number)
        assertTrue(DialerT9Matcher.suggestions("25423", listOf(person.copy(phoneNumbers = emptyList(), primaryPhone = null))).isEmpty())
    }

    @Test
    fun matches_byNumberSubstringAndNameT9() {
        assertTrue(DialerT9Matcher.matches("254", "Alice Morgan", "+1 555-0142"))
        assertTrue(DialerT9Matcher.matches("667", "Alice Morgan", "+1 555-0142"))
        assertTrue(DialerT9Matcher.matches("0142", "Alice Morgan", "+1 555-0142"))
        assertFalse(DialerT9Matcher.matches("999", "Alice Morgan", "+1 555-0142"))
    }

    @Test
    fun matches_starHashDialCodesAndEmptyQueries() {
        assertTrue(DialerT9Matcher.matches("*#06", "Device Info", "*#06#"))
        assertTrue(DialerT9Matcher.matches("", "Anyone", "12345"))
    }

    @Test
    fun matchScore_ranksExactT9NameFirst_puttingPapaBeforePrefixMatches() {
        val papaScore = DialerT9Matcher.matchScore("7272", "Papa", listOf("+15550001"))
        val sarahScore = DialerT9Matcher.matchScore("7272", "Sarah", listOf("+15550002"))
        val johnPapaScore = DialerT9Matcher.matchScore("7272", "John Papa", listOf("+15550003"))
        val numberPrefixScore = DialerT9Matcher.matchScore("7272", "Bob", listOf("7272999"))
        val numberSubstrScore = DialerT9Matcher.matchScore("7272", "Alice", listOf("+15557272"))

        assertEquals(100, papaScore)
        assertEquals(90, sarahScore)
        assertEquals(80, johnPapaScore)
        assertEquals(60, numberPrefixScore)
        assertEquals(30, numberSubstrScore)
        assertTrue(papaScore > sarahScore)
        assertTrue(sarahScore > johnPapaScore)
        assertTrue(johnPapaScore > numberPrefixScore)
        assertTrue(numberPrefixScore > numberSubstrScore)
    }

    @Test
    fun matchScore_stripsNfdDiacriticsAndPreservesLeadingPlus() {
        assertEquals(100, DialerT9Matcher.matchScore("5673", "José", emptyList()))
        assertEquals(80, DialerT9Matcher.matchScore("6855", "Hans Müller", emptyList()))
        assertEquals("+12025550142", DialerT9Matcher.normalizeDialDigits(" +1 (202) 555+0142 "))
        assertEquals(60, DialerT9Matcher.matchScore("+1555", "Carrier", listOf("+1 (555) 0142")))
        assertEquals(0, DialerT9Matcher.matchScore("+44", "Carrier", listOf("+1 (555) 0142")))
    }
}
