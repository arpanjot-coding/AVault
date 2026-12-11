/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.shell

import android.content.pm.PackageManager
import android.os.Binder
import android.os.IBinder
import android.os.ParcelFileDescriptor
import android.os.Process
import android.util.Log
import androidx.annotation.Keep
import io.avault.bridge.ILogCallback
import io.avault.bridge.IRecordingCallback
import io.avault.bridge.IShellService
import io.avault.bridge.model.RecordingPlan
import io.avault.core.logging.BridgeLogger
import io.avault.helper.shell.recording.ShellRecordingEngine
import io.avault.helper.shell.utils.FakeContext
import io.avault.helper.shell.utils.ShellWorkarounds
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.system.exitProcess

/**
 * Privileged recording and escalation service running inside an app_process shell (UID 2000/0)
 * spawned directly by AVault Helper (zero external Shizuku dependency).
 */
@Keep
class ShellService : IShellService.Stub() {
    companion object {
        private const val TAG = "AVaultHelperShell"
    }

    private val isInitialized = AtomicBoolean(false)
    private val recordingEngine by lazy { ShellRecordingEngine() }
    private val commandExecutor by lazy { ShellCommandExecutor() }

    @Volatile
    private var logCallback: ILogCallback? = null
    @Volatile
    private var logRedactionEnabled: Boolean = true

    private fun ensureInitialized() {
        if (isInitialized.compareAndSet(false, true)) {
            BridgeLogger.sink = object : BridgeLogger.Sink {
                override fun log(level: String, tag: String, message: String, throwable: Throwable?) {
                    val cb = logCallback
                    val redacted = if (logRedactionEnabled) redact(message) else message
                    if (throwable != null) {
                        Log.println(levelToInt(level), tag, "$redacted\n${Log.getStackTraceString(throwable)}")
                    } else {
                        Log.println(levelToInt(level), tag, redacted)
                    }
                    runCatching {
                        cb?.onLogEvent(level, tag, redacted, throwable?.let { Log.getStackTraceString(it) })
                    }
                }
            }
            ShellWorkarounds.apply()
            BridgeLogger.i(TAG, "ShellService initialized as UID ${Process.myUid()} PID ${Process.myPid()}")
        }
    }

    override fun setLogCallback(appLoggerCallbackBinder: IBinder?, isRedactionEnabled: Boolean) = clearIdentity {
        this.logCallback = appLoggerCallbackBinder?.let { ILogCallback.Stub.asInterface(it) }
        this.logRedactionEnabled = isRedactionEnabled
        ensureInitialized()
    }

    override fun startRecording(
        outputFile: ParcelFileDescriptor,
        plan: RecordingPlan,
        callbackBinder: IBinder?
    ) = clearIdentity {
        ensureInitialized()
        val cb = callbackBinder?.let { IRecordingCallback.Stub.asInterface(it) }
        if (cb == null) {
            runCatching { outputFile.close() }
            throw IllegalArgumentException("Recording requires a live owner callback")
        }
        recordingEngine.start(outputFile, plan, cb)
    }

    override fun stopRecording() = clearIdentity {
        ensureInitialized()
        recordingEngine.stop()
    }

    override fun pauseRecording() = clearIdentity {
        ensureInitialized()
        recordingEngine.pause()
    }

    override fun resumeRecording() = clearIdentity {
        ensureInitialized()
        recordingEngine.resume()
    }

    override fun grantPermission(packageName: String, permissionName: String, userProfileId: Int): Boolean = clearIdentity {
        ensureInitialized()
        commandExecutor.grantPermission(packageName, permissionName, userProfileId)
    }

    override fun getShellUid(): Int = Process.myUid()

    override fun hasPermission(permissionName: String): Boolean = clearIdentity {
        ensureInitialized()
        runCatching {
            val ctx = FakeContext.get()
            ctx.checkPermission(permissionName, Process.myPid(), Process.myUid()) == PackageManager.PERMISSION_GRANTED
        }.getOrDefault(false)
    }

    override fun destroy() {
        BridgeLogger.i(TAG, "ShellService.destroy() shutting down UID ${Process.myUid()}")
        runCatching { recordingEngine.stop() }
        exitProcess(0)
    }

    private inline fun <T> clearIdentity(block: () -> T): T {
        val identityToken = Binder.clearCallingIdentity()
        val workSourceToken = Binder.clearCallingWorkSource()
        try {
            return block()
        } finally {
            Binder.restoreCallingWorkSource(workSourceToken)
            Binder.restoreCallingIdentity(identityToken)
        }
    }

    private fun redact(msg: String): String {
        val phoneRedactionRegex = Regex("(?<!\\d)(?:\\+?(?:\\d[-.\\s]?){8,14}\\d)(?!\\d)")
        return msg.replace(phoneRedactionRegex, "[PHONE_REDACTED]")
    }

    private fun levelToInt(level: String): Int = when (level) {
        "V" -> Log.VERBOSE
        "D" -> Log.DEBUG
        "I" -> Log.INFO
        "W" -> Log.WARN
        "E" -> Log.ERROR
        else -> Log.DEBUG
    }
}
