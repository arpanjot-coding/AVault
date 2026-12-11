/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later,
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package io.avault.dialer.utils

import android.app.NotificationChannel
import android.app.NotificationChannelGroup
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import io.avault.dialer.MainActivity
import io.avault.dialer.R
import io.avault.dialer.system.permissions.PermissionChecks
import java.util.concurrent.TimeUnit

object SponsorNotificationHelper {
    private const val CHANNEL_ID_REMINDER = "support_project_reminder_channel"
    private const val REMINDER_NOTIFICATION_ID = 228
    const val EXTRA_OPEN_SPONSOR = "io.avault.dialer.EXTRA_OPEN_SPONSOR"

    fun showSupportReminderNotification(baseContext: Context) {
        val context = ContextCompat.getContextForLanguage(baseContext)
        if (!PermissionChecks.hasNotificationPermission(context)) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        val groupId = "app_info_channel_group"
        val group = NotificationChannelGroup(groupId, context.getString(R.string.sponsor_title))
        manager.createNotificationChannelGroup(group)

        val reminderChannel = NotificationChannel(
            CHANNEL_ID_REMINDER,
            context.getString(R.string.sponsor_title),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            this.group = groupId
            setShowBadge(true)
            lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(reminderChannel)

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_SPONSOR, true)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val daysUsed = getDaysSinceAppInstall(context)
        val daysUsedText = context.resources.getQuantityString(
            R.plurals.sponsor_days_used,
            daysUsed,
            daysUsed
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_REMINDER)
            .setSmallIcon(R.drawable.ic_outline_heart_smile)
            .setLargeIcon(BitmapFactory.decodeResource(context.resources, R.mipmap.ic_launcher))
            .setContentTitle(context.getString(R.string.sponsor_notification_call_to_action_title))
            .setContentText(context.getString(R.string.sponsor_notification_call_to_action))
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .setBigContentTitle(context.getString(R.string.sponsor_title))
                    .bigText("$daysUsedText ${context.getString(R.string.sponsor_notification_body)}")
            )
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .addAction(
                android.R.drawable.btn_star,
                context.getString(R.string.sponsor_notification_action),
                pendingIntent
            )
            .setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
            .build()

        runCatching {
            manager.notify(REMINDER_NOTIFICATION_ID, notification)
        }
    }

    private fun getDaysSinceAppInstall(context: Context): Int {
        return try {
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            val diffMs = (System.currentTimeMillis() - packageInfo.firstInstallTime).coerceAtLeast(0L)
            TimeUnit.MILLISECONDS.toDays(diffMs).coerceAtLeast(1L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        } catch (_: PackageManager.NameNotFoundException) {
            0
        }
    }
}
