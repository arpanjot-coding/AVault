/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.ui

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallMerge
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.Headset
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SwapCalls
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.avault.dialer.R
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.system.openAppSettings
import io.avault.dialer.system.permissions.PermissionChecks
import io.avault.dialer.services.RecordingDecisionEngine
import io.avault.dialer.services.callDetection.VoipCallMonitor
import io.avault.dialer.services.dialer.AudioRouteOption
import io.avault.dialer.services.dialer.CallPanel
import io.avault.dialer.services.dialer.InCallController
import io.avault.dialer.services.dialer.InCallUiState
import io.avault.dialer.services.dialer.callPanel
import io.avault.dialer.services.dialer.UiCallState
import io.avault.dialer.services.dialer.eligibleRecordingCall
import io.avault.dialer.services.recording.RecordingForegroundService
import io.avault.dialer.services.recording.RecordingServiceState
import io.avault.dialer.ui.theme.AVaultCallGreen
import io.avault.dialer.ui.theme.AVaultOnGreen
import io.avault.dialer.ui.theme.AVaultTheme
import io.avault.dialer.ui.theme.AVaultWhite
import kotlinx.coroutines.delay

private val EndCallRed = Color(0xFFB32635)

class InCallActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val preferences = remember { AppPreferences.getInstance(applicationContext) }
            val themeSettings by preferences.themeSettingsFlow.collectAsStateWithLifecycle()
            val darkTheme = when (themeSettings.themeMode) {
                AppPreferences.ThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppPreferences.ThemeMode.LIGHT -> false
                AppPreferences.ThemeMode.DARK -> true
            }
            AVaultTheme(darkTheme = darkTheme, dynamicColor = themeSettings.dynamicColorEnabled) {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onBackground,
                ) {
                    InCallScreen(onFinish = ::finish)
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        RecordingDecisionEngine.getInstance(this).onInCallWindowFocusChanged(hasFocus)
    }

    override fun onStart() {
        super.onStart()
        InCallController.setInCallScreenVisible(this, true)
    }

    override fun onStop() {
        RecordingDecisionEngine.getInstance(this).onInCallWindowFocusChanged(false)
        if (!isChangingConfigurations) InCallController.setInCallScreenVisible(this, false)
        super.onStop()
    }
}

@Composable
private fun InCallScreen(onFinish: () -> Unit) {
    val uiState by InCallController.uiState.collectAsStateWithLifecycle()
    val panel = uiState.calls.callPanel()
    if (panel == null) {
        LaunchedEffect(Unit) {
            if (InCallController.uiState.value.calls.callPanel() == null) onFinish()
        }
        return
    }
    // Discard gestures, scroll state and open menus belonging to the previous caller.
    key(panel.primary.callId) { CallContent(panel, uiState) }
}

