package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = BentoDarkPrimaryBlue,
    secondary = BentoDarkLightBlue,
    tertiary = BentoDarkDarkBlueText,
    background = BentoDarkBg,
    surface = BentoDarkBg,
    onPrimary = BentoDarkBg,
    onSecondary = BentoDarkTextLight,
    onBackground = BentoDarkTextLight,
    onSurface = BentoDarkTextLight,
    surfaceVariant = BentoGrayContainer,
    onSurfaceVariant = BentoGrayText,
    outline = BentoBorder
  )

private val LightColorScheme =
  lightColorScheme(
    primary = BentoPrimaryBlue,
    primaryContainer = BentoLightBlue,
    onPrimaryContainer = BentoDarkBlueText,
    secondary = BentoPrimaryBlue,
    secondaryContainer = BentoLightBlue,
    onSecondaryContainer = BentoDarkBlueText,
    tertiary = BentoGrayContainer,
    background = BentoBg,
    surface = BentoBg,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = BentoTextDark,
    onSurface = BentoTextDark,
    surfaceVariant = BentoGrayContainer,
    onSurfaceVariant = BentoGrayText,
    outline = BentoBorder
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false, // Set to false to strictly lock in the gorgeous Bento palette
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
