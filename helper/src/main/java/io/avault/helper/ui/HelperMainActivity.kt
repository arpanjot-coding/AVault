/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.ui

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import io.avault.core.AVaultLinks
import io.avault.helper.BuildConfig
import io.avault.helper.R
import io.avault.helper.bootstrap.DialerAvailability
import io.avault.helper.bootstrap.EngineFailureReason
import io.avault.helper.bootstrap.LocalNetworkPermission
import io.avault.helper.bootstrap.toMessageRes
import io.avault.helper.ipc.HelperBridgeService
import kotlinx.coroutines.delay

class HelperMainActivity : AppCompatActivity() {

    private val viewModel: HelperViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            HelperTheme {
                HelperGuidedScreen(viewModel = viewModel, activity = this)
            }
        }
    }
}

private enum class GuideExampleKind {
    STEP1,
    WIFI,
    WIRELESS_DEBUG,
    PAIR_CODE,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HelperGuidedScreen(
    viewModel: HelperViewModel,
    activity: Activity,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val dialerConnected by HelperBridgeService.dialerConnected.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollState = rememberScrollState()

    var pairingCode by remember { mutableStateOf("") }
    var showManualCodeSheet by rememberSaveable { mutableStateOf(false) }
    var activeExampleKind by rememberSaveable { mutableStateOf<GuideExampleKind?>(null) }
    val computerCommand by viewModel.computerSetup.command.collectAsStateWithLifecycle()
    var openSettingsForNotifications by rememberSaveable { mutableStateOf(false) }
    var openSettingsForLocalNetwork by rememberSaveable { mutableStateOf(false) }

    var repairing by rememberSaveable { mutableStateOf(false) }
    val checks = state.setupChecks
    val checkingSetup = !state.setupChecksLoaded && !state.isReady
    val stage = if (repairing) {
        HelperSetupStageResolver.resolve(checks.copy(pairedOnce = false), state.isReady)
    } else {
        state.stage
    }

    val networkStep = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN) 1 else 0
    val leavePairingRetry = {
        viewModel.clearSetupFailure()
        repairing = false
    }
    BackHandler(enabled = repairing && activeExampleKind == null && !showManualCodeSheet &&
        computerCommand == null && !state.operation.isBusy,
        onBack = leavePairingRetry,
    )

