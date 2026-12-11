/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallMissed
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.avault.dialer.R
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.data.call.CallLogEntry
import io.avault.dialer.data.dialer.DeviceContact
import io.avault.dialer.data.dialer.DeviceContactDetails
import io.avault.dialer.data.dialer.JoinedRecentCall
import io.avault.dialer.data.dialer.RecentCallType
import io.avault.dialer.data.dialer.SystemRecentCall
import io.avault.dialer.review.ReviewHost
import io.avault.dialer.review.ReviewVisit
import io.avault.dialer.ui.viewmodels.DialerHomeUiState
import io.avault.dialer.utils.PhoneNumberManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.DateFormat
import java.util.Calendar
import java.util.Date

@Composable
internal fun RecentsScreen(
    reviewVisit: ReviewVisit?,
    state: DialerHomeUiState,
    filter: RecentCallFilter,
    onFilterChange: (RecentCallFilter) -> Unit,
    showLockAction: Boolean,
    onLockApp: () -> Unit,
    onSearchChange: (String) -> Unit,
    callLogNeedsSettings: Boolean,
    onRequestCallLogPermission: () -> Unit,
    onRetryRecents: () -> Unit,
    onRequestContactsPermission: () -> Unit,
    onOpenKeypad: (String?) -> Unit,
    onPlaceCall: (String) -> Unit,
    onTogglePlayRecording: (CallLogEntry) -> Unit,
    findContactForCall: (SystemRecentCall) -> DeviceContact?,
    loadContactDetails: suspend (DeviceContact) -> DeviceContactDetails?,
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
    onDeleteRecentCall: (JoinedRecentCall) -> Unit,
    onClearCallLog: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by rememberDialerSearchInput(state.recentsSearchQuery, onSearchChange)
    val resultsReady = searchQuery == state.recentsSearchQuery
    var searchExpanded by rememberSaveable { mutableStateOf(searchQuery.isNotEmpty()) }
    var searchFocusRequested by remember { mutableStateOf(false) }
    var expandedCallId by rememberSaveable { mutableStateOf<String?>(null) }
    fun updateSearch(value: String) {
        searchQuery = value
        expandedCallId = null
        onSearchChange(value)
    }
    var selectedContactId by rememberSaveable { mutableStateOf<Long?>(null) }
    val editor = viewModel<ContactEditorViewModel>(key = "recents-create")
    var showClearLogConfirm by remember { mutableStateOf(false) }
    var optionsExpanded by remember { mutableStateOf(false) }
    var filterExpanded by remember { mutableStateOf(false) }
    var callToDelete by remember { mutableStateOf<JoinedRecentCall?>(null) }
    val compactToolbar = diallerWindowWidthDp() < 360 || LocalDensity.current.fontScale >= 1.5f
    val unfilteredContacts = state.unfilteredContacts
    val selectedContact = selectedContactId?.let { id -> unfilteredContacts?.firstOrNull { it.id == id } }
    val shownCalls = remember(state.recents, filter) {
        state.recents.filter { filter.matches(it.call) }
    }

    LaunchedEffect(shownCalls, expandedCallId, resultsReady, state.recentsLoading) {
        if (resultsReady && !state.recentsLoading && expandedCallId != null && shownCalls.none { it.call.id == expandedCallId }) {
            expandedCallId = null
        }
    }
    LaunchedEffect(selectedContactId, unfilteredContacts) {
        if (selectedContactId != null && unfilteredContacts?.none { it.id == selectedContactId } == true) {
            selectedContactId = null
        }
    }
    BackHandler(enabled = expandedCallId != null) { expandedCallId = null }

    if (reviewVisit != null) {
        ReviewHost(
            visit = reviewVisit,
            loading = state.recentsLoading || state.contactsLoading,
            idle = state.isDefaultDialer && state.hasCallLogPermission &&
                !searchExpanded && searchQuery.isEmpty() && expandedCallId == null &&
                selectedContactId == null && editor.draft == null && !showClearLogConfirm &&
                !optionsExpanded && !filterExpanded && callToDelete == null &&
                state.playback.activeEntryId == null && state.message == null &&
                !state.recentsLoadFailed && !state.contactsLoadFailed,
        )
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
                    text = stringResource(if (filter == RecentCallFilter.ALL) R.string.tab_recents else filter.label),
                    style = if (compactToolbar) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        if (searchExpanded) updateSearch("")
                        expandedCallId = null
                        searchExpanded = !searchExpanded
                        searchFocusRequested = searchExpanded
                    }) {
                        Icon(
                            imageVector = if (searchExpanded) Icons.AutoMirrored.Rounded.ArrowBack else Icons.Rounded.Search,
                            contentDescription = stringResource(if (searchExpanded) R.string.general_close else R.string.dashboard_search),
                        )
                    }
                    RecentCallFilterButton(
                        open = filterExpanded,
                        onOpenChange = { filterExpanded = it },
                        filter = filter,
                        onSelect = {
                            if (it != filter) expandedCallId = null
                            onFilterChange(it)
                        },
                    )
                    if (showLockAction) {
                        IconButton(onClick = onLockApp) {
                            Icon(
                                imageVector = Icons.Rounded.LockOpen,
                                contentDescription = stringResource(R.string.dashboard_lock),
                            )
                        }
                    }
                    Box {
                        IconButton(onClick = { optionsExpanded = true }) {
                            Icon(Icons.Rounded.MoreVert, stringResource(R.string.recent_more_options))
                        }
                        DropdownMenu(expanded = optionsExpanded, onDismissRequest = { optionsExpanded = false }) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.general_settings)) },
                                leadingIcon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                                onClick = {
                                    optionsExpanded = false
                                    onOpenSettings()
                                },
                            )
                            if (state.hasCallLogPermission && state.unfilteredRecents.isNotEmpty()) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.recent_clear_all)) },
                                    leadingIcon = { Icon(Icons.Rounded.DeleteSweep, contentDescription = null) },
                                    onClick = {
                                        optionsExpanded = false
                                        if (state.hasWriteCallLogPermission) showClearLogConfirm = true
                                        else onRequestCallLogPermission()
                                    },
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = searchExpanded) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { if (searchExpanded) updateSearch(it) },
                    placeholder = { Text(stringResource(R.string.dialer_search_recents)) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { updateSearch("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Clear,
                                    contentDescription = stringResource(R.string.dialer_clear_search),
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(999.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                        unfocusedBorderColor = Color.Transparent,
                    ),
                    modifier = Modifier
                        .focusOnSearchOpen(searchFocusRequested) { searchFocusRequested = false }
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                )
            }

            if (!state.hasCallLogPermission) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = stringResource(
                                if (state.isDefaultDialer) R.string.permission_call_log_description
                                else R.string.permission_dialer_role_description,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TextButton(onClick = onRequestCallLogPermission) {
                            val label = if (state.isDefaultDialer) {
                                if (callLogNeedsSettings) R.string.setup_open_settings else R.string.dialer_grant_call_log
                            } else {
                                R.string.permission_dialer_role_action
                            }
                            Text(stringResource(label))
                        }
                    }
                }
            }
            if (state.recentsLoadFailed) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.dialer_recents_load_failed),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = onRetryRecents) {
                            Text(stringResource(R.string.dialer_contacts_retry))
                        }
                    }
                }
            }

            if (shownCalls.isEmpty() && resultsReady) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (state.recentsLoading) {
                            CircularProgressIndicator()
                        } else if (!state.recentsLoadFailed && (state.hasCallLogPermission || state.unfilteredRecents.isNotEmpty())) {
                            Text(
                                text = stringResource(
                                    when {
                                        searchQuery.isNotBlank() -> R.string.dialer_recents_no_search_matches
                                        filter != RecentCallFilter.ALL -> R.string.recents_no_calls_for_filter
                                        else -> R.string.dialer_no_recents
                                    },
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (filter != RecentCallFilter.ALL) {
                            TextButton(onClick = { onFilterChange(RecentCallFilter.ALL) }) {
                                Text(stringResource(R.string.recents_filter_all))
                            }
                        } else if (state.hasCallLogPermission && searchQuery.isBlank() && !state.recentsLoading && !state.recentsLoadFailed) {
                            FilledTonalButton(onClick = { onOpenKeypad(null) }) {
                                Icon(Icons.Rounded.Dialpad, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.dialer_open_keypad))
                            }
                        }
                    }
                }
            } else {
                val todayLabel = stringResource(R.string.date_group_today)
                val yesterdayLabel = stringResource(R.string.date_group_yesterday)
                val grouped = remember(shownCalls, todayLabel, yesterdayLabel) {
                    groupRecentsByDay(shownCalls, todayLabel, yesterdayLabel)
                }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
                ) {
                    grouped.forEachIndexed { groupIdx, (sectionLabel, groupItems) ->
                        item(key = "hdr_$sectionLabel") {
                            Text(
                                text = sectionLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(
                                    start = 6.dp,
                                    top = if (groupIdx > 0) 16.dp else 0.dp,
                                    bottom = 6.dp,
                                ),
                            )
                        }
                        itemsIndexed(
                            items = groupItems,
                            key = { _, item -> item.call.id },
                        ) { idx, item ->
                            val topRadius = if (idx == 0) 24.dp else 0.dp
                            val bottomRadius = if (idx == groupItems.lastIndex) 24.dp else 0.dp
                            val matchedContact = remember(item.call, unfilteredContacts, state.hasContactsPermission) {
                                if (state.hasContactsPermission) findContactForCall(item.call) else null
                            }
                            val expanded = resultsReady && expandedCallId == item.call.id
                            val playing = state.playback.activeEntryId == item.linkedRecording?.id && state.playback.isPlaying
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = topRadius,
                                    topEnd = topRadius,
                                    bottomStart = bottomRadius,
                                    bottomEnd = bottomRadius,
                                ),
                                color = if (expanded) MaterialTheme.colorScheme.surfaceContainerHigh
                                else MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().animateContentSize(tween(180))) {
                                    RecentCallRow(
                                        item = item,
                                        enabled = resultsReady,
                                        matchedContact = matchedContact,
                                        expanded = expanded,
                                        playing = playing,
                                        onToggleDetails = {
                                            expandedCallId = if (expandedCallId == item.call.id) null else item.call.id
                                        },
                                        onTogglePlay = onTogglePlayRecording,
                                    )
                                    if (expanded) {
                                        RecentCallDetails(
                                            item = item,
                                            matchedContact = matchedContact,
                                            playing = playing,
                                            onPlaceCall = { onPlaceCall(item.call.number) },
                                            onTogglePlay = onTogglePlayRecording,
                                            onContactAction = {
                                                when {
                                                    matchedContact != null -> selectedContactId = matchedContact.id
                                                    !state.hasWriteContactsPermission -> onRequestContactsPermission()
                                                    else -> {
                                                        editor.draft = ContactDraft(
                                                            initialName = item.call.cachedName.orEmpty(),
                                                            initialPhones = listOf(item.call.number),
                                                        )
                                                    }
                                                }
                                            },
                                            onDeleteCall = {
                                                if (!state.hasWriteCallLogPermission) {
                                                    onRequestCallLogPermission()
                                                } else {
                                                    callToDelete = item
                                                }
                                            },
                                        )
                                    }
                                    if (idx < groupItems.lastIndex) {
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
            liveContacts = unfilteredContacts.orEmpty(),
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
            onDismiss = { selectedContactId = null },
        )
    }

    editor.draft?.let { draft ->
        ContactEditorDialog(
            title = stringResource(R.string.contact_add),
            draft = draft,
            hasWritePermission = state.hasWriteContactsPermission,
            onRequestWritePermission = onRequestContactsPermission,
            onSave = { name, phones, email, note, starred, onError ->
                onCreateContact(name, phones, email, note, starred, onError) { editor.draft = null }
            },
            onDismiss = { editor.draft = null },
        )
    }

    callToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { callToDelete = null },
            title = { Text(stringResource(R.string.recents_remove_call_title)) },
            text = { Text(stringResource(R.string.recents_remove_call_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        callToDelete = null
                        if (expandedCallId == item.call.id) expandedCallId = null
                        onDeleteRecentCall(item)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Text(stringResource(R.string.recent_delete_call))
                }
            },
            dismissButton = {
                TextButton(onClick = { callToDelete = null }) {
                    Text(stringResource(R.string.general_cancel))
                }
            },
        )
    }

    if (showClearLogConfirm) {
        AlertDialog(
            onDismissRequest = { showClearLogConfirm = false },
            title = { Text(stringResource(R.string.recent_clear_confirm_title)) },
            text = { Text(stringResource(R.string.recent_clear_confirm_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearLogConfirm = false
                        onClearCallLog()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Text(stringResource(R.string.recent_clear_all))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearLogConfirm = false }) {
                    Text(stringResource(R.string.contact_cancel))
                }
            },
        )
    }
}

