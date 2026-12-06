package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BlockRescueColorScheme = lightColorScheme(
    primary = WoodBannerMid,
    onPrimary = Color.White,
    primaryContainer = WoodBannerLight,
    onPrimaryContainer = WoodBorderDeep,
    secondary = MeadowGreenMid,
    onSecondary = Color.White,
    secondaryContainer = MeadowGreenLight,
    onSecondaryContainer = Color(0xFF0F3808),
    tertiary = SkyBlueTop,
    onTertiary = Color.White,
    background = SkyBlueTop,
    onBackground = WoodBorderDeep,
    surface = CreamPanelBg,
    onSurface = WoodBorderDeep,
    surfaceVariant = Color(0xFFF3E2C3),
    onSurfaceVariant = WoodBannerDark
)

@Composable
fun BlockRescueTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BlockRescueColorScheme,
        typography = Typography,
        content = content
    )
}
