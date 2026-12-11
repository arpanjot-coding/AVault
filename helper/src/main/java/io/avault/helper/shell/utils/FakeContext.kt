/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.shell.utils

import android.annotation.SuppressLint
import android.content.AttributionSource
import android.content.ContentResolver
import android.content.Context
import android.content.ContextWrapper
import android.content.IContentProvider
import android.content.pm.PackageManager
import android.os.Binder
import android.os.Build
import android.os.Process
import androidx.annotation.Keep
import androidx.annotation.RequiresApi
import io.avault.core.logging.BridgeLogger
import io.avault.helper.shell.utils.wrappers.ActivityManager
import java.util.concurrent.ConcurrentHashMap

@SuppressLint("PrivateApi", "DiscouragedPrivateApi")
class FakeContext private constructor(
    systemContext: Context?,
) : ContextWrapper(systemContext) {

    companion object {
        private const val TAG = "FakeContext"
        const val PACKAGE_NAME = "com.android.shell"
        const val ROOT_UID = 0

        val instance: FakeContext by lazy {
            val sysCtx = ShellWorkarounds.getSystemContext()
            if (sysCtx == null) {
                BridgeLogger.w(TAG, "ActivityThread.getSystemContext() returned null; running with minimal FakeContext")
            }
            FakeContext(sysCtx)
        }

        fun get(): FakeContext = instance

        private val sharedProviderToken = Binder("FakeContextProviderToken")
        private val providerCache = ConcurrentHashMap<String, IContentProvider>()
    }

    private val contentResolver = object : ContentResolver(this) {
        @Suppress("unused", "ProtectedInFinal")
        @Keep
        protected fun acquireProvider(c: Context?, name: String?): IContentProvider? {
            if (name == null) return null
            val cached = providerCache[name]
            if (cached != null && cached.asBinder().isBinderAlive) return cached
            synchronized(providerCache) {
                val rechecked = providerCache[name]
                if (rechecked != null && rechecked.asBinder().isBinderAlive) return rechecked
                val provider = ActivityManager.getContentProviderExternal(name, sharedProviderToken) ?: return null
                providerCache[name] = provider
                return provider
            }
        }

        @Suppress("unused")
        @Keep
        fun releaseProvider(icp: IContentProvider?): Boolean = true

        @Suppress("unused", "ProtectedInFinal")
        @Keep
        protected fun acquireUnstableProvider(c: Context?, name: String?): IContentProvider? =
            acquireProvider(c, name)

        @Suppress("unused")
        @Keep
        fun releaseUnstableProvider(icp: IContentProvider?): Boolean = true

        @Suppress("unused")
        @Keep
        fun unstableProviderDied(icp: IContentProvider?) {
            if (icp == null) return
            providerCache.values.remove(icp)
        }
    }

    override fun getPackageName(): String = PACKAGE_NAME
    override fun getOpPackageName(): String = PACKAGE_NAME

    @RequiresApi(Build.VERSION_CODES.S)
    override fun getAttributionSource(): AttributionSource {
        // Use actual process UID so UID 0 (root) matches Binder.getCallingUid() in AudioRecord/AppOps.
        return AttributionSource.Builder(Process.myUid())
            .setPackageName(opPackageName)
            .build()
    }

    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    @Suppress("unused")
    override fun getDeviceId(): Int = Context.DEVICE_ID_DEFAULT

    override fun checkPermission(permission: String, pid: Int, uid: Int): Int {
        val base = baseContext ?: return PackageManager.PERMISSION_DENIED
        return base.checkPermission(permission, pid, uid)
    }

    override fun getSystemService(name: String): Any? = baseContext?.getSystemService(name)

    override fun getApplicationContext(): Context = this
    override fun createPackageContext(packageName: String, flags: Int): Context = this
    override fun getContentResolver(): ContentResolver = contentResolver
}
