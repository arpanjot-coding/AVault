/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later,
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package io.avault.dialer.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = AVaultBrandBlue,
    onPrimary = AVaultOnAccentBlue,
    primaryContainer = AVaultAccentBlueContainer,
    onPrimaryContainer = AVaultAccentBlueText,

    secondary = AVaultGreen,
    onSecondary = AVaultOnGreen,
    secondaryContainer = AVaultGreenContainerDark,
    onSecondaryContainer = AVaultDarkOnSecondaryContainer,

    tertiary = AVaultAccentBlue,
    onTertiary = AVaultOnAccentBlue,

    background = AVaultDarkBackground,
    onBackground = AVaultTextPrimary,

    surface = AVaultDarkCard,
    onSurface = AVaultTextPrimary,

    surfaceVariant = AVaultDarkCardElevated,
    onSurfaceVariant = AVaultTextSecondary,

    surfaceContainer = AVaultDarkCard,
    surfaceContainerLow = AVaultDarkBackground,
    surfaceContainerHigh = AVaultDarkCardElevated,

    outline = AVaultBorder,
    outlineVariant = AVaultDarkOutlineVariant,

    error = AVaultDarkError,
    onError = AVaultDarkOnError,
    errorContainer = AVaultDarkErrorContainer,
    onErrorContainer = AVaultDarkOnErrorContainer,
)

private val LightColorScheme = lightColorScheme(
    primary = AVaultLightPrimary,
    onPrimary = AVaultWhite,
    primaryContainer = AVaultLightPrimaryContainer,
    onPrimaryContainer = AVaultLightOnPrimaryContainer,

    secondary = AVaultLightSecondary,
    onSecondary = AVaultWhite,
    secondaryContainer = AVaultLightSecondaryContainer,
    onSecondaryContainer = AVaultLightOnSecondaryContainer,

    tertiary = AVaultLightTertiary,
    onTertiary = AVaultWhite,

    background = AVaultLightBackground,
    onBackground = AVaultLightOnBackground,

    surface = AVaultLightSurface,
    onSurface = AVaultLightOnBackground,

    surfaceVariant = AVaultLightSurfaceVariant,
    onSurfaceVariant = AVaultLightOnSurfaceVariant,

    surfaceContainer = AVaultLightSurface,
    surfaceContainerLow = AVaultLightBackground,
    surfaceContainerHigh = AVaultLightSurfaceContainerHigh,

    outline = AVaultLightOutline,
    outlineVariant = AVaultLightOutlineVariant,

    error = AVaultRed,
    onError = AVaultWhite,
    errorContainer = AVaultLightErrorContainer,
    onErrorContainer = AVaultLightOnErrorContainer,
)

@Composable
fun AVaultTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
