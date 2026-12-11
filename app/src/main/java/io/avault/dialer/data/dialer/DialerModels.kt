/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.data.dialer

import io.avault.dialer.data.call.CallLogEntry

enum class RecentCallType {
    INCOMING,
    OUTGOING,
    MISSED,
    REJECTED,
    BLOCKED,
    VOICEMAIL,
    UNKNOWN,
}

data class SystemRecentCall(
    val id: String,
    val number: String,
    val cachedName: String?,
    val timestampMs: Long,
    val durationSeconds: Long,
    val type: RecentCallType,
    val photoUri: String?,
    val isVoip: Boolean = false,
    val countryIso: String? = null,
)

data class JoinedRecentCall(
    val call: SystemRecentCall,
    val linkedRecording: CallLogEntry?,
)

data class DeviceContact(
    val id: Long,
    val lookupKey: String,
    val displayName: String,
    val primaryPhone: String?,
    val phoneNumbers: List<String>,
    val photoUri: String?,
    val isStarred: Boolean,
    val phoneLabels: Map<String, String> = emptyMap(),
    // Set only on the draft's private copy, never on the live contact directory.
    val editSnapshot: DeviceContactDetails? = null,
)

data class DialSuggestion(
    val contact: DeviceContact,
    val number: String,
)

data class ContactDataRow(
    val rowId: Long,
    val value: String,
    val type: Int = 0,
    val label: String? = null,
)

data class DeviceContactDetails(
    val contactId: Long,
    val displayName: String,
    val phoneNumbers: List<String>,
    val email: String?,
    val note: String?,
    val isStarred: Boolean,
    val rawContactId: Long? = null,
    val structuredNameRowId: Long? = null,
    val phoneEntries: List<ContactDataRow> = emptyList(),
    val emailRowId: Long? = null,
    val noteRowId: Long? = null,
    val rawContactVersion: Long? = null,
)
