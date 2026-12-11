/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.shell.utils.wrappers

import android.annotation.SuppressLint
import android.content.Context
import android.content.IContentProvider
import android.content.Intent
import android.os.Bundle
import android.os.IBinder
import android.os.IInterface
import io.avault.core.logging.BridgeLogger
import io.avault.helper.shell.utils.FakeContext
import java.lang.reflect.Method

@SuppressLint("PrivateApi", "DiscouragedPrivateApi")
object ActivityManager {
    private const val TAG = "HelperActivityManager"

    private val manager: IInterface by lazy {
        ServiceManager.getService(Context.ACTIVITY_SERVICE, "android.app.IActivityManager")
    }

    private val getContentProviderExternalMethod: Method by lazy {
        manager.javaClass.getMethod(
            "getContentProviderExternal",
            String::class.java,
            Int::class.javaPrimitiveType,
            IBinder::class.java,
            String::class.java
        )
    }

    fun getContentProviderExternal(name: String?, token: IBinder): IContentProvider? {
        return try {
            val providerHolder = getContentProviderExternalMethod.invoke(
                manager,
                name,
                FakeContext.ROOT_UID,
                token,
                FakeContext.PACKAGE_NAME
            ) ?: return null
            val providerField = providerHolder.javaClass.getDeclaredField("provider").apply {
                isAccessible = true
            }
            providerField.get(providerHolder) as? IContentProvider
        } catch (e: ReflectiveOperationException) {
            BridgeLogger.e(TAG, "Could not invoke getContentProviderExternal method", e)
            null
        }
    }

    private val getStartActivityAsUserWithFeatureMethod: Method by lazy {
        val iApplicationThreadClass = Class.forName("android.app.IApplicationThread")
        val profilerInfoClass = Class.forName("android.app.ProfilerInfo")
        manager.javaClass.getMethod(
            "startActivityAsUserWithFeature",
            iApplicationThreadClass,
            String::class.java,
            String::class.java,
            Intent::class.java,
            String::class.java,
            IBinder::class.java,
            String::class.java,
            Int::class.javaPrimitiveType,
            Int::class.javaPrimitiveType,
            profilerInfoClass,
            Bundle::class.java,
            Int::class.javaPrimitiveType
        )
    }

    fun startActivity(intent: Intent, options: Bundle? = null): Int {
        return try {
            getStartActivityAsUserWithFeatureMethod.invoke(
                manager,
                null,
                FakeContext.PACKAGE_NAME,
                null,
                intent,
                null,
                null,
                null,
                0,
                0,
                null,
                options,
                -2
            ) as Int
        } catch (e: Throwable) {
            BridgeLogger.e(TAG, "Could not invoke startActivityAsUserWithFeature", e)
            0
        }
    }

    private val forceStopPackageMethod: Method by lazy {
        manager.javaClass.getMethod(
            "forceStopPackage",
            String::class.java,
            Int::class.javaPrimitiveType
        )
    }

    fun forceStopPackage(packageName: String) {
        try {
            forceStopPackageMethod.invoke(manager, packageName, -2)
        } catch (e: Throwable) {
            BridgeLogger.e(TAG, "Could not invoke forceStopPackage", e)
        }
    }
}
