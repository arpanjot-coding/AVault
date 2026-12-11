package io.avault.core.security

import android.content.Context
import android.content.pm.PackageManager
import android.content.pm.Signature
import java.security.MessageDigest
import java.util.Locale

/**
 * Verifies peer APK signing certificates using SHA-256 digests so :helper and :app can trust each other
 * even when Google Play App Signing re-signs :app with a different certificate than the off-Play :helper APK.
 */
object SigningVerifier {

    data class VerificationResult(
        val trusted: Boolean,
        val packageName: String?,
        val observedSha256: Set<String>,
        val reason: String,
    )

    fun normalizeSha256(raw: String): String =
        raw.replace(":", "").replace(" ", "").trim().uppercase(Locale.ROOT)

    fun isValidSha256Hex(normalized: String): Boolean =
        normalized.length == 64 && normalized.all { it in '0'..'9' || it in 'A'..'F' }

    fun sha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02X".format(it) }
    }

    /**
     * Fails closed when allowlist or observed set is empty, or when any active signer is untrusted.
     */
    fun matchesAllowlist(
        observedSha256: Set<String>,
        allowedSha256Raw: Set<String>
    ): Boolean {
        val allowed = allowedSha256Raw
            .map(::normalizeSha256)
            .filter(::isValidSha256Hex)
            .toSet()
        if (allowed.isEmpty() || observedSha256.isEmpty()) return false

        val normalizedObserved = observedSha256.map(::normalizeSha256).toSet()
        if (normalizedObserved.any { !isValidSha256Hex(it) }) return false

        return normalizedObserved.all { it in allowed }
    }

    fun getAppSigningSha256(context: Context): Set<String> {
        return getPackageSigningSha256(context, context.packageName)
    }

    fun getPackageSigningSha256(context: Context, packageName: String): Set<String> {
        return runCatching {
            val info = context.packageManager.getPackageInfo(
                packageName,
                PackageManager.GET_SIGNING_CERTIFICATES
            )
            val signingInfo = info.signingInfo ?: return emptySet()
            val activeSigners: Array<Signature> = signingInfo.apkContentsSigners ?: emptyArray()
            activeSigners.map { sha256Hex(it.toByteArray()) }.toSet()
        }.getOrDefault(emptySet())
    }

    fun verifyCallingUid(
        context: Context,
        callingUid: Int,
        allowedSha256: Set<String>,
        expectedPackage: String? = null
    ): VerificationResult {
        val packages = context.packageManager.getPackagesForUid(callingUid)
        if (packages.isNullOrEmpty()) {
            return VerificationResult(false, null, emptySet(), "No package registered for UID $callingUid")
        }

        val matchingPackage = if (expectedPackage != null) {
            if (expectedPackage !in packages) {
                return VerificationResult(false, packages.firstOrNull(), emptySet(), "Expected $expectedPackage for UID $callingUid")
            }
            expectedPackage
        } else {
            packages.first()
        }

        // Every package sharing this UID must pass verification (defense against sharedUserId quirks).
        var matchingObserved: Set<String> = emptySet()
        for (pkg in packages) {
            val observed = getPackageSigningSha256(context, pkg)
            if (!matchesAllowlist(observed, allowedSha256)) {
                return VerificationResult(false, pkg, observed, "Untrusted certificate for $pkg")
            }
            if (pkg == matchingPackage) {
                matchingObserved = observed
            }
        }
        return VerificationResult(
            trusted = true,
            packageName = matchingPackage,
            observedSha256 = matchingObserved,
            reason = "Verified"
        )
    }

    fun verifyTargetPackage(
        context: Context,
        packageName: String,
        allowedSha256: Set<String>
    ): VerificationResult {
        val observed = getPackageSigningSha256(context, packageName)
        if (observed.isEmpty()) {
            return VerificationResult(false, packageName, emptySet(), "Package not installed or missing signing info")
        }
        val ok = matchesAllowlist(observed, allowedSha256)
        return VerificationResult(
            trusted = ok,
            packageName = packageName,
            observedSha256 = observed,
            reason = if (ok) "Verified" else "Certificate mismatch for $packageName"
        )
    }
}
