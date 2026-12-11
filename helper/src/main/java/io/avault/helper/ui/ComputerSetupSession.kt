/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.ui

import android.os.SystemClock
import io.avault.helper.bootstrap.ShellLaunchSecurity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal enum class CommandFeedback { REFRESHED, COPIED, COPY_FAILED }

// Keep the command out of saved state, operation logs and generated data-class toString().
internal class ComputerCommand(val text: String, val feedback: CommandFeedback? = null)

/** Owned by the setup ViewModel. All actions run on the UI thread. */
internal class ComputerSetupSession(
    private val build: (String) -> String,
    private val canLaunch: () -> Boolean,
    private val clock: () -> Long = { SystemClock.elapsedRealtime() },
) {
    private val current = MutableStateFlow<ComputerCommand?>(null)
    val command = current.asStateFlow()
    private var secret: String? = null
    private var copied = false

    fun open() {
        if (!canLaunch()) return dismiss()
        display(ShellLaunchSecurity.issueManualAdbSecret(nowMs = clock()))
    }

    private fun display(issued: String) {
        val feedback = if (current.value == null) null else CommandFeedback.REFRESHED
        secret = issued
        copied = false
        current.value = ComputerCommand(build(issued), feedback)
    }

    fun ensureFresh() {
        val previous = secret ?: return
        if (!canLaunch()) return dismiss()
        val usable = ShellLaunchSecurity.currentOrRenewManualSecret(previous, clock()) ?: return dismiss()
        if (usable != previous) display(usable)
    }

    fun copy(displayed: String, putOnClipboard: (String) -> Boolean) {
        // A delayed click on an older dialog must never copy or replace the newer command.
        if (displayed != current.value?.text) return
        ensureFresh()
        val fresh = current.value ?: return
        val success = putOnClipboard(fresh.text)
        copied = copied || success
        current.value = ComputerCommand(
            fresh.text,
            if (success) CommandFeedback.COPIED else CommandFeedback.COPY_FAILED,
        )
    }

    fun dismiss() {
        // The user may close this dialog to transfer a copied command to their computer.
        if (!copied) secret?.let(ShellLaunchSecurity::revoke)
        secret = null
        copied = false
        current.value = null
    }
}
