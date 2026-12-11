package io.avault.dialer

import android.app.Instrumentation
import android.os.Build
import android.os.Bundle
import android.util.Xml
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.system.security.AppLockManager
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.security.MessageDigest

/** Exercises real PBKDF2 and SharedPreferences on an opted-in emulator without an existing PIN. */
class PinRegressionInstrumentation : Instrumentation() {
    private var optedIn = false

    override fun onCreate(arguments: Bundle?) {
        optedIn = arguments?.getString("fixture") == "AVault-isolated-QA"
        super.onCreate(arguments)
        start()
    }

    override fun onStart() {
        val report = Bundle()
        try {
            check(optedIn && Build.HARDWARE in listOf("ranchu", "goldfish")) { "Disposable emulator required" }
            val ctx = targetContext
            val prefs = AppPreferences.getInstance(ctx)
            check(!prefs.isAppLockEnabled() && prefs.getAppLockPinHash().isEmpty() &&
                prefs.getAppLockPinSalt().isEmpty() && prefs.getFailedPinAttempts() == 0 &&
                prefs.getLockoutUntilTimestamp() == 0L) { "An empty app PIN configuration is required" }
            try {
                check(runBlocking { AppLockManager.setPinAsync(ctx, "2468") })
                checkPersistedCredentials(present = true)
                val wrong = runBlocking {
                    List(6) { async(Dispatchers.Default) { AppLockManager.verifyPin(ctx, "1111") } }.awaitAll()
                }
                check(wrong.none { it } && prefs.getFailedPinAttempts() == 5) { "Concurrent PIN budget" }
                check(AppLockManager.getRemainingLockoutSeconds(ctx) in 1..30 &&
                    !AppLockManager.verifyPin(ctx, "2468")) { "Correct PIN during lockout" }
                prefs.setLockoutUntilTimestamp(Long.MAX_VALUE)
                check(AppLockManager.getRemainingLockoutSeconds(ctx) in 1..60 &&
                    prefs.getLockoutUntilTimestamp() <= System.currentTimeMillis() + 60_000L) { "Clock rollback" }
                prefs.setLockoutUntilTimestamp(System.currentTimeMillis() - 1)
                check(AppLockManager.verifyPin(ctx, "2468") && prefs.getFailedPinAttempts() == 0 &&
                    prefs.getLockoutUntilTimestamp() == 0L) { "Expired lockout" }
                runBlocking {
                    // Both submit on this thread, then suspend for hashing. Invalidate the screen
                    // before this event loop can deliver either worker's result.
                    val verified = async(start = CoroutineStart.UNDISPATCHED) {
                        AppLockManager.verifyPinAsync(ctx, "2468")
                    }
                    val saved = async(start = CoroutineStart.UNDISPATCHED) {
                        AppLockManager.setPinAsync(ctx, "8642")
                    }
                    runOnMainSync { AppLockManager.lock() }
                    check(verified.await() == null && !saved.await()) { "Stale PIN operation" }
                }
                check(AppLockManager.verifyPin(ctx, "2468")) { "PIN changed despite relock" }
                val salt = prefs.getAppLockPinSalt()
                val legacy = MessageDigest.getInstance("SHA-256").digest((salt + "2468").toByteArray())
                    .joinToString("") { "%02x".format(it) }
                prefs.setAppLockPinHash(legacy)
                check(AppLockManager.verifyPin(ctx, "2468") && prefs.getAppLockPinHash() != legacy &&
                    AppLockManager.verifyPin(ctx, "2468")) { "Legacy PIN upgrade" }
            } finally {
                check(runBlocking { AppLockManager.setPinAsync(ctx, "") })
            }
            checkPersistedCredentials(present = false)
            check(!AppLockManager.hasPin(ctx) && prefs.getAppLockPinSalt().isEmpty()) { "Credential cleanup" }
            report.putString("result", "PASS: durable PIN install, concurrent attempts, lockout, clock rollback, expiry, stale verification and save, legacy upgrade, durable cleanup")
            finish(-1, report)
        } catch (error: Throwable) {
            report.putString("result", "FAIL: ${error.stackTraceToString()}")
            finish(0, report)
        }
    }

    // The ordinary getters only read process memory. Check disk before instrumentation
    // exits, without logging the test credential or reading another app's preferences.
    private fun checkPersistedCredentials(present: Boolean) {
        val keys = mutableSetOf(AppPreferences.Key.APP_LOCK_PIN_HASH.id, AppPreferences.Key.APP_LOCK_PIN_SALT.id)
        File(targetContext.dataDir, "shared_prefs/avault_prefs.xml").inputStream().use { input ->
            val xml = Xml.newPullParser()
            xml.setInput(input, "UTF-8")
            while (xml.next() != XmlPullParser.END_DOCUMENT) {
                if (xml.eventType != XmlPullParser.START_TAG || xml.name != "string") continue
                val key = xml.getAttributeValue(null, "name") ?: continue
                if (keys.remove(key)) check(xml.nextText().isNotEmpty() == present) { "Stale on-disk PIN state" }
            }
        }
        check(keys.isEmpty()) { "Missing on-disk PIN fields" }
    }
}
