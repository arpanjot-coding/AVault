package io.avault.dialer

import android.app.Instrumentation
import android.content.ContentUris
import android.content.ContentValues
import android.os.Build
import android.os.Bundle
import android.provider.ContactsContract.CommonDataKinds.Email
import android.provider.ContactsContract.CommonDataKinds.Note
import android.provider.ContactsContract.CommonDataKinds.Phone
import android.provider.ContactsContract.CommonDataKinds.StructuredName
import android.provider.ContactsContract.Data
import android.provider.ContactsContract.RawContacts
import io.avault.dialer.data.dialer.DeviceContact
import io.avault.dialer.data.dialer.DeviceContactDetails
import io.avault.dialer.data.dialer.SystemContactsRepository
import java.util.UUID

class ContactEditInstrumentation : Instrumentation() {
    private var optedIn = false

    override fun onCreate(arguments: Bundle?) {
        optedIn = arguments?.getString("fixture") == "AVault-isolated-QA"
        super.onCreate(arguments)
        start()
    }

    override fun onStart() {
        val report = Bundle()
        try {
            check(optedIn && Build.HARDWARE == "ranchu") { "Requires the opted-in disposable emulator" }
            exerciseContact()
            report.putString("result", "PASS — stale edit refused, retry saved, two phone numbers, email and note preserved, fixture removed")
            finish(-1, report)
        } catch (error: Throwable) {
            report.putString("result", "FAIL ${error.stackTraceToString()}")
            finish(0, report)
        }
    }

    private fun exerciseContact() {
        val resolver = targetContext.contentResolver
        val repository = SystemContactsRepository(targetContext)
        check(repository.hasContactsPermission() && repository.hasWriteContactsPermission())
        val token = UUID.randomUUID().toString().replace("-", "")
        val name = "AVaultQA$token"
        val email = "$token@example.invalid"
        val numbers = listOf("+447700900148", "+17700900148")
        val local = ContentValues().apply {
            putNull(RawContacts.ACCOUNT_NAME)
            putNull(RawContacts.ACCOUNT_TYPE)
        }
        val inserted = checkNotNull(resolver.insert(RawContacts.CONTENT_URI, local))
        val rawId = ContentUris.parseId(inserted)
        check(rawId > 0)
        try {
            fun add(mime: String, value: String) {
                checkNotNull(resolver.insert(Data.CONTENT_URI, ContentValues().apply {
                    put(Data.RAW_CONTACT_ID, rawId)
                    put(Data.MIMETYPE, mime)
                    put(Data.DATA1, value)
                }))
            }
            add(StructuredName.CONTENT_ITEM_TYPE, name)
            numbers.forEach { add(Phone.CONTENT_ITEM_TYPE, it) }
            val id = checkNotNull(resolver.query(inserted, arrayOf(RawContacts.CONTACT_ID), null, null, null)).use {
                check(it.moveToFirst() && !it.isNull(0))
                it.getLong(0)
            }
            val contact = DeviceContact(id, "", name, numbers.first(), numbers, null, false)
            fun load() = checkNotNull(repository.loadContactDetails(contact)).also {
                check(it.rawContactId == rawId && it.rawContactVersion != null)
                check(it.phoneEntries.map { row -> row.value }.toSet() == numbers.toSet())
            }
            fun save(snapshot: DeviceContactDetails) = repository.updateContact(
                contact.copy(editSnapshot = snapshot), "${name}Edited", numbers, snapshot.email, snapshot.note,
            )
            val initial = load()
            check(initial.email == null && initial.note == null)
            // Simulate another app modifying a row while the original draft remains open.
            add(Email.CONTENT_ITEM_TYPE, email)
            add(Note.CONTENT_ITEM_TYPE, token)
            check(save(initial).isFailure) { "Stale draft was accepted" }
            val reloaded = load()
            check(reloaded.rawContactVersion != initial.rawContactVersion)
            check(reloaded.displayName == name && reloaded.email == email && reloaded.note == token)
            save(reloaded).getOrThrow()
            val saved = load()
            check(saved.displayName == "${name}Edited" && saved.email == email && saved.note == token)
            check(saved.emailRowId == reloaded.emailRowId && saved.noteRowId == reloaded.noteRowId)
        } finally {
            check(resolver.delete(inserted, null, null) == 1) { "Failed to remove the isolated raw contact" }
        }
    }
}
