package com.first72.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Mockup-aligned palette: navy / orange / green / red on a soft cool background.
 * Emergency red stays reserved for SOS / critical callouts.
 * Logo v3 wordmark “72” / medical-plus accents use [BrandLogoRed], not BrandOrange.
 */
val EmergencyRed = Color(0xFFD32F2F)
val SafetyGreen = Color(0xFF2E7D4F)
val SoftBackground = Color(0xFFEEF3F8)
val SoftBackgroundBottom = Color(0xFFF7FAFC)
val CardWhite = Color(0xFFFFFFFF)
val DeepForest = Color(0xFF0D2137)

/** Soft supporting tints. */
val SafetyGreenContainer = Color(0xFFE3F5EA)
val SafetyGreenMuted = Color(0xFF4A9A6A)
val EmergencyRedContainer = Color(0xFFFDECEC)
val EmergencyRedMuted = Color(0xFFE05555)
val OutlineSoft = Color(0xFFB0BEC8)
val OutlineVariantSoft = Color(0xFFD6DEE6)
val SecondaryContainerSoft = Color(0xFFDCE6F0)
val OnSoftMuted = Color(0xFF4A5A6A)

/** Brand mark + mockup action tiles. */
val BrandNavy = Color(0xFF0D2137)
val BrandNavyContainer = Color(0xFFE8EEF5)
/** Logo v3 accent (72 / medical plus / swoosh) — sampled from first72-logo-v3.png. */
val BrandLogoRed = Color(0xFFD1010C)
val BrandOrange = Color(0xFFE8792F)
val BrandOrangeContainer = Color(0xFFFFF0E4)
val BrandSky = Color(0xFF5B8DEF)
val BrandSkyContainer = Color(0xFFE8F0FE)

/** Dark-scheme companions (theme still defaults light; used only if System dark). */
val DarkPrimaryContainer = Color(0xFF1A3A2E)
val DarkSecondary = Color(0xFFC3D2CB)
val DarkErrorContainer = Color(0xFF4A2222)
val DarkBackground = Color(0xFF0F1720)
val DarkSurface = Color(0xFF1A2330)
val DarkSurfaceVariant = Color(0xFF243041)
val DarkOnSurfaceVariant = Color(0xFFC3CEC9)
