/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.ui.screens

import android.app.role.RoleManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.avault.dialer.R
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.services.dialer.hasSpamScreeningRole
import io.avault.dialer.ui.common.ToggleListItem
import io.avault.dialer.utils.PhoneNumberManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun SpamProtectionControls(preferences: AppPreferences) {
    val context = LocalContext.current
    val roleManager = remember(context) { context.getSystemService(RoleManager::class.java) }
    val roleAvailable = remember(roleManager) { roleManager?.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) == true }
    val enabled by preferences.spamProtectionEnabledFlow.collectAsStateWithLifecycle()
    var roleHeld by remember(context) { mutableStateOf(context.hasSpamScreeningRole()) }
    var requesting by rememberSaveable { mutableStateOf(false) }
    var showPermissionNote by rememberSaveable { mutableStateOf(false) }
    var showBlocklist by rememberSaveable { mutableStateOf(false) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        roleHeld = context.hasSpamScreeningRole()
    }
    val requestRole = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        requesting = false
        roleHeld = context.hasSpamScreeningRole()
        preferences.setSpamProtectionEnabled(roleHeld)
        showPermissionNote = !roleHeld
    }

    ToggleListItem(
        label = stringResource(R.string.spam_protection_title),
        description = stringResource(if (roleAvailable) R.string.spam_protection_description else R.string.spam_role_unavailable),
        checked = enabled && roleHeld,
        enabled = roleAvailable && !requesting,
        onCheckedChange = { checked ->
            showPermissionNote = false
            if (!checked || roleHeld) {
                preferences.setSpamProtectionEnabled(checked)
            } else if (roleManager != null) {
                requesting = true
                runCatching { requestRole.launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)) }
                    .onFailure {
                        requesting = false
                        showPermissionNote = true
                    }
            }
        },
    )
    if (showPermissionNote && !roleHeld) {
        Text(
            stringResource(R.string.spam_role_required),
            modifier = Modifier.padding(horizontal = 16.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )
    }
    TextButton(onClick = { showBlocklist = true }, modifier = Modifier.padding(horizontal = 8.dp)) {
        Text(stringResource(R.string.spam_blocked_numbers))
    }

    if (showBlocklist) SpamBlocklistDialog(preferences, enabled && roleHeld, onDismiss = { showBlocklist = false })
}

@Composable
private fun SpamBlocklistDialog(preferences: AppPreferences, active: Boolean, onDismiss: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val blockedNumbers by preferences.spamBlockedNumbersFlow.collectAsStateWithLifecycle()
    val sortedNumbers = remember(blockedNumbers) { blockedNumbers.sorted() }
    val scope = rememberCoroutineScope()
    var numberInput by rememberSaveable { mutableStateOf("") }
    var invalidNumber by rememberSaveable { mutableStateOf(false) }
    var adding by remember { mutableStateOf(false) }

    val addNumber: () -> Unit = {
        if (!adding && numberInput.isNotBlank()) {
            val input = numberInput
            adding = true
            scope.launch {
                val normalized = withContext(Dispatchers.IO) {
                    PhoneNumberManager.getInstance(context).screeningNumber(input)
                }
                adding = false
                if (normalized == null) {
                    invalidNumber = true
                } else {
                    preferences.setSpamNumberBlocked(normalized, true)
                    numberInput = ""
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.spam_blocked_numbers)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    stringResource(if (active) R.string.vault_screening_on else R.string.vault_screening_off),
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (sortedNumbers.isEmpty()) {
                    Text(stringResource(R.string.spam_no_blocked_numbers))
                } else {
                    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 200.dp)) {
                        items(sortedNumbers, key = { it }) { number ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(number, modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr))
                                TextButton(onClick = { preferences.setSpamNumberBlocked(number, false) }) {
                                    Text(stringResource(R.string.spam_unblock))
                                }
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = numberInput,
                    onValueChange = {
                        numberInput = it
                        invalidNumber = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.placeholder_phone_number_desc)) },
                    singleLine = true,
                    enabled = !adding,
                    isError = invalidNumber,
                    supportingText = if (invalidNumber) {
                        { Text(stringResource(R.string.spam_invalid_number)) }
                    } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { addNumber() }),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = addNumber, enabled = !adding && numberInput.isNotBlank()) {
                Text(stringResource(R.string.spam_block_number))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.general_close)) } },
    )
}
