package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val TropicColorScheme = darkColorScheme(
    primary = TropicalCoral,
    onPrimary = Color.White,
    primaryContainer = TropicalCoralDark,
    onPrimaryContainer = SunlitSand,
    secondary = LagoonTurquoise,
    onSecondary = DeepOcean,
    secondaryContainer = LagoonTeal,
    onSecondaryContainer = CreamText,
    tertiary = MangoGold,
    onTertiary = DeepOcean,
    tertiaryContainer = MangoAmber,
    onTertiaryContainer = Color.White,
    background = DeepOcean,
    onBackground = CreamText,
    surface = DeepLagoonSurface,
    onSurface = CreamText,
    surfaceVariant = Color(0xFF124E63),
    onSurfaceVariant = SoftMintText,
    outline = Color(0x667CEFE6),
    error = Color(0xFFFF5E6C),
    onError = Color.White,
)

private val TropicShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun TropicCrushTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = TropicColorScheme,
        typography = TropicTypography,
        shapes = TropicShapes,
        content = content,
    )
}
