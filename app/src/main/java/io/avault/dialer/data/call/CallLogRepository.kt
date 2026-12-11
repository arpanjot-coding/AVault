/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later,
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package io.avault.dialer.data.call

import android.content.Context
import android.net.Uri
import android.util.AtomicFile
import io.avault.dialer.system.storage.HierarchicalStorageManager
import io.avault.dialer.data.recording.RecordingAudioCheck
import io.avault.dialer.system.security.VaultEncryptionManager
import io.avault.dialer.utils.AppLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.UUID

class CallLogRepository private constructor(context: Context) {

    companion object {
        private const val FILE_NAME = "call_logs.json"

        @Volatile
        private var instance: CallLogRepository? = null

        fun getInstance(context: Context): CallLogRepository {
            return instance ?: synchronized(this) {
                instance ?: CallLogRepository(context.applicationContext).also { instance = it }
            }
        }
    }

    private val appContext = context.applicationContext
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val logFile: File
        get() = File(appContext.filesDir, FILE_NAME)
    private val atomicLogFile: AtomicFile
        get() = AtomicFile(logFile)

    @Volatile
    private var loadFailure: Exception? = null

    @Volatile
    private var hasLoaded: Boolean = false

    private val _entriesFlow = MutableStateFlow<List<CallLogEntry>>(emptyList())
    val entriesFlow: StateFlow<List<CallLogEntry>> = _entriesFlow.asStateFlow()

    init {
        // Defer Keystore decryption and disk reads off the caller thread (e.g. ViewModel Main init).
        ioScope.launch {
            refreshSync()
        }
    }

    suspend fun refresh() = withContext(Dispatchers.IO) {
        refreshSync()
    }

    @Synchronized
    fun refreshSync() {
        try {
            // Authenticate the real index first. A failed recovery write must
            // leave existing rows available so the user can free space.
            val current = loadFromDisk()
            _entriesFlow.value = try {
                recoverCompleted(current)
            } catch (error: Exception) {
                AppLogger.w("Deferring interrupted recording recovery", error)
                // A rename may have succeeded even if verification failed.
                // Re-read without replay before allowing any further mutation.
                // Never fall back to stale rows if this read fails authentication.
                val committed = loadFromDisk()
                if (current.isNotEmpty() && committed.isEmpty()) {
                    throw IOException("Call index disappeared during recovery", error)
                }
                committed
            }
            loadFailure = null
            hasLoaded = true
        } catch (e: Exception) {
            // Preserve the last readable index and do not overwrite damaged ciphertext.
            loadFailure = e
            hasLoaded = true
            AppLogger.e("Failed to read call index; preserving it for recovery", e)
        }
    }

    @Synchronized
    fun getAll(): List<CallLogEntry> {
        return currentEntries()
    }

    private fun currentEntries(): List<CallLogEntry> {
        if (!hasLoaded || loadFailure != null) refreshSync()
        check(loadFailure == null) { "Call index is unavailable; refusing to overwrite it" }
        return _entriesFlow.value
    }

    @Synchronized
    fun add(entry: CallLogEntry) {
        val current = currentEntries().toMutableList()
        current.removeAll { it.id == entry.id }
        current.add(0, entry)
        saveToDisk(current)
        _entriesFlow.value = current
    }

    // Only newly finalized, privately allocated audio gets a receipt. Never scan
    // arbitrary recordings for re-import, including files the user removed.
    private val receiptDirectory: File
        get() = File(appContext.noBackupFilesDir, "pending-recordings")

