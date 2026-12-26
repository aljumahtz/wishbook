package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NeemaLuxuryLightColorScheme = lightColorScheme(
    primary = VelvetRose,
    onPrimary = PureSilkWhite,
    primaryContainer = BlushPink,
    onPrimaryContainer = VelvetRoseDeep,
    secondary = ChampagneGold,
    onSecondary = EspressoInk,
    secondaryContainer = PaleGold,
    onSecondaryContainer = EspressoInk,
    tertiary = RoseGold,
    onTertiary = PureSilkWhite,
    tertiaryContainer = WhisperPink,
    onTertiaryContainer = VelvetRoseDeep,
    background = IvoryPaper,
    onBackground = EspressoInk,
    surface = IvoryPaper,
    onSurface = EspressoInk,
    surfaceVariant = CreamParchment,
    onSurfaceVariant = PlumInk,
    outline = RoseGold.copy(alpha = 0.45f),
    outlineVariant = PaperShadowEdge
)

private val NeemaLuxuryShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NeemaBookTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NeemaLuxuryLightColorScheme,
        typography = AppTypography,
        shapes = NeemaLuxuryShapes,
        content = content
    )
}
