package com.example.spendmoney.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = OnPrimaryBlue,
    primaryContainer = PrimaryContainerBlue,
    onPrimaryContainer = OnPrimaryContainerBlue,
    secondary = PrimaryBlue,
    onSecondary = OnPrimaryBlue,
    secondaryContainer = PrimaryContainerBlue,
    onSecondaryContainer = OnPrimaryContainerBlue,
    background = BackgroundGray,
    onBackground = OnBackgroundDark,
    surface = SurfaceWhite,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantGray,
    onSurfaceVariant = OnSurfaceVariantGray,
    outline = OutlineGray,
    outlineVariant = OutlineGray,
    error = ErrorRed,
    onError = SurfaceWhite,
    errorContainer = ErrorContainerRed,
    onErrorContainer = OnErrorContainerRed,
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryBlueDark,
    onPrimary = OnPrimaryBlueDark,
    primaryContainer = OnPrimaryContainerBlue,
    onPrimaryContainer = PrimaryContainerBlue,
    secondary = PrimaryBlueDark,
    onSecondary = OnPrimaryBlueDark,
    secondaryContainer = OnPrimaryContainerBlue,
    onSecondaryContainer = PrimaryContainerBlue,
    background = DarkBackground,
    onBackground = BackgroundGray,
    surface = DarkSurface,
    onSurface = BackgroundGray,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutline,
    error = ErrorRedDark,
    onError = OnErrorDark,
    errorContainer = OnErrorContainerRed,
    onErrorContainer = ErrorContainerRed,
)

@Composable
fun SpendMoneyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
