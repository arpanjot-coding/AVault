/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later,
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package io.avault.dialer.system.security

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import android.os.SystemClock
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withResumed
import io.avault.dialer.R
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.system.playback.PlaybackController
import io.avault.dialer.utils.AppLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Device-auth availability says whether we can prompt, never whether the user authenticated. */
internal fun vaultAccessAllowed(lockEnabled: Boolean, authenticated: Boolean): Boolean =
    !lockEnabled || authenticated

internal fun foregroundAccessAllowed(
    lockEnabled: Boolean,
    authenticated: Boolean,
    elapsedBackgroundMs: Long?,
    timeoutSeconds: Int,
): Boolean = !lockEnabled || (authenticated &&
    (elapsedBackgroundMs == null || elapsedBackgroundMs < timeoutSeconds.coerceAtLeast(0) * 1000L))

/** A system credential prompt can pause the activity. PIN work cannot outlive a pause. */
internal class AuthenticationWindow {
    var pinGeneration = 0L
        private set
    var deviceGeneration = 0L
        private set

    fun pause() { pinGeneration++ }
    fun beginDevicePrompt(): Long = ++deviceGeneration
    fun invalidate() {
        pinGeneration++
        deviceGeneration++
    }
}

internal fun pinLockoutMillis(failures: Int): Long = when {
    failures >= 8 -> 60_000L
    failures >= 5 -> 30_000L
    else -> 0L
}

object AppLockManager {

    private const val PBKDF2_ITERATIONS = 150_000
    private const val KEY_LENGTH_BITS = 256
    private const val MAX_LOCKOUT_MS = 60_000L

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var lastBackgroundTimeMs: Long = 0L

    @Volatile
    private var activeActivityCount: Int = 0

    @Volatile
    private var lifecycleCallbacksRegistered: Boolean = false

    @Volatile
    private var suppressNextBackgroundLock: Boolean = false

    private val lifecycleLock = Any()
    // Only short credential snapshots and commits hold this monitor. PBKDF2 never does.
    private val challenges = AuthenticationWindow()

    private val activityCallbacks = object : Application.ActivityLifecycleCallbacks {
        override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}

        override fun onActivityStarted(activity: Activity) {
            val becameForeground = synchronized(lifecycleLock) {
                activeActivityCount += 1
                activeActivityCount == 1
            }
            if (becameForeground) {
                evaluateForegroundRelock(activity.applicationContext)
            }
        }

        override fun onActivityResumed(activity: Activity) {}
        override fun onActivityPaused(activity: Activity) {
            synchronized(challenges) { challenges.pause() }
        }

        override fun onActivityStopped(activity: Activity) {
            synchronized(lifecycleLock) {
                if (activeActivityCount > 0) {
                    activeActivityCount -= 1
                }
                if (activeActivityCount == 0 && !activity.isChangingConfigurations) {
                    if (suppressNextBackgroundLock) {
                        suppressNextBackgroundLock = false
                        lastBackgroundTimeMs = 0L
                    } else {
                        lastBackgroundTimeMs = SystemClock.elapsedRealtime()
                    }
                }
            }
        }

