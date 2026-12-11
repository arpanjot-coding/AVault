/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.shell

import android.os.Bundle
import android.os.IBinder
import android.os.Looper
import android.os.Process
import android.util.Log
import androidx.annotation.Keep
import androidx.core.net.toUri
import io.avault.core.AVaultContract
import io.avault.helper.shell.utils.FakeContext
import io.avault.helper.shell.utils.ShellWorkarounds
import kotlin.system.exitProcess

/**
 * Entry point invoked via `app_process /system/bin io.avault.helper.shell.ShellServiceMain`.
 * Applies shell context workarounds, constructs [ShellService], and delivers its IBinder
 * directly to HelperBinderProvider via ContentProvider.call(), tying lifecycle to Helper's death token.
 */
@Keep
object ShellServiceMain {
    private const val TAG = "AVaultHelperMain"

    @JvmStatic
    fun main(args: Array<String>) {
        try {
            @Suppress("DEPRECATION")
            Looper.prepareMainLooper()
            ShellWorkarounds.apply()

            val authority = args.firstOrNull { it.startsWith("--authority=") }
                ?.substringAfter("--authority=")
                ?.takeIf { it.isNotBlank() }
                ?: AVaultContract.HELPER_BINDER_AUTHORITY

            val launchSecret = args.firstOrNull { it.startsWith("--secret=") }
                ?.substringAfter("--secret=")
                ?.takeIf { it.isNotBlank() }

            if (launchSecret == null) {
                Log.e(TAG, "Missing required --secret argument; exiting.")
                exitProcess(1)
            }

            val shellService = ShellService()
            val payload = Bundle().apply {
                putBinder(AVaultContract.KEY_SHELL_BINDER, shellService.asBinder())
                putInt(AVaultContract.KEY_ENGINE_PID, Process.myPid())
                putString(AVaultContract.KEY_LAUNCH_SECRET, launchSecret)
            }

            val uri = "content://$authority".toUri()
            val response = FakeContext.get().contentResolver.call(
                uri,
                AVaultContract.METHOD_PUBLISH_SHELL_BINDER,
                null,
                payload
            )

            val deathToken: IBinder? = response?.getBinder(AVaultContract.KEY_SHELL_BINDER)
            if (deathToken == null) {
                Log.e(TAG, "HelperBinderProvider did not acknowledge shell binder; exiting.")
                exitProcess(1)
            }

            // Tie the shell process lifetime to AVault Helper's process so orphaned UID 2000 daemons never linger.
            deathToken.linkToDeath({
                Log.i(TAG, "AVault Helper process died; terminating shell daemon cleanly.")
                shellService.destroy()
            }, 0)

            Log.i(TAG, "ShellServiceMain online as UID ${Process.myUid()} PID ${Process.myPid()}")
            Looper.loop()
        } catch (t: Throwable) {
            Log.e(TAG, "Fatal error in ShellServiceMain", t)
            exitProcess(2)
        }
    }
}
