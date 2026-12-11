/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import io.avault.dialer.R
import io.avault.dialer.data.dialer.DialSuggestion
import io.avault.dialer.ui.theme.AVaultCallGreen
import io.avault.dialer.ui.theme.AVaultOnGreen
import io.avault.dialer.ui.viewmodels.DialerHomeUiState

private data class DialKeySpec(
    val digit: Char,
    val sub: String,
    val longPressDigit: Char? = null,
)

private val DIAL_PAD_ROWS = listOf(
    listOf(DialKeySpec('1', ""), DialKeySpec('2', "ABC"), DialKeySpec('3', "DEF")),
    listOf(DialKeySpec('4', "GHI"), DialKeySpec('5', "JKL"), DialKeySpec('6', "MNO")),
    listOf(DialKeySpec('7', "PQRS"), DialKeySpec('8', "TUV"), DialKeySpec('9', "WXYZ")),
    listOf(DialKeySpec('*', ""), DialKeySpec('0', "+", longPressDigit = '+'), DialKeySpec('#', "")),
)

@Composable
fun KeypadScreen(
    state: DialerHomeUiState,
    onAppendChar: (Char) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onSelectNumber: (String) -> Unit,
    onPlaceCall: (String) -> Unit,
    onRequestContactsPermission: () -> Unit,
    onCreateContact: (
        displayName: String,
        phoneNumbers: List<String>,
        email: String?,
        note: String?,
        isStarred: Boolean,
        onError: (String) -> Unit,
        onDone: (Long) -> Unit,
    ) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val editor = viewModel<ContactEditorViewModel>(key = "keypad-create")

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        val compactHeight = maxHeight < 540.dp
        val scrollAll = maxHeight < 580.dp || LocalDensity.current.fontScale > 1.3f
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.tab_keypad),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.general_settings),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(if (compactHeight) 4.dp else 8.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth()
                        .then(if (scrollAll) Modifier.verticalScroll(rememberScrollState()) else Modifier),
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    if (!scrollAll) {
                        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
                            Column(Modifier.verticalScroll(rememberScrollState())) {
                                T9Suggestions(state, onSelectNumber, onPlaceCall)
                            }
                        }
                    }
                    DialPad(
                        digits = state.dialedDigits,
                        compactHeight = compactHeight,
                        onAppendChar = onAppendChar,
                        onBackspace = onBackspace,
                        onClear = onClear,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (scrollAll) T9Suggestions(state, onSelectNumber, onPlaceCall)
                }

                DialPadActions(
                    digitsEntered = state.dialedDigits.isNotEmpty(),
                    onPlaceCall = { onPlaceCall(state.dialedDigits) },
                    onAddToContacts = {
                        if (!state.hasWriteContactsPermission) {
                            onRequestContactsPermission()
                        } else {
                            editor.draft = ContactDraft(initialPhones = listOf(state.dialedDigits))
                        }
                    },
                )
            }
        }
    }

    editor.draft?.let { draft ->
        ContactEditorDialog(
            title = stringResource(R.string.contact_add),
            draft = draft,
            hasWritePermission = state.hasWriteContactsPermission,
            onRequestWritePermission = onRequestContactsPermission,
            onSave = { name, phones, email, note, starred, onError ->
                onCreateContact(name, phones, email, note, starred, onError) {
                    editor.draft = null
                }
            },
            onDismiss = { editor.draft = null },
        )
    }
}

@Composable
private fun T9Suggestions(
    state: DialerHomeUiState,
    onSelectNumber: (String) -> Unit,
    onPlaceCall: (String) -> Unit,
) {
    if (state.dialedDigits.isNotEmpty() && state.t9Matches.isNotEmpty()) {
        T9SuggestionsCard(
            matches = state.t9Matches,
            onSelectNumber = onSelectNumber,
            onPlaceCall = onPlaceCall,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        )
    }
}

