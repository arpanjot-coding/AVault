/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.onboarding

internal enum class HelperSetupState {
    DOWNLOAD,
    CONNECT,
    CONNECTED,
    GOOGLE_PLAY;

    companion object {
        fun resolve(helperInstalled: Boolean, helperConnected: Boolean, installedFromGooglePlay: Boolean): HelperSetupState =
            when {
                helperInstalled && helperConnected -> CONNECTED
                installedFromGooglePlay -> GOOGLE_PLAY
                helperInstalled -> CONNECT
                else -> DOWNLOAD
            }
    }
}