        override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
        override fun onActivityDestroyed(activity: Activity) {}
    }

    fun init(context: Context) {
        val appCtx = context.applicationContext
        appContext = appCtx
        registerActivityCounterIfNeeded(appCtx)
        val prefs = AppPreferences(appCtx)
        _isUnlocked.value = vaultAccessAllowed(prefs.isAppLockEnabled(), _isUnlocked.value)
    }

    private fun registerActivityCounterIfNeeded(appCtx: Context) {
        if (lifecycleCallbacksRegistered) return
        val application = appCtx as? Application ?: return
        synchronized(lifecycleLock) {
            if (!lifecycleCallbacksRegistered) {
                application.registerActivityLifecycleCallbacks(activityCallbacks)
                lifecycleCallbacksRegistered = true
            }
        }
    }

    fun suppressNextBackgroundRelock() {
        suppressNextBackgroundLock = true
    }

    fun unlock() {
        synchronized(challenges) { challenges.invalidate() }
        // Device-credential authentication may return through onResume. Do not
        // immediately relock a successful authentication using an earlier pause.
        lastBackgroundTimeMs = 0L
        suppressNextBackgroundLock = false
        _isUnlocked.value = true
    }

    fun lock() {
        synchronized(challenges) { challenges.invalidate() }
        val wasUnlocked = _isUnlocked.value
        val ctx = appContext
        _isUnlocked.value = false
        if (wasUnlocked && ctx != null) {
            PlaybackController.getInstance(ctx).stopAndClose()
        }
    }

    fun onAppBackgrounded() {
        if (lifecycleCallbacksRegistered) return
        synchronized(challenges) { challenges.pause() }
        lastBackgroundTimeMs = SystemClock.elapsedRealtime()
    }

    fun onAppForegrounded(context: Context) {
        val appCtx = context.applicationContext
        appContext = appCtx
        if (lifecycleCallbacksRegistered) {
            val prefs = AppPreferences(appCtx)
            _isUnlocked.value = vaultAccessAllowed(prefs.isAppLockEnabled(), _isUnlocked.value)
            return
        }
        evaluateForegroundRelock(appCtx)
    }

    private fun evaluateForegroundRelock(context: Context) {
        val appCtx = context.applicationContext
        appContext = appCtx
        val prefs = AppPreferences(appCtx)
        val bgTime = lastBackgroundTimeMs
        lastBackgroundTimeMs = 0L
        val elapsed = if (bgTime == 0L) null else (SystemClock.elapsedRealtime() - bgTime).coerceAtLeast(0L)
        if (foregroundAccessAllowed(prefs.isAppLockEnabled(), _isUnlocked.value, elapsed, prefs.getAutoLockTimeoutSeconds())) {
            _isUnlocked.value = true
        } else if (_isUnlocked.value) {
            // An already-locked activity can be returning from Android's credential prompt.
            lock()
        }
    }

    // --- PIN Management ---

    fun hasPin(context: Context): Boolean {
        return AppPreferences.getInstance(context).getAppLockPinHash().isNotEmpty()
    }

    private class Credential(val hash: String, val salt: String)

    private fun deriveCredential(pin: String): Credential {
        if (pin.isEmpty()) return Credential("", "")
        require(pin.length == 4 && pin.all { it in '0'..'9' }) { "PIN must contain four digits" }

        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val saltHex = bytesToHex(salt)
        return Credential(bytesToHex(hashPinPbkdf2Bytes(pin, saltHex)), saltHex)
    }

    private fun installCredential(
        context: Context,
        value: Credential,
        generation: Long? = null,
        enableLock: Boolean = false,
        disableBiometrics: Boolean = false,
    ): Long? =
        synchronized(challenges) {
            if (generation != null && generation != challenges.pinGeneration) return null
            AppPreferences.getInstance(context).replacePin(value.hash, value.salt, enableLock, disableBiometrics)
            challenges.invalidate()
            challenges.pinGeneration
        }

    fun setPin(context: Context, pin: String) {
        installCredential(context, deriveCredential(pin))
    }

    suspend fun setPinAsync(
        context: Context,
        pin: String,
        enableLock: Boolean = false,
        disableBiometrics: Boolean = false,
    ): Boolean {
        require(pin.isNotEmpty() || (!enableLock && !disableBiometrics))
        val generation = synchronized(challenges) { challenges.pinGeneration }
        val next = withContext(Dispatchers.Default) { deriveCredential(pin) }
        val installed = installCredential(context, next, generation, enableLock, disableBiometrics) ?: return false
        withContext(Dispatchers.IO) { AppPreferences.getInstance(context).awaitPinWrites() }
        // The screen may have stopped while the credential was being persisted.
        return synchronized(challenges) { installed == challenges.pinGeneration }
    }

    fun getRemainingLockoutSeconds(context: Context): Int = synchronized(challenges) {
        val prefs = AppPreferences.getInstance(context)
        val lockoutUntil = prefs.getLockoutUntilTimestamp()
        val now = System.currentTimeMillis()
        if (lockoutUntil <= now) return 0
        val rawDelta = lockoutUntil - now
        val clampedDelta = if (rawDelta > MAX_LOCKOUT_MS) {
            // Clamp against wall-clock rollback so users are never locked out for >60s.
            prefs.setLockoutUntilTimestamp(now + MAX_LOCKOUT_MS)
            MAX_LOCKOUT_MS
        } else {
            rawDelta
        }
        ((clampedDelta + 999L) / 1000L).toInt()
    }

    fun isLockedOut(context: Context): Boolean {
        return getRemainingLockoutSeconds(context) > 0
    }

    fun verifyPin(context: Context, pin: String): Boolean = verifyPin(context, pin, null)

    private fun verifyPin(context: Context, pin: String, generation: Long?): Boolean {
        if (pin.length != 4 || pin.any { it !in '0'..'9' }) return false
        val prefs = AppPreferences.getInstance(context)
        val current = synchronized(challenges) {
            if (isLockedOut(context)) return false
            Credential(prefs.getAppLockPinHash(), prefs.getAppLockPinSalt())
        }
        val storedHash = current.hash
        val storedSalt = current.salt
        if (storedHash.length != KEY_LENGTH_BITS / 4 || storedHash.any { it.digitToIntOrNull(16) == null }) return false
        if (storedSalt.length != 32 || storedSalt.any { it.digitToIntOrNull(16) == null }) return false

        val storedHashBytes = hexToBytes(storedHash)
        val computedPbkdf2Bytes = hashPinPbkdf2Bytes(pin, storedSalt)
        val matches = MessageDigest.isEqual(computedPbkdf2Bytes, storedHashBytes)
        val legacy = !matches && MessageDigest.isEqual(hashPinSha256Bytes(pin, storedSalt), storedHashBytes)
        val accepted = synchronized(challenges) {
            // A second activity may have changed the PIN or exhausted the budget during PBKDF2.
            if (isLockedOut(context) || prefs.getAppLockPinHash() != storedHash ||
                prefs.getAppLockPinSalt() != storedSalt) return false
            if (matches || legacy) {
                // A stale success must not erase newer failures. Failed attempts still count
                // even if the submitting activity was immediately backgrounded.
                if (generation != null && generation != challenges.pinGeneration) return false
                if (legacy) prefs.replacePin(bytesToHex(computedPbkdf2Bytes), storedSalt)
                else prefs.resetLockout()
                true
            } else {
                val attempts = prefs.getFailedPinAttempts().coerceIn(0, 7) + 1
                val duration = pinLockoutMillis(attempts)
                prefs.updatePinLockout(attempts, if (duration > 0) System.currentTimeMillis() + duration else 0L)
                false
            }
        }
        // In particular, a process restart must not restore a previous attempt budget.
        prefs.awaitPinWrites()
        return accepted
    }

    /** null means the submitting screen lost its authentication window. */
    suspend fun verifyPinAsync(context: Context, pin: String): Boolean? {
        val generation = synchronized(challenges) { challenges.pinGeneration }
        val matched = withContext(Dispatchers.Default) { verifyPin(context.applicationContext, pin, generation) }
        return synchronized(challenges) { matched.takeIf { generation == challenges.pinGeneration } }
    }

    private fun hashPinPbkdf2Bytes(pin: String, saltHex: String): ByteArray {
        val saltBytes = hexToBytes(saltHex)
        val chars = pin.toCharArray()
        return try {
            val spec = PBEKeySpec(chars, saltBytes, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
            val skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            val hash = skf.generateSecret(spec).encoded
            spec.clearPassword()
            hash
        } finally {
            chars.fill('0')
        }
    }

    private fun hashPinSha256Bytes(pin: String, saltHex: String): ByteArray {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(saltHex.toByteArray(Charsets.UTF_8))
        return md.digest(pin.toByteArray(Charsets.UTF_8))
    }

    private fun hexToBytes(hex: String): ByteArray {
        val len = hex.length
        val data = ByteArray(len / 2)
        var i = 0
        while (i < len) {
            data[i / 2] = ((Character.digit(hex[i], 16) shl 4) + Character.digit(hex[i + 1], 16)).toByte()
            i += 2
        }
        return data
    }

    private fun bytesToHex(bytes: ByteArray): String {
        val sb = StringBuilder(bytes.size * 2)
        for (b in bytes) {
            sb.append(String.format(Locale.US, "%02x", b))
        }
        return sb.toString()
    }

    // --- Biometric Authentication ---

    fun canAuthenticateBiometrics(context: Context): Boolean {
        val manager = BiometricManager.from(context)
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        val result = manager.canAuthenticate(authenticators)
        return result == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun authenticateWithBiometrics(
        activity: AppCompatActivity,
        title: String? = null,
        subtitle: String? = null,
        deviceCredentialOnly: Boolean = false,
        onSuccess: () -> Unit,
        onError: (String) -> Unit = {}
    ) {
        val localized = ContextCompat.getContextForLanguage(activity)
        val executor = ContextCompat.getMainExecutor(activity)
        val authenticators = if (deviceCredentialOnly) BiometricManager.Authenticators.DEVICE_CREDENTIAL
            else BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title ?: localized.getString(R.string.biometric_prompt_title))
            .setSubtitle(subtitle ?: localized.getString(R.string.biometric_prompt_subtitle))
            .setAllowedAuthenticators(authenticators)
            .build()

        val challenge = synchronized(challenges) { challenges.beginDevicePrompt() }
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    activity.lifecycleScope.launch {
                        activity.lifecycle.withResumed {
                            if (activity.isFinishing || activity.isDestroyed) return@withResumed
                            synchronized(challenges) {
                                if (challenge != challenges.deviceGeneration) return@withResumed
                                challenges.invalidate()
                                AppPreferences.getInstance(activity).resetLockout()
                            }
                            onSuccess()
                        }
                    }
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    AppLogger.d("Biometric error code=$errorCode")
                    onError(errString.toString())
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    onError(localized.getString(R.string.biometric_authentication_failed))
                }
            }
        )

        try {
            prompt.authenticate(promptInfo)
        } catch (e: Exception) {
            AppLogger.e("Failed to trigger BiometricPrompt", e)
            onError(localized.getString(R.string.biometric_authentication_error))
        }
    }
}
