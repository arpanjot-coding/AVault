/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later,
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package io.avault.dialer.data

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.annotation.StringRes
import androidx.annotation.VisibleForTesting
import androidx.annotation.WorkerThread
import androidx.core.content.edit
import io.avault.dialer.R
import io.avault.dialer.data.recording.CapturePlan
import io.avault.dialer.data.recording.RecordingCodec
import io.avault.dialer.data.recording.RecordingSource
import io.avault.dialer.services.callDetection.CallDetectionMode
import io.avault.dialer.utils.AppLogger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.TimeUnit

data class ThemeSettings(
    val themeMode: AppPreferences.ThemeMode,
    val dynamicColorEnabled: Boolean,
)

data class AutoDeleteSettings(
    val enabled: Boolean,
    val days: Int,
) {
    val effectiveRetentionDays: Int get() = if (enabled) days else 0
}

/**
 * AppPreferences wraps [SharedPreferences] to provide typed and reactive access to all
 * user-configurable settings stored on the device.
 */
class AppPreferences(context: Context) {

    companion object {
        private const val PREFS_NAME = "avault_prefs"
        private const val KEY_DEFAULTS_V4_APPLIED = "defaults_v4_applied"
        private const val KEY_DEFAULTS_V5_APPLIED = "defaults_v5_applied"
        internal val SUPPORT_REMINDER_INTERVAL_MS = TimeUnit.DAYS.toMillis(365)
        internal val SUPPORT_REMINDER_INITIAL_OFFSET_MS = TimeUnit.DAYS.toMillis(300)

        @Volatile
        private var instance: AppPreferences? = null

        fun getInstance(context: Context): AppPreferences {
            return instance ?: synchronized(this) {
                instance ?: AppPreferences(context.applicationContext).also { instance = it }
            }
        }

        @VisibleForTesting
        internal fun resetInstanceForTests() {
            synchronized(this) {
                instance = null
            }
        }
    }

    /**
     * Single source of truth for all default settings values.
     */
    object DefaultsValue {
        // --- Onboarding & Legal ---
        const val DISCLAIMER_ACCEPTED = false

        // Calculates (Install Time - 300 days) to leave ~65 days before the 365-day reminder threshold,
        // without underflowing if package metadata is unavailable.
        fun LAST_FORCED_REMINDER_SUPPORT_PROJECT_TIME(
            context: Context,
            nowMs: Long = System.currentTimeMillis(),
        ): Long {
            val installTime = runCatching {
                context.packageManager.getPackageInfo(context.packageName, 0).firstInstallTime
            }.getOrNull()?.takeIf { it > 0L } ?: nowMs
            return (installTime - SUPPORT_REMINDER_INITIAL_OFFSET_MS).coerceAtLeast(0L)
        }

        // --- Storage & General ---
        const val VIBRATION_ENABLED = true
        val CALL_DETECTION_MODE = CallDetectionMode.getDefaultModeForDevice().key
        const val RECORD_THIRD_PARTY_CALLS = true

        const val POST_RECORDING_FILE_ACTIONS_NOTIFICATION_ENABLED = false
        const val AUTO_RECORD_INCOMING = true
        const val AUTO_RECORD_OUTGOING = true

        // --- Filters & Contacts ---
        const val IGNORE_ANONYMOUS_INCOMING = false
        const val IGNORE_CROSS_COUNTRY_INCOMING = false
        const val IGNORE_CROSS_COUNTRY_OUTGOING = false
        val IGNORE_CONTACTS_MODE_INCOMING = IgnoreContactsMode.NONE
        val IGNORE_CONTACTS_MODE_OUTGOING = IgnoreContactsMode.NONE
        val IGNORED_CONTACTS_INCOMING = emptySet<String>()
        val IGNORED_CONTACTS_OUTGOING = emptySet<String>()

        // --- Developer & Debug (read-only flags for AppLogger) ---
        const val LOGGING_ENABLED = false
        const val DEBUG_ENABLED = false

        // --- Audio Quality / Capture Config ---
        val AUDIO_SOURCE = RecordingSource.VOICE_CALL
        val PLAYBACK_CAPTURE_ALLOWED = CapturePlan.AudioPlayback.isSupportedForAndroidVersion()
        const val AUDIO_CHANNEL_SPLIT = false
        val AUDIO_CODEC = RecordingCodec.OPUS
        val AUDIO_BITRATE = RecordingCodec.OPUS.defaultBitRate

        // --- UI & Appearance ---
        val THEME_MODE = ThemeMode.DARK
        const val DYNAMIC_COLOR = false
        const val SHOW_TOASTS = false
        const val SHOW_RECORDING_OVERLAY = false
        const val OVERLAY_Y_POSITION = -1

        // --- Security & Dialer Bridge ---
        const val PREFER_HELPER_BRIDGE = true
        const val DTMF_TONES_ENABLED = true

