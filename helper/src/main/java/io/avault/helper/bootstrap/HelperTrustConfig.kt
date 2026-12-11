/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.bootstrap

import android.content.Context
import io.avault.core.AVaultContract
import io.avault.core.security.SigningVerifier
import io.avault.helper.BuildConfig

/**
 * Resolves the SHA-256 certificate allowlist and package allowlist for AVault Dialer (:app).
 * Release builds fail closed unless PINNED_DIALER_CERT_SHA256 is explicitly configured at build time.
 * Debug builds also allow Helper's own debug signing key so local multi-module builds work out of the box.
 */
sealed interface DialerAvailability {
    data object Checking : DialerAvailability
    data object Missing : DialerAvailability
    data object Incompatible : DialerAvailability
    data class Compatible(val packageName: String) : DialerAvailability
}

object HelperTrustConfig {

    fun parseAllowedSha256(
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
            explicit + selfDebugCerts.map { SigningVerifier.normalizeSha256(it) }
                .filter { SigningVerifier.isValidSha256Hex(it) }
        } else {
            explicit
        }
    }

    fun getAllowedDialerSha256(context: Context): Set<String> {
        val selfCerts = if (BuildConfig.DEBUG) {
            SigningVerifier.getAppSigningSha256(context)
        } else {
            emptySet()
        }
        return parseAllowedSha256(
            rawPinned = BuildConfig.PINNED_DIALER_CERT_SHA256,
            selfDebugCerts = selfCerts,
            isDebugBuild = BuildConfig.DEBUG,
        )
    }

    fun getAllowedDialerPackages(): Set<String> {
        return if (BuildConfig.DEBUG) {
            setOf(AVaultContract.APP_PACKAGE, AVaultContract.APP_SCREENSHOTS_PACKAGE)
        } else {
            setOf(AVaultContract.APP_PACKAGE)
        }
    }

    internal fun checkCallerPackages(
        callingUid: Int,
        packages: Array<out String>?,
        allowedPackages: Set<String> = getAllowedDialerPackages(),
    ): SigningVerifier.VerificationResult? {
        if (packages.isNullOrEmpty()) {
            return SigningVerifier.VerificationResult(
                trusted = false,
                packageName = null,
                observedSha256 = emptySet(),
                reason = "No package for UID $callingUid"
            )
        }
        val unexpectedPackage = packages.firstOrNull { it !in allowedPackages }
        if (unexpectedPackage != null) {
            return SigningVerifier.VerificationResult(
                trusted = false,
                packageName = unexpectedPackage,
                observedSha256 = emptySet(),
                reason = "Package $unexpectedPackage is not in AVault Dialer allowlist"
            )
        }
        return null
    }

    fun verifyCallerUid(context: Context, callingUid: Int): SigningVerifier.VerificationResult {
        val packages = context.packageManager.getPackagesForUid(callingUid)
        checkCallerPackages(callingUid, packages)?.let { return it }

        val allowedSha256 = getAllowedDialerSha256(context)
        return SigningVerifier.verifyCallingUid(
            context = context,
            callingUid = callingUid,
            allowedSha256 = allowedSha256,
            expectedPackage = null,
        )
    }

    fun resolveTrustedDialerPackage(context: Context): String? =
        (checkDialerAvailability(context) as? DialerAvailability.Compatible)?.packageName

    fun checkDialerAvailability(context: Context): DialerAvailability {
        val allowedSha256 = getAllowedDialerSha256(context)
        var installed = false
        for (pkg in getAllowedDialerPackages()) {
            val result = SigningVerifier.verifyTargetPackage(context, pkg, allowedSha256)
            if (result.trusted) return DialerAvailability.Compatible(pkg)
            installed = installed || result.observedSha256.isNotEmpty()
        }
        return if (installed) DialerAvailability.Incompatible else DialerAvailability.Missing
    }
}
