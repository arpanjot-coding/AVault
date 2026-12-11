package io.avault.dialer.data.dialer

import io.avault.dialer.utils.PhoneNumberManager
import java.util.Locale

/** Keep country codes, extension digits and service codes. Unknown formats must never
 * collapse to the same key just because their final digits happen to match. */
internal fun contactNumberKey(raw: String, canonical: (String) -> String?): String {
    val input = raw.trim()
    if (input.isEmpty() || input.startsWith('-')) return ""
    if (input.removePrefix("+").any { !it.isDigit() && !it.isWhitespace() && it !in "-()." }) {
        return if (input.any { it.isDigit() } && input.all { it.isDigit() || it in "+-(). #*,;" }) {
            input.filter { it.isDigit() || it in "+#*,;" }
        } else ""
    }
    return canonical(input) ?: PhoneNumberManager.normalisePhoneNumber(input)
}

/** Build once per provider snapshot, off the UI thread. Duplicate identities stay ambiguous. */
internal class ContactNumberIndex(
    contacts: List<DeviceContact>,
    private val canonical: (String) -> String?,
) {
    private val numbers = mutableMapOf<String, DeviceContact?>()
    private val names = mutableMapOf<String, DeviceContact?>()
    private val keys = mutableMapOf<String, String>()

    init {
        for (contact in contacts) {
            names.index(contact.displayName.trim().lowercase(Locale.ROOT), contact)
            for (phone in contact.phoneNumbers) {
                val key = keys.getOrPut(phone) { contactNumberKey(phone, canonical) }
                numbers.index(key, contact)
            }
        }
    }

    private fun MutableMap<String, DeviceContact?>.index(key: String, contact: DeviceContact) {
        if (key.isEmpty()) return
        if (!containsKey(key)) put(key, contact)
        else if (get(key)?.id != contact.id) put(key, null)
    }

    fun find(number: String, cachedName: String?, isAppCall: Boolean = false): DeviceContact? {
        val key = keys[number] ?: contactNumberKey(number, canonical)
        if (key.isNotEmpty()) {
            val contact = numbers[key]
            if (contact != null || !isAppCall) return contact
        }
        return names[cachedName?.trim()?.lowercase(Locale.ROOT) ?: return null]
    }

    fun filterContacts(contacts: List<DeviceContact>, query: String): List<DeviceContact> {
        if (query.isBlank()) return contacts
        val needle = query.trim()
        val phone = PhoneQuery(needle, canonical)
        return contacts.filter { contact ->
            contact.displayName.contains(needle, ignoreCase = true) ||
                contact.phoneNumbers.any { phone.matches(it, keys[it]) }
        }
    }

    fun filterRecents(calls: List<JoinedRecentCall>, query: String): List<JoinedRecentCall> {
        if (query.isBlank()) return calls
        val needle = query.trim()
        val phone = PhoneQuery(needle, canonical)
        return calls.filter { item ->
            val call = item.call
            val key = keys[call.number] ?: contactNumberKey(call.number, canonical)
            val liveContact = if (key.isEmpty()) find(call.number, call.cachedName) else numbers[key]
            liveContact?.displayName?.contains(needle, ignoreCase = true) == true ||
                call.cachedName?.contains(needle, ignoreCase = true) == true ||
                item.linkedRecording?.contactName?.contains(needle, ignoreCase = true) == true ||
                phone.matches(call.number, key)
        }
    }
}

private class PhoneQuery(private val needle: String, canonical: (String) -> String?) {
    private val number = contactNumberKey(needle, canonical)
    private val digits = if (number.isNotEmpty()) needle.filter { it.isDigit() } else ""

    fun matches(raw: String, key: String?): Boolean =
        raw.contains(needle, ignoreCase = true) || (number.isNotEmpty() && (
            key == number || (digits.isNotEmpty() &&
                (raw.filter { it.isDigit() }.contains(digits) || key?.contains(digits) == true))
            ))
}
