package io.avault.dialer.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VaultSourceLabelsTest {
    @Test fun phoneAndGenericAppCallsUseTheirDisplayedLabelsForSearch() {
        val labels = VaultSourceLabels("Téléphone", "Appels via des applis")
        assertEquals("Téléphone", labels.display("cellular"))
        assertTrue(labels.matches("Cellular", "TÉLÉ"))
        assertTrue(labels.matches("Cellular", "phone"))
        assertTrue(labels.matches("VoIP", "applis"))
        assertTrue(labels.matches("VoIP", "voip"))
        assertEquals("Signal", labels.display("Signal"))
        assertTrue(labels.matches("Signal", "sign"))
        assertFalse(labels.matches("Signal", "phone"))
    }
}
