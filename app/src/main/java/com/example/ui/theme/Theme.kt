/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.model.ThemeMode

private val NightNoorColorScheme = darkColorScheme(
    primary = Gold,
    onPrimary = Midnight,
    primaryContainer = DeepEmerald,
    onPrimaryContainer = SoftGold,
    secondary = EmeraldGlow,
    onSecondary = Midnight,
    secondaryContainer = EmeraldDark,
    onSecondaryContainer = Ivory,
    tertiary = DawnRose,
    onTertiary = Midnight,
    tertiaryContainer = DawnViolet,
    onTertiaryContainer = Ivory,
    background = Midnight,
    onBackground = Ivory,
    surface = MidnightElevated,
    onSurface = Ivory,
    surfaceVariant = Color(0xFF172644),
    onSurfaceVariant = MutedTextDark,
    outline = Color(0x4DD9B45A),
    outlineVariant = Color(0x26D9B45A),
    error = CrimsonSoft,
    onError = Midnight
)

private val OledBlackColorScheme = darkColorScheme(
    primary = Gold,
    onPrimary = OledBlack,
    primaryContainer = EmeraldDark,
    onPrimaryContainer = SoftGold,
    secondary = EmeraldGlow,
    onSecondary = OledBlack,
    secondaryContainer = Color(0xFF082920),
    onSecondaryContainer = Ivory,
    tertiary = DawnRose,
    onTertiary = OledBlack,
    tertiaryContainer = Color(0xFF281F44),
    onTertiaryContainer = Ivory,
    background = OledBlack,
    onBackground = Ivory,
    surface = OledElevated,
    onSurface = Ivory,
    surfaceVariant = Color(0xFF121622),
    onSurfaceVariant = MutedTextDark,
    outline = Color(0x59D9B45A),
    outlineVariant = Color(0x2ED9B45A),
    error = CrimsonSoft,
    onError = OledBlack
)

private val SaharLightColorScheme = lightColorScheme(
    primary = DeepEmerald,
    onPrimary = Ivory,
    primaryContainer = Color(0xFFD6EDE5),
    onPrimaryContainer = EmeraldDark,
    secondary = Gold,
    onSecondary = Midnight,
    secondaryContainer = Color(0xFFF6EACC),
    onSecondaryContainer = DeepText,
    tertiary = DawnViolet,
    onTertiary = Ivory,
    tertiaryContainer = Color(0xFFEAE5F5),
    onTertiaryContainer = DeepText,
    background = Ivory,
    onBackground = DeepText,
    surface = Color(0xFFFFFFFF),
    onSurface = DeepText,
    surfaceVariant = IvorySurface,
    onSurfaceVariant = MutedTextLight,
    outline = Color(0x66B89238),
    outlineVariant = Color(0x33B89238),
    error = Color(0xFFB3261E),
    onError = Color.White
)

private val SepiaColorScheme = lightColorScheme(
    primary = DeepEmerald,
    onPrimary = Ivory,
    primaryContainer = Color(0xFFDAD5BF),
    onPrimaryContainer = SepiaText,
    secondary = SepiaGold,
    onSecondary = Ivory,
    secondaryContainer = Color(0xFFE7D9B8),
    onSecondaryContainer = SepiaText,
    tertiary = DawnViolet,
    onTertiary = Ivory,
    tertiaryContainer = Color(0xFFE3DAC9),
    onTertiaryContainer = SepiaText,
    background = SepiaBg,
    onBackground = SepiaText,
    surface = SepiaElevated,
    onSurface = SepiaText,
    surfaceVariant = Color(0xFFE6DAC0),
    onSurfaceVariant = SepiaMuted,
    outline = Color(0x739C7221),
    outlineVariant = Color(0x3D9C7221),
    error = Color(0xFF9E2A2B),
    onError = Color.White
)

private val SaharNoorShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Immutable
data class SaharNoorExtendedColors(
    val isDark: Boolean,
    val isOled: Boolean = false,
    val isSepia: Boolean = false,
    val easyMode: Boolean = false,
    val reduceMotion: Boolean = false,
    val glassSurface: Color,
    val glassBorder: Color,
    val goldAccent: Color,
    val softGold: Color,
    val emeraldGlow: Color,
    val subtleText: Color,
    val cardElevated: Color
)

val LocalSaharColors = staticCompositionLocalOf {
    SaharNoorExtendedColors(
        isDark = true,
        glassSurface = MidnightCard,
        glassBorder = Color(0x45D9B45A),
        goldAccent = Gold,
        softGold = SoftGold,
        emeraldGlow = EmeraldGlow,
        subtleText = MutedTextDark,
        cardElevated = MidnightElevated
    )
}