enum class RecentCallFilter(@param:StringRes val label: Int) {
    ALL(R.string.recents_filter_all),
    MISSED(R.string.dialer_missed),
    INCOMING(R.string.contact_call_incoming),
    OUTGOING(R.string.contact_call_outgoing);

    fun matches(call: SystemRecentCall): Boolean = when (this) {
        ALL -> true
        MISSED -> call.type == RecentCallType.MISSED
        INCOMING -> call.type == RecentCallType.INCOMING
        OUTGOING -> call.type == RecentCallType.OUTGOING
    }
}

@Composable
private fun RecentCallFilterButton(
    open: Boolean,
    onOpenChange: (Boolean) -> Unit,
    filter: RecentCallFilter,
    onSelect: (RecentCallFilter) -> Unit,
) {
    val filterAction = stringResource(R.string.recents_filter_calls)
    val filterLabel = stringResource(filter.label)
    val colors = MaterialTheme.colorScheme
    val hasFilter = filter != RecentCallFilter.ALL
    Box {
        IconButton(
            onClick = { onOpenChange(true) },
            modifier = Modifier
                .size(48.dp)
                .semantics {
                    contentDescription = filterAction
                    stateDescription = filterLabel
                },
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (hasFilter) colors.primaryContainer else Color.Transparent),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.FilterList,
                    contentDescription = null,
                    tint = if (hasFilter) colors.onPrimaryContainer else colors.onSurface,
                )
            }
        }
        DropdownMenu(expanded = open, onDismissRequest = { onOpenChange(false) }) {
            RecentCallFilter.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(stringResource(option.label)) },
                    leadingIcon = {
                        Box(Modifier.size(24.dp)) {
                            if (option == filter) Icon(Icons.Rounded.Check, contentDescription = null)
                        }
                    },
                    modifier = Modifier.semantics { selected = option == filter },
                    onClick = {
                        onOpenChange(false)
                        onSelect(option)
                    },
                )
            }
        }
    }
}

