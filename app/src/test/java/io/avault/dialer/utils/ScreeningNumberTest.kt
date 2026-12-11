package io.avault.dialer.utils

import com.google.i18n.phonenumbers.PhoneNumberUtil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScreeningNumberTest {
    private val util = PhoneNumberUtil.getInstance()

    @Test
    fun nationalAndInternationalFormatsUseTheSameBlocklistEntry() {
        val expected = "+442079460123"
        for (number in listOf("020 7946 0123", "+44 (20) 7946-0123", "0044 20 7946 0123")) {
            assertEquals(expected, PhoneNumberManager.screeningNumber(number, "gb", util))
        }
    }

    @Test
    fun internationalNumbersMatchEvenIfTheUserIsRoaming() {
        assertEquals("+442079460123", PhoneNumberManager.screeningNumber("+442079460123", "FR", util))
    }

    @Test
    fun withheldNumbersAndServiceCodesCannotBeAdded() {
        for (number in listOf("", "Private", "999", "*123#", "02079460123;123", "02079460123 ext 42", "+invalid")) {
            assertNull(PhoneNumberManager.screeningNumber(number, "GB", util))
        }
        assertNull(PhoneNumberManager.screeningNumber("5550123", "US", util))
    }
}
