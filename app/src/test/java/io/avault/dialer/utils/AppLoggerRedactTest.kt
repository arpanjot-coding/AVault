/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLoggerRedactTest {

    @Test
    fun redact_masksPhoneNumbersContactFoldersAndRecordingFilenames() {
        val phoneLog = AppLogger.redact("Dialing +1 202-555-0142 and 3125550199")
        assertFalse(phoneLog.contains("202-555-0142"))
        assertFalse(phoneLog.contains("3125550199"))
        assertEquals("Dialing [PHONE_REDACTED] and [PHONE_REDACTED]", phoneLog)

        val pathLog = AppLogger.redact(
            "Saved Recordings/Cellular/Alice Smith/2026-12/2026-12-02_11-33-46_INCOMING_Alice_uuid.ogg.vault"
        )
        assertFalse(pathLog.contains("Alice"))
        assertTrue(pathLog.contains("Recordings/Cellular/[CONTACT_REDACTED]/2026-12/[RECORDING_FILE_REDACTED]"))
    }

    @Test
    fun redact_preservesNonSensitiveDiagnosticCodes() {
        val msg = "AudioRecord state=3 error=-1 bitrate=16000"
        assertEquals(msg, AppLogger.redact(msg))
    }
}
