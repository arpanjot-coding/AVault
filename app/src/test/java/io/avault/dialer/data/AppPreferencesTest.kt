/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.data

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import android.content.pm.PackageManager
import io.avault.dialer.data.recording.RecordingCodec
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.concurrent.CopyOnWriteArraySet
import java.util.concurrent.TimeUnit

class AppPreferencesTest {

    private lateinit var rawPrefs: InMemorySharedPreferences
    private lateinit var fakeContext: FakeAppContext

    @Before
    fun setUp() {
        AppPreferences.resetInstanceForTests()
        rawPrefs = InMemorySharedPreferences()
        fakeContext = FakeAppContext(rawPrefs)
    }

    @After
    fun tearDown() {
        AppPreferences.resetInstanceForTests()
    }

    @Test
    fun disclaimerDefaultsToFalse_andPersistsAcceptance() {
        val prefs = AppPreferences.getInstance(fakeContext)
        assertFalse(prefs.isDisclaimerAccepted())
        prefs.setDisclaimerAccepted(true)
        assertTrue(prefs.isDisclaimerAccepted())
        assertFalse(prefs.isSetupPending())
    }

    @Test
    fun firstRunRemainsPendingUntilTheUserFinishesSetup() {
        AppPreferences.getInstance(fakeContext).acceptDisclaimerAndStartSetup()

        val relaunched = AppPreferences(fakeContext)
        assertTrue(relaunched.isDisclaimerAccepted())
        assertTrue(relaunched.isSetupPending())

        relaunched.completeSetup()

        assertTrue(relaunched.isDisclaimerAccepted())
        assertFalse(relaunched.isSetupPending())
    }

    @Test
    fun enumFromKey_neverThrowsOnNullOrUnknownKeys() {
        assertEquals(AppPreferences.ThemeMode.DARK, AppPreferences.ThemeMode.fromKey(null))
        assertEquals(AppPreferences.ThemeMode.DARK, AppPreferences.ThemeMode.fromKey("unknown_theme"))
        assertEquals(AppPreferences.ThemeMode.LIGHT, AppPreferences.ThemeMode.fromKey("light"))

        assertEquals(AppPreferences.IgnoreContactsMode.NONE, AppPreferences.IgnoreContactsMode.fromKey(null))
        assertEquals(AppPreferences.IgnoreContactsMode.NONE, AppPreferences.IgnoreContactsMode.fromKey("bogus"))
        assertEquals(AppPreferences.IgnoreContactsMode.SELECTED, AppPreferences.IgnoreContactsMode.fromKey("selected"))
    }

    @Test
    fun supportReminder_avoidsLongMinValueUnderflowAndHonors365DayThreshold() {
        val nowMs = 1_750_000_000_000L
        val baseline = AppPreferences.DefaultsValue.LAST_FORCED_REMINDER_SUPPORT_PROJECT_TIME(
            context = fakeContext,
            nowMs = nowMs,
        )
        assertTrue(baseline > 0L)
        assertEquals(nowMs - TimeUnit.DAYS.toMillis(300), baseline)

        val prefs = AppPreferences.getInstance(fakeContext)
        assertFalse(prefs.isSupportReminderDue(baseline, nowMs))
        assertFalse(prefs.isSupportReminderDue(baseline, nowMs + TimeUnit.DAYS.toMillis(64)))
        assertTrue(prefs.isSupportReminderDue(baseline, nowMs + TimeUnit.DAYS.toMillis(65)))

        // Corrupted negative or far-future timestamps recover safely without trapping reminders.
        rawPrefs.edit().putLong(
            AppPreferences.Key.LAST_FORCED_REMINDER_SUPPORT_PROJECT_TIME_NOTIFICATION.id,
            -12345L
        ).apply()
        val recovered = prefs.getLastForcedReminderSupportProjectTimeNotification()
        assertTrue(recovered > 0L)
    }

