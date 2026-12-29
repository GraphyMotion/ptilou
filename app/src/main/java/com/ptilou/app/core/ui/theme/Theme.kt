package com.ptilou.app.core.ui.theme

import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PtilouColorScheme = lightColorScheme(
    primary = PtilouRed,
    onPrimary = PtilouSurface,
    secondary = PtilouBlue,
    secondaryContainer = PtilouBackground,
    tertiary = PtilouGreen,
    error = PtilouRed,
    background = PtilouBackground,
    onBackground = PtilouTextDark,
    surface = PtilouSurface,
    onSurface = PtilouTextDark,
    onSurfaceVariant = PtilouTextDark,
    surfaceContainerHigh = PtilouSurface // fond des boîtes de dialogue
)

// Coins coupés aux ciseaux : champs de saisie (extraSmall) et boîtes de dialogue (extraLarge).
private val PtilouShapes = Shapes(extraSmall = CutCornerShape(4.dp), extraLarge = CutCornerShape(10.dp))

@Composable
fun PtilouTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PtilouColorScheme,
        shapes = PtilouShapes,
        typography = PtilouTypography,
        content = content
    )
}
