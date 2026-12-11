/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.review.ReviewVisit
import io.avault.dialer.system.permissions.AccessGroup
import io.avault.dialer.system.permissions.PermissionChecks
import io.avault.dialer.system.permissions.rememberPermissionRequests
import io.avault.dialer.system.playback.PlaybackController
import io.avault.dialer.system.security.AppLockManager
import io.avault.dialer.ui.common.AudioMiniPlayer
import io.avault.dialer.ui.screens.ContactsScreen
import io.avault.dialer.ui.screens.KeypadScreen
import io.avault.dialer.ui.screens.LockScreen
import io.avault.dialer.ui.screens.PermissionsScreen
import io.avault.dialer.ui.screens.RecentCallFilter
import io.avault.dialer.ui.screens.RecentsScreen
import io.avault.dialer.ui.screens.SettingsScreen
import io.avault.dialer.ui.screens.VaultScreen
import io.avault.dialer.ui.viewmodels.AppNavigationViewModel
import io.avault.dialer.ui.viewmodels.DialerViewModel
import io.avault.dialer.ui.viewmodels.ScreenState

enum class NavTab {
    RECENTS,
    KEYPAD,
    CONTACTS,
    VAULT,
}

@Composable
internal fun AppNavigation(
    onDashboardResumed: () -> Unit,
    onRequestDefaultPhone: () -> Unit,
    reviewVisit: ReviewVisit? = null,
    pendingDialNumber: String? = null,
    onConsumeDialNumber: () -> Unit = {},
    pendingOpenKeypad: Boolean = false,
    onConsumeOpenKeypad: () -> Unit = {},
    pendingOpenSponsor: Boolean = false,
    onConsumeOpenSponsor: () -> Unit = {},
    navViewModel: AppNavigationViewModel = viewModel(),
    dialerViewModel: DialerViewModel = viewModel(),
) {
    val context = LocalContext.current
    val preferences = remember { AppPreferences.getInstance(context) }
    val screenState by navViewModel.screenState.collectAsStateWithLifecycle()
    val isUnlocked by AppLockManager.isUnlocked.collectAsStateWithLifecycle()
    val appLockEnabled by preferences.appLockEnabledFlow.collectAsStateWithLifecycle()

    if (screenState != ScreenState.Dashboard || (appLockEnabled && !isUnlocked)) {
        SideEffect { reviewVisit?.skip() }
    }

    LaunchedEffect(appLockEnabled, isUnlocked) {
        if (appLockEnabled && !isUnlocked) {
            PlaybackController.getInstance(context).stopAndClose()
        }
    }

    if (appLockEnabled && !isUnlocked) {
        LockScreen(onUnlocked = { AppLockManager.unlock() })
        return
    }

    when (screenState) {
        ScreenState.Loading -> {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }

        ScreenState.Permissions -> {
            PermissionsScreen(
                onRequestDialerRole = onRequestDefaultPhone,
                onContinue = { navViewModel.onPermissionsCompleted() },
                onPrivacyAccepted = { navViewModel.onPrivacyAccepted() },
            )
        }

        ScreenState.Dashboard -> {
            DialerVaultShell(
                reviewVisit = reviewVisit,
                onDashboardResumed = onDashboardResumed,
                onRequestDefaultPhone = onRequestDefaultPhone,
                pendingDialNumber = pendingDialNumber,
                onConsumeDialNumber = onConsumeDialNumber,
                pendingOpenKeypad = pendingOpenKeypad,
                onConsumeOpenKeypad = onConsumeOpenKeypad,
                pendingOpenSponsor = pendingOpenSponsor,
                onConsumeOpenSponsor = onConsumeOpenSponsor,
                dialerViewModel = dialerViewModel,
                onRefreshOnboarding = { navViewModel.refreshNavigationState() },
            )
        }
    }
}

