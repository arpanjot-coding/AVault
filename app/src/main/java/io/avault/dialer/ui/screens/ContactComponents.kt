/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.ui.screens

import android.icu.text.MeasureFormat
import android.icu.util.Measure
import android.icu.util.MeasureUnit
import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import io.avault.dialer.R
import io.avault.dialer.data.call.CallLogEntry
import io.avault.dialer.data.dialer.DeviceContact
import io.avault.dialer.data.dialer.DeviceContactDetails
import io.avault.dialer.data.dialer.JoinedRecentCall
import io.avault.dialer.data.dialer.RecentCallType
import io.avault.dialer.data.dialer.SystemContactsRepository
import io.avault.dialer.ui.ExportRecordingActivity
import io.avault.dialer.ui.theme.AVaultCallGreen
import io.avault.dialer.utils.PhoneNumberManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailModalSheet(
    contact: DeviceContact,
    liveContacts: List<DeviceContact>,
    hasWriteContactsPermission: Boolean,
    loadContactDetails: suspend (DeviceContact) -> DeviceContactDetails?,
    unfilteredRecents: List<JoinedRecentCall>,
    activeEntryId: String?,
    isPlaying: Boolean,
    onRequestWritePermission: () -> Unit,
    onCallNumber: (String) -> Unit,
    onOpenKeypad: (String) -> Unit,
    onTogglePlay: (CallLogEntry) -> Unit,
    onToggleFavorite: (DeviceContact) -> Unit,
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
    onDismiss: () -> Unit,
) {
    val hostView = LocalView.current
    val density = LocalDensity.current
    val hostNavBottomDp = remember(hostView, density) {
        val bottomPx = ViewCompat.getRootWindowInsets(hostView)
            ?.getInsets(WindowInsetsCompat.Type.navigationBars())
            ?.bottom ?: 0
        with(density) { bottomPx.toDp() }
    }

    val currentContact = remember(contact, liveContacts) {
        liveContacts.firstOrNull { it.id == contact.id } ?: contact
    }
    var retryCount by remember(currentContact.id) { mutableStateOf(0) }
    var details by remember(currentContact, retryCount) { mutableStateOf<DeviceContactDetails?>(null) }
    var loadingDetails by remember(currentContact, retryCount) { mutableStateOf(true) }
    LaunchedEffect(currentContact, retryCount) {
        details = loadContactDetails(currentContact)
        loadingDetails = false
    }
    val displayDetails = details ?: DeviceContactDetails(
        contactId = currentContact.id,
        displayName = currentContact.displayName,
        phoneNumbers = currentContact.phoneNumbers,
        email = null,
        note = null,
        isStarred = currentContact.isStarred,
    )

    val appContext = LocalContext.current.applicationContext
    var callHistory by remember(currentContact, unfilteredRecents) { mutableStateOf(emptyList<JoinedRecentCall>()) }
    LaunchedEffect(currentContact, unfilteredRecents) {
        callHistory = withContext(Dispatchers.Default) {
            val manager = PhoneNumberManager.getInstance(appContext)
            val region = manager.getDeviceCountryIso()
            SystemContactsRepository.filterCallHistoryForContact(currentContact, unfilteredRecents) {
                manager.canonicalNumber(it, region)
            }
        }
    }

    val editor = viewModel<ContactEditorViewModel>(key = "contact-edit")
    var showDeleteConfirm by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        contentWindowInsets = { BottomSheetDefaults.windowInsets },
    ) {
        val m3SheetBottomPx = BottomSheetDefaults.windowInsets.getBottom(density)
        val innerNavBottom = WindowInsets.navigationBars.only(WindowInsetsSides.Bottom).asPaddingValues()
            .calculateBottomPadding()
        // On devices where ModalBottomSheet's dialog window omits navigationBar insets, preserve full clearance.
        val bottomSafeSpacer = if (m3SheetBottomPx > 0) innerNavBottom else maxOf(innerNavBottom, hostNavBottomDp)

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            ContactDetailSheetContent(
                contact = currentContact,
                details = displayDetails,
                loadingDetails = loadingDetails,
                detailsLoadFailed = !loadingDetails && details == null,
                onRetryDetails = { retryCount++ },
                callHistory = callHistory,
                activeEntryId = activeEntryId,
                isPlaying = isPlaying,
                bottomNavClearance = bottomSafeSpacer,
                onCallNumber = { number ->
                    onDismiss()
                    onCallNumber(number)
                },
                onOpenKeypad = { number ->
                    onDismiss()
                    onOpenKeypad(number)
                },
                onTogglePlay = onTogglePlay,
                onToggleFavorite = {
                    if (!hasWriteContactsPermission) {
                        onRequestWritePermission()
                    } else {
                        onToggleFavorite(currentContact)
                    }
                },
                onRequestEdit = {
                    if (!hasWriteContactsPermission) {
                        onRequestWritePermission()
                    } else {
                        details?.let {
                            editor.draft = ContactDraft(
                                contactId = it.contactId,
                                originalContact = currentContact.copy(editSnapshot = it),
                                initialName = it.displayName,
                                // The detail sheet aggregates linked accounts. Only edit the
                                // chosen raw contact so other accounts' data is never copied.
                                initialPhones = it.phoneEntries.map { row -> row.value },
                                initialEmail = it.email.takeIf { _ -> it.emailRowId != null }.orEmpty(),
                                initialNote = it.note.takeIf { _ -> it.noteRowId != null }.orEmpty(),
                                initialStarred = it.isStarred,
                            )
                        }
                    }
                },
                onRequestDelete = {
                    if (!hasWriteContactsPermission) {
                        onRequestWritePermission()
                    } else {
                        showDeleteConfirm = true
                    }
                },
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            )
        }
    }

    editor.draft?.takeIf { it.contactId == currentContact.id }?.let { draft ->
        ContactEditorDialog(
            title = stringResource(R.string.contact_edit),
            draft = draft,
            hasWritePermission = hasWriteContactsPermission,
            onRequestWritePermission = onRequestWritePermission,
            onSave = { name, phones, email, note, starred, onError ->
                onUpdateContact(
                    checkNotNull(draft.originalContact),
                    name,
                    phones,
                    email,
                    note,
                    starred,
                    onError,
                ) {
                    editor.draft = null
                    // Email and note edits do not change the directory snapshot.
                    retryCount++
                }
            },
            onDismiss = {
                editor.draft = null
                retryCount++ // Next edit must use fresh provider data after an external change.
            },
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(stringResource(R.string.contact_delete_confirm_title)) },
            text = { Text(stringResource(R.string.contact_delete_confirm_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteContact(currentContact) {
                            onDismiss()
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Text(stringResource(R.string.contact_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.contact_cancel))
                }
            },
        )
    }
}

