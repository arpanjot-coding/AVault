/*
 * AVault Helper
 * Licensed under the GNU General Public License v3 or later.
 */

package io.avault.helper.bootstrap

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

object LocalNetworkPermission {
    const val NAME = Manifest.permission.ACCESS_LOCAL_NETWORK

    fun isGranted(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.CINNAMON_BUN ||
            ContextCompat.checkSelfPermission(context, NAME) == PackageManager.PERMISSION_GRANTED
}
