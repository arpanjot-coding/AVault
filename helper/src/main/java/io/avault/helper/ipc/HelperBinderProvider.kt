/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.ipc

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.Binder
import android.os.Bundle
import android.os.Process
import io.avault.bridge.IShellService
import io.avault.core.AVaultContract
import io.avault.core.logging.BridgeLogger
import io.avault.helper.bootstrap.HelperActivationMode
import io.avault.helper.bootstrap.HelperPreferences
import io.avault.helper.bootstrap.ShellLaunchSecurity

/**
 * Exported exclusively so UID 2000 (ADB shell) or UID 0 (root) `app_process` can deliver
 * the privileged [IShellService] IBinder into AVault Helper.
 * Enforces BOTH kernel calling UID allowlist AND single-use ephemeral `--secret` verification.
 */
class HelperBinderProvider : ContentProvider() {

    override fun onCreate(): Boolean = true

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle {
        if (method != AVaultContract.METHOD_PUBLISH_SHELL_BINDER) {
            throw IllegalArgumentException("Unsupported method: $method")
        }

        val callingUid = Binder.getCallingUid()
        if (!isPrivilegedShellUid(callingUid)) {
            BridgeLogger.w(TAG, "Rejected shell binder publish from untrusted UID $callingUid")
            throw SecurityException("Caller UID $callingUid is not shell/root")
        }

        val payload = extras ?: throw SecurityException("Missing payload bundle")
        val launchSecret = payload.getString(AVaultContract.KEY_LAUNCH_SECRET)
        if (!ShellLaunchSecurity.isPending(launchSecret)) {
            BridgeLogger.w(TAG, "Rejected shell binder publish: invalid or expired launch secret (uid=$callingUid)")
            throw SecurityException("Invalid or expired Helper launch secret")
        }

        val binder = payload.getBinder(AVaultContract.KEY_SHELL_BINDER)
            ?: throw IllegalArgumentException("Missing shell_binder")
        val shellService = IShellService.Stub.asInterface(binder)
            ?: throw IllegalArgumentException("Invalid IShellService binder")

        val enginePid = payload.getInt(AVaultContract.KEY_ENGINE_PID, -1)
        val registered = HelperBinderRegistry.registerShellService(
            service = shellService,
            pid = enginePid,
            uid = callingUid,
            secret = launchSecret,
        )
        if (registered.activationMode != HelperActivationMode.NONE) {
            context?.let { ctx ->
                HelperPreferences(ctx).lastActivationMode = registered.activationMode
            }
        }

        return Bundle().apply {
            putBinder(AVaultContract.KEY_SHELL_BINDER, HelperBinderRegistry.processDeathToken)
        }
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? = null

    override fun getType(uri: Uri): String? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = 0

    companion object {
        private const val TAG = "HelperBinderProvider"
        private const val ROOT_UID = 0
        private const val SHELL_UID = 2000

        internal fun isPrivilegedShellUid(callingUid: Int): Boolean {
            return callingUid == SHELL_UID || callingUid == ROOT_UID
        }
    }
}
