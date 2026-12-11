/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later,
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package io.avault.dialer.ui.viewmodels

import android.app.Application
import android.provider.ContactsContract
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.system.permissions.PermissionChecks
import io.avault.dialer.ui.common.ContactSelectionDialog
import io.avault.dialer.utils.AppLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Whether the contact-filter rule applies to incoming or outgoing calls.
 * Used when opening the contact picker so the app knows which list to update.
 */
enum class ContactPickerType {
    INCOMING,
    OUTGOING,
}

/**
 * All the data needed to display the [ContactSelectionDialog].
 *
 * [ContactPickerViewModel.contactPickerState] is null when the dialog is closed and non-null
 * when it should be shown.
 */
data class ContactPickerState(
    val type: ContactPickerType,
    val contacts: List<ContactEntry>,
    val selectedContactsLookupId: Set<String>,
)

/**
 * A single device contact entry shown in [ContactSelectionDialog].
 */
data class ContactEntry(
    val lookupKey: String,
    val name: String,
    val displayNumbers: String,
    val photoUri: String? = null,
)

private data class ContactAccumulator(
    val lookupKey: String,
    val name: String,
    val numbers: LinkedHashSet<String>,
    val photoUri: String?,
)

/**
 * State coordinator for the contact-picker dialog.
 *
 * [contactPickerState] is null when the dialog is closed and non-null when it should be
 * shown. UI observes this via `collectAsStateWithLifecycle()`.
 */
class ContactPickerViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val preferences = AppPreferences.getInstance(appContext)

    private val _contactPickerState = MutableStateFlow<ContactPickerState?>(null)

    /**
     * Current state of [ContactSelectionDialog]; null when dismissed.
     */
    val contactPickerState: StateFlow<ContactPickerState?> = _contactPickerState.asStateFlow()

    /**
     * Opens the contact-picker dialog for either incoming or outgoing calls.
     */
    fun openContactPicker(type: ContactPickerType) {
        if (!PermissionChecks.hasContactsPermission(appContext)) return
        viewModelScope.launch {
            val contacts = loadContactsFromDevice()

            val rawSelectedKeys = when (type) {
                ContactPickerType.INCOMING -> preferences.getIgnoredContactsIncoming()
                ContactPickerType.OUTGOING -> preferences.getIgnoredContactsOutgoing()
            }

            val validContactsLookupKeys = contacts.map { it.lookupKey }.toSet()
            val cleanSelectedLookupKeys = rawSelectedKeys.intersect(validContactsLookupKeys)

            if (rawSelectedKeys.size != cleanSelectedLookupKeys.size) {
                AppLogger.d("Ignored ${rawSelectedKeys.size - cleanSelectedLookupKeys.size} stale contacts lookup keys.")
            }

            _contactPickerState.value = ContactPickerState(type, contacts, cleanSelectedLookupKeys)
        }
    }

    /**
     * Saves the contacts the user selected in the [ContactSelectionDialog] and closes the dialog.
     */
    fun confirmContactPicker(contactsLookupId: Set<String>) {
        val currentType = _contactPickerState.value?.type ?: return
        when (currentType) {
            ContactPickerType.INCOMING -> preferences.setIgnoredContactsIncoming(contactsLookupId)
            ContactPickerType.OUTGOING -> preferences.setIgnoredContactsOutgoing(contactsLookupId)
        }
        _contactPickerState.value = null
    }

    /** Closes the [ContactSelectionDialog] without saving any changes. */
    fun dismissContactPicker() {
        _contactPickerState.value = null
    }

    private suspend fun loadContactsFromDevice(): List<ContactEntry> {
        if (!PermissionChecks.hasContactsPermission(appContext)) return emptyList()
        return withContext(Dispatchers.IO) {
            val resolver = appContext.contentResolver
            val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI,
                ContactsContract.CommonDataKinds.Phone.LOOKUP_KEY,
            )

            val contactsMap = LinkedHashMap<String, ContactAccumulator>()

            resolver.query(uri, projection, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val numberIndex = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val photoIndex = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI)
                val lookupKeyIndex = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.LOOKUP_KEY)

                while (cursor.moveToNext()) {
                    val lookupKey = cursor.getString(lookupKeyIndex) ?: continue
                    val name = cursor.getString(nameIndex) ?: ""
                    val number = cursor.getString(numberIndex)?.trim() ?: ""
                    val photoUri = cursor.getString(photoIndex)

                    if (number.isNotBlank()) {
                        val existing = contactsMap[lookupKey]
                        if (existing != null) {
                            existing.numbers.add(number)
                        } else {
                            contactsMap[lookupKey] = ContactAccumulator(
                                lookupKey = lookupKey,
                                name = name,
                                numbers = linkedSetOf(number),
                                photoUri = photoUri,
                            )
                        }
                    }
                }
            }
            contactsMap.values
                .map { acc ->
                    ContactEntry(
                        lookupKey = acc.lookupKey,
                        name = acc.name,
                        displayNumbers = acc.numbers.joinToString(", "),
                        photoUri = acc.photoUri,
                    )
                }
                .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
        }
    }
}
