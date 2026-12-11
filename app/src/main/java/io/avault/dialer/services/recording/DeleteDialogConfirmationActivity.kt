/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later,
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package io.avault.dialer.services.recording

import android.app.NotificationManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.core.content.IntentCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import io.avault.dialer.R
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.data.call.CallLogEntry
import io.avault.dialer.data.call.CallLogRepository
import io.avault.dialer.system.security.AppLockManager
import io.avault.dialer.ui.screens.LockScreen
import io.avault.dialer.ui.theme.AVaultTheme
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Confirmation dialog activity triggered from post-recording notifications before deleting a recording.
 */
class DeleteDialogConfirmationActivity : AppCompatActivity() {
    private var deleting by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val fileUri: Uri? = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
        if (fileUri == null) {
            finish()
            return
        }

        AppLockManager.init(this)
        val prefs = AppPreferences.getInstance(applicationContext)
        updateRecentsPrivacyFlag(prefs.isAppLockEnabled(), prefs.isHideRecentsContentEnabled())

        setContent {
            val preferences = remember { AppPreferences.getInstance(applicationContext) }
            val themeSettings by preferences.themeSettingsFlow.collectAsStateWithLifecycle()
            val appLockEnabled by preferences.appLockEnabledFlow.collectAsStateWithLifecycle()
            val hideRecents by preferences.hideRecentsContentFlow.collectAsStateWithLifecycle()
            val unlocked by AppLockManager.isUnlocked.collectAsStateWithLifecycle()

            LaunchedEffect(appLockEnabled, hideRecents) {
                updateRecentsPrivacyFlag(appLockEnabled, hideRecents)
            }

            val darkTheme = when (themeSettings.themeMode) {
                AppPreferences.ThemeMode.LIGHT -> false
                AppPreferences.ThemeMode.DARK -> true
                AppPreferences.ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            AVaultTheme(
                darkTheme = darkTheme,
                dynamicColor = themeSettings.dynamicColorEnabled
            ) {
                if (appLockEnabled && !unlocked) {
                    LockScreen(onUnlocked = { AppLockManager.unlock() })
                } else {
                    var entry by remember(fileUri) { mutableStateOf<CallLogEntry?>(null) }
                    var loading by remember(fileUri) { mutableStateOf(true) }
                    LaunchedEffect(fileUri) {
                        entry = withContext(Dispatchers.IO) {
                            runCatching {
                                CallLogRepository.getInstance(applicationContext).findByUri(fileUri)
                            }.getOrNull()
                        }
                        loading = false
                    }
                    AlertDialog(
                        onDismissRequest = { if (!deleting) finish() },
                        title = { Text(stringResource(R.string.delete_recording_confirmation_title)) },
                        text = {
                            val selected = entry
                            when {
                                loading -> CircularProgressIndicator()
                                selected == null -> Text(stringResource(R.string.playback_err_file_missing))
                                else -> {
                                    val name = selected.contactName.takeUnless { it.isBlank() || it == "Unknown" }
                                        ?: selected.phoneNumberOrSource.ifBlank { stringResource(R.string.dialer_unknown_caller) }
                                    val date = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                                        .format(Date(selected.timestamp))
                                    Text(
                                        "$name\n$date\n\n${stringResource(R.string.delete_recording_confirmation_message)}",
                                        modifier = Modifier.verticalScroll(rememberScrollState()),
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(
                                enabled = entry != null && !deleting,
                                onClick = {
                                    val selected = entry ?: return@TextButton
                                    if (deleting || (preferences.isAppLockEnabled() && !AppLockManager.isUnlocked.value)) {
                                        return@TextButton
                                    }
                                    deleting = true
                                    lifecycleScope.launch {
                                        val deleted = withContext(Dispatchers.IO) {
                                            runCatching {
                                                val repository = CallLogRepository.getInstance(this@DeleteDialogConfirmationActivity)
                                                repository.deleteIfUnchanged(selected)
                                            }.getOrDefault(false)
                                        }
                                        Toast.makeText(
                                            this@DeleteDialogConfirmationActivity,
                                            if (deleted) R.string.general_deleted else R.string.delete_recording_confirmation_failed,
                                            Toast.LENGTH_LONG
                                        ).show()
                                        if (deleted) {
                                            getSystemService(NotificationManager::class.java)
                                                ?.cancel(RecordingNotificationHelper.POST_RECORDING_FILE_ACTIONS_NOTIFICATION_ID)
                                        }
                                        finish()
                                    }
                                }
                            ) { Text(stringResource(R.string.general_delete)) }
                        },
                        dismissButton = {
                            TextButton(enabled = !deleting, onClick = { finish() }) {
                                Text(stringResource(R.string.general_cancel))
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val prefs = AppPreferences.getInstance(applicationContext)
        updateRecentsPrivacyFlag(prefs.isAppLockEnabled(), prefs.isHideRecentsContentEnabled())
        AppLockManager.onAppForegrounded(this)
    }

    override fun onPause() {
        super.onPause()
        AppLockManager.onAppBackgrounded()
    }

    private fun updateRecentsPrivacyFlag(appLockEnabled: Boolean, hideRecents: Boolean) {
        if (appLockEnabled && hideRecents) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }
}
