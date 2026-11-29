/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later, 
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package com.kitsumed.shizucallrecorder.system.storage

import android.content.Context
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.core.content.FileProvider
import com.kitsumed.shizucallrecorder.data.call.CallDirection
import com.kitsumed.shizucallrecorder.data.call.EnrichedCallData
import com.kitsumed.shizucallrecorder.data.recording.RecordingCodec
import com.kitsumed.shizucallrecorder.utils.AppLogger
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

object HierarchicalStorageManager {

    data class OutputResult(
        val file: File,
        val uri: Uri,
        val descriptor: ParcelFileDescriptor,
        val displayName: String
    )

    fun getBaseRecordingsDirectory(context: Context): File {
        // Both unfinished audio and encrypted files must stay in the private vault.
        // Scoped storage may allow .ogg in public Recordings but reject .vault/.tmp.
        // Existing indexed paths remain readable; never rename legacy folders here.
        return File(context.filesDir, "Recordings").also {
            check(it.isDirectory || it.mkdirs()) { "Cannot create private recordings directory" }
        }
    }

    fun resolveAppType(metadata: EnrichedCallData): String {
        val pkg = metadata.packageName?.lowercase(Locale.ROOT) ?: ""
        return when {
            pkg.contains("whatsapp") -> "WhatsApp"
            pkg.contains("telegram") -> "Telegram"
            pkg.contains("signal") -> "Signal"
            pkg.contains("viber") -> "Viber"
            pkg.contains("skype") -> "Skype"
            metadata.isCallAudioVoIpBased -> "VoIP"
            else -> "Cellular"
        }
    }

    private fun sanitizePathComponent(raw: String): String {
        val sanitized = raw.replace(Regex("[^\\p{L}\\p{N}._ -]"), "_").trim().take(40)
        return sanitized.takeUnless { it.isBlank() || it == "." || it == ".." } ?: "Unknown"
    }

    fun getDestinationFile(
        context: Context,
        metadata: EnrichedCallData,
        codec: RecordingCodec
    ): File {
        val baseDir = getBaseRecordingsDirectory(context)
        val appType = resolveAppType(metadata)

        val contactName = metadata.callerName?.takeIf { it.isNotBlank() }
            ?: metadata.getBestNumber().takeIf { it.isNotBlank() }
            ?: "Unknown"
        val safeContact = sanitizePathComponent(contactName)

        val now = Date()
        val monthFolder = SimpleDateFormat("yyyy-MM", Locale.US).format(now)
        val datePrefix = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US).format(now)

        val directionStr = if (metadata.direction == CallDirection.OUTGOING) "OUTGOING" else "INCOMING"
        val extension = codec.containerExtension.trimStart('.')

        val targetDir = File(baseDir, "$appType/$safeContact/$monthFolder")
        targetDir.mkdirs()

        val fileName = "${datePrefix}_${directionStr}_${safeContact}_${UUID.randomUUID()}.$extension"
        return File(targetDir, fileName)
    }

    fun createRecordingFile(
        context: Context,
        metadata: EnrichedCallData,
        codec: RecordingCodec
    ): OutputResult? {
        return try {
            val file = getDestinationFile(context, metadata, codec)
            file.parentFile?.mkdirs()
            check(file.createNewFile()) { "Recording file already exists" }

            val pfd = ParcelFileDescriptor.open(
                file,
                ParcelFileDescriptor.MODE_READ_WRITE
            ) ?: return null

            val uri = try {
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
            } catch (e: Exception) {
                Uri.fromFile(file)
            }

            AppLogger.i("Hierarchical storage allocated: ${file.absolutePath}")
            OutputResult(
                file = file,
                uri = uri,
                descriptor = pfd,
                displayName = "${resolveAppType(metadata)}/${file.name}"
            )
        } catch (e: Exception) {
            AppLogger.e("Failed to create hierarchical audio file", e)
            null
        }
    }

    fun getShareableUri(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
    }
}
