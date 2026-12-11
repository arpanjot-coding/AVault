/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later,
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package io.avault.dialer.ui.viewmodels

import io.avault.dialer.services.callDetection.VoipCallMonitor

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.AndroidViewModel
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.data.recording.RecordingCodec
import io.avault.dialer.data.recording.RecordingSource
import io.avault.dialer.utils.AppLogger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.max

/**
 * Interface defining all user actions that can be triggered from the Settings screen.
 */
interface SettingsActions {
    fun setManualRecordingStart(enabled: Boolean)
    fun setAutoRecordIncoming(enabled: Boolean)
    fun setAutoRecordOutgoing(enabled: Boolean)
    fun setVibrationEnabled(enabled: Boolean)
    fun setIgnoreAnonymousIncoming(enabled: Boolean)
    fun setIgnoreCrossCountryIncoming(enabled: Boolean)
    fun setIgnoreCrossCountryOutgoing(enabled: Boolean)
    fun setIgnoreContactsModeIncoming(modeEnum: AppPreferences.IgnoreContactsMode)
    fun setIgnoreContactsModeOutgoing(modeEnum: AppPreferences.IgnoreContactsMode)
    fun setAudioSource(source: String)
    fun setAudioCodec(codec: String)
    fun setAudioBitRate(bitRate: Int)
    fun setThemeMode(mode: AppPreferences.ThemeMode)
    fun setDynamicColorEnabled(enabled: Boolean)
    fun setShowToastsEnabled(enabled: Boolean)
    fun setAppLanguage(languageCode: String)
    fun getAppVersion(): String
    fun setPreferHelperBridgeEnabled(enabled: Boolean)
    fun setDtmfTonesEnabled(enabled: Boolean)
    fun setRecordThirdPartyCalls(enabled: Boolean)
    fun setPostRecordingFileNotification(enabled: Boolean)
    fun setOverlayEnabled(enabled: Boolean)
    fun setPlaybackCaptureAllowed(enabled: Boolean)
    fun setAudioChannelSplitEnabled(enabled: Boolean)
    fun setAppLockEnabled(enabled: Boolean)
    fun setBiometricLockEnabled(enabled: Boolean)
    fun setAutoLockTimeoutSeconds(seconds: Int)
    fun setEncryptionEnabled(enabled: Boolean)
    fun setHideRecentsContentEnabled(enabled: Boolean)
    fun setAutoDeleteEnabled(enabled: Boolean)
    fun setAutoDeleteDays(days: Int)
}

class SettingsViewModel(application: Application) : AndroidViewModel(application), SettingsActions {

    private val appContext = application.applicationContext
    val preferences = AppPreferences.getInstance(appContext)

    private val _updateTrigger = MutableStateFlow(0)
    val updateTrigger: StateFlow<Int> = _updateTrigger.asStateFlow()

    override fun getAppVersion(): String {
        return try {
            val packageInfo = appContext.packageManager.getPackageInfo(appContext.packageName, 0)
            appContext.getString(
                io.avault.dialer.R.string.app_version,
                packageInfo.versionName ?: "",
                packageInfo.longVersionCode
            )
        } catch (_: android.content.pm.PackageManager.NameNotFoundException) {
            appContext.getString(io.avault.dialer.R.string.app_version_unknown)
        }
    }

    fun refresh() {
        _updateTrigger.update { it + 1 }
    }

    override fun setManualRecordingStart(enabled: Boolean) {
        preferences.setManualRecordingStartEnabled(enabled)
        refresh()
    }

    override fun setAutoRecordIncoming(enabled: Boolean) {
        preferences.setAutoRecordIncomingEnabled(enabled)
        refresh()
    }

    override fun setAutoRecordOutgoing(enabled: Boolean) {
        preferences.setAutoRecordOutgoingEnabled(enabled)
        refresh()
    }

    override fun setVibrationEnabled(enabled: Boolean) {
        preferences.setVibrationEnabled(enabled)
        refresh()
    }

    override fun setIgnoreAnonymousIncoming(enabled: Boolean) {
        preferences.setIgnoreAnonymousIncomingEnabled(enabled)
        if (!enabled) preferences.setIgnoreCrossCountryIncomingEnabled(false)
        refresh()
    }

    override fun setIgnoreCrossCountryIncoming(enabled: Boolean) {
        preferences.setIgnoreCrossCountryIncomingEnabled(enabled)
        refresh()
    }

    override fun setIgnoreCrossCountryOutgoing(enabled: Boolean) {
        preferences.setIgnoreCrossCountryOutgoingEnabled(enabled)
        refresh()
    }

    override fun setIgnoreContactsModeIncoming(modeEnum: AppPreferences.IgnoreContactsMode) {
        preferences.setIgnoreContactsModeIncoming(modeEnum)
        refresh()
    }

