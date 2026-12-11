/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.avault.dialer.ui.viewmodels.DialerViewModel

/**
 * Compatibility facade preserving screenshot tests and external entry points while
 * routing through the modernized Play-compliant [VaultScreen].
 */
@Composable
fun CallsDashboardScreen(
    modifier: Modifier = Modifier,
    onOpenSettings: () -> Unit = {},
    onLockApp: () -> Unit = {},
    onOpenSetupGuide: () -> Unit = {},
    onNavigateToSettings: (() -> Unit)? = null,
    dialerViewModel: DialerViewModel = viewModel(),
) {
    val state by dialerViewModel.uiState.collectAsStateWithLifecycle()
    VaultScreen(
        state = state,
        showLockAction = false,
        onLockApp = onLockApp,
        onSearchChange = dialerViewModel::setVaultSearchQuery,
        onFilterChange = dialerViewModel::setVaultFilter,
        onTogglePlay = dialerViewModel::togglePlayRecording,
        onToggleBookmark = dialerViewModel::toggleBookmark,
        onDeleteEntry = dialerViewModel::deleteRecording,
        onOpenSettings = onNavigateToSettings ?: onOpenSettings,
        modifier = modifier,
        onOpenSetupGuide = onOpenSetupGuide,
    )
}
