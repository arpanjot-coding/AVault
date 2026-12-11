/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HelperSetupStageTest {

    @Test
    fun resolvesStepsInStrictPlainOrder() {
        assertEquals(
            HelperSetupStage.STEP1_UNLOCK_DEV_OPTIONS,
            HelperSetupStageResolver.resolve(DeviceSetupChecks(), isReady = false),
        )

        val devDone = DeviceSetupChecks(developerOptionsEnabled = true)
        assertEquals(
            HelperSetupStage.STEP2_A_TURN_ON_WIFI,
            HelperSetupStageResolver.resolve(devDone, isReady = false),
        )

        val wifiDone = devDone.copy(wifiConnected = true)
        assertEquals(
            HelperSetupStage.STEP2_C_ENABLE_WIRELESS_DEBUG,
            HelperSetupStageResolver.resolve(wifiDone, isReady = false),
        )
        assertFalse(HelperSetupStageResolver.shouldRunDiscovery(HelperSetupStage.STEP2_C_ENABLE_WIRELESS_DEBUG))

        val wirelessOn = wifiDone.copy(wirelessDebuggingEnabled = true)
        assertEquals(
            HelperSetupStage.STEP2_D_PAIR_WITH_CODE,
            HelperSetupStageResolver.resolve(wirelessOn, isReady = false),
        )
        assertFalse(HelperSetupStageResolver.shouldRunDiscovery(HelperSetupStage.STEP2_D_PAIR_WITH_CODE))
        assertTrue(
            HelperSetupStageResolver.shouldRunDiscovery(
                HelperSetupStage.STEP2_D_PAIR_WITH_CODE,
                userInitiatedPairingOrConnect = true,
            ),
        )

        val paired = wirelessOn.copy(pairedOnce = true)
        assertEquals(
            HelperSetupStage.STEP3_CONNECT_ENGINE,
            HelperSetupStageResolver.resolve(paired, isReady = false),
        )
        assertFalse(HelperSetupStageResolver.shouldRunDiscovery(HelperSetupStage.STEP3_CONNECT_ENGINE))
        assertTrue(
            HelperSetupStageResolver.shouldRunDiscovery(
                HelperSetupStage.STEP3_CONNECT_ENGINE,
                userInitiatedPairingOrConnect = true,
            ),
        )

        assertEquals(
            HelperSetupStage.CONNECTED,
            HelperSetupStageResolver.resolve(paired, isReady = true),
        )
    }

    @Test
    fun firstPairingIsAvailableWhenNotificationsAreBlocked() {
        val checks = DeviceSetupChecks(
            developerOptionsEnabled = true,
            wifiConnected = true,
            notificationsGranted = false,
        )
        assertEquals(
            HelperSetupStage.STEP2_C_ENABLE_WIRELESS_DEBUG,
            HelperSetupStageResolver.resolve(checks, isReady = false),
        )
        assertEquals(
            HelperSetupStage.STEP2_D_PAIR_WITH_CODE,
            HelperSetupStageResolver.resolve(checks.copy(wirelessDebuggingEnabled = true), isReady = false),
        )
    }

    @Test
    fun pairedDeviceWithWirelessTurnedOffResolvesToStep3AndConnectedWinsWhenReady() {
        val pairedWirelessOff = DeviceSetupChecks(
            developerOptionsEnabled = true,
            wifiConnected = true,
            notificationsGranted = true,
            wirelessDebuggingEnabled = false,
            pairedOnce = true,
        )
        assertEquals(
            HelperSetupStage.STEP3_CONNECT_ENGINE,
            HelperSetupStageResolver.resolve(pairedWirelessOff, isReady = false),
        )
        assertEquals(
            HelperSetupStage.CONNECTED,
            HelperSetupStageResolver.resolve(DeviceSetupChecks(), isReady = true),
        )
    }

    @Test
    fun previouslyPairedPhoneCanReconnectWithNotificationsDisabled() {
        val checks = DeviceSetupChecks(
            developerOptionsEnabled = true,
            wifiConnected = true,
            notificationsGranted = false,
            wirelessDebuggingEnabled = true,
            pairedOnce = true,
        )

        assertEquals(
            HelperSetupStage.STEP3_CONNECT_ENGINE,
            HelperSetupStageResolver.resolve(checks, isReady = false),
        )
    }

    @Test
    fun localNetworkPermissionIsRequiredForPairingAndReconnecting() {
        val checks = DeviceSetupChecks(
            developerOptionsEnabled = true,
            wifiConnected = true,
            wirelessDebuggingEnabled = true,
            localNetworkGranted = false,
        )
        assertEquals(HelperSetupStage.STEP2_ALLOW_LOCAL_NETWORK, HelperSetupStageResolver.resolve(checks, false))
        assertEquals(
            HelperSetupStage.STEP2_ALLOW_LOCAL_NETWORK,
            HelperSetupStageResolver.resolve(checks.copy(pairedOnce = true), false),
        )
    }

    @Test
    fun shouldRunDiscovery_isDisabledForNonPairingStagesEvenWhenRequested() {
        val nonDiscoveryStages = listOf(
            HelperSetupStage.STEP1_UNLOCK_DEV_OPTIONS,
            HelperSetupStage.STEP2_A_TURN_ON_WIFI,
            HelperSetupStage.STEP2_ALLOW_LOCAL_NETWORK,
            HelperSetupStage.STEP2_C_ENABLE_WIRELESS_DEBUG,
            HelperSetupStage.CONNECTED,
        )
        for (stage in nonDiscoveryStages) {
            assertFalse(HelperSetupStageResolver.shouldRunDiscovery(stage, userInitiatedPairingOrConnect = false))
            assertFalse(HelperSetupStageResolver.shouldRunDiscovery(stage, userInitiatedPairingOrConnect = true))
        }
    }
}
