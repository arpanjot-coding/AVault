/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later,
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package io.avault.dialer.services.recording

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationChannelGroup
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import androidx.compose.ui.graphics.toArgb
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import io.avault.dialer.R
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.data.call.EnrichedCallData
import io.avault.dialer.system.permissions.PermissionChecks
import io.avault.dialer.ui.theme.Green40

class RecordingNotificationHelper(baseContext: Context) {
    private val appContext = baseContext.applicationContext
    private val appPreferences = AppPreferences.getInstance(appContext)
    private val context: Context get() = ContextCompat.getContextForLanguage(appContext)
    private val notificationIcon by lazy { BitmapFactory.decodeResource(appContext.resources, R.mipmap.ic_launcher) }

    companion object {
        const val CHANNEL_ID_SERVICE = "recording_channel_service"
        const val CHANNEL_ID_ERROR = "recording_channel_error"
        const val CHANNEL_ID_POST_RECORDING_FILE_ACTIONS = "recording_channel_post_recording_file_actions"

        const val SERVICE_NOTIFICATION_ID = 1
        const val ERROR_NOTIFICATION_ID = 2
        const val POST_RECORDING_FILE_ACTIONS_NOTIFICATION_ID = 3
        private const val REQUEST_CODE_OPEN_RECORDING = 1001
        private const val REQUEST_CODE_SHARE_RECORDING = 1002
        private const val REQUEST_CODE_DELETE_RECORDING = 1003
        private const val RECORDING_START_PROMPT_ID = 1
    }