@Composable
private fun T9SuggestionsCard(
    matches: List<DialSuggestion>,
    onSelectNumber: (String) -> Unit,
    onPlaceCall: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        ) {
            matches.forEachIndexed { index, (contact, number) ->
                val label = contact.phoneLabels[number]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { onSelectNumber(number) }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = contact.displayName.firstOrNull()?.uppercase() ?: "?",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = contact.displayName,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = labelledNumber(number, label),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { onPlaceCall(number) }) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = stringResource(
                                R.string.dialer_call_destination, contact.displayName, labelledNumber(number, label),
                            ),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                if (index < matches.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DialPad(
    digits: String,
    compactHeight: Boolean,
    onAppendChar: (Char) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme
    val digitsEntered = digits.isNotEmpty()
    val numberFontSize = when {
        digits.length > 14 -> 26.sp
        digits.length > 10 -> 32.sp
        else -> 38.sp
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(if (compactHeight) 4.dp else 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = if (compactHeight) 52.dp else 64.dp),
            shape = RoundedCornerShape(18.dp),
            color = colors.surfaceContainer,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.size(48.dp))
                Text(
                    text = digits.ifEmpty { stringResource(R.string.contact_phone_label) },
                    modifier = Modifier.weight(1f).padding(vertical = 6.dp),
                    style = if (digitsEntered) {
                        MaterialTheme.typography.headlineMedium.copy(
                            fontSize = numberFontSize,
                            lineHeight = (numberFontSize.value + 6).sp,
                            textDirection = TextDirection.Ltr,
                        )
                    } else MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.StartEllipsis,
                    textAlign = TextAlign.Center,
                    color = if (digitsEntered) colors.onSurface else colors.onSurfaceVariant,
                )
                if (digitsEntered) {
                    val clearLabel = stringResource(R.string.dashboard_clear)
                    Box(
                        modifier = Modifier.size(48.dp).clip(CircleShape)
                            .combinedClickable(
                                role = Role.Button,
                                onClick = onBackspace,
                                onLongClickLabel = clearLabel,
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onClear()
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                            contentDescription = stringResource(R.string.general_delete),
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                } else {
                    Spacer(Modifier.size(48.dp))
                }
            }
        }

        val keyShape = RoundedCornerShape(18.dp)
        DIAL_PAD_ROWS.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { key ->
                    val keyDescription = if (key.sub.isNotEmpty()) "${key.digit} ${key.sub}" else key.digit.toString()
                    Surface(
                        shape = keyShape,
                        color = colors.surfaceContainerHigh,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .heightIn(min = if (compactHeight) 52.dp else 64.dp)
                            .clip(keyShape)
                            .semantics(mergeDescendants = true) {
                                contentDescription = keyDescription
                            }
                            .combinedClickable(
                                role = Role.Button,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onAppendChar(key.digit)
                                },
                                onLongClick = key.longPressDigit?.let { alt ->
                                    {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onAppendChar(alt)
                                    }
                                },
                            ),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = key.digit.toString(),
                                fontSize = 27.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.onSurface,
                                lineHeight = 29.sp,
                            )
                            if (key.sub.isNotEmpty()) {
                                Text(
                                    text = key.sub,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = 1.4.sp,
                                    color = colors.onSurfaceVariant,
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
private fun DialPadActions(digitsEntered: Boolean, onPlaceCall: () -> Unit, onAddToContacts: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = onPlaceCall,
            enabled = digitsEntered,
            modifier = Modifier.weight(1f).heightIn(min = 52.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AVaultCallGreen,
                contentColor = AVaultOnGreen,
                disabledContainerColor = colors.surfaceVariant,
                disabledContentColor = colors.onSurfaceVariant,
            ),
        ) {
            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(20.dp))
            Text(stringResource(R.string.dialer_call), Modifier.padding(start = 8.dp))
        }
        if (digitsEntered) {
            FilledTonalIconButton(onClick = onAddToContacts, modifier = Modifier.size(52.dp)) {
                Icon(Icons.Rounded.PersonAdd, contentDescription = stringResource(R.string.keypad_add_to_contacts))
            }
        }
    }
}