@Composable
internal fun callDirection(type: RecentCallType): Triple<ImageVector, Color, String?> {
    val (directionIcon, directionColor) = when (type) {
        RecentCallType.BLOCKED -> Icons.Rounded.Block to MaterialTheme.colorScheme.error
        RecentCallType.MISSED, RecentCallType.REJECTED ->
            Icons.AutoMirrored.Rounded.CallMissed to MaterialTheme.colorScheme.error
        RecentCallType.OUTGOING -> Icons.AutoMirrored.Rounded.CallMade to MaterialTheme.colorScheme.primary
        else -> Icons.AutoMirrored.Rounded.CallReceived to MaterialTheme.colorScheme.secondary
    }
    val directionLabel = when (type) {
        RecentCallType.INCOMING -> stringResource(R.string.contact_call_incoming)
        RecentCallType.OUTGOING -> stringResource(R.string.contact_call_outgoing)
        RecentCallType.MISSED -> stringResource(R.string.dialer_missed)
        RecentCallType.REJECTED -> stringResource(R.string.dialer_rejected)
        RecentCallType.BLOCKED -> stringResource(R.string.spam_blocked_call)
        RecentCallType.VOICEMAIL -> stringResource(R.string.contact_call_voicemail)
        RecentCallType.UNKNOWN -> null
    }

    return Triple(directionIcon, directionColor, directionLabel)
}

