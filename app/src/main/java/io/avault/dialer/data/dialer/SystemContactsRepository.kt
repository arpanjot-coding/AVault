/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.data.dialer

import android.Manifest
import android.content.ContentProviderOperation
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.OperationApplicationException
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.os.Build
import android.os.SystemClock
import android.provider.ContactsContract
import android.provider.ContactsContract.Data
import android.provider.ContactsContract.RawContacts
import android.provider.ContactsContract.CommonDataKinds.Phone
import android.util.Log
import androidx.core.content.ContextCompat
import io.avault.dialer.BuildConfig
import io.avault.dialer.utils.AppLogger
import io.avault.dialer.utils.PhoneNumberManager

class SystemContactsRepository(context: Context) {

    private val appContext = context.applicationContext

    fun hasContactsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.READ_CONTACTS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasWriteContactsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.WRITE_CONTACTS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun observeChanges(onChanged: () -> Unit): (() -> Unit)? {
        val resolver = appContext.contentResolver
        val observer = object : ContentObserver(null) {
            override fun onChange(selfChange: Boolean) = onChanged()
        }
        try {
            resolver.registerContentObserver(ContactsContract.AUTHORITY_URI, true, observer)
        } catch (error: SecurityException) {
            AppLogger.w("Unable to observe Contacts changes", error)
            return null
        }
        return { resolver.unregisterContentObserver(observer) }
    }

    fun loadContacts(): List<DeviceContact>? {
        if (!hasContactsPermission()) return null
        val startedAt = if (BuildConfig.DEBUG) SystemClock.elapsedRealtime() else 0L

        val grouped = LinkedHashMap<Long, MutableContactBuilder>()
        val phoneProjection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            ContactsContract.CommonDataKinds.Phone.LOOKUP_KEY,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            Phone.TYPE,
            Phone.LABEL,
            Phone.IS_SUPER_PRIMARY,
            ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI,
            ContactsContract.CommonDataKinds.Phone.STARRED,
        )

