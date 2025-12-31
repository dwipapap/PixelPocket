package com.pixelpocket.app.presentation.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ============================================
// PIXEL ART COLOR SCHEMES
// ============================================

private val PixelDarkColorScheme = darkColorScheme(
    primary = PixelBlue,
    onPrimary = PixelTextPrimary,
    primaryContainer = PixelBlueDark,
    onPrimaryContainer = PixelTextPrimary,
    secondary = PixelOrange,
    onSecondary = PixelTextInverted,
    secondaryContainer = PixelOrangeDark,
    onSecondaryContainer = PixelTextPrimary,
    tertiary = PixelYellow,
    onTertiary = PixelTextInverted,
    tertiaryContainer = PixelYellowDark,
    onTertiaryContainer = PixelTextInverted,
    error = PixelError,
    onError = PixelTextPrimary,
    errorContainer = PixelError.copy(alpha = 0.3f),
    onErrorContainer = PixelError,
    background = PixelCharcoal,
    onBackground = PixelTextPrimary,
    surface = PixelSurfaceDark,
    onSurface = PixelTextPrimary,
    surfaceVariant = PixelSurfaceMedium,
    onSurfaceVariant = PixelTextSecondary,
    outline = PixelBorderLight,
    outlineVariant = PixelBorderDark
)

private val PixelLightColorScheme = lightColorScheme(
    primary = PixelBlueDark,
    onPrimary = PixelTextPrimary,
    primaryContainer = PixelBlueLight,
    onPrimaryContainer = PixelTextInverted,
    secondary = PixelOrangeDark,
    onSecondary = PixelTextPrimary,
    secondaryContainer = PixelOrangeLight,
    onSecondaryContainer = PixelTextInverted,
    tertiary = PixelYellowDark,
    onTertiary = PixelTextInverted,
    tertiaryContainer = PixelYellowLight,
    onTertiaryContainer = PixelTextInverted,
    error = PixelError,
    onError = PixelTextPrimary,
    errorContainer = PixelError.copy(alpha = 0.2f),
    onErrorContainer = PixelError,
    background = PixelCharcoal,
    onBackground = PixelTextPrimary,
    surface = PixelSurfaceDark,
    onSurface = PixelTextPrimary,
    surfaceVariant = PixelSurfaceMedium,
    onSurfaceVariant = PixelTextSecondary,
    outline = PixelBorderLight,
    outlineVariant = PixelBorderDark
)

// Legacy color schemes for backwards compatibility
private val DarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = CreamBackground,
    primaryContainer = ElectricBlue.copy(alpha = 0.3f),
    onPrimaryContainer = CreamBackground,
    secondary = BrightOrange,
    onSecondary = SoftBlack,
    secondaryContainer = BrightOrange.copy(alpha = 0.3f),
    onSecondaryContainer = CreamBackground,
    tertiary = VividYellow,
    onTertiary = SoftBlack,
    tertiaryContainer = VividYellow.copy(alpha = 0.3f),
    onTertiaryContainer = CreamBackground,
    error = SellingFastRed,
    onError = CreamBackground,
    errorContainer = SellingFastRed.copy(alpha = 0.3f),
    onErrorContainer = SellingFastRed,
    background = DarkNavy,
    onBackground = CreamBackground,
    surface = DeepCharcoal,
    onSurface = CreamBackground,
    surfaceVariant = SoftBlack,
    onSurfaceVariant = CreamBackground.copy(alpha = 0.7f),
    outline = SoftGray.copy(alpha = 0.2f),
    outlineVariant = SoftGray.copy(alpha = 0.1f)
)

private val LightColorScheme = lightColorScheme(
    primary = PastelPink,
    onPrimary = DarkText,
    primaryContainer = PastelPinkDark,
    onPrimaryContainer = DarkText,
    secondary = PastelPurple,
    onSecondary = DarkText,
    secondaryContainer = PastelLavender,
    onSecondaryContainer = DarkText,
    tertiary = PastelMint,
    onTertiary = DarkText,
    tertiaryContainer = PastelBlue,
    onTertiaryContainer = DarkText,
    error = ExpenseRed,
    onError = CreamWhite,
    errorContainer = ExpenseRed.copy(alpha = 0.2f),
    onErrorContainer = ExpenseRed,
    background = CreamWhite,
    onBackground = DarkText,
    surface = CreamWhite,
    onSurface = DarkText,
    surfaceVariant = SoftGray,
    onSurfaceVariant = MediumGray,
    outline = LightGray,
    outlineVariant = LightGray.copy(alpha = 0.5f)
)

// ============================================
// PIXEL THEME COMPOSABLE
// ============================================

@Composable
fun PixelPocketTheme(
    darkTheme: Boolean = true,
    usePixelTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (usePixelTheme) {
        if (darkTheme) PixelDarkColorScheme else PixelLightColorScheme
    } else {
        if (darkTheme) DarkColorScheme else LightColorScheme
    }

    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
