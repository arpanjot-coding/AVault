/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later, 
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package com.kitsumed.shizucallrecorder.data.call

import android.content.Context
import android.util.AtomicFile
import com.kitsumed.shizucallrecorder.system.security.VaultEncryptionManager
import com.kitsumed.shizucallrecorder.utils.AppLogger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException

class CallLogRepository(private val context: Context) {

    companion object {
        private const val TAG = "CallLogRepository"
        private const val FILE_NAME = "call_logs.json"

        @Volatile
        private var instance: CallLogRepository? = null

        fun getInstance(context: Context): CallLogRepository {
            return instance ?: synchronized(this) {
                instance ?: CallLogRepository(context.applicationContext).also { instance = it }
            }
        }
    }

    private val logFile: File
        get() = File(context.filesDir, FILE_NAME)
    private val atomicLogFile: AtomicFile
        get() = AtomicFile(logFile)
    private var loadFailure: Exception? = null

    private val _entriesFlow = MutableStateFlow<List<CallLogEntry>>(emptyList())
    val entriesFlow: StateFlow<List<CallLogEntry>> = _entriesFlow.asStateFlow()

    init {
        refresh()
    }

    @Synchronized
    fun refresh() {
        try {
            _entriesFlow.value = loadFromDisk()
            loadFailure = null
        } catch (e: Exception) {
            // Preserve the last readable index and do not overwrite damaged ciphertext.
            loadFailure = e
            AppLogger.e("Failed to read call index; preserving it for recovery", e)
        }
    }

    @Synchronized
    fun getAll(): List<CallLogEntry> {
        return currentEntries()
    }

    private fun currentEntries(): List<CallLogEntry> {
        if (loadFailure != null) refresh()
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

    @Synchronized
    fun updateAll(updatedList: List<CallLogEntry>) {
        currentEntries()
        saveToDisk(updatedList)
        _entriesFlow.value = updatedList
    }

    @Synchronized
    fun delete(id: String): Boolean {
        val current = currentEntries().toMutableList()
        val item = current.find { it.id == id }
        if (item != null) {
            try {
                for (f in listOf(item.getEffectiveFile(), File(item.filePath)).distinctBy { it.absolutePath }) {
                    if (f.exists() && !f.delete()) return false
                }
            } catch (e: Exception) {
                AppLogger.w("Failed to delete audio file: ${item.filePath}", e)
                return false
            }
            current.remove(item)
            saveToDisk(current)
            _entriesFlow.value = current
            return true
        }
        return false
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
            AppLogger.i("CallLogRepository: Toggled bookmark for ${item.contactName} -> ${updated.isBookmarked}")
            return updated.isBookmarked
        }
        return false
    }

    @Synchronized
    fun purgeExpiredRecordings(retentionDays: Int): Int {
        if (retentionDays <= 0) return 0
        val cutoffTimestamp = System.currentTimeMillis() - (retentionDays.toLong() * 24 * 60 * 60 * 1000L)
        val current = currentEntries().toMutableList()
        var deletedCount = 0

        val iterator = current.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            // Bookmarked calls are explicitly exempt and protected from auto-deletion
            if (!entry.isBookmarked && entry.timestamp < cutoffTimestamp) {
                try {
                    val files = listOf(entry.getEffectiveFile(), File(entry.filePath)).distinctBy { it.absolutePath }
                    if (files.any { it.exists() && !it.delete() }) continue
                    iterator.remove()
                    deletedCount++
                    AppLogger.i("Auto-deleted expired recording: ${entry.contactName} (${entry.getFormattedDate()})")
                } catch (e: Exception) {
                    AppLogger.w("Failed auto-deleting recording: ${entry.filePath}", e)
                }
            }
        }

        if (deletedCount > 0) {
            saveToDisk(current)
            _entriesFlow.value = current
            AppLogger.i("CallLogRepository: Auto-delete purged $deletedCount recording(s) older than $retentionDays day(s)")
        }
        return deletedCount
    }

    @Synchronized
    private fun loadFromDisk(): List<CallLogEntry> {
        val file = logFile
        if (!file.exists() && !File(file.path + ".bak").exists()) return emptyList()
        val bytes = atomicLogFile.readFully()
        if (bytes.isEmpty()) throw IOException("Call index is empty")
        val jsonStr = if (VaultEncryptionManager.isEncryptedBytes(bytes)) {
            VaultEncryptionManager.decryptString(bytes) ?: throw IOException("Cannot authenticate call index")
        } else {
            String(bytes, Charsets.UTF_8)
        }

        val jsonArray = JSONArray(jsonStr)
        val list = mutableListOf<CallLogEntry>()
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            val entry = CallLogEntry(
                id = obj.optString("id"),
                contactName = obj.optString("contactName", "Unknown"),
                phoneNumberOrSource = obj.optString("phoneNumberOrSource", ""),
                appType = obj.optString("appType", "Cellular"),
                timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                durationSeconds = obj.optLong("durationSeconds", 0L),
                filePath = obj.optString("filePath", ""),
                fileSize = obj.optLong("fileSize", 0L),
                callDirection = obj.optString("callDirection", "INCOMING"),
                audioRoute = obj.optString("audioRoute", "Speaker"),
                isBookmarked = obj.optBoolean("isBookmarked", false)
            )
            // A disconnected volume is not evidence that an entry was deleted.
            list.add(entry)
        }
        val sorted = list.sortedByDescending { it.timestamp }
        if (!VaultEncryptionManager.isEncryptedBytes(bytes)) saveToDisk(sorted)
        return sorted
    }

    @Synchronized
    fun replaceRecordingFile(id: String, expectedPath: String, replacement: File): Boolean {
        val current = currentEntries().toMutableList()
        val index = current.indexOfFirst { it.id == id && it.filePath == expectedPath }
        if (index < 0) return false
        current[index] = current[index].copy(filePath = replacement.absolutePath, fileSize = replacement.length())
        saveToDisk(current)
        _entriesFlow.value = current
        return true
    }

    @Synchronized
    private fun saveToDisk(list: List<CallLogEntry>) {
        val jsonArray = JSONArray()
        for (entry in list) {
            val obj = JSONObject().apply {
                put("id", entry.id)
                put("contactName", entry.contactName)
                put("phoneNumberOrSource", entry.phoneNumberOrSource)
                put("appType", entry.appType)
                put("timestamp", entry.timestamp)
                put("durationSeconds", entry.durationSeconds)
                put("filePath", entry.filePath)
                put("fileSize", entry.fileSize)
                put("callDirection", entry.callDirection)
                put("audioRoute", entry.audioRoute)
                put("isBookmarked", entry.isBookmarked)
            }
            jsonArray.put(obj)
        }
        val plainJson = jsonArray.toString(2)
        val encryptedBytes = VaultEncryptionManager.encryptString(plainJson)
        val atomic = atomicLogFile
        val output = atomic.startWrite()
        try {
            output.write(encryptedBytes)
            atomic.finishWrite(output)
        } catch (e: Exception) {
            atomic.failWrite(output)
            throw e
        }
    }
}