    override fun setIgnoreContactsModeOutgoing(modeEnum: AppPreferences.IgnoreContactsMode) {
        preferences.setIgnoreContactsModeOutgoing(modeEnum)
        refresh()
    }

    override fun setAudioSource(source: String) {
        val sourceEnum = RecordingSource.fromKey(source)
        if (sourceEnum == null) {
            AppLogger.w("Invalid audio source key: $source")
            return
        }
        preferences.setAudioSource(sourceEnum)
        if (!sourceEnum.isChannelSplitAllowed) {
            applyChannelSplit(false)
        }
        refresh()
    }

    override fun setAudioCodec(codec: String) {
        applyAudioCodec(codec)
        refresh()
    }

    override fun setAudioBitRate(bitRate: Int) {
        preferences.setAudioBitRate(bitRate)
        refresh()
    }

    override fun setThemeMode(mode: AppPreferences.ThemeMode) {
        preferences.setThemeMode(mode)
        refresh()
    }

    override fun setDynamicColorEnabled(enabled: Boolean) {
        preferences.setDynamicColorEnabled(enabled)
        refresh()
    }

    override fun setShowToastsEnabled(enabled: Boolean) {
        preferences.setShowToastsEnabled(enabled)
        refresh()
    }

    override fun setAppLanguage(languageCode: String) {
        val localeList = if (languageCode.isEmpty()) {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(languageCode)
        }
        AppCompatDelegate.setApplicationLocales(localeList)
        refresh()
    }

    override fun setAppLockEnabled(enabled: Boolean) {
        preferences.setAppLockEnabled(enabled)
        refresh()
    }

    override fun setBiometricLockEnabled(enabled: Boolean) {
        preferences.setBiometricLockEnabled(enabled)
        refresh()
    }

    override fun setAutoLockTimeoutSeconds(seconds: Int) {
        preferences.setAutoLockTimeoutSeconds(seconds.coerceAtLeast(0))
        refresh()
    }

    override fun setEncryptionEnabled(enabled: Boolean) {
        preferences.setEncryptionEnabled(enabled)
        refresh()
    }

    override fun setHideRecentsContentEnabled(enabled: Boolean) {
        preferences.setHideRecentsContentEnabled(enabled)
        refresh()
    }

    override fun setAutoDeleteEnabled(enabled: Boolean) {
        preferences.setAutoDeleteEnabled(enabled)
        refresh()
    }

    override fun setAutoDeleteDays(days: Int) {
        preferences.setAutoDeleteDays(days)
        refresh()
    }

    override fun setPreferHelperBridgeEnabled(enabled: Boolean) {
        preferences.setPreferHelperBridgeEnabled(enabled)
        refresh()
    }

    override fun setDtmfTonesEnabled(enabled: Boolean) {
        preferences.setDtmfTonesEnabled(enabled)
        refresh()
    }

    override fun setRecordThirdPartyCalls(enabled: Boolean) {
        preferences.setRecordThirdPartyCallsEnabled(enabled)
        VoipCallMonitor.reconcile(appContext)
        refresh()
    }

    override fun setPostRecordingFileNotification(enabled: Boolean) {
        preferences.setPostRecordingFileActionsNotificationEnabled(enabled)
        refresh()
    }

    override fun setOverlayEnabled(enabled: Boolean) {
        preferences.setOverlayEnabled(enabled)
        refresh()
    }

    override fun setPlaybackCaptureAllowed(enabled: Boolean) {
        preferences.setPlaybackCaptureAllowed(enabled)
        refresh()
    }

    override fun setAudioChannelSplitEnabled(enabled: Boolean) {
        applyChannelSplit(enabled)
        refresh()
    }

    private fun applyAudioCodec(codec: String) {
        val parsedCodec = RecordingCodec.fromKey(codec)
        preferences.setAudioCodec(parsedCodec)
        val minStereoBitRate = parsedCodec.minStereoBitRate
        val recommendedBitrate = if (preferences.isAudioChannelSplitEnabled() && minStereoBitRate != null) {
            max(parsedCodec.defaultBitRate, minStereoBitRate)
        } else {
            parsedCodec.defaultBitRate
        }
        preferences.setAudioBitRate(recommendedBitrate)
    }

    private fun applyChannelSplit(enabled: Boolean) {
        preferences.setAudioChannelSplitEnabled(enabled)
        val audioCodec = preferences.getAudioCodec()
        val minStereoBitRate = audioCodec.minStereoBitRate
        if (enabled) {
            if (minStereoBitRate != null && preferences.getAudioBitRate() < minStereoBitRate) {
                preferences.setAudioBitRate(minStereoBitRate)
            }
        } else {
            if (audioCodec.isStereoOnly) {
                applyAudioCodec(RecordingCodec.entries.first { !it.isStereoOnly }.key)
            } else {
                preferences.setAudioBitRate(audioCodec.defaultBitRate)
            }
        }
    }
}
