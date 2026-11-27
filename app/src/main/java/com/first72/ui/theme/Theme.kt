package com.first72.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val First72LightScheme = lightColorScheme(
    primary = BrandNavy,
    onPrimary = CardWhite,
    primaryContainer = BrandNavyContainer,
    onPrimaryContainer = BrandNavy,
    secondary = BrandOrange,
    onSecondary = CardWhite,
    secondaryContainer = BrandOrangeContainer,
    onSecondaryContainer = BrandNavy,
    tertiary = SafetyGreen,
    onTertiary = CardWhite,
    tertiaryContainer = SafetyGreenContainer,
    onTertiaryContainer = BrandNavy,
    error = EmergencyRed,
    onError = CardWhite,
    errorContainer = EmergencyRedContainer,
    onErrorContainer = BrandNavy,
    background = SoftBackground,
    onBackground = BrandNavy,
    surface = CardWhite,
    onSurface = BrandNavy,
    surfaceVariant = BrandNavyContainer,
    onSurfaceVariant = OnSoftMuted,
    outline = OutlineSoft,
    outlineVariant = OutlineVariantSoft,
)

private val First72DarkScheme = darkColorScheme(
    primary = BrandSky,
    onPrimary = BrandNavy,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = SafetyGreenContainer,
    secondary = BrandOrange,
    onSecondary = BrandNavy,
    error = EmergencyRedMuted,
    onError = CardWhite,
    errorContainer = DarkErrorContainer,
    onErrorContainer = EmergencyRedContainer,
    background = DarkBackground,
    onBackground = SoftBackground,
    surface = DarkSurface,
    onSurface = SoftBackground,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = OutlineSoft,
)

/** Unified radii — cards / chips / dialogs share this scale. */
private val First72Shapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun First72Theme(
    useDarkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (useDarkTheme) First72DarkScheme else First72LightScheme,
        typography = Typography,
        shapes = First72Shapes,
        content = content,
    )
}

@Composable
fun resolveUseDarkTheme(themePreferenceName: String?): Boolean {
    return when (themePreferenceName) {
        "System" -> isSystemInDarkTheme()
        else -> false
    }
}
