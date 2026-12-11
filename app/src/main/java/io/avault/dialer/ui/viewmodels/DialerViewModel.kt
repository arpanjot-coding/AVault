/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.ui.viewmodels

import android.app.Application
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.avault.bridge.model.VoipCallEvent
import io.avault.dialer.R
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.data.call.CallLogEntry
import io.avault.dialer.data.call.CallLogRepository
import io.avault.dialer.data.dialer.CallLogEditor
import io.avault.dialer.data.dialer.ContactNumberIndex
import io.avault.dialer.data.dialer.DeviceContact
import io.avault.dialer.data.dialer.DeviceContactDetails
import io.avault.dialer.data.dialer.DialSuggestion
import io.avault.dialer.data.dialer.DialerT9Matcher
import io.avault.dialer.data.dialer.JoinedRecentCall
import io.avault.dialer.data.dialer.RecentsRepository
import io.avault.dialer.data.dialer.SystemContactsRepository
import io.avault.dialer.data.dialer.SystemRecentCall
import io.avault.dialer.data.dialer.StaleContactEdit
import io.avault.dialer.services.callDetection.VoipCallMonitor
import io.avault.dialer.services.dialer.InCallController
import io.avault.dialer.services.recording.backend.HelperBridgeUiState
import io.avault.dialer.services.recording.backend.HelperCaptureBackend
import io.avault.dialer.system.permissions.PermissionChecks
import io.avault.dialer.system.playback.PlaybackController
import io.avault.dialer.system.playback.PlaybackUiState
import io.avault.dialer.utils.AppLogger
import io.avault.dialer.utils.PhoneNumberManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

enum class VaultFilter {
    ALL,
    SAVED,
    PHONE,
    VOIP,
}

data class DialerHomeUiState(
    val recents: List<JoinedRecentCall> = emptyList(),
    val unfilteredRecents: List<JoinedRecentCall> = emptyList(),
    val recentsLoading: Boolean = false,
    val recentsLoadFailed: Boolean = false,
    val contacts: List<DeviceContact> = emptyList(),
    // Null until the provider has returned an accessible, successful snapshot.
    val unfilteredContacts: List<DeviceContact>? = null,
    val contactsLoading: Boolean = false,
    val contactsLoadFailed: Boolean = false,
    val favorites: List<DeviceContact> = emptyList(),
    val vaultEntries: List<CallLogEntry> = emptyList(),
    val t9Matches: List<DialSuggestion> = emptyList(),
    val dialedDigits: String = "",
    val recentsSearchQuery: String = "",
    val contactsSearchQuery: String = "",
    val vaultSearchQuery: String = "",
    val vaultFilter: VaultFilter = VaultFilter.ALL,
    val isDefaultDialer: Boolean = false,
    val hasCallLogPermission: Boolean = false,
    val hasWriteCallLogPermission: Boolean = false,
    val hasContactsPermission: Boolean = false,
    val hasWriteContactsPermission: Boolean = false,
    val isEncryptionEnabled: Boolean = true,
    val autoDeleteDays: Int = 0,
    val helperState: HelperBridgeUiState = HelperBridgeUiState(),
    val helperInstalled: Boolean = false,
    val activeVoipCall: VoipCallEvent? = null,
    val playback: PlaybackUiState = PlaybackUiState(),
    val message: String? = null,
)

private data class DialerPermissionSnapshot(
    val isDefaultDialer: Boolean,
    val hasCallLog: Boolean,
    val hasWriteCallLog: Boolean,
    val hasContacts: Boolean,
    val hasWriteContacts: Boolean,
)

private data class ContactDirectory(
    val contacts: List<DeviceContact>? = null,
    val loadFailed: Boolean = false,
    val index: ContactNumberIndex = ContactNumberIndex(emptyList()) { null },
)

private data class SystemCallHistory(
    val calls: List<SystemRecentCall>? = null,
    val loadFailed: Boolean = false,
)

private data class ContactResults(
    val searchQuery: String,
    val contacts: List<DeviceContact>,
    val unfilteredContacts: List<DeviceContact>?,
    val favorites: List<DeviceContact>,
    val dialQuery: String,
    val t9Matches: List<DialSuggestion>,
    val loading: Boolean,
    val loadFailed: Boolean,
)

class DialerViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val prefs = AppPreferences.getInstance(appContext)
    private val callLogRepository = CallLogRepository.getInstance(appContext)
    private val recentsRepository = RecentsRepository(appContext)
    private val contactsRepository = SystemContactsRepository(appContext)
    private val helperBackend = HelperCaptureBackend.getInstance(appContext)
    private val playbackController = PlaybackController.getInstance(appContext)

    private var toneGenerator: ToneGenerator? = runCatching {
        ToneGenerator(AudioManager.STREAM_DTMF, 65)
    }.getOrNull()

    private val systemCallsFlow = MutableStateFlow(SystemCallHistory())
    private val contactDirectory = MutableStateFlow(ContactDirectory())
    private val contactReloads = Channel<Unit>(Channel.CONFLATED)
    private var stopObservingContacts: (() -> Unit)? = null
    private var contactsPermissionGeneration = 0
    private val systemCallsMutex = Mutex()
    private val systemCallReloads = Channel<Unit>(Channel.CONFLATED)
    private var stopObservingSystemCalls: (() -> Unit)? = null
    private var callLogPermissionGeneration = 0
    private var refreshJob: Job? = null
    private val dialedDigitsFlow = MutableStateFlow("")
    private val recentsQueryFlow = MutableStateFlow("")
    private val contactsQueryFlow = MutableStateFlow("")
    private val vaultQueryFlow = MutableStateFlow("")
    private val vaultFilterFlow = MutableStateFlow(VaultFilter.ALL)
    private val permissionStateFlow = MutableStateFlow(currentPermissionSnapshot())
    private val messageFlow = MutableStateFlow<String?>(null)

    private fun currentPermissionSnapshot(): DialerPermissionSnapshot {
        return DialerPermissionSnapshot(
            isDefaultDialer = PermissionChecks.isDefaultDialer(appContext),
            hasCallLog = recentsRepository.hasCallLogPermission(),
            hasWriteCallLog = PermissionChecks.hasWriteCallLogPermission(appContext),
            hasContacts = contactsRepository.hasContactsPermission(),
            hasWriteContacts = contactsRepository.hasWriteContactsPermission(),
        )
    }

    private val vaultSettingsFlow = combine(
        prefs.encryptionEnabledFlow,
        prefs.autoDeleteSettingsFlow,
    ) { encryptionEnabled, autoDelete ->
        encryptionEnabled to autoDelete.effectiveRetentionDays
    }

    private val queriesAndSettingsFlow = combine(
        dialedDigitsFlow,
        vaultQueryFlow,
        vaultFilterFlow,
        messageFlow,
        vaultSettingsFlow,
    ) { q, vQ, vF, msg, settings ->
        QueryBundle(
            dial = q,
            vaultQuery = vQ,
            vaultFilter = vF,
            message = msg,
            isEncryptionEnabled = settings.first,
            autoDeleteDays = settings.second,
        )
    }

    private data class QueryBundle(
        val dial: String,
        val vaultQuery: String,
        val vaultFilter: VaultFilter,
        val message: String?,
        val isEncryptionEnabled: Boolean,
        val autoDeleteDays: Int,
    )

    private val recentSearch = combine(recentsQueryFlow, contactDirectory) { query, directory ->
        query to directory.index
    }

    private val recentResultsFlow = combine(
        systemCallsFlow,
        callLogRepository.entriesFlow,
        permissionStateFlow.map { it.hasCallLog }.distinctUntilChanged(),
    ) { system, vault, hasCallLog ->
        val numbers = PhoneNumberManager.getInstance(appContext)
        val joined = RecentsRepository.joinCallsWithRecordings(
            if (hasCallLog) system.calls.orEmpty() else emptyList(),
            vault,
            numbers.getDeviceCountryIso(),
            numbers::canonicalNumber,
        )
        RecentResults(
            all = joined,
            loading = hasCallLog && system.calls == null && !system.loadFailed,
            loadFailed = hasCallLog && system.loadFailed,
        )
    }.combine(recentSearch) { results, (query, index) ->
        results.copy(query = query, visible = index.filterRecents(results.all, query))
    }.flowOn(Dispatchers.Default)

    private data class RecentResults(
        val all: List<JoinedRecentCall>,
        val loading: Boolean,
        val loadFailed: Boolean,
        val query: String = "",
        val visible: List<JoinedRecentCall> = all,
    )

    private val contactResultsFlow = combine(
        contactDirectory,
        contactsQueryFlow,
        dialedDigitsFlow,
    ) { directory, query, dial ->
        val contacts = directory.contacts.orEmpty()
        val filteredContacts = directory.index.filterContacts(contacts, query)

        ContactResults(
            searchQuery = query,
            contacts = filteredContacts,
            unfilteredContacts = directory.contacts.takeUnless { directory.loadFailed },
            favorites = contacts.filter { it.isStarred },
            dialQuery = dial,
            t9Matches = DialerT9Matcher.suggestions(dial, contacts),
            loading = directory.contacts == null && !directory.loadFailed,
            loadFailed = directory.contacts == null && directory.loadFailed,
        )
    }.flowOn(Dispatchers.Default)

    private val sourceDataFlow = combine(
        recentResultsFlow,
        contactResultsFlow,
        callLogRepository.entriesFlow,
        permissionStateFlow,
        ::SourceBundle,
    )

    private data class SourceBundle(
        val recents: RecentResults,
        val contacts: ContactResults,
        val vault: List<CallLogEntry>,
        val perms: DialerPermissionSnapshot,
    )

    val uiState: StateFlow<DialerHomeUiState> = combine(
        sourceDataFlow,
        queriesAndSettingsFlow,
        helperBackend.state,
        playbackController.state,
        VoipCallMonitor.activeVoipCall,
    ) { src, q, helper, playback, voip ->
        DialerHomeUiState(
            recents = if (src.perms.hasCallLog) src.recents.visible else emptyList(),
            unfilteredRecents = if (src.perms.hasCallLog) src.recents.all else emptyList(),
            recentsLoading = src.perms.hasCallLog && src.recents.loading,
            recentsLoadFailed = src.perms.hasCallLog && src.recents.loadFailed,
            contacts = if (src.perms.hasContacts) src.contacts.contacts else emptyList(),
            unfilteredContacts = src.contacts.unfilteredContacts.takeIf { src.perms.hasContacts },
            contactsLoading = src.perms.hasContacts && src.contacts.loading,
            contactsLoadFailed = src.perms.hasContacts && src.contacts.loadFailed,
            favorites = if (src.perms.hasContacts) src.contacts.favorites else emptyList(),
            vaultEntries = src.vault,
            // Query and directory results arrive on separate flows. Never expose the previous dial target.
            t9Matches = if (src.perms.hasContacts && q.dial == src.contacts.dialQuery) {
                src.contacts.t9Matches
            } else emptyList(),
            dialedDigits = q.dial,
            recentsSearchQuery = src.recents.query,
            contactsSearchQuery = src.contacts.searchQuery,
            vaultSearchQuery = q.vaultQuery,
            vaultFilter = q.vaultFilter,
            isDefaultDialer = src.perms.isDefaultDialer,
            hasCallLogPermission = src.perms.hasCallLog,
            hasWriteCallLogPermission = src.perms.hasWriteCallLog,
            hasContactsPermission = src.perms.hasContacts,
            hasWriteContactsPermission = src.perms.hasWriteContacts,
            isEncryptionEnabled = q.isEncryptionEnabled,
            autoDeleteDays = q.autoDeleteDays,
            helperState = helper,
            helperInstalled = helper.installed,
            activeVoipCall = voip,
            playback = playback,
            message = q.message,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DialerHomeUiState(
            isDefaultDialer = permissionStateFlow.value.isDefaultDialer,
            hasCallLogPermission = recentsRepository.hasCallLogPermission(),
            recentsLoading = permissionStateFlow.value.hasCallLog,
            hasWriteCallLogPermission = PermissionChecks.hasWriteCallLogPermission(appContext),
            hasContactsPermission = contactsRepository.hasContactsPermission(),
            hasWriteContactsPermission = contactsRepository.hasWriteContactsPermission(),
            contactsLoading = permissionStateFlow.value.hasContacts,
            isEncryptionEnabled = prefs.isEncryptionEnabled(),
            autoDeleteDays = if (prefs.isAutoDeleteEnabled()) prefs.getAutoDeleteDays() else 0,
            helperState = helperBackend.state.value,
            helperInstalled = helperBackend.state.value.installed,
        )
    )

    init {
        viewModelScope.launch {
            for (request in systemCallReloads) {
                delay(100)
                systemCallReloads.tryReceive()
                refreshSystemCalls()
            }
        }
        viewModelScope.launch {
            for (request in contactReloads) {
                if (contactDirectory.value.contacts != null) {
                    delay(80)
                    // Batch provider notifications for the same edit into one read.
                    contactReloads.tryReceive()
                }
                if (!permissionStateFlow.value.hasContacts) continue
                val generation = contactsPermissionGeneration
                val snapshot = withContext(Dispatchers.IO) {
                    contactsRepository.loadContacts()?.let { contacts ->
                        ContactDirectory(contacts, index = contactsRepository.indexContacts(contacts))
                    }
                }
                if (generation != contactsPermissionGeneration) continue
                if (!contactsRepository.hasContactsPermission()) {
                    refreshPermissions()
                } else if (snapshot != null) {
                    contactDirectory.value = snapshot
                } else {
                    contactDirectory.value = contactDirectory.value.copy(loadFailed = true)
                }
            }
        }
        refreshAll()
    }

    fun refreshAll() {
        refreshPermissions()
        if (permissionStateFlow.value.hasCallLog) systemCallReloads.trySend(Unit)
        if (refreshJob?.isActive == true) return

        refreshJob = viewModelScope.launch {
            launch { callLogRepository.refresh() }
            launch { helperBackend.refreshStatus() }
        }
    }

    private fun refreshPermissions() {
        val previous = permissionStateFlow.value
        val permissions = currentPermissionSnapshot()
        if (previous.hasContacts != permissions.hasContacts) contactsPermissionGeneration++
        if (previous.hasCallLog != permissions.hasCallLog) callLogPermissionGeneration++
        permissionStateFlow.value = permissions

        if (!permissions.hasCallLog) {
            stopObservingSystemCalls?.invoke()
            stopObservingSystemCalls = null
            systemCallsFlow.value = SystemCallHistory()
        } else if (stopObservingSystemCalls == null) {
            stopObservingSystemCalls = recentsRepository.observeChanges { systemCallReloads.trySend(Unit) }
        }

        if (!permissions.hasContacts) {
            stopObservingContacts?.invoke()
            stopObservingContacts = null
            contactDirectory.value = ContactDirectory()
        } else if (stopObservingContacts == null || contactDirectory.value.loadFailed) {
            stopObservingContacts = stopObservingContacts ?: contactsRepository.observeChanges {
                contactReloads.trySend(Unit)
            }
            retryContacts()
        }
    }

    fun retryContacts() {
        if (!permissionStateFlow.value.hasContacts) return
        contactDirectory.value = contactDirectory.value.copy(loadFailed = false)
        contactReloads.trySend(Unit)
    }

    fun retryRecents() {
        if (!permissionStateFlow.value.hasCallLog) return
        systemCallsFlow.value = systemCallsFlow.value.copy(loadFailed = false)
        systemCallReloads.trySend(Unit)
    }

    fun appendDialChar(ch: Char) {
        val current = dialedDigitsFlow.value
        if (current.length >= 28) return
        dialedDigitsFlow.value = current + ch
        if (prefs.isDtmfTonesEnabled()) {
            playToneForChar(ch)
        }
    }

    fun backspaceDial() {
        val current = dialedDigitsFlow.value
        if (current.isNotEmpty()) {
            dialedDigitsFlow.value = current.dropLast(1)
        }
    }

    fun clearDial() {
        dialedDigitsFlow.value = ""
    }

    fun setDialNumber(number: String) {
        dialedDigitsFlow.value = DialerT9Matcher.normalizeDialDigits(number)
    }

    fun placeCall(rawNumber: String) {
        val target = rawNumber.trim()
        if (target.isEmpty()) return
        val started = InCallController.placeOutgoingCall(appContext, target)
        if (!started) {
            messageFlow.value = ContextCompat.getContextForLanguage(appContext)
                .getString(R.string.dialer_call_unavailable)
        }
    }

    fun setRecentsSearchQuery(q: String) {
        recentsQueryFlow.value = q
    }

    fun setContactsSearchQuery(q: String) {
        contactsQueryFlow.value = q
    }

    fun setVaultSearchQuery(q: String) {
        vaultQueryFlow.value = q
    }

    fun setVaultFilter(filter: VaultFilter) {
        vaultFilterFlow.value = filter
    }

    fun togglePlayRecording(entry: CallLogEntry) {
        playbackController.togglePlay(entry)
    }

    fun pauseOrResumePlayback() {
        val s = playbackController.state.value
        if (s.activeEntryId == null || s.isPreparing) return
        when {
            s.errorMessage != null -> {
                val entry = callLogRepository.entriesFlow.value.firstOrNull { it.id == s.activeEntryId }
                if (entry != null && entry.hasSavedAudio) {
                    playbackController.togglePlay(entry)
                } else {
                    playbackController.stopAndClose()
                    messageFlow.value = localizedString(R.string.playback_err_file_missing)
                }
            }
            s.isPlaying -> playbackController.pause()
            else -> playbackController.resume()
        }
    }

    fun seekPlayback(ms: Long) {
        playbackController.seekTo(ms)
    }

    fun cyclePlaybackSpeed() {
        playbackController.cycleSpeed()
    }

    fun closePlayback() {
        playbackController.stopAndClose()
    }

    fun toggleBookmark(entryId: String) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { callLogRepository.toggleBookmark(entryId) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                AppLogger.w("Could not save recording bookmark", error)
                messageFlow.value = localizedString(R.string.recording_error_folder_missing)
            }
        }
    }

    fun deleteRecording(reviewed: CallLogEntry) {
        viewModelScope.launch {
            val deleted = try {
                withContext(Dispatchers.IO) { callLogRepository.deleteIfUnchanged(reviewed) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                AppLogger.w("Failed to delete a recording", error)
                false
            }
            if (deleted) {
                if (playbackController.state.value.activeEntryId == reviewed.id) playbackController.stopAndClose()
            } else {
                messageFlow.value = localizedString(R.string.delete_recording_confirmation_failed)
            }
        }
    }

    fun findContactForCall(call: SystemRecentCall): DeviceContact? {
        return contactDirectory.value.index.find(
            number = call.number,
            cachedName = call.cachedName,
            isAppCall = call.isVoip,
        )
    }

    suspend fun loadContactDetails(contact: DeviceContact): DeviceContactDetails? {
        return withContext(Dispatchers.IO) {
            contactsRepository.loadContactDetails(contact)
        }
    }

    fun createContact(
        displayName: String,
        phoneNumbers: List<String>,
        email: String? = null,
        note: String? = null,
        isStarred: Boolean = false,
        onError: (String) -> Unit = {},
        onSuccess: (Long) -> Unit = {},
    ) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                contactsRepository.createContact(
                    displayName = displayName,
                    phoneNumbers = phoneNumbers,
                    email = email,
                    note = note,
                    isStarred = isStarred,
                )
            }
            result.onSuccess { rawId ->
                retryContacts()
                messageFlow.value = localizedString(R.string.contact_saved_toast)
                onSuccess(rawId)
            }.onFailure { err ->
                AppLogger.w("Contact could not be created in the default account", err)
                val msg = localizedString(R.string.contact_save_failed_toast)
                messageFlow.value = msg
                onError(msg)
            }
        }
    }

    fun updateContact(
        contact: DeviceContact,
        displayName: String,
        phoneNumbers: List<String>,
        email: String? = null,
        note: String? = null,
        isStarred: Boolean = contact.isStarred,
        onError: (String) -> Unit = {},
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                contactsRepository.updateContact(
                    contact = contact,
                    existingDetails = contact.editSnapshot,
                    displayName = displayName,
                    phoneNumbers = phoneNumbers,
                    email = email,
                    note = note,
                    isStarred = isStarred,
                )
            }
            result.onSuccess {
                retryContacts()
                messageFlow.value = localizedString(R.string.contact_updated_toast)
                onSuccess()
            }.onFailure { err ->
                val msg = localizedString(
                    if (err is StaleContactEdit) R.string.contact_edit_stale else R.string.contact_save_failed_toast,
                )
                messageFlow.value = msg
                onError(msg)
            }
        }
    }

    fun toggleFavorite(contact: DeviceContact) {
        viewModelScope.launch {
            val nextStarred = !contact.isStarred
            val result = withContext(Dispatchers.IO) {
                contactsRepository.setFavorite(contact, nextStarred)
            }
            result.onSuccess {
                retryContacts()
            }.onFailure { err ->
                messageFlow.value = err.message ?: localizedString(R.string.contact_save_failed_toast)
            }
        }
    }

    fun deleteContact(
        contact: DeviceContact,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                contactsRepository.deleteContact(contact)
            }
            result.onSuccess { deleted ->
                if (deleted) {
                    retryContacts()
                    messageFlow.value = localizedString(R.string.contact_deleted_toast)
                    onSuccess()
                } else {
                    messageFlow.value = localizedString(R.string.contact_delete_failed_toast)
                }
            }.onFailure { err ->
                messageFlow.value = err.message ?: localizedString(R.string.contact_delete_failed_toast)
            }
        }
    }

    fun deleteRecentCall(item: JoinedRecentCall) {
        if (item.call.isVoip) return
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                CallLogEditor.deleteCallEntry(appContext, item.call.id)
            }
            result.onSuccess { deleted ->
                refreshSystemCalls()
                messageFlow.value = localizedString(
                    if (deleted) R.string.recent_call_deleted_toast else R.string.recent_call_delete_failed_toast,
                )
            }.onFailure { err ->
                messageFlow.value = err.message ?: localizedString(R.string.recent_call_delete_failed_toast)
            }
        }
    }

    fun clearCallLog() {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                CallLogEditor.clearCallLog(appContext)
            }
            result.onSuccess {
                refreshSystemCalls()
                messageFlow.value = localizedString(R.string.recents_cleared_toast)
            }.onFailure { err ->
                messageFlow.value = err.message ?: localizedString(R.string.recent_call_delete_failed_toast)
            }
        }
    }

    private suspend fun refreshSystemCalls() = systemCallsMutex.withLock {
        if (!permissionStateFlow.value.hasCallLog) return@withLock
        val generation = callLogPermissionGeneration
        val calls = try {
            recentsRepository.loadSystemCalls()
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            AppLogger.w("Failed loading system call history", error)
            null
        }
        if (generation != callLogPermissionGeneration) return@withLock
        if (recentsRepository.hasCallLogPermission()) {
            systemCallsFlow.value = if (calls != null) SystemCallHistory(calls) else {
                systemCallsFlow.value.copy(loadFailed = true)
            }
        } else {
            refreshPermissions()
        }
    }

    fun formatForDisplay(raw: String): String {
        val norm = PhoneNumberManager.normalisePhoneNumber(raw)
        return norm.ifBlank { raw }
    }

    fun consumeMessage() {
        messageFlow.value = null
    }

    private fun localizedString(resId: Int): String =
        ContextCompat.getContextForLanguage(appContext).getString(resId)

    private fun playToneForChar(ch: Char) {
        val tone = when (ch) {
            '0' -> ToneGenerator.TONE_DTMF_0
            '1' -> ToneGenerator.TONE_DTMF_1
            '2' -> ToneGenerator.TONE_DTMF_2
            '3' -> ToneGenerator.TONE_DTMF_3
            '4' -> ToneGenerator.TONE_DTMF_4
            '5' -> ToneGenerator.TONE_DTMF_5
            '6' -> ToneGenerator.TONE_DTMF_6
            '7' -> ToneGenerator.TONE_DTMF_7
            '8' -> ToneGenerator.TONE_DTMF_8
            '9' -> ToneGenerator.TONE_DTMF_9
            '*' -> ToneGenerator.TONE_DTMF_S
            '#' -> ToneGenerator.TONE_DTMF_P
            else -> return
        }
        runCatching { toneGenerator?.startTone(tone, 80) }
    }

    override fun onCleared() {
        stopObservingSystemCalls?.invoke()
        systemCallReloads.close()
        stopObservingContacts?.invoke()
        contactReloads.close()
        runCatching { toneGenerator?.release() }
        toneGenerator = null
    }
}
