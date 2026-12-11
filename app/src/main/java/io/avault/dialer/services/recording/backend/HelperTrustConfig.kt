/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.services.recording.backend

import android.content.Context
import io.avault.core.AVaultContract
import io.avault.core.security.SigningVerifier
import io.avault.dialer.BuildConfig

/**
 * Verifies AVault Helper (:helper) APK signing certificates before binding or accepting events.
 * Release builds fail closed unless PINNED_HELPER_CERT_SHA256 is explicitly configured.
 * Debug builds also allow matching self-signed debug certificates for local development.
 */
object HelperTrustConfig {

    fun parseAllowedHelperSha256(
        rawPinned: String,
        selfDebugCerts: Set<String>,
        isDebugBuild: Boolean,
    ): Set<String> {
        val explicit = rawPinned
            .split(',', ';', '\n')
            .map { SigningVerifier.normalizeSha256(it) }
            .filter { SigningVerifier.isValidSha256Hex(it) }
            .toSet()

        return if (isDebugBuild) {
            explicit + selfDebugCerts
                .map { SigningVerifier.normalizeSha256(it) }
                .filter { SigningVerifier.isValidSha256Hex(it) }
        } else {
            explicit
        }
    }

    fun getAllowedHelperSha256(context: Context): Set<String> {
        val selfCerts = if (BuildConfig.DEBUG) {
            SigningVerifier.getAppSigningSha256(context)
        } else {
            emptySet()
        }
        return parseAllowedHelperSha256(
            rawPinned = BuildConfig.PINNED_HELPER_CERT_SHA256,
            selfDebugCerts = selfCerts,
            isDebugBuild = BuildConfig.DEBUG,
        )
    }

    fun verifyHelperPackage(context: Context): SigningVerifier.VerificationResult {
        return SigningVerifier.verifyTargetPackage(
            context = context,
            packageName = AVaultContract.HELPER_PACKAGE,
            allowedSha256 = getAllowedHelperSha256(context),
        )
    }
}