    @Synchronized
    internal fun addCompleted(entry: CallLogEntry) {
        if (!entry.hasSavedAudio || entry.fileSize <= 0L) return add(entry)
        val file = File(entry.filePath)
        check(file.isFile && file.length() == entry.fileSize)
        val receipt = File(receiptDirectory, "${UUID.randomUUID()}.pending")
        try {
            val record = entry.toIndexJson().put("modified", file.lastModified())
            writeEncrypted(AtomicFile(receipt), record.toString(), verifyCommit = true)
        } catch (error: Exception) {
            // A separate staging failure must not prevent the primary save.
            AppLogger.w("Could not stage a private recording receipt", error)
        }
        try {
            // A refresh on a previously failed index may already have replayed this receipt.
            val current = currentEntries()
            if (current.none { it.id == entry.id }) {
                val updated = listOf(entry) + current
                saveToDisk(updated, verifyCommit = true)
                _entriesFlow.value = updated
            }
            receipt.delete()
        } catch (error: Exception) {
            hasLoaded = false
            throw error
        }
    }

    private fun recoverCompleted(index: List<CallLogEntry>): List<CallLogEntry> {
        val receipts = receiptDirectory.listFiles { file -> file.isFile && file.extension == "pending" }
            ?.takeIf { it.isNotEmpty() } ?: return index
        val root = HierarchicalStorageManager.getBaseRecordingsDirectory(appContext).canonicalFile
        val recovered = index.toMutableList()
        val processed = mutableListOf<File>()
        for (receipt in receipts) {
            try {
                val bytes = AtomicFile(receipt).readFully()
                check(VaultEncryptionManager.isEncryptedBytes(bytes))
                val record = JSONObject(checkNotNull(VaultEncryptionManager.decryptString(bytes)))
                val entry = record.toEntry(record.getString("id"))
                val file = File(entry.filePath).canonicalFile
                val sameAudio = file.startsWith(root) && file.isFile && file.length() == entry.fileSize &&
                    file.lastModified() == record.getLong("modified")
                // A committed index always wins, even if bookmarks or aliases changed
                // before an old receipt was removed. Never recreate deleted audio.
                if (sameAudio && recovered.none { it.id == entry.id || it.filePath == entry.filePath }) {
                    recovered.add(entry)
                }
                processed.add(receipt)
            } catch (error: Exception) {
                // A damaged receipt cannot make otherwise healthy recordings unreadable.
                AppLogger.w("Could not read an interrupted recording receipt", error)
            }
        }
        val result = if (recovered.size == index.size) index else recovered.sortedByDescending { it.timestamp }
        if (result !== index) saveToDisk(result, verifyCommit = true)
        processed.forEach { it.delete() }
        return result
    }

    @Synchronized
    fun updateAll(updatedList: List<CallLogEntry>) {
        currentEntries()
        saveToDisk(updatedList)
        _entriesFlow.value = updatedList
    }

    internal fun findByUri(uri: Uri): CallLogEntry? = getAll().firstOrNull { entry ->
        runCatching {
            HierarchicalStorageManager.getShareableUri(appContext, entry.getEffectiveFile()) == uri
        }.getOrDefault(false)
    }

    @Synchronized
    internal fun deleteIfUnchanged(reviewed: CallLogEntry): Boolean {
        if (currentEntries().firstOrNull { it.id == reviewed.id } != reviewed) return false
        return delete(reviewed.id)
    }

    @Synchronized
    fun delete(id: String): Boolean {
        val current = currentEntries()
        val pending = RecordingCleanup.single(current, id) ?: return false
        return commitCleanup(current, pending) == 1
    }

    @Synchronized
    fun toggleBookmark(id: String): Boolean {
        val current = currentEntries().toMutableList()
        val index = current.indexOfFirst { it.id == id }
        if (index != -1) {
            val item = current[index]
            val updated = item.copy(isBookmarked = !item.isBookmarked)
            current[index] = updated
            saveToDisk(current)
            _entriesFlow.value = current
            AppLogger.i("CallLogRepository: Toggled bookmark id=${item.id} -> ${updated.isBookmarked}")
            return updated.isBookmarked
        }
        return false
    }

    @Synchronized
    internal fun previewCleanup(retentionDays: Int): RecordingCleanup {
        return RecordingCleanup.preview(currentEntries(), retentionDays, System.currentTimeMillis())
    }

