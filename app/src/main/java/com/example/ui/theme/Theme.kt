package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = FireRedPrimary,
    onPrimary = FireRedOnPrimary,
    primaryContainer = FireRedContainer,
    onPrimaryContainer = FireRedOnContainer,
    secondary = FlameOrangeSecondary,
    secondaryContainer = FlameOrangeContainer,
    tertiary = SafetyTealTertiary,
    background = Slate900,
    surface = Slate800,
    surfaceVariant = Slate700,
    onBackground = MinimalSurface,
    onSurface = MinimalSurface,
    outline = Slate500,
    outlineVariant = Slate700
  )

private val LightColorScheme =
  lightColorScheme(
    primary = FireRedPrimary,
    onPrimary = FireRedOnPrimary,
    primaryContainer = FireRedContainer,
    onPrimaryContainer = FireRedOnContainer,
    secondary = FlameOrangeSecondary,
    secondaryContainer = FlameOrangeContainer,
    onSecondaryContainer = FlameOrangeOnContainer,
    tertiary = SafetyTealTertiary,
    tertiaryContainer = SafetyTealContainer,
    onTertiaryContainer = SafetyTealOnContainer,
    background = MinimalBackground,
    surface = MinimalSurface,
    surfaceVariant = MinimalSurfaceVariant,
    onBackground = Slate900,
    onSurface = Slate900,
    onSurfaceVariant = Slate500,
    outline = MinimalBorder,
    outlineVariant = MinimalBorder
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+
  dynamicColor: Boolean = false, // Force consistent Clean Minimalism theme
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

