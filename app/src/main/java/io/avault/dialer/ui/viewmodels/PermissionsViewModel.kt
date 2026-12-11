/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.ui.viewmodels

import android.app.Application
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.avault.dialer.R
import io.avault.dialer.onboarding.OnboardingStatus
import io.avault.dialer.services.recording.backend.HelperCaptureBackend
import io.avault.dialer.system.openAVaultHelperApp
import io.avault.dialer.system.openBatteryOptimizationSettings
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PermissionsViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext

    private val _onboardingStatus = MutableStateFlow(OnboardingStatus.check(appContext))
    val onboardingStatus: StateFlow<OnboardingStatus> = _onboardingStatus.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private var helperRefresh: Job? = null

    fun refreshStatus() {
        // Android permission results must not wait on a remote Helper connection.
        _onboardingStatus.value = OnboardingStatus.check(appContext)
        if (helperRefresh?.isActive == true) return
        helperRefresh = viewModelScope.launch {
            HelperCaptureBackend.getInstance(appContext).refreshStatus()
            _onboardingStatus.value = OnboardingStatus.check(appContext)
        }
    }

    fun openBatteryOptimization() {
        appContext.openBatteryOptimizationSettings()
    }

    fun openHelperIfInstalled() {
        if (!appContext.openAVaultHelperApp()) {
            _errorMessage.value = ContextCompat.getContextForLanguage(appContext)
                .getString(R.string.helper_not_installed_hint)
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
