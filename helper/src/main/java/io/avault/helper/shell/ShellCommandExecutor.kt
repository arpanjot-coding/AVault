/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.shell

import io.avault.core.logging.BridgeLogger
import java.util.concurrent.TimeUnit

class ShellCommandExecutor {
    companion object {
        private const val TAG = "ShellCommandExecutor"
        private const val COMMAND_TIMEOUT_SECONDS = 10L
    }

    fun grantPermission(packageName: String, permissionName: String, userProfileId: Int): Boolean =
        execute("pm", "grant", "--user", userProfileId.toString(), packageName, permissionName)

    private fun execute(vararg command: String): Boolean {
        var process: Process? = null
        return try {
            BridgeLogger.i(TAG, "Executing shell command: ${command.joinToString(" ")}")
            process = ProcessBuilder(*command).start()

            // Drain stdout and stderr concurrently so large output cannot deadlock OS pipe buffers before waitFor().
            var inputOutput = ""
            var errorOutput = ""
            val stdoutThread = Thread({
                inputOutput = runCatching {
                    process.inputStream.bufferedReader().use { it.readText().trim() }
                }.getOrDefault("")
            }, "ShellCmd-Stdout").apply {
                isDaemon = true
                start()
            }
            val stderrThread = Thread({
                errorOutput = runCatching {
                    process.errorStream.bufferedReader().use { it.readText().trim() }
                }.getOrDefault("")
            }, "ShellCmd-Stderr").apply {
                isDaemon = true
                start()
            }

            val finished = process.waitFor(COMMAND_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            if (!finished) {
                process.destroyForcibly()
                stdoutThread.join(500L)
                stderrThread.join(500L)
                BridgeLogger.e(TAG, "Command timed out after ${COMMAND_TIMEOUT_SECONDS}s: ${command.joinToString(" ")}")
                return false
            }

            stdoutThread.join(1_000L)
            stderrThread.join(1_000L)
            val exitCode = process.exitValue()
            if (exitCode == 0) {
                if (errorOutput.isNotEmpty()) {
                    BridgeLogger.w(TAG, "Command exited 0 with stderr: $errorOutput")
                } else {
                    BridgeLogger.i(TAG, "Command succeeded: ${inputOutput.ifBlank { "OK" }}")
                }
                true
            } else {
                BridgeLogger.e(TAG, "Command failed ($exitCode): out=$inputOutput err=$errorOutput")
                false
            }
        } catch (e: Exception) {
            BridgeLogger.e(TAG, "Exception executing ${command.joinToString(" ")}", e)
            false
        } finally {
            runCatching { process?.inputStream?.close() }
            runCatching { process?.errorStream?.close() }
            runCatching { process?.outputStream?.close() }
            runCatching { process?.destroy() }
        }
    }
}
