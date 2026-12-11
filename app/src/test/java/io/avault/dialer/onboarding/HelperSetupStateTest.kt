package io.avault.dialer.onboarding

import org.junit.Assert.assertEquals
import org.junit.Test

class HelperSetupStateTest {
    @Test
    fun missingHelperOffersDownloadOnTheDirectBuild() {
        assertEquals(HelperSetupState.DOWNLOAD, HelperSetupState.resolve(false, false, false))
        assertEquals(HelperSetupState.DOWNLOAD, HelperSetupState.resolve(false, true, false))
    }

    @Test
    fun installedHelperOffersConnectionInsteadOfAnotherDownload() {
        assertEquals(HelperSetupState.CONNECT, HelperSetupState.resolve(true, false, false))
    }

    @Test
    fun googlePlayCannotOfferTheDownloadOrConnectionForAnIncompatibleHelper() {
        assertEquals(HelperSetupState.GOOGLE_PLAY, HelperSetupState.resolve(false, false, true))
        assertEquals(HelperSetupState.GOOGLE_PLAY, HelperSetupState.resolve(true, false, true))
    }

    @Test
    fun connectedHelperShowsItsReadyState() {
        assertEquals(HelperSetupState.CONNECTED, HelperSetupState.resolve(true, true, false))
        assertEquals(HelperSetupState.CONNECTED, HelperSetupState.resolve(true, true, true))
    }
}
