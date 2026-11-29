/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later, 
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package com.kitsumed.shizucallrecorder.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.kitsumed.shizucallrecorder.R
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kitsumed.shizucallrecorder.data.AppPreferences
import com.kitsumed.shizucallrecorder.system.security.AppLockManager
import com.kitsumed.shizucallrecorder.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LockScreen(
    onUnlocked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val activity = context as? AppCompatActivity
    val preferences = remember { AppPreferences(context) }
    val scope = rememberCoroutineScope()

    var enteredPin by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val hasCustomPin = remember { AppLockManager.hasPin(context) }

    val isBiometricEnabled = remember { preferences.isBiometricLockEnabled() }
    val shakeOffset = remember { Animatable(0f) }

    var lockoutSeconds by remember { mutableStateOf(AppLockManager.getRemainingLockoutSeconds(context)) }

    fun triggerVibration() {
        try {
            if (Build.VERSION.SDK_INT >= 31) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                val v = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                v.vibrate(50)
            }
        } catch (_: Exception) {}
    }

    fun triggerBiometrics() {
        if (activity != null && isBiometricEnabled) {
            AppLockManager.authenticateWithBiometrics(
                activity = activity,
                onSuccess = {
                    preferences.resetLockout()
                    onUnlocked()
                },
                onError = {
                    // Stay on lockscreen for PIN fallback
                }
            )
        }
    }

    // Auto-prompt biometrics when screen first appears and purge any transient playback cache
    LaunchedEffect(Unit) {
        com.kitsumed.shizucallrecorder.system.security.VaultEncryptionManager.clearTempPlayback(context)
        if (isBiometricEnabled && activity != null) {
            delay(200)
            triggerBiometrics()
        }
    }

    var wasLockedOut by remember { mutableStateOf(lockoutSeconds > 0) }

    // Rate-limiting lockout countdown ticker
    LaunchedEffect(Unit) {
        while (true) {
            val remaining = AppLockManager.getRemainingLockoutSeconds(context)
            lockoutSeconds = remaining
            if (remaining > 0) {
                wasLockedOut = true
                isError = true
            } else if (wasLockedOut) {
                wasLockedOut = false
                errorMessage = ""
                isError = false
            }
            delay(1000)
        }
    }

    fun onNumberClick(digit: String) {
        if (lockoutSeconds > 0) {
            triggerVibration()
            return
        }
        if (enteredPin.length < 4) {
            triggerVibration()
            val newPin = enteredPin + digit
            enteredPin = newPin
            isError = false
            errorMessage = ""

            if (newPin.length == 4) {
                if (hasCustomPin) {
                    if (AppLockManager.verifyPin(context, newPin)) {
                        AppLockManager.unlock()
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
                        scope.launch {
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
                    }
                }
            }
        }
    }

    fun onDeleteClick() {
        if (lockoutSeconds > 0) return
        if (enteredPin.isNotEmpty()) {
            triggerVibration()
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
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
                .offset(x = shakeOffset.value.dp)
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = if (lockoutSeconds > 0) Color(0xFFFF5252) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.lock_title),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (hasCustomPin) stringResource(R.string.lock_enter_pin) else stringResource(R.string.lock_confirm_identity),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(28.dp))

            if (hasCustomPin) {
                // PIN indicator dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(4) { index ->
                        val isFilled = index < enteredPin.length
                        val dotColor = when {
                            isError -> Color(0xFFFF5252)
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
                                    CircleShape
                                )
                        )
                    }
                }

                if (lockoutSeconds > 0 || errorMessage.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (lockoutSeconds > 0) stringResource(R.string.lock_too_many_attempts, lockoutSeconds) else errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFF5252)
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Keypad
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val rows = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf("BIO", "0", "DEL")
                    )

                    for (row in rows) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(28.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (key in row) {
                                when (key) {
                                    "BIO" -> {
                                        if (isBiometricEnabled) {
                                            Box(
                                                modifier = Modifier
                                                    .size(72.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.surface)
                                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                                    .clickable(
                                                        interactionSource = remember { MutableInteractionSource() },
                                                        indication = ripple(bounded = true, color = MaterialTheme.colorScheme.primary),
                                                        onClick = { triggerBiometrics() }
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Fingerprint,
                                                    contentDescription = stringResource(R.string.lock_biometric_unlock),
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.size(72.dp))
                                        }
                                    }
                                    "DEL" -> {
                                        Box(
                                            modifier = Modifier
                                                .size(72.dp)
                                                .clip(CircleShape)
                                                .alpha(if (lockoutSeconds > 0) 0.35f else 1f)
                                                .clickable(
                                                    enabled = lockoutSeconds == 0,
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = ripple(bounded = true, color = MaterialTheme.colorScheme.onBackground),
                                                    onClick = { onDeleteClick() }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Backspace,
                                                contentDescription = stringResource(R.string.general_delete),
                                                tint = Color(0xFFC0C7D5),
                                                modifier = Modifier.size(26.dp)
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
                                                .clickable(
                                                    enabled = lockoutSeconds == 0,
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = ripple(bounded = true, color = MaterialTheme.colorScheme.primary),
                                                    onClick = { onNumberClick(key) }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = key,
                                                style = MaterialTheme.typography.titleLarge.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 24.sp
                                                ),
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                if (isBiometricEnabled) TextButton(onClick = { triggerBiometrics() }) {
                    Text(
                        text = stringResource(R.string.lock_unlock_biometrics),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

            } else {
                // If user hasn't set a custom PIN yet
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { triggerBiometrics() },
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.lock_unlock_biometrics),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }


            }
        }
    }

}