    // Refresh setup checks and dialer install status when returning from Android Settings.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.computerSetup.ensureFresh()
                viewModel.refreshSetupChecks()
                viewModel.refreshTrustedDialerPackage()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Poll setup state only while foregrounded (STARTED) and still walking through setup.
    LaunchedEffect(lifecycleOwner, state.isReady) {
        if (!state.isReady) {
            lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    delay(1_500L)
                    viewModel.refreshSetupChecks()
                }
            }
        }
    }

    // Never cancel discovery while a user-initiated pairing/connect operation is in flight.
    LaunchedEffect(stage, state.operation.isBusy) {
        if (!state.operation.isBusy &&
            !HelperSetupStageResolver.shouldRunDiscovery(stage, userInitiatedPairingOrConnect = false)
        ) {
            viewModel.stopDiscovery()
        }
    }

    var previousStage by rememberSaveable { mutableStateOf<HelperSetupStage?>(null) }
    LaunchedEffect(stage, checkingSetup) {
        if (checkingSetup) return@LaunchedEffect
        if (previousStage != null && previousStage != stage) {
            activeExampleKind = null
            scrollState.scrollTo(0)
        }
        previousStage = stage
        if (stage == HelperSetupStage.CONNECTED) {
            repairing = false
            viewModel.computerSetup.dismiss()
        }
    }

    LaunchedEffect(stage, checkingSetup, state.operation.isBusy) {
        if (!checkingSetup && stage != HelperSetupStage.STEP2_D_PAIR_WITH_CODE && !state.operation.isBusy) {
            showManualCodeSheet = false
            pairingCode = ""
        }
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.stopDiscovery() }
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeSnackbar(msg)
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        openSettingsForNotifications = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !granted && !ActivityCompat.shouldShowRequestPermissionRationale(
            activity, Manifest.permission.POST_NOTIFICATIONS,
            )
        viewModel.refreshSetupChecks()
    }

    val canRequestNotificationPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(activity, Manifest.permission.POST_NOTIFICATIONS) !=
        PackageManager.PERMISSION_GRANTED &&
        !openSettingsForNotifications

    val networkPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        openSettingsForLocalNetwork = !granted && !ActivityCompat.shouldShowRequestPermissionRationale(
            activity, LocalNetworkPermission.NAME,
        )
        viewModel.refreshSetupChecks()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            PinnedCompactTopBar(
                showProgress = !checkingSetup && !state.isReady,
                stage = stage,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (checkingSetup) {
                    Text(
                        text = stringResource(R.string.helper_checking_setup),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(vertical = 16.dp).semantics {
                            liveRegion = LiveRegionMode.Polite
                        },
                    )
                } else if (stage == HelperSetupStage.CONNECTED) {
                    RunningHelperCard(
                        dialerAvailability = state.dialerAvailability,
                        dialerConnected = dialerConnected,
                        onOpenAVault = viewModel::openAVaultDialer,
                        onGetAVault = { viewModel.openWebsite(activity, AVaultLinks.PRODUCT) },
                        onStopHelper = viewModel::stopEngine,
                    )
                } else {
                    when (stage) {
                        HelperSetupStage.STEP1_UNLOCK_DEV_OPTIONS -> SetupStepCard(
                            progress = stringResource(R.string.helper_main_step_format, 1),
                            title = stringResource(R.string.helper_step1_title),
                        ) {
                            StepInstruction(R.string.helper_step1_b2)
                            StepInstruction(R.string.helper_step1_b3)
                            PrimaryStepButton(
                                text = stringResource(R.string.helper_step1_cta),
                                onClick = { viewModel.openAboutDeviceSettings(activity) },
                            )
                            ShowExampleButton { activeExampleKind = GuideExampleKind.STEP1 }
                        }

                        HelperSetupStage.STEP2_A_TURN_ON_WIFI -> SetupStepCard(
                            progress = stringResource(R.string.helper_substep_format, 2, 1),
                            title = stringResource(R.string.helper_wifi_title),
                        ) {
                            StepInstruction(R.string.helper_wifi_b2)
                            PrimaryStepButton(
                                text = stringResource(R.string.helper_wifi_cta),
                                onClick = { viewModel.openWifiSettings(activity) },
                            )
                            ShowExampleButton { activeExampleKind = GuideExampleKind.WIFI }
                        }

                        HelperSetupStage.STEP2_ALLOW_LOCAL_NETWORK -> SetupStepCard(
                            progress = stringResource(R.string.helper_substep_format, 2, 2),
                            title = stringResource(R.string.helper_network_title),
                        ) {
                            StepInstruction(R.string.helper_network_desc)
                            PrimaryStepButton(
                                text = stringResource(
                                    if (openSettingsForLocalNetwork) R.string.helper_network_settings_cta
                                    else R.string.helper_network_cta,
                                ),
                                onClick = {
                                    if (openSettingsForLocalNetwork) viewModel.openAppSettings(activity)
                                    else networkPermissionLauncher.launch(LocalNetworkPermission.NAME)
                                },
                            )
                        }

                        HelperSetupStage.STEP2_C_ENABLE_WIRELESS_DEBUG -> SetupStepCard(
                            progress = stringResource(R.string.helper_substep_format, 2, 2 + networkStep),
                            title = stringResource(R.string.helper_wireless_title),
                        ) {
                            StepInstruction(R.string.helper_wireless_b2)
                            PrimaryStepButton(
                                text = stringResource(R.string.helper_wireless_cta),
                                onClick = { viewModel.openDeveloperOptions(activity) },
                            )
                            ShowExampleButton { activeExampleKind = GuideExampleKind.WIRELESS_DEBUG }
                        }

                        HelperSetupStage.STEP2_D_PAIR_WITH_CODE -> SetupStepCard(
                            progress = stringResource(R.string.helper_substep_format, 2, 3 + networkStep),
                            title = stringResource(R.string.helper_pair_title),
                        ) {
                            StepInstruction(R.string.helper_pair_b2)
                            StepInstruction(
                                if (checks.notificationsGranted) R.string.helper_pair_b3
                                else R.string.helper_pair_manual_help,
                            )
                            if (!showManualCodeSheet) {
                                state.operation.failureReason?.let { ErrorBanner(reason = it) }
                            }
                            when {
                                state.operation.isBusy -> PrimaryStepButton(
                                    text = stringResource(R.string.pairing_in_progress_title),
                                    onClick = {},
                                    enabled = false,
                                    busy = true,
                                )
                                checks.notificationsGranted -> PrimaryStepButton(
                                    text = stringResource(R.string.helper_pair_cta),
                                    onClick = { viewModel.startPairingStepWithNotification(activity) },
                                )
                                else -> PrimaryStepButton(
                                    text = stringResource(R.string.helper_pair_manual_show),
                                    onClick = { showManualCodeSheet = true },
                                )
                            }
                            ShowExampleButton(enabled = !state.operation.isBusy) {
                                activeExampleKind = GuideExampleKind.PAIR_CODE
                            }
                            if (checks.notificationsGranted) {
                                TextButton(
                                    onClick = { showManualCodeSheet = true },
                                    enabled = !state.operation.isBusy,
                                ) {
                                    Text(stringResource(R.string.helper_pair_manual_show))
                                }
                            } else {
                                TextButton(
                                    onClick = {
                                        if (canRequestNotificationPermission) {
                                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            viewModel.openNotificationSettings(activity)
                                        }
                                    },
                                    enabled = !state.operation.isBusy,
                                ) {
                                    Text(
                                        stringResource(
                                            if (canRequestNotificationPermission) R.string.helper_notif_cta
                                            else R.string.helper_notification_settings_cta,
                                        ),
                                    )
                                }
                            }
                        }

                        HelperSetupStage.STEP3_CONNECT_ENGINE -> SetupStepCard(
                            progress = stringResource(R.string.helper_main_step_format, 3),
                            title = stringResource(
                                if (checks.wirelessDebuggingEnabled) R.string.helper_start_title
                                else R.string.helper_wireless_title,
                            ),
                        ) {
                            if (!checks.wirelessDebuggingEnabled) {
                                StepInstruction(R.string.helper_start_need_wifi_switch)
                                PrimaryStepButton(
                                    text = stringResource(R.string.helper_wireless_cta),
                                    onClick = { viewModel.openDeveloperOptions(activity) },
                                )
                                ShowExampleButton { activeExampleKind = GuideExampleKind.WIRELESS_DEBUG }
                            } else {
                                StepInstruction(R.string.helper_start_desc)
                                val failure = state.operation.failureReason
                                failure?.let { ErrorBanner(reason = it) }
                                PrimaryStepButton(
                                    text = stringResource(
                                        if (state.operation.isBusy) R.string.helper_start_busy
                                        else R.string.helper_start_cta,
                                    ),
                                    onClick = viewModel::connectSimple,
                                    enabled = !state.operation.isBusy,
                                    busy = state.operation.isBusy,
                                )
                                if (failure != null && !state.operation.isBusy) {
                                    TextButton(onClick = {
                                        viewModel.clearSetupFailure()
                                        repairing = true
                                    }) {
                                        Text(stringResource(R.string.helper_pair_again))
                                    }
                                }
                            }
                        }

                        HelperSetupStage.CONNECTED -> Unit
                    }

                    if (repairing) {
                        TextButton(onClick = leavePairingRetry, enabled = !state.operation.isBusy) {
                            Text(stringResource(R.string.helper_guide_back))
                        }
                    }

                    TextButton(
                        enabled = !state.operation.isBusy,
                        onClick = viewModel.computerSetup::open,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .defaultMinSize(minHeight = 48.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.helper_computer_btn),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }

                if (!checkingSetup) {
                    CompanionOptionsCard(
                        connected = state.isReady,
                        autoStartOnBoot = state.autoStartOnBoot,
                        voipDetectionEnabled = state.voipDetectionEnabled,
                        automaticAppCalls = state.automaticAppCalls,
                        onAutomaticAppCallsChange = viewModel::setAutomaticAppCalls,
                        appCallNotificationAccess = checks.appCallNotificationAccess.takeIf { state.setupChecksLoaded },
                        onAutoStartChange = viewModel::setAutoStartOnBoot,
                        onVoipDetectionChange = viewModel::setVoipDetectionEnabled,
                        onOpenAppCallNotificationSettings = {
                            viewModel.openAppCallNotificationAccess(activity)
                        },
                    )
                }

                HelperFooter(
                    onOpen = { url -> viewModel.openWebsite(activity, url) },
                )
            }
        }
    }

    activeExampleKind?.let { kind ->
        GuideExampleSheet(
            kind = kind,
            pairingNotificationsAvailable = checks.notificationsGranted,
            onDismiss = { activeExampleKind = null },
            onGotItOpenSettings = {
                activeExampleKind = null
                when (kind) {
                    GuideExampleKind.STEP1 -> viewModel.openAboutDeviceSettings(activity)
                    GuideExampleKind.WIFI -> viewModel.openWifiSettings(activity)
                    GuideExampleKind.WIRELESS_DEBUG -> viewModel.openDeveloperOptions(activity)
                    GuideExampleKind.PAIR_CODE -> {
                        if (checks.notificationsGranted) viewModel.startPairingStepWithNotification(activity)
                        else showManualCodeSheet = true
                    }
                }
            },
        )
    }

    if (showManualCodeSheet) {
        ManualPairingCodeSheet(
            pairingCode = pairingCode,
            onCodeChange = { next ->
                val digits = next.mapNotNull { it.digitToIntOrNull() }.joinToString("")
                if (digits.length <= 6 && digits != pairingCode) {
                    pairingCode = digits
                    if (state.operation.failureReason != null) viewModel.clearSetupFailure()
                }
            },
            isBusy = state.operation.isBusy,
            failureReason = state.operation.failureReason,
            onSubmit = { viewModel.pairAndStartSimple(pairingCode) },
            onOpenDeveloperOptions = { viewModel.openDeveloperOptions(activity) },
            onDismiss = {
                showManualCodeSheet = false
                pairingCode = ""
            },
        )
    }

    computerCommand?.let { command ->
        ComputerSetupHelpDialog(
            command = command.text,
            feedback = command.feedback,
            onCopy = viewModel::copyComputerSetupCommand,
            onRefresh = viewModel.computerSetup::open,
            onDismiss = viewModel.computerSetup::dismiss,
        )
    }
}

