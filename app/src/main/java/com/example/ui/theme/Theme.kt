package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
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

private val SaharNoorShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Immutable
data class SaharNoorExtendedColors(
    val isDark: Boolean,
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
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.NIGHT_NOOR -> true
        ThemeMode.SAHAR_LIGHT -> false
        ThemeMode.AUTO -> systemDark
    }

    val colorScheme = if (useDark) NightNoorColorScheme else SaharLightColorScheme
    val extendedColors = if (useDark) {
        SaharNoorExtendedColors(
            isDark = true,
            glassSurface = Color(0xBF12203B),
            glassBorder = Color(0x47D9B45A),
            goldAccent = Gold,
            softGold = SoftGold,
            emeraldGlow = EmeraldGlow,
            subtleText = MutedTextDark,
            cardElevated = MidnightElevated
        )
    } else {
        SaharNoorExtendedColors(
            isDark = false,
            glassSurface = Color(0xD9FFFFFF),
            glassBorder = Color(0x52B68E35),
            goldAccent = Color(0xFFB2872C),
            softGold = Color(0xFFDFBE6F),
            emeraldGlow = DeepEmerald,
            subtleText = MutedTextLight,
            cardElevated = Color(0xFFFAF5E8)
        )
    }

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
            typography = SaharNoorTypography,
            shapes = SaharNoorShapes,
            content = content
        )
    }
}
