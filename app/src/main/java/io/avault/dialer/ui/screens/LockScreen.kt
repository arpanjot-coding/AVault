/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later,
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package io.avault.dialer.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import io.avault.dialer.R
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.system.security.AppLockManager
import io.avault.dialer.system.security.VaultEncryptionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LockScreen(
    onUnlocked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val activity = context as? AppCompatActivity
    val preferences = remember { AppPreferences.getInstance(context) }
    val scope = rememberCoroutineScope()

    var enteredPin by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isVerifying by remember { mutableStateOf(false) }

    val hasCustomPin = remember { AppLockManager.hasPin(context) }
    val isBiometricEnabled = remember { preferences.isBiometricLockEnabled() }
    val shakeOffset = remember { Animatable(0f) }

    var lockoutSeconds by remember { mutableIntStateOf(AppLockManager.getRemainingLockoutSeconds(context)) }
    var wasLockedOut by remember { mutableStateOf(lockoutSeconds > 0) }

    fun triggerBiometrics() {
        if (activity != null && (isBiometricEnabled || !hasCustomPin)) {
            errorMessage = ""
            AppLockManager.authenticateWithBiometrics(
                activity = activity,
                deviceCredentialOnly = !isBiometricEnabled,
                onSuccess = onUnlocked,
                onError = {
                    if (!hasCustomPin) errorMessage = it
                },
            )
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { enteredPin = "" }

    // Auto-prompt biometrics when screen first appears and purge any transient playback cache.
    LaunchedEffect(Unit) {
        VaultEncryptionManager.clearTempPlayback(context)
        if ((isBiometricEnabled || !hasCustomPin) && activity != null) {
            delay(200)
            triggerBiometrics()
        }
    }

    // Rate-limiting lockout countdown ticker runs only while locked out.
    LaunchedEffect(lockoutSeconds > 0) {
        if (lockoutSeconds > 0) {
            while (true) {
                val remaining = AppLockManager.getRemainingLockoutSeconds(context)
                lockoutSeconds = remaining
                if (remaining > 0) {
                    wasLockedOut = true
                    isError = true
                } else {
                    if (wasLockedOut) {
                        wasLockedOut = false
                        errorMessage = resources.getString(R.string.vault_pin_retry)
                        isError = false
                    }
                    break
                }
                delay(1000)
            }
        }
    }

    fun onNumberClick(digit: String) {
        if (isVerifying) return
        if (lockoutSeconds > 0) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            return
        }
        if (enteredPin.length < 4) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            val newPin = enteredPin + digit
            enteredPin = newPin
            isError = false
            errorMessage = ""

            if (newPin.length == 4 && hasCustomPin) {
                isVerifying = true
                scope.launch(start = CoroutineStart.UNDISPATCHED) {
                    val matched = try {
                        AppLockManager.verifyPinAsync(context, newPin)
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (error: Exception) {
                        isError = true
                        errorMessage = resources.getString(R.string.biometric_authentication_error)
                        null
                    }
                    if (matched == null) {
                        enteredPin = ""
                    } else if (matched) {
                        onUnlocked()
                    } else {
                        val remaining = AppLockManager.getRemainingLockoutSeconds(context)
                        isError = true
                        if (remaining > 0) {
                            lockoutSeconds = remaining
                            wasLockedOut = true
                        } else {
                            errorMessage = resources.getString(R.string.pin_incorrect)
                        }
                        repeat(3) {
                            shakeOffset.animateTo(12f, tween(50))
                            shakeOffset.animateTo(-12f, tween(50))
                        }
                        shakeOffset.animateTo(0f, tween(50))
                        delay(300)
                        enteredPin = ""
                        if (remaining == 0) {
                            isError = false
                        }
                    }
                    isVerifying = false
                }
            }
        }
    }

    fun onDeleteClick() {
        if (lockoutSeconds > 0 || isVerifying) return
        if (enteredPin.isNotEmpty()) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            enteredPin = enteredPin.dropLast(1)
            isError = false
            errorMessage = ""
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .offset {
                    IntOffset(with(density) { shakeOffset.value.dp.roundToPx() }, 0)
                },
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = if (lockoutSeconds > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp),
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.lock_title),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                ),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (hasCustomPin) stringResource(R.string.lock_enter_pin) else stringResource(R.string.lock_confirm_identity),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(28.dp))

            if (hasCustomPin) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(4) { index ->
                        val isFilled = index < enteredPin.length
                        val dotColor = when {
                            isError -> MaterialTheme.colorScheme.error
                            isFilled -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                                .border(
                                    1.dp,
                                    if (isFilled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    CircleShape,
                                ),
                        )
                    }
                }

                if (lockoutSeconds > 0 || errorMessage.isNotEmpty()) {
                    val announcement = if (lockoutSeconds > 0) stringResource(R.string.vault_pin_wait) else errorMessage
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        modifier = Modifier.clearAndSetSemantics {
                            liveRegion = LiveRegionMode.Polite
                            contentDescription = announcement
                        },
                        text = if (lockoutSeconds > 0) {
                            pluralStringResource(R.plurals.lock_too_many_attempts, lockoutSeconds, lockoutSeconds)
                        } else {
                            errorMessage
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (lockoutSeconds > 0 || errorMessage == stringResource(R.string.pin_incorrect))
                            MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val rows = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf("BIO", "0", "DEL"),
                    )

                    for (row in rows) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            for (key in row) {
                                when (key) {
                                    "BIO" -> {
                                        if (isBiometricEnabled) {
                                            val bioDesc = stringResource(R.string.lock_biometric_unlock)
                                            Box(
                                                modifier = Modifier
                                                    .size(72.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.surface)
                                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                                    .semantics(mergeDescendants = true) {
                                                        contentDescription = bioDesc
                                                    }
                                                    .clickable(
                                                        role = Role.Button,
                                                        interactionSource = remember { MutableInteractionSource() },
                                                        indication = ripple(bounded = true, color = MaterialTheme.colorScheme.primary),
                                                        onClick = { triggerBiometrics() },
                                                    ),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Fingerprint,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(28.dp),
                                                )
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.size(72.dp))
                                        }
                                    }

                                    "DEL" -> {
                                        val delDesc = stringResource(R.string.general_delete)
                                        Box(
                                            modifier = Modifier
                                                .size(72.dp)
                                                .clip(CircleShape)
                                                .alpha(if (lockoutSeconds > 0) 0.35f else 1f)
                                                .semantics(mergeDescendants = true) {
                                                    contentDescription = delDesc
                                                }
                                                .clickable(
                                                    enabled = lockoutSeconds == 0 && !isVerifying,
                                                    role = Role.Button,
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = ripple(bounded = true, color = MaterialTheme.colorScheme.onBackground),
                                                    onClick = { onDeleteClick() },
                                                ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(26.dp),
                                            )
                                        }
                                    }

                                    else -> {
                                        Box(
                                            modifier = Modifier
                                                .size(72.dp)
                                                .clip(CircleShape)
                                                .alpha(if (lockoutSeconds > 0) 0.35f else 1f)
                                                .background(MaterialTheme.colorScheme.surface)
                                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                                .semantics(mergeDescendants = true) {
                                                    contentDescription = key
                                                }
                                                .clickable(
                                                    enabled = lockoutSeconds == 0 && !isVerifying,
                                                    role = Role.Button,
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = ripple(bounded = true, color = MaterialTheme.colorScheme.primary),
                                                    onClick = { onNumberClick(key) },
                                                ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = key,
                                                style = MaterialTheme.typography.titleLarge.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 24.sp,
                                                ),
                                                color = MaterialTheme.colorScheme.onBackground,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                if (isBiometricEnabled) {
                    TextButton(onClick = { triggerBiometrics() }) {
                        Text(
                            text = stringResource(R.string.lock_unlock_biometrics),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            } else {
                if (errorMessage.isNotBlank()) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                    TextButton(onClick = {
                        runCatching { context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS)) }
                            .onFailure { errorMessage = resources.getString(R.string.biometric_authentication_error) }
                    }) { Text(stringResource(R.string.setup_open_settings)) }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { triggerBiometrics() },
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.lock_unlock_biometrics),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
            }
        }
    }
}
