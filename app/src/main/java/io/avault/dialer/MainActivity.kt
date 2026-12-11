/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer

import android.app.role.RoleManager
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.onboarding.DefaultPhonePrompt
import io.avault.dialer.review.ReviewVisit
import io.avault.dialer.system.buildDefaultDialerIntent
import io.avault.dialer.system.launchSmartIntent
import io.avault.dialer.system.permissions.PermissionChecks
import io.avault.dialer.system.security.AppLockManager
import io.avault.dialer.ui.theme.AVaultTheme
import io.avault.dialer.utils.SponsorNotificationHelper
import java.util.UUID

class MainActivity : AppCompatActivity() {

    private var pendingDialNumber by mutableStateOf<String?>(null)
    private var pendingOpenKeypad by mutableStateOf(false)
    private var pendingOpenSponsor by mutableStateOf(false)
    private var phonePrompt = DefaultPhonePrompt()
    private var reviewVisit by mutableStateOf<ReviewVisit?>(null)
    private val phoneRoleLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        // The dashboard and setup screen both read the live role again on resume.
        phonePrompt.onResult()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        AppLockManager.init(this)
        val initialPrefs = AppPreferences.getInstance(applicationContext)
        updateRecentsPrivacyFlag(
            appLockEnabled = initialPrefs.isAppLockEnabled(),
            hideRecents = initialPrefs.isHideRecentsContentEnabled(),
        )
        if (savedInstanceState == null) {
            handleIncomingIntent(intent)
        } else {
            savedInstanceState.getString(STATE_PHONE_PROMPT)?.let {
                phonePrompt = DefaultPhonePrompt(DefaultPhonePrompt.State.valueOf(it))
            }
            pendingDialNumber = savedInstanceState.getString(STATE_DIAL_NUMBER)
            pendingOpenKeypad = savedInstanceState.getBoolean(STATE_OPEN_KEYPAD)
            pendingOpenSponsor = savedInstanceState.getBoolean(STATE_OPEN_SPONSOR)
        }

        setContent {
            val prefs = remember { AppPreferences.getInstance(applicationContext) }
            val themeSettings by prefs.themeSettingsFlow.collectAsStateWithLifecycle()
            val appLockEnabled by prefs.appLockEnabledFlow.collectAsStateWithLifecycle()
            val hideRecents by prefs.hideRecentsContentFlow.collectAsStateWithLifecycle()

            LaunchedEffect(appLockEnabled, hideRecents) {
                updateRecentsPrivacyFlag(appLockEnabled, hideRecents)
            }

            val darkTheme = when (themeSettings.themeMode) {
                AppPreferences.ThemeMode.DARK -> true
                AppPreferences.ThemeMode.LIGHT -> false
                AppPreferences.ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            AVaultTheme(
                darkTheme = darkTheme,
                dynamicColor = themeSettings.dynamicColorEnabled,
            ) {
                AppNavigation(
                    reviewVisit = reviewVisit,
                    onDashboardResumed = { requestDefaultPhone(automatic = true) },
                    onRequestDefaultPhone = { requestDefaultPhone(automatic = false) },
                    pendingDialNumber = pendingDialNumber,
                    onConsumeDialNumber = { pendingDialNumber = null },
                    pendingOpenKeypad = pendingOpenKeypad,
                    onConsumeOpenKeypad = { pendingOpenKeypad = false },
                    pendingOpenSponsor = pendingOpenSponsor,
                    onConsumeOpenSponsor = { pendingOpenSponsor = false },
                )
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(STATE_DIAL_NUMBER, pendingDialNumber)
        outState.putBoolean(STATE_OPEN_KEYPAD, pendingOpenKeypad)
        outState.putBoolean(STATE_OPEN_SPONSOR, pendingOpenSponsor)
        outState.putString(STATE_PHONE_PROMPT, phonePrompt.state.name)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        reviewVisit = null
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        phonePrompt.onUserLeaveHint()
    }

    override fun onStop() {
        phonePrompt.onStop(isChangingConfigurations)
        super.onStop()
    }

    private fun requestDefaultPhone(automatic: Boolean) {
        if (isFinishing || isDestroyed || !AppLockManager.isUnlocked.value) return
        if (automatic && phonePrompt.state != DefaultPhonePrompt.State.PENDING) return
        val available = getSystemService(RoleManager::class.java)?.isRoleAvailable(RoleManager.ROLE_DIALER) == true
        if (!phonePrompt.begin(automatic, available || !automatic, PermissionChecks.isDefaultDialer(this))) return
        runCatching { phoneRoleLauncher.launch(buildDefaultDialerIntent()) }
            .onFailure {
                phonePrompt.onResult()
                // Never send a user to Settings unprompted on a device without a role picker.
                if (!automatic) launchSmartIntent(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
            }
    }

    override fun onResume() {
        // A permission result, app unlock, in-call interruption or recreation isn't a new visit.
        val regularOpen = phonePrompt.state == DefaultPhonePrompt.State.PENDING
        phonePrompt.onResume()
        super.onResume()
        val prefs = AppPreferences.getInstance(applicationContext)
        updateRecentsPrivacyFlag(
            appLockEnabled = prefs.isAppLockEnabled(),
            hideRecents = prefs.isHideRecentsContentEnabled(),
        )
        AppLockManager.onAppForegrounded(this)
        reviewVisit = if (regularOpen && AppLockManager.isUnlocked.value &&
            prefs.isDisclaimerAccepted() && !prefs.isSetupPending() &&
            !pendingOpenKeypad && !pendingOpenSponsor && pendingDialNumber == null
        ) ReviewVisit(UUID.randomUUID().toString()) else null
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        // Never interrupt someone who started using the dialler while Recents was loading.
        reviewVisit?.skip()
    }

    override fun onPause() {
        reviewVisit = null
        super.onPause()
        AppLockManager.onAppBackgrounded()
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        // Opening a tel: link or a call button must go straight to the keypad.
        phonePrompt.onEntry(
            regularOpen = (intent.action == Intent.ACTION_MAIN || intent.action == null) &&
                !intent.getBooleanExtra(SponsorNotificationHelper.EXTRA_OPEN_SPONSOR, false)
        )
        if (intent.getBooleanExtra(SponsorNotificationHelper.EXTRA_OPEN_SPONSOR, false)) {
            pendingOpenSponsor = true
        }
        when (intent.action) {
            Intent.ACTION_CALL_BUTTON -> {
                pendingOpenKeypad = true
            }

            Intent.ACTION_DIAL, Intent.ACTION_VIEW -> {
                val data = intent.data
                if (data == null) {
                    if (intent.action == Intent.ACTION_DIAL) {
                        pendingOpenKeypad = true
                    }
                } else if (data.scheme.equals("tel", ignoreCase = true)) {
                    val number = data.schemeSpecificPart?.trim()
                    if (!number.isNullOrEmpty()) {
                        pendingDialNumber = number
                    } else if (intent.action == Intent.ACTION_DIAL) {
                        pendingOpenKeypad = true
                    }
                }
            }
        }
    }

    private fun updateRecentsPrivacyFlag(appLockEnabled: Boolean, hideRecents: Boolean) {
        if (appLockEnabled && hideRecents) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    private companion object {
        const val STATE_DIAL_NUMBER = "pendingDialNumber"
        const val STATE_OPEN_KEYPAD = "pendingOpenKeypad"
        const val STATE_OPEN_SPONSOR = "pendingOpenSponsor"
        const val STATE_PHONE_PROMPT = "defaultPhonePrompt"
    }
}
