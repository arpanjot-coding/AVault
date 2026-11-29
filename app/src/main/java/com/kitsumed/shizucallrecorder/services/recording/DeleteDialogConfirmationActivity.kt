/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later, 
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package com.kitsumed.shizucallrecorder.services.recording

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import androidx.core.content.IntentCompat
import androidx.lifecycle.lifecycleScope
import com.kitsumed.shizucallrecorder.R
import com.kitsumed.shizucallrecorder.data.AppPreferences
import com.kitsumed.shizucallrecorder.data.call.CallLogRepository
import com.kitsumed.shizucallrecorder.system.security.AppLockManager
import com.kitsumed.shizucallrecorder.system.storage.HierarchicalStorageManager
import com.kitsumed.shizucallrecorder.ui.screens.LockScreen
import com.kitsumed.shizucallrecorder.ui.theme.AVaultTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * This is a simple activity that shows a confirmation dialog to the user before deleting a recording file.
 */
class DeleteDialogConfirmationActivity : AppCompatActivity() {
    private var deleting by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // We do NOT call setContent() here, and we define a transparent theme (dialog) in the manifest for this activity.

        val fileUri: Uri? = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
        if (fileUri == null) {
            finish()
            return
        }

        if (AppPreferences(this).isHideRecentsContentEnabled()) {
            window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        }
        setContent {
            val unlocked by AppLockManager.isUnlocked.collectAsState()
            AVaultTheme {
                if (AppPreferences(this).isAppLockEnabled() && !unlocked) {
                    LockScreen(onUnlocked = { AppLockManager.unlock() })
                } else {
                    AlertDialog(
                        onDismissRequest = { if (!deleting) finish() },
                        title = { Text(stringResource(R.string.delete_recording_confirmation_title)) },
                        text = { Text(stringResource(R.string.delete_recording_confirmation_message)) },
                        confirmButton = {
                            TextButton(enabled = !deleting, onClick = {
                                deleting = true
                                lifecycleScope.launch {
                                    val deleted = withContext(Dispatchers.IO) {
                                        runCatching {
                                            val repository = CallLogRepository.getInstance(this@DeleteDialogConfirmationActivity)
                                            val entry = repository.getAll().firstOrNull {
                                                runCatching { HierarchicalStorageManager.getShareableUri(this@DeleteDialogConfirmationActivity, it.getEffectiveFile()) == fileUri }.getOrDefault(false)
                                            }
                                            entry != null && repository.delete(entry.id)
                                        }.getOrDefault(false)
                                    }
                                    Toast.makeText(this@DeleteDialogConfirmationActivity, if (deleted) R.string.general_deleted else R.string.delete_recording_confirmation_failed, Toast.LENGTH_LONG).show()
                                    if (deleted) getSystemService(android.app.NotificationManager::class.java).cancel(RecordingNotificationHelper.POST_RECORDING_FILE_ACTIONS_NOTIFICATION_ID)
                                    finish()
                                }
                            }) { Text(stringResource(R.string.general_delete)) }
                        },
                        dismissButton = { TextButton(enabled = !deleting, onClick = { finish() }) { Text(stringResource(R.string.general_cancel)) } }
                    )
                }
            }
        }
    }
    override fun onResume() { super.onResume(); AppLockManager.onAppForegrounded(this) }
    override fun onPause() { super.onPause(); AppLockManager.onAppBackgrounded() }
}
