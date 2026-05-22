package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = DarkSagePrimary,
    secondary = DarkSageSecondary,
    tertiary = DarkSageTertiary,
    background = DarkBackground,
    surface = DarkSurface,
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onTertiary = Color.Black,
    onBackground = DarkTextLight,
    onSurface = DarkTextLight,
    surfaceVariant = DarkSurface,
    onSurfaceVariant = DarkTextLight
)

private val LightColorScheme = lightColorScheme(
    primary = LightSagePrimary,
    secondary = LightSageSecondary,
    tertiary = LightSageTertiary,
    background = LightBackground,
    surface = LightSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = LightTextDark,
    onSurface = LightTextDark,
    surfaceVariant = LightSecondarySurface,
    onSurfaceVariant = LightTextDark
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
