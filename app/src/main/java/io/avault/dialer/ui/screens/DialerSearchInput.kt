/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController

/**
 * Echo IME edits immediately. Combined search results may be several keystrokes behind.
 * On restoration, republish the saved text once, never feed older results into the field.
 */
@Composable
internal fun rememberDialerSearchInput(
    modelQuery: String,
    onSearchChange: (String) -> Unit,
): MutableState<String> {
    val text = rememberSaveable { mutableStateOf(modelQuery) }
    LaunchedEffect(Unit) {
        if (text.value != modelQuery) onSearchChange(text.value)
    }
    return text
}

/** Consume a toolbar tap once the animated field is attached. Restored queries never request focus. */
@Composable
internal fun Modifier.focusOnSearchOpen(requested: Boolean, onConsumed: () -> Unit): Modifier {
    val requester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(requested) {
        if (requested) {
            requester.requestFocus()
            keyboard?.show()
            onConsumed()
        }
    }
    return focusRequester(requester)
}
