/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.data.dialer

import android.content.Context
import android.provider.CallLog
import io.avault.dialer.system.permissions.PermissionChecks

/**
 * Call-log deletion operations backed by Android's WRITE_CALL_LOG permission.
 */
object CallLogEditor {

    fun deleteCallEntry(context: Context, callId: String): Result<Boolean> = runCatching {
        check(PermissionChecks.hasWriteCallLogPermission(context)) {
            "Call log write permission is required"
        }
        if (callId.startsWith("rec_")) {
            return@runCatching false
        }
        val deleted = context.contentResolver.delete(
            CallLog.Calls.CONTENT_URI,
            "${CallLog.Calls._ID} = ?",
            arrayOf(callId),
        )
        deleted > 0
    }

    fun clearCallLog(context: Context): Result<Int> = runCatching {
        check(PermissionChecks.hasWriteCallLogPermission(context)) {
            "Call log write permission is required"
        }
        context.contentResolver.delete(
            CallLog.Calls.CONTENT_URI,
            RecentsRepository.phoneHistorySelection,
            RecentsRepository.phoneHistoryArguments(),
        )
    }
}