@Composable
private fun diallerWindowWidthDp(): Float =
    LocalWindowInfo.current.containerSize.width / LocalDensity.current.density

// Leave enough space for an entire local number after margins, the avatar and both actions.
@Composable
internal fun useStackedDiallerRows(): Boolean {
    val width = diallerWindowWidthDp()
    val scale = LocalDensity.current.fontScale
    return width < 208 + 140 * scale
}

@Composable
private fun RecentCallRow(
    item: JoinedRecentCall,
    enabled: Boolean,
    matchedContact: DeviceContact?,
    expanded: Boolean,
    playing: Boolean,
    onToggleDetails: () -> Unit,
    onTogglePlay: (CallLogEntry) -> Unit,
) {
    val call = item.call
    val colors = MaterialTheme.colorScheme
    val saved = matchedContact != null
    val title = matchedContact?.displayName
        ?: call.cachedName?.takeIf { it.isNotBlank() }
        ?: call.number.ifBlank { stringResource(R.string.dialer_unknown_caller) }
    val (directionIcon, directionColor, directionLabel) = callDirection(call.type)

    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val timeLabel = remember(context, configuration, call.timestampMs) {
        android.text.format.DateFormat.getTimeFormat(context).format(Date(call.timestampMs))
    }
    val expansionLabel = stringResource(
        if (expanded) R.string.recents_call_details_expanded else R.string.recents_call_details_collapsed,
    )
    val actionLabel = stringResource(
        if (expanded) R.string.recents_call_details_hide else R.string.recents_call_details_show,
    )

    val rowModifier = Modifier
        .fillMaxWidth()
        .clickable(enabled = enabled, role = Role.Button, onClickLabel = actionLabel, onClick = onToggleDetails)
        .semantics { stateDescription = expansionLabel }
        .padding(horizontal = 14.dp, vertical = 9.dp)

    val trailingControls: @Composable () -> Unit = {
        if (!expanded) {
            item.linkedRecording?.takeIf { it.hasSavedAudio }?.let { recording ->
                IconButton(enabled = enabled, onClick = { onTogglePlay(recording) }) {
                    Icon(
                        imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(
                            if (playing) R.string.general_pause else R.string.dialer_play_recording,
                        ),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
        Icon(
            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }

    if (useStackedDiallerRows()) {
        // Give the caller the full width. Each metadata item wraps as a unit beside Play.
        Column(modifier = rowModifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (saved) FontWeight.SemiBold else FontWeight.Medium,
                color = colors.onSurface,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    if (directionLabel != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(directionIcon, contentDescription = null, tint = directionColor, modifier = Modifier.size(16.dp))
                            Text(directionLabel, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                    }
                    Text(
                        text = timeLabel.replace(' ', '\u00a0'),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                trailingControls()
            }
        }
        return
    }

    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (saved) colors.primaryContainer else colors.surfaceVariant)
                .clearAndSetSemantics {},
            contentAlignment = Alignment.Center,
        ) {
            val initial = matchedContact?.displayName?.trim()?.firstOrNull(Char::isLetter)?.uppercase()
            if (initial != null) {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onPrimaryContainer,
                )
            } else {
                Icon(
                    imageVector = if (!saved && call.number.isNotBlank()) Icons.Rounded.Call else Icons.Rounded.Person,
                    contentDescription = null,
                    tint = if (saved) colors.onPrimaryContainer else colors.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (saved) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = if (expanded) 2 else 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                if (directionLabel != null) {
                    Icon(
                        imageVector = directionIcon,
                        contentDescription = null,
                        tint = directionColor,
                        modifier = Modifier.size(15.dp),
                    )
                }
                Text(
                    text = listOfNotNull(directionLabel, timeLabel).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        trailingControls()
    }
}

private val UNIT_SPACE = Regex("""(?<=\p{Nd}) +(?=\p{L})""")

@Composable
private fun RecentCallDetails(
    item: JoinedRecentCall,
    matchedContact: DeviceContact?,
    playing: Boolean,
    onPlaceCall: () -> Unit,
    onTogglePlay: (CallLogEntry) -> Unit,
    onContactAction: () -> Unit,
    onDeleteCall: () -> Unit,
) {
    val stacked = useStackedDiallerRows()
    val call = item.call
    val contactName = matchedContact?.displayName ?: call.cachedName?.takeIf { it.isNotBlank() }
    val context = LocalContext.current.applicationContext
    val configuration = LocalConfiguration.current
    val dateLabel = remember(configuration, call.timestampMs) {
        DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(call.timestampMs))
    }
    val canCall = !call.isVoip && call.number.isNotBlank()
    val preferences = remember(context) { AppPreferences.getInstance(context) }
    val blockedNumbers by preferences.spamBlockedNumbersFlow.collectAsStateWithLifecycle()
    val screeningNumber = key(call.number, canCall) {
        produceState<String?>(null) {
            if (canCall) {
                value = withContext(Dispatchers.IO) {
                    PhoneNumberManager.getInstance(context).screeningNumber(call.number)
                }
            }
        }.value
    }
    var menuOpen by remember(call.number, canCall) { mutableStateOf(false) }
    var numberToBlock by remember(call.number, canCall) { mutableStateOf<String?>(null) }
    numberToBlock?.let { number ->
        AlertDialog(
            onDismissRequest = { numberToBlock = null },
            title = { Text(stringResource(R.string.spam_block_number)) },
            text = { Text(stringResource(R.string.spam_block_confirm, number)) },
            confirmButton = {
                TextButton(onClick = {
                    preferences.setSpamNumberBlocked(number, true)
                    numberToBlock = null
                }) { Text(stringResource(R.string.spam_block_number)) }
            },
            dismissButton = {
                TextButton(onClick = { numberToBlock = null }) { Text(stringResource(R.string.general_cancel)) }
            },
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(start = if (stacked) 0.dp else 48.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (contactName != null && call.number.isNotBlank() && call.number != contactName) {
                Text(
                    text = call.number,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            val duration = if (call.durationSeconds > 0) formatCallDuration(call.durationSeconds) else null
            if (stacked && duration != null) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(dateLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = duration.replace(UNIT_SPACE, "\u00a0"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                Text(
                    text = listOfNotNull(dateLabel, duration).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item.linkedRecording?.audioCheck?.warning?.let { warning ->
                Text(
                    text = stringResource(warning),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.Top,
        ) {
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (canCall) {
                    FilledTonalButton(onClick = onPlaceCall, contentPadding = PaddingValues(horizontal = 12.dp)) {
                        Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(stringResource(R.string.dialer_call))
                    }
                }
                if (matchedContact != null || canCall) {
                    TextButton(onClick = onContactAction, contentPadding = PaddingValues(horizontal = 12.dp)) {
                        Icon(
                            imageVector = if (matchedContact == null) Icons.Rounded.PersonAdd else Icons.Rounded.Person,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(stringResource(if (matchedContact == null) R.string.contact_add else R.string.contact_view))
                    }
                }
                item.linkedRecording?.takeIf { it.hasSavedAudio }?.let { recording ->
                    OutlinedButton(
                        onClick = { onTogglePlay(recording) },
                        contentPadding = PaddingValues(horizontal = 12.dp),
                    ) {
                        Icon(
                            imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(stringResource(if (playing) R.string.general_pause else R.string.dialer_play_recording))
                    }
                }
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = stringResource(R.string.recents_call_options))
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    screeningNumber?.let { number ->
                        val blocked = number in blockedNumbers
                        DropdownMenuItem(
                            text = { Text(stringResource(if (blocked) R.string.spam_unblock else R.string.spam_block_number)) },
                            leadingIcon = { Icon(Icons.Rounded.Block, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                if (blocked) {
                                    preferences.setSpamNumberBlocked(number, false)
                                } else {
                                    numberToBlock = number
                                }
                            },
                        )
                    }
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.recent_delete_call),
                                color = MaterialTheme.colorScheme.error,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                            )
                        },
                        onClick = {
                            menuOpen = false
                            onDeleteCall()
                        },
                    )
                }
            }
        }
    }
}

private fun groupRecentsByDay(
    items: List<JoinedRecentCall>,
    todayLabel: String,
    yesterdayLabel: String,
): List<Pair<String, List<JoinedRecentCall>>> {
    val todayCal = Calendar.getInstance()
    val yesterdayCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
    val dateFormat = DateFormat.getDateInstance(DateFormat.MEDIUM)

    fun sameDay(first: Calendar, second: Calendar): Boolean =
        first.get(Calendar.YEAR) == second.get(Calendar.YEAR) &&
            first.get(Calendar.DAY_OF_YEAR) == second.get(Calendar.DAY_OF_YEAR)

    return items.groupBy { recent ->
        val cal = Calendar.getInstance().apply { timeInMillis = recent.call.timestampMs }
        when {
            sameDay(cal, todayCal) -> todayLabel
            sameDay(cal, yesterdayCal) -> yesterdayLabel
            else -> dateFormat.format(Date(recent.call.timestampMs))
        }
    }.entries.map { it.key to it.value }
}
