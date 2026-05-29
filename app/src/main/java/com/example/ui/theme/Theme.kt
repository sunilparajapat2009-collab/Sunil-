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
    primary = SunsetOrange,
    secondary = DeepBlue,
    tertiary = SoftGold,
    background = DarkBackground,
    surface = DarkSurface,
    onPrimary = SolidWhite,
    onSecondary = SolidWhite,
    onBackground = SolidWhite,
    onSurface = SolidWhite
  )

private val LightColorScheme =
  lightColorScheme(
    primary = DeepBlue,
    secondary = SunsetOrange,
    tertiary = SoftGold,
    background = LightGrey,
    surface = SolidWhite,
    onPrimary = SolidWhite,
    onSecondary = SolidWhite,
    onBackground = DarkBlueText,
    onSurface = DarkBlueText
  )

@Composable
fun ReelYatraTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
