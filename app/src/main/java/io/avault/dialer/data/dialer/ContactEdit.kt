package io.avault.dialer.data.dialer

internal class StaleContactEdit(cause: Throwable? = null) : Exception(cause)

internal data class ContactRevision(val contactId: Long, val rawId: Long, val version: Long)

/** A linked profile can contain independent local and cloud contacts. Never guess a destination. */
internal fun editableRevision(candidates: List<ContactRevision>): ContactRevision? =
    candidates.singleOrNull()?.takeIf { it.contactId > 0 && it.rawId > 0 && it.version >= 0 }

internal fun DeviceContactDetails.requireCurrentRevision(
    contactId: Long,
    current: ContactRevision?,
): ContactRevision {
    if (current == null || this.contactId != contactId || current.contactId != contactId ||
        current.rawId != rawContactId || current.version != rawContactVersion
    ) throw StaleContactEdit()
    return current
}

/** A null edit means leave all provider rows untouched. Missing row IDs can only be inserted. */
internal data class ContactFieldEdit(val rowId: Long?, val value: String?)

internal fun contactFieldEdit(rowId: Long?, before: String?, after: String?): ContactFieldEdit? {
    val original = before?.trim()?.takeIf { rowId != null && it.isNotEmpty() }
    val requested = after?.trim()?.takeIf { it.isNotEmpty() }
    if (original == requested) return null
    return ContactFieldEdit(rowId, requested)
}
