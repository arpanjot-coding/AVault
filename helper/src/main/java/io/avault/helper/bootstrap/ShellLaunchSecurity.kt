/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.bootstrap

import android.os.SystemClock
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.concurrent.ConcurrentHashMap

/**
 * Generates and verifies single-use, time-bounded ephemeral secrets passed on the
 * `app_process` command line (`--secret=<hex>`) so exported HelperBinderProvider rejects
 * spoofed or replay attempts even from other shell scripts.
 */
object ShellLaunchSecurity {

    private data class IssuedToken(
        val expiresAtMs: Long,
        val mode: HelperActivationMode,
    )

    private const val MAX_PENDING_TOKENS = 6
    private const val DEFAULT_INTERNAL_TTL_MS = 60_000L
    private const val DEFAULT_MANUAL_ADB_TTL_MS = 15 * 60_000L

    private val random = SecureRandom()
    private val pendingTokens = ConcurrentHashMap<String, IssuedToken>()

    @Synchronized
    fun issueInternalSecret(
        mode: HelperActivationMode = HelperActivationMode.WIRELESS_ADB,
        ttlMs: Long = DEFAULT_INTERNAL_TTL_MS,
        nowMs: Long = monotonicMs(),
    ): String {
        require(mode == HelperActivationMode.WIRELESS_ADB || mode == HelperActivationMode.ROOT)
        return issueToken(mode, ttlMs, nowMs)
    }

    @Synchronized
    fun issueManualAdbSecret(
        ttlMs: Long = DEFAULT_MANUAL_ADB_TTL_MS,
        nowMs: Long = monotonicMs(),
    ): String {
        // Only the command currently shown by the setup screen remains usable.
        pendingTokens.entries.removeIf { it.value.mode == HelperActivationMode.USB_ADB }
        return issueToken(HelperActivationMode.USB_ADB, ttlMs, nowMs)
    }

    /** Refresh only the displayed USB command. Stop, use or regeneration cancels ownership. */
    @Synchronized
    internal fun currentOrRenewManualSecret(secret: String, nowMs: Long): String? {
        val token = pendingTokens[secret] ?: return null
        if (token.mode != HelperActivationMode.USB_ADB) return null
        return if (nowMs < token.expiresAtMs) secret else issueManualAdbSecret(nowMs = nowMs)
    }

    private fun issueToken(mode: HelperActivationMode, ttlMs: Long, nowMs: Long): String {
        pruneExpired(nowMs)
        if (pendingTokens.size >= MAX_PENDING_TOKENS) {
            val oldestKey = pendingTokens.entries.minByOrNull { it.value.expiresAtMs }?.key
            if (oldestKey != null) {
                pendingTokens.remove(oldestKey)
            }
        }
        val bytes = ByteArray(32)
        random.nextBytes(bytes)
        val hex = bytes.joinToString("") { "%02x".format(it) }
        pendingTokens[hex] = IssuedToken(expiresAtMs = nowMs + ttlMs.coerceAtLeast(1_000L), mode = mode)
        return hex
    }

    // The 15-minute USB deadline must keep advancing while the phone is asleep.
    private fun monotonicMs(): Long = SystemClock.elapsedRealtime()

    private fun matchingKey(candidate: String?, nowMs: Long): String? {
        pruneExpired(nowMs)
        if (candidate == null || candidate.length != 64) return null
        val bytes = candidate.toByteArray(StandardCharsets.UTF_8)
        var match: String? = null
        for (key in pendingTokens.keys) {
            if (MessageDigest.isEqual(key.toByteArray(StandardCharsets.UTF_8), bytes)) match = key
        }
        return match
    }

    @Synchronized
    internal fun isPending(candidate: String?, nowMs: Long = monotonicMs()) =
        matchingKey(candidate, nowMs) != null

    /** Commit only after the service can be monitored and the registry has a free slot. */
    @Synchronized
    internal fun acceptLaunch(candidate: String?, nowMs: Long = monotonicMs()): HelperActivationMode? {
        val key = matchingKey(candidate, nowMs) ?: return null
        val mode = pendingTokens[key]?.mode ?: return null
        // Competing commands must not be able to restart the shell later, e.g. after Stop.
        pendingTokens.clear()
        return mode
    }

    @Synchronized
    internal fun revoke(secret: String) {
        pendingTokens.remove(secret)
    }

    @Synchronized
    internal fun revokeAll() {
        pendingTokens.clear()
    }

    private fun pruneExpired(nowMs: Long) {
        val iterator = pendingTokens.entries.iterator()
        while (iterator.hasNext()) {
            if (iterator.next().value.expiresAtMs <= nowMs) {
                iterator.remove()
            }
        }
    }
}
