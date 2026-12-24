package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val VidyoxaLightColorScheme = lightColorScheme(
    primary = VidyoxaIndigo,
    onPrimary = Color.White,
    primaryContainer = VidyoxaIndigoSoft,
    onPrimaryContainer = VidyoxaIndigo,
    secondary = VidyoxaSlate700,
    onSecondary = Color.White,
    secondaryContainer = VidyoxaSurfaceAlt,
    onSecondaryContainer = VidyoxaSlate900,
    tertiary = VidyoxaEmerald,
    onTertiary = Color.White,
    tertiaryContainer = VidyoxaEmeraldSoft,
    onTertiaryContainer = VidyoxaEmerald,
    background = VidyoxaCanvas,
    onBackground = VidyoxaSlate900,
    surface = VidyoxaSurface,
    onSurface = VidyoxaSlate900,
    surfaceVariant = VidyoxaSurfaceAlt,
    onSurfaceVariant = VidyoxaSlate600,
    outline = VidyoxaBorder,
    outlineVariant = VidyoxaBorder,
    error = VidyoxaRose,
    onError = Color.White,
    errorContainer = VidyoxaRoseSoft,
    onErrorContainer = VidyoxaRose
)

private val VidyoxaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun VidyoxaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = VidyoxaLightColorScheme,
        typography = VidyoxaTypography,
        shapes = VidyoxaShapes,
        content = content
    )
}
