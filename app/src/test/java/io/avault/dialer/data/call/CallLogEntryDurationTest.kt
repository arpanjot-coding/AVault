package io.avault.dialer.data.call

import io.avault.dialer.data.recording.RecordingAudioCheck
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CallLogEntryDurationTest {
    private val clip = CallLogEntry(
        contactName = "Test", phoneNumberOrSource = "", appType = "Cellular",
        timestamp = 1, durationSeconds = 0, filePath = "/test/audio.ogg.vault",
        fileSize = 400, audioCheck = RecordingAudioCheck.SIGNAL,
    )

    @Test fun verifiedShortClipUsesLocalDigitsAndAnIsolatedComparison() {
        assertEquals("\u2066<00:01\u2069", clip.subSecondDurationLabel(Locale.UK))
        assertEquals("\u2066<٠٠:٠١\u2069", clip.subSecondDurationLabel(Locale.forLanguageTag("ar-EG-u-nu-arab")))
    }

    @Test fun emptyUnverifiedAndOrdinaryDurationsKeepTheirExistingLabels() {
        RecordingAudioCheck.entries.filterNot { it == RecordingAudioCheck.SIGNAL }.forEach {
            assertNull(clip.copy(audioCheck = it).subSecondDurationLabel(Locale.UK))
        }
        assertNull(clip.copy(fileSize = 0).subSecondDurationLabel(Locale.UK))
        assertNull(clip.copy(filePath = "").subSecondDurationLabel(Locale.UK))
        assertNull(clip.copy(durationSeconds = -1).subSecondDurationLabel(Locale.UK))
        assertNull(clip.copy(durationSeconds = 1).subSecondDurationLabel(Locale.UK))
        assertEquals("01:02", clip.copy(durationSeconds = 62).getFormattedDuration())
    }
}
