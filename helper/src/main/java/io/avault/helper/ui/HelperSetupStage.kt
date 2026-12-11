/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.ui

enum class HelperSetupStage {
    STEP1_UNLOCK_DEV_OPTIONS,
    STEP2_A_TURN_ON_WIFI,
    STEP2_ALLOW_LOCAL_NETWORK,
    STEP2_C_ENABLE_WIRELESS_DEBUG,
    STEP2_D_PAIR_WITH_CODE,
    STEP3_CONNECT_ENGINE,
    CONNECTED,
}

data class DeviceSetupChecks(
    val developerOptionsEnabled: Boolean = false,
    val wifiConnected: Boolean = false,
    val notificationsGranted: Boolean = true,
    val wirelessDebuggingEnabled: Boolean = false,
    val pairedOnce: Boolean = false,
    val localNetworkGranted: Boolean = true,
    val appCallNotificationAccess: Boolean = false,
)

object HelperSetupStageResolver {

    fun resolve(checks: DeviceSetupChecks, isReady: Boolean): HelperSetupStage {
        if (isReady) return HelperSetupStage.CONNECTED
        if (!checks.developerOptionsEnabled) return HelperSetupStage.STEP1_UNLOCK_DEV_OPTIONS
        if (!checks.wifiConnected) return HelperSetupStage.STEP2_A_TURN_ON_WIFI
        if (!checks.localNetworkGranted) return HelperSetupStage.STEP2_ALLOW_LOCAL_NETWORK
        if (checks.pairedOnce) return HelperSetupStage.STEP3_CONNECT_ENGINE
        if (!checks.wirelessDebuggingEnabled) {
            return HelperSetupStage.STEP2_C_ENABLE_WIRELESS_DEBUG
        }
        return HelperSetupStage.STEP2_D_PAIR_WITH_CODE
    }

    /**
     * Start discovery only when the user asks to pair or connect.
     */
    fun shouldRunDiscovery(
        stage: HelperSetupStage,
        userInitiatedPairingOrConnect: Boolean = false,
    ): Boolean {
        if (!userInitiatedPairingOrConnect) return false
        return stage == HelperSetupStage.STEP2_D_PAIR_WITH_CODE ||
            stage == HelperSetupStage.STEP3_CONNECT_ENGINE
    }
}
