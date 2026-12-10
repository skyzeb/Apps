package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme =
  darkColorScheme(
    primary = BurnishedGold,
    onPrimary = ObsidianVoid,
    primaryContainer = BurnishedGoldContainer,
    onPrimaryContainer = OnGoldContainer,
    secondary = AmethystViolet,
    onSecondary = ObsidianVoid,
    secondaryContainer = AmethystContainer,
    onSecondaryContainer = OnAmethystContainer,
    tertiary = BenevolentEmerald,
    onTertiary = ObsidianVoid,
    tertiaryContainer = BenevolentContainer,
    onTertiaryContainer = OnBenevolentContainer,
    error = CrimsonWarning,
    onError = Color.White,
    errorContainer = CrimsonContainer,
    onErrorContainer = OnCrimsonContainer,
    background = ObsidianVoid,
    onBackground = ParchmentIvory,
    surface = RitualSlate,
    onSurface = ParchmentIvory,
    surfaceVariant = CardObsidian,
    onSurfaceVariant = ParchmentMuted,
    surfaceContainerLow = RitualSlate,
    surfaceContainer = CardObsidian,
    surfaceContainerHigh = CardObsidianHigh,
    outline = OutlineObsidian,
    outlineVariant = OutlineObsidian,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = GoldDarkPrimary,
    onPrimary = Color.White,
    primaryContainer = GoldLightContainer,
    onPrimaryContainer = InkObsidian,
    secondary = VioletDarkSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE7DEFF),
    onSecondaryContainer = InkObsidian,
    tertiary = EmeraldDarkBenevolent,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFCFF7DF),
    onTertiaryContainer = Color(0xFF072B16),
    error = CrimsonDarkWarning,
    onError = Color.White,
    errorContainer = Color(0xFFFFDADF),
    onErrorContainer = Color(0xFF41000B),
    background = ParchmentLight,
    onBackground = InkObsidian,
    surface = ParchmentSurface,
    onSurface = InkObsidian,
    surfaceVariant = ParchmentCard,
    onSurfaceVariant = Color(0xFF4D455C),
    surfaceContainerLow = ParchmentLight,
    surfaceContainer = ParchmentSurface,
    surfaceContainerHigh = ParchmentCard,
    outline = Color(0xFF9C91AD),
    outlineVariant = Color(0xFFD0C7DE),
  )

val GrimoireShapes =
  Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun ChaosGrimoireTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = GrimoireShapes,
    content = content,
  )
}
