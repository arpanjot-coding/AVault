/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later,
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package io.avault.dialer.utils

import android.content.Context
import android.telephony.TelephonyManager
import com.google.i18n.phonenumbers.MetadataLoader
import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import com.google.i18n.phonenumbers.Phonenumber
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Singleton manager for phone number parsing and validation backed by Google libphonenumber.
 */
class PhoneNumberManager private constructor(context: Context) {
    private val appContext: Context = context.applicationContext
    private val phoneUtil: PhoneNumberUtil

    init {
        val assetLoader = MetadataLoader { metadataFileName ->
            val fileName = metadataFileName.substringAfterLast("/")
            appContext.assets.open("phonenumber_data/$fileName")
        }
        phoneUtil = PhoneNumberUtil.createInstance(assetLoader)
    }

    companion object {
        @Volatile
        private var INSTANCE: PhoneNumberManager? = null

        private val ANONYMOUS_TOKENS = setOf(
            "unknown",
            "private",
            "anonymous",
            "+anonymous",
            "restricted",
            "blocked",
            "withheld",
            "unavailable",
            "+",
            "#",
        )

        fun getInstance(context: Context): PhoneNumberManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: PhoneNumberManager(context.applicationContext).also { INSTANCE = it }
            }
        }

        /**
         * Normalizes a phone number by removing non-digit characters while preserving a leading '+'.
         * Returns "" for anonymous tokens or inputs without any digits (e.g. "+abc").
         */
        fun normalisePhoneNumber(phoneNumber: String): String {
            val trimmed = phoneNumber.trim().lowercase(Locale.ROOT)
            if (trimmed.isEmpty() || trimmed in ANONYMOUS_TOKENS) {
                return ""
            }

            val digits = trimmed.filter { it.isDigit() }
            if (digits.isEmpty()) return ""
            return if (trimmed.startsWith("+")) "+$digits" else digits
        }

        internal fun screeningNumber(raw: String, region: String, util: PhoneNumberUtil): String? {
            val input = raw.trim()
            if (input.isEmpty() || input.removePrefix("+").any {
                    !it.isDigit() && !it.isWhitespace() && it !in "-()."
                }) return null

            return try {
                val number = util.parse(input, region.uppercase(Locale.ROOT))
                if (util.isPossibleNumberWithReason(number) == PhoneNumberUtil.ValidationResult.IS_POSSIBLE) {
                    util.format(number, PhoneNumberUtil.PhoneNumberFormat.E164)
                }
                else null
            } catch (_: NumberParseException) {
                null
            }
        }
    }

    fun screeningNumber(raw: String): String? {
        val simCountry = runCatching { appContext.getSystemService(TelephonyManager::class.java)?.simCountryIso }.getOrNull()
        val region = simCountry?.takeIf { it.isNotBlank() } ?: getDeviceCountryIso()
        return screeningNumber(raw, region, phoneUtil)
    }

    fun canonicalNumber(raw: String, region: String): String? = screeningNumber(raw, region, phoneUtil)

    /**
     * Determines the device's country ISO code using network ISO, SIM ISO, or device locale,
     * falling back to "zz" when no region is available.
     */
    fun getDeviceCountryIso(): String {
        val telephonyManager = appContext.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager

        val networkIso = runCatching { telephonyManager?.networkCountryIso }.getOrNull()
        if (!networkIso.isNullOrBlank()) return networkIso.lowercase(Locale.ROOT)

        val simIso = runCatching { telephonyManager?.simCountryIso }.getOrNull()
        if (!simIso.isNullOrBlank()) return simIso.lowercase(Locale.ROOT)

        return Locale.getDefault().country.takeIf { it.isNotBlank() }?.lowercase(Locale.ROOT) ?: "zz"
    }

    suspend fun parsePhoneNumber(
        rawNumber: String,
        defaultRegion: String = getDeviceCountryIso(),
    ): Phonenumber.PhoneNumber? = withContext(Dispatchers.Default) {
        val regionCode = defaultRegion.trim().takeIf { it.isNotBlank() }?.uppercase(Locale.ROOT) ?: "ZZ"
        return@withContext try {
            val parsedNumber = phoneUtil.parse(rawNumber, regionCode)
            if (phoneUtil.isValidNumber(parsedNumber)) {
                parsedNumber
            } else {
                val internationalNumberStr = if (rawNumber.startsWith("+")) rawNumber else "+$rawNumber"
                val parsedInternationalNumber = phoneUtil.parse(internationalNumberStr, "ZZ")
                if (phoneUtil.isValidNumber(parsedInternationalNumber)) {
                    parsedInternationalNumber
                } else {
                    null
                }
            }
        } catch (e: Exception) {
            AppLogger.v("Non-parseable phone/VoIP handle (${e.javaClass.simpleName})")
            null
        }
    }

    suspend fun formatToE164(phoneNumber: Phonenumber.PhoneNumber): String? = withContext(Dispatchers.Default) {
        return@withContext phoneUtil.format(phoneNumber, PhoneNumberUtil.PhoneNumberFormat.E164)
    }

    suspend fun getRegionCode(phoneNumber: Phonenumber.PhoneNumber): String? = withContext(Dispatchers.Default) {
        return@withContext phoneUtil.getRegionCodeForNumber(phoneNumber)
    }

    suspend fun isNumberFromDifferentCountry(
        phoneNumber: Phonenumber.PhoneNumber,
        compareCountryIso: String = getDeviceCountryIso(),
    ): Boolean {
        val numberRegion = getRegionCode(phoneNumber)
        return numberRegion != null &&
            !compareCountryIso.equals("zz", ignoreCase = true) &&
            !numberRegion.equals(compareCountryIso, ignoreCase = true)
    }
}
