/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later,
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package io.avault.dialer.data.call

import android.content.Context
import android.net.Uri
import android.os.Parcelable
import android.provider.ContactsContract
import io.avault.dialer.system.permissions.PermissionChecks
import io.avault.dialer.utils.AppLogger
import io.avault.dialer.utils.PhoneNumberManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.parcelize.Parcelize

/**
 * Carries the enriched metadata associated with a single call that is being (or will be) recorded.
 * @param normalisedPhoneNumber The normalized original phone number string [PhoneNumberManager.normalisePhoneNumber], which may be an empty string if anonymous.
 * @param formattedE164Number The standardized E.164 format of the phone number, if parsing and formatting were successful.
 * @param direction Whether the call is incoming or outgoing.
 * @param isCrossCountry Whether the call is cross-country.
 * @param callerName The caller/contact name associated with the phone number in the user contacts, then fallback to Telecom/CallerID name, if available.
 * @param isCallAudioVoIpBased A boolean indicating whether the call audio is VoIP-based or not.
 */
@Parcelize
data class EnrichedCallData(
    val normalisedPhoneNumber: String,
    val formattedE164Number: String? = null,
    val direction: CallDirection,
    val isCrossCountry: Boolean = false,
    val callerName: String? = null,
    val packageName: String? = null,
    val isCallAudioVoIpBased: Boolean = false,
    val isThirdPartyCall: Boolean = isCallAudioVoIpBased,
) : Parcelable {

    /**
     * Returns the best available phone number for display and filename purposes.
     * Try the standardized E.164 number first, then fall back to the normalized phone number if necessary.
     */
    fun getBestNumber() = formattedE164Number ?: normalisedPhoneNumber

    companion object {
        /**
         * The key used to pass RecordingMetadata in an Intent when starting the recording service.
         */
        const val EXTRA_METADATA = "io.avault.dialer.EXTRA_RECORDING_METADATA"

        /**
         * Attempts to enrich the provided RawCallData with additional information.
         */
        suspend fun enrichMetadata(context: Context, base: RawCallData): EnrichedCallData =
            withContext(Dispatchers.Default) {
                val appContext = context.applicationContext
                val raw = base.rawPhoneNumber

                // Blank handle: VoIP calls commonly omit a PSTN number and should not be flagged cross-country.
                if (raw.isBlank()) {
                    return@withContext EnrichedCallData(
                        normalisedPhoneNumber = "",
                        direction = base.direction,
                        isCrossCountry = !base.isCallAudioVoIpBased,
                        callerName = base.osProvidedCallerName,
                        packageName = base.packageName,
                        isCallAudioVoIpBased = base.isCallAudioVoIpBased,
                        isThirdPartyCall = base.isThirdPartyCall,
                    )
                }

                val phoneNumberManager = PhoneNumberManager.getInstance(appContext)
                val parsedNumber = phoneNumberManager.parsePhoneNumber(raw)
                if (parsedNumber == null) {
                    AppLogger.v("Handle could not be parsed as PSTN number; isVoip=${base.isCallAudioVoIpBased}")
                    return@withContext EnrichedCallData(
                        normalisedPhoneNumber = PhoneNumberManager.normalisePhoneNumber(raw),
                        direction = base.direction,
                        isCrossCountry = !base.isCallAudioVoIpBased,
                        callerName = base.osProvidedCallerName,
                        packageName = base.packageName,
                        isCallAudioVoIpBased = base.isCallAudioVoIpBased,
                        isThirdPartyCall = base.isThirdPartyCall,
                    )
                }

                val standardized = phoneNumberManager.formatToE164(parsedNumber)
                val crossCountry = phoneNumberManager.isNumberFromDifferentCountry(parsedNumber)
                var callerName = base.osProvidedCallerName
                if (callerName.isNullOrBlank()) {
                    callerName = getContactName(appContext, raw)
                }

                AppLogger.v(
                    "Enriched metadata: hasNumber=${raw.isNotBlank()}, hasE164=${standardized != null}, " +
                        "crossCountry=$crossCountry, hasCallerName=${!callerName.isNullOrBlank()}, isVoip=${base.isCallAudioVoIpBased}"
                )
                return@withContext EnrichedCallData(
                    normalisedPhoneNumber = PhoneNumberManager.normalisePhoneNumber(raw),
                    formattedE164Number = standardized,
                    direction = base.direction,
                    isCrossCountry = crossCountry,
                    callerName = callerName,
                    packageName = base.packageName,
                    isCallAudioVoIpBased = base.isCallAudioVoIpBased,
                    isThirdPartyCall = base.isThirdPartyCall,
                )
            }

        /**
         * Looks up the contact name associated with a given phone number off the main thread.
         */
        private suspend fun getContactName(context: Context, phoneNumber: String): String? =
            withContext(Dispatchers.IO) {
                if (!PermissionChecks.hasContactsPermission(context)) return@withContext null

                val lookupUri = Uri.withAppendedPath(
                    ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                    Uri.encode(phoneNumber)
                )
                val projection = arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME)

                runCatching {
                    context.contentResolver.query(lookupUri, projection, null, null, null)?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val nameIndex = cursor.getColumnIndex(ContactsContract.PhoneLookup.DISPLAY_NAME)
                            if (nameIndex != -1) cursor.getString(nameIndex) else null
                        } else null
                    }
                }.onFailure {
                    AppLogger.w("Contact name lookup failed", it)
                }.getOrNull()
            }
    }
}
