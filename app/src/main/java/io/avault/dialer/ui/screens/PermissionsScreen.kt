/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.ui.screens

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.avault.dialer.R
import io.avault.dialer.onboarding.HelperSetupState
import io.avault.dialer.onboarding.OnboardingStatus
import io.avault.dialer.system.AppLanguageResolver
import io.avault.dialer.system.openGithub
import io.avault.dialer.system.isInstalledFromGooglePlay
import io.avault.dialer.system.openHelperDownloadGuide
import io.avault.dialer.system.openHumnodPrivacy
import io.avault.dialer.system.openHumnodProduct
import io.avault.dialer.system.openHumnodTerms
import io.avault.dialer.system.permissions.AccessGroup
import io.avault.dialer.system.permissions.PermissionChecks
import io.avault.dialer.system.permissions.rememberPermissionRequests
import io.avault.dialer.ui.viewmodels.PermissionsViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PermissionsScreen(
    onContinue: () -> Unit,
    onRequestDialerRole: () -> Unit,
    modifier: Modifier = Modifier,
    startAtCompanionStep: Boolean = false,
    onBack: (() -> Unit)? = null,
    onPrivacyAccepted: () -> Unit = {},
    viewModel: PermissionsViewModel = viewModel(),
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val status by viewModel.onboardingStatus.collectAsStateWithLifecycle()
    val installedFromGooglePlay = remember(context) { context.isInstalledFromGooglePlay() }
    val errorMsg by viewModel.errorMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val allowMicFirstMsg = stringResource(R.string.onboarding_allow_mic_first)

    var currentStep by rememberSaveable(startAtCompanionStep) {
        // This activity-scoped view model can outlive a previous visit to the guide.
        mutableIntStateOf(OnboardingStatus.check(context).initialStep(startAtCompanionStep))
    }
    LaunchedEffect(status.canConfigureRecording, currentStep) {
        if (currentStep == 2 && !status.canConfigureRecording &&
            !OnboardingStatus.check(context).canConfigureRecording
        ) currentStep = 1
    }
    var showLanguagePicker by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = currentStep > 0 && !startAtCompanionStep) {
        currentStep = (currentStep - 1).coerceAtLeast(0)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Periodically refresh while sitting on the Helper Companion step so installation & activation auto-confirm.
    LaunchedEffect(currentStep, lifecycleOwner) {
        if (currentStep == 2) {
            lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    viewModel.refreshStatus()
                    delay(2_000L)
                }
            }
        }
    }

    LaunchedEffect(errorMsg) {
        val msg = errorMsg ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearError()
    }

    val requests = rememberPermissionRequests { viewModel.refreshStatus() }

    val resolvedAutoLanguage = remember(configuration) {
        AppLanguageResolver.resolveCurrentDeviceLanguage()
    }
    val currentLanguageTag = remember(configuration) {
        val appLocales = AppCompatDelegate.getApplicationLocales()
        if (appLocales.isEmpty) "" else appLocales[0]?.let { AppLanguageResolver.matchLocale(it)?.bcp47Tag } ?: ""
    }
    val currentLanguageName = remember(currentLanguageTag, resolvedAutoLanguage) {
        if (currentLanguageTag.isEmpty()) {
            resolvedAutoLanguage.language.nativeDisplayName
        } else {
            AppLanguageResolver.SUPPORTED_LANGUAGES.firstOrNull {
                it.bcp47Tag == currentLanguageTag
            }?.nativeDisplayName ?: resolvedAutoLanguage.language.nativeDisplayName
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                // Header with Stepper Pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (currentStep > 0 || onBack != null) {
                        IconButton(
                            onClick = {
                                if (onBack != null && (currentStep == 0 || startAtCompanionStep)) {
                                    onBack()
                                } else {
                                    currentStep = (currentStep - 1).coerceAtLeast(0)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.a11y_back),
                            )
                        }
                    }

                    OnboardingStepperBar(
                        currentStep = currentStep,
                        onSelectStep = { targetStep ->
                            when {
                                targetStep <= currentStep -> currentStep = targetStep
                                targetStep == 1 && status.disclaimerAccepted -> currentStep = 1
                                targetStep >= 2 && status.canConfigureRecording -> currentStep = 2
                                targetStep >= 2 && status.disclaimerAccepted -> {
                                    currentStep = 1
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(allowMicFirstMsg)
                                    }
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                AnimatedContent(
                    targetState = currentStep,
                    label = "OnboardingWizardStep",
                    modifier = Modifier.weight(1f),
                ) { step ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        when (step) {
                            0 -> WelcomeOpenSourceStep(
                                currentLanguageName = currentLanguageName,
                                onOpenLanguagePicker = { showLanguagePicker = true },
                                onInspectSource = { context.openGithub() },
                                onOpenPrivacy = { context.openHumnodPrivacy() },
                                onOpenTerms = { context.openHumnodTerms() },
                            )

                            1 -> PermissionsStep(
                                status = status,
                                onRequestDialerRole = onRequestDialerRole,
                                needsSettings = requests::needsSettings,
                                onRequestMicrophone = { requests.request(AccessGroup.MICROPHONE) },
                                onRequestCallLog = {
                                    if (PermissionChecks.isDefaultDialer(context)) requests.request(AccessGroup.PHONE_SETUP)
                                    else onRequestDialerRole()
                                },
                                onRequestContacts = { requests.request(AccessGroup.CONTACTS) },
                                onRequestNotifications = { requests.request(AccessGroup.NOTIFICATIONS) },
                                onRequestBattery = { viewModel.openBatteryOptimization() },
                            )

                            else -> CompanionHelperStep(
                                status = status,
                                installedFromGooglePlay = installedFromGooglePlay,
                                onDownloadHelper = { context.openHelperDownloadGuide() },
                                onOpenHelper = { viewModel.openHelperIfInstalled() },
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                // Bottom Wizard Action Bar
                Spacer(modifier = Modifier.height(8.dp))
                when (currentStep) {
                    0 -> {
                        Button(
                            onClick = {
                                if (!startAtCompanionStep && !status.disclaimerAccepted) onPrivacyAccepted()
                                viewModel.refreshStatus()
                                currentStep = 1
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp),
                            shape = RoundedCornerShape(18.dp),
                        ) {
                            Text(
                                text = stringResource(
                                    if (status.disclaimerAccepted) R.string.general_continue
                                    else R.string.setup_accept_continue
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f, fill = false),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                        }
                    }

                    1 -> {
                        Button(
                            onClick = {
                                if (status.canConfigureRecording) currentStep = 2 else onContinue()
                            },
                            enabled = status.minimumSetupMet,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp),
                            shape = RoundedCornerShape(18.dp),
                        ) {
                            Text(
                                text = stringResource(
                                    when {
                                        status.canConfigureRecording -> R.string.onboarding_btn_next_companion
                                        startAtCompanionStep -> R.string.setup_done
                                        else -> R.string.setup_continue_without_recording
                                    }
                                ),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }

                    else -> {
                        val readyLabel = if (startAtCompanionStep) {
                            stringResource(R.string.setup_done)
                        } else if (status.canConfigureRecording && status.isHelperConnected) {
                            stringResource(R.string.onboarding_btn_finish_ready)
                        } else {
                            stringResource(R.string.permissions_skip_dialer)
                        }
                        Button(
                            onClick = onContinue,
                            enabled = status.minimumSetupMet,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp),
                            shape = RoundedCornerShape(18.dp),
                        ) {
                            Text(
                                text = readyLabel,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLanguagePicker) {
        val systemLabel = "${stringResource(R.string.settings_language_system)} (${resolvedAutoLanguage.language.nativeDisplayName})"
        AlertDialog(
            onDismissRequest = { showLanguagePicker = false },
            modifier = Modifier.safeDrawingPadding(),
            title = { Text(stringResource(R.string.settings_language)) },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                ) {
                    item(key = "lang_system") {
                        LanguageChoiceRow(
                            label = systemLabel,
                            selected = currentLanguageTag.isEmpty(),
                            onClick = {
                                AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
                                showLanguagePicker = false
                            },
                        )
                    }
                    items(
                        items = AppLanguageResolver.SUPPORTED_LANGUAGES,
                        key = { it.bcp47Tag },
                    ) { lang ->
                        LanguageChoiceRow(
                            label = lang.nativeDisplayName,
                            selected = currentLanguageTag == lang.bcp47Tag,
                            onClick = {
                                AppCompatDelegate.setApplicationLocales(
                                    LocaleListCompat.forLanguageTags(lang.bcp47Tag)
                                )
                                showLanguagePicker = false
                            },
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguagePicker = false }) {
                    Text(stringResource(R.string.general_close))
                }
            },
        )
    }
}

@Composable
private fun LanguageChoiceRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Composable
private fun OnboardingStepperBar(
    currentStep: Int,
    onSelectStep: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val labels = listOf(
        stringResource(R.string.onboarding_step_privacy),
        stringResource(R.string.onboarding_step_access),
        stringResource(R.string.onboarding_step_helper),
    )

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        labels.forEachIndexed { idx, label ->
            val selected = currentStep == idx
            val containerColor = when {
                selected -> MaterialTheme.colorScheme.primaryContainer
                idx < currentStep -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                else -> MaterialTheme.colorScheme.surface
            }
            val textColor = when {
                selected -> MaterialTheme.colorScheme.onPrimaryContainer
                idx < currentStep -> MaterialTheme.colorScheme.onSecondaryContainer
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = containerColor,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .semantics { this.selected = currentStep == idx }
                    .clickable(role = Role.Tab) { onSelectStep(idx) },
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = textColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun WelcomeOpenSourceStep(
    currentLanguageName: String,
    onOpenLanguagePicker: () -> Unit,
    onInspectSource: () -> Unit,
    onOpenPrivacy: () -> Unit = {},
    onOpenTerms: () -> Unit = {},
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val compact = LocalWindowInfo.current.containerSize.height / density.density < 740f ||
        density.fontScale >= 1.3f
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_avault_logo),
            contentDescription = null,
            modifier = Modifier.size(if (compact) 56.dp else 72.dp),
        )
        Text(
            text = stringResource(R.string.onboarding_welcome_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.setup_welcome_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        FlowRow(horizontalArrangement = Arrangement.Center) {
            TextButton(onClick = onOpenPrivacy) {
                Text(
                    text = stringResource(R.string.settings_privacy_policy),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            TextButton(onClick = onOpenTerms) {
                Text(
                    text = stringResource(R.string.settings_terms_conditions),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Language,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = stringResource(R.string.onboarding_lang_label, currentLanguageName),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                )
                FilledTonalButton(
                    onClick = onOpenLanguagePicker,
                    shape = RoundedCornerShape(999.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_lang_change),
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ReassuranceItem(
                    icon = Icons.Rounded.Mic,
                    title = stringResource(R.string.setup_consent_title),
                    subtitle = stringResource(R.string.setup_consent_body),
                )
                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                ReassuranceItem(
                    icon = Icons.Rounded.Lock,
                    title = stringResource(R.string.setup_storage_title),
                    subtitle = stringResource(R.string.setup_storage_notice),
                )
            }
        }

        TextButton(onClick = { context.openHumnodProduct() }) {
            Image(
                painter = painterResource(R.drawable.ic_humnod_logo),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text("HumNod", fontWeight = FontWeight.SemiBold)
        }

        OutlinedButton(
            onClick = onInspectSource,
            shape = RoundedCornerShape(999.dp),
        ) {
            Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.onboarding_btn_inspect_code))
        }
    }
}

@Composable
private fun ReassuranceItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PermissionsStep(
    status: OnboardingStatus,
    onRequestDialerRole: () -> Unit,
    needsSettings: (AccessGroup) -> Boolean,
    onRequestMicrophone: () -> Unit,
    onRequestCallLog: () -> Unit,
    onRequestContacts: () -> Unit,
    onRequestNotifications: () -> Unit,
    onRequestBattery: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.permissions_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = stringResource(R.string.setup_access_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                PermissionRowItem(
                    icon = Icons.Rounded.Phone,
                    title = stringResource(R.string.permission_dialer_role_label),
                    description = stringResource(R.string.permission_dialer_role_description),
                    granted = status.isDefaultDialer,
                    actionLabel = stringResource(R.string.permission_dialer_role_action),
                    onAction = onRequestDialerRole,
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                if (status.isDefaultDialer) {
                    PermissionRowItem(
                        icon = Icons.Rounded.History,
                        title = stringResource(R.string.permission_call_log_label),
                        description = stringResource(R.string.permission_call_log_description),
                        granted = status.callLogGranted && status.callPhoneGranted,
                        actionLabel = stringResource(
                            if (needsSettings(AccessGroup.PHONE_SETUP)) R.string.setup_open_settings else R.string.permissions_grant_access
                        ),
                        onAction = onRequestCallLog,
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                }
                PermissionRowItem(
                    icon = Icons.Rounded.Mic,
                    title = stringResource(R.string.permission_microphone_label),
                    description = stringResource(R.string.setup_mic_needed),
                    granted = status.recordAudioGranted,
                    actionLabel = stringResource(
                        if (needsSettings(AccessGroup.MICROPHONE)) R.string.setup_open_settings else R.string.permissions_grant_access
                    ),
                    onAction = onRequestMicrophone,
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                PermissionRowItem(
                    icon = Icons.Rounded.Contacts,
                    title = stringResource(R.string.permission_contacts_label),
                    description = stringResource(R.string.permission_contacts_description),
                    granted = status.contactsGranted && status.writeContactsGranted,
                    actionLabel = stringResource(
                        if (needsSettings(AccessGroup.CONTACTS)) R.string.setup_open_settings else R.string.permissions_grant_access
                    ),
                    onAction = onRequestContacts,
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    PermissionRowItem(
                        icon = Icons.Rounded.Notifications,
                        title = stringResource(R.string.permission_notifications_label),
                        description = stringResource(R.string.permission_notifications_description),
                        granted = status.notificationsGranted,
                        actionLabel = stringResource(
                            if (needsSettings(AccessGroup.NOTIFICATIONS)) R.string.setup_open_settings else R.string.permissions_grant_access
                        ),
                        onAction = onRequestNotifications,
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                PermissionRowItem(
                    icon = Icons.Rounded.BatteryChargingFull,
                    title = stringResource(R.string.permission_battery_label),
                    description = stringResource(R.string.permission_battery_description),
                    granted = status.batteryExempted,
                    actionLabel = stringResource(R.string.permissions_grant_access),
                    onAction = onRequestBattery,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PermissionRowItem(
    icon: ImageVector,
    title: String,
    description: String,
    granted: Boolean,
    actionLabel: String,
    onAction: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (granted) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (granted) Icons.Rounded.CheckCircle else icon,
                    contentDescription = null,
                    tint = if (granted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }

            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                if (granted) {
                    Text(
                        text = stringResource(R.string.permissions_status_granted),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 52.dp),
        )

        if (!granted) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                FilledTonalButton(
                    onClick = onAction,
                    shape = RoundedCornerShape(999.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(actionLabel, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun CompanionHelperStep(
    status: OnboardingStatus,
    installedFromGooglePlay: Boolean,
    onDownloadHelper: () -> Unit,
    onOpenHelper: () -> Unit,
) {
    val setupState = HelperSetupState.resolve(
        helperInstalled = status.helperInstalled,
        helperConnected = status.isHelperConnected,
        installedFromGooglePlay = installedFromGooglePlay,
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Matching AVault + Companion Helper Brand Pairing Visual
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_avault_logo),
                        contentDescription = null,
                        modifier = Modifier.size(60.dp),
                    )
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                if (status.isHelperConnected) MaterialTheme.colorScheme.secondaryContainer
                                else MaterialTheme.colorScheme.primaryContainer
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (status.isHelperConnected) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = if (status.isHelperConnected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Image(
                        painter = painterResource(id = R.drawable.ic_helper_logo),
                        contentDescription = null,
                        modifier = Modifier.size(60.dp),
                    )
                }

                Text(
                    text = stringResource(R.string.onboarding_helper_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                if (setupState != HelperSetupState.GOOGLE_PLAY) {
                    Text(
                        text = stringResource(R.string.onboarding_helper_why_safe),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val message = when (setupState) {
                    HelperSetupState.CONNECTED -> R.string.onboarding_helper_connected
                    HelperSetupState.GOOGLE_PLAY -> R.string.onboarding_helper_play_build
                    HelperSetupState.CONNECT -> R.string.onboarding_helper_step2_body
                    HelperSetupState.DOWNLOAD -> R.string.onboarding_helper_step1_body
                }
                Text(
                    text = stringResource(message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (setupState == HelperSetupState.CONNECT || setupState == HelperSetupState.DOWNLOAD) {
                    val installed = setupState == HelperSetupState.CONNECT
                    FilledTonalButton(
                        onClick = if (installed) onOpenHelper else onDownloadHelper,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = if (installed) Icons.AutoMirrored.Rounded.OpenInNew else Icons.Rounded.Download,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(if (installed) R.string.settings_open_helper else R.string.onboarding_helper_cta_install))
                    }
                }
            }
        }
    }
}
