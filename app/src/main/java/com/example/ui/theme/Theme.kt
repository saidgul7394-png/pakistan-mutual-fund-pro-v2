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
    primary = Green80,
    secondary = GreenGrey80,
    tertiary = Gold80,
    background = Color(0xFF0C1410),
    surface = Color(0xFF14241C),
    onBackground = Color(0xFFE8F5E9),
    onSurface = Color(0xFFE8F5E9)
  )

private val LightColorScheme =
  lightColorScheme(
    primary = Green40,
    secondary = GreenGrey40,
    tertiary = Gold40,
    background = Color(0xFFF1F8F5),
    surface = Color(0xFFFFFFFF),
    onBackground = Color(0xFF0F261B),
    onSurface = Color(0xFF0F261B)
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+
  dynamicColor: Boolean = true,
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
