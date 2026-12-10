package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PakWorldDarkScheme = darkColorScheme(
    primary = PakEmerald,
    onPrimary = ObsidianBg,
    primaryContainer = PakEmeraldDim,
    onPrimaryContainer = PakEmeraldBright,
    secondary = SandstoneGold,
    onSecondary = ObsidianBg,
    secondaryContainer = SandstoneGoldDim,
    onSecondaryContainer = SandstoneGoldSoft,
    tertiary = GizmoCyan,
    onTertiary = ObsidianBg,
    tertiaryContainer = GizmoCyanDim,
    onTertiaryContainer = TextPrimary,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateSurfaceVariant,
    surfaceContainerHigh = SlateSurfaceElevated,
    outline = SlateBorder,
    outlineVariant = TextMuted,
    error = ErrorCrimson,
    onError = ObsidianBg
)

val PakWorldShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun PakWorldTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PakWorldDarkScheme,
        typography = PakWorldTypography,
        shapes = PakWorldShapes,
        content = content
    )
}
