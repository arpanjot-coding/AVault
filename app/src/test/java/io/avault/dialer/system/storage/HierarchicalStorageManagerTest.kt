/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.system.storage

import android.content.Context
import android.content.ContextWrapper
import io.avault.dialer.data.call.CallDirection
import io.avault.dialer.data.call.EnrichedCallData
import io.avault.dialer.data.recording.RecordingCodec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class HierarchicalStorageManagerTest {

    @Rule
    @JvmField
    val tempFolder = TemporaryFolder()

    @Test
    fun resolveAppType_mapsKnownPackagesAndVoipFlag() {
        assertEquals(
            "WhatsApp",
            HierarchicalStorageManager.resolveAppType(
                EnrichedCallData("", direction = CallDirection.INCOMING, packageName = "com.whatsapp")
            )
        )
        assertEquals(
            "Telegram",
            HierarchicalStorageManager.resolveAppType(
                EnrichedCallData("", direction = CallDirection.INCOMING, packageName = "org.telegram.messenger")
            )
        )
        assertEquals(
            "Signal",
            HierarchicalStorageManager.resolveAppType(
                EnrichedCallData("", direction = CallDirection.INCOMING, packageName = "org.thoughtcrime.securesms")
            )
        )
        assertEquals(
            "Teams",
            HierarchicalStorageManager.resolveAppType(
                EnrichedCallData("", direction = CallDirection.INCOMING, packageName = "com.microsoft.teams")
            )
        )
        assertEquals(
            "VoIP",
            HierarchicalStorageManager.resolveAppType(
                EnrichedCallData("", direction = CallDirection.OUTGOING, packageName = "org.linphone", isCallAudioVoIpBased = true)
            )
        )
        assertEquals(
            "Cellular",
            HierarchicalStorageManager.resolveAppType(
                EnrichedCallData("+12025550142", direction = CallDirection.OUTGOING)
            )
        )
        assertEquals(
            "Cellular",
            HierarchicalStorageManager.resolveAppType(
                EnrichedCallData(
                    "+442079460012",
                    direction = CallDirection.INCOMING,
                    isCallAudioVoIpBased = true,
                    isThirdPartyCall = false,
                )
            )
        )
    }

    @Test
    fun sanitizePathComponent_stripsTraversalAndCapsLength() {
        assertEquals("Unknown", HierarchicalStorageManager.sanitizePathComponent(""))
        assertEquals("Unknown", HierarchicalStorageManager.sanitizePathComponent(".."))
        assertEquals("Unknown", HierarchicalStorageManager.sanitizePathComponent("."))
        assertEquals("Alice__Smith", HierarchicalStorageManager.sanitizePathComponent("Alice:/Smith"))
        assertEquals(40, HierarchicalStorageManager.sanitizePathComponent("A".repeat(60)).length)
    }

    @Test
    fun getDestinationFile_buildsExpectedHierarchyAndCodecExtension() {
        val ctx = object : ContextWrapper(null) {
            override fun getFilesDir(): File = tempFolder.root
            override fun getApplicationContext(): Context = this
        }
        val baseDir = HierarchicalStorageManager.getBaseRecordingsDirectory(ctx)
        assertTrue(baseDir.isDirectory)
        assertEquals(File(tempFolder.root, "Recordings").canonicalPath, baseDir.canonicalPath)

        val dest = HierarchicalStorageManager.getDestinationFile(
            context = ctx,
            metadata = EnrichedCallData(
                normalisedPhoneNumber = "+12025550142",
                formattedE164Number = "+12025550142",
                direction = CallDirection.OUTGOING,
                callerName = "Alice/Mercer",
                packageName = "com.whatsapp",
                isCallAudioVoIpBased = true,
            ),
            codec = RecordingCodec.AAC,
        )

        assertTrue(dest.name.endsWith(".m4a"))
        assertTrue(dest.name.contains("_OUTGOING_Alice_Mercer_"))
        assertTrue(dest.parentFile?.parentFile?.name == "Alice_Mercer")
        assertTrue(dest.parentFile?.parentFile?.parentFile?.name == "WhatsApp")
        assertTrue(dest.parentFile?.isDirectory == true)
    }
}