@Composable
fun SaharNoorTheme(
    themeMode: ThemeMode = ThemeMode.NIGHT_NOOR,
    easyMode: Boolean = false,
    reduceMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val resolvedMode = when (themeMode) {
        ThemeMode.AUTO -> if (systemDark) ThemeMode.NIGHT_NOOR else ThemeMode.SAHAR_LIGHT
        else -> themeMode
    }
    val useDark = resolvedMode == ThemeMode.NIGHT_NOOR || resolvedMode == ThemeMode.OLED_BLACK

    val targetScheme = when (resolvedMode) {
        ThemeMode.NIGHT_NOOR -> NightNoorColorScheme
        ThemeMode.OLED_BLACK -> OledBlackColorScheme
        ThemeMode.SAHAR_LIGHT -> SaharLightColorScheme
        ThemeMode.SEPIA -> SepiaColorScheme
        ThemeMode.AUTO -> if (systemDark) NightNoorColorScheme else SaharLightColorScheme
    }

    val animDuration = if (reduceMotion) 80 else 320
    val animatedBg by animateColorAsState(targetScheme.background, tween(animDuration), label = "themeBg")
    val animatedSurface by animateColorAsState(targetScheme.surface, tween(animDuration), label = "themeSurf")
    val colorScheme = targetScheme.copy(background = animatedBg, surface = animatedSurface)

    val extendedColors = when (resolvedMode) {
        ThemeMode.OLED_BLACK -> SaharNoorExtendedColors(
            isDark = true,
            isOled = true,
            easyMode = easyMode,
            reduceMotion = reduceMotion,
            glassSurface = OledGlass,
            glassBorder = Color(0x52D9B45A),
            goldAccent = Gold,
            softGold = SoftGold,
            emeraldGlow = EmeraldGlow,
            subtleText = MutedTextDark,
            cardElevated = OledElevated
        )
        ThemeMode.NIGHT_NOOR, ThemeMode.AUTO -> SaharNoorExtendedColors(
            isDark = true,
            easyMode = easyMode,
            reduceMotion = reduceMotion,
            glassSurface = Color(0xBF12203B),
            glassBorder = Color(0x47D9B45A),
            goldAccent = Gold,
            softGold = SoftGold,
            emeraldGlow = EmeraldGlow,
            subtleText = MutedTextDark,
            cardElevated = MidnightElevated
        )
        ThemeMode.SEPIA -> SaharNoorExtendedColors(
            isDark = false,
            isSepia = true,
            easyMode = easyMode,
            reduceMotion = reduceMotion,
            glassSurface = SepiaCard,
            glassBorder = Color(0x669C7221),
            goldAccent = SepiaGold,
            softGold = Color(0xFFDFBE6F),
            emeraldGlow = DeepEmerald,
            subtleText = SepiaMuted,
            cardElevated = SepiaElevated
        )
        ThemeMode.SAHAR_LIGHT -> SaharNoorExtendedColors(
            isDark = false,
            easyMode = easyMode,
            reduceMotion = reduceMotion,
            glassSurface = Color(0xD9FFFFFF),
            glassBorder = Color(0x52B68E35),
            goldAccent = Color(0xFFB2872C),
            softGold = Color(0xFFDFBE6F),
            emeraldGlow = DeepEmerald,
            subtleText = MutedTextLight,
            cardElevated = Color(0xFFFAF5E8)
        )
    }

    // Scale typography cleanly in Easy Mode for elders
    val scale = if (easyMode) 1.22f else 1.0f
    val scaledTypography = rememberScaledTypography(SaharNoorTypography, scale)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !useDark
                    isAppearanceLightNavigationBars = !useDark
                }
            }
        }
    }

    CompositionLocalProvider(LocalSaharColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = scaledTypography,
            shapes = SaharNoorShapes,
            content = content
        )
    }
}

private fun rememberScaledTypography(base: Typography, scale: Float): Typography {
    if (scale == 1.0f) return base
    return base.copy(
        displayLarge = base.displayLarge.copy(fontSize = base.displayLarge.fontSize * scale),
        headlineMedium = base.headlineMedium.copy(fontSize = base.headlineMedium.fontSize * scale),
        titleLarge = base.titleLarge.copy(fontSize = base.titleLarge.fontSize * scale),
        titleMedium = base.titleMedium.copy(fontSize = base.titleMedium.fontSize * scale),
        bodyLarge = base.bodyLarge.copy(fontSize = base.bodyLarge.fontSize * scale),
        bodyMedium = base.bodyMedium.copy(fontSize = base.bodyMedium.fontSize * scale),
        labelLarge = base.labelLarge.copy(fontSize = base.labelLarge.fontSize * scale)
    )
}
