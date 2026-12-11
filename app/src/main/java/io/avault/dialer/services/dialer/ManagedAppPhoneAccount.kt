package io.avault.dialer.services.dialer

import android.telecom.PhoneAccount

internal fun isManagedAppPhoneAccount(capabilities: Int?): Boolean {
    val flags = capabilities ?: return false
    val carrierCapabilities = PhoneAccount.CAPABILITY_SIM_SUBSCRIPTION or PhoneAccount.CAPABILITY_CONNECTION_MANAGER
    return flags and PhoneAccount.CAPABILITY_CALL_PROVIDER != 0 && flags and carrierCapabilities == 0
}
