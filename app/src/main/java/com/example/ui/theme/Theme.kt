package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ApexColorScheme = darkColorScheme(
    primary = ApexCrimson,
    onPrimary = OnApexCrimson,
    primaryContainer = ApexCrimsonContainer,
    onPrimaryContainer = OnApexCrimsonContainer,
    secondary = NitroCyan,
    onSecondary = OnNitroCyan,
    secondaryContainer = NitroCyanContainer,
    onSecondaryContainer = OnNitroCyanContainer,
    tertiary = ChampionshipGold,
    onTertiary = OnChampionshipGold,
    tertiaryContainer = ChampionshipGoldContainer,
    onTertiaryContainer = OnChampionshipGoldContainer,
    background = CarbonBg,
    onBackground = TelemetryWhite,
    surface = CarbonSurface,
    onSurface = TelemetryWhite,
    surfaceVariant = CarbonSurfaceVariant,
    onSurfaceVariant = TelemetryMuted,
    outline = CarbonOutline,
    outlineVariant = CarbonOutlineVariant,
    surfaceContainerLowest = CarbonBg,
    surfaceContainerLow = CarbonSurface,
    surfaceContainer = CarbonSurfaceVariant,
    surfaceContainerHigh = CarbonSurfaceHigh,
    surfaceContainerHighest = CarbonSurfaceHighest
)

val ApexShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun ApexDriftTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ApexColorScheme,
        typography = ApexTypography,
        shapes = ApexShapes,
        content = content
    )
}