@Composable
private fun HelperFooter(onOpen: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        TextButton(onClick = { onOpen(AVaultLinks.HELPER) }) {
            Image(
                painter = painterResource(R.drawable.ic_humnod_logo),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text("HumNod", fontWeight = FontWeight.SemiBold)
        }
        FlowRow(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = { onOpen(AVaultLinks.PRIVACY) }) {
                Text(stringResource(R.string.helper_privacy_policy))
            }
            TextButton(onClick = { onOpen(AVaultLinks.TERMS) }) {
                Text(stringResource(R.string.helper_terms_conditions))
            }
        }
        Text(
            text = stringResource(R.string.helper_footer_version, BuildConfig.VERSION_NAME),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun PinnedCompactTopBar(
    showProgress: Boolean,
    stage: HelperSetupStage,
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().statusBarsPadding(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CompactBrandHeader()
                if (showProgress) {
                    SetupProgress(stage = stage)
                }
            }
        }
    }
}

@Composable
private fun CompactBrandHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_helper_logo),
            contentDescription = null,
            modifier = Modifier.size(30.dp),
        )
        Text(
            text = stringResource(R.string.helper_app_name),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
    }
}

@Composable
private fun SetupProgress(stage: HelperSetupStage) {
    val activeStep = when (stage) {
        HelperSetupStage.STEP1_UNLOCK_DEV_OPTIONS -> 1
        HelperSetupStage.STEP2_A_TURN_ON_WIFI,
        HelperSetupStage.STEP2_ALLOW_LOCAL_NETWORK,
        HelperSetupStage.STEP2_C_ENABLE_WIRELESS_DEBUG,
        HelperSetupStage.STEP2_D_PAIR_WITH_CODE -> 2
        HelperSetupStage.STEP3_CONNECT_ENGINE,
        HelperSetupStage.CONNECTED -> 3
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        for (step in 1..3) {
            val color = if (step <= activeStep) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surfaceVariant
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(3.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color),
            )
        }
    }
}

