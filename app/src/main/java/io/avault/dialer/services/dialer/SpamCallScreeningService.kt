/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.services.dialer

import android.app.role.RoleManager
import android.content.Context
import android.telecom.Call
import android.telecom.CallScreeningService
import android.telecom.Connection
import android.telecom.PhoneAccount
import android.telecom.TelecomManager
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.utils.PhoneNumberManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

internal fun Context.hasSpamScreeningRole(): Boolean =
    getSystemService(RoleManager::class.java)?.isRoleHeld(RoleManager.ROLE_CALL_SCREENING) == true

internal fun screenableNumber(
    incoming: Boolean,
    isPhoneNumber: Boolean,
    allowed: Boolean,
    emergency: Boolean,
    number: String?,
): String? = number?.takeIf { incoming && isPhoneNumber && allowed && !emergency && it.isNotBlank() }

private fun Call.Details.screenableNumber(): String? = screenableNumber(
    incoming = callDirection == Call.Details.DIRECTION_INCOMING,
    isPhoneNumber = handle?.scheme == PhoneAccount.SCHEME_TEL,
    allowed = handlePresentation == TelecomManager.PRESENTATION_ALLOWED,
    emergency = hasProperty(Call.Details.PROPERTY_EMERGENCY_CALLBACK_MODE) ||
        hasProperty(Call.Details.PROPERTY_NETWORK_IDENTIFIED_EMERGENCY_CALL),
    number = handle?.schemeSpecificPart,
)

internal fun Call.Details.hasFailedNumberVerification(): Boolean =
    screenableNumber() != null && callerNumberVerificationStatus == Connection.VERIFICATION_STATUS_FAILED

class SpamCallScreeningService : CallScreeningService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onScreenCall(callDetails: Call.Details) {
        if (callDetails.callDirection != Call.Details.DIRECTION_INCOMING) return

        val number = callDetails.screenableNumber()
        if (number == null) {
            respondToCall(callDetails, CallResponse.Builder().build())
            return
        }

        scope.launch {
            val lookup = async(Dispatchers.IO) { runCatching { isBlocked(number) }.getOrDefault(false) }
            val blocked = withTimeoutOrNull(350) { lookup.await() } ?: false
            lookup.cancel()
            respondToCall(callDetails, CallResponse.Builder()
                .setDisallowCall(blocked)
                .setRejectCall(blocked)
                .setSkipNotification(blocked)
                .build()
            )
        }
    }

    private fun isBlocked(rawNumber: String): Boolean {
        val prefs = AppPreferences.getInstance(applicationContext)
        if (!prefs.isSpamProtectionEnabled()) return false
        val blockedNumbers = prefs.getSpamBlockedNumbers()
        if (blockedNumbers.isEmpty() || !hasSpamScreeningRole()) return false

        val number = PhoneNumberManager.getInstance(applicationContext).screeningNumber(rawNumber)
        return number != null && number in blockedNumbers
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
