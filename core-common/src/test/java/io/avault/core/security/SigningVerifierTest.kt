package io.avault.core.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SigningVerifierTest {

    private val playCert = "AA:BB:CC:DD:EE:FF:00:11:22:33:44:55:66:77:88:99:AA:BB:CC:DD:EE:FF:00:11:22:33:44:55:66:77:88:99"
    private val localCert = "11223344556677889900aabbccddeeff11223344556677889900aabbccddeeff"
    private val rogueCert = "DEADBEEFDEADBEEFDEADBEEFDEADBEEFDEADBEEFDEADBEEFDEADBEEFDEADBEEF"

    @Test
    fun normalizeSha256_stripsColonsAndUppercases() {
        assertEquals(
            "11223344556677889900AABBCCDDEEFF11223344556677889900AABBCCDDEEFF",
            SigningVerifier.normalizeSha256("11:22:33:44:55:66:77:88:99:00:aa:bb:cc:dd:ee:ff:11:22:33:44:55:66:77:88:99:00:aa:bb:cc:dd:ee:ff")
        )
    }

    @Test
    fun matchesAllowlist_acceptsPlayAndLocalCerts() {
        val allowlist = setOf(playCert, localCert)
        assertTrue(SigningVerifier.matchesAllowlist(setOf(SigningVerifier.normalizeSha256(playCert)), allowlist))
        assertTrue(SigningVerifier.matchesAllowlist(setOf(localCert), allowlist))
    }

    @Test
    fun matchesAllowlist_rejectsEmptyAndRogueSigners() {
        val allowlist = setOf(playCert)
        assertFalse(SigningVerifier.matchesAllowlist(emptySet(), allowlist))
        assertFalse(SigningVerifier.matchesAllowlist(setOf(playCert), emptySet()))
        assertFalse(SigningVerifier.matchesAllowlist(setOf(rogueCert), allowlist))
        assertFalse(SigningVerifier.matchesAllowlist(setOf(playCert, rogueCert), allowlist))
    }

    @Test
    fun matchesAllowlist_rejectsInvalidHexEntries() {
        assertFalse(SigningVerifier.matchesAllowlist(setOf("NOT_VALID_SHA256"), setOf(playCert)))
        assertFalse(SigningVerifier.matchesAllowlist(setOf(playCert), setOf("BAD")))
    }
}