        // --- App Lock & Biometrics ---
        const val APP_LOCK_ENABLED = false
        const val BIOMETRIC_LOCK_ENABLED = true
        const val APP_LOCK_PIN_HASH = ""
        const val APP_LOCK_PIN_SALT = ""
        const val ENCRYPTION_ENABLED = true
        const val HIDE_RECENTS_CONTENT = true
        const val AUTO_LOCK_TIMEOUT_SECONDS = 0
        const val FAILED_PIN_ATTEMPTS = 0
        const val LOCKOUT_UNTIL_TIMESTAMP = 0L

        // --- Auto-Delete / Storage Cleanup ---
        const val AUTO_DELETE_ENABLED = false
        const val AUTO_DELETE_DAYS = 30
    }

    enum class Key(val id: String) {
        // --- Onboarding & Legal ---
        DISCLAIMER_ACCEPTED("disclaimer_accepted"),
        SETUP_PENDING("setup_pending"),

        LAST_FORCED_REMINDER_SUPPORT_PROJECT_TIME_INAPP("last_forced_reminder_support_project_time_inapp"),
        LAST_FORCED_REMINDER_SUPPORT_PROJECT_TIME_NOTIFICATION("last_forced_reminder_support_project_time_notification"),

        // --- Others ---
        VIBRATION_ENABLED("vibration_enabled"),
        POST_RECORDING_FILE_ACTIONS_NOTIFICATION_ENABLED("post_recording_file_actions_notification_enabled"),
        AUTO_RECORD_INCOMING("auto_record_incoming"),
        AUTO_RECORD_OUTGOING("auto_record_outgoing"),
        MANUAL_RECORDING_START("manual_recording_start"),
        IGNORE_ANONYMOUS_INCOMING("ignore_anonymous_incoming"),
        IGNORE_CROSS_COUNTRY_INCOMING("ignore_cross_country_incoming"),
        IGNORE_CROSS_COUNTRY_OUTGOING("ignore_cross_country_outgoing"),
        IGNORE_CONTACTS_MODE_INCOMING("ignore_contacts_mode_incoming"),
        IGNORE_CONTACTS_MODE_OUTGOING("ignore_contacts_mode_outgoing"),
        IGNORED_CONTACTS_INCOMING("ignored_contacts_incoming"),
        IGNORED_CONTACTS_OUTGOING("ignored_contacts_outgoing"),
        LOGGING_ENABLED("logging_enabled"),
        DEBUG_ENABLED("debug_enabled"),
        AUDIO_SOURCE("audio_source"),
        PLAYBACK_CAPTURE_ALLOWED("playback_capture_allowed"),
        AUDIO_CHANNEL_SPLIT("audio_channel_split"),
        AUDIO_CODEC("audio_codec"),
        AUDIO_BITRATE("audio_bitrate"),
        THEME_MODE("theme_mode"),
        DYNAMIC_COLOR("dynamic_color"),
        SHOW_TOASTS("show_toasts"),
        SHOW_RECORDING_OVERLAY("show_recording_overlay"),
        OVERLAY_Y_POSITION("overlay_y_position"),
        PREFER_HELPER_BRIDGE("prefer_helper_bridge"),
        HAS_CONNECTED_HELPER("has_connected_helper"),
        SPAM_PROTECTION_ENABLED("spam_protection_enabled"),
        SPAM_BLOCKED_NUMBERS("spam_blocked_numbers"),
        DTMF_TONES_ENABLED("dtmf_tones_enabled"),
        CALL_DETECTION_MODE("call_detection_mode"),
        RECORD_THIRD_PARTY_CALLS("record_third_party_calls"),
        APP_LOCK_ENABLED("app_lock_enabled"),
        BIOMETRIC_LOCK_ENABLED("biometric_lock_enabled"),
        APP_LOCK_PIN_HASH("app_lock_pin_hash"),
        APP_LOCK_PIN_SALT("app_lock_pin_salt"),
        ENCRYPTION_ENABLED("encryption_enabled"),
        HIDE_RECENTS_CONTENT("hide_recents_content"),
        AUTO_LOCK_TIMEOUT_SECONDS("auto_lock_timeout_seconds"),
        FAILED_PIN_ATTEMPTS("failed_pin_attempts"),
        LOCKOUT_UNTIL_TIMESTAMP("lockout_until_timestamp"),
        AUTO_DELETE_ENABLED("auto_delete_enabled"),
        AUTO_DELETE_DAYS("auto_delete_days"),
    }

    // -------- Nested enums

    /**
     * Controls which contacts are excluded from automatic recording for a given call direction.
     */
    enum class IgnoreContactsMode(val key: String) {
        /** Record all contacts; ignore no one. */
        NONE("none"),
        /** Skip recording for all numbers that appear in the device's Contacts. */
        ALL("all"),
        /** Skip recording only for the numbers explicitly added to the ignore list. */
        SELECTED("selected");

        companion object {
            /**
             * Parses a key string back into an enum constant, defaulting safely to [NONE].
             */
            fun fromKey(key: String?): IgnoreContactsMode =
                entries.firstOrNull { it.key == key } ?: NONE
        }
    }

    /**
     * Controls the app theme.
     */
    enum class ThemeMode(val key: String, @param:StringRes val displayNameResId: Int) {
        SYSTEM("system", R.string.settings_theme_mode_system),
        LIGHT("light", R.string.settings_theme_mode_light),
        DARK("dark", R.string.settings_theme_mode_dark);