        runCatching {
            appContext.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                phoneProjection,
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY} COLLATE NOCASE ASC",
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
                val lookupIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.LOOKUP_KEY)
                val nameIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY)
                val numIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val typeIdx = cursor.getColumnIndexOrThrow(Phone.TYPE)
                val labelIdx = cursor.getColumnIndexOrThrow(Phone.LABEL)
                val primaryIdx = cursor.getColumnIndexOrThrow(Phone.IS_SUPER_PRIMARY)
                val resources = ContextCompat.getContextForLanguage(appContext).resources
                val photoIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI)
                val starredIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.STARRED)

                while (cursor.moveToNext()) {
                    val contactId = cursor.getLong(idIdx)
                    val lookupKey = cursor.getString(lookupIdx).orEmpty()
                    val displayName = cursor.getString(nameIdx).orEmpty().trim()
                    val number = cursor.getString(numIdx).orEmpty().trim()
                    val photoUri = cursor.getString(photoIdx)
                    val isStarred = cursor.getInt(starredIdx) == 1

                    if (displayName.isEmpty() && number.isEmpty()) continue

                    val existing = grouped[contactId]
                    if (existing == null) {
                        grouped[contactId] = MutableContactBuilder(
                            id = contactId,
                            lookupKey = lookupKey,
                            displayName = displayName.ifEmpty { number },
                            primaryPhone = number.ifEmpty { null },
                            numbers = LinkedHashSet<String>().apply { if (number.isNotEmpty()) add(number) },
                            photoUri = photoUri,
                            isStarred = isStarred,
                        )
                    } else {
                        if (number.isNotEmpty()) {
                            existing.numbers.add(number)
                            if (existing.primaryPhone.isNullOrEmpty()) {
                                existing.primaryPhone = number
                            }
                        }
                        if (existing.photoUri == null && photoUri != null) {
                            existing.photoUri = photoUri
                        }
                        existing.isStarred = existing.isStarred || isStarred
                    }
                    if (number.isNotEmpty()) {
                        val builder = grouped.getValue(contactId)
                        if (cursor.getInt(primaryIdx) == 1) builder.primaryPhone = number
                        val type = cursor.getInt(typeIdx)
                        val custom = cursor.getString(labelIdx)?.trim()
                        if (type != Phone.TYPE_CUSTOM || !custom.isNullOrBlank()) {
                            builder.labels[number] = Phone.getTypeLabel(resources, type, custom).toString()
                        }
                    }
                }
            } ?: return null
        }.getOrElse {
            AppLogger.w("Failed loading phone contacts", it)
            return null
        }

        // Also include contacts that only have a name/email (0 phone numbers) so newly created or edited entries stay visible.
        val noPhoneProjection = arrayOf(
            ContactsContract.Contacts._ID,
            ContactsContract.Contacts.LOOKUP_KEY,
            ContactsContract.Contacts.DISPLAY_NAME_PRIMARY,
            ContactsContract.Contacts.PHOTO_THUMBNAIL_URI,
            ContactsContract.Contacts.STARRED,
            ContactsContract.Contacts.HAS_PHONE_NUMBER,
        )
        runCatching {
            appContext.contentResolver.query(
                ContactsContract.Contacts.CONTENT_URI,
                noPhoneProjection,
                "${ContactsContract.Contacts.HAS_PHONE_NUMBER} = 0",
                null,
                "${ContactsContract.Contacts.DISPLAY_NAME_PRIMARY} COLLATE NOCASE ASC",
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(ContactsContract.Contacts._ID)
                val lookupIdx = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.LOOKUP_KEY)
                val nameIdx = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY)
                val photoIdx = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.PHOTO_THUMBNAIL_URI)
                val starredIdx = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.STARRED)

                while (cursor.moveToNext()) {
                    val contactId = cursor.getLong(idIdx)
                    if (grouped.containsKey(contactId)) continue
                    val displayName = cursor.getString(nameIdx).orEmpty().trim()
                    if (displayName.isEmpty()) continue
                    grouped[contactId] = MutableContactBuilder(
                        id = contactId,
                        lookupKey = lookupKeyFrom(cursor, lookupIdx),
                        displayName = displayName,
                        primaryPhone = null,
                        numbers = LinkedHashSet(),
                        photoUri = cursor.getString(photoIdx),
                        isStarred = cursor.getInt(starredIdx) == 1,
                    )
                }
            } ?: return null
        }.getOrElse {
            AppLogger.w("Failed loading contacts without phone numbers", it)
            return null
        }

        val contacts = grouped.values
            .map { it.build() }
            .sortedBy { it.displayName.lowercase() }
        if (BuildConfig.DEBUG) {
            Log.d("AVault:Contacts", "Contact snapshot read in ${SystemClock.elapsedRealtime() - startedAt} ms")
        }
        return contacts
    }

    private fun lookupKeyFrom(cursor: android.database.Cursor, index: Int): String =
        cursor.getString(index).orEmpty()

    fun loadContactDetails(contact: DeviceContact): DeviceContactDetails? {
        if (!hasContactsPermission()) return null

        val phones = LinkedHashSet<String>()
        val phoneEntries = ArrayList<ContactDataRow>()
        var structuredName: String? = null
        var structuredNameRowId: Long? = null
        var firstEmail: String? = null
        var emailRowId: Long? = null
        var firstNote: String? = null
        var noteRowId: Long? = null

        val projection = arrayOf(
            ContactsContract.Data._ID,
            ContactsContract.Data.RAW_CONTACT_ID,
            ContactsContract.Data.MIMETYPE,
            ContactsContract.Data.DATA1,
            ContactsContract.Data.DATA2,
            ContactsContract.Data.DATA3,
        )
        val revision = try {
            val target = loadEditableRevision(contact.id)
            val cursor = appContext.contentResolver.query(
                ContactsContract.Data.CONTENT_URI,
                projection,
                "${ContactsContract.Data.CONTACT_ID} = ? AND ${ContactsContract.Data.MIMETYPE} IN (?, ?, ?, ?)",
                arrayOf(
                    contact.id.toString(),
                    ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE,
                    ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE,
                    ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE,
                    ContactsContract.CommonDataKinds.Note.CONTENT_ITEM_TYPE,
                ),
                "${ContactsContract.Data._ID} ASC",
            ) ?: return null
            cursor.use {
                val rowIdIdx = cursor.getColumnIndexOrThrow(ContactsContract.Data._ID)
                val rawIdIdx = cursor.getColumnIndexOrThrow(ContactsContract.Data.RAW_CONTACT_ID)
                val mimeIdx = cursor.getColumnIndexOrThrow(ContactsContract.Data.MIMETYPE)
                val data1Idx = cursor.getColumnIndexOrThrow(ContactsContract.Data.DATA1)
                val data2Idx = cursor.getColumnIndexOrThrow(ContactsContract.Data.DATA2)
                val data3Idx = cursor.getColumnIndexOrThrow(ContactsContract.Data.DATA3)

                while (cursor.moveToNext()) {
                    val rowId = cursor.getLong(rowIdIdx)
                    val rowRawContactId = cursor.getLong(rawIdIdx)
                    val isEditableRaw = rowRawContactId == target?.rawId
                    val mime = cursor.getString(mimeIdx)
                    val value = cursor.getString(data1Idx)?.trim().orEmpty()
                    val type = cursor.getInt(data2Idx)
                    val label = cursor.getString(data3Idx)
                    if (value.isEmpty()) continue

                    when (mime) {
                        ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE -> {
                            if (structuredName == null || (isEditableRaw && structuredNameRowId == null)) {
                                structuredName = value
                                if (isEditableRaw) structuredNameRowId = rowId
                            }
                        }
                        ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE -> {
                            phones.add(value)
                            if (isEditableRaw) {
                                phoneEntries.add(ContactDataRow(rowId = rowId, value = value, type = type, label = label))
                            }
                        }
                        ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE -> {
                            if (firstEmail == null || (isEditableRaw && emailRowId == null)) {
                                firstEmail = value
                                if (isEditableRaw) emailRowId = rowId
                            }
                        }
                        ContactsContract.CommonDataKinds.Note.CONTENT_ITEM_TYPE -> {
                            if (firstNote == null || (isEditableRaw && noteRowId == null)) {
                                firstNote = value
                                if (isEditableRaw) noteRowId = rowId
                            }
                        }
                    }
                }
            }
            target
        } catch (error: Exception) {
            AppLogger.w("Failed loading contact details", error)
            return null
        }

        val mergedPhones = (phones + contact.phoneNumbers).toList()
        return DeviceContactDetails(
            contactId = contact.id,
            displayName = structuredName ?: contact.displayName,
            phoneNumbers = mergedPhones,
            email = firstEmail,
            note = firstNote,
            isStarred = contact.isStarred,
            rawContactId = revision?.rawId,
            rawContactVersion = revision?.version,
            structuredNameRowId = structuredNameRowId,
            phoneEntries = phoneEntries,
            emailRowId = emailRowId,
            noteRowId = noteRowId,
        )
    }

    fun createContact(
        displayName: String,
        phoneNumbers: List<String>,
        email: String? = null,
        note: String? = null,
        isStarred: Boolean = false,
    ): Result<Long> = runCatching {
        check(hasWriteContactsPermission()) { "Write contacts permission is required" }

        val cleanName = displayName.trim()
        val cleanPhones = sanitizePhoneInputs(phoneNumbers, numberKeyResolver())
        val cleanEmail = email?.trim()?.takeIf { it.isNotEmpty() }
        val cleanNote = note?.trim()?.takeIf { it.isNotEmpty() }

        require(cleanName.isNotEmpty() || cleanPhones.isNotEmpty()) {
            "Enter a contact name or phone number"
        }

        val effectiveName = cleanName.ifEmpty { cleanPhones.first() }
        val (accountName, accountType) = resolveTargetAccountForNewContact()
        // A failed local write must never silently select a Google, work or other sync account.
        val rawContactId = insertRawContactWithAccount(
            accountName = accountName,
            accountType = accountType,
            effectiveName = effectiveName,
            phoneNumbers = cleanPhones,
            email = cleanEmail,
            note = cleanNote,
            isStarred = isStarred,
        )
        check(rawContactId > 0L)

        if (isStarred) {
            updateContactIdStarredByRawId(rawContactId, starred = true)
        }
        rawContactId
    }

    private fun resolveTargetAccountForNewContact(): Pair<String?, String?> {
        if (Build.VERSION.SDK_INT >= 36) {
            val defaultState = runCatching {
                ContactsContract.RawContacts.DefaultAccount.getDefaultAccountForNewContacts(appContext.contentResolver)
            }.onFailure {
                AppLogger.w("Failed querying default contact account", it)
            }.getOrNull()
            if (defaultState != null) {
                val state = defaultState.state
                if (state == ContactsContract.RawContacts.DefaultAccount.DefaultAccountAndState.DEFAULT_ACCOUNT_STATE_CLOUD ||
                    state == ContactsContract.RawContacts.DefaultAccount.DefaultAccountAndState.DEFAULT_ACCOUNT_STATE_SIM
                ) {
                    val acct = defaultState.account
                    if (acct != null && acct.name.isNotBlank() && acct.type.isNotBlank()) {
                        return acct.name to acct.type
                    }
                } else if (state == ContactsContract.RawContacts.DefaultAccount.DefaultAccountAndState.DEFAULT_ACCOUNT_STATE_LOCAL) {
                    return null to null
                }
            }
        }
        return null to null
    }

    private fun numberKeyResolver(): (String) -> String? {
        val manager = PhoneNumberManager.getInstance(appContext)
        val region = manager.getDeviceCountryIso()
        return { number -> manager.canonicalNumber(number, region) }
    }

    internal fun indexContacts(contacts: List<DeviceContact>) =
        ContactNumberIndex(contacts, numberKeyResolver())

    private fun insertRawContactWithAccount(
        accountName: String?,
        accountType: String?,
        effectiveName: String,
        phoneNumbers: List<String>,
        email: String?,
        note: String?,
        isStarred: Boolean,
    ): Long {
        val ops = ArrayList<ContentProviderOperation>()
        val rawOp = ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI)
            .withValue(ContactsContract.RawContacts.STARRED, if (isStarred) 1 else 0)
        if (accountName != null && accountType != null) {
            rawOp.withValue(ContactsContract.RawContacts.ACCOUNT_NAME, accountName)
                .withValue(ContactsContract.RawContacts.ACCOUNT_TYPE, accountType)
        } else {
            rawOp.withValue(ContactsContract.RawContacts.ACCOUNT_TYPE, null)
                .withValue(ContactsContract.RawContacts.ACCOUNT_NAME, null)
        }
        ops.add(rawOp.build())

        ops.add(
            ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                .withValue(
                    ContactsContract.Data.MIMETYPE,
                    ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE,
                )
                .withValue(
                    ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME,
                    effectiveName,
                )
                .build()
        )

        phoneNumbers.forEach { phone ->
            ops.add(
                ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                    .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                    .withValue(
                        ContactsContract.Data.MIMETYPE,
                        ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE,
                    )
                    .withValue(ContactsContract.CommonDataKinds.Phone.NUMBER, phone)
                    .withValue(
                        ContactsContract.CommonDataKinds.Phone.TYPE,
                        ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE,
                    )
                    .build()
            )
        }

        if (email != null) {
            ops.add(
                ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                    .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                    .withValue(
                        ContactsContract.Data.MIMETYPE,
                        ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE,
                    )
                    .withValue(ContactsContract.CommonDataKinds.Email.ADDRESS, email)
                    .withValue(
                        ContactsContract.CommonDataKinds.Email.TYPE,
                        ContactsContract.CommonDataKinds.Email.TYPE_MOBILE,
                    )
                    .build()
            )
        }

        if (note != null) {
            ops.add(
                ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                    .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                    .withValue(
                        ContactsContract.Data.MIMETYPE,
                        ContactsContract.CommonDataKinds.Note.CONTENT_ITEM_TYPE,
                    )
                    .withValue(ContactsContract.CommonDataKinds.Note.NOTE, note)
                    .build()
            )
        }

        val results = appContext.contentResolver.applyBatch(ContactsContract.AUTHORITY, ops)
        val rawContactUri = results.firstOrNull()?.uri
        return rawContactUri?.let { ContentUris.parseId(it) } ?: -1L
    }

    fun updateContact(
        contact: DeviceContact,
        displayName: String,
        phoneNumbers: List<String>,
        email: String? = null,
        note: String? = null,
        isStarred: Boolean = contact.isStarred,
        existingDetails: DeviceContactDetails? = contact.editSnapshot,
    ): Result<Unit> = runCatching {
        check(hasWriteContactsPermission())
        val original = existingDetails ?: throw StaleContactEdit()
        val revision = original.requireCurrentRevision(contact.id, loadEditableRevision(contact.id))
        val phones = phoneNumbers.map { it.trim() }.filter { it.isNotEmpty() }
        val name = displayName.trim().ifEmpty { phones.firstOrNull().orEmpty() }
        require(name.isNotEmpty())
        val ops = arrayListOf<ContentProviderOperation>()
        // In the same transaction as the writes, assert that the profile still has one
        // editable account and it is exactly the record and version shown in this draft.
        val profileArgs = arrayOf(revision.contactId.toString())
        ops += ContentProviderOperation.newAssertQuery(RawContacts.CONTENT_URI)
            .withSelection(editableSelection, profileArgs)
            .withExpectedCount(1)
            .build()
        ops += ContentProviderOperation.newAssertQuery(RawContacts.CONTENT_URI)
            .withSelection(
                "$editableSelection AND ${RawContacts._ID} = ? AND ${RawContacts.VERSION} = ?",
                profileArgs + arrayOf(revision.rawId.toString(), revision.version.toString()),
            )
            .withExpectedCount(1)
            .build()

        fun change(mime: String, edit: ContactFieldEdit?) {
            if (edit == null) return
            val rowId = edit.rowId
            val operation = if (rowId == null) {
                ContentProviderOperation.newInsert(Data.CONTENT_URI)
                    .withValue(Data.RAW_CONTACT_ID, revision.rawId)
                    .withValue(Data.MIMETYPE, mime)
                    .apply {
                        when (mime) {
                            Phone.CONTENT_ITEM_TYPE -> withValue(Phone.TYPE, Phone.TYPE_MOBILE)
                            ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE ->
                                withValue(Data.DATA2, ContactsContract.CommonDataKinds.Email.TYPE_MOBILE)
                            else -> Unit
                        }
                    }
            } else {
                val builder = if (edit.value == null) ContentProviderOperation.newDelete(Data.CONTENT_URI)
                    else ContentProviderOperation.newUpdate(Data.CONTENT_URI)
                builder.withSelection(
                    "${Data._ID} = ? AND ${Data.RAW_CONTACT_ID} = ? AND ${Data.MIMETYPE} = ?",
                    arrayOf(rowId.toString(), revision.rawId.toString(), mime),
                ).withExpectedCount(1)
            }
            if (edit.value != null) {
                operation.withValue(Data.DATA1, edit.value)
                if (mime == ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE && rowId != null) {
                    // Let the provider reparse the edited name. Untouched names retain every part.
                    operation.withValue(ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME, null)
                        .withValue(ContactsContract.CommonDataKinds.StructuredName.MIDDLE_NAME, null)
                        .withValue(ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME, null)
                        .withValue(ContactsContract.CommonDataKinds.StructuredName.PREFIX, null)
                        .withValue(ContactsContract.CommonDataKinds.StructuredName.SUFFIX, null)
                }
            }
            ops += operation.build()
        }

        if (name != original.displayName) {
            change(ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE,
                contactFieldEdit(original.structuredNameRowId, original.displayName, name))
        }
        if (phones != original.phoneEntries.map { it.value }) {
            val remaining = original.phoneEntries.toMutableList()
            val canonical = numberKeyResolver()
            for (number in phones) {
                val exact = remaining.firstOrNull { it.value == number }
                val key = contactNumberKey(number, canonical)
                val old = exact ?: remaining.firstOrNull {
                    key.isNotEmpty() && contactNumberKey(it.value, canonical) == key
                }
                if (old != null) remaining.remove(old)
                change(Phone.CONTENT_ITEM_TYPE, contactFieldEdit(old?.rowId, old?.value, number))
            }
            for (removed in remaining) change(Phone.CONTENT_ITEM_TYPE, ContactFieldEdit(removed.rowId, null))
        }
        change(ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE,
            contactFieldEdit(original.emailRowId, original.email, email))
        change(ContactsContract.CommonDataKinds.Note.CONTENT_ITEM_TYPE,
            contactFieldEdit(original.noteRowId, original.note, note))
        if (original.isStarred != isStarred) {
            ops += ContentProviderOperation.newUpdate(RawContacts.CONTENT_URI)
                .withSelection("${RawContacts._ID} = ?", arrayOf(revision.rawId.toString()))
                .withValue(RawContacts.STARRED, if (isStarred) 1 else 0)
                .withExpectedCount(1)
                .build()
        }
        try {
            appContext.contentResolver.applyBatch(ContactsContract.AUTHORITY, ops)
        } catch (error: OperationApplicationException) {
            throw StaleContactEdit(error)
        }
    }

    fun setFavorite(contact: DeviceContact, isStarred: Boolean): Result<Unit> = runCatching {
        check(hasWriteContactsPermission()) { "Write contacts permission is required" }
        applyContactStarred(contact.id, contact.lookupKey, isStarred)
    }

    fun deleteContact(contact: DeviceContact): Result<Boolean> = runCatching {
        check(hasWriteContactsPermission()) { "Write contacts permission is required" }
        val lookupUri = if (contact.lookupKey.isNotEmpty()) {
            ContactsContract.Contacts.getLookupUri(contact.id, contact.lookupKey)
        } else {
            ContentUris.withAppendedId(ContactsContract.Contacts.CONTENT_URI, contact.id)
        }
        val deletedByLookup = lookupUri?.let {
            appContext.contentResolver.delete(it, null, null)
        } ?: 0
        if (deletedByLookup > 0) {
            true
        } else {
            val rawDeleted = appContext.contentResolver.delete(
                ContactsContract.RawContacts.CONTENT_URI,
                "${ContactsContract.RawContacts.CONTACT_ID} = ?",
                arrayOf(contact.id.toString()),
            )
            rawDeleted > 0
        }
    }

    private val editableSelection = "${RawContacts.CONTACT_ID} = ? AND ${RawContacts.DELETED} = 0 " +
        "AND ${RawContacts.RAW_CONTACT_IS_READ_ONLY} = 0"

    private fun loadEditableRevision(contactId: Long): ContactRevision? {
        val cursor = appContext.contentResolver.query(
            RawContacts.CONTENT_URI,
            arrayOf(RawContacts._ID, RawContacts.VERSION),
            editableSelection,
            arrayOf(contactId.toString()),
            null,
        ) ?: return null
        return cursor.use {
            if (it.count != 1 || !it.moveToFirst() || it.isNull(0) || it.isNull(1)) return@use null
            editableRevision(listOf(ContactRevision(contactId, it.getLong(0), it.getLong(1))))
        }
    }

    private fun applyContactStarred(contactId: Long, lookupKey: String, isStarred: Boolean) {
        val starFlag = if (isStarred) 1 else 0
        val values = ContentValues().apply {
            put(ContactsContract.Contacts.STARRED, starFlag)
        }
        val uri = if (lookupKey.isNotEmpty()) {
            ContactsContract.Contacts.getLookupUri(contactId, lookupKey)
                ?: ContactsContract.Contacts.CONTENT_URI
        } else {
            ContactsContract.Contacts.CONTENT_URI
        }
        val updated = if (uri == ContactsContract.Contacts.CONTENT_URI) {
            appContext.contentResolver.update(
                ContactsContract.Contacts.CONTENT_URI,
                values,
                "${ContactsContract.Contacts._ID} = ?",
                arrayOf(contactId.toString()),
            )
        } else {
            appContext.contentResolver.update(uri, values, null, null)
        }
        if (updated == 0) {
            appContext.contentResolver.update(
                ContactsContract.RawContacts.CONTENT_URI,
                ContentValues().apply { put(ContactsContract.RawContacts.STARRED, starFlag) },
                "${ContactsContract.RawContacts.CONTACT_ID} = ?",
                arrayOf(contactId.toString()),
            )
        }
    }

    private fun updateContactIdStarredByRawId(rawContactId: Long, starred: Boolean) {
        runCatching {
            appContext.contentResolver.query(
                ContactsContract.RawContacts.CONTENT_URI,
                arrayOf(ContactsContract.RawContacts.CONTACT_ID),
                "${ContactsContract.RawContacts._ID} = ?",
                arrayOf(rawContactId.toString()),
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val contactId = cursor.getLong(0)
                    if (contactId > 0L) {
                        applyContactStarred(contactId, "", starred)
                    }
                }
            }
        }.onFailure {
            AppLogger.w("Failed updating starred state for new contact", it)
        }
    }

    private class MutableContactBuilder(
        val id: Long,
        val lookupKey: String,
        val displayName: String,
        var primaryPhone: String?,
        val numbers: LinkedHashSet<String>,
        var photoUri: String?,
        var isStarred: Boolean,
    ) {
        val labels = mutableMapOf<String, String>()

        fun build(): DeviceContact {
            return DeviceContact(
                id = id,
                lookupKey = lookupKey,
                displayName = displayName,
                primaryPhone = primaryPhone ?: numbers.firstOrNull(),
                phoneNumbers = numbers.toList(),
                phoneLabels = labels,
                photoUri = photoUri,
                isStarred = isStarred,
            )
        }
    }

    companion object {
        internal fun sanitizePhoneInputs(
            phoneNumbers: List<String>,
            canonical: (String) -> String?,
        ): List<String> {
            val seen = HashSet<String>()
            return phoneNumbers.mapNotNull { raw ->
                val value = raw.trim().takeIf { it.isNotEmpty() } ?: return@mapNotNull null
                val key = contactNumberKey(value, canonical).ifEmpty { value }
                value.takeIf { seen.add(key) }
            }
        }

        internal fun filterCallHistoryForContact(
            contact: DeviceContact,
            recents: List<JoinedRecentCall>,
            canonical: (String) -> String?,
        ): List<JoinedRecentCall> {
            val numbers = contact.phoneNumbers.map { contactNumberKey(it, canonical) }
                .filter { it.isNotEmpty() }.toSet()
            val targetName = contact.displayName.trim()
            return recents.filter { item ->
                if (item.call.isVoip || item.linkedRecording?.appType?.equals("Cellular", ignoreCase = true) == false) {
                    return@filter false
                }
                val number = contactNumberKey(item.call.number, canonical)
                if (number.isNotEmpty()) return@filter number in numbers
                targetName.isNotEmpty() && (
                    item.call.cachedName?.trim().equals(targetName, ignoreCase = true) ||
                        item.linkedRecording?.contactName?.trim().equals(targetName, ignoreCase = true)
                    )
            }
        }
    }
}