    /**
     * Creates the Android notification channels for recording notifications.
     */
    fun createNotificationChannels() {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        val groupId = "recording_channel_group"
        val group = NotificationChannelGroup(groupId, context.getString(R.string.notification_channel_service))
        manager.createNotificationChannelGroup(group)

        val serviceChannel = NotificationChannel(
            CHANNEL_ID_SERVICE, context.getString(R.string.notification_channel_service), NotificationManager.IMPORTANCE_HIGH
        ).apply {
            this.group = groupId
            setSound(null, null)
            enableLights(false)
            enableVibration(false)
            setShowBadge(false)
            lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(serviceChannel)

        val errorChannel = NotificationChannel(
            CHANNEL_ID_ERROR, context.getString(R.string.notification_channel_errors), NotificationManager.IMPORTANCE_HIGH
        ).apply {
            this.group = groupId
            enableVibration(false)
            setShowBadge(true)
            lockscreenVisibility = NotificationCompat.VISIBILITY_PRIVATE
        }
        manager.createNotificationChannel(errorChannel)

        val postCallChannel = NotificationChannel(
            CHANNEL_ID_POST_RECORDING_FILE_ACTIONS,
            context.getString(R.string.notification_channel_saved),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            this.group = groupId
            setSound(null, null)
            enableLights(false)
            enableVibration(false)
            setShowBadge(true)
            lockscreenVisibility = NotificationCompat.VISIBILITY_PRIVATE
        }
        manager.createNotificationChannel(postCallChannel)
    }

    /**
     * Creates a notification for the recording service based on the current state.
     */
    fun getServiceNotification(state: RecordingServiceState): Notification {
        val titleRes: Int
        val contentRes: Int
        val actionIcon: Int?
        val actionText: String?
        val actionIntentAction: String?
        val subRes: Int = if (state.metadata == null || state.metadata?.isCrossCountry == true) {
            R.string.recording_notification_cross_country_tip
        } else {
            R.string.recording_notification_current_country_tip
        }

        when (state) {
            is RecordingServiceState.Finalizing -> {
                titleRes = R.string.avault_alert_stopped
                contentRes = R.string.recording_finalizing_message
                actionIcon = null
                actionText = null
                actionIntentAction = null
            }
            is RecordingServiceState.Starting -> {
                titleRes = R.string.recording_standby_notification_title
                contentRes = R.string.recording_notification_preparing
                actionIcon = null
                actionText = null
                actionIntentAction = null
            }
            is RecordingServiceState.Active -> {
                if (state.isPaused) {
                    titleRes = R.string.avault_alert_paused
                    contentRes = R.string.recording_notification_press_to_resume
                    actionIcon = R.drawable.ic_baseline_play_arrow
                    actionText = context.getString(R.string.general_resume)
                    actionIntentAction = RecordingForegroundService.ACTION_RESUME_RECORDING
                } else {
                    titleRes = R.string.avault_alert_started
                    contentRes = R.string.recording_notification_press_to_pause
                    actionIcon = R.drawable.ic_vault_stat
                    actionText = context.getString(R.string.general_pause)
                    actionIntentAction = RecordingForegroundService.ACTION_PAUSE_RECORDING
                }
            }
            is RecordingServiceState.Standby -> {
                titleRes = R.string.recording_notification_ready_title
                contentRes = R.string.recording_notification_press_to_start
                actionIcon = R.drawable.ic_vault_stat
                actionText = context.getString(R.string.general_record)
                actionIntentAction = RecordingForegroundService.ACTION_MANUAL_START
            }
        }

        // Broadcast deleteIntent avoids background service launch restrictions when swiped away.
        val deletePendingIntent = PendingIntent.getBroadcast(
            context,
            99,
            Intent(context, RecordingNotificationDismissReceiver::class.java).apply {
                action = RecordingForegroundService.ACTION_NOTIFICATION_DISMISSED
                identifier = RecordingForegroundService.ACTION_NOTIFICATION_DISMISSED
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_SERVICE)
            .setSmallIcon(R.drawable.ic_vault_stat)
            .setLargeIcon(notificationIcon)
            .setContentTitle(context.getString(titleRes))
            .setContentText(context.getString(contentRes))
            .setSubText(context.getString(subRes))
            .setOngoing(true)
            .setDeleteIntent(deletePendingIntent)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setAutoCancel(false)
            .setOnlyAlertOnce(true)
            .setColor(Green40.toArgb())
            .setColorized(state.isRecordingActive && !state.isRecordingPaused)
            .setSilent(state.isStarting || state.isRecordingActive)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)

        if (actionText != null && actionIntentAction != null && actionIcon != null) {
            val actionPendingIntent = PendingIntent.getService(
                context,
                1,
                Intent(context, RecordingForegroundService::class.java).apply {
                    action = actionIntentAction
                    identifier = state.actionId
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(actionIcon, actionText, actionPendingIntent)
        }

        return builder.build()
    }

    /**
     * Handles showing toasts and haptic cues for recording state transitions.
     */
    fun handleStateChangeToasts(oldState: RecordingServiceState, newState: RecordingServiceState) {
        if (oldState == newState) return

        when (newState) {
            is RecordingServiceState.Standby -> {
                if (newState.metadata == null) {
                    if (oldState.isRecordingActive) {
                        vibrate(VibrationEffect.createWaveform(longArrayOf(0, 300, 150, 300), intArrayOf(0, 64, 0, 128), -1))
                    }
                } else {
                    val dirLabel = context.getString(newState.metadata.direction.labelResId)
                    showToast(context.getString(R.string.recording_toast_standby, dirLabel))
                }
            }

            is RecordingServiceState.Active -> {
                val wasActiveAndPaused = oldState.isRecordingPaused

                if (newState.isPaused && !wasActiveAndPaused) {
                    showToast(context.getString(R.string.recording_toast_paused))
                    vibrate(VibrationEffect.createWaveform(longArrayOf(0, 300, 150, 300), intArrayOf(0, 64, 0, 128), -1))
                } else if (!newState.isPaused && wasActiveAndPaused) {
                    showToast(context.getString(R.string.recording_toast_resumed))
                    vibrate(VibrationEffect.createWaveform(longArrayOf(0, 300, 150, 300), intArrayOf(0, 64, 0, 128), -1))
                } else if (!newState.isPaused) {
                    showToast(context.getString(R.string.avault_alert_started))
                    vibrate(VibrationEffect.createWaveform(longArrayOf(0, 300, 150, 300), intArrayOf(0, 64, 0, 128), -1))
                }
            }

            is RecordingServiceState.Finalizing -> {
                if (oldState is RecordingServiceState.Active) {
                    showToast(context.getString(R.string.avault_alert_stopped))
                    vibrate(VibrationEffect.createWaveform(longArrayOf(0, 200, 100, 200), intArrayOf(0, 128, 0, 64), -1))
                }
            }

            else -> {}
        }
    }

    /**
     * Shows a post-call notification allowing the user to play, share, or delete the recording.
     */
    fun showPostCallNotification(fileUri: Uri, callMetadata: EnrichedCallData) {
        if (!PermissionChecks.hasNotificationPermission(context)) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val number = callMetadata.getBestNumber()
        val callerText = when {
            callMetadata.callerName != null && number.isNotEmpty() -> "${callMetadata.callerName} ($number)"
            callMetadata.callerName != null -> callMetadata.callerName
            number.isNotEmpty() -> number
            else -> context.getString(R.string.post_recording_notification_unknown_caller)
        }

        val playIntent = io.avault.dialer.ui.ExportRecordingActivity.playIntent(context, fileUri)
        val playPendingIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE_OPEN_RECORDING,
            playIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val shareIntent = Intent(context, io.avault.dialer.ui.ExportRecordingActivity::class.java).apply {
            putExtra(Intent.EXTRA_STREAM, fileUri)
            identifier = fileUri.toString()
        }
        val sharePendingIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE_SHARE_RECORDING,
            shareIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val deleteIntent = Intent(context, DeleteDialogConfirmationActivity::class.java).apply {
            putExtra(Intent.EXTRA_STREAM, fileUri)
            identifier = fileUri.toString()
        }
        val deletePendingIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE_DELETE_RECORDING,
            deleteIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_POST_RECORDING_FILE_ACTIONS)
            .setSmallIcon(R.drawable.ic_vault_stat)
            .setLargeIcon(BitmapFactory.decodeResource(context.resources, R.mipmap.ic_launcher))
            .setContentTitle(context.getString(R.string.avault_alert_stopped))
            .setContentText(callerText)
            .setAutoCancel(true)
            .addAction(android.R.drawable.ic_media_play, context.getString(R.string.general_play), playPendingIntent)
            .addAction(android.R.drawable.ic_menu_share, context.getString(R.string.general_share), sharePendingIntent)
            .addAction(android.R.drawable.ic_menu_delete, context.getString(R.string.general_delete), deletePendingIntent)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .build()

        runCatching {
            manager.notify(POST_RECORDING_FILE_ACTIONS_NOTIFICATION_ID, notification)
        }
    }

    fun showStoppedNotification() {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_SERVICE)
            .setSmallIcon(R.drawable.ic_vault_stat)
            .setContentTitle(context.getString(R.string.avault_alert_stopped))
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setTimeoutAfter(5_000)
            .build()
        runCatching { manager.notify(SERVICE_NOTIFICATION_ID, notification) }
            .onFailure { manager.cancel(SERVICE_NOTIFICATION_ID) }
    }

    /**
     * Shows a short Toast message on the UI thread.
     */
    fun showToast(message: String) {
        if (!appPreferences.isShowToastsEnabled()) return

        Handler(Looper.getMainLooper()).post {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Posts a user-visible recording error notification.
     */
    fun showRecordingStartPrompt(owner: String, startIntent: Intent, appName: String? = null) {
        if (!PermissionChecks.hasNotificationPermission(appContext)) return
        createNotificationChannels()
        val retry = PendingIntent.getForegroundService(
            appContext,
            RECORDING_START_PROMPT_ID,
            Intent(startIntent).apply {
                action = RecordingForegroundService.ACTION_START_RECORDING
                identifier = owner
                putExtra(RecordingForegroundService.EXTRA_USER_INITIATED, true)
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_ONE_SHOT,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_ERROR)
            .setSmallIcon(R.drawable.ic_vault_stat)
            .setContentTitle(
                if (appName != null) context.getString(R.string.incall_app_record_prompt, appName)
                else context.getString(R.string.recording_background_start_title)
            )
            .setContentText(context.getString(
                if (appName != null) R.string.incall_app_record_prompt_body else R.string.recording_background_start_body
            ))
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setContentIntent(retry)
            .setAutoCancel(true)
            .build()
        appContext.getSystemService(NotificationManager::class.java)?.notify(owner, RECORDING_START_PROMPT_ID, notification)
    }

    fun dismissRecordingStartPrompt(owner: String) {
        appContext.getSystemService(NotificationManager::class.java)?.cancel(owner, RECORDING_START_PROMPT_ID)
    }

    fun showErrorNotification(message: String) {
        if (PermissionChecks.hasNotificationPermission(context)) {
            val notification = NotificationCompat.Builder(context, CHANNEL_ID_ERROR)
                .setSmallIcon(R.drawable.ic_outline_error)
                .setContentTitle(context.getString(R.string.recording_error_title))
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setAutoCancel(false)
                .setCategory(NotificationCompat.CATEGORY_ERROR)
                .build()
            runCatching {
                context.getSystemService(NotificationManager::class.java)
                    ?.notify(ERROR_NOTIFICATION_ID, notification)
            }
        }
        vibrate(VibrationEffect.createWaveform(longArrayOf(0, 100, 800), intArrayOf(0, 46, 184), -1))
    }

    /**
     * Triggers a vibration if enabled in settings and supported by hardware.
     */
    fun vibrate(effect: VibrationEffect) {
        if (!appPreferences.isVibrationEnabled()) return

        if (Build.VERSION.SDK_INT >= 31) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            val vibrator = manager?.defaultVibrator
            if (vibrator?.hasVibrator() == true) {
                runCatching { vibrator.vibrate(effect) }
            }
        } else {
            @Suppress("DEPRECATION")
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (vibrator?.hasVibrator() == true) {
                runCatching { vibrator.vibrate(effect) }
            }
        }
    }
}
