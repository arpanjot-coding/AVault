/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later,
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package io.avault.dialer.utils

import android.content.Context
import android.util.Log
import io.avault.dialer.BuildConfig
import io.avault.dialer.data.AppPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import java.io.BufferedWriter
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Thread-safe asynchronous logger with PII redaction, lazy log file creation,
 * and bounded log rotation. Also receives sanitized remote logs from AVault Helper.
 */
object AppLogger {

    private const val TAG_PREFIX = "AVault:"
    private const val TAG = "${TAG_PREFIX}AppLogger"
    private const val MAX_LOG_LINES = 1500
    private const val LINES_TO_KEEP = 1000
    private const val MAX_LOG_BYTES = 512L * 1024L

    private val PHONE_REDACTION_REGEX = Regex("(?<!\\d)(?:\\+?(?:\\d[-.\\s]?){6,14}\\d)(?!\\d)")
    private val RECORDING_CONTACT_PATH_REGEX = Regex(
        "(Recordings/(?:Cellular|WhatsApp|Telegram|Signal|Viber|Skype|VoIP|Migrated)/)([^/\\r\\n]+)"
    )
    private val RECORDING_FILENAME_REGEX = Regex(
        "\\d{4}-\\d{2}-\\d{2}_\\d{2}-\\d{2}-\\d{2}_(?:INCOMING|OUTGOING)_[^\\s/]+"
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val channel = Channel<String>(capacity = Channel.UNLIMITED)
    private val fileMutex = Mutex()

    @Volatile
    private var logWriter: BufferedWriter? = null

    @Volatile
    private var lineCount = 0

    @Volatile
    private var prefs: AppPreferences? = null

    @Volatile
    private var logFile: File? = null

    private val isRedactionEnabled: Boolean
        get() = prefs?.isDebugEnabled() != true

    /**
     * Receives a log line emitted over IPC from AVault Helper and routes it through redaction.
     */
    fun receiveRemoteLog(
        level: String,
        tag: String,
        message: String,
        throwableStackTrace: String? = null
    ) {
        val fullMessage = if (!throwableStackTrace.isNullOrBlank()) "$message\n$throwableStackTrace" else message
        val redacted = if (isRedactionEnabled) redact(fullMessage) else fullMessage
        logInternal(level, formatTag(tag), redacted, null)
    }

    fun getCallerTag(): String {
        val loggerClassName = AppLogger::class.java.name
        val stackTrace = Throwable().stackTrace
        for (element in stackTrace) {
            val className = element.className
            if (className == loggerClassName) continue
            if (className.startsWith(BuildConfig.APPLICATION_ID)) {
                return formatTag(formatClassName(className))
            }
        }
        return "${TAG_PREFIX}UnknownClassName"
    }

    private fun formatClassName(className: String): String {
        var simpleName = className.substringAfterLast('.')
        val dollarIndex = simpleName.indexOf('$')
        if (dollarIndex > 0) {
            simpleName = simpleName.substring(0, dollarIndex)
        }
        return simpleName
    }

    private fun formatTag(tag: String): String {
        return if (tag.startsWith(TAG_PREFIX)) tag else "$TAG_PREFIX$tag"
    }

    fun init(context: Context) {
        val appCtx = context.applicationContext
        prefs = AppPreferences(appCtx)
        logFile = File(appCtx.cacheDir, "app_debug.log")

        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            e(TAG, "Uncaught exception; flushing logs", throwable)
            flushSync()
            defaultHandler?.uncaughtException(thread, throwable)
        }

        scope.launch {
            for (line in channel) {
                fileMutex.withLock {
                    if (prefs?.isLoggingEnabled() != true) {
                        closeWriterQuietly()
                        return@withLock
                    }
                    ensureWriterLocked()
                    logWriter?.apply {
                        write(line)
                        newLine()
                        flush()
                    }
                    lineCount += line.count { it == '\n' } + 1
                    rotateIfNeededLocked()
                }
            }
        }
    }

    private fun ensureWriterLocked() {
        if (logWriter != null) return
        val file = logFile ?: return
        lineCount = countLinesSafely(file)
        logWriter = BufferedWriter(FileWriter(file, true))
    }

