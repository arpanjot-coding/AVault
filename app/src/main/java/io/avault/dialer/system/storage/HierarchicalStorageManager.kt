/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later,
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package io.avault.dialer.system.storage

import android.content.Context
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.core.content.FileProvider
import io.avault.dialer.data.call.CallDirection
import io.avault.dialer.data.call.EnrichedCallData
import io.avault.dialer.data.recording.RecordingCodec
import io.avault.dialer.utils.AppLogger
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
            check(it.isDirectory || it.mkdirs() || it.isDirectory) { "Cannot create private recordings directory" }
        }
    }

    fun resolveAppType(metadata: EnrichedCallData): String {
        val pkg = metadata.packageName?.lowercase(Locale.ROOT) ?: ""
        return when {
            pkg.contains("whatsapp") -> "WhatsApp"
            pkg.contains("telegram") -> "Telegram"
            pkg == "org.thoughtcrime.securesms" || pkg.contains("signal") -> "Signal"
            pkg == "com.microsoft.teams" -> "Teams"
            pkg.contains("viber") -> "Viber"
            pkg.contains("skype") -> "Skype"
            metadata.isThirdPartyCall -> "VoIP"
            else -> "Cellular"
        }
    }

    internal fun sanitizePathComponent(raw: String): String {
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

        val directionStr = metadata.direction.name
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
        var file: File? = null
        var pfd: ParcelFileDescriptor? = null
        return try {
            val destination = getDestinationFile(context, metadata, codec)
            destination.parentFile?.mkdirs()
            check(destination.createNewFile()) { "Recording file already exists" }
            file = destination // Only clean up a file this invocation created.

            val openedPfd = ParcelFileDescriptor.open(
                destination,
                ParcelFileDescriptor.MODE_READ_WRITE
            ) ?: throw IllegalStateException("ParcelFileDescriptor.open returned null")
            pfd = openedPfd

            val uri = getShareableUri(context, destination)
            val appType = resolveAppType(metadata)

            AppLogger.i("Hierarchical storage allocated (appType=$appType, codec=${codec.key})")
            OutputResult(
                file = destination,
                uri = uri,
                descriptor = openedPfd,
                displayName = "$appType/${codec.key}"
            )
        } catch (e: Exception) {
            runCatching { pfd?.close() }
            runCatching { if (file?.exists() == true) file.delete() }
            AppLogger.e("Failed to create hierarchical audio file", e)
            null
        }
    }

    fun getShareableUri(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )
    }
}
