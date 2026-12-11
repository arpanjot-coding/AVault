/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.system.permissions

import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

/**
 * Play-Store-compliant permission abstractions used by AVault Dialer (:app).
 * Privilege-escalated AppOp / Shell grants live strictly outside the Play app inside :helper.
 */
sealed class AppPermission {
    abstract val permissionIdentifier: String
    abstract fun isGranted(context: Context): Boolean

    data class Runtime(val manifestString: String) : AppPermission() {
        override val permissionIdentifier: String = manifestString

        override fun isGranted(context: Context): Boolean {
            return ContextCompat.checkSelfPermission(
                context,
                manifestString
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    object DefaultDialerRole : AppPermission() {
        override val permissionIdentifier: String = "android.app.role.DIALER"

        override fun isGranted(context: Context): Boolean {
            return PermissionChecks.isDefaultDialer(context)
        }
    }
}
