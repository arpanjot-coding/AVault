package io.avault.dialer.data.call

import io.avault.dialer.data.recording.RecordingAudioCheck
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class RecordingCleanupTest {
    @get:Rule val folder = TemporaryFolder()
    private val now = TimeUnit.DAYS.toMillis(32)
    private val cutoff = TimeUnit.DAYS.toMillis(2)

    private fun recording(id: String) = CallLogEntry(
        id = id, contactName = "Test", phoneNumberOrSource = "", appType = "Cellular",
        timestamp = cutoff - 1, durationSeconds = 20, filePath = folder.newFile(id).absolutePath, fileSize = 0,
    )

    @Test
    fun manualDeletionDropsOnlyReviewedRowWhenALegacyNameAliasesSavedAudio() {
        val saved = recording("shared.ogg.vault").copy(isBookmarked = true)
        val legacy = saved.copy(id = "legacy", filePath = saved.filePath.removeSuffix(".vault"), isBookmarked = false)
        val selection = checkNotNull(RecordingCleanup.single(listOf(legacy, saved), legacy.id))
        assertTrue(selection.files.isEmpty())
        assertEquals(setOf(legacy), selection.metadataOnly)
        val lastOwner = checkNotNull(RecordingCleanup.single(listOf(saved), saved.id))
        assertEquals(mapOf(saved to saved.getEffectiveFile()), lastOwner.files)
    }

    @Test
    fun manualDeletionNeverUnlinksAReusedEmptyPathOrADirectory() {
        val file = recording("reused.ogg")
        val empty = file.copy(audioCheck = RecordingAudioCheck.EMPTY)
        val selection = checkNotNull(RecordingCleanup.single(listOf(empty), empty.id))
        assertTrue(selection.files.isEmpty())
        assertEquals(setOf(empty), selection.metadataOnly)
        val directory = file.copy(filePath = folder.newFolder("empty-folder").absolutePath)
        assertEquals(null, RecordingCleanup.single(listOf(directory), directory.id))
    }

    @Test
    fun manualDeletionRejectsAmbiguousAndOfflineTargets() {
        val file = recording("original.ogg")
        val offline = file.copy(filePath = folder.root.resolve("offline/old.ogg").absolutePath)
        assertEquals(null, RecordingCleanup.single(listOf(file, offline), file.id))
        assertEquals(null, RecordingCleanup.single(listOf(offline), file.id))
        assertEquals(null, RecordingCleanup.single(listOf(file), "other"))
        val missing = file.copy(filePath = folder.root.resolve("missing.ogg").absolutePath)
        assertEquals(setOf(missing), RecordingCleanup.single(listOf(missing), file.id)?.metadataOnly)
    }

    @Test
    fun onlyAvailableUnbookmarkedRecordingsStrictlyBeforeCutoffAreEligible() {
        val old = recording("old")
        val entries = listOf(
            old, recording("saved").copy(isBookmarked = true),
            recording("boundary").copy(timestamp = cutoff), recording("recent").copy(timestamp = now),
            recording("absent").copy(filePath = folder.root.resolve("missing").absolutePath),
        )
        val preview = RecordingCleanup.preview(entries, 30, now)
        assertEquals(cutoff, preview.cutoffMillis)
        assertEquals(1, preview.count)
        assertEquals(setOf(old), preview.confirmed(entries).files.keys)
    }

    @Test
    fun confirmationExcludesReplacementsNewBookmarksAndLaterArrivals() {
        val old = recording("old")
        val preview = RecordingCleanup.preview(listOf(old), 30, now)
        val later = recording("later")
        assertTrue(preview.confirmed(listOf(old.copy(isBookmarked = true))).files.isEmpty())
        assertTrue(preview.confirmed(listOf(old.copy(filePath = later.filePath))).files.isEmpty())
        assertEquals(setOf(old), preview.confirmed(listOf(old, later)).files.keys)
        val alias = old.copy(id = "alias", isBookmarked = true)
        assertTrue(preview.confirmed(listOf(old, alias)).files.isEmpty())
        assertEquals(0, RecordingCleanup.preview(listOf(old, alias), 30, now).count)
        old.getEffectiveFile().writeText("changed in place")
        assertTrue(preview.confirmed(listOf(old)).files.isEmpty())
    }

    @Test
    fun expiredEmptyRowsAreMetadataOnlyAndOrdinaryMissingAudioIsProtected() {
        val old = recording("old")
        fun empty(id: String) = old.copy(
            id = id, filePath = folder.root.resolve(id).absolutePath, audioCheck = RecordingAudioCheck.EMPTY,
        )
        val discarded = empty("discarded")
        val pathless = empty("pathless").copy(filePath = "")
        val entries = listOf(
            old, discarded, pathless,
            empty("bookmarked").copy(isBookmarked = true), empty("boundary").copy(timestamp = cutoff),
            empty("offline/empty"), empty("offline/audio").copy(audioCheck = RecordingAudioCheck.SIGNAL),
            empty("missing").copy(audioCheck = RecordingAudioCheck.UNCHECKED),
            empty("pathless-unknown").copy(filePath = "", audioCheck = RecordingAudioCheck.UNCHECKED),
        )
        val preview = RecordingCleanup.preview(entries, 30, now)
        assertEquals(3, preview.count)
        val selection = preview.confirmed(entries)
        assertEquals(setOf(old), selection.files.keys)
        assertEquals(setOf(discarded, pathless), selection.metadataOnly)
    }

    @Test
    fun metadataConfirmationRejectsChangedRowsAndReappearingEncryptedAudio() {
        val empty = recording("template").copy(
            filePath = folder.root.resolve("discarded.m4a").absolutePath,
            audioCheck = RecordingAudioCheck.EMPTY,
        )
        val preview = RecordingCleanup.preview(listOf(empty), 30, now)
        assertEquals(1, preview.count)
        assertTrue(preview.confirmed(listOf(empty.copy(isBookmarked = true))).metadataOnly.isEmpty())
        assertTrue(preview.confirmed(listOf(empty.copy(contactName = "Updated"))).metadataOnly.isEmpty())
        assertTrue(preview.confirmed(listOf(empty, empty.copy(id = "alias", isBookmarked = true))).metadataOnly.isEmpty())
        folder.newFile("discarded.m4a.vault").writeText("restored")
        val selection = preview.confirmed(listOf(empty))
        assertTrue(selection.metadataOnly.isEmpty())
        assertTrue(selection.files.isEmpty())
        assertEquals(0, RecordingCleanup.preview(listOf(empty), 30, now).count)
    }
}
