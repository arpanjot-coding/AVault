/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class PhoneNumberManagerTest {

    @Test
    fun normalisePhoneNumber_stripsFormattingAndPreservesLeadingPlus() {
        assertEquals("+12025550142", PhoneNumberManager.normalisePhoneNumber(" +1 (202) 555-0142 "))
        assertEquals("2025550142", PhoneNumberManager.normalisePhoneNumber("(202) 555-0142"))
        assertEquals("442079460958", PhoneNumberManager.normalisePhoneNumber("44 20 7946 0958"))
    }

    @Test
    fun normalisePhoneNumber_rejectsAnonymousTokensAndEmptyDigitlessHandles() {
        val anonymousInputs = listOf(
            "",
            "   ",
            "unknown",
            "Private",
            "ANONYMOUS",
            "+anonymous",
            "restricted",
            "blocked",
            "withheld",
            "unavailable",
            "+",
            "#",
            "+abc",
            "sip:alice@voip.example",
        )
        for (input in anonymousInputs) {
            assertEquals("Expected empty normalization for '$input'", "", PhoneNumberManager.normalisePhoneNumber(input))
        }
    }
}
