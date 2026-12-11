package io.avault.dialer.system.permissions

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.edit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import io.avault.dialer.system.openAppSettings

private val callPermissions = listOf(
    Manifest.permission.READ_CALL_LOG, Manifest.permission.WRITE_CALL_LOG, Manifest.permission.CALL_PHONE,
)

internal enum class AccessGroup(val permissions: List<String>) {
    CALL_LOG(callPermissions),
    PHONE_SETUP(callPermissions + listOf(Manifest.permission.READ_PHONE_STATE, Manifest.permission.ANSWER_PHONE_CALLS)),
    CONTACTS(listOf(Manifest.permission.READ_CONTACTS, Manifest.permission.WRITE_CONTACTS)),
    MICROPHONE(listOf(Manifest.permission.RECORD_AUDIO)),
    NOTIFICATIONS(
        if (Build.VERSION.SDK_INT >= 33) listOf(Manifest.permission.POST_NOTIFICATIONS) else emptyList()
    ),
}

internal data class PermissionPlan(val request: List<String>, val needsSettings: Boolean)

/** A false rationale also means "never asked". Only an actual denial can require Settings. */
internal fun permissionPlan(
    permissions: List<String>,
    denied: Set<String>,
    isGranted: (String) -> Boolean,
    showRationale: (String) -> Boolean,
): PermissionPlan {
    val missing = permissions.filterNot(isGranted)
    val request = missing.filter { it !in denied || showRationale(it) }
    return PermissionPlan(request, missing.isNotEmpty() && request.isEmpty())
}

internal class PermissionRequests(
    private val settings: Set<AccessGroup>,
    private val launch: (AccessGroup) -> Unit,
) {
    fun needsSettings(group: AccessGroup) = group in settings
    fun request(group: AccessGroup) = launch(group)
}

/** Share denial history across setup, Recents, Contacts and the keypad. Never persist grants. */
@Composable
internal fun rememberPermissionRequests(onResult: () -> Unit): PermissionRequests {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val prefs = remember(context) { context.getSharedPreferences("permission_history", Context.MODE_PRIVATE) }
    var settings by remember { mutableStateOf(emptySet<AccessGroup>()) }
    fun granted(permission: String) = context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
    fun history() = prefs.getStringSet("denied", emptySet()).orEmpty()
    fun plan(group: AccessGroup, denied: Set<String>) =
        permissionPlan(group.permissions, denied, ::granted) {
            activity?.shouldShowRequestPermissionRationale(it) != false
        }

    fun refresh(results: Map<String, Boolean> = emptyMap()) {
        val previous = history()
        val denied = (previous + results.filterValues { !it }.keys)
            .filterNot { results[it] == true || granted(it) }.toSet()
        if (denied != previous) prefs.edit { putStringSet("denied", denied) }
        settings = AccessGroup.entries.filterTo(mutableSetOf()) { group ->
            group.permissions.any { it in denied } && plan(group, denied).needsSettings
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh() }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        refresh(it)
        onResult()
    }
    return PermissionRequests(settings) { group ->
        // Recheck at the gesture in case the role or an individual grant changed in the meantime.
        val action = plan(group, history())
        when {
            action.needsSettings -> context.openAppSettings()
            action.request.isNotEmpty() -> launcher.launch(action.request.toTypedArray())
            else -> onResult()
        }
    }
}