    @Synchronized
    fun purgeExpiredRecordings(retentionDays: Int): Int {
        if (retentionDays <= 0) return 0
        return applyCleanup(previewCleanup(retentionDays))
    }

    @Synchronized
    internal fun applyCleanup(preview: RecordingCleanup): Int {
        val current = currentEntries()
        return commitCleanup(current, preview.confirmed(current))
    }

    private fun commitCleanup(current: List<CallLogEntry>, pending: RecordingCleanup.Selection): Int {
        // Save the reviewed paths in the encrypted index before touching the audio. If
        // interrupted, the next load can reconcile only the files actually removed.
        if (pending.files.isEmpty() && pending.metadataOnly.isEmpty()) return 0
        val retained = if (pending.metadataOnly.isEmpty()) current else current.filterNot { it in pending.metadataOnly }
        // Removing metadata-only rows is complete with this atomic write. Only real
        // audio paths need a recovery journal and a subsequent filesystem operation.
        saveToDisk(retained, pending.files)
        if (pending.files.isEmpty()) {
            _entriesFlow.value = retained
            return pending.metadataOnly.size
        }
        val removed = mutableSetOf<CallLogEntry>()
        for ((entry, file) in pending.files) {
            try {
                if (file.delete()) removed.add(entry)
            } catch (e: SecurityException) {
                AppLogger.w("Failed to remove recording", e)
            }
        }
        val result = retained.filterNot { it in removed }
        _entriesFlow.value = result
        try {
            saveToDisk(result)
        } catch (e: Exception) {
            // The journal and actual removals are durable. Reconcile on the next
            // load instead of reporting that already-removed audio can be retried.
            AppLogger.w("Could not compact recording deletion journal", e)
        }
        return pending.metadataOnly.size + removed.size
    }

