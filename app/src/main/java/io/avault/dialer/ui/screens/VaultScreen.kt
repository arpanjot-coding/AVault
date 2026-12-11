/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.ui.screens

import android.text.format.DateFormat
import android.text.format.DateUtils
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import io.avault.dialer.R
import io.avault.dialer.system.permissions.PermissionChecks
import io.avault.dialer.data.call.CallLogEntry
import io.avault.dialer.services.recording.backend.HelperAvailability
import io.avault.dialer.system.openAVaultHelperApp
import io.avault.dialer.ui.ExportRecordingActivity
import io.avault.dialer.ui.viewmodels.DialerHomeUiState
import io.avault.dialer.ui.viewmodels.VaultFilter

internal data class VaultSourceLabels(val phone: String, val appCalls: String) {
    fun display(source: String) = when {
        source.equals("Cellular", ignoreCase = true) -> phone
        source.equals("VoIP", ignoreCase = true) -> appCalls
        else -> source
    }

    fun matches(source: String, query: String): Boolean =
        source.contains(query, ignoreCase = true) || display(source).contains(query, ignoreCase = true)
}

private data class VaultFilterOption(
    val filter: VaultFilter,
    val label: String,
    val count: Int,
)

@Composable
fun VaultScreen(
    state: DialerHomeUiState,
    showLockAction: Boolean,
    onLockApp: () -> Unit,
    onSearchChange: (String) -> Unit,
    onFilterChange: (VaultFilter) -> Unit,
    onTogglePlay: (CallLogEntry) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onDeleteEntry: (CallLogEntry) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenSetupGuide: () -> Unit = {},
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    var use24Hours by remember(context, configuration) { mutableStateOf(DateFormat.is24HourFormat(context)) }
    var microphoneGranted by remember(context) { mutableStateOf(PermissionChecks.hasRecordAudioPermission(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        microphoneGranted = PermissionChecks.hasRecordAudioPermission(context)
        use24Hours = DateFormat.is24HourFormat(context)
    }
    var searchQuery by rememberDialerSearchInput(state.vaultSearchQuery, onSearchChange)
    var searchExpanded by rememberSaveable { mutableStateOf(searchQuery.isNotEmpty()) }
    var searchFocusRequested by remember { mutableStateOf(false) }
    fun updateSearch(value: String) {
        searchQuery = value
        onSearchChange(value)
    }
    var pendingDeleteEntry by remember { mutableStateOf<CallLogEntry?>(null) }
    val density = LocalDensity.current
    val compactToolbar = LocalWindowInfo.current.containerSize.width / density.density < 360f || density.fontScale >= 1.5f
    val sourceLabels = VaultSourceLabels(stringResource(R.string.dashboard_phone), stringResource(R.string.recents_filter_app_calls))

    val totalCount = state.vaultEntries.size
    val savedCount = remember(state.vaultEntries) { state.vaultEntries.count { it.isBookmarked } }
    val phoneCount = remember(state.vaultEntries) {
        state.vaultEntries.count { it.appType.equals("Cellular", ignoreCase = true) }
    }
    val voipCount = totalCount - phoneCount
    val options = listOf(
        VaultFilterOption(VaultFilter.ALL, stringResource(R.string.dashboard_all), totalCount),
        VaultFilterOption(VaultFilter.SAVED, stringResource(R.string.dashboard_bookmarked), savedCount),
        VaultFilterOption(VaultFilter.PHONE, sourceLabels.phone, phoneCount),
        VaultFilterOption(VaultFilter.VOIP, sourceLabels.appCalls, voipCount),
    )
    val activeOption = options.first { it.filter == state.vaultFilter }

    val filteredEntries = remember(state.vaultEntries, state.vaultFilter, searchQuery, sourceLabels) {
        val q = searchQuery.trim()
        state.vaultEntries.filter { entry ->
            val matchesFilter = when (state.vaultFilter) {
                VaultFilter.ALL -> true
                VaultFilter.SAVED -> entry.isBookmarked
                VaultFilter.PHONE -> entry.appType.equals("Cellular", ignoreCase = true)
                VaultFilter.VOIP -> !entry.appType.equals("Cellular", ignoreCase = true)
            }
            if (!matchesFilter) return@filter false
            if (q.isEmpty()) true
            else entry.contactName.contains(q, ignoreCase = true) ||
                entry.phoneNumberOrSource.contains(q, ignoreCase = true) ||
                sourceLabels.matches(entry.appType, q)
        }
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
                    text = if (state.vaultFilter == VaultFilter.ALL) stringResource(R.string.tab_vault) else activeOption.label,
                    style = if (compactToolbar) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        if (searchExpanded) updateSearch("")
                        searchExpanded = !searchExpanded
                        searchFocusRequested = searchExpanded
                    }) {
                        Icon(
                            imageVector = if (searchExpanded) Icons.AutoMirrored.Rounded.ArrowBack else Icons.Rounded.Search,
                            contentDescription = stringResource(if (searchExpanded) R.string.general_close else R.string.dashboard_search),
                        )
                    }
                    VaultFilterButton(options, activeOption, onFilterChange)
                    if (showLockAction) {
                        IconButton(onClick = onLockApp) {
                            Icon(Icons.Rounded.LockOpen, contentDescription = stringResource(R.string.dashboard_lock))
                        }
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Rounded.Settings, contentDescription = stringResource(R.string.general_settings))
                    }
                }
            }

            AnimatedVisibility(visible = searchExpanded) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { if (searchExpanded) updateSearch(it) },
                    placeholder = { Text(stringResource(R.string.dashboard_search_hint)) },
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
                        focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                        unfocusedBorderColor = Color.Transparent,
                    ),
                    modifier = Modifier
                        .focusOnSearchOpen(searchFocusRequested) { searchFocusRequested = false }
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                )
            }

            val availability = state.helperState.availability
            val connected = availability == HelperAvailability.ENGINE_READY
            val status = when (availability) {
                HelperAvailability.ENGINE_READY -> R.string.vault_helper_connected
                HelperAvailability.UNKNOWN, HelperAvailability.CONNECTING -> R.string.vault_helper_checking
                HelperAvailability.UNTRUSTED_SIGNATURE -> R.string.vault_helper_untrusted
                HelperAvailability.INSTALLED_IDLE -> R.string.helper_connection_disconnected
                HelperAvailability.NOT_INSTALLED -> R.string.helper_not_installed_hint
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                item(key = "vault-status") {
                    Surface(
                        modifier = Modifier.padding(bottom = 12.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                    ) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(
                                    imageVector = if (connected) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = if (connected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(stringResource(status), style = MaterialTheme.typography.titleSmall)
                            }
                            if (!microphoneGranted) {
                                Text(
                                    stringResource(R.string.setup_mic_needed),
                                    modifier = Modifier.padding(start = 30.dp, top = 4.dp),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                            if (state.autoDeleteDays > 0) {
                                val interval = pluralStringResource(
                                    R.plurals.dashboard_delete_after, state.autoDeleteDays, state.autoDeleteDays,
                                )
                                Text(
                                    text = "${stringResource(R.string.settings_auto_delete_conversations)} · $interval",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(start = 30.dp, top = 4.dp),
                                )
                            }
                            val openInstalled = microphoneGranted && availability == HelperAvailability.INSTALLED_IDLE
                            if (!microphoneGranted || openInstalled || availability == HelperAvailability.NOT_INSTALLED ||
                                availability == HelperAvailability.UNTRUSTED_SIGNATURE
                            ) {
                                FilledTonalButton(
                                    onClick = {
                                        if (openInstalled) context.openAVaultHelperApp() else onOpenSetupGuide()
                                    },
                                    modifier = Modifier.padding(start = 30.dp, top = 4.dp),
                                ) {
                                    Text(stringResource(if (openInstalled) R.string.settings_open_helper else R.string.settings_open_setup_guide))
                                }
                            }
                        }
                    }
                }
                if (filteredEntries.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            val searching = searchQuery.isNotBlank()
                            val filtering = state.vaultFilter != VaultFilter.ALL
                            Text(
                                text = stringResource(when {
                                    searching -> R.string.dashboard_empty_search
                                    filtering -> R.string.dashboard_empty_filter
                                    else -> R.string.dashboard_empty_title
                                }),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = stringResource(when {
                                    searching -> R.string.dashboard_empty_search_hint
                                    filtering -> R.string.dashboard_empty_filter_hint
                                    else -> R.string.vault_empty_description
                                }),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (searching || filtering) {
                                TextButton(onClick = {
                                    if (searching) updateSearch("") else onFilterChange(VaultFilter.ALL)
                                }) {
                                    Text(stringResource(if (searching) R.string.dashboard_clear else R.string.dashboard_all))
                                }
                            }
                        }
                    }
                } else {
                    itemsIndexed(
                        items = filteredEntries,
                        key = { _, entry -> entry.id },
                    ) { idx, entry ->
                        val topRadius = if (idx == 0) 24.dp else 0.dp
                        val bottomRadius = if (idx == filteredEntries.lastIndex) 24.dp else 0.dp
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = topRadius,
                                topEnd = topRadius,
                                bottomStart = bottomRadius,
                                bottomEnd = bottomRadius,
                            ),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                VaultEntryRow(
                                    entry = entry,
                                    source = sourceLabels.display(entry.appType),
                                    use24Hours = use24Hours,
                                    isPlayingThis = state.playback.activeEntryId == entry.id && state.playback.isPlaying,
                                    onTogglePlay = { onTogglePlay(entry) },
                                    onToggleBookmark = { onToggleBookmark(entry.id) },
                                    onExport = {
                                        context.startActivity(ExportRecordingActivity.intent(context, entry.id))
                                    },
                                    onRequestDelete = { pendingDeleteEntry = entry },
                                )
                                if (idx < filteredEntries.lastIndex) {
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

    pendingDeleteEntry?.let { entry ->
        val fallbackTitle = stringResource(R.string.playback_err_unknown_title)
        val displayTitle = entry.contactName.ifBlank {
            entry.phoneNumberOrSource.ifBlank { fallbackTitle }
        }
        AlertDialog(
            onDismissRequest = { pendingDeleteEntry = null },
            title = { Text(stringResource(R.string.dashboard_delete_title)) },
            text = { Text(stringResource(R.string.dashboard_delete_message, displayTitle)) },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteEntry(entry)
                    pendingDeleteEntry = null
                }) {
                    Text(
                        text = stringResource(R.string.general_delete),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteEntry = null }) {
                    Text(stringResource(R.string.general_cancel))
                }
            },
        )
    }
}

