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
import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = MetallicGold,
    secondary = RoyalBluePrimary,
    tertiary = RoyalBlueLight,
    background = DeepCharcoal,
    surface = WarmSlate,
    onPrimary = OnGold,
    onSecondary = OnBlue,
    onBackground = Color.White,
    onSurface = Color.White,
    primaryContainer = RoyalBluePrimary,
    onPrimaryContainer = Color.White
  )

private val LightColorScheme =
  darkColorScheme(
    primary = MetallicGold,
    secondary = RoyalBluePrimary,
    tertiary = RoyalBlueLight,
    background = DeepCharcoal,
    surface = WarmSlate,
    onPrimary = OnGold,
    onSecondary = OnBlue,
    onBackground = Color.White,
    onSurface = Color.White,
    primaryContainer = RoyalBluePrimary,
    onPrimaryContainer = Color.White
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Use our custom luxury colors by default rather than Android 12+ dynamic colors
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