@Composable
private fun SetupStepCard(
    progress: String,
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(
                modifier = Modifier.semantics(mergeDescendants = true) {
                    heading()
                    liveRegion = LiveRegionMode.Polite
                },
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(progress, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            content()
        }
    }
}

@Composable
private fun StepInstruction(@StringRes resource: Int) {
    Text(
        text = stringResource(resource),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
private fun PrimaryStepButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    busy: Boolean = false,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        if (busy) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text = text, textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ShowExampleButton(enabled: Boolean = true, onClick: () -> Unit) {
    TextButton(onClick = onClick, enabled = enabled) {
        Text(stringResource(R.string.helper_show_example))
    }
}

@Composable
private fun ErrorBanner(reason: EngineFailureReason) {
    Surface(
        modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
    ) {
        Text(
            text = stringResource(reason.toMessageRes()),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(12.dp),
        )
    }
}

private data class GuideExample(
    @StringRes val instruction: Int,
    @DrawableRes val screenshot: Int? = null,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GuideExampleSheet(
    kind: GuideExampleKind,
    pairingNotificationsAvailable: Boolean,
    onDismiss: () -> Unit,
    onGotItOpenSettings: () -> Unit,
) {
    val examples = when (kind) {
        GuideExampleKind.STEP1 -> listOf(
            GuideExample(R.string.helper_guide_step1_cap1, R.drawable.guide_step1_software_info),
            GuideExample(R.string.helper_guide_step1_cap2, R.drawable.guide_step1_build_number),
        )
        GuideExampleKind.WIFI -> listOf(
            GuideExample(R.string.helper_guide_wifi_cap, R.drawable.guide_step2_wifi),
        )
        GuideExampleKind.WIRELESS_DEBUG -> listOf(
            GuideExample(R.string.helper_guide_wireless_cap, R.drawable.guide_step2_wireless_switch),
        )
        GuideExampleKind.PAIR_CODE -> listOf(
            GuideExample(R.string.helper_guide_pair_cap1, R.drawable.guide_step2_pair_code_btn),
            GuideExample(
                if (pairingNotificationsAvailable) R.string.helper_guide_pair_cap3
                else R.string.helper_pair_manual_help,
            ),
        )
    }
    val actionLabel = when (kind) {
        GuideExampleKind.STEP1 -> R.string.helper_step1_cta
        GuideExampleKind.WIFI -> R.string.helper_wifi_cta
        GuideExampleKind.WIRELESS_DEBUG -> R.string.helper_wireless_cta
        GuideExampleKind.PAIR_CODE ->
            if (pairingNotificationsAvailable) R.string.helper_pair_cta else R.string.helper_pair_manual_show
    }
    var page by rememberSaveable(kind) { mutableIntStateOf(0) }
    val example = examples[page]
    val guideScroll = key(page) { rememberScrollState() }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(guideScroll)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.helper_guide_sheet_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.helper_close),
                    )
                }
            }

            if (examples.size > 1) {
                Text(
                    text = stringResource(R.string.helper_guide_position, page + 1, examples.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = stringResource(example.instruction),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
            example.screenshot?.let { resId ->
                Text(
                    text = stringResource(R.string.helper_guide_screenshot),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Image(
                        painter = painterResource(resId),
                        contentDescription = null,
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            if (page < examples.lastIndex) {
                PrimaryStepButton(
                    text = stringResource(R.string.helper_guide_next),
                    onClick = {
                        page = (page + 1).coerceAtMost(examples.lastIndex)
                    },
                )
            } else {
                PrimaryStepButton(
                    text = stringResource(actionLabel),
                    onClick = onGotItOpenSettings,
                )
            }
            if (page > 0) {
                TextButton(onClick = {
                    page = (page - 1).coerceAtLeast(0)
                }) {
                    Text(stringResource(R.string.helper_guide_back))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ManualPairingCodeSheet(
    pairingCode: String,
    onCodeChange: (String) -> Unit,
    isBusy: Boolean,
    failureReason: EngineFailureReason?,
    onSubmit: () -> Unit,
    onOpenDeveloperOptions: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.helper_manual_sheet_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.helper_close),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            failureReason?.let { reason ->
                ErrorBanner(reason = reason)
            }

            StepInstruction(R.string.helper_pair_manual_help)

            OutlinedTextField(
                value = pairingCode,
                onValueChange = onCodeChange,
                label = { Text(stringResource(R.string.helper_pair_code_label)) },
                enabled = !isBusy,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (!isBusy && pairingCode.length == 6) {
                            onSubmit()
                        }
                    }
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Button(
                onClick = onSubmit,
                enabled = !isBusy && pairingCode.length == 6,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = stringResource(
                        if (isBusy) R.string.pairing_in_progress_title else R.string.helper_pair_manual_cta,
                    ),
                    fontWeight = FontWeight.SemiBold,
                )
            }
            TextButton(onClick = onOpenDeveloperOptions, enabled = !isBusy) {
                Text(stringResource(R.string.helper_wireless_cta))
            }
        }
    }
}

@Composable
private fun RunningHelperCard(
    dialerAvailability: DialerAvailability,
    dialerConnected: Boolean,
    onOpenAVault: () -> Unit,
    onGetAVault: () -> Unit,
    onStopHelper: () -> Unit,
) {
    val isCompatible = dialerAvailability is DialerAvailability.Compatible
    val (title, description) = when (dialerAvailability) {
        DialerAvailability.Checking -> R.string.helper_badge_ready to R.string.helper_checking_setup
        DialerAvailability.Missing -> R.string.helper_dialer_missing_title to R.string.helper_dialer_missing_body
        DialerAvailability.Incompatible -> R.string.helper_dialer_mismatch_title to R.string.helper_dialer_mismatch_body
        is DialerAvailability.Compatible -> R.string.helper_badge_ready to R.string.helper_ready_body
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(
                modifier = Modifier.semantics(mergeDescendants = true) {
                    liveRegion = LiveRegionMode.Polite
                    heading()
                },
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (isCompatible && dialerConnected) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = stringResource(R.string.helper_badge_connected),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                } else {
                    Text(
                        text = stringResource(description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (dialerAvailability != DialerAvailability.Checking) {
                PrimaryStepButton(
                    text = stringResource(
                        if (isCompatible) R.string.helper_open_avault else R.string.helper_get_avault,
                    ),
                    onClick = if (isCompatible) onOpenAVault else onGetAVault,
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onStopHelper, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.helper_stop_engine), textAlign = TextAlign.Center)
                }
                Text(
                    text = stringResource(R.string.helper_stop_engine_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun CompanionOptionsCard(
    connected: Boolean,
    autoStartOnBoot: Boolean,
    voipDetectionEnabled: Boolean,
    automaticAppCalls: Boolean,
    onAutomaticAppCallsChange: (Boolean) -> Unit,
    appCallNotificationAccess: Boolean?,
    onAutoStartChange: (Boolean) -> Unit,
    onVoipDetectionChange: (Boolean) -> Unit,
    onOpenAppCallNotificationSettings: () -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val canToggle = canChangeAutomaticCalls(automaticAppCalls, voipDetectionEnabled, appCallNotificationAccess)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(if (connected || expanded) 18.dp else 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (connected) {
                Text(
                    text = stringResource(R.string.helper_prefs_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 4.dp).semantics { heading() },
                )
            } else {
                // Access and saved preferences can outlive the engine connection. Keep setup
                // short while retaining an explicit way to turn the options off.
                TextButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).semantics {
                        if (expanded) collapse { expanded = false; true }
                        else expand { expanded = true; true }
                    },
                ) {
                    Text(stringResource(R.string.helper_prefs_title), modifier = Modifier.weight(1f))
                    Icon(
                        if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                    )
                }
                if (!expanded) return@Column
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .toggleable(
                        value = autoStartOnBoot,
                        role = Role.Switch,
                        onValueChange = onAutoStartChange,
                    )
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.helper_pref_boot_title),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.helper_pref_boot_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Switch(checked = autoStartOnBoot, onCheckedChange = null)
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .toggleable(
                        value = voipDetectionEnabled,
                        role = Role.Switch,
                        onValueChange = onVoipDetectionChange,
                    )
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.helper_pref_voip_title),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.helper_pref_voip_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Switch(checked = voipDetectionEnabled, onCheckedChange = null)
            }
            if (Build.VERSION.SDK_INT >= 34 && voipDetectionEnabled) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.helper_call_notice_title),
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.semantics { heading() },
                        )
                        Text(
                            text = stringResource(
                                when (appCallNotificationAccess) {
                                    true -> R.string.helper_call_notice_access_granted
                                    false -> if (automaticAppCalls) R.string.helper_call_notice_paused
                                        else R.string.helper_call_notice_access_missing
                                    null -> R.string.helper_checking_setup
                                },
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (appCallNotificationAccess == true) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        )
                        Text(
                            stringResource(R.string.helper_call_notice_explanation),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                .toggleable(
                                    value = automaticAppCalls,
                                    enabled = canToggle,
                                    role = Role.Switch,
                                    onValueChange = onAutomaticAppCallsChange,
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                stringResource(R.string.helper_auto_app_calls),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (canToggle) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            Switch(checked = automaticAppCalls, enabled = canToggle, onCheckedChange = null)
                        }
                        if (appCallNotificationAccess != null) {
                            OutlinedButton(
                                onClick = onOpenAppCallNotificationSettings,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            ) {
                                Text(
                                    text = stringResource(
                                        if (appCallNotificationAccess) R.string.helper_call_notice_settings
                                        else R.string.helper_call_notice_enable,
                                    ),
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComputerSetupHelpDialog(
    command: String,
    feedback: CommandFeedback?,
    onCopy: (String) -> Unit,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Text(
                text = stringResource(R.string.helper_computer_title),
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.helper_computer_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Text(
                        text = command,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp),
                    )
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilledTonalButton(
                        enabled = command.isNotBlank(),
                        onClick = { onCopy(command) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.helper_computer_copy))
                    }
                    OutlinedButton(
                        onClick = onRefresh,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.helper_computer_new_command))
                    }
                }
                if (feedback != null) {
                    Text(
                        text = stringResource(
                            when (feedback) {
                                CommandFeedback.COPIED -> R.string.helper_msg_cmd_copied
                                CommandFeedback.COPY_FAILED -> R.string.helper_computer_copy_failed
                                CommandFeedback.REFRESHED -> R.string.helper_msg_cmd_refreshed
                            },
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (feedback == CommandFeedback.COPY_FAILED) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            ) {
                Text(stringResource(R.string.helper_close))
            }
        },
    )
}