    @Test
    fun reactiveFlowsAndAudioCodecAccessorsStaySynchronized() {
        val singleton = AppPreferences.getInstance(fakeContext)
        assertSame(singleton, AppPreferences.getInstance(fakeContext))

        assertEquals(ThemeSettings(AppPreferences.ThemeMode.DARK, false), singleton.themeSettingsFlow.value)
        assertFalse(singleton.appLockEnabledFlow.value)
        assertTrue(singleton.hideRecentsContentFlow.value)
        assertTrue(singleton.encryptionEnabledFlow.value)
        assertEquals(AutoDeleteSettings(enabled = false, days = 30), singleton.autoDeleteSettingsFlow.value)

        // Writes through a secondary AppPreferences(context) instance update singleton flows via listener.
        val secondary = AppPreferences(fakeContext)
        secondary.setThemeMode(AppPreferences.ThemeMode.LIGHT)
        secondary.setDynamicColorEnabled(true)
        secondary.setAppLockEnabled(true)
        secondary.setHideRecentsContentEnabled(false)
        secondary.setEncryptionEnabled(false)
        secondary.setAutoDeleteEnabled(true)
        secondary.setAutoDeleteDays(90)
        secondary.setAudioCodec(RecordingCodec.AAC)

        assertEquals(ThemeSettings(AppPreferences.ThemeMode.LIGHT, true), singleton.themeSettingsFlow.value)
        assertTrue(singleton.appLockEnabledFlow.value)
        assertFalse(singleton.hideRecentsContentFlow.value)
        assertFalse(singleton.encryptionEnabledFlow.value)
        assertEquals(AutoDeleteSettings(enabled = true, days = 90), singleton.autoDeleteSettingsFlow.value)
        assertEquals(90, singleton.autoDeleteSettingsFlow.value.effectiveRetentionDays)
        assertEquals(RecordingCodec.AAC, singleton.getAudioCodec())
    }

    private class FakeAppContext(
        private val prefs: SharedPreferences,
    ) : ContextWrapper(null) {
        override fun getApplicationContext(): Context = this
        override fun getSharedPreferences(name: String?, mode: Int): SharedPreferences = prefs
        override fun getPackageName(): String = "io.avault.dialer"
        override fun getPackageManager(): PackageManager =
            throw UnsupportedOperationException("No PackageManager in JVM unit test")
    }

    private class InMemorySharedPreferences : SharedPreferences {
        private val data = LinkedHashMap<String, Any?>()
        private val listeners = CopyOnWriteArraySet<SharedPreferences.OnSharedPreferenceChangeListener>()

        override fun getAll(): MutableMap<String, *> = HashMap(data)

        override fun getString(key: String?, defValue: String?): String? =
            (data[key] as? String) ?: defValue

        @Suppress("UNCHECKED_CAST")
        override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? {
            val stored = data[key] as? Set<String> ?: return defValues
            return LinkedHashSet(stored)
        }

        override fun getInt(key: String?, defValue: Int): Int = (data[key] as? Int) ?: defValue

        override fun getLong(key: String?, defValue: Long): Long = (data[key] as? Long) ?: defValue

        override fun getFloat(key: String?, defValue: Float): Float = (data[key] as? Float) ?: defValue

        override fun getBoolean(key: String?, defValue: Boolean): Boolean = (data[key] as? Boolean) ?: defValue

        override fun contains(key: String?): Boolean = data.containsKey(key)

        override fun edit(): SharedPreferences.Editor = EditorImpl()

        override fun registerOnSharedPreferenceChangeListener(
            listener: SharedPreferences.OnSharedPreferenceChangeListener?
        ) {
            if (listener != null) listeners.add(listener)
        }

        override fun unregisterOnSharedPreferenceChangeListener(
            listener: SharedPreferences.OnSharedPreferenceChangeListener?
        ) {
            if (listener != null) listeners.remove(listener)
        }

        private inner class EditorImpl : SharedPreferences.Editor {
            private val staged = LinkedHashMap<String, Any?>()
            private var cleared = false

            override fun putString(key: String?, value: String?): SharedPreferences.Editor = apply {
                if (key != null) staged[key] = value
            }

            override fun putStringSet(key: String?, values: MutableSet<String>?): SharedPreferences.Editor = apply {
                if (key != null) staged[key] = values?.let { LinkedHashSet(it) }
            }

            override fun putInt(key: String?, value: Int): SharedPreferences.Editor = apply {
                if (key != null) staged[key] = value
            }

            override fun putLong(key: String?, value: Long): SharedPreferences.Editor = apply {
                if (key != null) staged[key] = value
            }

            override fun putFloat(key: String?, value: Float): SharedPreferences.Editor = apply {
                if (key != null) staged[key] = value
            }

            override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor = apply {
                if (key != null) staged[key] = value
            }

            override fun remove(key: String?): SharedPreferences.Editor = apply {
                if (key != null) staged[key] = null
            }

            override fun clear(): SharedPreferences.Editor = apply {
                cleared = true
            }

            override fun commit(): Boolean {
                apply()
                return true
            }

            override fun apply() {
                val changedKeys = ArrayList<String?>()
                if (cleared) {
                    data.clear()
                    changedKeys.add(null)
                }
                for ((k, v) in staged) {
                    if (v == null) {
                        if (data.containsKey(k)) {
                            data.remove(k)
                            changedKeys.add(k)
                        }
                    } else if (data[k] != v) {
                        data[k] = v
                        changedKeys.add(k)
                    }
                }
                for (key in changedKeys) {
                    for (listener in listeners) {
                        listener.onSharedPreferenceChanged(this@InMemorySharedPreferences, key)
                    }
                }
            }
        }
    }
}
