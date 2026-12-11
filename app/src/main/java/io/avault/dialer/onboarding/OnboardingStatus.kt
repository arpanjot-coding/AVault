/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.onboarding

import android.content.Context
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.services.recording.backend.HelperAvailability
import io.avault.dialer.services.recording.backend.HelperCaptureBackend
import io.avault.dialer.system.permissions.PermissionChecks

/** The microphone is needed for capture, never for ordinary dialler access. */
data class OnboardingStatus(
    val disclaimerAccepted: Boolean,
    val isDefaultDialer: Boolean,
    val recordAudioGranted: Boolean,
    val contactsGranted: Boolean,
    val writeContactsGranted: Boolean = false,
    val callLogGranted: Boolean,
    val callPhoneGranted: Boolean,
    val notificationsGranted: Boolean,
    val batteryExempted: Boolean,
    val helperAvailability: HelperAvailability,
    val helperInstalled: Boolean,
    val setupPending: Boolean = false,
) {
    val minimumSetupMet: Boolean
        get() = disclaimerAccepted

    val canConfigureRecording: Boolean
        get() = disclaimerAccepted && recordAudioGranted

    fun initialStep(reopenGuide: Boolean): Int = when {
        !disclaimerAccepted -> 0
        canConfigureRecording && (reopenGuide || setupPending) -> 2
        else -> 1
    }

    val shouldBypassSetup: Boolean
        get() = minimumSetupMet && !setupPending

    val isHelperConnected: Boolean
        get() = helperInstalled && helperAvailability == HelperAvailability.ENGINE_READY

    companion object {
        fun check(context: Context): OnboardingStatus {
            val preferences = AppPreferences.getInstance(context)
            val helperBackend = HelperCaptureBackend.getInstance(context)
            val helperState = helperBackend.state.value

            return OnboardingStatus(
                disclaimerAccepted = preferences.isDisclaimerAccepted(),
                isDefaultDialer = PermissionChecks.isDefaultDialer(context),
                recordAudioGranted = PermissionChecks.hasRecordAudioPermission(context),
                contactsGranted = PermissionChecks.hasContactsPermission(context),
                writeContactsGranted = PermissionChecks.hasWriteContactsPermission(context),
                callLogGranted = PermissionChecks.hasCallLogPermission(context),
                callPhoneGranted = PermissionChecks.hasCallPhonePermission(context),
                notificationsGranted = PermissionChecks.hasNotificationPermission(context),
                batteryExempted = PermissionChecks.hasBatteryExemption(context),
                helperAvailability = helperState.availability,
                helperInstalled = helperBackend.isHelperPackageInstalled(),
                setupPending = preferences.isSetupPending(),
            )
        }
    }
}