@Composable
private fun ContactDetailSheetContent(
    contact: DeviceContact,
    details: DeviceContactDetails,
    loadingDetails: Boolean,
    detailsLoadFailed: Boolean,
    onRetryDetails: () -> Unit,
    callHistory: List<JoinedRecentCall>,
    activeEntryId: String?,
    isPlaying: Boolean,
    bottomNavClearance: Dp,
    onCallNumber: (String) -> Unit,
    onOpenKeypad: (String) -> Unit,
    onTogglePlay: (CallLogEntry) -> Unit,
    onToggleFavorite: () -> Unit,
    onRequestEdit: () -> Unit,
    onRequestDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val effectivePhones = details.phoneNumbers.ifEmpty { contact.phoneNumbers }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (!loadingDetails && !detailsLoadFailed && details.rawContactId == null) {
            Text(
                stringResource(R.string.contact_edit_account),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = contact.displayName.firstOrNull()?.uppercase() ?: "?",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contact.displayName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                details.email?.let { mail ->
                    Text(
                        text = mail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (contact.isStarred) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = stringResource(R.string.contact_favorite_label),
                    tint = if (contact.isStarred) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Text(
            text = stringResource(R.string.dashboard_phone),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.semantics { heading() },
        )
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (effectivePhones.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Text(
                        text = stringResource(R.string.contact_no_phone_numbers),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                Column {
                    effectivePhones.forEachIndexed { idx, number ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                contact.phoneLabels[number]?.let { label ->
                                    Text(
                                        label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = number,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        textDirection = androidx.compose.ui.text.style.TextDirection.Ltr,
                                    ),
                                )
                            }
                            IconButton(onClick = { onOpenKeypad(number) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Dialpad,
                                    contentDescription = stringResource(R.string.tab_keypad),
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            FilledTonalButton(
                                onClick = { onCallNumber(number) },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Call,
                                    contentDescription = null,
                                    tint = AVaultCallGreen,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.dialer_call), maxLines = 1, softWrap = false)
                            }
                        }
                        if (idx < effectivePhones.lastIndex) {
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

        if (loadingDetails) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally).size(24.dp))
        } else if (detailsLoadFailed) {
            Text(stringResource(R.string.contact_details_load_failed), style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = onRetryDetails) { Text(stringResource(R.string.dialer_contacts_retry)) }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(
                onClick = onRequestEdit,
                enabled = !loadingDetails && !detailsLoadFailed && details.rawContactId != null,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.contact_edit))
            }
            TextButton(
                onClick = onRequestDelete,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) {
                Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.contact_delete))
            }
        }

        if (!details.note.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Notes,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = details.note.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Text(
            text = if (callHistory.size > HISTORY_PREVIEW_LIMIT) {
                stringResource(R.string.dialer_recent_history_count, HISTORY_PREVIEW_LIMIT, callHistory.size)
            } else "${stringResource(R.string.contact_call_history)} (${callHistory.size})",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics { heading() },
        )
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (callHistory.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                ) {
                    Text(
                        text = stringResource(R.string.contact_no_call_history),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                val recentHistory = remember(callHistory) { callHistory.take(HISTORY_PREVIEW_LIMIT) }
                Column {
                    recentHistory.forEachIndexed { idx, item ->
                        ContactCallHistoryRow(
                            item = item,
                            showNumber = effectivePhones.size > 1,
                            activeEntryId = activeEntryId,
                            isPlaying = isPlaying,
                            onTogglePlay = onTogglePlay,
                            onExport = { entry ->
                                context.startActivity(ExportRecordingActivity.intent(context, entry.id))
                            },
                        )
                        if (idx < recentHistory.lastIndex) {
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

        Spacer(modifier = Modifier.height(bottomNavClearance + 16.dp))
    }
}

@Composable
private fun ContactCallHistoryRow(
    item: JoinedRecentCall,
    showNumber: Boolean,
    activeEntryId: String?,
    isPlaying: Boolean,
    onTogglePlay: (CallLogEntry) -> Unit,
    onExport: (CallLogEntry) -> Unit,
) {
    val call = item.call
    val (directionIcon, directionTint, directionLabel) = callDirection(call.type)
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val whenText = remember(configuration, call.timestampMs) {
        DateUtils.formatDateTime(context, call.timestampMs, DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME)
    }
    val label = directionLabel ?: stringResource(R.string.dialer_call)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (directionLabel != null) {
            Icon(
                imageVector = directionIcon,
                contentDescription = null,
                tint = directionTint,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            val duration = if (call.durationSeconds > 0) formatCallDuration(call.durationSeconds) else null
            Text(
                text = listOfNotNull(label, duration).joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = when (call.type) {
                    RecentCallType.MISSED, RecentCallType.REJECTED, RecentCallType.BLOCKED -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.onSurface
                },
            )
            Text(
                text = whenText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (showNumber && call.number.isNotBlank()) {
                Text(
                    text = call.number,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        item.linkedRecording?.takeIf { it.hasSavedAudio }?.let { rec ->
            val playingThis = activeEntryId == rec.id && isPlaying
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(role = Role.Button) { onTogglePlay(rec) },
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = if (playingThis) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(
                                if (playingThis) R.string.general_pause else R.string.dialer_play_recording,
                            ),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(15.dp),
                        )
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }
            }
            IconButton(onClick = { onExport(rec) }) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = stringResource(R.string.dashboard_export),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

// A recreated Activity observes the same draft and the result of any in-flight save.
internal class ContactEditorViewModel : ViewModel() {
    var draft by mutableStateOf<ContactDraft?>(null)
}

// Each phone row has its own identity, even when two rows have the same text.
internal class ContactField(initial: String = "") {
    var value by mutableStateOf(TextFieldValue(initial, selection = TextRange(initial.length)))
}

internal class ContactDraft(
    val contactId: Long? = null,
    val originalContact: DeviceContact? = null,
    initialName: String = "",
    initialPhones: List<String> = emptyList(),
    initialEmail: String = "",
    initialNote: String = "",
    initialStarred: Boolean = false,
) {
    val name = ContactField(initialName)
    val phones = mutableStateListOf<ContactField>().apply {
        initialPhones.map { it.trim() }.filter { it.isNotEmpty() }.forEach { add(ContactField(it)) }
        if (isEmpty()) add(ContactField())
    }
    val email = ContactField(initialEmail)
    val note = ContactField(initialNote)
    var focusedField: ContactField? = null
    fun edit(field: ContactField, value: TextFieldValue) {
        // A composing-span update from the old IME must not change the active row.
        if (field.value.text != value.text) focusedField = field
        field.value = value
    }

    var isStarred by mutableStateOf(initialStarred)
    var error by mutableStateOf<String?>(null)
    var saving by mutableStateOf(false)
}

// Snapshot the target before Android attaches the dialog and tries to focus its first child.
private class ContactEditorFocus(val draft: ContactDraft) {
    var pending by mutableStateOf(draft.focusedField)
}

@Composable
private fun Modifier.contactFieldFocus(session: ContactEditorFocus, field: ContactField, viewportHeight: Dp): Modifier {
    val draft = session.draft
    val window = LocalWindowInfo.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val focus = remember(field) { FocusRequester() }
    val bringIntoView = remember(field) { BringIntoViewRequester() }
    var focused by remember(field) { mutableStateOf(false) }
    if (session.pending === field && window.isWindowFocused && !draft.saving) {
        LaunchedEffect(field) {
            // Wait for the new window's focus traversal and text inputs to be attached.
            withFrameNanos { }
            if (session.pending === field && window.isWindowFocused) {
                focus.requestFocus()
                session.pending = null
            }
        }
    }
    LaunchedEffect(focused, viewportHeight) {
        if (focused) {
            withFrameNanos { }
            bringIntoView.bringIntoView()
        }
    }
    return focusRequester(focus).bringIntoViewRequester(bringIntoView).focusProperties {
        canFocus = session.pending == null || session.pending === field
    }.onFocusChanged {
        focused = it.isFocused
        if (it.isFocused && window.isWindowFocused && lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) &&
            (session.pending == null || session.pending === field)
        ) draft.focusedField = field
    }
}

@Composable
internal fun ContactEditorDialog(
    title: String,
    draft: ContactDraft,
    hasWritePermission: Boolean,
    onRequestWritePermission: () -> Unit,
    onSave: (
        name: String,
        phoneNumbers: List<String>,
        email: String?,
        note: String?,
        isStarred: Boolean,
        onError: (String) -> Unit,
    ) -> Unit,
    onDismiss: () -> Unit,
) {
    val phoneFields = draft.phones
    val editorFocus = remember(draft) { ContactEditorFocus(draft) }
    val canSave = !draft.saving && (draft.name.value.text.isNotBlank() || phoneFields.any { it.value.text.isNotBlank() })
    val dismiss by rememberUpdatedState(onDismiss)
    val save: () -> Unit = save@{
        if (draft.saving) return@save
        if (!hasWritePermission) {
            onRequestWritePermission()
            return@save
        }
        draft.error = null
        draft.saving = true
        onSave(
            draft.name.value.text.trim(),
            phoneFields.map { it.value.text },
            draft.email.value.text.trim().takeIf { it.isNotEmpty() },
            draft.note.value.text.trim().takeIf { it.isNotEmpty() },
            draft.isStarred,
        ) { errMsg ->
            draft.saving = false
            draft.error = errMsg
        }
    }

    Dialog(
        onDismissRequest = { if (!draft.saving) dismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Box(Modifier.fillMaxSize()) {
            // The edge-to-edge dialog owns the entire window, including the outside tap target.
            Box(Modifier.matchParentSize().pointerInput(draft) {
                detectTapGestures { if (!draft.saving) dismiss() }
            })
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize().safeDrawingPadding().imePadding()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                val viewportHeight = maxHeight
                val sideActions = maxHeight < 300.dp && maxWidth >= 450.dp
                val stacked = sideActions && maxHeight >= 108.dp
                val railWidth = if (stacked) (maxWidth * 0.25f).coerceIn(124.dp, 176.dp) else 216.dp
                Surface(
                    shape = RoundedCornerShape(if (sideActions) 20.dp else 28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp,
                    modifier = Modifier.widthIn(max = if (sideActions) 740.dp else 520.dp)
                        .fillMaxWidth().heightIn(max = 680.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(
                            horizontal = if (sideActions) 12.dp else 18.dp,
                            vertical = if (sideActions) 4.dp else 12.dp,
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Keep this subtree in place as the keyboard animates and the actions move.
                        Column(Modifier.weight(1f)) {
                            Column(
                                modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())
                                    .padding(vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold,
                                )

                                draft.error?.let { err ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.errorContainer,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = err,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier.padding(12.dp),
                                        )
                                    }
                                }

                                if (!hasWritePermission) {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Text(
                                                text = stringResource(R.string.contact_write_permission_hint),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            )
                                            FilledTonalButton(onClick = onRequestWritePermission) {
                                                Text(stringResource(R.string.permissions_grant_access))
                                            }
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = draft.name.value,
                                    enabled = !draft.saving,
                                    onValueChange = { draft.edit(draft.name, it) },
                                    label = { Text(stringResource(R.string.contact_name_label)) },
                                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth().contactFieldFocus(editorFocus, draft.name, viewportHeight),
                                )

                                phoneFields.forEach { phone ->
                                    key(phone) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            OutlinedTextField(
                                                value = phone.value,
                                                enabled = !draft.saving,
                                                onValueChange = { draft.edit(phone, it) },
                                                label = { Text(stringResource(R.string.contact_phone_label)) },
                                                leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                                shape = RoundedCornerShape(16.dp),
                                                modifier = Modifier.weight(1f).contactFieldFocus(editorFocus, phone, viewportHeight),
                                            )
                                            if (phoneFields.size > 1) {
                                                IconButton(
                                                    enabled = !draft.saving,
                                                    onClick = {
                                                        if (draft.focusedField === phone) draft.focusedField = null
                                                        if (editorFocus.pending === phone) editorFocus.pending = null
                                                        phoneFields.remove(phone)
                                                    },
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.RemoveCircleOutline,
                                                        contentDescription = stringResource(R.string.contact_remove_phone),
                                                        tint = MaterialTheme.colorScheme.error,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                TextButton(
                                    enabled = !draft.saving,
                                    onClick = {
                                        val phone = ContactField()
                                        phoneFields.add(phone)
                                        draft.focusedField = phone
                                        editorFocus.pending = phone
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.contact_add_phone))
                                }

                                OutlinedTextField(
                                    value = draft.email.value,
                                    enabled = !draft.saving,
                                    onValueChange = { draft.edit(draft.email, it) },
                                    label = { Text(stringResource(R.string.contact_email_label)) },
                                    leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth().contactFieldFocus(editorFocus, draft.email, viewportHeight),
                                )

                                OutlinedTextField(
                                    value = draft.note.value,
                                    enabled = !draft.saving,
                                    onValueChange = { draft.edit(draft.note, it) },
                                    label = { Text(stringResource(R.string.contact_notes_label)) },
                                    leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Notes, contentDescription = null) },
                                    maxLines = 2,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth().contactFieldFocus(editorFocus, draft.note, viewportHeight),
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .heightIn(min = 48.dp)
                                        .toggleable(value = draft.isStarred, enabled = !draft.saving, role = Role.Switch) {
                                            draft.isStarred = it
                                        }
                                        .padding(horizontal = 4.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (draft.isStarred) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                            contentDescription = null,
                                            tint = if (draft.isStarred) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Text(
                                            text = stringResource(R.string.contact_favorite_label),
                                            style = MaterialTheme.typography.bodyLarge,
                                        )
                                    }
                                    Switch(
                                        checked = draft.isStarred,
                                        onCheckedChange = null,
                                    )
                                }
                            }
                            if (!sideActions) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                ContactEditorActions(
                                    saving = draft.saving, canSave = canSave, onDismiss = dismiss, onSave = save,
                                    stacked = false, modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                )
                            }
                        }
                        if (sideActions) {
                            Spacer(Modifier.width(12.dp))
                            ContactEditorActions(
                                saving = draft.saving, canSave = canSave, onDismiss = dismiss, onSave = save,
                                stacked = stacked, modifier = Modifier.width(railWidth).verticalScroll(rememberScrollState()),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactEditorActions(
    saving: Boolean,
    canSave: Boolean,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    stacked: Boolean,
    modifier: Modifier,
) {
    val cancelButton: @Composable (Modifier) -> Unit = { buttonModifier ->
        TextButton(
            modifier = buttonModifier.heightIn(min = 48.dp),
            onClick = onDismiss,
            enabled = !saving,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Text(stringResource(R.string.contact_cancel))
        }
    }
    val saveButton: @Composable (Modifier) -> Unit = { buttonModifier ->
        Button(
            modifier = buttonModifier.heightIn(min = 48.dp),
            onClick = onSave,
            enabled = canSave,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        ) {
            if (saving) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text(stringResource(R.string.contact_save))
            }
        }
    }
    if (stacked) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            saveButton(Modifier.fillMaxWidth())
            cancelButton(Modifier.fillMaxWidth())
        }
    } else {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            cancelButton(Modifier.weight(1f, fill = false))
            Spacer(Modifier.width(8.dp))
            saveButton(Modifier.weight(1f, fill = false))
        }
    }
}

private const val HISTORY_PREVIEW_LIMIT = 15

internal fun labelledNumber(number: String, label: String?): String {
    val isolatedNumber = "\u2066$number\u2069"
    return if (label.isNullOrBlank()) isolatedNumber else "$label · $isolatedNumber"
}

@Composable
internal fun formatCallDuration(seconds: Long): String {
    val locale = LocalConfiguration.current.locales[0]
    val formatter = remember(locale) { MeasureFormat.getInstance(locale, MeasureFormat.FormatWidth.SHORT) }
    return remember(formatter, seconds) {
        val duration = buildList {
            if (seconds >= 3600) add(Measure(seconds / 3600, MeasureUnit.HOUR))
            if (seconds / 60 % 60 > 0) add(Measure(seconds / 60 % 60, MeasureUnit.MINUTE))
            if (seconds % 60 > 0 || isEmpty()) add(Measure(seconds % 60, MeasureUnit.SECOND))
        }
        formatter.formatMeasures(*duration.toTypedArray())
    }
}
