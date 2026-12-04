package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val TallerFixLightColorScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = Color.White,
    primaryContainer = CobaltContainer,
    onPrimaryContainer = OnCobaltContainer,
    secondary = TechCyanSecondary,
    onSecondary = Color.White,
    secondaryContainer = TechCyanContainer,
    onSecondaryContainer = OnTechCyanContainer,
    tertiary = EmeraldGreen,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldGreenContainer,
    onTertiaryContainer = OnEmeraldContainer,
    background = WorkshopBackground,
    onBackground = InkPrimary,
    surface = WorkshopSurface,
    onSurface = InkPrimary,
    surfaceVariant = WorkshopSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    outline = InkOutline,
    outlineVariant = InkOutlineStrong,
    error = CrimsonRed,
    onError = Color.White,
    errorContainer = CrimsonRedContainer,
    onErrorContainer = OnCrimsonContainer
)

val TallerFixShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun TallerFixTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TallerFixLightColorScheme,
        typography = TallerFixTypography,
        shapes = TallerFixShapes,
        content = content
    )
}