@Composable
private fun DialerVaultShell(
    reviewVisit: ReviewVisit?,
    onDashboardResumed: () -> Unit,
    onRequestDefaultPhone: () -> Unit,
    pendingDialNumber: String?,
    onConsumeDialNumber: () -> Unit,
    pendingOpenKeypad: Boolean,
    onConsumeOpenKeypad: () -> Unit,
    pendingOpenSponsor: Boolean,
    onConsumeOpenSponsor: () -> Unit,
    dialerViewModel: DialerViewModel,
    onRefreshOnboarding: () -> Unit,
) {
    val context = LocalContext.current
    val preferences = remember { AppPreferences.getInstance(context) }
    val state by dialerViewModel.uiState.collectAsStateWithLifecycle()
    val appLockEnabled by preferences.appLockEnabledFlow.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by rememberSaveable { mutableStateOf(NavTab.RECENTS) }
    var recentsFilter by rememberSaveable { mutableStateOf(RecentCallFilter.ALL) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showSetupGuide by rememberSaveable { mutableStateOf(false) }
    var openSettingsSponsor by rememberSaveable { mutableStateOf(false) }

    if (showSetupGuide || showSettings || activeTab != NavTab.RECENTS ||
        pendingOpenSponsor || pendingOpenKeypad || pendingDialNumber != null
    ) {
        SideEffect { reviewVisit?.skip() }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                dialerViewModel.refreshAll()
                onRefreshOnboarding()
                onDashboardResumed()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(pendingDialNumber) {
        if (!pendingDialNumber.isNullOrBlank()) {
            dialerViewModel.setDialNumber(pendingDialNumber)
            activeTab = NavTab.KEYPAD
            showSettings = false
            showSetupGuide = false
            onConsumeDialNumber()
        }
    }

    LaunchedEffect(pendingOpenKeypad) {
        if (pendingOpenKeypad) {
            activeTab = NavTab.KEYPAD
            showSettings = false
            showSetupGuide = false
            onConsumeOpenKeypad()
        }
    }

    LaunchedEffect(pendingOpenSponsor) {
        if (pendingOpenSponsor) {
            openSettingsSponsor = true
            showSettings = true
            showSetupGuide = false
            onConsumeOpenSponsor()
        }
    }

    LaunchedEffect(state.message) {
        val msg = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        dialerViewModel.consumeMessage()
    }

    val requests = rememberPermissionRequests { dialerViewModel.refreshAll() }
    val requestContacts = { requests.request(AccessGroup.CONTACTS) }

    // Keep the originating screen and its scroll position while the guide is on top.
    val screenStates = rememberSaveableStateHolder()
    if (showSetupGuide) {
        val closeSetupGuide = {
            showSetupGuide = false
            dialerViewModel.refreshAll()
        }
        BackHandler(onBack = closeSetupGuide)
        PermissionsScreen(
            onRequestDialerRole = onRequestDefaultPhone,
            onContinue = closeSetupGuide,
            startAtCompanionStep = true,
            onBack = closeSetupGuide,
        )
        return
    }

    if (showSettings) {
        val closeSettings = {
            screenStates.removeState("settings")
            showSettings = false
            openSettingsSponsor = false
            dialerViewModel.refreshAll()
        }
        BackHandler(onBack = closeSettings)
        screenStates.SaveableStateProvider("settings") {
            SettingsScreen(
                viewModel = viewModel(),
                onBack = closeSettings,
                onOpenSetupGuide = { showSetupGuide = true },
                initialOpenSponsor = openSettingsSponsor,
                onSponsorConsumed = { openSettingsSponsor = false },
            )
        }
        return
    }

    if (activeTab != NavTab.RECENTS) {
        BackHandler { activeTab = NavTab.RECENTS }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (state.playback.activeEntryId != null) {
                    AudioMiniPlayer(
                        state = state.playback,
                        onTogglePlayPause = dialerViewModel::pauseOrResumePlayback,
                        onSeekTo = dialerViewModel::seekPlayback,
                        onCycleSpeed = dialerViewModel::cyclePlaybackSpeed,
                        onClose = dialerViewModel::closePlayback,
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                }

                OneUiBottomNavigationBar(
                    activeTab = activeTab,
                    onSelectTab = { activeTab = it },
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
        ) {
            when (activeTab) {
                NavTab.RECENTS -> screenStates.SaveableStateProvider("recents") {
                    RecentsScreen(
                        reviewVisit = reviewVisit,
                        state = state,
                        filter = recentsFilter,
                        onFilterChange = { recentsFilter = it },
                        showLockAction = appLockEnabled,
                        onLockApp = { AppLockManager.lock() },
                        onSearchChange = dialerViewModel::setRecentsSearchQuery,
                        callLogNeedsSettings = requests.needsSettings(AccessGroup.CALL_LOG),
                        onRequestCallLogPermission = {
                            if (PermissionChecks.isDefaultDialer(context)) requests.request(AccessGroup.CALL_LOG)
                            else onRequestDefaultPhone()
                        },
                        onRequestContactsPermission = requestContacts,
                        onOpenKeypad = { prefill ->
                            if (!prefill.isNullOrBlank()) {
                                dialerViewModel.setDialNumber(prefill)
                            }
                            activeTab = NavTab.KEYPAD
                        },
                        onPlaceCall = dialerViewModel::placeCall,
                        onTogglePlayRecording = dialerViewModel::togglePlayRecording,
                        findContactForCall = dialerViewModel::findContactForCall,
                        loadContactDetails = dialerViewModel::loadContactDetails,
                        onRetryRecents = dialerViewModel::retryRecents,
                        onToggleFavorite = dialerViewModel::toggleFavorite,
                        onCreateContact = dialerViewModel::createContact,
                        onUpdateContact = dialerViewModel::updateContact,
                        onDeleteContact = dialerViewModel::deleteContact,
                        onDeleteRecentCall = dialerViewModel::deleteRecentCall,
                        onClearCallLog = dialerViewModel::clearCallLog,
                        onOpenSettings = { showSettings = true },
                    )
                }

                NavTab.KEYPAD -> KeypadScreen(
                    state = state,
                    onAppendChar = dialerViewModel::appendDialChar,
                    onBackspace = dialerViewModel::backspaceDial,
                    onClear = dialerViewModel::clearDial,
                    onSelectNumber = dialerViewModel::setDialNumber,
                    onPlaceCall = dialerViewModel::placeCall,
                    onRequestContactsPermission = requestContacts,
                    onCreateContact = dialerViewModel::createContact,
                    onOpenSettings = { showSettings = true },
                )

                NavTab.CONTACTS -> screenStates.SaveableStateProvider("contacts") {
                    ContactsScreen(
                        state = state,
                        onSearchChange = dialerViewModel::setContactsSearchQuery,
                        onRetryContacts = dialerViewModel::retryContacts,
                        contactsNeedSettings = requests.needsSettings(AccessGroup.CONTACTS),
                        onRequestContactsPermission = requestContacts,
                        onPlaceCall = dialerViewModel::placeCall,
                        onOpenKeypad = { prefill ->
                            if (!prefill.isNullOrBlank()) {
                                dialerViewModel.setDialNumber(prefill)
                            }
                            activeTab = NavTab.KEYPAD
                        },
                        loadContactDetails = dialerViewModel::loadContactDetails,
                        onTogglePlayRecording = dialerViewModel::togglePlayRecording,
                        onToggleFavorite = dialerViewModel::toggleFavorite,
                        onCreateContact = dialerViewModel::createContact,
                        onUpdateContact = dialerViewModel::updateContact,
                        onDeleteContact = dialerViewModel::deleteContact,
                        onOpenSettings = { showSettings = true },
                    )
                }

                NavTab.VAULT -> screenStates.SaveableStateProvider("vault") {
                    VaultScreen(
                        state = state,
                        showLockAction = appLockEnabled,
                        onLockApp = { AppLockManager.lock() },
                        onSearchChange = dialerViewModel::setVaultSearchQuery,
                        onFilterChange = dialerViewModel::setVaultFilter,
                        onTogglePlay = dialerViewModel::togglePlayRecording,
                        onToggleBookmark = dialerViewModel::toggleBookmark,
                        onDeleteEntry = dialerViewModel::deleteRecording,
                        onOpenSettings = { showSettings = true },
                        onOpenSetupGuide = { showSetupGuide = true },
                    )
                }
            }
        }
    }
}

@Composable
private fun OneUiBottomNavigationBar(
    activeTab: NavTab,
    onSelectTab: (NavTab) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            BoxWithConstraints(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
            ) {
                val labels = NavTab.entries.map { stringResource(tabLabelRes(it)) }
                val labelStyle = MaterialTheme.typography.labelSmall
                val measurer = rememberTextMeasurer()
                // Measure every translation at its selected weight so changing tabs alone
                // never switches between the expanded and compact layouts.
                val slotWidth = constraints.maxWidth / labels.size
                val compact = labels.any { label ->
                    measurer.measure(
                        text = label,
                        style = labelStyle.copy(fontWeight = FontWeight.SemiBold),
                        softWrap = false,
                        maxLines = 1,
                    ).size.width > slotWidth
                }
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    NavTab.entries.forEachIndexed { index, tab ->
                        val isSelected = activeTab == tab
                        val label = labels[index]
                        val contentColor = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        val indicator = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                            else MaterialTheme.colorScheme.surface.copy(alpha = 0f)
                        val slot = if (compact && !isSelected) Modifier.width(52.dp) else Modifier.weight(1f)
                        Box(
                            modifier = slot
                                .clip(RoundedCornerShape(16.dp))
                                .semantics(mergeDescendants = true) {
                                    selected = isSelected
                                    if (compact) contentDescription = label
                                }
                                .clickable(role = Role.Tab, onClick = { onSelectTab(tab) })
                                .heightIn(min = 56.dp)
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (compact) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(indicator)
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(tabIcon(tab), null, Modifier.size(22.dp), tint = contentColor)
                                    if (isSelected) {
                                        Text(
                                            text = label,
                                            modifier = Modifier.clearAndSetSemantics {},
                                            style = labelStyle,
                                            fontWeight = FontWeight.SemiBold,
                                            color = contentColor,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            } else {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(indicator)
                                            .padding(horizontal = 16.dp, vertical = 4.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(tabIcon(tab), null, Modifier.size(21.dp), tint = contentColor)
                                    }
                                    Text(
                                        text = label,
                                        style = labelStyle,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = contentColor,
                                        maxLines = 1,
                                        softWrap = false,
                                        textAlign = TextAlign.Center,
                                        overflow = TextOverflow.Ellipsis,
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

private fun tabIcon(tab: NavTab) = when (tab) {
    NavTab.RECENTS -> Icons.Rounded.History
    NavTab.KEYPAD -> Icons.Rounded.Dialpad
    NavTab.CONTACTS -> Icons.Rounded.Contacts
    NavTab.VAULT -> Icons.Rounded.Lock
}

private fun tabLabelRes(tab: NavTab): Int = when (tab) {
    NavTab.RECENTS -> R.string.tab_recents
    NavTab.KEYPAD -> R.string.tab_keypad
    NavTab.CONTACTS -> R.string.tab_contacts
    NavTab.VAULT -> R.string.tab_vault
}