@Composable
private fun VaultFilterButton(
    options: List<VaultFilterOption>,
    active: VaultFilterOption,
    onSelect: (VaultFilter) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val actionLabel = stringResource(R.string.vault_filter_recordings)
    val activeLabel = stringResource(R.string.dashboard_filter_count, active.label, active.count)
    val colors = MaterialTheme.colorScheme
    val hasFilter = active.filter != VaultFilter.ALL
    Box {
        IconButton(
            onClick = { open = true },
            modifier = Modifier.size(48.dp).semantics {
                contentDescription = actionLabel
                stateDescription = activeLabel
            },
        ) {
            Box(
                modifier = Modifier.size(36.dp).clip(CircleShape)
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
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { option ->
                val isActive = option.filter == active.filter
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.dashboard_filter_count, option.label, option.count)) },
                    leadingIcon = {
                        Box(Modifier.size(24.dp)) {
                            if (isActive) Icon(Icons.Rounded.Check, contentDescription = null)
                        }
                    },
                    modifier = Modifier.semantics { selected = isActive },
                    onClick = {
                        open = false
                        onSelect(option.filter)
                    },
                )
            }
        }
    }
}

@Composable
private fun VaultEntryRow(
    entry: CallLogEntry,
    source: String,
    use24Hours: Boolean,
    isPlayingThis: Boolean,
    onTogglePlay: () -> Unit,
    onToggleBookmark: () -> Unit,
    onExport: () -> Unit,
    onRequestDelete: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val unknownCaller = stringResource(R.string.dialer_unknown_caller)
    // Legacy unattributed entries may store the literal "Unknown" sentinel on disk.
    val title = entry.contactName.takeIf {
        it.isNotBlank() && !it.equals("Unknown", ignoreCase = true) && it != unknownCaller
    } ?: entry.phoneNumberOrSource.ifBlank { unknownCaller }

    val context = LocalContext.current
    val formattedDate = remember(context, entry.timestamp, LocalConfiguration.current, use24Hours) {
        // With no forced hour cycle Android follows the user’s selected clock format.
        DateUtils.formatDateTime(
            context, entry.timestamp,
            DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_NUMERIC_DATE or DateUtils.FORMAT_SHOW_YEAR or
                DateUtils.FORMAT_SHOW_TIME,
        )
    }
    val duration = entry.subSecondDurationLabel(LocalConfiguration.current.locales[0] ?: java.util.Locale.getDefault())
        ?: DateUtils.formatElapsedTime(entry.durationSeconds.coerceAtLeast(0))
    var detailsOpen by remember(entry.id) { mutableStateOf(false) }
    if (detailsOpen) {
        AlertDialog(
            onDismissRequest = { detailsOpen = false },
            title = { Text(stringResource(R.string.vault_details)) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    if (entry.phoneNumberOrSource.isNotBlank() && title != entry.phoneNumberOrSource) {
                        Text(entry.phoneNumberOrSource)
                    }
                    Text("$source · $formattedDate")
                    Text("$duration · ${entry.getFormattedSize()}")
                    entry.audioCheck.warning?.let { Text(stringResource(it)) }
                }
            },
            confirmButton = {
                TextButton(onClick = { detailsOpen = false }) { Text(stringResource(R.string.general_close)) }
            },
        )
    }

    val stacked = useStackedDiallerRows()
    val playbackIcon: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(
                    if (isPlayingThis) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.primaryContainer
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (!entry.hasSavedAudio) Icons.Rounded.Info else if (isPlayingThis) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = when {
                    !entry.hasSavedAudio -> if (stacked) stringResource(R.string.vault_details) else null
                    isPlayingThis -> stringResource(R.string.general_pause)
                    else -> stringResource(R.string.dialer_play_recording)
                },
                tint = if (isPlayingThis) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
    val identity: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (entry.isIncoming() || entry.isOutgoing()) {
                    Icon(
                        imageVector = if (entry.isIncoming()) Icons.AutoMirrored.Rounded.CallReceived
                            else Icons.AutoMirrored.Rounded.CallMade,
                        contentDescription = stringResource(
                            if (entry.isIncoming()) R.string.contact_call_incoming else R.string.contact_call_outgoing
                        ),
                        tint = if (entry.isIncoming()) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = "$source · $duration",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(formattedDate, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (entry.audioCheck.warning != null) {
                Text(
                    text = stringResource(if (entry.hasSavedAudio) R.string.vault_check_audio else R.string.vault_no_audio),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.clickable { detailsOpen = true }.then(
                        if (stacked) Modifier.heightIn(min = 48.dp).wrapContentHeight() else Modifier,
                    ),
                    color = if (entry.hasSavedAudio) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                )
            }
        }
    }
    val actions: @Composable () -> Unit = {
        IconButton(onClick = onToggleBookmark) {
            Icon(
                imageVector = if (entry.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                contentDescription = stringResource(
                    if (entry.isBookmarked) R.string.dashboard_remove_bookmark else R.string.dashboard_add_bookmark
                ),
                tint = if (entry.isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Box {
            IconButton(onClick = { menuOpen = true }) {
                Icon(Icons.Rounded.MoreVert, contentDescription = stringResource(R.string.dashboard_options))
            }
            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { menuOpen = false },
            ) {
                DropdownMenuItem(
                    leadingIcon = { Icon(Icons.Rounded.Share, contentDescription = null) },
                    enabled = entry.hasSavedAudio,
                    text = { Text(stringResource(R.string.dashboard_export)) },
                    onClick = {
                        menuOpen = false
                        onExport()
                    },
                )
                DropdownMenuItem(
                    leadingIcon = { Icon(Icons.Rounded.Info, contentDescription = null) },
                    text = { Text(stringResource(R.string.vault_details)) },
                    onClick = {
                        menuOpen = false
                        detailsOpen = true
                    },
                )
                DropdownMenuItem(
                    leadingIcon = {
                        Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    },
                    text = {
                        Text(
                            stringResource(R.string.dashboard_delete_permanently),
                            color = MaterialTheme.colorScheme.error,
                        )
                    },
                    onClick = {
                        menuOpen = false
                        onRequestDelete()
                    },
                )
            }
        }
    }

    if (stacked) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            identity(Modifier.fillMaxWidth())
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = { if (entry.hasSavedAudio) onTogglePlay() else detailsOpen = true },
                    modifier = Modifier.size(48.dp),
                ) { playbackIcon() }
                Spacer(Modifier.weight(1f))
                actions()
            }
        }
        return
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = entry.hasSavedAudio, onClick = onTogglePlay)
            .padding(start = 12.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        playbackIcon()
        identity(Modifier.weight(1f).padding(start = 10.dp))
        actions()
    }
}
