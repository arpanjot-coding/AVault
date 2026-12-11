/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.onboarding.OnboardingStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed class ScreenState {
    object Loading : ScreenState()
    object Permissions : ScreenState()
    object Dashboard : ScreenState()
}

/**
 * Top-level onboarding and navigation router state machine for AVault Dialer (:app).
 */
class AppNavigationViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val preferences = AppPreferences.getInstance(appContext)

    private val _screenState = MutableStateFlow<ScreenState>(ScreenState.Loading)
    val screenState: StateFlow<ScreenState> = _screenState.asStateFlow()

    init {
        refreshNavigationState()
    }

    fun refreshNavigationState() {
        val status = OnboardingStatus.check(appContext)
        _screenState.value = if (!status.shouldBypassSetup) {
            ScreenState.Permissions
        } else {
            ScreenState.Dashboard
        }
    }

    fun onPrivacyAccepted() {
        preferences.acceptDisclaimerAndStartSetup()
    }

    fun onPermissionsCompleted() {
        if (OnboardingStatus.check(appContext).minimumSetupMet) {
            preferences.completeSetup()
        }
        refreshNavigationState()
    }
}
