/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later,
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package io.avault.dialer

import android.app.Application
import io.avault.dialer.services.callDetection.CallDetectionOrchestrator
import io.avault.dialer.system.AppLanguageResolver
import io.avault.dialer.system.export.AudioExporter
import io.avault.dialer.system.security.VaultEncryptionManager
import io.avault.dialer.utils.AppLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * AVaultApplication is run when the app process is created. Can be seen as the very first entry point of the app.
 */
class AVaultApplication : Application() {

    private val startupScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        val appCtx = applicationContext
        AppLogger.init(appCtx)
        AppLanguageResolver.sanitizeStoredApplicationLocale()
        CallDetectionOrchestrator.syncComponents(appCtx)

        // Purge transient decrypted playback/export caches and orphaned temp files off the main thread.
        startupScope.launch {
            runCatching { VaultEncryptionManager.cleanupStaleTempFiles(appCtx) }
            runCatching { AudioExporter.cleanupExpiredExports(appCtx) }
        }
    }
}