@Composable
private fun CallContent(panel: CallPanel, uiState: InCallUiState) {
    val context = LocalContext.current
    val call = panel.primary
    val recording by RecordingForegroundService.liveStateFlow.collectAsStateWithLifecycle()
    val appCall by VoipCallMonitor.activeVoipCall.collectAsStateWithLifecycle()
    val incoming = call.state == UiCallState.RINGING
    val connected = call.state == UiCallState.ACTIVE || call.state == UiCallState.HOLDING
    val canRecord = eligibleRecordingCall(uiState.calls, appCall != null)?.callId == call.callId
    var microphoneGranted by remember(context) { mutableStateOf(PermissionChecks.hasRecordAudioPermission(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        microphoneGranted = PermissionChecks.hasRecordAudioPermission(context)
    }
    val canSendTone = panel.canSendTone(call.callId)
    var keypad by rememberSaveable(call.callId, canSendTone) { mutableStateOf(false) }
    val keypadVisible = canSendTone && keypad
    BackHandler(enabled = keypadVisible) { keypad = false }

    val clockStarted = remember(call.callId, connected, call.connectTimeMillis) {
        val now = SystemClock.elapsedRealtime()
        val elapsedAtOpen = if (call.connectTimeMillis > 0) {
            (System.currentTimeMillis() - call.connectTimeMillis).coerceAtLeast(0)
        } else 0L
        now - elapsedAtOpen
    }
    val elapsed by produceState(0L, clockStarted, connected) {
        while (connected) {
            value = (SystemClock.elapsedRealtime() - clockStarted) / 1_000L
            delay(1_000L)
        }
    }
    val status = when (call.state) {
        UiCallState.RINGING -> stringResource(R.string.dialer_status_ringing)
        UiCallState.DIALING -> stringResource(R.string.dialer_status_dialing)
        UiCallState.CONNECTING -> stringResource(R.string.dialer_status_connecting)
        UiCallState.SELECT_ACCOUNT -> stringResource(R.string.call_select_account)
        UiCallState.HOLDING -> stringResource(R.string.dialer_status_holding)
        UiCallState.ACTIVE -> String.format(Locale.current.platformLocale, "%02d:%02d", elapsed / 60, elapsed % 60)
        UiCallState.DISCONNECTING, UiCallState.DISCONNECTED -> ""
    }

    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(lerp(colors.background, colors.primaryContainer, 0.48f), colors.background)))
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val compactHeight = maxHeight < 480.dp
        val largeControls = LocalDensity.current.fontScale >= 1.5f
        val scrollControls = maxHeight < 260.dp || (largeControls && compactHeight)
        val panelHeight = if (keypadVisible && !scrollControls) maxHeight * 0.8f else maxHeight
        val panelSpacing = if (compactHeight) 6.dp else 10.dp
        Column(modifier = Modifier.widthIn(max = 480.dp).fillMaxSize()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = if (keypadVisible) Alignment.TopCenter else Alignment.Center,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = if (keypadVisible) 8.dp else 16.dp),
                    verticalArrangement = Arrangement.spacedBy(if (keypadVisible) 8.dp else 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (!keypadVisible) {
                        CallStatusBadge(status)
                        val unknownCaller = stringResource(R.string.dialer_unknown_caller)
                        val callerInitial = call.displayName.takeUnless { name ->
                            name == call.number || name.equals(unknownCaller, ignoreCase = true) ||
                                name.equals(context.applicationContext.getString(R.string.dialer_unknown_caller), ignoreCase = true)
                        }?.firstOrNull(Char::isLetter)?.uppercase()
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            color = colors.surfaceContainerHigh,
                            contentColor = colors.onSurface,
                            modifier = Modifier.size(80.dp).clearAndSetSemantics { },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (callerInitial == null) {
                                    Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(34.dp))
                                } else {
                                    Text(callerInitial, style = MaterialTheme.typography.headlineLarge)
                                }
                            }
                        }
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        ) {
                            Text(
                                call.callerTitle,
                                modifier = Modifier.weight(1f, fill = false),
                                style = if (keypadVisible) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineLarge,
                                color = colors.onBackground,
                                textAlign = TextAlign.Center,
                                maxLines = if (keypadVisible) 2 else 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (keypadVisible) CallStatusBadge(status)
                        }
                        if (call.number.isNotBlank() && call.number != call.displayName) {
                            Text(
                                call.displayNumber,
                                style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                                color = colors.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    if (keypadVisible) {
                        recording.statusLabel()?.let { label ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.FiberManualRecord,
                                    contentDescription = null,
                                    tint = recording.indicatorColor(),
                                    modifier = Modifier.size(12.dp),
                                )
                                Text(
                                    stringResource(label),
                                    style = MaterialTheme.typography.labelLarge,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                    if (call.suspiciousCallerId) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.errorContainer,
                            contentColor = colors.onErrorContainer,
                        ) {
                            Text(
                                stringResource(R.string.spam_suspicious_caller),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    if (call.state == UiCallState.SELECT_ACCOUNT) {
                        call.accountChoices.forEach { choice ->
                            FilledTonalButton(
                                onClick = { InCallController.selectAccount(call.callId, choice.handle) },
                                modifier = Modifier.fillMaxWidth(),
                            ) { Text(choice.label) }
                        }
                    }
                    panel.other?.let { other ->
                        val otherState = when (other.state) {
                            UiCallState.HOLDING -> R.string.dialer_status_holding
                            UiCallState.ACTIVE -> R.string.dialer_status_active
                            else -> null
                        }
                        if (otherState != null) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.surfaceContainerHigh,
                                contentColor = colors.onSurface,
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(stringResource(otherState), style = MaterialTheme.typography.labelMedium,
                                        color = colors.onSurfaceVariant)
                                    Text(other.callerTitle, style = MaterialTheme.typography.titleMedium,
                                        maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                    if (panel.heldPeer != null || panel.merge != null) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                            panel.heldPeer?.let { peer ->
                                FilledTonalButton(onClick = { InCallController.swapCalls(call.callId, peer.callId) }) {
                                    Icon(Icons.Rounded.SwapCalls, contentDescription = null)
                                    Text(stringResource(R.string.dialer_swap), Modifier.padding(start = 6.dp))
                                }
                            }
                            panel.merge?.let { merge ->
                                FilledTonalButton(onClick = { InCallController.mergeConference(merge) }) {
                                    Icon(Icons.AutoMirrored.Rounded.CallMerge, contentDescription = null)
                                    Text(stringResource(R.string.dialer_merge), Modifier.padding(start = 6.dp))
                                }
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = colors.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = if (compactHeight) 4.dp else 8.dp)
                    .heightIn(max = panelHeight),
            ) {
                Column(
                    modifier = Modifier.padding(if (compactHeight) 8.dp else 12.dp),
                    verticalArrangement = Arrangement.spacedBy(panelSpacing),
                ) {
                    if (incoming) {
                        Row(
                            modifier = Modifier.height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CallButton(
                                Icons.Rounded.CallEnd, stringResource(R.string.dialer_decline), EndCallRed, AVaultWhite,
                                Modifier.weight(1f).fillMaxHeight(), onClick = { InCallController.rejectCall(call.callId) },
                            )
                            CallButton(
                                Icons.Rounded.Call, stringResource(R.string.dialer_answer), AVaultCallGreen, AVaultOnGreen,
                                Modifier.weight(1f).fillMaxHeight(), onClick = { InCallController.answerCall(call.callId) },
                            )
                        }
                    } else {
                        if (connected) {
                            val controlsModifier = when {
                                scrollControls -> Modifier.weight(1f, fill = false)
                                    .verticalScroll(rememberScrollState())
                                keypadVisible -> Modifier.weight(1f, fill = false)
                                else -> Modifier
                            }
                            Column(controlsModifier, verticalArrangement = Arrangement.spacedBy(panelSpacing)) {
                                if (keypadVisible) {
                                    val keypadModifier = if (scrollControls) Modifier else Modifier
                                        .weight(1f, fill = false)
                                        .verticalScroll(rememberScrollState())
                                    InCallKeypad(call.callId, keypadModifier)
                                } else {
                                    RecordingControls(
                                        state = recording,
                                        canRecord = canRecord,
                                        microphoneGranted = microphoneGranted,
                                        onToggle = {
                                            val live = RecordingForegroundService.liveStateFlow.value
                                            microphoneGranted = PermissionChecks.hasRecordAudioPermission(context)
                                            if (microphoneGranted || (live.isRecordingActive && !live.isRecordingPaused)) {
                                                InCallController.toggleRecordingForActiveCall(context, call.callId, recording)
                                            } else {
                                                context.openAppSettings()
                                            }
                                        },
                                        onStop = { InCallController.stopActiveRecording(context, call.callId, recording.actionId) },
                                    )
                                }
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    maxItemsInEachRow = if (largeControls) 2 else 4,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    InCallAction(
                                        Icons.Rounded.MicOff, stringResource(R.string.dialer_mute), uiState.isMuted,
                                        Modifier.weight(1f), enabled = call.state == UiCallState.ACTIVE,
                                        onClick = { InCallController.setMuted(call.callId, !uiState.isMuted) },
                                    )
                                    AudioOutputAction(
                                        call.callId, uiState.activeRoute, uiState.supportedRoutes,
                                        enabled = call.state == UiCallState.ACTIVE, modifier = Modifier.weight(1f),
                                    )
                                    InCallAction(
                                        icon = Icons.Rounded.Dialpad,
                                        label = stringResource(if (keypadVisible) R.string.incall_hide_keypad else R.string.tab_keypad),
                                        selected = keypadVisible,
                                        modifier = Modifier.weight(1f),
                                        enabled = canSendTone,
                                        onClick = { keypad = !keypad },
                                    )
                                    InCallAction(
                                        if (call.state == UiCallState.HOLDING) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                        stringResource(if (call.state == UiCallState.HOLDING) R.string.dialer_resume_call else R.string.dialer_hold),
                                        call.state == UiCallState.HOLDING, Modifier.weight(1f), enabled = call.canHold,
                                        onClick = { InCallController.toggleHold(call.callId, call.state) },
                                    )
                                }
                            }
                        }
                        CallButton(
                            Icons.Rounded.CallEnd, stringResource(R.string.dialer_end_call), EndCallRed, AVaultWhite,
                            Modifier.fillMaxWidth(), onClick = { InCallController.disconnectPrimaryCall(call.callId) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CallStatusBadge(status: String) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Text(
            text = status,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun CallButton(
    icon: ImageVector,
    label: String,
    color: Color,
    contentColor: Color,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 56.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = contentColor),
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
        Text(label, Modifier.padding(start = 8.dp), textAlign = TextAlign.Center)
    }
}

@Composable
private fun InCallAction(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        color = if (enabled && selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier.semantics { if (enabled) this.selected = selected },
    ) {
        Column(
            modifier = Modifier.heightIn(min = 60.dp).padding(horizontal = 3.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val base = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
            val content = if (enabled) base else MaterialTheme.colorScheme.onSurfaceVariant
            Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(22.dp))
            Text(
                label, style = MaterialTheme.typography.labelSmall, color = content,
                maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
            )
        }
    }
}

internal fun directAudioTarget(active: AudioRouteOption, routes: Set<AudioRouteOption>): AudioRouteOption? {
    if (routes.size != 2 || active !in routes ||
        AudioRouteOption.EARPIECE !in routes || AudioRouteOption.SPEAKER !in routes
    ) return null
    return if (active == AudioRouteOption.SPEAKER) AudioRouteOption.EARPIECE else AudioRouteOption.SPEAKER
}

private fun AudioRouteOption.labelResource() = when (this) {
    AudioRouteOption.EARPIECE -> R.string.incall_earpiece_short
    AudioRouteOption.SPEAKER -> R.string.dialer_speaker
    AudioRouteOption.BLUETOOTH -> R.string.dialer_bluetooth
    AudioRouteOption.WIRED_HEADSET -> R.string.incall_headset_short
}

@Composable
private fun AudioOutputAction(
    callId: String,
    active: AudioRouteOption,
    routes: Set<AudioRouteOption>,
    enabled: Boolean,
    modifier: Modifier,
) {
    var showRoutes by remember(routes, enabled) { mutableStateOf(false) }
    val directTarget = directAudioTarget(active, routes)
    val route = routes.singleOrNull() ?: active
    val icon = when (route) {
        AudioRouteOption.BLUETOOTH -> Icons.Rounded.BluetoothAudio
        AudioRouteOption.WIRED_HEADSET -> Icons.Rounded.Headset
        AudioRouteOption.SPEAKER -> Icons.AutoMirrored.Rounded.VolumeUp
        AudioRouteOption.EARPIECE -> Icons.Rounded.Call
    }
    val hint = when {
        directTarget != null -> stringResource(R.string.incall_switch_to_route, stringResource(directTarget.labelResource()))
        routes.size > 1 -> stringResource(R.string.incall_select_audio)
        else -> stringResource(R.string.incall_only_output)
    }
    Box(modifier) {
        InCallAction(
            icon = icon,
            label = stringResource(route.labelResource()),
            selected = route != AudioRouteOption.EARPIECE,
            modifier = Modifier.fillMaxWidth().semantics { stateDescription = hint },
            enabled = enabled && routes.size > 1,
            onClick = {
                if (directTarget != null) {
                    InCallController.setAudioRoute(callId, directTarget)
                } else {
                    showRoutes = true
                }
            },
        )
        DropdownMenu(expanded = showRoutes, onDismissRequest = { showRoutes = false }) {
            routes.forEach { option ->
                DropdownMenuItem(
                    text = { Text(stringResource(option.labelResource())) },
                    leadingIcon = {
                        Box(Modifier.size(24.dp)) {
                            if (option == route) Icon(Icons.Rounded.Check, contentDescription = null)
                        }
                    },
                    modifier = Modifier.semantics { selected = option == route },
                    onClick = {
                        InCallController.setAudioRoute(callId, option)
                        showRoutes = false
                    },
                )
            }
        }
    }
}

private fun RecordingServiceState.statusLabel(): Int? = when {
    this is RecordingServiceState.Finalizing -> R.string.recording_finalizing_message
    isStarting -> R.string.recording_notification_preparing
    isRecordingPaused -> R.string.incall_recording_paused
    isRecordingActive -> R.string.incall_recording_active
    else -> null
}

@Composable
private fun RecordingServiceState.indicatorColor(): Color =
    if (isRecordingActive && !isRecordingPaused) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant

@Composable
private fun RecordingControls(
    state: RecordingServiceState,
    canRecord: Boolean,
    microphoneGranted: Boolean,
    onToggle: () -> Unit,
    onStop: () -> Unit,
) {
    val label = state.statusLabel() ?: when {
        !canRecord -> R.string.call_record_single
        !microphoneGranted -> R.string.setup_mic_needed
        else -> R.string.dialer_record_start
    }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 6.dp).heightIn(min = 56.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                Icons.Rounded.FiberManualRecord,
                contentDescription = null,
                tint = state.indicatorColor(),
                modifier = Modifier.size(16.dp),
            )
            Text(stringResource(label), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            when {
                state.isRecordingActive -> {
                    IconButton(onClick = onToggle, enabled = canRecord) {
                        Icon(
                            if (state.isRecordingPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                            stringResource(if (state.isRecordingPaused) R.string.dialer_record_resume else R.string.dialer_record_pause),
                        )
                    }
                    IconButton(onClick = onStop) {
                        Icon(Icons.Rounded.Stop, stringResource(R.string.dialer_record_stop))
                    }
                }
                canRecord && !state.isStarting && state !is RecordingServiceState.Finalizing -> {
                    TextButton(onClick = onToggle) {
                        Text(stringResource(if (microphoneGranted) R.string.incall_start else R.string.general_settings))
                    }
                }
            }
        }
    }
}

@Composable
private fun InCallKeypad(callId: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        for (digits in listOf("123", "456", "789", "*0#")) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (digit in digits) {
                    FilledTonalButton(
                        onClick = { InCallController.playDtmf(callId, digit) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = colors.surfaceContainerHigh,
                            contentColor = colors.onSurface,
                        ),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                        Text(digit.toString(), style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }
    }
}