    private fun rotateIfNeededLocked() {
        val file = logFile ?: return
        if (lineCount < MAX_LOG_LINES && (!file.exists() || file.length() < MAX_LOG_BYTES)) {
            return
        }
        closeWriterQuietly()
        if (file.exists()) {
            runCatching {
                val keptLines = ArrayDeque<String>(LINES_TO_KEEP)
                file.bufferedReader().useLines { sequence ->
                    for (entry in sequence) {
                        if (keptLines.size >= LINES_TO_KEEP) {
                            keptLines.removeFirst()
                        }
                        keptLines.addLast(entry)
                    }
                }
                val content = if (keptLines.isEmpty()) "" else keptLines.joinToString("\n") + "\n"
                file.writeText(content)
                lineCount = keptLines.size
            }.onFailure {
                runCatching { file.delete() }
                lineCount = 0
            }
        } else {
            lineCount = 0
        }
        if (prefs?.isLoggingEnabled() == true) {
            logWriter = runCatching { BufferedWriter(FileWriter(file, true)) }.getOrNull()
        }
    }

    private fun countLinesSafely(file: File): Int {
        if (!file.exists()) return 0
        return runCatching {
            file.bufferedReader().useLines { lines -> lines.count() }
        }.getOrDefault(0)
    }

    private fun closeWriterQuietly() {
        runCatching { logWriter?.close() }
        logWriter = null
    }

    fun v(tag: String, message: String, t: Throwable? = null) {
        val finalMessage = if (isRedactionEnabled) redact(message) else message
        if (t != null) Log.v(tag, finalMessage, t) else Log.v(tag, finalMessage)
        logInternal("V", tag, finalMessage, t)
    }

    fun v(message: String, t: Throwable? = null) { v(getCallerTag(), message, t) }

    fun d(tag: String, message: String, t: Throwable? = null) {
        val finalMessage = if (isRedactionEnabled) redact(message) else message
        if (t != null) Log.d(tag, finalMessage, t) else Log.d(tag, finalMessage)
        logInternal("D", tag, finalMessage, t)
    }

    fun d(message: String, t: Throwable? = null) { d(getCallerTag(), message, t) }

    fun i(tag: String, message: String, t: Throwable? = null) {
        val finalMessage = if (isRedactionEnabled) redact(message) else message
        if (t != null) Log.i(tag, finalMessage, t) else Log.i(tag, finalMessage)
        logInternal("I", tag, finalMessage, t)
    }

    fun i(message: String, t: Throwable? = null) { i(getCallerTag(), message, t) }

    fun w(tag: String, message: String, t: Throwable? = null) {
        val finalMessage = if (isRedactionEnabled) redact(message) else message
        if (t != null) Log.w(tag, finalMessage, t) else Log.w(tag, finalMessage)
        logInternal("W", tag, finalMessage, t)
    }

    fun w(message: String, t: Throwable? = null) { w(getCallerTag(), message, t) }

    fun e(tag: String, message: String, t: Throwable? = null) {
        val finalMessage = if (isRedactionEnabled) redact(message) else message
        if (t != null) Log.e(tag, finalMessage, t) else Log.e(tag, finalMessage)
        logInternal("E", tag, finalMessage, t)
    }

    fun e(message: String, t: Throwable? = null) { e(getCallerTag(), message, t) }

    private fun logInternal(level: String, tag: String, message: String, t: Throwable?) {
        if (prefs?.isLoggingEnabled() != true) return

        val time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(Date())
        val stack = t?.let {
            val rawTrace = Log.getStackTraceString(it)
            if (isRedactionEnabled) redact(rawTrace) else rawTrace
        }
        val fullMessage = if (stack.isNullOrEmpty()) message else "$message\n$stack"

        channel.trySend("$time [$level] $tag: $fullMessage")
    }

    internal fun redact(msg: String): String {
        var result = msg.replace(RECORDING_CONTACT_PATH_REGEX, "$1[CONTACT_REDACTED]")
        result = result.replace(RECORDING_FILENAME_REGEX, "[RECORDING_FILE_REDACTED]")
        result = result.replace(PHONE_REDACTION_REGEX, "[PHONE_REDACTED]")
        return result
    }

    private fun flushSync() {
        if (prefs?.isLoggingEnabled() != true) return
        runCatching {
            runBlocking {
                withTimeoutOrNull(500L) {
                    fileMutex.withLock {
                        ensureWriterLocked()
                        val writer = logWriter ?: return@withLock
                        var message = channel.tryReceive().getOrNull()
                        while (message != null) {
                            writer.write(message)
                            writer.newLine()
                            lineCount += message.count { it == '\n' } + 1
                            message = channel.tryReceive().getOrNull()
                        }
                        writer.flush()
                    }
                }
            }
        }
    }
}
