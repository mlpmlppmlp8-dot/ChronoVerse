package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ChronoDarkColorScheme = darkColorScheme(
    primary = ImperialGold,
    onPrimary = OnImperialGold,
    primaryContainer = ImperialGoldContainer,
    onPrimaryContainer = OnImperialGoldContainer,
    secondary = CelestialAzure,
    onSecondary = OnCelestialAzure,
    secondaryContainer = CelestialAzureContainer,
    onSecondaryContainer = OnCelestialAzureContainer,
    tertiary = TerracottaBronze,
    onTertiary = OnTerracottaBronze,
    tertiaryContainer = TerracottaBronzeContainer,
    onTertiaryContainer = OnTerracottaBronzeContainer,
    background = ObsidianNight,
    onBackground = MuseumIvory,
    surface = ObsidianSurface,
    onSurface = MuseumIvory,
    surfaceVariant = ObsidianContainer,
    onSurfaceVariant = MutedParchment,
    surfaceContainerLowest = ObsidianNight,
    surfaceContainerLow = ObsidianContainerLow,
    surfaceContainer = ObsidianContainer,
    surfaceContainerHigh = ObsidianContainerHigh,
    surfaceContainerHighest = ObsidianContainerHighest,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineSubtle,
    error = CrimsonAlert
)

private val ChronoLightColorScheme = lightColorScheme(
    primary = AntiqueBronze,
    onPrimary = OnAntiqueBronze,
    primaryContainer = AntiqueBronzeContainer,
    onPrimaryContainer = OnAntiqueBronzeContainer,
    secondary = MineralLapis,
    onSecondary = OnMineralLapis,
    secondaryContainer = MineralLapisContainer,
    onSecondaryContainer = OnMineralLapisContainer,
    tertiary = CinnabarSeal,
    onTertiary = OnCinnabarSeal,
    tertiaryContainer = CinnabarSealContainer,
    onTertiaryContainer = OnCinnabarSealContainer,
    background = ParchmentPaper,
    onBackground = SumiInk,
    surface = ParchmentSurface,
    onSurface = SumiInk,
    surfaceVariant = ParchmentContainer,
    onSurfaceVariant = WarmSlate,
    surfaceContainerLowest = ParchmentSurface,
    surfaceContainerLow = ParchmentContainerLow,
    surfaceContainer = ParchmentContainer,
    surfaceContainerHigh = ParchmentContainerHigh,
    surfaceContainerHighest = ParchmentContainerHighest,
    outline = ParchmentOutline,
    outlineVariant = ParchmentOutlineSubtle,
    error = CrimsonAlert
)

val ChronoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun ChronoAtlasTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ChronoDarkColorScheme else ChronoLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ChronoTypography,
        shapes = ChronoShapes,
        content = content
    )
}
