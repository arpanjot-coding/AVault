/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import io.avault.dialer.R
import io.avault.dialer.data.call.CallLogEntry
import io.avault.dialer.data.dialer.DeviceContact
import io.avault.dialer.data.dialer.DeviceContactDetails
import io.avault.dialer.ui.viewmodels.DialerHomeUiState

@Composable
fun ContactsScreen(
    state: DialerHomeUiState,
    onSearchChange: (String) -> Unit,
    contactsNeedSettings: Boolean,
    onRequestContactsPermission: () -> Unit,
    onRetryContacts: () -> Unit,
    onPlaceCall: (String) -> Unit,
    onOpenKeypad: (String?) -> Unit,
    loadContactDetails: suspend (DeviceContact) -> DeviceContactDetails?,
    onTogglePlayRecording: (CallLogEntry) -> Unit,
    onToggleFavorite: (DeviceContact) -> Unit,
    onCreateContact: (
        displayName: String,
        phoneNumbers: List<String>,
        email: String?,
        note: String?,
        isStarred: Boolean,
        onError: (String) -> Unit,
        onDone: (Long) -> Unit,
    ) -> Unit,
    onUpdateContact: (
        contact: DeviceContact,
        displayName: String,
        phoneNumbers: List<String>,
        email: String?,
        note: String?,
        isStarred: Boolean,
        onError: (String) -> Unit,
        onDone: () -> Unit,
    ) -> Unit,
    onDeleteContact: (DeviceContact, onDone: () -> Unit) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedId by rememberSaveable { mutableStateOf<Long?>(null) }
    val editor = viewModel<ContactEditorViewModel>(key = "contacts-create")
    var expandedContactId by rememberSaveable { mutableStateOf<Long?>(null) }
    val listState = rememberLazyListState()
    var searchQuery by rememberDialerSearchInput(state.contactsSearchQuery, onSearchChange)
    val resultsReady = searchQuery == state.contactsSearchQuery
    val showFavorites = resultsReady && state.favorites.isNotEmpty() && searchQuery.isBlank()
    val expandedContact = expandedContactId?.let { id -> state.contacts.firstOrNull { it.id == id } }
    val unfilteredContacts = state.unfilteredContacts
    val selectedContact = selectedId?.let { id -> (unfilteredContacts ?: state.contacts).firstOrNull { it.id == id } }

    LaunchedEffect(state.hasContactsPermission, state.contactsLoading, expandedContactId, expandedContact?.id, resultsReady) {
        if (!state.hasContactsPermission) {
            expandedContactId = null
            editor.draft = null
        } else if (resultsReady && expandedContactId != null && !state.contactsLoading && expandedContact == null) {
            expandedContactId = null
        }
    }

    LaunchedEffect(selectedId, unfilteredContacts) {
        if (selectedId != null && unfilteredContacts?.none { it.id == selectedId } == true) {
            selectedId = null
        }
    }

    BackHandler(enabled = expandedContact != null && selectedContact == null && editor.draft == null) {
        expandedContactId = null
    }

    fun updateSearch(query: String) {
        searchQuery = query
        expandedContactId = null
        onSearchChange(query)
    }

    fun toggleContact(contact: DeviceContact) {
        expandedContactId = if (expandedContactId == contact.id) null else contact.id
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 780.dp)
                .fillMaxSize()
                .padding(horizontal = 20.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.tab_contacts),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (state.hasContactsPermission) {
                        IconButton(
                            onClick = {
                                if (!state.hasWriteContactsPermission) {
                                    onRequestContactsPermission()
                                } else {
                                    editor.draft = ContactDraft()
                                }
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PersonAdd,
                                contentDescription = stringResource(R.string.contact_add),
                            )
                        }
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.general_settings),
                        )
                    }
                }
            }

            if (state.hasContactsPermission) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = ::updateSearch,
                    placeholder = { Text(stringResource(R.string.dialer_search_contacts)) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { updateSearch("") }) {
                                Icon(Icons.Rounded.Clear, contentDescription = stringResource(R.string.dialer_clear_search))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(999.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                )
            }

            if (!state.hasContactsPermission) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Contacts,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp),
                        )
                        Text(
                            text = stringResource(R.string.permission_contacts_description),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FilledTonalButton(onClick = onRequestContactsPermission) {
                            Text(stringResource(if (contactsNeedSettings) R.string.setup_open_settings else R.string.dialer_grant_contacts))
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    if (showFavorites) {
                        item(key = "favorites_block") {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(bottom = 14.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.dialer_favorites),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(start = 6.dp),
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(state.favorites, key = { "fav_${it.lookupKey}_${it.id}" }) { fav ->
                                        FavoriteContactCard(
                                            contact = fav,
                                            onClick = {
                                                val index = state.contacts.indexOfFirst { it.id == fav.id }
                                                if (index >= 0) {
                                                    expandedContactId = fav.id
                                                    // The list begins with the favorites section and the all-contacts heading.
                                                    listState.requestScrollToItem(index + 2)
                                                }
                                            },
                                        )
                                    }
                                }
                            }
                        }
                        item(key = "all_contacts_header") {
                            Text(
                                text = stringResource(R.string.dialer_all_contacts),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 6.dp, bottom = 8.dp),
                            )
                        }
                    }

                    if (state.contactsLoading) {
                        item(key = "contacts_loading") {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            }
                        }
                    } else if (state.contacts.isEmpty() && resultsReady) {
                        item(key = "all_contacts_empty") {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 32.dp, horizontal = 20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Text(
                                        text = when {
                                            state.contactsLoadFailed -> stringResource(R.string.dialer_contacts_load_failed)
                                            searchQuery.isNotBlank() -> stringResource(
                                                R.string.dialer_no_contact_match, searchQuery.trim(),
                                            )
                                            else -> stringResource(R.string.dialer_no_contacts)
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    if (state.contactsLoadFailed) {
                                        FilledTonalButton(onClick = onRetryContacts) {
                                            Text(stringResource(R.string.dialer_contacts_retry))
                                        }
                                    } else if (searchQuery.isNotBlank()) {
                                        FilledTonalButton(onClick = { updateSearch("") }) {
                                            Text(stringResource(R.string.dialer_clear_search))
                                        }
                                    } else FilledTonalButton(
                                        onClick = {
                                            if (!state.hasWriteContactsPermission) {
                                                onRequestContactsPermission()
                                            } else {
                                                editor.draft = ContactDraft()
                                            }
                                        },
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PersonAdd,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(stringResource(R.string.contact_add))
                                    }
                                }
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = state.contacts,
                            key = { _, c -> "contact_${c.lookupKey}_${c.id}" },
                        ) { idx, contact ->
                            val expanded = resultsReady && expandedContact?.id == contact.id
                            val topRadius = if (idx == 0) 24.dp else 0.dp
                            val bottomRadius = if (idx == state.contacts.lastIndex) 24.dp else 0.dp
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = topRadius,
                                    topEnd = topRadius,
                                    bottomStart = bottomRadius,
                                    bottomEnd = bottomRadius,
                                ),
                                color = if (expanded) MaterialTheme.colorScheme.surfaceContainerHigh
                                else MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth().animateContentSize(),
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    ContactRow(
                                        contact = contact,
                                        enabled = resultsReady,
                                        expanded = expanded,
                                        onToggle = { toggleContact(contact) },
                                    )
                                    if (expanded) {
                                        ContactRowActions(
                                            contact = contact,
                                            onCall = onPlaceCall,
                                            onViewContact = { selectedId = contact.id },
                                        )
                                    }
                                    if (idx < state.contacts.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                            thickness = 0.5.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedContact?.takeIf { state.hasContactsPermission }?.let { contact ->
        ContactDetailModalSheet(
            contact = contact,
            liveContacts = unfilteredContacts ?: state.contacts,
            hasWriteContactsPermission = state.hasWriteContactsPermission,
            loadContactDetails = loadContactDetails,
            unfilteredRecents = state.unfilteredRecents,
            activeEntryId = state.playback.activeEntryId,
            isPlaying = state.playback.isPlaying,
            onRequestWritePermission = onRequestContactsPermission,
            onCallNumber = onPlaceCall,
            onOpenKeypad = { number -> onOpenKeypad(number) },
            onTogglePlay = onTogglePlayRecording,
            onToggleFavorite = onToggleFavorite,
            onUpdateContact = onUpdateContact,
            onDeleteContact = onDeleteContact,
            onDismiss = { selectedId = null },
        )
    }

    editor.draft?.takeIf { state.hasContactsPermission }?.let { draft ->
        ContactEditorDialog(
            draft = draft,
            title = stringResource(R.string.contact_add),
            hasWritePermission = state.hasWriteContactsPermission,
            onRequestWritePermission = onRequestContactsPermission,
            onSave = { name, phones, email, note, starred, onError ->
                onCreateContact(name, phones, email, note, starred, onError) {
                    editor.draft = null
                }
            },
            onDismiss = { editor.draft = null },
        )
    }
}

@Composable
private fun FavoriteContactCard(
    contact: DeviceContact,
    onClick: () -> Unit,
) {
    val stacked = useStackedDiallerRows()
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier.widthIn(max = if (stacked) 264.dp else 196.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (!stacked) ContactAvatar(contact, Modifier.size(32.dp))
            Text(
                text = contact.displayName,
                style = MaterialTheme.typography.labelLarge,
                maxLines = if (stacked) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ContactRow(
    contact: DeviceContact,
    enabled: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val stacked = useStackedDiallerRows()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, role = Role.Button, onClick = onToggle)
            .semantics {
                if (!enabled) return@semantics
                val toggle = {
                    onToggle()
                    true
                }
                if (expanded) collapse(action = toggle) else expand(action = toggle)
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (!stacked) ContactAvatar(contact, Modifier.size(42.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = contact.displayName,
                    modifier = Modifier.weight(1f, fill = false),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium,
                    maxLines = if (stacked) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (contact.isStarred) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
            Text(
                text = contact.primaryPhone ?: stringResource(R.string.contact_no_phone_numbers),
                style = if (contact.primaryPhone == null) MaterialTheme.typography.bodySmall
                else MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = if (stacked) Int.MAX_VALUE else 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun ContactAvatar(contact: DeviceContact, modifier: Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = contact.displayName.firstOrNull()?.uppercase() ?: "?",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            maxLines = 1,
        )
    }
}

@Composable
private fun ContactRowActions(
    contact: DeviceContact,
    onCall: (String) -> Unit,
    onViewContact: () -> Unit,
) {
    val numbers = contact.phoneNumbers.ifEmpty { listOfNotNull(contact.primaryPhone) }
    val stacked = useStackedDiallerRows()

    Column(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (numbers.size > 1) {
            numbers.forEach { number ->
                TextButton(
                    onClick = { onCall(number) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    contentPadding = if (stacked) PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                    else PaddingValues(horizontal = 12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = stringResource(R.string.dialer_call),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    if (stacked) {
                        Column(Modifier.weight(1f)) {
                            contact.phoneLabels[number]?.takeIf { it.isNotBlank() }?.let { label ->
                                Text(label, style = MaterialTheme.typography.bodySmall)
                            }
                            Text(
                                text = number,
                                style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                            )
                        }
                    } else {
                        Text(
                            text = labelledNumber(number, contact.phoneLabels[number]),
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            numbers.singleOrNull()?.let { number ->
                FilledTonalButton(
                    onClick = { onCall(number) },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.dialer_call))
                }
            }
            OutlinedButton(
                onClick = onViewContact,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.contact_view))
            }
        }
    }
}
