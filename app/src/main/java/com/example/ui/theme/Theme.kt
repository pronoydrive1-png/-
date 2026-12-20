package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val HatekhoriColorScheme = lightColorScheme(
    primary = RosePink,
    onPrimary = SurfaceWhite,
    primaryContainer = RosePinkLight,
    onPrimaryContainer = RosePink,
    secondary = IndigoDeep,
    onSecondary = SurfaceWhite,
    secondaryContainer = IndigoSoft,
    onSecondaryContainer = IndigoDeep,
    tertiary = AmberGold,
    onTertiary = Slate900,
    tertiaryContainer = AmberLight,
    onTertiaryContainer = Slate800,
    background = RosePinkContainer,
    onBackground = Slate800,
    surface = SurfaceWhite,
    onSurface = Slate800,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate600,
    outline = Slate300,
    outlineVariant = Slate200,
    error = RosePink,
    onError = SurfaceWhite
)

private val HatekhoriShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun HatekhoriTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HatekhoriColorScheme,
        typography = AppTypography,
        shapes = HatekhoriShapes,
        content = content
    )
}
