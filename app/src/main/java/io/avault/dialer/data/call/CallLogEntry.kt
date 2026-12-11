/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later,
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package io.avault.dialer.data.call

import android.content.Context
import io.avault.dialer.R
import io.avault.dialer.data.recording.RecordingAudioCheck
import java.io.File
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import java.util.Locale
import java.util.UUID

data class CallLogEntry(
    val id: String = UUID.randomUUID().toString(),
    val contactName: String,
    val phoneNumberOrSource: String,
    val appType: String, // "Cellular", "WhatsApp", "Telegram", "Signal", "VoIP"
    val timestamp: Long,
    val durationSeconds: Long,
    val filePath: String,
    val fileSize: Long,
    val callDirection: String = "INCOMING", // "INCOMING", "OUTGOING", "MISSED"
    val audioRoute: String = "Unknown",
    val isBookmarked: Boolean = false,
    val audioCheck: RecordingAudioCheck = RecordingAudioCheck.UNCHECKED,
) {
    val hasSavedAudio: Boolean get() = audioCheck != RecordingAudioCheck.EMPTY
    fun isOutgoing(): Boolean = callDirection.equals("OUTGOING", ignoreCase = true)
    fun isIncoming(): Boolean = callDirection.equals("INCOMING", ignoreCase = true)

    fun getFormattedTime(): String {
        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
    }

    fun getFormattedDate(): String {
        val zone = ZoneId.systemDefault()
        val callDate = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
        val today = LocalDate.now(zone)
        return if (callDate == today) {
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
        } else {
            SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(timestamp))
        }
    }

    fun getFormattedDate(context: Context): String {
        val zone = ZoneId.systemDefault()
        val callDate = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
        val today = LocalDate.now(zone)
        val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
        return when {
            callDate == today -> timeStr
            callDate == today.minusDays(1) -> context.getString(R.string.date_yesterday_time, timeStr)
            else -> SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(timestamp))
        }
    }

    fun getDateGroup(context: Context): String {
        val zone = ZoneId.systemDefault()
        val callDate = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
        val today = LocalDate.now(zone)
        return when {
            callDate == today -> context.getString(R.string.date_group_today)
            callDate == today.minusDays(1) -> context.getString(R.string.date_group_yesterday)
            else -> {
                val sdfDate = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
                sdfDate.format(Date(timestamp))
            }
        }
    }

    internal fun subSecondDurationLabel(locale: Locale): String? {
        // Finalisation truncates to whole seconds. A legacy zero alone is not evidence of audio.
        if (durationSeconds != 0L || fileSize <= 0L || filePath.isBlank() || audioCheck != RecordingAudioCheck.SIGNAL) return null
        // Keep the comparison sign to the left of the localised digits in RTL text.
        return "\u2066<" + String.format(locale, "%02d:%02d", 0, 1) + "\u2069"
    }

    fun getFormattedDuration(): String {
        subSecondDurationLabel(Locale.getDefault())?.let { return it }
        if (durationSeconds <= 0) return "00:00"
        val min = durationSeconds / 60
        val sec = durationSeconds % 60
        return String.format(Locale.US, "%02d:%02d", min, sec)
    }

    fun getFormattedSize(): String {
        val mb = fileSize / (1024.0 * 1024.0)
        return if (mb >= 1.0) {
            String.format(Locale.US, "%.1f MB", mb)
        } else {
            val kb = fileSize / 1024.0
            String.format(Locale.US, "%.0f KB", kb)
        }
    }

    fun getAvatarInitial(): String {
        val trimmed = contactName.trim()
        return if (trimmed.isNotEmpty()) {
            trimmed.take(1).uppercase(Locale.getDefault())
        } else "?"
    }

    fun fileExists(): Boolean = getEffectiveFile().exists()

    fun getEffectiveFile(): File {
        val f = File(filePath)
        if (f.exists()) return f
        val fullVault = File(f.parentFile, "${f.name}.vault")
        if (fullVault.exists()) return fullVault
        val legacyVault = File(f.parentFile, "${f.nameWithoutExtension}.vault")
        if (legacyVault.exists()) return legacyVault
        return f
    }
}