        companion object {
            /**
             * Parses a key string back into an enum constant, defaulting safely to [DARK].
             */
            fun fromKey(key: String?): ThemeMode =
                entries.firstOrNull { it.key == key } ?: DARK
        }
    }

    // -------- SharedPreferences instance & reactive flows

    private val appContext: Context = context.applicationContext ?: context
    private val prefs: SharedPreferences = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _themeSettingsFlow: MutableStateFlow<ThemeSettings>
    val themeSettingsFlow: StateFlow<ThemeSettings>

    private val _appLockEnabledFlow: MutableStateFlow<Boolean>
    val appLockEnabledFlow: StateFlow<Boolean>

    private val _hideRecentsContentFlow: MutableStateFlow<Boolean>
    val hideRecentsContentFlow: StateFlow<Boolean>

    private val _encryptionEnabledFlow: MutableStateFlow<Boolean>
    val encryptionEnabledFlow: StateFlow<Boolean>

    private val _preferHelperBridgeFlow: MutableStateFlow<Boolean>
    val preferHelperBridgeFlow: StateFlow<Boolean>

    private val _spamProtectionEnabledFlow: MutableStateFlow<Boolean>
    val spamProtectionEnabledFlow: StateFlow<Boolean>

    private val _spamBlockedNumbersFlow: MutableStateFlow<Set<String>>
    val spamBlockedNumbersFlow: StateFlow<Set<String>>

    private val _autoDeleteSettingsFlow: MutableStateFlow<AutoDeleteSettings>
    val autoDeleteSettingsFlow: StateFlow<AutoDeleteSettings>

