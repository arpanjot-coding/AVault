/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.bootstrap

import io.avault.helper.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EngineProcessManagerLogicTest {

    @Test
    fun engineFailureReason_mapsEveryReasonToLocalizedStringRes() {
        val expected = mapOf(
            EngineFailureReason.LOCAL_NETWORK_PERMISSION_REQUIRED to R.string.helper_network_desc,
            EngineFailureReason.INVALID_PAIRING_CODE to R.string.helper_msg_enter_6_digits,
            EngineFailureReason.PAIRING_POPUP_NOT_FOUND to R.string.helper_err_pairing_popup_closed,
            EngineFailureReason.PAIRING_FAILED to R.string.helper_err_pairing,
            EngineFailureReason.WIRELESS_DEBUG_NOT_FOUND to R.string.helper_err_no_wifi_debug,
            EngineFailureReason.ENGINE_CONNECT_TIMEOUT to R.string.helper_err_connect_timeout,
            EngineFailureReason.ROOT_FAILED to R.string.helper_err_generic,
            EngineFailureReason.GENERIC to R.string.helper_err_generic,
        )
        assertEquals(EngineFailureReason.entries.size, expected.size)
        for (reason in EngineFailureReason.entries) {
            assertEquals(expected[reason], reason.toMessageRes())
        }
    }

    @Test
    fun mdnsLeaseController_protectsInFlightOperationFromUiStageTransitionStop() {
        val lease = MdnsLeaseController()

        assertTrue(lease.onUiStart())
        assertTrue(lease.acquireOperation())
        assertTrue(lease.hasActiveOperation())

        // Simulates UI stage transitioning to STEP3 mid-pairing and calling stopDiscovery().
        assertFalse(lease.onUiStop())
        assertTrue(lease.hasActiveOperation())

        // Once pairing + connect completes, releasing the operation lease allows teardown.
        assertTrue(lease.releaseOperation())
        assertFalse(lease.hasActiveOperation())
    }

    @Test
    fun mdnsLeaseController_handlesOverlappingOperationsCorrectly() {
        val lease = MdnsLeaseController()

        assertTrue(lease.acquireOperation())
        assertTrue(lease.acquireOperation())
        assertFalse(lease.releaseOperation())
        assertTrue(lease.hasActiveOperation())
        assertTrue(lease.releaseOperation())
        assertFalse(lease.hasActiveOperation())
    }
}
