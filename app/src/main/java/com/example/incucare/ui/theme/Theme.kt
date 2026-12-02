package com.example.incucare.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val IncuCareDarkColorScheme = darkColorScheme(
    primary = MintGreen,
    onPrimary = Color.Black,
    primaryContainer = MintGreenAlpha15,
    onPrimaryContainer = MintGreen,
    secondary = CyanBlue,
    onSecondary = Color.Black,
    tertiary = AmberOrange,
    background = DarkBg,
    onBackground = TextPrimary,
    surface = DarkCardBg,
    onSurface = TextPrimary,
    surfaceVariant = SecondaryCardBg,
    onSurfaceVariant = TextSecondary,
    outline = DarkCardBorder
)

@Composable
fun IncuCareTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = IncuCareDarkColorScheme,
        typography = Typography,
        content = content
    )
}