    @Synchronized
    private fun loadFromDisk(): List<CallLogEntry> {
        val file = logFile
        if (!file.exists() && !File(file.path + ".bak").exists()) return emptyList()
        val bytes = atomicLogFile.readFully()
        if (bytes.isEmpty()) throw IOException("Call index is empty")
        val wasEncrypted = VaultEncryptionManager.isEncryptedBytes(bytes)
        val jsonStr = if (wasEncrypted) {
            VaultEncryptionManager.decryptString(bytes) ?: throw IOException("Cannot authenticate call index")
        } else {
            String(bytes, Charsets.UTF_8)
        }

        val jsonArray = JSONArray(jsonStr)
        val list = mutableListOf<CallLogEntry>()
        val usedIds = mutableSetOf<String>()
        var repairedIds = false
        var interruptedCleanup = false
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            val rawId = if (obj.isNull("id")) "" else obj.optString("id")
            val entryId = if (rawId.isBlank() || !usedIds.add(rawId)) {
                repairedIds = true
                UUID.randomUUID().toString().also { usedIds.add(it) }
            } else {
                rawId
            }
            val entry = obj.toEntry(entryId)
            val pendingPath = obj.optString("cleanupPath")
            if (pendingPath.isNotBlank()) {
                interruptedCleanup = true
                val pending = File(pendingPath)
                // A disconnected volume is not evidence that an entry was deleted.
                if (wasEncrypted && pending.parentFile?.canRead() == true && !pending.exists() &&
                    !entry.getEffectiveFile().exists()
                ) continue
            }
            list.add(entry)
        }
        val sorted = list.sortedByDescending { it.timestamp }
        if (!wasEncrypted || repairedIds || interruptedCleanup) {
            saveToDisk(sorted)
        }
        return sorted
    }

    @Synchronized
    internal fun commitMigration(
        reviewed: CallLogEntry,
        source: File,
        sourceLength: Long,
        sourceModified: Long,
        replacement: File,
    ): Boolean {
        val current = currentEntries()
        val entry = current.singleOrNull { it.id == reviewed.id } ?: return false
        if (!entry.hasSavedAudio || entry.filePath != reviewed.filePath || entry.getEffectiveFile() != source ||
            !source.isFile || source.length() != sourceLength || source.lastModified() != sourceModified ||
            !replacement.isFile || !VaultEncryptionManager.isEncrypted(replacement)
        ) return false
        // Legacy rows can share a recording. Move every owner in one commit before
        // removing the plaintext, preserving bookmarks changed during encryption.
        val original = source.canonicalFile
        val size = replacement.length()
        val updated = current.map { row ->
            if (row.hasSavedAudio && row.filePath.isNotBlank() && row.getEffectiveFile().canonicalFile == original) {
                row.copy(filePath = replacement.absolutePath, fileSize = size)
            } else row
        }
        saveToDisk(updated, verifyCommit = true)
        _entriesFlow.value = updated
        if (!source.delete()) AppLogger.w("Encrypted copy saved, but original audio could not be removed")
        return true
    }

    private fun JSONObject.toEntry(entryId: String) = CallLogEntry(
        id = entryId,
        contactName = optString("contactName", "Unknown"),
        phoneNumberOrSource = optString("phoneNumberOrSource", ""),
        appType = optString("appType", "Cellular"),
        timestamp = optLong("timestamp", System.currentTimeMillis()),
        durationSeconds = optLong("durationSeconds", 0L),
        filePath = optString("filePath", ""),
        fileSize = optLong("fileSize", 0L),
        callDirection = optString("callDirection", "INCOMING"),
        audioRoute = optString("audioRoute", "Unknown"),
        audioCheck = RecordingAudioCheck.fromStored(optString("audioCheck")),
        isBookmarked = optBoolean("isBookmarked", false)
    )

    private fun CallLogEntry.toIndexJson() = JSONObject().also { obj ->
        obj.put("id", id)
        obj.put("contactName", contactName)
        obj.put("phoneNumberOrSource", phoneNumberOrSource)
        obj.put("appType", appType)
        obj.put("timestamp", timestamp)
        obj.put("durationSeconds", durationSeconds)
        obj.put("filePath", filePath)
        obj.put("fileSize", fileSize)
        obj.put("callDirection", callDirection)
        obj.put("audioRoute", audioRoute)
        obj.put("audioCheck", audioCheck.name)
        obj.put("isBookmarked", isBookmarked)
    }

    @Synchronized
    private fun saveToDisk(
        list: List<CallLogEntry>,
        pendingCleanup: Map<CallLogEntry, File> = emptyMap(),
        verifyCommit: Boolean = pendingCleanup.isNotEmpty(),
    ) {
        val jsonArray = JSONArray()
        for (entry in list) {
            val obj = entry.toIndexJson()
            pendingCleanup[entry]?.let { obj.put("cleanupPath", it.absolutePath) }
            jsonArray.put(obj)
        }
        writeEncrypted(atomicLogFile, jsonArray.toString(), verifyCommit)
    }

    private fun writeEncrypted(atomic: AtomicFile, plainJson: String, verifyCommit: Boolean) {
        val encryptedBytes = VaultEncryptionManager.encryptString(plainJson)
        val output = atomic.startWrite()
        try {
            output.write(encryptedBytes)
            if (verifyCommit) output.fd.sync()
            atomic.finishWrite(output)
        } catch (e: Exception) {
            atomic.failWrite(output)
            throw e
        }
        // AtomicFile.finishWrite can log a rename failure without throwing. Never
        // unlink source audio without checking the exact encrypted commit first.
        if (verifyCommit) {
            try {
                if (!atomic.readFully().contentEquals(encryptedBytes)) {
                    throw IOException("Could not verify committed recording index")
                }
            } catch (e: Exception) {
                // The rename may have succeeded. Reload before the next mutation
                // so a stale snapshot cannot overwrite a committed migration.
                if (atomic.baseFile == logFile) loadFailure = e
                throw e
            }
        }
    }
}