    private val preferenceChangeListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        when (key) {
            null -> refreshAllReactiveFlows()
            Key.THEME_MODE.id, Key.DYNAMIC_COLOR.id -> _themeSettingsFlow.value = currentThemeSettings()
            Key.APP_LOCK_ENABLED.id -> _appLockEnabledFlow.value = isAppLockEnabled()
            Key.HIDE_RECENTS_CONTENT.id -> _hideRecentsContentFlow.value = isHideRecentsContentEnabled()
            Key.ENCRYPTION_ENABLED.id -> _encryptionEnabledFlow.value = isEncryptionEnabled()
            Key.PREFER_HELPER_BRIDGE.id -> _preferHelperBridgeFlow.value = isPreferHelperBridgeEnabled()
            Key.SPAM_PROTECTION_ENABLED.id -> _spamProtectionEnabledFlow.value = isSpamProtectionEnabled()
            Key.SPAM_BLOCKED_NUMBERS.id -> _spamBlockedNumbersFlow.value = getSpamBlockedNumbers()
            Key.AUTO_DELETE_ENABLED.id, Key.AUTO_DELETE_DAYS.id -> {
                _autoDeleteSettingsFlow.value = currentAutoDeleteSettings()
            }
        }
    }

    init {
        if (!prefs.getBoolean(KEY_DEFAULTS_V4_APPLIED, false)) {
            prefs.edit {
                putBoolean(Key.RECORD_THIRD_PARTY_CALLS.id, true)
                putBoolean(Key.POST_RECORDING_FILE_ACTIONS_NOTIFICATION_ENABLED.id, false)
                putBoolean(Key.VIBRATION_ENABLED.id, true)
                putBoolean(Key.AUTO_RECORD_INCOMING.id, true)
                putBoolean(Key.AUTO_RECORD_OUTGOING.id, true)
                putBoolean(Key.PREFER_HELPER_BRIDGE.id, true)
                putBoolean(Key.DTMF_TONES_ENABLED.id, true)
                putString(Key.THEME_MODE.id, ThemeMode.DARK.key)
                putBoolean(Key.DYNAMIC_COLOR.id, false)
                putBoolean(KEY_DEFAULTS_V4_APPLIED, true)
            }
        }
        if (!prefs.getBoolean(KEY_DEFAULTS_V5_APPLIED, false)) {
            prefs.edit {
                putBoolean(Key.SHOW_TOASTS.id, false)
                putBoolean(KEY_DEFAULTS_V5_APPLIED, true)
            }
        }

        _themeSettingsFlow = MutableStateFlow(currentThemeSettings())
        themeSettingsFlow = _themeSettingsFlow.asStateFlow()

        _appLockEnabledFlow = MutableStateFlow(isAppLockEnabled())
        appLockEnabledFlow = _appLockEnabledFlow.asStateFlow()

        _hideRecentsContentFlow = MutableStateFlow(isHideRecentsContentEnabled())
        hideRecentsContentFlow = _hideRecentsContentFlow.asStateFlow()

        _encryptionEnabledFlow = MutableStateFlow(isEncryptionEnabled())
        encryptionEnabledFlow = _encryptionEnabledFlow.asStateFlow()

        _preferHelperBridgeFlow = MutableStateFlow(isPreferHelperBridgeEnabled())
        preferHelperBridgeFlow = _preferHelperBridgeFlow.asStateFlow()

        _spamProtectionEnabledFlow = MutableStateFlow(isSpamProtectionEnabled())
        spamProtectionEnabledFlow = _spamProtectionEnabledFlow.asStateFlow()

        _spamBlockedNumbersFlow = MutableStateFlow(getSpamBlockedNumbers())
        spamBlockedNumbersFlow = _spamBlockedNumbersFlow.asStateFlow()

        _autoDeleteSettingsFlow = MutableStateFlow(currentAutoDeleteSettings())
        autoDeleteSettingsFlow = _autoDeleteSettingsFlow.asStateFlow()

        prefs.registerOnSharedPreferenceChangeListener(preferenceChangeListener)
    }

    private fun currentThemeSettings(): ThemeSettings = ThemeSettings(
        themeMode = getThemeMode(),
        dynamicColorEnabled = isDynamicColorEnabled(),
    )

    private fun currentAutoDeleteSettings(): AutoDeleteSettings = AutoDeleteSettings(
        enabled = isAutoDeleteEnabled(),
        days = getAutoDeleteDays(),
    )

    private fun refreshAllReactiveFlows() {
        _themeSettingsFlow.value = currentThemeSettings()
        _appLockEnabledFlow.value = isAppLockEnabled()
        _hideRecentsContentFlow.value = isHideRecentsContentEnabled()
        _encryptionEnabledFlow.value = isEncryptionEnabled()
        _preferHelperBridgeFlow.value = isPreferHelperBridgeEnabled()
        _spamProtectionEnabledFlow.value = isSpamProtectionEnabled()
        _spamBlockedNumbersFlow.value = getSpamBlockedNumbers()
        _autoDeleteSettingsFlow.value = currentAutoDeleteSettings()
    }

    // -------- Helpers to simplify reading/writing

    private fun getBoolean(key: Key, default: Boolean = false) = prefs.getBoolean(key.id, default)
    private fun setBoolean(key: Key, value: Boolean) = prefs.edit { putBoolean(key.id, value) }

    private fun getString(key: Key, default: String? = null) = prefs.getString(key.id, default)
    private fun setString(key: Key, value: String?) = prefs.edit { putString(key.id, value) }

    private fun getInt(key: Key, default: Int = 0) = prefs.getInt(key.id, default)
    private fun setInt(key: Key, value: Int) = prefs.edit { putInt(key.id, value) }

    private fun getLong(key: Key, default: Long = 0L) = prefs.getLong(key.id, default)
    private fun setLong(key: Key, value: Long) = prefs.edit { putLong(key.id, value) }

    private fun getStringSet(key: Key, default: Set<String> = emptySet()) =
        prefs.getStringSet(key.id, default)?.toSet().orEmpty()

    private fun setStringSet(key: Key, value: Set<String>) = prefs.edit { putStringSet(key.id, value) }

    // ==========================================
    // -------- Accessors (By Category) ---------
    // ==========================================

    // -------- Onboarding & Disclaimer --------

    /** Checks if the user has accepted the disclaimer. */
    fun isDisclaimerAccepted() = getBoolean(Key.DISCLAIMER_ACCEPTED, DefaultsValue.DISCLAIMER_ACCEPTED)

    fun setDisclaimerAccepted(accepted: Boolean) = setBoolean(Key.DISCLAIMER_ACCEPTED, accepted)

    fun acceptDisclaimerAndStartSetup() = prefs.edit {
        putBoolean(Key.DISCLAIMER_ACCEPTED.id, true)
        putBoolean(Key.SETUP_PENDING.id, true)
    }

    fun isSetupPending() = getBoolean(Key.SETUP_PENDING)

    fun completeSetup() = setBoolean(Key.SETUP_PENDING, false)

    /** Gets the timestamp of the last forced reminder about support project shown in-app. */
    fun getLastForcedReminderSupportProjectTimeInApp(): Long =
        resolveSupportReminderTimestamp(Key.LAST_FORCED_REMINDER_SUPPORT_PROJECT_TIME_INAPP)

    /** Sets the timestamp of the last forced reminder about support project shown in-app. */
    fun setLastForcedReminderSupportProjectTimeInApp(time: Long) =
        setLong(Key.LAST_FORCED_REMINDER_SUPPORT_PROJECT_TIME_INAPP, time.coerceAtLeast(0L))

    /** Gets the timestamp of the last forced reminder about support project shown in notifications. */
    fun getLastForcedReminderSupportProjectTimeNotification(): Long =
        resolveSupportReminderTimestamp(Key.LAST_FORCED_REMINDER_SUPPORT_PROJECT_TIME_NOTIFICATION)

    /** Sets the timestamp of the last forced reminder about support project shown in notifications. */
    fun setLastForcedReminderSupportProjectTimeNotification(time: Long) =
        setLong(Key.LAST_FORCED_REMINDER_SUPPORT_PROJECT_TIME_NOTIFICATION, time.coerceAtLeast(0L))

    /**
     * Checks whether the 365-day support reminder interval has elapsed without overflowing.
     */
    fun isSupportReminderDue(lastReminderTimeMs: Long, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (lastReminderTimeMs < 0L || lastReminderTimeMs > nowMs) return false
        return (nowMs - lastReminderTimeMs) >= SUPPORT_REMINDER_INTERVAL_MS
    }

    private fun resolveSupportReminderTimestamp(key: Key): Long {
        val now = System.currentTimeMillis()
        if (!prefs.contains(key.id)) {
            val initial = DefaultsValue.LAST_FORCED_REMINDER_SUPPORT_PROJECT_TIME(appContext, now)
            setLong(key, initial)
            return initial
        }
        val stored = getLong(key, 0L)
        // Recover timestamps corrupted by historical Long.MIN_VALUE arithmetic underflow or major clock rollbacks.
        if (stored < 0L || stored > now + TimeUnit.DAYS.toMillis(1)) {
            val recovered = DefaultsValue.LAST_FORCED_REMINDER_SUPPORT_PROJECT_TIME(appContext, now)
            setLong(key, recovered)
            return recovered
        }
        return stored
    }

    // -------- Storage & General --------

    /** Checks if vibration is enabled for notifications/actions. */
    fun isVibrationEnabled() = getBoolean(Key.VIBRATION_ENABLED, DefaultsValue.VIBRATION_ENABLED)

    /** Sets whether vibration is enabled. */
    fun setVibrationEnabled(enabled: Boolean) = setBoolean(Key.VIBRATION_ENABLED, enabled)

    /** Checks if post-recording file actions notification is enabled. */
    fun isPostRecordingFileActionsNotificationEnabled() =
        getBoolean(Key.POST_RECORDING_FILE_ACTIONS_NOTIFICATION_ENABLED, DefaultsValue.POST_RECORDING_FILE_ACTIONS_NOTIFICATION_ENABLED)

    /** Sets whether post-recording file actions notification is enabled. */
    fun setPostRecordingFileActionsNotificationEnabled(enabled: Boolean) =
        setBoolean(Key.POST_RECORDING_FILE_ACTIONS_NOTIFICATION_ENABLED, enabled)

    /**
     * Gets the current preferred detection mode, automatically falling back
     * to a supported system mode if the saved preference is unsupported or legacy.
     */
    fun getCallDetectionMode(): CallDetectionMode {
        val savedKey = getString(Key.CALL_DETECTION_MODE, DefaultsValue.CALL_DETECTION_MODE)
        val savedMode = CallDetectionMode.fromKey(savedKey)
        return if (savedMode.isSupportedOnCurrentApi()) {
            savedMode
        } else {
            AppLogger.w("Saved CallDetectionMode ${savedMode.key} is not supported on current API level, falling back to default.")
            CallDetectionMode.getDefaultModeForDevice()
        }
    }

    /**
     * Sets the call detection mode.
     * @throws IllegalArgumentException if the provided mode is not supported on the current API level.
     */
    fun setCallDetectionMode(mode: CallDetectionMode) {
        if (!mode.isSupportedOnCurrentApi()) {
            throw IllegalArgumentException("Mode ${mode.name} is not supported on API ${Build.VERSION.SDK_INT}")
        }
        setString(Key.CALL_DETECTION_MODE, mode.key)
    }

    /** Checks if recording of calls from third-party apps (e.g. WhatsApp, Signal) is enabled. */
    fun isRecordThirdPartyCallsEnabled() =
        getBoolean(Key.RECORD_THIRD_PARTY_CALLS, DefaultsValue.RECORD_THIRD_PARTY_CALLS)

    /** Sets whether recording of calls from third-party apps is enabled. */
    fun setRecordThirdPartyCallsEnabled(enabled: Boolean) =
        setBoolean(Key.RECORD_THIRD_PARTY_CALLS, enabled)

    // -------- Automation --------

    /** Checks if auto-recording for incoming calls is enabled. */
    fun isAutoRecordIncomingEnabled() =
        getBoolean(Key.AUTO_RECORD_INCOMING, DefaultsValue.AUTO_RECORD_INCOMING)

    /** Sets whether auto-recording for incoming calls is enabled. */
    fun setAutoRecordIncomingEnabled(enabled: Boolean) =
        setBoolean(Key.AUTO_RECORD_INCOMING, enabled)

    /** Checks if auto-recording for outgoing calls is enabled. */
    fun isAutoRecordOutgoingEnabled() =
        getBoolean(Key.AUTO_RECORD_OUTGOING, DefaultsValue.AUTO_RECORD_OUTGOING)

    /** Sets whether auto-recording for outgoing calls is enabled. */
    fun setAutoRecordOutgoingEnabled(enabled: Boolean) =
        setBoolean(Key.AUTO_RECORD_OUTGOING, enabled)

    fun isManualRecordingStartEnabled() = getBoolean(Key.MANUAL_RECORDING_START)

    fun setManualRecordingStartEnabled(enabled: Boolean) = setBoolean(Key.MANUAL_RECORDING_START, enabled)

    // -------- Filters & Contacts --------

    /** Checks if recording should be ignored for incoming anonymous calls. */
    fun isIgnoreAnonymousIncomingEnabled() =
        getBoolean(Key.IGNORE_ANONYMOUS_INCOMING, DefaultsValue.IGNORE_ANONYMOUS_INCOMING)

    /** Sets whether to ignore recording for incoming anonymous calls. */
    fun setIgnoreAnonymousIncomingEnabled(enabled: Boolean) =
        setBoolean(Key.IGNORE_ANONYMOUS_INCOMING, enabled)

    /** Checks if recording should be ignored for incoming cross-country calls. */
    fun isIgnoreCrossCountryIncomingEnabled() =
        getBoolean(Key.IGNORE_CROSS_COUNTRY_INCOMING, DefaultsValue.IGNORE_CROSS_COUNTRY_INCOMING)

    /** Sets whether to ignore recording for incoming cross-country calls. */
    fun setIgnoreCrossCountryIncomingEnabled(enabled: Boolean) =
        setBoolean(Key.IGNORE_CROSS_COUNTRY_INCOMING, enabled)

    /** Checks if recording should be ignored for outgoing cross-country calls. */
    fun isIgnoreCrossCountryOutgoingEnabled() =
        getBoolean(Key.IGNORE_CROSS_COUNTRY_OUTGOING, DefaultsValue.IGNORE_CROSS_COUNTRY_OUTGOING)

    /** Sets whether to ignore recording for outgoing cross-country calls. */
    fun setIgnoreCrossCountryOutgoingEnabled(enabled: Boolean) =
        setBoolean(Key.IGNORE_CROSS_COUNTRY_OUTGOING, enabled)

    /** Gets the contacts mode defining which incoming calls are ignored. */
    fun getIgnoreContactsModeIncoming() = IgnoreContactsMode.fromKey(
        getString(Key.IGNORE_CONTACTS_MODE_INCOMING, DefaultsValue.IGNORE_CONTACTS_MODE_INCOMING.key)
    )

    /** Sets the contacts mode defining which incoming calls are ignored. */
    fun setIgnoreContactsModeIncoming(mode: IgnoreContactsMode) =
        setString(Key.IGNORE_CONTACTS_MODE_INCOMING, mode.key)

    /** Gets the contacts mode defining which outgoing calls are ignored. */
    fun getIgnoreContactsModeOutgoing() = IgnoreContactsMode.fromKey(
        getString(Key.IGNORE_CONTACTS_MODE_OUTGOING, DefaultsValue.IGNORE_CONTACTS_MODE_OUTGOING.key)
    )

    /** Sets the contacts mode defining which outgoing calls are ignored. */
    fun setIgnoreContactsModeOutgoing(mode: IgnoreContactsMode) =
        setString(Key.IGNORE_CONTACTS_MODE_OUTGOING, mode.key)

    /** Gets the set of specific contact lookup IDs to ignore for incoming calls. */
    fun getIgnoredContactsIncoming() =
        getStringSet(Key.IGNORED_CONTACTS_INCOMING, DefaultsValue.IGNORED_CONTACTS_INCOMING)

    /** Sets the set of specific contact lookup IDs to ignore for incoming calls. */
    fun setIgnoredContactsIncoming(numbers: Set<String>) =
        setStringSet(Key.IGNORED_CONTACTS_INCOMING, numbers)

    /** Gets the set of specific contact lookup IDs to ignore for outgoing calls. */
    fun getIgnoredContactsOutgoing() =
        getStringSet(Key.IGNORED_CONTACTS_OUTGOING, DefaultsValue.IGNORED_CONTACTS_OUTGOING)

    /** Sets the set of specific contact lookup IDs to ignore for outgoing calls. */
    fun setIgnoredContactsOutgoing(numbers: Set<String>) =
        setStringSet(Key.IGNORED_CONTACTS_OUTGOING, numbers)

    // -------- Debug (read-only flags used by AppLogger / HelperBridge) --------

    /** Checks if logging features are enabled. */
    fun isLoggingEnabled() = getBoolean(Key.LOGGING_ENABLED, DefaultsValue.LOGGING_ENABLED)

    /** Checks if debug features are enabled. */
    fun isDebugEnabled() = getBoolean(Key.DEBUG_ENABLED, DefaultsValue.DEBUG_ENABLED)

    // -------- Audio Quality --------

    /** Gets the configured audio source. */
    fun getAudioSource(): RecordingSource {
        val audioSourceKey = getString(Key.AUDIO_SOURCE) ?: DefaultsValue.AUDIO_SOURCE.key
        return RecordingSource.fromKey(audioSourceKey) ?: DefaultsValue.AUDIO_SOURCE
    }

    /** Sets the configured audio source. */
    fun setAudioSource(source: RecordingSource) {
        setString(Key.AUDIO_SOURCE, source.key)
    }

    /** Gets the configured audio codec. */
    fun getAudioCodec(): RecordingCodec {
        val audioCodecKey = getString(Key.AUDIO_CODEC) ?: DefaultsValue.AUDIO_CODEC.key
        return RecordingCodec.fromKey(audioCodecKey)
    }

    /** Sets the configured audio codec. */
    fun setAudioCodec(codec: RecordingCodec) = setString(Key.AUDIO_CODEC, codec.key)

    /** Sets the configured audio codec from a preference key string. */
    fun setAudioCodec(codec: String) = setAudioCodec(RecordingCodec.fromKey(codec))

    /** Sets if the playback API can be used for audio capture when necessary. */
    fun setPlaybackCaptureAllowed(enabled: Boolean) = setBoolean(Key.PLAYBACK_CAPTURE_ALLOWED, enabled)

    /** Checks if the playback API can be used for audio capture when necessary. */
    fun isPlaybackCaptureAllowed() =
        getBoolean(Key.PLAYBACK_CAPTURE_ALLOWED, DefaultsValue.PLAYBACK_CAPTURE_ALLOWED)

    /** Sets if the audio should be recorded in separate channels for each participant. */
    fun setAudioChannelSplitEnabled(enabled: Boolean) = setBoolean(Key.AUDIO_CHANNEL_SPLIT, enabled)

    /** Checks if the audio should be recorded in separate channels for each participant. */
    fun isAudioChannelSplitEnabled() =
        getBoolean(Key.AUDIO_CHANNEL_SPLIT, DefaultsValue.AUDIO_CHANNEL_SPLIT)

    /** Gets the configured audio bitrate. */
    fun getAudioBitRate() = getInt(Key.AUDIO_BITRATE, DefaultsValue.AUDIO_BITRATE)

    /** Sets the configured audio bitrate. */
    fun setAudioBitRate(bitRate: Int) = setInt(Key.AUDIO_BITRATE, bitRate)

    // -------- UI & Appearance --------

    /** Gets the current UI theme mode. */
    fun getThemeMode() = ThemeMode.fromKey(getString(Key.THEME_MODE, DefaultsValue.THEME_MODE.key))

    /** Sets the current UI theme mode. */
    fun setThemeMode(mode: ThemeMode) {
        setString(Key.THEME_MODE, mode.key)
        _themeSettingsFlow.value = currentThemeSettings()
    }

    /** Checks if dynamic color (Material You) is enabled. */
    fun isDynamicColorEnabled() = getBoolean(Key.DYNAMIC_COLOR, DefaultsValue.DYNAMIC_COLOR)

    /** Sets whether dynamic color is enabled. */
    fun setDynamicColorEnabled(enabled: Boolean) {
        setBoolean(Key.DYNAMIC_COLOR, enabled)
        _themeSettingsFlow.value = currentThemeSettings()
    }

    /** Checks if toast notifications are enabled. */
    fun isShowToastsEnabled() = getBoolean(Key.SHOW_TOASTS, DefaultsValue.SHOW_TOASTS)

    /** Sets whether toast notifications are enabled. */
    fun setShowToastsEnabled(enabled: Boolean) = setBoolean(Key.SHOW_TOASTS, enabled)

    /** Checks if the recording overlay is enabled. */
    fun isOverlayEnabled() = getBoolean(Key.SHOW_RECORDING_OVERLAY, DefaultsValue.SHOW_RECORDING_OVERLAY)

    /** Sets whether the recording overlay is enabled. */
    fun setOverlayEnabled(enabled: Boolean) = setBoolean(Key.SHOW_RECORDING_OVERLAY, enabled)

    /** Gets the Y position of the recording overlay. */
    fun getOverlayYPosition() = getInt(Key.OVERLAY_Y_POSITION, DefaultsValue.OVERLAY_Y_POSITION)

    /** Sets the Y position of the recording overlay. */
    fun setOverlayYPosition(y: Int) = setInt(Key.OVERLAY_Y_POSITION, y)

    // -------- Companion Bridge & Dialer Options --------

    fun isPreferHelperBridgeEnabled() =
        getBoolean(Key.PREFER_HELPER_BRIDGE, DefaultsValue.PREFER_HELPER_BRIDGE)

    fun setPreferHelperBridgeEnabled(enabled: Boolean) =
        setBoolean(Key.PREFER_HELPER_BRIDGE, enabled)

    fun hasConnectedHelper() = getBoolean(Key.HAS_CONNECTED_HELPER)

    fun markHelperConnected() = setBoolean(Key.HAS_CONNECTED_HELPER, true)

    fun isSpamProtectionEnabled() = getBoolean(Key.SPAM_PROTECTION_ENABLED)

    fun setSpamProtectionEnabled(enabled: Boolean) = setBoolean(Key.SPAM_PROTECTION_ENABLED, enabled)

    fun getSpamBlockedNumbers(): Set<String> = getStringSet(Key.SPAM_BLOCKED_NUMBERS)

    @Synchronized
    fun setSpamNumberBlocked(number: String, blocked: Boolean) {
        val current = getSpamBlockedNumbers()
        val updated = if (blocked) current + number else current - number
        if (updated != current) setStringSet(Key.SPAM_BLOCKED_NUMBERS, updated)
    }

    fun isDtmfTonesEnabled() = getBoolean(Key.DTMF_TONES_ENABLED, DefaultsValue.DTMF_TONES_ENABLED)

    fun setDtmfTonesEnabled(enabled: Boolean) = setBoolean(Key.DTMF_TONES_ENABLED, enabled)

    // -------- App Lock, Biometrics & Encryption --------

    fun isAppLockEnabled() = getBoolean(Key.APP_LOCK_ENABLED, DefaultsValue.APP_LOCK_ENABLED)

    fun setAppLockEnabled(enabled: Boolean) {
        setBoolean(Key.APP_LOCK_ENABLED, enabled)
        _appLockEnabledFlow.value = enabled
    }

    fun isBiometricLockEnabled() =
        getBoolean(Key.BIOMETRIC_LOCK_ENABLED, DefaultsValue.BIOMETRIC_LOCK_ENABLED)

    fun setBiometricLockEnabled(enabled: Boolean) = setBoolean(Key.BIOMETRIC_LOCK_ENABLED, enabled)

    fun getAppLockPinHash() = getString(Key.APP_LOCK_PIN_HASH, DefaultsValue.APP_LOCK_PIN_HASH) ?: ""
    fun setAppLockPinHash(hash: String) = setString(Key.APP_LOCK_PIN_HASH, hash)

    fun getAppLockPinSalt() = getString(Key.APP_LOCK_PIN_SALT, DefaultsValue.APP_LOCK_PIN_SALT) ?: ""
    fun setAppLockPinSalt(salt: String) = setString(Key.APP_LOCK_PIN_SALT, salt)

    // SharedPreferences publishes all fields in a single editor transaction.
    internal fun replacePin(
        hash: String,
        salt: String,
        enableLock: Boolean = false,
        disableBiometrics: Boolean = false,
    ) = prefs.edit {
        putString(Key.APP_LOCK_PIN_HASH.id, hash)
        putString(Key.APP_LOCK_PIN_SALT.id, salt)
        if (enableLock) putBoolean(Key.APP_LOCK_ENABLED.id, true)
        if (disableBiometrics) putBoolean(Key.BIOMETRIC_LOCK_ENABLED.id, false)
        putInt(Key.FAILED_PIN_ATTEMPTS.id, 0)
        putLong(Key.LOCKOUT_UNTIL_TIMESTAMP.id, 0L)
    }

    /** An empty commit waits for all preceding apply() writes on this preferences file.
     * Never wait while holding the authentication monitor or on the UI thread. */
    @WorkerThread
    internal fun awaitPinWrites() {
        check(prefs.edit().commit()) { "Could not persist PIN state" }
    }

    fun isEncryptionEnabled() = getBoolean(Key.ENCRYPTION_ENABLED, DefaultsValue.ENCRYPTION_ENABLED)

    fun setEncryptionEnabled(enabled: Boolean) {
        setBoolean(Key.ENCRYPTION_ENABLED, enabled)
        _encryptionEnabledFlow.value = enabled
    }

    fun isHideRecentsContentEnabled() =
        getBoolean(Key.HIDE_RECENTS_CONTENT, DefaultsValue.HIDE_RECENTS_CONTENT)

    fun setHideRecentsContentEnabled(enabled: Boolean) {
        setBoolean(Key.HIDE_RECENTS_CONTENT, enabled)
        _hideRecentsContentFlow.value = enabled
    }

    fun getAutoLockTimeoutSeconds() =
        getInt(Key.AUTO_LOCK_TIMEOUT_SECONDS, DefaultsValue.AUTO_LOCK_TIMEOUT_SECONDS)

    fun setAutoLockTimeoutSeconds(seconds: Int) = setInt(Key.AUTO_LOCK_TIMEOUT_SECONDS, seconds)

    fun getFailedPinAttempts() =
        getInt(Key.FAILED_PIN_ATTEMPTS, DefaultsValue.FAILED_PIN_ATTEMPTS)

    fun setFailedPinAttempts(attempts: Int) = setInt(Key.FAILED_PIN_ATTEMPTS, attempts)

    fun getLockoutUntilTimestamp() =
        getLong(Key.LOCKOUT_UNTIL_TIMESTAMP, DefaultsValue.LOCKOUT_UNTIL_TIMESTAMP)

    fun setLockoutUntilTimestamp(timestamp: Long) = setLong(Key.LOCKOUT_UNTIL_TIMESTAMP, timestamp)

    internal fun updatePinLockout(attempts: Int, until: Long) = prefs.edit {
        putInt(Key.FAILED_PIN_ATTEMPTS.id, attempts)
        putLong(Key.LOCKOUT_UNTIL_TIMESTAMP.id, until)
    }

    fun resetLockout() = updatePinLockout(0, 0L)

    // -------- Auto-Delete / Storage Retention --------

    fun isAutoDeleteEnabled() = getBoolean(Key.AUTO_DELETE_ENABLED, DefaultsValue.AUTO_DELETE_ENABLED)

    fun setAutoDeleteEnabled(enabled: Boolean) {
        setBoolean(Key.AUTO_DELETE_ENABLED, enabled)
        _autoDeleteSettingsFlow.value = currentAutoDeleteSettings()
    }

    fun getAutoDeleteDays() = getInt(Key.AUTO_DELETE_DAYS, DefaultsValue.AUTO_DELETE_DAYS)

    fun setAutoDeleteDays(days: Int) {
        setInt(Key.AUTO_DELETE_DAYS, days)
        _autoDeleteSettingsFlow.value = currentAutoDeleteSettings()
    }

    fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        prefs.unregisterOnSharedPreferenceChangeListener(listener)
    }
}
