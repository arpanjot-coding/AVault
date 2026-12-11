package io.avault.dialer.review

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.media.AudioManager
import android.telecom.TelecomManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.avault.core.AVaultContract
import io.avault.dialer.R
import io.avault.dialer.services.callDetection.VoipCallMonitor
import io.avault.dialer.services.dialer.InCallController
import io.avault.dialer.services.recording.RecordingForegroundService
import io.avault.dialer.services.recording.RecordingServiceState
import io.avault.dialer.system.permissions.PermissionChecks
import io.avault.dialer.system.security.AppLockManager
import io.avault.dialer.ui.theme.AVaultGreen
import io.avault.dialer.ui.theme.AVaultOnGreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

// Installation-local and excluded from both cloud backup and device transfer.
private class ReviewPreferences(private val prefs: SharedPreferences) : ReviewStore {
    override var history: ReviewHistory
        get() = prefs.all.let { values ->
            ReviewHistory(
                firstOpenAt = (values["firstOpenAt"] as? Long)?.takeIf { it > 0 },
                snoozeUntil = values["snoozeUntil"] as? Long ?: 0L,
                lastOfferedId = values["lastOfferedId"] as? String,
                rated = values["rated"] == true,
            )
        }
        set(value) = prefs.edit {
            value.firstOpenAt?.let { putLong("firstOpenAt", it) }
            putLong("snoozeUntil", value.snoozeUntil)
            putString("lastOfferedId", value.lastOfferedId)
            putBoolean("rated", value.rated)
        }
}

internal val Context.hasPlayListing: Boolean
    get() = packageName == AVaultContract.APP_PACKAGE

/** Only a user tap opens the listing. A manual visit from Settings never changes the schedule. */
internal fun Context.openPlayListing(): Boolean = launchPlayListing(packageName) { url ->
    startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
}

private fun Context.phoneIsIdle(): Boolean = runCatching {
    AppLockManager.isUnlocked.value && PermissionChecks.hasCallLogPermission(this) &&
        InCallController.uiState.value.calls.isEmpty() && !VoipCallMonitor.hasAppCall.value &&
        RecordingForegroundService.liveStateFlow.value.let { it is RecordingServiceState.Standby && it.metadata == null } &&
        getSystemService(AudioManager::class.java)?.mode == AudioManager.MODE_NORMAL &&
        checkSelfPermission(Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED &&
        getSystemService(TelecomManager::class.java)?.isInCall == false
}.getOrDefault(false)

@Composable
internal fun ReviewHost(visit: ReviewVisit, loading: Boolean, idle: Boolean) {
    val context = LocalContext.current
    if (!context.hasPlayListing) return
    val calls by InCallController.uiState.collectAsStateWithLifecycle()
    val appCall by VoipCallMonitor.hasAppCall.collectAsStateWithLifecycle()
    val recording by RecordingForegroundService.liveStateFlow.collectAsStateWithLifecycle()
    if (!idle || calls.calls.isNotEmpty() || appCall ||
        recording !is RecordingServiceState.Standby || recording.metadata != null
    ) {
        // Drop this visit entirely. Do not queue a dialog for the end of the call.
        SideEffect { visit.skip() }
        return
    }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val stillLoading by rememberUpdatedState(loading)
    var shown by remember(visit) { mutableStateOf<ReviewStore?>(null) }
    LaunchedEffect(visit) {
        if (!visit.pending) return@LaunchedEffect
        val store = withContext(Dispatchers.IO) {
            val prefs = context.getSharedPreferences("play_review_v1", Context.MODE_PRIVATE)
            prefs.all // Warm the file off the main thread before the atomic read/update on main.
            ReviewPreferences(prefs)
        }
        // Stamp the first clean open even while the address book is still loading. Later
        // visits can only present after data is ready and while the user is still idle.
        if (store.history.firstOpenAt != null && stillLoading) {
            snapshotFlow { stillLoading }.first { !it }
        }
        if (lifecycle.currentState != Lifecycle.State.RESUMED) return@LaunchedEffect
        if (visit.begin(store, System.currentTimeMillis()) { context.phoneIsIdle() }) shown = store
    }

    shown?.let { store ->
        ReviewDialog(
            onReview = {
                shown = null
                visit.finish(store, System.currentTimeMillis()) {
                    lifecycle.currentState == Lifecycle.State.RESUMED && context.phoneIsIdle() &&
                        context.openPlayListing()
                }
            },
            onLater = {
                shown = null
                visit.finish(store, System.currentTimeMillis())
            },
        )
    }
}

@Composable
private fun ReviewDialog(onReview: () -> Unit, onLater: () -> Unit) {
    Dialog(
        onDismissRequest = onLater,
        properties = DialogProperties(dismissOnClickOutside = false),
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.onPreviewKeyEvent {
                if (it.key != Key.Escape) false else {
                    if (it.type == KeyEventType.KeyUp) onLater()
                    true
                }
            },
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    stringResource(R.string.review_title),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    stringResource(R.string.review_message),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 10.dp),
                )
                val action = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                Button(
                    onClick = onReview,
                    modifier = action,
                    colors = ButtonDefaults.buttonColors(containerColor = AVaultGreen, contentColor = AVaultOnGreen),
                ) { Text(stringResource(R.string.review_open), textAlign = TextAlign.Center) }
                TextButton(onClick = onLater, modifier = action) {
                    Text(stringResource(R.string.review_later), textAlign = TextAlign.Center)
                }
            }
        }
    }
}
