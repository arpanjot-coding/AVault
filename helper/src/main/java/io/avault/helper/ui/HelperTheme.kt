/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

object HelperPalette {
    val DarkPrimary = Color(0xFF5390F5)
    val DarkPrimaryContainer = Color(0xFF1B2E4B)
    val DarkOnPrimaryContainer = Color(0xFFDCE9FF)
    val DarkSecondary = Color(0xFF6FE0B4)
    val DarkOnSecondary = Color(0xFF022C22)
    val DarkSecondaryContainer = Color(0xFF1E293B)
    val DarkOnSecondaryContainer = Color(0xFFE2E8F0)
    val DarkBackground = Color(0xFF070A0F)
    val DarkOnPrimary = DarkBackground
    val DarkOnBackground = Color(0xFFF3F6FA)
    val DarkSurface = Color(0xFF141922)
    val DarkSurfaceVariant = Color(0xFF1D2430)
    val DarkOnSurfaceVariant = Color(0xFFA7B4C4)
    val DarkSurfaceContainerLow = Color(0xFF0E131B)
    val DarkSurfaceContainerHigh = Color(0xFF1D2430)
    val DarkSurfaceContainerHighest = Color(0xFF262F3D)
    val DarkOutline = Color(0xFF283242)
    val DarkOutlineVariant = Color(0xFF202937)
    val DarkError = Color(0xFFFF6B6B)
    val DarkOnError = Color(0xFF690005)
    val DarkErrorContainer = Color(0xFF3A1216)
    val DarkOnErrorContainer = Color(0xFFFFDAD6)

    val LightPrimary = Color(0xFF2E6CE6)
    val LightOnPrimary = Color(0xFFFFFFFF)
    val LightPrimaryContainer = Color(0xFFE3ECFF)
    val LightOnPrimaryContainer = Color(0xFF0F2D66)
    val LightSecondary = Color(0xFF0F773F)
    val LightOnSecondary = Color(0xFFFFFFFF)
    val LightSecondaryContainer = Color(0xFFE4EAF3)
    val LightOnSecondaryContainer = Color(0xFF1E293B)
    val LightBackground = Color(0xFFF3F5F8)
    val LightOnBackground = Color(0xFF11161F)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceVariant = Color(0xFFE9EDF3)
    val LightOnSurfaceVariant = Color(0xFF515E70)
    val LightSurfaceContainerLow = Color(0xFFF7F9FC)
    val LightSurfaceContainerHigh = Color(0xFFE5EAF2)
    val LightSurfaceContainerHighest = Color(0xFFDCE3EE)
    val LightOutline = Color(0xFFBDC7D4)
    val LightOutlineVariant = Color(0xFFE2E7EF)
    val LightError = Color(0xFFD93838)
    val LightOnError = Color(0xFFFFFFFF)
    val LightErrorContainer = Color(0xFFFFE5E5)
    val LightOnErrorContainer = Color(0xFF6E0F0F)
}

private val DarkScheme = darkColorScheme(
    primary = HelperPalette.DarkPrimary,
    onPrimary = HelperPalette.DarkOnPrimary,
    primaryContainer = HelperPalette.DarkPrimaryContainer,
    onPrimaryContainer = HelperPalette.DarkOnPrimaryContainer,
    secondary = HelperPalette.DarkSecondary,
    onSecondary = HelperPalette.DarkOnSecondary,
    secondaryContainer = HelperPalette.DarkSecondaryContainer,
    onSecondaryContainer = HelperPalette.DarkOnSecondaryContainer,
    tertiary = HelperPalette.DarkSecondary,
    onTertiary = HelperPalette.DarkOnSecondary,
    tertiaryContainer = HelperPalette.DarkSecondaryContainer,
    onTertiaryContainer = HelperPalette.DarkOnSecondaryContainer,
    background = HelperPalette.DarkBackground,
    onBackground = HelperPalette.DarkOnBackground,
    surface = HelperPalette.DarkSurface,
    onSurface = HelperPalette.DarkOnBackground,
    surfaceVariant = HelperPalette.DarkSurfaceVariant,
    onSurfaceVariant = HelperPalette.DarkOnSurfaceVariant,
    surfaceContainer = HelperPalette.DarkSurface,
    surfaceContainerLowest = HelperPalette.DarkBackground,
    surfaceContainerLow = HelperPalette.DarkSurfaceContainerLow,
    surfaceContainerHigh = HelperPalette.DarkSurfaceContainerHigh,
    surfaceContainerHighest = HelperPalette.DarkSurfaceContainerHighest,
    outline = HelperPalette.DarkOutline,
    outlineVariant = HelperPalette.DarkOutlineVariant,
    error = HelperPalette.DarkError,
    onError = HelperPalette.DarkOnError,
    errorContainer = HelperPalette.DarkErrorContainer,
    onErrorContainer = HelperPalette.DarkOnErrorContainer,
)

private val LightScheme = lightColorScheme(
    primary = HelperPalette.LightPrimary,
    onPrimary = HelperPalette.LightOnPrimary,
    primaryContainer = HelperPalette.LightPrimaryContainer,
    onPrimaryContainer = HelperPalette.LightOnPrimaryContainer,
    secondary = HelperPalette.LightSecondary,
    onSecondary = HelperPalette.LightOnSecondary,
    secondaryContainer = HelperPalette.LightSecondaryContainer,
    onSecondaryContainer = HelperPalette.LightOnSecondaryContainer,
    tertiary = HelperPalette.LightSecondary,
    onTertiary = HelperPalette.LightOnSecondary,
    tertiaryContainer = HelperPalette.LightSecondaryContainer,
    onTertiaryContainer = HelperPalette.LightOnSecondaryContainer,
    background = HelperPalette.LightBackground,
    onBackground = HelperPalette.LightOnBackground,
    surface = HelperPalette.LightSurface,
    onSurface = HelperPalette.LightOnBackground,
    surfaceVariant = HelperPalette.LightSurfaceVariant,
    onSurfaceVariant = HelperPalette.LightOnSurfaceVariant,
    surfaceContainer = HelperPalette.LightSurface,
    surfaceContainerLowest = HelperPalette.LightSurface,
    surfaceContainerLow = HelperPalette.LightSurfaceContainerLow,
    surfaceContainerHigh = HelperPalette.LightSurfaceContainerHigh,
    surfaceContainerHighest = HelperPalette.LightSurfaceContainerHighest,
    outline = HelperPalette.LightOutline,
    outlineVariant = HelperPalette.LightOutlineVariant,
    error = HelperPalette.LightError,
    onError = HelperPalette.LightOnError,
    errorContainer = HelperPalette.LightErrorContainer,
    onErrorContainer = HelperPalette.LightOnErrorContainer,
)

@Composable
fun HelperTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity()?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        content = content,
    )
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
