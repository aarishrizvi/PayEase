package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = PurplePrimary,
    onPrimary = Color.White,
    primaryContainer = IndigoLight,
    onPrimaryContainer = PurpleTertiary,
    secondary = PurpleSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE8E5FF),
    onSecondaryContainer = IndigoDark,
    tertiary = AccentCyan,
    onTertiary = Color.White,
    background = IndigoSurface,
    onBackground = NeutralDark,
    surface = NeutralCardBg,
    onSurface = NeutralDark,
    surfaceVariant = Color(0xFFF3F4F6),
    onSurfaceVariant = NeutralMedium,
    outline = NeutralBorder,
    error = AccentRed,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = PurpleSecondary,
    onPrimary = Color.White,
    primaryContainer = PurpleTertiary,
    onPrimaryContainer = Color(0xFFE0D8FF),
    secondary = PurplePrimary,
    onSecondary = Color.White,
    secondaryContainer = DarkCard,
    onSecondaryContainer = Color(0xFFCCC2DC),
    tertiary = AccentCyan,
    onTertiary = Color.Black,
    background = DarkBackground,
    onBackground = Color(0xFFE6E1E5),
    surface = DarkSurface,
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = DarkCard,
    onSurfaceVariant = Color(0xFFCAC4D0),
    outline = DarkBorder,
    error = AccentRed,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
