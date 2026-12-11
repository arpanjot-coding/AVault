/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.bootstrap

import org.junit.Assert.assertTrue
import org.junit.Test

class EngineCommandBuilderTest {

    @Test
    fun buildAppProcessCommand_includesAuthorityAndSecretAndDetachesCleanly() {
        val cmd = EngineProcessManager.buildAppProcessCommand(
            apkPath = "/data/app/~~abc/io.avault.helper/base.apk",
            authority = "io.avault.helper.binder",
            launchSecret = "deadbeef",
        )
        assertTrue(cmd.contains("/system/bin/app_process /system/bin io.avault.helper.shell.ShellServiceMain"))
        assertTrue(cmd.contains("--authority=io.avault.helper.binder"))
        assertTrue(cmd.contains("--secret=deadbeef"))
        assertTrue(cmd.contains("setsid"))
    }
}
