/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.bootstrap

import io.avault.core.AVaultContract
import io.avault.helper.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HelperTrustConfigTest {

    @Test
    fun parseAllowedSha256_releaseFailsClosedWhenEmpty() {
        val allowed = HelperTrustConfig.parseAllowedSha256(
            rawPinned = "",
            selfDebugCerts = setOf("A".repeat(64)),
            isDebugBuild = false,
        )
        assertTrue(allowed.isEmpty())
    }

    @Test
    fun parseAllowedSha256_supportsDualPlayAndLocalReleaseCerts() {
        val playCert = "aa:bb:" + "cc:".repeat(30)
        val localCert = "11".repeat(32)
        val allowed = HelperTrustConfig.parseAllowedSha256(
            rawPinned = "$playCert, $localCert, invalid_short_hex",
            selfDebugCerts = setOf("FF".repeat(32)),
            isDebugBuild = false,
        )
        assertEquals(
            setOf(
                "AABB" + "CC".repeat(30),
                localCert,
            ),
            allowed,
        )
    }

    @Test
    fun parseAllowedSha256_debugIncludesSelfDebugSigningCert() {
        val selfCert = "ab".repeat(32)
        val allowed = HelperTrustConfig.parseAllowedSha256(
            rawPinned = "",
            selfDebugCerts = setOf(selfCert),
            isDebugBuild = true,
        )
        assertEquals(setOf(selfCert.uppercase()), allowed)
    }

    @Test
    fun parseAllowedSha256_supportsSemicolonAndNewlineAndFiltersInvalidHex() {
        val certA = "01".repeat(32)
        val certB = "ef".repeat(32)
        val nonHex = "zz".repeat(32)
        val allowed = HelperTrustConfig.parseAllowedSha256(
            rawPinned = "$certA;\n$nonHex\n  $certB  ",
            selfDebugCerts = emptySet(),
            isDebugBuild = false,
        )
        assertEquals(setOf(certA, certB.uppercase()), allowed)
    }

    @Test
    fun getAllowedDialerPackages_matchesBuildTypePolicy() {
        val packages = HelperTrustConfig.getAllowedDialerPackages()
        assertTrue(AVaultContract.APP_PACKAGE in packages)
        if (BuildConfig.DEBUG) {
            assertTrue(AVaultContract.APP_SCREENSHOTS_PACKAGE in packages)
        } else {
            assertFalse(AVaultContract.APP_SCREENSHOTS_PACKAGE in packages)
        }
    }

    @Test
    fun checkCallerPackages_rejectsEmptyAndUnexpectedPackages() {
        val allowed = setOf(AVaultContract.APP_PACKAGE)

        val noPkg = HelperTrustConfig.checkCallerPackages(10001, emptyArray(), allowed)
        assertNotNull(noPkg)
        assertFalse(noPkg!!.trusted)

        val untrusted = HelperTrustConfig.checkCallerPackages(
            10002,
            arrayOf(AVaultContract.APP_PACKAGE, "com.evil.spoof"),
            allowed,
        )
        assertNotNull(untrusted)
        assertFalse(untrusted!!.trusted)
        assertEquals("com.evil.spoof", untrusted.packageName)

        val valid = HelperTrustConfig.checkCallerPackages(
            10003,
            arrayOf(AVaultContract.APP_PACKAGE),
            allowed,
        )
        assertNull(valid)
    }
}
