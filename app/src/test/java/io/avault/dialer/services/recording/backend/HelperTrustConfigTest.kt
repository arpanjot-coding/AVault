/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.services.recording.backend

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HelperTrustConfigTest {

    @Test
    fun parseAllowedHelperSha256_failsClosedInReleaseWhenEmpty() {
        val allowed = HelperTrustConfig.parseAllowedHelperSha256(
            rawPinned = "",
            selfDebugCerts = setOf("A".repeat(64)),
            isDebugBuild = false,
        )
        assertTrue(allowed.isEmpty())
    }

    @Test
    fun parseAllowedHelperSha256_acceptsPinnedKeysAndDebugSelfCert() {
        val releaseCert = "01".repeat(32)
        val debugSelf = "ab".repeat(32)
        val allowed = HelperTrustConfig.parseAllowedHelperSha256(
            rawPinned = releaseCert,
            selfDebugCerts = setOf(debugSelf),
            isDebugBuild = true,
        )
        assertEquals(setOf(releaseCert, debugSelf.uppercase()), allowed)
    }

    @Test
    fun parseAllowedHelperSha256_normalizesColonsSeparatorsAndRejectsInvalidHex() {
        val cert1 = "aa:bb:cc:dd:ee:ff:00:11:22:33:44:55:66:77:88:99:aa:bb:cc:dd:ee:ff:00:11:22:33:44:55:66:77:88:99"
        val cert2 = "11".repeat(32)
        val allowed = HelperTrustConfig.parseAllowedHelperSha256(
            rawPinned = "$cert1;\nnot-valid-hex,$cert2",
            selfDebugCerts = setOf("short"),
            isDebugBuild = false,
        )
        assertEquals(
            setOf(
                "AABBCCDDEEFF00112233445566778899AABBCCDDEEFF00112233445566778899",
                cert2,
            ),
            allowed
        )
    }
}
