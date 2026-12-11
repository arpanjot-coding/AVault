package io.avault.dialer.services.dialer

import android.telecom.PhoneAccount
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ManagedAppPhoneAccountTest {
    @Test fun classifiesManagedAppCallingSeparateFromCarrierTelephony() {
        val provider = PhoneAccount.CAPABILITY_CALL_PROVIDER
        assertTrue(isManagedAppPhoneAccount(provider))
        assertFalse(isManagedAppPhoneAccount(provider or PhoneAccount.CAPABILITY_SIM_SUBSCRIPTION))
        assertFalse(isManagedAppPhoneAccount(provider or PhoneAccount.CAPABILITY_CONNECTION_MANAGER))
        assertFalse(isManagedAppPhoneAccount(null))
    }
}
