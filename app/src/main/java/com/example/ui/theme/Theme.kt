package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme =
  darkColorScheme(
    primary = GlowNeonLime,
    secondary = GlowSoftPurple,
    tertiary = FrostWhite,
    background = DeepMatteBlack,
    surface = DarkSurface,
    onPrimary = DeepMatteBlack,
    onSecondary = DeepMatteBlack,
    onBackground = FrostWhite,
    onSurface = FrostWhite,
    surfaceVariant = CardBackground,
    onSurfaceVariant = FrostWhite
  )

private val LightColorScheme = DarkColorScheme // Keep premium dark theme consistent as desired by VONIK

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force DarkTheme for VONIK
  dynamicColor: Boolean = false, // Always keep custom premium brand scheme
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
