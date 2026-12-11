package io.avault.dialer.data.call

import io.avault.dialer.data.recording.RecordingAudioCheck
import java.io.File
import java.util.concurrent.TimeUnit

/** A confirmation applies only to the recording versions available during review. */
internal class RecordingCleanup private constructor(
    val cutoffMillis: Long,
    private val candidates: Map<CallLogEntry, Target>,
) {
    private data class Target(val path: File?, val modified: Long = 0L, val length: Long = 0L)

    data class Selection(val files: Map<CallLogEntry, File>, val metadataOnly: Set<CallLogEntry>)

    val count: Int get() = candidates.size

    fun confirmed(entries: List<CallLogEntry>): Selection {
        if (candidates.isEmpty()) return Selection(emptyMap(), emptySet())
        val files = mutableMapOf<CallLogEntry, File>()
        val metadataOnly = mutableSetOf<CallLogEntry>()
        for ((entry, target) in eligibleTargets(entries, cutoffMillis)) {
            if (candidates[entry] != target) continue
            if (entry.audioCheck == RecordingAudioCheck.EMPTY) metadataOnly.add(entry)
            else files[entry] = checkNotNull(target.path)
        }
        return Selection(files, metadataOnly)
    }

    companion object {
        /** A user can delete one row even when another row owns the same audio. */
        fun single(entries: List<CallLogEntry>, id: String): Selection? {
            val entry = entries.singleOrNull { it.id == id } ?: return null
            val metadataOnly = Selection(emptyMap(), setOf(entry))
            if (!entry.hasSavedAudio || entry.filePath.isBlank()) return metadataOnly
            val file = entry.getEffectiveFile()
            // Missing media on an offline volume is not a completed deletion.
            if (!file.exists()) return metadataOnly.takeIf { file.parentFile?.canRead() == true }
            if (!file.isFile) return null
            val target = file.canonicalFile
            if (entries.any {
                    it.id != id && it.filePath.isNotBlank() && it.getEffectiveFile().canonicalFile == target
                }) return metadataOnly
            return Selection(mapOf(entry to file), emptySet())
        }

        fun preview(entries: List<CallLogEntry>, retentionDays: Int, nowMillis: Long): RecordingCleanup {
            require(retentionDays > 0)
            val cutoff = nowMillis - TimeUnit.DAYS.toMillis(retentionDays.toLong())
            return RecordingCleanup(cutoff, eligibleTargets(entries, cutoff))
        }

        private fun eligibleTargets(entries: List<CallLogEntry>, cutoff: Long): Map<CallLogEntry, Target> {
            if (entries.none { !it.isBookmarked && it.timestamp < cutoff }) return emptyMap()
            // A legacy path can resolve to a sibling .vault file. Skip shared files
            // entirely, including an alias belonging to a newer or bookmarked entry.
            val seen = mutableSetOf<File>()
            val shared = mutableSetOf<File>()
            val targets = mutableMapOf<CallLogEntry, Target>()
            for (entry in entries) {
                val expired = !entry.isBookmarked && entry.timestamp < cutoff
                val empty = entry.audioCheck == RecordingAudioCheck.EMPTY
                if (entry.filePath.isBlank()) {
                    if (expired && empty) targets[entry] = Target(null)
                    continue
                }
                val file = entry.getEffectiveFile().canonicalFile
                if (!seen.add(file)) shared.add(file)
                if (!expired) continue
                if (empty) {
                    // Finalisation discards empty audio. Never delete a file that later
                    // appears at that path, or infer absence from an offline volume.
                    if (file.parentFile?.canRead() == true && !file.exists()) targets[entry] = Target(file)
                } else if (file.isFile) {
                    targets[entry] = Target(file, file.lastModified(), file.length())
                }
            }
            return targets.filterValues { it.path == null || it.path !in shared }
        }
    }
}
